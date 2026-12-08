package com.example.biblioteca_pessoal.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.biblioteca_pessoal.ui.components.Cover
import com.example.biblioteca_pessoal.ui.components.StatusPill
import com.example.biblioteca_pessoal.ui.theme.Pill
import com.example.biblioteca_pessoal.ui.theme.Slate
import com.example.biblioteca_pessoal.ui.theme.SlateText
import com.example.biblioteca_pessoal.ui.theme.Wine
import com.example.biblioteca_pessoal.ui.viewmodel.BookViewModel
import com.example.biblioteca_pessoal.ui.viewmodel.Filter

@Composable
fun ListScreen(vm: BookViewModel, onAdd: () -> Unit, onOpen: (Long) -> Unit) {
    val books by vm.books.collectAsState()
    val query by vm.query.collectAsState()
    val filter by vm.filter.collectAsState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd, shape = CircleShape, containerColor = Wine, contentColor = Color.White) {
                Icon(Icons.Default.Add, contentDescription = "Adicionar livro")
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(horizontal = 16.dp)) {
            Text(
                "MINHA BIBLIOTECA", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
                fontSize = 22.sp, color = Wine,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(vertical = 16.dp)
            )
            TextField(
                value = query, onValueChange = { vm.query.value = it }, singleLine = true,
                placeholder = { Text("Buscar livro...") }, shape = Pill,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Slate, unfocusedContainerColor = Slate,
                    focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent
                ),
                modifier = Modifier.fillMaxWidth()
            )
            LazyRow(Modifier.padding(vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(Filter.entries) { f ->
                    FilterChip(
                        selected = filter == f, onClick = { vm.filter.value = f },
                        label = { Text(f.label) }, shape = Pill, border = null,
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Slate, labelColor = SlateText,
                            selectedContainerColor = Wine, selectedLabelColor = Color.White
                        )
                    )
                }
            }
            if (books.isEmpty()) {
                Text("Nenhum livro por aqui ainda. Toque no + para adicionar.", Modifier.padding(top = 16.dp))
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 88.dp)) {
                items(books, key = { it.id }) { b ->
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { onOpen(b.id) },
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Cover(b.coverPath, Modifier.size(width = 90.dp, height = 130.dp))
                        Column(Modifier.weight(1f).height(130.dp), verticalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text(b.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                Text(b.author.uppercase(), fontSize = 12.sp, color = Color.Gray)
                            }
                            StatusPill(b.status)
                        }
                        if (b.favorite) {
                            Icon(Icons.Default.Favorite, contentDescription = "Favorito", tint = Wine, modifier = Modifier.padding(top = 4.dp, end = 4.dp))
                        }
                    }
                }
            }
        }
    }
}
