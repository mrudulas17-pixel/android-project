package com.example.kutirakushala

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.kutirakushala.databinding.ItemBusinessCardBinding

class BusinessAdapter(
    private val businesses: List<Business>,
    private val onItemClick: (Business) -> Unit
) : RecyclerView.Adapter<BusinessAdapter.BusinessViewHolder>() {

    inner class BusinessViewHolder(val binding: ItemBusinessCardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(business: Business) {
            binding.tvBusinessName.text = business.name
            binding.tvSkillArea.text = business.skillArea

            if (business.isAvailable) {
                binding.tvAvailabilityBadge.text = "● Available"
                binding.tvAvailabilityBadge.setBackgroundResource(R.drawable.bg_badge_available)
            } else {
                binding.tvAvailabilityBadge.text = "● At Capacity"
                binding.tvAvailabilityBadge.setBackgroundResource(R.drawable.bg_badge_capacity)
            }

            // Load image using Glide
            if (business.profileImageUrl.isNotEmpty()) {
                Glide.with(binding.root.context)
                    .load(business.profileImageUrl)
                    .centerCrop()
                    .into(binding.imgHero)
            } else {
                binding.imgHero.setBackgroundColor(ContextCompat.getColor(binding.root.context, android.R.color.darker_gray))
                binding.imgHero.setImageDrawable(null)
            }

            binding.fabCall.setOnClickListener {
                if (business.phoneNumber.isNotEmpty()) {
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${business.phoneNumber}"))
                    binding.root.context.startActivity(intent)
                }
            }

            binding.root.setOnClickListener {
                onItemClick(business)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BusinessViewHolder {
        val binding = ItemBusinessCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BusinessViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BusinessViewHolder, position: Int) {
        holder.bind(businesses[position])
    }

    override fun getItemCount() = businesses.size
}
