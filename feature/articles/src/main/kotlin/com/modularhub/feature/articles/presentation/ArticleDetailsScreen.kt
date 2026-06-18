package com.modularhub.feature.articles.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.modularhub.core.designsystem.component.ModularButton
import com.modularhub.core.designsystem.component.ModularCard
import com.modularhub.core.designsystem.component.ModularTopBar

@Composable
fun ArticleDetailsScreen(
    articleId: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        ModularTopBar(
            title = "Article details",
            navigation = { TextButton(onClick = onBack) { Text("Back") } },
        )
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("Designing module boundaries", style = MaterialTheme.typography.headlineMedium)
            Text("Route argument: $articleId")
            ModularCard {
                Text("Details are owned by the articles feature. The app only supplies navigation callbacks.")
                ModularButton(
                    text = "Bookmark (Phase 4)",
                    onClick = {},
                    modifier = Modifier.fillMaxWidth(),
                    enabled = false,
                )
            }
        }
    }
}
