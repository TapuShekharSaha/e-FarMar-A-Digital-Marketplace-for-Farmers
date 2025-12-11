package com.efarmar.myapplication.fragments

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.efarmar.myapplication.ProductDetailActivity
import com.efarmar.myapplication.R
import com.efarmar.myapplication.adapters.ProductAdapter
import com.efarmar.myapplication.databinding.FragmentHomeBinding
import com.efarmar.myapplication.models.Product
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import java.util.Date

class HomeFragment : Fragment() {

    private lateinit var binding: FragmentHomeBinding
    private lateinit var productAdapter: ProductAdapter
    private lateinit var firestore: FirebaseFirestore
    private var productsListener: ListenerRegistration? = null
    private lateinit var sharedPreferences: SharedPreferences

    private val allProducts = mutableListOf<Product>()
    private val displayedProducts = mutableListOf<Product>()

    private var currentFilter = "All"
    private var currentSearchQuery = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        firestore = FirebaseFirestore.getInstance()
        sharedPreferences = requireActivity().getSharedPreferences("eFarmerPrefs", Context.MODE_PRIVATE)

        setupRecyclerViews()
        listenForProducts()
        checkForNewProducts()
        setupSearch()
        setupFilterChips()

        binding.swipeRefreshLayout.setOnRefreshListener {
            listenForProducts()
        }
    }

    private fun setupRecyclerViews() {
        productAdapter = ProductAdapter(displayedProducts) { product ->
            val intent = Intent(requireContext(), ProductDetailActivity::class.java)
            intent.putExtra("product", product)
            startActivity(intent)
        }
        binding.productsRecyclerView.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = productAdapter
        }
    }

    private fun listenForProducts() {
        binding.swipeRefreshLayout.isRefreshing = true
        productsListener = firestore.collection("products")
            .orderBy("timestamp", Query.Direction.DESCENDING) // Order by timestamp
            .addSnapshotListener { snapshots, e ->
                binding.swipeRefreshLayout.isRefreshing = false
                if (e != null) {
                    return@addSnapshotListener
                }

                if (snapshots != null) {
                    allProducts.clear()
                    for (doc in snapshots) {
                        val product = doc.toObject(Product::class.java)
                        allProducts.add(product)
                    }
                    filterProducts()
                }
            }
    }

    private fun checkForNewProducts() {
        val lastVisit = sharedPreferences.getLong("lastVisitTimestamp", 0)
        if (lastVisit > 0) {
            firestore.collection("products")
                .whereGreaterThan("timestamp", Date(lastVisit))
                .get()
                .addOnSuccessListener { documents ->
                    if (!documents.isEmpty) {
                        val message = if (documents.size() == 1) {
                            "1 new product has been added."
                        } else {
                            "${documents.size()} new products have been added."
                        }
                        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
                    }
                }
        }
    }

    override fun onPause() {
        super.onPause()
        sharedPreferences.edit().putLong("lastVisitTimestamp", Date().time).apply()
    }

    private fun setupSearch() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                currentSearchQuery = query.orEmpty()
                filterProducts()
                binding.searchView.clearFocus()
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                currentSearchQuery = newText.orEmpty()
                filterProducts()
                return true
            }
        })
    }

    private fun setupFilterChips() {
        binding.chipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            if (checkedIds.isNotEmpty()) {
                currentFilter = when (checkedIds[0]) {
                    R.id.chipAll -> "All"
                    R.id.chipVegetable -> "Vegetable"
                    R.id.chipChips -> "Chips"
                    R.id.chipJam -> "Jam"
                    R.id.chipCookies -> "Cookies"
                    R.id.chipPickle -> "Pickle"
                    else -> "All"
                }
                filterProducts()
            }
        }
    }

    private fun filterProducts() {
        var filteredList = if (currentFilter == "All") {
            allProducts
        } else {
            allProducts.filter { it.category.equals(currentFilter, ignoreCase = true) }
        }

        if (currentSearchQuery.isNotEmpty()) {
            filteredList = filteredList.filter {
                it.name.contains(currentSearchQuery, ignoreCase = true) ||
                it.brandName.contains(currentSearchQuery, ignoreCase = true)
            }
        }

        displayedProducts.clear()
        displayedProducts.addAll(filteredList)
        productAdapter.notifyDataSetChanged()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        productsListener?.remove() // Stop listening to prevent memory leaks
    }
}
