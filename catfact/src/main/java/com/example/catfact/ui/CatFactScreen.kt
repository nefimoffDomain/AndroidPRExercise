package com.example.catfact.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.catfact.model.CatFactItem
import com.example.catfact.viewmodel.CatFactViewModel

// BAD: The screen is reading plain mutable properties from the ViewModel directly.
// Because catFacts is a plain MutableList (not State/StateFlow), Compose will never
// know the list changed and the UI will NOT recompose when new items are added.
// A local `refreshTrigger` hack with remember/mutableStateOf is used to force a
// recompose, which is a red flag for reviewers.
@Composable
fun CatFactScreen(viewModel: CatFactViewModel = viewModel()) {

    // BAD: Hacky trigger to force recomposition since VM state isn't observable
    var refreshTrigger by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Cat Facts",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Button(
            onClick = {
                viewModel.fetchCatFact()
                // BAD: Artificial delay workaround — the dev added a postDelayed-style
                // hack via incrementing the trigger after the call, but this STILL won't
                // reliably recompose once the async work finishes because the recompose
                // happens immediately, before the coroutines complete.
                refreshTrigger++
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Fetch Cat Fact")
        }

        Spacer(modifier = Modifier.height(8.dp))

        // BAD: isLoading is a plain var on the ViewModel — this will always be false
        // when read here because Compose doesn't observe it.
        if (viewModel.isLoading) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        // BAD: errorMessage is a plain var — same problem, never observed
        if (viewModel.errorMessage.isNotEmpty()) {
            Text(text = viewModel.errorMessage, color = Color.Red)
        }

        // The refreshTrigger reference here forces recomposition of this lambda,
        // but catFacts is still the same list object, just mutated — so the items
        // argument won't actually change and Compose's diffing may not show new items.
        val trigger = refreshTrigger
        LazyColumn(
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // BAD: items(viewModel.catFacts) passes a MutableList directly — Compose
            // cannot track mutations to it. This is explicitly called out in the Compose
            // docs as something to avoid.
            items(viewModel.catFacts) { item ->
                CatFactListItem(item = item)
                Divider()
            }
        }
    }
}

@Composable
fun CatFactListItem(item: CatFactItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // BAD: No placeholder or error image specified for AsyncImage
        AsyncImage(
            model = item.imageUrl,
            contentDescription = null, // BAD: null content description — accessibility issue
            modifier = Modifier.size(80.dp),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.width(12.dp))

        // BAD: No maxLines / overflow handling — long facts will push content off screen
        Text(
            text = item.fact,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
