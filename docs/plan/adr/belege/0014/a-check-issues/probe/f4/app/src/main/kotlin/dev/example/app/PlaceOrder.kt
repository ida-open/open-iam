package dev.example.app

import dev.example.domain.Order
import dev.example.ports.OrderRepository

class PlaceOrder(private val repo: OrderRepository) {
    fun run(id: String) = repo.save(Order(id))
}
