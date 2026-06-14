package app.uth.inventarioparapulperia.model

data class Alert(
    val id: Long = 0,
    val productId: Long,
    val alertType: String,
    val message: String,
    val date: String,
    val status: String
)