package com.efarmar.myapplication

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.Fragment
import com.efarmar.myapplication.R
import com.efarmar.myapplication.fragments.CartFragment
import com.efarmar.myapplication.fragments.HomeFragment
import com.efarmar.myapplication.fragments.MessagesFragment
import com.efarmar.myapplication.fragments.PostFragment
import com.efarmar.myapplication.fragments.ProfileFragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.navigation.NavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging

class MainActivity : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navigationView: NavigationView
    private lateinit var toolbar: Toolbar
    private lateinit var toggle: ActionBarDrawerToggle
    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    // For handling phone call permission requests
    private var pendingPhoneNumber: String? = null
    private val CALL_PHONE_PERMISSION_CODE = 101

    // Declare the launcher at the top of your Activity/Fragment:
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            // FCM SDK (and your app) can post notifications.
        } else {
            Toast.makeText(this, "Notifications will not be shown.", Toast.LENGTH_SHORT).show()
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        // --- Toolbar Setup ---
        toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false) // Hide default title
        supportActionBar?.setDisplayShowCustomEnabled(true)
        supportActionBar?.customView = layoutInflater.inflate(R.layout.centered_toolbar_title, null)

        // --- Setup Drawer and Navigation View ---
        drawerLayout = findViewById(R.id.drawer_layout)
        navigationView = findViewById(R.id.nav_view)
        navigationView.setNavigationItemSelectedListener(this)

        toggle = ActionBarDrawerToggle(
            this, drawerLayout, toolbar,
            R.string.open_drawer,
            R.string.close_drawer
        )
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        // --- Update Nav Header with User Info ---
        updateNavHeader()

        // --- Bottom Navigation Setup ---
        setupBottomNavigation(savedInstanceState)

        // --- Handle Back Press ---
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START)
                } else {
                    // If not handled, the default back action will be taken
                    if (isEnabled) {
                        isEnabled = false
                        onBackPressedDispatcher.onBackPressed()
                    }
                }
            }
        })

        askNotificationPermission()
        subscribeToNewProductsTopic()
    }

    private fun askNotificationPermission() {
        // This is only necessary for API level 33+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
            ) {
                // FCM SDK (and your app) can post notifications.
            } else {
                // Directly ask for the permission
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun subscribeToNewProductsTopic() {
        FirebaseMessaging.getInstance().subscribeToTopic("newProducts")
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.toolbar_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (toggle.onOptionsItemSelected(item)) {
            return true
        }
        when (item.itemId) {
            R.id.action_notification -> {
                Toast.makeText(this, "Notification Clicked", Toast.LENGTH_SHORT).show()
                return true
            }
        }
        return super.onOptionsItemSelected(item)
    }

    // This public method will be called from HomeFragment to open the drawer
    fun openNavDrawer() {
        drawerLayout.openDrawer(GravityCompat.START)
    }

    private fun setupBottomNavigation(savedInstanceState: Bundle?) {
        val bottomNav: BottomNavigationView = findViewById(R.id.bottom_navigation)
        bottomNav.setOnItemSelectedListener { item ->
            val selectedFragment: Fragment = when (item.itemId) {
                R.id.nav_home -> HomeFragment()
                R.id.nav_posts -> PostFragment()
                R.id.nav_messages -> MessagesFragment()
                R.id.nav_cart -> CartFragment()
                R.id.nav_profile -> ProfileFragment()
                else -> HomeFragment()
            }
            supportFragmentManager.beginTransaction().replace(R.id.fragment_container, selectedFragment).commit()
            true
        }

        // Load initial fragment only if the app is newly created
        if (savedInstanceState == null) {
            bottomNav.selectedItemId = R.id.nav_home
        }
    }

    // This function handles clicks on items inside the side menu
    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.drawer_my_account -> {
                findViewById<BottomNavigationView>(R.id.bottom_navigation).selectedItemId = R.id.nav_profile
            }
            R.id.drawer_my_orders -> {
                findViewById<BottomNavigationView>(R.id.bottom_navigation).selectedItemId = R.id.nav_cart
            }
            R.id.drawer_settings -> {
                Toast.makeText(this, "Settings Clicked", Toast.LENGTH_SHORT).show()
            }
            R.id.drawer_logout -> {
                auth.signOut()
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
        }
        // Close the drawer after an item is clicked
        drawerLayout.closeDrawer(GravityCompat.START)
        return true
    }

    // --- Phone Call and WhatsApp Methods ---

    fun makePhoneCall(phoneNumber: String?) {
        pendingPhoneNumber = phoneNumber
        if (phoneNumber.isNullOrEmpty()) {
            Toast.makeText(this, "Phone number is not available.", Toast.LENGTH_SHORT).show()
            return
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            // Permission is not granted, request it
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CALL_PHONE), CALL_PHONE_PERMISSION_CODE)
        } else {
            // Permission has already been granted, start the call
            startCall()
        }
    }

    private fun startCall() {
        pendingPhoneNumber?.let { number ->
            val callIntent = Intent(Intent.ACTION_CALL, Uri.parse("tel:$number"))
            try {
                startActivity(callIntent)
            } catch (e: SecurityException) {
                Toast.makeText(this, "Permission denied to make calls.", Toast.LENGTH_SHORT).show()
                e.printStackTrace()
            }
        }
    }

    fun openWhatsApp(phoneNumber: String?) {
        if (phoneNumber.isNullOrEmpty()) {
            Toast.makeText(this, "Phone number is not available.", Toast.LENGTH_SHORT).show()
            return
        }
        val formattedNumber = if (phoneNumber.startsWith("+")) phoneNumber else "+91$phoneNumber"
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://api.whatsapp.com/send?phone=$formattedNumber"))
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "WhatsApp not installed.", Toast.LENGTH_SHORT).show()
        }
    }

    // --- Permission Result Handling ---

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == CALL_PHONE_PERMISSION_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission was granted, proceed with the call
                startCall()
            } else {
                // Permission was denied
                Toast.makeText(this, "Call permission denied. Cannot make call.", Toast.LENGTH_LONG).show()
            }
        }
    }

    // --- Utility and Lifecycle Methods ---

    private fun updateNavHeader() {
        val headerView = navigationView.getHeaderView(0)
        val navUsername = headerView.findViewById<TextView>(R.id.nav_header_name)
        val navUserEmail = headerView.findViewById<TextView>(R.id.nav_header_email)

        val userId = auth.currentUser?.uid
        if (userId != null) {
            firestore.collection("users").document(userId).get()
                .addOnSuccessListener { document ->
                    if (document != null && document.exists()) {
                        navUsername.text = document.getString("name")
                        navUserEmail.text = document.getString("email")
                    } else {
                        navUsername.text = ""
                        navUserEmail.text = auth.currentUser?.email
                    }
                }
                .addOnFailureListener { 
                    navUsername.text = ""
                    navUserEmail.text = ""
                }
        } else {
            navUsername.text = ""
            navUserEmail.text = ""
        }
    }
}
