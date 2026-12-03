package com.exemplo.aplicativo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.exemplo.aplicativo.data.BookStore
import com.exemplo.aplicativo.ui.components.FolheioField
import com.exemplo.aplicativo.ui.components.PillButton
import com.exemplo.aplicativo.ui.components.ProfileDraft
import com.exemplo.aplicativo.ui.components.ProfileFormFields
import com.exemplo.aplicativo.ui.components.ScreenTitle
import com.exemplo.aplicativo.ui.components.rememberProfileDraft
import com.exemplo.aplicativo.ui.theme.CreamBackground
import com.exemplo.aplicativo.ui.theme.DarkBrown
import com.exemplo.aplicativo.ui.theme.Terracotta
import com.exemplo.aplicativo.ui.theme.TerracottaLight
import com.exemplo.aplicativo.ui.theme.TextSecondary

/** Criar conta: foto, dados pessoais, contato e senha */
@Composable
fun SignUpScreen(onBack: () -> Unit, onCreated: () -> Unit) {
    val draft = rememberProfileDraft { ProfileDraft() }
    var password by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }
    var showPassword by rememberSaveable { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }

    Column(
        Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = DarkBrown)
        }
        ScreenTitle("Criar conta", "Conte um pouco sobre você para começar a trocar livros.")
        Spacer(Modifier.height(24.dp))

        ProfileFormFields(draft)

        Spacer(Modifier.height(14.dp))
        FolheioField(
            "Senha", password, { password = it },
            placeholder = "Mínimo 6 caracteres",
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = {
                IconButton(onClick = { showPassword = !showPassword }) {
                    Icon(
                        if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = "Mostrar senha", tint = TextSecondary
                    )
                }
            }
        )
        Spacer(Modifier.height(14.dp))
        FolheioField(
            "Confirmar senha", confirm, { confirm = it },
            placeholder = "Repita a senha",
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )

        error?.let {
            Spacer(Modifier.height(12.dp))
            Box(Modifier.fillMaxWidth().background(TerracottaLight, RoundedCornerShape(10.dp)).padding(10.dp)) {
                Text(it, color = Terracotta, style = MaterialTheme.typography.bodySmall)
            }
        }

        Spacer(Modifier.height(24.dp))
        PillButton("CRIAR CONTA", onClick = {
            error = draft.validate() ?: when {
                password.length < 6 -> "A senha precisa ter pelo menos 6 caracteres."
                password != confirm -> "As senhas não são iguais."
                else -> null
            }
            if (error == null) {
                BookStore.register(
                    draft.name, draft.birth, draft.gender, draft.state, draft.city,
                    draft.phone, draft.email, draft.photo, draft.bio
                )
                onCreated()
            }
        })
        Spacer(Modifier.height(24.dp))
    }
}
