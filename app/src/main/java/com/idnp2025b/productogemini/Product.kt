package com.idnp2025b.productogemini

import java.util.UUID

data class Product(
    val id: String = UUID.randomUUID().toString(), // ID único automático
    val name: String,
    val price: Double,
    val stock: Int
)