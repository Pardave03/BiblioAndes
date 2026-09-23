package pe.upeu.biblioandes.domain.usecase

import pe.upeu.biblioandes.domain.model.Libro
import pe.upeu.biblioandes.domain.repository.BibliotecaRepository

/**
 * Caso de uso: Obtener el catálogo completo de libros.
 *
 * Delega directamente al repositorio. No aplica filtros —
 * el filtrado por búsqueda y categoría es responsabilidad
 * de la capa de presentación ([pe.upeu.biblioandes.presentation.catalogo.CatalogoViewModel]).
 */
class ObtenerCatalogoUseCase(private val repository: BibliotecaRepository) {
    suspend operator fun invoke(): List<Libro> = repository.obtenerCatalogo()
}
