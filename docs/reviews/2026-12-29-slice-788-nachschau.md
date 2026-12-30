# Review-Report: slice-788 — Nachschau vom 2026-12-29

**Review-Art:** Gezielte Nachschau zum Code-Review, F-1 bis F-3, einschließlich Speichervertrag und Migration.

**Gegenstand:** slice-788 auf Basis von `41cce2bb7` auf dem Hauptzweig. Geprüft sind die zehn Folgecommits
von „Wirksamen Versuch bei Übernahme mitzählen“ bis „Prüfstempel für den zweiten Entzug festhalten“,
einschließlich der Planänderungen in slice-541 und slice-802.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-29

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

- Plan slice-788, P11 bis P13 b, Code-Review, Architekturklärung und Design-Review zu F-2. Plan slice-802 W2
  mit ZL-13 in slice-541. AGENTS.md §§3 bis 6 und harness/README.md.
- [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b),
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) d),
  [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e) und f), ARC-049 und ARC-073,
  [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md),
  [ADR-0022](../plan/adr/0022-mandantenfaehigkeit-gemeinsame-tabellen.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) und
  [ADR-0233](../plan/adr/0233-rueckfrage-an-die-fachdomaene-ohne-antwort.md) Nr. 3.
- Suchausdrücke in der Spezifikation waren `retryAfterSuspension`, `retry_after_suspension`,
  `PROVISIONING_MAX_ATTEMPTS`, `attempts`, `readRetries`, `RETRIES_EXHAUSTED` und `Sperre des Mandanten`.
  Abgleich von SPEC-301 Nr. 6 a) (1), SPEC-119 Nr. 3, SPEC-165, SPEC-210, SPEC-451 Nr. 5, SPEC-483,
  SPEC-674 Nr. 3, SPEC-677 Nr. 2 h) (2), SPEC-679 Nr. 3 und PROV-E2E-001 und -005.
  Die Spezifikation ist bytegleich mit dem im Design-Review geprüften Blob.

## Findings

| ID aus dem Code-Review | Kategorie | Ausgang | Nachweis am korrigierten Stand |
|---|---|---|---|
| F-1 | HIGH | geschlossen | Bei P11 (d) und (e) im letzten Versuch bleiben nach zwei wirksamen Entzügen bei der Übernahme und nach der Verifikation acht Versuche gespeichert. Das Ziel erhält keinen weiteren Schreibaufruf. P13 prüft beide Haltepunkte. |
| F-2 | MEDIUM | geschlossen | SPEC-119 und SPEC-165 unterscheiden die erneute Unterbrechung durch eine Mandantensperre nach SPEC-301 von der einmaligen Ausnahme für eine ausgebliebene Fachantwort nach SPEC-677. Letztere gilt allein außerhalb von `iam`. |
| F-3 | MEDIUM | geschlossen | Das Klassen-KDoc in `AuftragssperrfolgeDurchstichTest.kt` ordnet die PostgreSQL-Beobachtung `awaitBlocked` zu und beschreibt die Signale im Speicher bei gleichzeitiger Anlage und Entzug. |

**Dauer der Berechtigung.** Beim Ablauf einer schreibenden Lease erkennt `claim` den gesendeten Versuch an
`IN_PROGRESS` und `outcomeUnknown`. Die Übernahme mit `RECONCILING` und einem offenen früheren Aufruf zählt
dagegen als Lesen. Eine Sperre während des Lesens schützt die lesende Wiederholung und lässt eine bestehende
Berechtigung bestehen. Die Speicherung im Auftrag überdauert auch einen vorübergehenden Lesefehler.
Der erste erfolgreiche Compare-and-Set für `PROCEED` zählt den weiteren Versuch und verbraucht die Berechtigung.
Ein Konflikt rollt beides gemeinsam zurück. Bei erneut unterbrochenem Schreiben ist ein weiterer Versuch möglich.
Mehrere Sperren derselben Lease ergeben gemeinsam eine Berechtigung. Bei Verifikation, Quarantäne, Überholen
und Löschen des Quellobjekts entfällt sie.

**Migration.** Der Zielstand von `account-creation-upgrade` stimmt bytegenau mit dem Ausgangsstand von
`order-suspension-upgrade` überein. Das zweite Paar ergänzt allein das nullbare Boolean-Feld
`retry_after_suspension`. Leere und fehlende Werte ergeben falsch. Der Integrationstest vergleicht den
Bestandsauftrag nach beiden Schritten und den Katalog mit dem Neuaufbau. Die Anleitung nennt den möglichen
Verlust einer bestehenden Berechtigung beim Rückweg.

**Grenze des Befunds aus dem Design-Review.** Dessen F-1 betrifft die ausbleibende Fachantwort außerhalb
von `iam`. Der dauerhafte Nachweis ihres Verbrauchs bleibt dort offen. Slice-802 W2 trägt die Klärung vor
dem Bau und die Gegenprobe mit zwei nach einem Neustart gleich aussehenden Aufträgen. Nur einer erhält nach
ausbleibender Antwort im zehnten Versuch einen elften. Slice-541 ZL-13 verweist auf diesen Fall.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `iam/application/open-iam-provisioning/src/main`, Zähler und Speicherung | geprüft, ohne Befund |
| `iam/application/open-iam-provisioning/src/test`, Gegenfälle P13 bis P13 b | geprüft, ohne Befund |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration`, Katalog, Bestand und Migrationspaare | geprüft, ohne Befund |
| `blf/adapters/driven/blf-persistence-postgresql/src/test`, Quellen und Vergleichssatz | geprüft, ohne Befund |
| `referenzanwendung/src/durchstich`, Aussagen zur Synchronisation | geprüft, ohne Befund |
| `spec`, Reichweite und Zählung der Ausnahme für IAM | geprüft, ohne Befund |
| `docs/plan/planning`, Träger und Gegenprobe des offenen Bibliotheksfalls | geprüft, ohne Befund |
| `docs/user` und `docs/referenzanwendung` | geprüft, ohne Befund |
| `harness` und `harness/sensors` | geprüft, ohne Befund |

**Laufbelege.** Der übergebene Lauf von `make integration-test-blf-persistence-postgresql` weist PASS aus.
Der anschließende Komplexitätsbefund in `claim` ist nach der Aufteilung im Lauf von `make gates` ausgeräumt.
Dieser Lauf und `make spec-abdeckung` endeten jeweils mit Exit 0. Die XML-Berichte der Gegenproben zeigen
je 13 rote Unit-Fälle auf JDK 21 und 25 sowie den roten Migrationsfall. Die Nachschau verglich die
Schemaressourcen und führte `git diff --check` aus. Sie startete keinen eigenen Build und keine E2E-Läufe.

## Summary

| Kategorie | Neue Befunde |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** nein. F-1 bis F-3 des Code-Reviews sind geschlossen.

**Übergabe:** Verifikation von slice-788. Der gesonderte Befund aus dem Design-Review bleibt in slice-802 W2.
