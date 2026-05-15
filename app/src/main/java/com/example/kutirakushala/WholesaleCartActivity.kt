package com.example.kutirakushala

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.kutirakushala.databinding.ActivityWholesaleCartBinding

class WholesaleCartActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWholesaleCartBinding
    private lateinit var cartAdapter: CartItemAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWholesaleCartBinding.inflate(layoutInflater)
        setContentView(binding.root)

        cartAdapter = CartItemAdapter(CartManager.items) {
            updateCartUI()
        }
        binding.rvCartItems.layoutManager = LinearLayoutManager(this)
        binding.rvCartItems.adapter = cartAdapter

        updateCartUI()

        binding.btnSubmitRequest.setOnClickListener {
            if (CartManager.items.isEmpty()) {
                Toast.makeText(this, "Add items to your cart first!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            val qty = binding.etQuantity.text.toString()
            val loc = binding.etLocation.text.toString()
            
            if (loc.isEmpty()) {
                Toast.makeText(this, "Please enter your delivery location", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            Toast.makeText(this, "Wholesale request for ${CartManager.items.size} items submitted!", Toast.LENGTH_LONG).show()
            CartManager.clearCart()
            finish()
        }
    }

    private fun updateCartUI() {
        if (CartManager.items.isEmpty()) {
            Toast.makeText(this, "Your cart is empty!", Toast.LENGTH_SHORT).show()
            binding.btnSubmitRequest.isEnabled = false
        } else {
            binding.btnSubmitRequest.isEnabled = true
        }
    }
}
