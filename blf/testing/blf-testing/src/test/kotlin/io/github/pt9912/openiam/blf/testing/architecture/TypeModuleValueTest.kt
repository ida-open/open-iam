package io.github.pt9912.openiam.blf.testing.architecture

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/** Grenze zwischen Daten und Logik nach SPEC-253 Nr. 1 e), an gestellten Modulen. */
class TypeModuleValueTest : TypeModuleFixture() {
    /**
     * @spec SPEC-253 Nr. 1 e) (1) · Literal, Zahl mit Vorzeichen, `null` und Aufzählungskonstante, auch in Klammern
     * @spec SPEC-253 Nr. 1 e) (2) · fester Wert als Argument
     */
    @Test
    fun `Fester Wert als Standardwert und Argument in Kotlin ist ohne Befund`() {
        assertEquals(emptyList<String>(), findings(
            "Values.kt" to """
                package fixture

                import fixture.Outer.Mode.FAST
                import fixture.State.ON
                import fixture.State.OFF as Aus

                data class Values(
                    val negative: Int = -1,
                    val positive: Double = +1.5,
                    val bracketed: Int = (1),
                    val signed: Int = ((-1)),
                    val text: String = ("fest"),
                    val absent: String? = (null),
                    val single: State = ON,
                    val renamed: State = (Aus),
                    val nested: Outer.Mode = Outer.Mode.FAST,
                    val nestedSingle: Outer.Mode = FAST,
                    val qualified: State = fixture.State.ON,
                )
                class Outer { enum class Mode { FAST } }
                open class Base(val weight: Int, val state: State)
                class Derived : Base(-1, ON)
                enum class Level(val weight: Int, val state: State?) { LOW(-1, ON), HIGH((2), null) }
            """,
            "Star.kt" to "package other.part\nimport fixture.State.*\nclass Star(val state: fixture.State = ON)",
            "State.kt" to "package fixture\nenum class State { ON, OFF }",
        ))
    }

    /** @spec SPEC-253 Nr. 1 e) (5) · jeder andere Standardwert, auch der Name eines Parameters oder einer Property */
    @Test
    fun `Jeder andere Standardwert in Kotlin ist ein Befund`() {
        val state = "State.kt" to "package fixture\nenum class State { ON }"
        assertEquals(at("Defaults.kt", *(5..16).toList().toIntArray()), findings(state, "Defaults.kt" to """
            package fixture
            import foreign.Color.RED
            data class Defaults(
                val a: Int,
                val operator: Int = 1 + 1,
                val call: Int = f(),
                val template: String = "a${'$'}a",
                val negatedCall: Int = -f(),
                val negatedName: Int = -a,
                val twice: Int = -(-1),
                val not: Boolean = !true,
                val parameter: Int = a,
                val property: Int = x.Y.wert,
                val bracketed: Int = (a),
                val foreignConstant: Any = RED,
                val foreignType: Any = foreign.State.ON,
            )
        """))
        assertEquals(at("Hidden.kt", 3, 6), findings(state, "Hidden.kt" to """
            package fixture
            import fixture.State.ON
            class Hidden(ON: State, val state: State = ON)
            interface Other {
                val ON: State
                fun read(state: State = ON)
            }
        """))
    }

    /**
     * @spec SPEC-253 Nr. 1 e) (2) · Aufruf der Oberklasse oder eines anderen Konstruktors mit Parameter oder festem Wert
     * @spec SPEC-253 Nr. 1 e) (3) · leerer und zuweisender Rumpf
     */
    @Test
    fun `Weitergebende Konstruktoren in Kotlin sind ohne Befund`() {
        assertEquals(emptyList<String>(), findings("Passing.kt" to """
            package fixture
            open class Base(val a: String?, val b: Int?) {
                constructor() : this(null, 1)
                constructor(a: String) : this(a, null) { }
            }
            class Named(a: String) : Base(b = 1, a = a)
            class Bracketed(a: String) : Base((a), (null))
            class Empty : Base()
            class Generic<T>(value: T) : Holder<T>(value)
            open class Holder<T>(val value: T)
            class Root : Any()
            class JavaRoot : java.lang.Object()
            class Nested { open class Inner(val a: Int); class Leaf(a: Int) : Inner(a) }
            object Single : Base("fest")
            class Assigned : Base {
                val x: Int
                val y: Int
                constructor(a: String, x: Int, y: Int) : super(a) { this.x = x; this.y = y }
                constructor(x: Int, y: Int) : super() { this.x = x; this.y = y }
            }
        """))
    }

    /** @spec SPEC-253 Nr. 1 e) (5) · jedes andere Argument */
    @Test
    fun `Jedes andere Konstruktorargument in Kotlin ist ein Befund`() {
        assertEquals(at("Arguments.kt", 2, 3, 4, 5, 6, 7, 9, 10, 11, 15), findings("Arguments.kt" to """
            open class Base(vararg val a: Int)
            class Operator(a: Int) : Base(a + 1)
            class Call(a: Int) : Base(f(a))
            class Negated(a: Int) : Base(-a)
            class Unknown(a: Int) : Base(b)
            class Spread(a: IntArray) : Base(*a)
            class Property(a: Values) : Base(a.first)
            class Secondary : Base {
                constructor(a: Int) : super(f(a))
                constructor(a: Long) : this(a + 1)
                constructor(a: String) : super(b)
            }
            class Outer(val outer: Int) {
                enum class Level(val weight: Int) {
                    LOW(outer),
                }
            }
        """))
    }

    /** @spec SPEC-253 Nr. 1 e) (3) · Rumpf allein mit Zuweisungen eines Parameters an das Feld gleichen Namens */
    @Test
    fun `Jeder andere Rumpf eines Kotlin-Konstruktors ist ein Befund`() {
        assertEquals(at("Bodies.kt", 4, 5, 6, 7, 8, 9), findings("Bodies.kt" to """
            class Bodies {
                var x: Int
                var a: Int
                constructor(b: Int) { this.a = b }
                constructor(x: Long) { this.x = x + 1 }
                constructor(x: Int, a: Int) { this.x = x; f(a) }
                constructor(x: Short) { this.x += x }
                constructor(x: Byte) { other.x = x }
                constructor(b: String) { this.x = x }
            }
        """))
    }

    /** @spec SPEC-253 Nr. 1 e) (2) · Oberklasse im selben Typmodul, `Object` oder `Any` */
    @Test
    fun `Eine Oberklasse außerhalb des Typmoduls ist ein Befund`() {
        assertEquals(at("Supers.kt", 6, 7, 8, 9, 10, 11, 12), findings("Supers.kt" to """
            package fixture
            import java.util.Timer
            import java.util.Timer as Any
            import foreign.Base
            import java.util.*
            class Qualified : java.util.Timer("x")
            class Single : Timer("x")
            class Renamed : Any("x")
            class Hidden : Base(1)
            class Star : Random(1)
            object Instance : Timer("x")
            class Body : Timer { constructor(a: String) : super(a) }
            class Interface : java.io.Serializable
        """, "Base.kt" to "package fixture\nopen class Base(val a: Int)"))
        assertEquals(at("Supers.java", 3, 4, 5), findings("Supers.java" to """
            package fixture;
            import java.util.Timer;
            class Implicit extends Timer { }
            class Passing extends java.util.Timer { Passing(String a) { super(a); } }
            class Generic extends java.util.ArrayList<String> { }
            class Root extends Object { }
            class Inner { static class Base<T> { } static class Leaf extends Base<String> { } }
            class Outer extends Inner.Base<String> implements java.io.Serializable { }
        """))
    }

    /**
     * @spec SPEC-253 Nr. 1 e) (1) · fester Wert in Java, auch einzeln importierte Aufzählungskonstante
     * @spec SPEC-253 Nr. 1 e) (2) und (3) · weitergebende, leere und zuweisende Konstruktoren in Klasse, Record und Aufzählung
     */
    @Test
    fun `Weitergebende Konstruktoren in Java-Klasse, Record und Aufzählung sind ohne Befund`() {
        assertEquals(emptyList<String>(), findings(
            "Base.java" to """
                package fixture;
                import static fixture.State.ON;
                class Base {
                    final String a;
                    final Object b;
                    Base() { this(null, -1); }
                    Base(String a) { this(a, null); }
                    Base(String a, Object b) { super(); this.a = a; this.b = b; }
                    Base(int a) { this((null), (ON)); }
                    Base(long a) { this("fest", fixture.State.OFF); }
                    Base(double a) { this(null, -1.5); }
                }
                class Empty extends Base { Empty() { } }
                class Leaf extends Base {
                    final int x;
                    Leaf(String a, int x) { super(a); this.x = x; }
                    Leaf(int x) { super(null, +1); this.x = x; }
                    Leaf(long x, String a) { super((a), 1); }
                }
            """,
            "Range.java" to """
                package fixture;
                record Range(int min, Integer max) {
                    Range(int min, Integer max) { this.min = min; this.max = max; }
                    Range(int min) { this(min, null); }
                }
                record Compact(int min) { Compact { } }
            """,
            "State.java" to """
                package fixture;
                enum State {
                    ON(-1), OFF((2), State.ON), LAST();
                    State() { this(0); }
                    State(int weight) { }
                    State(int weight, State next) { }
                }
            """,
        ))
    }

    /** @spec SPEC-253 Nr. 1 e) (5) · jedes andere Argument und jeder andere Rumpf in Java */
    @Test
    fun `Jedes andere Argument und jeder andere Rumpf eines Java-Konstruktors ist ein Befund`() {
        assertEquals(at("Rejected.java", 6, 7, 8, 9, 10, 11, 12, 13, 14, 18, 19, 20, 23, 24), findings("Rejected.java" to """
            import static foreign.Color.RED;
            class Base { }
            class Rejected extends Base {
                int x;
                int a;
                Rejected(int a) { super(f(a)); }
                Rejected(long a) { super(a + 1); }
                Rejected(short a) { super(b); }
                Rejected(byte a) { this(-a); }
                Rejected(char a) { this(- -1); }
                Rejected(String a) { this(RED); }
                Rejected(int b, int c) { this.a = b; }
                Rejected(int x, long c) { this.x = x + 1; }
                Rejected(int x, char c) { super(); f(x); this.x = x; }
            }
            record Range(int min, int max) {
                Range(int min, int max) { this.min = min; this.max = max; }
                Range(int a) { this(a, a + 1); }
                Range(long min) { this.min = max; }
                Range(short a) { this(f(a), 1); }
            }
            enum Level {
                LOW(-f()),
                HIGH(weight);
                int weight;
            }
        """))
        assertEquals(at("Hidden.java", 5), findings("Hidden.java" to """
            package fixture;
            import static fixture.State.ON;
            class Hidden {
                static State ON;
                Hidden() { this(ON); }
                Hidden(State a) { }
            }
        """, "State.java" to "package fixture; enum State { ON }"))
    }

    /** @spec SPEC-253 Nr. 1 e) (5) · `external` und `native`, Felder mit festem Wert */
    @Test
    fun `Code außerhalb der Quelle und Felder mit festem Wert sind Befunde`() {
        assertEquals(at("Fields.kt", 2, 4, 5, 6), findings("Fields.kt" to """
            abstract class Fields {
                val fixed: Int = 1
                val remote: Int
                    external get
                external fun call(): Int
                companion object { const val LIMIT = 1 }
            }
        """))
        assertEquals(at("Fields.java", 2, 3, 4), findings("Fields.java" to """
            class Fields {
                static final int LIMIT = 1;
                final State state = State.ON;
                native int call();
            }
            enum State { ON }
        """))
    }

    /** @spec SPEC-253 Nr. 1 e) (4) · `listOf` und `::class.java` allein aus der Standardbibliothek */
    @Test
    fun `Fremder Code unter dem Namen listOf oder java in der Liste des Providers ist ein Befund`() {
        fun provider(name: String, imported: String) = "$name.kt" to """
            import io.github.pt9912.openiam.blf.api.TypeModuleProvider
            import $imported
            class $name : TypeModuleProvider {
                override val types = listOf(A::class.java)
            }
        """
        assertEquals(listOf("Renamed.kt:4", "SameName.kt:4", "Extension.kt:4"), findings(
            provider("Renamed", "foreign.compute as listOf"),
            provider("SameName", "foreign.listOf"),
            provider("Extension", "foreign.java"),
            provider("StandardList", "kotlin.collections.listOf"),
            provider("StandardClass", "kotlin.jvm.java"),
            provider("Other", "foreign.Other"),
        ))
    }

    /** @spec SPEC-253 Nr. 1 e) (2) · Oberklasse im selben Typmodul, nicht über einen inneren Typ der Klasse selbst */
    @Test
    fun `Ein innerer Typ verdeckt die fremde Oberklasse seiner Klasse nicht`() {
        assertEquals(at("Inner.kt", 2, 3), findings("Inner.kt" to """
            import foreign.Timer
            class Direct : Timer("x") { class Timer }
            class Body : Timer { constructor() : super("x"); class Timer }
            class Outer { open class Timer; class Leaf : Timer() }
        """))
        assertEquals(at("Inner.java", 2), findings("Inner.java" to """
            import foreign.Timer;
            class Direct extends Timer { static class Timer { } }
            class Outer { static class Timer { } static class Leaf extends Timer { } }
        """))
    }

    /** @spec SPEC-253 Nr. 1 e) (4) · Liste allein in der Property `types` */
    @Test
    fun `Eine Liste des Providers unter anderem Namen als types ist ein Befund`() {
        assertEquals(at("Named.kt", 3, 7), findings("Named.kt" to """
            import io.github.pt9912.openiam.blf.api.TypeModuleProvider
            class Named : TypeModuleProvider {
                override val descriptions = listOf(A::class.java)
                override val types = listOf(A::class.java)
            }
            class Shadow : TypeModuleProvider {
                val types = listOf(A::class.java)
            }
        """))
    }
}
