# Slice slice-589: Übergaben zu fehlerhaften Vermerken beim Start anwenden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-64](../../../../spec/lastenheft.md#lh-fa-64--fehlerhafte-vermerke-der-ablage) c), d) und e) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) l) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) ·
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) ·
[ADR-0159](../../adr/0159-ausweg-bei-fehlerhaften-vermerken-der-ablage.md) Nr. 3 und Nr. 4

**Berührte Spec-Stellen:** `SPEC-978` Nr. 1 (`RESOLUTIONS_CONFLICT`), Nr. 5, Nr. 6, Nr. 7 (Vorbehalt und d)) und Nr. 8 ·
`SPEC-979` Nr. 6 (`RESOLVED`) · `SPEC-362` Nr. 5 a) und Nr. 6 · `SPEC-364` Nr. 7 · `SPEC-123` · `SPEC-301` Nr. 5 b) ·
`SPEC-428` Nr. 1 und Nr. 3 f) · `SPEC-980` · Tabelle `iam_mark_resolution` — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-22.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Start wendet eine Übergabe `MARK_RESOLUTION` aus der Ablage genau einmal an, zusammen mit Audit-Ereignis
und Datensatz, auch nach einem Restore. Danach startet die Installation wieder, und der offene Vorbehalt steht in
Bericht, Log und Metrik.

**Herkunft:** [ADR-0159](../../adr/0159-ausweg-bei-fehlerhaften-vermerken-der-ablage.md) und Lastenheft 0.116.0; Review
unter `docs/reviews/` (2026-12-22, `adr-0159-spec-0116`). Es gibt noch kein Release.

**Warum ein eigener Slice:** Er macht den Ausweg wirksam. Er liegt vor dem Werkzeug, damit
[slice-590](slice-590-werkzeug-des-betreibers-fuer-fehlerhafte-vermerke-bauen.md) keinen Eintrag schreibt, den noch
niemand anwendet.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Werkzeug — [slice-590](slice-590-werkzeug-des-betreibers-fuer-fehlerhafte-vermerke-bauen.md). Die Fälle hier
  legen die Übergabe über `append` der Testumgebung an; im Betrieb ist das nach `SPEC-978` Nr. 8 c) unzulässig.
- Keine Wirkung des Vorbehalts — Quellenläufe hält [slice-592](slice-592-quellenlaeufe-bis-zur-bestaetigung-anhalten.md)
  an, die Übernahme von Konten [slice-593](slice-593-uebernahme-von-konten-bis-zur-bestaetigung-anhalten.md). Beide
  erhöhen auch ihre Zähler. Hier entsteht allein die Auskunft `confirmationPending`.
- Kein Bestätigen und kein `FIRST_CONFIRMED` oder `CONFIRMED` —
  [slice-591](slice-591-uebergaben-zu-fehlerhaften-vermerken-bestaetigen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Eintrag:** `MARK_RESOLUTION` hat Form, Prüfung und Geltung nach `SPEC-978` Nr. 5; die Beurteilung berücksichtigt
      `covered`, `supersedes` und `RESOLUTIONS_CONFLICT`. Eine Übergabe außerhalb der Form gilt nicht und wird mit
      `WARN` gemeldet.
- [ ] **Anwenden:** `CORRECT` und `END` wirken nach `SPEC-978` Nr. 6 vor den übrigen Einträgen, je in einer Transaktion
      mit `ARCHIVE_MARK_RESOLUTION` und Datensatz in `iam_mark_resolution`; ohne eines davon wirkt nichts. Ein zweiter
      Start ändert nichts, ein Restore wendet erneut an, und mit dem Mandanten entfallen die Datensätze.
- [ ] **Vorbehalt melden:** `DurableMarkLedger.confirmationPending` nennt ihn je Mandant und Kategorie;
      `markConfirmations`, `WARN` je Mandant und `iam.mark.confirmation.pending` zeigen ihn, bis er endet.

### Abnahme- und Closure-Pflichten

- [ ] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
- [ ] Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor dem Review und nennt Exit und Commit im Bericht:
      Dieser Slice ändert Start oder Verdrahtung der Komposition. Die Läufe an der Closure bleiben geschuldet.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-api/src/main/` (`Archives.kt`, `Audit.kt`, `Lifecycle.kt`) | update | Kategorie, `archiveMark` im Audit, `markConfirmations`; Signaturstand |
| `iam/ports/open-iam-api/src/main/` (`IdentityParticipants.kt`) | update | `MarkResolution`, `MarkResolutionRecord`, `confirmationPending` |
| `iam/application/open-iam-identity/src/main/` (`RecordDurableMarkLedger.kt`, `SourceMarkArchiveReplay.kt`), Schema des Moduls | update | Tabelle `iam_mark_resolution`, Anwenden für die Quellen |
| `iam/application/open-iam-provisioning/src/main/` (`AccountExemptionArchiveReplay.kt`, `RecordAccountExemptions.kt`) | update | Anwenden für die Ausnehmungen |
| `blf/adapters/driven/blf-persistence-postgresql/` (Audit, `fixtures/ddl/`), `blf/testing/blf-testing/` | update | Spalten der Audit-Gruppe, Vertragsfälle, DDL neu erzeugt |
| `referenzanwendung/` (`komposition/`, `resources/schema/`, `src/durchstich/`) | update, neu | Reihenfolge beim Start, Bericht, Log, Metrik; E2E-Fälle |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Prüfformen und rote Mutationen** (Mindestumfang; je Mutation wird mindestens ein Fall rot):

| Prüfform | Umfang hier | Rote Mutationen |
|---|---|---|
| Eintrag und Beurteilung (Unit) | je Feld gültig, fehlend, außer Form; zwei Übergaben gleich und verschieden; `supersedes` einfach und über zwei Stufen | Übergabe außer Form gilt; Widerspruch zweier Übergaben übersehen; `covered` nach Kennung statt nach Digest; eine ersetzte Übergabe wirkt |
| Anwenden (Unit) | `CORRECT` und `END` je Kategorie, mit und ohne Vermerk der Datenhaltung; ungültige `markId`; späterer Eintrag beendet, verschärft, macht erneut fehlerhaft | `END` ohne `ClosedMark`; `CORRECT` übernimmt nur Schärferes; `externalId` bleibt bei anderem Konto; übrige Einträge wirken vor der Übergabe; Audit trägt den Text der `markId` |
| `BES-E2E-063` | Übergabe über die Ablage angelegt; das Szenario mit Werkzeug in slice-590 | Ereignis in einer eigenen Transaktion nach der Wirkung; Fehler des Audits verschluckt |
| Restore (E2E) | Stand vor der Übergabe; zweimaliger Start | der Vorbehalt steht allein im Speicher; zweites Ereignis beim zweiten Start; keine Wirkung nach dem Restore |
| Melden (Unit, E2E) | A mit Quelle, B mit Konto, C ohne | allein der erste Mandant gemeldet; Metrik zählt Mandanten statt Vermerke; Meldung entfällt nach dem ersten Start |

Die Matrix je Eingang und die Satztabelle trägt der Planner vor `next` → `in-progress` hier ein. Die E2E-Fälle laufen in
`make e2e-embedded`, solange es das Target der Identitätsszenarien nicht gibt; dieses baut
[slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-588](slice-588-fehlerhafte-vermerke-der-ablage-vor-der-wirkung-erkennen.md)
liegt in `done/`.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-590](slice-590-werkzeug-des-betreibers-fuer-fehlerhafte-vermerke-bauen.md) beginnt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Quellen und Ausnehmungen gehen nicht in einem Review durch;
  dann bekommen die Ausnehmungen einen eigenen Slice.
- `in-progress` → `open` (blockiert): `open-iam-provisioning` kann Übergabe, Datensatz und Audit nicht über
  `DurableMarkLedger` in einer Transaktion schreiben.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Zwischen diesem Slice und slice-592 und slice-593 wirkt eine Übergabe, ohne dass der Vorbehalt etwas anhält. Ohne
  Werkzeug schreibt sie allein, wer die schreibende Rolle der Ablage besitzt. — **Ausgang:** bei der Closure.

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

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-api`, `open-iam-api`,
`open-iam-identity`, `open-iam-provisioning`, die Persistenz und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-22, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/abschliessende-liste-unvollstaendig` und
`BEO-ALL/modultabellenherkunft-nach-restore-unbelegt`.

Alle berührten Sub-Areas GF.
