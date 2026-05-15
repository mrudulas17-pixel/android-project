package com.example.kutirakushala

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.kutirakushala.databinding.ActivityProfileEditBinding
import com.google.firebase.firestore.FirebaseFirestore

class ProfileEditActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileEditBinding
    private lateinit var db: FirebaseFirestore
    private var businessId = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        try {
            super.onCreate(savedInstanceState)
            binding = ActivityProfileEditBinding.inflate(layoutInflater)
            setContentView(binding.root)

            db = FirebaseFirestore.getInstance()

            businessId = intent.getStringExtra("businessId") ?: ""
            if (businessId.isEmpty()) {
                // Create New Mode
                binding.toolbarEdit.title = "Add New Business"
            } else {
                loadCurrentProfile()
            }

            binding.btnSave.setOnClickListener {
                saveChanges()
            }
        } catch (e: Exception) {
            Toast.makeText(this, "FATAL CRASH: ${e.message}", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    private fun loadCurrentProfile() {
        binding.progressBar.visibility = View.VISIBLE
        db.collection("businesses").document(businessId).get()
            .addOnSuccessListener { document ->
                binding.progressBar.visibility = View.GONE
                if (document != null && document.exists()) {
                    val business = document.toObject(Business::class.java)
                    business?.let {
                        binding.etBusinessName.setText(it.name)
                        binding.etOwnerName.setText(it.ownerName)
                        binding.etPhone.setText(it.phoneNumber)
                        binding.etSkillArea.setText(it.skillArea)
                        binding.etLocation.setText(it.location)
                        binding.etMicroFactoryId.setText(it.businessId)
                        
                        binding.switchAvailable.isChecked = it.isAvailable
                        binding.etCapacity.setText(it.capacityUnits.toString())
                        binding.etCapacityPeriod.setText(it.capacityPeriod)
                        
                        binding.etDescription.setText(it.description)
                    }
                }
            }
            .addOnFailureListener {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this, "Failed to load profile", Toast.LENGTH_SHORT).show()
            }
    }

    private fun saveChanges() {
        val name = binding.etBusinessName.text.toString().trim()
        val ownerName = binding.etOwnerName.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()
        val skillArea = binding.etSkillArea.text.toString().trim()
        val location = binding.etLocation.text.toString().trim()
        val isAvailable = binding.switchAvailable.isChecked
        val capacityUnits = binding.etCapacity.text.toString().toIntOrNull() ?: 0
        val capacityPeriod = binding.etCapacityPeriod.text.toString().trim()
        val description = binding.etDescription.text.toString().trim()

        if (name.isEmpty() || phone.isEmpty() || skillArea.isEmpty()) {
            Toast.makeText(this, "Please fill out the required fields", Toast.LENGTH_SHORT).show()
            return
        }

        binding.progressBar.visibility = View.VISIBLE
        binding.btnSave.isEnabled = false

        val businessIdToSave = if (businessId.isEmpty()) "vendor_${System.currentTimeMillis()}" else businessId
        val updates = mapOf(
            "businessId" to businessIdToSave,
            "name" to name,
            "ownerName" to ownerName,
            "phoneNumber" to phone,
            "skillArea" to skillArea,
            "location" to location,
            "isAvailable" to isAvailable,
            "capacityUnits" to capacityUnits,
            "capacityPeriod" to capacityPeriod,
            "description" to description,
            "category" to "Craft",
            "profileImageUrl" to "android.resource://com.example.kutirakushala/drawable/vendor_1"
        )

        if (businessId.isEmpty()) {
            db.collection("businesses").document(businessIdToSave).set(updates)
                .addOnSuccessListener {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(this, "Business Added Successfully!", Toast.LENGTH_SHORT).show()
                    finish()
                }
        } else {
            db.collection("businesses").document(businessIdToSave).update(updates)
                .addOnSuccessListener {
                    binding.progressBar.visibility = View.GONE
                    binding.btnSave.isEnabled = true
                    Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .addOnFailureListener { e ->
                    binding.progressBar.visibility = View.GONE
                    binding.btnSave.isEnabled = true
                    Toast.makeText(this, "Failed to update profile: ${e.message}", Toast.LENGTH_LONG).show()
                }
        }
    }
}
