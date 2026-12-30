package io.github.pt9912.openiam.blf.process

/**
 * Mengen der möglichen Entscheidungen offener Verzweigungen als reduziertes geordnetes binäres
 * Entscheidungsdiagramm. Eine Variable steht für die Wahl an einer Verzweigung in topologischer Reihenfolge.
 * Identische Fortsetzungen teilen einen Knoten. Die bitweise Umkehr einer Kennung bezeichnet das Komplement.
 */
internal class RouteConditions {
    private data class Choice(val variable: Int, val yes: Int, val no: Int)

    private val choices = mutableListOf<Choice>()
    private val ids = mutableMapOf<Choice, Int>()
    private val products = mutableMapOf<Pair<Int, Int>, Int>()
    private var variables = 0

    fun variable(): Int = node(variables++, ALL, NONE)

    /** Nur die Form mit nichtnegativer erster Kante liegt im Verzeichnis. */
    private fun node(variable: Int, yes: Int, no: Int): Int {
        if (yes == no) return yes
        if (yes < 0) return node(variable, yes.inv(), no.inv()).inv()
        val choice = Choice(variable, yes, no)
        return ids.getOrPut(choice) {
            choices += choice
            choices.size
        }
    }

    private fun split(id: Int): Choice {
        if (id > 0) return choices[id - 1]
        val inverse = choices[id.inv() - 1]
        return Choice(inverse.variable, inverse.yes.inv(), inverse.no.inv())
    }

    fun union(left: Int, right: Int) = intersect(left.inv(), right.inv()).inv()

    private fun known(pair: Pair<Int, Int>): Int? {
        val (left, right) = pair
        return when {
            left == NONE || right == NONE || left == right.inv() -> NONE
            left == ALL || left == right -> right
            right == ALL -> left
            else -> products[pair]
        }
    }

    /** Schnitt über die jeweils nächste gemeinsame Entscheidung ohne Rekursion über die Länge des Prozesses. */
    fun intersect(left: Int, right: Int): Int {
        val root = left to right
        known(root)?.let { return it }
        val stack = ArrayDeque<Pair<Int, Int>>()
        stack.addLast(root)
        while (stack.isNotEmpty()) {
            val pair = stack.last()
            val a = split(pair.first)
            val b = split(pair.second)
            val next = minOf(a.variable, b.variable)
            val yes = (if (a.variable == next) a.yes else pair.first) to
                (if (b.variable == next) b.yes else pair.second)
            val no = (if (a.variable == next) a.no else pair.first) to (if (b.variable == next) b.no else pair.second)
            val high = known(yes)
            val low = known(no)
            when {
                high == null -> stack.addLast(yes)
                low == null -> stack.addLast(no)
                else -> products[stack.removeLast()] = node(next, high, low)
            }
        }
        return products.getValue(root)
    }

    /** Bei jeder freien Wahl steht then vor otherwise. Auch eine ausgelassene Variable lässt then zu. */
    fun first(condition: Int): String {
        require(condition != NONE)
        val order = CharArray(variables) { '0' }
        var rest = condition
        while (rest != ALL) {
            val choice = split(rest)
            rest = if (choice.yes != NONE) choice.yes else {
                order[choice.variable] = '1'
                choice.no
            }
        }
        return order.concatToString()
    }

    /** Jede Bedingung erhält ihren Wert für dieselbe Belegung. Kinder stehen stets vor ihrem Elternknoten. */
    fun values(order: String): (Int) -> Boolean {
        val result = BooleanArray(choices.size + 1)
        fun holds(id: Int) = if (id < 0) !result[id.inv()] else result[id]
        choices.forEachIndexed { index, choice ->
            result[index + 1] = holds(if (order[choice.variable] == '0') choice.yes else choice.no)
        }
        return ::holds
    }

    companion object {
        const val NONE = 0
        const val ALL = -1
    }
}
