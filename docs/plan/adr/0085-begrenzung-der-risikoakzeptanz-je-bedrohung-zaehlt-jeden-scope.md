# ADR-0085: Begrenzung der Risikoakzeptanz je Bedrohung auf zwei Records, auch mit anderem Scope

**Status:** Proposed

**Datum:** 2026-12-03

**Autor:** Architekturentwurf

**Bezug:** [`LH-QA-12`](../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates),
[ADR-0011](0011-threat-modeling-und-security-architecture.md)

**Schärft:** [`ARC-024`](../../../spec/architecture.md#arc-024),
[`SPEC-049`](../../../spec/specification.md#spec-049--security-review-gate),
[`SPEC-056`](../../../spec/specification.md#spec-056--risikoakzeptanz-und-ausnahmeregel),
[`SPEC-071`](../../../spec/specification.md#spec-071--ausnahme--und-risikoakzeptanzvertrag)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR) und §Bedrohung, Grenze, Ausgang.

---

## Kontext

[`LH-QA-12`](../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates) lässt für eine hoch oder
kritisch eingestufte Bedrohung ohne geprüfte Gegenmaßnahme eine befristete Risikoakzeptanz des Security Owners zu
(höchstens 90 Tage, einmal um höchstens 90 Tage verlängerbar) und sagt: „eine weitere Akzeptanz derselben Bedrohung
ist die Verlängerung“. Die Messmethode lässt die Prüfung an „zweimal verlängerten“ Akzeptanzen scheitern.
[`SPEC-056`](../../../spec/specification.md#spec-056--risikoakzeptanz-und-ausnahmeregel) führt `threatId` als Schlüssel
der Verlängerung; die Zählung liest die Records des Registers und die der Nachweise früherer Releases
([`SPEC-071`](../../../spec/specification.md#spec-071--ausnahme--und-risikoakzeptanzvertrag) Nr. 2 c und Nr. 3), das
Gate `make threat-model-check` bricht darauf ab
([`SPEC-049`](../../../spec/specification.md#spec-049--security-review-gate), Fall `TM-06`).
Die Komponente ist die Threat Model Registry
([`ARC-024`](../../../spec/architecture.md#arc-024)).

**Die Grenze, die sich zeigt.** Der `scope` der `RiskAcceptance` hat keine Wertemenge; das Register führt in der Spalte
Scope `Basis`, `Beide` und `Weitere`. Ein zweiter Record zu derselben `threatId` mit anderem `scope` zählt deshalb
mit: Er ist die Verlängerung, und eine dritte Akzeptanz wird abgewiesen, auch wenn sie einen anderen `scope` nennt.
Weder das Lastenheft noch [ADR-0011](0011-threat-modeling-und-security-architecture.md) entscheiden das gesondert; es
folgt aus dem Wortlaut. Die Nachschau der Spezifikation meldete es als N-I-1 (INFO); die Hinnahme stand ohne ADR
(Geschichte). Diese ADR holt sie nach.

**Die Bedrohung im Wortlaut.** Zwei Läufe oder Geltungsbereiche derselben Bedrohung, die der Security Owner getrennt
befristen wollte, teilen sich eine Lebenszeit von 180 Tagen: Läuft die zweite Akzeptanz ab, bevor die Gegenmaßnahme
steht, blockiert das Release-Gate, obwohl der andere `scope` noch gedeckt schiene. Das ist ein Verfügbarkeitsrest der
Freigabe (Grenze `ARC-024`), kein Verlust der Sicherheit: Das Gate lässt eher zu viel blockieren als zu wenig durch.

Der Ausgang „akzeptiert“ gilt erst mit der Annahme dieser ADR. Annahmen, die die Entscheidung tragen: Eine Bedrohung
mit zweimal abgelaufener Akzeptanz ist in 180 Tagen gemindert oder ihre Gegenmaßnahme geplant; der `scope` benennt
keine Einheit, die eine eigene Lebenszeit rechtfertigte.

## Entscheidung

Wir wählen **Option 1 — die Begrenzung bleibt, wie die Fassung von
[`LH-QA-12`](../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates) und
[`SPEC-056`](../../../spec/specification.md#spec-056--risikoakzeptanz-und-ausnahmeregel) sie nennt**: Je `threatId`
höchstens zwei Records, die erste und eine Verlängerung, gleich mit welchem `scope`. Die Fassung bleibt unverändert;
das Lastenheft und die Spezifikation ändert diese ADR nicht.

| Bedrohung | Grenze | Warum tragbar | Erneut prüfen, wenn |
|---|---|---|---|
| Eine zweite Akzeptanz mit anderem `scope` zählt als Verlängerung; sie läuft ab, ohne dass die Gegenmaßnahme steht, und das Release-Gate blockiert | `ARC-024` | Das Gate scheitert sicher: Es blockiert, statt eine dritte Akzeptanz durchzulassen. Der Wortlaut des Lastenhefts nennt die Verlängerung je Bedrohung, nicht je Geltungsbereich. Ein Schlüssel mit `scope` ließe die Grenze mit jedem neuen Wert umgehen, solange der `scope` keine geschlossene Menge ist | die erste zweite Akzeptanz mit anderem `scope` abläuft, ohne dass die Gegenmaßnahme steht (ein Fall); ein Security Owner zwei Läufe derselben Bedrohung getrennt akzeptiert haben will |

Die Hinnahme ist **keine Risikoakzeptanz** einer Bedrohung und setzt weder Stufe noch Datum noch Person; sie sagt, dass
die Zählung je Bedrohung gewollt ist.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **1 — beibehalten, Zählung je `threatId` (gewählt)** | Folgt dem Wortlaut; keine Änderung des Lastenhefts; die Grenze ist nicht durch neue `scope`-Werte zu umgehen; keine Mechanik | Zwei getrennt gedachte Geltungsbereiche teilen sich 180 Tage; wer das nicht weiß, wird bei der dritten Akzeptanz vom Gate abgewiesen |
| 2 — Schlüssel `threatId` plus `scope`, `scope` als geschlossene Menge | Lockert dort, wo der `scope` eine echte Einheit benennt (etwa Basis und Weitere) | Verlangt eine Wertemenge, die das Register nicht führt, und eine Änderung von [`LH-QA-12`](../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates) und [`SPEC-056`](../../../spec/specification.md#spec-056--risikoakzeptanz-und-ausnahmeregel) (Change Request, Freigabe des Operators); je Wert ein neuer Zähler, der die Grenze weitet |
| 3 — Zähler zurücksetzen, wenn die Bedrohung zwischenzeitlich `MITIGATED` war | Eine gemindert gewesene und wiedergekehrte Bedrohung bekäme eine frische Frist | Ändert die Lebenszeit-Aussage des Lastenhefts („einmal verlängerbar“); das Gate müsste die Geschichte des Status lesen, die es nicht hält; Freigabe des Operators |
| 4 — nichts festschreiben, die Folge bleibt eine Anmerkung im Slice | Kein Dokument | Der Trigger bliebe ohne Träger (Review F-5, Verifikation V-2); die nächste Runde läse ihn als neu |

## Konsequenzen

- Positiv: Keine Zusage des Lastenhefts ändert sich; die Annahme hat eine ADR mit Warum und beobachtbarem Trigger.
- Negativ: Ein Security Owner, der zwei Geltungsbereiche derselben Bedrohung getrennt befristen will, bekommt nur
  zwei Records insgesamt; danach blockiert das Release-Gate bis zur Gegenmaßnahme.
- Folgepflicht: Keine eigene. Option 2 oder 3 wäre eine Änderung des Lastenhefts mit Freigabe des Operators und träte
  als eigener Slice mit Folge-ADR (`Supersedes`) auf, nicht als Änderung dieser.
- Abhängigkeit: [ADR-0011](0011-threat-modeling-und-security-architecture.md) ist `Proposed`; diese ADR baut auf ihr
  nur im Bezug und kippt nicht mit ihr.

## Fitness Function (falls maschinell prüfbar)

Geprüft ist die Begrenzung, nicht ihre Tragbarkeit: `TM-06`
([`SPEC-049`](../../../spec/specification.md#spec-049--security-review-gate))
weist die zweite Verlängerung und die weitere Akzeptanz derselben Bedrohung ohne `extends` ab, `SC-17`
([`SPEC-071`](../../../spec/specification.md#spec-071--ausnahme--und-risikoakzeptanzvertrag) Nr. 3) hält die Zählung
über die Nachweise früherer Releases, `make threat-model-check` fährt beides. Kein Fall hält fest, dass ein Record mit
anderem `scope` mitzählt; die Fälle sind festgelegt und laufen mit dem Gate, das die Roadmap trägt. Einen
eigenen Fall verlangt diese ADR nicht: Sie ändert die Fassung nicht, und die Zählung je `threatId` ist die Fassung.

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- die erste zweite Akzeptanz mit anderem `scope` abläuft, ohne dass die Gegenmaßnahme steht (Messgröße: ein Fall);
- ein Security Owner zwei Läufe oder Geltungsbereiche derselben Bedrohung getrennt akzeptiert haben will (ein Fall);
- das Lastenheft die Verlängerung je Geltungsbereich oder den Zählerreset vorsieht.

Dann entscheidet ein neuer Slice über Option 2 oder 3 mit Freigabe des Operators.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-03 | Proposed | — |
| 2026-12-03 | Hinnahme der Begrenzung nachgetragen, die der Slice der Ablage archivierter Nachweise ohne ADR trug | Review [`2026-12-03-slice-098.md`](../../reviews/2026-12-03-slice-098.md) F-5 und Verifikation [`2026-12-03-slice-098-verifikation.md`](../../reviews/2026-12-03-slice-098-verifikation.md) V-2 — der Verweis verfällt mit den Berichten, die Entscheidung bleibt gültig |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
