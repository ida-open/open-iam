# Verifikation für Slice 381 vom 2026-12-18

**Gegenstand:** `d6416f158` auf Zweig `slice-381`, Diff `main...slice-381` (Basis `9e0ce1242`, `git merge-base HEAD
main`). Das Code-Review `2026-12-18-slice-381-code.md` ist weder gelesen noch geprüft.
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

## Prüfgrundlage

- slice-381 §1 bis §8 am Stand `d6416f158`: Ziel, „Ausdrücklich NICHT“, DoD, Datei-Tabelle, Abgleich mit dem
  Ist-Stand, Zustandsraum, Mutationen und ihr Ergebnis, Merge von `main`, §6.
- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und „Boundary (Hintergrundverarbeitung)“;
  `SPEC-309` Nr. 3 (Reihenfolge, h)), `SPEC-348` Nr. 4 bis Nr. 7, `SPEC-386` Nr. 2 und Nr. 3.
- [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md),
  [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a) und b),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md); `AGENTS.md` §3.7, §3.8, §4, §6;
  `v7.0.0` · `regelwerk/modul-11-verification.md`.
- Hauptquelltext `RecordPrincipalIdentity.belongsTo` und `PrincipalMembership.people` (vom Diff unverändert).

## Laufbelege

Selbst gefahren, nicht aus dem Plan übernommen:

- **Gate-Nachweis.** `.harness/state/gates-passed.head` nennt `d6416f158`; `tools/harness/working-tree-hash.sh` im
  sauberen Arbeitsbaum von `d6416f158` ergibt `3183e0e3…d5f4`, gleich `gates-passed.diffsha`. `make gates` deckt diesen
  Stand.
- **`make stempel-check`** (3 GB) Exit 0, „Selbstprobe und Stempel gueltig“. Keine Zeile nennt eine Integrations- oder
  Generator-Einheit ohne gültigen Stempel ([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- **`make umzugsbilanz`** (3 GB) Exit 0: Basis `9e0ce1242`, Fälle 3036 → 3039, bilanzpflichtig 0, Befunde 0. Die drei
  neuen sind die zwei Fälle von `TriggeringPeopleTest` und der Fall in `ProzessRechtePostgresTest`.
- **`make spec-abdeckung`** (3 GB) Exit 0, „0 Befunde“; die erzeugte Matrix ist gleich der eingecheckten, der
  Arbeitsbaum bleibt sauber.
- **Mutationen** in einer Wegwerfkopie aus `git archive d6416f158`, enger Lauf `:open-iam-identity:test --tests
  TriggeringPeopleTest`, JDK 21, offline, `MemoryMax=6G`, vorher 11 GB verfügbar und ein `make gates` eines anderen
  Arbeitsbaums:
  - Kontrolle unmutiert: 2 Fälle, 0 rot.
  - G2 (Personen des Urhebers allein aus `personId` und Person von `identityId`): beide Fälle rot; Matrix allein
    `OTHER × SAME` falsch, Glieder allein „Zeile ohne Identität“ falsch. Das bestätigt die Zeile G2 in §3.
  - M8, nicht im Plan (Kennungen statt Personen: `identityId` in {`personId`, `identityId`, Identität bzw.
    `formerPersonId` der heutigen Zeile}): beide Fälle rot; `OTHER × SAME` und Glied `identityId` falsch, weil die
    Dienstidentität nicht die Kennung der Person trägt.
  - Die Kopie ist entfernt.

## Nachgerechnet

Aufruf wie die Schranke: `belongsTo(tx, m, actor, T, previousPersonId = null)`. Seite der Identität nach `SPEC-348`
Nr. 6: {heutige Person von `T`} = {`T`} (Art `PERSON`). Personen des Urhebers nach Nr. 5: {`actor.personId`, heutige
Person von `actor.identityId`, Person der heutigen Zeile des Principals im Mandanten `m`}. Jede Zelle legt `T`, den
Urheber-Principal und die Zuordnung neu an; frühere Zellen wirken nicht hinein.

| Zelle | Zustand nach dem Aufbau | Personen des Urhebers | Orakel nach `SPEC-309` Nr. 3 h) | Fall |
|---|---|---|---|---|
| `SAME × SAME` | `E = T`; Zeile in `t-1` auf Dienstidentität `S` mit `identity_responsible` → `T` | {`T`} | gehört dazu | `true` |
| `SAME × OTHER` | Zeile auf Person `X` | {`T`, `X`} | gehört dazu | `true` |
| `SAME × NONE` | keine Zeile | {`T`} | gehört dazu | `true` |
| `SAME × LINK_IN_T2` | Aufruf `t-1`; Zeile nur in `t-2` auf eine Identität mit Kennung `T` | {`T`} (Zeile in `t-1` nicht gefunden) | gehört dazu | `true` |
| `SAME × LINK_IN_T1` | `T` in `t-2`, Aufruf `t-2`; Zeile nur in `t-1` | {`T`} | gehört dazu | `true` |
| `OTHER × SAME` | `E ≠ T`; Zeile auf `S` → `T` | {`E`, `T`} | gehört dazu („heute“) | `true` |
| `OTHER × OTHER` | Zeile auf `X` | {`E`, `X`} | nicht | `false` |
| `OTHER × NONE` | keine Zeile | {`E`} | nicht | `false` |
| `OTHER × LINK_IN_T2` | Zeile nur in `t-2` | {`E`} | nicht (`SPEC-348` Nr. 7: liest den Mandanten des Aufrufs) | `false` |
| `OTHER × LINK_IN_T1` | Zeile nur in `t-1`, Aufruf `t-2` | {`E`} | nicht | `false` |

Glieder-Fall: `personId` = {`T`, Person von `S'` = `other`} → ja; `identityId` = {`other`, Person von `S''` = `T`} →
ja; „Zeile ohne Identität“ = {`other`, `person_id` der Zeile = `T`} → ja (`SPEC-348` Nr. 5, Klammer); „keines“
(Principal ohne Zeile, {`other`}) → nein. Jede Erwartung folgt aus der Spec, nicht aus dem Code; der Vergleich der
ganzen Tabelle macht jede abweichende Zelle sichtbar.

**Durchstich-Fall** (nicht gefahren, E2E an der Closure). `operator` ist `own` zugeordnet und legt `other` in
`berichte` an; das Auslösen hält `ActorRecord(identityId = own, personId = own)` fest. `relinkOperator(other)` setzt die
Zeile auf `other` und erhöht den Zähler der Zuordnungen (`SPEC-346` Nr. 10). Im Schritt sind die Personen des Urhebers
{`own`, `other`}, die Person der Identität `other` → h) weist mit `OWN_ADVANTAGE_REJECTED` ab; Zuweisung, Relation,
Ereignis, Meldung und `assignmentRevision` entstehen nicht (`SPEC-309` Nr. 3, Absatz nach j)). Die Orakel stimmen mit
der Spec und mit der Form des bestehenden Falls „der eigenen nicht“ (`Audit("REJECTED", "OWN_ADVANTAGE_REJECTED",
"CREATE")`, `FAILED` nach einem Versuch). Grenze siehe F-2.

## DoD Punkt für Punkt

| DoD-Punkt | Urteil | Beleg |
|---|---|---|
| 1 Fälle zu `belongsTo`, Zustandsraum, Mutationen G1, G2, fester Mandant | erfüllt | 2 × 5 Zellen (Spalte „anderer Mandant“ in beiden Richtungen, Obermenge der DoD) und Glieder-Fall; Rechnung oben; G1, G2, M4, M5 in §3 rot, G2 hier nachgefahren; Unterschied der Rotfärbung bei M4/M5 (`ScopeViolation` statt falscher Antwort) in §3 genannt |
| 2 Fall im PostgreSQL-Durchstich | erfüllt (Code), Lauf offen | Aufbau in `ProzessRechteFixture` ohne eigene Datenbank; Orakel gegen Spec stimmen; Lauf an der Closure |
| Tags, `make spec-abdeckung`, Matrix mit Commit | erfüllt am Stand `d6416f158` | `@spec` an allen drei Fällen; Exit 0, 0 Befunde, Matrix unverändert; nach dem nötigen Merge neu (F-3) |
| `make gates` grün | belegt | Nachweis = `d6416f158`, Hash gleich |
| `make stempel-check` | erfüllt | Exit 0, keine Integrations- oder Generator-Einheit ohne gültigen Stempel |
| E2E bei Auslöser nach `SPEC-542` Anm. 10 Nr. 7 | ja, an der Closure | Diff ändert `referenzanwendung/src/durchstich/` |
| Review | entsteht parallel | — |
| Doku-Update | erfüllt | kein öffentlicher Vertrag berührt; `harness/sensors/durchstich.md` nach `AGENTS.md` §4 nachgezogen |
| Closure-Notiz, Register, Risiken, Wellen-Paarungen | offen | Closure; Risiko §6 (Dauer) misst der E2E-Lauf |

Abgleich der DoD mit „Ausdrücklich NICHT“ und den Grenzen von slice-323, slice-355 und slice-543: Keine Zeile sagt die
Person der Identität beim Auslösen (`previousPersonId`), den Antragsweg `REQUEST` oder eine Änderung von `belongsTo`
zu; der Diff ändert keinen Hauptquelltext. Plan-Kopf und Datei-Tabelle gegen `git diff --stat main...slice-381`: jede
geänderte Datei hat ihre Zeile; zum Kopf F-1.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | LOW | Der Kopf nennt `SPEC-348` Nr. 6 und Nr. 11; die Fälle tragen `SPEC-348` Nr. 5, Nr. 6 und Nr. 7, keiner Nr. 11. | `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Ziel-Form: Slice | Slice-Plan, Kopf · „SPEC-348 Nr. 6 und Nr. 11“ | ja — Tags in `TriggeringPeopleTest` | Kopf des Plans gegen Diff |
| F-2 | INFO | Der Durchstich-Fall unterscheidet h) nicht von der Rechteprüfung nach `SPEC-386` Nr. 3, die nach dem Wechsel `other` ebenfalls zu `P` zählt und mit demselben Code abweisen kann; §3 nennt das, den Glied-Wechsel halten die Unit-Fälle. | DoD §2 Punkt 2, `SPEC-309` Nr. 3 („Nach der Berechtigung“) | `ProzessRechtePostgresTest` · „OWN_ADVANTAGE_REJECTED“ | ja — G2 im E2E-Lauf | Orakel trennt zwei Abweisungswege mit gleichem Code nicht |
| F-3 | INFO | `main` ist seit der Basis 26 Commits weiter (Closure von slice-551) und ändert `docs/developer/spec-abdeckung.md` und Messdateien unter `stempel/`; die DoD verlangt die Matrix nach dem letzten Merge, `make gates` und `make stempel-check` laufen danach neu. | DoD §2 Tags; `AGENTS.md` §6 (Beleg mit Commit) | `git log 9e0ce1242..main` | ja — `git merge-base HEAD main` | Closure-Stand weicht von der Basis ab |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `TriggeringPeopleTest` gegen `SPEC-309` Nr. 3 h), `SPEC-348` Nr. 5 bis Nr. 7 | geprüft, ohne Befund |
| `IdentityWelt`: Vorgabe-Mandant unverändert, bestehende Aufrufer ohne neuen Parameter | geprüft, ohne Befund |
| `ProzessRechteFixture.relinkOperator`: Zeile und Zähler im selben Vorgang | geprüft, ohne Befund |
| `harness/sensors/durchstich.md` gegen den neuen Fall | geprüft, ohne Befund |
| Hauptquelltext | unverändert, geprüft |
| Stempel und Matrix am Stand `d6416f158` | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Kopf des Plans gegen Diff · Orakel trennt zwei Abweisungswege mit gleichem Code
nicht · Closure-Stand weicht von der Basis ab

## Verdikt

**Merge-blockierend:** nein. Beide Liefer-Punkte sind belegt, die Zellen stimmen gegen die Spec, G2 und eine eigene
Mutation sind rot, und `make gates` deckt `d6416f158`. F-3 erledigt die Closure mit dem Merge von `main`, neuen Stempeln
und neuer Matrix; F-1 kann die Closure-Notiz aufnehmen.

**E2E an der Closure:** ja — `make e2e-embedded` einmal auf dem Stand, der nach `main` geht (Auslöser:
`referenzanwendung/src/durchstich/`).

**Übergabe:** an den Planner zur Closure; die Finding-Klassen gehen in §7 und von dort ins Beobachtungs-Register.
