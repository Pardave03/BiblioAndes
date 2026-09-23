package pe.upeu.biblioandes.presentation.detalle

import pe.upeu.biblioandes.domain.model.Libro

/** Estados de UI para [DetalleLibroScreen]. */
sealed class DetalleLibroUiState {
    data object Cargando : DetalleLibroUiState()
    data class Contenido(val libro: Libro) : DetalleLibroUiState()
    data class Error(val mensaje: String) : DetalleLibroUiState()
}
