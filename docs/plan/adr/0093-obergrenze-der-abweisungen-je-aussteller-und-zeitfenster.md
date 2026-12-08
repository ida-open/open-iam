# ADR-0093: Obergrenze der Abweisungen je Aussteller und Zeitfenster mit Sammelereignis und Zähler

**Status:** Accepted

**Datum:** 2026-12-04

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[`LH-FA-36`](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[`LH-FA-37`](../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung),
[`LH-QA-12`](../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates),
[ADR-0023](0023-audit-aufbewahrung-und-manipulationserkennung.md),
[ADR-0087](0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md)

**Schärft:** [`ARC-008`](../../../spec/architecture.md#arc-008),
[`ARC-055`](../../../spec/architecture.md#arc-055),
[`ARC-056`](../../../spec/architecture.md#arc-056),
[`ARC-073`](../../../spec/architecture.md#arc-073),
[`ARC-101`](../../../spec/architecture.md#arc-101),
[`SPEC-352`](../../../spec/specification.md#spec-352--audit-der-installation),
[`SPEC-300`](../../../spec/specification.md#spec-300--mandantenkontext-und-isolation),
[`SPEC-301`](../../../spec/specification.md#spec-301--mandantenverwaltung),
[`SPEC-123`](../../../spec/specification.md#spec-123--audit-ereignis),
[`SPEC-486`](../../../spec/specification.md#spec-486--driving-port-der-hintergrundarbeit-des-kerns),
[`SPEC-222`](../../../spec/specification.md#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel),
[`SPEC-386`](../../../spec/specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute),
[`SPEC-446`](../../../spec/specification.md#spec-446--datensätze-und-recordstore),
[`SPEC-533`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-534`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-536`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-535`](../../../spec/specification.md#5-metriken-und-tracing-felder),
[`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel),
[`SPEC-304`](../../../spec/specification.md#spec-304--mandantentrennung-im-nachweis),
[`SPEC-085`](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR) und §Bedrohung, Grenze, Ausgang.

---

## Kontext

Bedrohung (Register `THR-091` und `THR-092`): Ein gültig authentisierter Principal eines Ausstellers ruft wiederholt für
Mandanten, für die der Aussteller nicht gilt, oder, im Verwaltungskontext, die Mandantenverwaltung gegen nicht
vorhandene Mandanten. Je Abweisung ein Ereignis ließe die Kette der Installation ohne Grenze wachsen; das Audit ist
append-only, und seine Aufbewahrung endet erst mit der regulatorischen Frist, ohne sie nie
([`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) a) und b)). Jedes Ereignis der
Kette sperrt am Kettenkopf; ein Wachstum in der Rate eines Angreifers staute Initialisierung und Aufbewahrung. Grenze:
das Token des Ausstellers am OIDC-Adapter ([`ARC-055`](../../../spec/architecture.md#arc-055)) und der
Verwaltungskontext der Mandantenverwaltung; das Audit der Installation
([`ARC-056`](../../../spec/architecture.md#arc-056)) ist, was wächst.

Das Lastenheft 0.99.0 sagt, was gilt: Beide Wege stehen je Aussteller und Zeitfenster bis zu einer festgelegten Zahl
einzeln im Audit der Installation, jede weitere Abweisung im Fenster erfasst ein Sammelereignis je Aussteller und
Fenster mit Anzahl und Zeitbereich, und ein Zähler als Metrik zählt die Abweisungen
([`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f)). Die Zahl, das Fenster,
den Zuschnitt des Fensters, den Zeitpunkt des Sammelereignisses und den Weg zum Zähler legt die Spezifikation fest; das
Lastenheft nennt sie nicht. Der Operator entschied am 2026-12-04: Option 1 mit N = 100 und einem Fenster von einer
Stunde, beide als Konfigurationswerte, ein gemeinsamer Zähler je Aussteller für beide Wege, und keine Obergrenze der
Summe über die Aufbewahrungsfrist.

Der Weg hat Architektur-Wirkung: ein Zählerstand in der Datenhaltung der Installation, der mit dem Ereignis in einer
Transaktion festgeschrieben wird, eine neue Art von Hintergrundarbeit des Kerns und ein Ereignis, das mehrere
Abweisungen ohne Principal und Mandant zusammenfasst.

## Entscheidung

Wir wählen **die Obergrenze je Aussteller und festem Fenster mit einem Zählerdatensatz und einem Sammelereignis nach
dem Ende des Fensters** (Option A).

- Ein Zähler je Aussteller, nicht je Weg: Abweisungen am Aussteller und abgewiesene Aktionen der Mandantenverwaltung
  ohne vorhandenen Mandanten teilen die Zahl `ISSUER_REJECTION_LIMIT` (100). Das Fenster `ISSUER_REJECTION_WINDOW`
  (1 Stunde) beginnt mit der ersten Abweisung, die keines vorfindet, und hat kein Raster. Der Weg der Verwaltung
  besteht allein für einen Aussteller, der den Mandanten nennt oder für alle gilt; jede andere Aktion weist der
  Aufrufer am Aussteller ab, und sie zählt dort.
- Der Zähler ist ein Datensatz der Installation (`blf_installation_issuer_rejection`, `RecordStore`), der in der
  Transaktion der Erfassung vor dem Kettenkopf gesperrt wird: Stand und Ereignis werden gemeinsam festgeschrieben, und
  gleichzeitige Abweisungen überschreiten die Zahl nie.
- Das Sammelereignis `ISSUER_REJECTION_SUMMARY` entsteht nach dem Ende des Fensters, weil die Kette append-only ist:
  durch die Hintergrundarbeit des Kerns gleichen Namens oder durch die nächste Abweisung desselben Ausstellers, je
  nachdem, was zuerst eintritt. Es trägt Anzahl und Zeitbereich der Abweisungen oberhalb der Zahl, keinen Principal,
  keinen Mandanten, keine Angabe zum Weg, und gehört zu den Ereignissen der Installation.
- Der Zähler als Metrik (`blf.issuer.rejections`) zählt jede erfasste Abweisung, je Aussteller und Weg.
- Lässt sich das Ereignis oder der Zählerstand nicht festschreiben, hat die Abweisung keine Wirkung und endet mit
  `PERSISTENCE_UNAVAILABLE`; ein Sammelereignis, das sich nicht festschreiben lässt, wird wiederholt, die Zeile bleibt.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A — Obergrenze je Aussteller und Fenster, Sammelereignis nach dem Fenster** | Rate je Aussteller und Fenster begrenzt auf die Zahl plus 1 Ereignisse, unabhängig vom Angreifer, weil die Aussteller konfiguriert sind; ein Mechanismus und ein Wertepaar für beide Wege; Nachweis, dass geprobt wurde, bleibt in der Kette; kein Lastenheft-Eingriff über 0.100.0 hinaus | Principal und Mandant oberhalb der Zahl gehen verloren; ein Zählerdatensatz, eine Hintergrundarbeit und eine Zeile je Aussteller; das Sammelereignis erscheint erst nach dem Fenster |
| B — Zusammenfassung je Principal und Fenster ohne feste Zahl | behält, wer es war | Wachstum Principals mal Fenster, vom Aussteller bestimmt und nicht begrenzt; die angefragten Mandanten gehen verloren; widerspricht der Zusage „bis zur festgelegten Zahl“ |
| C — Zähler statt Ereignis für die Verwaltung gegen nicht vorhandene Mandanten | kein Wachstum dieses Wegs | trennt die zwei Wege, der Versuch steht nicht in der Kette und wird nicht manipulationsgeprüft; widerspricht der Zusage des Lastenhefts für beide Wege |
| D — Sammelereignis mit der ersten Abweisung oberhalb der Zahl, danach fortgeschrieben | Ereignis sofort sichtbar | die Kette ist append-only: fortschreiben ist ein weiteres Ereignis je Abweisung oder eine Änderung eines erfassten Ereignisses |
| E — nichts tun (Hinnahme des Wachstums) | kein Aufwand | die Kette wächst in der Rate des Angreifers und ohne Grenze; widerspricht der Zusage des Lastenhefts 0.99.0 |
| F — Obergrenze der Summe über die Aufbewahrungsfrist | begrenzt die Kette selbst | braucht einen Zusatz (Verwerfen oder Verdichten erfasster Ereignisse), den das Audit nicht kennt; der Operator hat sie nicht gewählt |

## Konsequenzen

- Positiv: Die Rate des Wachstums ist je Aussteller begrenzt; Initialisierung und Aufbewahrung stauen nicht mehr in
  der Rate eines Angreifers am Kettenkopf; die Zusage des Lastenhefts ist prüfbar (`E2E-056`, `SEC-112` bis
  `SEC-114`).
- Negativ: Eine Abweisung oberhalb der Zahl trägt keinen Principal und keinen Mandanten mehr; der Nachweis eines
  echten Angreifers hinter den ersten Abweisungen des Fensters ist nur noch über die Metrik und das Log erkennbar.
  Jede Abweisung wartet auf die Transaktion der Installation: ein Ausfall des Audits der Installation endet mit
  `PERSISTENCE_UNAVAILABLE` statt `ACCESS_DENIED`, auch oberhalb der Zahl. Das Fenster ist fest: An der Grenze zweier
  Fenster können bis zu zweimal (Zahl plus 1) Ereignisse in kurzer Folge stehen, und für die Zahl selbst gibt es keine
  Obergrenze; wer sie hoch einstellt, trägt die Rate (Wortlaut des Lastenhefts: „bis zu einer festgelegten Zahl“).
- Folgepflicht: Zählerdatensatz mit Schemaressource, Hintergrundarbeit `ISSUER_REJECTION_SUMMARY` (Ergänzung des
  Ports der Hintergrundarbeit des Kerns und seines Signaturstands), das Sammelereignis, die Metrik und die Fälle
  bekommen Träger in der Roadmap; die Spezifikation führt sie bereits.

## Hinnahmen

Das Register führt das **inhärente** Risiko (`Mittel`). Die Hinnahme ist **keine Risikoakzeptanz** des Security Owners
und ersetzt keine; [`LH-QA-12`](../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates)
verlangt sie nur für hoch oder kritisch eingestufte Bedrohungen.

| Bedrohung | Grenze | Warum tragbar | Erneut prüfen, wenn |
|---|---|---|---|
| Summe über die Aufbewahrungsfrist: bis zu 101 Ereignisse je Aussteller und Fenster, rund 885.000 je Aussteller und Jahr, ohne regulatorische Frist ohne Ende (`THR-091`, `THR-092`) | `ARC-056` | Die Rate je Aussteller ist begrenzt und vom Angreifer unabhängig, weil die Aussteller konfiguriert sind; der Operator wählte am 2026-12-04 keine Obergrenze der Summe | ein Betreiber meldet die Größe der Kette der Installation als untragbar |
| Verlust von Principal und genanntem Mandanten oberhalb der Zahl (`THR-091`, `THR-092`) | `ARC-055`, `ARC-073` | Die Zahl der einzeln erfassten Abweisungen je Fenster reicht, um den Versuch zu belegen; Metrik und Log tragen den Rest | ein Betreiber meldet den Verlust des Principals als untragbar |

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Sicherheitsfälle `SEC-112` bis `SEC-114` | Bis zur Zahl je Aussteller und Fenster steht jede Abweisung einzeln, darüber genau ein Sammelereignis mit Anzahl und Zeitbereich; ein Zähler gilt für beide Wege; bei Ausfall `PERSISTENCE_UNAVAILABLE` ohne Wirkung | `make test` |
| End-to-End-Fall `E2E-056` | 103 Abweisungen von einem Aussteller: 100 einzeln, ein Sammelereignis mit `count` 3, die Metrik zählt 103 | `make test` |
| Vertragsfall `ISO-09` | Jede Abweisung am Aussteller ruft `IssuerRejectionPort.record` einmal | `make contract-test` |

**Nicht rot gesehen:** Es gibt noch keinen Code; die Fälle liegen in der Spezifikation fest, und die Targets stehen
als Soll-Zustand, bis der Code sie trägt. Rot wäre `E2E-056`, wenn je Abweisung ein Ereignis entstünde (101. bis 103.
stünden einzeln) oder wenn der Zähler je Weg gehalten würde (Verwaltung und Aussteller je 100).

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein Betreiber die Größe der Kette der Installation durch Abweisungen als untragbar meldet (dann ist F neu zu
  bewerten);
- ein Betreiber den Verlust von Principal und Mandant oberhalb der Zahl als untragbar meldet (dann ist B neu zu
  bewerten);
- ein Betreiber das Sammelereignis später als nach dem Fenster verlangt oder früher als nach der Hintergrundarbeit;
- `SEC-112` bis `SEC-114` oder `E2E-056` an einer Umsetzung scheitern.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-04 | Proposed | Entscheidung des Operators vom 2026-12-04 (Option 1, N = 100, Fenster 1 Stunde, keine Summen-Obergrenze) |
| 2026-12-04 | Proposed, überarbeitet | Review vom 2026-12-04: `Schärft:` vollständig, Weg der Verwaltung nur für einen Aussteller, der den Mandanten nennt oder für alle gilt, Grenze des festen Fensters |
| 2026-12-08 | Accepted | Freigabe des Operators für die vorliegende Fassung |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
