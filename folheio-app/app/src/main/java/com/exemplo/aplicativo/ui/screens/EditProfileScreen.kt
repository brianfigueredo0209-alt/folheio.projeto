package com.exemplo.aplicativo.ui.screens

import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.exemplo.aplicativo.data.BookStore
import com.exemplo.aplicativo.ui.components.OutlinePillButton
import com.exemplo.aplicativo.ui.components.PillButton
import com.exemplo.aplicativo.ui.components.ProfileDraft
import com.exemplo.aplicativo.ui.components.ProfileFormFields
import com.exemplo.aplicativo.ui.components.ScreenTitle
import com.exemplo.aplicativo.ui.components.rememberProfileDraft
import com.exemplo.aplicativo.ui.theme.CreamBackground
import com.exemplo.aplicativo.ui.theme.DarkBrown
import com.exemplo.aplicativo.ui.theme.Terracotta
import com.exemplo.aplicativo.ui.theme.TerracottaLight

/** Editar perfil completo: já vem preenchido com seus dados atuais */
@Composable
fun EditProfileScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val draft = rememberProfileDraft {
        ProfileDraft(
            name = BookStore.userName, birth = BookStore.userBirth, gender = BookStore.userGender,
            state = BookStore.userState, city = BookStore.userCity, phone = BookStore.userPhone,
            email = BookStore.userEmail, photo = BookStore.userPhotoUri, bio = BookStore.userBio
        )
    }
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
        ScreenTitle("Editar perfil", "Atualize suas informações e sua foto.", underline = true)
        Spacer(Modifier.height(24.dp))

        ProfileFormFields(draft)

        error?.let {
            Spacer(Modifier.height(12.dp))
            Box(Modifier.fillMaxWidth().background(TerracottaLight, RoundedCornerShape(10.dp)).padding(10.dp)) {
                Text(it, color = Terracotta, style = MaterialTheme.typography.bodySmall)
            }
        }

        Spacer(Modifier.height(24.dp))
        PillButton("SALVAR", color = Terracotta, onClick = {
            error = draft.validate()
            if (error == null) {
                BookStore.saveProfile(
                    draft.name, draft.birth, draft.gender, draft.state, draft.city,
                    draft.phone, draft.email, draft.photo, draft.bio
                )
                Toast.makeText(context, "Perfil atualizado ✨", Toast.LENGTH_SHORT).show()
                onBack()
            }
        })
        Spacer(Modifier.height(12.dp))
        OutlinePillButton("CANCELAR", onClick = onBack)
        Spacer(Modifier.height(24.dp))
    }
}
