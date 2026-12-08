# Review-Report: slice-205 — 2026-12-08 — R4

**Review-Art:** Code-Nachschau.
**Gegenstand:** `slice-205` · `a3038abb..d9826858`.
**Skill:** `.harness/skills/reviewer.md` @ Version 10.
**Modell:** Codex · **Datum:** 2026-12-08.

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

- `slice-205` §1 Q9, Verifier-Befund V-1, `AGENTS.md` §3.
- [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung), `SPEC-348` Nr. 5, 6 und 13,
  `SPEC-119` Nr. 3 e), `SPEC-483` Nr. 5.

---

## Nachschau

| Befund | Ergebnis | Beleg |
|---|---|---|
| V-1 | fachlich behoben | `Cast.member` erzeugt eine zweite, aktive PERSON-Identität mit eigener UUID und eigenem Principal. Der neue Auftrag führt diese UUID. Die fachlich erlaubte Wiederaufnahme zeigt `RECONCILING` und erhöht die Version um eins. Der gezielte Mutant `OWN_PERSON_LABEL_MATCH` behandelt gleiche Markierungen fälschlich als dieselbe Person. |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-7 | MEDIUM | Die öffentliche Fixture-Doku sagt zu, dass zwei Identitäten mit gleichem `person` derselben Person gehören. Der neue Aufruf baut zwei PERSON-Identitäten mit dieser Markierung und verlangt für die unabhängigen UUIDs eine erfolgreiche Entscheidung. Ein externer Adapter erhält für denselben Aufbau zwei widersprüchliche Beschreibungen. | SPEC-348 Nr. 5, `AGENTS.md` §3.7 | `AccessFixture.kt` · „zwei Identitäten mit gleichem“; `ProvisioningOrderContract.kt` · „`caller-unlinked`“ | nein · öffentliche Fixture-Dokumentation und Fallaufbau abgleichen | Kommentar sagt mehr als der Code |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Personenvergleich | Die Kontrolle mit derselben UUID über einen zweiten Principal bleibt abgewiesen. Die Kontrolle einer verantworteten Dienstidentität bleibt erhalten. Der neue Positivfall betrifft ausschließlich eine unabhängige PERSON-UUID. |
| Prüfpfad | Der Auftrag ist aktuell, in `QUARANTINED` und hat `RETRIES_EXHAUSTED`. Der Aufruf benutzt die erwartete Version, eine aktive PERSON-Identität und die Entscheidungsberechtigung. |
| Gegenproben | Der Label-Mutant hängt an der Personenentscheidung und erwartet genau `POR-SC-05`. Der Versionsmutant umfasst `POR-SC-04` und den neuen Versionsvergleich in `POR-SC-05`. |

**Ausführung:** Statische Nachschau im festen Review-Arbeitsbaum. `git diff --check a3038abb` endete erfolgreich.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Kommentar sagt mehr als der Code.

## Verdikt

**Merge-blockierend:** ja. F-7 betrifft den öffentlichen Auftrag zum Aufbau der neuen Gegenprobe.

**Übergabe:** F-7 an den Implementer. V-1 ist im Fallkörper und im Double fachlich umgesetzt.
