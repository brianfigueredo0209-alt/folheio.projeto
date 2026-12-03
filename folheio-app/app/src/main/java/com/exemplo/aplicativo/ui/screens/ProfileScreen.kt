package com.exemplo.aplicativo.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.exemplo.aplicativo.data.Book
import com.exemplo.aplicativo.data.BookStore
import com.exemplo.aplicativo.ui.components.BookCover
import com.exemplo.aplicativo.ui.components.EmptyHint
import com.exemplo.aplicativo.ui.components.FolheioField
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
fun ProfileScreen(
    onBack: () -> Unit,
    onPublish: () -> Unit,
    onEditProfile: () -> Unit,
    onPremium: () -> Unit,
    onOpenChat: (Int) -> Unit,
    onOpenBook: (Int) -> Unit,
    onLogout: () -> Unit
) {
    var openSection by rememberSaveable { mutableStateOf<String?>(null) } // qual item da lista está aberto
    var settings by rememberSaveable { mutableStateOf(false) }

    val myBooks = BookStore.myBooks()
    val favBooks = BookStore.favorites.mapNotNull { BookStore.book(it) }
    val viewedBooks = BookStore.viewed.mapNotNull { BookStore.book(it) }
    val tradeBooks = BookStore.conversations.mapNotNull { BookStore.book(it) }

    Column(
        Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = DarkBrown)
        }
        Box(Modifier.padding(start = 4.dp)) { ScreenTitle("Meu perfil", underline = true) }

        Spacer(Modifier.height(20.dp))

        // Avatar + nome
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier.size(92.dp).clip(CircleShape).background(LightGray).border(1.dp, BorderColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (BookStore.userPhotoUri.isNotEmpty()) {
                    AsyncImage(
                        BookStore.userPhotoUri, "Foto de perfil",
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(Icons.Outlined.PersonOutline, contentDescription = "Avatar", tint = TextSecondary, modifier = Modifier.size(44.dp))
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(BookStore.userName, style = MaterialTheme.typography.titleLarge, color = DarkBrown)
            if (BookStore.userCity.isNotBlank()) {
                Text(
                    listOf(BookStore.userCity, BookStore.userState).filter { it.isNotBlank() }.joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall, color = TextSecondary
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        // Contadores (mudam de verdade quando você publica ou conclui uma troca)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("Livros publicados", myBooks.size.toString(), Modifier.weight(1f))
            StatCard("Trocas realizadas", BookStore.tradesDone.toString(), Modifier.weight(1f))
        }

        Spacer(Modifier.height(16.dp))

        // Ações em formato de "pílula"
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ActionPill("Publicar", Icons.Filled.Add, filled = true, onClick = onPublish, modifier = Modifier.weight(1f))
            ActionPill("Editar perfil", Icons.Outlined.Edit, onClick = onEditProfile, modifier = Modifier.weight(1.2f))
            ActionPill("Ajustes", Icons.Outlined.Settings, onClick = { settings = true }, modifier = Modifier.weight(1f))
        }

        Spacer(Modifier.height(16.dp))

        // Premium: mostra o plano atual e abre a tela de planos
        Row(
            Modifier
                .fillMaxWidth()
                .background(TerracottaLight, RoundedCornerShape(16.dp))
                .clickable(onClick = onPremium)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Star, contentDescription = null, tint = Terracotta, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Premium", style = MaterialTheme.typography.titleSmall, color = DarkBrown)
                Text(
                    BookStore.currentPlan?.let { "Plano ${it.name} · ${it.books}" } ?: "Assine a caixa literária mensal",
                    style = MaterialTheme.typography.bodySmall, color = TextSecondary
                )
            }
            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = Terracotta)
        }

        Spacer(Modifier.height(16.dp))

        // Lista do protótipo. Toque para abrir/fechar.
        Column(
            Modifier.fillMaxWidth().background(CardWhite, RoundedCornerShape(16.dp)).border(1.dp, BorderColor, RoundedCornerShape(16.dp))
        ) {
            val toggle: (String) -> Unit = { key -> openSection = if (openSection == key) null else key }

            ProfileSection("Livros disponíveis", Icons.Outlined.MenuBook, myBooks.size, openSection == "books", { toggle("books") }) {
                if (myBooks.isEmpty()) EmptyHint("Você ainda não publicou livros")
                myBooks.forEach { MiniBookRow(it, it.author) { onOpenBook(it.id) } }
            }
            HorizontalDivider(color = BorderColor)
            ProfileSection("Minhas trocas", Icons.Outlined.SwapHoriz, tradeBooks.size, openSection == "trades", { toggle("trades") }) {
                if (tradeBooks.isEmpty()) EmptyHint("Nenhuma conversa de troca ainda")
                tradeBooks.forEach { b ->
                    val status = if (b.id in BookStore.completedTrades) "Troca concluída ✓" else "Em conversa · toque para abrir"
                    MiniBookRow(b, status) { onOpenChat(b.id) }
                }
            }
            HorizontalDivider(color = BorderColor)
            ProfileSection("Livros favoritos", Icons.Outlined.FavoriteBorder, favBooks.size, openSection == "favs", { toggle("favs") }) {
                if (favBooks.isEmpty()) EmptyHint("Toque no ♡ de um livro no Início")
                favBooks.forEach { b -> MiniBookRow(b, "de ${b.owner}") { onOpenBook(b.id) } }
            }
            HorizontalDivider(color = BorderColor)
            ProfileSection("Visualizados", Icons.Outlined.Visibility, viewedBooks.size, openSection == "viewed", { toggle("viewed") }) {
                if (viewedBooks.isEmpty()) EmptyHint("Os livros que você abrir aparecem aqui")
                viewedBooks.forEach { b -> MiniBookRow(b, "de ${b.owner}") { onOpenBook(b.id) } }
            }
            HorizontalDivider(color = BorderColor)
            ProfileSection("Minhas avaliações", Icons.Outlined.StarBorder, BookStore.reviews.size, openSection == "reviews", { toggle("reviews") }) {
                if (BookStore.reviews.isEmpty()) EmptyHint("Você ainda não recebeu avaliações")
                BookStore.reviews.forEach { r ->
                    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                        Text("★".repeat(r.stars) + "☆".repeat(5 - r.stars), color = Terracotta)
                        Text("\"${r.text}\" — ${r.author}", style = MaterialTheme.typography.bodySmall, color = DarkBrown)
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }

    // Janela: ajustes / sair
    if (settings) {
        AlertDialog(
            onDismissRequest = { settings = false },
            containerColor = CreamBackground,
            title = { Text("Ajustes", style = MaterialTheme.typography.titleLarge) },
            text = { Text("Conectado como ${BookStore.userEmail.ifBlank { BookStore.userName }}.\nDeseja sair da conta?") },
            confirmButton = {
                TextButton(onClick = { settings = false; onLogout() }) { Text("Sair", color = Terracotta) }
            },
            dismissButton = { TextButton(onClick = { settings = false }) { Text("Cancelar", color = TextSecondary) } }
        )
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .background(CardWhite, RoundedCornerShape(14.dp))
            .border(1.dp, BorderColor, RoundedCornerShape(14.dp))
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary, textAlign = TextAlign.Center)
        Text(value, style = MaterialTheme.typography.headlineMedium, color = Terracotta)
    }
}

@Composable
private fun ActionPill(label: String, icon: ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier, filled: Boolean = false) {
    val fg = if (filled) Color.White else DarkBrown
    Row(
        modifier
            .clip(RoundedCornerShape(50))
            .background(if (filled) Terracotta else CardWhite)
            .border(1.dp, if (filled) Terracotta else BorderColor, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = fg, maxLines = 1)
    }
}

/** Item da lista do perfil: ícone, título, contador e seta que gira ao abrir */
@Composable
private fun ProfileSection(
    title: String,
    icon: ImageVector,
    count: Int,
    open: Boolean,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val arrow by animateFloatAsState(if (open) 90f else 0f, label = "seta")
    Column {
        Row(
            Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = DarkBrown, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Text(title, style = MaterialTheme.typography.bodyMedium, color = DarkBrown, modifier = Modifier.weight(1f))
            Text(count.toString(), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = TextSecondary, modifier = Modifier.rotate(arrow))
        }
        AnimatedVisibility(open) {
            Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)) { content() }
        }
    }
}

@Composable
private fun MiniBookRow(book: Book, subtitle: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BookCover(book, Modifier.width(36.dp).height(50.dp))
        Spacer(Modifier.width(10.dp))
        Column {
            Text(book.title, style = MaterialTheme.typography.titleSmall, color = DarkBrown)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
    }
}
