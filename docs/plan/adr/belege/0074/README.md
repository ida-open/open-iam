# Belege zu ADR-0074

Stand: 2026-12-02. Proben zu [ADR-0074](../../0074-was-architecture-check-von-a-check-uebernimmt.md), die auf der
Probe [`../0014/a-check-issues/probe-0.25/`](../0014/a-check-issues/probe-0.25/README.md) aufbauen; abgelegt nach
[MR-001](../../../../../harness/conventions/MR-001-belege-der-adrs.md).

Image: `ghcr.io/pt9912/a-check@sha256:c7a81ebad61c6a9d134bc215288660a44334f22f908a2877867ade701231d776` (v0.25.0).
Aufruf: `bash docs/plan/adr/belege/0074/lauf.sh`; braucht Docker, git, python3 und bc, kein Netz (`--network none`, der
Baum nur lesend eingehängt). Jede Probe läuft über eine Kopie des eingecheckten Baums (`git archive HEAD`), die
`.a-check.yml` des Repositories bleibt unverändert; `<probe>.out`, `.err` und `.exit` liegen neben dem Skript. „Neue
Konfiguration“ heißt die bestehende mit `strings: ignore` an jedem Eintrag unter `constructs`, `qualified_names:
[kotlin]` ohne die vier `constructs`-Einträge für `java.sql`, `javax.sql`, `javax.naming` und `com.sun.jndi` und
`allowed_imports` für die Schicht `iam-types` mit genau den JDK-Datentypen aus SPEC-254. Die Ableitung je Probe steht im
Kopf der Funktion `konfig` in `lauf.sh`.

| Probe | Der Baum zeigt | Ergebnis |
|---|---|---|
| `repo-alt`, `repo-neu` | der Baum ohne Beispiele, bestehende und neue Konfiguration | je Exit 0, 0 Befunde |
| `beispiele-alt`, `beispiele-neu` | die neunzehn Beispiele; neu dazu `B20Import.kt` (Import außerhalb der Liste) | 21 und 22 Befunde; B17 `construct-leak` wird `app-impurity`, B20 ist `import-unlisted` |
| `typmodul-alt`, `typmodul-neu`, `typmodul-sperr` | ein Typmodul mit fünf Dateien: erlaubte Importe, ein Import außerhalb der Liste, gesperrte Importe, ausgeschriebene Namen, eine Zeichenkette; `sperr` mit den Paketen der Sperrliste als `forbidden_constructs` | `Erlaubt.kt` ohne Befund; `Unlisted.kt` allein `import-unlisted`; `Gesperrt.kt` `import-unlisted` und `construct-leak`; `Fqn.kt`: `java.util.concurrent.Executor` ohne Befund; `Zeichen.kt` nur in `alt` und `sperr` ein Befund |
| `zeichenkette-alt`, `zeichenkette-neu` | im Kern `Class.forName("java.sql.Driver")` und ein Fehlertext mit `java.sql.Connection` | alt zwei `construct-leak`, neu keiner |
| `processstepport-forbidden`, `processstepport-constructs` | `ProcessStepPort` in einem Driving Adapter, in der Referenzanwendung (`composition_root`) und im Worker des Prozess-Adapters | `forbidden_constructs` trifft allein den Driving Adapter; `constructs` mit Zone und `composition_root: forbid` trifft beide |
| `zyklen-repo`, `zyklen-beispiele` | `cycles: fail` über den Baum und über die Beispiele | Baum Exit 0; Beispiele zwei zusätzliche Zeilen `cycle` |
| `abdeckung-repo`, `abdeckung-beispiele`, `abdeckung-ohne-schicht`, `ohne-schicht-ohne-schalter` | `coverage: fail` ohne `build_edges` über den Baum, die Beispiele und eine Quelldatei in einem Modul ohne Schicht (ohne den Schalter dazu) | Baum und Beispiele ohne `layer-unassigned`; die Quelldatei ist mit dem Schalter ein Befund, ohne ihn ein Hinweis auf stderr und Exit 0 |
| `zeit.txt` | zwölf Läufe über den Baum, alt und neu | gleiche Größenordnung, kein Unterschied über dem Rauschen des Rechners |

**Was die Probe nicht belegt.** Die Typmodule haben heute keinen Quelltext; die Dateien unter `iam/types/` legt die
Probe in der Kopie an. Die Liste von `allowed_imports` ist die der Probe; die Liste der Umsetzung nennt die
Spezifikation (SPEC-254) und, soweit Importe aus der Kotlin-Standardbibliothek nötig sind, die Umsetzung. Die Zeiten
in `zeit.txt` stammen von einem Rechner mit anderer Last als die Messung in der Probe zu v0.25.0; verglichen werden
nur die Läufe in dieser Datei.
