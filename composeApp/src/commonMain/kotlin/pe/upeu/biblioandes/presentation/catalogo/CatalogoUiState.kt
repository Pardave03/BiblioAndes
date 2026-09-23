package pe.upeu.biblioandes.presentation.catalogo

import pe.upeu.biblioandes.domain.model.Libro

/** Estados de UI para [CatalogoScreen]. */
sealed class CatalogoUiState {
    data object Cargando : CatalogoUiState()
    data class Contenido(
        val libros: List<Libro>,
        val categorias: List<String>
    ) : CatalogoUiState()
    data object Vacio : CatalogoUiState()
    data class Error(val mensaje: String) : CatalogoUiState()
}
