package com.example.biblioteca_pessoal.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.biblioteca_pessoal.data.model.ReadingStatus
import com.example.biblioteca_pessoal.ui.theme.LidoGreen
import com.example.biblioteca_pessoal.ui.theme.Pill
import com.example.biblioteca_pessoal.ui.theme.Slate
import com.example.biblioteca_pessoal.ui.theme.SlateText
import com.example.biblioteca_pessoal.ui.theme.Wine
import java.io.File

@Composable
fun StatusPill(status: ReadingStatus) {
    val (bg, fg) = when (status) {
        ReadingStatus.READING -> Wine to Color.White
        ReadingStatus.READ -> LidoGreen to Color(0xFF2B4A0F)
        ReadingStatus.WANT -> Slate to SlateText
    }
    Surface(color = bg, contentColor = fg, shape = Pill) {
        Text(
            status.label,
            Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium
        )
    }
}

@Composable
fun Cover(path: String?, modifier: Modifier = Modifier) {
    Box(modifier.clip(RoundedCornerShape(10.dp)).background(Slate), contentAlignment = Alignment.Center) {
        if (path != null) {
            AsyncImage(
                model = File(path), contentDescription = "Capa do livro",
                contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = Color.White)
        }
    }
}

@Composable
fun LabeledField(
    label: String, value: String, hint: String, showError: Boolean,
    required: Boolean = true, lines: Int = 1,
    keyboard: KeyboardType = KeyboardType.Text, onChange: (String) -> Unit
) {
    Column {
        Text(if (required) "$label *" else label, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        OutlinedTextField(
            value = value, onValueChange = onChange,
            placeholder = { Text(hint) },
            isError = showError && required && value.isBlank(),
            singleLine = lines == 1, minLines = lines,
            keyboardOptions = KeyboardOptions(keyboardType = keyboard),
            shape = if (lines == 1) Pill else RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownField(
    label: String, value: String, hint: String, options: List<String>,
    showError: Boolean, onSelect: (String) -> Unit
) {
    var open by remember { mutableStateOf(false) }
    Column {
        Text("$label *", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        ExposedDropdownMenuBox(expanded = open, onExpandedChange = { open = it }) {
            OutlinedTextField(
                value = value, onValueChange = {}, readOnly = true,
                placeholder = { Text(hint) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = open) },
                isError = showError && value.isBlank(),
                shape = Pill,
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                options.forEach { option ->
                    DropdownMenuItem(text = { Text(option) }, onClick = { onSelect(option); open = false })
                }
            }
        }
    }
}
