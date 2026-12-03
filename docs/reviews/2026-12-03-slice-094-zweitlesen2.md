# Review-Report: slice-094 (Zweitlesen des Nachtrags) — 2026-12-03

**Review-Art:** Code (Spec-, ADR- und Plan-Diff) — geprüft wird gegen Plan, Entscheidungen und Hard Rules, nicht gegen
die DoD.

**Rolle und Vorbehalt:** zweiter Leser einer anderen Maschine als der Bauer (Bauer w2, Leser w3, frischer Kontext);
kein Umbau, nur Befunde. Keine Einschätzung des Implementers ist ungeprüft übernommen.

**Gegenstand:** die zwei Commits „Nachtrag zu slice-094:“ auf `origin/main` (`93396cf6`, `b0ae4bec`), die die Befunde
des ersten Zweitlesens
([`2026-12-03-slice-094-zweitlesen.md`](2026-12-03-slice-094-zweitlesen.md)) einarbeiten; Stand `1f26121a`. `slice-094`
ist `done/` und eingefroren: Spezifikation, [ADR-0051](../plan/adr/0051-fuehrende-quellen-und-bestandsaufnahme.md)
(`Proposed`) und Roadmap sind die Ziele.

**Skill:** `.harness/skills/reviewer.md` @ Version 9 · **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

**Eingangs-Kontext:** `spec/lastenheft.md` ([LH-FA-40](../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod) c),
[LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen),
[LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) e),
[LH-FA-49](../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten)), die Stellen
`SPEC-311`, `SPEC-312`, `SPEC-359`, `SPEC-363`, `SPEC-424`, `SPEC-425`, `THR-086`, `IDN-E2E-015`, `IDN-E2E-052`,
`BES-E2E-051`, `BES-E2E-052`; [ADR-0051](../plan/adr/0051-fuehrende-quellen-und-bestandsaufnahme.md),
[ADR-0085](../plan/adr/0085-begrenzung-der-risikoakzeptanz-je-bedrohung-zaehlt-jeden-scope.md) (Vorbild); `ARC-095`;
`harness/conventions/MR-004`; Roadmap;
Plan `slice-094` (done); Beobachtungs-Register `abweichung-gedeckt-von-proposed-adr`; `AGENTS.md` §3.4, §3.5, §3.7.

## Gefahrene Läufe

| Lauf | Ergebnis |
|---|---|
| `make docs-check-host` im Wegwerfbaum auf `1f26121a` | Exit 0, 0 Befunde |
| `grep -oE "^\| (THR\|SEC\|IDN-E2E\|BES-E2E)-[0-9]+ " spec/specification.md \| sort \| uniq -d` | leer |
| `grep -rn "THR-086" spec docs` | je eine Zeile in Register, Historie der Spezifikation, Tabelle und Geschichte von [ADR-0051](../plan/adr/0051-fuehrende-quellen-und-bestandsaufnahme.md); keine Doppelvergabe, keine Reservierung in einem Plan |
| `grep -rn "LF-094" spec` und `grep -rn "[LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) e)" spec docs/user` | leer |
| `git diff 93396cf6~1 b0ae4bec -- spec/lastenheft.md` | leer |
| `git diff … -- spec` auf ADR-, Slice-, Wellen-, Hash-Nennung in den Zugängen | keine |
| Zellenzahl `THR-086` (7), `IDN-E2E-015` und `IDN-E2E-052` (je 3) | stimmt mit den Nachbarn |
| Zeilen über 120 Zeichen in den Zugängen außerhalb von Tabellenzeilen | keine |

`make gates` lief nicht (nicht Teil des Auftrags).

## Prüfung je Befund des ersten Zweitlesens

- **M-1** (Selbstbenennung gegen „Zugriffsverweigerungs-Fehlerkennung“): behoben. `SPEC-312` Nr. 2 d) sagt
  „Lesart der Spezifikation zu [LH-FA-49](../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten)“ mit der
  Begründung aus c) („Dienstidentität und ihre Verantwortliche sind
  dieselbe Person“, so im Lastenheft) und nennt die Gegenlesart („auch dann `ACCESS_DENIED` nach dem Wortlaut des
  Negative-Kriteriums“) als offene Lesart-Frage; die Roadmap-Zeile trägt sie mit Trigger „Antwort des Operators“. Die
  Kennzeichnung ist ehrlich: Der Wortlaut des Negative-Kriteriums (Kampagne mit einem Principal der Dienstidentität als
  Prüfendem) trägt die Gegenlesart, die Spezifikation behauptet nicht, das Lastenheft sage `SELF_APPOINTMENT_REJECTED`.
  Die Operator-Frage steht. `IDN-E2E-052` (sieben Fälle, sieben Ergebnisse) ist mit Nr. 2 a), d), c) konsistent: Fall 2
  und 6 `SELF_APPOINTMENT_REJECTED` (mit „Lesart der Spezifikation“ gekennzeichnet), Fall 7 (S, Frist in der
  Vergangenheit) `CAMPAIGN_INVALID` aus a) vor d), Fall 4 `ACCESS_DENIED` aus d) vor c).
- **M-2** (Ausgang der Offenlegung): im Kern behoben, mit zwei Anmerkungen (L-2, I-1, I-2).
  [ADR-0051](../plan/adr/0051-fuehrende-quellen-und-bestandsaufnahme.md) trägt die Zeile
  in der Tabelle der hingenommenen Bedrohungen mit Grenze `ARC-095` (steht in `Schärft:`), Warum (Wortlaut des
  Lastenhefts, berechtigter, mandantenbegrenzter, auditierter Abruf) und beobachtbarem Trigger (Meldung eines
  Betreibers, Messgröße ein Fall, oder Antwort des Operators); `Bezug:` nennt
  [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) und
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten); der Status im
  Kopf bleibt `Proposed`, die Geschichte führt „Nachzug, weiter Proposed“; keine `Accepted`-ADR berührt, der ADR-Index
  stimmt (Status `Proposed`). `THR-086`: sieben Zellen, Form der Nachbarn (`THR-085`, `THR-082`), Stufe „Hoch“, „Nicht
  verhindert“ benannt, letzte Zelle nennt die Fälle `BES-E2E-051` und `-052` und die offene Lesart-Frage; die Quelle ist
  überall [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) e).
- **L-1** (Subjekt, Erlaubnis, Fall nach a)): behoben (`recertification.manage` in beiden Aufbauten, Subjekt in
  `IDN-E2E-015` benannt, Fall 7 in `IDN-E2E-052`). **L-2** („erster Satz“): behoben („der Satz zur Selbstbenennung“).
  **L-3** (Historie): behoben, die neue Zeile nennt die Verschiebung von Nr. 2 a) nach Nr. 2 d); die ältere Zeile
  bleibt als Protokoll.
- **I-1** (`BES-E2E-051` Klartext/masked): `THR-086` nennt den Fall „Kontoname gleich Abgleichswert“; `THR-028` und
  `THR-035` verweisen nicht darauf (I-2 unten). **I-2** (Kennzeichnung): `SPEC-311` Nr. 4 c), `SPEC-359` Nr. 8,
  `SPEC-424` Nr. 2 tragen „Lesart der Spezifikation“ wie `SPEC-359` Nr. 7 a) (1); kein `LF-094-` mehr in `spec/`.

## Findings

### HIGH

Keine.

### MEDIUM

Keine.

### LOW

**L-1**
- `kategorie`: LOW
- `quelle`: Maintainability (Lesart ohne Abgrenzung des Weges),
  [LH-FA-49](../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) b)
- `pfad`: `spec/specification.md` · „Die Schranke prüft nicht, ob die Identität zuweisbar ist“ (`SPEC-424` Nr. 2)
- `befund`: Der Satz sagt, die Schranke prüfe `IDENTITY_NOT_ASSIGNABLE` nicht, und nennt die Frage, ob Zugriffe zu
  „neue Zuweisungen und Verlängerungen“ gehören, offen. `SPEC-425` Nr. 2 a) weist aber schon den Antrag auf einen
  Zugriff (`ASSIGN`) mit `IDENTITY_NOT_ASSIGNABLE` ab; offen ist also nur der Weg ohne Antrag (Prozess, Regelpaket,
  Port). Der Satz nennt nicht, für welche Wege die Lesart gilt, und ein Leser nimmt ihn für alle Zugriffe.
- `verifizierbar`: nein
- `klasse`: Lesart-Kennzeichnung ohne Abgrenzung der betroffenen Wege

**L-2**
- `kategorie`: LOW
- `quelle`: AGENTS.md §3.7 („ein auflösbares Feld“), Maintainability
- `pfad`: `docs/plan/planning/in-progress/roadmap.md` · „Vier Lesart-Fragen an den Operator“; eingefrorener Plan
  `docs/plan/planning/done/slice-094-spec-luecken-aus-dem-review-identitaeten-und-governance.md` · „Lesart-Frage
  `LF-094-n`“; Beleg
  `…/spezifikation-schraenkt-den-wortlaut-des-lastenhefts-ein/evidence/slice-094.md` im Register
  · „`LF-094-1` offen war“
- `befund`: Plan, Closure-Notiz und Beobachtungs-Beleg nennen die Träger als `LF-094-1` bis `LF-094-4` und die
  Drift-Zeile der Roadmap dazu; die Zeile trägt die Kennungen nicht mehr, die Verweise lösen dort nicht auf (`grep
  LF-094` im Register der Roadmap leer). Die Zeilen zu `slice-105` und `slice-123` führen ihre `LF-*` weiter.
- `verifizierbar`: ja (`grep -rn "LF-094" docs/plan/planning/in-progress`)
- `klasse`: Träger-Kennung der eingefrorenen Closure löst im Träger nicht auf

### INFO

**I-1** — [ADR-0051](../plan/adr/0051-fuehrende-quellen-und-bestandsaufnahme.md) sagt nicht, dass der Ausgang
„hingenommen“ erst mit der Annahme gilt;
[ADR-0085](../plan/adr/0085-begrenzung-der-risikoakzeptanz-je-bedrohung-zaehlt-jeden-scope.md) führt den Satz
(„Der Ausgang „akzeptiert“ gilt erst mit der Annahme dieser ADR“). Die Annahme von
[ADR-0051](../plan/adr/0051-fuehrende-quellen-und-bestandsaufnahme.md) trägt die Wellentabelle
(`wave-002-ports`, Start). Dieselbe Klasse (Ausgang allein auf `Proposed`-ADR) führt das Register als
`abweichung-gedeckt-von-proposed-adr`. Zuständig: Architect.

**I-2** — [ADR-0051](../plan/adr/0051-fuehrende-quellen-und-bestandsaufnahme.md) führt im `Bezug:` kein
[LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) (Pseudonymisierung), obwohl
die hingenommene Folge es berührt;
`THR-028` und `THR-035` (Offenlegung pseudonymisierter Werte) nennen die Offenlegung über den Kontonamen nicht.
Zuständig: Architect.

## Prüfung je Auftragspunkt (Querschnitt)

- Spec-Straten: keine ADR, kein Slice, keine Welle, kein Hash, keine `LF-`-Kennung in den Zugängen von `spec/`; die
  ADR-Nennung steht allein in der ADR; Historie-Zeilen zweizellig mit Datum; Lastenheft unberührt; die Spezifikation
  präzisiert (Lesart-Sätze) und erweitert nichts über
  [LH-FA-40](../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod) c),
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen),
  [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) e),
  [LH-FA-49](../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) hinaus.
- Fehlercodes `SELF_APPOINTMENT_REJECTED`, `ACCESS_DENIED`, `CAMPAIGN_INVALID`, `IDENTITY_NOT_ASSIGNABLE` stehen in den
  Fehlertabellen; Orakel im Indikativ; Referenz-Richtung: die ADR verweist aufwärts, die Spezifikation nicht abwärts.

## Geprüft, ohne Befund (Negativbefund)

- `spec/lastenheft.md`: geprüft, ohne Befund (unberührt)
- `spec/architecture.md`: geprüft, ohne Befund (nicht berührt)
- `docs/user/`: geprüft, ohne Befund (nicht berührt)
- `docs/plan/adr/` (`0051`, Index, `0085` als Vorbild): geprüft, ohne Befund über I-1 und I-2 hinaus
- `docs/plan/planning/` (Roadmap, Plan, Register): Befund L-2
- `spec/specification.md`: Befund L-1; Zeilenlänge, Zellenzahl, Eindeutigkeit der Kennungen: ohne Befund
