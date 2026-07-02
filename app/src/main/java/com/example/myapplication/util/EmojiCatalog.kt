package com.example.myapplication.util

object EmojiCatalog {
    val all: List<String> = listOf(
        "💪", // 💪
        "🧘", // 🧘
        "📚", // 📚
        "🏃", // 🏃
        "💧", // 💧
        "🥗", // 🥗
        "🎵", // 🎵
        "💻", // 💻
        "🧹", // 🧹
        "🛌", // 🛌
        "🌱", // 🌱
        "📝"  // 📝
    )

    fun default(): String = all.first()
}
