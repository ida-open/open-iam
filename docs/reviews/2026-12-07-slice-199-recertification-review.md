# Review-Report: slice-199, Rezertifizierung und gemeinsame Fixture — 2026-12-07

**Review-Art:** Code.

**Gegenstand:** `slice-199`, Erbstand `74c4df6a7`, gezielte Nachschau des Bestands an `ebf78e49`.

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

- `slice-199` §1 und §3, [AGENTS.md](../../AGENTS.md) und [Review von slice-194](2026-12-04-slice-194-review.md).
- [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-42](../../spec/lastenheft.md#lh-fa-42--rezertifizierung) und
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf).
- [SPEC-299, SPEC-312 und SPEC-443](../../spec/specification.md), [ARC-079](../../spec/architecture.md#arc-079).
- [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md),
  [ADR-0092](../plan/adr/0092-testkit-der-iam-ports-als-eigenes-modul.md),
  [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) und
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a).

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| REC-F1 | HIGH | Die öffentliche Fixture vergibt `recertification.decide` mandantenweit und das Double prüft beim Anlegen nur Akteur und Aktion. Der Vertragsfall kann dadurch einen Adapter bestehen lassen, der die vorgeschlagene Kampagne und ihre Benennung bei der Autorisierung ignoriert. | [LH-FA-42](../../spec/lastenheft.md#lh-fa-42--rezertifizierung) a), SPEC-299 Nr. 2 d) (2) f), SPEC-312 Nr. 2 c) | [FixtureRights.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/FixtureRights.kt) · `fun allow(actor: Actor, action: String)`, [MemoryRecertifications.kt](../../iam/testing/open-iam-testing/src/test/kotlin/io/github/pt9912/openiam/iam/testing/memory/MemoryRecertifications.kt) · `world.allows(it, DECIDE)` | nein, der Bestand unterscheidet nur Akteure und Aktionen | Policy-Erlaubnis ohne Ressourcenbindung |
| REC-F2 | MEDIUM | Nach einer gespeicherten `decide`-Antwort prüft das Double beim identischen Aufruf allein die Aktionsberechtigung und kann bei inzwischen fehlender Identität das alte Ergebnis liefern. `REC-SC-07` prüft fehlende Permission und abgelaufene Frist einzeln, aber keinen Wegfall der weiterhin erforderlichen Bedingung für die entscheidende Handlung. | [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf), SPEC-443 Nr. 4, SPEC-348 Nr. 2 | [MemoryRecertifications.kt](../../iam/testing/open-iam-testing/src/test/kotlin/io/github/pt9912/openiam/iam/testing/memory/MemoryRecertifications.kt) · `return itemCommands.once(context, "decide"`, [CampaignCommandScenarios.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/CampaignCommandScenarios.kt) · `Wiederholung von decide nach deadline` | nein, die Wiederholungsfälle beobachten diese Bedingung nicht | Wiederholung ohne aktuelle entscheidende Bedingung |
| REC-F3 | MEDIUM | Nach `REVOKE` über eine Rollenzuweisung verlangt das Orakel nur eine Änderung ihrer Version. Eine Umsetzung kann Version und Position ändern und die Zuweisung aktiv lassen, obwohl der Teil-Vermerk allein den Grund der Beendigung ausnimmt. | [LH-FA-42](../../spec/lastenheft.md#lh-fa-42--rezertifizierung) b), SPEC-312 Nr. 3 b), SPEC-299 Nr. 2 c) | [DecideCampaignScenarios.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/DecideCampaignScenarios.kt) · `assignmentVersion(single.second) != revokedBefore`, [RecertificationContract.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/RecertificationContract.kt) · `nur ihre version wird gelesen` | nein, die vorhandene Verletzung lässt auch die Version unverändert | Versionsorakel ohne bestätigte Entzugswirkung |
| REC-F4 | MEDIUM | Liefert ein Adapter eine leere Seite mit einem fortbestehenden Cursor, endet die Schleife in `CampaignRun.items` nicht. `ReportScenarios` begrenzt nur die Zahl der gelesenen Positionen und läuft bei solchen leeren Seiten ebenfalls weiter, sodass der öffentliche Prüfaufruf kein Ergebnis liefert. | SPEC-299 Nr. 2 c) und d), Maintainability | [RecertificationContract.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/RecertificationContract.kt) · `while (cursor != null)`, [ReportScenarios.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/ReportScenarios.kt) · `seen.size <= POSITIONS` | nein, die Paging-Verletzungen stellen keine leere Folgeseite mit Cursor | Cursor-Schleife ohne Fortschrittsprüfung |
| REC-F5 | MEDIUM | Art und Umfang des Lesens mit `recertification.approve` sind in Nr. 6 und Nr. 9 bestimmt: Die Person darf die Kampagne über `get` lesen, der Bericht bleibt verwehrt. Das Double verwehrt beides und der Bericht führt die ausgelassene Unterscheidung weiter als offene Frage. | [LH-FA-42](../../spec/lastenheft.md#lh-fa-42--rezertifizierung), SPEC-312 Nr. 6 und 9, SPEC-299 Nr. 2 c) | [MemoryRecertifications.kt](../../iam/testing/open-iam-testing/src/test/kotlin/io/github/pt9912/openiam/iam/testing/memory/MemoryRecertifications.kt) · `listOf(READ, DECIDE, ESCALATION)`, [RecertificationContract.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/RecertificationContract.kt) · `ohne Leser mit recertification.approve` | nein, der Vertrag setzt für diese Rolle derzeit keinen get/report-Vergleich | Leseberechtigung mit konkretem Geltungsumfang fehlt |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `FixtureClock`, `MemoryAccessWorld` · Zeitgrenzen | geprüft, ohne Befund. Der Fall setzt die Uhr für Anlegen, Start und Entscheidung auf und an die Fristgrenzen. `reset` stellt `FIXED_NOW` wieder her. |
| `StartScenarios` und `DecideCampaignScenarios` · Snapshot, Positionsversion, Mandant und eigener Vorteil | geprüft, ohne weiteren Befund im beschriebenen Teilumfang. Die Fälle unterscheiden bereits beendete und vorgemerkte Zuweisungen, später entstandene Positionen, Identitäten derselben Person und Mandant B. |
| Referenzanwendung · Durchstichbindung | geprüft. `74c4df6a7` ändert ausschließlich Testkit-Quellen, von denen der Laufzeitpfad der Referenzanwendung nicht abhängt. Die Ausnahme nach [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) umfasst diese Kotlin-Dateien nicht. Die drei Durchstich-Läufe bleiben Closure-Nachweise. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 4 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Policy-Erlaubnis ohne Ressourcenbindung · Wiederholung ohne aktuelle entscheidende
Bedingung · Versionsorakel ohne bestätigte Entzugswirkung · Cursor-Schleife ohne Fortschrittsprüfung ·
Leseberechtigung mit konkretem Geltungsumfang fehlt.

## Verdikt

**Merge-blockierend:** ja. REC-F1 bis REC-F5 betreffen die weitere Freigabe und Closure des geerbten Stands.

**Übergabe:** Lokal an den Implementer per Review-Report. Der Review ist statisch und auf die Rezertifizierung und
ihre gemeinsamen Fixture-Mittel begrenzt. Ausführung der Gates und Verifikation sind getrennte Nachweise.
