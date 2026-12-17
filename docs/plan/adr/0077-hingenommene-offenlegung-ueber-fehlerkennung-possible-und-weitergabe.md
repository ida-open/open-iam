# ADR-0077: Hingenommene Offenlegung über Fehlerkennung der Policy, `POSSIBLE` und die Weitergabe von Berichten

**Status:** Proposed

**Datum:** 2026-12-03

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[`LH-FA-51`](../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen),
[`LH-FA-43`](../../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte),
[`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[`LH-FA-36`](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[`LH-QA-07`](../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation),
[ADR-0044](0044-vertrag-des-policy-ports.md)

**Schärft:** [`ARC-080`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-082`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-084`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel),
[`SPEC-113`](../../../spec/specification.md#spec-113--stride-risikoregister),
[`SPEC-126`](../../../spec/specification.md#spec-126--zugriffsentscheidung-und-geschützte-attribute),
[`SPEC-313`](../../../spec/specification.md#spec-313--berechtigungsberichte),
[`SPEC-387`](../../../spec/specification.md#spec-387--berechtigungsabfragen)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR) und §Bedrohung, Grenze, Ausgang.

---

## Kontext

Drei Bedrohungen an den Grenzen der Driving Ports haben keinen Ausgang; diese ADR nimmt sie hin. Grenze ist je Zeile die
Komponente aus `Schärft:`.

- **Fehlerkennung der Policy (`THR-048`).** Kann die Policy für ein Objekt nicht entscheiden (`FAILED`), antwortet das
  Framework mit `POLICY_UNAVAILABLE` bzw. `POLICY_LIMIT_EXCEEDED`, auch wenn der Aufrufer das Objekt nicht lesen darf
  ([`SPEC-126`](../../../spec/specification.md#spec-126--zugriffsentscheidung-und-geschützte-attribute)). Ein nicht
  vorhandenes Objekt entscheidet die Policy auf Typebene. Bei diesen Codes unterscheidet der Code ein vorhandenes von
  einem nicht vorhandenen Objekt; die Antwortzeit gleicht das Framework nicht an.
- **`POSSIBLE` (`THR-048`).** Über eine andere Identität bleiben Regeln unberücksichtigt, die den Aufruf lesen; das
  Ergebnis ist `POSSIBLE` mit `complete` falsch und `unconsidered`, keine Erlaubnis
  ([`SPEC-387`](../../../spec/specification.md#spec-387--berechtigungsabfragen) Nr. 2). Ein Aufrufer, der `complete`
  übergeht, liest es als Erlaubnis.
- **Weitergabe eines Berichts (`THR-035`).** Ein Principal mit `access.report.read` ruft einen Bericht oder Export ab
  und gibt ihn weiter ([`SPEC-313`](../../../spec/specification.md#spec-313--berechtigungsberichte)).

[`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) verlangt bei einer Grenze oder einer nicht
auswertbaren Policy „eine eigene Fehlerkennung“,
[`LH-FA-51`](../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) b) und c) verlangen sie in Stapel und Liste.
Die Gleichheit mit einem nicht vorhandenen Objekt verlangt
[`LH-QA-07`](../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) für Objekte eines anderen Mandanten
([`LH-FA-36`](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c)); sie bleiben von
dieser ADR unberührt. Der letzte Satz von
[`LH-FA-51`](../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) g) lässt eine Abfrage zu einem nicht lesbaren
Objekt wie eine zu einem nicht vorhandenen Ziel verhalten, ohne Mandantengrenze; ob er die Fehlerkennung der Policy
meint, liegt als Klarstellung beim Operator. Bis zu seiner Antwort trägt diese ADR die Gleichheit nur über die
Mandantengrenze.

Annahmen, die die Entscheidung tragen: Der Aufrufer ist authentisiert und gehört dem Mandanten; `FAILED` entsteht aus
einem Ausfall oder aus einer Grenze der Auswertung (`POLICY_LIMIT_EXCEEDED` aus Tiefe und Aufwand,
[`SPEC-385`](../../../spec/specification.md#spec-385--auswertung-der-ausgelieferten-policy) Nr. 5 und 6). Ein Principal
mit Schreibrecht an einer Hierarchie kann die Grenze beeinflussen; die ADR nimmt das hin, solange er sie nicht gezielt
an einem Objekt seiner Wahl auslöst. Ein Bericht trägt weder Begründungen noch Klartext pseudonymisierter Attribute.

## Entscheidung

Wir wählen **hinzunehmen, was die Zusagen des Lastenhefts schon tragen, und es in Spezifikation und Pflichtfall
festzuschreiben**: Die Fehlerkennungen der Policy sind unterscheidbar, `POSSIBLE` bleibt ein eigener Wert ohne
Erlaubnis, und die Weitergabe nach berechtigtem Abruf prüft das Framework nicht.

**Hingenommene Bedrohungen.**

| Bedrohung | Grenze | Warum tragbar | Erneut prüfen, wenn |
|---|---|---|---|
| `POLICY_UNAVAILABLE`, `POLICY_LIMIT_EXCEEDED` und die Antwortzeit zeigen, dass ein Objekt vorhanden ist, auch eines, das der Aufrufer nicht lesen darf (`THR-048`) | `ARC-082` | Die Aussage ist ein Bit (vorhanden), ohne Wert, Kennung eines anderen oder Regel; das Lastenheft verlangt die eigene Fehlerkennung, und ohne sie ließe sich ein Ausfall nicht von einer Verweigerung trennen; Objekte anderer Mandanten bleiben ausgenommen | ein Principal die Grenze gezielt für ein Objekt seiner Wahl auslösen kann, ohne dass ein Ausfall vorliegt (Messgröße: ein Fall), oder das Lastenheft die Gleichheit auch im Mandanten verlangt |
| `POSSIBLE` wird als Erlaubnis gelesen, wenn ein Aufrufer `complete` übergeht (`THR-048`) | `ARC-084` | Das Ergebnis ist nie `ALLOW`, trägt `complete` falsch und nennt `unconsidered`; die Fehllesung liegt im Code des Aufrufers, den das Framework nicht prüft; die Anwenderdokumentation nennt die Pflicht | ein Fall im Bestand, in dem eine Erlaubnis aus `POSSIBLE` folgte (Messgröße: ein Fall), oder das Ergebnis einen zweiten Wert ohne Erlaubnis erhält |
| Ein berechtigter Abrufer gibt einen Bericht oder Export weiter (`THR-035`) | `ARC-080` | Wer lesen darf, kann die Daten weitergeben; das Framework sieht nach dem Abruf nichts mehr. Es begrenzt, was weitergegeben werden kann: Daten des Mandanten, Pseudonyme statt Klartext, keine Begründungen; Aussteller und Kennung eines Principals, die auch eine E-Mail-Adresse sein kann, stehen nur im Export eines Aufrufers mit Leserecht auf die Zuordnungen, und eine weitere Identität der Person nur mit Leserecht auf ihren Bericht | das Lastenheft einen Nachweis des Abrufs oder eine Kennzeichnung des Exports verlangt, ein Bericht ein Feld mit Begründung oder Klartext erhält, oder ein Bericht Principals ohne Leserecht auf die Zuordnungen nennt |

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nichts festschreiben | Kein Aufwand | Der Ausgang bleibt offen, `SPEC-126` widerspricht sich (`nie ein anderer Code` und `unterscheidbar`), und der nächste Lauf liest die Lücke als neu |
| B — Fehlerkennung der Policy wie `ACCESS_DENIED` beantworten; jeden Abruf eines Berichts im Audit festhalten | Schließt den Existenz-Kanal; macht die Weitergabe zurechenbar | Widerspricht [`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und verdeckt Ausfälle; ein Audit je Lesen belastet die Kette (Lesen ist keine Änderung, `SPEC-313` Nr. 6) und bräuchte eine Änderung des Lastenhefts |
| **C — Hinnehmen und festschreiben** | Keine Änderung des Lastenhefts; Ausfälle bleiben diagnostizierbar; jede Zeile hat Trigger und Pflichtfall | Ein Bit über das Vorhandensein bleibt; die Weitergabe bleibt Sache des Betreibers und der Berechtigten |

## Konsequenzen

- Positiv: Kein neuer Weg im Code; der Ausgang steht in `SPEC-113`, der Pflichtfall in `SEC-48`.
- Negativ: Wer `POLICY_*` auslösen kann, erfährt, dass ein Objekt vorhanden ist; die Antwortzeit gleicht das Framework
  nicht an.
- Folgepflicht: Die Anwenderdokumentation nennt, dass nur `ALLOW` erlaubt und dass `access.report.read` und der Export
  wie die Daten selbst zu schützen sind.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Security-Negativtests | `SEC-48` (e): `FAILED` für ein nicht lesbares Objekt endet mit `POLICY_*`, ohne Wert und Regelkennung ([`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |
| Policy-E2E | `POL-E2E-022`: abwesende Identität liefert `POSSIBLE` statt `ALLOW`, mit `unconsidered` ([`SPEC-387`](../../../spec/specification.md#spec-387--berechtigungsabfragen)) | `make e2e-embedded`, `make e2e-distributed` |
| Security-Negativtests | `SEC-34`: Bericht und Export ohne Berechtigung und über die Mandantengrenze, ohne Canary | `make security-negative-test` |

Die Weitergabe nach berechtigtem Abruf hat keinen Test; sie liegt außerhalb dessen, was das Framework beobachtet.

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn eine Bedingung der Spalte „Erneut prüfen, wenn“ der Tabelle eintritt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-03 | Proposed | [`slice-008`](../planning/done/slice-008-offenlegung-und-erschoepfung.md) |
