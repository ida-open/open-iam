# Slice slice-172: `InitializationParticipant`: Typ und Fälle nach der Festlegung durch den Architect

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
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework);
[ADR-0007](../../adr/0007-deploymentunabhaengiges-framework.md),
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-428` · `SPEC-033` · `SPEC-279`

**Verantwortlich:** Codex (Zweig `slice-172`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `InitializationParticipant` steht in `blf-api` als Typ mit den Operationen, die `SPEC-428` Nr. 1
festlegt, und die Szenarien von `FrameworkLifecycle` (`FLC-SC-nn`, `slice-140`) prüfen die Teilnahme an der
Initialisierung gegen ein Testdouble. Module und Adapter, die an der Initialisierung teilnehmen, deklarieren sich über
ihn; für den OIDC-Adapter gehören `issuerKeyPolicies()` und `issuerKeyPoliciesRecorded()` dazu.

**Festlegung auf `main`:** `SPEC-428` Nr. 1 ordnet die Operationen von `InitializationParticipant` den
vorhandenen Phasen zu. Die Schnittstelle verwendet die bereits in `SPEC-480` Nr. 6 a) definierte
`IssuerKeyPolicy`. `cc5eb99a` ist der geprüfte Textstand. `make gates` endete auf diesem Commit mit Exit 0.
[Spec-Review](../../../reviews/2026-12-07-slice-172-spec-review.md) ·
[Nachreview](../../../reviews/2026-12-07-slice-172-spec-review-r2.md).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Festlegung selbst — sie ist eine Änderung von `SPEC-428` Nr. 1 und gehört dem Architect; dieser Slice ändert
  keine Stelle der Spezifikation und startet erst, wenn sie auf `main` liegt.
- Umsetzung der Teilnahme in `blf-engine`, `blf-security` und den IAM-Modulen — `wave-004-kern` bzw. `wave-005-iam`.
- Der OIDC-Adapter, der `issuerKeyPolicies()` bereitstellt — `wave-006-adapter`.
- Die übrigen Lücken von `FrameworkLifecycle` (Elementtypen, Codes, Art der Ausnahme) — `slice-173`.
  Der Teilnehmerfall zur Ausstellerprüfung verwendet allein `OIDC_CONFIGURATION_INVALID`, das SPEC-480 Nr. 1 b)
  und SPEC-120 bereits festlegen.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] `InitializationParticipant` ist in `blf-api` mit den Operationen und Typen der Festlegung deklariert; jede
      Stelle, die ihn nach der Festlegung nennt (Bericht und Verbraucher von `InitializationReport`), ist nachgezogen,
      `make durchstich` grün.
- [x] Die Szenarien der Teilnahme (je Aufgabe nach `SPEC-428` Nr. 1 ein Szenario, soweit sie am Port sichtbar ist)
      laufen im Gerüst von `slice-134` grün gegen ein vertragskonformes Testdouble und rot gegen eines mit
      Verletzung; eine Aufgabe, die die Festlegung hinter den Port legt, steht mit dieser Angabe in §7.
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
| `blf/ports/blf-api` · `Lifecycle.kt` | update | Kompositionsvertrag mit Standardverhalten und `IssuerKeyPolicy` nach SPEC-428 Nr. 1 und SPEC-480 Nr. 6 a) |
| `blf/ports/blf-api` · `Errors.kt` | additiv | `OIDC_CONFIGURATION_INVALID` für den typisierten Teilnehmerfall nach SPEC-480 Nr. 1 b) und SPEC-120 |
| `blf/testing/blf-testing` · `LifecycleScenarios` und Teilnehmer-Fixture | additiv | Historischer Basiseinstieg und erweiterter öffentlicher Einstieg für die definierte Teilnahme unter derselben Port-Kennung |
| `blf/testing/blf-testing` · `MemoryLifecycle`, Einstieg und Verletzungskatalog | update | Beobachtbare Anschlüsse des Doubles, vorhandene Gate-Registrierung und erwartete rote Fallmengen |
| `harness/README.md`, `docs/developer/bauen-und-testen.md` | update | Sensorbindung, Zusammensetzung und Aufruf des erweiterten Testkit-Einstiegs |
| `stempel/` | update | Schreibt allein der Lauf (AGENTS.md §3.8) |

| Prüfung am Driving Port | Orakel und Gegenprobe |
|---|---|
| Bindung und Konfiguration | Keine Aufrufe bei der Komposition. Bindungsreihenfolge und Portprüfung vor Zugriffen. Fehlender Pflichtvertrag endet mit `InitializationFailed.port` und `CREATED`. |
| Bestand, Restore und Einstellungen | Verbindungen vor Bestandsprüfung, Audit-Restore vor Teilnehmer-Restore, Einstellungen danach. Erneuter Aufruf nach Fehler bleibt möglich. In `READY` wiederholt dieselbe Anfrage keine Teilnahme. |
| Ablage | Teilnehmer je Mandant nach dem Löschprotokoll, auch ohne Restore. Abschaltung überspringt den Schritt. Fehler stoppt den Ablauf vor Prüfung der Audit-Ketten und Freigabe. |
| Aussteller | Der Versuch liest und prüft die Angaben einmal je Teilnehmer vor Typen und Verbindungen. Erfassung, Audit-Beleg und Bericht tragen denselben Wert. Die lokale Quittierung folgt erst auf erfolgreiche Erfassung und `READY`. |
| Start, Stopp und Aufnahme | Arbeitsaufnahme setzt wirksame Freigabe und `READY` voraus. Ein Haltepunkt vor ausstehendem Startsignal prüft die Sperre während des Abschaltens. Bereits aufgenommene Arbeit bleibt in der Zählung. |
| Standardverhalten | Ein neutraler Teilnehmer liefert leere Angaben und seine übrigen Methoden kehren wirkungslos zurück. |

Der vollständige Gate-Einstieg verwendet die erweiterte Teilnehmer-Fixture. Die bisherigen Szenarien bleiben über
ihren bestehenden Einstieg aufrufbar. Die Fixture beobachtet Teilnehmeraufrufe und Anschlüsse des Lebenszyklus.
Die dauerhaften Restore-Schritte je Geltungsraum, die Verarbeitung archivierter Vermerke und die Tokenannahme
tragen ihre jeweiligen Produktionsmodule.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der Architect hat `SPEC-428` Nr. 1 geändert, sodass Operationen, Parameter und
Rückgaben von `InitializationParticipant` (einschließlich `issuerKeyPolicies()` und `issuerKeyPoliciesRecorded()`)
auf `main` stehen, `slice-140` liegt in `done/`, und kein Slice, der dieselbe Datei in `blf-api` ändert, liegt in
`in-progress/`. Der Slice geht `slice-147` voraus: Der Signaturstand legt keine Form ab, die die Spezifikation noch
nicht trägt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Festlegung führt mehr als einen Typ ein, und die
  Szenarien trennen sich von der Deklaration.
- `in-progress` → `open` (blockiert — Carveout?): Die Festlegung von `SPEC-428` Nr. 1 wird vor dem Start wieder
  geändert oder ist nicht eindeutig.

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

- Die Festlegung ändert die Signatur von `InitializationReport`, nachdem `slice-147` den Signaturstand abgelegt hat —
  **Ausgang:** entfallen.
- Eine Aufgabe des Teilnehmers ist am Port nicht beobachtbar; ein Fall wäre nicht herstellbar — **Ausgang:** entfallen.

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

- **Was hat funktioniert:** Zehn SPI-Methoden und die `IssuerKeyPolicy` stehen im API-Modul. Die Fälle
  `FLC-SC-13` bis `FLC-SC-23` prüfen Teilnehmer über `FrameworkLifecycle`. Der Fall der Ausstellerdaten liest
  die festgeschriebenen Audit-Ereignisse über die getrennten Ketten ohne gemeinsame Ordnungsannahme.
- **Was ging anders als geplant:** Die erste Matrix entdeckte zusätzliche Effekte bestehender Mutationen. Das
  Nachreview verlangte unabhängig beobachtbare Anschlusswirkungen, einen Gegenfall zum verspäteten Start und die
  Prüfung der Schlüsselrichtlinie vor Typ- und Verbindungszugriff. Die Korrekturen sind im Testkit belegt.
- **Belege:** Auf `6a1596cb` endete `make gates` mit Exit 0 und 541 bestandenen Vertragsfällen.
  Die beobachteten Prüfbelege stehen in `69cedfe9`. `make durchstich`, `make durchstich-keycloak` und
  `make durchstich-ganzer-weg` endeten auf `6a1596cb` mit Exit 0.
  [Unabhängige Verifikation](../../../reviews/2026-12-07-slice-172-verifikation.md).
- **Steering-Loop-Eintrag:** Der Nachweis eines Lifecycle-Schritts liest die Wirkung an dem beteiligten Anschluss.
  Ein beobachteter Rückruf zeigt den Ablauf. Erst separat gelesene Daten zeigen, ob die Wirkung bestehen blieb.
- **Beobachtungs-Register:** Kein zusätzlicher Eintrag. Der Lauf deckt vorhandene Vorgaben zu unabhängiger
  Beobachtung und Gegenproben ab.
- **Folge-Slices:** `slice-173` führt die übrigen Initialisierungsfehler und `slice-147` den Signaturstand.
  Die produktiven Teilnehmer und Worker folgen in `wave-004-kern`, `wave-005-iam` und `wave-006-adapter`.
  [Roadmap](../in-progress/roadmap.md#nächste-wellen)
- **Risiken aus §6:** `InitializationReport` hat die bisherige Signatur. Die Teilnehmerwirkungen sind im Testkit
  an den beobachtbaren Anschlüssen und den festgeschriebenen Zuständen belegt.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen: `BEO-ALL/dod-sagt-ungebautes-zu`
(verkörpert): die DoD sagt nur zu, was die Festlegung trägt und am Port sichtbar ist;
`BEO-ALL/tragende-stelle-ohne-fall` (verkörpert): je Festlegung ein Fall mit Einbau im Katalog.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.


| Kriterium | Begründung |
|---|---|
| Konventionen-Dichte | Die Spezifikation bindet Signaturen, Phasen und Fehler. Die Testkit-Konventionen binden Szenarien, Aufbau und Ergebnisbericht. |
| Phase-Reife | Phase 4 für den Lieferzuschnitt mit verbindlicher Spezifikation, vorhandenem Slice und angebundenem Contract-Gate. |
| Evidenz- und Diskrepanz-Risiko | Testdouble und Szenarien müssen die Abschaltgrenze und die Quittierung getrennt beobachten. Die Gegenproben halten die in den offenen Beobachtungen benannte Fallbindung. |
| Reconciliation-Aufwand | Der Vertragsstand führt in GF. Der Signaturabgleich folgt mit slice-147, die Produktionseinbindung mit den in §1 genannten Wellen. |
