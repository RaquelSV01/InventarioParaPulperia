package app.uth.inventarioparapulperia.database

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import app.uth.inventarioparapulperia.model.Product
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class InventoryManager(context: Context) {
    private val dbHelper = DatabaseHelper(context)

    // Inserta un producto validando el código de barras (Reto manual vs automático)
    fun insertProduct(name: String, price: Double, stock: Int, manualBarcode: String?, minStock: Int): Long {
        val db = dbHelper.writableDatabase

        val finalBarcode = if (!manualBarcode.isNullOrBlank()) {
            if (checkBarcodeExists(manualBarcode)) return -1L // Error: ya existe
            manualBarcode.trim()
        } else {
            "INT-${System.currentTimeMillis()}" // Autogenerado si se deja vacío
        }

        val values = ContentValues().apply {
            put(DatabaseHelper.COL_PROD_NAME, name)
            put(DatabaseHelper.COL_PROD_PRICE, price)
            put(DatabaseHelper.COL_PROD_STOCK, stock)
            put(DatabaseHelper.COL_PROD_BARCODE, finalBarcode)
            put(DatabaseHelper.COL_PROD_MIN_STOCK, minStock)
        }

        val id = db.insert(DatabaseHelper.TABLE_PRODUCTS, null, values)

        if (id != -1L && stock <= minStock) {
            triggerStockAlert(id, name, stock)
        }
        return id
    }

    private fun checkBarcodeExists(barcode: String): Boolean {
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery(
            "SELECT 1 FROM ${DatabaseHelper.TABLE_PRODUCTS} WHERE ${DatabaseHelper.COL_PROD_BARCODE} = ?",
            arrayOf(barcode)
        )
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }

    fun getAllProducts(): List<Product> {
        val list = mutableListOf<Product>()
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM ${DatabaseHelper.TABLE_PRODUCTS} ORDER BY ${DatabaseHelper.COL_PROD_NAME} ASC", null)

        if (cursor.moveToFirst()) {
            do {
                list.add(mapCursorToProduct(cursor))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun deleteProduct(id: Long): Int {
        val db = dbHelper.writableDatabase
        return db.delete(DatabaseHelper.TABLE_PRODUCTS, "${DatabaseHelper.COL_PROD_ID} = ?", arrayOf(id.toString()))
    }

    // Registra movimientos dinámicos actualizando existencias reales y disparando alertas
    fun registerMovement(productId: Long, qty: Int, type: String, notes: String?): Boolean {
        val db = dbHelper.writableDatabase
        db.beginTransaction()
        try {
            var currentStock = 0
            var minStock = 0
            var prodName = ""
            val cursor = db.rawQuery("SELECT stock, min_stock, name FROM products WHERE id = ?", arrayOf(productId.toString()))
            if (cursor.moveToFirst()) {
                currentStock = cursor.getInt(0)
                minStock = cursor.getInt(1)
                prodName = cursor.getString(2)
            }
            cursor.close()

            val newStock = if (type == "ENTRADA") currentStock + qty else currentStock - qty
            if (newStock < 0) return false // Previene stock negativo

            val updateValues = ContentValues().apply { put(DatabaseHelper.COL_PROD_STOCK, newStock) }
            db.update(DatabaseHelper.TABLE_PRODUCTS, updateValues, "id = ?", arrayOf(productId.toString()))

            val currentDateTime = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
            val movementValues = ContentValues().apply {
                put(DatabaseHelper.COL_MOV_PRODUCT_ID, productId)
                put(DatabaseHelper.COL_MOV_QTY, qty)
                put(DatabaseHelper.COL_MOV_TYPE, type)
                put(DatabaseHelper.COL_MOV_DATE, currentDateTime)
                put(DatabaseHelper.COL_MOV_NOTES, notes)
            }
            db.insert(DatabaseHelper.TABLE_MOVEMENTS, null, movementValues)

            if (newStock <= minStock) {
                val alertMsg = "El producto '$prodName' alcanzó el stock mínimo. Disponible: $newStock"
                val alertValues = ContentValues().apply {
                    put(DatabaseHelper.COL_ALERT_PRODUCT_ID, productId)
                    put(DatabaseHelper.COL_ALERT_TYPE, "STOCK_MINIMO")
                    put(DatabaseHelper.COL_ALERT_MESSAGE, alertMsg)
                    put(DatabaseHelper.COL_ALERT_DATE, currentDateTime)
                    put(DatabaseHelper.COL_ALERT_STATUS, "ACTIVA")
                }
                db.insert(DatabaseHelper.TABLE_ALERTS, null, alertValues)
            }

            db.setTransactionSuccessful()
            return true
        } catch (e: Exception) {
            return false
        } finally {
            db.endTransaction()
        }
    }

    private fun triggerStockAlert(productId: Long, productName: String, currentStock: Int) {
        val db = dbHelper.writableDatabase
        val currentDateTime = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        val values = ContentValues().apply {
            put(DatabaseHelper.COL_ALERT_PRODUCT_ID, productId)
            put(DatabaseHelper.COL_ALERT_TYPE, "STOCK_MINIMO")
            put(DatabaseHelper.COL_ALERT_MESSAGE, "Registro inicial bajo stock mínimo para '$productName'. Disponible: $currentStock")
            put(DatabaseHelper.COL_ALERT_DATE, currentDateTime)
            put(DatabaseHelper.COL_ALERT_STATUS, "ACTIVA")
        }
        db.insert(DatabaseHelper.TABLE_ALERTS, null, values)
    }

    // Requerimiento de Pantalla Resumen: Sumatoria de todos los (precios * stock)
    fun getTotalInventoryValue(): Double {
        var total = 0.0
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery("SELECT SUM(price * stock) FROM ${DatabaseHelper.TABLE_PRODUCTS}", null)
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0)
        }
        cursor.close()
        return total
    }

    // Requerimiento de Pantalla Resumen: Listar los 5 productos con mayor valor monetario acumulado
    fun getTop5ValuedProducts(): List<Product> {
        val list = mutableListOf<Product>()
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM ${DatabaseHelper.TABLE_PRODUCTS} ORDER BY (${DatabaseHelper.COL_PROD_PRICE} * ${DatabaseHelper.COL_PROD_STOCK}) DESC LIMIT 5",
            null
        )
        if (cursor.moveToFirst()) {
            do {
                list.add(mapCursorToProduct(cursor))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun getActiveAlertsCount(): Int {
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery("SELECT COUNT(*) FROM ${DatabaseHelper.TABLE_ALERTS} WHERE status = 'ACTIVA'", null)
        var count = 0
        if (cursor.moveToFirst()) count = cursor.getInt(0)
        cursor.close()
        return count
    }

    private fun mapCursorToProduct(cursor: Cursor): Product {
        return Product(
            id = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PROD_ID)),
            name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PROD_NAME)),
            price = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PROD_PRICE)),
            stock = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PROD_STOCK)),
            barcode = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PROD_BARCODE)),
            minStock = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PROD_MIN_STOCK)),
            createdAt = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PROD_CREATED_AT))
        )
    }
}