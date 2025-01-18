package com.example.ecommerceapp.viewmodel

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.ecommerceapp.R
import com.example.ecommerceapp.data.model.Order

class OrderAdapter(private val orders: List<Order>) :
    RecyclerView.Adapter<OrderAdapter.OrderViewHolder>() {

    class OrderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val orderId: TextView = view.findViewById(R.id.textOrderId)
        val orderTotal: TextView = view.findViewById(R.id.textOrderTotal)
        val orderTimestamp: TextView = view.findViewById(R.id.textOrderTimestamp)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_order, parent, false)
        return OrderViewHolder(view)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val order = orders[position]
        holder.orderId.text = "Order ID: ${order.userId}" // Replace with unique order ID if available
        holder.orderTotal.text = "Total: ₹${order.totalAmount}"
        holder.orderTimestamp.text = "Date: ${order.timestamp}"
    }

    override fun getItemCount(): Int = orders.size
}
