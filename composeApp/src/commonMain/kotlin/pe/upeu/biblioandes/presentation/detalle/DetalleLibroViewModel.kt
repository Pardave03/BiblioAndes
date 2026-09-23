package pe.upeu.biblioandes.presentation.detalle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pe.upeu.biblioandes.domain.usecase.ObtenerCatalogoUseCase
import pe.upeu.biblioandes.domain.usecase.SolicitarPrestamoUseCase

/**
 * ViewModel de la pantalla de detalle de libro.
 *
 * Gestiona:
 * - Carga del libro por ID desde el catálogo.
 * - Visibilidad del diálogo de confirmación de préstamo.
 * - Solicitud de préstamo delegada a [SolicitarPrestamoUseCase] (RN-01..04).
 * - Mensajes de resultado (éxito o error) para mostrar al usuario.
 */
class DetalleLibroViewModel(
    private val solicitarPrestamoUseCase: SolicitarPrestamoUseCase,
    private val obtenerCatalogoUseCase: ObtenerCatalogoUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<DetalleLibroUiState>(DetalleLibroUiState.Cargando)
    val uiState: StateFlow<DetalleLibroUiState> = _uiState.asStateFlow()

    private val _mostrarDialogo = MutableStateFlow(false)
    val mostrarDialogo: StateFlow<Boolean> = _mostrarDialogo.asStateFlow()

    /** Mensaje de resultado a mostrar en un Snackbar. `null` → sin mensaje. */
    private val _mensajeResultado = MutableStateFlow<String?>(null)
    val mensajeResultado: StateFlow<String?> = _mensajeResultado.asStateFlow()

    private val _solicitando = MutableStateFlow(false)
    val solicitando: StateFlow<Boolean> = _solicitando.asStateFlow()

    // ─── Carga ────────────────────────────────────────────────────────────────

    fun cargarLibro(libroId: Int) {
        viewModelScope.launch {
            _uiState.value = DetalleLibroUiState.Cargando
            try {
                val libros = obtenerCatalogoUseCase()
                val libro  = libros.find { it.id == libroId }
                _uiState.value = if (libro != null) {
                    DetalleLibroUiState.Contenido(libro)
                } else {
                    DetalleLibroUiState.Error("Libro con id=$libroId no encontrado.")
                }
            } catch (e: Exception) {
                _uiState.value = DetalleLibroUiState.Error(
                    e.message ?: "Error al cargar el detalle del libro."
                )
            }
        }
    }

    // ─── Diálogo de confirmación ──────────────────────────────────────────────

    fun mostrarConfirmacion()  { _mostrarDialogo.value = true  }
    fun ocultarConfirmacion()  { _mostrarDialogo.value = false }

    // ─── Solicitar préstamo ───────────────────────────────────────────────────

    fun solicitarPrestamo(libroId: Int) {
        viewModelScope.launch {
            _mostrarDialogo.value = false
            _solicitando.value = true
            val resultado = solicitarPrestamoUseCase(libroId)
            _solicitando.value = false

            resultado.fold(
                onSuccess = {
                    _mensajeResultado.value = "✅ ¡Préstamo solicitado! Devuélvelo antes del ${it.fechaLimite}."
                    // Recargar libro para reflejar la reducción de ejemplares
                    cargarLibro(libroId)
                },
                onFailure = { e ->
                    _mensajeResultado.value = "❌ ${e.message}"
                }
            )
        }
    }

    fun limpiarMensaje() { _mensajeResultado.value = null }
}
