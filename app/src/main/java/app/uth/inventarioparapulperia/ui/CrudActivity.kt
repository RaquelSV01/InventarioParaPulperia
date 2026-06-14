package app.uth.inventarioparapulperia.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import app.uth.inventarioparapulperia.database.InventoryManager
import app.uth.inventarioparapulperia.databinding.ActivityCrudBinding

class CrudActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCrudBinding
    private lateinit var manager: InventoryManager
    private lateinit var adapter: ProductAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCrudBinding.inflate(layoutInflater)
        setContentView(binding.root)

        manager = InventoryManager(this)
        setupRecyclerView()

        binding.btnSave.setOnClickListener { saveProduct() }
    }

    private fun setupRecyclerView() {
        adapter = ProductAdapter(manager.getAllProducts()) { product ->
            manager.deleteProduct(product.id)
            Toast.makeText(this, "Producto eliminado con éxito", Toast.LENGTH_SHORT).show()
            refreshList()
        }
        binding.rvProducts.layoutManager = LinearLayoutManager(this)
        binding.rvProducts.adapter = adapter
    }

    private fun saveProduct() {
        val name = binding.etName.text.toString()
        val priceStr = binding.etPrice.text.toString()
        val stockStr = binding.etStock.text.toString()
        val barcode = binding.etBarcode.text.toString()
        val minStockStr = binding.etMinStock.text.toString()

        if (name.isBlank() || priceStr.isBlank() || stockStr.isBlank() || minStockStr.isBlank()) {
            Toast.makeText(this, "Por favor, llene todos los campos requeridos", Toast.LENGTH_SHORT).show()
            return
        }

        val price = priceStr.toDouble()
        val stock = stockStr.toInt()
        val minStock = minStockStr.toInt()

        val id = manager.insertProduct(name, price, stock, barcode, minStock)
        if (id != -1L) {
            Toast.makeText(this, "Producto añadido correctamente", Toast.LENGTH_SHORT).show()
            clearFields()
            refreshList()
        } else {
            Toast.makeText(this, "Error: El código de barras ya existe", Toast.LENGTH_LONG).show()
        }
    }

    private fun clearFields() {
        binding.etName.text.clear()
        binding.etPrice.text.clear()
        binding.etStock.text.clear()
        binding.etBarcode.text.clear()
        binding.etMinStock.text.clear()
    }

    private fun refreshList() {
        adapter.updateData(manager.getAllProducts())
    }
}