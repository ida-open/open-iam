# Review-Report: slice-202, Rollen-Neuberechnungsauftrag — 2026-12-07

**Review-Art:** Code.

**Gegenstand:** `slice-202`, Quellstand `c344768b`, Diff zum Teilstand `eb2f2135`.
Gesamter Slice-Diff gegen `c36e276d` auf `main` für den Lieferumfang und die bisherige Abdeckung.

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

- `slice-202` §1 und §3, [AGENTS.md](../../AGENTS.md) und
  [Nachschau zum Teilstand](2026-12-07-slice-202-checkpoint-review-r2.md).
- [Lesesicht aus slice-235](2026-12-07-slice-235-spec-review.md),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) und
  [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog).
- [SPEC-299, SPEC-308, SPEC-348, SPEC-402 und SPEC-531](../../spec/specification.md).
- [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) Nr. 1–3 und
  [ADR-0092](../plan/adr/0092-testkit-der-iam-ports-als-eigenes-modul.md).

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-6 | MEDIUM | Der Rollenfall reduziert die Urheber auf Aussteller, Principal und Identitätskennung. Das Double lässt die Person beider bekannten menschlichen Urheber weg und der Fall besteht, obwohl die `ActorRecord`s der Freigabe den Personenstand zum Handlungszeitpunkt tragen. | [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog), SPEC-348 Nr. 4–5, SPEC-402 Nr. 1–2 und 7 | [RoleRecalculationScenarios.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/RoleRecalculationScenarios.kt) · `Triple(it.issuer, it.principalId, it.identityId)`, [MemoryRoleRecalculation.kt](../../iam/testing/open-iam-testing/src/test/kotlin/io/github/pt9912/openiam/iam/testing/memory/MemoryRoleRecalculation.kt) · `val approver = ActorRecord`, [ChangeEngine.kt](../../iam/testing/open-iam-testing/src/test/kotlin/io/github/pt9912/openiam/iam/testing/memory/ChangeEngine.kt) · `private fun record` | nein, `MISSING_ACTOR` entfernt einen ganzen Eintrag statt seiner Person | Urheberorakel blendet Personenstand aus |
| F-7 | MEDIUM | Der positive Auftragstest verwendet eine zugewiesene Rolle, während die Metadatenkontrolle eine andere Rolle ohne Zuweisung ändert. Ein Adapter kann bei jeder freigegebenen Änderung einer wirksam zugewiesenen Rolle einen Auftrag schreiben und den Metadatenfall trotzdem bestehen. | [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) c), SPEC-308 Nr. 5 b), SPEC-299 Nr. 2 c) | [RoleRecalculationScenarios.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/RoleRecalculationScenarios.kt) · `role-job-control-renamed` | nein, `METADATA_JOB` erzeugt auch für eine nicht zugewiesene Kontrollrolle einen Auftrag | Negativkontrolle ändert eine zweite Voraussetzung |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Öffentliche IAM-Lesesicht | Geprüft, ohne Befund. Der Testkit-Typ enthält Rollenkennung und `CauseSet`. Die leere Ausgangsliste, gleiche Einträge nach zwei Freigaben und ein zweiter Leseaufruf unterscheiden fehlende, deduplizierte und beim Lesen entnommene Einträge. Der Mandant-B-Negativfall hält die Sicht auf A getrennt. |
| Aufruf von `ROLE_RECALCULATION` | Geprüft, ohne Befund im zugesagten Teilumfang. Der Fall ruft den Worker des Subjects auf. B bearbeitet den Auftrag von A nicht. In A ist eine Einheit fällig, der bearbeitete Auftrag verschwindet und der Wiederaufruf meldet keine Arbeit. Der Inhalt des Sollzustands, Wiederanlauf und Gruppen mit Rest bleiben Teil-Vermerke. |
| Gegenproben und Bestand | Geprüft, ohne weiteren Befund. Die elf neuen Defekte variieren Zeitpunkt, Jobbestand, Rollenkennung, Ursachen, Mandant, Verarbeitung oder Multiplizität. Der Katalog erwartet für jeden genau `ROL-SC-15`. Die bisherigen Audit-, Outbox-, Zeitsteuerungs- und Grant-Fälle bleiben gebunden. |
| Plan und Anwenderdokumentation | Geprüft, ohne weiteren Befund. Der Plan bindet den Fall an die Festlegung aus `slice-235`. Die Anwenderdokumentation nennt den Worker des Adapters, Rollenkennung, Ursachen, Mandantenbindung und je Auftrag einen Eintrag. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Urheberorakel blendet Personenstand aus ·
Negativkontrolle ändert eine zweite Voraussetzung.

## Verdikt

**Merge-blockierend:** ja. F-6 und F-7 betreffen Wirksamkeit und Reichweite der neuen Rollenauftrags-Orakel.

**Übergabe:** Lokal an den Implementer per Review-Report. Der Review war statisch.
Gate-Ausführung, Durchstiche und Verifikation sind getrennte Nachweise.
