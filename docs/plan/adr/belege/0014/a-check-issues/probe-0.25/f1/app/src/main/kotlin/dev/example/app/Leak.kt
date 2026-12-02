package dev.example.app

import dev.example.adapters.persistence.JdbcOrderRepository

class Leak(val r: JdbcOrderRepository)
