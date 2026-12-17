package org.reviet

import kotlinx.coroutines.runBlocking

class TokenizationUseCase(private val levelContentRepository: LevelContentRepository) {

    val viet = "A-Za-zÀ-ÃÈ-ÊÌÍÒ-ÕÙÚÝà-ãè-êìíò-õùúýĂăĐđĨĩŨũƠơƯưẠ-ỹ\\u0300-\\u036f"
    val regex = Regex("[^$viet\\s]+\\s*|[$viet\\s]+")
    val vietWords: Set<String> = runBlocking { levelContentRepository.getAllWords() }


    private fun tokenizeViet(sentenceSingles: List<String>, dontMerge: Set<String> = setOf()): List<String>{

        var tokenized: List<String>? = null

        for (i in sentenceSingles.indices) {

            val mergedWord: String = sentenceSingles.subList(0, i + 1).joinToString(separator = " ")

            if (i == 0 || ((mergedWord in vietWords || mergedWord.lowercase() in vietWords) && mergedWord !in dontMerge)) {

                val possible: List<String> = listOf(mergedWord) + tokenizeViet(
                    sentenceSingles.subList(
                        i + 1,
                        sentenceSingles.size
                    )
                )

                if (tokenized == null || tokenized.size > possible.size) {

                    tokenized = possible

                }

            }

        }

        return tokenized ?: listOf()


    }

    suspend fun tokenizeSentence(sentence: String): List<Word>{

        val parts = regex.findAll(sentence).map { it.value }.toList()

        val tokenized = mutableListOf<Word>()


        for (part in parts) {

            if (regex.containsMatchIn(part)) {

                tokenized += tokenizeViet(part.split(" ")).map { word -> Word(
                    isClickable = if (word in vietWords || word.lowercase() in vietWords) true else false,
                    originalSpelling = word,
                    standardSpelling = levelContentRepository.getStandardSpelling(word)

                ) }

            }

        }

        return tokenized

    }

    suspend fun tokenizeHeadword(word: String): List<Word> {

        return tokenizeViet(word.split(" "), setOf(word)).map { word -> Word(
            isClickable = if (word in vietWords || word.lowercase() in vietWords) true else false,
            originalSpelling = word,
            standardSpelling = levelContentRepository.getStandardSpelling(word)
        )
        }

    }




}