package com.example.kutirakushala

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.kutirakushala.databinding.ItemProductCardBinding

class ProductAdapter(
    private val products: List<Product>
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    inner class ProductViewHolder(val binding: ItemProductCardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(product: Product) {
            binding.tvProductName.text = product.name
            binding.tvPrice.text = "₹${product.price}/${product.unit}"
            binding.tvMoq.text = "Min. ${product.moq} units"

            val addToCart = {
                CartManager.addProduct(product)
                android.widget.Toast.makeText(binding.root.context, "Added ${product.name} to Cart!", android.widget.Toast.LENGTH_SHORT).show()
            }
            binding.root.setOnClickListener { addToCart() }
            binding.btnRequestQuote.setOnClickListener { addToCart() }

            if (product.imageUrl.isNotEmpty()) {
                Glide.with(binding.root.context)
                    .load(product.imageUrl)
                    .centerCrop()
                    .into(binding.imgProduct)
            } else {
                binding.imgProduct.setBackgroundColor(ContextCompat.getColor(binding.root.context, android.R.color.darker_gray))
                binding.imgProduct.setImageDrawable(null)
            }

            var isFavourited = false
            binding.btnWishlist.setOnClickListener {
                isFavourited = !isFavourited
                if (isFavourited) {
                    binding.btnWishlist.setColorFilter(ContextCompat.getColor(binding.root.context, android.R.color.holo_red_dark))
                } else {
                    binding.btnWishlist.setColorFilter(ContextCompat.getColor(binding.root.context, R.color.text_secondary))
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(products[position])
    }

    override fun getItemCount() = products.size
}
