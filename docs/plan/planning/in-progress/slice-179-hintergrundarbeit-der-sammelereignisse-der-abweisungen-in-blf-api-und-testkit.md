# Slice slice-179: Hintergrundarbeit `ISSUER_REJECTION_SUMMARY` in `blf-api` und im Testkit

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
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung);
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit);
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität).

**Berührte Spec-Stellen:** `SPEC-486` · `SPEC-352` (Nr. 7 g)) · `SPEC-532` (Signaturstand, soweit er liegt)

**Verantwortlich:** Codex

**Autor:** Claude Code (Architect, Träger aus dem Review von `slice-175`). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `BackgroundWork` in `blf-api` führt `ISSUER_REJECTION_SUMMARY` nach `SPEC-486` (Geltungsraum `INSTALLATION`,
Gruppengröße nach Nr. 1), und das Testkit von `blf-testing` prüft die Arbeit wie die übrigen: Die Spezifikation
(`slice-175`) führt sie, der Code der Ports nicht.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Umsetzung der Arbeit in `blf-security` (Zählerdatensatz mit Schemaressource, Sammelereignis, Feld
  `rejectionSummary` und Aktion im Audit-Ereignis, Metrik, die zwei Konfigurationswerte) — `wave-004-kern`; sie
  braucht `blf-security`, das dieser Slice nicht anfasst.
- Das Zählen in der Mandantenverwaltung und der Aufruf von `IssuerRejectionPort` — `wave-005-iam` bzw. der
  OIDC-Adapter (`wave-006-adapter`); dort liegen die Umsetzungen.
- Die Fälle `SEC-112` bis `SEC-114` und `E2E-056` — sie laufen gegen die Umsetzung, nicht gegen die Ports; die
  Zeilen von `wave-004-kern` und `wave-005-iam` nennen sie als „liest vor dem Bauen“.
- Der Signaturstand der Ports selbst — `slice-147` legt ihn ab; liegt er beim Start dieses Slice noch nicht, trägt
  `slice-147` die Art mit.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `BackgroundWork.ISSUER_REJECTION_SUMMARY` steht in `Work.kt` von `blf-api`; der Signaturstand führt sie, soweit
      er liegt (`SPEC-532`).
- [ ] Das Testkit führt die Arbeit: `BackgroundWorkScenarios` prüft ohne Fälliges `processed` 0, die Gruppe mit Rest
      (`more`), `INSTALLATION` als einzigen Geltungsraum und `SCHEMA_VALIDATION_FAILED` für `TENANT` und
      `ALL_TENANTS`; `MemoryBackgroundWork` setzt sie um, und das Szenario wird unter eingespielter Verletzung rot.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Work.kt` | update | `BackgroundWork` führt die Art (`SPEC-486`) |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/BackgroundWorkScenarios.kt` | update | `INSTALLATION` gilt für zwei Arten, nicht allein für `AUDIT_CHECKPOINT`; Gruppe mit Rest je Art |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/memory/MemoryBackgroundWork.kt` | update | Double setzt die Art um, Katalog der Verletzungen |
| Signaturstand der Ports (`SPEC-532`) | update, soweit er liegt | trägt die Art mit |

`ISSUER_REJECTION_SUMMARY` folgt im Enum auf `PSEUDONYMIZATION_RUN`. Der Signaturstand liegt noch nicht vor.
Die Test-Fixture stellt fällige Zählerzeilen im Bestand der Installation bereit und beobachtet bearbeitete
Zeilen dort getrennt von den Mandanten. Der Zusatz ist nur bei Umsetzungen nötig, die die Arbeit führen.
Die Gruppe richtet sich nach dem konfigurierten `EVENT_CAUSES_CLEANUP_BATCH_SIZE` (SPEC-420), im Double
mit kleinem gültigem Wert. Zählererfassung, Fenstergrenzen, fachlicher Audit-Inhalt und Metrik bleiben
den Fällen der Umsetzung zugeordnet.

| Fall | Ergänztes Orakel | Eingespielte Verletzung |
|---|---|---|
| `BGW-SC-01` | `INSTALLATION` meldet ohne fällige Zählerzeile und ohne vorbereiteten Mandanten `WorkResult(0, false)` | Nichtleeres Ergebnis ohne Fälliges oder Bedingung eines Mandanten |
| `BGW-SC-02` | Ohne vorbereitete Mandanten hat genau eine Gruppe keinen Rest; bei einer Zeile mehr werden erst eine volle Gruppe und danach genau die übrige Zeile bearbeitet | Zu große Gruppe, verlorene Restanzeige, gezählte Zeilen ohne Bearbeitung oder Bedingung eines Mandanten |
| `BGW-SC-05` | `TENANT` und `ALL_TENANTS` weisen die installationsweite Arbeit ab und lassen ihre fällige Zeile unangetastet; fremde Umsetzungen weisen sie bei `INSTALLATION` ab | Unzulässiger Scope oder Änderung trotz Abweisung |

`BackgroundWorkOwnershipTest` führt die Sicherheitsumsetzung einschließlich der neuen Arbeit eigenständig aus.
Die Adapter-Dokumentation und die Sensorbeschreibung nennen die Installations-Fixture und ihre Bindung.


## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-175` liegt in `done/` (die Spezifikation führt die Art), und kein Slice, der
`Work.kt` oder `BackgroundWorkScenarios.kt` ändert, liegt in `in-progress/`. Der Slice geht `slice-147` voraus.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Das Testkit braucht für die Gruppe mit Rest einen Aufbau,
  der über das Double hinausgeht.
- `in-progress` → `open` (blockiert — Carveout?): `SPEC-486` ändert Name, Geltungsraum oder Gruppe der Art.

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

- Das Szenario „fremder Geltungsraum“ nimmt allein `AUDIT_CHECKPOINT` aus; es muss die zweite Art mitführen, sonst
  bliebe es grün gegen ein Double, das `INSTALLATION` für die neue Art abweist — **Ausgang:** bei Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen:
`BEO-ALL/benannt-statt-gebaut-ohne-traeger` — dieser Slice ist der Träger, den `slice-175` §3 als Vorschlag nannte;
`BEO-ALL/abschliessende-liste-unvollstaendig` — die Menge von `BackgroundWork` ist die geschlossene Liste aus
`SPEC-486`; `BEO-ALL/tragende-stelle-ohne-fall` — die Gruppe mit Rest hat einen Fall mit Einbau im Katalog. Zähler
bleiben, der Slice setzt keinen.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
