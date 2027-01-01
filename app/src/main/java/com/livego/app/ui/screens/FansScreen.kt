package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

// Réplica de components/FansScreen.tsx — delega para UserListScreen.
@Composable
fun FansScreen(users: List<WebListedUser> = emptyList(), isLoading: Boolean = false, onBack: () -> Unit = {}, onSelect: (WebListedUser) -> Unit = {}, modifier: Modifier = Modifier) =
    UserListScreen(trRaw("Fans"), users, trRaw("Você ainda não tem fãs."), isLoading, onBack, onSelect, modifier = modifier)
