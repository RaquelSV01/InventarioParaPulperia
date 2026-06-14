package app.uth.inventarioparapulperia

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import app.uth.inventarioparapulperia.databinding.ActivityMainBinding
import app.uth.inventarioparapulperia.ui.CrudActivity
import app.uth.inventarioparapulperia.ui.MovementsActivity
import app.uth.inventarioparapulperia.ui.SummaryActivity

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnGoCrud.setOnClickListener {
            startActivity(Intent(this, CrudActivity::class.java))
        }
        binding.btnGoMovements.setOnClickListener {
            startActivity(Intent(this, MovementsActivity::class.java))
        }
        binding.btnGoSummary.setOnClickListener {
            startActivity(Intent(this, SummaryActivity::class.java))
        }
    }
}