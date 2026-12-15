# Nachverifikationsbericht: slice-437 — 2026-12-15

**Review-Art:** Unabhängige Nachverifikation der DoD- und Spec-Konformität nach Modul 11.

**Gegenstand:** `slice-437` · Basis `587dd63f0f246fddd955cfcb645ac74f602d772e`,
Endstand `1b78347788b4d232a17caf71bfee0f8f839235e9`. Vorbericht `99eab880690d93f46c1da95a25cf88f23f0b1238`
auf Prüfstand `757ec790acaf5d676de4d1d5ecb469439ecd03a2`, Zwischenstand `84927aa21ceb2efa655ac1aa45a6ee8e5c45cd70`.

**Rolle:** `.claude/agents/verifier.md` · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-15

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext**

- `slice-437` §1–§3 und §6, Welle 011 §5. Grenzen der Vorgänger `slice-334`, `slice-416` und `slice-438`
  sowie der Träger `slice-434` und `slice-439`.
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) und
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung).
- `SPEC-004` j), `SPEC-042` e), `SPEC-123` a), `SPEC-125` d), `SPEC-235` Nr. 3 und 4, `SPEC-236` Nr. 2,
  5 c) und 7, `SPEC-240` Nr. 1, `SPEC-341` Nr. 1 c), `SPEC-356` Nr. 7, `SPEC-386` Nr. 6 und 9 a),
  `SPEC-388` Nr. 1, 3, 5 und 7, `SPEC-440` Nr. 2, 3, 5 und 6, `SPEC-441` Nr. 2, 4 und 6,
  `SPEC-542` Anm. 10 Nr. 7, `SPEC-545` Anm. 12.
- [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §3 bis §6. `v7.0.0` · `regelwerk/modul-11-verification.md` §Bewusstes Brechen für
  DoD-Testbehauptungen. Diff, JUnit-Berichte, Stempel und emittierte Falllisten aus den zugeordneten Läufen.

---

## Abgleich der Definition of Done

| DoD aus §2 | Ausgang | Beleg |
|---|---|---|
| Klasse und Satztabelle vor Eingriff | Bestätigt | §3 inventarisiert 82 Fälle und den Altfall (d), darunter 16 umgestellte Orakelzeilen. Planstände `6a7ded8a1` und `88f51189b` liegen vor `e7c50cdd2`. Der Planvorlauf `eab52cbed` liegt vor der ersten KDoc-Korrektur `fb98753c0`. |
| Fälle zu Reihenfolge, Menge, Zustand und Vertrag | Bestätigt | Auf beiden JDKs zeigen 8 grüne und 18 rote Erstproben sowie 2 grüne und 13 rote Nacharbeitsproben die jeweils erwartete Wirkung. Der ausführbare Inhalt aller sieben Testdateien ist gegenüber der Korrekturbasis `95dc77e44` identisch. |
| Tags und erzeugte Matrix | Bestätigt | V-1 einschließlich der direkten Restzuordnungen ist geschlossen. Der eigene Matrixlauf bestätigt die Fallliste und Matrix bytegleich bei 0 Formbefunden. |
| Reiner Test-Slice | Am Prüfstand bestätigt | Sieben Engine-Testdateien, Testmatrix, Plan und erzeugte Unit-Stempel. Die Closure hält den endgültigen Lieferdiff mit Prüfberichten in §7 fest. |
| Gates, Stempel und E2E-Auslöser | Am Prüfstand bestätigt | Vollgate am Endstand Exit 0. Eigene Stempelprüfung Exit 0 und fünf bytegleiche Integrations- und Generatorstempel. Der geschlossene Pfadabgleich nach `SPEC-542` Anm. 10 Nr. 7 ergibt 0 Auslöser. Das Hauptzweig-Vollgate ist Closure-Aufgabe. |
| Unabhängiger Review | Bestätigt | Erst- und Nachreview liegen auf `d1902f1f4` und `bde845926`. F-1, F-2 und N-1 sind geschlossen. |
| Doku-Update bei öffentlichem Vertrag | Auslöser entfallen | Der Diff betrifft interne Testfälle und deren Nachweise. |
| Closure-Notiz mit Steering-Loop-Eintrag | Closure | §7 bindet die Prüfberichte, den Hauptzweiglauf und den Lerneintrag. |
| Beobachtungs-Register | Closure | V-1 gehört zur Klasse „Tag nennt mehr als der Fall prüft“. Der Planner liest den bestehenden Eintrag. |
| Ausgänge der Risiken | Closure | §6 führt zwei Risiken. Die 41 Einzelproben und die Findings liefern die Ausgänge. |
| Anker, Folge-Slice und Register | Wellen-Closure | Die fachlichen Grenzen stehen im Plan-vs-Code-Abgleich. |

## Plan-vs-Code und Entscheidungen

- Die Orakel vergleichen Audit-Kennungen samt Häufigkeit, die zugesagte Reihenfolge vor dem letzten Audit und den
  bestätigten Zustand nach Rücknahme. Beim erneuten Anlegen der bestehenden Relation halten eigene Assertions
  Kennung und Version, fehlende Prüfung auf Vorteile, Rechtezähler, Teilnehmersperre, Rechteöffnung, Policyfragen und
  gelesenen Relationssatz am Guard. §3 dokumentiert die erlaubten Ablaufvarianten und die getrennten roten Belege.
- Der Zweig enthält die Vorbereitung der Fälle in Plan-Commits vor den jeweiligen Teständerungen. Die
  KDoc-Nacharbeit hält die Struktur der Testfälle und die erzeugte Matrix. Die Testdateien bewahren die
  ausgeführten Assertions und verbleiben im Unit-Quellsatz.
- Der Tresorfehler bei Freigabe und Zählung, die interne Reihenfolge der Freigaben und der Ausgang eines verlorenen
  Vermerk-CAS behalten die Träger in `slice-434`. Referenziertes Löschen, die Rechteentscheidung und der Altfall
  mit Vergleichen am Guard-Argument liegen bei `slice-439`. Der Mandantenbeleg aus `slice-438` bleibt als eigener
  Vertragsausschnitt beobachtbar.
- Der Pfadabgleich umfasst die Beiträge zu Testquellen, Plan, Matrix und Unit-Stempeln. Keiner berührt die
  geschlossene E2E-Auslöserliste aus `SPEC-542` Anm. 10 Nr. 7. Die Wellen-Closure behält ihre Läufe.

## Befundabgleich

### V-1 am Zwischenstand `84927aa2`

Die drei Klassenzuordnungen sind an die 29 betroffenen Fälle verteilt. Der Abgleich umfasste außerdem die
15 Methoden der 16 umgestellten Orakelzeilen, darunter sieben Methoden außerhalb der drei Klassen.
Im Zwischenstand blieben direkte Zuordnungen derselben Befundklasse offen.

| Zwischenstand · Falllistenzeilen | Befund gegen den jeweiligen Rumpf |
|---|---|
| `EngineObjectWriterTest` · 972, 973 | Der Quellschutzfall beobachtet die Gleichheitsprüfung einer deterministischen Form und bei Gleichheit den unveränderten Stand. `SPEC-356` Nr. 7 trägt den Vergleich. `SPEC-236` Nr. 7 verlangt eine Entscheidung über VAULT-Siegelschlüssel und Sperre. Beides bleibt im Fall unbeobachtet. |
| `EngineObjectWriterTest` · 982, 985 | Die Writer-Proben melden `OBJECT_VERSION_CONFLICT`. Das unqualifizierte Boundary aus [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) enthält die Folge zweier Clients mit bestätigtem Stand des ersten Clients. Die beiden Proben halten den Fehlercode aus `SPEC-440` Nr. 3. |
| `EngineObjectWriterTest` · 981, 984, 989 und 991 | Bei unveränderten Werten prüft der Writer die gelesene Version. Der simulierte Speicher liefert beim CAS bedingungslos `false` und bei Eindeutigkeit bedingungslos `StoreViolation`. Der Writer übersetzt beide Antworten. Ein Adapterverhalten nach `SPEC-441` Nr. 4 b) und c) kommt in diesen Orakeln nicht zur Prüfung. Die verfeinerte Objektänderung des Lastenhefts bezeichnet die beobachtete Eindeutigkeitsübersetzung ebenfalls nicht. |
| `ObjectWriteBackTest` · 1108, 1111 und 1112 | Beim isolierten Grenzfehler beobachtet der Fall das Audit und den erhaltenen Bestand. Beim Rückschreiben mit Abweisungsgrund beobachtet er den vorbereiteten Textwert und das Audit. Die Fälle tragen kein Orakel für das Erzeugen von `UndeterminedValue` oder einen Retry. Die Portabweisung in `SPEC-440` Nr. 5 hat eine andere Wirkung als das Worker-Rückschreiben. |

### V-1 am korrigierten Stand

`65e97c43a` präzisiert die direkten Tags. Der Falllistenvergleich umfasst alle 29 Fallnamen der drei Klassen.
Gegen die ursprüngliche Verifikation bleiben die unerfüllten Klassenzuordnungen entfernt. Die sieben
zusätzlichen Methoden der umgestellten Orakel in den drei weiteren Testklassen behalten ihre beobachteten Tags.

| Bereich | Tatsächlich emittierter Vertragsbezug |
|---|---|
| `ObjectDeletionCleanupTest` | Die Freigabe je Token und Version steht als `SPEC-240` Nr. 1 an den bezeugten Aufrufen. `SPEC-388` Nr. 5 nennt den beobachteten Aufruf zum Entfernen der offenen Urheber. In Zeile 1049 nennt der reine Scope-Fall `SPEC-441` Nr. 2 g) (1). Keine Zeile führt `SPEC-125` d). |
| `EngineObjectWriterTest` | Die Versionskonflikte und die Eindeutigkeitsübersetzung führen `SPEC-440` Nr. 3. Die Fehler aus dem Writer werden von der simulierten Speicherreaktion unterschieden. Beim Gleichheitsvergleich steht `SPEC-356` Nr. 7 in Zeile 972. Der reine Scope-Fall belegt `ScopeViolation` mit `SPEC-441` Nr. 2 g) (1). Die Version und das zugeordnete Objektereignis sind im Herkunftsfall beobachtet. |
| `ObjectWriteBackTest` | Zeilen 1099 und 1101 bezeichnen das `REJECTED`-Audit für die jeweilige Abweisung. Der erfolgreiche Rückschreibfall hält seinen tatsächlichen Systemhandelnden, den Auftragsmandanten und die Fachschritte vor Audit. Der Kennungsfall und der CAS-Rollback behalten ihre eigenen Bezüge. |
| Übrige umgestellte Orakel | Die Pfad-, Klausel- und Assert-Zuordnungen für Seitenordnung, bestehende Relation und Vermerke bleiben gleich. Die beiden JDK-Proben belegen die einschlägigen Vertragsvarianten. |

Der unabhängige Vergleich nach Fall und Kennung ergibt 29 gleiche Fallnamen. Die Liste verliert 11 Zuordnungen,
6 werden präzisiert, 42 bleiben unverändert. Alle aufgeführten Fälle haben `PASS`.
Das gilt auch für die sieben Fälle der umgestellten Orakel außerhalb der drei nachbearbeiteten Klassen.
Der diffseitige Bytevergleich nach Ausblendung der KDoc-Blöcke ergibt sieben identische ausführbare Dateiinhalte
gegenüber `95dc77e44`. Die 41 früheren Einzelproben bleiben als Belege der Testorakel verwendbar.

## Laufbelege

| Sensor bzw. Probe | Stand und tatsächliche Beobachtung |
|---|---|
| `make -j2 stempel-check spec-abdeckung` | Eigener Lauf auf `1b783477` in 27 s, Exit 0. `test-blf-api-jdk21` und `test-open-iam-api-jdk21` als feste Stichproben PASS. Eigene Matrix und Fallliste bytegleich zum Implementer-Lauf. 1.997 Fälle mit Kennung, 512 Festlegungen ohne Nachweis, 0 Formbefunde. Selbstprobe, drei Integrations- und zwei Generatorstempel gültig und bytegleich. |
| `make -j2 gates` | Implementer-Lauf auf `1b783477` Exit 0. Inhalt und Diff unabhängig nachgerechnet, siehe unten. SOLID 0 FAIL, Umzugsbilanz 2/0, 22 Module erfüllen die Schwellen. |
| Einzelproben | 18 rot und 8 grün am Erststand `e7c50cdd2`, 7 rot und 1 grün nach `78ed3e588` / Stempelbasis `784488e07`, 6 rot und 1 grün auf `95dc77e44`. Die Einzelpatches und die jeweils erwarteten JUnit-Ausgänge auf 21 und 25 sind belegt. |

Der unabhängig nachgerechnete Arbeitsbauminhalt ist
`4f94771ecdcf4fad16fcff7017b43d3758b42dce18996a1292bbbffed3abab58`. Der Diff-SHA-256 ist
`3abf11a07486b2845cd1939a6118b356b7f6b6b10ecf9823b678095e5fb322ab`. Der SOLID-Lauf meldet einen
PASS-Eintrag für die bestehende Policy-Budget-Probe. Die Coverage-Hinweise betreffen unveränderte
Untergrenzen anderer Module.

## Findings

V-1, MEDIUM im Vorbericht, ist am Endstand geschlossen. Der korrigierte Stand hat 0 offene Findings.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Tag-Schnitt | Die technischen Teilwirkungen sind den sie beobachtenden Fällen zugeordnet. Die ursprünglich geerbten und im Zwischenstand noch zu breiten direkten Zeilen sind bereinigt. |
| Lieferdiff | Die Tagkorrektur ändert KDoc, Plan, angefallene Unit-Stempel und die erzeugte Matrix. Die ausführbaren Orakel und der Vertrag bleiben bytegleich. |
| E2E-Auslöser | 0 auslösende Pfade nach `SPEC-542` Anm. 10 Nr. 7. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** V-1 „Tag nennt mehr als der Fall prüft“ ist geschlossen.

## Verdikt

**Merge-blockierend:** nein. Die Nachverifikation bestätigt den fachlichen Stand und die Sensorbelege der DoD.

**Übergabe:** Der Planner verankert die Prüfberichte, das Vollgate auf dem gemeinsamen Hauptzweig sowie den
Lerneintrag und die Ausgänge in §7. Die Wellen-Closure prüft die drei Paarungen.
