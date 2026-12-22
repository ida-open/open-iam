# Review-Report: slice-315 — Schutz ausgenommener Konten (Teil B) — 2026-12-22

**Review-Art:** Code — gegen Plan, Entscheidungen, Spezifikation und Hard Rules.

**Gegenstand:** Zweig `slice-315`, Stand `611c16baf` (Zweig-Stand, nicht auf `main`), Diff gegen die Merge-Basis mit
`main`. Kern-Commits `705b763d0`, `7037cd1a2`, `4bb1176cc`, `e976aafcc`, `73eb2d3f4`, `47b19b3b6`, `5a1d68562`.
Teil A (Archivwiederanwendung allgemein, Start, process-proof, Identity) prüft ein anderer Lauf.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-22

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

**Eingangs-Kontext:**

- Plan slice-315 (§3, Zellen A-1 bis A-19 samt Grenzen), Pläne slice-507, slice-510, slice-554
- [ADR-0157](../plan/adr/0157-zielgebundene-vergleichsform-fuer-ausnehmungen.md)
- [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) j), k), o),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten),
  [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit)
- SPEC-119 Nr. 3, SPEC-138 Nr. 5, SPEC-362 Nr. 6, SPEC-364 Nr. 5 und Nr. 7, SPEC-365 Nr. 2, SPEC-366 Nr. 3,
  SPEC-402 Nr. 7, SPEC-450 Nr. 2 g) und Nr. 6
- Entscheidungen des Operators vom 2026-12-22: ungeklärte Ausnehmung; Treffer allein über den Abgleichswert;
  Restore-Grenze
- `AGENTS.md` §3 (Hard Rules)

**Maßstab:** Lastenheft und Spezifikation sind das Zielbild. Eine Abweichung ist ein Befund am Code; wo die
Spezifikation schweigt, steht die Lücke unter „Offene Norm“, nicht als bestätigtes Verhalten.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Ist das verwaltete Konto verschwunden und liegt an seiner Stelle ein anderes, endet ein Auftrag mit `DISABLED` oder `DELETED` jetzt `VERIFIED`, ohne `DRIFT_REPORTED` zu erfassen; die Spezifikation verlangt es in derselben Transaktion, das Lastenheft die Meldung beider Konten. Vor diesem Slice endete der Fall sichtbar als `QUARANTINED` mit `SCOPE_VIOLATION`; jetzt gilt eine Sperre still als ausgeführt. Der KDoc und der Plan (Grenze zu A-15) nennen die Abweichung, ohne Träger. | [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) o); SPEC-450 Nr. 2 g) (1) | `OrderProcessor.kt` · „if (vanished()) verified(it, null) else scopeViolation(it)“ | ja — Fall A-15 mit Blick ins Audit; heute prüft er es nicht | Zugesagte Meldung im Code als Grenze geführt |
| F-2 | MEDIUM | Der Suchwert der Prüfung entsteht aus der Vergleichsform des Connectors; kein Fall hält das. Ersetzt man `form.value` durch den unveränderten Abgleichswert, bleiben alle Tests grün (Probe unten), weil `FakeTarget.matchKey` und `Zielprobe.matchKey` den Wert unverändert liefern. Mit dem Bruch gälte „Ada“ gegen eine Ausnehmung von „ada“ als nicht ausgenommen. | `AGENTS.md` §3.9; [ADR-0157](../plan/adr/0157-zielgebundene-vergleichsform-fuer-ausnehmungen.md); SPEC-364 Nr. 5 | `AccountExemptionCheck.kt` · „searched(exemption, form.value, macs)“ | ja — `make test` mit einem Fall aus zwei Kodierungen | Tragende Stelle ohne Fall |
| F-3 | MEDIUM | Ein Vermerk zu einer Ausnehmung ohne Provisionierungsmodul verhindert den Start; kein Fall hält das. Übergeht der Code den Vermerk stattdessen, bleiben alle Tests grün (Probe unten). Der Plan nennt die Lücke, die Hilfen für den Fall sind in `BasiskompositionTest.kt` vorhanden. | [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit); SPEC-362 Nr. 6 | `Basiskomposition.kt` · „val replay = exemptionReplay ?: throw InitializationFailed(“ | ja — `make test` mit einem Fall `provisioningEnabled = false` | Tragende Stelle ohne Fall |
| F-4 | MEDIUM | Der Plan weist offene Anteile der Zellen slice-507, slice-510 und slice-554 zu; dort stehen sie nicht. slice-507 und slice-554 nennen Ausnehmungen nicht. slice-510 führt nur einen Teil von A-19, nicht A-3, A-10, A-13 und A-17. Die Wiederaufnahme aus A-9 hat keinen Träger. | v7.0.0 · `regelwerk/modul-05-planning-harness.md` §Ziel-Form: Slice | Plan slice-315 · „Träger sind slice-507 und slice-510“ | nein, Review | Zugewiesener Rest im Folge-Slice nicht eingetragen |
| F-5 | LOW | `beforeWrite` nimmt die Zeit vor der Ausnehmungsprüfung und rechnet Lease-Rest und Verlängerung danach mit ihr. Braucht die Schlüsselverwahrung länger als die Lease von 300 s abzüglich des Schreibbudgets, ergeht `PROCEED` ohne den verlangten Rest; das Compare-and-Set hilft nur, wenn schon ein anderer Worker übernommen hat. | SPEC-119 Nr. 3, Fencing | `OrderProcessor.kt` · „if (exempted()) return WriteDecision.STOP“ | ja — Schlüsselport, der die Uhr vorstellt | Zeitprüfung vor statt nach langsamem Aufruf |
| F-6 | LOW | `planManaged` beendet einen Auftrag wegen einer Ausnehmung dauerhaft, bevor es das offene Sichtbarkeitsfenster prüft. Ein unbekannter Ausgang behält nach der Spezifikation seinen Ausgang. Kein gebundenes Ziel deklariert heute ein solches Fenster. | SPEC-365 Nr. 2 letzter Absatz; SPEC-138 Nr. 5 | `OrderProcessor.kt` · „verdict.managedFailure?.let { failure -> return finish { settle(it, failure) } }“ | ja — Unit-Fall mit Fenster | Endzustand vor geklärtem Ausgang |
| F-7 | LOW | Neue Zeilen in `src/main` sind länger als 120 Zeichen, in diesem Teil in `RecordAccountExemptions.kt`, `AccountExemptionArchiveReplay.kt`, `OrderProcessor.kt`, `OrderWriter.kt`, `ProvisioningMutationParticipant.kt` und `Provisioning.kt`. | Reviewer-Skill §Klassifikation, „Kotlin-Zeile über 120 Zeichen“ | `RecordAccountExemptions.kt` · „val id: UUID, val targetId: String, val externalId: String?“ | nein, Review | Kotlin-Zeile über 120 Zeichen |

## Offene Norm

Beide Punkte gehen an den Architect. Das gebaute Verhalten ist hier nicht als richtig bestätigt.

- **N-1 — Audit beim Ergänzen einer fehlenden Vergleichskennung.** SPEC-364 Nr. 7 verweist auf „die jeweils geltenden
  Regeln für die Handlung“ und nennt für das Ergänzen keine Aktion. Der Code erfasst `INVENTORY_ACTION` mit `EXEMPTED`,
  obwohl niemand neu ausnimmt. Der Fall in `AccountExemptionArchiveStartTest.kt` hält allein die Aktionen, nicht
  `transition`, Akteur, `exemptionId` und Version. Code und Fall folgen der neuen Festlegung.
- **N-2 — Vermerk zu einer Ausnehmung ohne eingebundenes Modul.** SPEC-362 Nr. 6 verlangt, alle Einträge anzuwenden;
  den Ausgang ohne Modul habe ich nur für das Löschprotokoll geregelt gefunden, nicht für Vermerke. Der Abbruch vor der
  Freigabe ist fail-closed. Fehlerkennung und Portname sind nicht festgelegt.

Ein zuvor übergebener Normentwurf zu N-1 ist zurückgezogen und hier nicht bewertet.

## Antworten auf die Schwerpunkte

1. **Prüfung vor jedem Schreiben:** ja. `target.apply` hat in der Anwendung einen Aufrufer, und jeder schreibende Aufruf
   des Keycloak-Connectors geht über `beforeWrite` mit neuer Prüfung. Grenzen: F-5 und F-6. Der gemeinsame Zähler
   schließt Ausnehmen gegen den Beginn einer Übernahme; die Übernahme ist nicht gebaut.
2. **Ausgenommenes Konto beschrieben, Entzug liegen geblieben:** kein Weg gefunden, außer den festgelegten Grenzen
   (Suchschlüssel fehlt; Restore einer älteren Sicherung). Die drei Entscheidungen des Operators sind umgesetzt. Beim
   verschwundenen Konto fehlt die Meldung (F-1).
3. **Vergleichsform bei Keycloak:** ohne Befund am Connector; NFC und Kleinschreibung sind dort mit zwei Kodierungen
   belegt. Dass die Prüfung diese Form verwendet, belegt kein Fall (F-2).
4. **Startgrenze:** Ein widersprechender Vermerk verhindert den Start und ist belegt. Der Fall ohne
   Provisionierungsmodul gehört in slice-315 (F-3).
5. **Datenschutz und Mandantentrennung:** ohne Befund. Die neue Spalte führt einen Hash der technischen Regel. Suchwerte
   binden Mandant und Ziel, Lesen und Schlüssel sind mandantengebunden, Meldungen nennen keine Werte.
6. **Zellen A-1 bis A-19:** Die gebauten Anteile belegen ihren Satz, außer A-15 (F-1). Erstübernahme, bestätigte
   Zuordnung und Felder sind zu Recht verschoben, weil der Schreibpfad sie nicht führt; eingetragen sind sie nicht
   (F-4).
   In slice-315 gehören F-1, F-2 und F-3.

## Proben

Wegwerfkopie des Stands `611c16baf`, Tests von `open-iam-provisioning` und `referenzanwendung` auf JDK 21, beide
Mutationen in einem Lauf: `form.value` durch den unveränderten Abgleichswert ersetzt; Abbruch ohne
Provisionierungsmodul durch Übergehen ersetzt. Ergebnis: beide Einheiten `PASS`; `AusnehmungsschutzTest` 25 Fälle,
`BasiskompositionTest` 37, `AccountExemptionArchiveStartTest` 4, kein Fehlschlag. F-1, F-5 und F-6 sind durch Lesen
belegt, nicht durch einen Lauf. Die Gate- und Mutationsläufe des Implementers sind nicht nachgefahren.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `open-iam-provisioning`: `AccountExemptionCheck.kt`, `AccountExemptionArchiveReplay.kt`, `RecordAccountExemptions.kt` | Vorrang, Fehlerabbildung, Idempotenz und Widerspruch geprüft; außer F-2, F-7 und N-1 ohne Befund |
| `open-iam-provisioning`: `OrderStateMachine.kt`, `Revocations.kt`, `Accounts.kt` | geprüft, ohne Befund |
| `open-iam-connector-keycloak`: `UsernameComparison.kt`, `KeycloakTarget.kt` | geprüft, ohne Befund |
| Schema der Ausnehmungen (`match_comparison_id`) | geprüft, ohne Befund; die Tabelle besteht auf `main` nicht, also kein Altbestand |
| `Basiskomposition.kt`, Anbindung der Ausnehmungen | Anwendung vor Freigabe und gemeinsamer Schlüsselport geprüft; außer F-3 und N-2 ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 4 |
| LOW | 3 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Zugesagte Meldung im Code als Grenze geführt · Tragende Stelle ohne Fall (zweimal) ·
Zugewiesener Rest im Folge-Slice nicht eingetragen · Zeitprüfung vor statt nach langsamem Aufruf · Endzustand vor
geklärtem Ausgang · Kotlin-Zeile über 120 Zeichen

## Verdikt

**Merge-blockierend:** ja — F-1 bis F-4. F-1 ist eine Abweichung von Lastenheft und Spezifikation, F-2 und F-3 sind
im Slice behebbare Testlücken, F-4 ist ein Eintrag in drei Plänen. F-5 bis F-7 blockieren nicht. N-1 braucht die neue
Festlegung vor der Closure, weil Code und Fall ihr folgen.

**Übergabe:** Findings an den Implementer, F-4 an den Planner, N-1 und N-2 an den Architect. Eine Nachschau prüft F-1
bis F-4 am korrigierten Diff. DoD und Spezifikation prüft der Verifier separat.
