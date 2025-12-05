package com.idnp2025b.productogemini

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import java.math.BigDecimal // Importación necesaria para el formato de números

// --- Pantalla Principal ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreen(viewModel: ProductViewModel) {
    val products by viewModel.products.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var productToEdit by remember { mutableStateOf<Product?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gestión de Inventario") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                productToEdit = null // Modo agregar
                showDialog = true
            }) {
                Icon(Icons.Default.Add, contentDescription = "Agregar Producto")
            }
        }
    ) { paddingValues ->

        if (products.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No hay productos. ¡Agrega uno!", style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(products) { product ->
                    ProductItem(
                        product = product,
                        onDelete = { viewModel.deleteProduct(product) },
                        onEdit = {
                            productToEdit = product
                            showDialog = true
                        },
                        onSell = { viewModel.sellProduct(product) }
                    )
                }
            }
        }

        // Diálogo para Agregar/Editar
        if (showDialog) {
            ProductDialog(
                productToEdit = productToEdit,
                onDismiss = { showDialog = false },
                onConfirm = { name, price, stock ->
                    if (productToEdit == null) {
                        viewModel.addProduct(name, price, stock)
                    } else {
                        viewModel.updateProduct(productToEdit!!.copy(name = name, price = price, stock = stock))
                    }
                    showDialog = false
                }
            )
        }
    }
}

// --- Componente de Carta de Producto ---
@Composable
fun ProductItem(
    product: Product,
    onDelete: () -> Unit,
    onEdit: () -> Unit,
    onSell: () -> Unit
) {
    // CORRECCIÓN: Usamos BigDecimal para evitar notación científica (ej. 1.0E7) en la visualización
    val formattedPrice = try {
        BigDecimal.valueOf(product.price).toPlainString()
    } catch (e: Exception) {
        product.price.toString()
    }

    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = product.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    // Usamos el precio formateado aquí
                    Text(text = "Precio: $$formattedPrice", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = "Stock: ${product.stock}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (product.stock == 0) Color.Red else Color.Unspecified,
                        fontWeight = if (product.stock == 0) FontWeight.Bold else FontWeight.Normal
                    )
                }
                // Botón de VENTA RÁPIDA
                Button(
                    onClick = onSell,
                    enabled = product.stock > 0,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                ) {
                    Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Vender")
                }
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = null)
                    Text(" Editar")
                }
                TextButton(onClick = onDelete, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
                    Icon(Icons.Default.Delete, contentDescription = null)
                    Text(" Eliminar")
                }
            }
        }
    }
}

// --- Diálogo Formulario ---
@Composable
fun ProductDialog(
    productToEdit: Product?,
    onDismiss: () -> Unit,
    onConfirm: (String, Double, Int) -> Unit
) {
    var name by remember { mutableStateOf(productToEdit?.name ?: "") }

    // CORRECCIÓN: Inicializamos el campo de texto usando BigDecimal para que al editar
    // no aparezca "1.2E7" sino el número completo.
    var price by remember {
        mutableStateOf(
            productToEdit?.price?.let {
                BigDecimal.valueOf(it).toPlainString()
            } ?: ""
        )
    }

    var stock by remember { mutableStateOf(productToEdit?.stock?.toString() ?: "") }
    var isError by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (productToEdit == null) "Nuevo Producto" else "Editar Producto",
                    style = MaterialTheme.typography.headlineSmall
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = price,
                    onValueChange = { if (it.all { char -> char.isDigit() || char == '.' }) price = it },
                    label = { Text("Precio") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = stock,
                    onValueChange = { if (it.all { char -> char.isDigit() }) stock = it },
                    label = { Text("Stock") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                if (isError) {
                    Text("Por favor completa todos los campos correctamente", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancelar") }
                    Button(onClick = {
                        val priceVal = price.toDoubleOrNull()
                        val stockVal = stock.toIntOrNull()

                        // CORRECCIÓN: isNotBlank() para validar espacios vacíos
                        if (name.isNotBlank() && priceVal != null && stockVal != null) {
                            onConfirm(name.trim(), priceVal, stockVal)
                        } else {
                            isError = true
                        }
                    }) {
                        Text("Guardar")
                    }
                }
            }
        }
    }
}