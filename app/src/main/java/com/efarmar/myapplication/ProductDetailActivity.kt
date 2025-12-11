package com.efarmar.myapplication

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.efarmar.myapplication.R
import com.efarmar.myapplication.models.Product
import com.google.firebase.auth.FirebaseAuth

class ProductDetailActivity : AppCompatActivity() {

    private lateinit var product: Product

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_product_detail)

        product = intent.getParcelableExtra<Product>("product")!!

        val productName: TextView = findViewById(R.id.product_name)
        val productPrice: TextView = findViewById(R.id.product_price)
        val productDescription: TextView = findViewById(R.id.product_description)
        val productImage: ImageView = findViewById(R.id.product_image)
        val messageSellerButton: Button = findViewById(R.id.message_seller_button)
        val callButton: Button = findViewById(R.id.call_button)
        val whatsappButton: Button = findViewById(R.id.whatsapp_button)

        productName.text = product.name
        productPrice.text = product.price.toString()
        productDescription.text = product.description

        Glide.with(this)
            .load(product.imageUrl)
            .into(productImage)

        messageSellerButton.setOnClickListener {
            val currentUser = FirebaseAuth.getInstance().currentUser
            if (currentUser != null) {
                val intent = Intent(this, ChatActivity::class.java)
                intent.putExtra("receiverId", product.sellerId)
                intent.putExtra("receiverName", product.sellerName)
                startActivity(intent)
            } else {
                Toast.makeText(this, "You must be logged in to send a message", Toast.LENGTH_SHORT).show()
            }
        }

        callButton.setOnClickListener {
            makePhoneCall(product.mobileNumber)
        }

        whatsappButton.setOnClickListener {
            openWhatsApp(product.whatsappNumber)
        }
    }

    private fun makePhoneCall(phoneNumber: String?) {
        if (phoneNumber.isNullOrEmpty()) {
            Toast.makeText(this, "Phone number is not available.", Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phoneNumber"))
        startActivity(intent)
    }

    private fun openWhatsApp(phoneNumber: String?) {
        if (phoneNumber.isNullOrEmpty()) {
            Toast.makeText(this, "Phone number is not available.", Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://api.whatsapp.com/send?phone=$phoneNumber"))
        startActivity(intent)
    }
}
