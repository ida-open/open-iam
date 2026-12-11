package io.github.pt9912.openiam.blf.catalog

import java.math.BigInteger
import java.security.spec.EdECPoint

/** Prüft bei der Übernahme die Darstellung und Primordnungsgruppe des öffentlichen Punkts (RFC 8032 §5.1). */
internal object Ed25519PublicPoint {
    fun isValid(encoded: EdECPoint): Boolean {
        val y = encoded.y
        if (y.signum() < 0 || y >= FIELD) return false
        val x = recoverX(y, encoded.isXOdd) ?: return false
        val point = Point(x, y)
        return point != IDENTITY && multiplyByGroupOrder(point) == IDENTITY
    }

    /**
     * Dekodierschritt nach RFC 8032 §5.1.3 zu [y] und dem Vorzeichenbit [odd]: das `x` auf der Kurve, oder `null`, wenn
     * es zu `y` keine Wurzel gibt oder `x = 0` mit gesetztem Vorzeichenbit steht.
     */
    internal fun recoverX(y: BigInteger, odd: Boolean): BigInteger? {
        val ySquared = square(y)
        val xSquared = ((ySquared - BigInteger.ONE) * (D * ySquared + BigInteger.ONE).mod(FIELD).modInverse(FIELD))
            .mod(FIELD)
        var x = xSquared.modPow(ROOT_EXPONENT, FIELD)
        if (square(x) != xSquared) x = (x * ROOT_OF_MINUS_ONE).mod(FIELD)
        if (square(x) != xSquared || (x.signum() == 0 && odd)) return null
        return if (x.testBit(0) == odd) x else FIELD - x
    }

    private fun multiplyByGroupOrder(point: Point): Point {
        var multiple = IDENTITY
        for (bit in GROUP_ORDER.bitLength() - 1 downTo 0) {
            multiple = add(multiple, multiple)
            if (GROUP_ORDER.testBit(bit)) multiple = add(multiple, point)
        }
        return multiple
    }

    private fun add(left: Point, right: Point): Point {
        val xx = left.x * right.x
        val yy = left.y * right.y
        val product = (D * xx * yy).mod(FIELD)
        val x = (left.x * right.y + left.y * right.x) * (BigInteger.ONE + product).mod(FIELD).modInverse(FIELD)
        val y = (yy + xx) * (BigInteger.ONE - product).mod(FIELD).modInverse(FIELD)
        return Point(x.mod(FIELD), y.mod(FIELD))
    }

    private fun square(value: BigInteger): BigInteger = (value * value).mod(FIELD)

    private data class Point(val x: BigInteger, val y: BigInteger)

    private val FIELD = BigInteger("7fffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffed", 16)
    private val GROUP_ORDER = BigInteger("1000000000000000000000000000000014def9dea2f79cd65812631a5cf5d3ed", 16)
    private val D = BigInteger("37095705934669439343138083508754565189542113879843219016388785533085940283555")
    private val ROOT_EXPONENT = (FIELD + BigInteger.valueOf(3)).shiftRight(3)
    private val ROOT_OF_MINUS_ONE = BigInteger.TWO.modPow((FIELD - BigInteger.ONE).shiftRight(2), FIELD)
    private val IDENTITY = Point(BigInteger.ZERO, BigInteger.ONE)
}
