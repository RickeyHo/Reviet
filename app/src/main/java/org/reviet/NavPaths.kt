package org.reviet

import kotlinx.serialization.Serializable


@Serializable
class AboutPath
@Serializable
class WordExplorePath(val word: String, val singleInd: Int)
@Serializable
class WordInfoPath(val word: String){

}

@Serializable
object HomePage {
}

@Serializable
object ReadingPath

@Serializable
object QuestionPath