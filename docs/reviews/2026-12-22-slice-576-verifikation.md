# Review-Report: slice-576, Verifikation — 2026-12-22

**Review-Art:** Verifikation — gegen DoD, Spezifikation und Plan.

**Gegenstand:** `318edcf80..f6c3d79dc`, Zweig `slice-576`; der letzte Commit ändert gegenüber `0ea64a8a7` allein einen
Review-Bericht.

**Skill:** Rollen-Typ `verifier`, Baseline `v7.0.0` · `regelwerk/modul-11-verification.md` ·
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

- Plan slice-576, §2 bis §6
- `SPEC-513` Anm. 6, `SPEC-294` Anm. 3, `SPEC-542` Anm. 10 Nr. 6, 7 und 10 in der
  [Spezifikation](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge)
- [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 1, 2 c), 3, 4 b), 7 und 8
- [LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)
- `AGENTS.md`, `harness/conventions.md` §Kritikalität von DoD-Punkten
- Übergabe des Implementers und die vier Berichte zu slice-576, als Behauptungen gelesen

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | LOW | Ein Einzelaufruf von `make e2e-report-selbsttest` oder `make stempel-probe` fährt `make test` nicht; dann entscheidet der Stempel samt einer Wahl aus einem früheren Lauf. Das sagen Plan §3 und `repo.mk`, nicht die Spezifikation: Anm. 6 Nr. 6 sagt ohne Ausnahme, das Target laufe nach `make test`. Für `make spec-abdeckung-selbsttest` steht die Ausnahme in `SPEC-545` Anm. 12 Nr. 5. | `SPEC-513` Anm. 6 Nr. 6 | `repo.mk` · „ein Einzelaufruf faehrt test nicht“ | ja — `make -n stempel-probe` nennt `gradle.sh test` nicht | Regel steht nur im Skript |
| V-2 | INFO | Der Listenabgleich endet mit Exit 2, wenn eine seiner drei Dateien fehlt. Das steht im Kopf des Skripts; Spezifikation und Sensor-Beschreibung nennen allein Exit 1, und die gestellten Bäume haben dafür keinen Fall. Das Target ist auch dann rot, der Satz läuft nicht. | `SPEC-513` Anm. 6 Nr. 3 | `tools/repo/e2e-report-selbsttest.sh` · „2 ohne eine der Dateien“ | ja — Probe unten | Regel steht nur im Skript |
| V-3 | INFO | Der abgelegte Gate-Nachweis nennt `0ea64a8a7`, sein Inhalts-Hash gleicht aber nicht dem Baum dieses Commits. Naheliegend, nicht belegt: Die Stichprobe zog `test-blf-testing-jdk21` und schrieb deren Messdatei neu, die danach zurückgesetzt wurde. Das Protokoll des Laufs trägt den Exit 0; für den Push gilt der Nachweis nicht. | `SPEC-513` Anm. 6 Nr. 2 | `.harness/state/gates-passed.diffsha` | ja — `tools/harness/working-tree-hash.sh` am Klon | Gate-Nachweis passt nicht zum Commit |

## DoD

Häkchen setzt dieser Bericht nicht.

| DoD-Punkt | Ergebnis | Beleg |
|---|---|---|
| Messung | bestätigt, §7 offen | `auswertung.sh` auf den sieben Protokollen neu gerechnet: gesamt Median 446,4 s vorher und 148,2 s nachher; je Teil dieselben Werte wie im Bericht. Je Seite drei Läufe, `make -j1`, gleiche feste Stichprobe, Exit 0, Fremdlast abgelegt. `eb9ecf31b` („vorher“) liegt vor der ersten Skriptänderung `fa4cfc4db` |
| Bindung | bestätigt | Eingangslisten in `stempel.sh` gleichen Anm. 6 Nr. 3; `make -n gates` zeigt die Folge `test`, Kernprobe, Sätze, Listenabgleich, Satz, `stempel-check`, Nachweis; Stempelhashes unabhängig nachgerechnet; keine Stelle sagt noch „nie übernommen“ |
| Gegenproben, Zeile 1 bis 11 | bestätigt | eigene Proben unten; `stempel-probe.sh` 1206 Prüfungen, 0 anders |
| Gegenproben, Zeile 12 | bestätigt, Beleg in §7 offen | fünf Mutationen von `repo.mk`, je Exit 1 |
| Satztabelle | bestätigt | jede Nummer 1 bis 10 hat Zelle, Träger oder Ausnahme mit Grund |
| `make gates` grün | belegt auf `0ea64a8a7` | Protokoll mit Exit 0 und 50 von 52 übernommenen Einheiten; danach änderte sich allein ein Bericht. Auf dem Stand für `main` neu zu fahren, siehe V-3 |
| Review | bestätigt | Code-Review und Nachschau liegen vor; F-1 am Code geschlossen |
| Pflichtläufe | offen | fünf Stempel ungültig; `repo.mk` ist Rahmen und damit Auslöser der E2E |
| Closure-Notiz, Register, Ausgänge der Risiken | offen | entstehen bei der Closure |
| Drei Paarungen | soweit prüfbar ohne Befund | unten |

**Kritikalität:** Bindung und Gegenproben sind korrektheitskritisch: Eine falsche Übernahme gibt einen Stand frei,
dessen Prüfer defekt ist. Darum liegen für sie eigene Rot-Belege vor. Die Messwerte sind Diagnose und unkritisch.

**Zusage gegen Ausschluss:** Keine DoD-Zeile sagt etwas zu, das §1 des Plans ausschließt.

## Kernzusage

Proben in Klonen von `f6c3d79dc`, Laufskripte durch Stellvertreter mit Marke ersetzt, sofern nicht „echt“ steht.

| Zusage | Probe | Ausgang |
|---|---|---|
| Übernahme nur bei gleichem Eingang | gleicher Eingang; Änderung an `docs/`, `repo.mk`, `settings.gradle.kts` und der Build-Datei der Referenzanwendung | übernommen, Skript läuft nicht; die fremden Dateien an `fixtures-integration-probe` |
| Geänderter Eingang | je Eingang Inhalt und Ausführbar-Bit | jeder Fall fährt |
| Fehlender Eingang | je Eingang gelöscht; mit Inhalt und Bit zusammen 48 Fälle über die drei Sätze | jeder Fall fährt |
| Neuer Eingang | unversionierte Datei unter `build-logic/` und unter `gradle/wrapper/` | fährt |
| Unbrauchbarer Stempel | fehlt; anderes Ergebnis; Stempel eines anderen Satzes | fährt |
| Roter Lauf entzieht den Stempel | `stempel.sh` geändert, Skript mit Exit 1 und 2, je Satz | Exit 1 und 2, kein Stempel |
| Stichprobe greift | Wahl nennt den Satz, Skript mit Exit 0, 1 und 2, je Satz | fährt; Exit 0, 1 und 1; bei Rot kein Stempel |

Bei den Laufskripten selbst und `stempel.sh` stützt sich der Punkt „fehlend“ auf die Kernprobe („Laufskript fehlt“).

**Vollständigkeit der Eingänge, echt:** Jedes der drei Skripte lief in einem Baum allein aus seinen Eingängen, beim
Satz mit Gradle dazu die gebundenen JDKs und eine Kopie der Gradle-Ablage (benannte Grenze). `stempel-probe.sh`,
`e2e-report-selbsttest.sh` und `integration-probe.sh` (246 Fälle) endeten je mit Exit 0.

**Eigene Mutationen von `stempel.sh`**, keine davon steht im Plan:

| Mutation | Kernprobe | `stempel-probe.sh` |
|---|---|---|
| `working-tree-hash.sh` fehlt bei `fixtures-e2e-report-selbsttest` | 0 | Exit 1, 3 anders, genau an dieser Datei |
| `build-logic` fehlt bei `fixtures-integration-probe` | 0 | Exit 1, 3 anders, genau an dieser Datei |
| Die Stichprobe wird in `satz` nie gewählt | 1 | Exit 1, 51 anders |
| Die Rotation übergeht jeden Fixture-Satz | 0 | Exit 1, 60 anders |
| `fixtures-e2e-report-selbsttest` erhält trotz Rot einen Stempel | 0 | Exit 1, 8 anders, an den Fällen mit rotem Ausgang |

Wo die Kernprobe grün bleibt, fährt die volle Probe, weil `stempel.sh` ihr Eingang ist. Das ist der Weg nach Anm. 6
Nr. 10.

**Listenabgleich und Verdrahtung:**

| Probe | Ausgang |
|---|---|
| Liste intakt; fremdes Target; Task umbenannt; Liste fehlt | Exit 0; 1; 1; 2 |
| `d-check` intakt | Exit 0, 0 Befunde |
| Zeile der Kernprobe fehlt; Kernprobe fehlt; Kernprobe nach dem Satz; Liste fehlt in der Zeile | je Exit 1, `pinsync-no-match` |
| `;` statt `&&` | Exit 1, `pinsync-mismatch` |

## Plan-Code-Abgleich

- **Plan nach Code:** Jede Zeile der Datei-Tabelle in §3 hat ihre Änderung.
- **Code nach Plan:** Keine geänderte Datei liegt außerhalb der Tabelle; Berichte und Plan ausgenommen.
- **Spezifikation nach Code:** Einheiten, Eingänge, Kernprobe samt zehn Mutationen, Rezeptzeilen, die Variablen in Nr. 5
  und die Pins stimmen überein.
- **Code nach Spezifikation:** Zwei Regeln stehen nur in Skripten, V-1 und V-2.
- **[ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md):** Nr. 2 c) deckt die drei Sätze; keiner steht
  in Nr. 3; Projektquellen und Build-Dateien der Projekte sind kein Eingang.

## Paarungen

| Paarung | Stand vor der Closure |
|---|---|
| Anker | §7 fehlt noch, also ist kein Herkunfts-Anker zu prüfen |
| Folge-Slice | slice-487 liegt in `open/` und führt die Laufzeitschwelle |
| Register | die sechs in §6 und §8 genannten Beobachtungen bestehen; `commit-loescht-stempel-seiner-einheiten` hat zwei Belege, ein weiterer wäre der dritte |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `tools/repo/stempel.sh`, `tools/repo/stempel-kernprobe.sh`, `repo.mk`, `.d-check.yml` | geprüft, ohne Befund außer V-1 |
| `stempel/` | geprüft, ohne Befund: `stempel.sh check` Exit 0; sieben Fixture-Sätze im frischen Klon übernommen |
| Merge mit `main` (`42dc79d51`) | Probe ohne Konflikt; `main` ändert seit der Basis weder `repo.mk` noch Gradle, Quelltext oder Stempel |

## Nicht geprüft

- `make gates` selbst, `make integration-test` und E2E: laut Auftrag nicht gefahren.
- Die Rotation in einem echten `make test`; geprüft ist sie an den Fällen der Probe und einer Mutation.
- `make build-fetch` mit `make solid-fixtures` am frischen Klon: nur nach Aussage der Übergabe.

## Offen für die Closure

1. `main` in den Zweig nehmen, dann `make integration-test`. Ungültig sind `ddl-blf-archive-postgresql`,
   `ddl-blf-persistence-postgresql`, `integration-blf-archive-postgresql-jdk21`,
   `integration-blf-persistence-postgresql-jdk21` und `integration-open-iam-connector-keycloak-jdk21`.
2. Danach `make spec-abdeckung`; Stempel und Matrix committen. Bis dahin nennt die Matrix drei Einheiten `Einheit PASS`,
   deren Stempel nicht passt.
3. `make e2e-embedded` und `make keycloak-e2e-embedded`, je Exit 0 mit Commit in §7.
4. `make gates` auf dem Stand für `main`, damit der Nachweis zum Commit passt (V-3).
5. §7 mit Messwerten je Selbsttest, Beleg zu Zeile 12, Lerneintrag, Register, Ausgang jedes Risikos aus §6; danach die
   drei Paarungen.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Regel steht nur im Skript · Gate-Nachweis passt nicht zum Commit

## Verdikt

**Merge-blockierend:** nein für den Bau. Die drei Liefer-Punkte sind bestätigt; die Pflichtläufe der Closure stehen aus,
und ohne sie geht der Slice nicht nach `main`.

**Übergabe:** V-1 geht an den Architect: ein Satz in `SPEC-513`; die Spezifikation ist kein Eingang eines Stempels, die
Korrektur entwertet also keinen. V-2 kann im selben Zug folgen. V-3 erledigt der Gate-Lauf der Closure.
