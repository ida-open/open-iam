package io.github.pt9912.openiam.blf.testing.architecture

import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.createFile
import kotlin.io.path.deleteExisting
import kotlin.io.path.exists
import kotlin.io.path.extension
import kotlin.io.path.isRegularFile
import kotlin.io.path.writeBytes
import kotlin.io.path.writeText
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

/** Der ungestempelte Lauf liest die Hauptquellen der Typmodule; gestellte Module durchlaufen denselben Prüfer. */
class TypeModuleLogicTest {
    @TempDir
    private lateinit var types: Path

    /**
     * @spec LH-FA-01 Negative · Logik im Typmodul: keine Berechnung in den Typmodulen des Bestands
     * @spec SPEC-076 d) · Logik im Typmodul prüft ein Test
     * @spec SPEC-253 Nr. 1 a) und b) · Typdeklarationen, Annotationen und reine Datenklassen je Typmodul
     */
    @Test
    fun `Jedes Typmodul des Bestands ist mit jeder Quelldatei geprüft und ohne Befund`() {
        val directory = Path.of(checkNotNull(System.getProperty("openiam.typeModules.directory")))
        val manifest = readManifest(Path.of(checkNotNull(System.getProperty("openiam.writerFitness.input")))).group("main")
        val modules = Files.list(directory).use { it.toList() }.filter { it.resolve("build.gradle.kts").exists() }.toSet()
        val listed = manifest.files.filter { file -> file.kind != "resources" && modules.any { file.path.startsWith(it) } }
        val stored = modules.flatMap { module -> Files.walk(module.resolve("src/main")).use { it.toList() } }
            .filter { it.isRegularFile() && it.extension in setOf("kt", "java") }.toSet()
        assertTrue(modules.isNotEmpty(), "kein Typmodul ermittelt")

        val scan = checkTypeModules(manifest, directory)

        assertEquals(modules, scan.modules)
        assertTrue(modules.all { module -> scan.checked.any { it.startsWith(module) } })
        assertEquals(listed.map { it.path }.toSet(), scan.checked)
        assertEquals(stored, scan.checked)
        assertEquals(emptyList<Finding>(), scan.findings, scan.findings.joinToString("\n"))
    }

    /**
     * @spec LH-FA-01 Negative · Logik im Typmodul: Berechnung in einer Methode, Meldung mit Pfad, Zeile und Regel
     * @spec SPEC-082 ARCH-NEG-12 · Teil Logik
     * @spec SPEC-253 Nr. 1 b) · Methoden mit Rumpf
     */
    @Test
    fun `Eine Kotlin-Methode mit Block oder Ausdruck als Rumpf ist ein Befund`() {
        val file = "Methods.kt" to """
            data class Unit1(val a: Int) {
                fun block(): Int { return a + a }
                @Deprecated("alt")
                fun expression(): Int = a + a
                companion object {
                    fun block(): Int { return 1 }
                    fun expression() = 1
                }
            }
            enum class State {
                ON, OFF;
                fun block(): Int { return 1 }
                fun expression() = 1
            }
            interface Shape {
                fun declared(): Int
                fun default(): Int = 1
            }
            abstract class Native { external fun call(): Int }
        """
        assertEquals(at("Methods.kt", 2, 4, 6, 7, 12, 13, 17, 19), findings(file))
        val path = types.resolve("fixture/src/main/kotlin/Methods.kt")
        assertEquals("$path:2: ARCH-NEG-12", scan(file).findings.first().toString())
    }

    /** @spec SPEC-253 Nr. 1 a) · ausschließlich Typdeklarationen, ohne Funktion und Eigenschaft der Dateiebene */
    @Test
    fun `Funktion und Eigenschaft der Kotlin-Dateiebene sind Befunde`() {
        assertEquals(at("TopLevel.kt", 1, 2, 3, 4), findings("TopLevel.kt" to """
            fun compute(a: Int) = a + a
            val doubled: Int get() = 2
            val stored = compute(1)
            const val LIMIT = 1
            typealias Name = String
        """))
    }

    /**
     * @spec SPEC-253 Nr. 1 b) · `init`-Blöcke
     * @spec SPEC-253 Nr. 4 c) · weder `init`-Blöcke noch Methoden mit Rumpf
     */
    @Test
    fun `Kotlin-init-Block und sekundärer Konstruktor mit Rumpf sind Befunde`() {
        assertEquals(at("Construction.kt", 2, 5, 6), findings("Construction.kt" to """
            data class Checked(val a: Int) {
                init { require(a > 0) }
            }
            class Secondary(val a: Int) {
                constructor() : this(1) { println() }
                constructor(a: String) : this(a.length)
                constructor(a: Long) : this(1)
            }
        """))
    }

    /** @spec SPEC-253 Nr. 1 b) · Property-Getter mit Rumpf */
    @Test
    fun `Kotlin-Getter und -Setter mit Rumpf sind Befunde`() {
        assertEquals(at("Accessors.kt", 2, 4, 6, 8), findings("Accessors.kt" to """
            abstract class Accessors {
                val inline: Int get() = 2
                val block: Int
                    get() { return 2 }
                abstract var plain: Int
                var both: Int get() = 1
                    @Deprecated("alt")
                    set(value) { println(value) }
                lateinit var name: String
                    private set
            }
        """))
    }

    /** @spec SPEC-253 Nr. 1 a) · reine Datenklassen, ohne Initialisierer und Delegat im Klassenrumpf */
    @Test
    fun `Kotlin-Eigenschaft im Klassenrumpf mit Initialisierer oder Delegat ist ein Befund`() {
        assertEquals(at("Properties.kt", 2, 3, 5), findings("Properties.kt" to """
            data class Properties(val a: Int) {
                val next = a + 1
                val later by lazy { a }
                companion object {
                    const val LIMIT = 1
                }
            }
        """))
    }

    /** @spec SPEC-253 Nr. 1 a) · reine Datenklassen, ohne Berechnung im Kopf und in einer Konstanten */
    @Test
    fun `Aufruf oder Operator in Standardwert und Konstruktorargument ist ein Befund`() {
        assertEquals(at("Head.kt", 3, 4, 5, 6, 8, 9, 10, 11, 14, 15, 17), findings("Head.kt" to """
            open class Base(val a: Int)
            data class Defaults(
                val call: List<String> = listOf(),
                val operator: Int = 1 + 1,
                val template: String = "${'$'}{1}",
                val foreign: Int = Int.MAX_VALUE,
            )
            class CallInBase : Base(maxOf(1, 2))
            class OperatorInBase : Base(1 + 1)
            class DelegatedBase(shape: Shape) : Shape by shape
            interface Shape { fun scaled(factor: Int = 1 + 1): Int }
            enum class Level(val weight: Int) {
                LOW(1),
                CALL(maxOf(1, 2)),
                OPERATOR(1 + 1),
                BODY(1) {
                    override fun toString() = "b"
                },
            }
        """))
    }

    /** @spec SPEC-253 Nr. 1 a) · Typdeklarationen, Annotationen und reine Datenklassen sind zulässig */
    @Test
    fun `Kotlin-Datenklasse, Klasse ohne Felder und Aufzählung sind ohne Befund`() {
        assertEquals(emptyList<String>(), findings(
            "Allowed.kt" to """
                @file:Suppressed(1 + 1)
                package fixture

                import java.math.BigDecimal

                /** Kommentar mit fun compute() = 1 + 1. */
                @ObjectType(id = "a" + "b")
                @Relation(id = "r", min = 0, max = 1 + 1, tags = ["x", "y"])
                data class Allowed(
                    @Size(min = 1, max = 2 * 128) val name: String,
                    val amount: BigDecimal? = null,
                    val count: Int = 1,
                    val flag: Boolean = false,
                    val label: String = "fest",
                    val state: State = State.ACTIVE,
                    val level: Level = fixture.Level.LOW,
                )
                @ObjectType(id = "empty")
                class Empty
                enum class State { ACTIVE, DISABLED }
                open class Base(val state: State)
                class Derived : Base(State.ACTIVE)
            """,
            "Level.java" to "package fixture; public enum Level { LOW, HIGH }",
        ))
    }

    /**
     * @spec SPEC-253 Nr. 1 b) · Ausnahme des Providers
     * @spec SPEC-253 Nr. 4 a) · Liste als Property mit Initialisierer
     */
    @Test
    fun `Der Kotlin-Provider darf Klassen und Namen erzeugter Beschreibungen auflisten`() {
        assertEquals(emptyList<String>(), findings(
            "Classes.kt" to """
                import io.github.pt9912.openiam.blf.api.TypeModuleProvider
                class Classes : TypeModuleProvider {
                    override val types: List<Class<*>> = listOf(A::class.java, B::class.java)
                }
            """,
            "Descriptions.kt" to """
                class Descriptions : io.github.pt9912.openiam.blf.api.TypeModuleProvider {
                    override val types = listOf(ADescription, fixture.BDescription)
                }
            """,
        ))
    }

    /** @spec SPEC-253 Nr. 4 a) · eine Property mit Initialisierer und ohne Methode mit Rumpf */
    @Test
    fun `Jeder weitere Inhalt des Kotlin-Providers ist ein Befund`() {
        assertEquals(at("Provider.kt", 3, 6, 7, 8, 11, 14, 17, 20, 23, 26), findings("Provider.kt" to """
            import io.github.pt9912.openiam.blf.api.TypeModuleProvider
            class CallInList : TypeModuleProvider {
                override val types = listOf(A::class.java, load())
            }
            class MoreMembers : TypeModuleProvider {
                private val first = listOf(A::class.java)
                fun compute() = 1
                override val extra by lazy { 1 }
            }
            class OtherCall : TypeModuleProvider {
                override val types = buildTypes(A::class.java)
            }
            class Spread : TypeModuleProvider {
                override val types = listOf(*A)
            }
            class Getter : TypeModuleProvider {
                override val types get() = listOf(A::class.java)
            }
            class CallBeforeClass : TypeModuleProvider {
                override val types = listOf(load()::class.java)
            }
            class OperatorBeforeClass : TypeModuleProvider {
                override val types = listOf(fixture.A::class.java, (1 + 1)::class.java)
            }
            class CallBeforeName : TypeModuleProvider {
                override val types = listOf(load().description)
            }
        """))
    }

    /** @spec SPEC-253 Nr. 1 b) · die Ausnahme gilt allein dem Provider nach Nr. 4 */
    @Test
    fun `Die Liste einer Klasse, die TypeModuleProvider nicht umsetzt, ist ein Befund`() {
        assertEquals(at("Foreign.kt", 3, 6, 9), findings("Foreign.kt" to """
            import io.github.pt9912.openiam.blf.api.TypeModuleProvider
            class Foreign : Other {
                override val types = listOf(A::class.java)
            }
            class None {
                val types = listOf(A::class.java)
            }
            class Nested : other.TypeModuleProvider {
                override val types = listOf(A::class.java)
            }
        """))
        assertEquals(at("SameName.kt", 2), findings("SameName.kt" to """
            class SameName : TypeModuleProvider {
                override val types = listOf(A::class.java)
            }
        """))
    }

    /** @spec SPEC-253 Nr. 1 b) · Methoden mit Rumpf und Initialisierer in Java */
    @Test
    fun `Ausführbarer Code in Java ist ein Befund`() {
        assertEquals(at("Logic.java", 2, 3, 4, 5, 7, 8, 11, 14, 15, 17), findings("Logic.java" to """
            public class Logic {
                static { System.exit(1); }
                { hashCode(); }
                private final int loaded = Integer.parseInt("1");
                private static final int LIMIT = 1;
                @Deprecated
                public int compute() { return 1 + 1; }
                native int call();
            }
            record Range(int min, int max) {
                Range { if (min > max) throw new IllegalArgumentException(); }
            }
            enum Level {
                CALL(Math.max(1, 2)),
                BODY(1) { int weight() { return 2; } },
                LOW(1);
                private final int weight = 1;
            }
        """))
    }

    /**
     * @spec SPEC-253 Nr. 1 a) und b) · reine Datenklassen in Java und die Ausnahme des Providers
     */
    @Test
    fun `Java-Record, Klasse mit zuweisendem Konstruktor und Provider sind ohne Befund`() {
        assertEquals(emptyList<String>(), findings(
            "Point.java" to "@ObjectType(id = \"p\" + \"q\") public record Point(@Size(max = 1 + 1) int x, State state) {}",
            "State.java" to "public enum State { ON(1, null), OFF(2, State.ON); State(int weight, State next) {} }",
            "Person.java" to """
                public class Person {
                    private final String name;
                    private final int age;
                    public Person(String name, int age) {
                        this.name = name;
                        this.age = age;
                    }
                }
            """,
            "Module.java" to """
                import io.github.pt9912.openiam.blf.api.TypeModuleProvider;
                import java.util.List;
                public class Module implements TypeModuleProvider {
                    @Override
                    public List<Class<?>> getTypes() { return List.of(Point.class, Person.class); }
                }
            """,
        ))
    }

    /** @spec SPEC-253 Nr. 1 b) · Berechnung im Konstruktor; die Ausnahme des Providers gilt allein seiner Liste */
    @Test
    fun `Ein rechnender Java-Konstruktor und weiterer Inhalt des Java-Providers sind Befunde`() {
        assertEquals(at("Computed.java", 4, 5, 6), findings("Computed.java" to """
            public class Computed {
                private final int a;
                private final int b;
                public Computed(int a) { this.a = a; this.b = a + 1; }
                public Computed(int a, int c) { this.a = c; }
                public Computed(int b, long a) { check(b); this.b = b; }
            }
        """))
        assertEquals(at("Module.java", 4, 5, 8, 11, 14), findings("Module.java" to """
            import io.github.pt9912.openiam.blf.api.TypeModuleProvider;
            import java.util.List;
            class Module implements TypeModuleProvider {
                public List<Class<?>> getTypes() { return List.of(load()); }
                public List<Class<?>> getOthers() { return List.of(A.class); }
            }
            class Statement implements TypeModuleProvider {
                public List<Class<?>> getTypes() { load(); return List.of(A.class); }
            }
            class Foreign {
                public List<Class<?>> getTypes() { return List.of(A.class); }
            }
            class CallBeforeName implements TypeModuleProvider {
                public List<Class<?>> getTypes() { return List.of(fixture.A.class, load().description); }
            }
        """))
    }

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

    /** Eine Quelle, die sich nicht lesen oder zerlegen lässt, und ein Modul ohne Quelle beenden die Prüfung. */
    @Test
    fun `Syntaxfehler, fehlende und unlesbare Datei und Modul ohne Quelle beenden die Prüfung`() {
        assertThrows<IllegalStateException> { scan("Broken.kt" to "class Broken(") }
        assertThrows<IllegalStateException> { scan("Broken.java" to "class Broken {") }
        assertThrows<IllegalStateException> { scan("Script.kts" to "println()") }
        assertThrows<IllegalStateException> { checkTypeModules(module(), types) }

        val input = module("Present.kt" to "class Present")
        assertEquals(1, checkTypeModules(input, types).checked.size)
        input.files.single().path.writeBytes(byteArrayOf(0xC3.toByte(), 0x28))
        assertThrows<IOException> { checkTypeModules(input, types) }
        input.files.single().path.deleteExisting()
        assertThrows<IllegalStateException> { checkTypeModules(input, types) }
    }

    /** @spec SPEC-253 Nr. 1 b) · ausgenommen der erzeugte Code */
    @Test
    fun `Code unter build ist erzeugt und nicht unter den geprüften Dateien`() {
        val input = module("Type.kt" to "class Type", "../../../build/generated/Generated.kt" to "class G { fun one() = 1 }")
        val scan = checkTypeModules(input, types)
        assertEquals(setOf(types.resolve("fixture/src/main/kotlin/Type.kt")), scan.checked)
        assertEquals(emptyList<Finding>(), scan.findings)
    }

    /** Eine Java-Datei unter den Quellarten Kotlin und Java ergibt einen Befund. */
    @Test
    fun `Eine Datei unter zwei Quellarten wird einmal geprüft`() {
        val input = module("Logic.java" to "class Logic { int one() { return 1; } }")
        val twice = input.copy(files = input.files + input.files.map { it.copy(kind = "java") })
        assertEquals(1, checkTypeModules(twice, types).findings.size)
    }

    /** Ohne Modul und bei einem Modul, das allein das Manifest oder allein der Bestand führt, endet die Prüfung. */
    @Test
    fun `Leere Modulmenge und abweichendes Manifest beenden die Prüfung`() {
        val empty = Inventory(emptyList(), emptyList(), emptyList())
        assertThrows<IllegalStateException> { checkTypeModules(empty, types) }

        val input = module("Type.kt" to "class Type")
        assertEquals(1, checkTypeModules(input, types).modules.size)
        val further = types.resolve("group/further").createDirectories().resolve("build.gradle.kts").createFile()
        assertThrows<IllegalStateException> { checkTypeModules(input, types) }
        further.deleteExisting()
        types.resolve("fixture/build.gradle.kts").deleteExisting()
        assertThrows<IllegalStateException> { checkTypeModules(input, types) }
    }

    private fun at(file: String, vararg lines: Int): List<String> = lines.map { "$file:$it" }

    private fun findings(vararg sources: Pair<String, String>): List<String> =
        scan(*sources).findings.map { "${it.file.path.fileName}:${it.line}" }

    private fun scan(vararg sources: Pair<String, String>): TypeModuleScan = checkTypeModules(module(*sources), types)

    /** Legt das Modul `fixture` mit Build-Datei und den Quellen an und führt es wie das Manifest der Hauptquellsätze. */
    private fun module(vararg sources: Pair<String, String>): Inventory {
        val directory = types.resolve("fixture")
        val root = directory.resolve("src/main/kotlin").createDirectories()
        directory.resolve("build.gradle.kts").writeText("")
        val files = sources.map { (name, text) ->
            val path = root.resolve(name).normalize()
            path.parent.createDirectories()
            path.writeText(text.trimIndent())
            SourceFile("fixture", "kotlin", root, path)
        }
        return Inventory(listOf(SourceSetInput("fixture", directory, "kotlin")), listOf(SourceRoot("fixture", "kotlin", root)), files)
    }
}
