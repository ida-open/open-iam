# Slice slice-036-latenzmessung-million-objekte: Latenzen von Autorisierung und Audit im Lastprofil

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** wave-001-geruest-und-gates.

**Bezug:** [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen),
[LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance),
[LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung),
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
[LH-QA-40](../../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung);
[ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md).

**Berührte Spec-Stellen:** `SPEC-123`, `SPEC-188`, `SPEC-189`, `SPEC-190`, `SPEC-203`, `SPEC-284`, `SPEC-285`,
`SPEC-386`, `SPEC-399`, `SPEC-400`, `SPEC-404`.

**Verantwortlich:** Claude Code auf open-iam-w2 (Zweig `slice-036`)

**Autor:** Claude Code. **Datum:** 2026-12-01.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Vor dem Bau ist gemessen, ob Entscheidungen, Listen und die Prüfungen auf eigene Vorteile im Lastprofil
tragen.

Aus `slice-001` herausgeschnitten am 2026-12-01 (Entscheidung des Nutzers: Stufe 2 klein).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Skalierung mit einem und zwei Workern — Gegenstand von `slice-001`.
- Produktiver Code — der Prototyp wird verworfen.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Latenzen im Lastprofil `PERF_LOAD_PROFILE` mit `PERF_POLICY_PROFILE` auf einem Messbestand, der über die Driving
      Ports des Prototyps geladen ist: Mutationen mit Vorteilsprüfung, Zielvergleich, Vorabberechnung und
      Serialisierung über den Rechtezähler gegen `API_MUTATION_P95_MS`, Lesen gegen `API_READ_P95_MS`, dazu
      Einzelentscheidung, Stapel und beide Listenabfragen
      ([LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance),
      [LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen),
      [LH-QA-40](../../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung)).
- [ ] Ein Bericht nennt je Zusage, ob sie hält; für jede, die nicht hält, Alternative und Preis.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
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
| Prototyp in einem verworfenen Verzeichnis; Proben unter `docs/plan/adr/belege/` | neu | Messbestand und Lastprofil |
| Messbericht unter `docs/plan/adr/belege/` | neu | Beleg zu den Leistungszusagen |

Ansatz (Festlegung der ausführenden Session, 2026-12-01; Budget 180 Agentenminuten für Bau und Probe, die Messläufe
zählen nicht mit):

- Wegwerf-Prototyp in Kotlin unter `docs/plan/adr/belege/0023/latenz-kotlin-pg19/`, gebaut wie der aus `slice-001`
  (Maven-Image, feste Versionen, Docker Compose, Images per Digest). Kein Modul des Frameworks, kein Gradle-Projekt.
- **Driving Ports** als HTTP-Schnittstelle der Anwendung nach den Operationen der Spezifikation: Objekt anlegen mit
  Relation, Objekt lesen, Objekt ändern mit erwarteter Version, Relation anlegen, Einzelentscheidung, Stapel,
  Objektliste und Identitätenliste. Jeder Aufruf trägt ein signiertes Token, das die Anwendung prüft.
- **Umgebung** nach `PERF_TEST_ENVIRONMENT`: Anwendung und Datenbank teilen 3 Kerne, der Lastgenerator hat einen
  eigenen. Der Rechner ist der Entwicklungsrechner, nicht der CI-Runner; der Bericht nennt Zuteilung und Last.
- **Bestand** nach `PERF_LOAD_PROFILE` und `PERF_POLICY_PROFILE`, allein über die Ports geladen: 1000 Einheiten in
  zehn Bäumen der Tiefe 4, 100 Gruppen in zwei Ebenen, 10000 Identitäten, Zuweisungen, 1.000.000 Objekte zu je 10
  Attributen, je an einer Einheit. Der Ladeweg erzeugt Audit-Kette und Outbox wie jede Mutation.
- **Modell:** 20 Rollenregeln, 2 Erlaubnisse über Beziehungswege, 2 Verbote, 2 Bedingungen, im Code des Prototyps
  ausgewertet. Die Anfragen stellen Principals, denen das Modell sie erlaubt.
- **Mutation:** Rechtezähler (geteilt oder exklusiv), Prüfung auf eigene Vorteile vorher und nachher mit Zählung des
  Aufwands, Zielvergleich für die Handelnde, Vorabberechnung eines berechneten Attributs, Objekt mit Version, Outbox,
  Audit-Kette mit SHA-256; jede zehnte erzeugt einen Provisionierungsauftrag.
- **Läufe:** je 15 Minuten mit 100 Requests/s nach Warmup, 90 % Lesen und 10 % Ändern, gleichverteilt. Ein Lauf ändert
  ein rechterelevantes Attribut, einer ein nicht rechterelevantes; ein dritter misst die vier Abfragearten neben dem
  Lastprofil.
- Was nachgebildet ist und was nicht, nennt der Bericht wie in `slice-001`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-001` liegt in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Messbestand lässt sich nicht in einem Lauf laden.
- `in-progress` → `open` (blockiert — Carveout?): Die Messumgebung steht nicht zur Verfügung.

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

- Das Laden über die Driving Ports dauert so lange, dass der Lauf nicht wiederholbar ist. — **Ausgang:** bei Closure.
- Große Änderungen werden häufig an der Aufwandsgrenze abgewiesen (aus `slice-001`). — **Ausgang:** bei Closure.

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

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/urheberregeln-oeffnen-ketten`.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
