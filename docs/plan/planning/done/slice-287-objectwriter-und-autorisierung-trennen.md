# Slice slice-287: ObjectWriter und Autorisierung trennen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-382` · `SPEC-386` · `SPEC-388` · `SPEC-440` · `SPEC-441` · `SPEC-442` · `SPEC-443`.

**Verantwortlich:** Codex (Zweig `slice-287`).

**Autor:** Codex (Planner). **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die bereits produktiven Objektoperationen `create` und `update` nutzen den internen `ObjectWriter`
für ihre Änderungen. Der aufrufende Anwendungsfall führt die Transaktion, stellt die Fragen an
`AuthorizationStep` und hält die Behandlung verwalteter Typen, Replay und Audit zusammen.

**Ausdrücklich NICHT in diesem Slice**

- `delete`, direkte und eingebettete Relationsänderungen und Objekt- und Relationslisten liefert
  [slice-181](../done/slice-181-objectcomponent-delete-list-und-relationen-umsetzen-szenarien-ocp-und-oqp.md).
  Die Schreibfälle ergänzen dort die passenden Wirkungen im Writer. Die Leseoperationen benötigen ihn nicht.
- Die Umsetzung von Prozessbefehlen und die Nutzung des Writers aus IAM-Modulen folgen in deren Anwendungsfällen.
  Der Writer trägt den internen Vertrag, den sie verwenden. Die Auslieferung der Policy trägt
  [slice-073](../open/slice-073-ausgelieferte-policy-statt-fester-zuteilung.md).
- Vorrang beim Neuberechnen und Änderung der Ausgabe von `writeBack` gehören zur Neuberechnung. Ihr bereits
  produktiver Abschluss samt Lease-Fencing bleibt beim bestehenden Aufrufer.
- Schreibt eine Änderung einen Eingang des aktiven Modells, bleibt die bestehende Abweisung `POLICY_UNAVAILABLE`
  vor der ersten Mutation wirksam. Die produktive Sperrwahl und Guards trägt
  [slice-291](../in-progress/slice-291-rechtewirksame-objektmutation-und-sperrwahl-anbinden.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] `blf-api` führt den internen Vertrag `ObjectWriter` mit `prepare`, `open`, `apply`, transaktionsgebundenem
      `WriteHandle` und dem Ergebnis mit Audit-Entwürfen und `subjects`. `blf-engine` bindet ihn an `create` und
      `update`. Der produktive Pfad verwendet `SHARED` und weist modellrelevante Vorschauänderungen ab.
      Der Writer führt keine Policy-Frage aus und besitzt keinen Audit-Append oder Commit. Die Operationen,
      die Slice 181 erst liefert, erhalten keinen produktiven Einstieg aus diesem Slice.
- [x] Der Aufrufer verwendet den bestehenden `AuthorizationStep`, hält den Rechtezähler und die weitere
      Sperrreihenfolge nach SPEC-440 Nr. 5. Er prüft verwaltete Typen, wiederholt nur nach einem Konflikt und hält
      Objekt, Outbox, Mitschreibende, Ledger und Audit zusammen. Das Erfolgsaudit steht zuletzt. Ein abgelehnter
      oder erneut zugestellter Aufruf wahrt die Abweisungs- und Replay-Regeln.
- [x] Fälle am gebundenen `ObjectCommandPort` belegen Änderung und No-op, Abweisung eines verwalteten Typs,
      Erneuerung der Berechtigung bei Replay und Rollback bei scheiterndem Audit. Ein direkter interner Test belegt,
      dass das Writer-Ergebnis dem Aufrufer die Audit-Entwürfe und die betroffenen `subjects` gibt. Gegenproben
      unterscheiden die Transaktionsgrenzen und die Reihenfolge der tragenden Aufrufe.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt wird.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-api`, interne Schreibverträge | ergänzen | Schreibkontext, Änderung, Handle und Ergebnis nach SPEC-440 Nr. 6. |
| `blf-engine`, `ObjectComponent` und Writer-Umsetzung | extrahieren und anbinden | Bestehende Schreibwirkung, Sperren, Audit und Replay fachlich erhalten. |
| `blf-security`, `DefaultAuthorizationStep` | bestehende Umsetzung verwenden | `resolve` und `authorize` bleiben Aufrufe der führenden Komponente. |
| `ObjectComponentSpecTest`, `ObjectComponentTest` und PostgreSQL-Durchstich | ergänzen | Normalfall und Gegenproben am bestehenden Anwendungsfall, Atomarität auf realer Datenhaltung. |

Der Anwendungsfall verwendet vor der Transaktion normalisierte Befehlswerte. `prepare` prüft den Geltungsraum
und liefert für den heutigen Teilpfad `SHARED`. Der Aufrufer hält Rechtezähler, Mandantenkontext und Replay vor
`open`. `open` bindet Schema und Objekt an die Transaktion und liest ein vorhandenes Update-Objekt unter Sperre.
Der Aufrufer verwendet den gelesenen Zustand für die Autorisierung und prüft verwaltete Typen. Die interne
Writer-Vorbereitung bestimmt Version und Klartextänderung vor dem Befehls-MAC. `apply` erhält dieselbe vorbereitete
Änderung und hält die existierende Modellabweisung vor dem Schreiben aufrecht. Es legt Outbox und Aufgaben in der
Transaktion an und liefert dem Aufrufer die geänderten Objekte, Audit-Entwürfe und betroffenen Objekte für den Ledger.
Der Aufrufer führt Mitschreibende, Ledger und Audit in dieser Reihenfolge aus. Der No-op liefert sein Ergebnis ohne
Objektmutation, Aufträge, Outbox oder Erfolgsaudit.

Der Vertrag führt in diesem Schnitt je Aufruf eine Create- oder Update-Änderung mit dem angegebenen Typ, bei Update
mit erwarteter Version. Das Handle gehört zur öffnenden Writer-Instanz, Transaktion und ihrem Thread. Bei einem
No-op prüft derselbe Speicherzugang die bereits gesperrte Zeile noch einmal in der öffnenden Transaktion. Der Durchstich
weist die fremde Thread-Nutzung und ein nach dem Commit noch unbenutztes Handle ab. Der produktive Durchstich
stützt unveränderte Rechtezähler-, Objekt-, Ledger-, Aufgaben- und Outbox-Daten bei Modellabweisung. Beim direkten
Writer-Test prüft die Probe das Ergebnis vor dem Append durch den Aufrufer. Bestehende Replay-, Managed-Type- und
Rollback-Fälle bleiben an der angebundenen Objektkomponente.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Welle ist eröffnet. Die verifizierten Transaktionsverträge und die produktive
Persistenz von [Wave 003](../done/wave-003-persistenz-results.md) stehen auf `main`. Die Fertigstellung von
[slice-180](../done/wave-002-ports/slice-180-luecken-der-objekt-ports-architect-entscheid-danach-faelle.md)
belegt den getrennten Speichervertrag. Der Plan grenzt die Dateien von parallelen Arbeiten an `ObjectComponent`,
`AuthorizationStep` oder der Referenzkomposition ab.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zurück zur Zerlegung): Für das vorhandene Create/Update fehlen zur Vertragsbindung allgemeine
  `MutationGuard`- oder `RightsChangeGuard`-Teile mit eigenem Lieferwert. Der Planner trägt den fehlenden Teil ein.
- `in-progress` → `open` (blockiert): Eine erforderliche Sperr- oder Transaktionssemantik lässt sich mit dem geltenden
  Speichervertrag nicht umsetzen und hat noch keinen entschiedenen Träger.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die gebundene Create-/Update-Umsetzung besteht die objektbezogenen Vertrags- und Rollback-Fälle. `make gates` und der
PostgreSQL-Durchstich bestehen auf dem überprüften Hauptstand. Die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine Extraktion kann Abweisung oder Wiederholung nach die erste Mutation verschieben. Die Gegenproben prüfen
  Aufrufreihenfolge, Transaktionsende und Abweisungsaudit. **Ausgang:** Eingetretene Lücken sind durch die
  Handle- und Audit-Gegenproben behoben.
- Der produktive Stand kann Rechteprüfungen nur auf seinem bisherigen Teilpfad tragen. Vor dem Anbinden ist der
  erforderliche Sperr- und Guard-Vertrag abzugleichen. **Ausgang:** Weiter offen bei [Slice 291][rights].
  Der gelieferte Pfad weist modellrelevante Vorschauänderungen vor der ersten Mutation ab.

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

- **Was hat funktioniert:** `create` und `update` nutzen den `ObjectWriter`. Der Aufrufer hält Autorisierung,
  Prüfung verwalteter Typen, Ledger und Audit zusammen. PostgreSQL belegt die Faden- und Transaktionsgrenzen.
- **Prüfstand:** `84f6a098c` bestand `make gates` und die drei Durchstiche mit 207 PostgreSQL-Fällen, 13
  Keycloak-Fällen und einem Ende-zu-Ende-Fall. JDK 21 und 25 belegen den Rollback beim abschließenden Audit.
  Der integrierte Lauf erneuerte die Stempel in `a2a2274c`.
- **Was ging anders als geplant:** Der Review fand die Fadengrenze und den No-op nach Ende der Transaktion.
  Die Integration korrigierte die WAIT-Gegenprobe im Testkit, damit sie auf die erfasste Antwort wartet.
- **Review:** [Erstbericht](../../../reviews/2026-12-09-slice-287-review.md) und
  [Nachschau](../../../reviews/2026-12-09-slice-287-review-r2.md). Die lange Kotlin-Zeile ist umgebrochen.
- **Verifikation:** [Nachweis](../../../reviews/2026-12-09-slice-287-verifikation.md).
- **Steering-Loop-Eintrag:** Gegenproben für atomare Schreibpfade lösen den Fehler an der letzten schreibenden
  Operation aus und prüfen anschließend die Wiederholung derselben Befehlskennung.
- **Beobachtungs-Register:** [Beleg] per `BEO-ALL/tragende-stelle-ohne-fall`.
- **Folge-Slices:** [Slice 181][relations] liefert die übrigen Objekt- und Relationsoperationen. [Slice 291][rights]
  bindet die dynamische Sperrwahl und Prüfung rechtewirksamer Mutationen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Die Objekttransaktion, der Kernvertrag und der Sicherheitseinstieg
haben eigene Modulgrenzen und getrennte Testaufbauten. Der Slice betrifft die Bindung der Objekttransaktion an den
internen Kernvertrag und den bereits vorhandenen Sicherheitseinstieg.

**Vorgelagert — offene Beobachtungen sichten:**
[Autorisierung vor weiterer Formprüfung](../observations/BEO-ALL/eingabepruefung-vor-berechtigung/observation.md)
(2 Belege) und
[tragende Stelle ohne Fehlerfall](../observations/BEO-ALL/tragende-stelle-ohne-fall/observation.md)
(Anker in Slice 181) betreffen die Gegenproben im Plan. Die Risiken zur Reihenfolge und zum Rückrollen stehen in §6.

**Modus:** Alle berührten Sub-Areas sind laut [Konventionen](../../../../harness/conventions.md) GF.

[Beleg]: ../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-287.md
[rights]: ../in-progress/slice-291-rechtewirksame-objektmutation-und-sperrwahl-anbinden.md
[relations]: ../done/slice-181-objectcomponent-delete-list-und-relationen-umsetzen-szenarien-ocp-und-oqp.md
