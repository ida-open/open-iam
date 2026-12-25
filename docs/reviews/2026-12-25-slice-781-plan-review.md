# Review-Report: slice-781 — 2026-12-25

**Review-Art:** Plan — gegen Spezifikation, ADR, Hard Rules und den Code.

**Gegenstand:** Plan zu slice-781 (Import von Driving Ports in Activity-Modulen abweisen), Commit `c6d3ce14f`; dazu der
Spezifikationstext zu `ARCH-NEG-19`, inzwischen auf `main` mit Commit `1e8ddf3cc`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Eingangs-Kontext:**

- SPEC-076 h) und i), SPEC-082, SPEC-279 Nr. 1, SPEC-299 Nr. 2 g), SPEC-401 Nr. 3 d), `SEC-57`
- [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md),
  [ADR-0229](../plan/adr/0229-activity-ausserhalb-der-transaktion.md)
- Pläne zu slice-297, slice-541, slice-776
- `.a-check.yml`, `architecture-fixtures.sh`, Build-Dateien des Testkits

**Nicht gefahren.** Kein Gradle-Lauf, kein Test, kein Lauf von a-check.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Ein Modul mit Kotlin und Java besteht die Prüfung, obwohl es verletzt ist. Gradle legt beide Sprachen in getrennte Klassenverzeichnisse. Eine Activity in Kotlin mit einer Hilfsklasse in Java, die einen Port nennt, liefert keinen Befund, solange die Anwendung das zweite Verzeichnis nicht selbst angibt. Der Plan nennt den zusätzlichen Ort, aber weder Plan noch Dokumentation sagen, wann er nötig ist. | SPEC-299 Nr. 2 g), „bei Bedarf mit weiteren Orten desselben Moduls“ | Plan §3, Zeile `docs/user/`, Zelle T5 | ja — T5 | Stilles Bestehen |
| F-2 | LOW | T2 lässt eine Form aus: den Port allein als Typargument, etwa ein Feld `Supplier<ObjectCommandPort>`, das nur weitergereicht wird. Er steht dann weder in einem Aufruf noch im Deskriptor, sondern allein in der Signatur. | SPEC-299 Nr. 2 g) | Plan §3, Zelle T2 | ja — Fall unten | Zustand ohne Zelle |
| F-3 | LOW | Eine Grenze fehlt: Nennt die Activity statt des Ports die Klasse, die ihn umsetzt, etwa `ObjectComponent`, meldet die Prüfung nichts. Ändernde Aufrufe weist die Sperre zur Laufzeit ab, lesende nicht. | SPEC-299 Nr. 2 g), „Grenze“ | Plan §1 | ja — Lesen | Grenze nicht genannt |
| F-4 | LOW | Die Ports aus `blf-provisioning-api` stehen in der Spezifikation, das Modul entsteht aber erst mit slice-541. Der Plan hat dafür keine Zeile. | SPEC-299 Nr. 2 g) | Plan §3, Satztabelle | ja — Suche | Satz ohne Zeile |
| F-5 | LOW | `tools/repo/architecture-fixtures.sh` fehlt in der Dateitabelle. Das Skript hält die Zahl der Beispiele fest und endet sonst mit Exit 2. | SPEC-082 | Plan §3; `architecture-fixtures.sh` · `beispiele_soll` | ja — `make architecture-fixtures` | Umfang fehlt im Plan |

## Wortlaut

**F-1, §3, Zeile `docs/user/`, Begründung ergänzen:**

> „Enthält das Modul Kotlin und Java, legt Gradle beide getrennt ab: Übergeben Sie dann auch das zweite
> Klassenverzeichnis, oder prüfen Sie das gebaute JAR. Sonst bleibt eine Verletzung dort unbemerkt.“

T5 ergänzen: Klasse „; Activity in Kotlin, Port allein in einer Java-Klasse desselben Moduls, je mit zweitem Verzeichnis
und als JAR“. Erwartung und Mutation bleiben.

**F-2, T2:** nach „allein als Feldtyp“ einfügen „, allein als Typargument eines Felds“; rote Mutation ergänzen „;
Signatur nicht gelesen“.

**F-3, §1,** dritter Punkt unter „NICHT in diesem Slice“ ergänzen:

> Ebenso keine Erkennung einer Klasse, die einen Port umsetzt, wenn die Activity allein sie nennt.

Vorschlag für `SPEC-299` Nr. 2 g), „Grenze“, zur Bestätigung durch den Architect; der Bau hängt nicht daran: „Ein
anderes Modul, das die Activity ruft, **eine Klasse, die einen Port umsetzt,** und einen zur Laufzeit gebildeten Namen
sieht er nicht.“

**F-4, Satztabelle, Zeile „Ports je Testkit“ ersetzen:**

| Satz | Ausgang |
|---|---|
| `SPEC-299` Nr. 2 g): Ports je Testkit | T3, T6; Ports aus `blf-provisioning-api`: Ausnahme, slice-541; mit dem Modul wird T6 rot, bis sie in der Liste stehen |

**F-5, §3, Dateitabelle:** in der Zeile zu `.a-check.yml` `tools/repo/architecture-fixtures.sh` ergänzen.

## Spezifikationstext

Ohne Einwand. Er deckt die Festlegungen in §1, die Bedingung „Einplanung“ in §4 ist damit erfüllt. Der Satz „Bis die
Regel zu `-19` samt Beispiel in `.a-check.yml` steht, hält sie das Review“ bleibt nach dem Bau richtig.

## Negativbefunde

| Geprüft | Ergebnis |
|---|---|
| T7 mit a-check | ausdrückbar: Das Muster zu `ProcessStepPort` hat dieselbe Form, Zonen und Behandlung von Kommentaren |
| Erlaubte Orte | decken die Stellen, an denen slice-297 `ProcessActivity` nennt |
| E2E-Activity im selben Modul wie die Driving Ports | kein Hauptquellsatz; die Regel trifft sie nicht |
| Regel zu Reflection (`ARCH-NEG-43`) | das Testkit liegt in der Zone |
| Lesen von Klassendateien für JDK 21 und 25 ohne neue Abhängigkeit | machbar; allein Konstantenpool, Deskriptoren und Signaturen sind nötig |
| T4 | verhindert ein Bestehen ohne gelesene Klasse |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 4 |
| INFO | 0 |

**Finding-Klassen:** Stilles Bestehen (1) · Zustand ohne Zelle (1) · Grenze nicht genannt (1) · Satz ohne Zeile (1) ·
Umfang fehlt im Plan (1)

## Verdikt

**Baubar nach slice-297 und slice-776**, sobald der Wortlaut eingearbeitet ist. Eine Nachschau ist nicht nötig.

**Übergabe:** Der Planner arbeitet den Wortlaut ein.
