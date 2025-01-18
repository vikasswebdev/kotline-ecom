package com.example.ecommerceapp.viewmodel

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.ecommerceapp.R
import com.example.ecommerceapp.data.model.Product

class CartAdapter(
    private val products: List<Product>,
    private val onQuantityChange: (Product, Int) -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {
    var grandTotal = 0.0 // Grand total for all items
    class CartViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val productImage: ImageView = view.findViewById(R.id.imageProduct)
        val productName: TextView = view.findViewById(R.id.textProductName)
        val productPrice: TextView = view.findViewById(R.id.textProductPrice)
        val quantityText: TextView = view.findViewById(R.id.textQuantity)
        val textTotalPrice: TextView = view.findViewById(R.id.textTotalPrice)
        val increaseButton: ImageButton = view.findViewById(R.id.buttonIncreaseQuantity)
        val decreaseButton: ImageButton = view.findViewById(R.id.buttonDecreaseQuantity)
        val removeFromCartButton: Button = view.findViewById(R.id.removeFromCart)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_cart, parent, false)
        return CartViewHolder(view)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        val product = products[position]

        // Calculate total price for this product
        val totalPrice = product.price.toDouble() * product.quantity

        holder.productName.text = product.name
        holder.productPrice.text = "₹${product.price}"
        holder.quantityText.text = product.quantity.toString()
        holder.textTotalPrice.text = "Total: ₹${totalPrice}"

        Glide.with(holder.productImage.context)
            .load(product.imageUrl)
            .into(holder.productImage)

        holder.increaseButton.setOnClickListener {
            product.quantity += 1
            onQuantityChange(product, product.quantity)
        }

        holder.decreaseButton.setOnClickListener {
            if (product.quantity > 1) {
                product.quantity -= 1
                onQuantityChange(product, product.quantity)
            }
        }

//        removeFromCartButton
        holder.removeFromCartButton.setOnClickListener{
            println("remove")
        }

    }

    override fun getItemCount(): Int = products.size
}
