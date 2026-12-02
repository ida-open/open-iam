package beispiel

class S04(@Suppress("k") val k: Int) {
    @SuppressWarnings("a")
    fun a() = Unit

    @java.lang.SuppressWarnings("b")
    fun b() = Unit

    fun c(@Suppress("p") p: Int): Int {
        @Suppress("v")
        val v = p
        fun lokal() {
            @Suppress("l")
            val l = v
        }
        lokal()
        return v
    }
}
