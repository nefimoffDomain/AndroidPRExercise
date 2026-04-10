package com.example.catfact.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.catfact.model.CatFactItem
import com.example.catfact.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CatFactViewModel : ViewModel() {

    // BAD: Using a plain mutable list instead of State/StateFlow — UI won't recompose on changes
    val catFacts = mutableListOf<CatFactItem>()

    var isLoading = false
    var errorMessage = ""

    fun fetchCatFact() {
        isLoading = true

        // BAD: Two separate, independent network calls with no coordination.
        // This is the race condition: if the image arrives before the fact (or vice versa),
        // the item is added to the list at the point whichever coroutine finishes second,
        // but both coroutines write to `pendingFact` / `pendingImageUrl` which are shared
        // mutable vars with no synchronisation — the final item may pair a fact from one
        // fetch with an image from a completely different fetch when the button is tapped
        // multiple times rapidly.
        var pendingFact = ""
        var pendingImageUrl = ""

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitClient.catFactApi.getFact()
                pendingFact = response.fact

                if (pendingImageUrl.isNotEmpty()) {
                    val item = CatFactItem(fact = pendingFact, imageUrl = pendingImageUrl)
                    catFacts.add(item)
                    isLoading = false
                }
            } catch (e: Exception) {
                Log.e("CatFactViewModel", e.toString())
                errorMessage = e.toString()
                isLoading = false
            }
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                // BAD: Constructing the URL with a random query param using Math.random()
                // to try to bust the cache, instead of using OkHttp cache-control headers.
                // Also exposes a subtle bug — System.currentTimeMillis() would be marginally
                // better but neither is idiomatic.
                val imageUrl = "https://cataas.com/cat?v=${(Math.random() * 100000).toInt()}"
                pendingImageUrl = imageUrl

                if (pendingFact.isNotEmpty()) {
                    val item = CatFactItem(fact = pendingFact, imageUrl = pendingImageUrl)
                    catFacts.add(item)
                    isLoading = false
                }
            } catch (e: Exception) {
                Log.e("CatFactViewModel", e.toString())
                errorMessage = e.toString()
                isLoading = false
            }
        }
    }
}
