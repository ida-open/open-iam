package io.github.pt9912.openiam.referenzanwendung

import java.nio.file.Files
import java.nio.file.Path
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element

private const val EVENT_FIELDS = 5

/** Unabhängige Auswahl, Ereignisse der Testprozesse und Gradle-Berichte müssen übereinstimmen. */
fun checkEmbeddedResults(root: Path, count: Int, reports: Path) {
    require(count in 1..2)
    val groups = (1..count).map { number ->
        readGroup(root.resolve(number.toString()).resolve("events"), root.resolve("selection-$number"))
    }
    verifyGroups(groups, Files.readAllLines(root.resolve("methods")), reportCases(reports))
}

private data class Event(val action: String, val id: String, val owner: String, val name: String, val time: Long)
private data class Interval(val begin: Long, val end: Long)
private data class Group(val methods: List<Event>, val passed: List<Event>, val times: List<Interval>)

private fun readGroup(file: Path, assignment: Path): Group {
    val events = Files.readAllLines(file).map { line ->
        val fields = line.split('\t')
        check(fields.size == EVENT_FIELDS) { "Unlesbares Ereignis in $file" }
        val (action, id, owner, name, time) = fields
        check(action in setOf("method", "register", "start", "pass")) { "$action bei $id" }
        Event(action, id, owner, name, time.toLong())
    }
    val methods = events.filter { it.action == "method" }
    check(Files.readAllLines(assignment) == methods.map { it.id }) {
        "Zuordnung zum Testprozess stimmt nicht: $file"
    }
    val cases = events.filterNot { it.action == "method" }.groupBy { it.id }
    check(cases.isNotEmpty() && methods.isNotEmpty()) { "Leere Gruppe $file" }
    cases.forEach { (id, log) ->
        check(log.map { it.action } == listOf("register", "start", "pass")) { "Lücke oder Dublette bei $id" }
        check(log.map { it.owner to it.name }.distinct().size == 1) { "Wechselnde Identität bei $id" }
        check(methods.any { id == it.id || id.startsWith(it.id + "/") }) { "Fremder Fall $id" }
    }
    methods.forEach { method ->
        check(cases.keys.any { it == method.id || it.startsWith(method.id + "/") }) { "Nicht ausgeführt: ${method.id}" }
    }
    return Group(methods, cases.values.map { it.last() }, cases.values.map { Interval(it[1].time, it.last().time) })
}

private fun verifyGroups(groups: List<Group>, expected: List<String>, reports: List<Pair<String, String>>) {
    val seen = mutableSetOf<String>()
    groups.forEach { group ->
        group.methods.map { it.owner }.distinct().forEach { check(seen.add(it)) { "Geteilte Klasse $it" } }
    }
    check(groups.flatMap { it.methods }.map { it.id }.sorted() == expected) { "Methoden weichen vom Soll ab" }
    val executed = groups.flatMap { it.passed }.map { it.owner to it.name }
    check(executed.groupingBy { it }.eachCount() == reports.groupingBy { it }.eachCount()) {
        "Abweichende JUnit-Berichte: ${(executed - reports.toSet()).take(2)} / ${(reports - executed.toSet()).take(2)}"
    }
    if (groups.size == 2) {
        check(groups.first().times.any { a ->
            groups.last().times.any { b -> maxOf(a.begin, b.begin) < minOf(a.end, b.end) }
        }) { "Keine zeitliche Überschneidung der Testfälle" }
    }
    println("Embedded: ${groups.size} Gruppe(n), ${seen.size} Klassen, ${expected.size} Methoden, ${executed.size} Fälle")
}

private fun reportCases(directory: Path): List<Pair<String, String>> {
    val parser = DocumentBuilderFactory.newInstance().apply {
        setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
    }.newDocumentBuilder()
    return Files.newDirectoryStream(directory, "*.xml").use { paths ->
        paths.flatMap { path ->
            val suite = parser.parse(path.toFile()).documentElement
            val cases = suite.getElementsByTagName("testcase")
            check(suite.tagName == "testsuite" && cases.length > 0 && suite.getAttribute("tests").toInt() == cases.length)
            check(listOf("failure", "error", "skipped").all { suite.getElementsByTagName(it).length == 0 })
            (0 until cases.length).map {
                val test = cases.item(it) as Element
                test.getAttribute("classname") to test.getAttribute("name")
            }
        }
    }
}
