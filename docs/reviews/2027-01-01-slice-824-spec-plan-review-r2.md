# Review-Report: slice-824, Nachschau — 2027-01-01

**Review-Art:** Plan, gemeinsam mit dem Spezifikationstext vor dem Bau; Nachschau zu F-1 bis F-8.

**Gegenstand:** `7c32d6652..9cc9f7143` auf dem Zweig `slice-824`: `9cf868255` (Übernahme von `main`), `39e3a6935`
(Spezifikation), `6a1ef891b` (Plan), `9cc9f7143` (Folgepläne, Welle 016). Code liegt noch nicht vor.

**Skill:** `.harness/skills/reviewer.md` @ Version 18
**Modell:** claude-opus-5-6 · **Datum:** 2027-01-01

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> `slice-<Kennung>` statt seines Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- Erster Bericht vom selben Tag zu slice-824, Plan von slice-824
- `SPEC-087`, `SPEC-678`, `SPEC-682` Nr. 2;
  [ADR-0238](../plan/adr/0238-connector-nennt-was-leer-unbeschraenkt-wirkt.md),
  [ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md)
- [`LH-FA-62`](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung), `AGENTS.md`
- Code: `ContractCases.kt` und `ContractReport.kt` in `blf-testing`

Gelesen, nicht gebaut; keine Mutation lief.

---

## Stand der Befunde aus dem ersten Lauf

| Befund | Stand |
|---|---|
| F-1 | geschlossen: c), d) und C-12 stimmen mit der ADR überein, samt Mutation |
| F-2 | geschlossen: eigene Datei im Paket `blf.api.decision` |
| F-3 | geschlossen: Die Garantien stehen auf `NONE`, auch wenn der Deskriptor mehr angibt; C-7 führt die Übernahme aus dem Deskriptor als Mutation, slice-674 setzt die belegten Werte |
| F-4 | geschlossen; Rest in R-1 |
| F-5 | geschlossen; Rest in R-2 |
| F-6 | geschlossen |
| F-7 | geschlossen; Rest in R-3 |
| F-8 | geschlossen: `main` ist übernommen, die Links lösen auf |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| R-1 | LOW | Das Verbot in f) gilt für jede Meldung, die Aufzählung und C-22 nennen aber nicht jeden Weg, auf dem `ContractCases.kt` heute einen Ausnahmetext übernimmt: Fabrik des Aufbaus, Schließen des Aufbaus, `java.lang.Error` am Ausfallaufruf und eine `ContractViolation` aus einem Mittel des Aufrufers, deren Text `describe` unverändert übernimmt. Den Grund einer Zeile in `teil` schreibt der Aufrufer selbst. | `SPEC-682` Nr. 2 f) | `spec/specification.md` · „auch für eine unerwartete Ausnahme und eine aus“; Plan §3, C-22 | nein | Prüfumfang kleiner als die Zusage |
| R-2 | LOW | slice-716 nennt slice-824 als Träger aller Typen; `BindingTimeouts` und `ConnectorBinding` legt slice-541 an. slice-541 §2 verweist auf D-1 bis D-3, es gibt jetzt D-4. | Maintainability | slice-716 · „Die Typen legt slice-824 an“; slice-541 · „(D-1 bis D-3)“ | nein | Zuständigkeit nach Abspaltung nicht überall nachgezogen |
| R-3 | LOW | Die Tabelle der Ausnahmen nennt `java.lang.Error` allein am Ausfallaufruf. An jedem anderen Aufruf ergibt er heute `FAIL`; `SPEC-087` sagt es nicht ausdrücklich. | `SPEC-087` | Plan §3 · „`java.lang.Error` an einem Aufruf mit ausgelöstem Ausfall“ | nein | Weg ohne Regel am Rand |

## Korrekturvorschläge

- **R-1:** In f) „auch für eine unerwartete Ausnahme und eine aus einem Mittel des Aufrufers“ ersetzen durch „auch für
  eine unerwartete Ausnahme, einen `java.lang.Error` und eine Ausnahme aus der Fabrik, einem Mittel des Aufrufers oder
  dem Schließen des Aufbaus“. In C-22 dieselben Wege nennen, dazu eine `ContractViolation` aus einem Mittel. In D-4
  ergänzen: „Auch ein Grund, den der Aufrufer angibt, nennt keinen Wert.“
- **R-2:** In slice-716: „Die Typen des Connectors legt slice-824 an, `BindingTimeouts` slice-541.“ In slice-541 „D-1
  bis D-4“.
- **R-3:** Zeile ergänzen:
  „`java.lang.Error` an jedem anderen Aufruf · kein eigener Satz, wie bei allen Ports · `FAIL`“.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Geheimnisse über Klassenname und Stack-Eintrag | geprüft, ohne Befund: Klasse, Methode und Zeile stehen bei der Übersetzung fest; Texte der Ursachen sind ausgeschlossen |
| JSON, JUnit und `assertPassed` | geprüft, ohne Befund außer R-1: `toJson` trägt `teil`, die beiden anderen die Meldung; C-22 sucht in allen dreien |
| Reichweite der Ausnahme | geprüft, ohne Befund: `SPEC-087` nennt allein `PTC-CT-*`, die Gegenprobe in C-22 hält die Meldung bei einem anderen Port |
| Angenommene ADRs | geprüft, ohne Befund: Suche nach „Klassennamen“ und „Meldung der Ausnahme“ sowie `SPEC-087` mit „Meldung“ oder „Detail“ in `docs/plan/adr/`; keine legt den Text der Meldung fest |
| 34 Folgepläne | geprüft, ohne Befund außer R-2: Der ganze Diff ändert allein den Träger von Pfaden und Typen, keinen Trigger und keine Freigabe; Stichprobe der Typen an slice-675, 684, 687, 693, 733, 734 und 778 |
| Welle 016 | geprüft, ohne Befund: nur die Zeilen von slice-824 und slice-541 |
| Startbedingung zu den Arbeitsbäumen | geprüft, ohne Befund: „in höchstens drei anderen Arbeitsbäumen wird gearbeitet“ entspricht der Vorgabe von vier; mit slice-568, 574 und einem weiteren ist sie erfüllt |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 3 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Prüfumfang kleiner als die Zusage · Zuständigkeit nach Abspaltung nicht überall
nachgezogen · Weg ohne Regel am Rand

Die ersten beiden Klassen standen schon im ersten Bericht. Die Vorschläge zu R-1 und R-2 decken die gelesenen Stellen
vollständig ab.

## Verdikt

**Merge-blockierend:** nein. R-1 bis R-3 gehen mit dem Wortlaut oben beim Start oder im Bau ein.

**Startreife:** ja. Eine weitere Nachschau ist nicht nötig; das Code-Review hält C-22 gegen die Wege aus R-1.

**Übergabe:** Die Findings gehen an den Implementer, die Klassen in die Closure §7. Der Report ersetzt keine
Verifikation.
