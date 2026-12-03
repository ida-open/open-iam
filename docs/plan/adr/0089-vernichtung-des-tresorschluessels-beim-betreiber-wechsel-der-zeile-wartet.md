# ADR-0089: Vernichtung des Tresorschlüssels beim Betreiber, Wechsel der Zeile wartet auf haltende Transaktionen

**Status:** Proposed

**Datum:** 2026-12-03

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[`LH-QA-12`](../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates),
[`LH-RB-12`](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
[ADR-0027](0027-pseudonymisierung-im-framework.md),
[ADR-0081](0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md)

**Schärft:** [`ARC-061`](../../../spec/architecture.md#arc-061),
[`SPEC-113`](../../../spec/specification.md#spec-113--stride-risikoregister),
[`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel),
[`SPEC-236`](../../../spec/specification.md#spec-236--pseudonymizer-schlüsselbestand-und-tresor),
[`SPEC-241`](../../../spec/specification.md#spec-241--schlüsselwechsel-und-läufe-der-pseudonymisierung),
[`SPEC-242`](../../../spec/specification.md#spec-242--pseudonymisierungs-e2e-szenarien-und-gates),
[`SPEC-252`](../../../spec/specification.md#6-externe-verträge),
[`SPEC-386`](../../../spec/specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute),
[`SPEC-441`](../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler),
[`SPEC-446`](../../../spec/specification.md#spec-446--datensätze-und-recordstore),
[`SPEC-484`](../../../spec/specification.md#spec-484--ports-der-rückführung-und-der-läufe-der-pseudonymisierung)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR) und §Bedrohung, Grenze, Ausgang.

---

## Kontext

[`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) legt fest, dass das
Framework die Schlüssel des Zusatzwissens über einen Port bezieht und der Port nennt, welche Schlüssel es gibt und in
welchem Zustand; wie sie verwahrt, gewechselt und vernichtet werden, legt es bis auf die Voraussetzung des Wechsels
rückführbarer Werte nicht fest, und der Wechsel wird „über den Port gemeldet“. Die Vernichtung geschieht deshalb
hinter `PseudonymKeyProvider` ([ADR-0027](0027-pseudonymisierung-im-framework.md) Nr. 10), nicht im Framework.

Das Bedrohungsregister ([`SPEC-113`](../../../spec/specification.md#spec-113--stride-risikoregister)) führt zwei
Bedrohungen am Tresor der rückführbaren Pseudonyme (Werte A-09, A-10), die die Gegenmaßnahmen der Spezifikation
mindern. Zwei Reste bleiben, beide mit Grenze `ARC-061` (Vertrauensgrenze der Verwahrung des Zusatzwissens, DF-18):

- `THR-095`: Der Betreiber vernichtet den Tresorschlüssel, bevor die Zeile des Siegelschlüssels gewechselt hat und
  jeder Eintrag umgesiegelt ist. Gemindert ist, dass die Bedingung am Lauf `REKEY_VAULT` ablesbar ist (`sealKeyId`,
  [`SPEC-241`](../../../spec/specification.md#spec-241--schlüsselwechsel-und-läufe-der-pseudonymisierung) Nr. 2 und
  Nr. 3,
  [`SPEC-484`](../../../spec/specification.md#spec-484--ports-der-rückführung-und-der-läufe-der-pseudonymisierung))
  und die Anleitung des Betreibers dieselbe Bedingung nennt.
- `THR-096`: Fortlaufende Schreiber halten die Zeile geteilt, und der Abgleich, der sie wechselt, kommt nicht zum Zug.
  Gemindert ist das Aushungern durch den Vorrang der wartenden ausschließlichen Sperre
  ([`SPEC-446`](../../../spec/specification.md#spec-446--datensätze-und-recordstore) Nr. 3 d)) und die Zeile in der
  Sperrreihenfolge.

Diese ADR nimmt den Rest hin; der Ausgang „akzeptiert“ gilt erst mit ihrer Annahme und mit der von
[ADR-0027](0027-pseudonymisierung-im-framework.md) und
[ADR-0081](0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md), auf die sie
baut (alle `Proposed`). Der Rest ist je Zeile:

| Rest | Eigenschaft |
|---|---|
| `THR-095` | Das Framework erzwingt die Bedingung nicht; die Vernichtung bleibt ein Vorgang der Verwahrung |
| `THR-096` | Der Abgleich wartet auf Transaktionen, die die Zeile schon halten; bis zum Wechsel scheitert das Ablegen |

Annahmen, die die Entscheidung tragen: Der Betreiber liest die Bedingung und hält sie ein, und er bewahrt Sicherungen
nur, solange er sie bei der Vernichtung mitdenkt (Pflicht des Betreibers wie in
[ADR-0081](0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md) bei den
Schlüsseln der Prüfpunkte); eine Transaktion, die die Zeile hält, endet.

## Entscheidung

Wir wählen **A — die Bedingung anzeigen statt erzwingen**: `sealKeyId` am Lauf `REKEY_VAULT`, die Vernichtung bleibt
beim Betreiber hinter dem Port, und der Wechsel der Zeile wartet auf Transaktionen, die sie schon halten, statt sie zu
verdrängen. Keine Mechanik ändert sich; die Gegenmaßnahmen der Spezifikation gelten.

**Stufe und Weg nach [LH-QA-12](../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates).**
Das Register führt das **inhärente** Risiko, das ohne Gegenmaßnahme: `THR-095` steht auf „Hoch“, `THR-096` auf „Mittel“.
Die Hinnahme dieser ADR ist **keine Risikoakzeptanz** und ersetzt keine; sie hält fest, dass das Framework den Rest
nicht beseitigt und warum das tragbar ist. Für `THR-095` verlangt das Lastenheft eine geprüfte Gegenmaßnahme (hier das
Paar aus Anzeige und `SEC-116`) oder eine befristete Risikoakzeptanz des Security Owners; ob `residualRisk` nach
bestandenem Fall hoch bleibt, entscheidet er nach
[`SPEC-039`](../../../spec/specification.md#spec-039--threat-record), und bleibt es hoch, blockiert das Release-Gate
bis zur Risikoakzeptanz ([`SPEC-114`](../../../spec/specification.md#spec-114--security-review-prozess) Nr. 4).
Diese ADR setzt weder Stufe noch Datum noch Person.

| Bedrohung | Grenze | Warum tragbar | Erneut prüfen, wenn |
|---|---|---|---|
| (a) Vernichtung des Tresorschlüssels trotz Anzeige, oder bei aufbewahrten Sicherungen, die Einträge unter ihm führen (`THR-095`, Hoch) | `ARC-061` | [`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) lässt Verwahrung und Vernichtung beim Betreiber und verlangt die Vernichtung einzelner Schlüssel nicht vom Framework; der Port nennt den Wechsel, und die Bedingung steht am Lauf ([`SPEC-241`](../../../spec/specification.md#spec-241--schlüsselwechsel-und-läufe-der-pseudonymisierung) Nr. 3) und in der Anleitung; ein Zwang scheiterte an Verwahrungen, deren Vernichtung ein Mensch auslöst, und die Sicherungen des Betreibers sieht das Framework nicht | ein Verlust eines Eintrags durch zu frühe Vernichtung eintritt (Messgröße: ein Fall); das Lastenheft die Vernichtung einzelner Schlüssel durch das Framework verlangt |
| (b) Der Abgleich der Zeile wartet auf haltende Transaktionen; bis zum Wechsel scheitert das Ablegen rückführbarer Werte auf umgestellten Instanzen (`THR-096`, Mittel) | `ARC-061` | Das Scheitern ist fail-closed ohne Objekt, Tresoreintrag und Ereignis, es verliert keine Daten ([`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute): ohne Zusatzwissen scheitert die Mutation); der Vorrang der wartenden Sperre bindet die Wartezeit an die früheren Transaktionen, spätere Schreiber verlängern sie nicht; eine Transaktion zu verdrängen verletzte ihre Isolation | ein Adapter den Vertragsfall `PERS-CT-09` an einer unterstützten Datenhaltung nicht besteht; ein Betreiber einen Wechsel meldet, der wegen lang gehaltener Sperren ausbleibt |

Die Gegenmaßnahme zu `THR-096` steht in der Spezifikation (Vorrang der wartenden Sperre, Zeile in der
Sperrreihenfolge), nicht in dieser ADR: Sie nimmt allein hin, dass der Abgleich wartet.

**Beleg des Vorrangs.** [ADR-0023](0023-audit-aufbewahrung-und-manipulationserkennung.md) belegt den Vorrang einer
wartenden ausschließlichen Sperre allein für die Zählersperre, eine Advisory-Sperre
(Beleg unter `docs/plan/adr/belege/0023/`); der Beleg sagt selbst, ein Adapter mit Zeilensperren verhalte sich
anders. Für Zeilensperren je Schlüssel
([`SPEC-446`](../../../spec/specification.md#spec-446--datensätze-und-recordstore) Nr. 3 d)) ist der Vorrang am Adapter
zu prüfen; `THR-096` ist erst mit bestandenem `PERS-CT-09` gemindert. Der Trigger
dafür steht unten.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A — Anzeige ohne Erzwingen, `sealKeyId` am Lauf, Abgleich wartet** | Kein Eingriff in die Verwahrung, kein neuer Port; Lauf und Port existieren; Vorrang liegt im `RecordStore`, wo die Sperre ohnehin entschieden wird | Der Betreiber kann trotz Anzeige zu früh vernichten; aufbewahrte Sicherungen bleiben außerhalb; der Wechsel verzögert sich hinter einer lange gehaltenen Sperre |
| B — Port-Operation, die einen einzelnen Schlüssel erst nach erfüllter Bedingung vernichtet | Erzwingt die Bedingung | Braucht eine Änderung des Lastenhefts ([`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) legt die Vernichtung nicht beim Framework fest) und schließt Verwahrungen aus, deren Vernichtung ein Mensch auslöst; Sicherungen erreicht sie auch nicht |
| C — Audit-Ereignis für den Wechsel der Zeile statt Feld am Lauf | Kein Lauf nötig, um den Wechsel zu sehen | Zweite Quelle der Bedingung neben den Läufen, die sie ohnehin tragen, und ein neuer `reasonCode`; das Ereignis sagt nichts über den Abschluss der Läufe |
| D — Zeile als Zähler des `CounterStore` statt Vorrang im `RecordStore` | Der Zähler kennt Vorrang schon | Verschiebt die Zeile zwischen Modulen und trennt sie von den Datensätzen, die sie siegelt; ändert die Sperrreihenfolge für alle Schreiber |

## Konsequenzen

- Positiv: Keine Zusage des Lastenhefts ändert sich; kein neuer Port, kein neuer Zustand; die Bedingung hat eine Quelle,
  den Lauf.
- Negativ: Ein Betreiber, der die Bedingung nicht liest oder missachtet, verliert Einträge unwiederbringlich; ebenso,
  wer vernichtet, solange Sicherungen Einträge unter dem Schlüssel führen. Eine lange gehaltene Sperre verzögert den
  Wechsel, und bis dahin scheitert das Ablegen auf umgestellten Instanzen.
- Offen: Für `THR-095` (inhärent „Hoch“) setzt der Security Owner `residualRisk` herab oder führt eine befristete
  Risikoakzeptanz; bleibt es hoch, blockiert das Release-Gate. Träger: der Abschnitt „Stufe und Weg“ und die
  Release-Zeile der Roadmap.
- Folgepflicht: Die Annahme dieser ADR setzt die von [ADR-0027](0027-pseudonymisierung-im-framework.md) und
  [ADR-0081](0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md) voraus,
  beide `Proposed`. Die Anwenderdokumentation (`pseudonymisierung.md`) nennt dem Betreiber dieselbe Bedingung wie
  [`SPEC-241`](../../../spec/specification.md#spec-241--schlüsselwechsel-und-läufe-der-pseudonymisierung) Nr. 3 und
  dass Sicherungen vor der Vernichtung zu bedenken sind.

## Fitness Function (falls maschinell prüfbar)

Geprüft ist, was die Gegenmaßnahmen halten; die hingenommene Eigenschaft selbst hat keinen Fall. Die Fälle laufen mit
dem Code, den ein späterer Slice liefert, `PERS-CT-09` mit dem Adapter, den die Persistenz-Zeile der Roadmap
trägt; bis dahin sind sie festgelegt, nicht ausgeführt.

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| E2E Pseudonymisierung | `PSEUDO-E2E-020` (a): `sealKeyId` V0 für Läufe vor dem Wechsel, V1 danach, V2 nach dem zweiten Wechsel; V0 erst zu vernichten, wenn je `TOKENIZED`-Attribut die Läufe mit V0 und die des Wechsels mit V1 `COMPLETED` sind, V1 auch bei abgeschlossenen Läufen mit V0 und V1 erst nach dem Wechsel auf V2 und dessen Läufen; danach gelingt jede Rückführung | `make pseudonymization-e2e-embedded` |
| E2E Pseudonymisierung | `PSEUDO-E2E-021` (b): Anlagen nach dem wartenden Abgleich erhalten die Zeile erst nach dessen Commit; der Wechsel kommt unter überlappenden Schreibern zustande; keine Verklemmung, auch bei zwei Anforderungen der Zeile in einer Mutation | `make pseudonymization-e2e-embedded` |
| Vertragstest | `PERS-CT-09` (b): die dritte `SHARED`-Anforderung erhält den Datensatz erst nach dem Ende der wartenden `EXCLUSIVE`; der Halter erhält `SHARED` erneut sofort | `make contract-test` |
| Security-Negativtests | `SEC-116` (a): Bedingung an Läufen und `validFrom` ablesbar, auch über mehrere Wechsel der Zeile, `PURGE_KEY_FORMS` ohne `sealKeyId`, kein Schlüsselmaterial in der Sicht | `make security-negative-test` |
| Security-Negativtests | `SEC-117` (b): spätere Schreiber lesen den neuen Schlüssel, kein Ablegen unter dem bisherigen danach, keine Verklemmung | `make security-negative-test` |

Was kein Fall prüft: dass der Betreiber die Bedingung liest und einhält, dass er aufbewahrte Sicherungen bei der
Vernichtung bedenkt und dass die Verwahrung hinter dem Port den Schlüssel nicht früher vernichtet (a); dass der Wechsel
binnen einer Frist zustande kommt, wenn eine Transaktion die Zeile unbegrenzt hält (b). Die Fälle belegen die
Gegenmaßnahmen, nicht die Tragbarkeit; beide trägt der Re-Evaluierungs-Trigger.

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein Eintrag durch zu frühe Vernichtung eines Tresorschlüssels verloren ging (ein Fall genügt) (a);
- das Lastenheft verlangt, dass das Framework einzelne Schlüssel vernichtet (a);
- ein Adapter den Vertragsfall `PERS-CT-09` an einer unterstützten Datenhaltung nicht besteht (b);
- ein Betreiber meldet, dass der Wechsel der Zeile wegen lang gehaltener Sperren ausbleibt (b).
