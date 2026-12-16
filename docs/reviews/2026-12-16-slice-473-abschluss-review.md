# Review-Report: Slice 473 — 2026-12-16

**Review-Art:** Code und begleitende Dokumentation gegen Slice-Plan und Konventionen.

**Gegenstand:** `slice-473`, veröffentlichter Anspruch `0e938b8fadf1aee31758a0f9a84fb84b778bab91`,
geprüfter Technikstand `8da16bea67d904df4ddfab578ae0eeae272b591e`. Der Quellstand ist `ef5bb0a9c`.
Matrix und Stempel stammen aus `5b0d478ca`.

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

- Slice 473 §1 bis §3 und §8, Welle 011 §3 und Abschnitt zur Reihenfolge der Slices,
  Roadmap-Driftlog und Kandidatendiff.
- Snapshot-Version, Pseudonymform und ableitbares Persistenzschema.
  [LH-FA-07](../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-FA-34](../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen).
- `SPEC-254`, `SPEC-255` Nr. 2, `SPEC-256` Nr. 6 und 9, `SPEC-259`, `SPEC-263`, `SPEC-542` Anm. 10 und `SPEC-545`.
  [Spezifikation](../../spec/specification.md)
- `ARC-001`, `ARC-061` und `ARC-064`. [Architektur](../../spec/architecture.md)
- Stempel, Teststufen, Testquelltext-Tags und E2E-Auslöser.
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §3.7, §3.8, §4 bis §6 sowie die Reviews zu
  [Slice 470](2026-12-16-slice-470-abschluss-review.md) und
  [Slice 472](2026-12-16-slice-472-abschluss-review.md).

---

## Findings

Die Klassifikation folgt `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | LOW | Der erste Sensorwortlaut schrieb die Prüfung der Schemaableitung zu. Die Assertions liegen im Schema-Unit-Test und lesen dessen Ausgabedatei. | `AGENTS.md` §4 | `harness/sensors/test.md` auf `ef5bb0a9c` · „Die Schemaableitung prüft“ | ja · Abgleich mit `PostgresSchemaTest` | Sensor nennt abweichenden Prüfträger |
| F-2 | LOW | Die erste §8-Sichtung übernahm 13 Evidence-Dateien von der Vorabbasis. Auf dem veröffentlichten Anspruch lagen 14 vor. | `AGENTS.md` §3.7 | Slice 473 §8 auf `0e938b8fa` · „13 Evidence-Dateien bei Sichtung“ | ja · Git-Bestand am Anspruch | Zustandsaussage weicht vom Bestand ab |
| F-3 | LOW | Die Wellenzeile und der Quellcommit führten Snapshot und Pseudonymisierung als Anforderungsbezug. Der Schemapfad berührt zusätzlich die in [LH-FA-34](../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) formulierte Ableitung. | `AGENTS.md` §5 Nr. 1 · [LH-FA-34](../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) | Welle 011 §4 · Slice 473 „Schemasummen und Pseudonymformate belegen“ | ja · Abgleich von Wellenzeile, Commit und Lastenheft | Anforderungsbezug unvollständig |

| Finding | Ausgang der Nachschau auf `8da16bea` |
|---|---|
| F-1 | Geschlossen. Der Sensor nennt den Schema-Unit-Test und die ausgegebene Schemadatei. |
| F-2 | Geschlossen. §8 nennt die 14 Evidence-Dateien ausdrücklich für den veröffentlichten Anspruch. |
| F-3 | Geschlossen. Die Wellenzeile und der Korrekturcommit führen [LH-FA-34](../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen). |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `SnapshotFormTest` und Digestfall in `PostgresSchemaTest` | Geprüft, ohne offenen Befund. Das Snapshot-Orakel hasht unabhängige kanonische Golden-Bytes ohne Versionsfeld. Das Schema-Orakel hasht die vollständige Ausgabe. Beide vergleichen Präfix und sämtliche Hexziffern. |
| Schemafall in `PostgresSchemaTest` | Geprüft, ohne offenen Befund. Die ausgegebene Datei trägt für beide Pseudonymisierungsmodi `text` ohne `max_length` bei Eingabeattributen mit einer Größenbegrenzung. Die unabhängig benannte Formtabelle zu `test.secret` hat eine erforderliche `text`-Formspalte mit `max_length: 128`. |
| `PseudonymEqualityFormsTest` | Geprüft, ohne offenen Befund. Die 64-Zeichen-Kennung geht vollständig in den 111 Zeichen langen `D1`-Wert ein. Eigene Byte-Rahmung, JDK-HMAC und Base64URL ergeben den Sollwert mit 43 Zeichen im MAC-Teil. |
| PostgreSQL-Integrationsbindung | Geprüft, ohne offenen Befund. Der erneute Lauf trägt die bestehende Suite und deren Stempel. Die direkten Aussagen zu Spaltentyp und Länge stammen aus dem Unit-Orakel der Schemadatei. Eine direkte Beobachtung der installierten Spaltenbreiten ist ein eigener Beleg. |
| `harness/README.md`, `harness/sensors/test.md`, Plan und Lernregister | Geprüft, ohne offenen Befund. Die Vertragszelle umfasst 195 sichtbare Zeichen. Der Sensortext beschreibt die beiden Digestvergleiche, die ausgegebene Datei und das `D1`-Gleichheitsformat. Die Registry-Migrationsfälle sind auf der Sensorseite dokumentiert. Die beiden Registerzahlen 33 und 14 stimmen am Anspruch. |
| Matrix, Stempel und E2E-Auslöser | Geprüft, ohne offenen Befund. Die vier beabsichtigten Unit-Fallbindungen stehen als `PASS` in der Fallliste. Der Kandidatendiff umfasst Testquellen, Markdown und erzeugte Stempel. Die Pfade nach `SPEC-542` Anm. 10 Nr. 7 sind unberührt. |

### Beobachtete Laufbelege

`technik-laeufe.tsv` belegt auf `ef5bb0a9c` jeweils Exit 0 für Unit-Lauf mit Coverage und Matrix, Vertragsbericht,
PostgreSQL-Integration und abschließenden Matrixlauf. Die sechs JUnit-Berichte zeigen je JDK 21 und 25
elf Fälle in `SnapshotFormTest`, neun in `PostgresSchemaTest` und acht in `PseudonymEqualityFormsTest`, jeweils
mit null Auslassungen und Fehlern. `make coverage-check` meldet 22 Module und null unter der jeweiligen Untergrenze.

`make contract-test` meldet 558 `PASS` aus den übernommenen Testkit-Einheiten. Der DDL-Generator hat einen gültigen
übernommenen Stempel. `make integration-test-blf-persistence-postgresql` meldet die Integrationseinheit als
`gelaufen PASS`. Ihre JUnit-Berichte enthalten 143 Fälle mit null Auslassungen und Fehlern. Die danach erzeugte
Matrix führt `integration-blf-persistence-postgresql-jdk21` als `Einheit PASS`. Archivierter Stempel und Matrix
sind bytegleich mit den eingecheckten Versionen im Kandidaten.

Der Vergleich der offenen Schlüssel zeigt 498 → 496 mit `SPEC-259` und `SPEC-263` als einzigen Abgängen,
null Zugängen und null Befunden. Die Änderungen nach dem Quellstand betreffen Matrix, Stempel und Markdown.
Alle Testquellen sind auf `8da16bea` bytegleich mit dem gelaufenen Stand. Das Vollgate und die DoD-Prüfung
am Lieferstand belegt der Verifier separat.

## Summary

| Kategorie | Anzahl | Offen |
|---|---:|---:|
| HIGH | 0 | 0 |
| MEDIUM | 0 | 0 |
| LOW | 3 | 0 |
| INFO | 0 | 0 |

**Finding-Klassen dieses Laufs:** Sensor nennt abweichenden Prüfträger · Zustandsaussage weicht vom Bestand ab ·
Anforderungsbezug unvollständig.

## Verdikt

**Merge-blockierend:** nein. Die Nachschau bestätigt die drei Doku-Korrekturen am exakten Technikstand.

**Übergabe:** Dieser Bericht begleitet den Technikstand zur unabhängigen Verifikation. Die Finding-Klassen
gehen mit ihrem Ausgang in §7 der Slice-Closure und in die dort verankerte Registersichtung.
