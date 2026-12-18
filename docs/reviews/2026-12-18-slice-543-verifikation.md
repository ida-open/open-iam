# Verifikation für Slice 543 vom 2026-12-18

**Review-Art:** Verifikation (DoD- und Entscheidungs-Konformität, Plan gegen Code).

**Gegenstand:** `096865b4f` auf Zweig `slice-543` (Diff `df13171f5..096865b4f`, Basis = letzter Merge von `main` in
den Zweig, `becf13e39`). Der parallel entstehende Report des Code-Reviews lag während des Laufs ungetrackt im
Arbeitsbaum und ist nicht Gegenstand.

**Rolle:** Verifier · **Modell:** Claude (claude-opus-5-5) · **Datum:** 2026-12-18.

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

- slice-543 §1 bis §8: Ziel, Bedrohung, „Ausdrücklich NICHT“, DoD, Datei-Tabelle, Entscheidung des Architects,
  Startabgleich, Zustands- und Satztabelle, „Gebauter Stand“, Mutationstabellen, Fallback-Probe, §6.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g); `SPEC-401` Nr. 3 b) und Nr. 4 a) bis h),
  `SPEC-123` (Auswahl eines Prozessschritts), `SPEC-456` Nr. 5 a), `SPEC-454` Nr. 11, `SPEC-457` Nr. 5 c),
  `SPEC-386` Nr. 6, `SPEC-542` Anm. 10 Nr. 1, Nr. 6 und Nr. 7.
- [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4,
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md);
  [CO-008](../plan/carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-47.
- `AGENTS.md` §3.7, §3.8, §6; `v7.0.0` · `regelwerk/modul-11-verification.md`.
- Belege des Implementers: Commit-Texte, Mutationstabelle in §3, Gate-Nachweis unter `.harness/state/`.

## Laufbelege

Selbst gefahren, nicht aus dem Bericht des Implementers übernommen:

- **Gate-Nachweis.** `.harness/state/gates-passed.head` nennt `096865b4f`. `tools/harness/working-tree-hash.sh` in
  einer Wegwerfkopie genau dieses Commits ergibt `80ea8dc9…4e64`, gleich `gates-passed.diffsha`.
- **`make stempel-check`** ohne Docker unter `MemoryMax=3G`: Exit 0, „Selbstprobe und Stempel gueltig“, 47 von 49
  Einheiten übernommen, Stichprobe PASS. Keine Integrations- oder Generator-Einheit ohne gültigen Stempel
  ([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)); `stempel.sh integration-hash` für
  `integration-blf-archive-postgresql-jdk21` ergibt den Hash des eingecheckten Stempels.
- **`make umzugsbilanz`** unter `MemoryMax=3G`: Exit 0, Basis `df13171f5`, Fälle 2954 → 2991, bilanzpflichtig 0,
  Befunde 0.
- **`make spec-abdeckung`** unter `MemoryMax=3G`: Exit 0, „0 Befunde“. Die erzeugte Matrix weicht in drei Zeilen von
  der eingecheckten ab (V-3); die Datei ist danach auf den eingecheckten Stand zurückgesetzt.
- **Mutationen** in einer Wegwerfkopie von `096865b4f` außerhalb des Repos (inzwischen entfernt), Lauf
  `:blf-process:test --tests '*ProcessStandwahlTest'` mit den gepinnten JDKs unter `MemoryMax=6G`, kein fremder
  Gates-, Integrations- oder E2E-Lauf, 14 GB verfügbar:

| Lauf | Änderung | Ergebnis |
|---|---|---|
| M1 (Tabelle: „Wegvergleich nach dem Rückgriff entfernt“) | zweite Prüfung `chosen.path != wahl.gelaufen` in `ProcessCommandStep.candidate` gestrichen | rot: allein „Fallback mit abweichendem Weg endet ohne Wirkung“, 19 von 20 grün |
| M2 (Tabelle: „Prüfung allein am N-Befehl“) | `affects(o.values, added) \|\|` in `ProcessStandwahl.choose` gestrichen | rot: allein „hinzugekommene Identitaet im O-Befehl waehlt O“ |

Keine E2E gefahren (`SPEC-542` Anm. 10 Nr. 6 b): E2E läuft je Slice einmal an der Closure).

## Nachgerechnet

**Kernfälle zu `processSelection`** (`ProcessStandwahlTest`), je Aufbau gegen `ProcessStandwahl.choose` und
`ProcessCommandStep.candidate`:

- „verschiedene Felder wirken mit N“: v2 von p3 ändert `role`, das N in `fieldDependencies` liest, also relevant;
  hinzugekommen ist `a3`, kein Befehl nennt sie; Weg gleich, Felder verschieden, also `FOREIGN_CHANGE` und N mit
  {p1, p3}. `EXECUTED`, N, Versionen 1 und 2. Stimmt mit `SPEC-401` Nr. 4 b), c) und `SPEC-123`.
- „Abweisung von N faellt auf O zurueck“: wie oben, p3 gesperrt; `prepare` N weist ab, Rückgriff, O geht den
  gelaufenen Weg, `prepare` O mit {p1}. `EXECUTED`, O, `OWN_ADVANTAGE_FALLBACK`. Stimmt mit d) und „Grund und Kandidat
  bezeichnen die bestätigte Auswahl“.
- „hinzugekommene Identitaet waehlt O und legt die Folgeinstanz an“: N nennt `a3` (Urheber p3, nicht im Auslöser),
  also `ADDED_IDENTITY`, O ohne `prepare` von N; Folgeinstanz mit Auslöser der gesperrten Version und Urhebern {p3}
  der Versionen nach dem Eltern-Auslöser; `followUpInstanceId` gesetzt. Stimmt mit c), f) und `SPEC-124`.
- „fehlende Herkunft der Ereignisversion“: `REJECTED`, `EVALUATION_ERROR`, `PROVENANCE_MISSING`, beide Versionen,
  ohne Kandidat, kein Ledger. Stimmt mit g) und `SPEC-123`.
- „das Beispiel endet in beiden Reihenfolgen ohne Zuweisung“: I1 (Ereignis v2 `vertrieb`, gelaufen auf `berichte`):
  N nennt `subject` = Identität von p2, hinzugekommen, also O; O endet bei `END` und weicht ab, R-47. I2: O = N,
  `prepare` mit {p2} weist ab, kein Rückgriff (Kandidat O), endgültig. Je Reihenfolge allein `prepare` {p2}.

**Fallback-Probe** (`ProzessStandwahlPostgresTest`, Aufbau in §3 Schritte 1 bis 6) gegen `SPEC-401` Nr. 4 c), d), h):
Der Vorlauf weist `own` die Rolle mit {P1} zu (P1 ohne Identität, keine Abweisung). Probelauf: O liest v_E
(`x_delegate` = D), N liest v_F (`own`), beide Weg `check` → `route` → `assign` am Stand `berichte`, gleich dem
gelaufenen. Die Fremdänderung schreibt `x_delegate`, das N im Befehlsfeld liest, also relevant; hinzugekommen ist
allein P1 ohne Identität, kein Befehl nennt sie: `FOREIGN_CHANGE`, N mit {P2, P1}. In
`AssignmentGate.checkedAssignment` steht `triggeredBy` vor `live`: `own` gehört zu P2, also
`OWN_ADVANTAGE_REJECTED`; ohne die Prüfung wäre N `NO_EFFECT` (h)). `prepare` schreibt nichts (`serialize` erst in
`apply`). Rückgriff auf O, Weg wie gelaufen, `prepare` O mit {P2} nimmt D an, `apply` weist D zu. Vergleichslauf:
O = N, D mit {P2}. Das Orakel „Unterschied der Stände gleich, allein `PROCESS_STEP_SELECTION` kommt hinzu“ folgt damit
aus der Spezifikation. Der Fall selbst hält dieses Orakel nicht (V-1).

## DoD Punkt für Punkt

| DoD-Punkt | Urteil | Beleg |
|---|---|---|
| LP 1: Entscheidung des Architects vor dem Code | erfüllt | `0795ce554` vor dem ersten Code-Commit `2f0e7ad4d`. Punkt 1 bestätigt [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 2 ohne neue ADR; Punkt 2 steht als R-47 in CO-008 mit Träger slice-544; Punkt 3 steht als Satz in `SPEC-457` Nr. 5 c) mit Zeile in der Historie. `StepInputs` unverändert im Signaturstand. |
| LP 2: Kandidaten, Wahl und Wirkung in `make test` | erfüllt | Fälle je Zelle der Tabelle in `ProcessStandwahlTest`, `ProcessStepEvaluationTest`, `AssignmentGateTest`, `ObjectProcessRelationCommandsTest`, `AuditProcessSelectionTest`, `AuditProcessSelectionSupplementTest`; Kernfälle oben nachgerechnet; M1 und M2 bestätigt. `processBasis` am Regelergebnis nach `SPEC-456` Nr. 5 a), `evaluate` ohne (BLR-SC-03). Bei schon vorhandener Folgeinstanz fehlt `followUpInstanceId`; `SPEC-123` nennt es allein bei der festgeschriebenen Folgeanlage. |
| LP 3: Sperrfolge und Beispiel am produktiven Weg | nicht erfüllt (V-1, V-2) | Sperrfolge: Der Schritt sperrt das Objekt vor der Instanz (`lockUnchanged` nach `choose`), `ProcessDispatch` den Rechtezähler `SHARED` vor der Instanz `EXCLUSIVE` (`SPEC-454` Nr. 11), je Weg ein Fall laut Mutationstabelle. Das Beispiel ist am produktiven `advance` gebaut und nachgerechnet; es läuft erst an der Closure. Die Fallback-Probe ist so gebaut, dass sie rot endet (V-1); „Tresorreferenzen“ hat keinen Gegenstand (V-2). |
| Zustands- und Satztabelle vor dem Code | erfüllt | `21141e6dc` nach `0795ce554` und vor `2f0e7ad4d`; jede Zeile mit Fall oder Grund, Sätze ohne Fall mit Träger. |
| Tags und Matrix | erfüllt, mit V-3 | Jeder neue Fall trägt `@spec`; `make spec-abdeckung` Exit 0 ohne Befund; Matrix in `096865b4f` nach dem Merge `becf13e39`. |
| E2E an der Closure | offen, Auslöser liegt vor | siehe Verdikt. |
| `make stempel-check` | erfüllt | Laufbelege. |
| `make gates` grün | erfüllt | Gate-Nachweis an `096865b4f` nachgerechnet. |
| Review | offen | Report des Code-Reviews entsteht parallel. |
| Doku-Update | erfüllt | `docs/user/regelpakete.md` „Stand eines Befehls bei `ObjectChanged.v2`“, KDoc in `ProcessCandidates.kt` und `AuditProcessSelection.kt`. |
| Closure-Notiz, Register, Risiken, Paarungen | offen | Closure. Risiko 4 und 5 aus §6 bekommen ihren Ausgang erst mit dem E2E-Lauf. |

**Plan-Kopf gegen Diff:** Bezug, Welle und Verantwortlich stimmen. Geändert ist allein `SPEC-457` Nr. 5 c), in
„Berührte Spec-Stellen“ genannt. **Datei-Tabelle §3 gegen gebauten Stand:** „Gebauter Stand“ führt jede gebaute
Datei; `ProcessStepAudit.kt` (Plan) blieb unverändert, das Ereignis baut `ProcessCommandStep.kt`. Der Satz
„`ProcessInstances.kt` … blieben unverändert“ trifft nicht zu: `ProcessDecisionBasis` zog von dort nach `blf-api`
(V-4).
**DoD gegen „Ausdrücklich NICHT“ und Grenzen:** LP 3 sagt Tresorreferenzen zu, §3 benennt sie als Grenze ohne
Träger (V-2). Die übrigen Ausschlüsse (e), K-1, K-2, Eigenänderungen, `result`, Relationspfade) sagt keine DoD-Zeile
zu.

**Mutationstabelle der Fallback-Probe:** Die vier Zeilen sind nur benannt. Jede hat schon einen gesehenen Fall in
`make test`: Rückgriff entfernt und Rückgriff ohne Grund in `ProcessStandwahlTest` (Tabelle „gesehen“), Prüfung nach
der bestehenden Zuweisung im Fall „h) vor der Rückgabe ohne Wirkung“ von `AssignmentGateTest` über
`checkedAssignment`, das `prepare` und `execute` teilen, Schreiben beim Vorbereiten in „abgewiesene Vorbereitung
schreibt nichts …“. Die Probe fügt die Bindung an PostgreSQL hinzu, und ihre Aussagen `selections == [EXECUTED]` und
`fallback` belegen am Lauf, dass der Rückgriff stattfand. Urteil: An der Closure genügt der grüne E2E-Lauf nach
Behebung von V-1; eigene Mutationsläufe der Probe sind nicht nachzuholen.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | HIGH | `Commit` führt `fallback` als Konstruktorfeld, der Vergleich übernimmt allein `selections` aus der Probe: Bei wirksamem Rückgriff ist `alone.fallback` falsch und `probe.fallback` wahr, also ist `assertEquals` rot; ohne Rückgriff ist die Zeile danach rot. Der Fall lief nie. | `SPEC-401` Nr. 4 h) letzter Satz; DoD LP 3 | `ProzessStandwahlPostgresTest.kt` · `assertEquals(alone.copy(selections = probe.selections), probe)` | ja — `make e2e-embedded` an der Closure | Orakel vergleicht ein Feld, das sich laut Fall unterscheiden muss |
| V-2 | MEDIUM | LP 3 sagt den Vergleich „bei … Tresorreferenzen“ zu; kein gebauter Befehl mit `prepare` und `apply` schreibt Attributwerte (`ASSIGN_ROLE`, `END_ASSIGNMENT`, Relationen), Objektbefehle haben keinen Handler (slice-528). §3 nennt das als Grenze ohne Träger und begründet es mit der Komposition statt mit der Befehlsmenge. Gegenstandsfrage, im Code dieses Slice nicht behebbar. | DoD gegen Grenzen (`AGENTS.md`, Regel seit slice-113); `SPEC-401` Nr. 4 h) | slice-543 §2 LP 3, §3 „Grenze: Tresorreferenzen“ | nein — Plan | DoD sagt zu, was eine Grenze ohne Träger ausschließt |
| V-3 | LOW | Die eingecheckte Matrix nennt alle drei Integrationseinheiten „nicht bewertet — Eingangshash weicht ab“; mit den Stempeln desselben Commits erzeugt `make spec-abdeckung` „Einheit PASS“. Die Matrix entstand vor dem Lauf von `make integration-test`. | [ADR-0115](../plan/adr/0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md); DoD „Tags“ | `docs/developer/spec-abdeckung.md` · Tabelle „Integrationseinheit“ | ja — `make spec-abdeckung`, Diff gegen den Commit | Abgeleitetes Artefakt vor seinem Eingang erzeugt |
| V-4 | LOW | CO-008 R-47 nennt als Stelle `ProcessKernel.kt`; Zwischenausgang und KDoc mit R-47 stehen in `ProcessCommandStep.kt`. §3 sagt, `ProcessInstances.kt` blieb unverändert; der Diff entfernt dort `ProcessDecisionBasis`. | `AGENTS.md` §3.7 (Zustandsfelder); Plan §3 | `CO-008-gebaute-abweichungen-des-durchstichs.md` Zeile R-47; slice-543 §3 „blieben unverändert“ | ja — `git diff --stat df13171f5..096865b4f` | Plan- und Carveout-Text nach Umbau nicht nachgezogen |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `ProcessStandwahl.kt`: Sperre vor Versionslesung, O/N, Relevanz, hinzugekommene Identität, g) | geprüft, ohne Befund |
| `ProcessCommandStep.kt`: R-47 vor und nach dem Rückgriff, Rückgriff allein bei N und `OWN_ADVANTAGE_REJECTED`, Auswahl-Ereignis, Folgeinstanz | geprüft, ohne Befund |
| `AssignmentGate.kt`: `prepare` ohne Schreiben, Eigenvorteil vor `NO_EFFECT`, `assignmentRevision` in `apply` | geprüft, ohne Befund |
| `ProcessDispatch.kt`: Rechtezähler vor Instanzsperre in Übernahme, Abschluss, Wiederherstellung | geprüft, ohne Befund |
| `SPEC-457` Nr. 5 c), Historie, `docs/user/regelpakete.md` | geprüft, ohne Befund |
| Beispiel aus §1 am produktiven Weg (`ProzessStandwahlPostgresTest`, erster Fall): Aufbau und Erwartung | nachgerechnet, ohne Befund; Lauf offen |
| Integrationsvektor `processSelection` | Stempel gültig, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 1 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Orakel vergleicht ein Feld, das sich laut Fall unterscheiden muss · DoD sagt zu,
was eine Grenze ohne Träger ausschließt · Abgeleitetes Artefakt vor seinem Eingang erzeugt · Plan- und Carveout-Text
nach Umbau nicht nachgezogen

## Verdikt

**Merge-blockierend:** ja. V-1 macht den Pflichtlauf der Closure rot und ist im Slice behebbar. V-2 geht an Planner
bzw. Architect: entweder LP 3 auf Zählerstand und Wirkungs-Audit beschränken und „Tresorreferenzen“ mit Träger
benennen (der Slice, der Objektbefehle an `prepare` und `apply` bindet), oder einen Befehl mit Attributschreibung in
die Probe nehmen, den es im gebauten Stand nicht gibt. V-3 und V-4 sind Nachzug im Slice.

**E2E an der Closure: ja.** Der Diff ändert Dateien unter `referenzanwendung/` (`Basiskomposition.kt`,
`ProzessRechteFixture.kt`, `ProzessStandwahlPostgresTest.kt`), Auslöser nach `SPEC-542` Anm. 10 Nr. 7. Die Closure
fährt nach Behebung von V-1 und nach dem letzten Merge von `main` jedes bestehende E2E-Target einmal und nacheinander:
`make e2e-embedded` und `make keycloak-e2e-embedded`
([ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)); Exit und Commit in §7.

**Übergabe:** Findings an Implementer (V-1, V-3, V-4) und Planner (V-2); die Klassen gehen in §7 und von dort ins
Beobachtungs-Register.
