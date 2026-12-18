package io.github.pt9912.openiam.blf.engine.beispiel

class B40Coroutine { suspend fun laden() = Unit }

// Ohne Befund: Thread.ofVirtual in einem Kommentar.
class B40OhneBefund {
    fun suspendOwn(): String = "tenant.suspend-own"
}
