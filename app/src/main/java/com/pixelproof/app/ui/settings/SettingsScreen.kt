package com.pixelproof.app.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pixelproof.app.ui.theme.Line
import com.pixelproof.app.ui.theme.Lime
import com.pixelproof.app.ui.theme.Muted
import com.pixelproof.app.ui.theme.Panel
import com.pixelproof.app.ui.theme.Red

@Composable
fun SettingsScreen(
    onLoggedOut: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    var showPrivacy by remember { mutableStateOf(false) }
    var showClear by remember { mutableStateOf(false) }
    val cardShape = RoundedCornerShape(17.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 16.dp)
    ) {
        Text("Settings", fontSize = 27.sp, fontWeight = FontWeight.Bold)

        // Profile
        Row(
            modifier = Modifier
                .padding(vertical = 20.dp)
                .fillMaxWidth()
                .clip(cardShape)
                .background(Panel)
                .border(1.dp, Line, cardShape)
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier.size(42.dp).clip(CircleShape).background(Line),
                contentAlignment = Alignment.Center
            ) { Text(settings.userName.take(2).uppercase(), fontWeight = FontWeight.Bold) }
            Column {
                Text(settings.userName, fontWeight = FontWeight.Bold)
                Text(settings.email, color = Muted, fontSize = 12.sp)
            }
        }

        // Scan settings
        SettingsCard {
            SettingRow("Sensitivity", settings.sensitivity, onClick = viewModel::nextSensitivity) {
                Text("›", color = Muted)
            }
            HorizontalDivider(color = Line)
            SettingRow("Save scan history", "Keep results on this phone") {
                AppSwitch(settings.saveHistory, viewModel::setSaveHistory)
            }
            HorizontalDivider(color = Line)
            SettingRow("Delete uploads after scan", "Images are not kept on the server") {
                AppSwitch(settings.deleteUploads, viewModel::setDeleteUploads)
            }
            HorizontalDivider(color = Line)
            SettingRow("Notifications", "Tell me when a scan finishes") {
                AppSwitch(settings.notifications, viewModel::setNotifications)
            }
        }

        Spacer(Modifier.height(14.dp))

        // Data and privacy
        SettingsCard {
            SettingRow("Clear scan history", "Delete all saved results", onClick = { showClear = true }) {
                Text("›", color = Muted)
            }
            HorizontalDivider(color = Line)
            SettingRow("Privacy & terms", null, onClick = { showPrivacy = true }) {
                Text("›", color = Muted)
            }
        }

        Spacer(Modifier.height(14.dp))

        OutlinedButton(
            onClick = {
                viewModel.logout()
                onLoggedOut()
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) { Text("Log out", color = Red) }
    }

    if (showPrivacy) {
        AlertDialog(
            onDismissRequest = { showPrivacy = false },
            title = { Text("Privacy") },
            text = {
                Text(
                    "Your scan history stays on this phone. Images are sent to the " +
                        "PixelProof server only to be checked."
                )
            },
            confirmButton = { TextButton(onClick = { showPrivacy = false }) { Text("OK") } }
        )
    }

    if (showClear) {
        AlertDialog(
            onDismissRequest = { showClear = false },
            title = { Text("Clear history?") },
            text = { Text("All saved scan results will be deleted from this phone.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.clearHistory()
                    showClear = false
                }) { Text("Delete", color = Red) }
            },
            dismissButton = { TextButton(onClick = { showClear = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    val shape = RoundedCornerShape(17.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Panel)
            .border(1.dp, Line, shape)
    ) { content() }
}

@Composable
private fun SettingRow(
    title: String,
    subtitle: String?,
    onClick: (() -> Unit)? = null,
    trailing: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(15.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold)
            if (subtitle != null) Text(subtitle, color = Muted, fontSize = 12.sp)
        }
        trailing()
    }
}

@Composable
private fun AppSwitch(checked: Boolean, onChange: (Boolean) -> Unit) {
    Switch(
        checked = checked,
        onCheckedChange = onChange,
        colors = SwitchDefaults.colors(
            checkedThumbColor = Color.White,
            checkedTrackColor = Lime,
            checkedBorderColor = Color.Transparent,
            uncheckedThumbColor = Color.White,
            uncheckedTrackColor = Color(0xFF485360),
            uncheckedBorderColor = Color.Transparent
        )
    )
}
