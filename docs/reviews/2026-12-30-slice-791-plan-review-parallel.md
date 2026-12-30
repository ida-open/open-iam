# Review-Report: slice-791 — paralleler Start — 2026-12-30

**Review-Art:** Plan gegen Spezifikation, Entscheidungen und laufende Arbeiten der Welle 4.

**Gegenstand:** slice-791 mit wave-004-kern, Drift-Log, §4 von slice-799 und den Übergaben an slice-567.
Eigene Wegwerfkopie von `main` bei `c329ab525` per `git archive` mit dem per `git apply` übernommenen Diff.
`git hash-object` des Diffs ergibt `305f1c2018789a021783bdc304acde1e69c67357`.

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

- [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c) und e),
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation),
  ARC-055, ARC-056, ARC-061, ARC-071, ARC-072, THR-012 und THR-090.
- SPEC-300 Nr. 4 bis 6, SPEC-441 Nr. 1, 4, 7 und 8, SPEC-443 Nr. 2, SPEC-480 Nr. 6 f),
  SPEC-107, SPEC-279 Nr. 2 e) und SPEC-542 Anm. 10. Gesucht wurden `CommandKey`, `CommandStore`,
  `AuditChainStore`, `IssuerKeyRecordPort`, `records`, `Mandant`, `ObjectStore` und `versions`.
- [ADR-0022](../plan/adr/0022-mandantenfaehigkeit-gemeinsame-tabellen.md),
  [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md),
  [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md),
  [ADR-0087](../plan/adr/0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md),
  [ADR-0152](../plan/adr/0152-gebundener-tresoreintrag-bei-mutationen.md).
  Abgrenzung zu
  [ADR-0048](../plan/adr/0048-zuordnung-der-principals-zweite-person-und-startzustand.md),
  [ADR-0050](../plan/adr/0050-regelpakete-unterschriften-bindung-und-reihenfolge.md),
  [ADR-0078](../plan/adr/0078-hingenommene-handlungen-ueber-zwei-nicht-zugeordnete-identitaeten.md),
  [ADR-0081](../plan/adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md),
  [ADR-0093](../plan/adr/0093-obergrenze-der-abweisungen-je-aussteller-und-zeitfenster.md),
  [ADR-0123](../plan/adr/0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md) und
  [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md).
- [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §§3 bis 6, `harness/README.md`, `.claude/commands/implement-slice.md` Nr. 12 und 13,
  `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.
  Reviews zu slice-434, slice-783, slice-791, slice-279 und slice-740. Offene Pläne zu slice-514 und slice-794.
- §§3 und 4 der laufenden Pläne zu slice-562, slice-699, slice-572 und slice-799 auf dem Hauptzweig
  und in den Arbeitsbäumen. Pfadabgleich mit `git diff --name-only main...HEAD` und
  `git status --short --untracked-files=all` einschließlich beider Prüfbäume von slice-699.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die Ausnahme für 791 deckt allein die Objektkomponente ab. Beim erneuten Abgleich vor 799 B sperrt schon die Nennung der Basiskomposition in der Aufruferliste von 791 den Start, während 791 B seinerseits auf den Abschluss von 799 wartet. | slice-799 §4 Nr. 3 und slice-791 §4 | slice-799 · „Das betrifft allein“ und slice-791 · „Referenzanwendung, `Basiskomposition.kt`“ | nein, Planabgleich | Gegenseitige Sperre durch Pfadnennung |
| F-2 | MEDIUM | Ein Vergleich allein mit dem letzten Cursor erkennt die direkte Wiederholung in S2b. Wechseln sich zwei verschiedene volle fremde Seiten ab, bleibt der Fall grün und die Transaktion von `isRecorded` endet nie. | SPEC-441 Nr. 1 a) und Nr. 7 a), [slice-783 F-1](2026-12-25-slice-783-review.md) | slice-791 §3 · „wieder die volle fremde Seite“ | ja, Unit-Fall mit begrenzten Zugriffen bei `make test` | Weiterlesen hinter verworfenen Zeilen ohne eigene Grenze |
| F-3 | MEDIUM | Eine übergroße Seite mit fremder Zeile und passendem eigenem Treffer hat keinen Fall und keine benannte Grenze. Die Suche könnte aus der vertragswidrigen Antwort den Schlüsselnachweis bestätigen, obwohl der Port als ausgefallen gilt. | SPEC-441 Nr. 1 a) und Nr. 7 a), SPEC-480 Nr. 6 f) | slice-791 §3 · „Volle Seite mit einem fremden Eintrag“ | ja, Unit-Fall bei `make test` | Zustand ohne Zelle |
| F-4 | LOW | Allein der Rückgabewert von `objectType` ist mandantenlos. Ohne Register liest die Referenzanwendung davor per `find` eine `ObjectInstance` samt Mandant aus dem fest gebundenen PostgreSQL-Speicher des Bestandsaufbaus. | SPEC-300 Nr. 5, Planabgleich vor Code Nr. 12 | slice-791 §3 · „Ausnahme: liefert allein den Typ, ohne Mandant“ | nein, Lesung von `Basiskomposition.kt` und `ObjectPersistence.of` | Grenze am falschen Aufruf |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `docs/plan/planning/` | Abgesehen von F-1 bis F-4 geprüft, ohne Befund. 434, 296, 783 und 641 liegen in `done/`. Die Zweige belegen den Startabgleich von 699 und die Übergaben B und C von 562 vor dem geplanten Anspruch. 572 sperrt eine Änderung der Basiskomposition. A von 791 ändert sie nicht. |
| `docs/plan/planning/wave-004-kern.md` und Drift-Log | geprüft, ohne Befund. Nur A ist vorgezogen. Die zweite Übergabe von `RecalculationRunner.kt` setzt den integrierten Stand des ersten Laufs voraus. Der Import von 791 und die Worker-Änderung von 567 bleiben bis zur jeweiligen Zuteilung gesperrt. |
| `spec/` und `docs/plan/adr/` | geprüft, ohne Befund. Für fremde Zeilen gilt die Abwesenheit, für einen eigenen, abweichenden Kommandoschlüssel der Portausfall. Der Schlüsselnachweis gilt allein für die angefragte Kette. |
| `blf/ports/blf-api/` und `blf/core/blf-security/` | geprüft, ohne weiteren Befund. Der Schlüssel trägt Mandant, Aufrufer, Operation und Kennung. S1a erfasst alle drei Aufruferarten und eine wertgleiche Kopie. S3 erfasst die vier Objektlesungen in `GrantRights` aus 279, S4 die Versionslesung vor der Tokenwahl in `RekeyVault` aus 740. |
| `blf/testing/blf-testing/` | geprüft, ohne Befund. `MemoryCommandStore.lock` und `AuditPruefBestand.store` erlauben delegierende Testzugänge. Der zweite reicht `records` an `MemoryAuditChainStore` weiter. Bei geänderter Mandantenkennung und erhaltener `auditId` findet der Speicher die Anschlussposition. Die vier Kotlin-Pfade von A sind frei. |
| `blf/core/blf-engine/`, `blf/core/blf-process/` und `blf/domain/blf-model/` | geprüft, ohne Befund. Die gemeinsame Prüfung benötigt die vorhandene Kante zu `blf-api`. Die Prüfung der Audit-Antwort bleibt in der Zone des Lesers. Der Umzug und die Importe einschließlich der Tests warten auf B. |
| `referenzanwendung/` | Abgesehen von F-4 geprüft, ohne Befund. Die Sperrlesung reicht das Objekt zur Standwahl durch. V1 prüft es am Empfänger. |
| `harness/` und `stempel/` | geprüft, ohne Befund. Die beiden Sensorpfade tragen in A nur die eigenen Angaben im Fall-Commit. Die erzeugten Nachweise bleiben bis B getrennt. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Gegenseitige Sperre durch Pfadnennung ·
`BEO-ALL/weiterlesen-ohne-eigene-grenze` · Zustand ohne Zelle · Grenze am falschen Aufruf.

## Verdikt

**Merge-blockierend:** ja. F-1 bis F-3 blockieren den geplanten Parallelstart von slice-791.

**Übergabe:** Zurück an die Planung. Vor dem Anspruch folgen die unabhängige Nachschau des korrigierten
Stands und der erneute Pfadabgleich nach §4. Erst danach kann A im eigenen Zweig und Arbeitsbaum starten.

**Grenze:** Der Bericht beurteilt den Plan, die vorhandenen Verträge und die Pfadbelegung.
Build, Tests, Mutationen, Gates und Verifikation sind nicht Gegenstand dieses Laufs.
