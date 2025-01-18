package com.example.ecommerceapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Delete
import com.example.ecommerceapp.data.model.CartEntity

@Dao
interface CartDao {
    @Insert
    suspend fun addToCart(cartItem: CartEntity)

    @Query("SELECT * FROM cart_items")
    suspend fun getCartItems(): List<CartEntity>

    @Query("SELECT * FROM cart_items WHERE productId = :productId LIMIT 1")
    suspend fun getItemByProductId(productId: String): CartEntity?

    @Delete
    suspend fun removeFromCart(cartItem: CartEntity)

    @Query("DELETE FROM cart_items")
    suspend fun clearCart(): Int // Return type must match

    @Query("UPDATE cart_items SET quantity = :quantity WHERE productId = :productId")
    suspend fun updateQuantity(productId: String, quantity: Int)
}

