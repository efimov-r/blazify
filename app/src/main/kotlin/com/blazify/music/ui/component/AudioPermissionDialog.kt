/**
 * Blazify Project (C) 2026
 * Licensed under GPL-3.0 | See NOTICE for contributors
 */

package com.blazify.music.ui.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.blazify.music.R
import com.blazify.music.utils.LocalMusic

/**
 * Shown when Android will not ask for the audio permission any more.
 *
 * After a second refusal the system answers "denied" without showing anything,
 * so a tap on local music looked like a tap on nothing. The only way left to
 * grant it is the app's own page in the system settings, and this leads there.
 */
@Composable
fun AudioPermissionDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current

    DefaultDialog(
        onDismiss = onDismiss,
        title = { Text(stringResource(R.string.local_music)) },
        buttons = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(android.R.string.cancel))
            }
            TextButton(
                onClick = {
                    LocalMusic.openPermissionSettings(context)
                    onDismiss()
                },
            ) {
                Text(stringResource(R.string.update_allow_installs_button))
            }
        },
    ) {
        Text(
            text = stringResource(R.string.local_music_permission),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
