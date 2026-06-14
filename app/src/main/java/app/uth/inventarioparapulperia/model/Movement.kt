package app.uth.inventarioparapulperia.model

data class Movement(
    val id: Long = 0,
    val productId: Long,
    val qty: Int,
    val type: String,
    val date: String,
    val notes: String? = null
)