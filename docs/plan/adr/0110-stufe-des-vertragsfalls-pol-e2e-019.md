# ADR-0110: Stufe des Vertragsfalls `POL-E2E-019` in den Fitness Functions der Autorisierung

**Status:** Accepted

**Datum:** 2026-12-12

**Autor:** Claude (Architect)

**Supersedes:** [ADR-0043](0043-eigene-autorisierung-mit-ausgelieferter-policy.md) und
[ADR-0044](0044-vertrag-des-policy-ports.md), je allein in der Zeile „Autorisierungs-E2E“ ihrer Fitness Function und
dort allein in der Nennung von `POL-E2E-019`: Der Fall läuft nicht hinter `make authz-e2e-embedded` und
`make authz-e2e-distributed`, sondern als Vertragsfall in `make test` (Nr. 1 unten). Alles Übrige beider ADRs gilt
fort, auch die übrigen Fälle derselben Zeilen.

**Bezug:**
[`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) (Negative „Vertrag des Ports“),
[`LH-QA-40`](../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung),
[`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[ADR-0102](0102-teststufen-unit-integration-e2e.md) (Nr. 1, Fitness Function „Abdeckungsmatrix“),
[ADR-0092](0092-testkit-der-iam-ports-als-eigenes-modul.md),
[ADR-0094](0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md);
[ADR-0043](0043-eigene-autorisierung-mit-ausgelieferter-policy.md),
[ADR-0044](0044-vertrag-des-policy-ports.md) — teilweise abgelöst, siehe `Supersedes`

**Schärft:**
[`SPEC-399`](../../../spec/specification.md#spec-399--autorisierung-e2e-szenarien-messung-und-gates) (Einleitung und
Zeile `POL-E2E-019`). Die Präzisierung folgt aus
[`SPEC-542`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 10 Nr. 1 d) und landet mit
dieser ADR.

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

[`SPEC-399`](../../../spec/specification.md#spec-399--autorisierung-e2e-szenarien-messung-und-gates) führte
`POL-E2E-019` als E2E-Szenario: Vertragsfälle gegen eine eigene Umsetzung der Policy, die eine nicht aktive Identität
zulässt; Orakel `POL-CT-05` schlägt fehl (`OWN-ADAPTER-04`, `SPEC-299` Nr. 5). Das ist das Kriterium „Negative
(Vertrag des Ports)“ von [`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell); sein „Wenn“ ist
„die Vertragsfälle des Testkits laufen“.

Am Code ist der Fall der Beispiel-Umsetzung `BeispielPolicy` im Verbraucher-Testprojekt von `blf-testing`
(`blf/testing/blf-testing/verbraucher/`), einmal vertragskonform, einmal mit `acceptInactive`. Der Lauf verlangt alle
Fälle `POL-CT` ohne `POL-CT-06` grün und mit der Abweichung genau `POL-CT-05` rot, und der Test-Task von
`blf-testing` prüft das Ergebnis `OWN-ADAPTER-04 POL-CT-05` (`ContractGateTest`). Er bindet keine Komposition, keine
Datenhaltung und keine Testumgebung. Im E2E-Quellsatz der Referenzanwendung liegt kein Fall dazu.

[ADR-0102](0102-teststufen-unit-integration-e2e.md) Nr. 1 ordnet jeden Test der Stufe seiner Bindung zu, nicht seinem
Namen; `SPEC-542` Anm. 10 Nr. 1 d) nennt `OWN-ADAPTER` ausdrücklich Unit, und ein E2E-Target fährt allein Fälle
seiner Stufe. Die Fitness Functions von [ADR-0043](0043-eigene-autorisierung-mit-ausgelieferter-policy.md) und
[ADR-0044](0044-vertrag-des-policy-ports.md) nennen `POL-E2E-019` dagegen in der Zeile „Autorisierungs-E2E“ mit
`make authz-e2e-embedded` und `make authz-e2e-distributed`. Beide Stellen sind `Accepted`; die Zeilen nennen ein
Target, das den Fall nach der späteren Entscheidung nicht fahren darf.

[ADR-0102](0102-teststufen-unit-integration-e2e.md) §Folgen für das Lastenheft wertet
[`LH-QA-40`](../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung) als konfliktfrei. Für dieses eine
Kriterium liest sich die Anforderung „in jeder Komposition durch E2E-Szenarien“ wörtlich anders: Die eigene Umsetzung
ist nicht Teil einer ausgelieferten Komposition, und ein Lauf je Komposition ergäbe dasselbe Ergebnis, ohne etwas von
ihr zu binden.

## Entscheidung

Wir wählen **die Kennung als Verweis auf den Vertragsfall: `POL-E2E-019` bleibt vergeben, nennt kein Szenario und hat
die Stufe Unit** (Option A).

1. **Lauf.** `POL-E2E-019` ist der Vertragsfall `OWN-ADAPTER-04` und läuft mit ihm im Test-Task von `blf-testing` in
   `make test`; sein Nachweis ist der nach `SPEC-299` Nr. 5 (`make contract-test`). Er läuft nicht hinter den
   Targets der Autorisierungs-E2E, nicht je Komposition und mit keinem Bericht nach `SPEC-089`. In den Zeilen
   „Autorisierungs-E2E“ der Fitness Functions von 0043 und 0044 entfällt er.
2. **Lastenheft.** Das Kriterium „Negative (Vertrag des Ports)“ von
   [`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ist als Pflichtfall von
   [`LH-QA-40`](../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung) mit diesem Vertragsfall
   nachgewiesen. Er blockiert in jedem Lauf von `make gates` und damit auch im Release; das Kriterium bindet keine
   Komposition, ein Lauf je Komposition entfällt.
3. **Abdeckungsmatrix.** Die Matrix nach [ADR-0102](0102-teststufen-unit-integration-e2e.md) (`make e2e-report`)
   führt `POL-E2E-019` bei [`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) als Nachweis der
   Stufe Unit mit Verweis auf `OWN-ADAPTER-04`. Er zählt nicht als E2E-Szenario der Anforderung, und kein E2E-Bericht
   wird für ihn erwartet; ein fehlender E2E-Bericht zu ihm ist kein Befund.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A — Kennung bleibt als Verweis auf `OWN-ADAPTER-04`, Stufe Unit (gewählt)** | Kein Nachweis geht verloren; Verweise auf die Kennung (Spezifikation, ADRs, Pläne) lösen weiter auf; keine neue Mechanik | Eine `POL-E2E`-Kennung ohne Szenario; der Leser muss die Zeile lesen, um das zu sehen |
| B — Zeile streichen, Kennung unbesetzt | Tabelle enthält nur Szenarien | Verweise „`POL-E2E-001` bis `POL-E2E-019`“ und die Fitness-Zeilen zeigen ins Leere; wo der Nachweis liegt, steht nirgends mehr bei der Kennung |
| C — Echtes E2E je Komposition: die eigene Umsetzung in die Referenzanwendung einsetzen und die Vertragsfälle dort fahren | Wortlaut von [`LH-QA-40`](../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung) ohne Auslegung erfüllt | Der Fall bindet weiter nichts von der Komposition und wäre nach [ADR-0102](0102-teststufen-unit-integration-e2e.md) Nr. 1 trotzdem Unit; doppelter Lauf ohne neues Ergebnis; ein Aufbau in jeder Komposition |
| D — Spalte „Stufe“ in allen E2E-Tabellen der Spezifikation | Stufe je Zeile sichtbar | Ändert rund 400 Zeilen für eine; die Durchsicht der Schwester-Tabellen fand keine zweite Zeile dieser Art |

A trägt mit dem geringsten Zusatz: eine Zeile und ein Satz in `SPEC-399`, keine Änderung am Code. C erfüllte den
Wortlaut nur dem Namen nach, D löst ein Problem, das es nur einmal gibt.

## Konsequenzen

- Positiv: Der Fall läuft in jedem Lauf von `make gates` statt nur im Release; die Targets der Autorisierungs-E2E
  fahren allein Fälle ihrer Stufe.
- Positiv: Der Erzeuger der Abdeckungsmatrix bekommt eine feste Regel für diesen Fall und muss keine Ausnahme
  erfinden.
- Negativ, akzeptiert: [`LH-QA-40`](../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung) sagt für alle
  Kriterien von [`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) „in jeder Komposition durch
  E2E-Szenarien“. Für das Kriterium „Vertrag des Ports“ gilt das hier nach Nr. 2 als erfüllt, ohne Change Request:
  Das Kriterium nennt selbst den Lauf der Vertragsfälle als „Wenn“, und die eigene Umsetzung gehört zu keiner
  Komposition. Kommt es zu einem Change Request zu
  [`LH-QA-40`](../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung), ist der Satz „Das Kriterium
  ‚Vertrag des Ports‘ weist der Vertragsfall des Testkits nach“ mitzunehmen; diese ADR schreibt ihn nicht.
- Folgepflicht (bei Annahme): Der Index führt [ADR-0043](0043-eigene-autorisierung-mit-ausgelieferter-policy.md) und
  [ADR-0044](0044-vertrag-des-policy-ports.md) als „teils abgelöst durch 0110“.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| Verbraucher-Testprojekt und `ContractGateTest` | Hält Nr. 1: Die Beispiel-Policy besteht vertragskonform alle Fälle `POL-CT` ihres Satzes; mit `acceptInactive` schlägt genau `POL-CT-05` fehl, das Ergebnis `OWN-ADAPTER-04 POL-CT-05` steht in der Liste | `make test`, `make contract-test` |
| Abdeckungsmatrix | Hält Nr. 3: `POL-E2E-019` erscheint bei [`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) mit Stufe Unit und ohne erwarteten E2E-Bericht | `make e2e-report` (Soll) |
| Grenze, kein Gate | Ob eine weitere Zeile einer E2E-Tabelle einen Fall anderer Bindung nennt: Review nach `SPEC-542` Anm. 10 Nr. 1 d) | — |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein Change Request [`LH-QA-40`](../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung) oder das
  Kriterium „Vertrag des Ports“ von [`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ändert;
- eine zweite Zeile einer E2E-Tabelle der Spezifikation sich als Fall anderer Bindung erweist — dann ist Option D zu
  wägen;
- [ADR-0102](0102-teststufen-unit-integration-e2e.md) Nr. 1 abgelöst oder `Deprecated` wird.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-12 | Proposed | [slice-390](../planning/done/wave-012-teststufen/slice-390-e2e-bericht-und-abdeckungsmatrix-erzeugen.md) §4, Start-Bedingung R-5 |
| 2026-12-13 | Accepted durch den Menschen; Index führt ADR-0043 und ADR-0044 als teils abgelöst | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
