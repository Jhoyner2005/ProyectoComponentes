
package com.example.gymud.screens.user

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gymud.screens.common.*
import com.example.gymud.utils.NotificationHelper

@Composable
fun UserHomeScreen(
    userName: String,
    onNavigateToRoutine: () -> Unit,
    onNavigateToProgress: () -> Unit,
    onNavigateToMembership: () -> Unit,
    onNavigateToChat: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            NotificationHelper.showMotivationalNotification(context)
            Toast.makeText(context, "¡Notificación de motivación enviada!", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Permiso de notificaciones denegado", Toast.LENGTH_SHORT).show()
        }
    }

    fun triggerMotivationNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            NotificationHelper.showMotivationalNotification(context)
            Toast.makeText(context, "¡Notificación de motivación enviada!", Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GymudDark)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        // App name and logout button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "GYMUD",
                color = GymudYellow,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { triggerMotivationNotification() }) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Motivación",
                        tint = GymudYellow
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                TextButton(onClick = onLogout) {
                    Icon(
                        imageVector = Icons.Default.ExitToApp,
                        contentDescription = "Cerrar sesión",
                        tint = GymudYellow
                    )

                    Spacer(modifier = Modifier.width(5.dp))

                    Text(
                        text = "Salir",
                        color = GymudYellow
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        // Welcome message
        Text(
            text = "¡Hola, ${userName}!",
            color = Color.White,
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = "Bienvenido de nuevo a tu espacio de entrenamiento.",
            color = Color.Gray,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Motivational notification card
        GlassCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = GymudYellow,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Inspiración Diaria",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "Recibe notificaciones con frases motivacionales para inspirarte a dar lo mejor en cada entrenamiento.",
                    color = Color.LightGray,
                    fontSize = 13.sp
                )

                Button(
                    onClick = { triggerMotivationNotification() },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GymudYellow,
                        contentColor = Color.Black
                    )
                ) {
                    Icon(Icons.Default.NotificationsActive, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "¡Enviar Frase Motivacional!",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Training information
        Text(
            text = "Mi entrenamiento",
            color = Color.White,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        GlassCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.FitnessCenter,
                    contentDescription = null,
                    tint = GymudYellow,
                    modifier = Modifier.size(35.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "Próxima rutina",
                        color = Color.Gray,
                        fontSize = 13.sp
                    )

                    Text(
                        text = "Asignación pendiente",
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(15.dp))

            Text(
                text = "Revisa tus rutinas y registra tu progreso para llevar un control de tu actividad física.",
                color = Color.LightGray,
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Main menu
        Text(
            text = "Mis opciones",
            color = Color.White,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HomeOption(
                title = "Rutinas",
                icon = Icons.Default.FitnessCenter,
                onClick = onNavigateToRoutine,
                modifier = Modifier.weight(1f)
            )

            HomeOption(
                title = "Progreso",
                icon = Icons.Default.TrendingUp,
                onClick = onNavigateToProgress,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HomeOption(
                title = "Membresía",
                icon = Icons.Default.CreditCard,
                onClick = onNavigateToMembership,
                modifier = Modifier.weight(1f)
            )

            HomeOption(
                title = "Entrenador",
                icon = Icons.Default.Chat,
                onClick = onNavigateToChat,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(25.dp))

        Text(
            text = "¡Cada entrenamiento cuenta!",
            color = GymudYellow,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(15.dp))
    }
}

@Composable
fun HomeOption(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(100.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = GymudSurface
        ),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = GymudYellow,
                modifier = Modifier.size(27.dp)
            )

            Spacer(modifier = Modifier.height(7.dp))

            Text(
                text = title,
                color = Color.White,
                fontSize = 13.sp
            )
        }
    }
}
