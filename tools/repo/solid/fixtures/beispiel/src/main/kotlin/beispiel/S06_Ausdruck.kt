package beispiel

typealias Still = Suppress
typealias Stiller = Still

class S06 {
    var w: Int = 0
        @Suppress("a") get
        set(@Suppress("b") v) {
            field = v
        }

    @Stiller("c")
    fun c() = Unit

    val o = @Suppress("LongMethod") object {
        fun lang(): Int {
            var x = 0
            x += 1
            return x
        }
    }

    fun d(a: Any): Int = @Suppress("UNCHECKED_CAST") (a as Int)
}
