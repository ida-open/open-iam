# Review-Report: Slice 480 — 2026-12-16

**Review-Art:** Code und Konfiguration gegen Slice-Plan, Entscheidungen und Konventionen.

**Gegenstand:** `slice-480`, Diff `46e468761..58e138e9b`.
Geprüfter Quell- und Spec-Commit `58e138e9b0a7e539a66a7d12e54702729819e1e4`.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 · <!-- d-check:ignore (Repo-spezifischer Skill-Pfad) -->
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-16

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

- `slice-480` §1 und §3, `slice-350` §4 sowie `AGENTS.md` §3, §4 und §6.
- [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-QA-34](../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung),
  `SPEC-256`, `SPEC-470`, `SPEC-441`, `SPEC-411`, `SPEC-222`, `SPEC-388`,
  `SPEC-537` bis `SPEC-539` und `SPEC-542` Anm. 10.
- `ARC-009`, `ARC-064`, `ARC-072`,
  [ADR-0028](../plan/adr/0028-persistenzschema-ableitung-der-schemadatei.md),
  [ADR-0038](../plan/adr/0038-postgresql-als-produkt-des-persistenzadapters.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) und
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md).
- Letzte Persistenz-Reviews zu `slice-338`, `slice-339`, `slice-340`, `slice-474`, `slice-478` und `slice-479`.
  Den Prüfumfang begrenzen die öffentlichen Adapterverträge sowie die jeweiligen Unit- und Integrationsquellen.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | LOW | Der Ausdruck „Long-Grenzen“ kann als Grenze des Long-Wertebereichs gelesen werden. Der Fall beobachtet die exakte Projektion der Grenzwerte des Audit-Gap um 2^53 und der Nanosekunden. | Maintainability · `AGENTS.md` §3.7 | `PostgresAuditChainStoreTest.kt` · „Die Audit-Gap-Schreibprojektion erhält Long-Grenzen und Nanosekunden“ sowie `slice-480` §3 „Audit-Gap mit Long-Grenzen und Subsekunden“ | ja, Sichtprüfung von Eingabe, Sollwert und Testname | Bezeichnung einer Fallgrenze unpräzise |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Relationsfund · `PostgresRelationStoreTest.kt` | Geprüft, ohne Befund. Der Fall bindet den Mandanten, die jeweilige Kennung und Limit 1 am vorhandenen `RecordSql`-Port. Er vergleicht den vollständigen Fachwert und beobachtet `null` für die leere Auswahl. |
| Historischer Relationskatalog und Tilgung | Geprüft, ohne Befund. Der vorgegebene Quellenindex führt über die reguläre Fehlerprojektion zur passenden Relation und dem fachlichen Fehlercode. Die Tilgung beobachtet Tabellenreihenfolge, die Mandantenkennung, die fallende Restgrenze und das Ergebnis als Summe. Die native Wirkung der PostgreSQL-Kataloge und -Sperren bleibt bei den vorhandenen Integrationsfällen. |
| Typisierte Satzschlüssel · `PostgresRecordLocksTest.kt` | Geprüft, ohne Befund. Der vorhandene Beobachter ordnet den beiden Darstellungen desselben Tags denselben Schlüssel zu. Die separat geänderten BOOLEAN- und DATE-Werte müssen verschiedene Schlüssel ergeben. Die Probe vergleicht den gebundenen Schlüssel und die festgelegte Sperrart. |
| Schema · `PostgresSchemaTest.kt` | Geprüft, ohne Befund. Der gültige zusammengesetzte Verweis erscheint vollständig im neutralen Schema. Optionale Primärschlüsselspalte, umgestellte Zielspalten und eine fehlende Quellspalte ergeben jeweils die erwartete fachliche Abweisung. Jede Variante liest die Modulressource über eine eigene Ableitung. |
| Historie und Urhebertext | Geprüft, ohne Befund. `PostgresRegisteredObjectStoreTest.kt` beobachtet Live-Markierung, serialisierte Historie, nachvollzogene Versionszuordnung und rückgelesenen `UndeterminedValue`. `PostgresRecalculationBlocksTest.kt` beobachtet dieselbe fachliche Rückgabe für JSONB und migrierten Text und hält den Fehler für unlesbaren Urheberinhalt fest. |
| Audit-Gap | Geprüft, F-1 am Wortlaut. Die JSON-Projektion erhält die Sequenzwerte 9.007.199.254.740.991 und 9.007.199.254.740.993 als Ganzzahlen sowie die beiden Zeitwerte mit einer Nanosekunde Abstand. Der KDoc bezeichnet die vorgegebenen Gap-Grenzen. Ein zusätzliches Orakel an Long.MIN oder Long.MAX wird vom geprüften Vertrag für diesen Fall nicht verlangt. |
| Policy-Lesesichten | Geprüft, ohne Befund. Der öffentliche View-Einstieg hält Transaktion und Scope. Der Installationsfall nutzt registrierte Typen, der Mandantenfall unbekannte Typen. Beide beobachten leeres Lesen, Paging sowie Relationszählung und -lesen je Richtung. Der Diff enthält keine neue JDBC-Testdoppelung. |
| Gate-Untergrenze | Geprüft, ohne Befund. Die Zeile in SPEC-539 stimmt bytegleich mit der Konfiguration überein. Ausschließlich der Persistenzwert steigt von 65 auf 70. Die dokumentierte Vorabmessung zählt 2.268 von 3.233 Unit-Zeilen. Sie ergibt 70 nach [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 und vier gedeckte Zeilen über der neuen Untergrenze. Das Modulziel bleibt 80 %. Keine neue Ausnahme. |
| Sensoren und Teststufen | Geprüft, ohne Befund. Sensorindex und Beschreibung ändern gemeinsam die Unit-Bindung. Alle sieben Unit-Klassen und ihre neuen Fälle führen keine zusätzlichen Matrix-Tags. Der Quell-Diff berührt keine E2E-Auslöser nach SPEC-542 Anm. 10 Nr. 7. Die native Stempelbindung am endgültigen Stand ist Gegenstand der Verifikation. |
| Quellumfang und Hard Rules | Geprüft, ohne Befund. Keine Produktquelle, DDL, Inline-Suppression oder zusätzliche Abhängigkeit im Diff. Die gemessenen Fälle nutzen vorhandene Unit-Schnittstellen. Verifikation der tatsächlichen Gegenproben und des Liefergates bleibt beim Rollenwechsel. |

## Summary

| Kategorie | Anzahl |
|---|---:|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Bezeichnung einer Fallgrenze unpräzise.

## Verdikt

**Merge-blockierend:** nein. F-1 betrifft die Bezeichnung des geprüften Randwerts. Assertion und Gate-Schwelle
haben die fachlich erwartete Wirkung. Der Source-Diff trägt das vereinbarte Test- und Sperrklinkenziel.

**Übergabe:** Der Verifier überprüft die native Stempelbindung, die Gegenproben und das Vollgate auf dem Lieferstand.
