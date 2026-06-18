package com.modularhub.feature.settings.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.modularhub.core.designsystem.component.ModularCard
import com.modularhub.core.designsystem.component.ModularLoadingState
import com.modularhub.core.designsystem.component.ModularTopBar

@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onDarkModeChanged: (Boolean) -> Unit,
    onDynamicColorChanged: (Boolean) -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        ModularTopBar(title = "Settings")

        if (uiState.isLoading) {
            ModularLoadingState(
                message = "Loading settings…",
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )
            return@Column
        }

        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            uiState.errorMessage?.let { message ->
                ModularCard {
                    Text(message, color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = onDismissError) { Text("Dismiss") }
                }
            }

            ModularCard {
                Text("Appearance", style = MaterialTheme.typography.titleLarge)
                SettingRow(
                    label = "Dark mode",
                    description = "Use the dark ModularHub color scheme.",
                    checked = uiState.darkMode,
                    onCheckedChange = onDarkModeChanged,
                    enabled = !uiState.isUpdatingDarkMode,
                    testTag = "dark-mode-toggle",
                )
                SettingRow(
                    label = "Dynamic color",
                    description = "Use wallpaper colors on Android 12 and newer.",
                    checked = uiState.dynamicColor,
                    onCheckedChange = onDynamicColorChanged,
                    enabled = !uiState.isUpdatingDynamicColor,
                    testTag = "dynamic-color-toggle",
                )
            }

            ModularCard {
                Text("About", style = MaterialTheme.typography.titleLarge)
                Text("ModularHub · Android architecture showcase")
                Text(
                    "Settings are persisted with Preferences DataStore.",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@Composable
private fun SettingRow(
    label: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean,
    testTag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            Text(description, style = MaterialTheme.typography.bodySmall)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            modifier = Modifier.testTag(testTag),
        )
    }
}
