package com.inventrack.ui.products

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.inventrack.data.models.Product
import com.inventrack.ui.theme.ErrorRed
import com.inventrack.ui.theme.SuccessGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductsScreen(
    isLoggedIn: Boolean,
    viewModel: ProductsViewModel = viewModel()
) {
    val products by viewModel.products.collectAsState()
    val stock by viewModel.stock.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    var showProductDialog by remember { mutableStateOf(false) }
    var productToEdit by remember { mutableStateOf<Product?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadProducts()
        if (isLoggedIn) {
            viewModel.loadStock()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Productos") }
            )
        },
        floatingActionButton = {
            if (isLoggedIn) {
                FloatingActionButton(onClick = { 
                    productToEdit = null
                    showProductDialog = true 
                }) {
                    Icon(Icons.Default.Add, contentDescription = "Agregar Producto")
                }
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
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = error!!,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { viewModel.loadProducts() }) {
                            Text("Reintentar")
                        }
                    }
                }
                products.isEmpty() -> {
                    Text(
                        text = "No hay productos registrados",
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
                        items(products) { product ->
                            ProductItem(
                                product = product,
                                stockQuantity = if (isLoggedIn) {
                                    stock.filter { it.id_producto == product.id_producto }
                                        .sumOf { it.cantidad }
                                } else null,
                                isLoggedIn = isLoggedIn,
                                onEdit = { 
                                    productToEdit = product
                                    showProductDialog = true 
                                },
                                onDelete = { viewModel.deleteProduct(product.id_producto) }
                            )
                        }
                    }
                }
            }
        }
    }

    // Product Dialog
    if (showProductDialog) {
        ProductDialog(
            product = productToEdit,
            onDismiss = { 
                showProductDialog = false
                productToEdit = null
            },
            onSave = { name, barcode, price ->
                if (productToEdit != null) {
                    viewModel.updateProduct(productToEdit!!.id_producto, name, barcode, price)
                } else {
                    viewModel.createProduct(name, barcode, price)
                }
                showProductDialog = false
                productToEdit = null
            }
        )
    }

    // Error Snackbar
    if (error != null && !isLoading) {
        Snackbar(
            modifier = Modifier
                .padding(16.dp),
            action = {
                TextButton(onClick = { viewModel.clearError() }) {
                    Text("OK")
                }
            }
        ) {
            Text(error!!)
        }
    }
}

@Composable
fun ProductItem(
    product: Product,
    stockQuantity: Int?,
    isLoggedIn: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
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
                        text = product.nombre,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Código: ${product.barcode}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Precio: $${String.format("%.2f", product.precio)}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    
                    if (stockQuantity != null) {
                        Text(
                            text = "Stock: $stockQuantity",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (stockQuantity < 10) ErrorRed else SuccessGreen
                        )
                    }
                }

                if (isLoggedIn) {
                    Row {
                        IconButton(onClick = onEdit) {
                            Icon(Icons.Default.Edit, contentDescription = "Editar")
                        }
                        IconButton(onClick = onDelete) {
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

@Composable
fun ProductDialog(
    product: Product?,
    onDismiss: () -> Unit,
    onSave: (String, String, Double) -> Unit
) {
    var name by remember { mutableStateOf(product?.nombre ?: "") }
    var barcode by remember { mutableStateOf(product?.barcode ?: "") }
    var price by remember { mutableStateOf(product?.precio?.toString() ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (product != null) "Editar Producto" else "Nuevo Producto") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = barcode,
                    onValueChange = { barcode = it },
                    label = { Text("Código de Barras") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = price,
                    onValueChange = { 
                        // Allow only numbers and one decimal point
                        if (it.isEmpty() || it.matches(Regex("^\\d*\\.?\\d*$"))) {
                            price = it
                        }
                    },
                    label = { Text("Precio") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val priceValue = price.toDoubleOrNull()
                    if (name.isNotBlank() && barcode.isNotBlank() && priceValue != null && priceValue > 0) {
                        onSave(name, barcode, priceValue)
                    }
                },
                enabled = name.isNotBlank() && barcode.isNotBlank() && 
                         price.toDoubleOrNull()?.let { it > 0 } == true
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
