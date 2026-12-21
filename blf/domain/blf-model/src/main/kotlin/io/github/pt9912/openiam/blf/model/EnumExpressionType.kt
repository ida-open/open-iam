package io.github.pt9912.openiam.blf.model

/** Bindung einer ENUM-Ausdrucksform an ihre Attributdomäne bzw. ihre literalen Konstanten (SPEC-460 Nr. 5). */
data class EnumExpressionType(
    val attribute: Pair<String, String>?,
    val allowed: Set<String> = emptySet(),
    val literals: Set<String> = emptySet(),
) {
    fun common(other: EnumExpressionType): EnumExpressionType? {
        if (attribute != null && other.attribute != null && attribute != other.attribute) return null
        val bound = if (attribute != null) this else other
        val all = literals + other.literals
        if (bound.attribute != null && !bound.allowed.containsAll(all)) return null
        return bound.copy(literals = all)
    }
}
