package org.reviet

import androidx.room3.Database
import androidx.room3.RoomDatabase

@Database(entities = [Definitions::class, Words::class, Singles::class, Rhymes::class, Compounds::class, Variations::class, Examples::class, SingleRhymesRelations::class, Recordings::class, SimplestWordsForInitial::class], version = 1)
abstract class PairingsDatabase : RoomDatabase() {

    abstract fun definitionsDao(): DefinitionsDao
    abstract fun singlesDao(): SinglesDao
    abstract fun wordsDao(): WordsDao

    abstract fun compoundsDao(): CompoundsDao
    abstract fun variationsDao(): VariationsDao

    abstract fun examplesDao(): ExamplesDao

    abstract fun recordingsDao(): RecordingsDao

    abstract fun simplestWordsForInitialDao(): SimplestWordsForInitialDao

}