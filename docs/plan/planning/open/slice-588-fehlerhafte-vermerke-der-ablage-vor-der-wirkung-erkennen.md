# Slice slice-588: Fehlerhafte Vermerke der Ablage vor der Wirkung erkennen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-64](../../../../spec/lastenheft.md#lh-fa-64--fehlerhafte-vermerke-der-ablage) a), b) und g) ·
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) („Ablage außerhalb der
Datenhaltung“) · [LH-FA-57](../../../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[ADR-0159](../../adr/0159-ausweg-bei-fehlerhaften-vermerken-der-ablage.md) Nr. 2

**Berührte Spec-Stellen:** `SPEC-978` Nr. 1 · `SPEC-411` Nr. 1, Nr. 5 und Nr. 9 · `SPEC-362` Nr. 1, Nr. 5 und Nr. 6 c)
bis f) · `SPEC-364` Nr. 7 f) · `SPEC-428` Nr. 1 und Nr. 3 f) · `SPEC-557` Nr. 2 · `SPEC-655` Nr. 2 · `SPEC-500`
(`DMA-CT-05`) · `QUE-E2E-059` — gelesen, nicht geändert.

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

**Ziel:** Der Start beurteilt jeden Vermerk der Ablage ganz, bevor ein Eintrag von ihm wirkt. Die Ablage liefert auch
Zeilen, die sie nicht lesen kann. Beschädigte Einträge halten den Start in jeder Kategorie an, und Einträge zu einem
unbekannten Mandanten meldet er als Zahl.

**Herkunft:** [ADR-0159](../../adr/0159-ausweg-bei-fehlerhaften-vermerken-der-ablage.md) und Lastenheft 0.116.0; Review
unter `docs/reviews/` (2026-12-22, `adr-0159-spec-0116`). Es gibt noch kein Release.

**Warum ein eigener Slice:** Er ist die gemeinsame Grundlage: Werkzeug und Start rufen später dieselbe Beurteilung. Er
wirkt auch allein, denn heute kann ein Vermerk schon teilweise gewirkt haben, wenn sein nächster Eintrag den Start
beendet. Der Start hält auch heute an; deshalb eilt der Slice nicht vor die Fachdomänen-Trennung.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Eintrag `MARK_RESOLUTION` und kein Grund `RESOLUTIONS_CONFLICT` — sie entstehen mit der Übergabe in
  [slice-589](slice-589-uebergaben-zu-fehlerhaften-vermerken-anwenden.md).
- Keine Anzeige für den Betreiber — `inspect` baut
  [slice-590](slice-590-werkzeug-des-betreibers-fuer-fehlerhafte-vermerke-bauen.md). Aus `QUE-E2E-059` liegt der Teil
  mit `inspect` dort.
- Keine neuen Kategorien der Sicherheitsmodule — ihre Leser bauen
  [slice-538](slice-538-vertrauensanker-widerruf-und-notfallentzug-bauen.md) und
  [slice-540](slice-540-trust-infrastruktur-neubewertung-und-schutzoperation-bauen.md). Hier kommt allein die Regel für
  unlesbare Einträge dazu.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Lieferung und Zählung:** `DurableMarkArchive` liefert eine unlesbare `op` als `UNKNOWN` mit gelesener Nutzlast
      und Einträge ohne Mandanten zu ihrer Kategorie, `append` weist `UNKNOWN` ab, und `counts` zählt seitenweise je
      Mandant und Kategorie. `DMA-CT-05` besteht gegen Double und `blf-archive-postgresql`.
- [ ] **Beurteilung vor der Wirkung:** `ArchivedMarkHandler` liest alle Einträge eines Vermerks und den Stand der
      Datenhaltung, auch über Seitengrenzen, und nennt genau die Gründe aus `SPEC-978` Nr. 1. Umsetzungen haben
      `open-iam-identity` und `open-iam-provisioning`; der Start ruft sie. Von einem fehlerhaften Vermerk wirkt kein
      Eintrag.
- [ ] **Halt und Meldung:** Beschädigte Einträge nach `SPEC-978` Nr. 1 c) und d) und unlesbare Einträge der übrigen
      gelesenen Kategorien nach `SPEC-411` Nr. 5 beenden den Start mit `ARCHIVE_CONFIGURATION_INVALID`. Der unbekannte
      Mandant hält nicht an; Bericht und `WARN` nennen die Zahl, kein Ausgang den gelesenen Text. `QUE-E2E-059` belegt
      es.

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
| `blf/ports/blf-api/src/main/` (`Archives.kt`, `Lifecycle.kt`) | update | `UNKNOWN`, Kategorien, `list` ohne Mandanten soweit nach slice-538 nötig, `counts`, `unassignedMarks`; Signaturstand |
| `blf/adapters/driven/blf-archive-postgresql/src/main/` (`PostgresArchive.kt`, `JdbcArchiveSessions.kt`), Integrationsfälle | update | Lieferung statt Ausnahme, Zählung in der Ordnung des Primärschlüssels |
| `blf/testing/blf-testing/` (`ArchiveContracts.kt`, `MemoryArchives.kt`, Katalog), `tools/repo/ports/driven.tsv` | update | `DMA-CT-05` mit Double und Gegenproben |
| `iam/ports/open-iam-api/src/main/` | neu | `ArchivedMarkHandler` und Gründe |
| `iam/application/open-iam-identity/src/main/` (`SourceMarkArchiveReplay.kt`), `iam/application/open-iam-provisioning/src/main/` (`AccountExemptionArchiveReplay.kt`) | update | Beurteilen, dann anwenden |
| Leser der Vertrauens- und Entscheidungskategorien aus slice-538 und slice-540 | update | Halt bei unlesbarem Eintrag |
| `referenzanwendung/src/main/` (`komposition/`), `referenzanwendung/src/durchstich/` | update, neu | Zählung vor dem Anwenden, Bericht, `WARN`; `QUE-E2E-059` |
| `docs/user/eigenen-adapter-schreiben.md`, `docs/user/betrieb-restore.md` | update | Pflichten eigener Ablage-Adapter; Fehler und Zahl beim Start |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Prüfformen und rote Mutationen** (Mindestumfang; je Mutation wird mindestens ein Fall rot):

| Prüfform | Umfang hier | Rote Mutationen |
|---|---|---|
| `DMA-CT-05` | ganz, gegen Double und PostgreSQL | unlesbare `op` ist eine Ausnahme; die Zeile wird übersprungen; ihre Nutzlast fehlt; die Zeile ohne Mandanten steht bei einem Mandanten oder fehlt; `append` schreibt `UNKNOWN`; `counts` nennt allein die erste Seite, lässt den unbekannten Mandanten oder die Kategorie `X` weg |
| Beurteilung, je Kategorie und Grund ein Unit-Fall | sechs Gründe, Kombinationen, „kein Fehler“ nach Nr. 1 b), Vermerk über zwei Seiten | der erste Eintrag wirkt vor der Prüfung des zweiten; ein Grund fehlt; allein der erste Grund genannt; die Seitengrenze trennt den Vermerk; fehlender Schlüssel gilt als Grund |
| `QUE-E2E-059` | ohne `inspect` | `UNKNOWN` wird in den übrigen Kategorien übersprungen; eine unbekannte Kategorie wird allein gezählt; der unbekannte Mandant hält an; die Zahl fehlt; die Meldung nennt den gelesenen Text |

Die Matrix je Eingang und die Satztabelle trägt der Planner vor `next` → `in-progress` hier ein. Die E2E-Fälle laufen in
`make e2e-embedded`, solange es das Target der Identitätsszenarien nicht gibt; dieses baut
[slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-005-iam` ist eröffnet;
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md),
[slice-538](slice-538-vertrauensanker-widerruf-und-notfallentzug-bauen.md) und
[slice-540](slice-540-trust-infrastruktur-neubewertung-und-schutzoperation-bauen.md) liegen in `done/`: Der erste
verschiebt Teile von `open-iam-provisioning`, die beiden anderen bauen die Tabelle der Vermerke ohne Mandanten und die
Leser der übrigen Kategorien.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-589](slice-589-uebergaben-zu-fehlerhaften-vermerken-anwenden.md) beginnt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Lieferung und Beurteilung gehen nicht in einem Review durch;
  dann zuerst Liefer-Punkt 1 mit `DMA-CT-05` allein.
- `in-progress` → `open` (blockiert): Ein Leser der übrigen Kategorien kann einen unlesbaren Eintrag nicht erkennen,
  ohne dass sich der Vertrag aus `SPEC-557` oder `SPEC-655` ändert.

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

- Die Beurteilung hält alle Einträge eines Vermerks zugleich im Speicher; bei sehr vielen Einträgen je Kennung wächst
  der Bedarf. Gemessen ist das nicht. — **Ausgang:** bei der Closure.
- `counts` liest bei jedem Start die ganze Ablage seitenweise; die Dauer ist nicht gemessen. — **Ausgang:** bei der
  Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-api`, den Adapter der
Ablage, `open-iam-identity`, `open-iam-provisioning` und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-22, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/abschliessende-liste-unvollstaendig` (die Menge der
Gründe) und `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus`.

Alle berührten Sub-Areas GF.
