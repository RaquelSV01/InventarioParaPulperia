package app.uth.inventarioparapulperia.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import app.uth.inventarioparapulperia.database.InventoryManager
import app.uth.inventarioparapulperia.databinding.ActivitySummaryBinding

class SummaryActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySummaryBinding
    private lateinit var manager: InventoryManager
    private lateinit var adapter: ProductAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySummaryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        manager = InventoryManager(this)
        loadSummaryData()
    }

    private fun loadSummaryData() {
        val totalValue = manager.getTotalInventoryValue()
        binding.tvTotalValue.text = "L. ${String.format("%.2f", totalValue)}"

        val activeAlerts = manager.getActiveAlertsCount()
        binding.tvAlertsCount.text = activeAlerts.toString()

        val topProducts = manager.getTop5ValuedProducts()
        adapter = ProductAdapter(topProducts, null)
        binding.rvTopProducts.layoutManager = LinearLayoutManager(this)
        binding.rvTopProducts.adapter = adapter
    }
}