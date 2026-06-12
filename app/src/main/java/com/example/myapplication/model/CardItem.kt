package com.example.myapplication.model

import com.example.myapplication.repository.Quest

data class CardItem(
    val name: String,
    val message: String,
    val location: String,
    val targetText: String = "",
    val time: String,
    val quest: Quest? = null,
    val userA: User? = null,
    val userB: User? = null,
    val hobby: Hobby? = null,
    val progressA: Double = 0.0,
    val progressB: Double = 0.0
)
