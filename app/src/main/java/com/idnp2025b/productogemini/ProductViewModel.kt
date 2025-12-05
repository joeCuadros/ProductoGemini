package com.idnp2025b.productogemini

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ProductViewModel : ViewModel() {

    // Estado de la lista de productos
    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products.asStateFlow()

    // Agregar un producto
    fun addProduct(name: String, price: Double, stock: Int) {
        val newProduct = Product(name = name, price = price, stock = stock)
        _products.update { currentList ->
            currentList + newProduct
        }
    }

    // Eliminar un producto
    fun deleteProduct(product: Product) {
        _products.update { currentList ->
            currentList.filter { it.id != product.id }
        }
    }

    // Modificar un producto (buscamos por ID y reemplazamos)
    fun updateProduct(product: Product) {
        _products.update { currentList ->
            currentList.map { if (it.id == product.id) product else it }
        }
    }

    // Venta: Disminuir stock
    fun sellProduct(product: Product) {
        if (product.stock > 0) {
            val updatedProduct = product.copy(stock = product.stock - 1)
            updateProduct(updatedProduct)
        }
    }
}