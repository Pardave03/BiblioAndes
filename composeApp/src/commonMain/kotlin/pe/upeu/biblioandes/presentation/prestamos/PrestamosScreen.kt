package pe.upeu.biblioandes.presentation.prestamos

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pe.upeu.biblioandes.domain.model.EstadoPrestamo
import pe.upeu.biblioandes.domain.model.Prestamo
import pe.upeu.biblioandes.presentation.theme.ActivoColor
import pe.upeu.biblioandes.presentation.theme.DevueltoColor
import pe.upeu.biblioandes.presentation.theme.VencidoColor

/**
 * Pantalla de Mis Préstamos (RF-05).
 *
 * - Chips de filtro por estado: Todos, Activos, Devueltos, Vencidos.
 * - Lista lazy de tarjetas de préstamo con información de fechas y estado.
 * - Banner de advertencia cuando hay préstamos vencidos (RN-04).
 * - Estados: Cargando, Contenido, Vacío, Error.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrestamosScreen(vm: PrestamosViewModel) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val filtro  by vm.filtro.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Préstamos", style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { vm.cargarPrestamos() }) {
                        Icon(Icons.Filled.Refresh, "Actualizar")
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
            // ── Chips de filtro ────────────────────────────────────────────
            LazyRow(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(FiltroPrestamo.entries) { opcion ->
                    FilterChip(
                        selected = filtro == opcion,
                        onClick = { vm.onFiltroChange(opcion) },
                        label = { Text(opcion.etiqueta) },
                        leadingIcon = if (filtro == opcion) {
                            { Icon(Icons.Filled.Check, null, Modifier.size(16.dp)) }
                        } else null
                    )
                }
            }
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

            // ── Contenido ──────────────────────────────────────────────────
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                when (val state = uiState) {
                    is PrestamosUiState.Cargando -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator()
                            Spacer(Modifier.height(12.dp))
                            Text("Cargando préstamos…",
                                style = MaterialTheme.typography.bodyMedium)
                        }
                    }

                    is PrestamosUiState.Contenido -> {
                        val tieneVencidos = state.prestamos.any {
                            it.estado is EstadoPrestamo.Vencido
                        }

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (tieneVencidos) {
                                item {
                                    BannerVencidos()
                                }
                            }
                            items(state.prestamos, key = { it.id }) { prestamo ->
                                PrestamoCard(prestamo)
                            }
                        }
                    }

                    is PrestamosUiState.Vacio -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(32.dp)
                        ) {
                            Icon(Icons.Filled.BookmarkBorder, null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(64.dp))
                            Spacer(Modifier.height(12.dp))
                            Text("Sin préstamos con este filtro",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface)
                            Text("Prueba cambiando el filtro",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    is PrestamosUiState.Error -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Icon(Icons.Filled.ErrorOutline, null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(48.dp))
                            Spacer(Modifier.height(8.dp))
                            Text(state.mensaje, color = MaterialTheme.colorScheme.error)
                            Spacer(Modifier.height(12.dp))
                            Button(onClick = { vm.cargarPrestamos() }) { Text("Reintentar") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BannerVencidos() {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = VencidoColor.copy(alpha = 0.1f)
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Warning, null,
                tint = VencidoColor, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(8.dp))
            Column {
                Text("Préstamos vencidos detectados",
                    style = MaterialTheme.typography.labelLarge,
                    color = VencidoColor, fontWeight = FontWeight.Bold)
                Text("RN-04: No podrás solicitar nuevos libros hasta regularizar tu situación.",
                    style = MaterialTheme.typography.bodySmall,
                    color = VencidoColor.copy(alpha = 0.8f))
            }
        }
    }
}

@Composable
private fun PrestamoCard(prestamo: Prestamo) {
    val (color, etiqueta, icono) = when (prestamo.estado) {
        is EstadoPrestamo.Activo   -> Triple(ActivoColor, "ACTIVO", Icons.Filled.Bookmark)
        is EstadoPrestamo.Devuelto -> Triple(DevueltoColor, "DEVUELTO", Icons.Filled.BookmarkAdded)
        is EstadoPrestamo.Vencido  -> Triple(VencidoColor, "VENCIDO", Icons.Filled.BookmarkRemove)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Encabezado: título + badge de estado
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    prestamo.libro.titulo,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = color.copy(alpha = 0.15f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(icono, null, Modifier.size(12.dp), tint = color)
                        Spacer(Modifier.width(4.dp))
                        Text(etiqueta,
                            style = MaterialTheme.typography.labelSmall,
                            color = color, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Text(
                prestamo.libro.autor,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(10.dp))

            // Fechas
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                FechaInfo("Prestado", prestamo.fechaPrestamo)
                FechaInfo("Límite", prestamo.fechaLimite)
            }

            Spacer(Modifier.height(8.dp))

            // Info de estado
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Schedule, null,
                    tint = color, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text(
                    when (val estado = prestamo.estado) {
                        is EstadoPrestamo.Activo   -> "⏱ ${estado.diasRestantes} días restantes"
                        is EstadoPrestamo.Devuelto -> "✅ Devuelto el ${estado.fechaDevolucion}"
                        is EstadoPrestamo.Vencido  -> "❌ ${estado.diasDeAtraso} días de atraso"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = color,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun FechaInfo(etiqueta: String, fecha: String) {
    Column {
        Text(etiqueta,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(fecha,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium)
    }
}
