package pe.upeu.biblioandes.di

import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import pe.upeu.biblioandes.data.repository.BibliotecaRepositoryFake
import pe.upeu.biblioandes.domain.repository.BibliotecaRepository
import pe.upeu.biblioandes.domain.usecase.ObtenerCatalogoUseCase
import pe.upeu.biblioandes.domain.usecase.ObtenerPrestamosUseCase
import pe.upeu.biblioandes.domain.usecase.SolicitarPrestamoUseCase
import pe.upeu.biblioandes.presentation.catalogo.CatalogoViewModel
import pe.upeu.biblioandes.presentation.detalle.DetalleLibroViewModel
import pe.upeu.biblioandes.presentation.inicio.InicioViewModel
import pe.upeu.biblioandes.presentation.prestamos.PrestamosViewModel

/**
 * Módulo de inyección de dependencias de Koin.
 *
 * Configura:
 * - Singleton de [BibliotecaRepository] (usando la implementación en memoria [BibliotecaRepositoryFake]).
 * - Factorías para los casos de uso: [ObtenerCatalogoUseCase], [SolicitarPrestamoUseCase], [ObtenerPrestamosUseCase].
 * - Definición de ViewModels para la integración con Compose Multiplatform.
 */
val appModule = module {
    // 1. Capa de Datos / Repositorio
    single<BibliotecaRepository> { BibliotecaRepositoryFake() }

    // 2. Capa de Dominio / Casos de Uso
    factory { ObtenerCatalogoUseCase(get()) }
    factory { SolicitarPrestamoUseCase(get()) }
    factory { ObtenerPrestamosUseCase(get()) }

    // 3. Capa de Presentación / ViewModels
    viewModelOf(::InicioViewModel)
    viewModelOf(::CatalogoViewModel)
    viewModelOf(::DetalleLibroViewModel)
    viewModelOf(::PrestamosViewModel)
}
