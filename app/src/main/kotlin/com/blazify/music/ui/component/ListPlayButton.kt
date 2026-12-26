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
 * The big round button under the cover of a playlist or an album. While the
 * list plays it shows Pause, and after a pause it carries on from the same
 * place; otherwise it starts the list through [onPlay].
 *
 * [title] is the name [onPlay] gives the queue. A song of the list that was
 * started from somewhere else leaves Play here: only the list's own queue counts.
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
    val playbackState by playerConnection.playbackState.collectAsStateWithLifecycle()
    val queueTitle by playerConnection.queueTitle.collectAsStateWithLifecycle()
    val mediaMetadata by playerConnection.mediaMetadata.collectAsStateWithLifecycle()
    // The queue keeps this list's name after its songs run out and similar ones
    // carry on, so the name alone would leave Pause here while a song that is
    // not in the list plays.
    val hasCurrentSong = remember(songIds, mediaMetadata) { songIds.any { it == mediaMetadata?.id } }
    // A list that played to its end has nothing to resume: Play starts it again.
    val isCurrentQueue = queueTitle == title && hasCurrentSong && playbackState != Player.STATE_ENDED
    val showPause = isCurrentQueue && isPlaying

    Surface(
        onClick = { if (isCurrentQueue) playerConnection.togglePlayPause() else onPlay() },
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
