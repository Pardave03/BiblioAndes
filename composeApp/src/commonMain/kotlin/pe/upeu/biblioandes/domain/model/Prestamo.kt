package pe.upeu.biblioandes.domain.model

/**
 * Entidad de dominio que representa un préstamo registrado en BiblioAndes.
 *
 * @property id Identificador único del préstamo.
 * @property libro El [Libro] asociado a este préstamo.
 * @property fechaPrestamo Fecha en que se realizó el préstamo (formato yyyy-MM-dd).
 * @property fechaLimite Fecha límite para la devolución — siempre 7 días después del préstamo (RN-03).
 * @property estado Estado actual del préstamo como [EstadoPrestamo].
 */
data class Prestamo(
    val id: Int,
    val libro: Libro,
    val fechaPrestamo: String,
    val fechaLimite: String,
    val estado: EstadoPrestamo
)
