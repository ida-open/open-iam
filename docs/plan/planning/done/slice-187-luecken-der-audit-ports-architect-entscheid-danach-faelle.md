# Slice slice-187: Lücken der Audit-Ports: Architect-Entscheid, danach Fälle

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
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität);
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) (Scope);
[ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-458` · `SPEC-207` · `SPEC-222` · `SPEC-482` · `SPEC-304` · `SPEC-299` ·
`SPEC-301` · `SPEC-341` · `SPEC-241` · `SPEC-366` · `SPEC-408`

**Verantwortlich:** Codex (Zweig `slice-187`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Lücken, die `slice-136` bei den Audit-Ports benannt statt gebaut hat, stehen in der Spezifikation fest,
und Typen, Doubles und Fälle von `AuditKeyProvider` und `AuditVerifier` folgen ihr, soweit die
Festlegung am Port sichtbar ist. Gewählt sind heute die Formen in Klammern; der Architect bestätigt oder legt anders
fest:

- **G-2** `AuditSigningKey.publicKey` ist im JVM-Port `java.security.PublicKey`; der Austausch verwendet das
  DER-kodierte X.509 `SubjectPublicKeyInfo` (`SPEC-458` Nr. 1).
- **G-3** `ECDSA_P256` liefert und prüft DER mit SHA-256 (`SPEC-222` Nr. 2 c), `SPEC-458` Nr. 5). `AKP-CT-01`
  prüft beide Verfahren sowie die Form des öffentlichen Schlüssels. Eine Gegenprobe liefert bei sonst gültiger
  ECDSA-Signatur das feste Format `r‖s`.
- **G-6** Eine ausgeführte Auditprüfung mit allein `NOTICE` liefert `FINDINGS` bei Gate-Exit `0` (`SPEC-222` Nr. 4 g)).
  Ein Fall ohne Manipulationsbefund beobachtet Bericht und Schwere; eine Gegenprobe liefert bei gleichem Befund `OK`.
- **G-8** Kennungen `AKP-CT-04` und `ISO-01` des Ports `audit-key`: in `SPEC-458` Nr. 5 aufnehmen oder streichen, und
  `AuditKeyProvider` in die Liste der Isolationsfälle von `SPEC-304` Nr. 1 aufnehmen (Verifikation V-5).
- **G-9** Reihenfolge von `InitializationReport.auditVerification` (`SPEC-482` Nr. 5): die Szenarien vergleichen nach
  `tenantId`; Vorschlag: die Ordnung des Restore (`SPEC-222` Nr. 5) auch für den Bericht.
- **G-11** Art der Ausnahme von `AuditKeyProvider.sign` für einen unbekannten und für den Schlüssel eines anderen
  Geltungsraums (`SPEC-304` Nr. 1 „wie nicht vorhanden“, `SPEC-458` ohne Fehlercode): ob die Fälle die beiden gleich
  antworten lassen.
- **G-185-1** Kennungen der Szenarien der fünf Driving Ports (`SPEC-102`, `SPEC-299` Nr. 2 b)), die `slice-185` wählt;
  Vorschlag: Zeilen in `SPEC-299` Nr. 6.

- **Rest aus `slice-186`** (SPEC-301 Nr. 4): Feldform von `tenantChange` bei `TENANT_CHANGE` mit `REJECTED`
  im Installationsaudit für nicht vorhandene oder ungültig bezeichnete Mandanten. Die Gruppe `tenantChange` fehlt
  in diesen Ereignissen. Die Negativprobe fügt eine Zustandsgruppe in die Installationsabweisung ein.

- **Rest aus `slice-237`** (SPEC-341 Nr. 3, SPEC-340 Nr. 2): exakte `organisation.transition`-Codes und
  Feldkombinationen für die vier Organisationsaktionen stehen in `SPEC-341` Nr. 3. Die Bestätigung einer
  Stellung nennt deren Referenz in `linkRef`; bei einer Relation steht das Tripel aus Art, Quelle und Ziel.
  Gegenproben vertauschen die Referenzformen und übernehmen unzulässige Felder in `MANAGED_WRITE`.
  Das Laufende in Quarantäne trägt `outcome = QUARANTINED` und den neutralen Fehlercode des Laufs nach
  `SPEC-241` Nr. 2 c). `SPEC-239` Nr. 7 b) bindet das getrennte Migrationsende in `REIDENTIFICATION` an `EXECUTED`.

- **Rest aus `slice-238`:** `source.releasedBy` enthält `issuer` und `principalId` des freigebenden Principals
  (`SPEC-366` Nr. 3 a), `SPEC-360` Nr. 7). `SPEC-366` Nr. 3 d) und e) bindet Quell- und Bestandsereignisse
  an Übergang, Bezug und optionale Zahlen. `SOURCE_VALUES_READ` steht ohne `sourceRun`. `SPEC-408` Nr. 9
  unterscheidet den Stand einer Zieländerung, einer Neuableitung und ihres Fehleintrags. Die Gegenproben
  prüfen ein fachfremdes Feld oder einen unzulässigen Übergang je Familie. Die Schreiber und die kanonische
  Kodierung bleiben beim jeweils zuständigen Produktions-Slice.

**Geprüft vor dem Schnitt, nicht doppelt getragen:** `slice-173` (Einstiegs-Ports), `slice-169` (Tresor und
Schlüsselsatz) und `slice-176` (Rückführung und Ablage) tragen keine dieser Lücken; kein Slice in `open/` nennt
`AuditSigningKey` oder `ChainVerification.result` als Gegenstand einer Lücke. G-1 und G-7
trägt `slice-185` bzw. `slice-186`; G-4 und G-5 sind keine Lücke bzw. folgenlos.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Festlegung selbst — sie ist eine Änderung der Spezifikation und gehört dem Architect; dieser Slice ändert keine
  Stelle der Spezifikation und startet erst, wenn sie auf `main` liegt.
- G-10 und die Ausnahme für unbekannte Cursor am Kettenspeicher übernimmt `slice-242`; das ist ein eigenständiger
  Speichervertrag.
- Die Szenarien der fünf Driving Ports — `slice-185`; die Felder von `AuditEvent` — `slice-186`
  und `slice-236` bis `slice-238`.
- Umsetzung in `blf-security` und Prüfoperation — `wave-004-kern`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Die Lücken G-2, G-3, G-6, G-8, G-9, G-11 und G-185-1 stehen in der Spezifikation fest
      (Entscheid des Architect). Die in §1 übernommenen Audit-Fragen zur Installationsabweisung, Organisation,
      zum Laufende in Quarantäne sowie zu Quellen, Bestandsaufnahme und Zieländerung sind entschieden.
      Typen, Doubles und Fälle folgen den Festlegungen; was am Port nicht sichtbar ist, steht als
      Teil-Vermerk.
- [x] Je Festlegung ein Fall mit einer Verletzung, die ihn und nur die Fälle färbt, die dieselbe Zusage prüfen
      (`AKP-CT`, Szenarien von `auditVerification` und die Feldform-Gegenproben).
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
| `blf/ports/blf-api/src/main`, `src/test` | update | KDoc des Schlüsselbestands und der Prüfung, Typ und Prüfungen der Audit-Gruppen |
| `blf/core/blf-security/src/test` | update | fachlich gültige Testdaten für die bestehende Writer-Vorprüfung |
| `blf/testing/blf-testing/src/main`, `src/test` | update | Schlüsselfälle, Restore-Reihenfolge, NOTICE-Orakel, Speicherdoubles und Verletzungskataloge |
| `docs/developer/bauen-und-testen.md`, `harness/README.md` | update | Vertragsabdeckung und Grenzen der Prüfungen |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

**Abgleich mit dem Bestand.** `AuditSigningKey.publicKey` trägt bereits `PublicKey`. Der Schlüsseltest liest
DER-kodierte X.509-SPKI-Schlüssel für beide Verfahren neu ein und verifiziert ECDSA ausschließlich als DER;
Verletzungen liefern sonst gültiges `r‖s`, eine falsche Schlüsselkodierung und eine unterscheidbare Abweisung.
`AKP-CT-04` und `ISO-01` bleiben an die vorhandenen Zustands- und Isolationsproben gebunden.
`FLC-SC-08` vergleicht die Reihenfolge der Restore-Berichte. `AVR-SC-02` beobachtet isoliertes `NOTICE` und
`MANIPULATION`, `AVR-SC-03` beobachtet `NOT_EXECUTED`. Die Schlüssel- und Prüffamilien behalten ihre Port-Typen
und ergänzen Vertragsorakel.
Die fünf Driving-Port-Kennungen stehen in der Spezifikation und werden schon von `slice-185` ausgeführt.

**Audit-Feldgruppen.** Für die Installationsabweisung, Organisation, Pseudonymisierung, Quellen, Bestandsaufnahme
und Zieländerung prüfen Typ und API-Tests die direkt sichtbare Form. Gegenfälle bilden insbesondere eine
falsche Zustandsgruppe, vertauschte Relations- und Stellungsreferenzen, ein unzulässiges Organisationsfeld,
einen fehlenden oder falschen Quarantänecode, unpassende Übergänge und Zähler sowie ein fachfremdes Subjekt ab.
`Actor` bildet `releasedBy` bereits durch `issuer` und `principalId` ab. Ob ein Schreiber Kennungen tatsächlich
verifiziert, eine Aktion korrekt erfasst und die Felder kanonisch ablegt, ist ein Teil-Vermerk beim Schreiber.
Die Auswertung von Gate-Exit `0`/`1`/`2` gehört zur ausführbaren Prüfoperation; die Portfälle prüfen deren Eingabe.

**Bezug und Grenzen.** Die Schlüsselfälle decken die beobachtbare Isolation beider Mandanten und der Installation ab.
Signaturform, Berichtsgrenzen und Umfang der Feldgruppen sind an den öffentlichen Typen beobachtbar.
Produktionsprüfung, Prüfpunkterzeugung und kanonische Kodierung bleiben in den in §1 genannten Produktions-Slices.
Gelesen wurden `SPEC-123`, `SPEC-207`, `SPEC-239`, `SPEC-340`, `SPEC-441`, `SPEC-352`, `SPEC-359`, `SPEC-360`,
`SPEC-364`, `SPEC-365`, `SPEC-428`, `SPEC-481`, `SPEC-482` und `SPEC-483`.

**Korrektur nach Code-Review.** Die neutrale Schlüsselabweisung behält ihr fachliches Orakel. Organisation und
ruhende Stellungen prüfen erlaubte Aktionen, verfügbare Objekthinweise und kanonische Kennungsformen.
Quarantäne-Audits verlangen Laufgruppe und bekannten fachlichen Fehlercode mit dem festgelegten Fallback.
Ein Quellenlauf-Vollbericht verlangt die geschlossene Zählermenge einschließlich Nullwerten. Abgewiesene
Zielübergänge prüfen die Kennungen und die Zustandscodes des jeweils betroffenen Datensatzes.
Der Schreiber ermittelt weiterhin den fachlichen Ursprung von Zustand, Fehler und Kennungen.

**G-8, G-9 und G-11 festgelegt.** `SPEC-458` und `SPEC-304` führen die Schlüsselzustände und den Isolationsfall.
`SPEC-482` Nr. 5 ordnet Restore-Befunde nach der UTF-8-Bytefolge der Mandantenkennungen; die Installation folgt.
`SPEC-458` Nr. 3 und der Fall `AKP-CT-02` verlangen eine identische neutrale Abweisung für fremde und unbekannte
Schlüssel. Der geprüfte Textstand `75b7567c` bestand `make gates` mit 514 Vertragsfällen.
[Spec-Review](../../../reviews/2026-12-07-slice-187-spec-review-routine.md) ·
[Nachreview](../../../reviews/2026-12-07-slice-187-spec-review-routine-r2.md).

**G-185-1 festgelegt.** Die 14 in `slice-185` verifizierten Driving-Fälle stehen in `SPEC-481` Nr. 7,
`SPEC-482` Nr. 9, `SPEC-300` Nr. 2 e) und `SPEC-480` Nr. 6 f). Der geprüfte Textstand `b09b039d`
bestand `make gates` mit 541 Vertragsfällen.
[Spec-Review](../../../reviews/2026-12-07-slice-187-spec-review-g185-1.md) ·
[Nachreview](../../../reviews/2026-12-07-slice-187-spec-review-g185-1-r2.md).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Spezifikation auf `main` schließt die Lücken G-2, G-3, G-6, G-8, G-9, G-11,
G-185-1 und die aus den Audit-Feldgruppen in §1 übernommenen Fragen. `slice-136` liegt in `done/`, und kein
Slice, der dieselben Dateien in `blf-api` oder `blf-testing` ändert, liegt in `in-progress/`. Der Slice geht
`slice-147` voraus, damit der Signaturstand keine ungeklärte Form ablegt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Festlegungen ändern mehr als zwei Familien
  (Schlüsselbestand, Prüfung, Kettenspeicher); der Slice teilt sich dann nach Familie.
- `in-progress` → `open` (blockiert — Carveout?): Der Architect legt eine der Lücken anders fest, als der Plan sie
  führt, und ändert damit eine `SPEC-*` der Ports von `slice-136`.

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

- Der Architect entscheidet eine Lücke anders, als `slice-136` sie gewählt hat; die Fälle und Doubles von `slice-136`
  sind dann nachzuziehen — **Ausgang:** eingetreten und belegt. Schlüssel-Doubles und Prüf-Orakel folgen der
  festgelegten Form.
- Eine Festlegung ist am Port nicht sichtbar (etwa die Prüfform von `ECDSA_P256` in `wave-004-kern`); sie steht als
  Teil-Vermerk statt als Fall — **Ausgang:** weiter offen mit Träger. Die CLI und die fachlichen Schreiber entstehen
  mit den produktiven Umsetzungen.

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

- **Was hat funktioniert:** Die Schlüsselfälle prüfen Ed25519 und ECDSA mit SPKI und das DER-Orakel. Die Initialisierung
  prüft die Restore-Berichtsfolge und den isolierten NOTICE-Befund. Die Audit-Gruppen prüfen die geschlossenen
  Ausprägungen für Mandant, Organisation, Pseudonymisierung, Quellen, Inventar und Zieländerung.
- **Was ging anders als geplant:** Der Schnitt berührte drei Familien. Der unbekannte Cursor ging mit seinem eigenen
  Vertrag an
  `slice-242`. Die Nachschauen sicherten Fehlerverdikt, Objektbezug, UUID-Referenz und die fachlichen Feldformen.
  `AuditOrganisationChange.copy` trägt `linkRef`; der bisherige JVM-Konstruktor ist weiterhin verfügbar.
- **Nachweis:** `make gates` und die drei Durchstich-Targets endeten auf `6bb85616` mit Exit 0.
  [Code-Review](../../../reviews/2026-12-08-slice-187-code-review.md) ·
  [Nachschau](../../../reviews/2026-12-08-slice-187-code-review-r2.md) ·
  [Abschließende Nachschau](../../../reviews/2026-12-08-slice-187-code-review-r3.md) ·
  [Verifikation](../../../reviews/2026-12-08-slice-187-verifikation.md).
- **Steering-Loop-Eintrag:** Eine Prüfung des Audit-Drafts hält Form und zulässige Felder. Wer die Herkunft eines
  Werts oder
  den Fehlercode eines tatsächlich ausgeführten Laufs prüfen will, beobachtet zusätzlich den produktiven Schreiber.
- **Beobachtungs-Register:** `BEO-ALL/pflichtfall-widerspricht-der-zusage` führt den Beleg dieses Slice.
- **Folge-Slices:** `slice-242` belegt den neutralen Kettencursor. Prüfoperation und CLI-Exit bei ausschließlich
  NOTICE sowie fachliche Schreiber und kanonische Kodierung bleiben bei ihren Produktionspfaden in
  `wave-004-kern` und `wave-005-iam`.
- **Risiken aus §6:** Die Ausgänge stehen bei den einzelnen Risiken.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen: `BEO-ALL/spec-luecke-ohne-traeger` (offen):
jede Lücke trägt diesen Slice als Datei; `BEO-ALL/uebergebener-befund-ohne-traeger` (verkörpert): die Lücken von
`slice-136` stehen hier, nicht als „Vorschlag“; `BEO-ALL/pflichtfall-widerspricht-der-zusage` (offen): ein Orakel
bleibt innerhalb der Festlegung.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

Die Formregeln für Audit-Gruppen und die Fixture-Bindung sind am Bestand ablesbar. Die Port-Modelle stehen vor
Abnahme der Signaturbasis. Verwechselbare Mandanten, semantisch ungültige Gruppen und falsch positive Orakel
sind die Evidenzrisiken. Die Fälle ergänzen die API- und Mutations-Sensoren. Produktionszusagen haben ihren Träger
beim jeweiligen Schreiber oder der Prüfoperation.
