# Verifikation für Slice 370 vom 2026-12-18

**Review-Art:** Verifikation (Modul 11) — gegen DoD, Plan und Spec, nicht gegen den Diff allein.

**Gegenstand:** `6bd41148f` auf Zweig `slice-370`, Diff `aadcce765..6bd41148f` (Basis ist `git merge-base HEAD main`,
gleich dem heutigen `main`). Das Code-Review `2026-12-18-slice-370-code.md` entstand parallel und ist weder gelesen noch
geprüft.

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

- slice-370 §1 bis §8 am Stand `6bd41148f`: Ziel, „Ausdrücklich NICHT“, DoD, Datei-Tabelle, Abgleich mit dem Ist-Stand,
  Zustandsraum, Mutationen samt Ergebnis, §4 Rückführung, §6.
- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) „Negative (eigene Vorteile)“; `SPEC-348` Nr. 5,
  `SPEC-338` Nr. 3, Nr. 4 und Nr. 5, `SPEC-339` Nr. 3 a), `SPEC-224` Nr. 1, `SPEC-341` Nr. 1 a), `SPEC-542` Anm. 10
  Nr. 7, `SPEC-513` Anm. 6 Nr. 3.
- [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a) und b),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md); `AGENTS.md` §3.7, §3.8, §6;
  `v7.0.0` · `regelwerk/modul-11-verification.md`.
- slice-322 als Herkunft (§6 Eintrag 3, „weiter offen“).

---

## Laufbelege

Selbst gefahren, nicht aus dem Plan übernommen:

- **Gate-Nachweis.** `.harness/state/gates-passed.head` nennt `2b9327f21`, nicht `6bd41148f`.
  `tools/harness/working-tree-hash.sh` in einer Wegwerfkopie (Klon) von `6bd41148f` ergibt `1a7c09a6…ba4ac5`, gleich
  `gates-passed.diffsha`. `make gates` lief also auf dem Inhalt von `6bd41148f` (Matrix, Stempel und KDoc-Nachtrag vor
  ihrem Commit); der Nachweis deckt diesen Stand.
- **`make stempel-check`** (3 GB) Exit 0, „Selbstprobe und Stempel gueltig“, 47 von 49 Einheiten übernommen,
  Stichprobe `test-open-iam-access-types-jdk25` und `test-open-iam-testing-jdk21` `PASS`. Keine Zeile nennt eine
  Integrations- oder Generator-Einheit ohne gültigen Stempel
  ([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- **`make umzugsbilanz`** (3 GB) Exit 0: Basis `aadcce765`, Fälle 2982 → 2983, bilanzpflichtig 0, Befunde 0.
- **`make spec-abdeckung`** (3 GB) Exit 0, „0 Befunde“, Stichprobe `test-blf-security-jdk21` und
  `test-open-iam-provisioning-jdk25` grün. Die erzeugte Matrix ist byte-gleich mit der eingecheckten; der Arbeitsbaum
  blieb sauber. Der Zweig steht auf dem heutigen `main` (Basis gleich `main`), die Matrix ist also nach dem letzten
  Stand von `main` erzeugt.
- **Mutationen** in einer Wegwerfkopie von `6bd41148f`, engster Lauf `:open-iam-identity:test --tests
  RecordIdentityDirectoryTest` (JDK 21, offline, 6 GB):
  - V1 (`members`, entspricht M4): Eine Quelle zählt nur, wenn `callerIdentity(P, EPOCH).active` wahr ist. Ergebnis
    12 Fälle, 1 rot — der neue Fall an Zeile 223 (`members`), Meldung `SECURITY_HOLD ==> expected: <[P, D]> but was:
    <[P]>`.
  - V2 (`personIds`, entspricht Z9): Das Ziel zählt nicht, wenn es `DELETED` ist. Ergebnis 12 Fälle, 1 rot — der neue
    Fall, Meldung `DELETED ==> expected: <[P]> but was: <[D]>`.

  Beide decken sich mit der Tabelle in §3. Zwischen `dd9754aa0` (Stand der Mutationen des Implementers) und
  `6bd41148f` ändert sich am Kotlin-Quelltext allein eine KDoc-Zeile des Tests; der Beleg des Implementers trägt.
- **E2E-Auslöser** nach `SPEC-542` Anm. 10 Nr. 7: Der Diff berührt `docs/developer/spec-abdeckung.md`, den Slice-Plan,
  `RecordIdentityDirectoryTest.kt` unter `iam/application/open-iam-identity/src/test/` und sechs Dateien unter
  `stempel/`. Keine liegt unter `referenzanwendung/`, im Rahmen nach `SPEC-513` Anm. 6 Nr. 3 oder unter den genannten
  Skripten; `src/test/` eines Moduls ist ausdrücklich kein Auslöser. **E2E an der Closure: nein.**

## DoD je Punkt

| DoD-Punkt | Urteil | Beleg |
|---|---|---|
| 1 Fall in `RecordIdentityDirectoryTest`: `personIds` liefert die Verantwortliche, `members` enthält die Dienstidentität, auch ohne Wirksamkeit; rot je Stelle | **erfüllt** | Fall „die Person einer Dienstidentität bleibt die Verantwortliche, auch ohne wirksame Verantwortung“. Nachgerechnet je Zeile: `SECURITY_HOLD`, `TEMPORARY_ABSENCE` (Zustand `DISABLED`) und `DELETED` sind nicht `ACTIVE`, also nach `SPEC-338` Nr. 3 nicht wirksam; „Austritt fällig“ mit `exit_date` 1969-12-31 in `UTC`, Frist ab 1970-01-01T00:00Z gleich `Instant.EPOCH`, dem Zeitpunkt von `assignee` (`SPEC-339` Nr. 3 a), Grenzwert genau getroffen); `DISABLED`/`LEFT` nicht wirksam; `ACTIVE` ohne Datum wirksam. Die Vorbedingung prüft je Zeile `assignee(D).responsibleEffective`. Die Erwartung `personIds(D) = [P]` und `members(P) = {P, D}` folgt `SPEC-348` Nr. 5 Satz 1 und 2. Zeilen `PLANNED` und „gelöscht“ ohne neuen Fall: nach `SPEC-338` Nr. 2/4 und Nr. 5 begründet, „gelöscht“ hält ein vorhandener Fall. Rot je Stelle: V1 und V2 oben; M1–M4 und Z1–Z10 im Plan. |
| 2 Tags `@spec`, `make spec-abdeckung` Exit 0 ohne Befund der Form, Matrix nach letztem `main` | **erfüllt** | Das KDoc des Falls trägt `@spec SPEC-348 Nr. 5` und `@spec SPEC-338 Nr. 3`; Matrix-Zeilen `SPEC-338` 4 → 5, `SPEC-348` 21 → 22; eigener Lauf byte-gleich, 0 Befunde. |
| 3 `make gates` grün | **erfüllt** | Der Nachweis deckt `6bd41148f` (Hash-Gleichheit oben). |
| 4 Review, Report unter `docs/reviews/` | offen | läuft parallel (Code-Review); nicht Gegenstand dieser Verifikation. |
| 5 Doku-Update bei öffentlichem Vertrag | **entfällt** | Kein öffentlicher Vertrag berührt: Hauptquelltext unverändert, Diff nur Test, Matrix, Plan und Stempel. |
| 6–9 Closure-Notiz, Register, Risiken, Wellen-Paarungen | offen | Closure-Pflichten; §7 ist vor der Closure leer, wie erwartet. |

**DoD gegen „Ausdrücklich NICHT“ und Vorgänger-Grenzen:** Liefer-Punkt 1 sagt den Fall im Verzeichnis zu, nicht den im
Durchstich, keine zweite `PERSON` und keine Befehle; das deckt sich mit den drei Ausschlüssen in §1. slice-322 hat den
Gegenstand mit Ausgang „weiter offen“ übergeben; die DoD sagt nichts zu, was dort als Grenze steht.

**Plan-Kopf und Datei-Tabelle gegen `git diff main...slice-370`:** Die zwei Zeilen der Datei-Tabelle
(`RecordIdentityDirectoryTest`, `docs/developer/spec-abdeckung.md`) sind im Diff; „Hauptcode ändert der Slice nicht“
trifft zu. Darüber hinaus enthält der Diff die sechs Stempel des Gate-Laufs (`test-open-iam-identity-*` und
`test-referenzanwendung-*`, deren Hülle das Modul enthält) und den Plan selbst. Die Rückführung nach §4 tritt nicht
ein: Der Abgleich in §3 (Befehlsweg allein über `personIds` und `presentPerson`/`members`) stimmt mit
`RecordIdentityDirectory` am Stand überein.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | INFO | Der Kopf nennt als berührte Spec-Stelle allein `SPEC-348` Nr. 5; der Fall taggt zusätzlich `SPEC-338` Nr. 3, und die Matrix zählt dort einen Fall mehr. | `AGENTS.md` §3.7 (Zustandsfeld nennt den Zustand) | slice-370 Kopf · „Berührte Spec-Stellen: SPEC-348 Nr. 5“ | ja — Kopf gegen Tags und Matrix-Diff | Plan-Kopf kürzer als Tags |
| F-2 | INFO | §5 verlangt „beide Mutationen sind rot“; §3 plant und belegt vier Mutationen M1–M4 und zehn Zeilen-Mutationen. | `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Closure- und Lerneintrag-Regeln | slice-370 §5 · „beide Mutationen sind rot“ | ja — §3 gegen §5 lesen | Closure-Trigger zählt anders als Plan |
| F-3 | INFO | Das Mutationsergebnis in §3 nennt `dd9754aa0`, einen Commit des Zweigs; er liegt auf `main` nur, wenn der Zweig ohne Rebase übernommen wird. | `AGENTS.md` §6 (Beleg mit Commit) | slice-370 §3 · „Wegwerfkopie aus `git archive` von `dd9754aa0`“ | ja — `git merge-base --is-ancestor dd9754aa0 main` nach dem Merge | Beleg-Commit nur auf dem Zweig |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Aufbau des Falls je Zeile gegen `SPEC-338` Nr. 3/5, `SPEC-339` Nr. 3 a), `SPEC-348` Nr. 5 | geprüft, ohne Befund |
| Vorbedingung `responsibleEffective` je Zeile | geprüft, ohne Befund |
| Grenze `responsibility.lost` (Zeile „nach Rückkehr“) und Träger slice-462 | geprüft, ohne Befund; slice-462 nennt die Rücknahme von `lost` beim Benennen |
| KDoc und Tags gegen den Fall (`AGENTS.md` §3.7) | geprüft, ohne Befund |
| Stempel (`AGENTS.md` §3.8) | geprüft, ohne Befund; `make stempel-check` grün |
| Matrix der Festlegungen | geprüft, ohne Befund; byte-gleich neu erzeugt |
| Umzug von Fällen | geprüft, ohne Befund |
| E2E-Auslöser | geprüft, keiner |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 3 |

**Finding-Klassen dieses Laufs:** Plan-Kopf kürzer als Tags · Closure-Trigger zählt anders als Plan · Beleg-Commit nur
auf dem Zweig

## Verdikt

**Merge-blockierend:** nein. Die Liefer-Punkte 1 bis 3 sind erfüllt und selbst belegt; die drei INFO-Befunde betreffen
den Plan-Text und die Merge-Form, nicht die Zusage. Offen bleiben die Closure-Pflichten (Review-Report, §7, Register,
Risiko-Ausgang). E2E an der Closure: nein.

**Übergabe:** an den Planner zur Closure; F-3 erledigt sich mit einem Fast-Forward-Merge von `slice-370` nach `main`.
