# Slice slice-023-seite-warteschlangen: Seite zu Aufträgen und Warteschlangen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:** [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen);
[ADR-0055](../../adr/0055-messaging-port-ohne-produktvorgabe.md),
[ADR-0079](../../adr/0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md),
[ADR-0083](../../adr/0083-verwerfen-quarantaenierter-neuberechnungsauftraege-mit-unbestimmtem-wert.md) — die drei
ADRs sind `Proposed` und hier Constraint für das, was die Seiten sagen, nicht Gegenstand.

**Berührte Spec-Stellen:** nur gelesen, keine Änderung an `spec/` und am Lastenheft: `SPEC-004`, `SPEC-005`,
`SPEC-119`, `SPEC-451`, `SPEC-483`, `SPEC-486`, `SPEC-489`, `SPEC-490`, `SPEC-491`, `SPEC-492`, `SPEC-493`,
`SPEC-531`.

Die Entwicklerseite verlinkt je Eintrag weitere Stellen, ebenfalls nur gelesen: `SPEC-140`, `SPEC-183`, `SPEC-222`,
`SPEC-226`, `SPEC-236`, `SPEC-241`, `SPEC-301`, `SPEC-308`, `SPEC-310`, `SPEC-315`, `SPEC-346`, `SPEC-359`,
`SPEC-360`, `SPEC-363`, `SPEC-364`, `SPEC-378`, `SPEC-402`, `SPEC-408`, `SPEC-424`, `SPEC-443`, `SPEC-454`,
`SPEC-462`, und die Lastenheft-Kennungen
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-FA-08](../../../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung),
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
[LH-FA-15](../../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz),
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung),
[LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität),
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung),
[LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog),
[LH-FA-39](../../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung),
[LH-FA-40](../../../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod),
[LH-FA-41](../../../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen),
[LH-FA-42](../../../../spec/lastenheft.md#lh-fa-42--rezertifizierung),
[LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen),
[LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten),
[LH-FA-48](../../../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt),
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[LH-FA-52](../../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte),
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
[LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität).

**Verantwortlich:** Claude Code (Maschine w2, Zweig `slice-023`)

**Autor:** Claude Code. **Datum:** 2026-11-30.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Anwender und Entwickler finden an einer Stelle, welche Aufträge und Warteschlangen das Framework führt und wie
Gescheitertes behandelt wird.

**Aufgabe heißt hier:** ein Eintrag der Hintergrundarbeit, `SPEC-486` für den Kern und `SPEC-531` für die IAM-Module.
Die Seite für Anwender führt die Auftragsarten mit eigenem Zustand: Neuberechnung (`SPEC-004`, `SPEC-489`),
Aktivierung von Regelpaketen
([LH-FA-03.a](../../../../spec/specification.md#lh-fa-03a--recalculation) Nr. 4), Provisionierung
(`SPEC-119` Nr. 3, `SPEC-483`), Prozessinstanzen (`SPEC-005`, `SPEC-491`) und Zustellung der Ausgangsnachrichten
(`SPEC-492`). Die Seite für Entwickler führt jeden Eintrag beider Tabellen mit seinen Kennungen.
Beide Seiten sind **Wegweiser**: Wo eine Anwenderseite Zustände, Fehlercodes und Handlung schon führt
(`komposition.md`, `ziele-und-quellen.md`, `betrieb-messaging.md`), verlinkt sie dorthin und wiederholt nichts, was dort
in anderer Form noch einmal stehen und driften könnte.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Ein Vergleich mit fremden IAM-Produkten — die Dokumente verweisen auf keines.
- Eine gemeinsame Sicht oder Prioritäten über alle Aufträge — das wäre eine neue Anforderung.
- Das Verwerfen von Neuberechnungsaufträgen — Gegenstand von `slice-020`; die Seite verlinkt den Abschnitt, der es
  beschreibt.
- Handlungen der fälligen Arbeit der IAM-Module außer den Provisionierungsaufträgen (Anträge, Quellen, Läufe) — sie
  stehen in ihren eigenen Anwenderseiten; die Seite für Entwickler nennt sie nur mit ihren Kennungen.
- Eine Sicht, Entscheidung oder Metrik, die die Spezifikation nicht führt (Aktivierungsaufträge, Prozessinstanzen in
  `FAILED`, Quarantäne von Provisionierungsaufträgen): die Seite sagt, dass es sie nicht gibt, und erfindet keine; §6
  nennt den Ausgang.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Eine Seite unter `docs/user/` nennt je Auftragsart nach §1 die Zustände, soweit die Spezifikation sie benennt
      (für Aktivierung und Zustellung benennt sie keine; das sagt die Seite), und verweist für die Handlung bei
      Gescheitertem auf den Abschnitt, der sie führt; wo es keine gibt, sagt sie es. Ohne Spec-Kennungen.
- [x] Eine Seite unter `docs/developer/` führt je Eintrag von `SPEC-486` und `SPEC-531` die Kennungen aus Lastenheft
      und Spezifikation.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update in `docs/user/`.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zaehler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **ohne** Wellen-Betrieb hier
      geprüft, im Repo **mit** Wellen von der nächsten Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `docs/user/auftraege-und-warteschlangen.md` | neu (Seite) | Wegweiser je Auftragsart: Zustandsnamen, Zeiger auf die Handlung |
| `docs/user/README.md` | ändern | Eintrag im Wegweiser „Ich will …“ |
| `docs/developer/auftraege-und-warteschlangen.md` | neu (Seite) | Kennungen je Eintrag von `SPEC-486` und `SPEC-531` |

Kein Code, keine Testdatei; geprüft wird mit `make gates`. `spec/` (auch `architecture.md`), Lastenheft und ADRs
bleiben unberührt; es entstehen keine `THR-`, `SEC-`, `E2E-` und keine ADR (Begründung in §6).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-009-spec-review` liegt in `done/`, oder der Nutzer zieht den Slice vor.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Seiten brauchen Angaben, die die Spezifikation nicht
  trägt.
- `in-progress` → `open` (blockiert — Carveout?): Die Spezifikation widerspricht sich zu einem Zustand.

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

- Die Seiten veralten, wenn sich Ports oder Zustände ändern. — **Ausgang:** bei Closure; vorab entschieden:
  akzeptiertes Negativ. Ein Gate für die Zustandsmengen läge außer Verhältnis zu einer Seite, die verlinkt statt
  wiederholt; Träger ist Schritt 7 des Workflows (`AGENTS.md` §6) und das Review des Slice, der einen Port oder
  Zustand ändert. Trigger: Ein Review findet eine Zeile der Seiten gegen die Spezifikation veraltet.

**Entscheidung des Architekten, 2026-12-03** (Plan gegen Spezifikation, Lastenheft und ADRs gelesen, vor dem Code):

- Der Bezug trägt: Die Spezifikation führt Zustände, Übergänge, Ports, Fehlercodes und Metriken zu den fünf
  Auftragsarten (§1). Keine Spec-Festlegung, keine ADR, kein neuer Pflichtfall: Die Seiten legen nichts fest, und
  die Handlungen, die sie nennen, laufen über Ports mit Deny-by-default und Audit. Es entsteht keine Grenze und keine
  Bedrohung; die Kennungen `THR-080` bis `THR-089`, `SEC-102` bis `SEC-110`, `E2E-053` bis `E2E-055` und die ADR-Nummern
  `0085` und `0086` bleiben ungenutzt.
- Die Rückführungen aus §4 sind nicht eingetreten: Die Seiten brauchen keine Angabe, die die Spezifikation nicht trägt,
  und sie widerspricht sich zu keinem Zustand. Drei Stellen, an denen die Spezifikation **nichts** führt, sagt die Seite
  als Ist-Zustand; jede ist ein akzeptiertes Negativ ohne eigene Folgepflicht, weil kein Lastenheft-Kriterium mehr
  verlangt
  ([LH-QA-03](../../../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz) fordert Export, nicht je
  Warteschlange eine Metrik) und die Seite den Befund trägt:
  - Aktivierungsauftrag: kein Zustand, keine Sicht, keine Entscheidung (`ActivationJob` führt `completed` und
    `cursor`); der Worker setzt nach einem Abbruch fort.
  - Prozessinstanz in `FAILED`: Endzustand; `ProcessInstanceQueryPort` liest nur.
  - Quarantäne von Provisionierungsaufträgen: kein Zähler nach `SPEC-490` (er zählt Neuberechnungsaufträge); die
    Metrik für Sperraufträge trägt `wave-005-iam` (Zeile der Roadmap, Befund M-8 aus `slice-015`).
  Trigger für alle drei: Ein Betreiber meldet einen Rückstand, den er ohne Sicht nicht findet.
- Zustände benennt die Spezifikation für drei der fünf Auftragsarten (Neuberechnung, Provisionierung,
  Prozessinstanzen); für Aktivierung und Zustellung führt sie keine, und die Seite sagt es als Ist-Zustand, ohne sie
  zu erfinden (Verifikation L-1).
- Benannte Grenzen und akzeptierte Negative der Seiten, jede ohne eigene Folgepflicht: (a) Der Übergang
  `QUARANTINED` nach `DISCARDED` bei einem Provisionierungsauftrag ohne Entscheidung (Quellobjekt gelöscht) steht nur
  im verlinkten Abschnitt von `ziele-und-quellen.md`, nicht auf der Seite (Verifikation I-1); (b) `docs/developer/`
  hat keinen Index, die Entwicklerseite ist über die Anwenderseite erreichbar (Verifikation I-3, Review F-6).
  Trigger für beide: Ein Review findet, dass ein Leser die Angabe über die Seite nicht findet.
- Die Zustellung kennt keine Quarantäne: Nichts wird verworfen, ein Signal gibt `blf.events.delivery.failed`
  (`SPEC-492` Nr. 3 d) und e)). Die Seite sagt das so und nennt keinen Entscheidungsweg.
- Aussagen aus `Proposed`-ADRs stehen in den Seiten nur, soweit die Spezifikation sie trägt; keine Ordnung von
  Paketversionen (`SPEC-004` l), `SPEC-463`).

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

**Vorbehalt:** Der Planner schreibt diese Notiz und ist kein Reviewer von ihr. Bau, Review, Verifikation und diese
Closure liefen als Subagenten derselben Maschine (w2) in getrennten Kontexten; kein unabhängiger Mensch hat gebaut,
gelesen oder geprüft. Die Änderungen dieser Closure (DoD-Zeile 1 und §6, Satz in `betrieb-messaging.md`, Register)
hat weder ein Review noch eine Nach-Verifikation gelesen.

- **Ergebnis:** Die Anwenderseite
  [`auftraege-und-warteschlangen.md`](../../../user/auftraege-und-warteschlangen.md) führt je Auftragsart die Zustände,
  soweit die Spezifikation sie benennt, und den Zeiger auf die Handlung bei Gescheitertem; die Entwicklerseite
  [`auftraege-und-warteschlangen.md`](../../../developer/auftraege-und-warteschlangen.md) führt 27 von 27 Einträgen von
  `SPEC-486` und `SPEC-531` mit ihren Kennungen. Spezifikation, Lastenheft und ADRs sind unberührt. Kein Produktcode im
  Diff; die Durchstiche nach
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 entfallen. Review
  ([Report](../../../reviews/2026-12-03-slice-023.md), 0 HIGH, 1 MEDIUM, 3 LOW, 5 INFO) und Verifikation
  ([Bericht](../../../reviews/2026-12-03-slice-023-verifikation.md) auf `c7bacbfd`, 0 HIGH, 0 MEDIUM, 1 LOW, 3 INFO)
  liegen unter `docs/reviews/`. `make gates` fuhr die Closure im eigenen Arbeitsbaum auf dem Stand des Inhalts-Commits
  dieser Closure: Exit 0, ohne Pipe gelesen.
- **Was hat funktioniert:** Der Plan schnitt die Seiten als Wegweiser; das Review las die drei „es gibt nichts“-Aussagen
  gegen den Wortlaut der Spezifikation statt der Angabe des Bauers zu glauben, und die Verifikation prüfte die
  Entwicklerseite maschinell (27 von 27, Mengen gleich) und las die Nacharbeit `c7bacbfd` als zweiter Leser ohne neuen
  Widerspruch zu `slice-019`, `slice-020`, `slice-022`.
- **Was ging anders als geplant:**
  - Review F-1 (MEDIUM): Die Seite sagte, ohne Messaging-Adapter stelle das Framework im Prozess zu; die Spezifikation
    bindet das an eine Installation ohne Broker. Behoben in `c7bacbfd`, geprüft von der Verifikation gegen
    `komposition.md`, `betrieb-messaging.md` und `betrieb-restore.md`.
  - F-4 (LOW): Die Zustände der Provisionierung standen fast wortgleich in `ziele-und-quellen.md`; die Seite nennt seit
    `c7bacbfd` nur die Namen und verweist für die Bedeutung. F-2, F-3, F-5, F-6, F-8, F-9 sind in `c7bacbfd`
    eingearbeitet, F-7 (Hash der Anfrage löst nicht auf) betraf keinen Repo-Inhalt.
  - Verifikation L-1 (LOW): Die erste DoD-Zeile verlangte Zustände je Auftragsart, die Spezifikation benennt für
    Aktivierung und Zustellung keine; die Zeile sagt jetzt „soweit die Spezifikation sie benennt“, §6 führt die
    Aussage zur Zustellung neben den drei anderen.
  - I-2: `docs/user/betrieb-messaging.md` sagte unbedingt „Ohne Adapter arbeitet das Framework mit einer persistenten
    lokalen Warteschlange“. Gelesen gegen `SPEC-486` (Zeilen `EVENT_PROCESSING`, `EVENT_DELIVERY`) und `SPEC-492` Nr. 7
    b): Die Aussage ist für eine Installation mit Broker falsch, dort stellt kein Prozess ohne Adapter zu. Der Satz
    trägt jetzt die Bedingung „in einer Installation ohne Broker“ und verweist auf
    [Alles in einem JVM-Prozess betreiben](../../../user/komposition.md#alles-in-einem-jvm-prozess-betreiben).
  - I-1 und I-3 sind in §6 als benannte Grenzen mit Trigger geführt, ohne Änderung an den Seiten.
  - **Offen geblieben:** (a) Die Änderungen dieser Closure hat niemand nachgelesen. (b) Ein Test der Aussagen der
    Seiten besteht nicht, sie hängen am Review. (c) Die Aussagen der Seiten gelten gegen die Spezifikation dieses
    Stands; [ADR-0055](../../adr/0055-messaging-port-ohne-produktvorgabe.md),
    [ADR-0079](../../adr/0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md) und
    [ADR-0083](../../adr/0083-verwerfen-quarantaenierter-neuberechnungsauftraege-mit-unbestimmtem-wert.md) sind
    `Proposed`.
- **Berichte:** [Review](../../../reviews/2026-12-03-slice-023.md),
  [Verifikation](../../../reviews/2026-12-03-slice-023-verifikation.md).
- **DoD-Zeilen:** Alle Häkchen tragen Report, Verifikation, den Lauf von `make gates` oder diese Closure. Zeile 1 ist
  mit dem Wortlaut „soweit die Spezifikation sie benennt“ abgehakt, den die Closure nachgezogen hat (L-1). Gegen
  `dod-sagt-ungebautes-zu` geprüft: Keine Zeile sagt zu, was §1 ausschließt.
- **Steering-Loop-Eintrag:** **Geschärfte Regel (gezählt, nicht verkörpert):** Wer in einer Seite einen Weg beschreibt
  (hier die Zustellung im Prozess), liest die Bedingung der tragenden Spezifikations-Stelle im Wortlaut mit und sucht
  danach den Satz in den Nachbarseiten, die denselben Weg nennen; verlinkt statt zitiert eine Seite, bleibt die
  Bedingung trotzdem im Satz (F-1, I-2: derselbe Fehler an zwei Stellen, einer im Diff, einer daneben). Es wurde nichts
  verkörpert, deshalb steht kein Feld `liegt in`. **Benannte Spec-Lücke:** keine; dass die Spezifikation für
  Aktivierung und Zustellung keine Zustände benennt, ist ein Ist-Zustand mit Trigger in §6, keine Lücke mit Träger.
- **Beobachtungs-Register (`../observations/`):** Je Klasse eine Datei `evidence/slice-023.md`, kein Zähler gesetzt:
  - `BEO-ALL/behauptung-ohne-bedingung-der-tragenden-stelle` (neu; F-1, I-2)
  - `BEO-ALL/dod-sagt-ungebautes-zu` (L-1, F-5)
  - `BEO-ALL/kopf-des-plans-hinter-diff-und-dod` (F-8, §6 zur Zustellung)
  - `BEO-ALL/slice-mv-message-ohne-kennung` (der Move dieser Closure)
  Nicht gezählt: `tragende-stelle-ohne-fall` (kein Code, keine Mutationsprobe), `folgepflicht-einer-adr-ohne-traeger`
  (nicht berührt), `uebergebener-befund-ohne-traeger` (I-1 bis I-3 tragen eine Grenze mit Trigger, kein
  Übergabe-Befund).
  **Lese-Schritt:** `slice-mv-message-ohne-kennung` steht mit diesem Slice bei 3× (`slice-007`, `slice-022`,
  `slice-023`) und ist `offen`, also unverkörpert bei 3×; die Zuweisung eines Ausgangs gehört dem Auftraggeber und ist
  hier nicht gesetzt. Die neue Klasse steht bei 1×; die anderen beiden tragen ein verkörpertes `state.md`.
- **Die drei Paarungen:** (a) Anker: kein Feld `liegt in`, nichts verkörpert, leer erfüllt; (b) Folge-Slice: keiner,
  leer erfüllt; (c) Register: die vier Verzeichnisse liegen unter `BEO-ALL/`, jedes mit der Datei
  `evidence/slice-023.md`.
- **Folge-Slices:** keine. **Carveouts:** keiner; kein Gate ist rot.
- **Validation:** nicht nötig. Der Slice ändert Anwenderdoku und Entwicklerseite; Wert für End-Nutzer entsteht beim
  Lesen, und kein Code ändert sich.
- **Risiken aus §6:** (1) Die Seiten veralten, wenn sich Ports oder Zustände ändern: weiter offen als akzeptiertes
  Negativ; Träger Schritt 7 des Workflows und das Review des ändernden Slice, Trigger: Ein Review findet eine Zeile der
  Seiten gegen die Spezifikation veraltet. (2) Aktivierungsauftrag ohne Zustand, Sicht und Entscheidung;
  Prozessinstanz in `FAILED` ohne Handlung; Zustellung ohne Zustände und Quarantäne: akzeptiertes Negativ mit dem
  Trigger „Ein Betreiber meldet einen Rückstand, den er ohne Sicht nicht findet“. (3) Quarantäne von
  Provisionierungsaufträgen ohne Zähler: weiter offen, Träger die Zeile `wave-005-iam` der
  [Roadmap](../in-progress/roadmap.md) (Befund M-8 aus `slice-015`).
  (4) Übergang `QUARANTINED` nach `DISCARDED` nur im verlinkten Abschnitt (I-1) und Entwicklerseite ohne Index (I-3):
  akzeptiertes Negativ mit Trigger aus §6. Eingetreten ist keines; die Rückführungen aus §4 sind nicht eingetreten.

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
