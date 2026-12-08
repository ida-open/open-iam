# Review-Report: Wave 003 — Integrationsnachschau — 2026-12-08

**Review-Art:** Code gegen Slice-Pläne, Entscheidungen und Konventionen.

**Gegenstand:** Integrationsstand `18da1e4e` nach dem Hauptzweigstand `308a5234`. Geprüft sind die
Konfliktauflösungen, gemeinsamen Schemaänderungen und weitergeführten Orakel aus `slice-251`,
`slice-253`, `slice-258`, `slice-259` und `slice-264`.

**Skill:** `.harness/skills/reviewer.md` @ Version 10 · <!-- d-check:ignore (Adopter-spezifischer Skill-Pfad) -->
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-08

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

- Slice-Pläne 251, 253, 258, 259 und 264 sowie die Nachschauen zu Outbox, Neuberechnung und Adaptergrenze.
- [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-34](../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) und
  [LH-QA-34](../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung).
- SPEC-256, SPEC-402 Nr. 3, SPEC-441 Nr. 2 sowie Nr. 5 bis 7, SPEC-470 und ARC-064.
- [ADR-0028](../plan/adr/0028-persistenzschema-ableitung-der-schemadatei.md),
  [ADR-0038](../plan/adr/0038-postgresql-als-produkt-des-persistenzadapters.md),
  [ADR-0096](../plan/adr/0096-sql-ausdruecke-allein-im-postgresql-adapter.md) und `AGENTS.md` §§3–6.

---

## Findings

Keine Befunde in der geprüften Zusammenführung.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `harness/README.md` | Geprüft, ohne Befund. `make test` deckt Schemaquellen und Prozess-Replay ab. `make durchstich` erfasst Schema, Adapter-CHECKs, Ledger, Audit mit Archiv und Aussteller-Retry, Outbox und Neuberechnung sowie die bereits benannten Mandanten-, Record-, Zähler- und Prozessfälle. |
| `OutboxUndNeuberechnungsspeicherTest.kt` | Geprüft, ohne Befund. Die 14 Recalc-Aufrufe bleiben im Fall für `ScopeViolation`. Die Outbox ruft `OutboxStoreContract` am produktiven Adapter auf. PERS-CT-18 prüft die fünf früheren fremden Aufrufe dort zusammen mit Rollback und unveränderten Fremddaten. |
| `postgresql-base.yaml` und `durchstich.sql` | Geprüft, ohne Befund. Audit erhält Archivpräfix und Zeitreste, Outbox die drei Restspalten und löschbare Nutzfelder, Neuberechnung die Tabellen für Aktivierungen, offene Urheber und Vermerke sowie ihre Zeitreste. Das abgeleitete Schema führt die JSON-Dokumente von Outbox und Neuberechnung als Text. Die Referenz-DDL hält ihre bestehenden Layouts mit additiven Spalten weiter lesbar. |
| Adapter-Schema und Schemadurchstich | Geprüft, ohne Befund. Die leere Schemaergänzung scheitert. Alle Ressourcen-Einstiege weisen freie CHECK-Ausdrücke mit Pfadanker ab. Der Adapter erzeugt den Installationskopf-CHECK und die drei Outbox-Bereichsregeln. Der Schemadurchstich kontrolliert ENUM, erfolgreiches TRUE, Constraint-Name im Katalog und abgewiesenes FALSE. Outbox kontrolliert in eigener Datenbankprobe NULL, beide Grenzen und beide Überläufe je Restspalte. |

Der auf dem exakten Commit gelesene Diff ist whitespace-sauber. Der bereits gestartete Positivlauf
liegt beim Implementer, der Laufbeleg folgt separat.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**Merge-blockierend:** nein.

**Übergabe:** Verifier prüft Gates, PostgreSQL-Läufe und Gegenproben am integrierten Stand.
