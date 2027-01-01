# Review-Report: slice-816, zweite Vorab-Nachschau — 2026-12-30

**Review-Art:** Statische Nachschau zu F-2, F-8 und F-11 bis F-13.

**Gegenstand:** Git-Baum `75091b98fb921b19921650fefa826c26b37cd62e` gegenüber
`b79923d93a01198e640e14b70bf835e5bb0ae002` auf Basis von `631cce261` auf main.
Eigene Wegwerfkopie des neuen Stands aus `git archive`.

**Skill:** `.harness/skills/reviewer.md` Version 18 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-30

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

- Vorabreview und erste Nachschau zu slice-816. AGENTS.md §§3–6, Reviewer-Rolle und Plan §§1–3 und §6.
- [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
  [LH-FA-22](../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises), ARC-037 bis
  ARC-040, [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md),
  [ADR-0240](../plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md),
  [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) im Entwurf.
- SPEC-542 Anm. 10 Nr. 1 und 6 b), SPEC-088, SPEC-089, SPEC-121 Nr. 4 und SPEC-540 Anm. 9
  nach dem Abgleich in der ersten Nachschau. Der Diff ändert keine Spec-Stelle.
- Geprüft sind die Pfade der Dienstmessung, die temporären Schreibziele im Quellsatz durchstich,
  die Abschlussroutine für Embedded und Keycloak sowie der Beginn und das Ende des Laufnachweises.

## Nachschau

| ID | Ausgang | Beleg |
|---|---|---|
| F-2 | Archivanteil geschlossen, HIGH für Generatoren offen | `ArchivePostgresFixture.start` meldet das Projekt vor dem Aufbau. `check_samples` verlangt für jedes gemeldete Archivprojekt einen zugehörigen Messwert. Der endgültige Abgleich der Generatoren übersieht weiterhin beschädigte ID-Dateien. |
| F-8 | geschlossen | Bei zwei Gruppen setzt die Shell den gemeinsamen JVM-Startpfad auf 0555 und bricht bei fortbestehendem Schreibrecht ab. Die JUnit-Factory und die expliziten temporären Verzeichnisse von Archiv, Compose und Audit-Prüfung liegen beim jeweiligen Fork. Ein Aufruf ohne Pfad kann am schreibgeschützten Startpfad scheitern, diese Grenze ist dokumentiert. |
| F-11 | geschlossen | Der Aufschub in `e2e-lauf.sh` setzt zusätzlich `task = durchstichTest` voraus. Für `keycloakTest` und `ganzerWegTest` bleibt die Abschlussroutine auch mit gesetzter Kontrollvariable zuständig. |
| F-12 | geschlossen | `execute` entfernt den vorherigen Laufnachweis nach der Buchung vor der Erteilung einer Freigabe und vor dem Aufruf von systemd-run. |
| F-13 | geschlossen | `execute` misst ab der Rückkehr aus book bis nach der letzten Restprüfung, Rückgabe des Platzes und Veröffentlichung. Der kürzere Zeitraum aus monitor wird separat als Prozesszeit ausgegeben. |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-2 | HIGH | Bei zwei gültigen gemessenen Containerkennungen und einer dritten leeren oder abgeschnittenen ID-Datei für einen verpassten Generator gelingt der endgültige Abgleich. Er verwirft ungültige Einträge und fasst doppelte Kennungen im Set zusammen, sodass ein ausgeführter Dienst ohne Messung seiner Grenzen, CPU-Zeit und Drosselung bleiben kann. | [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) Startentscheidung Nr. 2, [ADR-0240](../plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md), slice-816 §3 A | `docs/plan/adr/belege/0241/embedded.py` · `if re.fullmatch("[0-9a-f]{64}", value):`, `generators = generator_ids()` | nein, gezielte Gegenprobe am fertigen Verzeichnis neben gültigen ID-Dateien | Wirksame Grenzen ungeprüft |

Die bereits gemeldete Klasse betrifft alle ID-Dateien beim **abschließenden** Abgleich. Eine beim
laufenden Docker-Aufruf noch unvollständige Datei kann bis zur nächsten Stichprobe gültig werden.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `docs/plan/adr/belege/0241/` | Abgleich der Archivprojekte und Grenzen der Gesamtlaufzeit geprüft, ohne weiteren Befund |
| `referenzanwendung/src/durchstich/` | Archivmeldung sowie temporäre Schreibziele geprüft, ohne Befund |
| `tools/repo/` | Schreibschutz und Abgrenzung des gesteuerten Durchstichs von Keycloak geprüft, ohne Befund |
| `harness/` und `harness/sensors/` | Dokumentation der Schreibpfade und Messziele geprüft, ohne weiteren Befund |

## Summary

| Kategorie | Anzahl offener Befunde |
|---|---|
| HIGH | 1 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Wirksame Grenzen ungeprüft.

## Verdikt

**Merge-blockierend:** ja. F-2 bleibt im genannten Umfang beim Implementer. Keine neuen Befunde.
Keine Laufprüfung, Verifikation, Annahme der ADR oder Freigabe.
