package dev.example.adapters.persistence

import dev.example.domain.Order
import dev.example.ports.OrderRepository

class JdbcOrderRepository : OrderRepository {
    override fun save(order: Order) = Unit
}
