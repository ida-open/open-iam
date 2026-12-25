# Verifikations-Report: slice-742 — Code-Beispiele in der Anleitung zur Komposition — 2026-12-25

**Review-Art:** Verifikation — Stand gegen DoD, Plan, Spezifikation und Entscheidungen
(`v7.0.0` · `regelwerk/modul-11-verification.md`).

**Gegenstand:** `slice-742`, Zweig `slice-742`, Stand `4b6eed880`. Der Zweig enthält `slice-296` (`cdc50b01c`), das noch
nicht auf `main` liegt; geprüft ist allein der eigene Anteil dagegen.

**Skill:** Rolle Verifier, ohne eigene Skill-Datei · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als Tag und Pfad in Inline-Code statt als Link. Ein `pfad`-Feld auf den **geprüften Gegenstand** ist
> davon nicht betroffen.

**Eingangs-Kontext:**

- Plan von `slice-742` und Code-Review vom selben Tag; die Nachschau lief zugleich und ist nicht gelesen
- SPEC-101, SPEC-354, SPEC-428, SPEC-513, SPEC-542 Anm. 10 Nr. 5 bis 7
- [LH-QA-31](../../spec/lastenheft.md#lh-qa-31--usability-einstieg-und-fehlermeldungen),
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung)
- [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)
- `harness/conventions.md` §Kritikalität von DoD-Punkten

---

## Kritikalität

Der Slice ändert keinen produktiven Code. **Sicherheitskritisch** sind trotzdem die Stellen, die ein Anwender
abschreibt: Rechte und `installationId` in B1, die Trennung der Mandanten in B3 und der Handelnde in B7, dazu die
Aussagen der Anleitung zu Mandanten, Ausstellern und Schlüsseln.

## DoD

| Punkt | Verdikt | Beleg |
|---|---|---|
| Beispiele | erfüllt | sieben Aufgaben, übersetzt und ausgeführt; B1 bis B7 grün und rot unter ihren Mutationen |
| Anleitung | erfüllt bis auf V-1 | acht Ausschnitte wörtlich, Link jeweils davor, Überschriften unverändert; eine Aussage zur Sicherheit fehlt |
| Satztabelle, jede Zelle rot | erfüllt | Tabelle unten |
| `@spec` und Matrix | erfüllt | in der Kopie neu erzeugt, bytegleich, 0 Befunde |
| `make stempel-check` ohne ungültige Integrations- oder Generator-Einheit | erfüllt | selbst gerechnet, ohne Docker |
| E2E an der Closure | offen | Auslöser: Dateien unter `referenzanwendung/`; beide Targets sind nötig |
| `make gates` | erfüllt auf `4b6eed880` | der Nachweis nennt diesen Commit; auf `main` offen |
| Review | erfüllt | F-1 bis F-8 sind im Stand eingearbeitet; die Nachschau steht aus |
| Closure-Notiz, Register, Risiken | offen | §6 und §7 „bei der Closure“ |
| Drei Paarungen | offen | Sache der Wellen-Closure |

Keine Zeile der DoD sagt zu, was §1 ausschließt.

## Zellen

| Zelle | Eigene Mutationen am Beispiel | Ergebnis |
|---|---|---|
| B1 | `installationId` der Vorlage; Rechte der Vorlage; Typregister, Ablage, Suchschlüssel, Auditschlüssel bzw. Restore-Angabe nicht übergeben; Länge der Korrelationskennung fehlt bzw. 63 | alle neun rot |
| B2 | Provider nennt die Klasse nicht; ohne `@Unique`; ohne `max = 1` | alle rot |
| B3 | unbekannte Referenz liefert einen Wert; fremder Mandant sieht die Schlüsselkennung bzw. erhält den MAC | alle rot |
| B4 | erwartete Version falsch; neue `commandId` bei der Wiederholung | beide rot |
| B5 | je Worker nicht gestartet bzw. nicht geschlossen | alle vier rot |
| B6 | Status, Korrelationskennung bzw. Cursor nicht übergeben | alle drei rot |
| B7 | andere `targetId`; Übergabe ohne Handelnden | beide rot |

26 Mutationen, je einzeln, alle rot am Fall ihrer Zelle; ohne Mutation grün. `installationId` und Rechte ohne
Voreinstellung halten also: Setzt das Beispiel die Werte der Vorlage ein, nennt die Audit-Kette die falsche Kennung,
bzw. gelingt eine Anlage ohne zugeteilte Rechte. Das fehlende Typregister färbt B1 rot, weil der Tabellenbestand die
Abfrage nicht kennt, nicht an einer eigenen Aussage; das genügt.

## Ausschnitt gegen Quelle

Ein Skript hat jeden Block der Anleitung mit der davor verlinkten Datei verglichen, ohne gemeinsame Einrückung. Alle
acht Ausschnitte aus Quelldateien stehen dort zusammenhängend und wörtlich, der längste hat 25 Zeilen. Der neunte Block
ist die Liste der Abhängigkeiten und stand schon vorher dort.

## Aussagen der Anleitung

Jede gestrichene Zeile ist gegen die neue Fassung gehalten. Aussagen zu Mandantenbindung, Ausstellern, Mindestlänge,
Verbrauchern, Initialisierung, Restore und Neuberechnung stehen weiter da, meist als Tabellenzeile. Die früher einzeln
genannten Verstöße der OIDC-Konfiguration ergeben sich vollständig aus den Spalten „Pflicht“ und „Wert“ und dem Satz
darunter. Es fehlen V-1 und V-2.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | LOW | Der Satz „auch die Verwaltung der Mandanten gibt keinen Zugriff auf ihre Daten“ ist gestrichen und steht in keiner Anleitung mehr. Der Verweis auf „Mandanten verwalten“ trägt ihn nicht: Dort heißt es nur, dass es keinen Benutzer mit Datenzugriff über alle Mandanten gibt | DoD „keine Aussage … geht verloren“; [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) | `docs/user/komposition.md` · „Über Mandantengrenzen“ | nein — Lesart | Aussage beim Kürzen verloren |
| V-2 | INFO | Dass der PostgreSQL-Adapter bestehende Vermerke nach der Umstellung weiter liest, sagt der gekürzte Absatz nicht mehr ausdrücklich | wie V-1 | `docs/user/komposition.md` · „Datum, Datum/Uhrzeit, Dezimalwerte und Listen in Vermerken“ | nein — Lesart | Aussage beim Kürzen verloren |

**Vorschlag zu V-1**, an den Absatz „Über Mandantengrenzen“ anhängen: „Auch wer Mandanten verwaltet, erhält damit keinen
Zugriff auf ihre Daten.“

**Vorschlag zu V-2:** „der PostgreSQL-Adapter hat es, ohne Schemaänderung, und liest vorhandene Vermerke weiter.“

Beides ist Text und braucht keine neue Verifikation.

## Plan gegen Code

- Alle Dateien aus §3 sind geändert, der eigene Anteil enthält keinen Hauptcode. `umzugsbilanz` endet mit 0 Befunden.
- Der Verweis auf `GanzerWegTest.kt` aus „Ansatz“ und Satztabelle ist nach F-6 des Reviews durch einen Satz zu
  `runOnce` und `lastFailure` ersetzt. Der Satz stimmt mit dem Code überein; der Plan nennt an beiden Stellen noch den
  Verweis. Bei der Closure nachziehen.

## Selbst gefahren

Wegwerfkopie von `4b6eed880`, danach gelöscht. Mutationen umschaltbar in der Kopie, ein Build, JDK 21: `BeispieleTest`,
dazu gegen ein eigenes PostgreSQL allein die beiden Fälle zu B5 und B6. Eigene Container und Volumes sind entfernt; ein
fremder Lauf war dabei nicht aktiv. `make test`, `make gates` und die E2E-Targets liefen hier nicht; die beiden Fälle
ersetzen sie nicht.

## Verdikt

**Bestätigt, nicht blockierend.** Beide Liefer-Punkte sind gebaut und belegt; V-1 gehört vor der Closure in den Text.

## Ausstehend für die Closure

1. `slice-296` liegt vorher auf `main`; sein Anteil ist in diesem Zweig schon enthalten.
2. V-1 und V-2 einarbeiten, den Plan zu `GanzerWegTest.kt` nachziehen, Ergebnis der Nachschau übernehmen.
3. Beide E2E-Targets nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit.
4. Nach dem letzten Merge Matrix und Stempel prüfen, dann `make gates` auf `main`.
5. §7 mit Lerneintrag und Register, Ausgänge der zwei Risiken aus §6; dieser Report unter `docs/reviews/`.
