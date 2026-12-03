package com.exemplo.aplicativo.ui.components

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.exemplo.aplicativo.ui.theme.BorderColor
import com.exemplo.aplicativo.ui.theme.CardWhite
import com.exemplo.aplicativo.ui.theme.CreamBackground
import com.exemplo.aplicativo.ui.theme.DarkBrown
import com.exemplo.aplicativo.ui.theme.LightGray
import com.exemplo.aplicativo.ui.theme.Terracotta
import com.exemplo.aplicativo.ui.theme.TextSecondary
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

val genderOptions = listOf("Feminino", "Masculino", "Outro", "Prefiro não informar")

val brazilStates = listOf(
    "AC", "AL", "AP", "AM", "BA", "CE", "DF", "ES", "GO", "MA", "MT", "MS", "MG", "PA",
    "PB", "PR", "PE", "PI", "RJ", "RN", "RS", "RO", "RR", "SC", "SP", "SE", "TO"
)

/** Os dados do formulário (usado no Criar conta e no Editar perfil). Sobrevive a girar a tela. */
class ProfileDraft(
    name: String = "", birth: String = "", gender: String = "", state: String = "",
    city: String = "", phone: String = "", email: String = "", photo: String = "", bio: String = ""
) {
    var name by mutableStateOf(name)
    var birth by mutableStateOf(birth)   // dd/MM/aaaa
    var gender by mutableStateOf(gender)
    var state by mutableStateOf(state)   // UF
    var city by mutableStateOf(city)
    var phone by mutableStateOf(phone)
    var email by mutableStateOf(email)
    var photo by mutableStateOf(photo)   // uri da galeria ("" = sem foto)
    var bio by mutableStateOf(bio)

    /** Devolve a mensagem de erro, ou null se está tudo certo */
    fun validate(): String? = when {
        name.isBlank() -> "Digite seu nome."
        birth.isBlank() -> "Escolha sua data de nascimento."
        gender.isBlank() -> "Escolha uma opção de gênero."
        state.isBlank() -> "Escolha seu estado."
        city.isBlank() -> "Digite sua cidade."
        phone.filter { it.isDigit() }.length < 10 -> "Digite um celular válido com DDD."
        !email.contains("@") || !email.contains(".") -> "Digite um e-mail válido."
        else -> null
    }

    companion object {
        val Saver = listSaver<ProfileDraft, String>(
            save = { listOf(it.name, it.birth, it.gender, it.state, it.city, it.phone, it.email, it.photo, it.bio) },
            restore = { ProfileDraft(it[0], it[1], it[2], it[3], it[4], it[5], it[6], it[7], it[8]) }
        )
    }
}

@Composable
fun rememberProfileDraft(init: () -> ProfileDraft): ProfileDraft =
    rememberSaveable(saver = ProfileDraft.Saver) { init() }

private val dateFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
private fun parseDate(s: String): Long? = runCatching {
    LocalDate.parse(s, dateFormat).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
}.getOrNull()
private fun formatDate(ms: Long): String =
    Instant.ofEpochMilli(ms).atZone(ZoneOffset.UTC).toLocalDate().format(dateFormat)

/** Todos os campos do perfil. Tem foto da galeria, calendário, listas e botões de escolha. */
@Composable
fun ProfileFormFields(draft: ProfileDraft, emailEditable: Boolean = true) {
    var showDatePicker by rememberSaveable { mutableStateOf(false) }

    AvatarPicker(draft.photo) { draft.photo = it }
    Spacer(Modifier.height(20.dp))

    FolheioField("Nome completo", draft.name, { draft.name = it }, placeholder = "Como você se chama")
    Spacer(Modifier.height(14.dp))

    PickerField(
        label = "Data de nascimento",
        value = draft.birth,
        placeholder = "Escolha no calendário",
        icon = Icons.Outlined.CalendarMonth,
        onClick = { showDatePicker = true }
    )
    Spacer(Modifier.height(14.dp))

    ChoiceChips("Gênero", genderOptions, draft.gender) { draft.gender = it }
    Spacer(Modifier.height(14.dp))

    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.width(110.dp)) {
            DropdownField("Estado", draft.state, brazilStates, "UF") { draft.state = it }
        }
        FolheioField(
            "Cidade", draft.city, { draft.city = it },
            modifier = Modifier.weight(1f), placeholder = "Onde você mora"
        )
    }
    Spacer(Modifier.height(14.dp))

    FolheioField(
        "Celular", draft.phone, { draft.phone = it.filter { c -> c.isDigit() }.take(11) },
        placeholder = "21999999999",
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
    )
    Spacer(Modifier.height(14.dp))

    FolheioField(
        "E-mail", draft.email, { if (emailEditable) draft.email = it },
        placeholder = "voce@email.com",
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
    )
    Spacer(Modifier.height(14.dp))

    FolheioField(
        "Sobre você (opcional)", draft.bio, { draft.bio = it.take(140) },
        placeholder = "Gêneros e autores que você ama", minLines = 3
    )

    if (showDatePicker) {
        BirthDatePicker(draft.birth, onDismiss = { showDatePicker = false }) { draft.birth = it }
    }
}

/** Foto redonda: toque para escolher da galeria */
@Composable
fun AvatarPicker(photo: String, onPick: (String) -> Unit) {
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onPick(uri.toString())
    }
    val pick = { launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }

    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(104.dp).clickable { pick() }) {
            Box(
                Modifier.matchParentSize().clip(CircleShape).background(LightGray).border(1.dp, BorderColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (photo.isNotEmpty()) {
                    AsyncImage(photo, "Foto de perfil", contentScale = ContentScale.Crop, modifier = Modifier.matchParentSize())
                } else {
                    Icon(Icons.Outlined.PersonOutline, null, tint = TextSecondary, modifier = Modifier.size(48.dp))
                }
            }
            Box(
                Modifier.align(Alignment.BottomEnd).size(34.dp).background(Terracotta, CircleShape).border(2.dp, CreamBackground, CircleShape),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Outlined.PhotoCamera, "Trocar foto", tint = CardWhite, modifier = Modifier.size(18.dp)) }
        }
        TextButton(onClick = { pick() }) {
            Text(if (photo.isEmpty()) "Escolher foto da galeria" else "Trocar foto", color = Terracotta)
        }
        if (photo.isNotEmpty()) {
            TextButton(onClick = { onPick("") }) { Text("Remover foto", color = TextSecondary, style = MaterialTheme.typography.bodySmall) }
        }
    }
}

/** Caixa com o estilo dos campos, mas que abre algo ao tocar (calendário, lista) */
@Composable
private fun PickerField(
    label: String, value: String, placeholder: String, icon: ImageVector, onClick: () -> Unit
) {
    Column(Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = DarkBrown)
        Spacer(Modifier.height(6.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(CardWhite)
                .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                value.ifEmpty { placeholder },
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
                color = if (value.isEmpty()) TextSecondary else DarkBrown,
                maxLines = 1
            )
            Icon(icon, null, tint = TextSecondary)
        }
    }
}

@Composable
private fun DropdownField(
    label: String, value: String, options: List<String>, placeholder: String, onSelect: (String) -> Unit
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Box {
        PickerField(label, value, placeholder, Icons.Outlined.ExpandMore) { expanded = true }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, containerColor = CardWhite) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = { onSelect(option); expanded = false }
                )
            }
        }
    }
}

/** Botões de escolha (uma opção só) */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChoiceChips(label: String, options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = DarkBrown)
        Spacer(Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { option ->
                val on = option == selected
                Box(
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (on) Terracotta else CardWhite)
                        .border(1.dp, if (on) Terracotta else BorderColor, RoundedCornerShape(50))
                        .clickable { onSelect(option) }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(option, style = MaterialTheme.typography.labelMedium, color = if (on) CardWhite else DarkBrown)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BirthDatePicker(current: String, onDismiss: () -> Unit, onPick: (String) -> Unit) {
    val state = rememberDatePickerState(
        initialSelectedDateMillis = parseDate(current),
        yearRange = 1930..LocalDate.now().year
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                state.selectedDateMillis?.let { onPick(formatDate(it)) }
                onDismiss()
            }) { Text("OK", color = Terracotta) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar", color = TextSecondary) } }
    ) {
        DatePicker(
            state = state,
            colors = DatePickerDefaults.colors(
                containerColor = CreamBackground,
                selectedDayContainerColor = Terracotta,
                selectedYearContainerColor = Terracotta,
                todayContentColor = Terracotta,
                todayDateBorderColor = Terracotta
            )
        )
    }
}
