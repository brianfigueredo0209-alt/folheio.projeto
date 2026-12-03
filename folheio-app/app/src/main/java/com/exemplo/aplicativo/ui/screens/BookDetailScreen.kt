package com.exemplo.aplicativo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.exemplo.aplicativo.data.BookStore
import com.exemplo.aplicativo.ui.components.BookCover
import com.exemplo.aplicativo.ui.components.PillButton
import com.exemplo.aplicativo.ui.theme.BorderColor
import com.exemplo.aplicativo.ui.theme.CardWhite
import com.exemplo.aplicativo.ui.theme.CreamBackground
import com.exemplo.aplicativo.ui.theme.DarkBrown
import com.exemplo.aplicativo.ui.theme.LightGray
import com.exemplo.aplicativo.ui.theme.Terracotta
import com.exemplo.aplicativo.ui.theme.TerracottaLight
import com.exemplo.aplicativo.ui.theme.TextSecondary

/** Tela do livro: capa, dados, o que o dono diz, perfil do dono e botão para o chat */
@Composable
fun BookDetailScreen(bookId: Int, onBack: () -> Unit, onChat: (Int) -> Unit) {
    val book = BookStore.book(bookId)
    // abrir a tela conta como "visualizado"
    LaunchedEffect(bookId) { BookStore.markViewed(bookId) }

    if (book == null) {
        Column(Modifier.fillMaxSize().background(CreamBackground).padding(20.dp)) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar", tint = DarkBrown) }
            Text("Livro não encontrado", color = TextSecondary)
        }
        return
    }
    val owner = BookStore.ownerInfo(book)
    val isFav = book.id in BookStore.favorites

    Column(
        Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar", tint = DarkBrown) }
            IconButton(onClick = { BookStore.toggleFavorite(book.id) }) {
                Icon(
                    if (isFav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Favoritar", tint = Terracotta
                )
            }
        }

        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            BookCover(book, Modifier.width(190.dp).aspectRatio(0.7f))
        }
        Spacer(Modifier.height(20.dp))

        Text(book.title, style = MaterialTheme.typography.headlineMedium, color = DarkBrown)
        Spacer(Modifier.height(2.dp))
        Text(book.author, style = MaterialTheme.typography.bodyLarge, color = TextSecondary)
        Spacer(Modifier.height(10.dp))
        Text(
            book.genre.uppercase(),
            style = MaterialTheme.typography.labelSmall, color = Terracotta,
            modifier = Modifier.background(TerracottaLight, RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 5.dp)
        )

        Spacer(Modifier.height(24.dp))
        SectionTitle("O que o dono diz")
        Box(
            Modifier.fillMaxWidth().background(CardWhite, RoundedCornerShape(14.dp)).border(1.dp, BorderColor, RoundedCornerShape(14.dp)).padding(16.dp)
        ) {
            Text(
                "“${book.description.ifBlank { "Sem descrição." }}”",
                style = MaterialTheme.typography.bodyMedium, fontStyle = FontStyle.Italic, color = DarkBrown
            )
        }

        Spacer(Modifier.height(20.dp))
        SectionTitle("Quer em troca")
        Row(
            Modifier.fillMaxWidth().background(CardWhite, RoundedCornerShape(14.dp)).border(1.dp, BorderColor, RoundedCornerShape(14.dp)).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.SwapHoriz, contentDescription = null, tint = Terracotta)
            Spacer(Modifier.width(12.dp))
            Text(book.wants, style = MaterialTheme.typography.bodyMedium, color = DarkBrown)
        }

        Spacer(Modifier.height(20.dp))
        SectionTitle("Quem publicou")
        Row(
            Modifier.fillMaxWidth().background(CardWhite, RoundedCornerShape(14.dp)).border(1.dp, BorderColor, RoundedCornerShape(14.dp)).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(52.dp).background(if (book.mine) Terracotta else LightGray, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    owner.name.take(1).uppercase().ifEmpty { "?" },
                    style = MaterialTheme.typography.titleLarge, color = if (book.mine) CardWhite else DarkBrown
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(owner.name.ifEmpty { "Você" }, style = MaterialTheme.typography.titleMedium, color = DarkBrown)
                if (owner.place.isNotBlank()) Text(owner.place, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Spacer(Modifier.height(4.dp))
                if (owner.rating != null) {
                    val full = owner.rating.toInt().coerceIn(0, 5)
                    Text(
                        "★".repeat(full) + "☆".repeat(5 - full) + "  " + String.format("%.1f", owner.rating) + " (${owner.reviews})",
                        color = Terracotta, fontSize = 14.sp
                    )
                } else {
                    Text("Sem avaliações ainda", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                Text("${owner.trades} trocas realizadas", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }

        Spacer(Modifier.height(28.dp))
        if (book.mine) {
            Text("Esse livro é seu 📚", color = TextSecondary, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.align(Alignment.CenterHorizontally))
        } else {
            PillButton("IR PARA O CHAT", color = Terracotta, onClick = { onChat(book.id) })
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, color = DarkBrown)
    Spacer(Modifier.height(8.dp))
}
