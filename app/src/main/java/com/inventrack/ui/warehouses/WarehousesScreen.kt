package com.inventrack.ui.warehouses

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.inventrack.data.models.Warehouse
import com.inventrack.ui.theme.ErrorRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WarehousesScreen(
    viewModel: WarehousesViewModel = viewModel()
) {
    val warehouses by viewModel.warehouses.collectAsState()
    val stock by viewModel.stock.collectAsState()
    val products by viewModel.products.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()

    var showCreateDialog by remember { mutableStateOf(false) }
    var selectedWarehouse by remember { mutableStateOf<Warehouse?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadWarehouses()
        viewModel.loadStock()
        viewModel.loadProducts()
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
                title = { Text("Almacenes") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showCreateDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Crear Almacén")
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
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
                warehouses.isEmpty() -> {
                    Text(
                        text = "No hay almacenes registrados",
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(16.dp)
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(warehouses) { warehouse ->
                            WarehouseItem(
                                warehouse = warehouse,
                                stockItems = stock.filter { it.id_almacen == warehouse.id_almacen },
                                products = products,
                                onManageProducts = { selectedWarehouse = warehouse }
                            )
                        }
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

    // Create Warehouse Dialog
    if (showCreateDialog) {
        CreateWarehouseDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { name ->
                viewModel.createWarehouse(name)
                showCreateDialog = false
            }
        )
    }

    // Manage Products Dialog
    if (selectedWarehouse != null) {
        ManageProductsDialog(
            warehouse = selectedWarehouse!!,
            stockItems = stock.filter { it.id_almacen == selectedWarehouse!!.id_almacen },
            allProducts = products,
            onDismiss = { selectedWarehouse = null },
            onAddProduct = { productId ->
                viewModel.addProductToWarehouse(productId, selectedWarehouse!!.id_almacen)
            },
            onRemoveStock = { stockId ->
                viewModel.removeStockFromWarehouse(stockId)
            }
        )
    }
}

@Composable
fun WarehouseItem(
    warehouse: Warehouse,
    stockItems: List<com.inventrack.data.models.Stock>,
    products: List<com.inventrack.data.models.Product>,
    onManageProducts: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = warehouse.nombre,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "${stockItems.size} productos",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Stock total: ${stockItems.sumOf { it.cantidad }}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Button(onClick = onManageProducts) {
                    Text("Gestionar")
                }
            }
        }
    }
}

@Composable
fun CreateWarehouseDialog(
    onDismiss: () -> Unit,
    onCreate: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nuevo Almacén") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nombre del almacén") },
                singleLine = true
            )
        },
        confirmButton = {
            TextButton(
                onClick = { if (name.isNotBlank()) onCreate(name) },
                enabled = name.isNotBlank()
            ) {
                Text("Crear")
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
fun ManageProductsDialog(
    warehouse: Warehouse,
    stockItems: List<com.inventrack.data.models.Stock>,
    allProducts: List<com.inventrack.data.models.Product>,
    onDismiss: () -> Unit,
    onAddProduct: (Int) -> Unit,
    onRemoveStock: (Int) -> Unit
) {
    var selectedProductId by remember { mutableStateOf<Int?>(null) }
    var expanded by remember { mutableStateOf(false) }

    // Products not yet in this warehouse
    val availableProducts = allProducts.filter { product ->
        stockItems.none { it.id_producto == product.id_producto }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Productos en ${warehouse.nombre}") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp)
            ) {
                // Add product section
                if (availableProducts.isNotEmpty()) {
                    Text("Agregar producto:", style = MaterialTheme.typography.labelMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = availableProducts.find { it.id_producto == selectedProductId }?.nombre ?: "Seleccionar...",
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            availableProducts.forEach { product ->
                                DropdownMenuItem(
                                    text = { Text(product.nombre) },
                                    onClick = {
                                        selectedProductId = product.id_producto
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            selectedProductId?.let { onAddProduct(it) }
                            selectedProductId = null
                        },
                        enabled = selectedProductId != null,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Agregar")
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    Divider()
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Current products list
                Text("Productos actuales:", style = MaterialTheme.typography.labelMedium)
                Spacer(modifier = Modifier.height(8.dp))
                
                if (stockItems.isEmpty()) {
                    Text(
                        "No hay productos en este almacén",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(stockItems) { stockItem ->
                            val product = allProducts.find { it.id_producto == stockItem.id_producto }
                            Card(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = product?.nombre ?: "Desconocido",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        Text(
                                            text = "Stock: ${stockItem.cantidad}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { onRemoveStock(stockItem.id_stock) }) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Eliminar",
                                            tint = ErrorRed
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar")
            }
        }
    )
}
