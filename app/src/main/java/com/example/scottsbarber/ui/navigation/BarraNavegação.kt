package com.example.scottsbarber.ui.navigation

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.scottsbarber.ui.theme.CorBarraNav
import com.example.scottsbarber.ui.theme.CorBrancoDestaque
import com.example.scottsbarber.ui.theme.CorCinzaInativo

@Composable
fun BarraNavegacao(
    currentRoute: String?,
    isAdm: Boolean,
    onNavigate: (String) -> Unit
) {
    val itens = if (isAdm) {
        listOf(BottomNavItem.Home, BottomNavItem.Agendamentos, BottomNavItem.Produtos)
    } else {
        listOf(BottomNavItem.Home, BottomNavItem.Agendamentos, BottomNavItem.NovoAgendamento, BottomNavItem.Produtos)
    }

    NavigationBar(
        containerColor = CorBarraNav,
        tonalElevation = 0.dp,
        modifier = Modifier.height(68.dp)
    ) {
        itens.forEach { item ->
            val selected = currentRoute == item.route
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(item.route) },
                icon = {
                    Icon(
                        imageVector = if (selected) item.iconSelected else item.iconUnselected,
                        contentDescription = item.label,
                        modifier = Modifier.size(26.dp)
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = CorBrancoDestaque,
                    selectedTextColor = CorBrancoDestaque,
                    unselectedIconColor = CorCinzaInativo,
                    unselectedTextColor = CorCinzaInativo,
                    indicatorColor = Color.Transparent
                )
            )
        }
    }
}