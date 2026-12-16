# Review-Report: Slice 481 — 2026-12-16

**Review-Art:** Code und Sensorbeschreibungen gegen Slice-Plan, Entscheidungen und Konventionen.

**Gegenstand:** `slice-481`, Diff `3ec2da7dd..05574d79a`.
Geprüfter Quellcommit `05574d79aca87213129f3c6a39c4a4aa3ed4326a`.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 · <!-- d-check:ignore (Repo-spezifischer Skill-Pfad) -->
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-16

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

- `slice-481` §1 und §3, `wave-011-testabdeckung`, `AGENTS.md` §3, §4 und §6.
- [LH-FA-07](../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich) Happy und Negative,
  [SPEC-255](../../spec/specification.md#spec-255--snapshot-ableitung-version-und-vergleich) Nr. 2 bis 5,
  `SPEC-256`, `SPEC-542` Anm. 10 und `SPEC-545`. Typregistratur und Startgrenze nach `ARC-001` und `ARC-103`.
- [ADR-0002](../plan/adr/0002-code-first-objektmodell.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- Referenz- und Schemabestand aus den Reviews zu Slice 470, 471, 473, 477 und 479.
  Beide neuen Prüffälle ergänzen die bereits belegten Boundary-Kriterien.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | LOW | Die Sensorbeschreibung schreibt dem öffentlichen Schemaport auch den vollständigen kompatiblen Vergleich zu. Der Port liefert die Snapshots. Die Vergleichsfunktion und die Assertion beobachten den vollständigen Felddiff auf diesen Eingaben. | `AGENTS.md` §4 und §3.7 | `harness/sensors/durchstich.md` · „der öffentliche Schemaport identische Versionen für dieselben Typen und den vollständigen kompatiblen Vergleich“ | ja · Abgleich der Portsignatur mit `SnapshotComparator.compare` im Happy-Fall | Sensor nennt abweichenden Prüfträger |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Drei deklarative Typstände | Geprüft, ohne Befund. Alle Typen haben dieselbe eigene Kennung. V1 führt `label`, V2 ergänzt `hint: String?`, und V3 führt `hint: String` als Pflichtfeld. Pro Start entsteht aus der jeweiligen Deklaration eine eigene Registry. Die Fixture nutzt ein typisches Projektobjekt und bleibt außerhalb der Identity- und Account-Profile. |
| Start, Mandant und Schemaport | Geprüft, ohne Befund. Die Probe installiert das alte Schema einmal je Datenbank und legt einen aktiven Testmandanten an. Der Start über die reguläre `Basiskomposition` setzt den Initialisierungszustand. Der gebundene Schemaport liest erst danach aus der Registry. Der Aufrufer trägt das konfigurierte `schema.read`-Grant und den zugehörigen Mandantenkontext. Die drei Happy-Starts verwenden dieselbe URL. |
| Happy · Version, Bytes und Diff | Geprüft, ohne Befund. Der zweite V1-Start liefert dieselbe Version und dieselben kanonischen Bytes. Der Vergleich meldet `COMPATIBLE` mit leerer Liste. V2 liefert eine andere Version. Der Sollbericht umfasst genau den kompatiblen Zusatz des nullbaren Felds `hint` an diesem Typ. Die kanonischen Bytes von V1 und V2 werden nach dem Vergleich erneut gelesen. |
| Negative · Katalog, Altobjekt und Historie | Geprüft, ohne Befund. Der dritte Stand liefert nach Start eine andere Version mit dem neuen Pflichtfeld und dem exakt erwarteten inkompatiblen Felddiff. Vor und nach diesem Start vergleicht der Fall die Spaltenprojektion, Constraints und Indizes des öffentlichen Schemas sowie die physischen Zeilen der beiden betroffenen Tabellen. Der separat an V1 gebundene PostgreSQL-Store liest in beiden Zuständen das alte Objekt in Fassung 2 und die Historie mit beiden Fassungen. Die Erwartungen für Zahl der Zeilen und die vorhandene V1-Spalte geben dem Zustandsvergleich einen unabhängigen Ausgang. |
| Tag-Reichweite | Geprüft, ohne Befund. `Happy` und `Negative` bezeichnen die jeweiligen Prüffälle. Die beiden Fälle bilden eine Ergänzung am eingebetteten Startpfad. `E2E-030` und der Lebenszyklusport nach SPEC-428 bleiben außerhalb ihrer Zuordnung. Der Slice-Plan begrenzt den Schnitt auf die beiden geprüften Kriterien. |
| Pfade und harte Regeln | Geprüft, ohne Befund. Der Diff betrifft eine Durchstich-Testdatei und die beiden Sensorbeschreibungen. Produktquellen, Schema der Anwendung, Konfiguration, Gate-Schwellen und Abhängigkeiten bleiben bytegleich. Die neue Testquelle unter `referenzanwendung/` löst die beiden bestehenden E2E-Targets zur Closure aus. |
| Gegenproben auf Planebene | Geprüft, ohne Befund. Ein Neustart mit der anderen gültigen Registry ändert die gelesene Version. Ein gewöhnlicher zusätzlicher Schreibschritt allein im synthetischen Altbestand ändert den physischen Vorher-/Nachher-Befund. Die Varianten betreffen tatsächliche Eingaben und Datenzustände. Die beobachteten roten Läufe belegt die Verifikation. |

## Gelesene Laufbelege

- Der reguläre Vertrags- und Integrationsabgleich auf `05574d79a` endete um 20:10:07 MEZ mit Exit 0.
  Die Ausgabe nennt 558 bestandene Vertragsfälle und fünf grüne Integrations- und Generator-Einheiten.
- Matrix und Stempelprüfung endeten auf `05574d79a` um 20:10:39 MEZ mit Exit 0. Die Matrix meldet 488
  Festlegungen ohne zugeordneten Fall und 0 Befunde. Die eingebetteten JUnit-Läufe belegen den Fallausgang.

## Summary

| Kategorie | Anzahl |
|---|---:|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Sensor nennt abweichenden Prüfträger.

## Verdikt

**Merge-blockierend:** nein im statischen Quellreview. F-1 betrifft den Prüfträger in der
Sensorbeschreibung. Die Assertions lösen beide fachlich mit der jeweils zuständigen Schnittstelle ein.

**Übergabe:** Der Implementer erhält F-1. Die Closure verankert die beiden lokalen Fälle ohne vollständige
Katalogzuordnung mit ihren Namen und JUnit-Belegen. Die Verifikation prüft die tatsächlichen Laufbelege separat.

## Nachreview des Fixture-Eingangs

Geprüfter Korrekturcommit `58daaa8997c764bffaf19d6fb167b20fe36bec1b`.
Lieferstand `dadc3b1b01ea855d9cce694ffa7bb85ae721ebad` ergänzt ausschließlich drei vom Lauf erzeugte
Unit-Stempeldateien. `git diff --check` meldete für den Korrekturbereich keinen Befund.

| ID | Kategorie | Befund am ursprünglichen Stand | Quelle | Pfad | Verifizierbar | Klasse | Ausgang |
|---|---|---|---|---|---|---|---|
| F-2 | MEDIUM | Die gemeinsame Fixture übergab als Korrelationskennung das Token `schema-restart`. Die Basiskomposition dieser Probe nutzt die UUID-Standardform. Beide Fälle endeten am Schemaport wegen `SCHEMA_VALIDATION_FAILED`, bevor sie ihre Orakel erreichten. | SPEC-042 h), SPEC-494 und Slice 481 §3 | `SchemaRestartDurchstichTest.kt` · `correlationId = "schema-restart"` auf `05574d79a` | ja · archivierte JUnit-XML der beiden Fälle im ersten Lauf mit `make e2e-embedded` | Pflichtfall-Aufbau nicht herstellbar | Die Code-Korrektur ist statisch bestätigt. Der Neulauf belegt den Fallausgang. |

Der neue Aufrufer verwendet `UUID.randomUUID().toString()`, deren Ausgabe zur Standardform in
`CorrelationIdForm` passt. Die Kennung dient hier der Kontextprüfung. Typregistrierung, Fachwerte,
Snapshots, Katalogabfragen, Vergleichsorakel und beide Tags bleiben im Korrekturdiff bytegleich.
Das fachliche Urteil zum Inhalt trägt auf dem korrigierten Stand. Der E2E-Neulauf ist zum Zeitpunkt
der Nachschau in Arbeit. Der Sensor-Wortlaut F-1 war außerhalb dieses Korrekturdiffs.

## Abschluss der Befunde

F-1 ist durch `b439b059a` in der Sensorbeschreibung behoben.
F-2 ist durch `58daaa899` behoben. Beide Fälle bestanden auf `dadc3b1b0`.
