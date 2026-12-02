package dev.example.ports

import dev.example.domain.Order

interface OrderRepository {
    fun save(order: Order)
}
