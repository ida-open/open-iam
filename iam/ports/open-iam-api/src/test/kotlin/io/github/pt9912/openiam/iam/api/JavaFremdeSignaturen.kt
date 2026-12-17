package io.github.pt9912.openiam.iam.api

/** Ein Wert, den ein Java-Aufrufer weder benennen noch bauen kann; Gegenprobe in `JavaCallersTest`. */
@JvmInline
value class GestellterWert(val text: String)

/** Eine Operation mit dem gestellten Wert als Parameter. */
interface GestellterParameter {
    fun take(value: GestellterWert)
}

/** Zwei Operationen mit dem gestellten Wert als Rückgabe, ohne und mit `null`. */
interface GestellteRueckgabe {
    fun give(): GestellterWert

    fun giveOrNull(): GestellterWert?
}

/** Eine Operation mit dem gestellten Wert als Typargument. */
interface GestelltesTypargument {
    fun take(values: List<GestellterWert>)
}

/** Eine Operation, die `suspend` ist. */
interface GestelltSuspend {
    suspend fun run()
}

/** Eine Operation, die ein Java-Aufrufer erreicht. */
interface GestelltJava {
    fun take(value: String): List<String>
}
