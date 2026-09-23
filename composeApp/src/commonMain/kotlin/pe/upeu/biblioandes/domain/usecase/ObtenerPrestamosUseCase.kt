package pe.upeu.biblioandes.domain.usecase

import pe.upeu.biblioandes.domain.model.Prestamo
import pe.upeu.biblioandes.domain.repository.BibliotecaRepository

/**
 * Caso de uso: Obtener todos los préstamos del estudiante autenticado.
 *
 * Delega al repositorio sin aplicar filtros. El filtrado por estado
 * (Activo / Devuelto / Vencido) es responsabilidad del ViewModel.
 */
class ObtenerPrestamosUseCase(private val repository: BibliotecaRepository) {
    suspend operator fun invoke(): List<Prestamo> = repository.obtenerPrestamos()
}
