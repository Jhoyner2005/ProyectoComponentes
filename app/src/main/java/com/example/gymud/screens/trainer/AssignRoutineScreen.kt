package com.example.gymud.screens.trainer

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gymud.data.model.Exercise
import com.example.gymud.data.model.ExerciseCatalog
import com.example.gymud.data.model.Routine
import com.example.gymud.data.model.User
import com.example.gymud.screens.common.*
import com.example.gymud.viewmodel.RoutineViewModel

@Composable
fun AssignRoutineScreen(
    trainerId: String,
    routineViewModel: RoutineViewModel = viewModel(),
    onBack: () -> Unit = {}
) {
    val context = LocalContext.current
    val assignedClients by routineViewModel.assignedClients.collectAsState()
    val isLoading by routineViewModel.isLoading.collectAsState()
    val errorMessage by routineViewModel.errorMessage.collectAsState()
    val successMessage by routineViewModel.successMessage.collectAsState()

    var selectedClient by remember { mutableStateOf<User?>(null) }
    var routineTitle by remember { mutableStateOf("") }
    var routineCategory by remember { mutableStateOf("Full Body") }

    var expandedClientMenu by remember { mutableStateOf(false) }
    var expandedCategoryMenu by remember { mutableStateOf(false) }

    // Map of exercise ID to selected Exercise (with customized sets/reps)
    val selectedExercises = remember { mutableStateMapOf<String, Exercise>() }

    val categories = listOf("Full Body", "Piernas", "Pecho", "Espalda", "Brazos", "Hombros", "Abdomen")

    LaunchedEffect(trainerId) {
        routineViewModel.loadAssignedClients(trainerId)
    }

    LaunchedEffect(errorMessage, successMessage) {
        errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            routineViewModel.clearMessages()
        }
        successMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            routineViewModel.clearMessages()
            onBack()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GymudDark)
            .padding(20.dp)
    ) {
        // Top Bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = GymudYellow)
            }
            Spacer(modifier = Modifier.width(4.dp))
            Column {
                Text(
                    text = "Asignar Rutina",
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Crea y asigna ejercicios personalizados",
                    color = Color.Gray,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (assignedClients.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No tienes clientes asignados para crearles rutinas.",
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Seleccionador de Cliente
                //
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column {
                            Text(
                                text = "1. Seleccionar Cliente",
                                color = GymudYellow,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            Box(modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = { expandedClientMenu = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                                ) {
                                    Text(
                                        text = selectedClient?.name?.ifEmpty { selectedClient?.email } ?: "Seleccionar cliente...",
                                        modifier = Modifier.weight(1f),
                                        color = if (selectedClient != null) Color.White else Color.Gray
                                    )
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = GymudYellow)
                                }

                                DropdownMenu(
                                    expanded = expandedClientMenu,
                                    onDismissRequest = { expandedClientMenu = false },
                                    modifier = Modifier.background(GymudSurface)
                                ) {
                                    assignedClients.forEach { client ->
                                        DropdownMenuItem(
                                            text = {
                                                Column {
                                                    Text(text = client.name.ifEmpty { "Cliente" }, color = Color.White, fontWeight = FontWeight.Bold)
                                                    Text(text = client.email, color = Color.Gray, fontSize = 11.sp)
                                                }
                                            },
                                            onClick = {
                                                selectedClient = client
                                                expandedClientMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. Detalles de la Rutina
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column {
                            Text(
                                text = "2. Detalles de la Rutina",
                                color = GymudYellow,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = routineTitle,
                                onValueChange = { routineTitle = it },
                                placeholder = { Text("Ej. Rutina de Pecho y Tríceps", color = Color.Gray) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                colors = TextFieldDefaults.colors(
                                    unfocusedContainerColor = GymudSurface,
                                    focusedContainerColor = GymudSurface,
                                    focusedIndicatorColor = GymudYellow,
                                    unfocusedIndicatorColor = Color.Transparent,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                ),
                                shape = RoundedCornerShape(10.dp)
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Box(modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = { expandedCategoryMenu = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                                ) {
                                    Text(text = "Categoría: $routineCategory", modifier = Modifier.weight(1f))
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = GymudYellow)
                                }

                                DropdownMenu(
                                    expanded = expandedCategoryMenu,
                                    onDismissRequest = { expandedCategoryMenu = false },
                                    modifier = Modifier.background(GymudSurface)
                                ) {
                                    categories.forEach { cat ->
                                        DropdownMenuItem(
                                            text = { Text(cat, color = if (cat == routineCategory) GymudYellow else Color.White, fontWeight = FontWeight.Bold) },
                                            onClick = {
                                                routineCategory = cat
                                                expandedCategoryMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Selección de Ejercicios del Catálogo
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "3. Seleccionar Ejercicios (${selectedExercises.size} añadidos)",
                            color = GymudYellow,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }

                items(ExerciseCatalog.exercises, key = { it.id }) { exercise ->
                    val isSelected = selectedExercises.containsKey(exercise.id)
                    val currentEx = selectedExercises[exercise.id] ?: exercise

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (isSelected) {
                                    selectedExercises.remove(exercise.id)
                                } else {
                                    selectedExercises[exercise.id] = exercise
                                }
                            },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) GymudSurface.copy(alpha = 0.9f) else GymudSurface
                        ),
                        border = if (isSelected) BorderStroke(1.5.dp, GymudYellow) else null
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = exercise.name,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "${exercise.category} • ${currentEx.sets} series x ${currentEx.reps} reps",
                                    color = if (isSelected) GymudYellow else Color.Gray,
                                    fontSize = 11.sp
                                )
                            }


                            if (isSelected) {
                                Surface(
                                    color = GymudYellow,
                                    shape = RoundedCornerShape(50.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Seleccionado",
                                        tint = Color.Black,
                                        modifier = Modifier.padding(4.dp).size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Botón Guardar / Asignar
        Button(
            onClick = {
                if (selectedClient == null) {
                    Toast.makeText(context, "Por favor seleccione un cliente", Toast.LENGTH_SHORT).show()
                    return@Button
                }
                if (routineTitle.isBlank()) {
                    Toast.makeText(context, "Ingrese un título para la rutina", Toast.LENGTH_SHORT).show()
                    return@Button
                }
                if (selectedExercises.isEmpty()) {
                    Toast.makeText(context, "Seleccione al menos un ejercicio", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                val routine = Routine(
                    userId = selectedClient!!.uid,
                    trainerId = trainerId,
                    title = routineTitle.trim(),
                    category = routineCategory,
                    exercises = selectedExercises.values.toList()
                )

                routineViewModel.saveRoutine(routine) { success ->
                    if (success) {
                        // Success toast and navigation handled via LaunchedEffect
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = GymudYellow, contentColor = Color.Black),
            shape = RoundedCornerShape(12.dp),
            enabled = !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.Black)
            } else {
                Text("Asignar Rutina al Cliente", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}
