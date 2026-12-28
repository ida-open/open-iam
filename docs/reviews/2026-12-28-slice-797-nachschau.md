# Review-Report: slice-797 — 2026-12-28

**Review-Art:** Nachschau
**Gegenstand:** slice-797, Korrektur `ef2185dfe` und Ergänzung `307e1f151` nach dem Erstbericht.

**Skill:** `.harness/skills/reviewer.md` @ 18 · **Modell:** Codex · **Datum:** 2026-12-28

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

- slice-797 §1 bis §4, `AGENTS.md` §3, Reviewer-Skill und Befunde aus slice-434, slice-615, slice-772 und slice-796.
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation).
- `ARC-006`, `ARC-061`, `ARC-083`,
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md),
  [ADR-0043](../plan/adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md),
- [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md) und
  [ADR-0237](../plan/adr/0237-eintrag-der-auswahlliste-ohne-treffer.md) zur Sollform.
- Erstbericht slice-797, Suche nach `attribute.read`, `customPolicy`, `findByAttribute`, `PSEUDONYM_QUERY`,
  `E2E-039`, `SEC-29`, `PSEUDO-E2E-016`, `correlationId`, `Basiskomposition` und `JVM-MEMBER`.
  Gelesen gegen `SPEC-042` h), `SPEC-126`, `SPEC-238` Nr. 3, `SPEC-300`, `SPEC-382` und die genannten Falltabellen.
  Statische Nachschau im getrennten Arbeitsbaum. Die Nachweise für beide JDKs prüft die Verifikation.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Geschlossen. Die eigene Policy aktiviert die Attributfragen ebenso wie das Modell. Die Probe antwortet am lesbaren Objekt mit HIDE und verlangt für Treffer und Nichttreffer denselben Abbruch, die letzte Frage samt Objekt und Attribut sowie beide Ablehnungsereignisse. | `SPEC-126`, `SPEC-238` Nr. 3 c) | `Basiskomposition.kt` · `tenantPolicyEnabled || customPolicy != null`, `PseudonymSchluesselabgleichDurchstichTest.kt` · `requests.last().resource.attributeId` | ja, `make e2e-embedded` | Attributrecht an die Wahl der Policy gebunden |
| F-2 | MEDIUM | Geschlossen. Der Marker und die Form stehen gegen den Mitschnitt von Java-Log und beiden Ausgabewegen sowie gegen die Einträge des Telemetrieports. Der zweite Aufrufblock prüft alle drei ungültigen Kennungen in Kontext und Eingabe. | Q10 und Q12, `SEC-73`, `E2E-039` | `PseudonymSchluesselabgleichDurchstichTest.kt` · `val output = recordOutputs { checkSelection(w, ids, setup) }` und `assertFalse(output.any { bad in it })` | ja, `make e2e-embedded` | Zusage weiter als Testorakel |
| F-3 | MEDIUM | Geschlossen. Der Ausfall der eigenen Policy führt bei beiden Arten je Aufruf zu exakt einem abgewiesenen Suchereignis mit dem Fehlercode der Policy. | Q16 | `PseudonymSchluesselabgleichDurchstichTest.kt` · `before + "REJECTED POLICY_UNAVAILABLE"` | ja, `make e2e-embedded` | Zusage weiter als Testorakel |
| F-4 | MEDIUM | Geschlossen. Die PostgreSQL-Probe unterscheidet zwei Zeitpunkte mit einer Mikrosekunde Abstand und verlangt für beide Schreibweisen der Zahl dieselbe Kennungsfolge. | Q3, Q4 | `PseudonymSchluesselabgleichDurchstichTest.kt` · `firstTime.plusNanos(1000)` | ja, `make e2e-embedded` | Zusage weiter als Testorakel |
| F-5 | MEDIUM | Geschlossen. Vor und nach dem einzigen sichtbaren Treffer steht jeweils ein unsichtbarer. Bei Seitengröße eins endet die Auswahl an diesem Treffer ohne Cursor. | Q6, Q17 | `ModelRecalculationPostgresTest.kt` · `checkPage(2, query("vorne").copy(limit = 1), listOf(shown))` | ja, `make e2e-embedded` | Zusage weiter als Testorakel |
| F-6 | MEDIUM | Geschlossen. Die Probe sperrt den Mandanten, prüft den Code und vergleicht nach der Freigabe den Auditbestand mit dem vor der Sperre. | Q20 | `PseudonymSchluesselabgleichDurchstichTest.kt` · `assertEquals(ErrorCode.TENANT_SUSPENDED` | ja, `make e2e-embedded` | Zusage weiter als Testorakel |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-engine` | Geprüft, ohne Befund. Das Testkit liegt beim Vertragsverbraucher. Die Testdoppel beachten Cursor und Grenze auch für die 101 Datensätze von Q19. |
| `blf/testing/blf-testing` | Geprüft, ohne Befund. Der vorhandene Testklassenpfad bindet die Engine. Der Aufbau reicht die Suche an die echte Komponente, stellt den Objektbestand selbst und prüft beide Fallkennungen. |
| `docs/plan/planning/in-progress` | Geprüft, ohne Befund. Q1 unterscheidet jetzt die Formprüfung je Eingang von zwei zulässigen verschiedenen Kennungen. |
| `referenzanwendung/src/main` | Geprüft, ohne weiteren Befund. Im Konstruktor bindet die Auswahl die eigene Policy ein. Die Erzeugung der Speicher und die gemeinsame Instanz für die Standursachen bleiben an ihren Wirkungsorten. |
| `referenzanwendung/src/durchstich` | Geprüft, ohne weiteren Befund an Mandantenstatus, Fehlentscheidungen und Seiten. Eine ausdrückliche Verbotsregel trennt den dritten Principal von den übrigen vier. |
| `tools/repo/process-proof` | Geprüft, ohne Befund. Der Vergleich der beiden Schlüssel vor dem Tabulator ergibt denselben Eigentümer, Namen und JVM-Deskriptor. |

**Konstruktorprüfung.** `JvmProofPolicy.java` erfasst `Basiskomposition.<init>` samt Körper.
Vom Startstand bis zur Korrektur ändert sich in `soll.tsv` nur der Hash des Hauptkonstruktors.
Der letzte Parameter bleibt `PolicyPort`, der Rückgabetyp `V`. Im Körper entsteht die Auswahl mit den vorhandenen Ports,
dem zusätzlichen Zweig für eine eigene Policy und den Suchformen des vorhandenen Schlüsselanbieters.
Der Konstruktor mit Masken und die Auswahlliste bleiben gleich. Die Nachschau beurteilt die Quellen und den Soll-Diff.
Die Prüfung des erzeugten Bytecodes liegt bei `make process-proof-check`.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** nein. F-1 bis F-6 sind geschlossen.

**Übergabe:** Verifier zur Prüfung der Belege.
