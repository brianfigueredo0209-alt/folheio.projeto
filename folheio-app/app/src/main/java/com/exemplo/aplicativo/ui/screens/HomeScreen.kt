package com.exemplo.aplicativo.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.exemplo.aplicativo.data.Book
import com.exemplo.aplicativo.data.BookStore
import com.exemplo.aplicativo.ui.components.BookCover
import com.exemplo.aplicativo.ui.components.EmptyHint
import com.exemplo.aplicativo.ui.components.FolheioField
import com.exemplo.aplicativo.ui.components.FolheioLogo
import com.exemplo.aplicativo.ui.theme.BorderColor
import com.exemplo.aplicativo.ui.theme.CardWhite
import com.exemplo.aplicativo.ui.theme.CreamBackground
import com.exemplo.aplicativo.ui.theme.DarkBrown
import com.exemplo.aplicativo.ui.theme.Terracotta
import com.exemplo.aplicativo.ui.theme.TerracottaLight
import com.exemplo.aplicativo.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    onBookClick: (Int) -> Unit,
    focusSearch: Boolean = false
) {
    val context = LocalContext.current
    var query by rememberSaveable { mutableStateOf("") }
    val focus = remember { FocusRequester() }

    // Aba "Buscar" já abre com o teclado no campo de busca
    LaunchedEffect(focusSearch) { if (focusSearch) focus.requestFocus() }

    // Tocar em qualquer livro abre a tela do livro
    val clickBook: (Book) -> Unit = { book -> onBookClick(book.id) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        // Cabeçalho: só o logo
        FolheioLogo()

        if (BookStore.apiConectada == false) {
            Spacer(Modifier.height(8.dp))
            Text(
                "Sem conexão com a API. Toque para tentar de novo.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                modifier = Modifier.clickable { BookStore.sincronizarComApi() }
            )
        }

        Spacer(Modifier.height(16.dp))

        FolheioField(
            label = "",
            value = query,
            onValueChange = { query = it },
            placeholder = "Buscar livros...",
            fieldModifier = Modifier.focusRequester(focus),
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = TextSecondary) },
            trailingIcon = if (query.isNotEmpty()) {
                { IconButton(onClick = { query = "" }) { Icon(Icons.Filled.Close, "Limpar", tint = TextSecondary) } }
            } else null
        )

        if (query.isNotBlank()) {
            // ---- Resultado da busca ----
            val q = query.trim().lowercase()
            val results = BookStore.books.filter {
                it.title.lowercase().contains(q) || it.author.lowercase().contains(q) || it.genre.lowercase().contains(q)
            }
            Spacer(Modifier.height(20.dp))
            Text("Resultados (${results.size})", style = MaterialTheme.typography.titleLarge, color = DarkBrown)
            Spacer(Modifier.height(8.dp))
            if (results.isEmpty()) EmptyHint("Nenhum livro encontrado 😕")
            results.forEach { book ->
                SearchResultRow(book) { clickBook(book) }
                Spacer(Modifier.height(10.dp))
            }
        } else {
            // ---- Tela inicial normal ----
            Spacer(Modifier.height(32.dp))
            Text("Livros disponíveis para troca", style = MaterialTheme.typography.titleLarge, color = DarkBrown)
            Spacer(Modifier.height(14.dp))
            BookRow(BookStore.books.filter { !it.recommended }, clickBook)

            Spacer(Modifier.height(36.dp))
            Text("Recomendados", style = MaterialTheme.typography.titleLarge, color = DarkBrown)
            Spacer(Modifier.height(14.dp))
            BookRow(BookStore.books.filter { it.recommended }, clickBook)
            Spacer(Modifier.height(16.dp))
        }
    }
}

/** Fileira com rolagem horizontal: arraste para o lado para ver mais livros */
@Composable
private fun BookRow(books: List<Book>, onClick: (Book) -> Unit) {
    if (books.isEmpty()) {
        EmptyHint("Nenhum livro por aqui ainda")
        return
    }
    LazyRow(
        contentPadding = PaddingValues(end = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(books, key = { it.id }) { book ->
            BookCard(book, Modifier.width(144.dp)) { onClick(book) }
        }
    }
}

/** Cartão do livro, limpo: capa em destaque, coração discreto, título em serifa e autor */
@Composable
fun BookCard(book: Book, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val isFav = book.id in BookStore.favorites
    Column(modifier.clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick)) {
        Box {
            BookCover(book, Modifier.fillMaxWidth().aspectRatio(0.68f))
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(28.dp)
                    .background(CardWhite.copy(alpha = 0.92f), CircleShape)
                    .clickable { BookStore.toggleFavorite(book.id) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (isFav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Favoritar",
                    tint = Terracotta,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            book.title,
            style = MaterialTheme.typography.titleSmall.copy(fontSize = 16.sp, lineHeight = 20.sp),
            color = DarkBrown, maxLines = 2, overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(2.dp))
        Text(
            if (BookStore.isMine(book)) "Seu livro" else book.author,
            style = MaterialTheme.typography.bodySmall,
            color = if (BookStore.isMine(book)) Terracotta else TextSecondary,
            maxLines = 1, overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SearchResultRow(book: Book, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(CardWhite, RoundedCornerShape(14.dp))
            .border(1.dp, BorderColor, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BookCover(book, Modifier.width(56.dp).height(76.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(book.title, style = MaterialTheme.typography.titleSmall, color = DarkBrown)
            Text("${book.author} · ${book.genre}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
    }
}
