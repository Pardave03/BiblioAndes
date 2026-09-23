package pe.upeu.biblioandes.domain.model

/**
 * Entidad de dominio que representa al estudiante autenticado en BiblioAndes.
 *
 * @property codigo Código único del estudiante (ej. "E-2291").
 * @property nombre Nombre completo del estudiante.
 * @property carrera Carrera universitaria en la que está matriculado.
 * @property correo Dirección de correo institucional.
 */
data class Estudiante(
    val codigo: String,
    val nombre: String,
    val carrera: String,
    val correo: String
)
