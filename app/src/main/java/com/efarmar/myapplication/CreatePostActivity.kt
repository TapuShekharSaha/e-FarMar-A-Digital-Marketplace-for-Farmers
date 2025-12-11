package com.efarmar.myapplication

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.efarmar.myapplication.R
import com.efarmar.myapplication.models.Product
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import java.util.UUID

class CreatePostActivity : AppCompatActivity() {

    private lateinit var productImageView: ImageView
    private lateinit var selectImageButton: Button
    private lateinit var productNameEditText: EditText
    private lateinit var descriptionEditText: EditText
    private lateinit var priceEditText: EditText
    private lateinit var mobileNumberEditText: EditText
    private lateinit var whatsappNumberEditText: EditText
    private lateinit var categorySpinner: Spinner
    private lateinit var postProductButton: Button
    private lateinit var progressBar: ProgressBar

    private var imageUri: Uri? = null

    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore
    private lateinit var storage: FirebaseStorage

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_post)

        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()
        storage = FirebaseStorage.getInstance()

        productImageView = findViewById(R.id.productImageView)
        selectImageButton = findViewById(R.id.selectImageButton)
        productNameEditText = findViewById(R.id.productNameEditText)
        descriptionEditText = findViewById(R.id.descriptionEditText)
        priceEditText = findViewById(R.id.priceEditText)
        mobileNumberEditText = findViewById(R.id.mobileNumberEditText)
        whatsappNumberEditText = findViewById(R.id.whatsappNumberEditText)
        categorySpinner = findViewById(R.id.categorySpinner)
        postProductButton = findViewById(R.id.postProductButton)
        progressBar = findViewById(R.id.progressBar)

        setupCategorySpinner()

        selectImageButton.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT)
            intent.type = "image/*"
            imagePickerLauncher.launch(intent)
        }

        postProductButton.setOnClickListener {
            handlePostButtonClick()
        }
    }

    private val imagePickerLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            imageUri = result.data?.data
            productImageView.setImageURI(imageUri)
        }
    }

    private fun setupCategorySpinner() {
        val categories = listOf("Vegetable", "Chips", "Jam", "Cookies", "Pickle", "Flour")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        categorySpinner.adapter = adapter
    }

    private fun handlePostButtonClick() {
        val name = productNameEditText.text.toString().trim()
        val description = descriptionEditText.text.toString().trim()
        val priceText = priceEditText.text.toString().trim()
        val mobileNumber = mobileNumberEditText.text.toString().trim()
        val whatsappNumber = whatsappNumberEditText.text.toString().trim()
        val category = categorySpinner.selectedItem.toString()

        if (name.isEmpty() || description.isEmpty() || priceText.isEmpty() || mobileNumber.isEmpty() || whatsappNumber.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show()
            return
        }

        progressBar.visibility = View.VISIBLE
        postProductButton.isEnabled = false

        val price = priceText.toDoubleOrNull()
        if (price == null) {
            Toast.makeText(this, "Invalid price format", Toast.LENGTH_SHORT).show()
            progressBar.visibility = View.GONE
            postProductButton.isEnabled = true
            return
        }

        if (imageUri != null) {
            val fileName = UUID.randomUUID().toString()
            val storageRef = storage.reference.child("product_images/$fileName")

            storageRef.putFile(imageUri!!)
                .addOnSuccessListener { 
                    storageRef.downloadUrl.addOnSuccessListener { uri ->
                        saveProductToFirestore(name, description, price, mobileNumber, whatsappNumber, category, uri.toString())
                    }
                }
                .addOnFailureListener { e ->
                    progressBar.visibility = View.GONE
                    postProductButton.isEnabled = true
                    Toast.makeText(this, "Image upload failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        } else {
            saveProductToFirestore(name, description, price, mobileNumber, whatsappNumber, category, "")
        }
    }

    private fun saveProductToFirestore(name: String, description: String, price: Double, mobileNumber: String, whatsappNumber: String, category: String, imageUrl: String) {
        val currentUser = auth.currentUser
        val sellerId = currentUser?.uid

        if (sellerId == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
            progressBar.visibility = View.GONE
            postProductButton.isEnabled = true
            return
        }

        firestore.collection("users").document(sellerId).get()
            .addOnSuccessListener { userDoc ->
                if (userDoc != null && userDoc.exists()) {
                    val sellerName = userDoc.getString("name") ?: "Seller"

                    val productId = firestore.collection("products").document().id
                    val product = Product(
                        id = productId,
                        name = name,
                        description = description,
                        price = price,
                        mobileNumber = mobileNumber,
                        whatsappNumber = whatsappNumber,
                        category = category,
                        imageUrl = imageUrl,
                        sellerId = sellerId,
                        sellerName = sellerName,
                        minimumOrder = 1,
                        quantity = "1",
                        location = "Umlam",
                        rating = 0.0f,
                        brandName = "N/A"
                    )

                    firestore.collection("products").document(productId)
                        .set(product)
                        .addOnSuccessListener {
                            progressBar.visibility = View.GONE
                            Toast.makeText(this, "Product posted successfully!", Toast.LENGTH_SHORT).show()
                            finish()
                        }
                        .addOnFailureListener { e ->
                            progressBar.visibility = View.GONE
                            postProductButton.isEnabled = true
                            Toast.makeText(this, "Error posting product: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                } else {
                    Toast.makeText(this, "Could not find seller details to post product.", Toast.LENGTH_SHORT).show()
                    progressBar.visibility = View.GONE
                    postProductButton.isEnabled = true
                }
            }
            .addOnFailureListener { e ->
                progressBar.visibility = View.GONE
                postProductButton.isEnabled = true
                Toast.makeText(this, "Error fetching user details: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
