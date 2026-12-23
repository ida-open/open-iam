# Slice slice-590: Werkzeug des Betreibers für fehlerhafte Vermerke bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-64](../../../../spec/lastenheft.md#lh-fa-64--fehlerhafte-vermerke-der-ablage) b), c), d) und g),
„Boundary (mehrere Mandanten)“, „Boundary (kein Fehler)“, „Negative (Übergabe)“, „Negative (Audit)“ ·
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) ·
[ADR-0159](../../adr/0159-ausweg-bei-fehlerhaften-vermerken-der-ablage.md) Nr. 1 bis Nr. 3

**Berührte Spec-Stellen:** `SPEC-978` Nr. 2 bis Nr. 5, Nr. 8 und Nr. 9 a), b), d) und e) · `SPEC-979` Nr. 8 (`AMR-SC-01`
bis `AMR-SC-03`) · `SPEC-300` Nr. 3 f) · `SPEC-382` Nr. 5 d) · `SPEC-202` Nr. 6 · `SPEC-101` · `SPEC-067` e) ·
`SPEC-057` (`SEC-531`) · `SPEC-085` (`E2E-028`, Ausnahme vor `READY`) — gelesen, nicht geändert.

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

**Ziel:** Der Betreiber sieht über die Befehlszeile jeden fehlerhaften Vermerk ohne Personendaten und behandelt ihn
einzeln, auch wenn die Installation nicht startet.

**Herkunft:** [ADR-0159](../../adr/0159-ausweg-bei-fehlerhaften-vermerken-der-ablage.md) und Lastenheft 0.116.0; Review
unter `docs/reviews/` (2026-12-22, `adr-0159-spec-0116`). Es gibt noch kein Release.

**Warum ein eigener Slice:** Port, Befehlszeile und Anleitung gehören zusammen: Ohne die Anleitung ist der Port nicht
sicher nutzbar, weil das Framework den Aufrufer nicht prüft.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Bestätigung und kein REST-Zugang dazu —
  [slice-591](slice-591-uebergaben-zu-fehlerhaften-vermerken-bestaetigen.md) und
  [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md). Zum Werkzeug selbst gibt es nie
  eine Schnittstelle.
- Kein Behandeln beschädigter Einträge und der übrigen Kategorien — dafür bleibt nach `SPEC-978` Nr. 1 d) allein die
  Sicherung der Ablage.
- Keine Berechtigungsprüfung des Aufrufers — `SPEC-978` Nr. 2 b) legt sie beim Betreiber ab.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Anzeigen:** `ArchiveMarkRepairPort.inspect` nennt nach `SPEC-978` Nr. 2 und Nr. 3 alle fehlerhaften Vermerke
      aller Mandanten mit Gründen, Ständen und `revision`, dazu Einträge ohne Mandanten, Schlüsselbefunde, übersprungene
      Kategorien und Zahlen. Es ändert nichts und nutzt die Beurteilung aus slice-588.
- [ ] **Übergeben:** `correct` und `end` hängen genau einen Eintrag an; jede Abweisung nach `SPEC-978` Nr. 4 a) bis f)
      kommt in dieser Reihenfolge und ändert nichts. `AMR-SC-01` bis `AMR-SC-03` bestehen gegen Double und Umsetzung.
- [ ] **Befehlszeile und Anleitung:** Die Referenzanwendung ruft den Port über die Befehlszeile und weist jede weitere
      Angabe ab. `docs/user/betrieb-restore.md` beschreibt Ablauf, Schutz des Zugangs, Festhalten des Handelnden,
      Begründung als Verweis und die Grenzen nach `SPEC-978` Nr. 9 a), b), d) und e). `BES-E2E-059`, `BES-E2E-061` bis
      `BES-E2E-063` und `SEC-531` (b) und (d) laufen.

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
| `iam/ports/open-iam-api/src/main/` | neu | `ArchiveMarkRepairPort` mit Datentypen; Signaturstand |
| `iam/application/open-iam-identity/src/main/`, `iam/application/open-iam-provisioning/src/main/` | neu, update | Umsetzung; Stände und Betroffene je Kategorie |
| `blf/ports/blf-api/src/main/` (Fehlercodes) | update | Codes der Übergabe, soweit sie fehlen |
| `iam/testing/open-iam-testing/`, `tools/repo/ports/driving.tsv` | neu, update | `AMR-SC-01` bis `AMR-SC-03`, Double, Katalog |
| `referenzanwendung/src/main/` (Aufruf nach dem Muster von `AuditChainVerification.kt`), `repo.mk`, `tools/repo/` | neu, update | Befehlszeile; Name des Targets im Bau, dann mit Zeile in `harness/README.md` |
| `referenzanwendung/src/durchstich/` | neu | E2E-Fälle |
| `docs/user/betrieb-restore.md` (Ablage, Fehlerkennungen, Auslöser des Betreibers), `docs/referenzanwendung/` | update | Anleitung für Betreiber; Aufruf der Referenzanwendung |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Prüfformen und rote Mutationen** (Mindestumfang; je Mutation wird mindestens ein Fall rot):

| Prüfform | Umfang hier | Rote Mutationen |
|---|---|---|
| `AMR-SC-01` | Anzeige mit je einem Vermerk in A und B | `inspect` schreibt in Ablage oder Datenhaltung; endet beim ersten Fund; eigene Beurteilung ohne einen Grund; rohe `markId` angezeigt |
| `AMR-SC-02` | jede Abweisung einzeln und je Paar in der festgelegten Reihenfolge | je Prüfung aus Nr. 4 a) bis f) entfernt; zwei Prüfungen vertauscht; abgewiesener Aufruf hängt an; `revision` nicht verglichen |
| `AMR-SC-03` | `correct` und `end` je einmal, Wiederholung | zwei Einträge; `covered` lässt einen Eintrag aus; `supersedes` fehlt; `subjects.complete` immer wahr; Ausfall der Ablage als Erfolg gemeldet |
| `SEC-531` (b) und (d), (a) mit `BES-E2E-062` | jeder Driving Adapter und Command der Komposition; Canary in Nutzlast und `markId` | ein Adapter registriert den Port; Logeintrag oder Fehler trägt den gelesenen Text; Begründung mit Freitext angenommen |
| `BES-E2E-059`, `061`, `062`, `063`; `QUE-E2E-057` und `058` (d) ohne Bestätigung; `inspect` aus `QUE-E2E-059` | ganz bzw. bis zur Bestätigung | die Gegenproben der Spezifikation; dazu: Behandelte zählen bei der `markRef` nicht mit |
| `E2E-028` | Port vor `initialize`, nach Scheitern, nach `shutdown`; dazu je ein Aufruf mit abgeschalteter Ablage (`PORT_NOT_CONFIGURED`) | Port weist in `CREATED` ab; Port arbeitet nach `CLOSED`; abgeschaltete Ablage liefert eine leere Anzeige |

Die Matrix je Eingang und die Satztabelle trägt der Planner vor `next` → `in-progress` hier ein. Die E2E-Fälle laufen in
`make e2e-embedded`, solange es das Target der Identitätsszenarien nicht gibt; dieses baut
[slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-589](slice-589-uebergaben-zu-fehlerhaften-vermerken-anwenden.md) liegt in
`done/`.

**Bindung nach außen:** [slice-591](slice-591-uebergaben-zu-fehlerhaften-vermerken-bestaetigen.md),
[slice-592](slice-592-quellenlaeufe-bis-zur-bestaetigung-anhalten.md) und
[slice-593](slice-593-uebernahme-von-konten-bis-zur-bestaetigung-anhalten.md) folgen unmittelbar; `wave-005-iam`
schließt nicht ohne sie.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Anzeige und Übergabe gehen nicht in einem Review durch; dann
  zuerst die Anzeige.
- `in-progress` → `open` (blockiert): Der Port lässt sich vor `READY` nicht nutzen, ohne ein Modul zu binden.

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

- Liegen Quellenlauf oder Übernahme von Konten schon auf `main`, hebt das Werkzeug bis zu slice-592 und slice-593 Schutz
  auf, ohne dass der Vorbehalt etwas anhält. Es gibt kein Release; die Slices folgen unmittelbar. — **Ausgang:** bei der
  Closure.
- Wer den Zugang des Betreibers hat, kann behandeln; das Framework erkennt ihn nicht. Die Anleitung nennt den Schutz. —
  **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `open-iam-api`,
`open-iam-identity`, `open-iam-provisioning`, die Referenzanwendung und die Anleitung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-22, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/zugesagte-handlung-ohne-port` und
`BEO-ALL/anleitung-nennt-weg-ohne-fall`.

Alle berührten Sub-Areas GF.
