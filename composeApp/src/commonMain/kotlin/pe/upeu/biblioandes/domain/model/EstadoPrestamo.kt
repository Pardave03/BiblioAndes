package pe.upeu.biblioandes.domain.model

/**
 * Representa el estado actual de un préstamo según las reglas de negocio.
 *
 * - [Activo]: El préstamo está vigente. Indica los días restantes para devolver el libro.
 * - [Devuelto]: El libro fue devuelto antes o en la fecha límite.
 * - [Vencido]: La fecha límite ha pasado sin devolución. Bloquea nuevas solicitudes (RN-04).
 */
sealed class EstadoPrestamo {
    data class Activo(val diasRestantes: Int) : EstadoPrestamo()
    data class Devuelto(val fechaDevolucion: String) : EstadoPrestamo()
    data class Vencido(val diasDeAtraso: Int) : EstadoPrestamo()
}
