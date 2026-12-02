package dev.example.adapters.persistence

import dev.example.app.Clock

class SystemClock : Clock {
    override fun now() = System.currentTimeMillis()
}
