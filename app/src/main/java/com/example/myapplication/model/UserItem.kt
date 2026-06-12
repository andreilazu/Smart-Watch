package com.example.myapplication.model

data class User(
    val id: String = "",
    val name: String = "",
    val age: Int = 0,
    val city: String = "",
    val hobbyIds: List<String> = emptyList(),
    val rejectedUserIds: List<String> = emptyList()
)
