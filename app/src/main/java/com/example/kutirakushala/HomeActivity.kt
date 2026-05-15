package com.example.kutirakushala

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.kutirakushala.databinding.ActivityHomeBinding
import com.google.android.material.chip.Chip
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private lateinit var businessAdapter: BusinessAdapter
    private val businessList = mutableListOf<Business>()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupSearchView()
        setupCategoryChips()
        fetchBusinesses()
        setupBottomNav()
        setupFab()
        
        binding.ivCart.setOnClickListener {
            startActivity(Intent(this, WholesaleCartActivity::class.java))
        }
        
        // Temporarily seed database with testing data
        seedFirestoreForTesting()
        
        // Clean up test vendors created during debugging
        db.collection("businesses")
            .whereEqualTo("name", "Kutira Handlooms (Test)")
            .get()
            .addOnSuccessListener { snapshot ->
                for (doc in snapshot) {
                    doc.reference.update(
                        "name", "Kutira Handlooms",
                        "profileImageUrl", "android.resource://com.example.kutirakushala/drawable/product_p5"
                    )
                }
            }
            
        // Safely update manually added products by iterating businesses first (handles trailing spaces in names)
        db.collection("businesses").get().addOnSuccessListener { busSnap ->
            for (bDoc in busSnap) {
                bDoc.reference.collection("products").get().addOnSuccessListener { prodSnap ->
                    for (pDoc in prodSnap) {
                        val name = pDoc.getString("name") ?: ""
                        if (name.contains("Ilkal", ignoreCase = true)) {
                            pDoc.reference.update("imageUrl", "android.resource://com.example.kutirakushala/drawable/product_ilkal_saree")
                        }
                        if (name.contains("Raw Silk", ignoreCase = true)) {
                            pDoc.reference.update("imageUrl", "android.resource://com.example.kutirakushala/drawable/product_raw_fabric")
                        }
                    }
                }
            }
        }
    }

    private fun setupRecyclerView() {
        businessAdapter = BusinessAdapter(businessList) { business ->
            val intent = Intent(this, BusinessProfileActivity::class.java)
            intent.putExtra("businessId", business.businessId)
            startActivity(intent)
        }
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = businessAdapter
    }

    private fun fetchBusinesses(category: String = "All", query: String = "") {
        var firestoreQuery: Query = db.collection("businesses").limit(20)

        if (category != "All") {
            firestoreQuery = firestoreQuery.whereEqualTo("category", category)
        }

        firestoreQuery.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Snackbar.make(binding.root, "Firebase Error: ${error.message}", Snackbar.LENGTH_LONG).show()
                return@addSnapshotListener
            }
            businessList.clear()
            snapshot?.documents?.forEach { doc ->
                val business = doc.toObject(Business::class.java)
                business?.let {
                    if (query.isEmpty() || it.name.contains(query, ignoreCase = true) ||
                        it.skillArea.contains(query, ignoreCase = true)) {
                        businessList.add(it)
                    }
                }
            }
            businessAdapter.notifyDataSetChanged()
        }
    }

    private fun setupSearchView() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?) = false
            override fun onQueryTextChange(newText: String?): Boolean {
                fetchBusinesses(query = newText ?: "")
                return true
            }
        })
    }

    private fun setupCategoryChips() {
        binding.chipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            val checkedId = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            val chip = group.findViewById<Chip>(checkedId)
            fetchBusinesses(category = chip.text.toString())
        }
    }

    private fun setupFab() {
        binding.fabAddBusiness.setOnClickListener {
            val intent = Intent(this, ProfileEditActivity::class.java)
            startActivity(intent)
        }
    }

    private fun showOfflineSnackbar() {
        Snackbar.make(binding.root,
            "Showing cached data — connect to internet for latest updates",
            Snackbar.LENGTH_LONG).show()
    }

    private fun setupBottomNav() {
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home    -> true
                R.id.nav_profile -> {
                    startActivity(Intent(this, AuthActivity::class.java))
                    true
                }
                R.id.nav_ai      -> {
                    startActivity(Intent(this, AiHelperActivity::class.java))
                    true
                }
                else -> false
            }
        }
    }

    private fun seedFirestoreForTesting() {
        val prefs = getSharedPreferences("kutira_prefs", MODE_PRIVATE)
        if (prefs.getBoolean("is_seeded_v2", false)) return

        val vendors = listOf(
            Business(businessId = "vendor_1", name = "Channapatna Wooden Toys", ownerName = "Artisan Co-op", skillArea = "Craft", location = "Channapatna", phoneNumber = "09876543211", description = "Traditional organic wooden toys colored with vegetable dyes. Safe for children.", isAvailable = true, capacityUnits = 500, capacityPeriod = "per month", category = "Craft", profileImageUrl = "android.resource://com.example.kutirakushala/drawable/vendor_1", tags = listOf("Eco-friendly", "Toys", "Handcrafted")),
            Business(businessId = "vendor_2", name = "Malnad Organic Spices", ownerName = "Farm Direct", skillArea = "Farming", location = "Shivamogga", phoneNumber = "09876543212", description = "Fresh, shade-dried organic spices from the Western Ghats. Pesticide free.", isAvailable = true, capacityUnits = 100, capacityPeriod = "kg per week", category = "Food", profileImageUrl = "android.resource://com.example.kutirakushala/drawable/vendor_2", tags = listOf("Organic", "Spices", "Export Quality")),
            Business(businessId = "vendor_3", name = "Udupi Cotton Weavers", ownerName = "Weavers Society", skillArea = "Handloom", location = "Udupi", phoneNumber = "09876543213", description = "Authentic GI-tagged Udupi cotton sarees with traditional motifs.", isAvailable = true, capacityUnits = 50, capacityPeriod = "per month", category = "Textile", profileImageUrl = "android.resource://com.example.kutirakushala/drawable/vendor_3", tags = listOf("Handloom", "Cotton", "GI Tagged")),
            Business(businessId = "vendor_4", name = "Bidriware Masters", ownerName = "Master Craftsmen", skillArea = "Metalcraft", location = "Bidar", phoneNumber = "09876543214", description = "Intricate silver inlay work on zinc and copper alloys. Perfect for corporate gifting.", isAvailable = false, capacityUnits = 0, capacityPeriod = "currently", category = "Craft", profileImageUrl = "android.resource://com.example.kutirakushala/drawable/vendor_4", tags = listOf("Metal Art", "Corporate Gifting")),
            Business(businessId = "vendor_5", name = "Coorg Heritage Coffee", ownerName = "Coffee Estate", skillArea = "Roastery", location = "Madikeri", phoneNumber = "09876543215", description = "Premium Arabica and Robusta beans roasted to perfection. From estate to cup.", isAvailable = true, capacityUnits = 200, capacityPeriod = "kg per week", category = "Food", profileImageUrl = "android.resource://com.example.kutirakushala/drawable/vendor_5", tags = listOf("Coffee", "Estate Grown", "Fresh Roast")),
            Business(businessId = "vendor_6", name = "Mysore Silk Emporium", ownerName = "Silk Weavers", skillArea = "Silk Weaving", location = "Mysuru", phoneNumber = "09876543216", description = "Pure Mysore silk with authentic zari work. Famous for royal heritage weaves.", isAvailable = true, capacityUnits = 20, capacityPeriod = "per month", category = "Textile", profileImageUrl = "android.resource://com.example.kutirakushala/drawable/vendor_6", tags = listOf("Pure Silk", "Zari", "Bridal")),
            Business(businessId = "vendor_7", name = "Kinhal Artistry", ownerName = "Folk Artists", skillArea = "Wood Carving", location = "Koppal", phoneNumber = "09876543217", description = "Traditional Kinhal craft idols and murals painted with natural colors.", isAvailable = true, capacityUnits = 10, capacityPeriod = "per month", category = "Craft", profileImageUrl = "android.resource://com.example.kutirakushala/drawable/vendor_7", tags = listOf("Traditional Art", "Decor"))
        )

        val productsMap = mapOf(
            "vendor_1" to listOf(Product("p1", "Stacking Rings", 250.0, "pc", 20, "android.resource://com.example.kutirakushala/drawable/product_p1"), Product("p2", "Pull-along Train", 450.0, "pc", 10, "android.resource://com.example.kutirakushala/drawable/product_p2")),
            "vendor_2" to listOf(Product("p3", "Black Pepper Whole", 800.0, "kg", 5, "android.resource://com.example.kutirakushala/drawable/product_p3"), Product("p4", "Green Cardamom", 2500.0, "kg", 2, "android.resource://com.example.kutirakushala/drawable/product_p4")),
            "vendor_3" to listOf(Product("p5", "Plain Udupi Cotton Saree", 1200.0, "pc", 10, "android.resource://com.example.kutirakushala/drawable/product_p5"), Product("p6", "Checked Pattern Saree", 1500.0, "pc", 10, "android.resource://com.example.kutirakushala/drawable/product_p6")),
            "vendor_4" to listOf(Product("p7", "Bidriware Flower Vase", 3500.0, "pc", 5, "android.resource://com.example.kutirakushala/drawable/product_p7"), Product("p8", "Silver Inlay Box", 2200.0, "pc", 5, "android.resource://com.example.kutirakushala/drawable/product_p8")),
            "vendor_5" to listOf(Product("p9", "Arabica Filter Blend", 600.0, "kg", 10, "android.resource://com.example.kutirakushala/drawable/product_p9"), Product("p10", "Robusta Dark Roast", 450.0, "kg", 10, "android.resource://com.example.kutirakushala/drawable/product_p10")),
            "vendor_6" to listOf(Product("p11", "Mysore Crepe Silk", 8500.0, "pc", 5, "android.resource://com.example.kutirakushala/drawable/product_silk"), Product("p12", "Silk Stole", 2500.0, "pc", 15, "android.resource://com.example.kutirakushala/drawable/product_silk")),
            "vendor_7" to listOf(Product("p13", "Garuda Wooden Idol", 5500.0, "pc", 2, "android.resource://com.example.kutirakushala/drawable/product_p13"), Product("p14", "Decorative Fruit Set", 1200.0, "set", 5, "android.resource://com.example.kutirakushala/drawable/product_p14"))
        )

        vendors.forEach { vendor ->
            db.collection("businesses").document(vendor.businessId).set(vendor)
            productsMap[vendor.businessId]?.forEach { product ->
                db.collection("businesses").document(vendor.businessId).collection("products").document(product.productId).set(product)
            }
        }
        
        prefs.edit().putBoolean("is_seeded_v10", true).apply()
        Snackbar.make(binding.root, "7 Vendors added with high-quality AI images!", Snackbar.LENGTH_LONG).show()
    }
}
