
package com.example.gymud

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.gymud.data.model.User
import com.example.gymud.screens.admin.*
import com.example.gymud.screens.auth.*
import com.example.gymud.screens.trainer.*
import com.example.gymud.screens.user.*
import com.example.gymud.viewmodel.AdminViewModel
import com.example.gymud.viewmodel.AuthState
import com.example.gymud.viewmodel.AuthViewModel
import com.example.gymud.viewmodel.ProgressViewModel
import com.example.gymud.viewmodel.RoutineViewModel
import com.example.gymud.viewmodel.TrainerViewModel
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val authViewModel: AuthViewModel = viewModel()
                    val authState by authViewModel.authState.collectAsState()
                    val context = LocalContext.current

                    var currentUserName by remember {
                        mutableStateOf("Usuario")
                    }

                    var currentUserId by remember {
                        mutableStateOf("")
                    }

                    var selectedChatUser by remember {
                        mutableStateOf<User?>(null)
                    }

                    val firestore = FirebaseFirestore.getInstance()

                    // Open the assigned trainer's conversation for a client
                    fun openAssignedTrainerChat() {
                        if (currentUserId.isBlank()) {
                            Toast.makeText(
                                context,
                                "No se pudo identificar al usuario.",
                                Toast.LENGTH_SHORT
                            ).show()
                            return
                        }

                        firestore.collection("users")
                            .document(currentUserId)
                            .get()
                            .addOnSuccessListener { clientDocument ->

                                val trainerId =
                                    clientDocument.getString("trainerId")

                                if (trainerId.isNullOrBlank()) {
                                    Toast.makeText(
                                        context,
                                        "Todavía no tienes un entrenador asignado.",
                                        Toast.LENGTH_LONG
                                    ).show()
                                    return@addOnSuccessListener
                                }

                                firestore.collection("users")
                                    .document(trainerId)
                                    .get()
                                    .addOnSuccessListener { trainerDocument ->

                                        val trainer = trainerDocument
                                            .toObject(User::class.java)
                                            ?.copy(uid = trainerDocument.id)

                                        if (trainer == null ||
                                            trainer.role != "TRAINER"
                                        ) {
                                            Toast.makeText(
                                                context,
                                                "No se encontró tu entrenador.",
                                                Toast.LENGTH_LONG
                                            ).show()
                                            return@addOnSuccessListener
                                        }

                                        selectedChatUser = trainer
                                        navController.navigate("chat_screen")
                                    }
                                    .addOnFailureListener { error ->
                                        Toast.makeText(
                                            context,
                                            "Error al buscar entrenador: ${error.localizedMessage}",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                            }
                            .addOnFailureListener { error ->
                                Toast.makeText(
                                    context,
                                    "Error al consultar usuario: ${error.localizedMessage}",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                    }

                    LaunchedEffect(authState) {
                        when (authState) {
                            is AuthState.Success -> {
                                val uid = (authState as AuthState.Success).uid

                                currentUserId = uid

                                firestore.collection("users")
                                    .document(uid)
                                    .get()
                                    .addOnSuccessListener { document ->

                                        val role =
                                            document.getString("role") ?: "USER"

                                        currentUserName =
                                            document.getString("name") ?: "Usuario"

                                        selectedChatUser = null

                                        val destination = when (role) {
                                            "ADMIN" -> "admin_home"
                                            "TRAINER" -> "trainer_home"
                                            else -> "user_home"
                                        }

                                        navController.navigate(destination) {
                                            popUpTo("login") {
                                                inclusive = false
                                            }
                                            launchSingleTop = true
                                        }

                                        authViewModel.resetState()
                                    }
                                    .addOnFailureListener {
                                        Toast.makeText(
                                            context,
                                            "No se pudieron cargar los datos del usuario.",
                                            Toast.LENGTH_LONG
                                        ).show()

                                        authViewModel.resetState()
                                    }
                            }

                            is AuthState.PasswordResetSent -> {
                                Toast.makeText(
                                    context,
                                    "A password reset link was sent to your email address.",
                                    Toast.LENGTH_LONG
                                ).show()

                                authViewModel.resetState()
                                navController.popBackStack()
                            }

                            is AuthState.Error -> {
                                Toast.makeText(
                                    context,
                                    (authState as AuthState.Error).message,
                                    Toast.LENGTH_LONG
                                ).show()

                                authViewModel.resetState()
                            }

                            else -> {}
                        }
                    }

                    val isLoading = authState is AuthState.Loading

                    NavHost(
                        navController = navController,
                        startDestination = "login"
                    ) {

                        // AUTH
                        composable("login") {
                            LoginScreen(
                                onLoginClick = { email, password ->
                                    authViewModel.login(email, password)
                                },
                                onNavigateToRegister = {
                                    navController.navigate("register")
                                },
                                onNavigateToForgotPassword = {
                                    navController.navigate("forgot_password")
                                },
                                isLoading = isLoading
                            )
                        }

                        composable("register") {
                            RegisterScreen(
                                onRegisterClick = { name, email, password ->
                                    authViewModel.register(name, email, password)
                                },
                                onNavigateToLogin = {
                                    navController.popBackStack()
                                },
                                isLoading = isLoading
                            )
                        }

                        composable("forgot_password") {
                            ForgotPasswordScreen(
                                onSendResetClick = { email ->
                                    authViewModel.resetPassword(email)
                                },
                                onNavigateBack = {
                                    navController.popBackStack()
                                },
                                isLoading = isLoading
                            )
                        }

                        // USER
                        composable("user_home") {
                            UserHomeScreen(
                                userName = currentUserName,
                                onNavigateToRoutine = {
                                    navController.navigate("user_routine")
                                },
                                onNavigateToProgress = {
                                    navController.navigate("user_progress")
                                },
                                onNavigateToMembership = {
                                    navController.navigate("user_membership")
                                },
                                onNavigateToChat = {
                                    openAssignedTrainerChat()
                                },
                                onLogout = {
                                    authViewModel.logout()
                                    currentUserId = ""
                                    selectedChatUser = null

                                    navController.navigate("login") {
                                        popUpTo("login") {
                                            inclusive = false
                                        }
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }

                        composable("user_routine") {
                            val routineViewModel: RoutineViewModel = viewModel()
                            UserRoutineScreen(
                                userId = currentUserId,
                                routineViewModel = routineViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable("user_progress") {
                            val progressViewModel: ProgressViewModel = viewModel()

                            ProgressScreen(
                                userId = currentUserId,
                                progressViewModel = progressViewModel
                            )
                        }

                        composable("user_membership") {
                            MembershipScreen(
                                userId = currentUserId,
                                userName = currentUserName
                            )
                        }

                        // TRAINER
                        composable("trainer_home") {
                            TrainerHomeScreen(
                                trainerName = currentUserName,
                                onNavigateToAssign = {
                                    navController.navigate("assign_routine")
                                },
                                onNavigateToChat = {
                                    navController.navigate("trainer_clients")
                                },
                                onLogout = {
                                    authViewModel.logout()
                                    currentUserId = ""
                                    selectedChatUser = null

                                    navController.navigate("login") {
                                        popUpTo("login") {
                                            inclusive = false
                                        }
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }

                        composable("assign_routine") {
                            val routineViewModel: RoutineViewModel = viewModel()
                            AssignRoutineScreen(
                                trainerId = currentUserId,
                                routineViewModel = routineViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        // Trainer's assigned clients
                        composable("trainer_clients") {
                            val trainerViewModel: TrainerViewModel = viewModel()

                            TrainerClientsScreen(
                                trainerId = currentUserId,
                                trainerViewModel = trainerViewModel,
                                onClientSelected = { client ->
                                    selectedChatUser = client
                                    navController.navigate("chat_screen")
                                },
                                onBack = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        // Shared chat screen for both roles
                        composable("chat_screen") {
                            ChatScreen(
                                userId = currentUserId,
                                otherUserId = selectedChatUser?.uid ?: "",
                                otherUserName = selectedChatUser?.name ?: "Mensajes",
                                onBack = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        // ADMIN
                        composable("admin_home") {
                            val adminViewModel: AdminViewModel = viewModel()

                            AdminDashboardScreen(
                                onNavigateToUsers = {
                                    navController.navigate("admin_users")
                                },
                                onNavigateToInventory = {
                                    navController.navigate("admin_inventory")
                                },
                                onLogout = {
                                    authViewModel.logout()
                                    currentUserId = ""
                                    selectedChatUser = null

                                    navController.navigate("login") {
                                        popUpTo("login") {
                                            inclusive = false
                                        }
                                        launchSingleTop = true
                                    }
                                },
                                adminViewModel = adminViewModel
                            )
                        }

                        composable("admin_users") {
                            val adminViewModel: AdminViewModel = viewModel()

                            UserManagementScreen(
                                adminViewModel = adminViewModel,
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable("admin_inventory") {
                            val adminViewModel: AdminViewModel = viewModel()

                            InventoryScreen(
                                adminViewModel = adminViewModel,
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
