# Slice slice-564: Modulverzeichnis und Bindung beim Löschprotokoll bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) ·
[LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c) ·
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
· [LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene) ·
[ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 3, Nr. 6
(allein die Pflicht der Ports aus `requiredPorts`) und Nr. 7.

**Berührte Spec-Stellen:** `SPEC-428` Nr. 1 und Nr. 8 mit a) und b) · `SPEC-446` Nr. 5 (`blf_installation_module`) ·
`SPEC-125` g) (8) und (9) · `SPEC-301` Nr. 5 b) · `SPEC-341` Nr. 1 i) (Tabelle `requiredPorts`, ohne die Zeilen
zu `RestrictionLogArchive` und `IamRestrictionLedger`) · `SPEC-362` Nr. 5 a) · `SPEC-411` Nr. 1.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-19.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

Herkunft: Bau-Träger der Folgepflicht von
[ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 3 und 7,
festgelegt in [slice-558](../in-progress/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md) §3,
Zeile F01c.

**Bedrohung, im Wortlaut**
([ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 3): Ein
Prozess ohne `open-iam-provisioning` wendet einen Eintrag des Löschprotokolls an und verwirft den offenen Auftrag einer
gelöschten Identität nicht; ihre Werte bleiben im Auftrag
([LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)). Ein Löschlauf eines Mandanten
ohne ein Modul erreicht dessen Tabellen nicht.

**Ziel:**

- Die Datenhaltung führt das Modulverzeichnis `blf_installation_module`. Jede Initialisierung trägt vor dem ersten
  Schreiben jedes Modul ihrer Komposition ein, das eine Schemaressource liefert oder Typen registriert.
- Ist im Mandanten ein Eintrag des Löschprotokolls anzuwenden, ist jedes Modul des Verzeichnisses Pflicht; ein nicht
  lesbares Verzeichnis lässt die Initialisierung scheitern (fail-closed). Die Typregel nach Objekttypen entfällt.
- Der Löschlauf eines Mandanten läuft allein in einem Prozess mit jedem Modul des Verzeichnisses; sonst schreibt er
  nichts, meldet `WARN` und die Metrik.
- `ModuleRegistry.deregister(artifactName): DEREGISTERED | IN_USE` trägt ein Modul aus, wenn keine seiner Tabellen
  und keiner seiner Typen in irgendeinem Mandanten einen Datensatz führt.
- Die Pflicht der Ports folgt aus `requiredPorts` der Teilnehmer (`SPEC-341` Nr. 1 i)), nicht aus dem Namen eines
  registrierten Typs.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `replayDeletion` und das Anwenden des Löschprotokolls selbst —
  [slice-315](slice-315-archivwiederanwendung-vor-freigabe-anbinden.md); dieser Slice prüft die Bindung davor, und
  slice-315 wendet danach an (§4 dort).
- Bindung beim Einschränkungsprotokoll, `keepsRestrictionLog`, `keeps_restriction_log`, die Zeilen zu
  `RestrictionLogArchive` und `IamRestrictionLedger` und das Wiederanwenden als `unknown`
  ([ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 5 und 6) —
  [slice-565](slice-565-bindung-beim-einschraenkungsprotokoll-und-wiederanwenden-als-unknown-bauen.md), weil das
  Einschränkungsprotokoll erst slice-534 baut.
- Eine technische Sperre des Austragens gegen laufende Prozesse —
  [slice-560](slice-560-austragen-eines-moduls-gegen-laufende-prozesse-sperren.md); hier hält sie die Betreiberanleitung
  ([ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md), Konsequenzen,
  Grenze).
- DDL beim Austragen — das Framework führt kein DDL aus (`SPEC-256`).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Verzeichnis und Bindung: `blf_installation_module` in beiden Persistenzadaptern, Eintragen vor dem ersten
      Schreiben. Initialisierungsfall: Eine Komposition mit `open-iam-provisioning` initialisiert und legt einen
      Auftrag zu O an, der Mandant führt kein `account`; Löschprotokoll mit O, Komposition ohne
      `open-iam-provisioning`: `InitializationFailed` `PORT_NOT_CONFIGURED` ohne Schreiben; ebenso ohne jeden Datensatz
      des Moduls im Mandanten und mit nicht lesbarem Verzeichnis. Gegenprobe: Dieselbe Komposition initialisiert, wenn
      das Verzeichnis das Modul nicht nennt. Rot unter „Bindung allein nach Objekttypen“ und „Initialisierung trägt
      nicht ein“.
- [ ] Löschlauf und Austragen: Mandant `DELETION_PENDING` nach `deletionDueAt`, Verzeichnis mit einem Modul außerhalb
      der Komposition: Der Lauf schreibt nichts, der Mandant bleibt `DELETION_PENDING`, ein Logeintrag `WARN` nennt das
      Modul, `iam.tenant.erasure.pending` meldet den Mandanten; mit vollständiger Komposition wird er `DELETED`. Rot
      unter „Löschlauf ohne Prüfung des Verzeichnisses“ und „Auslassen ohne Signal“. Austragen: Modul mit einem
      Datensatz in einem Mandanten `IN_USE`, Eintrag bleibt; ohne Datensatz `DEREGISTERED`, danach läuft der
      Löschlauf ohne das Modul durch. Rot unter „Austragen ohne Prüfung der Tabellen“.
- [ ] Verlangte Ports: `requiredPorts` je Teilnehmer nach der Tabelle in `SPEC-341` Nr. 1 i), ohne die Zeilen des
      Einschränkungsprotokolls. Initialisierungsfall: `open-iam-identity` mit eingeschalteter Ablage ohne
      `DurableMarkArchive`, `open-iam-provisioning` mit registriertem `identity` ohne `IdentityDirectory` bzw. ohne
      `DurableMarkLedger`, je weitere Zeile ein Fall ohne einen ihrer Ports: `PORT_NOT_CONFIGURED` mit dem Namen des
      Ports. Rot unter „Teilnehmer nennt den Port nicht in `requiredPorts`“.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0 ohne Befund der Form.
- [ ] Doku-Update: Die Betreiberanleitung nennt das Austragen und verlangt, jeden anderen Prozess mit dem Modul vorher
      zu beenden.
- [ ] `make gates` grün. `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)); ändert der Diff einen Auslöser nach
      `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die E2E-Targets nach Nr. 1 dort.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben; keine Beobachtung ist ebenfalls eine Antwort in §7.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (Stellen im Kopf) | read | Constraint; die Sätze nach [ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 3 und 7 stehen |
| `blf/core/blf-engine` | update | Modulverzeichnis, Eintragen in der Initialisierung, Bindungsprüfung, `ModuleRegistry.deregister`, Prüfung der `requiredPorts` |
| `blf/adapters/driven/blf-persistence-postgresql`, In-Memory-Persistenz in `blf/testing/blf-testing` | update | Tabelle `blf_installation_module` |
| `iam/application/open-iam-identity`, `open-iam-access`, `open-iam-governance`, `open-iam-provisioning` | update | `requiredPorts` je Zeile der Tabelle |
| Löschlauf eines Mandanten | update | Prüfung des Verzeichnisses, `WARN`, Metrik |
| Testquellen von `blf-engine` und der IAM-Module | neu | Fälle aus §2 |
| Betreiberanleitung unter `docs/user/` | update | Austragen eines Moduls |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-558](../in-progress/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md) liegt in `done/`; die
Sätze nach [ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) stehen
damit auf `main`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Das Eintragen verlangt eine Änderung am Port
  `InitializationParticipant` in `blf-api`; dann geht der Port in einen eigenen Slice davor.
- `in-progress` → `open` (blockiert): Ein Modul schreibt in die Datenhaltung, ohne Schemaressource zu liefern oder Typen
  zu registrieren (Re-Evaluierungs-Trigger von
  [ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md)); dann folgt eine
  Festlegung vor dem Bau.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Fälle aus §2 sind grün und unter ihren Mutationen rot, `ModuleRegistry.deregister` liegt im Hauptquelltext von
`blf-engine`, und §7 enthält den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- [slice-315](slice-315-archivwiederanwendung-vor-freigabe-anbinden.md) beschreibt die Bindung noch „nach Objekten des
  Mandanten“ ([ADR-0129](../../adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md) Nr. 7 a));
  [ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 3 ersetzt sie
  durch das Verzeichnis. Startet slice-315 vor diesem Slice, baut er die abgelöste Regel. **Ausgang:** bei Closure.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks).

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register:** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** und die **vier Pflichtkriterien**.

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (`ALL` in `harness/conventions.md`), die einzige deklarierte Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-19 durchgegangen. Treffer:
`BEO-ALL/festlegung-widerspricht-architekturregel-derselben-spezifikation` (offen) — der Kern prüft keinen Modul- oder
Typnamen, die Pflicht folgt aus Verzeichnis und `requiredPorts`.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
