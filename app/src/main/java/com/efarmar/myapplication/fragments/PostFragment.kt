package com.efarmar.myapplication.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.efarmar.myapplication.CreatePostActivity
import com.efarmar.myapplication.R

class PostFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Launch the CreatePostActivity immediately
        val intent = Intent(requireContext(), CreatePostActivity::class.java)
        startActivity(intent)

        // Return null because this fragment doesn't have a UI of its own.
        // It only serves as a trigger to open the activity.
        return null
    }
}
