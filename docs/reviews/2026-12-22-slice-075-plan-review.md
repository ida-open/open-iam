# Review-Report: slice-075 — 2026-12-22

**Review-Art:** Plan — geprüft gegen Lastenheft, Spezifikation und ADRs.

**Gegenstand:** slice-075 (Plan), slice-078 (Feld Welle), Roadmap; Commits d69a79cce und d80263e7e auf dem Zweig
`plan-start`, Basis b049d1788

**Skill:** `.harness/skills/reviewer.md` @ Version 13 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-22

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext:**

- Plan slice-075, Pläne slice-078 und slice-520, Roadmap
- [ADR-0002](../plan/adr/0002-code-first-objektmodell.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md),
  [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) (Proposed),
  [ADR-0133](../plan/adr/0133-selbstbeschreibende-typmodule-und-mitgelieferte-angaben-zum-nativen-image.md)
- [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) (Negative „Logik im Typmodul“),
  [LH-QA-04](../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung)
- SPEC-076 d), h), i), SPEC-077, SPEC-082, SPEC-113 Anm. 2, SPEC-253 Nr. 1, 2, 4, 13, SPEC-513 Anm. 6
- `AGENTS.md` (Hard Rules)

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Zelle 14 macht den Test bei „Quellsatz ohne Datei“ rot. Das Manifest führt je Modul die Quellarten Kotlin, Java und Ressourcen, und der Java-Quellsatz aller drei Typmodule ist leer. Wörtlich gebaut ist der Bestand rot, gegen DoD 1 („ohne Befund“) und Zelle 15 („je Modul mindestens eine Quelldatei“). | SPEC-082 („Ein laut Baukonfiguration leerer Quellsatz hat eine leere Dateimenge“) | slice-075 §3 Matrix, Zelle 14 | ja — `make test` | Zellen der Matrix widersprechen sich am Bestand |
| F-2 | MEDIUM | Eine leere Modulmenge ist nicht als rot festgelegt. Zelle 15 vergleicht zwei Mengen; ermitteln beide Seiten nichts (Verzeichnis verschoben, Pfadfilter trifft nicht), sind sie gleich, „je Modul“ gilt für kein Modul, und der Test ist grün, ohne etwas zu prüfen. | [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 3 a); DoD 2 „jedes Modul unter `iam/types/`“ | slice-075 §2 Punkt 2, §3 Zelle 15 | ja — Fall mit leerer Modulmenge | Wächter-Rand: leerer Scan grün |
| F-3 | LOW | Der Kotlin-Quellsatz im Manifest führt auch die Wurzel `src/main/java`. Eine Java-Datei kann dadurch unter beiden Quellarten stehen; der Plan sagt nicht, dass die Dateiendung den Leser bestimmt und jede Datei einmal zählt. | SPEC-253 Nr. 2 (Java-Typen) | slice-075 §3 „Werkzeug zum Lesen“ | ja — `make test` mit Java-Datei | Eingabe doppelt geführt |
| F-4 | LOW | Zelle 12 lässt bei einem Java-Provider `getTypes` mit Rumpf zu. SPEC-253 Nr. 1 b) nimmt den Provider aus, Nr. 4 a) und c) verlangen ihn ohne Methode mit Rumpf. Der Plan führt die Lesart nicht unter den Fragen an den Architect. | SPEC-253 Nr. 1 b), Nr. 4 a) und c) | slice-075 §3 Zelle 12, §6 | nein — Festlegung | zwei Stellen derselben Festlegung ohne Abgleich |
| F-5 | LOW | [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) (Proposed) Nr. 7 b) sagt „er läuft heute nicht“ und gibt die Regel bis zum Test dem Review. Nach slice-075 stimmt das nicht mehr; der Plan nennt den Nachzug nicht. | [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) Nr. 7 b) | slice-075 §3 „Nachzug der Texte“ | nein — Review | Folgetext ohne Träger |

### Fertiger Wortlaut

**F-1**, Eingang von Zelle 14:

> Datei mit Syntaxfehler; fehlende und unlesbare Datei; Modul ohne Kotlin- und ohne Java-Quelldatei (ein einzelner
> leerer Quellsatz ist zulässig)

**F-2**, zwei Stellen.

Zelle 15, Eingang:

> Bestand: Menge der geprüften Module nicht leer und gleich den Verzeichnissen mit Build-Datei unter `iam/types/`, je
> Modul mindestens eine Kotlin- oder Java-Quelldatei, geprüfte Dateien gleich den ermittelten

Neue Zelle 17:

> | 17 | Leere Modulmenge auf beiden Seiten; Verzeichnis mit Build-Datei, das im Manifest fehlt | der Test ist rot |
> Prüfung auf die leere Menge bzw. der Vergleich entfernt |

DoD 2, letzter Halbsatz: „…, und dass eine leere Modulmenge und eine fehlende oder unlesbare Quelle ihn rot machen.“
In der Satztabelle steht in der Zeile „DoD: ungestempelter Lauf …“ dann „Zellen 14, 15, 17“, und die Zeile vor der
Matrix nennt „Die Eingänge der Zellen 1 bis 14 und 17“.

**F-3**, Satz am Ende von „Werkzeug zum Lesen“:

> Den Leser bestimmt die Dateiendung, nicht die Quellart des Manifests; eine Datei, die dort unter zwei Quellarten
> steht, wird einmal geprüft.

**F-4**, weitere Frage an den Architect in §6:

> Ein Java-Provider kann `getTypes` nur mit Rumpf umsetzen. Der Plan folgt der Ausnahme in `SPEC-253` Nr. 1 b) und
> lässt allein `return List.of(…)` zu; Nr. 4 a) und c) sprechen von einem Provider ohne Methode mit Rumpf. Im Bestand
> gibt es keinen Java-Provider.

**F-5**, weiterer Punkt in „Nachzug der Texte“:

> - Ist
>   [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md)
>   noch `Proposed`, meldet die Closure-Notiz dem Architect, dass Nr. 7 b), Konsequenzen und Fitness
>   Function den laufenden Test nennen müssen; der Slice ändert die ADR nicht.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Lastenheft und Ziel | geprüft, ohne Befund: [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) Negative ist über Berechnung (Test) und Zugriff/Abhängigkeit (`make architecture-check`) aufgeteilt; ein roter `make test` bricht den Build, wie bei `ARCH-NEG-41` und `-42` |
| Umfang | geprüft, ohne Befund: drei Liefer-Punkte; die Tag-Zeile steht wie in den laufenden Plänen daneben. Prozessor und Umbau nach [ADR-0133](../plan/adr/0133-selbstbeschreibende-typmodule-und-mitgelieferte-angaben-zum-nativen-image.md) sind ausgeschlossen |
| Satztabelle | geprüft bis auf F-1 und F-2 ohne Befund: jeder Satz zu Logik in SPEC-253 Nr. 1 a), b), Nr. 4 a), c), SPEC-076 d) und SPEC-082 hat Zelle oder benannte Ausnahme; jede Zelle hat Stufe Unit und eine Mutation |
| Ungestempelter Lauf | geprüft, ohne Befund: SPEC-513 Anm. 6 Nr. 9 lässt einen Test-Task anderer Form als `test` und `testJdk<n>` immer fahren; `writerFitness` hängt an `jvmMatrixTest`. Die Fälle zählen in der Matrix (SPEC-082 führt dort drei Fälle) |
| Künftige Typmodule | geprüft, ohne Befund: Das Manifest läuft über alle Gradle-Projekte. Ein neues Modul unter `iam/types/` ist ohne Zutun dabei; ein Verzeichnis mit Build-Datei ohne Eintrag in `settings.gradle.kts` macht Zelle 15 rot |
| Prüfsummen | geprüft, ohne Befund: `kotlin-compiler-embeddable` 2.4.21 und alle Abhängigkeiten seiner POM (`kotlin-build-tools-api`, `kotlin-stdlib`, `kotlin-script-runtime`, `kotlin-daemon-embeddable` 2.4.21, `kotlin-reflect` 1.6.10, `kotlinx-coroutines-core-jvm` 1.8.0) stehen in `gradle/verification-metadata.xml`. Keine neue Komponente nach `AGENTS.md` §3.1. Kein Gradle-Lauf in diesem Review |
| Modulgrenzen | geprüft, ohne Befund: SPEC-076 h) verbietet Projektkanten, keine Testbibliothek; `.a-check.yml` und Beispielbaum stehen im Plan |
| Nachzug der Spezifikation | geprüft, ohne Befund: Der Implementer darf die Sätze streichen. Die Spezifikation ist fortschreibbar, SPEC-076 d) und SPEC-253 Nr. 1 b) binden „bis dahin das Review“ selbst an den Test, [ADR-0002](../plan/adr/0002-code-first-objektmodell.md) §Konsequenzen beendet die Hinnahme mit ihm. Es entsteht keine neue Zusage. Die Historie-Zeile ist ohne ADR und Slice vorgesehen. Suche nach `ARCH-NEG-12`, „bis dahin das Review“, „Logik im Typmodul“, „fachliche Review“: außer den drei geplanten Stellen keine widersprechende; die alten Historie-Zeilen bleiben |
| Start-Trigger | geprüft, ohne Befund: Weder die Pläne noch die Arbeitsbäume von slice-566, slice-317 und slice-302 ändern `.a-check.yml`, den Reviewer-Skill oder die Build-Datei von `blf-testing` |
| Roadmap, slice-078, slice-520 | geprüft, ohne Befund: slice-520 nennt wave-013 als Welle und braucht [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) nicht; SPEC-077 legt weder Ablage noch „komplexe Komponente“ fest, die neue Bedingung trifft also. slice-078 verlangt die Annahme der Folge-Entscheidung zu a-check in §4 selbst. Drift-Log und Zeile stimmen überein |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 3 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Zellen der Matrix widersprechen sich am Bestand · Wächter-Rand: leerer Scan grün ·
Eingabe doppelt geführt · zwei Stellen derselben Festlegung ohne Abgleich · Folgetext ohne Träger

## Verdikt

**Merge-blockierend:** ja — F-1 und F-2. Mit dem Wortlaut oben ist der Plan startreif; F-3 bis F-5 halten den Start
nicht auf.

**Übergabe:** Findings gehen an den Planner (Plan-Defekt); die Finding-Klassen gehen in die Slice-Closure §7. Der
Report ersetzt keine Verifikation.
