package dev.anilbeesetti.nextplayer.feature.player.state

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.media3.common.Player
import androidx.media3.common.listen
import androidx.media3.common.text.Cue
import androidx.media3.common.util.UnstableApi

@UnstableApi
@Composable
fun rememberCuesState(player: Player): CuesState {
    val cuesState = remember { CuesState(player) }
    LaunchedEffect(player) { cuesState.observe() }
    return cuesState
}

class CuesState(
    private val player: Player,
) {
    var cues: List<Cue> by mutableStateOf(emptyList())
        private set

    suspend fun observe() {
        cues = player.currentCues.cues
        player.listen { events ->
            if (events.contains(Player.EVENT_CUES) || events.contains(Player.EVENT_POSITION_DISCONTINUITY)) {
                val newCues = player.currentCues.cues
                var updateCues = false
                if (newCues.size != cues.size) {
                    updateCues = true
                } else {
                    for (i in newCues.indices) {
                        if (newCues[i] != cues[i]) {
                            updateCues = true
                            break
                        }
                    }
                }
                if (updateCues) {
                    cues = newCues
                }

            }
        }
    }
}
