package pe.upeu.biblioandes.presentation.catalogo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pe.upeu.biblioandes.domain.model.Libro
import pe.upeu.biblioandes.domain.usecase.ObtenerCatalogoUseCase

/**
 * ViewModel del catálogo de libros.
 *
 * Responsabilidades:
 * - Cargar el catálogo completo con retardo simulado de 800 ms.
 * - Filtrar por texto de búsqueda (sin distinción de mayúsculas ni tildes — RF-02).
 * - Filtrar por categoría mediante chips (RF-02).
 * - Exponer estados: Cargando → Contenido | Vacío | Error.
 * - Permitir simular un error de red para demostrar el estado [CatalogoUiState.Error].
 */
class CatalogoViewModel(
    private val obtenerCatalogoUseCase: ObtenerCatalogoUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<CatalogoUiState>(CatalogoUiState.Cargando)
    val uiState: StateFlow<CatalogoUiState> = _uiState.asStateFlow()

    private val _busqueda = MutableStateFlow("")
    val busqueda: StateFlow<String> = _busqueda.asStateFlow()

    private val _categoriaSeleccionada = MutableStateFlow<String?>(null)
    val categoriaSeleccionada: StateFlow<String?> = _categoriaSeleccionada.asStateFlow()

    private var todosLosLibros: List<Libro> = emptyList()

    init {
        cargarCatalogo()
    }

    // ─── Carga ────────────────────────────────────────────────────────────────

    fun cargarCatalogo() {
        viewModelScope.launch {
            _uiState.value = CatalogoUiState.Cargando
            try {
                todosLosLibros = obtenerCatalogoUseCase()
                aplicarFiltros()
            } catch (e: Exception) {
                _uiState.value = CatalogoUiState.Error(
                    e.message ?: "Error al cargar el catálogo."
                )
            }
        }
    }

    /** Simula un error de red para demostrar el estado [CatalogoUiState.Error]. */
    fun simularError() {
        _uiState.value = CatalogoUiState.Error(
            "Error simulado de conexión. Verifica tu red e intenta de nuevo."
        )
    }

    // ─── Filtros ──────────────────────────────────────────────────────────────

    fun onBusquedaChange(query: String) {
        _busqueda.value = query
        aplicarFiltros()
    }

    fun onCategoriaChange(categoria: String?) {
        _categoriaSeleccionada.value = categoria
        aplicarFiltros()
    }

    private fun aplicarFiltros() {
        val query     = _busqueda.value.normalizar()
        val categoria = _categoriaSeleccionada.value

        val filtrados = todosLosLibros.filter { libro ->
            val coincideBusqueda = query.isBlank() ||
                libro.titulo.normalizar().contains(query) ||
                libro.autor.normalizar().contains(query)
            val coincideCategoria = categoria == null || libro.categoria == categoria
            coincideBusqueda && coincideCategoria
        }

        val categorias = todosLosLibros
            .map { it.categoria }
            .distinct()
            .sorted()

        _uiState.value = if (filtrados.isEmpty()) {
            CatalogoUiState.Vacio
        } else {
            CatalogoUiState.Contenido(filtrados, categorias)
        }
    }

    // ─── Normalización de texto (RF-02) ───────────────────────────────────────

    private fun String.normalizar(): String = this
        .lowercase()
        .replace('á', 'a').replace('é', 'e').replace('í', 'i')
        .replace('ó', 'o').replace('ú', 'u').replace('ñ', 'n')
        .replace('ü', 'u')
}
