package pe.upeu.biblioandes.presentation.prestamos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pe.upeu.biblioandes.domain.model.EstadoPrestamo
import pe.upeu.biblioandes.domain.model.Prestamo
import pe.upeu.biblioandes.domain.usecase.ObtenerPrestamosUseCase

/**
 * ViewModel de la pantalla de préstamos del estudiante.
 *
 * Permite filtrar los préstamos por estado (Todos / Activos / Devueltos / Vencidos).
 * El filtrado es local —no realiza llamadas adicionales al repositorio— para
 * brindar una experiencia fluida e instantánea al usuario.
 */
class PrestamosViewModel(
    private val obtenerPrestamosUseCase: ObtenerPrestamosUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<PrestamosUiState>(PrestamosUiState.Cargando)
    val uiState: StateFlow<PrestamosUiState> = _uiState.asStateFlow()

    private val _filtro = MutableStateFlow(FiltroPrestamo.Todos)
    val filtro: StateFlow<FiltroPrestamo> = _filtro.asStateFlow()

    private var todosPrestamos: List<Prestamo> = emptyList()

    init {
        cargarPrestamos()
    }

    fun cargarPrestamos() {
        viewModelScope.launch {
            _uiState.value = PrestamosUiState.Cargando
            try {
                todosPrestamos = obtenerPrestamosUseCase()
                aplicarFiltro()
            } catch (e: Exception) {
                _uiState.value = PrestamosUiState.Error(
                    e.message ?: "Error al cargar los préstamos."
                )
            }
        }
    }

    fun onFiltroChange(filtro: FiltroPrestamo) {
        _filtro.value = filtro
        aplicarFiltro()
    }

    private fun aplicarFiltro() {
        val filtrados = when (_filtro.value) {
            FiltroPrestamo.Todos      -> todosPrestamos
            FiltroPrestamo.Activos    -> todosPrestamos.filter { it.estado is EstadoPrestamo.Activo }
            FiltroPrestamo.Devueltos  -> todosPrestamos.filter { it.estado is EstadoPrestamo.Devuelto }
            FiltroPrestamo.Vencidos   -> todosPrestamos.filter { it.estado is EstadoPrestamo.Vencido }
        }

        _uiState.value = if (filtrados.isEmpty()) {
            PrestamosUiState.Vacio
        } else {
            PrestamosUiState.Contenido(filtrados)
        }
    }
}
