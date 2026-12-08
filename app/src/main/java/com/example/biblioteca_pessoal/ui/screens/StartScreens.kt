package com.example.biblioteca_pessoal.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.biblioteca_pessoal.ui.theme.Pill
import com.example.biblioteca_pessoal.ui.theme.Wine

@Composable
fun SplashScreen(onStart: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("BIBLIOTECA", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 46.sp, letterSpacing = (-1).sp)
        Text("PESSOAL", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 46.sp, letterSpacing = (-1).sp, color = Wine)
        Spacer(Modifier.height(24.dp))
        Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(150.dp), tint = Color(0xFF333333))
        Spacer(Modifier.height(24.dp))
        Text(
            "GRANDES HISTÓRIAS SEMPRE POR PERTO",
            fontFamily = FontFamily.Serif, fontSize = 20.sp, textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(32.dp))
        Button(
            onClick = onStart, shape = Pill, modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF333333))
        ) { Text("COMEÇAR") }
    }
}

@Composable
fun LoginScreen(onLogin: (lembrar: Boolean) -> Unit) {
    var user by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }
    var lembrar by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Color(0xFFEBD3D8), unfocusedContainerColor = Color(0xFFEBD3D8),
        focusedBorderColor = Wine, unfocusedBorderColor = Color.Transparent
    )

    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Faça seu login", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(
            "Acesse sua conta e continue explorando novas histórias",
            textAlign = TextAlign.Center, fontSize = 14.sp, modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
        )
        OutlinedTextField(
            value = user, onValueChange = { user = it }, singleLine = true,
            placeholder = { Text("E-mail ou nome de usuário") },
            leadingIcon = { Icon(Icons.Default.AccountCircle, contentDescription = null) },
            isError = error && user.isBlank(), shape = Pill, colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = pass, onValueChange = { pass = it }, singleLine = true,
            placeholder = { Text("Senha") },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
            trailingIcon = {
                IconButton(onClick = { showPass = !showPass }) {
                    Icon(
                        if (showPass) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = "Mostrar ou ocultar senha"
                    )
                }
            },
            visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            isError = error && pass.isBlank(), shape = Pill, colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = lembrar, onCheckedChange = { lembrar = it })
                Text("Lembrar de mim", fontSize = 13.sp)
            }
            TextButton(onClick = { }) {
                Text("Esqueceu sua senha?", fontSize = 13.sp, textDecoration = TextDecoration.Underline)
            }
        }
        Button(
            onClick = { if (user.isBlank() || pass.isBlank()) error = true else onLogin(lembrar) },
            shape = Pill, modifier = Modifier.fillMaxWidth()
        ) {
            Text("Entrar")
            Spacer(Modifier.width(8.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
        }
    }
}
