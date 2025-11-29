package com.inventrack.ui.movements

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.inventrack.data.models.Entry
import com.inventrack.data.models.Exit
import com.inventrack.ui.theme.ErrorRed
import com.inventrack.ui.theme.SuccessGreen
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovementsScreen(
    viewModel: MovementsViewModel = viewModel()
) {
    val entries by viewModel.entries.collectAsState()
    val exits by viewModel.exits.collectAsState()
    val products by viewModel.products.collectAsState()
    val warehouses by viewModel.warehouses.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()

    var selectedTab by remember { mutableStateOf(0) }
    var showEntryDialog by remember { mutableStateOf(false) }
    var showExitDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadData()
    }

    // Show success message
    LaunchedEffect(successMessage) {
        if (successMessage != null) {
            kotlinx.coroutines.delay(2000)
            viewModel.clearMessages()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Movimientos") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (selectedTab == 0) showEntryDialog = true
                    else showExitDialog = true
                }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Registrar Movimiento")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Entradas") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Salidas") }
                )
            }

            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    isLoading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    error != null -> {
                        Text(
                            text = error!!,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(16.dp)
                        )
                    }
                    else -> {
                        if (selectedTab == 0) {
                            EntriesList(entries = entries, products = products, warehouses = warehouses)
                        } else {
                            ExitsList(exits = exits, products = products)
                        }
                    }
                }

                // Success message
                if (successMessage != null) {
                    Snackbar(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(16.dp)
                    ) {
                        Text(successMessage!!)
                    }
                }
            }
        }
    }

    // Entry Dialog
    if (showEntryDialog) {
        EntryDialog(
            products = products,
            warehouses = warehouses,
            onDismiss = { showEntryDialog = false },
            onCreate = { productId, warehouseId, quantity, notes ->
                viewModel.createEntry(productId, warehouseId, quantity, notes)
                showEntryDialog = false
            }
        )
    }

    // Exit Dialog
    if (showExitDialog) {
        ExitDialog(
            products = products,
            onDismiss = { showExitDialog = false },
            onCreate = { productId, quantity, reason ->
                viewModel.createExit(productId, quantity, reason)
                showExitDialog = false
            }
        )
    }
}

@Composable
fun EntriesList(
    entries: List<Entry>,
    products: List<com.inventrack.data.models.Product>,
    warehouses: List<com.inventrack.data.models.Warehouse>
) {
    if (entries.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize()) {
            Text(
                text = "No hay entradas registradas",
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(16.dp)
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(entries.sortedByDescending { it.id_entrada }) { entry ->
                EntryItem(entry = entry, products = products, warehouses = warehouses)
            }
        }
    }
}

@Composable
fun ExitsList(
    exits: List<Exit>,
    products: List<com.inventrack.data.models.Product>
) {
    if (exits.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize()) {
            Text(
                text = "No hay salidas registradas",
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(16.dp)
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(exits.sortedByDescending { it.id_salida }) { exit ->
                ExitItem(exit = exit, products = products)
            }
        }
    }
}

@Composable
fun EntryItem(
    entry: Entry,
    products: List<com.inventrack.data.models.Product>,
    warehouses: List<com.inventrack.data.models.Warehouse>
) {
    val product = products.find { it.id_producto == entry.id_producto }
    val warehouse = warehouses.find { it.id_almacen == entry.id_almacen }

    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product?.nombre ?: "Producto #${entry.id_producto}",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Almacén: ${warehouse?.nombre ?: "Desconocido"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (entry.observaciones != null) {
                    Text(
                        text = entry.observaciones,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = formatDate(entry.fecha_entrada),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "+${entry.cantidad}",
                style = MaterialTheme.typography.titleLarge,
                color = SuccessGreen
            )
        }
    }
}

@Composable
fun ExitItem(
    exit: Exit,
    products: List<com.inventrack.data.models.Product>
) {
    val product = products.find { it.id_producto == exit.id_producto }

    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product?.nombre ?: "Producto #${exit.id_producto}",
                    style = MaterialTheme.typography.titleMedium
                )
                if (exit.motivo != null) {
                    Text(
                        text = "Motivo: ${exit.motivo}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = formatDate(exit.fecha_salida),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "-${exit.cantidad}",
                style = MaterialTheme.typography.titleLarge,
                color = ErrorRed
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryDialog(
    products: List<com.inventrack.data.models.Product>,
    warehouses: List<com.inventrack.data.models.Warehouse>,
    onDismiss: () -> Unit,
    onCreate: (Int, Int, Int, String) -> Unit
) {
    var selectedProductId by remember { mutableStateOf<Int?>(null) }
    var selectedWarehouseId by remember { mutableStateOf<Int?>(null) }
    var quantity by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var productExpanded by remember { mutableStateOf(false) }
    var warehouseExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Registrar Entrada") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Product selector
                ExposedDropdownMenuBox(
                    expanded = productExpanded,
                    onExpandedChange = { productExpanded = !productExpanded }
                ) {
                    OutlinedTextField(
                        value = products.find { it.id_producto == selectedProductId }?.nombre ?: "Seleccionar producto...",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Producto") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = productExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    
                    ExposedDropdownMenu(
                        expanded = productExpanded,
                        onDismissRequest = { productExpanded = false }
                    ) {
                        products.forEach { product ->
                            DropdownMenuItem(
                                text = { Text(product.nombre) },
                                onClick = {
                                    selectedProductId = product.id_producto
                                    productExpanded = false
                                }
                            )
                        }
                    }
                }

                // Warehouse selector
                ExposedDropdownMenuBox(
                    expanded = warehouseExpanded,
                    onExpandedChange = { warehouseExpanded = !warehouseExpanded }
                ) {
                    OutlinedTextField(
                        value = warehouses.find { it.id_almacen == selectedWarehouseId }?.nombre ?: "Seleccionar almacén...",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Almacén") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = warehouseExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    
                    ExposedDropdownMenu(
                        expanded = warehouseExpanded,
                        onDismissRequest = { warehouseExpanded = false }
                    ) {
                        warehouses.forEach { warehouse ->
                            DropdownMenuItem(
                                text = { Text(warehouse.nombre) },
                                onClick = {
                                    selectedWarehouseId = warehouse.id_almacen
                                    warehouseExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = quantity,
                    onValueChange = { if (it.all { char -> char.isDigit() }) quantity = it },
                    label = { Text("Cantidad") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Observaciones (opcional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val prodId = selectedProductId
                    val wareId = selectedWarehouseId
                    val qty = quantity.toIntOrNull()
                    if (prodId != null && wareId != null && qty != null && qty > 0) {
                        onCreate(prodId, wareId, qty, notes)
                    }
                },
                enabled = selectedProductId != null && selectedWarehouseId != null && 
                         quantity.toIntOrNull()?.let { it > 0 } == true
            ) {
                Text("Registrar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExitDialog(
    products: List<com.inventrack.data.models.Product>,
    onDismiss: () -> Unit,
    onCreate: (Int, Int, String) -> Unit
) {
    var selectedProductId by remember { mutableStateOf<Int?>(null) }
    var quantity by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }
    var productExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Registrar Salida") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Product selector
                ExposedDropdownMenuBox(
                    expanded = productExpanded,
                    onExpandedChange = { productExpanded = !productExpanded }
                ) {
                    OutlinedTextField(
                        value = products.find { it.id_producto == selectedProductId }?.nombre ?: "Seleccionar producto...",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Producto") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = productExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    
                    ExposedDropdownMenu(
                        expanded = productExpanded,
                        onDismissRequest = { productExpanded = false }
                    ) {
                        products.forEach { product ->
                            DropdownMenuItem(
                                text = { Text(product.nombre) },
                                onClick = {
                                    selectedProductId = product.id_producto
                                    productExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = quantity,
                    onValueChange = { if (it.all { char -> char.isDigit() }) quantity = it },
                    label = { Text("Cantidad") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Motivo (opcional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val prodId = selectedProductId
                    val qty = quantity.toIntOrNull()
                    if (prodId != null && qty != null && qty > 0) {
                        onCreate(prodId, qty, reason)
                    }
                },
                enabled = selectedProductId != null && quantity.toIntOrNull()?.let { it > 0 } == true
            ) {
                Text("Registrar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

private fun formatDate(dateString: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
        val outputFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        val date = inputFormat.parse(dateString)
        outputFormat.format(date ?: Date())
    } catch (e: Exception) {
        dateString
    }
}
