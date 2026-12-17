package org.reviet

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Transaction


data class WordEntry(

    val id: Int,
    val pos: String,
    val definition: String,

    )

data class RawVietEngExample(

    val vn_example: String,
    val en_trans: String?,

    )



@Dao
interface DefinitionsDao {

    @Query("SELECT id, pos, definition FROM definitions WHERE wordId = (SELECT id FROM words WHERE word = :word LIMIT 1)")
    suspend fun getDefinitions(word: String): List<WordEntry>


}

@Dao
interface WordsDao {

    @Query("SELECT id FROM words WHERE word = :word LIMIT 1")
    suspend fun getWordId(word: String): List<Int>

    @Query("SELECT word FROM words")
    suspend fun getAllWords(): List<String>

    @Transaction
    suspend fun doesWordExist(word: String): Boolean{

        return getWordId(word).isNotEmpty()

    }


}

@Dao
interface SinglesDao {

    @Query("SELECT (single) FROM singles WHERE id IN (SELECT singleId FROM singleRhymesRelations WHERE rhymeId IN (SELECT rhymeId FROM singleRhymesRelations WHERE singleId = (SELECT id FROM singles WHERE single = :single LIMIT 1)))")
    suspend fun getRhymesFromSingle(single: String): List<String>

    @Query("SELECT (initial) FROM singles WHERE single = :single LIMIT 1")

    suspend fun getInitialOf(single: String): String?

}

@Dao
interface CompoundsDao {

    @Query("SELECT (compound) FROM compounds WHERE (compound LIKE :first) OR (compound LIKE :second) LIMIT 1")
    suspend fun getCompoundOfSingle(first: String, second: String): String?

    @Query("SELECT compound FROM compounds")
    suspend fun getAllCompounds(): List<String>
    @Transaction
    suspend fun getCompoundOfSingle(single: String): String?{

        val first: String = single + " %"
        val second: String = "% " + single

        return getCompoundOfSingle(first, second)

    }

}

@Dao
interface VariationsDao {

    @Query("""
       
        SELECT word FROM words WHERE id in (SELECT mainFormId FROM variations WHERE aliasId = (SELECT id FROM words WHERE word = :word))
       
        
    """)
    suspend fun getVariationsOf(word: String): List<String>


}

@Dao
interface ExamplesDao {


    @Query("SELECT vn_example, en_trans FROM examples WHERE definitionId = :definitionId")
    suspend fun getExamplesOfDefinition(definitionId: Int): List<RawVietEngExample>

}


@Dao
interface RecordingsDao {


    @Query("SELECT recording FROM recordings WHERE id = (SELECT recordingId FROM singles WHERE single = :single LIMIT 1) LIMIT 1")
    suspend fun getRecordingFromSingle(single: String): ByteArray?


}

@Dao
interface SimplestWordsForInitialDao {

    @Query("SELECT (simpleWord) FROM simplestWordsForInitial WHERE initialIPA = (SELECT (initialIPA) FROM singles WHERE single = :single LIMIT 1)")
    suspend fun getSharedInitialSoundWordsFromSingle(single: String): List<String>

    @Query("SELECT (simpleWord) FROM simplestWordsForInitial WHERE initialIPA = :initialIPA")

    suspend fun getSharedInitialSoundWordsFromInitial(initialIPA: String): List<String>


}


