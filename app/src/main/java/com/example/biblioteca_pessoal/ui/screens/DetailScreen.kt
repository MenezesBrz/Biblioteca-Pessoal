package com.example.biblioteca_pessoal.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.biblioteca_pessoal.data.model.ReadingStatus
import com.example.biblioteca_pessoal.ui.components.Cover
import com.example.biblioteca_pessoal.ui.components.StatusPill
import com.example.biblioteca_pessoal.ui.theme.DarkHeader
import com.example.biblioteca_pessoal.ui.theme.Pill
import com.example.biblioteca_pessoal.ui.theme.Wine
import com.example.biblioteca_pessoal.ui.viewmodel.BookViewModel

@Composable
fun DetailScreen(vm: BookViewModel, id: Long, onBack: () -> Unit, onEdit: () -> Unit) {
    val book by vm.observe(id).collectAsState(initial = null)
    var confirmDelete by remember { mutableStateOf(false) }
    val b = book ?: return

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Box(Modifier.fillMaxWidth().background(DarkHeader).statusBarsPadding().height(250.dp)) {
            Cover(b.coverPath, Modifier.align(Alignment.Center).size(width = 150.dp, height = 210.dp))
            IconButton(onClick = onBack, modifier = Modifier.align(Alignment.TopStart)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = Color.White)
            }
            Row(Modifier.align(Alignment.TopEnd)) {
                IconButton(onClick = { vm.save(b.copy(favorite = !b.favorite)) }) {
                    Icon(
                        if (b.favorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favoritar", tint = Color.White
                    )
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Editar", tint = Color.White)
                }
            }
        }

        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(b.title, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 28.sp)
            Text(b.author, color = Color.Gray)
            StatusPill(b.status)
            Spacer(Modifier.height(4.dp))
            InfoRow(Icons.Default.CalendarMonth, "Ano de publicação", b.year)
            InfoRow(Icons.Default.Person, "Autor", b.author)
            InfoRow(Icons.Default.Category, "Gênero", b.genre)
            InfoRow(Icons.Default.Business, "Editor", b.publisher)
            InfoRow(Icons.Default.Language, "Idioma", b.language)

            if (b.description.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text("Sobre o livro", fontWeight = FontWeight.Bold)
                Text(b.description, fontSize = 14.sp)
            }

            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { vm.save(b.copy(status = ReadingStatus.READ)) },
                shape = Pill, modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Marcar como lido")
            }
            FilledTonalButton(
                onClick = { vm.save(b.copy(status = ReadingStatus.WANT)) },
                shape = Pill, modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.filledTonalButtonColors(containerColor = Color(0xFFE3D3D6), contentColor = Wine)
            ) {
                Icon(Icons.Default.Delete, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Remover da lista")
            }
            FilledTonalButton(
                onClick = { confirmDelete = true },
                shape = Pill, modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.filledTonalButtonColors(containerColor = Color(0xFFE3D3D6), contentColor = Wine)
            ) {
                Icon(Icons.Default.Delete, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Remover livro")
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Remover livro") },
            text = { Text("Isso exclui \"${b.title}\" da sua biblioteca. Quer continuar?") },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; vm.delete(b); onBack() }) { Text("Remover") }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun InfoRow(icon: ImageVector, label: String, value: String) {
    if (value.isBlank()) return
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(28.dp))
        Column {
            Text(label, fontSize = 12.sp, color = Color.Gray)
            Text(value, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
    }
}
