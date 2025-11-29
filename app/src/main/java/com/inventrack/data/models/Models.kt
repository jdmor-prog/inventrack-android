package com.inventrack.data.models

data class Product(
    val id_producto: Int,
    val nombre: String,
    val barcode: String,
    val precio: Double
)

data class ProductCreate(
    val nombre: String,
    val barcode: String,
    val precio: Double
)

data class Warehouse(
    val id_almacen: Int,
    val nombre: String
)

data class WarehouseCreate(
    val nombre: String
)

data class Stock(
    val id_stock: Int,
    val id_producto: Int,
    val id_almacen: Int,
    val cantidad: Int,
    val producto: Product? = null,
    val almacen: Warehouse? = null
)

data class StockCreate(
    val id_producto: Int,
    val id_almacen: Int,
    val cantidad: Int = 0
)

data class Entry(
    val id_entrada: Int,
    val id_usuario: Int,
    val id_almacen: Int,
    val id_producto: Int,
    val cantidad: Int,
    val fecha_entrada: String,
    val observaciones: String? = null,
    val producto: Product? = null,
    val almacen: Warehouse? = null
)

data class EntryCreate(
    val id_almacen: Int,
    val id_producto: Int,
    val cantidad: Int,
    val observaciones: String? = null
)

data class Exit(
    val id_salida: Int,
    val id_usuario: Int,
    val id_producto: Int,
    val cantidad: Int,
    val fecha_salida: String,
    val motivo: String? = null,
    val producto: Product? = null
)

data class ExitCreate(
    val id_producto: Int,
    val cantidad: Int,
    val motivo: String? = null
)

data class LoginResponse(
    val access_token: String,
    val token_type: String
)

data class User(
    val id_usuario: Int,
    val nombre: String,
    val email: String,
    val id_rol: Int,
    val fecha_registro: String? = null
)

data class UserCreate(
    val nombre: String,
    val email: String,
    val contraseña: String,
    val id_rol: Int? = 2  // Default to regular user (id 2)
)

data class UserUpdate(
    val nombre: String? = null,
    val email: String? = null,
    val contraseña: String? = null,
    val id_rol: Int? = null
)
