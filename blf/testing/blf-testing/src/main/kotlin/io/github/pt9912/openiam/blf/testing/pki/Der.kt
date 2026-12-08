package io.github.pt9912.openiam.iam.connector.keycloak

import java.io.ByteArrayOutputStream
import java.math.BigInteger
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

/** Schreiber und Leser der DER-Teilmenge, die Zertifikate, Sperrlisten und OCSP-Nachrichten der Test-PKI brauchen. */
internal object Der {
    const val SEQUENCE = 0x30
    const val INTEGER = 0x02
    const val BIT_STRING = 0x03
    const val OCTET_STRING = 0x04
    const val OID = 0x06
    const val ENUMERATED = 0x0A
    const val BOOLEAN = 0x01

    fun tlv(tag: Int, body: ByteArray): ByteArray {
        val out = ByteArrayOutputStream()
        out.write(tag)
        when {
            body.size < 0x80 -> out.write(body.size)
            body.size < 0x100 -> out.write(byteArrayOf(0x81.toByte(), body.size.toByte()))
            else -> out.write(byteArrayOf(0x82.toByte(), (body.size shr 8).toByte(), body.size.toByte()))
        }
        out.write(body)
        return out.toByteArray()
    }

    fun seq(vararg parts: ByteArray): ByteArray = tlv(SEQUENCE, concat(*parts))

    fun concat(vararg parts: ByteArray): ByteArray = ByteArrayOutputStream().also { out -> parts.forEach(out::write) }.toByteArray()

    fun int(value: BigInteger): ByteArray = tlv(INTEGER, value.toByteArray())

    fun int(value: Int): ByteArray = int(BigInteger.valueOf(value.toLong()))

    fun bool(value: Boolean): ByteArray = tlv(BOOLEAN, byteArrayOf(if (value) 0xFF.toByte() else 0))

    fun octets(value: ByteArray): ByteArray = tlv(OCTET_STRING, value)

    fun bits(value: ByteArray): ByteArray = tlv(BIT_STRING, byteArrayOf(0) + value)

    fun ia5(tag: Int, value: String): ByteArray = tlv(tag, value.toByteArray(Charsets.US_ASCII))

    fun explicit(number: Int, body: ByteArray): ByteArray = tlv(0xA0 or number, body)

    fun oid(dotted: String): ByteArray {
        val arcs = dotted.split('.').map(String::toLong)
        val out = ByteArrayOutputStream()
        out.write((arcs[0] * 40 + arcs[1]).toInt())
        for (arc in arcs.drop(2)) {
            val groups = generateSequence(arc) { it shr 7 }.takeWhile { it > 0 }.ifEmpty { sequenceOf(0L) }.map { (it and 0x7F).toInt() }.toList().reversed()
            groups.forEachIndexed { index, group -> out.write(if (index < groups.lastIndex) group or 0x80 else group) }
        }
        return tlv(OID, out.toByteArray())
    }

    /** UTCTime, wie RFC 5280 es für Zeitpunkte vor 2050 verlangt. */
    fun utc(at: Instant): ByteArray = tlv(0x17, UTC.format(at.atOffset(ZoneOffset.UTC)).toByteArray(Charsets.US_ASCII))

    fun generalized(at: Instant): ByteArray = tlv(0x18, GENERALIZED.format(at.atOffset(ZoneOffset.UTC)).toByteArray(Charsets.US_ASCII))

    /** Ein Element: Tag, Wert und die ganzen Bytes. */
    class Node(val tag: Int, val value: ByteArray, val raw: ByteArray) {
        fun children(): List<Node> = parse(value)
    }

    fun parse(bytes: ByteArray): List<Node> {
        val nodes = mutableListOf<Node>()
        var at = 0
        while (at < bytes.size) {
            val tag = bytes[at].toInt() and 0xFF
            var length = bytes[at + 1].toInt() and 0xFF
            var header = 2
            if (length >= 0x80) {
                val count = length and 0x7F
                length = (0 until count).fold(0) { acc, i -> (acc shl 8) or (bytes[at + 2 + i].toInt() and 0xFF) }
                header += count
            }
            nodes += Node(tag, bytes.copyOfRange(at + header, at + header + length), bytes.copyOfRange(at, at + header + length))
            at += header + length
        }
        return nodes
    }

    private val UTC = DateTimeFormatter.ofPattern("yyMMddHHmmss'Z'")
    private val GENERALIZED = DateTimeFormatter.ofPattern("yyyyMMddHHmmss'Z'")
}
