package pe.upeu.biblioandes.presentation.catalogo

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pe.upeu.biblioandes.domain.model.Libro

/**
 * Pantalla de Catálogo de libros (RF-02, RF-03).
 *
 * - Barra de búsqueda con normalización de acentos y mayúsculas.
 * - Chips de filtro por categoría en fila horizontal desplazable.
 * - Lista lazy de tarjetas de libro.
 * - Estados distinguibles: Cargando, Contenido, Vacío, Error (con error simulado).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogoScreen(
    vm: CatalogoViewModel,
    onLibroClick: (Int) -> Unit
) {
    val uiState             by vm.uiState.collectAsStateWithLifecycle()
    val busqueda            by vm.busqueda.collectAsStateWithLifecycle()
    val categoriaSeleccionada by vm.categoriaSeleccionada.collectAsStateWithLifecycle()
    val keyboardController  = LocalSoftwareKeyboardController.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Catálogo", style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold)
                },
                actions = {
                    // Botón para simular error (RF-Demo)
                    IconButton(onClick = { vm.simularError() }) {
                        Icon(Icons.Filled.WifiOff, "Simular error",
                            tint = MaterialTheme.colorScheme.error)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // ── Barra de búsqueda ──────────────────────────────────────────
            OutlinedTextField(
                value = busqueda,
                onValueChange = vm::onBusquedaChange,
                placeholder = { Text("Buscar por título o autor…") },
                leadingIcon = { Icon(Icons.Filled.Search, null) },
                trailingIcon = {
                    AnimatedVisibility(busqueda.isNotEmpty()) {
                        IconButton(onClick = { vm.onBusquedaChange("") }) {
                            Icon(Icons.Filled.Close, "Limpiar")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { keyboardController?.hide() })
            )

            // ── Chips de categoría ─────────────────────────────────────────
            val categorias = when (val s = uiState) {
                is CatalogoUiState.Contenido -> s.categorias
                else -> emptyList()
            }

            if (categorias.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = categoriaSeleccionada == null,
                            onClick = { vm.onCategoriaChange(null) },
                            label = { Text("Todos") },
                            leadingIcon = if (categoriaSeleccionada == null) {
                                { Icon(Icons.Filled.Check, null, Modifier.size(16.dp)) }
                            } else null
                        )
                    }
                    items(categorias) { cat ->
                        FilterChip(
                            selected = categoriaSeleccionada == cat,
                            onClick = { vm.onCategoriaChange(cat) },
                            label = { Text(cat) },
                            leadingIcon = if (categoriaSeleccionada == cat) {
                                { Icon(Icons.Filled.Check, null, Modifier.size(16.dp)) }
                            } else null
                        )
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
            }

            // ── Contenido principal ────────────────────────────────────────
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                when (val state = uiState) {
                    is CatalogoUiState.Cargando -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator()
                            Spacer(Modifier.height(12.dp))
                            Text("Cargando catálogo…",
                                style = MaterialTheme.typography.bodyMedium)
                        }
                    }

                    is CatalogoUiState.Contenido -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                Text(
                                    "${state.libros.size} libro(s) encontrado(s)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            items(state.libros, key = { it.id }) { libro ->
                                LibroCard(libro = libro, onClick = { onLibroClick(libro.id) })
                            }
                        }
                    }

                    is CatalogoUiState.Vacio -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(32.dp)
                        ) {
                            Icon(Icons.Filled.SearchOff, null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(64.dp))
                            Spacer(Modifier.height(12.dp))
                            Text(
                                "No se encontraron libros",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                "Prueba con otro término o categoría",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(12.dp))
                            OutlinedButton(onClick = {
                                vm.onBusquedaChange("")
                                vm.onCategoriaChange(null)
                            }) {
                                Text("Limpiar filtros")
                            }
                        }
                    }

                    is CatalogoUiState.Error -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Icon(Icons.Filled.CloudOff, null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(64.dp))
                            Spacer(Modifier.height(12.dp))
                            Text(
                                "Ups, algo salió mal",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                state.mensaje,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(16.dp))
                            Button(onClick = { vm.cargarCatalogo() }) {
                                Icon(Icons.Filled.Refresh, null, Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Reintentar")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LibroCard(libro: Libro, onClick: () -> Unit) {
    val disponible = libro.ejemplaresDisponibles > 0

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp, pressedElevation = 6.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp)) {
            // Franja lateral de categoría
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(80.dp)
                    .padding(end = 0.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(4.dp),
                    color = MaterialTheme.colorScheme.primary
                ) {}
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    libro.titulo,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    libro.autor,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(
                        onClick = {},
                        label = { Text(libro.categoria, style = MaterialTheme.typography.labelSmall) },
                        leadingIcon = { Icon(Icons.Filled.Label, null, Modifier.size(12.dp)) }
                    )
                    AssistChip(
                        onClick = {},
                        label = { Text(libro.sede, style = MaterialTheme.typography.labelSmall) },
                        leadingIcon = { Icon(Icons.Filled.LocationOn, null, Modifier.size(12.dp)) }
                    )
                }
            }

            Spacer(Modifier.width(8.dp))

            // Badge de disponibilidad
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    libro.anio.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (disponible)
                        Color(0xFF2E7D32).copy(alpha = 0.12f)
                    else
                        Color(0xFFB71C1C).copy(alpha = 0.12f)
                ) {
                    Text(
                        if (disponible) "${libro.ejemplaresDisponibles} disp." else "Sin stock",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (disponible) Color(0xFF2E7D32) else Color(0xFFB71C1C),
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Icon(Icons.Filled.ChevronRight, null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp))
            }
        }
    }
}
