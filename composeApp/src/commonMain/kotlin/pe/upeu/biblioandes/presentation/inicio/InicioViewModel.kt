package pe.upeu.biblioandes.presentation.inicio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pe.upeu.biblioandes.domain.repository.BibliotecaRepository

/**
 * ViewModel de la pantalla de inicio.
 *
 * Carga en paralelo el perfil del estudiante, el catálogo (para encontrar el libro
 * destacado con más ejemplares disponibles) y la lista de préstamos (para mostrar
 * un resumen de estados).
 *
 * Expone el estado de UI como [StateFlow] para ser colectado por [InicioScreen].
 */
class InicioViewModel(
    private val repository: BibliotecaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<InicioUiState>(InicioUiState.Cargando)
    val uiState: StateFlow<InicioUiState> = _uiState.asStateFlow()

    init {
        cargarDatos()
    }

    fun cargarDatos() {
        viewModelScope.launch {
            _uiState.value = InicioUiState.Cargando
            try {
                coroutineScope {
                    val estudianteDeferred = async { repository.obtenerEstudiante() }
                    val catalogoDeferred   = async { repository.obtenerCatalogo() }
                    val prestamosDeferred  = async { repository.obtenerPrestamos() }

                    val estudiante = estudianteDeferred.await()
                    val catalogo   = catalogoDeferred.await()
                    val prestamos  = prestamosDeferred.await()

                    // Libro destacado: mayor número de ejemplares disponibles
                    val libroDestacado = catalogo.maxByOrNull { it.ejemplaresDisponibles }

                    _uiState.value = InicioUiState.Contenido(
                        estudiante    = estudiante,
                        libroDestacado = libroDestacado,
                        prestamos     = prestamos
                    )
                }
            } catch (e: Exception) {
                _uiState.value = InicioUiState.Error(
                    e.message ?: "Error al cargar los datos de inicio."
                )
            }
        }
    }
}
