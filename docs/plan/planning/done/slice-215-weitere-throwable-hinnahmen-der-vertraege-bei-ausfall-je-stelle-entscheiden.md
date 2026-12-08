# Slice slice-215: Weitere `Throwable`-Hinnahmen der Verträge bei Ausfall: je Stelle entscheiden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität);
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md).

**Berührte Spec-Stellen:** `SPEC-382` Nr. 1 b) · `SPEC-087` · `SPEC-500` (`LKP-CT`, `DLA-CT`, `DMA-CT`, `SPV-CT`)

**Verantwortlich:** Codex (Zweig `slice-215`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Fallläufe melden `ERROR`, wenn einer der in `SPEC-087` benannten Ausfallaufrufe einen Laufzeitfehler
(`java.lang.Error`) wirft. Die Festlegung zu G-163-2 steht in
[`slice-193`](../in-progress/slice-193-luecken-der-policy-ports-architect-entscheid-danach-faelle.md).
[`slice-192`](../done/slice-192-srp-ct-03-und-ckp-ct-03-fassen-allein-exception.md) setzt mit
`attemptWithException` das Muster für `SRP-CT-03` und `CKP-CT-03`. Die folgenden Ausfallaufrufe sind betroffen:

- `expectFailure` in `ContractExpect.kt`: `LKP-CT-03` (`LookupKeyContract`), `DLA-CT-02` und `DMA-CT-03`
  (`ArchiveContracts`), die Schlüssel von Audit und Pseudonymisierung;
- `SecretProviderContract.refuses` (`SPV-CT-03`);
- `ProcessExecutionContract.refuses`.

**Herkunft:** `slice-192`, Review F-3 und Verifikation V-4; die Architect-Vorgabe zu `slice-192` (siehe dort §3).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Entscheidung zur Lesart selbst — sie gehört dem Architect (`slice-193` G-163-2) und ist Start-Bedingung, nicht
  Gegenstand.
- `SRP-CT-03`, `CKP-CT-03` — `slice-192`; `ISO-01` `current(WITHOUT_KEYS)` — `slice-193`.
- Ein neuer Fall oder eine neue Verletzung über die Einengung der Hinnahme hinaus — der Slice ändert die Hinnahme, nicht
  die Menge der Fälle.
- `runCatching`-Stellen außerhalb eines Ausfall-Falls (etwa Prüfung eines `ScopeViolation`) — sie nehmen keinen Ausfall
  hin; findet der Lauf weitere Stellen mit Ausfall, nennt er sie in §7 als Folge-Slice.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Je Stelle aus §1 steht das Verdikt eines `Error` des Aufrufs nach der Entscheidung des Architect fest (bestanden,
      `ERROR` oder `FAIL`, begründet je Stelle) und der Vertrag folgt ihm; ein Double mit `Error` bei Ausfall färbt den
      Fall nach dem Verdikt, ein Double mit `Exception` bleibt grün (je ein Eintrag im Katalog der Verletzungen des
      jeweiligen Vertrags).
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
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/testing/blf-testing/src/main`, `ContractCases.kt` und `ContractExpect.kt` | update | vorhandene Ausfallhülle, erwartete Ausnahme und vertrauliche Diagnose |
| `LookupKeyContract.kt`, `ArchiveContracts.kt`, `AuditKeyContract.kt`, `PseudonymKeyContract.kt`, `SecretProviderContract.kt`, `ProcessExecutionContract.kt` | update | Tabellenaufrufe der sieben Ausfallfälle |
| `blf/testing/blf-testing/src/test`, vorhandene Doubles und Verletzungskataloge | update | gezielte Gegenproben mit exaktem Verdikt je Aufruf |
| `harness/README.md`, `docs/developer/bauen-und-testen.md` | update | Ausfallverdikt und unveränderter Fixture-Katalog |
| `stempel/` | update | schreibt allein der Lauf der betroffenen Einheit |

**Lieferpunkte**

1. Die sieben Fälle nutzen für die ausgewiesenen Adapteraufrufe `attemptWithException` nach `SPEC-087`.
   Eine `Exception` bleibt Gegenstand des bisherigen Orakels, ein `Error` meldet `ERROR`, Erfolg trotz
   Ausfall meldet `FAIL`. Die Hülle umfasst den Adapteraufruf. Aufbau, Überprüfungen und fachliche
   Abweisungen bleiben eigenständig.
2. Bestehende Doubles injizieren `Error` einzeln an jeder Stelle der Tabelle. Jeder Lauf erhält
   die bisherige Menge der Fixture-Kennungen. Die Gegenproben verlangen den exakten `ERROR`-Fall und
   ausschließlich `PASS` in den übrigen Fällen des Ports. Vorhandene Fehler- und Erfolgsproben bleiben aktiv.
3. Sensor und Entwickleranleitung führen die gezielte Ausfall-Einstufung. Der Bericht des Secret-Falls
   enthält bei `Error` keine Adaptermeldung mit möglichen Geheimnissen. Die Meldungen erwarteter
   Ausnahmen und ihrer Ursachen bleiben Gegenstand des bisherigen Geheimnis-Orakels.

| Vertragsfall | Getrennt eingespielte Ausfallaufrufe | Abgrenzung |
|---|---|---|
| `LKP-CT-03` | `readableKeyIds`, `mac` | Der fremde Schlüssel vor dem Ausfall behält sein fachliches Orakel. |
| `DLA-CT-02` | `append` mit Schreibfehler, `list` ohne Lesezugriff | Einträge nach misslungenem Schreiben weiterhin lesen. |
| `DMA-CT-03` | `append` mit Schreibfehler, `list` ohne Lesezugriff | Vermerke nach misslungenem Schreiben weiterhin lesen. |
| `AKP-CT-03` | `keys` und `sign` je für Mandant und Installation | Vorzustand und Signatur nach Wiedererreichbarkeit bleiben im Fall. |
| `PKP-CT-03` | `keys` bei ausgefallener Verwahrung | Schlüsselstatus und andere Schlüsseloperationen bleiben beim bestehenden Orakel. |
| `SPV-CT-03` | `resolve` bei ausgefallener Verwahrung | Die unbekannte Referenz behält ihr fachliches Orakel. |
| `PRC-CT-06` | `wake`, `cancel` bei ausgefallener Engine | Beide Aufrufe separat erreichen. |

**Benannt statt gebaut:** Laufzeitfehler außerhalb der Ausfalltabelle, `PolicyPort`, `SRP-CT-03`,
`CKP-CT-03` und rein fachliche Abweisungen folgen ihren vorhandenen Orakeln. Produktionsports
und globale Berichts-Einstufung bleiben außerhalb des Slice.

**Gelesen wurden:** `SPEC-087`, `SPEC-382` Nr. 1 b), `SPEC-411`, `SPEC-454`, `SPEC-458`,
`SPEC-500` sowie der Abschluss von `slice-192`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Festlegung zu G-163-2 aus `slice-193` liegt in der Spezifikation auf `main`.
`SPEC-087` bestimmt das Verdikt für jeden in §1 betroffenen Ausfallaufruf. `slice-192` liegt in `done/`. Kein Slice in
`in-progress/` ändert dieselben Dateien in `blf-testing`. Der Slice geht `slice-147` (Signaturstand) voraus.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Entscheidung fällt je Port verschieden; der Slice teilt
  sich dann nach Port.
- `in-progress` → `open` (blockiert — Carveout?): Die Entscheidung des Architect ist vor dem Start nicht eindeutig oder
  wird geändert.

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

- `expectFailure` trägt auch Fälle ohne Ausfall; eine Einengung dort färbt Fälle, die keinen Ausfall prüfen —
  **Ausgang:** entfallen.
- Der Architect entscheidet je Port verschieden (V-3 aus `slice-192`); die Stellen folgen dann verschiedenen Verdikten —
  **Ausgang:** entfallen.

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

- **Was hat funktioniert:** Sieben bestehende Vertragsfälle erfassen die 14 bezeichneten Ausfallaufrufe. Die
  Gegenproben vergleichen Fallkennung und `ERROR`. Erwartete Ausnahmen und fachliche Abweisungen sind durch die
  vorhandenen Orakel belegt. Die Diagnose eines Laufzeitfehlers beim Secret-Adapter enthält keinen Rohtext.
- **Was ging anders als geplant:** Der gemeinsame Compilerlauf fand eine weitere Konstruktorstelle im
  Mutationskatalog. Ihre bisherige Festlegung auf `FAIL` steht jetzt ausdrücklich dort.
- **Belege:** Auf `6a1596cb` endete `make gates` mit Exit 0 und 541 bestandenen Vertragsfällen.
  Die beobachteten Prüfbelege stehen in `69cedfe9`. `make durchstich`, `make durchstich-keycloak` und
  `make durchstich-ganzer-weg` endeten auf `6a1596cb` mit Exit 0.
  [Unabhängige Verifikation](../../../reviews/2026-12-07-slice-215-verifikation.md).
- **Steering-Loop-Eintrag:** Wenn ein Fall mehrere Ausfallaufrufe führt, erreicht jede Gegenprobe ihre ausgewählte
  Stelle mit regulären Antworten oder erwarteten Ausnahmen an den früheren Stellen. Das Verdikt gehört zur
  Fallkennung und prüft das beobachtete Ergebnis mit.
- **Beobachtungs-Register:** Kein zusätzlicher Eintrag. Gezielte Gegenproben und die unveränderten fachlichen
  Orakel sind im Katalog belegt.
- **Folge-Slices:** `slice-147` integriert den unveränderten Bestand öffentlicher Portsignaturen von `slice-215`.
- **Risiken aus §6:** Die vorhandenen Abweisungen behalten ihre Orakel. `SPEC-087` bindet alle bezeichneten
  Ausfallaufrufe an `ERROR` für einen Laufzeitfehler.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/dod-sagt-ungebautes-zu` (verkörpert): jede DoD-Zeile gegen die
Liste „Ausdrücklich NICHT“ lesen; `BEO-ALL/tragende-stelle-ohne-fall` (verkörpert): zu jeder Sicherung ein Fall, der
unter ihrem Bruch rot wird. Die Ausfallgegenproben verlangen `ERROR` statt nur einen roten Fall.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
