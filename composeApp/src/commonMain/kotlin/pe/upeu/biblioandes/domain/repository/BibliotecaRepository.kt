package pe.upeu.biblioandes.domain.repository

import pe.upeu.biblioandes.domain.model.Estudiante
import pe.upeu.biblioandes.domain.model.Libro
import pe.upeu.biblioandes.domain.model.Prestamo

/**
 * Contrato del repositorio de biblioteca. Define las operaciones de datos
 * que los use cases pueden invocar, sin conocer la fuente concreta.
 *
 * Las implementaciones concretas se ubican en la capa `data/`.
 */
interface BibliotecaRepository {

    /** Devuelve la lista completa del catálogo de libros disponibles. */
    suspend fun obtenerCatalogo(): List<Libro>

    /** Devuelve todos los préstamos del estudiante autenticado. */
    suspend fun obtenerPrestamos(): List<Prestamo>

    /** Devuelve el perfil del estudiante actualmente autenticado. */
    suspend fun obtenerEstudiante(): Estudiante

    /**
     * Registra un nuevo préstamo para el [libroId] indicado.
     * Devuelve [Result.success] con el [Prestamo] creado,
     * o [Result.failure] si no es posible por restricciones de inventario.
     *
     * Las validaciones de reglas de negocio (RN-01..04) se aplican
     * en [pe.upeu.biblioandes.domain.usecase.SolicitarPrestamoUseCase]
     * ANTES de invocar este método.
     */
    suspend fun solicitarPrestamo(libroId: Int): Result<Prestamo>
}
