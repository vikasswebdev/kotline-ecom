package com.example.ecommerceapp.ui.order

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.ecommerceapp.R
import com.example.ecommerceapp.data.model.Order
import com.example.ecommerceapp.viewmodel.OrderAdapter
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class OrdersFragment : Fragment() {

    private lateinit var recyclerViewOrders: RecyclerView
    private lateinit var textEmptyOrders: TextView
    private lateinit var firestore: FirebaseFirestore
    private lateinit var orderAdapter: OrderAdapter
    private val ordersList = mutableListOf<Order>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_orders, container, false)

        recyclerViewOrders = view.findViewById(R.id.recyclerViewOrders)
        textEmptyOrders = view.findViewById(R.id.textEmptyOrders)
        firestore = FirebaseFirestore.getInstance()

        recyclerViewOrders.layoutManager = LinearLayoutManager(requireContext())
        orderAdapter = OrderAdapter(ordersList)
        recyclerViewOrders.adapter = orderAdapter

        fetchOrders()

        return view
    }

    private fun fetchOrders() {
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser == null) {
            textEmptyOrders.visibility = View.VISIBLE
            Toast.makeText(requireContext(), "Please log in to view your orders", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            firestore.collection("orders")
                .whereEqualTo("userId", currentUser.uid) // Fetch orders for the current user
                .get()
                .addOnSuccessListener { documents ->
                    ordersList.clear()
                    if (documents.isEmpty) {
                        textEmptyOrders.visibility = View.VISIBLE
                        recyclerViewOrders.visibility = View.GONE
                    } else {
                        textEmptyOrders.visibility = View.GONE
                        recyclerViewOrders.visibility = View.VISIBLE
                        for (document in documents) {
                            val order = document.toObject(Order::class.java)
                            ordersList.add(order)
                        }
                        orderAdapter.notifyDataSetChanged()
                    }
                }
                .addOnFailureListener { e ->
                    Toast.makeText(requireContext(), "Failed to fetch orders", Toast.LENGTH_SHORT).show()
                    e.printStackTrace()
                }
        }
    }
}
