package com.zapata.zapata_actividad05.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zapata.zapata_actividad05.ui.UiEvent
import com.zapata.zapata_actividad05.ui.CursoViewModel
import com.zapata.zapata_actividad05.data.local.Curso
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListScreen(
    vm: CursoViewModel,
    onAdd: () -> Unit,
    onEdit: (Int) -> Unit
) {
    val cursos by vm.cursos.collectAsState()
    val search by vm.searchQuery.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // ---- EVENTOS ----
    LaunchedEffect(Unit) {
        vm.events.collectLatest { ev ->
            when (ev) {
                is UiEvent.ShowSnackbar -> {
                    scope.launch {
                        snackbarHostState.showSnackbar(ev.message)
                    }
                }
                UiEvent.NavigateBack -> {}
            }
        }
    }

    var cursoToDelete by remember { mutableStateOf<Curso?>(null) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) {
                Icon(Icons.Default.Add, contentDescription = "Agregar")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(title = { Text("Cursos (Room)") })
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(12.dp)
        ) {

            OutlinedTextField(
                value = search,
                onValueChange = { vm.setSearchQuery(it) },
                label = { Text("Buscar por nombre o docente") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (cursos.isEmpty()) {
                Text("No hay cursos. Pulsa + para agregar.")
            } else {
                LazyColumn {
                    items(cursos) { curso ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            onClick = { onEdit(curso.idCurso) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(curso.nombreCurso, style = MaterialTheme.typography.titleMedium)
                                    Text("Docente: ${curso.docente ?: "-"}", style = MaterialTheme.typography.bodySmall)
                                    Text("Código: ${curso.codigoCurso} • Créditos: ${curso.creditos}", style = MaterialTheme.typography.bodySmall)
                                    Text("Ciclo: ${curso.ciclo ?: "-"}",
                                        style = MaterialTheme.typography.bodySmall)
                                }
                                Row {
                                    IconButton(onClick = { onEdit(curso.idCurso) }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Editar")
                                    }
                                    IconButton(onClick = { cursoToDelete = curso }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Eliminar")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // ---- DIALOGO DE ELIMINACIÓN ----
    if (cursoToDelete != null) {
        AlertDialog(
            onDismissRequest = { cursoToDelete = null },
            title = { Text("Confirmar eliminación") },
            text = { Text("¿Eliminar el curso \"${cursoToDelete?.nombreCurso}\"?") },
            confirmButton = {
                TextButton(onClick = {
                    cursoToDelete?.let { vm.deleteCurso(it) }
                    cursoToDelete = null
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { cursoToDelete = null }) { Text("Cancelar") }
            }
        )
    }
}
