package com.zapata.zapata_actividad05.ui


import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.zapata.zapata_actividad05.data.local.AppDatabase
import com.zapata.zapata_actividad05.data.local.Curso
import com.zapata.zapata_actividad05.data.repository.CursoRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch


data class CursoFormState(
    val idCurso: Int? = null,
    val nombreCurso: String = "",
    val creditos: String = "1",
    val docente: String = "",
    val horasSemanales: String = "",
    val ciclo: String = "I",
    val codigoCurso: String = ""
)

class CursoViewModel(application: Application) : AndroidViewModel(application) {

    private val repo: CursoRepository
    init {
        val db = AppDatabase.getDatabase(application)
        repo = CursoRepository(db.cursoDao())
    }

    // Search
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    fun setSearchQuery(q: String) {
        _searchQuery.value = q
    }

    // Courses flow (reactive to search)
    val cursos: StateFlow<List<Curso>> =
        _searchQuery
            .debounce(200)
            .flatMapLatest { query ->
                if (query.isBlank()) repo.getAllFlow()
                else repo.searchFlow(query)
            }
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Form state
    private val _form = MutableStateFlow(CursoFormState())
    val form: StateFlow<CursoFormState> = _form.asStateFlow()

    fun loadForEdit(id: Int) {
        viewModelScope.launch {
            val c = repo.findById(id)
            c?.let {
                _form.value = CursoFormState(
                    idCurso = it.idCurso,
                    nombreCurso = it.nombreCurso,
                    creditos = it.creditos.toString(),
                    docente = it.docente ?: "",
                    horasSemanales = it.horasSemanales?.toString() ?: "",
                    ciclo = it.ciclo ?: "I",
                    codigoCurso = it.codigoCurso
                )
            }
        }
    }

    fun updateForm(update: CursoFormState.() -> CursoFormState) {
        _form.value = _form.value.update()
    }

    // Events
    private val _events = MutableSharedFlow<UiEvent>()
    val events = _events.asSharedFlow()

    // Validate & Save
    fun saveCurso() {
        val s = _form.value
        viewModelScope.launch {
            // Validations
            if (s.nombreCurso.isBlank()) {
                _events.emit(UiEvent.ShowSnackbar("El nombre del curso es obligatorio"))
                return@launch
            }
            val creditosInt = s.creditos.toIntOrNull() ?: -1
            if (creditosInt < 1) {
                _events.emit(UiEvent.ShowSnackbar("Créditos debe ser >= 1"))
                return@launch
            }
            if (s.codigoCurso.length != 6) {
                _events.emit(UiEvent.ShowSnackbar("Código debe tener 6 caracteres"))
                return@launch
            }
            // unique code: check existing
            val existing = repo.findByCodigo(s.codigoCurso)
            if (existing != null && (s.idCurso == null || existing.idCurso != s.idCurso)) {
                _events.emit(UiEvent.ShowSnackbar("Código ya registrado"))
                return@launch
            }

            val curso = Curso(
                idCurso = s.idCurso ?: 0,
                nombreCurso = s.nombreCurso.trim(),
                creditos = creditosInt,
                docente = s.docente.ifBlank { null },
                horasSemanales = s.horasSemanales.toIntOrNull(),
                ciclo = s.ciclo,
                codigoCurso = s.codigoCurso.trim()
            )

            val result = if (s.idCurso == null) {
                repo.insert(curso)
            } else {
                repo.update(curso)
            }

            result.fold(
                onSuccess = {
                    _events.emit(UiEvent.ShowSnackbar("Guardado correctamente"))
                    _events.emit(UiEvent.NavigateBack)
                },
                onFailure = { ex ->
                    _events.emit(UiEvent.ShowSnackbar("Error: ${ex.message ?: "ocurrió un error"}"))
                }
            )
        }
    }

    fun deleteCurso(curso: Curso) {
        viewModelScope.launch {
            val res = repo.delete(curso)
            res.fold(
                onSuccess = { _events.emit(UiEvent.ShowSnackbar("Eliminado")) },
                onFailure = { _events.emit(UiEvent.ShowSnackbar("Error al eliminar: ${it.message}")) }
            )
        }
    }

    fun resetForm() {
        _form.value = CursoFormState()
    }
}
