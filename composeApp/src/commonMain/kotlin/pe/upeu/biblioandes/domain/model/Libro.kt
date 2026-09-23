package pe.upeu.biblioandes.domain.model

/**
 * Entidad de dominio que representa un libro en el catálogo de BiblioAndes.
 *
 * @property id Identificador único del libro.
 * @property titulo Título completo del libro.
 * @property autor Nombre del autor o autores.
 * @property anio Año de publicación.
 * @property categoria Categoría temática (Programación, Matemática, Redes, Gestión, Literatura).
 * @property sede Sede de la universidad donde está disponible.
 * @property ejemplaresDisponibles Número de ejemplares en stock. Un valor 0 impide préstamos (RN-02).
 */
data class Libro(
    val id: Int,
    val titulo: String,
    val autor: String,
    val anio: Int,
    val categoria: String,
    val sede: String,
    val ejemplaresDisponibles: Int
)
