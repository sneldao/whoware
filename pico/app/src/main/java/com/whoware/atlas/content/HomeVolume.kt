package com.whoware.atlas.content

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.foundation.gesture.TargetEntity
import com.pico.spatial.ui.foundation.gesture.detectSpatialTapGesture
import com.whoware.atlas.scene.MemoryRoom
import com.whoware.atlas.scene.SampleScenes
import com.whoware.atlas.scene.SceneClue

private val PanelBackground = Color(0xCC1A120C.toInt())
private val PanelText = Color(0xFFE8D6A8.toInt())
private val Accent = Color(0xFFC9A227.toInt())

/**
 * whoware memory room — the daily embodied-history ritual as a PICO
 * spatial experience. The player stands inside a procedurally built
 * room (ported from the web scene-3d prop schema), taps clue-bearing
 * props to inspect them, then guesses the historical figure.
 */
@Composable
fun HomeVolume() {
    val scene = remember { SampleScenes.default }
    val context = LocalContext.current

    var room by remember { mutableStateOf<MemoryRoom?>(null) }
    var selectedClue by remember { mutableStateOf<SceneClue?>(null) }
    var guessResult by remember { mutableStateOf<String?>(null) }
    var guessed by remember { mutableStateOf(false) }

    DisposableEffect(room) {
        onDispose { room?.destroy() }
    }

    Box(Modifier.fillMaxSize()) {
        SpatialView(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(context) {
                    detectSpatialTapGesture(
                        context,
                        targetedToEntity = TargetEntity.any(),
                    ) { value ->
                        val hit = value.targetEntity ?: return@detectSpatialTapGesture
                        val propId = MemoryRoom.findPropId(hit) ?: return@detectSpatialTapGesture
                        val prop = scene.props.firstOrNull { it.id == propId }
                            ?: return@detectSpatialTapGesture
                        selectedClue = prop.clueLabel?.let { label ->
                            scene.clues.firstOrNull { it.label == label }
                        }
                    }
                },
            initial = { content, _ ->
                room = MemoryRoom.build(content, scene)
            },
        )

        // Header: episode identity.
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(top = 24.dp, start = 24.dp, end = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                scene.title,
                color = PanelText,
                fontSize = 20.sp,
            )
            Text(
                "${scene.location} · ${scene.era}",
                color = PanelText.copy(alpha = 0.7f),
                fontSize = 13.sp,
            )
        }

        // Clue inspection card.
        selectedClue?.let { clue ->
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(PanelBackground)
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Text(clue.label, color = Accent, fontSize = 17.sp)
                Spacer(Modifier.size(8.dp))
                Text(clue.detail, color = PanelText, fontSize = 14.sp)
                clue.figureQuote?.let { quote ->
                    Spacer(Modifier.size(10.dp))
                    Text(
                        "\u201C$quote\u201D",
                        color = PanelText.copy(alpha = 0.75f),
                        fontSize = 13.sp,
                    )
                }
                Spacer(Modifier.size(14.dp))
                Button(onClick = { selectedClue = null }) {
                    Text("Step back", color = PanelText)
                }
            }
        }

        // Guess panel.
        if (!guessed) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(bottom = 32.dp, start = 32.dp, end = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    "Who is inside this room?",
                    color = PanelText,
                    fontSize = 16.sp,
                )
                Spacer(Modifier.size(10.dp))
                scene.answerOptions.chunked(2).forEach { rowOptions ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        rowOptions.forEach { option ->
                            Button(
                                onClick = {
                                    guessed = true
                                    guessResult = if (option.equals(scene.targetName, true)) {
                                        "Correct — it was ${scene.targetName}."
                                    } else {
                                        "Not quite. The room keeps its secret."
                                    }
                                },
                            ) { Text(option, color = PanelText, fontSize = 13.sp) }
                        }
                    }
                    Spacer(Modifier.size(8.dp))
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(PanelBackground)
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    guessResult ?: "",
                    color = if (guessResult?.startsWith("Correct") == true) Accent else PanelText,
                    fontSize = 15.sp,
                )
                Spacer(Modifier.size(8.dp))
                Text(scene.ambientText, color = PanelText.copy(alpha = 0.7f), fontSize = 12.sp)
            }
        }
    }
}
