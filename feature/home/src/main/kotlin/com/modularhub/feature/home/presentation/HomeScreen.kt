package com.modularhub.feature.home.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.modularhub.core.designsystem.component.ModularButton
import com.modularhub.core.designsystem.component.ModularCard
import com.modularhub.core.designsystem.component.ModularTopBar

@Composable
fun HomeScreen(
    onOpenArticles: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        ModularTopBar(title = "ModularHub")
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("Welcome back", style = MaterialTheme.typography.headlineMedium)
            Text("A deliberately small knowledge app built to make architecture visible.")
            ModularCard {
                Text("Recent article", style = MaterialTheme.typography.titleLarge)
                Text("Designing module boundaries that scale with your team")
                ModularButton(
                    text = "Browse articles",
                    onClick = onOpenArticles,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            ModularButton("Open bookmarks", onOpenBookmarks, Modifier.fillMaxWidth())
            ModularButton("Open settings", onOpenSettings, Modifier.fillMaxWidth())
        }
    }
}
