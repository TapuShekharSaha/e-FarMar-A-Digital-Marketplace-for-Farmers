package com.efarmar.myapplication.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.efarmar.myapplication.R
import com.efarmar.myapplication.adapters.CartAdapter
import com.efarmar.myapplication.adapters.CartItemListener
import com.efarmar.myapplication.databinding.FragmentCartBinding
import com.efarmar.myapplication.models.CartItem
import com.efarmar.myapplication.models.CartRepository

class CartFragment : Fragment(), CartItemListener {

    private var _binding: FragmentCartBinding? = null
    private val binding get() = _binding!!

    private lateinit var cartAdapter: CartAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupClickListeners()
    }

    override fun onResume() {
        super.onResume()
        // Refresh the UI every time the fragment becomes visible
        onCartItemUpdated()
    }

    private fun setupRecyclerView() {
        cartAdapter = CartAdapter(this) // Pass the fragment as the listener

        binding.cartRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = cartAdapter
        }
    }

    private fun setupClickListeners() {
        binding.checkoutButton.setOnClickListener {
            if (CartRepository.cartItems.isNotEmpty()) {
                showContactSellersDialog()
            } else {
                Toast.makeText(requireContext(), "Cart is empty", Toast.LENGTH_SHORT).show()
            }
        }

        binding.clearCartButton.setOnClickListener {
            if (CartRepository.cartItems.isNotEmpty()) {
                AlertDialog.Builder(requireContext())
                    .setTitle("Clear Cart")
                    .setMessage("Are you sure you want to clear your cart?")
                    .setPositiveButton("Yes") { _, _ ->
                        CartRepository.clearCart() // Use repository to clear cart
                        onCartItemUpdated()
                    }
                    .setNegativeButton("No", null)
                    .show()
            }
        }

        binding.continueShoppingButton.setOnClickListener {
            // Navigate back to HomeFragment
            requireActivity().findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottom_navigation).selectedItemId = R.id.nav_home
        }
    }

    override fun onCartItemUpdated() {
        cartAdapter.notifyDataSetChanged()
        // Update Total Price from Repository
        binding.totalPrice.text = String.format("₹%.2f", CartRepository.getTotalPrice())

        // Update Empty State
        if (CartRepository.cartItems.isEmpty()) {
            binding.emptyCartLayout.visibility = View.VISIBLE
            binding.cartRecyclerView.visibility = View.GONE
            binding.cartSummary.visibility = View.GONE
        } else {
            binding.emptyCartLayout.visibility = View.GONE
            binding.cartRecyclerView.visibility = View.VISIBLE
            binding.cartSummary.visibility = View.VISIBLE
        }
    }

    override fun onItemClicked(cartItem: CartItem) {
        Toast.makeText(requireContext(), "Clicked: ${cartItem.product.name}", Toast.LENGTH_SHORT).show()
    }

    private fun showContactSellersDialog() {
        val sellerContacts = CartRepository.cartItems.map { 
            Triple(it.product.sellerName, it.product.mobileNumber, it.product.whatsappNumber) 
        }.toSet()
        
        val message = StringBuilder("Please contact the following sellers directly:\n\n")
        sellerContacts.forEach { (name, mobile, whatsapp) -> 
            message.append("$name\nCall: $mobile\nWhatsApp: $whatsapp\n\n") 
        }
        message.append("As per app policy, all transactions should be done directly between buyers and sellers.")

        AlertDialog.Builder(requireContext())
            .setTitle("Contact Sellers")
            .setMessage(message.toString())
            .setPositiveButton("OK") { _, _ ->
                // Clear the cart after showing the dialog
                CartRepository.clearCart()
                onCartItemUpdated()
                Toast.makeText(requireContext(), "Cart cleared. Please contact sellers.", Toast.LENGTH_LONG).show()
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null // Clear the binding reference to prevent memory leaks
    }
}
