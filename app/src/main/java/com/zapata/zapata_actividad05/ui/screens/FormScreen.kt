package com.zapata.zapata_actividad05.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zapata.zapata_actividad05.ui.CursoViewModel
import com.zapata.zapata_actividad05.ui.UiEvent
import com.zapata.zapata_actividad05.ui.components.SimpleTextField
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormScreen(
    vm: CursoViewModel,
    onBack: () -> Unit
) {
    val form by vm.form.collectAsState()

    // Material 3 usa SnackbarHostState
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Eventos desde el ViewModel
    LaunchedEffect(Unit) {
        vm.events.collectLatest { ev ->
            when (ev) {
                is UiEvent.ShowSnackbar -> {
                    scope.launch {
                        snackbarHostState.showSnackbar(ev.message)
                    }
                }
                is UiEvent.NavigateBack -> onBack()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (form.idCurso == null) "Nuevo Curso"
                        else "Editar Curso"
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Atrás")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) } // ← M3 correcto
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {

            SimpleTextField(
                value = form.nombreCurso,
                onValueChange = { vm.updateForm { copy(nombreCurso = it) } },
                label = "Nombre del Curso"
            )

            Spacer(Modifier.height(8.dp))

            SimpleTextField(
                value = form.creditos,
                onValueChange = {
                    vm.updateForm { copy(creditos = it.filter { ch -> ch.isDigit() }) }
                },
                label = "Créditos",
                keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
            )

            Spacer(Modifier.height(8.dp))

            SimpleTextField(
                value = form.docente,
                onValueChange = { vm.updateForm { copy(docente = it) } },
                label = "Docente"
            )

            Spacer(Modifier.height(8.dp))

            SimpleTextField(
                value = form.horasSemanales,
                onValueChange = {
                    vm.updateForm { copy(horasSemanales = it.filter { ch -> ch.isDigit() }) }
                },
                label = "Horas semanales",
                keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
            )

            Spacer(Modifier.height(8.dp))

            // Ciclos
            var expanded by remember { mutableStateOf(false) }
            val ciclos = listOf("I", "II", "III", "IV", "V", "VI")

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {

                OutlinedTextField(
                    readOnly = true,
                    value = form.ciclo ?: "I",
                    onValueChange = {},
                    label = { Text("Ciclo") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    ciclos.forEach { c ->
                        DropdownMenuItem(
                            text = { Text(c) },
                            onClick = {
                                vm.updateForm { copy(ciclo = c) }
                                expanded = false
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            SimpleTextField(
                value = form.codigoCurso,
                onValueChange = {
                    vm.updateForm { copy(codigoCurso = it.trim()) }
                },
                label = "Código (6 caracteres)",
                keyboardType = androidx.compose.ui.text.input.KeyboardType.Ascii
            )

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Button(onClick = onBack) { Text("Cancelar") }
                Button(onClick = { vm.saveCurso() }) { Text("Guardar") }
            }
        }
    }
}
