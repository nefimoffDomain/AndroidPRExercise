package com.example.catfact.model

data class CatFact(
    val fact: String,
    val length: Int
)

data class CatFactItem(
    var fact: String,
    var imageUrl: String
)
