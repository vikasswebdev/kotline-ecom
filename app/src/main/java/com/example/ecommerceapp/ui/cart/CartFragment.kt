package com.example.ecommerceapp.ui.cart

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.ecommerceapp.R
import com.example.ecommerceapp.data.repository.AppDatabase
import com.example.ecommerceapp.data.model.CartEntity
import com.example.ecommerceapp.data.model.Product
import com.example.ecommerceapp.viewmodel.CartAdapter
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class CartFragment : Fragment() {

    private lateinit var db: AppDatabase
    private lateinit var cartAdapter: CartAdapter
    private val cartItems = mutableListOf<Product>()
    private lateinit var checkoutButton: Button

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_cart, container, false)

        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerViewCart)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        db = AppDatabase.getDatabase(requireContext())

        // Initialize checkout button
        checkoutButton = view.findViewById(R.id.buttonAddToCart)

        // Set up checkout button click listener
        checkoutButton.setOnClickListener {
            handleCheckout()
        }

        cartAdapter = CartAdapter(cartItems) { product, newQuantity ->
            updateProductQuantity(product, newQuantity)
        }
        recyclerView.adapter = cartAdapter

        fetchCartItems()

        return view
    }

    private fun fetchCartItems() {
        lifecycleScope.launch {
            val cartEntities = db.cartDao().getCartItems()
            cartItems.clear()
            cartItems.addAll(cartEntities.map { it.toProduct() })
            cartAdapter.notifyDataSetChanged()
            calculateCartSummary(cartItems)
        }
    }

    private fun updateProductQuantity(product: Product, newQuantity: Int) {
        lifecycleScope.launch {
            db.cartDao().updateQuantity(product.id, newQuantity)
            fetchCartItems()
        }
    }

    private fun CartEntity.toProduct() = Product(
        id = productId,
        name = productName,
        price = productPrice,
        description = "",
        imageUrl = productImageUrl,
        quantity = quantity
    )

    private fun handleCheckout() {
        lifecycleScope.launch {
            try {
                // Check if user is logged in
                val currentUser = FirebaseAuth.getInstance().currentUser

                if (currentUser == null) {
                    Toast.makeText(requireContext(), "You need to log in to place an order.", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                val userId = currentUser.uid // Use the UID of the authenticated user

                // Collect cart items
                val cartItems = db.cartDao().getCartItems()
                if (cartItems.isEmpty()) {
                    Toast.makeText(requireContext(), "Cart is empty. Add items to checkout.", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                // Create order data
                val orderData = mapOf(
                    "userId" to userId, // Replace with actual user ID
                    "items" to cartItems.map {
                        mapOf(
                            "productId" to it.productId,
                            "productName" to it.productName,
                            "quantity" to it.quantity,
                            "price" to it.productPrice
                        )
                    },
                    "totalAmount" to cartItems.sumOf { it.productPrice.toDouble() * it.quantity },
                    "timestamp" to System.currentTimeMillis()
                )

                // Send order data to Firestore
                val firestore = FirebaseFirestore.getInstance()
                firestore.collection("orders")
                    .add(orderData)
                    .addOnSuccessListener {
                        Toast.makeText(requireContext(), "Order placed successfully!", Toast.LENGTH_SHORT).show()

                        // Clear cart after successful order placement
                        lifecycleScope.launch {
                            db.cartDao().clearCart()
                            fetchCartItems() // Refresh the cart view
                        }

                        // Navigate to order confirmation screen
//                        findNavController().navigate(R.id.action_cartFragment_to_orderSummaryFragment)
                    }
                    .addOnFailureListener { e ->
                        e.printStackTrace()
                        Toast.makeText(requireContext(), "Failed to place order. Try again.", Toast.LENGTH_SHORT).show()
                    }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(requireContext(), "An error occurred.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun calculateCartSummary(cartItems: List<Product>) {
        // Calculate Subtotal
        val subtotal = cartItems.sumOf { it.price.toDouble() * it.quantity }

        // Calculate Tax (e.g., 10% of Subtotal)
        val tax = subtotal * 0.10

        // Calculate Total
        val total = subtotal + tax

        // Update UI
        view?.findViewById<TextView>(R.id.textSubtotal)?.text = "₹${String.format("%.2f", subtotal)}"
        view?.findViewById<TextView>(R.id.textTax)?.text = "₹${String.format("%.2f", tax)}"
        view?.findViewById<TextView>(R.id.textTotal)?.text = "₹${String.format("%.2f", total)}"
    }


}
