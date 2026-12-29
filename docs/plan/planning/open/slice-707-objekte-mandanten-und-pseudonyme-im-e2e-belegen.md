# Slice slice-707: Objekte, Mandanten und Pseudonyme im E2E belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:**
[LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) ·
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) ·
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) ·
[ADR-0002](../../adr/0002-code-first-objektmodell.md),
[ADR-0008](../../adr/0008-generischer-framework-kern.md)
(Fitness Function, Zeile „E2E“)

**Berührte Spec-Stellen:** `SPEC-085` (`E2E-001`, `E2E-006`, `E2E-021`, `E2E-036`) · die Szenarien `PSEUDO-E2E-003`,
`PSEUDO-E2E-010` und `PSEUDO-E2E-012` · `SPEC-222` Nr. 4 und Nr. 5 · `SPEC-237` Nr. 2 · `SPEC-300` Nr. 1 — gelesen,
nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Sieben Szenarien zu Typen, Mandanten und Pseudonymen laufen, bis auf zwei Teile unten, vollständig mit
PostgreSQL in der Basiskomposition. Heute sind sie nur in Teilen belegt, und kein Fall trägt ihre Kennung.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung am Hauptcode: Ein Befund geht als eigener Slice an die Stelle, die ihn verursacht.
- `E2E-031`, `E2E-033` und `E2E-034` — sie trägt
  [slice-708](slice-708-objektbefehle-wiederholung-und-audit-ausfall-im-e2e-belegen.md); zusammen wären es zehn
  Szenarien in einem Review.
- Aus `PSEUDO-E2E-012` nicht die Läufe nach der Vernichtung: Den vernichteten `MAC`-Schlüssel trägt
  [slice-739](../done/slice-739-laeufe-der-pseudonymisierung-ausfuehren-und-suchformen-entfernen.md) (B13a), den
  vernichteten `VAULT`-Schlüssel
  [slice-740](../in-progress/slice-740-tresor-auf-den-neuen-schluessel-umstellen.md) (C19). Beide
  bauen die Läufe, die dieser Teil prüft.
- Kein Lauf in der verteilten Komposition — sie baut
  [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md), das die Fälle dort wiederholt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Typen und Befehle:** `E2E-001`, `E2E-006`, `E2E-036` und `PSEUDO-E2E-003` laufen vollständig (T1 bis T6).
- [ ] **Mandanten:** `E2E-021` läuft vollständig, auch mit fremdem Prüfpunkt und gehaltenem Kettenkopf (M1 bis M5).
- [ ] **Bestand:** `PSEUDO-E2E-010` läuft vollständig, `PSEUDO-E2E-012` ohne die beiden Teile nach §1 (P1 bis P4).

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Der Diff ändert `referenzanwendung/` und damit einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7: Die Closure fährt
      alle E2E-Targets nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit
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
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/` (drei neue Testklassen; ein Typmodul mit den Randformen aus T3 bis T6 im selben Quellsatz) | neu | T, M und P |
| `SchemaRestartDurchstichTest.kt`, `AuditVerifierDurchstichTest.kt`, `NeuberechnungTest.kt`, `PrincipalIdentityDurchstichTest.kt`, `ProtectedValuesDurchstichTest.kt` ebenda | update | allein Tags der schon belegten Teilfälle |
| `docs/developer/spec-abdeckung.md`, `harness/sensors/durchstich.md`, `harness/README.md` §Sensors | update | Matrix und Beschreibung der neuen Fälle |

**Größe:** 4 neue Kotlin-Dateien, keine im Hauptcode.

**Schon belegt:** Diese Fälle bleiben, wo sie sind, und bekommen allein das Tag ihres Szenarios; der Slice schreibt sie
nicht neu. Es sind: Typ mit Text, Zahl und Referenz (`ProtectedValuesDurchstichTest`), gleicher Snapshot nach Neustart
(`SchemaRestartDurchstichTest`), gleiche `packageId` in zwei Mandanten (`NeuberechnungTest`), Exit 0, 1 und 2 des
Prüfers für einen Mandanten (`AuditVerifierDurchstichTest`) und die archivierte Löschung
(`PrincipalIdentityDurchstichTest`).

**Zustandsraum:** T: Deklaration (gültig, ungültig) × Wert (zulässig, an der Grenze, außerhalb, fehlend). M: Mandant
(A, B) × Gegenstand (Pseudonym, Auftrag, Instanz, Ereignis, Kette). P: Bestand (vorher, nachher) × Eingriff
(Deklaration geändert, Restore).

**Matrix nach Klassen** (alle in `make e2e-embedded`):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| T1 | `E2E-001`: Objekt des Typmoduls anlegen | Instanz mit Schema-Version; Zustand, ein Audit-Ereignis und eine Outbox-Zeile am selben Objekt; Tabellen und Spalten vor und nach dem Lauf gleich | E2E | Outbox-Zeile oder Audit-Ereignis entfällt; Schema-Version nicht gespeichert |
| T2 | `E2E-006`: Änderung ohne Recht, mit aktueller und mit veralteter Version | je `ACCESS_DENIED`; keine Mutation, keine Outbox-Zeile, kein Auftrag und kein Aufruf am Ziel | E2E | Version vor der Berechtigung geprüft |
| T3 | `E2E-036`: primitives Feld ohne `@Required`, Instanz ohne den Wert | Snapshot führt das Feld als Pflicht; `SCHEMA_VALIDATION_FAILED` mit Attributpfad, keine Instanz | E2E | primitives Feld gilt als optional |
| T4 | `E2E-036`: Typerweiterung mit Pflichtattribut | `TYPE_REGISTRATION_INVALID` mit Feldpfad, kein Snapshot, Initialisierung scheitert | E2E | Erweiterung mit Pflichtattribut angenommen |
| T5 | `PSEUDO-E2E-003`: Text mit 1 und 64 Zeichen | beide gelingen und tragen ihre Form | E2E | Grenze um eins verschoben |
| T6 | `PSEUDO-E2E-003`: 0 und 65 Zeichen, fehlende Pflichtangabe | je `SCHEMA_VALIDATION_FAILED` mit Attributpfad ohne Wert; kein Tresoreintrag, keine Instanz, kein Ereignis | E2E | Pseudonymisierung vor der Prüfung; Meldung nennt den Wert |
| M1 | `E2E-021`: gleicher Klartext in A und B, je `DETERMINISTIC` und `TOKENIZED` | die Pseudonyme beider Mandanten sind verschieden | E2E | Mandant geht nicht in die Ableitung ein |
| M2 | `E2E-021`: je Mandant ein Auftrag, eine Instanz und ein Ereignis, ein Worker für beide | jedes trägt den Mandanten seines Auslösers; geändert werden allein Objekte dieses Mandanten; ein Consumer sieht je Ereignis dessen Mandanten | E2E | Worker führt den Mandanten des zuerst gelesenen Auftrags fort |
| M3 | `E2E-021`: Schreiber hält den Kettenkopf von B, Append in A | der Append in A endet vor dem Freigeben; beide Ketten beginnen bei 1 mit eigener Wurzel und sind `OK` | E2E | gemeinsamer Kettenkopf |
| M4 | `E2E-021`: Prüfpunkt von B in der Kette von A, Schlüssel in A unbekannt | A meldet `CHECKPOINT_KEY_UNKNOWN` mit `tenantId` A und Exit 1; B ohne Befund | E2E | Prüfer sucht den Schlüssel über alle Mandanten |
| M5 | wie M4, Schlüsselkennung in A bekannt | `CHECKPOINT_SIGNATURE_INVALID` mit `tenantId` A und Exit 1; B ohne Befund | E2E | Signatur nicht geprüft |
| P1 | `PSEUDO-E2E-010`: neues Release mit `@Pseudonymized(TOKENIZED)` bei Bestand im Klartext | Objekte, Versionen, Ereignisse, wartender Auftrag und `version` unverändert; kein `PseudonymizationRun`, keine Freigabe verlangt | E2E | Start schreibt den Bestand um |
| P2 | wie P1, Vergleich der Snapshots und neues Objekt | die Änderung ist inkompatibel; das neue Objekt trägt `T1`, der Canary steht dort nirgends | E2E | Vergleich übergeht `pseudonymization`; Klartext geschrieben |
| P3 | `PSEUDO-E2E-012`: Objekt nach der Sicherung gelöscht, Restore, Wiederanwendung | Objekt, Versionen und Tresoreinträge entfernt, bevor der erste Aufruf angenommen wird; Scanner ohne Fund | E2E | Tresoreintrag bleibt; Annahme vor der Wiederanwendung |
| P4 | wie P3, dazu ein nach der Sicherung vernichteter Schlüssel | der Schlüssel bleibt vernichtet; die Kettenprüfung meldet allein die ausgewiesene Lücke | E2E | Schlüssel aus der Sicherung wieder aktiv; weitere Lücke nicht gemeldet |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `E2E-001`, Erwartung | T1; Ableitung und gleicher Snapshot schon belegt |
| `E2E-006`, Erwartung | T2 |
| `E2E-021`, Pseudonyme; Mandant der Aufträge, Instanzen und Ereignisse; Ketten; fremder Prüfpunkt | M1; M2; M3; M4 und M5 |
| `E2E-021`, gleiche `packageId` | schon belegt |
| `E2E-036`, primitives Feld; Erweiterung | T3; T4 |
| `PSEUDO-E2E-003`, gelingt; scheitert | T5; T6 |
| `PSEUDO-E2E-010`, Bestand; Vergleich und neues Objekt | P1; P2 |
| `PSEUDO-E2E-012`, Entfernen; Scanner; Kettenprüfung | P3; P3; P4 |
| `PSEUDO-E2E-012`, vernichteter `MAC`-Schlüssel und Lauf `PURGE_KEY_FORMS` | Ausnahme: Träger [slice-739](../done/slice-739-laeufe-der-pseudonymisierung-ausfuehren-und-suchformen-entfernen.md), Zelle B13a |
| `PSEUDO-E2E-012`, vernichteter `VAULT`-Schlüssel und Läufe `REKEY_VAULT` | Ausnahme: Träger [slice-740](../in-progress/slice-740-tresor-auf-den-neuen-schluessel-umstellen.md), Zelle C19 |
| [ADR-0002](../../adr/0002-code-first-objektmodell.md) und [ADR-0008](../../adr/0008-generischer-framework-kern.md), Fitness Function, Zeile „E2E“: `E2E-001` | T1; verteilter Lauf [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) |
| DoD Typen und Befehle / Mandanten / Bestand | T1 bis T6 / M1 bis M5 / P1 bis P4 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der Operator gibt den Bau eigens frei.
[wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) ist eröffnet, und
[slice-595](slice-595-typregistratur-auf-beschreibungen-umstellen.md) liegt nicht in `in-progress/`: Beide ändern
Typdeklarationen im Test (T3, T4).

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) beginnt, das die Fälle in der
verteilten Komposition wiederholt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): P1 bis P4 gehen in einen eigenen Slice mit derselben Bindung nach außen.
- `in-progress` → `open` (blockiert): Ein Fall wird durch den Hauptcode rot; der Befund bekommt einen eigenen Slice,
  auf den dieser wartet.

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

- Liegt [slice-595](slice-595-typregistratur-auf-beschreibungen-umstellen.md) beim Start schon in `done/`, erzeugt der
  Prozessor die Beschreibung der Typen; T4 scheitert dann womöglich beim Bauen statt bei der Initialisierung. Der
  Planner liest T3 und T4 vor dem Start gegen `main` — **Ausgang:** bei der Closure.
- M3 braucht einen beobachteten Wartezustand statt einer Zeitspanne, sonst flackert der Fall — **Ausgang:** bei der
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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert allein den E2E-Quellsatz
unter `referenzanwendung/`.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/szenario-der-nachweisliste-ohne-fall` (die Szenarien
standen in der Spezifikation und in keinem Plan) und `BEO-ALL/bestandsfall-ohne-kennung-bleibt-ohne-nachweis`
(vorhandene Teilfälle tragen die Kennung nicht).

Alle berührten Sub-Areas GF.
