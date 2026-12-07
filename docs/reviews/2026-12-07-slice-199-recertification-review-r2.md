# Review-Report: slice-199, Nachschau zur Rezertifizierung — 2026-12-07

**Review-Art:** Code. Nachschau zu REC-F2 bis REC-F5.

**Gegenstand:** `slice-199`, Korrekturcommit `49df22dc`, Diff `ebf78e49..49df22dc` für die Rezertifizierungsfälle.
Der Erbstand `74c4df6a7` liegt auf `main`.

**Skill:** `.harness/skills/reviewer.md` @ Version 10.
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-07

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

- `slice-199` §1 und §3, [erstes Code-Review](2026-12-07-slice-199-recertification-review.md#findings).
- [SPEC-299, SPEC-312, SPEC-443 und SPEC-444](../../spec/specification.md), [AGENTS.md](../../AGENTS.md).
- [LH-FA-42](../../spec/lastenheft.md#lh-fa-42--rezertifizierung) und
  [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md).

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| REC-F4 | MEDIUM | Leere Zwischenseiten und wiederholte Cursor werden zurückgewiesen. Liefert ein Adapter immer dieselben Positionen mit jeweils neuem Cursor, akzeptiert `CampaignRun.items` jede Seite und liefert kein Prüfergebnis. | SPEC-299 Nr. 2 c) und d), Maintainability | [RecertificationContract.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/RecertificationContract.kt) · `cursors.add(next)` und `while (cursor != null)` | nein, `REPORT_STALLS` liefert eine leere Seite mit wiederholtem Cursor | Cursor-Schleife ohne Fortschrittsprüfung |
| REC-F6 | MEDIUM | `REC-SC-07` setzt bei derselben Identitätskennung den Zustand außer Kraft und danach wieder auf `ACTIVE`. Die öffentliche Fixture beschreibt `identity` nur als Anlegen einer Identität, sodass ein Anwender mit einer Einfügeoperation einen vertragskonformen Port an der Fixture scheitern lassen kann. | [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) Nr. 2–3 (`Proposed`), SPEC-299 Nr. 2 d) | [AccessFixture.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/AccessFixture.kt) · `Legt die Identität im Mandanten A an`, [CampaignCommandScenarios.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/CampaignCommandScenarios.kt) · `reviewer.person, assignable = false` | nein, das interne Double ersetzt den vorhandenen Eintrag | Fixture setzt nicht dokumentierte Ersetzung voraus |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| REC-F2 · Bedingung für erneutes `decide` | Das Double prüft die entscheidende Bedingung vor Rückgabe der Antwort. Der Fall hält Aktion und Inhalt gleich, weist den weiterhin berechtigten Principal mit inaktiver Identität ab und wiederholt bei aktiver Identität nach der Frist innerhalb der Mindestaufbewahrung. `REPLAY_SKIPS_CONDITION` ist der Gegenfall. |
| REC-F3 · Entzug der Rollenzuweisung | Behoben. Eine neue Kampagne derselben Rolle erfasst beide übrigen Zuweisungen und schließt die entzogene aus. `REVOKE_ONLY_BUMPS_ASSIGNMENT_VERSION` erreicht das alte Versionsorakel, scheitert jedoch am neuen Umfangsvergleich. |
| REC-F5 · Kampagne und Bericht für `recertification.approve` | Behoben. Eine Person mit alleiniger Zustimmungserlaubnis erhält die Kampagne über `get` und `ACCESS_DENIED` für `report`. Beide falschen Ergebnisse haben eigene Verletzungen im Katalog. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Cursor-Schleife ohne Fortschrittsprüfung ·
Fixture setzt nicht dokumentierte Ersetzung voraus.

## Verdikt

**Merge-blockierend:** ja. REC-F4 ist teilweise behoben, REC-F6 betrifft die öffentliche Fixture. REC-F1 aus dem
Erstreview bleibt offen. Die Form der ressourcengebundenen Berechtigung war nicht Teil dieses Korrekturcommits.

**Übergabe:** Lokal an den Implementer per Review-Report. Die Nachschau war statisch. Die Ausführung der
Gates und die DoD-Verifikation sind getrennte Nachweise.
