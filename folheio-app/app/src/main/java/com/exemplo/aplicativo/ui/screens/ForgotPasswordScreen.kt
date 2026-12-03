package com.exemplo.aplicativo.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.exemplo.aplicativo.ui.components.FolheioField
import com.exemplo.aplicativo.ui.components.FolheioLogo
import com.exemplo.aplicativo.ui.components.OutlinePillButton
import com.exemplo.aplicativo.ui.components.PillButton
import com.exemplo.aplicativo.ui.theme.CreamBackground
import com.exemplo.aplicativo.ui.theme.DarkBrown
import com.exemplo.aplicativo.ui.theme.Terracotta
import com.exemplo.aplicativo.ui.theme.TextSecondary

/** Tela "Esqueci a senha": pede o e-mail e mostra a confirmação */
@Composable
fun ForgotPasswordScreen(onBack: () -> Unit) {
    var email by rememberSaveable { mutableStateOf("") }
    var sent by rememberSaveable { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }

    Column(
        Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = DarkBrown)
        }
        Spacer(Modifier.height(24.dp))
        FolheioLogo(size = 22)
        Spacer(Modifier.height(32.dp))

        if (!sent) {
            Text("Esqueci a senha", style = MaterialTheme.typography.headlineMedium, color = DarkBrown)
            Spacer(Modifier.height(8.dp))
            Text(
                "Digite o e-mail da sua conta e enviaremos um link para criar uma nova senha.",
                style = MaterialTheme.typography.bodyMedium, color = TextSecondary
            )
            Spacer(Modifier.height(28.dp))
            FolheioField(
                "E-mail", email, { email = it },
                placeholder = "voce@email.com",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )
            error?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = Terracotta, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(24.dp))
            PillButton("ENVIAR LINK", onClick = {
                if (email.contains("@") && email.contains(".")) {
                    error = null; sent = true
                } else error = "Digite um e-mail válido."
            })
        } else {
            Text("Confira seu e-mail", style = MaterialTheme.typography.headlineMedium, color = DarkBrown)
            Spacer(Modifier.height(8.dp))
            Text(
                "Enviamos um link de recuperação para ${email.trim()}. Pode levar alguns minutos para chegar.",
                style = MaterialTheme.typography.bodyMedium, color = TextSecondary
            )
            Spacer(Modifier.height(28.dp))
            PillButton("VOLTAR AO LOGIN", onClick = onBack)
            Spacer(Modifier.height(12.dp))
            OutlinePillButton("ENVIAR DE NOVO", onClick = { sent = false })
        }
    }
}
