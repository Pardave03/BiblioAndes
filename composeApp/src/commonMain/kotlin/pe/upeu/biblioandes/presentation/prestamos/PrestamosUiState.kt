package pe.upeu.biblioandes.presentation.prestamos

import pe.upeu.biblioandes.domain.model.EstadoPrestamo
import pe.upeu.biblioandes.domain.model.Prestamo

/** Filtro aplicable a la lista de préstamos. */
enum class FiltroPrestamo(val etiqueta: String) {
    Todos("Todos"),
    Activos("Activos"),
    Devueltos("Devueltos"),
    Vencidos("Vencidos")
}

/** Estados de UI para [PrestamosScreen]. */
sealed class PrestamosUiState {
    data object Cargando : PrestamosUiState()
    data class Contenido(val prestamos: List<Prestamo>) : PrestamosUiState()
    data object Vacio : PrestamosUiState()
    data class Error(val mensaje: String) : PrestamosUiState()
}
