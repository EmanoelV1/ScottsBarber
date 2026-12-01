package com.example.scottsbarber.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val route: String,
    val label: String,
    val iconSelected: ImageVector,
    val iconUnselected: ImageVector
) {
    object Home : BottomNavItem("home", "Início", Icons.Filled.Home, Icons.Outlined.Home)
    object Agendamentos : BottomNavItem("agendamentos", "Agenda", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth)
    object NovoAgendamento : BottomNavItem("novo_agendamento", "Agendar", Icons.Filled.ContentCut, Icons.Outlined.ContentCut)
    object Produtos : BottomNavItem("produtos", "Produtos", Icons.Filled.ShoppingBag, Icons.Outlined.ShoppingBag)
}