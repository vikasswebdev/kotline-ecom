package com.example.ecommerceapp.ui.product

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.ecommerceapp.R
import com.example.ecommerceapp.data.repository.AppDatabase
import com.example.ecommerceapp.data.model.CartEntity
import com.example.ecommerceapp.data.model.Product
import kotlinx.coroutines.launch

class ProductDetailFragment : Fragment() {

    private lateinit var db: AppDatabase

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_product_details, container, false)

        // Retrieve arguments using Safe Args
        val args = ProductDetailFragmentArgs.fromBundle(requireArguments())

        // Find views
        val productImage = view.findViewById<ImageView>(R.id.imageProduct)
        val productName = view.findViewById<TextView>(R.id.textProductName)
        val productPrice = view.findViewById<TextView>(R.id.textProductPrice)
        val productDescription = view.findViewById<TextView>(R.id.textProductDescription)
        val addToCartButton = view.findViewById<Button>(R.id.buttonAddToCart)

        // Populate product details
        productName.text = args.productName
        productPrice.text = "Price: ${args.productPrice}"
        productDescription.text = args.productDescription

        // Load product image using Glide
        Glide.with(this)
            .load(args.productImageUrl)
            .into(productImage)

        // Initialize database
        db = AppDatabase.getDatabase(requireContext())



        // Add to Cart Action
        addToCartButton.setOnClickListener {

//            lifecycleScope.launch {
//                db.cartDao().addToCart(cartItem)
//                Toast.makeText(requireContext(), "${args.productName} added to cart!", Toast.LENGTH_SHORT).show()
//            }
            lifecycleScope.launch {

                val cartItem = CartEntity(
                    productId = args.productId,
                    productName = args.productName,
                    productPrice = args.productPrice,
                    productDescription = args.productDescription,
                    productImageUrl = args.productImageUrl,
                    quantity = 1
                )
                try {
                    val existingItem = db.cartDao().getItemByProductId(cartItem.productId)
        if (existingItem != null) {
            val newQuantity = existingItem.quantity + cartItem.quantity
            db.cartDao().updateQuantity(cartItem.productId, newQuantity)
        } else {
            db.cartDao().addToCart(cartItem)
        }
                    Toast.makeText(requireContext(), "Product added to cart", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(requireContext(), "Failed to add product to cart", Toast.LENGTH_SHORT).show()
                }
            }

        }

        return view
    }

    fun addToCart(cartItem: CartEntity) {
//        val existingItem = db.cartDao().getItemByProductId(cartItem.productId)
//        if (existingItem != null) {
//            val newQuantity = existingItem.quantity + cartItem.quantity
//            db.cartDao().updateQuantity(cartItem.productId, newQuantity)
//        } else {
//            db.cartDao().addToCart(cartItem)
//        }
    }



}




