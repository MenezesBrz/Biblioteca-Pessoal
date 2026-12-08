package com.example.biblioteca_pessoal.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.biblioteca_pessoal.data.model.Book
import com.example.biblioteca_pessoal.data.model.ReadingStatus
import com.example.biblioteca_pessoal.ui.components.Cover
import com.example.biblioteca_pessoal.ui.components.DropdownField
import com.example.biblioteca_pessoal.ui.components.LabeledField
import com.example.biblioteca_pessoal.ui.theme.Pill
import com.example.biblioteca_pessoal.ui.theme.Wine
import com.example.biblioteca_pessoal.ui.viewmodel.BookViewModel
import kotlinx.coroutines.launch

private val genres = listOf("Fantasia", "Ficção científica", "Romance", "Suspense", "Terror", "Biografia", "História", "Autoajuda", "Infantil", "Outro")
private val languages = listOf("Português", "Inglês", "Espanhol", "Francês", "Outro")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormScreen(vm: BookViewModel, id: Long, onDone: () -> Unit) {
    var original by remember { mutableStateOf<Book?>(null) }
    var title by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }
    var status by remember { mutableStateOf<ReadingStatus?>(null) }
    var genre by remember { mutableStateOf("") }
    var publisher by remember { mutableStateOf("") }
    var language by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var coverPath by remember { mutableStateOf<String?>(null) }
    var tried by remember { mutableStateOf(false) }
    var chooseCover by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch { coverPath = vm.saveCover(uri) }
    }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp ->
        if (bmp != null) scope.launch { coverPath = vm.saveCover(bmp) }
    }

    LaunchedEffect(id) {
        if (id != -1L) vm.get(id)?.let {
            original = it; title = it.title; author = it.author; year = it.year
            status = it.status; genre = it.genre; publisher = it.publisher
            language = it.language; description = it.description; coverPath = it.coverPath
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(if (id == -1L) "Adicionar livro" else "Editar livro", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onDone) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar") }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Wine, titleContentColor = Color.White, navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            Modifier.padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                Modifier.fillMaxWidth().height(170.dp)
                    .drawBehind {
                        drawRoundRect(
                            color = Wine, cornerRadius = CornerRadius(12.dp.toPx()),
                            style = Stroke(width = 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f)))
                        )
                    }
                    .clip(RoundedCornerShape(12.dp)).clickable { chooseCover = true },
                contentAlignment = Alignment.Center
            ) {
                if (coverPath != null) {
                    Cover(coverPath, Modifier.fillMaxHeight().width(120.dp).padding(8.dp))
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, tint = Wine, modifier = Modifier.size(48.dp))
                        Text("Adicionar capa", fontSize = 13.sp)
                        Text("(tirar foto ou escolher)", fontSize = 12.sp, textAlign = TextAlign.Center)
                    }
                }
            }

            LabeledField("Título", title, "Digite o título do livro", tried) { title = it }
            LabeledField("Autor", author, "Digite o nome do autor", tried) { author = it }
            LabeledField("Ano de publicação", year, "Ex: 1937", tried, keyboard = KeyboardType.Number) { year = it }
            DropdownField("Status", status?.label ?: "", "Selecione o status", ReadingStatus.entries.map { it.label }, tried) { label ->
                status = ReadingStatus.entries.first { it.label == label }
            }
            DropdownField("Gênero", genre, "Selecione o gênero", genres, tried) { genre = it }
            LabeledField("Editor", publisher, "Digite o nome do editor", tried) { publisher = it }
            DropdownField("Idioma", language, "Selecione o idioma", languages, tried) { language = it }
            LabeledField("Sobre o livro", description, "Resumo ou anotações (opcional)", tried, required = false, lines = 3) { description = it }

            Button(
                onClick = {
                    tried = true
                    val ok = listOf(title, author, year, genre, publisher, language).all { it.isNotBlank() } && status != null
                    if (ok) {
                        vm.save(
                            Book(
                                id = original?.id ?: 0, title = title.trim(), author = author.trim(), year = year.trim(),
                                status = status!!, genre = genre, publisher = publisher.trim(), language = language,
                                description = description.trim(), coverPath = coverPath,
                                favorite = original?.favorite ?: false
                            )
                        )
                        onDone()
                    }
                },
                shape = Pill, modifier = Modifier.align(Alignment.CenterHorizontally).fillMaxWidth(0.6f)
            ) { Text("Salvar") }
        }
    }

    if (chooseCover) {
        AlertDialog(
            onDismissRequest = { chooseCover = false },
            title = { Text("Adicionar capa") },
            text = { Text("Tire uma foto ou escolha uma imagem da galeria.") },
            confirmButton = {
                TextButton(onClick = { chooseCover = false; camera.launch(null) }) { Text("Tirar foto") }
            },
            dismissButton = {
                TextButton(onClick = {
                    chooseCover = false
                    gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) { Text("Escolher da galeria") }
            }
        )
    }
}
