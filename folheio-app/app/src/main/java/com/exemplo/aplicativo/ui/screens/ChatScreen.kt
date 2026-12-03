package com.exemplo.aplicativo.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.exemplo.aplicativo.data.BookStore
import com.exemplo.aplicativo.data.Message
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
import com.exemplo.aplicativo.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Respostas automáticas do "dono" do livro (só para o protótipo ficar vivo)
private val autoReplies = listOf("👍", "Pode ser no sábado?", "Combinado! Levo o livro.", "Perfeito, até lá 😊")

/** Tela de UMA conversa, sobre um livro */
@Composable
fun ChatScreen(bookId: Int, onBack: () -> Unit) {
    val context = LocalContext.current
    val book = BookStore.book(bookId)
    val messages = remember(bookId) { BookStore.messagesFor(bookId) }
    var text by rememberSaveable { mutableStateOf("") }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val tradeDone = bookId in BookStore.completedTrades

    // sempre rola para a última mensagem
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }

    fun send() {
        val msg = text.trim()
        if (msg.isEmpty()) return
        messages.add(Message(msg, fromMe = true))
        text = ""
        scope.launch {
            delay(1200)
            messages.add(Message(autoReplies[messages.count { it.fromMe } % autoReplies.size], fromMe = false))
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .windowInsetsPadding(WindowInsets.ime.exclude(WindowInsets.navigationBars))
    ) {
        // Cabeçalho: voltar, "Chat" em serifa, de quem é o livro
        Column(Modifier.padding(start = 8.dp, end = 20.dp, top = 4.dp)) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = DarkBrown)
            }
            Row(Modifier.padding(start = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Chat", style = MaterialTheme.typography.headlineLarge, color = DarkBrown)
                    Text(
                        "${book?.owner ?: "Usuário"} · ${book?.title ?: "Livro"}",
                        style = MaterialTheme.typography.bodySmall, color = TextSecondary,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
                // Concluir troca: soma +1 no contador do Perfil
                Button(
                    onClick = {
                        BookStore.completedTrades.add(bookId)
                        Toast.makeText(context, "Troca concluída! +1 no seu perfil ✨", Toast.LENGTH_SHORT).show()
                    },
                    enabled = !tradeDone,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DarkBrown, contentColor = CardWhite,
                        disabledContainerColor = LightGray, disabledContentColor = TextSecondary
                    )
                ) {
                    if (tradeDone) {
                        Icon(Icons.Filled.Check, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                    }
                    Text(if (tradeDone) "Trocado" else "Concluir troca", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Área das mensagens (fundo cinza-rosado arredondado, como no protótipo)
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .background(LightGray, RoundedCornerShape(20.dp)),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (messages.isEmpty()) {
                item { EmptyHint("Diga oi e combine a troca 👋") }
            }
            itemsIndexed(messages) { _, m -> ChatBubble(m) }
        }

        // Campo + botão Enviar
        Row(
            Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FolheioField(
                label = "", value = text, onValueChange = { text = it },
                placeholder = "Digite uma mensagem...",
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = { send() },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Terracotta, contentColor = CardWhite),
                modifier = Modifier.height(54.dp)
            ) { Text("Enviar", style = MaterialTheme.typography.labelMedium) }
        }
    }
}

@Composable
private fun ChatBubble(m: Message) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (m.fromMe) Arrangement.End else Arrangement.Start) {
        Box(
            Modifier
                .widthIn(max = 260.dp)
                .background(if (m.fromMe) Terracotta else CardWhite, RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(m.text, color = if (m.fromMe) CardWhite else DarkBrown, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/** Aba "Mensagens": lista de conversas abertas */
@Composable
fun ConversationsScreen(onOpenChat: (Int) -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        ScreenTitle("Mensagens", "Suas conversas sobre trocas", underline = true)
        Spacer(Modifier.height(20.dp))
        if (BookStore.conversations.isEmpty()) {
            EmptyHint("Nenhuma conversa ainda. Toque em um livro no Início!")
        }
        BookStore.conversations.forEach { id ->
            val book = BookStore.book(id) ?: return@forEach
            val last = BookStore.messagesFor(id).lastOrNull()
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .background(CardWhite, RoundedCornerShape(14.dp))
                    .border(1.dp, BorderColor, RoundedCornerShape(14.dp))
                    .clickable { onOpenChat(id) }
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BookCover(book, Modifier.width(44.dp).height(60.dp))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(book.owner, style = MaterialTheme.typography.titleSmall, color = DarkBrown)
                    Text(book.title, style = MaterialTheme.typography.bodySmall, color = Terracotta)
                    Text(
                        last?.let { (if (it.fromMe) "Você: " else "") + it.text } ?: "Comece a conversa",
                        style = MaterialTheme.typography.bodySmall, color = TextSecondary,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
                if (id in BookStore.completedTrades) {
                    Icon(Icons.Filled.Check, contentDescription = "Trocado", tint = Terracotta)
                }
            }
        }
    }
}
