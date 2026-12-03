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

- [ ] Eine Seite unter `docs/user/` nennt je Auftragsart nach §1 die Zustände und verweist für die Handlung bei
      Gescheitertem auf den Abschnitt, der sie führt; wo es keine gibt, sagt sie es. Ohne Spec-Kennungen.
- [ ] Eine Seite unter `docs/developer/` führt je Eintrag von `SPEC-486` und `SPEC-531` die Kennungen aus Lastenheft
      und Spezifikation.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update in `docs/user/`.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zaehler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **ohne** Wellen-Betrieb hier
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

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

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
