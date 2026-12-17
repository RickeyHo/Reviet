package org.reviet

import androidx.room3.Entity
import androidx.room3.PrimaryKey



@Entity
data class Words(

    @PrimaryKey val id: Int,
    val word: String,
)

@Entity(tableName = "simplestWordsForInitial")
data class SimplestWordsForInitial(
    @PrimaryKey val id: Int,
    val initial: String,
    val initialIPA: String,
    val simpleWord: String
)

@Entity
data class Definitions(

    @PrimaryKey val id: Int,
    val wordId: Int,
    val definition: String,
    val pos: String

)


@Entity
data class Rhymes(

    @PrimaryKey val id: Int,
    val rhyme: String,
    val commonSingle: String

)

@Entity
data class Singles(

    @PrimaryKey val id: Int,
    val single: String,
    val recordingId: Int?,
    val initial: String?,
    val initialIPA: String?

)
@Entity
data class Compounds(

    @PrimaryKey val id: Int,
    val compound: String

)

@Entity
data class Variations(

    @PrimaryKey val id: Int,
    val aliasId: Int,
    val mainFormId: Int

)

@Entity
data class Examples(

    @PrimaryKey val id: Int,
    val definitionId: Int,
    val vn_example: String,
    val en_trans: String?

)

@Entity
data class SingleRhymesRelations(


    @PrimaryKey val id: Int,
    val singleId: Int,
    val rhymeId: Int


)

@Entity
data class Recordings(

    @PrimaryKey
    val id: Int,
    val recording: ByteArray

) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Recordings

        if (id != other.id) return false
        if (!recording.contentEquals(other.recording)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = id
        result = 31 * result + recording.contentHashCode()
        return result
    }
}