
package com.example.gymud.screens.trainer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gymud.data.model.User
import com.example.gymud.screens.common.*
import com.example.gymud.viewmodel.TrainerViewModel

@Composable
fun TrainerClientsScreen(
    trainerId: String,
    onClientSelected: (User) -> Unit,
    onBack: () -> Unit,
    trainerViewModel: TrainerViewModel = viewModel()
) {
    val clients by trainerViewModel.clients.collectAsState()
    val isLoading by trainerViewModel.isLoading.collectAsState()
    val errorMessage by trainerViewModel.errorMessage.collectAsState()

    LaunchedEffect(trainerId) {
        trainerViewModel.loadAssignedClients(trainerId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GymudDark)
            .padding(20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Volver",
                    tint = GymudYellow
                )
            }

            Text(
                text = "Mis clientes",
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Clientes asignados a tu perfil",
            color = Color.Gray,
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        when {
            isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = GymudYellow)
                }
            }

            errorMessage != null -> {
                Text(
                    text = errorMessage ?: "Error al cargar clientes",
                    color = Color.Red
                )
            }

            clients.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Todavía no tienes clientes asignados.",
                        color = Color.Gray
                    )
                }
            }

            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(clients, key = { it.uid }) { client ->
                        ClientCard(
                            client = client,
                            onClick = {
                                onClientSelected(client)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ClientCard(
    client: User,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = GymudSurface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = client.name.ifBlank { "Cliente" },
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = client.email,
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Icon(
                imageVector = Icons.Default.Chat,
                contentDescription = "Abrir chat",
                tint = GymudYellow
            )
        }
    }
}
