package com.exemplo.aplicativo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.focus.onFocusEvent
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.foundation.Image
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.exemplo.aplicativo.data.Book
import com.exemplo.aplicativo.ui.theme.BorderColor
import com.exemplo.aplicativo.ui.theme.CardWhite
import com.exemplo.aplicativo.ui.theme.DarkBrown
import com.exemplo.aplicativo.ui.theme.Terracotta
import com.exemplo.aplicativo.ui.theme.TextSecondary

/** Logo "FOLHEIO" + selo pequeno em terracota */
@Composable
fun FolheioLogo(size: Int = 28) {
    Row(verticalAlignment = Alignment.Bottom) {
        Text(
            "FOLHEIO",
            fontSize = size.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            color = DarkBrown
        )
        Spacer(Modifier.width(10.dp))
        Text("CURADORIA", style = MaterialTheme.typography.labelSmall, color = Terracotta, modifier = Modifier.padding(bottom = 4.dp))
    }
}

/** Título grande em serifa com um tracinho terracota embaixo (como "Meu perfil") */
@Composable
fun ScreenTitle(title: String, subtitle: String? = null, underline: Boolean = false) {
    Column {
        Text(title, style = MaterialTheme.typography.headlineMedium, color = DarkBrown)
        if (underline) {
            Spacer(Modifier.height(4.dp))
            Box(Modifier.width(36.dp).height(2.dp).background(Terracotta, RoundedCornerShape(1.dp)))
        }
        if (subtitle != null) {
            Spacer(Modifier.height(4.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
    }
}

/** Campo de texto do protótipo: rótulo pequeno em cima, caixa clara arredondada */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FolheioField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    minLines: Int = 1,
    singleLine: Boolean = minLines == 1,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: (@Composable () -> Unit)? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    fieldModifier: Modifier = Modifier // vai direto na caixa de texto (ex.: foco)
) {
    val requester = remember { BringIntoViewRequester() }
    val scope = rememberCoroutineScope()
    Column(modifier.fillMaxWidth()) {
        if (label.isNotEmpty()) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = DarkBrown)
            Spacer(Modifier.height(6.dp))
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = fieldModifier
                .fillMaxWidth()
                .bringIntoViewRequester(requester)
                .onFocusEvent { f ->
                    // quando o teclado abre, rola a tela para o campo continuar visível
                    if (f.isFocused) scope.launch { delay(350); requester.bringIntoView() }
                },
            placeholder = { Text(placeholder, color = TextSecondary, style = MaterialTheme.typography.bodyMedium) },
            minLines = minLines,
            singleLine = singleLine,
            visualTransformation = visualTransformation,
            trailingIcon = trailingIcon,
            leadingIcon = leadingIcon,
            keyboardOptions = keyboardOptions,
            textStyle = MaterialTheme.typography.bodyMedium,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = CardWhite,
                focusedContainerColor = CardWhite,
                unfocusedBorderColor = BorderColor,
                focusedBorderColor = Terracotta,
                cursorColor = Terracotta
            )
        )
    }
}

/** Botão cheio (escuro no login, terracota no publicar) */
@Composable
fun PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = DarkBrown,
    height: Dp = 52.dp
) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(height),
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Color.White)
    ) { Text(text, style = MaterialTheme.typography.labelLarge) }
}

/** Botão só com borda (CRIAR CONTA) */
@Composable
fun OutlinePillButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(50),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = CardWhite, contentColor = DarkBrown)
    ) { Text(text, style = MaterialTheme.typography.labelLarge) }
}

/** Capa do livro: foto (se tiver) ou uma capa desenhada com degradê + título em serifa */
@Composable
fun BookCover(book: Book, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(10.dp)
    if (book.coverRes != null) {
        Image(
            painter = painterResource(book.coverRes),
            contentDescription = book.title,
            contentScale = ContentScale.Crop,
            modifier = modifier.shadow(3.dp, RoundedCornerShape(3.dp)).clip(RoundedCornerShape(3.dp))
        )
    } else if (book.coverUri != null) {
        AsyncImage(
            model = book.coverUri,
            contentDescription = book.title,
            contentScale = ContentScale.Crop,
            modifier = modifier.clip(shape)
        )
    } else {
        val top = Color(book.coverColors[0])
        val bottom = Color(book.coverColors[1])
        val darkCover = book.art in setOf(2, 5, 6, 7, 11, 15, 16) || (book.art == 0 && top.red + top.green + top.blue < 1.5f)
        val ink = if (darkCover) Color(0xFFF1E9DF) else Color(0xFF2A211D)
        Box(modifier.clip(shape), contentAlignment = Alignment.TopCenter) {
            CoverArt(book.art, top, bottom)
            Column(
                Modifier.padding(top = 14.dp, start = 8.dp, end = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    book.title.uppercase(),
                    textAlign = TextAlign.Center,
                    fontSize = 14.sp,
                    lineHeight = 17.sp,
                    letterSpacing = 1.sp,
                    fontFamily = FontFamily.Serif,
                    color = ink
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    book.author.uppercase(),
                    textAlign = TextAlign.Center,
                    fontSize = 5.sp,
                    lineHeight = 7.sp,
                    letterSpacing = 0.8.sp,
                    fontFamily = FontFamily.Serif,
                    color = ink.copy(alpha = 0.85f),
                    maxLines = 2
                )
            }
        }
    }
}

/** Ilustrações desenhadas no Canvas (sem precisar de imagens) */
@Composable
private fun CoverArt(art: Int, top: Color, bottom: Color) {
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        when (art) {
            1 -> { // casa na colina
                drawRect(Color(0xFFE9E1D6))
                drawOval(Color(0xFFB5543C), Offset(-0.25f * w, 0.70f * h), Size(1.5f * w, 0.8f * h))
                val hx = 0.60f * w; val hy = 0.60f * h
                drawRect(Color(0xFFF6F2EA), Offset(hx, hy), Size(0.22f * w, 0.12f * h))
                val roof = Path().apply {
                    moveTo(hx - 0.02f * w, hy); lineTo(hx + 0.11f * w, hy - 0.05f * h); lineTo(hx + 0.24f * w, hy); close()
                }
                drawPath(roof, Color(0xFF2A211D))
                drawRect(Color(0xFF2A211D), Offset(hx + 0.09f * w, hy + 0.05f * h), Size(0.04f * w, 0.07f * h))
            }
            2 -> { // lua sobre o lago
                drawRect(Brush.verticalGradient(listOf(Color(0xFF34424D), Color(0xFF151B22))))
                val hills = Path().apply {
                    moveTo(0f, 0.68f * h); lineTo(0.18f * w, 0.60f * h); lineTo(0.35f * w, 0.66f * h)
                    lineTo(0.7f * w, 0.62f * h); lineTo(w, 0.58f * h); lineTo(w, 0.70f * h); lineTo(0f, 0.70f * h); close()
                }
                drawPath(hills, Color(0xFF0F1419))
                drawCircle(Color(0xFFF1EBDD), 0.055f * w, Offset(0.58f * w, 0.50f * h))
                for (i in 0..7) {
                    val ww = (0.20f - i * 0.02f) * w
                    drawRect(
                        Color(0xFFF1EBDD).copy(alpha = 0.55f - i * 0.05f),
                        Offset(0.58f * w - ww / 2, (0.72f + i * 0.03f) * h), Size(ww, 0.012f * h)
                    )
                }
            }
            3 -> { // mar aberto
                drawRect(Brush.verticalGradient(listOf(Color(0xFFA9BABE), Color(0xFF8FA5AB))))
                drawRect(
                    Brush.verticalGradient(listOf(Color(0xFF2F4851), Color(0xFF1E323A))),
                    Offset(0f, 0.58f * h), Size(w, 0.42f * h)
                )
                for (i in 0..5) {
                    val y = (0.64f + i * 0.06f) * h
                    val wave = Path().apply {
                        moveTo(0f, y)
                        quadraticBezierTo(0.25f * w, y - 0.04f * h, 0.5f * w, y)
                        quadraticBezierTo(0.75f * w, y + 0.04f * h, w, y)
                    }
                    drawPath(wave, Color.White.copy(alpha = 0.35f), style = Stroke(width = 2.5f))
                }
            }
            4 -> { // folhas terracota
                drawRect(Color(0xFFEDE3D6))
                val stem = Path().apply {
                    moveTo(0.78f * w, 0.30f * h)
                    quadraticBezierTo(0.74f * w, 0.65f * h, 0.38f * w, h)
                }
                drawPath(stem, Color(0xFF2A211D), style = Stroke(width = 3f))
                val leafColors = listOf(Color(0xFFB5543C), Color(0xFFC57A5E), Color(0xFFA2472F))
                val leaves = listOf(
                    Triple(Offset(0.62f * w, 0.55f * h), -40f, 0.24f), Triple(Offset(0.50f * w, 0.72f * h), -60f, 0.26f),
                    Triple(Offset(0.72f * w, 0.45f * h), 30f, 0.20f), Triple(Offset(0.30f * w, 0.82f * h), -75f, 0.24f),
                    Triple(Offset(0.80f * w, 0.62f * h), 40f, 0.22f)
                )
                leaves.forEachIndexed { i, (c, deg, f) ->
                    rotate(deg, c) {
                        drawOval(leafColors[i % 3], Offset(c.x - f * w / 2, c.y - f * w / 4), Size(f * w, f * w / 2))
                    }
                }
            }
            5 -> { // maçã vermelha no fundo preto
                drawRect(Color(0xFF0B0B0D))
                drawCircle(Color(0xFFB3202A), 0.2f * w, Offset(0.5f * w, 0.62f * h))
                drawLine(Color(0xFF3B2A1E), Offset(0.5f * w, 0.46f * h), Offset(0.53f * w, 0.38f * h), strokeWidth = 4f)
                drawOval(Color(0xFF2E5B2E), Offset(0.53f * w, 0.36f * h), Size(0.12f * w, 0.05f * h))
                drawCircle(Color.White.copy(alpha = 0.25f), 0.04f * w, Offset(0.42f * w, 0.56f * h))
            }
            6 -> { // castelo sob as estrelas
                drawRect(Brush.verticalGradient(listOf(Color(0xFF14224A), Color(0xFF3C2A5A))))
                listOf(0.15f to 0.3f, 0.8f to 0.28f, 0.3f to 0.45f, 0.7f to 0.4f, 0.9f to 0.5f, 0.1f to 0.55f)
                    .forEach { drawCircle(Color.White, 2.5f, Offset(it.first * w, it.second * h)) }
                val c = Color(0xFF0A0F1F)
                drawRect(c, Offset(0.15f * w, 0.72f * h), Size(0.7f * w, 0.28f * h))
                drawRect(c, Offset(0.2f * w, 0.6f * h), Size(0.1f * w, 0.12f * h))
                drawRect(c, Offset(0.45f * w, 0.54f * h), Size(0.1f * w, 0.18f * h))
                drawRect(c, Offset(0.7f * w, 0.62f * h), Size(0.1f * w, 0.1f * h))
                val roof = Path().apply {
                    moveTo(0.43f * w, 0.54f * h); lineTo(0.5f * w, 0.45f * h); lineTo(0.57f * w, 0.54f * h); close()
                }
                drawPath(roof, c)
            }
            7 -> { // anel de ouro
                drawRect(Color(0xFF1B1410))
                drawCircle(Color(0xFFD4A537).copy(alpha = 0.15f), 0.3f * w, Offset(0.5f * w, 0.62f * h))
                drawCircle(Color(0xFFD4A537), 0.2f * w, Offset(0.5f * w, 0.62f * h), style = Stroke(width = 0.05f * w))
            }
            8 -> { // olho vigilante
                drawRect(Color(0xFFE8E2D6))
                drawRect(Color(0xFFB3201F), Offset(0f, 0.55f * h), Size(w, 0.18f * h))
                drawOval(Color(0xFF111111), Offset(0.3f * w, 0.58f * h), Size(0.4f * w, 0.1f * h))
                drawCircle(Color(0xFFE8E2D6), 0.025f * w, Offset(0.5f * w, 0.63f * h))
            }
            9 -> { // pequeno planeta e estrelas
                drawRect(Brush.verticalGradient(listOf(Color(0xFF9CC4D6), Color(0xFFE8D79A))))
                listOf(0.2f to 0.35f, 0.8f to 0.3f, 0.65f to 0.5f, 0.3f to 0.55f, 0.88f to 0.6f)
                    .forEach { drawCircle(Color(0xFFF5D44A), 5f, Offset(it.first * w, it.second * h)) }
                drawCircle(Color(0xFF6BAF7B), 0.38f * w, Offset(0.5f * w, 1.05f * h))
                drawCircle(Color(0xFFF2C98A), 0.04f * w, Offset(0.5f * w, 0.66f * h))
                drawRect(Color(0xFF3E7C57), Offset(0.47f * w, 0.7f * h), Size(0.06f * w, 0.1f * h))
            }
            10 -> { // céu com nuvens
                drawRect(Brush.verticalGradient(listOf(Color(0xFF9BC8EA), Color(0xFFE6F2FB))))
                drawOval(Color.White, Offset(0.1f * w, 0.62f * h), Size(0.5f * w, 0.1f * h))
                drawOval(Color.White, Offset(0.45f * w, 0.7f * h), Size(0.5f * w, 0.1f * h))
                drawOval(Color.White.copy(alpha = 0.8f), Offset(0.2f * w, 0.8f * h), Size(0.6f * w, 0.1f * h))
                listOf(0.25f to 0.4f, 0.75f to 0.45f, 0.55f to 0.55f).forEach {
                    drawCircle(Color.White, 4f, Offset(it.first * w, it.second * h))
                }
            }
            11 -> { // arco dourado
                drawRect(Color(0xFF0D0D0D))
                drawCircle(Color(0xFFE0A526), 0.22f * w, Offset(0.5f * w, 0.63f * h), style = Stroke(width = 0.02f * w))
                drawLine(Color(0xFFE0A526), Offset(0.3f * w, 0.78f * h), Offset(0.7f * w, 0.5f * h), strokeWidth = 4f)
            }
            12 -> { // flores rosadas
                drawRect(Color(0xFFF3E4E1))
                val stem = Color(0xFF7A9A6B)
                listOf(0.3f, 0.5f, 0.7f).forEach { x ->
                    drawLine(stem, Offset(x * w, 1f * h), Offset(x * w, 0.65f * h), strokeWidth = 3f)
                }
                listOf(0.3f to 0.62f, 0.5f to 0.58f, 0.7f to 0.64f).forEachIndexed { i, p ->
                    val c = if (i == 1) Color(0xFFD98A9B) else Color(0xFFE9AEB9)
                    drawCircle(c, 0.09f * w, Offset(p.first * w, p.second * h))
                    drawCircle(Color(0xFFF3E4E1), 0.03f * w, Offset(p.first * w, p.second * h))
                }
            }
            13 -> { // janela sépia
                drawRect(Color(0xFFD9C6A5))
                drawRect(Color(0xFF5B4630), Offset(0.3f * w, 0.45f * h), Size(0.4f * w, 0.4f * h))
                drawRect(Color(0xFFD9C6A5), Offset(0.34f * w, 0.49f * h), Size(0.14f * w, 0.14f * h))
                drawRect(Color(0xFFD9C6A5), Offset(0.52f * w, 0.49f * h), Size(0.14f * w, 0.14f * h))
                drawRect(Color(0xFFD9C6A5), Offset(0.34f * w, 0.67f * h), Size(0.32f * w, 0.14f * h))
            }
            14 -> { // colina e porta redonda
                drawRect(Color(0xFFCFE3EF))
                drawOval(Color(0xFF5E8C4A), Offset(-0.2f * w, 0.62f * h), Size(1.4f * w, 0.8f * h))
                drawCircle(Color(0xFFC26A2B), 0.1f * w, Offset(0.5f * w, 0.76f * h))
                drawCircle(Color(0xFFF2D16B), 0.012f * w, Offset(0.53f * w, 0.76f * h))
            }
            15 -> { // balão vermelho
                drawRect(Color(0xFF14110F))
                drawLine(Color.White.copy(alpha = 0.8f), Offset(0.5f * w, 0.83f * h), Offset(0.48f * w, 1f * h), strokeWidth = 2f)
                drawOval(Color(0xFFC0272D), Offset(0.35f * w, 0.45f * h), Size(0.3f * w, 0.38f * h))
                drawCircle(Color.White.copy(alpha = 0.3f), 0.03f * w, Offset(0.43f * w, 0.55f * h))
            }
            16 -> { // triângulo dourado
                drawRect(Color(0xFF1A1A22))
                val tri = Path().apply {
                    moveTo(0.5f * w, 0.45f * h); lineTo(0.25f * w, 0.85f * h); lineTo(0.75f * w, 0.85f * h); close()
                }
                drawPath(tri, Color(0xFFD4A537), style = Stroke(width = 4f))
                drawCircle(Color(0xFFD4A537), 0.03f * w, Offset(0.5f * w, 0.7f * h))
            }
            else -> drawRect(Brush.verticalGradient(listOf(top, top, bottom)))
        }
    }
}

/** Mensagem curta quando a lista está vazia */
@Composable
fun EmptyHint(text: String) {
    Box(Modifier.fillMaxWidth().padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
        Text(text, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
    }
}
