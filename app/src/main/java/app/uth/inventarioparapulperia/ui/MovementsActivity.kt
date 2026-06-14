package app.uth.inventarioparapulperia.ui

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import app.uth.inventarioparapulperia.database.InventoryManager
import app.uth.inventarioparapulperia.databinding.ActivityMovementsBinding
import app.uth.inventarioparapulperia.model.Product

class MovementsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMovementsBinding
    private lateinit var manager: InventoryManager
    private var productList: List<Product> = listOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMovementsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        manager = InventoryManager(this)
        loadSpinnerData()

        binding.btnRegister.setOnClickListener { processMovement() }
    }

    private fun loadSpinnerData() {
        productList = manager.getAllProducts()
        val names = productList.map { "${it.name} (Stock actual: ${it.stock})" }
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, names)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spProducts.adapter = adapter
    }

    private fun processMovement() {
        if (productList.isEmpty()) {
            Toast.makeText(this, "Primero debe registrar productos", Toast.LENGTH_SHORT).show()
            return
        }

        val selectedIndex = binding.spProducts.selectedItemPosition
        val product = productList[selectedIndex]
        val qtyStr = binding.etQty.text.toString()
        val notes = binding.etNotes.text.toString()

        if (qtyStr.isBlank()) {
            Toast.makeText(this, "Por favor ingrese una cantidad", Toast.LENGTH_SHORT).show()
            return
        }

        val qty = qtyStr.toInt()
        val type = if (binding.rbInput.isChecked) "ENTRADA" else "SALIDA"

        val success = manager.registerMovement(product.id, qty, type, notes)
        if (success) {
            Toast.makeText(this, "Movimiento procesado correctamente", Toast.LENGTH_LONG).show()
            finish()
        } else {
            Toast.makeText(this, "Error: No hay suficiente stock para esta salida", Toast.LENGTH_LONG).show()
        }
    }
}