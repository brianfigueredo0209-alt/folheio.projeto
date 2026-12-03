package com.exemplo.aplicativo.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.exemplo.aplicativo.data.BookStore
import com.exemplo.aplicativo.ui.screens.BookDetailScreen
import com.exemplo.aplicativo.ui.screens.ChatScreen
import com.exemplo.aplicativo.ui.screens.ConversationsScreen
import com.exemplo.aplicativo.ui.screens.EditProfileScreen
import com.exemplo.aplicativo.ui.screens.ForgotPasswordScreen
import com.exemplo.aplicativo.ui.screens.SignUpScreen
import com.exemplo.aplicativo.ui.screens.HomeScreen
import com.exemplo.aplicativo.ui.screens.LoginScreen
import com.exemplo.aplicativo.ui.screens.PremiumScreen
import com.exemplo.aplicativo.ui.screens.ProfileScreen
import com.exemplo.aplicativo.ui.screens.PublishScreen
import com.exemplo.aplicativo.ui.theme.BorderColor
import com.exemplo.aplicativo.ui.theme.CardWhite
import com.exemplo.aplicativo.ui.theme.CreamBackground
import com.exemplo.aplicativo.ui.theme.DarkBrown
import com.exemplo.aplicativo.ui.theme.Terracotta
import com.exemplo.aplicativo.ui.theme.TextSecondary

// "Endereços" de cada tela. Pense neles como as fases de um jogo.
object Routes {
    const val LOGIN = "login"
    const val FORGOT = "forgot"
    const val PREMIUM = "premium"
    const val SIGNUP = "signup"
    const val EDIT_PROFILE = "edit_profile"
    const val HOME = "home"
    const val SEARCH = "search"
    const val PUBLISH = "publish"
    const val CHATS = "chats"
    const val CHAT = "chat/{bookId}"
    const val BOOK = "book/{bookId}"
    const val PROFILE = "profile"
    fun chat(bookId: Int) = "chat/$bookId"
    fun book(bookId: Int) = "book/$bookId"
}

// Barra: Início, Explorar, (+) Anunciar, Mensagens, Perfil
// Telas que mostram a barra de baixo
private val tabRoutes = setOf(Routes.HOME, Routes.SEARCH, Routes.PUBLISH, Routes.CHATS, Routes.PROFILE)

/** Troca de aba sem empilhar telas repetidas */
fun NavController.goToTab(route: String) {
    navigate(route) {
        popUpTo(Routes.HOME) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun AppNavigation() {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    Scaffold(
        containerColor = CreamBackground,
        bottomBar = {
            if (currentRoute in tabRoutes) {
                FolheioBottomBar(currentRoute) { nav.goToTab(it) }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = nav,
            startDestination = Routes.LOGIN,
            modifier = Modifier.padding(innerPadding)
        ) {
            // abrir um livro = abrir o chat com o dono dele
            val openBook: (Int) -> Unit = { id ->
                BookStore.openChat(id)
                nav.navigate(Routes.chat(id))
            }
            // tocar em um livro abre a tela do livro
            val openDetail: (Int) -> Unit = { id -> nav.navigate(Routes.book(id)) }

            composable(Routes.LOGIN) {
                LoginScreen(
                    onLoginSuccess = {
                        nav.navigate(Routes.HOME) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    },
                    onForgotPassword = { nav.navigate(Routes.FORGOT) },
                    onCreateAccount = { nav.navigate(Routes.SIGNUP) }
                )
            }
            composable(Routes.SIGNUP) {
                SignUpScreen(
                    onBack = { nav.popBackStack() },
                    onCreated = {
                        nav.navigate(Routes.HOME) { popUpTo(Routes.LOGIN) { inclusive = true } }
                    }
                )
            }
            composable(Routes.EDIT_PROFILE) {
                EditProfileScreen(onBack = { nav.popBackStack() })
            }
            composable(
                Routes.BOOK,
                arguments = listOf(navArgument("bookId") { type = NavType.IntType })
            ) { entry ->
                BookDetailScreen(
                    bookId = entry.arguments?.getInt("bookId") ?: 0,
                    onBack = { nav.popBackStack() },
                    onChat = openBook
                )
            }
            composable(Routes.PREMIUM) {
                PremiumScreen(onBack = { nav.popBackStack() })
            }
            composable(Routes.FORGOT) {
                ForgotPasswordScreen(onBack = { nav.popBackStack() })
            }


            composable(Routes.HOME) {
                HomeScreen(
                    onBookClick = openDetail
                )
            }
            composable(Routes.SEARCH) {
                HomeScreen(
                    onBookClick = openDetail,
                    focusSearch = true
                )
            }
            composable(Routes.PUBLISH) {
                PublishScreen(onPublished = { nav.goToTab(Routes.HOME) })
            }
            composable(Routes.CHATS) {
                ConversationsScreen(onOpenChat = openBook)
            }
            composable(
                Routes.CHAT,
                arguments = listOf(navArgument("bookId") { type = NavType.IntType })
            ) { entry ->
                ChatScreen(
                    bookId = entry.arguments?.getInt("bookId") ?: 0,
                    onBack = { nav.popBackStack() }
                )
            }
            composable(Routes.PROFILE) {
                ProfileScreen(
                    onBack = { nav.goToTab(Routes.HOME) },
                    onPublish = { nav.goToTab(Routes.PUBLISH) },
                    onEditProfile = { nav.navigate(Routes.EDIT_PROFILE) },
                    onPremium = { nav.navigate(Routes.PREMIUM) },
                    onOpenChat = openBook,
                    onOpenBook = openDetail,
                    onLogout = {
                        nav.navigate(Routes.LOGIN) {
                            popUpTo(nav.graph.id) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}

/** Barra de baixo do protótipo: Início, Buscar, (+) Publicar, Mensagens, Perfil */
@Composable
fun FolheioBottomBar(currentRoute: String?, onSelect: (String) -> Unit) {
    Column(Modifier.background(CreamBackground).navigationBarsPadding()) {
        HorizontalDivider(color = BorderColor)
        Row(
            Modifier.fillMaxWidth().height(72.dp).padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BarItem("Início", if (currentRoute == Routes.HOME) Icons.Filled.Home else Icons.Outlined.Home, currentRoute == Routes.HOME) { onSelect(Routes.HOME) }
            BarItem("Explorar", Icons.Outlined.Search, currentRoute == Routes.SEARCH) { onSelect(Routes.SEARCH) }
            // botão central escuro e redondo
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { onSelect(Routes.PUBLISH) }
            ) {
                Box(
                    Modifier.size(48.dp).background(
                        if (currentRoute == Routes.PUBLISH) Terracotta else DarkBrown, CircleShape
                    ),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Filled.Add, contentDescription = "Anunciar", tint = Color.White, modifier = Modifier.size(26.dp)) }
                Spacer(Modifier.height(2.dp))
                Text("Anunciar", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            BarItem("Mensagens", Icons.Outlined.MailOutline, currentRoute == Routes.CHATS) { onSelect(Routes.CHATS) }
            BarItem("Perfil", Icons.Outlined.PersonOutline, currentRoute == Routes.PROFILE) { onSelect(Routes.PROFILE) }
        }
    }
}

@Composable
private fun BarItem(label: String, icon: ImageVector, selected: Boolean, onClick: () -> Unit) {
    val color = if (selected) Terracotta else TextSecondary
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(64.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
    ) {
        Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(28.dp))
        Spacer(Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.bodySmall, color = color, maxLines = 1)
    }
}
