# Slice slice-601: Nativen Lauf für alle Artefakte und als Release-Gate bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-017-natives-image](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-QA-44](../../../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image) Anforderung, d)
und Messmethode · [LH-FA-16](../../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) a) ·
[ADR-0133](../../adr/0133-selbstbeschreibende-typmodule-und-mitgelieferte-angaben-zum-nativen-image.md) Nr. 10 und Nr.
11

**Berührte Spec-Stellen:** `SPEC-995` Nr. 1, Nr. 6 a) und Nr. 8 · `SPEC-432` Nr. 5 und Nr. 8 · `SPEC-064` · `SPEC-487`
Anm. 4 — gelesen, nicht geändert.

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

**Ziel:** Jedes veröffentlichte Artefakt ist im nativen Lauf belegt oder trägt eine dokumentierte Grenze. Fehlt beides,
blockiert das den Release.

**Herkunft:** [ADR-0133](../../adr/0133-selbstbeschreibende-typmodule-und-mitgelieferte-angaben-zum-nativen-image.md)
§Folge-Slices; einen Träger gab es bis 2026-12-22 nicht. Es gibt noch kein Release.

**Warum ein eigener Slice:** Er braucht alle Adapter, Connectoren und Integrationen. Die Slices davor können deshalb
früher schließen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Bau der Integrationen für Spring Boot und Micronaut und kein Bau weiterer Adapter —
  [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) und `wave-006-adapter`.
- Keine übrigen Release-Nachweise — [slice-513](slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) führt sie
  zusammen und nimmt diesen Bericht auf.
- Keine Grenze für Kern, Module, Policy und PostgreSQL-Adapter — `SPEC-995` Nr. 8 schließt sie aus.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Integrationen und Adapter:** Für Spring Boot und Micronaut ist je JDK-Version festgestellt, ob sie im Image
      laufen. Jedes Artefakt, das die Basiskomposition nicht bindet, hat einen Testaufbau mit E2E oder eine Grenze mit
      Grund in der Anwenderdokumentation.
- [ ] **Abgleich:** `NativeRunReport` gleicht Artefakte, Testaufbauten und Grenzen mit dem veröffentlichten Bestand ab;
      eine Lücke, ein fehlender Fall oder ein Fall ohne `PASS` ist rot.
- [ ] **Release-Gate:** Ein CI-Job fährt `make native-e2e` und endet rot, wenn ein Lauf fehlt oder rot ist;
      [slice-513](slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) nimmt ihn in die Release-Kette auf.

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
| Testaufbauten je Artefakt | neu | E2E im Image für Broker, Connectoren, Quell-Adapter, Integrationen und weitere ungebundene Artefakte |
| `tools/repo/`, `repo.mk` | update | Abgleich mit dem Bestand, Bericht |
| CI-Job | neu | Das Repo hat noch keinen CI-Job; Form und Ort legt der Bau fest, `slice-513` baut darauf auf |
| `docs/user/` (Seiten der betroffenen Adapter und Integrationen) | update | Grenzen mit Grund |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Prüfformen und rote Mutationen** (Mindestumfang; je Mutation wird mindestens ein Fall rot):

| Prüfform | Umfang hier | Rote Mutationen |
|---|---|---|
| Abgleich | Artefakt ohne Testaufbau und Grenze; Grenze für ein Artefakt des Kerns; Artefakt nicht im Bestand | Abgleich gegen eine feste Liste statt gegen den Bestand; Grenze für den Kern angenommen |
| Release-Gate | fehlender, roter und nicht ausgeführter Lauf | fehlender Lauf gilt als grün |
| Integrationen | je JDK-Version ein Lauf oder eine Grenze | Grenze ohne Grund; Bau ohne `START-E2E` gilt als Beleg |

Die Matrix je Eingang und die Satztabelle trägt der Planner vor `next` → `in-progress` hier ein.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-600](slice-600-gegenproben-des-nativen-laufs-bauen.md) und
[slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) liegen in `done/`, `wave-006-adapter`
liegt in `done/`.

**Bindung nach außen:** [slice-513](slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) schließt erst, wenn
dieser Slice in `done/` liegt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Zahl der ungebundenen Artefakte übersteigt einen Review;
  dann je Gruppe (Connectoren, Quellen, Integrationen) ein Slice, der Abgleich zuletzt.
- `in-progress` → `open` (blockiert): Ein Artefakt ohne zulässige Grenze läuft nicht im Image; der Architect
  entscheidet.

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

- Client-Bibliotheken der Connectoren können eigene Angaben verlangen, die der Slice je Connector mitliefern muss; der
  Umfang ist nicht bekannt. — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert die Testaufbauten,
betroffene Adapter und das Release-Gate.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-22, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/abschliessende-liste-unvollstaendig`.

Alle berührten Sub-Areas GF.
