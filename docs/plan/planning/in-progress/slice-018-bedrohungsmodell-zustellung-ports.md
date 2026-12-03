# Slice slice-018: Bedrohungsmodell zur Zustellung im Prozess, zu vorgemerkten Ereignissen und neuen Ports

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus
`open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD
bleiben leer.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-13](../../../../spec/lastenheft.md#lh-fa-13--nachvollziehbares-threat-modeling),
[LH-QA-12](../../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates),
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
[LH-QA-03](../../../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz),
[LH-RB-03](../../../../spec/lastenheft.md#lh-rb-03--telemetrie-über-otlp),
[LH-FA-08](../../../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung),
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten);
[ADR-0011](../../adr/0011-threat-modeling-und-security-architecture.md),
[ADR-0040](../../adr/0040-governance-rollen-anfragen-funktionstrennung.md),
[ADR-0046](../../adr/0046-urheber-und-prozessbefehle.md),
[ADR-0055](../../adr/0055-messaging-port-ohne-produktvorgabe.md),
[ADR-0079](../../adr/0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md),
[ADR-0081](../../adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md).

**Berührte Spec-Stellen:** `SPEC-042`, `SPEC-053`, `SPEC-057`, `SPEC-085` (`E2E-038`), `SPEC-112`, `SPEC-113`,
`SPEC-128`, `SPEC-222`, `SPEC-352`, `SPEC-383`, `SPEC-462`, `SPEC-489`, `SPEC-491`, `SPEC-492` (geändert); `SPEC-004`,
`SPEC-040`, `SPEC-049`, `SPEC-255`, `SPEC-386`, `SPEC-402`, `SPEC-454`, `SPEC-455`, `SPEC-456`, `SPEC-458` (gelesen);
`ARC-004`, `ARC-008`, `ARC-012`, `ARC-015`, `ARC-056`, `ARC-057`, `ARC-058` (die Datenfluss-Sicht der Sicherheit zeigt
sie neu verbunden).

**Verantwortlich:** open-iam-w1 (Agent), Zweig slice-018.

**Autor:** Claude Code. **Datum:** 2026-11-30.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Das STRIDE-Register und die Security-Impact-Bewertung führen die Zustellung im Prozess, die vorgemerkten
Ereignisse, die neuen Ports und die Aktion `process.read`, und jede Bedrohung hat einen Ausgang.

Bedrohungen ohne Eintrag im Register:

- Ein Verbraucher im Prozess erhält die Ereignisse aller Mandanten ohne Sicherheitskontext (Zustellung im Prozess).
- Ein Verbraucher, der dauerhaft nicht annimmt, lässt die offenen Zeilen der Outbox ohne Grenze wachsen.
- Ein Prozess mit versehentlich gebundenem Messaging-Adapter setzt das Merkmal des Brokers, und die Zustellung im
  Prozess steht dauerhaft.
- Eine festgelegte andere Form der Korrelationskennung lässt Personendaten in Ereignisse, Audit und Protokoll gelangen,
  wo sie nicht löschbar sind.
- Wer die Korrelationskennung eines fremden Vorgangs wiederverwendet, lässt dort einen Warteschritt durch sein Ereignis
  erfüllen (vorgemerkte und erwartete Ereignisse).
- Der Bestand erwarteter Ereignisse wächst mit jeder Änderung und hält Urheber für die Dauer der Aufbewahrungsfrist.
- `process.read`, `schema.read` mit der Abhängigkeitsanalyse und die Liste der Neuberechnungsaufträge legen Abläufe,
  Regelstruktur und Objektkennungen offen.
- Die Wiederaufnahme eines Neuberechnungsauftrags schreibt einen Wert, an dem ein Recht hängt.
- Ein manipulierter aktiver Stand oder ein manipuliertes Berechtigungsmodell erzeugt je abgewiesenem Vorgang ein
  Audit-Ereignis ohne Obergrenze.

Aus der Closure von `wave-009-spec-review` (Re-Evaluierung von
[ADR-0011](../../adr/0011-threat-modeling-und-security-architecture.md), Befund M-7 des Berichts zu `slice-017`):
Workflow-Engine, Telemetrie-Export und Prüfpunkt-Schlüssel haben keinen eigenen Fluss bzw. keine eigene Bedrohung.

Dazu der Befund M-16 des Berichts zu `slice-017`: Die Metriken der Prüfpunkte sind die Quelle der Meldung eines
Signaturausfalls (`SPEC-222` Nr. 2 e)); ohne Observability-Adapter fällt das Signal aus, und kein Satz verlangt
ersatzweise einen Logeintrag. Die Bedrohung „Ausfall des Signals“ steht im Register mit ihrem Ausgang (erster Punkt der
DoD).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Umsetzung in Code — es gibt noch keinen; die Wellen der Roadmap bringen Ports und Adapter.
- Eine Änderung der entschiedenen Mechanik (Zustellung, Vormerken, Merkmal des Brokers) — dafür braucht es eine
  eigene Entscheidung; dieser Slice bewertet und führt den Ausgang.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Je Punkt der Liste in §1 steht ein Ausgang fest: gemindert (Anforderung oder Kriterium mit Prüfung, bei
      Architektur-Wirkung mit ADR), hingenommen (ADR mit Begründung und Re-Evaluierungs-Trigger) oder mit Begründung
      weiter offen in einem Folge-Slice.
- [ ] Bedrohungsregister, Datenflüsse und Negativtests entsprechen dem Ausgang.
- [ ] Die Security-Impact-Bewertung zu den Änderungen liegt vor.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review.
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine Beobachtung“ in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` | update | Datenflüsse, Register, Negativtests |
| `spec/architecture.md` | update | Datenfluss der Zustellung im Prozess |
| `docs/plan/adr/` | Vorschlag, geschrieben als [ADR-0081](../../adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md) (`Proposed`) | Entscheidung je hingenommener Bedrohung |
| `docs/user/` | update | Betreiberpflichten (`komposition.md`, `betrieb-audit.md`, `betrieb-restore.md`, `regelpakete.md`, `autorisierung-einrichten.md`) |

**Fortschreibung (Lauf):** Ausgang je Punkt aus §1; ADRs schreibt der Architect, dieser Lauf nennt sie als Vorschlag.
Das Register führt die Bedrohungen als `THR-064` bis `THR-076`, die Pflichtfälle als `SEC-87` bis `SEC-98`; geschrieben
ist die ADR, die Spalte „Stelle“ nennt sie je Punkt (Nachzug nach dem Review: F-8).

| Punkt (§1) | Ausgang | Stelle |
|---|---|---|
| Verbraucher im Prozess erhält die Ereignisse aller Mandanten | hingenommen, [ADR-0081](../../adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md) (a) | `THR-064`, `SEC-87`, `komposition.md` |
| Verbraucher nimmt nicht an, die Outbox wächst | hingenommen, [ADR-0081](../../adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md) (b) | `THR-065`, `SEC-88`, `komposition.md` |
| Versehentlich gebundener Messaging-Adapter | gemindert durch den Weg zurück, den [ADR-0079](../../adr/0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md) (`Proposed`) entscheidet | `THR-066`, `SEC-89`, `SEC-86` |
| Andere Form der Korrelationskennung | hingenommen, [ADR-0081](../../adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md) (c) | `THR-067`, `SEC-90`, `komposition.md` (Pflicht bestand) |
| Wiederverwendete Korrelationskennung erfüllt einen Warteschritt | hingenommen, [ADR-0081](../../adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md) (d) | `THR-068`, `SEC-91`, `SPEC-462` Nr. 6 c) (Satz zum Mandanten), `komposition.md` |
| Bestand erwarteter Ereignisse wächst | hingenommen, [ADR-0081](../../adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md) (e) | `THR-069`, `SEC-92`, `komposition.md` |
| `process.read`, `schema.read`, Liste der Neuberechnungsaufträge | gemindert | `THR-070`, `SEC-93`, `SPEC-489` Nr. 1, `SPEC-383`, `E2E-038` |
| Wiederaufnahme schreibt einen Wert, an dem ein Recht hängt | gemindert, nichts geändert; Rest hingenommen, [ADR-0081](../../adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md) (g) | `THR-071`, `SEC-94`; die Prüfung auf Vorteile steht in `SPEC-004` h) |
| Audit-Ereignis je abgewiesenem Vorgang ohne Obergrenze | hingenommen, [ADR-0081](../../adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md) (f) | `THR-072`, `SEC-02`, `regelpakete.md` |
| M-7: Workflow-Engine | gemindert; Rest hingenommen, [ADR-0081](../../adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md) (h) | `THR-073`, `SEC-95`, `TB-16`, `DF-27` |
| M-7: Telemetrie-Export | gemindert | `THR-074`, `SEC-96`, `TB-17`, `DF-28` |
| M-7: Schlüssel der Prüfpunkte | gemindert; Rest hingenommen, [ADR-0081](../../adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md) (j) | `THR-076`, `SEC-98`, `A-19`, `TB-18`, `DF-29` |
| M-16: Ausfall des Signals der Prüfpunkte | gemindert; Rest hingenommen, [ADR-0081](../../adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md) (i) | `THR-075`, `SEC-97`, `SPEC-222` Nr. 2 e) und Nr. 3, `SPEC-128`, `SPEC-352` Nr. 4, `betrieb-audit.md` |

Der Ausgang „hingenommen“ gilt erst mit der Annahme von
[ADR-0081](../../adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md)
durch den Operator, der Ausgang zu `THR-066` mit der Annahme von
[ADR-0079](../../adr/0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md); bis dahin stehen
Spezifikation, Register und Anwenderdokumentation den ADRs voraus, und die erste DoD-Zeile ist nicht abgeschlossen.
Kein Ausgang ist „weiter offen“: Roadmap und `open/` bleiben unberührt.

Kein Code, kein Test gebaut: `SEC-87` bis `SEC-98` sind Pflichtfälle, die der Bau erfüllt, und nichts ist rot gesehen.
Die Mutation, die einen Fall rot färbte, steht je Fall im Orakel: `SEC-87` wird rot, wenn die Hülle `causes` oder
einen Attributwert trägt; `SEC-88`, wenn eine Zeile bei `RETRY` entfällt; `SEC-89`, wenn P nach dem Merkmal zustellt;
`SEC-90`, wenn eine Kennung mit `@` gelingt; `SEC-91`, wenn ein Ereignis des Mandanten B die Instanz in A fortsetzt;
`SEC-92`, wenn der Eintrag nach der Frist bleibt; `SEC-93`, wenn `list` den Auftrag eines nicht lesbaren Objekts
nennt; `SEC-94`, wenn die Wiederaufnahme den Urheber nicht in die Prüfung auf Vorteile gibt; `SEC-95`, wenn ein früher
`advance` einen Schritt ausführt; `SEC-96`, wenn der Export bei vollem Puffer blockiert; `SEC-97`, wenn der Logeintrag
je Prüfpunkt fehlt; `SEC-98`, wenn die Prüfung einen Prüfpunkt mit fremdem Schlüssel annimmt; `SEC-02` (zu `THR-072`),
wenn eine Abweisung kein `RULE_PACKAGE_CHANGE` je Vorgang erzeugt. Der engste Sensor ist `make docs-check-host`; er
prüft Form und Verweise, nicht die Wirkung eines Falls.

**Boundary und Negative der `LH-*` im Bezug gegen den Weg:**
[LH-FA-13](../../../../spec/lastenheft.md#lh-fa-13--nachvollziehbares-threat-modeling), Negative („eine neue Trust
Boundary ohne Threat-Model-Eintrag lässt die Freigabe scheitern“): `TB-16` bis `TB-18` und `DF-26` bis `DF-29` stehen je
in mindestens einer Zeile des Registers (`THR-064`, `THR-073` bis `THR-076`); die Gegenprobe ist `TM-01` und `TM-02`
(`SPEC-049`), die dieser Lauf nicht fährt, weil das Gate noch nicht gebaut ist. Boundary („redaktionelle Änderung, kein
Modell-Update“): trifft nicht zu, das Modell ändert sich.
[LH-QA-12](../../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates):
Die Stufe im Register ist die inhärente (`SPEC-113`). Fünf Bedrohungen stehen auf Hoch (`THR-068`, `THR-071`,
`THR-073`, `THR-075`, `THR-076`), jede trägt Gegenmaßnahme und Fall, und alle fünf tragen „Nicht verhindert“ als Rest;
jeder Rest hat einen Ausgang in
[ADR-0081](../../adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md)
(d, g, h, i, j). Die Hinnahme ist keine Risikoakzeptanz: Ob `residualRisk` nach dem bestandenen Fall hoch bleibt,
entscheidet der Security Owner nach `SPEC-039`; setzt er es nicht herab, braucht das Release eine befristete,
signierte Risikoakzeptanz (`SPEC-056`, `SPEC-114` Nr. 4; höchstens 90 Tage, einmal verlängerbar). Der Lauf setzt weder
Stufe noch Datum noch Person.

**Security-Impact-Bewertung** (Form `SPEC-040`; der Reviewer trägt `reviewer` und `reviewedAt` ein, der Lauf schreibt
sie nicht selbst):

| Feld | Wert |
|---|---|
| `changeId` | `slice-018` |
| `changedFlows` | `DF-26`, `DF-27`, `DF-28`, `DF-29` (neu) |
| `changedBoundaries` | `TB-16`, `TB-17`, `TB-18` (neu) |
| `changedPermissions` | `recalculation.resume` verlangt zusätzlich `object.read` (`SPEC-489`, `SPEC-383`); sonst keine |
| `modelUpdateRequired` | ja: `A-19`, `A-20`, `THR-064` bis `THR-076`, `SEC-87` bis `SEC-98` |
| `rationale` | Die Zustellung im Prozess, die Vormerkung erwarteter Ereignisse, `ProcessExecution`, `ObservabilityPort` und `AuditKeyProvider` kreuzen Grenzen, die das Modell nicht führte; die Verschärfung der Liste der Aufträge gleicht sie der Regel an, dass ein nicht lesbares Objekt nicht erscheint |
| `reviewer` | Review zu `slice-018` von `open-iam-w2`, Report `docs/reviews/2026-12-03-slice-018.md`, Stand `3ce4510b` |
| `reviewedAt` | 2026-12-03 |

**Vorschläge an den Architect** (ein Vorschlag, gebündelt, geschrieben als
[ADR-0081](../../adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md);
je Hinnahme Grenze, Warum tragbar, Erneut prüfen, wenn; die Hinnahmen g bis j stehen in der ADR, nicht in dieser
Liste):

1. Eine ADR (`Proposed`), `Bezug:`
   [LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
   [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
   [LH-QA-12](../../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates),
   `Schärft:` `ARC-057`, `ARC-004`, `ARC-008`, `ARC-056`, `SPEC-492`, `SPEC-462` Nr. 6, `SPEC-042` h, `SPEC-041` i:
   Hingenommene Grenzen der Zustellung im Prozess, der Korrelation und der Abweisungen.
   - a) `THR-064`, `ARC-057`: Ein Verbraucher im Prozess erhält die Ereignisse aller Mandanten ohne Sicherheitskontext.
     Warum tragbar: [LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen)
     verlangt dieselbe Hülle wie über einen Messaging-Adapter; sie trägt die Mandantenkennung und weder Werte noch
     Urheber; der Verbraucher ist Code der Anwendung in derselben JVM (`THR-010`), ein Filter an der Zustellung trennte
     ihn nicht von sich selbst. Erneut prüfen, wenn ein Ereignistyp Werte oder Urheber trägt oder ein Verbraucher je
     Mandant angemeldet werden soll (Messgröße: ein Fall).
   - b) `THR-065`, `ARC-057`: Offene Zeilen wachsen ohne Obergrenze, solange ein Verbraucher nicht annimmt. Warum
     tragbar: das Lastenheft verlangt erneute Zustellung, solange er nicht annimmt, und Zählung und Protokoll je
     Versuch; eine Obergrenze verwürfe Ereignisse. Erneut prüfen, wenn die Datenhaltung durch offene Zeilen eines
     Verbrauchers vollläuft (Messgröße: ein Fall) oder das Lastenheft eine Höchstzahl verlangt.
   - c) `THR-067`, `ARC-008`: Die festgelegte andere Form der Korrelationskennung kann Personendaten tragen. Warum
     tragbar: Die Form legt der Betreiber ausdrücklich fest, weil seine Umgebung die Kennungen vergibt; Personendaten in
     einem Zeichenvorrat erkennt kein Muster ohne Fehltreffer
     ([LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)); ohne Festlegung gilt die
     UUID. Erneut prüfen, wenn eine Kennung mit Personenbezug in Audit oder Ereignis auftaucht (Messgröße: ein Fall).
   - d) `THR-068`, `ARC-004`: Wer die Korrelationskennung kennt und im Mandanten ein Ereignis des erwarteten Typs
     auslösen darf, erfüllt einen fremden Warteschritt. Warum tragbar: Die Zuordnung über die Kennung ist die
     entschiedene Mechanik; ein Ereignis zählt allein im Mandanten und erst nach dem Auslöser; es verlangt die
     Berechtigung der Handlung, die es erzeugt, und der Urheber geht in die `causes` der Instanz ein. Erneut prüfen,
     wenn ein fremdes Ereignis eine Freigabe in einem Warteschritt ersetzt hat (Messgröße: ein Fall).
   - e) `THR-069`, `ARC-004`: Der Bestand erwarteter Ereignisse wächst mit den Ereignissen je Frist. Warum tragbar:
     Das Lastenheft lässt erwartete Ereignisse gleich zählen, ob vor oder nach dem Beginn der Instanz; das setzt den
     Eintrag je Ereignis voraus, nicht nur für wartende Typen; Frist wie die der Outbox-Zeile, Eintrag ohne Inhalt.
     Erneut prüfen, wenn der Bestand die Datenhaltung messbar belastet (Messgröße: ein Fall mit Messung) oder die
     Frist wächst.
   - f) `THR-072`, `ARC-056`: Ein veränderter gespeicherter aktiver Stand erzeugt je abgewiesenem Vorgang ein Ereignis
     ohne Obergrenze. Warum tragbar: Voraussetzung ist ein Schreibzugriff auf die Datenhaltung (`THR-011`), der mehr
     erreicht; eine Verdichtung schwiege über Abweisungen. Erneut prüfen, wenn ein Betrieb durch solche Ereignisse
     Platz verliert (Messgröße: ein Fall).
   Geschrieben als
   [ADR-0081](../../adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md)
   (`Proposed`); nach dem Review um die Hinnahmen g bis j (`THR-071`, `THR-073`, `THR-075`, `THR-076`) und die Stufe
   nach
   [LH-QA-12](../../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates) ergänzt.
   Alternativen: Obergrenze oder Verdichtung je Quelle (verwirft oder verschweigt); Verbraucher je Mandant mit
   gefilterter Hülle (verlässt die Hülle des Brokers); Prüfung der Kennung gegen Muster (Fehltreffer); Bindung der
   Warteschritte an Objekt oder Urheber (ändert die Mechanik, braucht eine eigene Entscheidung); Vormerken nur für
   wartende Typen (verliert später angelegte Instanzen). Fitness Function: `SEC-87`, `SEC-88`, `SEC-90` bis `SEC-92`,
   `SEC-02`.

**Entscheidung des Menschen:** Die Annahme von
[ADR-0081](../../adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md)
(Operator) und je Hoch-Zeile die Entscheidung des Security Owners über `residualRisk` bzw. eine Risikoakzeptanz;
dieser Lauf trifft keine. Zwei Optionen, die das Lastenheft ändern würden, sind nicht gewählt: `recalculation.resume`
als entscheidende Handlung
([LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit)
j) führt die Menge abschließend) — Empfehlung dagegen, weil die Wiederaufnahme den Wert nicht wählt und die Prüfung
auf Vorteile greift (`THR-071`); und eine Bindung der Warteschritte an Urheber oder Objekt, die die Mechanik ändert.

**Gelesen wurden:** `spec/specification.md` (`SPEC-004`, `SPEC-005` Nr. 1 bis Nr. 4, `SPEC-039`, `SPEC-040`,
`SPEC-041` h) und i), `SPEC-042`, `SPEC-049`, `SPEC-050`, `SPEC-053`, `SPEC-056`, `SPEC-057` (Kopf, `SEC-01` bis
`SEC-04`, `SEC-85`, `SEC-86`), `SPEC-085` (`E2E-038`, `E2E-044` bis `E2E-048`), `SPEC-112`, `SPEC-113`, `SPEC-115`,
`SPEC-125` b), `SPEC-128`, `SPEC-130` bis `SPEC-132`, `SPEC-222`, `SPEC-255` Nr. 5, `SPEC-267` Nr. 1, `SPEC-300` Nr. 2
und Nr. 10, `SPEC-352` Nr. 1 und Nr. 4, `SPEC-383`, `SPEC-385` (Überblick), `SPEC-386` Nr. 8 und Nr. 9, `SPEC-387`,
`SPEC-402` Nr. 1 bis Nr. 3, `SPEC-418` bis `SPEC-420`, `SPEC-454`, `SPEC-455`, `SPEC-456` Nr. 1 und Nr. 7, `SPEC-458`,
`SPEC-462` Nr. 6, `SPEC-465` (Inhalt der Ereignisse), `SPEC-489`, `SPEC-491`, `SPEC-492`, `SPEC-494`),
`spec/lastenheft.md` ([LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)
Akzeptanzkriterien, [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) d),
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j),
[LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[LH-FA-13](../../../../spec/lastenheft.md#lh-fa-13--nachvollziehbares-threat-modeling),
[LH-QA-12](../../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates)),
`spec/architecture.md` (Sicherheits-Sicht, die Zeilen von `ARC-004`, `ARC-057`, `ARC-058`, Diagramm der Zustellung
ohne Messaging-Adapter), [ADR-0011](../../adr/0011-threat-modeling-und-security-architecture.md),
[ADR-0078](../../adr/0078-hingenommene-handlungen-ueber-zwei-nicht-zugeordnete-identitaeten.md) (Entscheidung,
Alternativen, Trigger), [ADR-0079](../../adr/0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md)
(Kopf und Kontext), [ADR-0077](../../adr/0077-hingenommene-offenlegung-ueber-fehlerkennung-possible-und-weitergabe.md)
und der Index (Aufbau und Index-Zeilen), die Pläne und Berichte zu `slice-008` und `slice-009` (Führung der Ausgänge;
bei den Berichten die Kopfzeilen und die Tabelle der Befunde), der Bericht zu `slice-017` (M-7, M-16) aus dem Archiv
der Welle, `docs/user/` (`komposition.md`, `betrieb-messaging.md`, `betrieb-audit.md`, `betrieb-restore.md`,
`mandanten-verwalten.md`, `regelpakete.md`, `autorisierung-einrichten.md`, je die betroffenen Abschnitte) und
[MR-004](../../../../harness/conventions/MR-004-bedrohungsregister.md). Nicht gelesen: `SPEC-101`, `SPEC-202`,
`SPEC-126`, `SPEC-301` und die Volltexte der Berichte zu `slice-008` und `slice-009`.

**Befund beim Lesen:** `THR-063` stand in der Tabelle der Security-Tests; `slice-019` hat es in der Zwischenzeit ins
Register gezogen. Dieser Lauf hat die Zeile deshalb nicht angefasst.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-012-review-objektmodell-prozesse` liegt in `done/`.

**Rückführungen:**

- `in-progress` → `next`: Die Punkte brauchen getrennte Entscheidungen.
- `in-progress` → `open`: Ein Ausgang braucht eine Änderung des Lastenhefts.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report und Closure-Notiz liegen vor.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Ausgang verlangt eine Änderung der Mechanik, die dieser Slice ausschließt. — **Ausgang:** bei Closure.
-  - Die Ausgänge „hingenommen“ gelten erst mit der Annahme von
  [ADR-0081](../../adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md),
  der zu `THR-066` mit der Annahme von
  [ADR-0079](../../adr/0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md)
  (beide `Proposed`). — **Ausgang:** bei Closure.
- Die Pflichtfälle `SEC-87` bis `SEC-98` sind beschrieben, nicht gebaut; `E2E-038` trägt die Verschärfung von `SPEC-489`
  schon in der Zeile, offen ist der Bau, der den Fall erfüllt. — **Ausgang:** bei Closure.
- Für `THR-068`, `THR-071`, `THR-073`, `THR-075` und `THR-076` (Stufe Hoch) steht die Entscheidung des Security Owners
  über `residualRisk` bzw. eine befristete Risikoakzeptanz aus; ohne sie blockiert das Release-Gate (`SPEC-114` Nr. 4).
  — **Ausgang:** bei Closure.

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

Offen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** Es gilt die Default-Sub-Area `*` aus `harness/conventions.md`; eine feinere
Sub-Area ist dort nicht deklariert.

**Vorgelagert — offene Beobachtungen sichten:** drei Einträge in `*` (je 1×); keiner betrifft diesen Gegenstand.

Alle berührten Sub-Areas GF.
