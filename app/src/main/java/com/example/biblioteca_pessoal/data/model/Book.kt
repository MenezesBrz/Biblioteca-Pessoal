package com.example.biblioteca_pessoal.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class ReadingStatus(val label: String) {
    WANT("Quero ler"), READING("Em andamento"), READ("Lido")
}

@Entity(tableName = "books")
data class Book(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val author: String,
    val year: String = "",
    val status: ReadingStatus = ReadingStatus.WANT,
    val genre: String = "",
    val publisher: String = "",
    val language: String = "",
    val description: String = "",
    val coverPath: String? = null,
    val favorite: Boolean = false
)
