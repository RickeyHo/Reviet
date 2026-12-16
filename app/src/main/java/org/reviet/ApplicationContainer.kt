package org.reviet

import android.content.Context
import androidx.room3.Room

class ApplicationContainer(applicationContext: Context) {

    val roomDatabase: PairingsDatabase = Room.databaseBuilder<PairingsDatabase>(applicationContext, "pairings.db").createFromAsset("vietspell.db").build()
    val levelContentRepository = LevelContentRepository(roomDatabase)

    val tokenizationUseCase = TokenizationUseCase(levelContentRepository)

}