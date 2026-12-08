package com.example.pizzeriaapp.logic

import com.example.pizzeriaapp.domain.Producto
import com.example.pizzeriaapp.domain.PizzaPromocionable

interface CatalogoRepository {
    fun obtenerProductos(): List<Producto>
}

class CatalogoLocal : CatalogoRepository {
    private val productos = listOf(
        PizzaPromocionable("Margarita", 8000, mapOf("Masa" to 1, "Queso" to 2, "Tomate" to 1)),
        Producto("Pepperoni", 10000, mapOf("Masa" to 1, "Queso" to 2, "Pepperoni" to 2)),
        PizzaPromocionable("Vegetariana", 9000, mapOf("Masa" to 1, "Queso" to 1, "Verduras" to 2))
    )
    override fun obtenerProductos(): List<Producto> = productos.toList()
}
