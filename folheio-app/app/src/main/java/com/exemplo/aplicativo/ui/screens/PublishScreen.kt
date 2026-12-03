package com.exemplo.aplicativo.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.exemplo.aplicativo.data.BookStore
import com.exemplo.aplicativo.ui.components.FolheioField
import com.exemplo.aplicativo.ui.components.PillButton
import com.exemplo.aplicativo.ui.components.ScreenTitle
import com.exemplo.aplicativo.ui.theme.BorderColor
import com.exemplo.aplicativo.ui.theme.CardWhite
import com.exemplo.aplicativo.ui.theme.CreamBackground
import com.exemplo.aplicativo.ui.theme.DarkBrown
import com.exemplo.aplicativo.ui.theme.LightGray
import com.exemplo.aplicativo.ui.theme.Terracotta
import com.exemplo.aplicativo.ui.theme.TerracottaLight
import com.exemplo.aplicativo.ui.theme.TextSecondary

@Composable
fun PublishScreen(onPublished: () -> Unit) {
    val context = LocalContext.current
    var coverUri by rememberSaveable { mutableStateOf<String?>(null) }
    var title by rememberSaveable { mutableStateOf("") }
    var author by rememberSaveable { mutableStateOf("") }
    var genre by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var wants by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }

    // Abre a galeria do celular para escolher a foto da capa
    val pickPhoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) coverUri = uri.toString()
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        ScreenTitle("Publicar livro", "Adicione um livro que você quer trocar.")
        Spacer(Modifier.height(20.dp))

        Text("Foto / capa do livro", style = MaterialTheme.typography.labelMedium, color = DarkBrown)
        Spacer(Modifier.height(6.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(LightGray)
                .border(1.dp, BorderColor, RoundedCornerShape(14.dp))
                .clickable {
                    pickPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
            contentAlignment = Alignment.Center
        ) {
            if (coverUri != null) {
                AsyncImage(
                    model = coverUri,
                    contentDescription = "Capa escolhida",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = null, tint = TextSecondary)
                    Spacer(Modifier.height(6.dp))
                    Text("Adicionar foto", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        FolheioField("Título", title, { title = it }, placeholder = "Ex.: Mar Aberto")
        Spacer(Modifier.height(14.dp))
        FolheioField("Autor", author, { author = it }, placeholder = "Ex.: Helena Prado")
        Spacer(Modifier.height(14.dp))
        FolheioField("Gênero", genre, { genre = it }, placeholder = "Romance, ficção, poesia...")
        Spacer(Modifier.height(14.dp))

        Spacer(Modifier.height(14.dp))
        FolheioField("Descrição", description, { description = it }, placeholder = "Conte como está o livro", minLines = 3)
        Spacer(Modifier.height(14.dp))
        FolheioField("O que deseja em troca?", wants, { wants = it }, placeholder = "Um gênero, autor ou livro")

        error?.let {
            Spacer(Modifier.height(10.dp))
            Box(
                Modifier.fillMaxWidth().background(TerracottaLight, RoundedCornerShape(10.dp)).padding(10.dp)
            ) { Text(it, color = Terracotta, style = MaterialTheme.typography.bodySmall) }
        }

        Spacer(Modifier.height(24.dp))
        PillButton("PUBLICAR", color = Terracotta, onClick = {
            if (title.isBlank() || author.isBlank()) {
                error = "Preencha pelo menos o título e o autor."
            } else {
                BookStore.publish(title.trim(), author.trim(), genre.trim(), description.trim(), wants.trim(), coverUri)
                Toast.makeText(context, "Livro publicado! 🎉", Toast.LENGTH_SHORT).show()
                // limpa o formulário para o próximo
                coverUri = null; title = ""; author = ""; genre = ""
                description = ""; wants = ""; error = null
                onPublished()
            }
        })
        Spacer(Modifier.height(16.dp))
    }
}
