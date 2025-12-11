package com.efarmar.myapplication

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.efarmar.myapplication.R
import com.efarmar.myapplication.adapters.MyProductAdapter
import com.efarmar.myapplication.models.Product
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage

class MyProductsActivity : AppCompatActivity() {

    private lateinit var myProductsRecyclerView: RecyclerView
    private lateinit var emptyView: TextView
    private lateinit var myProductAdapter: MyProductAdapter
    private val productList = mutableListOf<Product>()

    private lateinit var firestore: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private lateinit var storage: FirebaseStorage

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_products)

        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        firestore = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()
        storage = FirebaseStorage.getInstance()

        myProductsRecyclerView = findViewById(R.id.myProductsRecyclerView)
        emptyView = findViewById(R.id.emptyView)

        setupRecyclerView()
        fetchMyProducts()
    }

    private fun setupRecyclerView() {
        myProductAdapter = MyProductAdapter(productList) { product ->
            showDeleteConfirmationDialog(product)
        }
        myProductsRecyclerView.layoutManager = LinearLayoutManager(this)
        myProductsRecyclerView.adapter = myProductAdapter
    }

    private fun fetchMyProducts() {
        val currentUserId = auth.currentUser?.uid
        if (currentUserId == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
            return
        }

        firestore.collection("products")
            .whereEqualTo("sellerId", currentUserId)
            .get()
            .addOnSuccessListener { documents ->
                productList.clear()
                for (document in documents) {
                    val product = document.toObject(Product::class.java)
                    productList.add(product)
                }
                myProductAdapter.notifyDataSetChanged()
                updateEmptyView()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error fetching products: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun updateEmptyView() {
        if (productList.isEmpty()) {
            myProductsRecyclerView.visibility = View.GONE
            emptyView.visibility = View.VISIBLE
        } else {
            myProductsRecyclerView.visibility = View.VISIBLE
            emptyView.visibility = View.GONE
        }
    }

    private fun showDeleteConfirmationDialog(product: Product) {
        AlertDialog.Builder(this)
            .setTitle("Delete Product")
            .setMessage("Are you sure you want to delete this product? This action cannot be undone.")
            .setPositiveButton("Delete") { _, _ ->
                deleteProduct(product)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteProduct(product: Product) {
        firestore.collection("products").document(product.id)
            .delete()
            .addOnSuccessListener { 
                // Immediately update the UI
                onProductDeletionSuccess(product)

                // Then, attempt to delete the image from Storage in the background
                if (product.imageUrl.isNotEmpty()) {
                    val imageRef = storage.getReferenceFromUrl(product.imageUrl)
                    imageRef.delete().addOnFailureListener { e ->
                        // Log or inform the user, but the UI is already updated
                        Toast.makeText(this, "Could not delete product image: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error deleting product: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun onProductDeletionSuccess(product: Product) {
        Toast.makeText(this, "Product deleted successfully", Toast.LENGTH_SHORT).show()
        productList.remove(product)
        myProductAdapter.notifyDataSetChanged()
        updateEmptyView()
    }


    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
