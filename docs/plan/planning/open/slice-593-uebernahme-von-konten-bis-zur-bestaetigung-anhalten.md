# Slice slice-593: Übernahme und Zuordnung von Konten bis zur Bestätigung anhalten

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-64](../../../../spec/lastenheft.md#lh-fa-64--fehlerhafte-vermerke-der-ablage) „Happy Path“, e) und f),
„Boundary (Berichtigen)“, „Boundary (Entzug)“ ·
[ADR-0159](../../adr/0159-ausweg-bei-fehlerhaften-vermerken-der-ablage.md) Nr. 5

**Berührte Spec-Stellen:** `SPEC-978` Nr. 7 b) und c) · `SPEC-365` Nr. 1 und Nr. 2 · `SPEC-366` Nr. 5 und Nr. 8 ·
`SPEC-364` Nr. 7 · `SPEC-129` (`MARK_CONFIRMATION_PENDING`) · `BES-E2E-056` bis `BES-E2E-058` — gelesen, nicht geändert.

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

**Ziel:** Solange eine Übergabe zu einer Ausnehmung unbestätigt ist, wird im Mandanten kein Konto übernommen oder
zugeordnet, in keinem Ziel. Entzüge und Änderungen verwalteter Konten laufen weiter.

**Herkunft:** [ADR-0159](../../adr/0159-ausweg-bei-fehlerhaften-vermerken-der-ablage.md) und Lastenheft 0.116.0; Review
unter `docs/reviews/` (2026-12-22, `adr-0159-spec-0116`). Es gibt noch kein Release.

**Warum ein eigener Slice:** Er ändert Aufträge und Zuordnen in `open-iam-provisioning`; die Quellenläufe in
[slice-592](slice-592-quellenlaeufe-bis-zur-bestaetigung-anhalten.md) haben andere Aufrufer und andere Zähler. Beide
können nebeneinander laufen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Anhalten der Quellenläufe — [slice-592](slice-592-quellenlaeufe-bis-zur-bestaetigung-anhalten.md).
- Keine Änderung der gespeicherten Einstellung `autoAdopt` — der Vorbehalt übersteuert sie nur, danach gilt sie wieder.
- Kein Anhalten von Entzügen — `SPEC-978` Nr. 7 c) lässt sie laufen, damit der Vorbehalt keinen Entzug verzögert.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Übernahme und Zuordnung:** `autoAdopt` gilt unter dem Vorbehalt in jedem Ziel als aus, und `assign` ist
      `MARK_CONFIRMATION_PENDING`. Ein Auftrag liest den Vorbehalt vor jedem schreibenden Aufruf.
- [ ] **Zähler und offene Zuordnungen:** Die Transaktion der Übergabe erhöht zuerst den Zähler jedes Ziels und verwirft
      offene Zuordnungen wie ein Restore. Entzüge, Deaktivieren, Löschen und Anlagen ohne gefundenes Objekt laufen
      weiter.
- [ ] **Nachweis:** `BES-E2E-056` bis `BES-E2E-058` laufen. Die Anleitung nennt, was wartet und was weiterläuft.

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
| `iam/application/open-iam-provisioning/src/main/` (Aufträge, Zuordnen, Zieleinstellung, `AccountExemptionArchiveReplay.kt`) | update | Vorbehalt vor jedem schreibenden Aufruf; Zähler; Verwerfen offener Zuordnungen |
| `iam/testing/open-iam-testing/` | update | Szenarien des `InventoryPort` mit Vorbehalt |
| `referenzanwendung/src/durchstich/` | neu | E2E-Fälle |
| `docs/user/ziele-und-quellen.md`, `docs/user/betrieb-restore.md` | update | Wirkung auf Ziele und Konten |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Prüfformen und rote Mutationen** (Mindestumfang; je Mutation wird mindestens ein Fall rot):

| Prüfform | Umfang hier | Rote Mutationen |
|---|---|---|
| `BES-E2E-056` | ganz | `autoAdopt` bleibt nach der Übergabe wirksam; `assign` prüft den Vorbehalt nicht; der Vorbehalt endet mit der ersten von zwei Bestätigungen |
| `BES-E2E-057` | ganz | kein Vorbehalt nach `CORRECT`; Vorbehalt allein am Ziel des Vermerks; offene Zuordnung bleibt |
| `BES-E2E-058` | ganz | der Vorbehalt hält jeden Auftrag des Ziels an |
| Zähler (Unit) | Übergabe zwischen Planung und Aufruf eines Auftrags; zwei Ziele | Vorbehalt allein bei der Planung gelesen; allein der Zähler des betroffenen Ziels erhöht |
| Mandantengrenze (Unit) | Vorbehalt in A, Auftrag in B; Vorbehalt der Quellen in A, Auftrag in A | der Vorbehalt gilt für alle Mandanten; die Kategorie wird nicht unterschieden |

Die Matrix je Eingang und die Satztabelle trägt der Planner vor `next` → `in-progress` hier ein. Die E2E-Fälle laufen in
`make e2e-embedded`, solange es das Target der Identitätsszenarien nicht gibt; dieses baut
[slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-591](slice-591-uebergaben-zu-fehlerhaften-vermerken-bestaetigen.md),
[slice-507](slice-507-rollenkatalog-und-abbildung-der-ziele-mit-freigabe-bauen.md) (Einstellung der Erstübernahme) und
der Teil von [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) mit Bestandsaufnahme
und Zuordnen liegen in `done/`; der Auftrag mit Erstübernahme läuft in der Referenzanwendung.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Aufträge und Zuordnen gehen nicht in einem Review durch; dann
  zuerst die Aufträge.
- `in-progress` → `open` (blockiert): Der Zähler je Ziel (`iam_target_setting`) ist beim Start nicht nutzbar.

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

- Ein Vorbehalt hält Übernahmen in allen Zielen an, auch in unbeteiligten. Das ist so festgelegt; die Metrik meldet es.
  — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `open-iam-provisioning`,
die Referenzanwendung und die Anleitung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-22, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/bedingung-ohne-zeitbezug-gibt-zu-frueh-frei` und
`BEO-ALL/freigabeweg-an-der-ausnahme-vorbei`.

Alle berührten Sub-Areas GF.
