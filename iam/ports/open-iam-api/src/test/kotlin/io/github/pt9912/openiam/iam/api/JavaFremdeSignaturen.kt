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

/** Eine Operation mit dem gestellten Wert als Typargument eines Parameters. */
interface GestelltesTypargument {
    fun take(values: List<GestellterWert>)
}

/** Eine Operation mit dem gestellten Wert als Typargument der Rückgabe; ihr Name bleibt unverändert. */
interface GestellteListenrueckgabe {
    fun give(): List<GestellterWert>
}

/** Der gestellte Wert als Feld, in Platzhaltern nach oben und unten und in einem generischen Feld. */
interface GestellteTypformen {
    fun array(values: Array<GestellterWert>)

    fun upper(values: MutableList<out GestellterWert>)

    fun lower(values: Comparator<in GestellterWert>)

    fun genericArray(values: Array<List<GestellterWert>>)
}

/** Ein generischer Wert derselben Art; Gegenprobe in `JavaCallersTest`. */
@JvmInline
value class GestellteHuelle<T>(val value: T)

/** Eine Operation mit dem generischen Wert als Rückgabe mit `null`. */
interface GestellteHuellenrueckgabe {
    fun give(): GestellteHuelle<String>?
}

/** Eine Operation, die `suspend` ist. */
interface GestelltSuspend {
    suspend fun run()
}

/** Eine Operation, die ein Java-Aufrufer erreicht. */
interface GestelltJava {
    fun take(value: String): List<String>
}

/** Die Hilfsmethode für den voreingestellten Parameter muss in der Prüfung von `JavaCallersTest` auffallen. */
interface GestellteVoreinstellung {
    fun take(value: String = "probe")
}
