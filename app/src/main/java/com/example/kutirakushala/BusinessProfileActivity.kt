package com.example.kutirakushala

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.kutirakushala.databinding.ActivityBusinessProfileBinding
import com.google.firebase.firestore.FirebaseFirestore

class BusinessProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBusinessProfileBinding
    private lateinit var productAdapter: ProductAdapter
    private val db = FirebaseFirestore.getInstance()
    private var businessId = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBusinessProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        businessId = intent.getStringExtra("businessId") ?: ""

        loadBusinessProfile()
        loadProductCatalog()
        setupDirectConnect()
        setupEditButton()
    }

    private fun loadBusinessProfile() {
        if (businessId.isEmpty()) return
        
        db.collection("businesses").document(businessId)
            .addSnapshotListener { doc, _ ->
                doc?.toObject(Business::class.java)?.let { business ->
                    binding.tvBusinessName.text = business.name
                    binding.tvDescription.text = business.description
                    binding.tvMicroFactoryId.text =
                        "Micro-factory ID: ${business.businessId} • Specialized in ${business.skillArea}"

                    // Capacity status
                    if (business.isAvailable) {
                        binding.chipCapacity.text = "Ready for ${business.capacityUnits} units ${business.capacityPeriod}"
                        binding.chipCapacity.setChipBackgroundColorResource(R.color.green_light_bg)
                        binding.chipCapacity.setTextColor(ContextCompat.getColor(this, R.color.forest_green))
                    } else {
                        binding.chipCapacity.text = "At Capacity"
                        binding.chipCapacity.setChipBackgroundColorResource(R.color.red_light_bg)
                        binding.chipCapacity.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_dark))
                    }

                    // Load images via Glide
                    if (business.profileImageUrl.isNotEmpty()) {
                        Glide.with(this).load(business.profileImageUrl)
                            .centerCrop()
                            .into(binding.imgHero)
                    }

                    // Store phone for Direct Connect
                    binding.btnDirectConnect.tag = business.phoneNumber
                }
            }
    }

    private fun loadProductCatalog() {
        if (businessId.isEmpty()) return

        db.collection("businesses").document(businessId)
            .collection("products")
            .addSnapshotListener { snapshot, _ ->
                val products = snapshot?.toObjects(Product::class.java) ?: emptyList()
                
                productAdapter = ProductAdapter(products)
                binding.recyclerProducts.layoutManager = LinearLayoutManager(this)
                binding.recyclerProducts.adapter = productAdapter
                binding.recyclerProducts.isNestedScrollingEnabled = false
            }
    }

    private fun setupDirectConnect() {
        binding.btnDirectConnect.setOnClickListener {
            val phone = it.tag as? String ?: return@setOnClickListener
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
            startActivity(intent)
        }
    }

    private fun setupEditButton() {
        binding.btnEditStory.setOnClickListener {
            android.widget.Toast.makeText(this, "Opening Edit Screen...", android.widget.Toast.LENGTH_SHORT).show()
            try {
                val intent = Intent(this, ProfileEditActivity::class.java)
                intent.putExtra("businessId", businessId)
                startActivity(intent)
            } catch (e: Exception) {
                android.widget.Toast.makeText(this, "Error: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
            }
        }
    }
}
