package com.example.ui

import androidx.core.net.toUri
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.example.ui.i18n.stringsFor
import android.widget.VideoView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.example.R
import com.example.ui.i18n.AppLanguage
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

private data class Lesson(val startMs: Int, val en: String, val ar: String)

private val lessons = listOf(
    Lesson(0, "Guide the gold block to the green gate. Blocks can't pass through each other.",
        "أوصل القطعة الذهبية إلى البوابة الخضراء. لا يمكن للقطع المرور عبر بعضها."),
    Lesson(4000, "1. Vertical blocks move up or down. Drag the blue block down one space.",
        "1. تتحرك القطع العمودية إلى الأعلى أو الأسفل. اسحب القطعة الزرقاء خانة واحدة للأسفل."),
    Lesson(9000, "2. Drag the purple block up one space to clear the path.",
        "2. اسحب القطعة البنفسجية خانة واحدة للأعلى لتفتح الطريق."),
    Lesson(14000, "Each slide counts as one move, even across several spaces. Par is the target. Best is your record.",
        "يُحسب كل سحب حركة واحدة مهما طالت المسافة. الهدف هنا 3 حركات، وأفضل نتيجة هي أقل عدد حققته."),
    Lesson(19000, "The stars show your current score. Here, 5 moves or fewer earn 3 stars, 6–9 earn 2, and 10 or more earn 1.",
        "توضح النجوم نتيجتك الحالية. هنا تحصل على 3 نجوم حتى 5 حركات، ونجمتين من 6 إلى 9، ونجمة واحدة من 10 حركات فأكثر."),
    Lesson(25000, "3. Horizontal blocks move left or right. Drag the gold block all the way right to win.",
        "3. تتحرك القطع الأفقية يمينًا أو يسارًا. اسحب القطعة الذهبية إلى أقصى اليمين للفوز."),
    Lesson(30000, "Three moves, three stars! In timed levels, running out of time costs one heart unless you have unlimited hearts.",
        "3 حركات و3 نجوم! في المراحل المؤقتة تخسر قلبًا عند انتهاء الوقت، إلا إذا كانت قلوبك غير محدودة.")
)

@Composable
fun LevelTutorial(language: AppLanguage, onClose: () -> Unit) {
    val arabic = language == AppLanguage.ARABIC
    val lifecycle by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    var video by remember { mutableStateOf<VideoView?>(null) }
    var paused by remember { mutableStateOf(false) }
    var position by remember { mutableIntStateOf(0) }
    val lesson = lessons.last { it.startMs <= position }

    LaunchedEffect(video, paused, lifecycle) {
        val player = video ?: return@LaunchedEffect
        if (paused || !lifecycle.isAtLeast(Lifecycle.State.RESUMED)) {
            player.pause()
            return@LaunchedEffect
        }
        player.start()
        while (isActive) {
            position = player.currentPosition
            delay(100)
        }
    }
    DisposableEffect(Unit) {
        onDispose { video?.stopPlayback() }
    }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().background(Color(0xFF10132D))
                .safeDrawingPadding().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (arabic) "طريقة اللعب" else "How to play",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFFD66B)
                )
                TextButton(onClick = onClose) {
                    Text(if (arabic) "تخطَّ" else "Skip", color = Color.White)
                }
            }
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                BoxWithConstraints(
                    Modifier.aspectRatio(540f / 480f)
                ) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { context ->
                            VideoView(context).apply {
                                setOnCompletionListener { onClose() }
                                setOnErrorListener { _, _, _ ->
                                    onClose()
                                    true
                                }
                                setVideoURI("android.resource://${context.packageName}/${R.raw.level_one}".toUri())
                                video = this
                            }
                        }
                    )
                    if (position in 14000 until 19000) {
                        val strings = stringsFor(language)
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            val metrics = listOf(
                                0.23f to strings.movesLabel,
                                0.58f to strings.parLabel,
                                0.90f to strings.bestLabel
                            )
                            metrics.forEach { (center, label) ->
                                Text(
                                    text = label,
                                    modifier = Modifier.align(Alignment.TopCenter)
                                        .fillMaxWidth(0.19f)
                                        .absoluteOffset(x = maxWidth * (center - 0.5f), y = maxHeight * 0.38f),
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
            Text(
                text = if (arabic) lesson.ar else lesson.en,
                color = Color.White,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyLarge
            )
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                TextButton(onClick = { paused = !paused }) {
                    Text(
                        if (paused) {
                            if (arabic) "متابعة" else "Resume"
                        } else {
                            if (arabic) "إيقاف مؤقت" else "Pause"
                        },
                        color = Color(0xFF73E7D2)
                    )
                }
                TextButton(onClick = {
                    video?.seekTo(0)
                    position = 0
                }) {
                    Text(if (arabic) "إعادة" else "Replay", color = Color(0xFF73E7D2))
                }
            }
        }
    }
}
