# Review-Report: slice-149 (Verifikation) — 2026-12-04

**Review-Art:** Verifikation (Modul 11) — Code und Spec gegen DoD, Plan und die Entscheidungen; Frage: Bauen wir es
richtig? Kein Code-Review, keine Validierung.

**Gegenstand:** slice-149 auf Stand `fe7654f3` (Spitze `origin/main`); Bau `ba80a669`, Review-Report
`2026-12-04-slice-149-review` (`1398b00b`), Nacharbeit `4784de78`, Spec `3c5795c6`.

**Skill:** keiner (Verifier-Rolle); Maschine w1, andere Maschine als der Bauer (w3); Verifier-Subagent in frischem
Kontext, Läufe in Wegwerf-Worktrees. **Modell:** `claude-sonnet-5-5` · **Datum:** 2026-12-04

> **Zitier-Form.** Dieser Report friert ein. Er zitiert Kennungen (`slice-149`, `SPEC-441`), `make <target>` und
> Baseline-Stellen als Tag + Pfad in Inline-Code (`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form:
> Reviewer-Skill). Das Feld `Pfad` nennt den Stand des Laufs.

**Eingangs-Kontext:**

- Slice-Plan slice-149 (§1 bis §3, §6), `slice-140`
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)
- `SPEC-440`, `SPEC-441` Nr. 4 und Nr. 10, `SPEC-181`; Fälle `PERS-CT-01`, `PERS-CT-18`, `PERS-CT-20` bis `-22`,
  `ISO-01` bis `ISO-06`
- Review-Report `2026-12-04-slice-149-review`
- `AGENTS.md` (§3.2, §3.3, §3.7, §3.8, §4)

**Läufe dieses Verifiers (Wegwerf-Worktrees):**

- `make contract-test` Exit 0, 169 Fälle PASS.
- `make test` grün: 40 von 42 Einheiten aus Stempeln übernommen, zwei Stichproben.
- `make architecture-check`, `make solid-check`, `make docs-check-host`: 0 Befunde.
- `make architecture-fixtures`, `make solid-fixtures`, `make stempel-check`: Exit 0.
- `make gates` Exit 0 im Neulauf; der erste Lauf scheiterte nur an einem parallelen Mutationsskript im selben
  Worktree, kein Befund.
- Interface-Größe je Teil: `ObjectStoreReads` 5, `ObjectStoreWrites` 5, `ObjectStoreDeletions` 3, `RelationStore` 7;
  Schwelle 11.
- Nicht gefahren: die drei Durchstiche (Docker bei anderen); `make port-signaturen-check` gibt es nicht.
- Belegstand: `fe7654f3` ist Vorfahr von `origin/main`; seitdem keine Nicht-Markdown-Datei außerhalb von `docs/`,
  `spec/`, `stempel/`, `.claude/`, `.harness/`.

---

## Bestätigte DoD-Zeilen (Behauptung gegen Beleg)

| DoD-Zeile | Urteil | Beleg des Verifiers |
|---|---|---|
| 1 Signaturen, Seitenform, Aufrufer, Durchstiche | teilweise bestätigt | Signaturen gleich `SPEC-441` Nr. 4, Teile 5/5/3, `RelationStore` 7; Seitenform nach `SPEC-440` nicht gebaut (V-1); Durchstiche unbestätigt (V-2) |
| 2 Fälle, rot unter Verletzung | bestätigt, mit V-3, V-4 | Je Fall und Teil eine eingespielte Verletzung; Mutationen unten |
| 3 Kein Aufrufer offen | bestätigt, selbst gefahren | `make test` übersetzt alles |
| 4 `make gates` grün | bestätigt, selbst gefahren | Exit 0 im Neulauf |
| 5 Doku-Update, falls ein öffentlicher Vertrag berührt ist | bestätigt | kein Update nötig |
| 6 bis 9 (Closure-Notiz, Register, Risiko-Ausgänge, Paarungen) | offen, erwartet | Sache der Closure (V-7) |

## Review F-1 bis F-10: tatsächlich behoben?

| Finding | Urteil | Beleg |
|---|---|---|
| F-1, F-2, F-3, F-5, F-6, F-7 | behoben | F-2 nur am Code und am Hash der Indexnamen belegt, nicht gegen PostgreSQL gefahren |
| F-4 | offen | DoD-Zeile 1 unverändert (V-1) |
| F-8, F-9, F-10 | erledigt | F-10 mit V-5 |

## Konformität mit der Spezifikation

- `SPEC-441` Nr. 10 a) bis c) bestätigt; d) von Hand bestätigt (kein Target).
- `PERS-CT-20` bis `-22` entsprechen der Fixture-Tabelle: Ordnung nach vorzeichenloser Bytefolge, `versions`,
  Löschprotokoll, Zähleinheit `eraseTenant`, `equalityForms`.
- Scope und Eindeutigkeit in Fällen und Adapter wie spezifiziert.

## Mutationen

16 Mutationen im konformen Double, 14 rot, 2 überleben.

| Nr. | Mutation | Ergebnis |
|---|---|---|
| M01 | `page`: Ordnung nur obere Bytes | rot `ISO-01`, `ISO-02` |
| M02 | `versions` ohne aktuelle | rot `PERS-CT-01`, `-04`, `-20`, `ISO-01` |
| M03 | `pendingDeletions` ohne Tie-Break | rot `PERS-CT-22` |
| M04 | `eraseTenant` Objekte `limit+1` | rot `PERS-CT-22`, `ISO-03` |
| M05 | leere `equalityForms`-Liste entfernt nicht | rot `PERS-CT-21`, `ISO-02` |
| M06 | `confirmArchived` ohne Mandantenprüfung | rot `PERS-CT-18` |
| M07 | `@Unique` zählt eigenes Objekt | rot `PERS-CT-01`, `-04` |
| M08 | `RelationStore.between` ignoriert das Ziel | **überlebt** (V-3) |
| M09 | `bySource` ohne Scope-Prüfung | rot `PERS-CT-18` Relation |
| M10 | `RelationStore.eraseTenant` `limit+1` | rot `ISO-03` Relation |
| M11 | `page` `limit+1` | rot `PERS-CT-20`, `ISO-01`, `-02` |
| M12 | `removeForms` ohne Scope-Prüfung | rot `PERS-CT-18` |
| M13 | `pageByValue` COLUMN ignoriert `attributeId` | **überlebt** (V-4) |
| M14 | Löschprotokoll-Schlüssel ohne Mandant | rot `ISO-06` |
| M15 | `delete` lässt jüngste Version in der Historie | rot `PERS-CT-01`, `-04`, `-20` |
| M16 | `removeForms` zählt höchstens 1 | rot `ISO-02` |

## Findings

Spalten gespiegelt aus dem §Output-Schema des Reviewer-Skills (`v7.0.0` ·
`regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill).

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | DoD-Zeile 1 sagt „Seitenform nach SPEC-440“ zu; gebaut ist nur die Speicher-Seitenform `List<ObjectEntry>`. `ObjectPage`/`RelationPage` fehlen in `blf-api`, stehen in keiner Liste, `ObjectQueryPort` trägt nur `get`; `slice-140` nennt sie nicht als Gegenstand (Review F-4 nicht eingearbeitet). | `SPEC-440` | DoD-Zeile 1 des Plans; `blf-api` | ja — Suche nach `ObjectPage`/`RelationPage` in `blf-api` | DoD-Zeile sagt Ungebautes zu |
| V-2 | MEDIUM | Der Beleg der drei Durchstiche (Exit 0 auf `fe7654f3`) liegt nur als Zusage vor, kein Artefakt. | [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) | DoD-Zeile 1 | ja — `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg` auf einer Maschine mit Docker | Behauptung ohne Bestätigung |
| V-3 | MEDIUM | `RelationStore.between` hat keinen Fall, der das Ziel unterscheidet: M08 besteht alle 169 Fälle, keine Katalog-Verletzung. | `SPEC-441` | `RelationStore.between` | ja — `make contract-test` mit M08 | Tragende Operation ohne unterscheidenden Fall |
| V-4 | LOW | `pageByValue` mit COLUMN: kein Fall unterscheidet das Attribut, alle fragen `name`; M13 überlebt. | `SPEC-441` | `pageByValue` COLUMN | ja — `make contract-test` mit M13 | Tragende Operation ohne unterscheidenden Fall |
| V-5 | LOW | `SPEC-441` Nr. 10 a) sagt, `HEX-05` treffe die Teile; das Textmuster in `.a-check.yml` endet mit `\b`: `interface ObjectStore` im Adaptermodul wird gemeldet, `interface ObjectStoreReads` nicht (Sonde). | `SPEC-441` Nr. 10 a) | `.a-check.yml` · Textmuster `HEX-05` | ja — Sonde, `make architecture-check` | Zusage der Spezifikation ohne wirksamen Prüfer |
| V-6 | LOW | Die Zeile von `make durchstich` in `harness/README.md` nennt die neuen Fälle für Objekt- und Relationsspeicher nicht; Plan §3 nennt die README nur für `make contract-test`. | `AGENTS.md` §4 | `harness/README.md` §Sensors | nein — Review liest die Zeile gegen den Bestand | Zeile des Targets nach neuen Fällen nicht nachgezogen |
| V-7 | INFO | Träger des Adapter-Rests `wave-003-persistenz` steht in Plan und KDoc; die Roadmap-Zeile führt die Punkte nicht (Paarung für die Closure). | `AGENTS.md` §3.7 | Roadmap-Zeile `wave-003-persistenz` | nein — Paarung bei der Closure | Träger nennt eine Zeile, die den Punkt nicht führt |
| V-8 | INFO | Plan hinter den Entscheiden: §3 spricht noch von „drei Rollen, siehe Lücke zu SPEC-181“ (durch `SPEC-441` Nr. 10 geschlossen); DoD-Zeile 1 nennt `blf-process`/`blf-security` als Aufrufer (gibt es nicht); DoD-Zeile 2 nennt `PERS-CT-20` bis `-22`, `ISO-01`, `ISO-03`, `PERS-CT-01` nicht. | `SPEC-441` Nr. 10, `SPEC-181` | Plan §3, DoD-Zeilen 1 und 2 | nein — Lesen des Plans | Plan-Wortlaut hinter dem Entscheid |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `Persistence.kt` gegen den Block `SPEC-441` Nr. 4 | geprüft, ohne Befund |
| PostgreSQL-Adapter und Schema (Mandantenfilter, `OBJECT_REFERENCED` an SQLSTATE 23001/23503, Geltungsraum vor `UnsupportedOperationException`, `durchstich.sql` mit `ux_` + Hash nachgerechnet) | geprüft, ohne Befund |
| Aufrufer nachgezogen (`make test` übersetzt alles) | geprüft, ohne Befund |
| Hard Rules: keine Zeile über 120 in `src/main`, keine Suppression, §3.7 in den neuen KDocs, Stempel §3.8, `git mv` §3.3, `spec/` von slice-149 nicht geändert | geprüft, ohne Befund |
| Belegstand | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 3 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** DoD-Zeile sagt Ungebautes zu · Behauptung ohne Bestätigung · Tragende Operation ohne
unterscheidenden Fall · Zusage der Spezifikation ohne wirksamen Prüfer · Zeile des Targets nach neuen Fällen nicht
nachgezogen · Träger nennt eine Zeile, die den Punkt nicht führt · Plan-Wortlaut hinter dem Entscheid

## Verdikt

**Merge-blockierend:** ja — die Closure ist blockiert, bis V-1 bis V-3 einen Ausgang haben:

- V-1: DoD-Zeile 1 auf `List<ObjectEntry>` einschränken und `ObjectPage`/`RelationPage` mit Träger benennen.
- V-2: Beleg der drei Durchstiche mit Befehl, Exit und Commit von einer Maschine mit Docker in die Closure-Notiz.
- V-3: Fall oder benannte Grenze für `between`.

V-4 bis V-8 blockieren nicht; V-5 geht zusätzlich an den Architect.

**Übergabe:** Findings gehen an den Implementer; die **Finding-Klassen** gehen zusätzlich in die Slice-Closure §7 und
von dort in den Zähler. Dieser Report ist ein **Lauf-Beleg** und ersetzt keine Validierung.
