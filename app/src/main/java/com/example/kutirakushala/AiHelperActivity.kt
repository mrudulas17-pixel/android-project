package com.example.kutirakushala
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.example.kutirakushala.databinding.ActivityAiHelperBinding

class AiHelperActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAiHelperBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAiHelperBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSend.setOnClickListener {
            val message = binding.etMessage.text.toString().trim()
            if (message.isNotEmpty()) {
                addMessageToChat(message, isUser = true)
                binding.etMessage.text.clear()
                
                // Simulate AI typing delay
                binding.root.postDelayed({
                    simulateGeminiResponse(message)
                }, 1000)
            }
        }
    }

    private fun simulateGeminiResponse(userMessage: String) {
        val lowerMsg = userMessage.lowercase()
        val response = when {
            lowerMsg.contains("toy") || lowerMsg.contains("channapatna") -> 
                "Channapatna Wooden Toys offers traditional organic wooden toys colored with vegetable dyes. Safe for children! They currently produce around 500 units per month."
                
            lowerMsg.contains("spice") || lowerMsg.contains("malnad") -> 
                "Malnad Organic Spices provides fresh, shade-dried organic spices from the Western Ghats. Completely pesticide free! They supply up to 100kg per week."
                
            lowerMsg.contains("cotton") || lowerMsg.contains("udupi") -> 
                "Udupi Cotton Weavers society makes authentic GI-tagged Udupi cotton sarees with traditional motifs. Excellent for boutiques!"
                
            lowerMsg.contains("bidri") || lowerMsg.contains("metal") -> 
                "Bidriware Masters specialize in intricate silver inlay work on zinc and copper alloys. Perfect for corporate gifting from Bidar."
                
            lowerMsg.contains("coffee") || lowerMsg.contains("coorg") || lowerMsg.contains("madikeri") -> 
                "Coorg Heritage Coffee offers premium Arabica and Robusta beans roasted to perfection right from the estate. They can supply 200kg per week."
                
            lowerMsg.contains("silk") || lowerMsg.contains("mysore") -> 
                "Mysore Silk Emporium provides pure Mysore silk with authentic zari work, famous for royal heritage weaves! Perfect for bridal collections."
                
            lowerMsg.contains("kinhal") || lowerMsg.contains("wood") || lowerMsg.contains("art") || lowerMsg.contains("koppal") -> 
                "Kinhal Artistry features traditional Kinhal craft idols and murals painted with natural colors by local folk artists from Koppal."
                
            lowerMsg.contains("cart") || lowerMsg.contains("buy") || lowerMsg.contains("order") -> 
                "To buy or request quotes, simply tap 'Add to Cart' on any product. Then open your Cart from the top-left of the Home screen to adjust quantities and submit your wholesale request."
                
            lowerMsg.contains("hello") || lowerMsg.contains("hi") || lowerMsg.contains("hey") -> 
                "Namaskara! I am your AI guide. You can ask me about any of our vendors, such as Coorg Coffee, Mysore Silk, Kinhal Art, or Malnad Spices!"
                
            else -> 
                "That's a great question! While I don't have the exact details on that right now, you can explore all our authentic artisans on the Home screen or use the Search bar at the top."
        }
        addMessageToChat(response, isUser = false)
    }

    private fun addMessageToChat(text: String, isUser: Boolean) {
        val card = CardView(this).apply {
            radius = 32f
            setCardBackgroundColor(getColor(if (isUser) R.color.forest_green else R.color.terracotta))
            setContentPadding(32, 32, 32, 32)
        }

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            gravity = if (isUser) Gravity.END else Gravity.START
            bottomMargin = 32
            if (isUser) {
                marginStart = 100
            } else {
                marginEnd = 100
            }
        }
        card.layoutParams = params

        val textView = TextView(this).apply {
            this.text = text
            setTextColor(getColor(R.color.card_white))
            textSize = 16f
        }
        card.addView(textView)

        binding.chatContainer.addView(card)

        // Scroll to bottom
        binding.chatScroll.post {
            binding.chatScroll.fullScroll(android.view.View.FOCUS_DOWN)
        }
    }
}
