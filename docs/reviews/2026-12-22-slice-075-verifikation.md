# Review-Report: slice-075 — Verifikation — 2026-12-22

**Review-Art:** Verifikation (Modul 11) — gegen DoD, Lastenheft und Spezifikation, dazu Plan gegen Diff.

**Gegenstand:** Zweig `slice-075` @ `82847bcfc` (nicht auf `main`), verglichen mit `f627ddc1b` auf `main`.

**Rolle:** Verifier, ohne eigenen Skill · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-22

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- Plan slice-075 (§1, §2, §3 mit Matrix, Satztabelle und „Nachzug der Texte“, §6), Code-Review mit Nachschau
- Lauf- und Mutationsprotokolle des Implementers
- [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) Negative (Logik im Typmodul)
- [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) ·
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) ·
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)
- SPEC-253 Nr. 1 und Nr. 4 a), c), SPEC-076 d), SPEC-082, SPEC-513 Anm. 6, SPEC-542 Anm. 10 Nr. 6 und 7
- `AGENTS.md` §3 (Hard Rules), `harness/conventions.md` (Kritikalität)

---

## DoD-Punkte

*Ausstehend* heißt: Der Punkt gehört an die Closure. Die beiden ersten Punkte sind sicherheitskritisch: Der Test hält
`SEC-26`; ließe er eine Form durch, liefe fremder Code beim Laden der Typen.

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| Test nach der Matrix, Meldung `pfad:zeile: ARCH-NEG-12`, Bestand ohne Befund | bestätigt | Fälle je Zelle gelesen, 33 Fälle in `writerFitness` grün; Mutationen des Implementers und eigene; V-1 betrifft eine Form, die keine Zelle nennt |
| Ungestempelt in jedem `make test`, jedes Modul, jede Datei, leere Menge und fehlende oder unlesbare Quelle rot | bestätigt | Filter in `test` und `testJdk*` schließen `TypeModule*Test` aus; eigene Probe am Bestand unten |
| Nachzug der Texte, [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) gehalten | bestätigt | SPEC-076 d), SPEC-082 (zwei Stellen), SPEC-253 Nr. 1 b), Historie, Reviewer-Skill; „bis dahin das Review“ steht für die Logik nur noch in alten Historienzeilen |
| Tags und Matrix | bestätigt für `82847bcfc` | [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) Negative, SPEC-076 d) und SPEC-082 je mit bestandenem Fall, SPEC-253 Nr. 1 mehrfach; keine davon unter „Ohne Nachweis“; `make spec-abdeckung` ohne Befund |
| `make stempel-check` ohne Integrations- oder Generator-Einheit | bestätigt für `82847bcfc` | „Selbstprobe und Stempel gueltig“ am Ende von `make gates`; nach dem Merge von `main` neu, siehe unten |
| E2E nur bei Auslöser | bestätigt, kein Lauf nötig | siehe „Auslöser der E2E“ |
| `make gates` | bestätigt für `82847bcfc` | Protokoll bis `stempel-check`, Gate-Nachweis nennt den Commit, Arbeitsbaum sauber |
| Review | bestätigt | Bericht mit Nachschau, mergebereit; F-1 bis F-4 geschlossen |
| Doku-Update | bestätigt | `harness/README.md`, `harness/sensors/test.md` mit Grenzen, `harness/sensors/architecture-check.md`; kein öffentlicher Vertrag geändert |
| Closure-Notiz, Register, Ausgänge der Risiken, Paarungen | ausstehend | §6 und §7 |

Keine Zeile der DoD sagt etwas zu, das §1 ausschließt. Den Umzug von `ReferenceIdentityTypes` samt Erweiterung der
Sollmenge führt slice-605; ein Verzeichnis `referenzanwendung-typen/` gibt es auf diesem Stand nicht.

## Matrix

| Zellen | Stand | Prüfung |
|---|---|---|
| 1 bis 7 | bestätigt | `TypeModuleLogicTest`; Mutationen des Implementers je Zelle rot; eigene Mutationen an `init`, Konstruktor und Setter rot |
| 8 bis 10 | bestätigt | Provider in Kotlin, Klasse ohne Provider; eigene Mutation ohne Prüfung des Imports rot |
| 11 bis 13 | bestätigt | Java; eigene Mutationen an letzter Anweisung und an `getTypes` rot; Rand in V-1 |
| 14 bis 17 | bestätigt | Bestand, Fehler der Quelle, `build/`, Modulmenge; eigene Mutationen an Syntaxfehler, Manifestvergleich, Suchtiefe und Dateischleife rot |
| 18 bis 26 | bestätigt | `TypeModuleValueTest`; Mutationen des Implementers rot |
| 27 | bestätigt | Mutationen des Implementers nach F-4 rot; die Formen aus F-4 eigens geprüft |

## F-4 an den drei Formen des Reviewers

Bestätigt geschlossen. Eigener Probefall auf `82847bcfc`, durch denselben Prüfer:

| Form | Ergebnis |
|---|---|
| `import foreign.compute as listOf`, `listOf(A::class.java)` | Befund in der Zeile der Liste |
| `import foreign.java`, `listOf(A::class.java)` | Befund in der Zeile der Liste |
| `import foreign.Timer`, `class X : Timer("x") { class Timer }` | Befund in der Zeile der Klasse |
| Gegenprobe `import kotlin.jvm.java` | kein Befund |

15 weitere Formen, die kein Fall so führt, beurteilt der Prüfer richtig: unter anderem Lambda und anonymes Objekt als
Standardwert, `listOf(…)` mit angehängtem Lambda oder `.also { }`, `default`- und `static`-Methode im Java-Interface,
Methode in einem verschachtelten Java-Typ, `value class`, Annotationstyp, `package-info.java`.

## Mutationsbelege

Eigene Stichprobe in einer Wegwerfkopie von `82847bcfc`, Task `:blf-testing:writerFitness`; ohne Mutation grün.

| Mutation | Ergebnis |
|---|---|
| Kotlin: unbekannte Form wird durchsucht statt gemeldet | rot |
| Kotlin: Setter frei | rot |
| Kotlin: `TypeModuleProvider` ohne Prüfung des Imports | rot |
| Kotlin: Syntaxfehler übergangen | rot |
| Manifest darf weniger Module nennen als das Verzeichnis | rot |
| Modulsuche allein in der ersten Ebene | rot |
| Datei unter zwei Quellarten doppelt geprüft | rot |
| Allein die erste Datei je Modul geprüft | rot |
| Java: allein die letzte Anweisung von `getTypes` geprüft | rot |
| Java: Liste in jeder Methode des Providers | rot |
| Java: `List` eines beliebigen Pakets | **grün**, V-1 |
| Java: `TypeModuleProvider` eines beliebigen Pakets | **grün**, V-1 |

**Am Bestand:** In derselben Kopie endet `make test` zuerst mit Exit 0 und übernimmt 50 von 52 stempelbaren Einheiten.
Danach bekommen eine neue Aufzählung in `AccessTypes.kt` eine Methode mit Rumpf und die Liste in
`ProvisioningTypeModule.kt` ein `.also { println(it) }`. `make test` endet mit Exit 2: `writerFitness` läuft und ist
rot, der Testbericht nennt `AccessTypes.kt:49: ARCH-NEG-12` und `ProvisioningTypeModule.kt:7: ARCH-NEG-12`. Kein
Stempel überspringt den Test.

**Protokolle des Implementers:** Zu den Zellen 1 bis 17 liefen die Mutationen auf dem ersten Stand des Prüfers, zu 18
bis 27 auf `f810738eb`, zu F-4 danach; alle sind rot. Der Umbau dazwischen ließ die Fälle der Zellen 1 bis 17
bestehen, und die eigene Stichprobe deckt sie auf dem heutigen Stand. Seit `f810738eb` änderten sich am Prüfer allein
`isProviderList` und `isSuperclass` in Kotlin; die Mutationen dazu sind neu gefahren. Eine Wiederholung der 56 ist
nicht nötig.

## Auslöser der E2E

Die Aussage des Implementers stimmt. Der Diff gegen `main` enthält keine Datei unter `referenzanwendung/` oder
`referenzanwendung-typen/`, keines der drei Skripte aus SPEC-542 Anm. 10 Nr. 7 und keine Datei des Rahmens nach
SPEC-513 Anm. 6 Satz 3 (`build-logic/`, Build-Dateien und `gradle.properties` der Wurzel, `gradle/`, `gradlew`,
`tool-pins.txt`, `gradle.sh`, `Makefile`, `*.mk`). Die geänderte Build-Datei liegt in `blf-testing` und gehört nicht
zum Rahmen, ebenso `.a-check.yml` und der Beispielbaum. Stempel der Referenzanwendung liegen unter `stempel/`.

## Findings

`TM` steht für `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/architecture`.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | LOW | Der Java-Prüfer weist `List.of(…)` mit `import foreign.List` und einen Provider mit `import other.TypeModuleProvider` richtig ab, aber kein Fall hält es: Beide Prüfungen lassen sich entfernen, und alle Fälle bleiben grün. Für Kotlin gibt es die Fälle (Zellen 10 und 27). | SPEC-253 Nr. 1 e) (4) | `TM/JavaTypeSource.kt` · `refersTo` | ja — die zwei grünen Mutationen oben | Wächter-Rand |

**Klasse:** Wie F-1 und F-4 betrifft V-1 eine Form, die am Namen erkannt wird. Vollständig abgedeckt ist die Klasse,
wenn jede solche Stelle einen roten Fall mit fremder Herkunft hat. In Kotlin haben ihn `listOf`, `java`,
`TypeModuleProvider`, Oberklasse und Konstante, in Java Oberklasse und Konstante. Es fehlen genau die zwei aus V-1.

**Vorschlag:** im Fall zum weiteren Inhalt des Java-Providers zwei Dateien ergänzen, je mit einem Befund in der Zeile
von `getTypes`: `import foreign.List;` und `import other.TypeModuleProvider;`. Zelle 27 nennt dann auch Java. Das passt
in diesen Slice, weil die Tests nach dem Merge ohnehin neu laufen; am Prüfer ändert sich nichts.

## Plan gegen Diff

Jede geänderte Datei außer Plan und Code-Review steht in der Tabelle in §3, und jede Zeile dort hat ihre Änderung.
`WriterFitnessTest.kt` verliert allein den Leser des Manifests; `make umzugsbilanz` meldet keinen Befund.

## Nach dem erneuten Einarbeiten von main

slice-571 liegt inzwischen auf `main` (`bc0ac71c0`, `main` bei `bd276ca49`). Ein Probe-Merge ist ohne Konflikt; bei
Stempeln behält der Merge-Treiber die eigene Seite. slice-571 ändert `blf-testing` und `blf-persistence-postgresql`.
Danach laufen neu, in dieser Reihenfolge:

1. `make test`: Die Stempel aller Einheiten mit `blf-testing` oder dem Persistenz-Adapter im Klassenpfad passen nicht
   mehr. Der Test der Typmodule läuft dabei mit.
2. `make contract-test`.
3. `make integration-test` mit Docker: Alle drei Integrationseinheiten haben `blf-testing` im Klassenpfad.
4. `make spec-abdeckung`: Beide Seiten ändern die Matrix; der Text-Merge ersetzt die Erzeugung nicht.
5. Stempel und Matrix committen, dann `make gates` auf diesem Commit.

Nicht neu nötig: E2E, weil der Diff gegen `main` auch dann keinen Auslöser enthält, und die Mutationen, weil der Merge
den Prüfer nicht ändert. Geht vorher ein weiterer Slice auf `main`, gilt dieselbe Reihenfolge.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Prüfer (`TM/TypeModuleLogic.kt`, `KotlinTypeSource.kt`, `JavaTypeSource.kt`, `ModuleNames.kt`) gegen SPEC-253 Nr. 1 e) | geprüft, ohne Befund |
| Grenzen in `harness/sensors/test.md` | geprüft; nennen den Import aller Namen und die geerbte Property |
| `spec/specification.md`, Reviewer-Skill | geprüft, ohne Befund |
| `make contract-test`, `make integration-test`, `make spec-abdeckung`, `make gates` | nicht selbst gefahren, Protokolle gelesen |
| E2E | nicht gefahren, nicht verlangt |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Wächter-Rand

## Verdikt

**Merge-blockierend:** nein. Alle Liefer-Punkte der DoD sind auf `82847bcfc` bestätigt. Offen sind V-1, das
Einarbeiten von `main` mit den Läufen oben und die Punkte der Closure.

**Übergabe:** V-1 an den Implementer, zusammen mit dem Einarbeiten von `main`; danach an den Planner.
