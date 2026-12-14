# Review-Report: slice-426 — 2026-12-14

**Review-Art:** Unabhängige Nachschau des Code-Reviews gegen Plan, Entscheidungen und Hard Rules.

**Gegenstand:** slice-426, Diff `ac259f194..a987c67c4` auf `review-nachschau-slice-426`.
Erstbericht `2026-12-14-slice-426-review.md` auf `review-slice-426`.

**Skill:** `.harness/skills/reviewer.md` Version 12 · **Modell:** GPT-6 · **Datum:** 2026-12-14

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

- Slice-426 §1 und §3, Erstbericht F-1 bis F-8 und die Vergleichsfälle aus der Nacharbeit. Wave-011-testabdeckung
  §5 Regeln 3, 5–11, Vorbefunde aus slice-419, slice-422 und slice-424 sowie die Nachschau von slice-442.
- SPEC-220 Nr. 1 a) und Nr. 9 c), SPEC-222 Nr. 2 c), SPEC-256 Nr. 3, SPEC-349 Nr. 4, SPEC-402 Nr. 5,
  SPEC-411 Nr. 9, SPEC-441 Nr. 2, Nr. 4 c), Nr. 5, Nr. 7 und Nr. 9, SPEC-446 Nr. 3, SPEC-450 Nr. 10
  sowie SPEC-545 Anm. 12.
- Die Anforderungen an Werkzeugform, Belegarten und Stempel.
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md)
- AGENTS.md §§3–6, die Folgepläne slice-440 Nr. 4 und Nr. 6 und slice-448 sowie die Laufbelege aus dem
  Implementer-Arbeitsbaum, darunter `tag-reichweite.tsv` und die Vertragsberichte.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | MEDIUM | Die Signaturprobe behauptet weiterhin die exakte Zeit und Sequenzen der Signaturprojektion. Sie signiert und prüft mit demselben `PruefpunktBytes.of` und prüft die gespeicherten Felder per Gleichheit, sodass beispielsweise eine Rundung der Zeit allein in der gemeinsamen Byteprojektion beide Signaturpfade gleich verändert und den Fall grün lässt. | SPEC-222 Nr. 2 c), AGENTS.md §3.7, [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5–6 | `AuditPruefLesebildIntegrationTest.kt` · „exakte Zeit und Sequenzen der Signaturprojektion“ | nein, Freitext und beide Aufrufe von `PruefpunktBytes.of` gegen das unabhängige Feldorakel lesen | Tag nennt mehr, als der Fall prüft |
| N-2 | LOW | Das Relations-KDoc nennt die Ausnahme ohne die Beschränkung auf den geprüften Aufruf mit dem Altschema. Beim Verwaltungs-Realm nennt der Tag zutreffend die Laufzeitabweisung, doch das KDoc beider Fälle lässt die im Plan ausgewiesene Abweichung samt Trägernummer am Orakel aus. | AGENTS.md §3.7, wave-011-testabdeckung §5 Regel 7, Slice-426 §3 | `ObjektUndRelationsspeicherIntegrationTest.kt` · „Die erneute Einfügung derselben Relationskennung“ und `KeycloakIntegrationTest.kt` · „readState und apply weisen den Verwaltungs-Realm ohne Zielanfrage ab“ | nein, KDocs gegen die dokumentierten Abweichungen und Träger lesen | Abweichung im KDoc ohne Träger |

Die Klasse zu N-1 bleibt nach der Korrektur von F-3 in einem zweiten Tag desselben Falls sichtbar.
Der Vektortest `AuditCheckpointSignaturenIntegrationTest` verifiziert extern vorgegebene Signaturen und
prüft die Abweisung einer Änderung um eine Nanosekunde. Dort unterscheidet das Orakel eine abweichende
Byteprojektion.

### Ausgang der Erstbefunde

| ID | Ausgang am korrigierten Diff |
|---|---|
| F-1 | Die Zuordnung der Laufzeitabweisung ist korrigiert. SPEC-220 Nr. 9 c) schließt `master` als Ziel aus. Der Fall beobachtet Abweisung durch `readState` und `apply` sowie den unveränderten Anfragezähler. Die Abbildungsprüfung und der Fehlercode sind im Plan mit slice-440 Nr. 4 ausgewiesen. N-2 betrifft den Hinweis am Fall. |
| F-2 | Behoben. Der Vertragswrapper trägt keinen Gesamt-Tag zu SPEC-450 Nr. 10. Das KDoc nennt seine neun berichteten Fälle und die drei Teilfälle. Der JSON-Bericht bestätigt diese Menge je `ruleId` sowie je einen `teil`-Eintrag in TGT-CT-11, TGT-CT-12 und TGT-CT-14. Der nicht ausgeführte Katalogteil liegt bei slice-440 Nr. 6. |
| F-3 | Der numerische Reihenfolgen-Tag ist entfallen. `PERS-CT-16` prüft mit Schreibreihenfolge 10, 2, 3 und Leseerwartung 2, 3, 10 die Reihenfolge unabhängig von Einfüge- und Textordnung. Der verbleibende Projektionstag hat den Restbefund N-1. |
| F-4 | Der Plan grenzt das beobachtete Altschema-Orakel ab und benennt die Eindeutigkeitsregel sowie slice-448 als vorgeschlagenen Träger. Der registrierte Pfad von `PostgresRelationStore.insert` übersetzt die Eindeutigkeitsverletzung bereits in `UNIQUENESS_VIOLATED`. Die vorhandene Altform-Probe bleibt ein Befund über die Legacy-Bindung. N-2 betrifft die Präzision des neuen KDocs. |
| F-5 | Behoben. SPEC-256 Nr. 3 bindet den Vergleich der beiden DDL-Varianten und die Ausgänge in beiden Varianten ausdrücklich. Die archivierten Berichte führen PERS-CT-04 für Objekt- und Relationsspeicher in beiden Varianten mit PASS und nennen je Port ihre Teilreichweite. SPEC-441 Nr. 9 trägt die unabhängige Gleichheit der kopierten Probedeklaration als UTF-8-Text. Beide Zuordnungen stehen als direkte Integration in der Fallliste. |
| F-6 | Behoben. Alle drei Tags führen SPEC-441 Nr. 2 a) und c). Die Assertions beobachten beim Abbruch zurückgerollte Daten und beim Abschluss gemeinsam sichtbaren Zustand. Die Tag-Angaben zu Auditkette und Installationssatz treffen die jeweils gelesenen Werte. |
| F-7 | Behoben. Der überzogene Tag zu SPEC-402 Nr. 5 ist entfallen. Der verbleibende Freitext zu SPEC-441 Nr. 5 bezeichnet den gespeicherten Wert, den die Probe aus SQL liest und mit dem eingegebenen CauseSet vergleicht. |
| F-8 | Behoben. Der Freitext zu SPEC-349 Nr. 4 bezeichnet die Kollision des Principalpaars bei anderer `key_id`. Das dritte Anlegen provoziert eine Paar-Kollision und die Assertion identifiziert den Paar-Constraint. |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Änderungsgrenze und Hard Rules | Alle zehn geänderten Kotlin-Dateien geprüft. 15 geänderte Quellzeilen je Diffseite sind KDoc. Fixtures, Fälle, Assertions, Werkzeuge, ADRs und Gate-Bindungen sind unverändert. `git diff --check` ist grün. |
| Vergleichsfälle mit fortgeltenden Tags | Die Rollenprobe liest die konfigurierte Menge, die Keycloak-Fehlerproben beobachten die genannten Fehler und Zielwirkungen. Die Archiv-Hülle prüft Anzahl und PASS je Port. Archiv-, Objekt-, Relations- und Outbox-Seiten prüfen erwartete Reihenfolge und Seitenübergänge mit unterscheidenden Eingängen. Outbox-Trace und Neuberechnungsleser prüfen den konkreten gespeicherten Wert bzw. seine Abwesenheit. In allen sechs Zählerfällen belegt der bisherige Klassentag einen Teil von SPEC-441 Nr. 3. |
| Katalog und Matrix | Die eingerückte Katalogtabelle ist erkannt. PERS-CT-14 steht als direkte Integration mit `nicht bewertet` in der Fallliste und als `Contract` mit PASS aus dem Testkit-Bericht. PERS-CT-16 steht in der Matrix allein als `Contract` mit PASS. Der PostgreSQL-Vertragsbericht dokumentiert beide ausgeführten Fixtures separat. Die Hülle mit PERS-CT-16 erzeugt keinen zusätzlichen direkten Tag. |
| Fallausnahmen | Die Differenz von `zuordnung.tsv` und den Integrationsfällen aus `faelle.tsv` stimmt fallgenau mit der Ausnahmetabelle im Plan überein. 126 Fälle haben zusammen 143 Tag-Zeilen. 25 Fälle stehen ohne Tag in §3. Die beiden neuen Teilnachweise aus F-5 ersetzen dort ihre Ausnahmen, und der entfallene Keycloak-Tag hat eine Ausnahme. |
| Laufbelege | Die archivierten Implementer-Belege weisen Exit 0 für die Matrixerzeugung, `make integration-test` und `make gates` aus. Die Matrixerzeugung meldet null Formbefunde. Der Gate-HEAD ist der geprüfte Stand. 151 Integrationsfälle der drei Adapter sind bestanden. Die drei Integrationseinheiten und zwei DDL-Einheiten im Aggregat haben PASS und der Stempelcheck ist gültig. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Tag nennt mehr, als der Fall prüft · Abweichung im KDoc ohne Träger

## Verdikt

**Merge-blockierend:** ja. F-1 bis F-8 wurden nachgesehen. N-1 hält die fachlich zu weit gefasste
Aussage des verbleibenden Signatur-Tags fest. N-2 betrifft die Rückverfolgbarkeit der bereits im Plan
abgegrenzten Reaktionen.

**Übergabe:** Der Implementer erhält N-1 und N-2. Der Planner verankert die im Plan abgegrenzten Restzusagen im
passenden Träger. Der Verifier erhält den nachgesehenen, korrigierten Stand getrennt von diesem Bericht.
