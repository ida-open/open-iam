# Slice slice-020-eigener-weg-verbraucher-neuberechnung: Eigener Weg bei Verbrauchern und Neuberechnung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:** [LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung);
[ADR-0055](../../adr/0055-messaging-port-ohne-produktvorgabe.md),
[ADR-0061](../../adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md),
[ADR-0082](../../adr/0082-verbraucher-neben-dem-messaging-adapter-nur-mit-ausdruecklicher-erklaerung.md),
[ADR-0083](../../adr/0083-verwerfen-quarantaenierter-neuberechnungsauftraege-mit-unbestimmtem-wert.md).

**Berührte Spec-Stellen:** `SPEC-492` Nr. 1 und Nr. 8, `SPEC-428` Nr. 1 und Nr. 3 a), `SPEC-429` Nr. 5 d), `SPEC-004`
a), f) und l), `SPEC-489`, `SPEC-383`, `SPEC-123` d), `SPEC-386` Nr. 8 e) und Nr. 9 a) (4) und c), die Fehlercodes
`EVENT_CONFIGURATION_INVALID` und `RECALCULATION_JOB_STATE_INVALID`, die Pflichtfälle `E2E-049`, `E2E-050`, `SEC-99` und
`SEC-100`, `MSG-E2E-009` (`SPEC-307`), `THR-077` und `THR-078`, `DF-09`, `SPEC-053` a) und c) und die Rückverfolgbarkeit
der Anforderungen; `spec/architecture.md` (`ARC-003` mit Zustandsmaschine, `ARC-057`, Zustellung der Ereignisse, Rollen
des Empfangs). Das Lastenheft bleibt unberührt (§6).

**Verantwortlich:** Claude Code (Maschine w2, Zweig `slice-020`)

**Autor:** Claude Code. **Datum:** 2026-11-30.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Wo das Framework heute ohne Ausweg verbietet, ohne damit Sicherheit, Audit oder Mandantentrennung zu
schützen, gibt es einen ausdrücklichen eigenen Weg: an zwei Stellen.

- Ein eigener Verbraucher läuft zusammen mit einem gebundenen Messaging-Adapter, wenn die Komposition das ausdrücklich
  erklärt; ohne Erklärung scheitert die Initialisierung wie heute.
- Ein quarantänierter Neuberechnungsauftrag lässt sich mit eigener Berechtigung und Audit verwerfen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Der Rückweg zur Zustellung im Prozess nach der Nutzung eines Brokers — ihn führt `slice-019`.
- Weitere Verbote ohne Ausweg — sie sind nicht erhoben; ein neuer Fund bekommt seinen eigenen Slice.
- Ein selbsttätiges Verwerfen, auch nach einer Frist — ein Auftrag verschwindet allein durch eine berechtigte Handlung.
- Umsetzung in Code — es gibt noch keinen; die Wellen der Roadmap bringen Ports und Adapter.
- Eine Änderung des Lastenhefts — es ist Draft und ändert sich nur durch eine eigene, reviewte Änderung mit Freigabe des
  Operators; was dieser Slice dafür braucht, steht in §6 mit seinem Träger.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Die Erklärung für den eigenen Verbraucher neben einem Messaging-Adapter ist festgelegt: ihre Form, was der
      Verbraucher erhält und was er nicht zugesagt bekommt; Pflichtfall für Erklärung und Abweisung ohne sie.
- [x] Das Verwerfen eines quarantänierten Auftrags ist festgelegt: Berechtigung, Audit-Ereignis, Abweisung in jedem
      anderen Zustand und der Stand des berechneten Werts danach, samt der Rechte, die an ihm hängen; Pflichtfall.
- [ ] Spezifikation, Sicht und `docs/user/` sagen beides, und die Bedrohungen `THR-077` und `THR-078` tragen ihren
      Ausgang (gemindert: `SEC-99`, `SEC-100`, `E2E-049`, `E2E-050`). **Nicht abgehakt:** Die zwei Hinnahmen stehen in
      [ADR-0082](../../adr/0082-verbraucher-neben-dem-messaging-adapter-nur-mit-ausdruecklicher-erklaerung.md) und
      [ADR-0083](../../adr/0083-verwerfen-quarantaenierter-neuberechnungsauftraege-mit-unbestimmtem-wert.md), und beide
      sind `Proposed`; „hingenommen“ gilt erst mit ihrer Annahme durch den Operator (§7). Das Lastenheft ändert dieser
      Slice nicht (§6).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zaehler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **ohne** Wellen-Betrieb hier
      geprüft, im Repo **mit** Wellen von der nächsten Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (`SPEC-492` Nr. 1 und Nr. 8, `SPEC-428` Nr. 1 und Nr. 3 a), `SPEC-429` Nr. 5 d), `EVENT_CONFIGURATION_INVALID`) | update | Weg 1: Erklärung `brokerConsumers`, Rolle `consumer` des Empfangs, Zugesagtes und Nicht-Zugesagtes, Abweisung ohne Erklärung; kein Audit-Ereignis |
| `spec/specification.md` (`SPEC-004` a), f), l), `SPEC-489`, `SPEC-383`, `SPEC-123` d), `SPEC-386` Nr. 8 e), Nr. 9 a) (4) und c), `RECALCULATION_JOB_STATE_INVALID`) | update | Weg 2: `discard` mit `recalculation.resume`, Zustand `DISCARDED`, `RECALCULATION_DECISION` mit `DISCARDED`, Wert danach unbestimmt, Abweisung in jedem anderen Zustand, alles oder nichts mit dem Audit |
| `spec/specification.md` (`E2E-049`, `E2E-050`, `SEC-99`, `SEC-100`, `THR-077`, `THR-078`, `DF-09`, `SPEC-053` c), Rückverfolgbarkeit) | update | Pflichtfälle mit Negativfall und Fall „Audit scheitert“; Bedrohungen mit Ausgang gemindert; Datenfluss zum erklärten Verbraucher |
| `spec/architecture.md` (`ARC-003` mit Zustandsmaschine, `ARC-057`, Zustellung der Ereignisse, Verbraucherrollen des Empfangs) | update | Sicht: `DISCARDED` und Verwerfen, erklärter Verbraucher über die Rolle `consumer`, ohne Verweis auf ADR oder Slice |
| `docs/plan/adr/0082-…`, `docs/plan/adr/0083-…`, `docs/plan/adr/0055-…`, `docs/plan/adr/README.md` | neu / update | Entscheidungen (Proposed), Nachzug der Option D in der Vorgängerin, Index |
| `docs/plan/planning/open/slice-128-…` | gelesen | Punkt D: Träger des Lastenheft-Bedarfs (Ausnahme in [LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) für den erklärten Verbraucher) |
| `spec/lastenheft.md` | gelesen | [LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen), [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f), [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) l); nicht geändert (§6) |
| `docs/user/komposition.md`, `docs/user/betrieb-messaging.md`, `docs/user/autorisierung-einrichten.md` | update | Aufgabe „Verbraucher neben dem Broker ausdrücklich erklären“, Rolle `consumer`, Verwerfen mit Wirkung auf den Wert, Aktionstabelle |

Kein Code, keine Testdatei; geprüft wird mit `make gates`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-009-spec-review` liegt in `done/`, oder der Nutzer zieht den Slice vor.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die beiden Wege lassen sich nicht in einem Zug prüfen; dann
  je Weg ein Slice.
- `in-progress` → `open` (blockiert — Carveout?): Der Stand des berechneten Werts nach dem Verwerfen lässt sich nicht
  festlegen, ohne eine zugesagte Eigenschaft zu verletzen.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Definition of Done ist erfüllt, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein verworfener Auftrag lässt einen veralteten berechneten Wert stehen, an dem ein Recht hängt. — **Ausgang:**
  entfallen; Träger: Der Wert ist danach `UndeterminedValue` mit Vermerk, soweit er noch aus dem verworfenen Stand
  stammt (ein von einem Auftrag mit gleicher Ursache und nicht älterer Version der Ursache überholter Wert bleibt), bis
  die nächste Berechnung ihn schreibt oder eine berechtigte Person ihn bestätigt (`SPEC-004` l), `SPEC-386` Nr. 9 a)
  (4)), geprüft von `E2E-050`.
- Ob ein Wert überholt ist, kann `ruleVersion` nicht sagen: Die Version eines Pakets hat keine Ordnung, die Reihenfolge
  der Stände gibt allein `sequence`. Verglichen werden deshalb allein `causeId` und `causeVersion` (`SPEC-004` l); die
  Monotonie der `causeVersion` trägt `SPEC-440` Nr. 2 a)). — **Ausgang:** entfallen; Quelle: Entscheid von w1 am
  2026-12-03 (Kanal, auf den Befund M-1 der Verifikation), geprüft von `E2E-050`.
- Mit eigenem Verbraucher neben dem Broker ist offen, welche Instanz ihm welches Ereignis zustellt und wann eine Zeile
  der Outbox als zugestellt gilt. — **Ausgang:** entfallen; Träger: `SPEC-492` Nr. 8 b) und d) (die Instanz, die die
  Nachricht vom geteilten Abonnement erhält; `sentAt` allein mit der Bestätigung des Brokers), geprüft von `E2E-049`.
- Ein Prozess ohne Adapter neben der Erklärung:
  [LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) gilt in zwei Fällen.
  Mit Adapter keine Zustellung im Prozess, ein dennoch angemeldeter Verbraucher lässt die Initialisierung scheitern
  (Ausnahme: der erklärte, `slice-128` Punkt D); nutzt die Installation einen Broker, stellt auch ein Prozess ohne
  Adapter nicht im Prozess zu (`SPEC-492` Nr. 7 b)). „Ohne Adapter, die Verbraucher stellen nach Nr. 3 zu“ gilt allein
  in einer Installation ohne Broker. — **Ausgang:** entfallen; Träger: `SPEC-492` Nr. 8 a), geprüft von `E2E-049`
  (Entscheid von w1 am 2026-12-03 auf den Befund F-1 des Reviews).
- Der Satz in [LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) „ein
  dennoch angemeldeter Verbraucher lässt die Initialisierung scheitern“ nannte keine Ausnahme; `SPEC-492` Nr. 8 lässt
  einen ausdrücklich erklärten Verbraucher zu. Plan-Annahme (dritte Möglichkeit des Konflikt-Pfads, vom Review
  bestätigt): Die Lockerung ist legitim, steht aber nicht im Lastenheft und wird dort nachgezogen. — **Ausgang:**
  entfallen; Träger:
  [slice-128](../done/slice-128-lastenheft-aenderungen-rueckweg-und-eigener-weg-der-zustellung.md) Punkt D1, Freigabe
  des Operators: Der Satz nennt den erklärten Verbraucher im Lastenheft (Stand 0.94.0), `SPEC-492` Nr. 8 liegt im
  Wortlaut des Lastenhefts; `E2E-049` prüft ihn.
- Die abschließende Liste der Ereignisse der Installation in
  [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) und im Glossar „Audit der
  Installation“: Weg 1 erzeugt kein Ereignis, Weg 2 erzeugt `RECALCULATION_DECISION` in der Kette des Mandanten, wie die
  Wiederaufnahme. — **Ausgang:** entfallen; kein Change des Lastenhefts nötig.
- [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) l) nennt den unbestimmten Wert nur nach einer
  abgewiesenen Neuberechnung (h)); `SPEC-004` l) setzt ihn auch nach dem Verwerfen und geht damit über den Wortlaut
  hinaus. Plan-Annahme (der Review liest sie ebenso): Der Satz schließt andere Anlässe nicht aus, die Spezifikation
  füllt einen Freiraum in Richtung der Zusage (kein Recht, kein Konto, keine Zuordnung auf einem Wert, den die Regel
  nicht mehr ergibt); `E2E-050` in der Release-Stufe prüft eine Festlegung der Spezifikation, keine Zusage des
  Lastenhefts. — **Ausgang:** entfallen; kein Change des Lastenhefts nötig.
- Die Nachricht eines gesperrten Mandanten erreicht den erklärten Verbraucher, ohne die gemeinsame Rolle anzuhalten. —
  **Ausgang:** entfallen; Träger: `SPEC-492` Nr. 8 g), geprüft von `E2E-049`.
- Die Nummern `THR-077`, `THR-078`, `SEC-99`, `SEC-100` und die ADR-Nummern 0082 und 0083 folgen auf die Nummern, die
  `main` mit [slice-018](../done/slice-018-bedrohungsmodell-zustellung-ports.md) und slice-010 trägt (`THR-076`,
  `SEC-98`,
  [ADR-0081](../../adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md));
  `E2E-049` und `E2E-050` waren frei. [slice-105](../done/slice-105-sicht-ablaeufe-drift-und-quarantaene.md) legt
  Zustandsbilder an `ARC-003` an. — **Ausgang:** entfallen; kein Doppelter im Bestand (geprüft am Stand von `main` bei
  der Integration), die Sicht bleibt dem späteren Slice zum Abgleich.
- Der Wert nach dem Verwerfen bleibt unbestimmt, wenn weder eine Eingabe sich ändert noch eine Person ihn bestätigen
  kann (keine eingebundene Identitätsverwaltung, unbekannte Urheber). — **Ausgang:** akzeptiert ohne Folge-Slice
  (Plan-Annahme): fail-closed und im Anwenderdokument genannt; Träger: der Trigger von
  [ADR-0083](../../adr/0083-verwerfen-quarantaenierter-neuberechnungsauftraege-mit-unbestimmtem-wert.md).

Bedrohungen stehen nicht hier (Baseline-Regelwerk `modul-04-adrs.md` §Bedrohung, Grenze, Ausgang): `THR-077` und
`THR-078` sind gemindert (`SEC-99`, `E2E-049` bzw. `SEC-100`, `E2E-050`). Hingenommen vorgeschlagen sind die
abweichenden Erklärungen der Instanzen, der erklärte Verbraucher, der die übrigen aufhält, und die Preisgabe der
Ereignisse aller Mandanten an ihn in
[ADR-0082](../../adr/0082-verbraucher-neben-dem-messaging-adapter-nur-mit-ausdruecklicher-erklaerung.md), und das
Verwerfen eines Auftrags durch einen Berechtigten zu Unrecht in
[ADR-0083](../../adr/0083-verwerfen-quarantaenierter-neuberechnungsauftraege-mit-unbestimmtem-wert.md). Beide ADRs sind
`Proposed`; die Hinnahmen gelten erst mit ihrer Annahme durch den Operator, und bis dahin haben diese Bedrohungen keinen
gültigen Ausgang.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

- **Gegenstand:** geliefert, soweit §2 Punkt 1, 2, 4 und 5 es zusagen (bestätigt von der Verifikation). Offen
  bleibt Punkt 3 im Teil „Hinnahmen“: `THR-077` und `THR-078` sind gemindert, ihre Hinnahmen stehen in
  [ADR-0082](../../adr/0082-verbraucher-neben-dem-messaging-adapter-nur-mit-ausdruecklicher-erklaerung.md) und
  [ADR-0083](../../adr/0083-verwerfen-quarantaenierter-neuberechnungsauftraege-mit-unbestimmtem-wert.md), beide
  `Proposed`; sie gelten mit der Annahme durch den Operator, die kein Lauf dieses Repos vorwegnimmt. Dazu die
  Paarungen, die die nächste Welle-Closure trägt.
- **Was hat funktioniert:** Der Schnitt in zwei Wege (Erklärung des Verbrauchers, Verwerfen) trug, und die
  Rollen-Sequenz fand in drei Kontexten, was einer allein nicht sah: Der Review (w3) fand zwei HIGH (F-1 Pflichtfall
  gegen `SPEC-492` Nr. 7 b), F-2 Ausnahme über den Wortlaut von
  [LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen)), die Verifikation
  zusätzlich M-1 (Vergleich nach `ruleVersion` ohne Ordnung). Alle Befunde sind eingearbeitet: F-1 im Entscheid von w1
  (`SPEC-492` Nr. 8 a)), F-2 durch die Freigabe von D1 und das Lastenheft 0.94.0, M-1 durch den Vergleich allein nach
  `causeId` und `causeVersion` (`SPEC-004` l), `SPEC-440` Nr. 2 a)), L-1 durch `SPEC-492` Nr. 8 i), L-2 in der Sicht
  und L-3 in [ADR-0082](../../adr/0082-verbraucher-neben-dem-messaging-adapter-nur-mit-ausdruecklicher-erklaerung.md).
- **Was ging anders als geplant:**
  - Die Festlegung zum überholten Wert wurde dreimal gewechselt (`jobId`, dann `causeId`, `causeVersion` und
    `ruleVersion`, zuletzt allein Ursache und deren Version): Jede Korrektur eines Befunds brachte die nächste Lücke.
  - Die Einarbeitung nach der Verifikation (`22d47d22`, `1717425a`, `70c215cf`, `92a27078`, `2fe0bc52`, Plan
    `14706593`) las kein zweiter Kontext nach; die Verifikation nennt den Stand `c9df2f2a`. Gelesen ist sie von der
    Closure (Planner), nicht von einem Verifier.
  - Offen bleibt aus der Verifikation I-3: Ob ein `COMPLETED`-Auftrag ohne Wertänderung („schreibt kein Objekt“,
    `SPEC-004` j)) den Wert überholt, sagt `SPEC-004` l) nicht.
  - Die Urteile des Architects zu F-1, F-2 und F-4 liegen nur als Plan-Änderung vor (I-1); kein eigenes Artefakt.
  - `make gates` lief hier auf dem Stand der Closure (Exit 0), nicht auf dem der Verifikation; der Slice ändert allein
    Markdown, die Durchstiche verlangt [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)
    Nr. 3 a) nicht.
- **Steering-Loop-Eintrag:** Die Einarbeitung eines Befunds in die Spezifikation wird von einem zweiten Kontext
  nachgelesen, bevor der Slice schließt; die Verifikation gilt für den Stand, den sie nennt (gezählt, nicht verkörpert:
  `BEO-ALL/korrektur-erzeugt-neue-luecke`, `BEO-ALL/sicht-satz-widerspricht-spec-nach-festlegung`). Benannte
  Spec-Lücke: der überholte Wert ohne Wertänderung (I-3), getragen von `slice-174`.
- **Beobachtungs-Register (`../observations/`):** Vorhandene Klassen zitiert, je mit `evidence/slice-020.md`:
  `BEO-ALL/korrektur-erzeugt-neue-luecke` (F-4 → M-1), `BEO-ALL/sicht-satz-widerspricht-spec-nach-festlegung` (L-2),
  `BEO-ALL/zusage-ohne-prueffall` (L-1, F-5) und `BEO-ALL/pflichtfall-widerspricht-der-zusage` (F-1). Kein Zähler
  gesetzt; `BEO-ALL/pflichtfall-widerspricht-der-zusage` erreicht damit 3×, und die Zuweisung eines Ausgangs liest die
  nächste Welle-Closure.
- **Folge-Slices:** `slice-174` (Überholter Wert ohne Wertänderung und Nachlesen der Einarbeitung) — eine Datei in
  `open/`. Die Hinnahmen brauchen keinen Slice; sie tragen den Operator (Annahme von
  [ADR-0082](../../adr/0082-verbraucher-neben-dem-messaging-adapter-nur-mit-ausdruecklicher-erklaerung.md)
  und
  [ADR-0083](../../adr/0083-verwerfen-quarantaenierter-neuberechnungsauftraege-mit-unbestimmtem-wert.md)).
- **Risiken aus §6:** Alle zehn tragen einen Ausgang: neun entfallen, einer akzeptiert (Wert bleibt unbestimmt ohne
  Bestätigung, Träger der Trigger von
  [ADR-0083](../../adr/0083-verwerfen-quarantaenierter-neuberechnungsauftraege-mit-unbestimmtem-wert.md)); die Hinnahmen
  der Bedrohungen stehen beim Operator (siehe
  Gegenstand).

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** keine Treffer.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
