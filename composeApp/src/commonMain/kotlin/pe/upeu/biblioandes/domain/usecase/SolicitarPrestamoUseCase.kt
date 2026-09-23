package pe.upeu.biblioandes.domain.usecase

import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import pe.upeu.biblioandes.domain.model.EstadoPrestamo
import pe.upeu.biblioandes.domain.model.Prestamo
import pe.upeu.biblioandes.domain.repository.BibliotecaRepository

/**
 * Caso de uso: Solicitar un préstamo para un libro dado.
 *
 * Aplica las cuatro reglas de negocio **antes** de delegar al repositorio:
 *
 * - **RN-01**: Un estudiante no puede tener más de 3 préstamos [EstadoPrestamo.Activo]
 *   de forma simultánea.
 * - **RN-02**: No se puede solicitar un libro con `ejemplaresDisponibles == 0`.
 * - **RN-03**: Todo préstamo dura 7 días (aplicado en la capa de datos al crear el registro).
 * - **RN-04**: Un estudiante con al menos 1 préstamo [EstadoPrestamo.Vencido] no puede
 *   solicitar libros nuevos hasta regularizar su situación.
 *
 * Las validaciones de RN-01, RN-02 y RN-04 requieren conocer el estado actual del
 * catálogo y los préstamos vigentes. Ambas consultas se realizan en **paralelo**
 * para minimizar la latencia (800 ms simulado en vez de 1 600 ms).
 */
class SolicitarPrestamoUseCase(private val repository: BibliotecaRepository) {

    suspend operator fun invoke(libroId: Int): Result<Prestamo> = coroutineScope {
        // Carga paralela del catálogo y los préstamos actuales
        val catalogoDeferred = async { repository.obtenerCatalogo() }
        val prestamosDeferred = async { repository.obtenerPrestamos() }

        val catalogo = catalogoDeferred.await()
        val prestamos = prestamosDeferred.await()

        // Verificar que el libro existe
        val libro = catalogo.find { it.id == libroId }
            ?: return@coroutineScope Result.failure(
                Exception("El libro con id=$libroId no existe en el catálogo.")
            )

        // RN-04: Vencidos bloquean todo
        val tieneVencidos = prestamos.any { it.estado is EstadoPrestamo.Vencido }
        if (tieneVencidos) {
            return@coroutineScope Result.failure(
                Exception(
                    "RN-04: Tienes préstamos vencidos. Regulariza tu situación " +
                        "antes de solicitar nuevos libros."
                )
            )
        }

        // RN-02: Sin ejemplares disponibles
        if (libro.ejemplaresDisponibles == 0) {
            return@coroutineScope Result.failure(
                Exception("RN-02: No hay ejemplares disponibles para \"${libro.titulo}\".")
            )
        }

        // RN-01: Máximo 3 préstamos activos
        val prestamosActivos = prestamos.count { it.estado is EstadoPrestamo.Activo }
        if (prestamosActivos >= 3) {
            return@coroutineScope Result.failure(
                Exception(
                    "RN-01: Ya tienes $prestamosActivos préstamos activos. " +
                        "El máximo permitido es 3."
                )
            )
        }

        // Todas las validaciones pasaron → delegar al repositorio
        repository.solicitarPrestamo(libroId)
    }
}
