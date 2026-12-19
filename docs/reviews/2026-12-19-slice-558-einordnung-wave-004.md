# Einordnung der offenen Slices von wave-004-kern

**Art:** Einordnungsbericht des Koordinators, Eingang der Einsortierung der offenen Slices von
[wave-004-kern](../plan/planning/wave-004-kern.md) nach dem Merge von slice-558 (slice-558 §7, Folge-Slices).
Übernommen aus der Ablage des Laufs am 2026-12-19, damit er einen Neustart überlebt; der Wortlaut ist unverändert bis
auf die Links der Kennungen und den Ort des Arbeitsbaums. Er gibt den Stand von `ec66b45dd` wieder; die
Operator-Frage 1 (slice-315) hat slice-558 seither mit F77 festgelegt, und die Pläne der Herkunfts-Slices sind nach der
Verifikation (V-1) nachgezogen.

Stand: Arbeitsbaum des Zweigs, Zweig slice-558, Commit `ec66b45dd`. Ein Architect hat dort gerade
Änderungen an `spec/specification.md`,
[ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md), am slice-558-Plan und an
slice-061 offen, die noch nicht committet
sind. Gelesen habe ich nur. Im Repo und in keinem Worktree habe ich eine Datei geändert.

Messung:

    cd docs/plan/planning/open
    grep -l wave-004 *.md | wc -l                                  # 40 (alle Dateien, die die Welle nennen)
    grep -l '^\*\*Welle:\*\*.*wave-004-kern' *.md | wc -l          # 37 (Kopf nennt die Welle)

Die drei Dateien zusätzlich sind slice-190, slice-246 und slice-534. Ihr Kopf nennt `wave-005-iam`.

Klassen: A Bau · B Gegenstand übernommen · C Entfällt · D Zusammenlegen · E Außerhalb der Welle.

## Tabelle je Slice

| Kennung | Titel (kurz) | Kl. | Begründung | Träger / Schnitt | Liefer-Punkte | Reihenfolge |
|---|---|---|---|---|---|---|
| slice-061 | Urheber über Relationspfade und andere Auslöser | A, Schnitt | [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) gebaut; drei schwere Punkte über blf-api, beide Persistenzen, blf-core, identity/access und blf-process | **061a** Träger und Einrichtung: StandCauseStore, causes an ObjectStore/RelationStore, PERS-CT-29, Verwender in identity/access, Upgrade `$id` unbekannt/CAUSES_UNKNOWN, Doku. **061b** Schritt: blf-process, SEC-53, EventTrigger RelationChanged.v2 (F02), Durchstich | 061a: Träger + Vertragsfall, Verwender, Upgrade. 061b: Schritt, SEC-53, Durchstich | nach 545; 061a vor 061b; Schnitt erst nach den Architect-Änderungen an 061 |
| slice-073 | Ausgelieferte Policy statt fester Zuteilung | A | Referenzkomposition auf blf-policy, E2E-042 | — | Komposition, E2E-042 | spät: nach dem Policy-Strang und nach 545/061 (Prozesspfad) |
| slice-168 | Szenarien der Rückführung und Läufe mit dem Kern | A | Szenarien gegen den Kern (blf-security/blf-testing, PostgreSQL) | — | Szenarien | nach 279 und 280 |
| slice-190 | Anwendungsfälle des führenden Moduls über ObjectWriter | **E** | Kopf `wave-005-iam`, Start „wave-005-iam eröffnet“; wave-004 kommt nur im Text vor | — | — | wave-005 |
| slice-246 | Rollenberechtigungen als typisierte Liste | **E** | Kopf `wave-005-iam`. Der Start verlangt außerdem „Architect hat Umgang mit Textwerten festgelegt“, und slice-558 legt dazu nichts fest | — | — | wave-005 (Architect-Teil offen) |
| slice-279 | Produktive Rückführung anbinden | A | blf-security ReidentificationPort | — | Port, Fälle | nach 317 |
| slice-280 | Produktive Pseudonymisierungsläufe | A | PseudonymizationRunPort | — | Port, Lauf | nach 317 (318 ist done) |
| slice-289 | Prozess-Wirkbeginn und Abbrüche bei Aktivierung | A | Prozessaktivierung; 244 ist done | — | — | sofort möglich; Kopf der Kette 289→296→297 |
| slice-290 | Engine-Limits und Fehlerdaten am Laufzeiteinstieg | A, Schnitt | F03 wird als eigener Bau-Slice abgetrennt (entschieden) | **290** Limits: Evaluator, Konfiguration, BusinessLogicRuntime, SEC-05. **Neu (F03)**: Fehlerbehandlung der Worker nach `java.lang.Error`, [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) (RecalculationWorker/ProcessWorker/ProvisioningWorker, onFatal, `*.work.halted`, Lease SOURCE_RUN; SPEC-486 Nr. 5, SPEC-531 Nr. 5, SPEC-359 Nr. 8, ARC-008) | je 1–2 | 290 sofort (281 ist done); F03 danach oder parallel ohne ProcessKernel-Konflikt |
| slice-296 | Deklarierte Prozessereignisse erzeugen (EMIT_EVENT) | A | — | — | — | nach 289 |
| slice-297 | Registrierte Prozess-Activities ausführen | A | INVOKE_ACTIVITY; F24/F25 als Eingang | — | — | nach 296 (und 528 wegen der Übergabeform b)) |
| slice-302 | Validierungsregeln am Objektpfad | A | REJECT-Validierung | — | — | sofort möglich |
| slice-303 | Entscheidungswirkungen an die Laufzeit | A | DECIDE/REQUEST_ACTION | — | — | nach 302 |
| slice-304 | Regelabhängigkeiten aus dem Katalog lesen | A | analyzeDependencies | — | — | nach 302 oder 303 |
| slice-305 | Typisierte Gleichheitsauswahl anbinden | A | findByAttribute (blf-engine runtime); 314 ist done | — | — | sofort möglich |
| slice-308 | Sammlungs-Regelausdrücke anbinden | **D** mit 309 | dieselben Komponenten (Paketmodell, RuleChecker, Evaluator, Policy-Auswertung, PG-Durchstich), dieselbe Testumgebung; die Trigger widersprechen sich nicht (285 ist done) | Träger 308, Titel „Sammlungs- und Datums-Regelausdrücke anbinden“; 309 → done mit `**Gegenstand:**` | Sammlungen, Datum/Zeit, Durchstich | nach 528 (RuleChecker); zusammenlegen nur, wenn die Datei-Tabelle ≤ 60 Dateien misst |
| slice-309 | Datums-Regelausdrücke anbinden | **D** → B | siehe 308 | Träger 308 | — | — |
| slice-312 | Produktive Prozessausdrücke | A | — | — | — | nach 303 |
| slice-315 | Archivwiederanwendung vor Freigabe | A, **Operator** | §1 hat noch einen Architect-Teil: Über welchen Vertrag access, governance und provisioning `SPEC-125` g) (2), (3), (5) beim Anwenden des Löschprotokolls ausführen. slice-558 Z. 914 nennt das „offen und steht in slice-315 §1“ | Vorschlag: 315 baut die Wiederanwendung von Löschprotokoll und Vermerken ohne IAM-Folgen g) (2), (3), (5). Diese gehen mit dem Bau zu `ADR-0126`/[ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) in die Zeile wave-005-iam. Alternative: der Architect legt den Vertrag noch in slice-558 fest | Wiederanwendung, Durchstich | vor 316 und vor 534 (wave-005) | <!-- d-check:ignore (abgelöste ADR) -->
| slice-316 | Explizite Archivabschaltung | A | — | — | — | nach 315 |
| slice-317 | Pseudonymisierte Objektwerte produktiv schreiben | A | Writer in blf-security; 314 und 318 sind done | — | — | sofort möglich; Kopf der Kette 317→279/280→168 |
| slice-365 | Aktionen und Datensätze im Modell annehmen | **D** mit 415 | beide in `ModelCaseReader`/`ModelPackageReader` (blf-policy), make test, F31–F33 und F41 | Träger 365; 415 → done mit `**Gegenstand:**` | Aktionen/Datensätze, Doppel im Eintrag | Policy-Strang, Stelle 1 |
| slice-366 | Principal-Quellen im Modellausdruck lesen | A | blf-model-Parser und blf-policy | — | — | Policy-Strang, Stelle 4 (Sperre „kein blf-policy-Slice in Arbeit“) |
| slice-375 | Fehlende Argumente und gelesene Werte festlegen | **D** mit 378 | Entscheidungs-Slice, Festlegung erledigt (F34/F35). Rest: Angleichung `ModelEvaluation` | Träger 375 mit neuem Titel „Modellauswertung bei fehlenden Argumenten und unvollständigen Anfragen angleichen“; 378 → done mit `**Gegenstand:**`. Die DoD-Zeile „Festlegung“ und die Spec-Zeile in §3 werden „gelesen“ | 2 | Policy-Strang, Stelle 2 |
| slice-377 | Wege und Aufwand der Relationsauswertung angleichen | **D** mit 452 | `ModelPath`/`ModelRelations`, F36/F37; Spec-Zeile in §3 wird „gelesen“ | Träger 377 („Wege, Aufwand und Ansatz eines Schritts der Relationsauswertung angleichen“); 452 → done mit `**Gegenstand:**` | 2 | Policy-Strang, Stelle 3 |
| slice-378 | Antwort der Policy auf unvollständige Anfragen festlegen | **D** → B | Festlegung erledigt (F38–F40); Rest `ModelEvaluation`, `TenantModelPolicy`, Policy-Vertragsfälle | Träger 375 | — | — |
| slice-415 | Doppel innerhalb eines Eintrags eines Prüffalls festlegen | **D** → B | Festlegung erledigt (F41); Rest `ModelCaseReader` | Träger 365 | — | — |
| slice-434 | Reaktionen der Objektpfade der Engine | A, Schnitt | Titel heißt schon „…bauen und belegen“, Dateiname noch „festlegen“; 18 Nummern in blf-engine | **434a** Persistenz/Vertrag (Nr. 3, 4, 5, 7, 17) · **434b** Rechte/Prüfung (Nr. 6, 8, 9, 11, 18) · **434c** Evaluator und Tresor/Pseudonym (Nr. 1, 2, 10, 12–16) | je ≤ 3 Gruppen | Start ist slice-558 done; nacheinander, alles blf-engine; nicht neben 528/545 (ObjectComponent) |
| slice-435 | Zustand nach gescheitertem Schreiben des Kontos | A | Festlegung erledigt (F43). Rest OrderProcessor/OrderStateMachine plus 5 Fälle in open-iam-provisioning; Spec-Zeile wird „gelesen“, neuer Titel „…angleichen“ | — | 1 | sofort möglich (423 ist done) |
| slice-436 | Grenze „Feld ohne Felder“ beim ausstehenden Entzug | **E**, Operator | Festlegung erledigt (F44). Der Start verlangt slice-554 done, und 554 liegt in `wave-006-adapter`. In wave-004 startet der Slice deshalb nie | Vorschlag: Welle wave-006-adapter, nach 554; dann neuer Titel „…angleichen“ | 1 | — |
| slice-446 | Abweichungen in blf-testing | A, optional Schnitt | Entscheidung erledigt ([x]); Nr. 6 entfällt (F47, Bau in wave-005). Rest: Angleichung in blf-testing, blf-security, blf-catalog, blf-engine, open-iam-access; neuer Titel „…angleichen“ | optional: Nr. 4 (ContractEnvironment in `ContractCases`, Probe) als eigener Slice | Angleichung, (ContractEnvironment) | nach 448 (die Vertragsfälle in blf-testing überschneiden sich) |
| slice-448 | Abweichungen in API, Persistenz und Archiv | A, Schnitt | Entscheidung erledigt; 21 Nummern; Nr. 13 entfällt (F62); Nr. 9 ist nur Tag/KDoc; neuer Titel „…angleichen“ | **448a** blf-api und open-iam-api (Nr. 2, 4, 14, 15, 18) · **448b** blf-security (Nr. 9–12) · **448c** Persistenz (Nr. 1, 3–8, 16, 17, 19, 20, 21) | je ≤ 3 Gruppen | 448c nach 557 (gleiche Dateien: PostgresUnitOfWork, PostgresConnectionPool); 448a nicht neben 528 (blf-api) |
| slice-452 | Ansatz eines Schritts im Modellbericht | **D** → B | Festlegung erledigt (F42); Rest `ModelRelations` | Träger 377 | — | — |
| slice-488 | Budgets unter eins als Installationsfehler | A | Träger CO-008 R-46; 5 Klassen in engine/catalog/process; 454 ist done | — | 1 | sofort möglich; nicht neben 528/289-Kette (ProcessKernel, RulePackageCatalog) |
| slice-528 | Objektbefehle eines Prozesses anbinden | A | festgelegt a)–e); Handler, Werttypen, Durchstich. Schwer, eine Rückführung „zu groß“ ist schon benannt | — | 2 (Handler+Fälle, Durchstich) | sofort möglich; Kopf der Kette 528→545→061 |
| slice-529 | Zeitzone der Installation lesen und erfassen | **E**, Operator | Start verlangt slice-522 (wave-014-nachtraege-am-kern) und slice-510 (wave-005-iam) done. In wave-004 startet der Slice nie | Vorschlag: Welle wave-005-iam (nach 510; 522 muss dann vorgezogen werden) | — | — |
| slice-530 | Auslösende Einträge nach Rolle wählen | **E**, Operator | Start: der erste Schreiber von `onlyBy`. Kandidaten sind slice-324 („vorgesehen für wave-005-iam“) und der Antragsweg aus wave-005 | Vorschlag: Welle wave-005-iam, zusammen mit 324/356 | — | — |
| slice-534 | Einschränkungsprotokoll nach dem Restore | **E** | Kopf `wave-005-iam`, Start „wave-005 eröffnet“, 315 und 510 done | — | — | wave-005 |
| slice-545 | Eigenänderungen mit Positionsbelegen | A | 544 ist done | — | 3 | nach 528 |
| slice-557 | Abbruchzustand nach RecordViolation im Double | A | PERS-CT-28, VLT-CT-02, PostgresUnitOfWork, MemoryDatabase; Spec-Punkt [x] | — | 1 | sofort möglich; vor 448c |

## Reihenfolge, bis zu drei Bau-Slices parallel

Die Abschnitte sind nach den Dateien geschnitten, die sich überschneiden. Die heißen Stellen sind `ProcessKernel.kt`,
`blf-api`, `RuleChecker.kt`, `ObjectComponent.kt`, die blf-policy-Sperre und `PostgresUnitOfWork`.

| Abschnitt | Strang 1 (Prozess/Objekt) | Strang 2 (Policy, dann Regeln) | Strang 3 (Persistenz, Engine, Sicherheit) |
|---|---|---|---|
| 1 | 528 | 365(+415) | 557 |
| 2 | 545 | 375(+378) → 377(+452) → 366 | 448c → 448b → 435 |
| 3 | 289 → 296 → 297 | 317 → 279 → 280 → 168 | 448a (nach 545, wegen blf-api) → 446 |
| 4 | 061a → 061b | 302 → 303 → 304 → 312 (312 erst nach 297, wegen ProcessKernel) | 290 → F03 → 488 (nach 297) → 305 |
| 5 | 073 | 308(+309) | 434a → 434b → 434c; 315 → 316 |

## Zusammenfassung

- Die Messung findet 40 Slices. Davon sind 3 schon `wave-005-iam` (190, 246, 534). Für 3 weitere schlage ich vor, sie
  aus der Welle zu nehmen (529, 530, 436), weil ihr Start an Slices anderer Wellen hängt. Damit bleiben 34 Dateien in
  wave-004.
- Zusammenlegen (D): aus 8 Slices werden 4 Träger. Das sind 365+415, 375+378, 377+452 und 308+309. Die vier
  aufgenommenen Slices (415, 378, 452, 309) gehen als B mit `**Gegenstand:**` nach `done/`. 366 bleibt eigenständig.
  Es entfallen 4 Slices.
- Schnitte: 061 → 2, 290 → 2 (F03), 434 → 3, 448 → 3. Das sind 6 neue Slices. 446 optional → 2 (+1).
- **In der Welle bleiben 36 Bau-Slices (37 mit dem Schnitt von 446): 34 − 4 + 6.** Alle schreiben Code oder
  Testfälle mit roter Mutation. Kein Slice bleibt, der nur Prozess ohne Lieferung durchläuft.
- B: 4 (nur die aufgenommenen aus D). C: 0 ganze Slices. Teilpunkte entfallen: 446 Nr. 6 (F47, Bau in wave-005) und
  448 Nr. 13 (F62).

Umbenennung, weil die Festlegung erledigt ist (Titel „…angleichen“, DoD-Zeile „Festlegung“ und Spec-Zeile in §3
werden „gelesen“): 375, 378, 415, 435, 436, 446, 448, 452. Bei 434 ist der Titel schon neu, der Dateiname heißt noch
„festlegen“. Ein Umbenennen der Datei wäre ein eigener `git mv`.

Allgemeiner Befund vor jedem `next → in-progress`: Die älteren Pläne haben keine Datei-Tabelle in §3. Es sind
073, 168, 279, 280, 289, 290, 296, 297, 302–305, 308, 309, 312, 315 und 316; dort stehen nur Komponenten. Nach der
Repo-Regel schreibt der Planner diese Tabelle vor dem Start. Mehrere Start-Trigger („Welle ist eröffnet“) erfüllt jeder
Plan schon und sind deshalb keine Trigger.

## Entscheidungen für den Operator

1. **slice-315**: Der Vertrag für `SPEC-125` g) (2), (3), (5) ist offen. Soll der Architect ihn noch in slice-558
   festlegen, oder soll 315 ohne die IAM-Folgen gebaut werden, die dann mit
   `ADR-0126`/ <!-- d-check:ignore (abgelöste ADR) -->
   [ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) nach wave-005 gehen?
2. **slice-529, slice-530, slice-436**: Sollen sie aus wave-004 gehen (529 und 530 nach wave-005-iam, 436 nach
   wave-006-adapter)? Die Alternative ist, ihre Vorbedingungen (522, 510, 324, 554) nach wave-004 zu ziehen.
3. **Zusammenlegen**: 365+415, 375+378, 377+452 und 308+309 bestätigen. Für 308+309 gilt: nur wenn die Datei-Tabelle
   ≤ 60 Dateien misst.
4. **Schnitte**: 061 (a: Träger und Einrichtung, b: Schritt), 434 (a, b, c), 448 (a, b, c) bestätigen; 446 Nr. 4
   abtrennen ja oder nein.
5. **slice-246** (wave-005): Der Start verlangt eine Festlegung des Architects zu vorhandenen Textwerten, und slice-558
   legt sie nicht fest. Das betrifft wave-004 nicht, ist aber eine offene Spec-Frage.
6. **slice-190, 246, 534** nennen wave-004 nur im Text. Es bleibt bei ihnen, es ist nichts zu tun.

Umsetzung erst nach dem Auftrag, auf main und nach dem Merge von slice-558:

- Moves mit `make slice-mv`, Move und Inhalt in getrennten Commits (AGENTS.md §3.3).
- Neue Slices (061b, F03, 434b/c, 448b/c) entstehen per `cp` aus `slice.template.md`.
- Die B-Abschlüsse bekommen `**Gegenstand:**` in §7. Vorher nennen §1/§2 des Trägers ihren Gegenstand wörtlich.
