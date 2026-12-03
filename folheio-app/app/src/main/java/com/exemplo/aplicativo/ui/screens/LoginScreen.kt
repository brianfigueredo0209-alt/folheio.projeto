package com.exemplo.aplicativo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.exemplo.aplicativo.data.BookStore
import com.exemplo.aplicativo.ui.components.FolheioField
import com.exemplo.aplicativo.ui.components.FolheioLogo
import com.exemplo.aplicativo.ui.components.OutlinePillButton
import com.exemplo.aplicativo.ui.components.PillButton
import com.exemplo.aplicativo.ui.theme.CreamBackground
import com.exemplo.aplicativo.ui.theme.DarkBrown
import com.exemplo.aplicativo.ui.theme.Terracotta
import com.exemplo.aplicativo.ui.theme.TextSecondary

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onForgotPassword: () -> Unit,
    onCreateAccount: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    fun submit() {
        error = when {
            !email.contains("@") -> "Digite um e-mail válido."
            password.length < 4 -> "A senha precisa ter pelo menos 4 caracteres."
            else -> null
        }
        if (error == null) {
            if (BookStore.userEmail.isBlank()) BookStore.userEmail = email.trim()
            if (BookStore.userName.isBlank()) BookStore.userName = email.trim().substringBefore("@")
            onLoginSuccess()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 32.dp, vertical = 48.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(Modifier.height(48.dp))
        FolheioLogo(size = 28)
        Spacer(Modifier.height(8.dp))
        Text(
            "Troque livros, descubra histórias.",
            style = MaterialTheme.typography.titleMedium,
            fontStyle = FontStyle.Italic,
            color = TextSecondary
        )

        Spacer(Modifier.height(40.dp))

        FolheioField(
            "E-mail", email, { email = it },
            placeholder = "voce@email.com",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )
        Spacer(Modifier.height(16.dp))
        FolheioField(
            "Senha", password, { password = it },
            placeholder = "••••••",
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = {
                IconButton(onClick = { showPassword = !showPassword }) {
                    Icon(
                        if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = "Mostrar senha",
                        tint = TextSecondary
                    )
                }
            }
        )

        error?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = Terracotta, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(Modifier.height(28.dp))

        // Botão escuro, como no protótipo
        PillButton("ENTRAR", onClick = { submit() }, color = DarkBrown)

        TextButton(
            onClick = onForgotPassword,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) { Text("Esqueci a senha", color = TextSecondary, style = MaterialTheme.typography.bodySmall) }

        Spacer(Modifier.height(24.dp))

        OutlinePillButton("CRIAR CONTA", onClick = onCreateAccount)
    }
}
