package com.example.ecommerceapp.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.ecommerceapp.R
import com.example.ecommerceapp.data.model.Product
import com.example.ecommerceapp.viewmodel.ProductAdapter
import com.google.firebase.firestore.FirebaseFirestore

class HomeFragment : Fragment() {

    private val firestore = FirebaseFirestore.getInstance()
    private val products = mutableListOf<Product>() // Dynamic list of products
    private lateinit var recyclerView: RecyclerView
    private lateinit var productAdapter: ProductAdapter
    private lateinit var progressBar: ProgressBar

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        // Initialize UI components
        recyclerView = view.findViewById(R.id.recyclerViewProducts)
        progressBar = view.findViewById(R.id.progressBar)

        // Set up RecyclerView
        recyclerView.layoutManager = GridLayoutManager(requireContext(), 2) // 2-column grid
        productAdapter = ProductAdapter(products) { product ->
//            println("product ${product}")
            // Navigate to Product Details
            val action = HomeFragmentDirections.actionHomeToDetails(
                productId = product.id,
                productName = product.name,
                productPrice = product.price,
                productDescription = product.description,
                productImageUrl = product.imageUrl
            )
            findNavController().navigate(action)
        }
        recyclerView.adapter = productAdapter

        // Fetch Products from Firestore
        fetchProductsFromFirestore()

        return view
    }

    private fun fetchProductsFromFirestore() {
        firestore.collection("products")
            .get()
            .addOnSuccessListener { documents ->
                products.clear()
                progressBar.visibility = View.GONE
                for (document in documents) {
                    val price = try {
                        document.getDouble("price")?.toString() ?: document.getString("price") ?: "0.00"
                    } catch (e: Exception) {
                        "0.00"
                    }

                    val product = Product(
                        id = document.id,
                        name = document.getString("name") ?: "Unknown",
                        price = price,
                        description = document.getString("description") ?: "No description available",
                        imageUrl = document.getString("imageUrl") ?: ""
                    )
                    products.add(product)
                }
                productAdapter.notifyDataSetChanged()
            }
            .addOnFailureListener { exception ->
                progressBar.visibility = View.GONE
                Toast.makeText(requireContext(), "Failed to fetch products", Toast.LENGTH_SHORT).show()
                exception.printStackTrace()
            }
    }

}
