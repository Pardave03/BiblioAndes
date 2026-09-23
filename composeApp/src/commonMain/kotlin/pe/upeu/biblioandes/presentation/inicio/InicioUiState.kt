package pe.upeu.biblioandes.presentation.inicio

import pe.upeu.biblioandes.domain.model.Estudiante
import pe.upeu.biblioandes.domain.model.Libro
import pe.upeu.biblioandes.domain.model.Prestamo

/** Estados de UI para [InicioScreen]. */
sealed class InicioUiState {
    data object Cargando : InicioUiState()
    data class Contenido(
        val estudiante: Estudiante,
        val libroDestacado: Libro?,
        val prestamos: List<Prestamo>
    ) : InicioUiState()
    data class Error(val mensaje: String) : InicioUiState()
}
