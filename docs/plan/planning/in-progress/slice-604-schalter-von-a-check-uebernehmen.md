# Slice slice-604: Schalter von a-check übernehmen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-019-pruefregeln-und-pruefwerkzeuge](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:**
[LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung) ·
[LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene) ·
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) ·
[LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) ·
[ADR-0074](../../adr/0074-was-architecture-check-von-a-check-uebernimmt.md) Nr. 2, 5, 6 und 7 a) ·
[ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md)

**Berührte Spec-Stellen:** `SPEC-076` d) · `SPEC-080` · `SPEC-082` · `SPEC-253` Nr. 1 a) · `SPEC-254` · `SPEC-279` Nr. 2
bis 4 · `SPEC-057` (`SEC-26` (a)) · `SPEC-113` Anm. 2 — gelesen, nicht geändert.

**Verantwortlich:** Claude (Implementer), Zweig slice-604.

**Autor:** Claude (Planner). **Datum:** 2026-12-22.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `make architecture-check` findet drei Verstöße, die heute durchgehen: einen ausgeschriebenen Namen ohne Import
in Kotlin, einen nicht zugelassenen Import in einem Typmodul und eine Quelldatei ohne Schicht.

**Herkunft:** [ADR-0074](../../adr/0074-was-architecture-check-von-a-check-uebernimmt.md) §Konsequenzen (Folgepflichten
Konfiguration und Skripte, Sensor-Beschreibung, Reviewer-Skill); vom Operator am 2026-12-22 angenommen.

**Warum ein eigener Slice:** Regeln, Beispiele und Beschreibung ändern sich zusammen; das Beispiel gehört nach
[ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) in denselben Slice wie die Zeile. Die
Spezifikation ist mit der ADR schon angepasst.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Prüfung auf Logik in Typmodulen — sie hält der Test aus
  [slice-075](../done/slice-075-test-fuer-logik-im-typmodul.md) (`SPEC-082`, Teil Logik von `ARCH-NEG-12`).
  Dieser Slice prüft Importe und Namen.
- Keine Zonen für `PseudonymVault`, `PseudonymKeyProvider` und `ProcessStepPort` —
  [slice-078](../done/slice-078-zonenregeln-fuer-audit-pseudonym-schluessel-und-processstepport.md).
- Kein `build_edges`, `cycles`, `strict`, `implements` und `strings: ignore` —
  [ADR-0074](../../adr/0074-was-architecture-check-von-a-check-uebernimmt.md) Nr. 3 lässt sie mit Trigger aus.
- Keine Neubewertung von `THR-031` — sie macht der Security Owner nach der Umsetzung; §7 nennt ihm die Belege.
- Keine Änderung der Grenze von 3 s — das entscheidet der Operator gesondert (§6).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Konfiguration und Skripte:** `.a-check.yml` führt `qualified_names: [kotlin]`, `allowed_imports` für `iam-types`
      mit genau den Einträgen aus [ADR-0074](../../adr/0074-was-architecture-check-von-a-check-uebernimmt.md) Nr. 2 b)
      und `coverage: fail`; der Bestand ist ohne Befund. Das Aufrufskript weist auch `ignore_configurations` und
      `acknowledge` vor dem Start von a-check mit Exit 2 ab.
- [ ] **Beispiele:** Beispiel 17 führt einen zweiten Befund (`app-impurity`). Neu sind der Import von `AtomicLong` in
      einem Typmodul (`import-unlisted`) und die Quelldatei ohne Schicht (`layer-unassigned`). Die Schlüsselprobe
      umfasst alle vier Schlüssel.
- [ ] **Beschreibung:** `harness/sensors/architecture-check.md`, die zwei Zeilen in `harness/README.md`, `repo.mk`,
      `docs/developer/bauen-und-testen.md` und der Reviewer-Skill folgen
      [ADR-0074](../../adr/0074-was-architecture-check-von-a-check-uebernimmt.md) §Konsequenzen; keine nennt eine Zahl,
      die kein Lauf hält.

### Abnahme- und Closure-Pflichten

- [ ] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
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
| `.a-check.yml` | update | Drei Schalter, Kopfkommentar mit [ADR-0074](../../adr/0074-was-architecture-check-von-a-check-uebernimmt.md) und vier Schlüsseln |
| `tools/repo/architecture-check.sh` | update | Abweisung der zwei weiteren Schlüssel an jeder Stelle und in jeder Quotung |
| `tools/repo/architecture-fixtures.sh` | update | Schreibweisen in `schluessel`, Zahl in `beispiele_soll` |
| `tools/repo/architecture/beispiele/` (`baum/`, `erwartet.txt`) | update | Zwei neue Dateien; zweite Zeile zu Beispiel 17; Befunde der übrigen Beispiele unverändert |
| `harness/sensors/architecture-check.md`, `harness/README.md`, `repo.mk`, `docs/developer/bauen-und-testen.md` | update | Vertrag, Regelquellen, Beispiele, Grenzen; Hilfetext |
| `.harness/skills/reviewer.md` | update | Verbietende Zeilen, rollenwidriger Import aus Java, Eintrag in `allowed_imports` ohne Grundlage als HIGH |
| `stempel/` | update | Stempel aus `make gates` (`AGENTS.md` §3.8) |

**Prüfformen und rote Mutationen** (Mindestumfang; je Mutation wird mindestens ein Fall rot):

| Prüfform | Umfang hier | Rote Mutationen |
|---|---|---|
| Beispiel 17 | ausgeschriebener `java.sql.Connection` im Kern: `construct-leak` und `app-impurity` | `qualified_names` entfernt; `java.sql` aus `tech` entfernt; Eintrag aus `constructs` entfernt |
| Beispiel Import | `java.util.concurrent.atomic.AtomicLong` in einem Typmodul: `import-unlisted` | `AtomicLong` in die Liste aufgenommen; `allowed_imports` entfernt |
| Beispiel Schicht | Quelldatei in einem Verzeichnis ohne Schicht: `layer-unassigned` | `coverage: fail` entfernt; ein Schicht-Glob trifft das Verzeichnis |
| Schlüssel | `ignore_configurations` unter `build_edges`, `acknowledge` an einer Schicht, je Quotung, dazu die zwei bisherigen: Exit 2 | je Schlüssel aus der Prüfung entfernt |
| Beispiel 18 | je Typmodul ein `construct-leak`, unverändert | `java.io` aus der Sperrliste entfernt |
| Bestand | `make architecture-check` ohne Befund | ein nicht zugelassener Import in einem Typmodul, in einer Wegwerfkopie |

Die Matrix je Eingang und die Satztabelle trägt der Planner vor `next` → `in-progress` hier ein.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [ADR-0074](../../adr/0074-was-architecture-check-von-a-check-uebernimmt.md) steht
auf `main` auf `Accepted`, [slice-075](../done/slice-075-test-fuer-logik-im-typmodul.md) liegt in
`done/` (erfüllt am 2026-12-22), und
kein Slice in `in-progress/` nennt in §3 `.a-check.yml`, `tools/repo/architecture/beispiele/` oder
`.harness/skills/reviewer.md` als Datei, die er ändert.

**Bindung nach außen:**
[slice-078](../done/slice-078-zonenregeln-fuer-audit-pseudonym-schluessel-und-processstepport.md)
änderte dieselben Dateien und ist abgeschlossen (2026-12-23). Es vergab die Beispielnummern 42 und 43; dieser Slice
nimmt die nächsten freien und prüft die Befunde aller Beispiele neu, weil `qualified_names` auch fremde Beispiele
treffen kann.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Einer der drei Schalter ergibt am Bestand Befunde, die Code ändern; er geht in einen
  eigenen Slice, die anderen bleiben.
- `in-progress` → `open` (blockiert): Ein Typmodul des Bestands braucht einen Import, den `SPEC-076` d) nicht zulässt;
  der Architect entscheidet.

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

- **Laufzeit, offener Punkt:** Die Grenze von 3 s aus
  [ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md) ist schon mit der heutigen Konfiguration
  überschritten (Median 5,6 s unter Fremdlast), die Schalter kosten etwa ein Sechstel dazu. Gemessen wird auf ruhigem
  Rechner mit `bash docs/plan/adr/belege/0074/lauf.sh zeit`; das Ergebnis steht in `docs/plan/adr/belege/0074/zeit.txt`.
  Die Grenze entscheidet der Operator gesondert; sie hält diesen Slice nicht auf — **Ausgang:** bei der Closure.
- Eine Eigenschaftskette, deren Teil wie eine Technik heißt, wird zum Befund
  ([ADR-0074](../../adr/0074-was-architecture-check-von-a-check-uebernimmt.md) Nr. 2 a)); blockiert das einen Diff,
  greift der Trigger der ADR — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert die Architekturprüfung und
ihre Beschreibung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-22, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/abschliessende-liste-unvollstaendig` (Liste der Importe
und der Schlüssel).

Alle berührten Sub-Areas GF.
