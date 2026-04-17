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

    val catFacts = mutableListOf<CatFactItem>()

    var isLoading = false
    var errorMessage = ""

    fun fetchCatFact() {
        isLoading = true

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
