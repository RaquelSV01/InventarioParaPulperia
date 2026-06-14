package app.uth.inventarioparapulperia.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import app.uth.inventarioparapulperia.databinding.ItemProductBinding
import app.uth.inventarioparapulperia.model.Product

class ProductAdapter(
    private var products: List<Product>,
    private val onLongClick: ((Product) -> Unit)? = null
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    inner class ProductViewHolder(val binding: ItemProductBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = products[position]
        with(holder.binding) {
            tvName.text = product.name
            tvStock.text = "Stock: ${product.stock} (Min: ${product.minStock})"
            tvPrice.text = "Precio U: L. ${String.format("%.2f", product.price)}"
            tvTotalValue.text = "Total: L. ${String.format("%.2f", product.price * product.stock)}"
            tvBarcode.text = "Código: ${product.barcode ?: "N/A"}"

            root.setOnLongClickListener {
                onLongClick?.invoke(product)
                true
            }
        }
    }

    override fun getItemCount() = products.size

    fun updateData(newProducts: List<Product>) {
        this.products = newProducts
        notifyDataSetChanged()
    }
}