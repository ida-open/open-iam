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
- [x] Bedrohungsregister, Datenflüsse und Negativtests entsprechen dem Ausgang.
- [x] Die Security-Impact-Bewertung zu den Änderungen liegt vor.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review.
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine Beobachtung“ in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind geprüft.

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
| Versehentlich gebundener Messaging-Adapter | gemindert durch den Weg zurück, den [ADR-0079](../../adr/0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md) (`Proposed`) entscheidet | `THR-066`, `SEC-89` |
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
Kein Punkt der Liste ist „weiter offen“ in einem Folge-Slice; die Entscheidung des Security Owners zu den fünf
Hoch-Resten trägt die Zeile `wave-008-release` der Roadmap (Nachzug der Closure).

**Nachzug nach der Verifikation** (`docs/reviews/2026-12-03-slice-018-verifikation.md`): `reviewer` und `reviewedAt`
der Bewertung stehen; die Vorschlagsliste verweist auf die ADR; `THR-066` nennt allein `SEC-89`; `THR-075` nennt den
verworfenen Export mit Adapter in der Maßnahme und sagt, dass kein Fall ihn fährt; die ADR nennt die Anwenderdoku auch
für (g), (h), (j) und im Feld `Schärft:` den Observability-Port; die Historie führt den Mandantensatz in einer eigenen
Zeile. Offen bleibt, was die Closure braucht: Annahme der ADRs, Entscheidung des Security Owners, Register.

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

**Vorschlag an den Architect** (ein Vorschlag, gebündelt, geschrieben als
[ADR-0081](../../adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md),
`Proposed`): Hingenommene Grenzen der Zustellung im Prozess, der Korrelation und der Abweisungen sowie der vier
Hinnahmen nach dem Review (`THR-071`, `THR-073`, `THR-075`, `THR-076`). Bezug, Schärft, Grenze, Warum tragbar,
Trigger, Alternativen und Fitness Function stehen in der ADR, nicht hier; eine zweite Fassung driftete gegen sie.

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

- Ein Ausgang verlangt eine Änderung der Mechanik, die dieser Slice ausschließt. — **Ausgang:** entfallen. Kein Punkt
  verlangte sie; die zwei Optionen, die das Lastenheft oder die Mechanik änderten (`recalculation.resume` als
  entscheidende Handlung, Bindung der Warteschritte an Urheber oder Objekt), sind nicht gewählt, ihre Reste stehen als
  Hinnahme (g) und (d) in
  [ADR-0081](../../adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md);
  die Hinnahme gilt erst mit der Annahme (nächster Punkt).
- Die Ausgänge „hingenommen“ gelten erst mit der Annahme von
  [ADR-0081](../../adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md),
  der zu `THR-066` mit der Annahme von
  [ADR-0079](../../adr/0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md) (beide `Proposed`). —
  **Ausgang:** weiter offen bis zur Annahme durch den Operator; die erste DoD-Zeile bleibt bis dahin offen. Träger: die
  Entscheidung über
  [ADR-0081](../../adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md) und
  [ADR-0079](../../adr/0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md).
- Die Pflichtfälle `SEC-87` bis `SEC-98` sind beschrieben, nicht gebaut; `E2E-038` trägt die Verschärfung von `SPEC-489`
  schon in der Zeile, offen ist der Bau, der den Fall erfüllt. — **Ausgang:** weiter offen. Träger: die Zeile
  `wave-007-kompositionen` der Roadmap (Umfang „E2E“ und „Sicherheitsfälle“); die Fälle laufen gegen Code, den die
  Wellen davor bauen.
- Für `THR-068`, `THR-071`, `THR-073`, `THR-075` und `THR-076` (Stufe Hoch) steht die Entscheidung des Security Owners
  über `residualRisk` bzw. eine befristete Risikoakzeptanz aus; ohne sie blockiert das Release-Gate (`SPEC-114` Nr. 4).
  — **Ausgang:** weiter offen. Träger: die Entscheidung des Security Owners, geführt in
  [ADR-0081](../../adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md)
  („Offen“) und im Halbsatz der Zeile `wave-008-release` der Roadmap samt Eintrag im Drift-Log; ein Slice entsteht dafür
  nicht, weil keine Arbeit anfällt, die ein Lauf tut.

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

- **Was hat funktioniert:** Plan, Entscheidung und Spezifikation sind vor dem Code geschnitten; es gibt keinen
  Produktcode im Diff. Review ([Review](../../../reviews/2026-12-03-slice-018.md), w2, Stand `3ce4510b`) und
  Verifikation ([Verifikation](../../../reviews/2026-12-03-slice-018-verifikation.md), w3, Stand `c5aafdd9`) liefen auf
  anderen Maschinen als der Bau (w1). Alle 13 Punkte aus §1 haben einen Ausgang mit Ort. `make gates` ist im
  Closure-Lauf auf `0a1b922f` mit dem Inhalt der Closure grün (Exit 0).
- **Was ging anders als geplant:**
  - Review F-1 bis F-8 (3 MEDIUM, 5 LOW): Hinnahme einer Hoch-Bedrohung ohne den Weg des Lastenhefts, der Rest einer
    gemilderten Hoch-Zeile ohne Ausgang, eine Ursache von `THR-075` ohne Maßnahme, ein Logfeld der Installation ohne
    Eintrag in der Feldliste, Scope gegen Lauf, Zuordnung nur in einer Richtung, Trigger ohne Schwelle, ein Ausgang ohne
    auflösbaren Ort. Eingearbeitet; aus der Hinnahme der Reste entstand die Grenze (g) bis (j) in
    [ADR-0081](../../adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md).
  - Verifikation M-1 (MEDIUM): `reviewer` und `reviewedAt` der Security-Impact-Bewertung fehlten; nachgetragen.
    L-1 bis L-6 (LOW) und I-1 bis I-6 sind eingearbeitet bis `0a1b922f`; L-6 (Historie-Zeile nachträglich geändert) ist
    ein Protokollbruch geringen Schadens und bleibt, die Zeile ist zweizellig.
  - **Offen geblieben:** (a)
    [ADR-0081](../../adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md)
    und [ADR-0079](../../adr/0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md) sind `Proposed`; die
    Annahme liegt beim Operator. Deshalb bleibt die erste DoD-Zeile offen: „hingenommen“ gilt erst mit der Annahme, bis
    dahin stehen Spezifikation, Register und Anwenderdokumentation den ADRs voraus. Lehnt der Operator ab, stehen die
    Grenzen ohne ADR dort. (b) Für `THR-068`, `THR-071`, `THR-073`, `THR-075` und `THR-076` (Hoch) entscheidet der
    Security Owner über `residualRisk` oder eine befristete Risikoakzeptanz; Träger:
    [ADR-0081](../../adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md)
    („Offen“) und der Halbsatz der Zeile `wave-008-release` der Roadmap, die das Release-Gate (`SPEC-114` Nr. 4) trägt.
    Kein Slice. (c) `SEC-87` bis `SEC-98` und `E2E-038` sind Soll, kein Code fährt sie; Träger: Zeile
    `wave-007-kompositionen` der Roadmap.
  - **Akzeptiertes Negativ, ohne Träger** (INFO, keine Lücke): Verifikation I-5 und Review I-2 — `THR-076` nennt den
    untergeschobenen Schlüssel als Grenze ohne Fall, `THR-070` und `THR-074` (Mittel) tragen „Nicht verhindert“ ohne
    eigene Hinnahme; [`LH-QA-12`](../../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates)
    verlangt sie nur für Hoch und Kritisch. Verifikation I-6 — die Zahlen im Summary des Reviews gelten für den Stand
    `89d449f1`; ein Report ist ein Protokoll und wird nicht nachgeführt.
- **Berichte:** [Review](../../../reviews/2026-12-03-slice-018.md) (0 HIGH, 3 MEDIUM, 5 LOW, 7 INFO),
  [Verifikation](../../../reviews/2026-12-03-slice-018-verifikation.md) (0 HIGH, 1 MEDIUM, 6 LOW, 6 INFO). Die
  Closure ist von einem Planner geschrieben, der seine eigene Notiz nicht reviewt.
- **Folge-Slices:** keiner. **Carveouts:** keiner; kein Gate ist rot. **Validation:** nicht nötig; der Slice ändert
  Spezifikation, Entscheidung und Anleitung, ein Wert für End-Nutzer entsteht erst mit dem Code.
- **Risiken aus §6:** (1) Änderung der Mechanik: entfallen. (2) Annahme von
  [ADR-0081](../../adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md) und
  [ADR-0079](../../adr/0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md): weiter offen bis zur
  Annahme. (3) Pflichtfälle `SEC-87` bis `SEC-98` nicht gebaut: weiter offen, Träger `wave-007-kompositionen`. (4)
  Entscheidung des Security Owners zu fünf Hoch-Resten: weiter offen, Träger
  [ADR-0081](../../adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md) und
  `wave-008-release`.
- **Beobachtungs-Register** (Zähler folgen den Evidence-Dateien; nichts gesetzt): fünf vorhandene Klassen zitiert, je
  `evidence/slice-018.md`:
  [`BEO-ALL/abweichung-gedeckt-von-proposed-adr`](../observations/BEO-ALL/abweichung-gedeckt-von-proposed-adr/observation.md)
  (6×, `verkörpert`),
  [`BEO-ALL/korrektur-erzeugt-neue-luecke`](../observations/BEO-ALL/korrektur-erzeugt-neue-luecke/observation.md) (27×,
  `verkörpert`),
  [`BEO-ALL/kopf-des-plans-hinter-diff-und-dod`](../observations/BEO-ALL/kopf-des-plans-hinter-diff-und-dod/observation.md)
  (11×, `verkörpert`), [`BEO-ALL/zusage-ohne-prueffall`](../observations/BEO-ALL/zusage-ohne-prueffall/observation.md)
  (11×, `verkörpert`) und
  [`BEO-ALL/kennung-der-bedrohung-fuehrt-auf-anderen-gegenstand`](../observations/BEO-ALL/kennung-der-bedrohung-fuehrt-auf-anderen-gegenstand/observation.md)
  (3×, Stand `offen`, erreicht mit diesem Slice 3×). Keine neue Klasse.
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert):** Eine ADR, die den
  Rest einer Bedrohung der Stufe Hoch hinnimmt, nennt in derselben Entscheidung den Weg des Lastenhefts (Security Owner
  setzt `residualRisk` herab oder führt eine befristete Risikoakzeptanz) und den Träger dieser Entscheidung als Kennung;
  das Lastenheft wird mit Stufe und Frist wiedergegeben, nicht auf „je Bedrohung“ gekürzt (F-1, F-2). Verkörpert wurde
  davon nur der Träger dieses Falls (Halbsatz und Drift-Log-Zeile der Roadmap, Zeile `wave-008-release`); keine Datei
  einer Regel. **Benannte Lücke:** Die Entscheidung des Security Owners hat bis zum Gate `threat-model-check`
  (`SPEC-049`, `wave-008-release`) keinen Sensor; bis dahin hält sie nur der Trigger-Audit der Welle-Closure.
  **Beobachtung:** Das Einarbeiten eines Befunds ließ in vier Fällen die Nachbarstelle stehen (L-1, L-2, L-4, L-6): vor
  dem Nachzug eines Befunds dieselbe Klasse in der ganzen Datei suchen.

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
