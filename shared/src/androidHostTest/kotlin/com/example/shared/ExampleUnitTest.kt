package com.example.shared

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest
import org.junit.Test
/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
    @Test
    fun addition_isCorrect() = runTest {

        val db = Room.inMemoryDatabaseBuilder<PairingsDatabase>()
            .setDriver(BundledSQLiteDriver())
            .build()


        db.compoundsDao().getCompoundOfSingle("có")

    }

}