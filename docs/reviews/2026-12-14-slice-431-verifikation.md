# Verifikationsbericht: slice-431 — 2026-12-14

**Review-Art:** Unabhängige DoD-, Entscheidungs- und Plan-vs-Code-Verifikation.

**Gegenstand:** `862e7e357..18447f523dd4b3ba732f87c9d53ef6a175ad2b5d` im Zweig `verify-slice-431`.

**Rolle:** `.claude/agents/verifier.md` · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-14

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

**Eingangs-Kontext**

- Slice 431 §1–§8, die Ausschlüsse aus slice-410 und slice-429, Erstbericht `c12fceec5`, Nachschau `cde3831a8`.
- Vorrangig Lastenheft und Spezifikation. E2E-Abnahme nach `SPEC-088`, `SPEC-089` und `SPEC-283` Nr. 4,
  Teststufen und Closure nach `SPEC-542` Anm. 10, Tag-Kennungen und Ausgaben nach `SPEC-545` Anm. 12.
  [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme)
- Architektursicht `ARC-039` (fachliches Orakel), `ARC-004` (Prozesse), `ARC-104` (Messaging),
  `ARC-061` (Pseudonymisierung) und `ARC-050` (Keycloak).
  [Architektur](../../spec/architecture.md)
- [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §3.7 und §3.8, `.claude/commands/implement-slice.md` Schritte 22 und 24,
  `v7.0.0` · `regelwerk/modul-11-verification.md` §Regeln gegen typische Fehlannahmen.

---

## Findings

Keine zusätzlichen Befunde am Inhalt des geprüften Stands. Die Review-Befunde F-1 bis F-10 sind behoben.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Bestand und Geltung | 11 geänderte Testdateien mit 56 Testfällen. Die Paarmenge aus Datei und Fallname stimmt im Kotlin-Quelltext, in der Fallliste und in §7 überein. Alle 56 Paare stehen in §7 als `ohne-szenario`. |
| Ausführbarer Testcode | Die Kotlin-Tokenfolgen einschließlich Literalen und Testnamen sind gleich. `BrokerIntakePostgresFixture.kt` und `BrokerDigestProbe.kt` sind bytegleich. |
| Grenzen aus §1 und den Vorgängern | Der Diff berührt weder produktiven Code noch Unit-Testquellen, Quellsatz-Zuordnung, Assertions, Szenario-Katalog, Berichts- oder Matrix-Werkzeuge, Schwellwerte oder strengen Modus. |
| Matrix-Auswertung | 80 Tag-Zeilen für 56 Fälle und 25 verschiedene `SPEC`-Kennungen, alle E2E mit Ergebnis `nicht bewertet`. Null Szenario-Kennungen. Gegenüber dem Erststand wurden 13 Freitexte und zwei Zeilen samt Kennung ersetzt. |
| Sensorbeschreibung | Der Absatz zu `ohne-szenario` folgt der Zuordnung im Berichtswerkzeug. Der Befund entsteht für eine JUnit-Zeile ohne zugeordnete Katalog-Kennung. Technische Kennungen beschreiben Teilorakel. |

## DoD- und Planabgleich

| Nr. | DoD-Punkt | Stand am geprüften Commit |
|---|---|---|
| 1 | Tag und Verzeichnis der Fälle ohne Szenario | Bestätigt. Jeder Fall trägt mindestens eine technische Festlegung. Die 56 Fälle haben Teilorakel und stehen mit Datei in §7. Die DoD verlangt Anforderungs- und Katalog-Tags für vollständig belegte Szenarien. |
| 2 | Erzeugte Matrix und E2E-Bericht | Matrix bestätigt, Exit 0 und null Formbefunde. Die Übereinstimmung der E2E-Berichtsbefunde mit §7 ist Aufgabe der Closure. Dort steht für die 56 Fälle `ohne-szenario` und für keinen davon `nicht-ausgefuehrt`. |
| 3 | Gates, Stempel und E2E-Läufe | Gates am Kandidaten grün, die gültigen Stempel sind committet. `make stempel-check` nennt keine offene Integrations- oder Generator-Einheit. Beide E2E-Läufe auf dem Stand für `main` sind offen zur Closure. |
| 4 | Unabhängiger Review | Erstbericht und Nachschau liegen vor. Beide Laufbelege werden für die Closure in die gemeinsame Historie aufgenommen. |
| 5 | Öffentlicher Vertrag | Entfällt. Die Änderung der Sensorbeschreibung präzisiert die bestehende Zuordnung. |
| 6 | Closure-Notiz und Lerneintrag | §7 enthält die fachliche Zuordnung samt offenen Orakeln. Laufbelege, Folgeplanung und Lerneintrag folgen an der Closure. |
| 7 | Beobachtungs-Register | Die Closure führt die Review-Befunde auf die passende Beobachtung zurück und dokumentiert den Ausgang in §7. |
| 8 | Ausgang zu §6 | Die Closure hält die Ausgänge für Zuordnungsrisiko, Kataloglücken, E2E-Läufe und erneute Matrixerzeugung fest. |
| 9 | Paarungen Anker, Folge-Slice und Register | Aufgabe der Wellen-Closure. |

Jede DoD-Zeile wurde gegen die sieben Ausschlüsse in §1 und die übernommenen Grenzen aus slice-410 und slice-429
geprüft. Der Diff deckt die geplanten Testdateien, die erzeugte Matrix, den Slice-Plan, die Beschreibung des
E2E-Berichts und die drei Unit-Stempel der Referenzanwendung ab. Das Nachtaggen der verbleibenden Unit-Kommentare trägt
slice-459. Die Verarbeitung der E2E- und Integrationsergebnisse trägt slice-432.
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)

## Fachlicher Abgleich

- `SPEC-042` h) und `SPEC-462` Nr. 6 a) tragen die beobachtete Form, Schreibweise und Verwendung gespeicherter
  Kennungen im Korrelationsfall. Die Abweisungen am Port prüfen den Fehlercode und unveränderte
  Verbindungsausleihen. `E2E-046` fordert zusätzlich die ungültigen Initialisierungswerte und das Orakel für
  Mutation, Outbox, Audit und Logs. Zusammenlesen der vier Fälle schließt diese Lücken nicht.
- `SPEC-402` Nr. 3 b), c), e) und g) tragen den gespeicherten Prüfwert zu beiden beobachteten Zeitpunkten, die
  Rollenquittungen, die Ablehnung am Fristende und den wiederholbaren Speicherfehler. Nr. 3 h) erfordert
  den Gegenfall mit abweichender Nachricht oder Prüfwert. `SPEC-428` Nr. 7 und `SPEC-429` Nr. 6 bezeichnen
  die gesetzten Zustände und Commit-Quittungen des Intakes. Den Timer selbst und die übrigen
  Lebenszyklusphasen fordert `E2E-028`.
- `SPEC-454` Nr. 3, 4 und 7 tragen die festgeschriebene Wake-Vormerkung, null Arbeit des lokalen Workers,
  Rückgabe `DONE` und die beobachtete Statusmenge. §7 grenzt die Zuordnung zur adressierten Instanz ab.
  `SPEC-491` Nr. 1 bis 3 trägt die getrennt beobachteten Rechte am Instanz- und Objektport, Filter,
  Cursor sowie unverändertes Audit. `E2E-040` enthält weitere Zustände und Rechtekombinationen.
- `SPEC-441` Nr. 2 a) bis d) trägt die direkten Inserts im selben `tx` und die Fehler- und Rollback-Probe.
  Die unmittelbare SQL-Ausnahme hat den erwarteten SQL-State, eine feste Meldung und keine weitere Ursache.
  `SPEC-236` Nr. 5, 7 und 8 trägt entsprechend den beobachteten direkten Referenzaufruf sowie Sperre und
  CAS am Siegelstand. Der fachliche Objektport und der produktive Wechsel mit `REKEY_VAULT` samt
  Konkurrenzorakeln bleiben für `PSEUDO-E2E-011`, `PSEUDO-E2E-017` und `PSEUDO-E2E-021` offen.
- `SPEC-300` Nr. 9 b) bindet das belegte Ausbleiben des Auftrags an die fehlende Zielkonfiguration im
  Mandanten. Der Worker verarbeitet null Aufträge, der Testbenutzer fehlt im konfigurierten Realm.
  Bei vorhandenem Ziel ohne freigegebene Abbildung gilt der eigene Fall nach `SPEC-408` Nr. 1.
  Die Rollen- und Gruppenprobe prüft die zugeordneten Werte und ihren Entzug nach `SPEC-119` Nr. 3 und
  `SPEC-220` Nr. 2. `GanzerWegTest` führt Audit-Orakel für die Realm-Rolle. Für `KC-E2E-003` fehlt Audit
  zum Rollen- und Gruppenfall. Für `E2E-004` fehlt der kontrollierte Effekt der idempotenten externen
  Activity in der Beispieldomäne.

## Sensorbelege

| Beleg | Ergebnis |
|---|---|
| Implementer `make -j2 gates` | `gates-18447f523.log`: Exit 0, erfolgreicher Gradle-Lauf, null Module unter der Abdeckungsuntergrenze, grüne Selbsttests der Matrix und des E2E-Berichts und gültige Stempel. `gates-passed.head` nennt exakt `18447f523dd4b3ba732f87c9d53ef6a175ad2b5d`. |
| Inhaltsnachweis | Der unabhängige Hash des sauberen Verifikations-Arbeitsbaums entspricht `gates-passed.diffsha`: `3e2cd186973a4e9d80c49f5d22a41092a51a81bd1c8c5ba0fe35831eadd99caa`. |
| Herkunft der Unit-Stempel | `spec-abdeckung-7bcde7736.log` nennt sowohl JDK 21 als auch JDK 25 als `gelaufen PASS`. Die beobachteten Eingangs-Hashes entsprechen den zwei Teststempeln in `18447f523`. Der Kopf des Abdeckungsbelegs trägt den JDK-21-Hash. |
| Eigener `make stempel-check` | Exit 0, „Selbstprobe und Stempel gueltig“. Keine Warnung für die drei Integrations- und zwei Generator-Einheiten. |
| Eigener `make spec-abdeckung` | Exit 0, null Formbefunde. Die Fallliste ist bytegleich mit der Implementer-Ablage. Die Matrix bleibt unverändert, SHA-256 `ea62ddf5cc90cb2829d8f29c789bacfa4da684a11e0eb587dd57a880a2fc5183`. |
| Eigener `make umzugsbilanz` | Exit 0, Basis `862e7e357`, 2416 Fälle auf beiden Ständen und null bilanzpflichtige Fälle. |
| Eigener `make docs-check-host` | Exit 0 mit dem gepinnten Host-Carrier für diesen Bericht. |

Die eigenen Sensoren lasen die Laufmetadaten unter `build/stempel/` und Vertragsberichte unter
`build/reports/contract-test/` als unveränderte Prüfeingänge. `make -o` übersprang die dort bereits belegten
Test-, Fixture- und Werkzeug-Vorbedingungen. Der frühere Durchstich von slice-429 stimmt bei den Fallnamen
überein. Seine Laufbelege gelten für dessen geprüften Stand.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**Merge-blockierend:** Kein neuer Verifikationsbefund am geprüften Diff. Die DoD-Punkte der Closure bleiben offen.

**Übergabe:** Nach dem letzten Merge von `main` erzeugt der Planner die Matrix erneut und belegt die Gates auf
dem gemeinsamen Stand. Er fährt `make e2e-embedded` und `make keycloak-e2e-embedded` nacheinander und schreibt
Exit 0 und Commit je Target in §7. Danach gleicht er mit `make e2e-report` alle 56 Fälle aus §7 mit den
Zuordnungsbefunden ab. Die fehlenden Orakel bekommen in §7 auflösbare Träger, deren Ziel die fehlenden
Nachweise, eine Katalog-Ergänzung oder die Einordnung vorhandener Teilfälle ausdrücklich übernimmt. Die
Closure bündelt diese Träger nach fachlichem Zuschnitt, hält die Risikoausgänge fest und verankert den
Lerneintrag. Der Slice betrifft interne Nachweisführung. Eine Validierung mit Endnutzern entfällt.
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
[ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)
