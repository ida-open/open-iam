# Slice slice-176: Lücken von Rückführung und Ablage: Architect-Entscheid, danach Fälle

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute);
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung);
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) (Scope);
[ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md),
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-239` · `SPEC-362` · `SPEC-411` · `SPEC-441`

**Verantwortlich:** Codex (Zweig `slice-176`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die zwei Lücken, die `slice-166` benannt statt gebaut hat, stehen in der Spezifikation fest, und
`ReidentificationPort`, `DeletionLogArchive` und `DurableMarkArchive` in `blf-api`, ihre Doubles und ihre Szenarien und
Fälle (`PSEUDO-E2E-006`, `DLA-CT`, `DMA-CT`) folgen ihr, soweit die Festlegung am Port sichtbar ist:

- **G-166-1:** Sortierfolge (Collation) des Textes. `SPEC-411` Nr. 5 ordnet die Ablage nach `(deleted_at, entry_key)`,
  `entry_key` ist die Textform der Kennung (`SPEC-441` Nr. 4 e)); `markId` ist freier Text. Welche Sortierfolge
  gilt, legt keine Stelle fest: Für `entry_key` ordnen gebräuchliche Sortierfolgen wie die Bytefolge, bei `markId` hängt
  allein die Reihenfolge verschiedener `markId` daran (`SPEC-362` Nr. 5 macht die Auswertung davon unabhängig). Frage an
  den Architect: ob der Adapter die Bytefolge festlegt.
- **G-166-2:** Der Zustand `EXPIRED` der Freigabe. `SPEC-239` Nr. 4 nennt ihn als Zustand nach der Abweisung am
  Fristende; am Port ist nicht von einer Ableitung beim Lesen zu trennen, ob er geschrieben wird, und ob eine Abweisung
  mit `ACCESS_DENIED` am Fristende (anderer Principal, vor der Prüfung der Frist) den Übergang auslöst, sagt die Stelle
  nicht. Frage an den Architect: abgeleitet oder geschrieben, und ob ein Übergang eine Wirkung hat (Audit, Persistenz).

**Geprüft vor dem Schnitt, nicht doppelt getragen:** `slice-167` (Fälle zu drei Fehlercodes und zur `commandId`),
`slice-168` (Szenarien mit dem Kern), `slice-169` (Tresor und Schlüsselsatz) und `slice-173` (Einstiegs-Ports) tragen
keine der zwei Lücken; kein Slice in `open/` nennt „Sortierfolge“ oder „Collation“.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Festlegung selbst — sie ist eine Änderung der Spezifikation und gehört dem Architect; dieser Slice ändert keine
  Stelle der Spezifikation und startet erst, wenn sie auf `main` liegt.
- Kennungen, Typen und die Abweisungen, die `slice-166` nach der Festlegung gebaut hat — sie liegen in `done/`.
- Tresor und Schlüsselsatz — `slice-169`; eigene Familie von Ports.
- Ein Fall, den die Festlegung hinter den Port legt (etwa die Sortierfolge einer Datenbank, ob `EXPIRED` geschrieben
  wird): am Port nicht herstellbar. Der Slice nennt ihn dann in §7 mit Träger, statt einen Fall zuzusagen; die Prüfung
  gegen den Adapter gehört `wave-003-persistenz`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] KDoc und Signaturen von `ReidentificationPort`, `DeletionLogArchive` und `DurableMarkArchive` entsprechen der
      Festlegung zu G-166-1 und G-166-2; jede Form, die davon abweicht, ist nachgezogen, jede, die übereinstimmt, ist
      belegt (Kennung der Stelle im Bericht).
- [x] Die Szenarien `PSEUDO-E2E-006` und die Fälle `DLA-CT` und `DMA-CT` führen je Festlegung, die am Port sichtbar ist,
      einen Fall, grün gegen ein vertragskonformes Testdouble und rot gegen eines mit Verletzung (Katalog
      `PseudonymDefect`); `KennungOrderTest` nennt die Grenze der Aussage nach der Festlegung. Eine Festlegung, die der
      Architect hinter den Port legt, steht mit dieser Angabe in §7.
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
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
| `blf/ports/blf-api/src/main` (`Reidentification.kt`, `Archives.kt`) | update | KDoc und, soweit die Festlegung es verlangt, Form von `execute` und `list` nach G-166-1 und G-166-2 |
| `blf/testing/blf-testing/src/main` (`ReidentificationScenarios.kt`, `ArchiveContracts.kt`) | update | Fälle zur Sortierfolge und zum Übergang nach `EXPIRED`, soweit am Port sichtbar |
| `blf/testing/blf-testing/src/test` (`MemoryReidentification.kt`, `MemoryArchives.kt`, `PseudonymDefect.kt`, `PseudonymViolationTest.kt`, `KennungOrderTest.kt`) | update | Doubles folgen der Festlegung; Katalog `PseudonymDefect`: je Festlegung ein Einbau |
| `docs/developer/bauen-und-testen.md`, `harness/README.md` | update | Umfang der öffentlichen Vertragsfälle im Sensor |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

| Fall | Beobachtung und Gegenprobe |
|---|---|
| `DLA-CT-01` | `entry_key` leer und UUID-Text am Seitenübergang bei gleichem Zeitpunkt. Vorzeichenbehaftete UUID-Ordnung und geänderte Ordnung nach dem ersten Cursor färben den Fall rot. |
| `DMA-CT-01` | Zwei `markId` mit unterschiedlicher UTF-8- und UTF-16-Ordnung, zwei kanonisch äquivalente Schreibungen, `CLEAR` vor `SET` und SHA-256-Digest zweier Nutzlasten über Seitengrenzen. Falsche Vergleichsregeln färben den Fall rot. |
| `PSEUDO-E2E-006.23` | Abgewiesene Lese-, Entscheidungs- und Ausführungsversuche am Fristende materialisieren den Ablauf nicht. Zurückgestellte Uhr und erlaubtes Lesen beobachten den unveränderten Datensatz. |
| `PSEUDO-E2E-006.24` | Berechtigtes Lesen, Entscheiden und Ausführen stellen je an einer eigenen Freigabe auf der Grenze `EXPIRED` fest. Nach Zurückstellen der Uhr bleibt der Endzustand sichtbar. Ein nur berechneter Ablauf je Eingang färbt den Fall rot. |

Die drei Portsignaturen bleiben gleich. KDoc nennt Autorisierung, endgültigen Ablauf, Sortierschlüssel und
Cursor-Ordnung. Das konkrete Speichermodell des Ablaufs und die Collation des PostgreSQL-Adapters sind
keine Port-Orakel. Die Datenbank-Prüfung trägt `wave-003-persistenz`.

**G-166-1 und G-166-2 festgelegt.** Die Byteordnung mit derselben Ordnung am Seitenübergang steht in
`SPEC-411` Nr. 5. `SPEC-239` Nr. 3 g) und Nr. 4 regeln die Autorisierung vor der Fristprüfung, den
endgültigen Status `EXPIRED` und die bestehenden Auditphasen. `make gates` endete auf dem geprüften
Textstand `d4df5e9a` mit Exit 0.
[Spec-Review](../../../reviews/2026-12-07-slice-176-spec-review.md) ·
[Nachreview](../../../reviews/2026-12-07-slice-176-spec-review-r2.md).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Spezifikation auf `main` schließt die Lücken G-166-1 und G-166-2 (Architect
hat sie festgelegt oder als am Port nicht beobachtbar erklärt), `slice-166` liegt in `done/`, und
kein Slice, der dieselbe Datei in `blf-api` ändert, liegt in `in-progress/`. Der Slice geht `slice-147` voraus: der
Signaturstand legt keine Form ab, die die Spezifikation noch nicht trägt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Festlegungen für Rückführung und Ablage wachsen
  auseinander; sie teilen sich dann in zwei Slices nach Port.
- `in-progress` → `open` (blockiert — Carveout?): Die Festlegung der Spezifikation wird vor dem Start wieder geändert
  oder ist nicht eindeutig.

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

- Die Festlegung ändert die Signatur einer Operation, nachdem `slice-147` den Signaturstand abgelegt hat —
  **Ausgang:** entfallen.
- Eine Sicherung hält im Code ohne Fall, der unter ihrem Bruch rot wird (`BEO-ALL/tragende-stelle-ohne-fall`) —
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

- **Was hat funktioniert:** Die Port-Signaturen bleiben unverändert. Archivfälle prüfen Byteordnung, Normalisierung,
  Operation und Digest über die Seitengrenze. Fälle der Rückführung beobachten den endgültigen Status nach einer
  Uhrkorrektur und den ausbleibenden Übergang, wenn der Aufruf bereits an der Berechtigung scheitert.
- **Was ging anders als geplant:** Der erste integrierte Lauf fand zwei zusätzliche rote Fälle bei der vorhandenen
  Mutation der Identitätsbindung. Der Katalog führt beide Fälle mit ihrer tatsächlich beobachteten Abhängigkeit.
- **Belege:** Auf `a5c21e61` endete `make gates` mit Exit 0 und 516 bestandenen Vertragsfällen. Die beobachteten
  Prüfbelege stehen in `cbf4640e`. `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg`
  endeten auf `019514b6` mit Exit 0.
  [Unabhängige Verifikation](../../../reviews/2026-12-07-slice-176-verifikation.md).
- **Steering-Loop-Eintrag:** Ein Archivfall prüft den zweiten Seitenaufruf mit genau dessen Cursor. Für einen
  endgültigen Ablauf beobachtet ein berechtigter Aufruf die Grenze, bevor der Fall die Uhr zurücksetzt. Der
  Folgezustand bleibt dadurch von einer erst im Leseaufruf berechneten Antwort unterscheidbar.
- **Beobachtungs-Register:** Kein zusätzlicher Eintrag. Der Testkatalog führt die Gegenproben und die betroffenen
  Fälle. Die bestehenden Regeln zu tragenden Stellen und Randwerten sind in §8 verankert.
- **Folge-Slices:** `slice-147` übernimmt die unveränderten Signaturen. `wave-003-persistenz` trägt die Sortierung
  des PostgreSQL-Archivs und den Nachweis der physischen Speicherung des Ablaufs. Auslöser ist der Bau des
  jeweiligen Adapters. [Roadmap](../in-progress/roadmap.md#nächste-wellen)
- **Risiken aus §6:** Die Signaturen bleiben gleich und `slice-147` ist offen. Die drei Portverträge sind mit
  Positiv- und Gegenproben belegt.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen: `BEO-ALL/dod-sagt-ungebautes-zu` (verkörpert):
die DoD sagt nur zu, was die Festlegung trägt und am Port sichtbar ist; `BEO-ALL/tragende-stelle-ohne-fall`
(verkörpert): je Festlegung ein Fall mit Einbau im Katalog; `BEO-ALL/randwert-ohne-fall` (verkörpert): ein Rand
der Ordnung bekommt einen Fall, sobald er festgelegt ist.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
