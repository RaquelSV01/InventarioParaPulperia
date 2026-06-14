package app.uth.inventarioparapulperia.model

import java.io.Serializable

data class Product(
    val id: Long = 0,
    val name: String,
    val price: Double,
    val stock: Int,
    val barcode: String?,
    val minStock: Int,
    val createdAt: String = ""
) : Serializable