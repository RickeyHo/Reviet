package org.reviet

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.animateIntOffsetAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import org.reviet.ui.theme.RevietTheme
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.lifecycle.viewmodel.MutableCreationExtras
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navigation
import androidx.navigation.toRoute
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlin.apply
import kotlin.time.Duration.Companion.milliseconds

class MainActivity : ComponentActivity() {


    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        val levelContentRepository = (application as RevietApplication).container.levelContentRepository
        val tokenizationUseCase = (application as RevietApplication).container.tokenizationUseCase

        enableEdgeToEdge()

        setContent {

            RevietTheme(dynamicColor = false) {

                val navController = rememberNavController()

                val viewModel = viewModel<PageViewModel>(
                    factory = PageViewModel.Factory,
                    extras = MutableCreationExtras().apply {
                        set(PageViewModel.USE_CASES_KEY, tokenizationUseCase)
                        set(PageViewModel.REPOSITORY_KEY, levelContentRepository)
                        set(PageViewModel.APPLICATION_KEY, application)
                    })


                NavHost(navController = navController, startDestination = HomePage) {

                    composable<AboutPath> {

                        Scaffold { innerPadding ->

                            Column(
                                Modifier.padding(innerPadding).fillMaxSize(),
                                verticalArrangement = Arrangement.Bottom
                            ) {


                                Text("App developer: Rickey Ho", modifier = Modifier.padding(15.dp))


                                Text(
                                    "Dictionary definitions, examples, and linguistic data are sourced from Wiktionary contributors and are available under the Creative Commons Attribution-ShareAlike 4.0 International License (CC BY-SA 4.0).",
                                    modifier = Modifier.padding(15.dp)
                                )

                                Text(
                                    "VieNeu-TTS by Pham Nguyen Ngoc Bao\n" +
                                            "Licensed under Apache License 2.0\n" +
                                            "Source: github.com/pnnbao97/VieNeu-TTS",
                                    modifier = Modifier.padding(15.dp)
                                )


                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center
                                ) {

                                    Button(
                                        onClick = {

                                            navController.popBackStack()

                                        },
                                        modifier = Modifier.padding(10.dp),

                                        ) {

                                        Text("Return to Homepage")

                                    }
                                }

                            }

                        }


                    }

                    navigation<ReadingPath>(startDestination = QuestionPath) {


                        composable<WordExplorePath> {

                            val collectedState by viewModel.rhymesStateFlow.collectAsStateWithLifecycle()
                            val inputWord = it.toRoute<WordExplorePath>().word
                            val singleInd = it.toRoute<WordExplorePath>().singleInd

                            val rhymesExploreState =
                                collectedState[inputWord.split("[\\s|-]".toRegex())[singleInd]]
                                    ?: RhymesExploreState.Loading

                            Scaffold { innerPadding ->

                                ExplorePotentialKnownWords(
                                    modifier = Modifier.padding(innerPadding),
                                    rhymesExploreState = rhymesExploreState,
                                    onClickWord = { word ->

                                        viewModel.onWordSelect(word)
                                        navController.navigate(WordInfoPath(word))

                                    },
                                    onPressBack = {

                                        navController.popBackStack()

                                    })

                            }

                        }




                        composable<WordInfoPath> {

                            val collectedState by viewModel.wordInfoStateFlow.collectAsStateWithLifecycle()
                            val word = it.toRoute<WordInfoPath>().word
                            val wordInfoState = collectedState[word] ?: WordInfoState.Loading

                            Scaffold(
                                topBar = {
                                    TopAppBar(
                                        title = {
                                            Text("Reviet")
                                        },
                                        navigationIcon = {

                                            IconButton(

                                                onClick = {

                                                    navController.popBackStack()

                                                }

                                            ) {

                                                Icon(
                                                    painter = painterResource(R.drawable.outline_arrow_back_24),
                                                    contentDescription = ""

                                                )

                                            }

                                        }
                                    )

                                }

                            ) { innerPadding ->

                                Column(
                                    modifier = Modifier
                                        .padding(innerPadding)
                                        .fillMaxHeight()
                                ) {

                                    when (wordInfoState) {

                                        is WordInfoState.Loading -> {

                                            Column(
                                                modifier = Modifier.fillMaxSize(),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {

                                                LinearWavyProgressIndicator()

                                            }

                                        }

                                        is WordInfoState.Content -> {

                                            WordInfoCard(
                                                wordInfoContentState = wordInfoState,
                                                onClickExploreWords = { singleInd ->

                                                    viewModel.onExploreSingle(singleInd, word)
                                                    navController.navigate(
                                                        WordExplorePath(
                                                            word,
                                                            singleInd
                                                        )
                                                    )

                                                },
                                                onClickWord = { standardSpelling ->

                                                    navController.navigate(
                                                        WordInfoPath(
                                                            standardSpelling
                                                        )
                                                    )
                                                    viewModel.onWordSelect(standardSpelling)


                                                },
                                                onPlayWord = { standardSpelling ->

                                                    viewModel.onPlayWord(standardSpelling)

                                                },
                                                onPlaySentence = { sentence ->

                                                    viewModel.onPlaySentence(sentence)

                                                }

                                            )


                                        }

                                        is WordInfoState.DoesNotExist -> {

                                            Column(
                                                modifier = Modifier.fillMaxSize(),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {

                                                Text("Nothing found")

                                            }


                                        }

                                    }

                                }
                            }


                        }
                        composable<QuestionPath> {


                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                QuestionScreen(
                                    sentenceStateFlow = viewModel.sentenceStateFlow,
                                    onClickWord = { word ->

                                        viewModel.onWordSelect(word)
                                        navController.navigate(WordInfoPath(word))

                                    })
                            }

                        }
                    }

                    composable<HomePage> {


                        Scaffold(

                            topBar = {

                                TopAppBar(

                                    title = {
                                        Text("Reviet")
                                    },
                                    actions = {

                                        IconButton(
                                            onClick = {

                                                navController.navigate(AboutPath())

                                            }
                                        ) {
                                            Icon(
                                                painter = painterResource(R.drawable.baseline_help_outline_24),
                                                contentDescription = ""

                                            )

                                        }


                                    }


                                )

                            }


                        ) { innerPadding ->

                            Column(
                                modifier = Modifier.padding(innerPadding),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {

                                val sentence = rememberTextFieldState(initialText = "")

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {

                                    TextField(

                                        state = sentence,
                                        label = { Text("Paste or type Vietnamese text here") },
                                        modifier = Modifier
                                            .padding(10.dp).weight(0.8f)
                                            .fillMaxWidth()

                                    )


                                    Button(

                                        onClick = {

                                            if (sentence.text != "") {

                                                viewModel.onSentenceInput(
                                                    sentence.text.toString()
                                                        .replace("\\R".toRegex(), "")
                                                )
                                                navController.navigate(QuestionPath)

                                            }

                                        }

                                    ) {

                                        Text("Start")

                                    }


                                }
                            }


                        }

                    }


                }

            }


        }


    }
}

@Composable
fun QuestionScreen(sentenceStateFlow: StateFlow<SentenceState>, onClickWord: (String) -> Unit){

    val sentenceState by sentenceStateFlow.collectAsStateWithLifecycle()
    var showTextAppearancePanel by remember { mutableStateOf(false) }
    val sliderState = rememberSliderState(value = 1f, steps = 10, trackRange = 0.5f..2f)

    Scaffold(

        topBar = {
            TopAppBar(
                title = {},
                actions = {

                    IconButton(
                        onClick = {

                            showTextAppearancePanel = !showTextAppearancePanel

                        }
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.match_case_24dp_000000_fill0_wght400_grad0_opsz24),
                            contentDescription = ""

                        )

                    }


                }

            )
        }

    ) { innerPadding ->

        Surface (
            modifier = Modifier.padding(innerPadding).fillMaxSize()
        ) {

            when (sentenceState) {

                is SentenceState.Content -> {

                    Box {

                        Column(modifier = Modifier.verticalScroll(rememberScrollState()).padding(10.dp)) {

                            ClickableSentence(
                                sentence = (sentenceState as SentenceState.Content).sentences,
                                onClickWord = onClickWord,
                                fontSize = 20.sp * sliderState.value
                            )
                        }

                        if (showTextAppearancePanel) {

                            Surface {

                                Row (modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {

                                    Icon(

                                        painter = painterResource(R.drawable.match_case_24dp_000000_fill0_wght400_grad0_opsz24),
                                        contentDescription = null

                                    )

                                    Slider(
                                        state = sliderState,
                                        onValueChange = {

                                            sliderState.value = it

                                        },
                                        modifier = Modifier.padding(4.dp),
                                        enabled = true,
                                        onValueChangeFinished = null,
                                        colors = SliderDefaults.colors(),
                                        interactionSource = remember { MutableInteractionSource() })

                                }

                            }

                        }


                    }

                }

                SentenceState.Loading -> {

                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {

                        LinearWavyProgressIndicator()

                    }

                }
            }


        }
    }




}

@Composable

fun ResultMessage(questionState: QuestionState, onClickNext: () -> Unit){


    Column {

        Spacer(modifier = Modifier.weight(2f))

        Column(modifier = Modifier.weight(1f)) {


            if (questionState.result == Result.CORRECT) {

                Surface(modifier = Modifier.fillMaxSize(), color = Color.Green) {

                    Column(modifier = Modifier
                        .padding(30.dp)
                        .fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {

                        Text("That's correct!", fontSize = 25.sp, color = Color.Black, modifier = Modifier.weight(3f))

                        Spacer(modifier = Modifier.weight(3f))

                        Button(
                            onClick = { onClickNext() },
                            modifier = Modifier
                                .weight(3f)
                                .fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(Color.White)) {

                            Text("Continue", color = Color.Black)

                        }



                    }


                }


            } else if (questionState.result == Result.WRONG) {

                Surface(modifier = Modifier.fillMaxSize(), color = Color.Red) {

                    Column(modifier = Modifier
                        .fillMaxWidth()
                        .padding(30.dp), horizontalAlignment = Alignment.CenterHorizontally) {

                        Text("That's wrong!", fontSize = 25.sp, color = Color.White)

                    }

                }
            }



        }


    }


}


@Composable
fun ClickableWord(modifier : Modifier = Modifier, actualWord: String, displayedWord: String = actualWord, onClickWord: (String) -> Unit, fontSize: TextUnit){


    Card(modifier = modifier.clickable {

            onClickWord(actualWord)

        },
        shape = RoundedCornerShape(5.dp)
    ) {

        Text(
            text = displayedWord,
            modifier = Modifier.padding(3.dp),
            fontSize = fontSize,
        )
    }


}

@Composable
fun ClickableSentence(sentence: List<Word>, onClickWord: (String) -> Unit, fontSize: TextUnit){

    FlowRow(
        itemVerticalAlignment = Alignment.CenterVertically
    ) {

        sentence.forEach { word ->


            if (word.isClickable) {

                ClickableWord(

                    displayedWord = word.originalSpelling,
                    actualWord = word.standardSpelling,
                    fontSize = fontSize,
                    onClickWord = onClickWord,
                    modifier = Modifier.padding(3.dp)

                )


            } else {


                Text(word.originalSpelling, fontSize = fontSize, modifier = Modifier.padding(3.dp))

            }


        }

    }


}




@Composable
fun WordInfoCard(wordInfoContentState: WordInfoState.Content, onClickExploreWords: (Int) -> Unit, onClickWord: (String) -> Unit, onPlayWord: (String) -> Unit, onPlaySentence: (List<Word>) -> Unit){

    val definitionsState = wordInfoContentState.definitionsState
    val pronunciationState = wordInfoContentState.pronunciationState

    var state by remember { mutableIntStateOf(0) }
    val pages = listOf("Definitions", "Pronunciation")


    Surface(modifier = Modifier.fillMaxSize()) {

        Column {

            Surface(modifier = Modifier
                .fillMaxWidth()
                .shadow(7.dp)
                .background(Color.White)) {

                Column (verticalArrangement = Arrangement.Bottom) {

                    Row (verticalAlignment = Alignment.CenterVertically) {

                        FilledIconButton (

                            onClick = {

                                onPlayWord(wordInfoContentState.word)

                            },
                            modifier = Modifier.padding(10.dp)

                        ) {

                            Icon(
                                painter = painterResource(R.drawable.brand_awareness_24dp_000000_fill0_wght400_grad0_opsz24),
                                contentDescription = ""

                            )

                        }

                        Text(
                            wordInfoContentState.word,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(10.dp)
                        )



                    }

                    SecondaryTabRow(selectedTabIndex = state){

                        pages.forEachIndexed { index, string ->

                            Tab(
                                selected = (state == index),
                                onClick = {

                                    state = index

                                },
                                text = { Text(string) }

                            )

                        }


                    }
                }



            }


            Column(
                modifier = Modifier
                    .weight(0.8f)
                    .verticalScroll(rememberScrollState())
            ) {

                when (pages[state]) {

                     "Definitions" -> {

                        when (definitionsState) {

                            is DefinitionState.Content -> {
                                val definitions = definitionsState.entry
                                val variations = definitionsState.variations


                                definitions.forEach { (pos, senses) ->


                                    Column {

                                        Column(modifier = Modifier.padding(15.dp)) {

                                            Column (modifier = Modifier.padding(5.dp)) {
                                                Text(
                                                    text = pos,
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.Bold
                                                )

                                            }

                                            senses.forEachIndexed { index, sense ->

                                                val definition = sense.definition
                                                val examples = sense.examples

                                                Column(modifier = Modifier.padding(5.dp)) {

                                                    Text(
                                                        text = "${index + 1}. $definition",
                                                        fontSize = 17.sp,
                                                    )

                                                    Spacer(modifier = Modifier.height(1.dp))

                                                    examples.forEach { example ->

                                                        Surface (
                                                            modifier = Modifier.padding(5.dp).drawBehind {

                                                                drawLine(
                                                                    color = Color.Gray,
                                                                    start = Offset(0f, 20f),
                                                                    end = Offset(0f, size.height - 20f),
                                                                    strokeWidth = 3.dp.toPx()
                                                                )

                                                            }

                                                        ) {



                                                            Row (verticalAlignment = Alignment.CenterVertically) {

                                                                Box (modifier = Modifier.weight(0.8f)) {

                                                                    Column(
                                                                        modifier = Modifier.padding(10.dp)
                                                                    ) {

                                                                        ClickableSentence(
                                                                            sentence = example.vn_example,
                                                                            onClickWord = onClickWord,
                                                                            fontSize = 15.sp,
                                                                        )
                                                                        Text(example.en_trans ?: "")

                                                                    }
                                                                }
                                                                Box (modifier = Modifier.weight(0.2f)) {
                                                                    FilledTonalButton(

                                                                        onClick = {

                                                                            onPlaySentence(
                                                                                example.vn_example
                                                                            )

                                                                        },

                                                                    ) {

                                                                        Icon(
                                                                            painter = painterResource(
                                                                                R.drawable.brand_awareness_24dp_000000_fill0_wght400_grad0_opsz24
                                                                            ),
                                                                            contentDescription = ""

                                                                        )

                                                                    }
                                                                }


                                                            }

                                                        }




                                                    }

                                                }


                                            }
                                        }

                                        HorizontalDivider(modifier = Modifier.padding(0.5.dp), thickness = 0.5.dp, color = Color.Gray)
                                    }


                                }

                                variations.forEach { variation ->

                                    TextButton(

                                        onClick = {

                                            onClickWord(variation)

                                        }

                                    ) {
                                        Text(variation)

                                    }

                                }

                            }

                            is DefinitionState.DoesNotExist -> {

                                Column(
                                    modifier = Modifier
                                        .weight(0.8f)
                                        .fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {

                                    Text("Definition not found")

                                }
                            }


                        }


                    }

                    "Pronunciation" -> {

                        when (pronunciationState) {

                            is PronunciationState.Content -> {

                                val pronunciationGuides = pronunciationState.guides

                                pronunciationGuides.forEach { guide ->

                                    when (guide){

                                        is PronunciationGuide.DoesNotExist -> {

                                            Row (modifier = Modifier.padding(20.dp).fillMaxWidth(), horizontalArrangement = Arrangement.Center) {

                                                Text(
                                                    text = "Pronunciation not found"
                                                )

                                            }

                                        }
                                        is PronunciationGuide.Content -> {


                                            val bestRhyme = guide.bestSharedRhyme
                                            val bestSharedInitial = guide.bestSharedInitial

                                            val initial = guide.initial
                                            val final = guide.final


                                            Column(modifier = Modifier.padding(20.dp)) {


                                                Row (modifier = Modifier.padding(20.dp).fillMaxWidth(), horizontalArrangement = Arrangement.Center) {

                                                    Column (horizontalAlignment = Alignment.CenterHorizontally) {

                                                        Row (verticalAlignment = Alignment.CenterVertically) {

                                                            Text(
                                                                text = (if (initial == "") final else "($initial)$final"),
                                                                fontSize = 55.sp,
                                                                fontWeight = FontWeight.SemiBold,
                                                                modifier = Modifier.padding(10.dp)
                                                            )
                                                            FilledTonalIconButton(

                                                                onClick = {

                                                                    onPlayWord(guide.standardSpellingSingle)

                                                                }

                                                            ) {

                                                                Icon(
                                                                    painter = painterResource(
                                                                        R.drawable.brand_awareness_24dp_000000_fill0_wght400_grad0_opsz24
                                                                    ),
                                                                    contentDescription = ""

                                                                )


                                                            }
                                                        }


                                                        Text(
                                                            text = "(initial) final",
                                                            fontSize = 17.sp,
                                                            modifier = Modifier.padding(10.dp)
                                                        )


                                                    }

                                                }

                                                if (initial != "") {

                                                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {

                                                        FilledTonalIconButton(

                                                            onClick = {

                                                                onPlayWord(bestSharedInitial)

                                                            },
                                                            modifier = Modifier.padding(2.5.dp)


                                                        ) {

                                                            Icon(
                                                                painter = painterResource(
                                                                    R.drawable.brand_awareness_24dp_000000_fill0_wght400_grad0_opsz24
                                                                ),
                                                                contentDescription = ""

                                                            )

                                                        }

                                                        ClickableWord(

                                                            actualWord = bestSharedInitial,
                                                            onClickWord = onClickWord,
                                                            fontSize = 17.sp

                                                        )
                                                        Text(
                                                            text = " has the same initial sound",
                                                            fontSize = 17.sp,
                                                        )


                                                    }
                                                }

                                                Row (verticalAlignment = Alignment.CenterVertically){

                                                    FilledTonalIconButton(

                                                        onClick = {

                                                            onPlayWord(bestRhyme)

                                                        },
                                                        modifier = Modifier.padding(2.5.dp)

                                                    ) {

                                                        Icon(
                                                            painter = painterResource(
                                                                R.drawable.brand_awareness_24dp_000000_fill0_wght400_grad0_opsz24
                                                            ),
                                                            contentDescription = ""

                                                        )


                                                    }


                                                    ClickableWord(

                                                        actualWord = bestRhyme,
                                                        onClickWord = onClickWord,
                                                        fontSize = 17.sp

                                                    )
                                                    Text(
                                                        text = " has the same final sound",
                                                        fontSize = 17.sp,
                                                    )



                                                }

                                            }

                                        }

                                    }

                                    HorizontalDivider(modifier = Modifier.padding(0.5.dp), thickness = 0.5.dp, color = Color.Gray)

                                }
                            }



                            is PronunciationState.DoesNotExist -> {

                                Column(
                                    modifier = Modifier
                                        .weight(0.8f)
                                        .fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {

                                    Text("Rhymes not found")

                                }
                            }


                        }

                    }



                }

            }


        }

    }


}






@Composable
fun WordSlide(word: String, compound: String?, slidState: MutableState<Boolean>, onClickWord: (String) -> Unit){

    val slid by slidState

    val offset by animateIntOffsetAsState(

        targetValue = if (slid) {

            IntOffset(80, 0)

        } else {

            IntOffset.Zero

        }

    )
    Row (verticalAlignment = Alignment.CenterVertically) {

        Button(

            modifier = Modifier
                .width(125.dp)
                .offset { offset },
            onClick = {

                onClickWord(word)

            }
        ) {

            Text(word, fontSize = 20.sp)

        }
        Spacer(Modifier.width(30.dp))

        if(compound != null){

            Text("as in $compound")


        }



    }



}


@Composable
fun ExplorePotentialKnownWords(modifier: Modifier, rhymesExploreState: RhymesExploreState, onPressBack: () -> Unit, onClickWord: (String) -> Unit){

    val selectedStates = remember(rhymesExploreState) { mutableListOf<MutableState<Boolean>>() }
    val scrollState = rememberScrollState()
    val isDragged by scrollState.interactionSource.collectIsDraggedAsState()


    if (rhymesExploreState is RhymesExploreState.Rhymes) {

        val words = (rhymesExploreState as RhymesExploreState.Rhymes).allRhymePairsOfSingle

        if (selectedStates.isEmpty()) {

            words.forEach {

                selectedStates.add(remember { mutableStateOf(false) })

            }

        }


        Column(modifier = modifier.verticalScroll(scrollState)) {

            words.forEachIndexed { i, word ->

                WordSlide(
                    word = word.first,
                    compound = word.second,
                    slidState = selectedStates[i],
                    onClickWord = {

                        onClickWord(word.first)

                    })

            }

            TextButton(onPressBack) {

                Text("Back")

            }

        }
    } else {

        Text("No rhymes to explore")

    }


    LaunchedEffect(rhymesExploreState) {

        selectedStates.forEachIndexed { i, state ->

            selectedStates[i].value = !state.value
            delay(1000.milliseconds)
            selectedStates[i].value = !state.value

            if (!isDragged){

                scrollState.animateScrollTo(((i.toDouble() / selectedStates.size.toDouble()) * scrollState.maxValue).toInt())

            }

        }


    }

}
