# Slice slice-185: Szenarien der fünf Driving Ports des Audits und der Aussteller

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:**
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit);
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung);
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität);
[ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md);
[ADR-0087](../../adr/0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md) (`Proposed`).

**Berührte Spec-Stellen:** `SPEC-299` · `SPEC-102` · `SPEC-481` · `SPEC-482` · `SPEC-222` · `SPEC-300` · `SPEC-480` ·
`SPEC-441` · `SPEC-123`

**Verantwortlich:** Codex (Zweig `slice-185`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die fünf Driving Ports `AuditQueryPort`, `AuditVerifier`, `AuditRetention`, `IssuerRejectionPort` und
`IssuerKeyRecordPort` führen Contract-Szenarien im Testkit `blf-testing`, die gegen ein Testdouble laufen und unter
Mutation rot werden.

`SPEC-299` Nr. 2 b) und `SPEC-102` verlangen die Szenarien je Driving Port, und die Abschnitte `SPEC-481`, `SPEC-482`,
`SPEC-300` Nr. 2 e) und `SPEC-480` Nr. 6 f) nennen keine (Lücke G-1 aus `slice-136`); `slice-136` hat die Ports gebaut
und die Szenarien als „benannt statt gebaut“ geführt. Der Slice leitet die Szenarien aus Wirkung und Fehlern des
jeweiligen Abschnitts ab, nach dem Muster von `slice-171` (Fixture-Kennung `<KÜRZEL>-SC-nn`, `portId` je Port, Katalog
der Verletzungen je Zusage); Kennungen, die die Spezifikation nicht festlegt, wählt der Plan und nennt sie als Lücke
(Träger: `slice-187`).

Dazu gehören die zwei Zusagen von `slice-135` §7, die `slice-136` als „benannt statt gebaut“ führt: der unbekannte
Cursor von `AuditQueryPort` (`SPEC-481` Nr. 3: `SCHEMA_VALIDATION_FAILED`) und `AuditCheckpoint.headAuditId` samt
`AuditHead` (`SPEC-222` Nr. 2 d)).

**Geprüft vor dem Schnitt, nicht doppelt getragen:** `slice-171` trägt die Szenarien von `BusinessLogicRuntime`,
`AllowlistPort`, `OperatorBindingPort` und `UndeterminedValuePort`, `slice-177` die der Policy-Abfragen, `slice-173`
die Lücken der Einstiegs-Ports, `slice-152` die IAM-Fälle; kein Slice in `open/`, `next/` oder `in-progress/` nennt
einen der fünf Ports als Gegenstand von Szenarien.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `ISO-08` und `ISO-09` (`SPEC-304` Nr. 1) — `slice-152`; `ISO-09` ruft `IssuerRejectionPort.record` und prüft
  `ISSUER_TENANT_REJECTED` im Audit der Installation, es ist ein Fall des Driving Adapters und braucht die
  Mandantenverwaltung.
- Die Nachweise `LIB-E2E-005`, `TEN-E2E-003` (`SPEC-481` Nr. 7) und `E2E-028`, `make audit-chain-verify` (`SPEC-482`
  Nr. 8) — sie brauchen die Umsetzung, `wave-004-kern`.
- Den Geltungsraum sowie `lifecycle` und `policyChange` nach `SPEC-123` trägt `slice-186`;
  ohne sie lässt sich kein Fall von `IssuerKeyRecordPort`
  (`policyChange`) und keiner der geschützten Angaben von `AuditQueryPort` bilden, deshalb folgt dieser Slice ihm.
- Die Entscheide G-2, G-3, G-6, G-8, G-9, G-10 und G-11 aus `slice-136` — `slice-187`; der Slice fragt nicht ab, was
  die Spezifikation dort offen lässt.
- Umsetzung der fünf Ports in `blf-security` und Prüfoperation — `wave-004-kern`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Je Port ein Satz Szenarien mit Fixture-Kennung und `portId`, im Gerüst von `slice-134` grün gegen ein
      vertragskonformes Testdouble und rot gegen eines mit Verletzung (je Szenario mindestens eine, die es und nur die
      Szenarien färbt, die dieselbe Zusage prüfen); ein Teil, den die Szenarien nicht prüfen, steht als Teil-Vermerk.
- [x] Der unbekannte Cursor von `AuditQueryPort` und `headAuditId`/`AuditHead` haben je einen Fall; die Prüfung der
      Zusagen von `SPEC-481` Nr. 4 (geschützte Angaben) läuft gegen ein Double mit den Feldern aus `slice-186`.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-api` | KDoc | Beschreibt die bereits vorhandenen Lebenszyklusfelder beim Lesen |
| `blf/testing/blf-testing/src/main` | neu | Szenarien und je eine Fixture-Schnittstelle der fünf Ports |
| `blf/testing/blf-testing/src/test` | neu | Testdoubles (`memory/`), Katalog der Verletzungen, Einstieg, Prüfung der Verletzungen; `ContractGateTest` nimmt die Ports auf |
| `harness/README.md`, `docs/developer/bauen-und-testen.md` | update | Zeile von `make contract-test` nennt die Szenarien ohne Zahl (`AGENTS.md` §4) |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

Lesen, Prüfen/Aufbewahren und Aussteller sind die drei Lieferpunkte. Jede Suite hat einen eigenen `portId` und einen
frisch eingerichteten Aufbau aus Port und Fixture. Beobachtungen laufen über die Ergebnisse und den unabhängig vom
Driving Port gelesenen Bestand. Die Katalogprobe erwartet für jede eingespielte Abweichung die genaue rote Fallmenge.

| Fixture | `portId` | Zusage und unabhängige Beobachtung | Eingespielte Abweichung |
|---|---|---|---|
| `AUQ-SC-01` | `audit-query` | SPEC-481 Nr. 1–3 und 6, SPEC-288: A liest Archiv und Online über eine Seitengrenze nach Kettenposition auch bei gegenläufiger Kennung und Ereigniszeit; Ende und leerer Rest haben keinen Nachfolger. B liest seinen eigenen Bestand, Installation bleibt getrennt. Lesen ändert keine Kette. | Archiv ausgelassen, Sortierung nach Kennung oder Zeitpunkt, Cursor zu früh gesetzt oder fremde Einträge |
| `AUQ-SC-02` | `audit-query` | SPEC-481 Nr. 1, 3 und 5, SPEC-441 Nr. 7 a): Fremder, zur Installation gehöriger, entfernter und nie vorhandener Cursor führen für zugelassenes Lesen gleich zu `SCHEMA_VALIDATION_FAILED`; bei fehlender Berechtigung gilt `ACCESS_DENIED` auch beim gültigen Cursor, und die unabhängigen Lesezähler beider Mandanten und der Installation bleiben gleich. Zugelassene Abfragen erhöhen den Zähler ihrer Kette. | Cursor ersetzt den Anfang, wird vor `audit.read` ausgewertet oder die Kette wird trotz richtigem Abweisungscode zuvor gelesen |
| `AUQ-SC-03` | `audit-query` | SPEC-481 Nr. 4, SPEC-227 Nr. 2: beide Gründe und vier Datumsfelder gezielt schützen; bei gesetztem Eintritts- und Austrittsdatum bleibt das weiter erlaubte Datum stehen. Erwartet werden die exakte Projektion und unveränderte Kettenwerte mit `restricted`, oder die jeweils ausgelöste Policy-Fehlerkennung ohne Teilseite. | Feldschutz ignoriert, alle Daten eines Ereignisses gekürzt oder gescheiterte Policy als HIDE behandelt |
| `AVR-SC-01` | `audit-verifier` | SPEC-482 Nr. 1–2 und SPEC-222 Nr. 4 b–c): aktiver, gesperrter und gelöschter Mandant, nie angelegter Mandant, Installation. Vor dem ersten Aufruf existieren alle eigenen intakten Ketten mit Prüfpunkt. Die Kette des gelöschten Mandanten endet mit dem Ereignis des Prüfpunkts. Prüfgrenzen stammen aus der jeweiligen Kette. | Gesperrte/gelöschte Mandanten abgewiesen, Installation als Mandant gemeldet, Nachfolgergrenze verschoben oder zuletzt vorbereitete Kette gelesen |
| `AVR-SC-02` | `audit-verifier` | SPEC-222 Nr. 4 b–e): signierter Prüfpunkt mit Kopfversatz, daneben eine intakte Kette. Fehlenden jüngsten Prüfpunkt und den Verlust des nachfolgenden Kettenteils bei erhaltenem älterem Prüfpunkt über `lastKnownSequence` erkennen. | Kopfprüfung oder bekannte letzte Sequenz ignoriert |
| `AVR-SC-03` | `audit-verifier` | SPEC-222 Nr. 4 g): nicht geladener Schlüsselbestand ergibt `NOT_EXECUTED` mit leerer Befundmenge und ohne Prüfgrenzen. | Fehlerphase als `OK` ausgegeben |
| `ART-SC-01` | `audit-retention` | SPEC-123 a–c, SPEC-222 Nr. 2–3, SPEC-482 Nr. 3–4: überführen, nur abgelaufenen Kettenanfang entfernen. Auch ein abgelaufenes Glied hinter einem noch aufzubewahrenden Glied bleibt unverändert. Festgeschriebener Prüfpunkt nennt `AuditHead` unmittelbar vor `AUDIT_CHECKPOINT` und den Hash des entfernten Vorgängers. Ergebnis und Kettenzustand nach Commit stimmen überein. | Entfernung über das Präfix hinaus oder eines abgelaufenen Glieds dahinter, falscher Anker, Kopf nach eigenem Append oder alte Prüfgrenzen |
| `ART-SC-02` | `audit-retention` | SPEC-222 Nr. 3, SPEC-482 Nr. 4: nicht verfügbarer Signaturschlüssel führt zu `CHECKPOINT_SIGNING_UNAVAILABLE`, keine Entfernung und kein neuer Prüfpunkt; die junge Zeile bleibt nach dem unabhängigen Blick auf das Archiv online. Abbruch ohne Commit liefert keine `verification`. | Entfernung, Überführung der jungen Zeile oder künstliche Prüfung ohne Commit |
| `ART-SC-03` | `audit-retention` | SPEC-482 Nr. 1 und 4, SPEC-123 e), SPEC-352: Installation und gesperrter Mandant bleiben getrennt. Vollständig fällige gelöschte Kette verschwindet mit ihren Prüfpunkten, mit Gegenereignis der Installation und ohne `verification`; nie angelegter Mandant ist `TENANT_UNKNOWN`. | Lauf gegen fremde Kette, gelöschte Kette beibehalten, Gegenereignis fehlt oder Prüfbericht für entfernte Kette |
| `IRP-SC-01` | `issuer-rejection` | SPEC-300 Nr. 2 e), SPEC-352 Nr. 7: Inhalt der Installationsereignisse für gültige Kennung und fehlende Kennung direkt lesen; Mandantenketten unverändert. | Objekt-ID, Akteur oder Scope falsch |
| `IRP-SC-02` | `issuer-rejection` | SPEC-300 Nr. 2 e), SPEC-352 Nr. 7: festes Fenster und Limit, einzelne Ereignisse genau am Limit, kein weiteres kurz davor, getrennte Aussteller. | Zähler global oder Vergleich um eins versetzt |
| `IRP-SC-03` | `issuer-rejection` | SPEC-300 Nr. 2 e), SPEC-442: fehlende Installations-ID und Persistenzfehler im jeweiligen Aufbau liefern ihre Codes und kein Ereignis. | Fehler geschluckt oder Teilwirkung vor Abbruch |
| `IKR-SC-01` | `issuer-key-record` | SPEC-480 Nr. 6 f): Treffer online und im Archiv, exakte Kombination aus Mandant, Aussteller und Zahl. Installation ersetzt keinen Mandantentreffer. Alle Ketten bleiben unverändert. | Archiv ausgelassen oder Suchkoordinate ignoriert |
| `IKR-SC-02` | `issuer-key-record` | SPEC-480 Nr. 6 f), SPEC-442: nach beobachtetem Treffer eine Lesestörung setzen, Fehler statt Boolean, danach Treffer und Bestand unverändert. | Lesestörung als falscher Wert ausgegeben |

**Teil-Vermerke.** Die öffentlichen Prüffälle tragen die Zuordnung von Befunden, Geltungsräume, Prüfgrenzen und
beobachtbare Wirkungen. Vollständige kanonische Nutzlast und Produktionssignaturen, Schlüsselrotation, reine
NOTICE-Ergebnisform, Restore, Durchgriff der neutralen Cursor-Ausnahme, Sperren/Prozessneustart und Betriebsnachweise
bleiben bei den zugehörigen Folgeschnitten. Für Aufbewahrung wird der Commit-Zeitpunkt vom Ereigniszeitpunkt getrennt.
Die neuen Aufbewahrungs-/Prüfpunktfelder aus SPEC-123 werden nur geprüft, soweit die vorhandenen Typen sie führen.
Bei Ausstellern bleiben Verwaltung, Statistik des Sammelereignisses, Worker und der OIDC-Aufrufweg gesondert.
Die Fehlerphase vor Ausführung des Verifier-Ports ist getrennt von `NOT_EXECUTED` in SPEC-222 Nr. 4 g).
`AuditKeyProvider` und `InitializationReport.auditVerification` bleiben bei ihren vorhandenen Nachweisen.
Die Aussteller-Fälle folgen den beiden bindenden Spec-Stellen; der ADR-Vorschlag trägt keine zusätzliche Zusage.

**Gelesen wurden** SPEC-042, SPEC-227 Nr. 2, SPEC-288, SPEC-301 Nr. 1, SPEC-352, SPEC-354, SPEC-441 Nr. 7,
SPEC-442 und SPEC-533/534. Die Fallkennungen und Teil-Vermerke werden für G-185-1 an `slice-187` übergeben.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-136`, `slice-186` und `slice-175` (ändert `SPEC-300` Nr. 2 e), die Szenarien
von `IssuerRejectionPort` lesen die Fassung danach) liegen in `done/`, die Spezifikation legt fest, was
`AuditChainStore.records` bei einem `after` tut, das die Kette nicht führt (G-10, Entscheid in `slice-187`), und kein
Slice, der dieselben Dateien in `blf-testing` ändert, liegt in `in-progress/`. Der Slice geht `slice-147` voraus: `make
contract-test` führt dann jeden Driving Port der Liste.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Fünf Ports mit eigenen Fixtures wachsen über drei
  Liefer-Punkte; sie teilen sich dann in Lesen (`AuditQueryPort`), Prüfen und Aufbewahren (`AuditVerifier`,
  `AuditRetention`) und Aussteller (`IssuerRejectionPort`, `IssuerKeyRecordPort`).
- `in-progress` → `open` (blockiert — Carveout?): Eine `SPEC-*` der genannten Ports wird in Name, Operation oder Typ
  geändert, oder [ADR-0087](../../adr/0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md)
  wird anders angenommen und ändert die zwei Aussteller-Ports.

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

- Der Slice wächst an der Grenze von drei Liefer-Punkten, weil fünf Ports zusammenkommen — **Ausgang:** entfallen.
- Ein Abschnitt nennt zu wenig Wirkung, um ein Szenario abzuleiten (`SPEC-480` Nr. 6 f) nennt keines); das Szenario
  wäre eine Erfindung — **Ausgang:** entfallen.
- [ADR-0087](../../adr/0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md) steht auf
  `Proposed`; die Szenarien von `IssuerKeyRecordPort` und `IssuerRejectionPort` stehen auf ihr
  (`BEO-ALL/abweichung-gedeckt-von-proposed-adr`) — **Ausgang:** entfallen.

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

- **Was hat funktioniert:** Die fünf Driving Ports tragen 14 Fälle für Lesen, Prüfen und Aufbewahren sowie
  Aussteller. Ein Fall vergleicht Feldmaskierung innerhalb eines Ereignisses. Die Aufbewahrungsfälle lesen
  Online-Speicher, Archiv, Prüfpunkte und Kettenkopf getrennt.
- **Was ging anders als geplant:** Die Nachschauen schärften die Auslöser und Orakel. Der Cursor-Fall sieht
  auch vorzeitige Zugriffe auf andere Ketten. Der Kürzungsfall liest alle verbleibenden Prüfpunkte zurück.
- **Belege:** Auf `6a1596cb` endete `make gates` mit Exit 0 und 541 bestandenen Vertragsfällen.
  Die beobachteten Prüfbelege stehen in `69cedfe9`. `make durchstich`, `make durchstich-keycloak` und
  `make durchstich-ganzer-weg` endeten auf `6a1596cb` mit Exit 0.
  [Unabhängige Verifikation](../../../reviews/2026-12-07-slice-185-verifikation.md).
- **Steering-Loop-Eintrag:** Eine Abweisung vor der Datenabfrage ist an den gelesenen Ketten beobachtbar.
  Bei Aufbewahrung unterscheiden sich Kette, Archiv und Prüfpunkte als unabhängige Wirkungen.
- **Beobachtungs-Register:** Kein zusätzlicher Eintrag. Die neuen Fälle benennen ihre Grenzen im Vertragsbericht.
- **Folge-Slices:** `slice-187` trägt die formale Aufnahme der Fixture-Kennungen, den Driven-Cursor-Fehler und
  die offene Ergebnisform bei reinen `NOTICE`-Befunden. Die übrigen Datenformen und Produktadapter folgen in den
  `slice-236` bis `slice-238` und `wave-003-persistenz`. [Roadmap](../in-progress/roadmap.md#nächste-wellen)
- **Risiken aus §6:** Drei Lieferpunkte reichen aus. Die Aussteller-Orakel kommen aus `SPEC-300` und `SPEC-480`.
  Der Vertrag trägt die Szenarien unabhängig vom Entscheid zu der noch offenen ADR.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen: `BEO-ALL/dod-sagt-ungebautes-zu` (verkörpert):
die DoD sagt nur zu, was die Abschnitte tragen; `BEO-ALL/tragende-stelle-ohne-fall` (verkörpert): je Zusage ein Fall
mit Einbau im Katalog; `BEO-ALL/szenario-der-nachweisliste-ohne-fall` (offen): die Liste der Szenarien je Driving Port
wird gegen die Fälle gelesen; `BEO-ALL/abschliessende-liste-unvollstaendig`: die Portliste ist die geschlossene Liste
aus `SPEC-279` Nr. 1; `BEO-ALL/pflichtfall-widerspricht-der-zusage` (offen): kein Orakel enger als die Spezifikation
(`slice-136` F-1: `RESTORE_GAP`).

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
