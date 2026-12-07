# Slice slice-191: Isolationsfälle `ISO-*` der Verträge mit Daten nach der Spezifikation

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation);
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung);
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) (Scope);
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md).

**Berührte Spec-Stellen:** `SPEC-304` Nr. 1 · `SPEC-388` Nr. 1

**Verantwortlich:** Codex (Implementer), Zweig slice-191

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `RightsChangeGuard`, `PolicyModelCompiler`, `CalculatedValuePreview`, `EffectiveRoleSource`,
`PlannedRelationSource` und `ResponsibilitySource` sind als Modulverträge nach `SPEC-388` Nr. 1 in `blf-api`
deklariert. Je Vertrag läuft `ISO-01` aus `SPEC-304` Nr. 1 im Testkit in zwei Mandanten A und B, für die Vorschau
zusätzlich `CVP-CT-01`. Der jeweilige Fall besteht gegen ein vertragskonformes Double und schlägt bei der
zugeordneten Verletzung fehl.

**Herkunft:** [`slice-163`](../done/slice-163-isolationsfaelle-der-policy-ports-und-verletzung-bei-ausfall.md),
§3 „Benannt statt gebaut“, Review F-2 (a) und Verifikation V-3. `SPEC-304` Nr. 1 verlangt die Fälle für „die Verträge
nach `SPEC-388` Nr. 1“; `slice-163` führt allein die Ports der Policy (`PolicyPort`, `PolicyDataSource`,
`SystemRoleProvider`, `CursorKeyProvider`). Geprüft vor dem Schnitt: `slice-073` (ausgelieferte Policy) nennt keinen der
sechs und schließt die Vertragsfälle des Policy-Ports ausdrücklich aus; kein anderer Slice in `open/`, `next/` und
`in-progress/` nennt einen von ihnen.

Die verbindliche Vertragsform und Fallzuordnung aus
[`slice-226`](../done/slice-226-vertraege-der-rechtepruefung-modellpruefung-und-zugriffsdaten-festlegen.md)
sind Eingang für die Nacharbeit.
Die Fragen G-191-1 bis G-191-6 betreffen Signaturen, Modell- und Änderungsdaten, fehlende Kennungen, Verantwortung,
Fallorakel und die Registrierung der sechs Modulverträge.
Der [Plan-Review](../../../reviews/2026-12-07-slice-191.md#findings)
hält den Blocker F-1 fest.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Umsetzung der Verträge in `blf-policy`, `blf-engine` und `open-iam-access` — `wave-004-kern` und `wave-005-iam`;
  hier stehen Deklaration, Double und Fälle.
- Die vier Ports der Policy —
  [`slice-163`](../done/slice-163-isolationsfaelle-der-policy-ports-und-verletzung-bei-ausfall.md).
- `PolicyQueryPort` — `SPEC-304` Nr. 1 weist ihm `ISO-10` zu. Den Fall trägt
  [`slice-182`](../done/slice-182-luecken-der-policy-abfragen-architect-entscheid-danach-faelle.md).
- Die normative Festlegung der Signaturen und Fallzuordnung — `slice-226` liefert sie vor der Umsetzung.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Die sechs öffentlichen Modulverträge in `blf-api` entsprechen den festgelegten Signaturen, Geltungsräumen,
      Transaktionsbindungen und Fehlerformen aus `SPEC-388` Nr. 1.
- [x] Die festgelegten Fälle aus `SPEC-304` Nr. 1 und `SPEC-388` Nr. 1 laufen in `blf-testing` grün gegen
      vertragskonforme Doubles und rot bei der jeweiligen Verletzung. Die Fälle stehen in der Soll-Liste von
      `ContractGateTest`, und ihre Kennungen folgen der Registrierung für Modulverträge.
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
| `blf/ports/blf-api/src/main` | Änderung | Die vorhandenen Entwürfe der sechs Verträge auf die festgelegten Parameter und Ergebnisse bringen. `RelationRef`, `RoleGrant`, `PackageRef` und `ModelCheckReport` weiterverwenden. |
| `blf/testing/blf-testing/src/main` | Änderung | Die öffentlichen Einstiege und Aufbaumittel für `ISO-01` je Vertrag und `CVP-CT-01` für die Vorschau ausfüllen. |
| `blf/testing/blf-testing/src/test` | Änderung | Die Doubles auf die API umstellen. Den Modulvertragskatalog im Testlauf registrieren und die Soll-Fälle und Gegenproben prüfen. |
| `harness/README.md` | Änderung | Die Bindung von `make contract-test` nennt die Modulvertragsfälle. |
| `docs/user/eigenen-adapter-schreiben.md` | Änderung | Öffentliche Einstiege, Fallaufbau, Zugriffszähler und Bestandsbeobachtung dokumentieren. |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

Der Implementer gleicht die vorhandenen Entwürfe mit den Festlegungen aus `slice-226` ab. Alle sechs Verträge
liegen in `blf-api`; ihre Vertragsfälle und Einstiege liegen nach `SPEC-299` Nr. 2 in `blf-testing`.
Die Spalte „Umsetzung“ in `SPEC-388` Nr. 1 ordnet die späteren produktiven Komponenten zu.

| Vertrag | Aufbau und Orakel |
|---|---|
| Alle sechs, `ISO-01` | Gültige Daten in A und B, dann Transaktion A mit dem Argument B für jede explizite Mandantenangabe. Das Testmittel beobachtet ab dem geprüften Aufruf. Es prüft Ausnahmetyp, Meldung ohne Kennungen und ausbleibende Datenzugriffe. |
| Guard | Gleiches Delta in A und B mit unterschiedlichen Modellantworten, fremde und unbekannte bestehende Referenz, ein geprüfter Eintrag und ein Eintrag ohne Person sowie ein Vergleich ohne aktives Modell. Die Proben prüfen fremde Objektinstanz, andere Guard-Instanz, verbrauchtes Handle und beendete Transaktion im selben und anderen Geltungsraum. |
| Compiler | Berichte für denselben Paketnamen und dieselbe Version mit unterschiedlichen Digests, fehlende vollständige Referenzen und Paket ohne Modell, eigener Installationsstand sowie Kandidat vor und nach Entgegennahme. Die Mandantenprüffälle betten den Principal, seine aktive Identität und ein Objekt mit einem wirksamen Pfad ein. Beide Operationen prüfen A gegen B und Installation sowie Installation gegen A. |
| Vorschau | Eigene Werte und `pending` je Mandant, beide Sichten, fremde und unbekannte bestehende Referenz, fremde Objektinstanz und Aufwandsgrenze. `CVP-CT-01` vergleicht Werte, Versionen und die jeweils belegten Auftrags-, Ereignis- und Auditbestände in A und B vor der Vorschau und nach bestätigtem Commit. |
| Wirksame Rollen | Rollenberechtigungen, Zuweisungsintervalle und offene Anfragen pro Mandant prüfen. `effective` am Beginn und Ende des Intervalls prüfen. Beide Operationen liefern für fremde und unbekannte Identitäten leere Listen. |
| Vorgemerkte Beziehungen | Vormerkungen und offene Anfragen der jeweiligen Mandanten prüfen. Gleiche Anfragekennung in A und B mit unterschiedlichen Tripeln, Ausschluss nur des lokalen Beitrags und Vereinigen gleicher Tripel nach dem Ausschluss. |
| Verantwortlichkeiten | Beide Richtungen, Einträge und Anzahl einschließlich ruhender Paare prüfen. Mehrere Stellungen derselben Identität prüfen das Ruhekennzeichen. Für fremde und unbekannte Kennungen ist die Liste leer und die Anzahl 0. |

`ContractEntries` prüft vollständige Mengen und doppelte Einträge, wo der Vertrag keine Ordnung festlegt.
`PolicyViolationTest` prüft den betroffenen Pflichtfall für die jeweiligen simulierten Vertragsverletzungen.
Die Registrierung ordnet den sechs Vertragskennungen eine eigene Gruppe im Testkit zu und weist doppelte Kennungen
beim Aufbau ab. `ContractGateTest` vergleicht die berichteten Fälle mit der Soll-Liste.

**Benannt statt gebaut:** Den vollständigen Abgleich beider Verzeichnisse und den Signaturstand liefert `slice-147`.
Produktive Komponenten und die Durchsetzung ihrer Kompositionspflichten liegen bei den in §1 genannten Folgewellen.
Die Vertragsfälle für Mandantenverwaltung und Driving Adapter, das ABI-Release-Gate und die Autorisierung der Use Cases
liegen außerhalb dieses Schnitts. Hier prüfen die öffentlichen Testkit-Einstiege die in `SPEC-304` Nr. 1 zugeordneten
Vertragsverletzungen, einschließlich Fehlertyp, Geheimhaltung und Schreibfreiheit an dieser Grenze.

**Gelesen wurden:** `SPEC-041`, `SPEC-078`, `SPEC-299` Nr. 2, `SPEC-340`, `SPEC-348` Nr. 7, `SPEC-382` Nr. 1,
`SPEC-383` Nr. 1, `SPEC-384`, `SPEC-386` Nr. 4–6, `SPEC-387` Nr. 9, `SPEC-424`, `SPEC-425`, `SPEC-440` Nr. 5,
`SPEC-441` Nr. 2 und der Übergabestand von `slice-226`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-226` liegt in `done/`, und seine fachlich geprüften Festlegungen zu
den sechs Verträgen und Fällen stehen in der Spezifikation auf `main`.
[`slice-163`](../done/slice-163-isolationsfaelle-der-policy-ports-und-verletzung-bei-ausfall.md) und
`slice-170` (Objekt-Ports) liegen in `done/`. Kein Slice in `in-progress/` ändert `PolicyDefect` oder die Doubles
der Policy. Der Slice geht `slice-147` (Signaturstand) voraus.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die sechs Verträge teilen sich nach Modul (`blf-policy`,
  `blf-engine`, `open-iam-access`) in zwei bis drei Slices.
- `in-progress` → `open` (blockiert): F-1 blockiert die Freigabe der API, und die Festlegung ihrer Form und Fälle
  ist als Vorgänger in `wave-002-ports` aufgenommen. Bei späterer Nacharbeit gilt die Rückführung ebenso, wenn
  die verbindliche Vertragstabelle oder der verbindliche Fallaufbau erneut geändert wird.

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

- Entwurfsdeklarationen oder Testorakel passen nicht zur Festlegung aus `slice-226` — **Ausgang:** entfallen.
  Der Stand `6c0270d1` richtet die Deklarationen und Fälle an `SPEC-388` Nr. 1 und `SPEC-304` Nr. 1 aus,
  einschließlich des nachgezogenen Compiler-Aufbaus.
  [Nachreview](../../../reviews/2026-12-07-slice-191-code-review-r2.md)
- Eine Verletzung des Doubles ist nach Lesung äquivalent zu einer anderen (`BEO-ALL/fitness-mutation-wirkungslos`) —
  **Ausgang:** entfallen. Die ausgeführten Gegenproben halten je Verletzung die genaue Fehlermenge und den
  jeweiligen fachlichen Fehlermarker fest. Die Lösch-Gegenprobe für den bestehenden Auftrag in A trifft
  `CVP-CT-01`. [Verifikation](../../../reviews/2026-12-07-slice-191-verifikation-neu.md)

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

- **Was hat funktioniert:** Die Festlegungen aus `slice-226` tragen die sechs öffentlichen Modulverträge
  in `blf-api` und die zugehörigen Testkit-Einstiege mit eigenen Kennungen. Die Fälle binden `ISO-01`
  an jeden Vertrag und `CVP-CT-01` an die Schreibfreiheit der Vorschau. Die Anwenderdokumentation
  benennt die Einstiege, den Aufbau und die Beobachtungsmittel.
- **Was ging anders als geplant:** Der Plan-Review blockierte den Entwurf bis zur Festlegung der Signaturen
  durch `slice-226`. Nach dem Wiederantritt fand der Code-Review einen ungültigen Compiler-Aufbau,
  eine verdeckte Doppelregistrierung und eine Unverändertheitsprüfung mit anfangs leerem Auftragsbestand in A.
  `6c0270d1` korrigiert F-1 bis F-3. [Plan-Review](../../../reviews/2026-12-07-slice-191.md)
- **Belege:** `make gates` Exit 0 auf `b46cccd6`. Die Tests auf JDK 21 und 25 bestanden, und
  `make contract-test` meldete mit zwei frisch erzeugten Berichten 496 Fälle `PASS`.
  `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten auf `6c0270d1`
  jeweils mit Exit 0. Der Unterschied zu `b46cccd6` betrifft allein die Fassung des ersten Code-Reviews.
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a).
- **Berichte:** [Code-Review](../../../reviews/2026-12-07-slice-191-code-review.md),
  [Nachreview](../../../reviews/2026-12-07-slice-191-code-review-r2.md) und
  [Verifikation](../../../reviews/2026-12-07-slice-191-verifikation-neu.md).
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt).** Wenn ein Fall die
  Unverändertheit eines Bestands über den Commit verspricht, muss der Aufbau den betroffenen Bestand vor der
  Operation belegen. Eine Gegenprobe entfernt einen vorhandenen Eintrag im Mandanten des Aufrufers und prüft,
  ob der Fall den Verlust erkennt.
- **Beobachtungs-Register:** Je ein Beleg in `BEO-ALL/pflichtfall-aufbau-nicht-herstellbar` (F-1) und
  `BEO-ALL/tragende-stelle-ohne-fall` (F-2 und F-3). Die Registerstände bleiben gültig.
- **Folge-Slices und Wellen:** `slice-147` liefert den Signaturstand, den vollständigen Abgleich beider
  Verzeichnisse und die Exit-Zuordnung. `wave-004-kern` trägt die produktive Anbindung von Guard und Compiler
  in `blf-policy` sowie der Vorschau in `blf-engine`. Dort bleibt auch die separate Integration von
  `PrincipalIdentity` aus `SPEC-348` Nr. 7 im Rest aus `slice-052` verankert. `wave-005-iam` trägt die
  drei Zugriffsdatenquellen in `open-iam-access`. [Roadmap](../in-progress/roadmap.md#nächste-wellen)
- **Risiken aus §6:** Beide entfallen auf dem geprüften Stand. Den vollständigen Abgleich der beiden
  Vertragsverzeichnisse trägt `slice-147`.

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
unter ihrem Bruch rot wird.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
