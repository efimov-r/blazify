/**
 * Blazify Project (C) 2026
 * Licensed under GPL-3.0 | See NOTICE for contributors
 */

package com.blazify.music.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.Player
import com.blazify.music.LocalPlayerConnection
import com.blazify.music.R

/**
 * Whether the player holds the queue that a list's own Play started, playing or
 * paused. [title] is the name that Play gives the queue: a song of the list that
 * was started from somewhere else does not count.
 *
 * The queue keeps the list's name after its songs run out and similar ones carry
 * on, so [hasCurrentSong] has to say whether the song on now belongs to the list.
 */
@Composable
fun isListInPlayer(
    title: String,
    hasCurrentSong: Boolean,
): Boolean {
    val playerConnection = LocalPlayerConnection.current ?: return false
    val playbackState by playerConnection.playbackState.collectAsStateWithLifecycle()
    val queueTitle by playerConnection.queueTitle.collectAsStateWithLifecycle()
    // A list that played to its end has nothing to resume: Play starts it again.
    return queueTitle == title && hasCurrentSong && playbackState != Player.STATE_ENDED
}

/**
 * The big round button under the cover of a playlist or an album. While the
 * list plays it shows Pause, and after a pause it carries on from the same
 * place; otherwise it starts the list through [onPlay], which has to name the
 * queue [title].
 */
@Composable
fun ListPlayButton(
    title: String,
    songIds: List<String>,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 72.dp,
    shadowElevation: Dp = 0.dp,
) {
    val playerConnection = LocalPlayerConnection.current ?: return
    val isPlaying by playerConnection.isEffectivelyPlaying.collectAsStateWithLifecycle()
    val mediaMetadata by playerConnection.mediaMetadata.collectAsStateWithLifecycle()
    val hasCurrentSong = remember(songIds, mediaMetadata) { songIds.any { it == mediaMetadata?.id } }
    val isInPlayer = isListInPlayer(title, hasCurrentSong)
    val showPause = isInPlayer && isPlaying

    Surface(
        onClick = { if (isInPlayer) playerConnection.togglePlayPause() else onPlay() },
        color = MaterialTheme.colorScheme.primary,
        shape = CircleShape,
        shadowElevation = shadowElevation,
        modifier = modifier.size(size),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Icon(
                painter = painterResource(if (showPause) R.drawable.pause else R.drawable.play),
                contentDescription = stringResource(if (showPause) R.string.pause else R.string.play),
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(32.dp),
            )
        }
    }
}
