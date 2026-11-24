package com.panal.model

class PanalModels {
}

data class Usuario(
    val id: Int,
    val nombreCompleto: String,
    val username: String,
    val passwordHash: String,
    val rol: String // "Administrador" | "Empleado"
)

data class Producto(
    val id: Int,
    val nombre: String,
    val categoria: String, // "Abarrotes", "Snacks", "Bebidas", "Limpieza"
    val precio: Double,
    val stock: Int,
    val stockMinimo: Int = 12
)

data class ItemCarrito(
    val producto: Producto,
    val cantidad: Int
) {
    val subtotal: Double get() = producto.precio * cantidad
}

data class VentaDiaria(
    val diaLabel: String,
    val total: Float
)

data class ProductoVendido(
    val nombre: String,
    val unidades: Int,
    val ingresos: Double
)