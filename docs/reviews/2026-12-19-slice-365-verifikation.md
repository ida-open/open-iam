# Verifikation für Slice 365 vom 2026-12-19

**Review-Art:** Verifikation, gegen DoD, Spec und Entscheidungen (`v7.0.0` · `regelwerk/modul-11-verification.md`).

**Gegenstand:** `4ff8019af` auf Zweig `slice-365` (Diff `8dde550b4..4ff8019af`, Basis gleich `main`, kein Merge von
`main` im Zweig). Der letzte Code-Commit ist `ef0eaa404`; danach ändern sich allein Plan, Spezifikation, Matrix,
Stempel und Review-Bericht. Die Nachschau-Befunde N-1 bis N-3 des Reviews (`6a6292dab`) sind mit `4ff8019af`
geschlossen und hier mitgeprüft.

**Rolle:** Verifier · **Modell:** Claude (claude-opus-5-5) · **Datum:** 2026-12-19.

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
> Stand des Laufs und darf ihn festhalten.

**Eingangs-Kontext:**

- slice-365 §1 bis §8 am Stand `4ff8019af`: Ziel, „Übernommen aus“, „Ausdrücklich NICHT“, DoD, Datei-Tabelle,
  Messung, Satztabelle, Matrix der Stände, zwei Mutationsläufe, Grenze und Festlegung G5, „Benannt statt gebaut“,
  Festlegungen G1 bis G4, §6.
- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) bis g) und m),
  [LH-FA-47](../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte) c).
- Spezifikation: `SPEC-383` (Tabelle, Nr. 1, Nr. 2 mit a) und b)), `SPEC-384` Nr. 1 bis 4, `SPEC-385` Nr. 1, 2 und 4,
  `SPEC-387` Nr. 9 b) (1) und (4), `SPEC-460` Nr. 3 a), b) und d), `SPEC-310` Nr. 1 und 2, `SPEC-312` Nr. 1,
  `SPEC-314` Nr. 8 e), `SPEC-337` Nr. 5, `SPEC-341` Nr. 10 b), `SPEC-344` (`IDN-E2E-053`), `SPEC-994` Nr. 4 und 11
  (`CNF-08`), `SPEC-542` Anm. 10 Nr. 7.
- [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a) und b),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md).
- Review [2026-12-19-slice-365-review.md](2026-12-19-slice-365-review.md) mit Nachschau; Träger slice-308, slice-461,
  slice-562 am Stand `4ff8019af`.
- `AGENTS.md` §3.7, §3.8, §6; `.claude/commands/implement-slice.md` (Kopf des Plans gegen den Diff).

---

## Laufbelege

| Lauf | Ort | Exit | Ergebnis |
|---|---|---|---|
| `make gates` (`systemd-run`, `MemoryMax=8G`) | Wegwerfkopie `4ff8019af` (eigener Arbeitsbaum und Zweig über `tools/repo/worktree-add.sh`, danach entfernt) | 0 | 47 von 49 stempelbaren Einheiten übernommen, Stichprobe `test-blf-api-jdk21` PASS; `stempel-check`: „Selbstprobe und Stempel gueltig“; Arbeitsbaum danach sauber, kein Stempel neu geschrieben |
| `make stempel-check` (in `make gates`) | dieselbe Kopie | 0 | keine Integrations- oder Generator-Einheit ohne gültigen Stempel |
| `make spec-abdeckung` | dieselbe Kopie, nach `make gates` | 0 | 2751 Fälle mit Kennung, 0 Befunde; erzeugte Matrix byte-gleich mit der committeten (`git status` sauber) |
| Grundlauf `:blf-policy:test` (JDK 21) | dieselbe Kopie, Test-Task des Wrappers auf `:blf-policy:test` umgestellt | Task grün | `test-blf-policy-jdk21 gelaufen PASS`; der Exit 1 des Wrappers kommt allein aus den nicht gefahrenen übrigen Einheiten |
| M1 bis M6 | dieselbe Kopie, je Mutation einzeln, danach mit `git checkout` zurückgenommen | siehe Mutationen | siehe Mutationen |

Der Arbeitsbaum musste neben dem Repo liegen (`worktree-add.sh` verlangt es), nicht unter dem Scratchpad; er ist
entfernt, der Zweig gelöscht. E2E-Targets sind nach `SPEC-542` Anm. 10 Nr. 1 nicht gefahren.

### Mutationen

Stichproben aus den 42 Mutationen von §3 auf dem Endstand (`ef0eaa404`, seither kein Kotlin-Commit) und je eine zu
F-1 und C44.

| ID | Stelle · Mutation | Roter Fall |
|---|---|---|
| M1 | `ModelPackageReader.ruleResource` · `resource.only("recordKind")` entfernt (Review F-1) | `ModelActionsTest` „Ressource einer Regel ueber Datensaetze nennt eine Art nach SPEC-383“ |
| M2 | `ModelRules.matchesResource` · Vergleich `resource.recordKind == rule.recordKind` entfernt | `ModelDecisionTest` „Regel ueber Datensaetze passt allein auf ihre Art“ |
| M3 | `RecordFields.read` · Wert außerhalb der Textform als fehlend (`return null`) | `ModelDecisionTest` „Bedingung liest fields der Anfrage und scheitert an fremder Textform“ |
| M4 | `ModelActions.resources` · `organisation.read` allein `O` (G2) | `ModelActionsTest` beide Fälle „jede Aktion passt allein zur …“ |
| M5 | `ModelCaseReader.kindAndType` · `RECORD` abgewiesen (C44) | `ModelActionsTest` (Anfrage), `ModelCaseRecordsTest` (5 Fälle) |
| M6 | `ModelCaseRecords.checkRequested` · Verstoß nicht gesetzt | `ModelCaseRecordsTest` „requestedRole steht nicht neben einem Zugriff“ |

Jede Mutation rot. Der Mutationsbeleg in §3 nennt `ef0eaa404`; dieser Commit liegt noch nicht auf `main` (V-4).

### Pflichtfall nachgerechnet: `IDN-E2E-053` (N-2)

Eingeschränkter Principal: Das Modell erlaubt `organisation.read` an zwei von drei Einheiten (`{ typeId }` der
Einheit) und an Identitäten, nicht an `TENANT`. `units` fragt je Einheit (`SPEC-341` Nr. 10 b)): zwei `ALLOW`, ein
`DENY`, mit `limit` 1 zwei Seiten, keine leere. `identitiesWithoutManager` fragt `T` (`SPEC-383`); keine Regel an
`TENANT` passt (`SPEC-385` Nr. 1), also `ACCESS_DENIED`. Eine Umsetzung, die je Identität fragt, bekäme fünf
`ALLOW` und liefert die Liste: der Fall wird rot. Mandantenweiter Principal: `identitiesWithoutManager` erlaubt, fünf
Identitäten; `units` fragt `O`, eine Regel an `TENANT` passt nicht, also keine Einheit. Eine Umsetzung, die `units`
mandantenweit fragt, liefert drei: rot. Aufbau und Orakel stimmen mit der Spezifikation; Restfrage V-3.

## Abgleich je DoD-Punkt

Die Kästchen setzt die Verifikation nicht.

| DoD-Punkt | Beleg | Ergebnis |
|---|---|---|
| Lesen: jede Aktion nach `SPEC-383` passend zur Ressource, `{ recordKind }`, `records` mit `fields` und `links`, je Aktion und Ressourcenart Fall und Gegenfall; sieben Listen mit Doppel und `LIST`-Wert; je Glied rote Mutation | 110 Aktionen in `ModelActions` gegen die Tabelle von `SPEC-383` maschinell abgeglichen, beide Richtungen gleich, Klasse je Aktion gleich (`O` 39, `O` mit `attributeId` 5, Relation 2, `T` 51, `R(art)` 12, Installation 1); `ModelActionsTest` je Aktion an jeder Ressource von Regel und Anfrage samt `record.read`; `ModelCaseSetsTest` je Liste einfach und doppelt mit Feldpfad, `LIST` in `attributes` und `proposed`; §3 42 Mutationen rot, Stichproben M1, M4 bis M6 rot | belegt |
| Auswertung: Regeln über Datensätze nach `SPEC-385`, Prüffälle mit `records` und `links` mit `ALLOW` und `DENY` über `checkCandidate`, C05 und C44 rot, je Glied mutiert | `matchesResource` mit Art; `ModelCaseRecordsTest` „Pruefaelle ueber Datensaetze ergeben ALLOW und DENY“ und „Pruefaelle lesen fields des Datensatzes“; G1-Auswertung mit `POLICY_UNAVAILABLE` (`SPEC-383` Nr. 2 b)); M2, M3, M5 rot | belegt; zwei G1-Zellen tragen slice-308 (unten) |
| Tags, `make spec-abdeckung` Exit 0, Matrix mit Commit nach letztem Merge von `main` | Exit 0, 0 Befunde, Matrix byte-gleich; kein Merge von `main` nötig (Basis gleich `main`); Tags der neuen Fälle gegen die Rümpfe gelesen, passend | belegt |
| `make gates` grün; E2E nach Auslöser | Exit 0 (Laufbelege). Kein Pfad des Diffs unter `referenzanwendung/`, im Rahmen nach `SPEC-513` Anm. 6 oder in den Skripten nach `SPEC-542` Anm. 10 Nr. 7 | belegt; **E2E an der Closure: nein** |
| Review mit Report | `2026-12-19-slice-365-review.md` mit Nachschau; F-1 bis F-5, S-1 bis S-3 und N-1 bis N-3 geschlossen (unten) | belegt |
| Doku-Update bei Änderung eines öffentlichen Vertrags | Das Format des Berechtigungsmodells, das `RuleCatalogPort.submit` annimmt, hat sich geändert; `docs/user/autorisierung-einrichten.md` ist unverändert | **offen** (V-2) |
| Closure-Notiz, Register, Risiken, Paarungen | Closure-Pflichten, noch nicht fällig | — |

Keine DoD-Zeile sagt zu, was „Ausdrücklich NICHT“ oder „Benannt statt gebaut“ ausschließt: Die DoD verlangt Prüffälle
mit `links`, nicht dass `links` entscheiden; die eingebauten Schritte (`reviewer`, `beneficiary` usw.) und die Frage der
Anwendungsfälle nennt sie nicht.

### Festlegungen des Slice gegen Lastenheft

| Commit | Stellen | Ergebnis |
|---|---|---|
| `9ce1b09dd` | `SPEC-383` Tabelle (`causes.*`, `organisation.*`), Nr. 2 a) und b); `SPEC-384` Nr. 2 d), Nr. 3, Nr. 4 a); `SPEC-385` Nr. 2; `SPEC-387` Nr. 9 b) (1); `SPEC-994` Nr. 4 | kein Widerspruch: Scheitern mit `POLICY_UNAVAILABLE` folgt [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) und g) (nicht auswertbar wird verweigert, auch nach gefundener Erlaubnis); Filter und Gegenstand bei `causes.*` halten m) und Deny-by-default; Konstanten in `RecordFields` gleich `SPEC-310` Nr. 1 und 2, `SPEC-312` Nr. 1 |
| `a41fe5dfa` | `SPEC-341` Nr. 10 b) (`units` je Einheit, `identitiesWithoutManager` mandantenweit), `SPEC-994` Nr. 11 `CNF-08` | kein Widerspruch zu [LH-FA-47](../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte) c) (Deny-by-default); `SPEC-337` Nr. 5 passt; Restfrage V-3 |
| `1b4b5428b`, `ea1b2abb1` | `SPEC-460` Nr. 3 d) (Form von `name`, `ENUM`-Literal) | kein Widerspruch; Form gleich `SPEC-253` Nr. 2 |
| `4ff8019af` | `SPEC-460` Nr. 3 d) mit `$id` nach a) und b); `IDN-E2E-053`; Umbruch `SPEC-994` Nr. 4 | N-1: d) widerspricht a) und b) nicht mehr; N-2: Fall unterscheidet beide Formen (nachgerechnet oben); N-3: Zeilenrest umbrochen |

Decken-Regel: Kein Spec-Diff nennt ADR, Slice, Welle oder Commit, auch die vier Historienzeilen nicht. Die
Spezifikation präzisiert, das Lastenheft ist unberührt.

### Träger der übergebenen Punkte

| Träger | Satz im Ziel bzw. in der DoD | Ergebnis |
|---|---|---|
| slice-308 | Kopf `SPEC-460 mit Nr. 3 d)`, `SPEC-253` Nr. 2, `SPEC-383` Nr. 2 a); §1 nennt die Enge von `IDENTIFIER` an beiden Stellen; DoD je Quelle ein angenommener und ein abgewiesener Fall mit Feldpfad, `$id` in Regel und Prozessdefinition angenommen und in einer Bedingung abgewiesen, `ENUM`-Literal, die zwei G1-Zellen (`resource.offerId` und `resource.relationTypeId` gleicher und anderer Wert, `ENUM`-Feld gegen Konstante außerhalb der Werteliste) und `resource.state` gegen `APPROVED`, je mit roter Mutation | konkret geführt |
| slice-461 | Kopf `SPEC-341` Nr. 10 b), `SPEC-344` (`IDN-E2E-053`), `SPEC-383`; Ziel nennt beide Lesungen; DoD `units` je Einheit mit Filter und Zählung, `identitiesWithoutManager` mandantenweit, `IDN-E2E-053` mit beiden Principals, rot unter „fragt je Identität“ und „`units` fragt mandantenweit“ | konkret geführt |
| slice-562 | Kopf `CNF-01` bis `CNF-08`; Ziel nennt Form nach `SPEC-994` Nr. 4 und Filter von `list`; DoD `CNF-08` mit Form, Filter, Zählung und Gegenstand der Vorlage | konkret geführt |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Der Kopf „Berührte Spec-Stellen“ nennt Stellen nicht, die der Diff ändert: `SPEC-994` Nr. 4 und Nr. 11 (`CNF-08`), `SPEC-460` Nr. 3 d), `SPEC-341` Nr. 10 b) und `SPEC-344` (`IDN-E2E-053`). Dazu nennt §3 in der Datei-Tabelle weder `spec/specification.md` noch die Pläne von slice-308, slice-461 und slice-562, die der Zweig ändert. Die Übergabe an die Träger ändert daran nichts: Die Stellen sind in diesem Zweig geändert. | `.claude/commands/implement-slice.md` (Kopf des Plans gegen den Diff, seit slice-093) | slice-365 Kopf · „`SPEC-385` Nr. 2 · `SPEC-387` Nr. 9 b) (1) und (4).“ | ja — `git diff 8dde550b4..4ff8019af -- spec/` | Kopf nennt geänderte Stelle nicht |
| V-2 | MEDIUM | DoD „Doku-Update bei Änderung eines öffentlichen Vertrags“ ist fällig und offen. Das Modell nimmt jetzt `{ recordKind }`, die ganze Aktionsmenge, `records` mit `fields` und `links` und `RECORD` in der Anfrage an. Es weist Doppel in sieben Listen ab, die es zuvor zusammenlegte oder nicht verglich. `autorisierung-einrichten.md` sagt dagegen weiter „Für `RECORD` legt dieser Absatz zu `resource` und `action` nichts fest“. Die Ressource `{ recordKind }`, die Textform von `fields` und die neuen Abweisungen fehlen. Wer einen Prüffall mit doppeltem `assignedTo` schreibt, bekommt `RULE_PACKAGE_REJECTED`, ohne dass die Doku es nennt. | DoD slice-365; [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) e) | `docs/user/autorisierung-einrichten.md` · „Für `RECORD` legt dieser Absatz zu `resource` und `action` nichts fest“ | nein | Doku hinter geändertem Vertrag |
| V-3 | MEDIUM (nicht blockierend) | `IDN-E2E-053` erwartet für „einen Principal ohne `organisation.read`“ `ACCESS_DENIED`, ohne die Liste zu nennen. Nach `SPEC-341` Nr. 10 b) filtert `units` je Einheit; wer an keiner Einheit lesen darf, bekommt eine leere Liste, wie im selben Fall der mandantenweite Principal („von `units` keine Einheit“) und nach `SPEC-314` Nr. 8 e) („Wer nichts lesen darf, erfährt nichts“). Ruft der Principal ohne Recht `units`, widersprechen sich Eingabe und Erwartung des Falls; ruft er `identitiesWithoutManager`, stimmt es. Die Klasse ist dieselbe wie N-1 der Nachschau. Abgedeckt ist sie jetzt für jede Stelle der Spezifikation, die `organisation.read` nennt (`SPEC-337` Nr. 5, `SPEC-341` Nr. 10 b) und Nr. 1-Tabelle, `SPEC-383`, `IDN-E2E-053`): Allein diese Zeile ist offen. | `SPEC-341` Nr. 10 b), `SPEC-314` Nr. 8 e) | `spec/specification.md` · „ein Principal ohne `organisation.read` bzw. ohne `identity.dormancy.read`“ | ja — ein Satz in `IDN-E2E-053`, gebaut unter slice-461 | Zwei Stellen derselben Festlegung ohne Abgleich |
| V-4 | INFO | Die Mutationsbelege in §3 nennen `09685593e` und `ef0eaa404`, beide noch nicht auf `main`. Geht der Zweig per Fast-Forward nach `main`, bleiben die Hashes. Wird er neu aufgesetzt, nennt die Closure nach `AGENTS.md` §6 den Vorgänger auf `main` und die geänderten Dateien. Zwischen `ef0eaa404` und `4ff8019af` ändert sich keine Kotlin-Datei, und M1 bis M6 bestätigen den Endstand. | `AGENTS.md` §6 (Beleg mit Commit) | slice-365 §3 · „Wegwerfkopie von Commit `ef0eaa404`“ | ja — `git branch --contains` nach dem Merge | Beleg mit Commit außerhalb von `main` |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `ModelActions` gegen Tabelle und Nr. 1 von `SPEC-383` | geprüft, ohne Befund; `tenant.manage` passt an keine Ressource eines Mandanten, `organisation.read` an `O` und `T`, `causes.*` `O` ohne Frage |
| `ModelPackageReader.ruleResource`, `actions`, `attributes`, `rulePath` gegen `SPEC-384` Nr. 1, 2 e), 3 und `SPEC-387` Nr. 9 b) (1), (4) | geprüft, ohne Befund; beide Zweige der Ressource mit `only`, Weg an `{ recordKind }` Verstoß am ersten Schritt |
| `ModelCaseReader`, `ModelCaseRecords`, `RecordFields` gegen `SPEC-384` Nr. 4 a), b), d), e) (2), (3), (5) | geprüft, ohne Befund; Verweise entfallen ohne Wert der gelesenen Menge, `reviewers` als Menge, `fields` je Art in Textform |
| `ModelEvaluation` gegen `SPEC-385` Nr. 1, 2, 4 und [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md) Nr. 2 und 3 | geprüft, ohne Befund; geschlossene Aktionsmenge, fail-closed bei fremder Textform, ein ungelesener Wert entscheidet nichts |
| Gleichlauf mit dem Änderungsvergleich (§1, §3 Messung) | geprüft, ohne Befund; `MutationCondition.kt` unverändert, der Wächter weist `records` mit `POLICY_UNAVAILABLE` ab |
| Mutationsbelege gegen Endstand | geprüft; kein Kotlin-Commit nach `ef0eaa404`, Stichproben rot (V-4 allein zum Hash) |
| Tags gegen Rumpf | gelesen in `ModelActionsTest`, `ModelCaseRecordsTest`, `ModelCaseSetsTest`, `ModelDecisionTest`; jede `@spec`-Stelle passt zum Fall, `make spec-abdeckung` ohne Befund |
| Stempel | allein aus Läufen: `make gates` übernimmt jeden, Stichprobe PASS, `stempel-check` gültig, kein Stempel nach dem Lauf geändert |
| E2E-Auslöser nach `SPEC-542` Anm. 10 Nr. 7 | geprüft, kein Auslöser im Diff |
| Review-Befunde F-1 bis F-5, S-1 bis S-3, N-1 bis N-3 | geschlossen; F-1 durch M1 bestätigt, N-2 nachgerechnet |
| DoD gegen „Ausdrücklich NICHT“, „Benannt statt gebaut“ und Grenzen von slice-343, slice-362, slice-364, slice-391 | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 0 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Kopf nennt geänderte Stelle nicht · Doku hinter geändertem Vertrag · Zwei Stellen
derselben Festlegung ohne Abgleich (wiederholt aus N-1) · Beleg mit Commit außerhalb von `main`

## Verdikt

**BESTÄTIGT.** Die drei Liefer-Punkte der DoD und der Gate-Lauf sind belegt. Code, Fälle und Mutationen folgen
Spezifikation und [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md), die Festlegungen widersprechen dem
Lastenheft nicht, und die Träger der übergebenen Punkte führen die Sätze konkret.

**Merge-blockierend:** nein. **Vor der Closure-Notiz zu erledigen:** V-1 (Kopf und Datei-Tabelle im Plan) und V-2
(Doku `autorisierung-einrichten.md`). V-3 klärt der Architect mit einem Satz in `IDN-E2E-053`, spätestens vor dem
Start von slice-461; die Klasse ist damit vollständig abgedeckt. V-4 hält die Closure fest.

**E2E an der Closure:** nein — kein Auslöser nach `SPEC-542` Anm. 10 Nr. 7 im Diff.

**Übergabe:** V-1, V-2 und V-4 an den Planner bzw. Implementer für Plan, Doku und §7; V-3 an den Architect. Die Klassen
gehen in die Closure §7.

---

## Zweitlesen nach der Verifikation

**Gegenstand:** `c1d7ef2e0` (V-3), `53ae22b9a` (V-2), `ccb5c7723` (Kopf, Datei-Tabelle, §7) und `665f7ce3b`
(Register), gelesen am Kopf `665f7ce3b`. Keiner dieser Commits ändert Kotlin oder Stempel; kein schwerer Lauf, allein
`make docs-check`.

### `c1d7ef2e0` — Folge ohne Leserecht in `IDN-E2E-053`

Ein Principal ohne `organisation.read` ruft `units` und `identitiesWithoutManager`, einer ohne
`identity.dormancy.read` `DormancyPort.list` für die ausgetretene Identität. Erwartet: `units` eine leere Seite ohne
`nextCursor`, die beiden anderen `ACCESS_DENIED` ohne Wirkung.

- `units` fragt je Einheit und nennt allein erlaubte (`SPEC-341` Nr. 10 b)); ohne jedes Recht bleibt die Seite leer,
  wie beim mandantenweiten Principal im selben Fall und nach `SPEC-314` Nr. 8 e).
- `identitiesWithoutManager` fragt `T` (`SPEC-383`); ohne Regel an `TENANT` `DENY`, also `ACCESS_DENIED`.
- `DormancyPort.list(identityId)` fragt `identity.dormancy.read` an einer Identität (`O`, `SPEC-340` Nr. 5); es ist
  keine gefilterte Liste über mehrere Gegenstände, `ACCESS_DENIED` folgt.
- Lastenheft: Deny-by-default nach [LH-FA-47](../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte)
  c) und [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) gehalten; kein Widerspruch.
- slice-461: Die DoD nennt den Principal ohne Leserecht mit beiden Folgen der Organisationslisten; die Erwartung für
  `DormancyPort.list` gehört zum Fall `IDN-E2E-053`, den die DoD als Ganzes nennt.

Ergebnis: V-3 geschlossen; die Klasse „Zwei Stellen derselben Festlegung ohne Abgleich“ ist für `organisation.read`
und die Listen des Falls abgedeckt.

### `53ae22b9a` — Nutzer-Doku `autorisierung-einrichten.md`

Satz für Satz gegen `SPEC-383` (Tabelle, Nr. 2 a) und b)), `SPEC-310` Nr. 1 und 2, `SPEC-312` Nr. 1, `SPEC-384`
Nr. 1, 3, 4 b), d), e) (2), (3), (5), `SPEC-385` Nr. 1 und 2, `SPEC-460` Nr. 3 und 5 und gegen den Code von
`4ff8019af`:

| Satz | Ergebnis |
|---|---|
| Ressource `{ recordKind }` mit drei Arten „und keinem weiteren Feld“ | stimmt (`only("recordKind")`, Fall zu F-1) |
| Aktion an einem Objekt „auch an seinen Attributen oder Beziehungen“ passt „zu jedem Typ“; Datensatz-Aktion „allein“ zu ihrer Art; mandantenweite „allein“ zu `TENANT` | stimmt (`ModelActions.fitsRule`) |
| `organisation.read` zu Typ und `TENANT`, `organisation.manage` „allein“ zu einem Typ | stimmt (G2) |
| Regel über Datensätze trifft „allein“ Datensätze ihrer Art | stimmt (`SPEC-385` Nr. 1) |
| Felder „allein“ der Art, Typen `UUID`, `TEXT`, `ENUM`; fremdes Feld weist ab | stimmt (`SPEC-383` Nr. 2 a), `SPEC-384` Nr. 3) |
| Wert außerhalb der Textform: `POLICY_UNAVAILABLE`, „auch wenn schon eine Erlaubnis zutraf“; fehlendes Feld ohne Wert | stimmt (`SPEC-383` Nr. 2 b), `SPEC-385` Nr. 2) |
| Grenzen: `offerId`, `relationTypeId` nicht lesbar; `kind`, `state` „allein mit sich selbst“; kein `ENUM`-Literal; Weg am ersten Schritt abgewiesen, `links` entscheiden nichts | beschreibt den gebauten Stand; die Spezifikation (`SPEC-460` Nr. 3 d)) ist weiter, Träger slice-308; als Grenze benannt, zulässig |
| Tabelle `fields` und `links` je Art mit Konstanten | stimmt mit `SPEC-383` Nr. 2, `SPEC-310` Nr. 1 und 2, `SPEC-312` Nr. 1 und `RecordFields` |
| `requestedTarget` „auf ein Objekt der Ausgangslage“ | stimmt mit `SPEC-384` Nr. 4 b); eine Identität ist ein Objekt des Typs `identity` |
| Abweisungen bei `RECORD` (`typeId`, `objectId`, `proposed`, `proposedRelations`, fehlendes `recordKind` oder `recordId`, `attributeId`, `relationTypeId`, `targetRef`), `recordKind` oder `recordId` bei anderer Art, `recordId` ohne Eintrag derselben Art | stimmt (`SPEC-384` Nr. 4 d), e) (2)) |
| Passung bei `RECORD` „allein“ für die Art; „Eine Aktion an einem Objekt passt bei jedem Typ“ | stimmt (`SPEC-384` Nr. 4 e) (3)) |
| `records`: fremdes Feld, `requestedRole` neben `requestedTarget`, `offerId`, `relationTypeId`, Verweis ohne Ziel; Datensatz mit Art und Kennung eines früheren | stimmt (`SPEC-384` Nr. 4 b), d), e) (5)) |
| Sieben Listen als Mengen mit Vergleichsfeldern, späteres Element im Feldpfad, `LIST`-Wert ausgenommen | stimmt (`SPEC-384` Nr. 4 e) (5), `ModelCaseSetsTest`) |

Ergebnis: V-2 geschlossen; kein Satz sagt mehr oder weniger zu als Spezifikation und Code.

### `ccb5c7723`, `665f7ce3b` — Kopf, §3, §7 und Register

Der Kopf nennt jetzt `SPEC-460` Nr. 3 d), `SPEC-994` Nr. 4 und 11, `SPEC-341` Nr. 10 b), `SPEC-344` und
[LH-FA-47](../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte) c); §3 führt Spezifikation,
Nutzer-Doku, die drei Pläne und beide Berichte: V-1 geschlossen. §7 ordnet jedem Befund aus Review und Verifikation
einen Ausgang zu, beide Risiken aus §6 tragen „entfallen“ mit Beleg, die Folge-Slices nennen den übernommenen Satz. Die
Zähler im Register stimmen für alle zwölf genannten Beobachtungen mit der Zahl der Dateien unter `evidence/`.

| ID | Kategorie | Befund | Pfad |
|---|---|---|---|
| Z-1 | LOW (nicht blockierend; **blockiert den Move nach `done/`, solange leer**) | Die Zeile „`make gates` auf dem Stand, der nach `main` geht“ nennt noch keinen Exit und keinen Commit; §5 verlangt `make gates` grün auf `main`. Vor dem Move trägt die Closure beides nach. | slice-365 §7 · „Exit und Commit stehen in der Zeile, die die Closure vor dem Merge hier nachträgt“ |
| Z-2 | INFO | Die Zeile zu V-3 sagt „sein Zweitlesen durch eine andere Rolle steht aus“; dieses Zweitlesen liegt jetzt vor. | slice-365 §7 · „sein Zweitlesen durch eine andere Rolle steht aus“ |

Kein blockierender Befund für den Merge. `make docs-check` am Kopf `665f7ce3b` mit diesem Abschnitt: Exit 0.
