# Review-Report: slice-798 — Nachschau zum vorgezogenen S7 — 2026-12-30

**Review-Art:** Plan, Nachschau zu F-1, F-2 und angrenzenden Stellen.

**Gegenstand:** slice-798, §4 von slice-799, wave-004-kern und Drift-Log. Der korrigierte
Entwurf `8205e50d3571120402382e3ddd926f7106c36883` (Git-Blob des Patches) ließ sich auf
einer frischen Archivkopie von `3afd3c876` mit `git apply --check` und `git apply` anwenden.
Geprüft wurde auch die Differenz zur ersten Fassung `1f893bb7ec2c5ada6585ce746deaa8ed7c444b25`.

**Skill:** `.harness/skills/reviewer.md` @ 18 · **Modell:** GPT-6 (Codex, Reviewer) · **Datum:** 2026-12-30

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

- F-1 und F-2 des ersten Planreviews zum vorgezogenen S7. §2 bis §4 und §6 von slice-798,
  §4 von slice-799, Abgrenzung zu RC-2 von slice-568 und der Übergabe aus slice-797.
- [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation),
  [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme), ARC-002 und ARC-082, THR-001 und
  THR-048.
  SPEC-057 Anm. 7 und 8, SPEC-126, SPEC-299 Nr. 2 b) und c), SPEC-383 Nr. 3, SPEC-384 Nr. 1,
  SPEC-385 Nr. 7 sowie SPEC-440. Suchbegriffe umfassten `OBJECT_REFERENCED`, `memoryObjectPorts`,
  `object.update`, `object.delete`, `relation.create`, `protectedAttributes`, `onDenied` und `explicit`.
- [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md),
  [ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0117](../plan/adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md). `AGENTS.md` §§3 bis 6 und
  `harness/README.md`.

---

## Findings

| ID | Kategorie aus dem ersten Lauf | Ausgang | Nachschau |
|---|---|---|---|
| F-1 | MEDIUM | geschlossen | §2 und §3 A trennen das Fehlen beider Kennungen im Vertragsfall vom vollständigen Standardtext am Double. Der zusätzliche Unit-Fall prüft die Meldung in drei Ständen mit frischem Aufbau. Schon ein Zusatz wie `(2)` verletzt den Textvergleich. Separate Mutationen zu Typ und Anzahl sind vorgesehen. |
| F-2 | MEDIUM | geschlossen | §3 B verlangt alle fünf Principals. S2 prüft das erlaubte Attribut allein mit derselben Ausgangsversion. S5 verwendet zusätzliche Typen, prüft die Lesbarkeit der vorhandenen Endpunkte und verlangt eine erfolgreiche Relationsanlage sowie eine erfolgreiche Löschung. Ein Entzug der allgemeinen Rechte fällt damit auf. S6 trennt diese Wirkungen von den abgewiesenen Aufrufen. |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `docs/plan/planning/` | Geprüft, ohne weiteren Befund. In Welle, Drift-Log und §4 von slice-799 umfasst die Ausnahme auch den Unit-Fall am Double. Der zusätzliche Test bleibt auf einem der vier Pfade von A. Die Kern-Fixture, RC-2 und die spätere Übergabe für B behalten ihre Zuordnung. |
| `spec/` und `docs/plan/adr/` | Geprüft, ohne weiteren Befund. S7 legt für andere Adapter keinen wörtlichen Meldungstext fest. Der neue Unit-Fall trägt SPEC-126. Die gemeinsame Matrix wird nach der Übergabe aktualisiert. |
| `blf/testing/blf-testing/` und `blf/ports/blf-api/` | Geprüft, ohne Befund. `memoryObjectPorts(null)` erzeugt eine eigene Welt. `ObjectPortSupport.kt` bietet die Anlage der Objekte und Relationen an. `BlfException` verwendet standardmäßig `code.name`. |
| `referenzanwendung/` | Geprüft, ohne weiteren Befund. Die eigene Fixture erhält zusätzliche Typen und Rechte. Bei (1) und (5) liegt das verborgene Objekt von S4 außerhalb des vollständig lesbaren Typs. Die Orientierung an Q17 bleibt auf Identitäten und Leseregeln begrenzt. Das eindeutige Attribut aus Q18 ist `ProtectedValuesFixture.mail`. |
| `blf/core/blf-engine/` und `blf/core/blf-policy/` | Geprüft, ohne weiteren Befund. §6 benennt die offene Voraussetzung für S1 zutreffend. `ObjectComponent.readable` setzt kein `explicit`. Ohne dieses Merkmal, Eintrag in `protectedAttributes` oder Verbot lässt `ModelEvaluation.result` das Attribut zu. §4 verlangt den Nachweis des Schutzes vor B und bei fehlendem Zugang die Rückführung. |

## Summary

| Kategorie | Offen |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen. Beide Klassen des ersten Laufs sind im Plan abgearbeitet.

## Verdikt

**Merge-blockierend:** nein für den geprüften Planentwurf. Die Vorbedingung für S1 bleibt vor B zu klären.

**Übergabe:** Vor dem Anspruch bleiben der Beleg der Freigabe für den Parallelstart und der aktuelle
Abgleich der Zweige und Arbeitsbäume erforderlich. Diese statische Nachschau erteilt keine Baufreigabe.
Sie bewertet die vorgesehenen Prüfungen. Es liefen keine Builds, Gates oder Mutationen.
