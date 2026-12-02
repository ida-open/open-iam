package beispiel

typealias Ruhe = `Suppress`
typealias `Leise` = kotlin.`Suppress`

class S07 {
    @Ruhe("a")
    fun a() = Unit

    @Leise("b")
    fun b() = Unit

    @`Suppress`("c")
    fun c() = Unit
}
