package org.reviet

import android.util.Log
import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.ObjectMapper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import java.text.Normalizer
import kotlin.collections.mutableMapOf

typealias SharedRhymeDefPair = Pair<String, String?>
typealias SharedInitialDefPair = Pair<String,String?>

data class VietEngExample(

    val vn_example: List<Word>,
    val en_trans: String?,

    )

class Sense(

    val definition: String,
    val examples: List<VietEngExample>

)



class DictionaryEntry(

    val dictionaryEntry: Map<String, List<Sense>>,
    val variations: List<String>,

    )

class WordInfo(

    val entriesMap: Map<String, DictionaryEntry>,
    val rhymesMap: Map<String, List<String>>,
    val initialsMap: Map<String, List<String>>

)


data class Word(
    @JsonProperty("isClickable") val isClickable: Boolean,
    @JsonProperty("originalSpelling") val originalSpelling: String,
    @JsonProperty("standardSpelling") val standardSpelling: String

)


class LevelContentRepository(val database: PairingsDatabase) {

    private val _objectMapper = ObjectMapper()

    private val _wordInfo: MutableStateFlow<WordInfo?> = MutableStateFlow(null)
    val wordInfo: StateFlow<WordInfo?> = _wordInfo

    private val _definition: MutableStateFlow<Map<String, DictionaryEntry>?> = MutableStateFlow(null)
    val definition: StateFlow<Map<String, DictionaryEntry>?> = _definition

    private val _rhymes: MutableStateFlow<Map<String, List<SharedRhymeDefPair>?>?> = MutableStateFlow(null)
    val rhymes: StateFlow<Map<String, List<SharedRhymeDefPair>?>?> = _rhymes

    private val _initials: MutableStateFlow<Map<String, List<SharedInitialDefPair>?>?> = MutableStateFlow(null)

    val initials: StateFlow<Map<String, List<SharedInitialDefPair>?>?> = _initials


    private val _rhymesMap: MutableMap<String, List<String>> = mutableMapOf()
    private val _initialsMap: MutableMap<String, List<String>> = mutableMapOf()
    private val _definitionsMap: MutableMap<String, DictionaryEntry> = mutableMapOf()







    suspend fun getAllWords(): Set<String> {

        val wordsDao = database.wordsDao()

        return wordsDao.getAllWords().toSet()

    }

    suspend fun getVariationsOf(word: String): List<String>{

        val variationsDao = database.variationsDao()

        return variationsDao.getVariationsOf(word)

    }


    suspend fun lookupWord(word: String): Map<String, List<Sense>>{

        val definitionsDao = database.definitionsDao()
        val examplesDao = database.examplesDao()

        val wordEntries = definitionsDao.getDefinitions(word)
        val definitionsMap: MutableMap<String, MutableList<Sense>> = mutableMapOf()

        wordEntries.forEach {entry ->

            val definitionId = entry.id
            val rawExamples: List<RawVietEngExample> = examplesDao.getExamplesOfDefinition(definitionId)

            val examples = rawExamples.map { rawExample ->

                Log.d("RAW EXAMPLE", rawExample.vn_example)

                val vnExample = _objectMapper.readValue(rawExample.vn_example, object: TypeReference<List<Word>>(){})

                VietEngExample(
                    vnExample,
                    rawExample.en_trans
                )

            }


            val sense = Sense(entry.definition, examples)


            if (definitionsMap.containsKey(entry.pos)){

                definitionsMap[entry.pos]!!.add(sense)


            } else {

                definitionsMap[entry.pos] = mutableListOf(sense)

            }


        }

        return definitionsMap

    }



    suspend fun getCommonCompound(single: String): String? {

        val compoundsDao = database.compoundsDao()

        return compoundsDao.getCompoundOfSingle(single)


    }


    suspend fun updateWordInfo(word: String){


        _definitionsMap[word] = getDefinition(word)



        getSharedRhymes(word).forEach { (single, sharedRhymeSingle) ->

            _rhymesMap[single] = sharedRhymeSingle

        }


        getSharedInitials(word).forEach { (single, sharedInitialSingle) ->

            _initialsMap[single] = sharedInitialSingle

        }


        _wordInfo.update {

            Log.d("DEFINITIONS MAP", _definitionsMap.toString())
            Log.d("RHYMES MAP", _rhymesMap.toString())
            Log.d("INITIALS MAP", _initialsMap.toString())


            return@update WordInfo(_definitionsMap.toMap(), _rhymesMap.toMap(), _initialsMap.toMap())


        }



    }




    private suspend fun getDefinition(word: String): DictionaryEntry{

        val stdForm = getStandardSpelling(word)

        val definitionsOfSelected = lookupWord(stdForm)

        return DictionaryEntry(definitionsOfSelected, getVariationsOf(stdForm))


    }

     suspend fun getStandardSpelling(inputWord: String): String{

        val wordsDao = database.wordsDao()
        val word = if (wordsDao.doesWordExist(inputWord)) inputWord else inputWord.lowercase()

        val variations = getVariationsOf(word)

        if (variations.size == 1){

            val nfdLookUpWord = Normalizer.normalize(word.lowercase(), Normalizer.Form.NFD).toMutableList()
            val nfdStandardForm =  Normalizer.normalize(variations[0].lowercase(), Normalizer.Form.NFD).toMutableList()

            nfdStandardForm.sort()
            nfdLookUpWord.sort()

            if (nfdStandardForm == nfdLookUpWord){ //automatically redirects if only one variation and it is a trivial difference like tone placement or i instead of y

                return variations[0]

            }

        }

        return word


    }

     suspend fun getRecordingOfSingle(single: String): ByteArray?{


         val stdSpelling = getStandardSpelling(single)

        val recordingsDao = database.recordingsDao()

         var recording = recordingsDao.getRecordingFromSingle(stdSpelling)

         if (recording == null){

             recording = recordingsDao.getRecordingFromSingle(stdSpelling.lowercase())

         }

        return recording

    }


    private suspend fun getSharedRhymes(word: String): Map<String, List<String>> {

        val originalSingles = word.split("[\\s|\\-]".toRegex())
        val standardSpellingSingles = originalSingles.map { single -> getStandardSpelling(single)}

        val singlesDao = database.singlesDao()
        val sharedRhymeSinglesFromSingle = mutableMapOf<String, List<String>>()

        standardSpellingSingles.forEach { standardSpellingSingle ->

            val singlesThatRhyme: List<String> = singlesDao.getRhymesFromSingle(standardSpellingSingle)

            sharedRhymeSinglesFromSingle[standardSpellingSingle] = singlesThatRhyme

        }


        return sharedRhymeSinglesFromSingle

    }

    suspend fun getInitialOf(single: String): String?{

        val singlesDao = database.singlesDao()

        return singlesDao.getInitialOf(single)

    }

    private suspend fun getSharedInitials(word: String): Map<String, List<String>>{

        val originalSingles = word.split("[\\s|\\-]".toRegex())
        val standardSpellingSingles = originalSingles.map { single -> getStandardSpelling(single)}

        val singlesDao = database.singlesDao()


        val sharedInitialSinglesFromSingle = mutableMapOf<String, List<String>>()

        standardSpellingSingles.forEach { standardSpellingSingle ->

            val singlesWithSameInitial: List<String> = singlesDao.getSharedInitialSoundsFromSingle(standardSpellingSingle)

            sharedInitialSinglesFromSingle[standardSpellingSingle] = singlesWithSameInitial

        }

        Log.d("SINGLES MAP", sharedInitialSinglesFromSingle.toString())

        return sharedInitialSinglesFromSingle



    }



}



