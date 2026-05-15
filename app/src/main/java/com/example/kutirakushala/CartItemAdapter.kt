package com.example.kutirakushala

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.kutirakushala.databinding.ItemCartCardBinding

class CartItemAdapter(
    private val cartItems: MutableList<CartItem>,
    private val onCartUpdated: () -> Unit
) : RecyclerView.Adapter<CartItemAdapter.CartViewHolder>() {

    inner class CartViewHolder(val binding: ItemCartCardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(cartItem: CartItem, position: Int) {
            val product = cartItem.product
            binding.tvCartProductName.text = product.name
            binding.tvCartProductPrice.text = "₹${product.price}/${product.unit}"
            binding.tvCartQuantity.text = cartItem.quantity.toString()

            if (product.imageUrl.isNotEmpty()) {
                Glide.with(binding.root.context)
                    .load(product.imageUrl)
                    .centerCrop()
                    .into(binding.imgCartProduct)
            }

            // Using ic_delete for decrease if it's MOQ, otherwise minus
            binding.btnDecrease.setImageResource(
                if (cartItem.quantity <= product.moq) android.R.drawable.ic_delete
                else android.R.drawable.btn_minus
            )

            binding.btnIncrease.setOnClickListener {
                cartItem.quantity += product.moq
                notifyItemChanged(position)
                onCartUpdated()
            }

            binding.btnDecrease.setOnClickListener {
                if (cartItem.quantity <= product.moq) {
                    CartManager.removeProduct(product)
                    notifyItemRemoved(position)
                    notifyItemRangeChanged(position, cartItems.size)
                } else {
                    cartItem.quantity -= product.moq
                    notifyItemChanged(position)
                }
                onCartUpdated()
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val binding = ItemCartCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CartViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        holder.bind(cartItems[position], position)
    }

    override fun getItemCount() = cartItems.size
}
