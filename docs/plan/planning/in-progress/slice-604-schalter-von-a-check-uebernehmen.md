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

- [x] **Konfiguration und Skripte:** `.a-check.yml` führt `qualified_names: [kotlin]`, `allowed_imports` für `iam-types`
      mit genau den Einträgen aus [ADR-0074](../../adr/0074-was-architecture-check-von-a-check-uebernimmt.md) Nr. 2 b)
      und `coverage: fail`; der Bestand ist ohne Befund. Das Aufrufskript weist auch `ignore_configurations` und
      `acknowledge` vor dem Start von a-check mit Exit 2 ab.
- [x] **Beispiele:** Beispiel 17 führt einen zweiten Befund (`app-impurity`). Neu sind der Import von `AtomicLong` in
      einem Typmodul (`import-unlisted`) und die Quelldatei ohne Schicht (`layer-unassigned`). Die Schlüsselprobe
      umfasst alle vier Schlüssel.
- [x] **Beschreibung:** `harness/sensors/architecture-check.md`, die zwei Zeilen in `harness/README.md`, `repo.mk`,
      `docs/developer/bauen-und-testen.md` und der Reviewer-Skill folgen
      [ADR-0074](../../adr/0074-was-architecture-check-von-a-check-uebernimmt.md) §Konsequenzen; keine nennt eine Zahl,
      die kein Lauf hält.

### Abnahme- und Closure-Pflichten

- [x] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make gates` grün: Exit 0 auf `fed70d068`; der Lauf auf `main` steht aus, siehe §7.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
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
| `tools/repo/architecture/beispiele/` (`baum/`, `erwartet.txt`) | update | Dateien zu B44 und B45; zweite Zeile zu Beispiel 17; Befunde der übrigen Beispiele unverändert |
| `harness/sensors/architecture-check.md`, `harness/README.md` | update | Vertrag, Regelquellen, Beispiele, Grenzen |
| `repo.mk`, `docs/developer/bauen-und-testen.md` | keine | Hilfetexte sind zutreffend und nennen keine Zahl (Abgleich unten) |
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

### Abgleich mit dem Bestand (2026-12-24, Stand `5f6a97b0e`)

- **Nummern:** `beispiele_soll` steht auf 43. Der Import im Typmodul wird B44, die Quelldatei ohne Schicht B45;
  B46 (Kante in der Build-Datei eines Typmoduls) kam mit dem Review dazu.
- **Liste der Importe:** Die drei Typmodule importieren allein aus `io.github.pt9912.openiam.blf.api`. Die Liste aus
  [ADR-0074](../../adr/0074-was-architecture-check-von-a-check-uebernimmt.md) Nr. 2 b) deckt den Bestand;
  sie bleibt, wie sie dort steht.
- **Probe in einer Wegwerfkopie** mit den drei Schaltern und dem gepinnten a-check: Der Bestand hat keinen Befund. Die
  Beispiele B01 bis B43 behalten ihre Befunde, B17 bekommt `app-impurity` dazu. Ein Eintrag der Liste ohne Punkt am
  Ende trifft genau: `java.time.InstantSource` ist trotz `java.time.Instant` ein Befund.
- **Schlüssel:** a-check nimmt `ignore_configurations` unter `build_edges` und `acknowledge` an `kern-port` in jeder
  der geprüften Quotungen an. `acknowledge` steht in der Zeile der Schicht; das Skript setzt die Form dort ein, statt
  sie anzuhängen.
- **Stelle des Schlüssels** (beim Bau gefunden): Das Aufrufskript suchte mit `printf … | grep -q` unter `pipefail`. Bei
  einem frühen Treffer bricht `printf` ab, und die Bedingung gilt als nicht erfüllt: `acknowledge` an `kern-port` und,
  schon auf dem Stand vor diesem Slice, ein `allow` am Anfang der Konfiguration gingen je nach Lauf durch. Das Skript
  sucht jetzt ohne Pipe, K4 hält es.
- **Hilfetexte:** `repo.mk` und `docs/developer/bauen-und-testen.md` nennen keine Zahl und beschreiben den Prüfer
  zutreffend. Beide bleiben unverändert, damit entfällt auch der Auslöser der E2E nach `SPEC-542` Anm. 10 Nr. 7.
- **Stempel:** Eingang des Satzes `fixtures-architecture-check` sind `.a-check.yml`, beide Skripte und der Beispielbaum;
  `tools/repo/stempel.sh` ändert sich nicht.
- **Skill:** Die Logik im Typmodul hält der Test aus
  [slice-075](../done/slice-075-test-fuer-logik-im-typmodul.md); sie kommt nicht unter die Regeln ohne Gate.

### Matrix je Eingang

Jede Zelle außer C1 läuft in `make architecture-fixtures`. „Kein Befund“ heißt eine Zeile `pfad:0: ohne-befund`.

| Zelle | Eingang | Ausgang (Spec-Stelle) | Rote Mutation |
|---|---|---|---|
| Q1 | B17: ausgeschriebener `java.sql.Connection` im Kern | `app-impurity` und `construct-leak` an einer Zeile (`SPEC-082`, `SPEC-279` Nr. 4) | `qualified_names` entfernt; `java.sql` aus `tech` entfernt; Muster aus `constructs` entfernt |
| I1 | B44, Kotlin: Import von `java.util.concurrent.atomic.AtomicLong` im Typmodul | `import-unlisted` (`SPEC-076` d), `SPEC-082`) | `allowed_imports` entfernt; `AtomicLong` in die Liste; Eintrag `java.util.` |
| I2 | B44, Kotlin: `java.util.*` | `import-unlisted` (`SPEC-076` d)) | Eintrag `java.util.` |
| I3 | B44, Kotlin: `kotlin.collections.List` | `import-unlisted` (`SPEC-076` d)) | Eintrag `kotlin.` |
| I4 | B44, Kotlin: `java.time.InstantSource`, Name beginnt mit einem Eintrag | `import-unlisted` (`SPEC-076` d) „genauer Eintrag“) | Eintrag `java.time.` |
| I5 | B44, Java: die fünf Typen des JDK, eine Annotation aus `blf-api`, eine Kotlin-Klasse des eigenen Typmoduls | kein Befund (`SPEC-076` d)) | je Eintrag der Liste einer entfernt |
| I6 | B44, Java: Import von `java.util.Map` | `import-unlisted` (`SPEC-076` d)) | `allowed_imports` entfernt; Eintrag `java.util.` |
| S1 | B45, Kotlin: Quelldatei in einem Verzeichnis ohne Schicht | `layer-unassigned` (`SPEC-279` Nr. 2) | `coverage: fail` entfernt; ein Schicht-Glob trifft das Verzeichnis |
| S2 | B45, Java: dasselbe | `layer-unassigned` (`SPEC-279` Nr. 2) | wie S1; `**/*.java` unter `exclude` |
| N1 | B18: je Typmodul ein ausgeschriebener Name der Sperrliste | je `construct-leak`, unverändert (`SPEC-076` d)) | `java.io` aus der Sperrliste entfernt |
| K1 | `ignore_configurations` unter `build_edges`: ohne, in doppelten und in einfachen Anführungszeichen, als Escape, als Block | Exit 2 vor a-check (`SPEC-080`, `SPEC-082`) | Schlüssel aus der Prüfung entfernt; Escape: die Prüfung der Escapes entfernt |
| K2 | `acknowledge` an der Schicht `kern-port`, dieselben vier Quotungen | Exit 2 vor a-check (`SPEC-080`, `SPEC-082`) | wie K1 |
| K3 | `allow` und `markers.ignore_symbols`, wie bisher | Exit 2 vor a-check (`SPEC-080`) | je Schlüssel aus der Prüfung entfernt |
| K4 | jede Form aus K1 und K3 am Anfang der Konfiguration statt am Ende | Exit 2 vor a-check (`SPEC-080`) | die Suche liest wieder aus einer Pipe mit `grep -q` |
| K5 | `acknowledge` als Escape an `kern-port` zwischen zwei Werten mit Apostroph, in doppelten Anführungszeichen und ohne | Exit 2 vor a-check (`SPEC-080`) | Zeichenketten in einfachen Anführungszeichen fallen wieder in jeder Zeile weg; für die Form ohne Anführungszeichen auch der `sed`-Ausdruck aus dem Review |
| A1 | B46: Build-Datei je Typmodul mit `implementation(project(":blf-persistence-postgresql"))` | je `shape-unlisted` (`SPEC-057` `SEC-26` (a), `SPEC-082` `ARCH-NEG-12`) | je Typmodul die Kante in seiner Allowlist |
| C1 | Bestand | `make architecture-check` Exit 0 ohne Befund | Import von `AtomicLong` in ein Typmodul des Bestands; im Kern ohne Import ausgeschrieben eine Klasse aus `org.springframework` und eine aus einem Typmodul; Quelldatei ohne Schicht |

### Satztabelle

| Satz | Träger |
|---|---|
| DoD 1 „`qualified_names: [kotlin]`“ | Q1 |
| DoD 1 „`allowed_imports` … mit genau den Einträgen“ | I1 bis I6: I5 hält jeden Eintrag, I1 bis I4 und I6 halten die Form; ein weiterer Eintrag ist Ausnahme: Review ([ADR-0074](../../adr/0074-was-architecture-check-von-a-check-uebernimmt.md) §Konsequenzen) |
| DoD 1 „`coverage: fail`“ | S1, S2 |
| DoD 1 „der Bestand ist ohne Befund“ | C1 |
| DoD 1 „weist auch `ignore_configurations` und `acknowledge` … ab“ | K1, K2 |
| DoD 2 | Q1, I1, S1, K1 bis K5 |
| DoD 3 | Ausnahme: Dokumente, Review; Links und Zellenlänge hält `make docs-check` |
| `SPEC-076` „in Kotlin über die Muster der Technik wie einen Import, sonst über Textmuster“ | Q1; Java-Hälfte Ausnahme: Variante derselben Zeile nach [ADR-0074](../../adr/0074-was-architecture-check-von-a-check-uebernimmt.md) Nr. 6 |
| `SPEC-076` Vorlagen-Ausdruck, Java-Import einer Kotlin-Klasse | Ausnahme: benannte Grenzen, Sensor-Beschreibung und Review; Proben der ADR |
| `SPEC-076` d) „geschlossene Liste für Importe“ mit Einträgen, Paketen, Wildcard und Standardbibliothek | I1 bis I6 |
| `SPEC-076` d) Sperrliste | N1; ihre Grenzen Ausnahme: Review |
| `SPEC-076` d) Allowlist der Build-Datei | A1 |
| `SPEC-076` d) Prozessor `blf-type-processor` | Ausnahme: kein Modul des Bestands, die Zeilen unter `shapes` bleiben |
| `SPEC-080` „einen der Schlüssel … Exit `2`“, „die beiden letzten an jeder Stelle“ | K1 bis K5, je Schlüssel am Fundort, an dem a-check ihn annimmt |
| `SPEC-082` Zeilen `ARCH-NEG-12`, ausgeschriebener Name, Quelldatei ohne Schicht | N1 und I1; Q1; S1 |
| `SPEC-082` „für jeden der vier Schlüssel“ | K1 bis K5 |
| `SPEC-253` Nr. 1 a) „Liste der Importe“ | I1 bis I6 |
| `SPEC-254` Typen, die ein Import voraussetzt | I5 |
| `SPEC-279` Nr. 2 „ist ein Befund“ | S1, S2; Modul ohne Quelldatei und fehlende Wurzel Ausnahme: Review nach demselben Satz |
| `SPEC-279` Nr. 3 und Nr. 4 `HEX-02` „auch für ausgeschriebene Namen der Technik ohne Import“ | Q1 |
| `SPEC-057` `SEC-26` (a) Import außerhalb der Liste | I1; Abhängigkeit auf ein Adaptermodul in der Build-Datei A1; Methode: Test aus [slice-075](../done/slice-075-test-fuer-logik-im-typmodul.md) |
| `SPEC-113` Anm. 2 | I1 bis I6, N1, Q1; `residualRisk` Ausnahme: Security Owner |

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
  Die Grenze entscheidet der Operator gesondert; sie hält diesen Slice nicht auf — **Ausgang:** eingetreten,
  übergeben an [slice-487](../open/slice-487-laufzeitschwelle-von-make-gates-entscheiden.md) mit Messung und Folge-ADR.
- Eine Eigenschaftskette, deren Teil wie eine Technik heißt, wird zum Befund
  ([ADR-0074](../../adr/0074-was-architecture-check-von-a-check-uebernimmt.md) Nr. 2 a)); blockiert das einen Diff,
  greift der Trigger der ADR — **Ausgang:** entfallen; der Bestand hat keinen solchen Befund, und einen künftigen fängt
  der Trigger.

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

**Closure, 2026-12-24.** `make architecture-check` findet jetzt einen ausgeschriebenen Namen der Technik ohne Import in
Kotlin, einen nicht zugelassenen Import in einem Typmodul und eine Quelldatei ohne Schicht. Der Bestand hat keinen
Befund.

- **Was hat funktioniert:** Der Abgleich mit dem Bestand vor dem Code. Die Probe in der Wegwerfkopie zeigte vorab, dass
  die Schalter keinen Code des Bestands ändern.
- **Was ging anders als geplant:**
  - Das Aufrufskript verlor Treffer: Es suchte die verbotenen Schlüssel mit `printf … | grep -q` unter `pipefail`.
    Endet `grep` früh, bricht `printf` ab, und der Treffer gilt als keiner. Auf dem Stand vor dem Slice ging `allow` in
    11 von 40 Läufen durch, `ignore_symbols` in 21. Das Skript sucht jetzt ohne Pipe, dort in keinem von 40.
  - F-1: Ein Escape zwischen zwei Apostrophen blieb unentdeckt. Behoben, K5 hält es.
  - F-2 und V-3: Kein Beispiel hielt die Allowlist der Build-Datei eines Typmoduls. B46 ist dazugekommen.
- **Berichte:** [Review](../../../reviews/2026-12-24-slice-604-review.md): 3 LOW, nicht merge-blockierend.
  [Verifikation](../../../reviews/2026-12-24-slice-604-verifikation.md): bestätigt, 2 LOW, 2 INFO. F-1 bis F-3, V-3 und
  V-4 sind mit `ca35e10ca` behoben; eine Nachschau verlangt das Review dafür nicht, die neuen Beispiele im Lauf belegen
  F-1 und F-2.
- **V-1 und V-2** sind auf `main` erledigt (`8220506e8`):
  [slice-487](../open/slice-487-laufzeitschwelle-von-make-gates-entscheiden.md) trägt die Grenze von 3 s,
  [slice-074](../open/slice-074-neubewertung-thr-031.md) die Neubewertung von `THR-031`.
- **Belege für den Security Owner** zu `SEC-26` (a): Beispiele 18 (gesperrter Name), 44 (Import) und 46 (Abhängigkeit in
  der Build-Datei) in `make architecture-fixtures`, die Methode im Typmodul hält der Test aus
  [slice-075](../done/slice-075-test-fuer-logik-im-typmodul.md). Teil (b) berührt dieser Slice nicht. `THR-031` bleibt
  bis zur Entscheidung unverändert.
- **Läufe:** `make gates` Exit 0 auf `fed70d068`, darin `make architecture-fixtures` und `make stempel-check`. Danach
  kam `main` dazu, allein mit Dateien unter `docs/` und `spec/`; `tools/repo/stempel.sh check` nennt auch dann keine
  Einheit ohne gültigen Stempel. E2E entfällt: Der Diff enthält keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7.

  **Ausstehend:** `make gates` auf `main`, nach dem Merge und vor dem Push.
- **Lerneintrag, neuer Sensor:** K4 in `make architecture-fixtures` setzt jeden verbotenen Schlüssel auch an den Anfang
  der Konfiguration. Kehrt die Suche über eine Pipe zurück, wird der Satz rot. Die einzelne Probe trifft den Fehler nur
  mit einer Wahrscheinlichkeit, der Satz über die Zahl seiner Formen.
- **Lerneintrag, geschärfte Regel:** Ein Eintrag in `allowed_imports` ohne Grundlage in der Spezifikation ist HIGH
  — liegt in `.harness/skills/reviewer.md §Klassifikation` · seit slice-604.
- **Beobachtungs-Register:** neu
  [Treffer verloren](../observations/BEO-ALL/treffer-hinter-grep-q-unter-pipefail-verloren/evidence/slice-604.md),
  keine Regel, weil es der erste Beleg ist. Belege zu
  [Zusage am Rand](../observations/BEO-ALL/waechter-zusage-gilt-am-rand-nicht/evidence/slice-604.md) (F-1),
  [tragende Stelle ohne Fall](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-604.md) (F-2, V-3) und
  [Folgepflicht ohne Träger](../observations/BEO-ALL/folgepflicht-einer-adr-ohne-traeger/evidence/slice-604.md) (V-1,
  V-2). F-3 und V-4
  (Zeilenumbruch) sind behoben, ohne Eintrag.
- **Offen mit Träger:** `tools/repo/solid-check.sh` sucht an der Stelle zu `excludes`, `includes` und `ignoreAnnotated`
  noch über eine Pipe. Bei der heutigen Größe von `detekt.yml` geht kein Treffer verloren. Wer das Skript als Nächstes
  ändert, stellt die Suche um; so steht es in der
  [Sensor-Beschreibung](../../../../harness/sensors/solid-check.md#grenze--was-das-grün-nicht-abdeckt).
- **Risiken aus §6:** eines eingetreten und übergeben, eines entfallen; Begründung dort.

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
