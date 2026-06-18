package com.modularhub.feature.articles.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.modularhub.core.designsystem.component.ModularButton
import com.modularhub.core.designsystem.component.ModularCard
import com.modularhub.core.designsystem.component.ModularTextField
import com.modularhub.core.designsystem.component.ModularTopBar

@Composable
fun ArticlesScreen(
    onOpenArticle: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by remember { mutableStateOf("") }
    Column(modifier = modifier.fillMaxSize()) {
        ModularTopBar(title = "Articles")
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ModularTextField(
                value = query,
                onValueChange = { query = it },
                label = "Search articles (Phase 3)",
            )
            ModularCard {
                Text("Feature placeholder", style = MaterialTheme.typography.titleLarge)
                Text("Fake API data, StateFlow search, and loading/error states arrive in Phase 3.")
                ModularButton(
                    text = "Preview article details",
                    onClick = { onOpenArticle("module-boundaries") },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
