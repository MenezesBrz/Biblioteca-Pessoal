package com.example.biblioteca_pessoal.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.biblioteca_pessoal.data.database.AppDatabase
import com.example.biblioteca_pessoal.data.model.Book
import com.example.biblioteca_pessoal.data.model.ReadingStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

enum class Filter(val label: String) {
    ALL("Todos"), READ("Lidos"), READING("Em andamento"), FAV("Favoritos")
}

@OptIn(ExperimentalCoroutinesApi::class)
class BookViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).bookDao()

    val query = MutableStateFlow("")
    val filter = MutableStateFlow(Filter.ALL)

    val books: StateFlow<List<Book>> = combine(
        query.flatMapLatest { dao.search(it) }, filter
    ) { list, f ->
        when (f) {
            Filter.ALL -> list
            Filter.READ -> list.filter { it.status == ReadingStatus.READ }
            Filter.READING -> list.filter { it.status == ReadingStatus.READING }
            Filter.FAV -> list.filter { it.favorite }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun observe(id: Long): Flow<Book?> = dao.observe(id)
    suspend fun get(id: Long): Book? = dao.getById(id)
    fun save(book: Book) = viewModelScope.launch { dao.upsert(book) }
    fun delete(book: Book) = viewModelScope.launch { dao.delete(book) }

    private fun newCoverFile() =
        File(getApplication<Application>().filesDir, "capa_${System.currentTimeMillis()}.jpg")

    suspend fun saveCover(uri: Uri): String = withContext(Dispatchers.IO) {
        val file = newCoverFile()
        getApplication<Application>().contentResolver.openInputStream(uri)!!.use { input ->
            file.outputStream().use { out -> input.copyTo(out) }
        }
        file.absolutePath
    }

    suspend fun saveCover(bitmap: Bitmap): String = withContext(Dispatchers.IO) {
        val file = newCoverFile()
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }
        file.absolutePath
    }
}
