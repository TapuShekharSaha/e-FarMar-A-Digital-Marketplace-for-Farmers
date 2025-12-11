package com.efarmar.myapplication.fragments

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.efarmar.myapplication.EditProfileActivity
import com.efarmar.myapplication.LoginActivity
import com.efarmar.myapplication.MyProductsActivity
import com.efarmar.myapplication.R
import com.efarmar.myapplication.databinding.FragmentProfileBinding
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ProfileFragment : Fragment() {

    private lateinit var binding: FragmentProfileBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        loadUserData()
        setupClickListeners()
    }

    private fun loadUserData() {
        val userId = auth.currentUser?.uid
        if (userId != null) {
            firestore.collection("users").document(userId).get()
                .addOnSuccessListener { document ->
                    if (document != null && document.exists()) {
                        binding.userName.text = document.getString("name")
                        binding.userPhone.text = document.getString("phone")
                        binding.userEmail.text = document.getString("email")
                    } else {
                        binding.userName.text = ""
                        binding.userPhone.text = ""
                        binding.userEmail.text = auth.currentUser?.email
                    }
                }
                .addOnFailureListener { exception ->
                    Toast.makeText(requireContext(), "Error fetching profile: ${exception.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun setupClickListeners() {
        binding.editProfileButton.setOnClickListener {
            startActivity(Intent(requireContext(), EditProfileActivity::class.java))
        }

        binding.myProductsButton.setOnClickListener {
            startActivity(Intent(requireContext(), MyProductsActivity::class.java))
        }

        binding.myOrdersButton.setOnClickListener {
            activity?.findViewById<BottomNavigationView>(R.id.bottom_navigation)?.selectedItemId = R.id.nav_cart
        }

        binding.settingsButton.setOnClickListener {
            Toast.makeText(requireContext(), "Settings Clicked", Toast.LENGTH_SHORT).show()
        }

        binding.helpSupportButton.setOnClickListener {
            Toast.makeText(requireContext(), "Help & Support Clicked", Toast.LENGTH_SHORT).show()
        }

        binding.aboutAppButton.setOnClickListener {
            showAboutAppDialog()
        }

        binding.logoutButton.setOnClickListener {
            logoutUser()
        }

        // Social media links
        binding.shareAppButton.setOnClickListener {
            shareApp()
        }

        binding.rateAppButton.setOnClickListener {
            rateApp()
        }
    }

    private fun showAboutAppDialog() {
        val aboutMessage = """
            e-FarMar - A Farmers Digital Shop
            
            Developed by:
            • Tapu Shekhar Saha (M.tech CSE, NIT Meghalaya)
            
            This app provides a location-specific digital market for both buyers and sellers of value-added products from Meghalaya.
        """.trimIndent()

        android.app.AlertDialog.Builder(requireContext())
            .setTitle("About e-FarMar")
            .setMessage(aboutMessage)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun logoutUser() {
        auth.signOut()
        val intent = Intent(requireContext(), LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        requireActivity().finish()
    }

    private fun shareApp() {
        val shareIntent = Intent(Intent.ACTION_SEND)
        shareIntent.type = "text/plain"
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "e-FarMar App")
        shareIntent.putExtra(Intent.EXTRA_TEXT, "Check out e-FarMar - A Farmers Digital Shop for value-added products from Meghalaya!")
        startActivity(Intent.createChooser(shareIntent, "Share via"))
    }

    private fun rateApp() {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=${requireContext().packageName}")))
        } catch (e: Exception) {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=${requireContext().packageName}")))
        }
    }
}
