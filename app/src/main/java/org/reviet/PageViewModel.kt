package org.reviet
import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import kotlin.collections.mutableMapOf


sealed class WordInfoState{

    data class Content(val word: List<Word>, val definitionsState: DefinitionState,
                  val pronunciationState: PronunciationState): WordInfoState()

    object Loading: WordInfoState()

    object DoesNotExist: WordInfoState()
}

sealed class DefinitionState {

    object DoesNotExist: DefinitionState()

    data class Content(val entry: Map<String, List<Sense>>, val variations: List<String>): DefinitionState()


}

sealed class PronunciationGuide {


    data class Content(
        val standardSpellingSingle: String,
        val bestSharedRhyme: List<Word>,
        val bestSharedInitial: List<Word>,
        val initial: String,
        val final: String
    ) : PronunciationGuide()

    object DoesNotExist: PronunciationGuide()


}


sealed class PronunciationState {
    object DoesNotExist: PronunciationState()
    data class Content(val guides: List<PronunciationGuide>): PronunciationState()

}





sealed class SentenceState {

    object Loading: SentenceState()
    data class Content(val sentences: List<Word>): SentenceState()

}




class PageViewModel(private val levelContentRepository: LevelContentRepository, val application: Application, val useCase: TokenizationUseCase): ViewModel() {

    companion object {
        val REPOSITORY_KEY = CreationExtras.Key<LevelContentRepository>()
        val APPLICATION_KEY = CreationExtras.Key<Application>()
        val USE_CASES_KEY = CreationExtras.Key<TokenizationUseCase>()

        val Factory: ViewModelProvider.Factory = viewModelFactory {

            initializer {

                val repo = this[REPOSITORY_KEY] as LevelContentRepository
                val application = this[APPLICATION_KEY] as Application
                val useCase = this[USE_CASES_KEY] as TokenizationUseCase

                PageViewModel(repo, application, useCase)

            }


        }

    }

    val player = ExoPlayer.Builder(application.applicationContext).build()

    init {

        application.applicationContext.cacheDir.deleteRecursively()

    }

    private val _sentenceStateFlow: MutableStateFlow<SentenceState> = MutableStateFlow(SentenceState.Loading)
    val sentenceStateFlow: StateFlow<SentenceState> = _sentenceStateFlow


    val wordInfoStateFlow: StateFlow<Map<String, WordInfoState>> = levelContentRepository.wordInfo.map { wordInfo ->

        val definitionsMap = wordInfo?.entriesMap
        val rhymesMap = wordInfo?.rhymesMap
        val sharedInitialsMap = wordInfo?.initialsMap
        val wordInfoMap: MutableMap<String, WordInfoState> = mutableMapOf()
        val definitionKeys = definitionsMap?.keys


        definitionKeys?.forEach { standardSpelling ->


            var pronunciationState: PronunciationState = PronunciationState.DoesNotExist
            var definitionState: DefinitionState = DefinitionState.DoesNotExist

            val standardSpellingSingles = standardSpelling.split("[\\s|-]".toRegex())
            val entry = definitionsMap[standardSpelling]


            if (!rhymesMap.isNullOrEmpty() && !sharedInitialsMap.isNullOrEmpty()) {

                val pronunciationGuides: MutableList<PronunciationGuide> = mutableListOf()

                standardSpellingSingles.forEach { standardSpellingSingle ->

                    val rhymesOfSingle = rhymesMap[standardSpellingSingle.lowercase()]
                    val sharedInitialsOfSingle = sharedInitialsMap[standardSpellingSingle.lowercase()]
                    val initial = levelContentRepository.getInitialOf(standardSpellingSingle) ?: levelContentRepository.getInitialOf(standardSpellingSingle.lowercase())
                    val final = standardSpellingSingle.lowercase().replace("^${initial?.lowercase()}".toRegex(), "")

                    Log.d("RHYMES", rhymesOfSingle.toString())
                    Log.d("SHARED INITIALS", sharedInitialsOfSingle.toString())
                    Log.d("INITIAL", initial.toString())



                    if (!rhymesOfSingle.isNullOrEmpty() && !sharedInitialsOfSingle.isNullOrEmpty() && initial != null) {

                        val bestSharedRhyme = if (rhymesOfSingle[0].lowercase() != standardSpellingSingle.lowercase() || rhymesOfSingle.size == 1) rhymesOfSingle[0] else rhymesOfSingle[1]
                        val bestSharedInitial = if (!sharedInitialsOfSingle[0].lowercase().contains(standardSpellingSingle.lowercase()) || sharedInitialsOfSingle.size == 1) sharedInitialsOfSingle[0] else sharedInitialsOfSingle[1]

                        pronunciationGuides.add(
                            PronunciationGuide.Content(
                                standardSpellingSingle,
                                useCase.tokenizeSentence(bestSharedRhyme),
                                useCase.tokenizeSentence(bestSharedInitial),
                                initial,
                                final
                            )
                        )

                    } else {

                        pronunciationGuides.add(PronunciationGuide.DoesNotExist)

                    }

                }

                pronunciationState = PronunciationState.Content(pronunciationGuides)


            }


            if (!entry?.dictionaryEntry.isNullOrEmpty()) {


                definitionState =
                    DefinitionState.Content(
                        entry.dictionaryEntry,
                        entry.variations
                    )

            }


            if (definitionState is DefinitionState.DoesNotExist && pronunciationState is PronunciationState.DoesNotExist){

                wordInfoMap[standardSpelling] = WordInfoState.DoesNotExist

            } else {

                wordInfoMap[standardSpelling] = WordInfoState.Content(useCase.tokenizeHeadword(standardSpelling), definitionState, pronunciationState)

            }

        }

        return@map wordInfoMap



    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(),
        initialValue = mutableMapOf()

    )




    fun onSentenceInput(sentence: String){

         _sentenceStateFlow.update {

             return@update SentenceState.Loading

         }


        viewModelScope.launch {

            _sentenceStateFlow.update {

                return@update SentenceState.Content(useCase.tokenizeSentence(sentence))

            }
        }

    }

    fun onWordSelect(standardSpellingWord: String){


        viewModelScope.launch {

            levelContentRepository.updateWordInfo(standardSpellingWord)

        }


    }

    private fun playSingles(singles: List<String>){


        viewModelScope.launch {

            val recordingUris = singles.mapNotNull { single ->

                val file = File(application.applicationContext.cacheDir, "${single.lowercase()}.wav")

                if (!file.exists()){

                    var recording = levelContentRepository.getRecordingOfSingle(single)
                    if (recording == null) { recording = levelContentRepository.getRecordingOfSingle(single.lowercase()) }

                    if (recording != null){

                        file.writeBytes(recording)
                        return@mapNotNull Uri.fromFile(file)

                    } else {

                        return@mapNotNull null

                    }


                } else {

                    return@mapNotNull Uri.fromFile(file)

                }

            }

            val mediaItems = recordingUris.map { MediaItem.fromUri(it) }

            player.setMediaItems(mediaItems)
            player.prepare()
            player.play()


        }


    }


    fun onPlayWord(word: String) {

        val singles = word.split("[\\s|-]".toRegex())
        playSingles(singles)

    }

    fun onPlaySentence(sentence: List<Word>){

        val singles: MutableList<String> = mutableListOf()


        sentence.forEach { wordObject ->

            wordObject.standardSpelling.split("[\\s|-]".toRegex()).forEach { single ->

                singles.add(single)

            }

        }

        playSingles(singles)


    }


}