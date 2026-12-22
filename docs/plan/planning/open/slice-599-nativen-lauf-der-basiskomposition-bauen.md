# Slice slice-599: Nativen Lauf der Basiskomposition bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-017-natives-image](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-QA-44](../../../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image) Anforderung, a)
bis c) und „Boundary“ · [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) ·
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[ADR-0133](../../adr/0133-selbstbeschreibende-typmodule-und-mitgelieferte-angaben-zum-nativen-image.md) Nr. 7, Nr. 8 und
Nr. 10

**Berührte Spec-Stellen:** `SPEC-995` Nr. 1, Nr. 5, Nr. 6 und Nr. 7 a) und b) · `SPEC-199` · `SPEC-487` Anm. 4 ·
`SPEC-542` Anm. 10 · `SPEC-089` · `SPEC-283` Nr. 2 — gelesen, nicht geändert.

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

**Ziel:** Die Basiskomposition läuft als natives Image je JDK-Version und liefert dieselben Ergebnisse wie auf der JVM
desselben JDK. Ein eigener Testaufbau belegt Typmodule einer Anwendung.

**Herkunft:** [ADR-0133](../../adr/0133-selbstbeschreibende-typmodule-und-mitgelieferte-angaben-zum-nativen-image.md)
§Folge-Slices; einen Träger gab es bis 2026-12-22 nicht. Es gibt noch kein Release.

**Warum ein eigener Slice:** Er belegt zum ersten Mal, dass die Angaben aus
[slice-595](slice-595-typregistratur-auf-beschreibungen-umstellen.md) und
[slice-596](slice-596-postgresql-adapter-fuer-das-native-image-vorbereiten.md) reichen. Fehlerfälle und Gegenproben
brauchen je ein eigenes Image und stehen in [slice-600](slice-600-gegenproben-des-nativen-laufs-bauen.md).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Negative, keine Gegenproben und kein TLS-Fall — [slice-600](slice-600-gegenproben-des-nativen-laufs-bauen.md).
- Kein Abgleich mit allen veröffentlichten Artefakten und kein CI-Job —
  [slice-601](slice-601-nativen-lauf-fuer-alle-artefakte-und-release-gate-bauen.md).
- Kein Teil von `make gates` — `SPEC-995` Nr. 6 legt das fest.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Werkzeug und Lauf:** `make native-fetch` holt die per Digest gepinnten Images; `make native-e2e` baut je
      JDK-Version das Image der Basiskomposition. Eine Version ohne Werkzeug steht mit Grund im Bericht.
- [ ] **Vergleich:** Alle E2E-Szenarien der Basiskomposition, auch die mit Keycloak, laufen im Image und auf der JVM
      desselben JDK; `NativeRunReport` nennt je Fall beide Digests, und ungleich oder fehlend ist kein `PASS`.
- [ ] **Boundary:** Ein eigenes Image lädt ein Typmodul mit Kotlin-Klasse, Java-Klasse und Record nach `SPEC-995` Nr. 7
      b); Snapshot und Version gleichen denen der JVM. `docs/user/komposition.md` nennt Treiberversion, Truststore und
      Zeitzonen.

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
| Compose-Datei mit den Images je JDK | neu, soweit nicht aus slice-596 | Pin per Digest |
| `repo.mk`, `tools/repo/` | neu | `make native-fetch`, `make native-e2e`, Bericht |
| `referenzanwendung/` | update | Start der Szenarien gegen einen Prozess statt in derselben JVM; keine Metadaten zu Klassen des Frameworks |
| Testaufbau unter `referenzanwendung/` oder eigenem Modul | neu | Typmodul der Boundary |
| `docs/user/komposition.md`, `docs/developer/bauen-und-testen.md` | update | Natives Image für Anwender; Lauf für Entwickler |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Prüfformen und rote Mutationen** (Mindestumfang; je Mutation wird mindestens ein Fall rot):

| Prüfform | Umfang hier | Rote Mutationen |
|---|---|---|
| Vergleich | jedes Szenario je JDK-Version | ein Szenario fehlt und der Lauf ist grün; nur das Image läuft; Digest über die Meldung statt über das Ergebnis; JVM eines anderen JDK |
| Boundary | drei Klassenformen, jede Ergänzung, Relation, Erweiterung mit `@Pseudonymized` | das Typmodul wird direkt genannt statt geladen; Version nicht verglichen |
| Werkzeug | JDK-Version ohne Werkzeug | fehlender Lauf ohne Eintrag gilt als grün; Image ohne Digest |

Die Matrix je Eingang und die Satztabelle trägt der Planner vor `next` → `in-progress` hier ein.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-595](slice-595-typregistratur-auf-beschreibungen-umstellen.md),
[slice-596](slice-596-postgresql-adapter-fuer-das-native-image-vorbereiten.md) und
[slice-597](slice-597-fehlendes-signaturverfahren-als-fehler-melden.md) liegen in `done/`.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-600](slice-600-gegenproben-des-nativen-laufs-bauen.md) und
[slice-601](slice-601-nativen-lauf-fuer-alle-artefakte-und-release-gate-bauen.md) beginnen.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die E2E-Szenarien lassen sich nicht ohne eigenen Umbau gegen
  ein Image fahren; dieser Umbau geht dann voraus.
- `in-progress` → `open` (blockiert): Der Lauf widerlegt W3 oder W4 der ADR; der Architect entscheidet.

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

- Die E2E-Fälle laufen heute in der JVM der Tests und greifen dort auf die Komposition zu. Wie sie gegen ein Image
  laufen, klärt §3 vor dem Start. — **Ausgang:** bei der Closure.
- Speicherbedarf und Dauer des Imagebaus sind nicht gemessen; der Lauf braucht einen eigenen Deckel. — **Ausgang:** bei
  der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert die Referenzanwendung und
die Harness-Targets.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-22, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/zugesagte-versionsbreite-ungebaut` (je JDK-Version ein
Lauf oder ein Grund).

Alle berührten Sub-Areas GF.
