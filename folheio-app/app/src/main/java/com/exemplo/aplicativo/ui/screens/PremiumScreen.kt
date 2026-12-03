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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.exemplo.aplicativo.data.BookStore
import com.exemplo.aplicativo.data.Plan
import com.exemplo.aplicativo.ui.components.OutlinePillButton
import com.exemplo.aplicativo.ui.components.PillButton
import com.exemplo.aplicativo.ui.components.ScreenTitle
import com.exemplo.aplicativo.ui.theme.BorderColor
import com.exemplo.aplicativo.ui.theme.CardWhite
import com.exemplo.aplicativo.ui.theme.CreamBackground
import com.exemplo.aplicativo.ui.theme.DarkBrown
import com.exemplo.aplicativo.ui.theme.Terracotta
import com.exemplo.aplicativo.ui.theme.TerracottaLight
import com.exemplo.aplicativo.ui.theme.TextSecondary

/** Premium: escolha o plano da assinatura literária */
@Composable
fun PremiumScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val current = BookStore.currentPlan
    var selected by rememberSaveable { mutableStateOf(current?.name) }
    val plan = BookStore.plans.firstOrNull { it.name == selected }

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
        ScreenTitle("Premium", underline = true)
        Spacer(Modifier.height(24.dp))

        BookStore.plans.forEach { p ->
            PlanCard(p, isSelected = p.name == selected, isCurrent = p.name == current?.name) { selected = p.name }
            Spacer(Modifier.height(14.dp))
        }

        Spacer(Modifier.height(20.dp))
        when {
            plan == null -> PillButton("ESCOLHA UM PLANO", onClick = {
                Toast.makeText(context, "Toque em um plano para escolher", Toast.LENGTH_SHORT).show()
            }, color = TextSecondary)
            plan.name == current?.name -> PillButton("PLANO ATUAL", onClick = {}, color = TextSecondary)
            else -> PillButton(
                if (current == null) "ASSINAR ${plan.name.uppercase()}" else "TROCAR PARA ${plan.name.uppercase()}",
                color = Terracotta,
                onClick = {
                    BookStore.currentPlan = plan
                    Toast.makeText(context, "Plano ${plan.name} ativado 🎉", Toast.LENGTH_SHORT).show()
                }
            )
        }
        if (current != null) {
            Spacer(Modifier.height(10.dp))
            OutlinePillButton("CANCELAR ASSINATURA", onClick = {
                BookStore.currentPlan = null
                selected = null
                Toast.makeText(context, "Assinatura cancelada", Toast.LENGTH_SHORT).show()
            })
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun PlanCard(plan: Plan, isSelected: Boolean, isCurrent: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .background(CardWhite, shape)
            .border(if (isSelected) 2.dp else 1.dp, if (isSelected) Terracotta else BorderColor, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(plan.name, style = MaterialTheme.typography.headlineMedium, color = DarkBrown, modifier = Modifier.weight(1f))
            if (isCurrent) {
                Text(
                    "ATUAL", style = MaterialTheme.typography.labelSmall, color = Terracotta,
                    modifier = Modifier.background(TerracottaLight, RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 4.dp)
                )
                Spacer(Modifier.width(8.dp))
            }
            Box(
                Modifier
                    .size(24.dp)
                    .background(if (isSelected) Terracotta else CardWhite, CircleShape)
                    .border(1.5.dp, if (isSelected) Terracotta else BorderColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) Icon(Icons.Filled.Check, null, tint = CardWhite, modifier = Modifier.size(16.dp))
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(plan.books, color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(10.dp))
        Text(plan.price, color = Terracotta, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
    }
}
