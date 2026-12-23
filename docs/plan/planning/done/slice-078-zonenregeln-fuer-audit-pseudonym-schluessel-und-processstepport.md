# Slice slice-078: Zonenregeln für Pseudonym-Schlüssel, Tresor und ProcessStepPort

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle (Hinweis des Operators vom 2026-12-22, Drift-Log der
[Roadmap](../in-progress/roadmap.md)).

**Bezug:**
[LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)
(Scope); [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) (Grundlage zu
`ProcessStepPort`); [ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md),
[ADR-0021](../../adr/0021-workflow-engine.md),
[ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md).

**Berührte Spec-Stellen:** `SPEC-082` (geändert, „Nachzug der Texte“ in §3) · `SPEC-279` Nr. 4 (geändert, ebenda) ·
`SPEC-076` · `SPEC-388` Nr. 7 b) · `SPEC-432` Nr. 2 · `SPEC-454` Nr. 9 — gelesen. Träger nach
[slice-492](../done/wave-015-restabdeckung/slice-492-positionen-der-spezifikation-ab-spec-200-ohne-nachweis-traegern-zuordnen.md)
(Klasse Produkt nach [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4):
`SPEC-279`.

**Verantwortlich:** Claude (Implementer), Zweig slice-078.

**Autor:** Claude Code. **Datum:** 2026-12-02, am 2026-12-22 startreif ausgearbeitet.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründung je Punkt.

**Ziel:** Zwei Regeln, die bis heute das Review hält, stehen als Zeilen unter `constructs` in `.a-check.yml`, je mit
einem Beispiel:

- `ARCH-NEG-11`: `PseudonymKeyProvider` und `PseudonymVault` nennt kein Connector, kein IAM-Modul und kein Modul des
  Kerns außer `blf-engine` und `blf-security`.
- `ARCH-NEG-20`: `ProcessStepPort` nennt allein das Modul, das ihn umsetzt, der Prozess-Adapter und die Verdrahtung,
  nicht aber ein anderer Driving Adapter, etwa der REST-Adapter einer Komposition.

**Schon gebaut:** Die Regel zu `AuditLog` und `AuditChainStore` aus der ersten Fassung dieses Plans steht mit
[slice-271](../done/wave-003-persistenz/slice-271-audit-persistenzports-auf-rollen-begrenzen.md) in `.a-check.yml`
(`ARCH-NEG-29`, `ARCH-NEG-30`, Beispiele 33 bis 35).

**Form:** `constructs` mit Zone und `composition_root: forbid`, wie bei den Audit-Zeilen, aber ohne `strings: ignore`:
Ein Name in einer Zeichenkette bleibt ein Befund
([ADR-0074](../../adr/0074-was-architecture-check-von-a-check-uebernimmt.md) Nr. 3 f)), auch in Kotlin. Der Bestand
nennt keinen der Namen in einer Zeichenkette außerhalb der Zonen (Probe vom 2026-12-22). Der gepinnte a-check kann das.
Die [Planprüfung](../../../reviews/2026-12-22-slice-078-plan-review.md) hat diese Form mit den Zonen dieses Plans
geprobt: am Bestand kein Befund, an K1 bis K4, S1 und S2 je genau einer.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `ARCH-NEG-19` (Kein Modul einer Activity importiert einen Driving Port) — die Regel erreicht Anwendungen über das
  Testkit, nicht über `.a-check.yml` dieses Repos.
- Logik im Typmodul — Träger ist [slice-075](../done/slice-075-test-fuer-logik-im-typmodul.md).
- Die Schalter und Zeilen aus [ADR-0074](../../adr/0074-was-architecture-check-von-a-check-uebernimmt.md): Dieser
  Slice braucht sie nicht; ihren Bau trägt
  [slice-604](../open/slice-604-schalter-von-a-check-uebernehmen.md). Er hält sich an ihre Nr. 3 f) und setzt
  `strings: ignore` nicht.
- Der Lesepfad innerhalb von `blf-engine` und `blf-security` (`ARC-061`) — a-check sieht den Pfad einer Datei, nicht,
  ob sie liest oder schreibt; das hält weiter das Review.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Regeln:** Je Regel steht eine Zeile in `.a-check.yml`, und `make architecture-check` meldet am Bestand nichts.
      Verletzt der Bestand eine Regel, steht der Fund mit Ausgang in §6, nicht als stille Ausnahme.
- [x] **Beispiele:** Je Regel führt `erwartet.txt` ein Beispiel unter `tools/repo/architecture/beispiele/baum/`, das
      genau seine Zeile trifft
      ([ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 1); jede Zelle der Matrix
      in §3 wird unter ihrer Mutation rot.
- [x] **Texte:** `SPEC-082`, `SPEC-279` Nr. 4, Sensor-Beschreibung und Reviewer-Skill nennen beide Regeln als geprüft
      und den Rest, den das Review hält („Nachzug der Texte“ in §3). §7 nennt je Regel aus `SPEC-279` Nr. 3 die Prüfung,
      die sie hält.

### Abnahme- und Closure-Pflichten

- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander auf
      dem Stand für `main`; nach §3 ändert er keinen.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `.a-check.yml` | update | Zwei Zeilen unter `constructs` nach den Audit-Zeilen; ein Name in der Verbotsliste `blf-process-driving` |
| `tools/repo/architecture/beispiele/baum/` | neu | Dateien der Matrix, Name mit der Nummer des Beispiels |
| `tools/repo/architecture/beispiele/erwartet.txt`, `tools/repo/architecture-fixtures.sh` (`beispiele_soll`) | update | Erwartete Befunde und Zahl des Satzes |
| `harness/sensors/architecture-check.md`, `harness/README.md` | update | Regeltabelle, Zeilen der Beispiele, Grenze; Target-Zeile der Beispiele |
| `.harness/skills/reviewer.md` | update | Punkt „Regel, die kein Gate hält“ |
| `spec/specification.md` | update | `SPEC-082`, `SPEC-279` Nr. 4 und eine Zeile der Historie |
| `stempel/` | update | Stempel aus `make gates` (`AGENTS.md` §3.8) |

**Nummern:** Der Satz steht am 2026-12-22 bei 41. Dieser Slice nimmt die zwei nächsten freien Nummern, nach diesem Stand
42 (`ARCH-NEG-11`) und 43 (`ARCH-NEG-20`). Die Umsetzung von
[ADR-0074](../../adr/0074-was-architecture-check-von-a-check-uebernimmt.md) (slice-604) sieht
dieselben Nummern vor; wer zuerst nach `main` geht, behält sie.

**Zonen:**

- `\b(PseudonymKeyProvider|PseudonymVault|PostgresPseudonymVault)\b`: `blf/ports/blf-api/src/main/`,
  `blf/core/blf-engine/src/main/`, `blf/core/blf-security/src/main/`,
  `blf/adapters/driven/blf-persistence-postgresql/src/main/`, `blf/testing/blf-testing/src/main/`,
  `blf/adapters/driving/blf-spring-boot-starter/src/main/`, `blf/adapters/driving/blf-micronaut/src/main/` (sie
  verdrahten die Ports, `SPEC-432` Nr. 2), `referenzanwendung/src/durchstich/` und das Paket `komposition` der
  Referenzanwendung. Im Bestand nennt kein anderer Hauptquelltext einen der drei Namen
  (gelesen am 2026-12-22).
- `\bProcessStepPort\b`: `blf/ports/blf-api/src/main/`, `blf/core/blf-process/src/main/`,
  `blf/adapters/driven/blf-process-temporal/src/main/`, `blf/testing/blf-testing/src/main/`,
  `referenzanwendung/src/durchstich/` und das Paket `komposition` der Referenzanwendung.

Beide Zonen der Referenzanwendung folgen `SPEC-082` „Orte in der Referenzanwendung“; die Orte des Projekts nach
`SPEC-283` Nr. 7 b) kommen mit ihm.

Dazu nennt die Verbotsliste `blf-process-driving` unter `forbidden_constructs` den Namen `api.ProcessStepPort`: Der
Worker des Kerns löst über `BackgroundWorkPort` aus (`SPEC-279` Nr. 2 d)). Die beiden Integrationen bleiben für
`ProcessStepPort` außerhalb der Zone; `SPEC-454` Nr. 9 verbietet ihnen den Import.

### Matrix

Jede Zelle außer B1 läuft in `make architecture-fixtures`. „Kein Befund“ heißt eine Zeile `pfad:0: ohne-befund`.

| Zelle | Beispiel | Ausgang | Rote Mutation |
|---|---|---|---|
| K1 | Connector importiert `PseudonymKeyProvider` | `construct-leak` | Zeile der Regel entfernt; Name aus dem Muster entfernt |
| K2 | IAM-Modul der Anwendungsschicht nennt `PseudonymVault` ausgeschrieben, ohne Import | `construct-leak` | Name aus dem Muster entfernt; `iam/` als Zone |
| K3 | Kernmodul außerhalb von `blf-engine` und `blf-security` nennt `PseudonymKeyProvider` | `construct-leak` | Zone auf `blf/core/` erweitert |
| K4 | Klasse der Referenzanwendung außerhalb von `komposition` nennt `PostgresPseudonymVault` | `construct-leak` | `composition_root: forbid` entfernt; Name aus dem Muster entfernt |
| K5 | Dieselben Namen in `blf-engine`, `blf-security`, `komposition`, `blf-spring-boot-starter` und `blf-micronaut` | kein Befund | je Zone eine entfernt |
| K6 | IAM-Modul mit den Namen allein in Zeilenkommentar und KDoc | kein Befund | die Kommentarzeile wird Code |
| K7 | IAM-Modul mit `Class.forName` und dem vollen Namen von `PostgresPseudonymVault` als Textliteral | `construct-leak` | `strings: ignore` gesetzt |
| K8 | Java-Klasse der Referenzanwendung außerhalb von `komposition` nennt alle drei Namen, je Zeile einen | drei `construct-leak` | je Name: aus dem Muster entfernt; `**/*.java` unter `exclude` |
| S1 | REST-Adapter der Referenzanwendung importiert `ProcessStepPort` | `construct-leak` | `composition_root: forbid` entfernt; Zeile der Regel entfernt |
| S2 | Paket `adapter.driving` von `blf-engine` und von einem IAM-Modul nennt `ProcessStepPort` | je `construct-leak` | Zone auf `blf/core/` bzw. `iam/` erweitert |
| S3 | `blf-process`, `blf-process-temporal`, `komposition` und der Durchstich nennen `ProcessStepPort` | kein Befund | je Zone eine entfernt |
| S4 | Paket `adapter.driving` von `blf-process` importiert `ProcessStepPort` | `forbidden-construct` | Name aus der Verbotsliste entfernt |
| S5 | Java-Klasse im Paket des REST-Adapters der Referenzanwendung importiert `ProcessStepPort` | `construct-leak` | `**/*.java` unter `exclude`; Zeile der Regel entfernt |
| S6 | IAM-Modul mit `Class.forName` und dem vollen Namen von `ProcessStepPort` als Textliteral | `construct-leak` | `strings: ignore` gesetzt |
| S7 | `blf-spring-boot-starter` und `blf-micronaut` importieren `ProcessStepPort` | je `construct-leak` | Zone `blf/adapters/driving/`; je Integration eine Zone |
| B1 | Bestand | `make architecture-check` ohne Befund | Import von `PseudonymVault` in einem IAM-Modul, in einer Wegwerfkopie: Exit ungleich 0 mit Pfad und Zeile |

K1, K4 und S1 importieren mit Alias (`import … as …`), K2 nennt den ausgeschriebenen Namen. K4 und S1 liegen unter
`kompositionsnah` neben `komposition`, sodass eine Zone ohne abschließendes Trennzeichen sie freigäbe (Mutation: `/` am
Ende der Zone entfernt). K8, S5 und `blf-micronaut` in K5 kamen beim Bau hinzu: Jeder Name steht je Sprache einmal rot
(`.harness/skills/reviewer.md`, „Wächter-Rand“), und die Zone der zweiten Integration hielt sonst kein Beispiel und kein
Bestand. Die übrigen Zonen (`blf-api`, Persistenz, Testkit, Durchstich) hält der Bestand über B1.

### Satztabelle

| Satz | Träger |
|---|---|
| `SPEC-082` `ARCH-NEG-11` „aus einem Connector-Artefakt“ | K1 |
| `SPEC-082` `ARCH-NEG-11` „einem IAM-Modul der Anwendungsschicht“ | K2, K6, K7; die Referenzanwendung außerhalb der Verdrahtung K4, K8 |
| `SPEC-082` `ARCH-NEG-11` „einem Lesepfad außerhalb von `ARC-061`“ | K3 für andere Module; innerhalb von `blf-engine` und `blf-security` Ausnahme: Review |
| `SPEC-082` „Orte in der Referenzanwendung“ | K4, K5, K8, S1, S3, S5; E2E zu `ARCH-NEG-11` B1; Projekte nach `SPEC-283` Nr. 7 b) und c) Ausnahme: entstehen erst in [slice-606](../open/slice-606-kompositionen-der-referenzanwendung-mit-getrenntem-classpath-starten.md) |
| `SPEC-082` `ARCH-NEG-11`, Dekorator der Lesesicht und Aufruf über das Paket `frist` | K5 |
| `SPEC-388` Nr. 7 b) „kein anderer Teil des Lesepfads ruft `keys`“ | K3; innerhalb der zwei Module Ausnahme: Review |
| `SPEC-082` `ARCH-NEG-20`, `SPEC-454` Nr. 9 „importiert kein Driving Adapter `ProcessStepPort` außer den Paketen eines Prozess-Adapters“ | S1, S2, S3, S4, S5, S7 |
| `SPEC-082` zu `-11` und `-20` „den Namen, auch in einer Zeichenkette“ | K7, S6; nach einem Kommentarzeichen in einer mehrzeiligen Zeichenkette oder Vorlage Ausnahme: Review |
| `SPEC-279` Nr. 2 d) „`ProcessStepPort` ruft der Worker eines Prozess-Adapters“ | S3, S4 |
| `SPEC-082` „Alle Fixtures müssen den vorgesehenen Gate-Fehler nachweisen“ | K1 bis K4, K7, K8, S1, S2, S4 bis S7 |
| `SPEC-279` Nr. 3, übrige Regeln | Ausnahme: schon gehalten; §7 nennt je Regel die Prüfung |
| `SPEC-454` Nr. 9: kein Angebot der Operation über das Netz | S1 für den Import; ein weitergereichtes Objekt ohne Namen Ausnahme: Review |

### Nachzug der Texte

Eigener Commit nach dem grünen Lauf und vor dem Review; die Sensor-Beschreibung geht mit der Regel (`AGENTS.md` §4).
Die Spezifikation bindet das Review schon daran, dass Regel und Beispiel stehen; eine Entscheidung des Architects
braucht das nicht.

- `SPEC-082`: `-11` und `-20` entfallen in der Aufzählung dessen, was `architecture-check` nicht abweist, und im letzten
  Satz des Absatzes; dort bleibt `-19`. Als Grenze beim Review bleibt der Lesepfad in den zwei Modulen (`-11`) genannt.
  Die Tabelle der Beispiele erhält je eine Zeile. Ein Absatz „Orte in der Referenzanwendung“ nennt die erlaubten Orte
  dort (Wortlaut des Architects vom 2026-12-22), und die Grenze nennt den Typalias und Kommentarzeichen in einer
  mehrzeiligen Zeichenkette oder Vorlage. Historie: eine Zeile, ohne Slice und ohne ADR.
- `SPEC-279` Nr. 4 zu `HEX-03`: b) nimmt `ProcessStepPort` aus: in `blf-process` über die Verbotsliste, in den übrigen
  Paketen über das Textmuster zu `ARCH-NEG-20`. Die Zeile `HEX-03` der Tabelle nennt das Textmuster, und f) nimmt den
  Port aus; ohne das widerspräche er S2 und S4. Die Einleitung nennt für ihn die eigene Grundlage
  ([LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)).
- Reviewer-Skill: Die zwei Regeln verlassen „Regel, die kein Gate hält“; es bleiben die Grenze oben und Zugriffe ohne
  Namen.
- `harness/sensors/architecture-check.md`: Regel, Beispiele und dieselbe Grenze.

### Überschneidungen

| Slice | Gemeinsam | Folge |
|---|---|---|
| [slice-075](../done/slice-075-test-fuer-logik-im-typmodul.md) | `.a-check.yml`, Beispielbaum, derselbe Absatz in `SPEC-082`, derselbe Punkt im Reviewer-Skill, Sensor-Beschreibung | slice-075 ist abgeschlossen; dieser Slice setzt auf dessen Stand auf |
| [slice-604](../open/slice-604-schalter-von-a-check-uebernehmen.md) | wie bei 075, dazu `beispiele_soll` und die Nummern der Beispiele | nacheinander, Reihenfolge frei; der spätere prüft die Befunde aller Beispiele neu |
| [slice-566](../in-progress/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md), [slice-302](../in-progress/slice-302-validierungsregeln-am-objektpfad-anbinden.md), [slice-317](../in-progress/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md), [slice-582](../in-progress/slice-582-neuberechnung-mit-unbekannten-urhebern-gegen-jede-identitaet-pruefen.md) | keine Datei außer Stempeln; ihr Code unterliegt danach den Regeln | laufen nebeneinander; wer später nach `main` geht, fährt `make gates` auf dem gemeinsamen Stand |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-075](../done/slice-075-test-fuer-logik-im-typmodul.md) liegt in
`done/` (erfüllt am 2026-12-22), und kein Slice in `in-progress/` nennt in §3 `.a-check.yml` oder
`.harness/skills/reviewer.md` als Datei, die er ändert (Abgleich vom 2026-12-22 mit slice-566, slice-302, slice-317 und
slice-582: keiner nennt sie). `PseudonymKeyProvider`, `PseudonymVault` und `ProcessStepPort` liegen als Ports in
`blf-api` vor (erfüllt). Die Zeilen nutzen `constructs` des gepinnten a-check; die Annahme von
[ADR-0074](../../adr/0074-was-architecture-check-von-a-check-uebernimmt.md) ist keine Voraussetzung.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Eine der zwei Regeln braucht eine andere Form als `constructs` mit Zone; sie geht
  dann in einen eigenen Slice, und die andere bleibt hier.
- `in-progress` → `open` (blockiert): Eine Regel trifft Code des Bestands, dessen Zulässigkeit die Spezifikation nicht
  klärt; der Architect entscheidet.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine Regel trifft legitimen Code, den ein laufender Slice erst nach dem 2026-12-22 schreibt. — **Ausgang:**
  entfallen: Probe-Merges der Verifikation mit slice-566 und slice-582 sind ohne Befund. slice-302 nennt keinen der
  Namen in geänderten Dateien, slice-317 im Hauptquelltext allein in `blf-security`, also in der Zone (gelesen am
  2026-12-23 auf `36b6c5250` und `5a11724a8`).
- Die Zonen sind Teilstrings des Pfads: Ein REST-Adapter im Paket `komposition` bliebe ohne Befund. `SPEC-283` Nr. 7
  gibt dem REST-Adapter ein eigenes Projekt; eine Klasse am falschen Ort hält das Review. — **Ausgang:** entfallen:
  Mit dem eigenen Projekt liegt der REST-Adapter außerhalb der Zone; den Rest nennt die Sensor-Beschreibung §Grenze
  Nr. 12.
- Nach einem Kommentarzeichen in einer Zeichenkette sieht a-check v0.26.0 einen ausgeschriebenen Namen nicht, im
  Umfang der Sensor-Beschreibung §Grenze Nr. 13 (Review-Befunde F-1 und F-6). In der Konfiguration ist das nicht
  ohne Weiteres zu schließen: Ein Muster auf die Lage selbst sieht das entfernte `/*` nicht und träfe jede
  mehrzeilige Rohzeichenkette, auch im Bestand. Eine zweite Zeile je Regel mit `strings: ignore` schlösse Kotlin,
  nicht Java, verdoppelte jeden Befund im Code und widerspricht
  [ADR-0074](../../adr/0074-was-architecture-check-von-a-check-uebernimmt.md) Nr. 3 f). — **Ausgang:** weiter offen, im
  Register unter `BEO-ALL/waechter-zusage-gilt-am-rand-nicht`; dem Operator als Fehler von a-check gemeldet. Bis zu
  einer Fassung ohne ihn hält das Review die Lücke.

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

**Prüfung je Regel aus `SPEC-279` Nr. 3** (gelesen gegen `.a-check.yml` und den Beispielsatz):

| Regel | Prüfung | Rest beim Review |
|---|---|---|
| `HEX-01` | `make architecture-check`: `layers`, `edges`, `shapes`, Muster der zweiten Rolle; Beispiele 6, 11, 19, 30, 31 | Kanten aus Plugins, Wurzel-Build-Datei und Versionskatalog |
| `HEX-02` | `make architecture-check`: `tech`, Muster der JDK-Technik, `shapes`; Beispiele 1 bis 5, 12, 13, 17, 27 | Technik ohne Namen (inferierter Typ) |
| `HEX-03` | `make architecture-check`: `edges`, `forbidden_constructs`, Muster zu `ProcessStepPort`; Beispiele 8, 20 bis 26, 43 | ein anderer Driving Port als der des Moduls (`SPEC-279` Nr. 4 f)), Zugriff ohne Namen |
| `HEX-04` | `make architecture-check`: `edges`; Beispiele 9, 16. Den Pseudonym-Port im Connector hält dazu Beispiel 42 | Zugriff ohne Namen |
| `HEX-05` | `make architecture-check`: Muster der Port-Namen, `edges`; Beispiele 7, 10, 29, 32 | Port ohne Namen aus `SPEC-279` Nr. 1, exportierte Schnittstelle eines Adaptermoduls |
| `HEX-06` | Port-Contracts (`make contract-test`) | kundenspezifische Entscheidung im Adapter (`SPEC-035`) |

- **Was hat funktioniert:** Beide Regeln stehen in `.a-check.yml` und sind am Bestand ohne Befund. Die
  [Verifikation](../../../reviews/2026-12-23-slice-078-verifikation.md) setzte den Namen an 15 Orten zu `ARCH-NEG-11`
  und an den Orten zu `ARCH-NEG-20` in echte Module ein; jeder Ort außerhalb der Zonen wurde rot.
- **Was ging anders als geplant:** Das [Code-Review](../../../reviews/2026-12-22-slice-078-code-review.md) fand eine
  Lücke im Werkzeug (F-1): Nach einem Kommentarzeichen in einer mehrzeiligen Zeichenkette sieht a-check den Namen nicht.
  Sie ist benannt, nicht geschlossen. Zu F-5 fehlte eine Festlegung; die erlaubten Orte in der Referenzanwendung stehen
  jetzt in `SPEC-082`. Die Verifikation fand zwei Eigenschaften von `ARCH-NEG-20` ohne Beispiel (V-1), die `ARCH-NEG-11`
  zum Teil schon hatte. F-6 und V-1 sind nach der Verifikation mit `5d41d6816` und `c302d28ca` behoben; die beiden dort
  grünen Mutationen sind im Protokoll des Implementers jetzt rot. Eine zweite Verifikation gab es dafür nicht.
- **Steering-Loop-Eintrag (geschärfte Regel):** Sagt ein Satz eine Prüfung für mehrere Regeln gleicher Bauart zu,
  braucht jede Regel jede Randform als eigenen Fall; ein Fall der Schwesterregel zählt nicht. Ein Prüfer von Quelltext
  wird dazu mit Kommentarzeichen in ein- und mehrzeiligen Zeichenketten geprobt.
  liegt in: `.harness/skills/reviewer.md` §Klassifikation, „Wächter-Rand“ · seit slice-078
- **Beobachtungs-Register (`../observations/`):** neue Belege in
  [`BEO-ALL/waechter-zusage-gilt-am-rand-nicht`](../observations/BEO-ALL/waechter-zusage-gilt-am-rand-nicht/evidence/slice-078.md)
  (F-1, F-2, F-6, V-1),
  `BEO-ALL/target-zeile-hinter-dem-inhalt`
  ([Beleg](../observations/BEO-ALL/target-zeile-hinter-dem-inhalt/evidence/slice-078.md),
  F-4) und
  [`BEO-ALL/waechter-verbietet-ueber-die-klasse-hinaus`](../observations/BEO-ALL/waechter-verbietet-ueber-die-klasse-hinaus/evidence/slice-078.md)
  (F-5).
- **Folge-Slices:** keine neuen. Auf diesen Slice warten
  [slice-604](../open/slice-604-schalter-von-a-check-uebernehmen.md) (nimmt Beispielnummern ab 44) und
  [slice-606](../open/slice-606-kompositionen-der-referenzanwendung-mit-getrenntem-classpath-starten.md) (ergänzt die
  Orte des neuen Projekts zu beiden Regeln).
- **Risiken aus §6:** zwei entfallen, eines weiter offen; die Ausgänge stehen dort.

**Laufbelege.** Auf `c302d28ca` (enthält `main` `8e8e14c2b`) endete `make gates` mit Exit 0; `make stempel-check` darin
nennt keine offene Einheit. `make architecture-fixtures` meldet 43 Beispiele mit 76 Befunden wie erwartet.

**E2E und Integration:** kein Lauf. Der Diff enthält keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7 und keine Eingabe
einer Integrationseinheit (Verifikation, „Auslöser“); die zwei Commits danach ändern allein Beispiele, Texte und den
Stempel des Beispielsatzes.

Die drei Paarungen prüft die nächste Wellen-Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall`; dieser Slice gibt zwei
Zusagen, die das Review hält, ihren Fall.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
