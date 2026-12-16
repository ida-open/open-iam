# Review-Report: slice-338-objekt-und-befehlsspeicher-der-postgresql-persistenz-abdecken — 2026-12-16

**Review-Art:** Code-Review mit gezielter Nachschau.

**Gegenstand:** Teillieferung von `slice-338`. Erstprüfung `4276aa845..ca9177565`.
Erweiterung und Nachschauen auf `395394017`, `eb8e1ea95` und `4a8ac7367`.
Der Lieferdiff umfasst `fd4f68976..4a8ac7367`.

**Skill:** `.harness/skills/reviewer.md` @ `3ec2742b8` · <!-- d-check:ignore (Repo-spezifischer Skill) -->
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

- `slice-338` §1 und §3, [Spezifikation](../../spec/specification.md) mit `SPEC-441`, `SPEC-443`, `SPEC-539`
  und `SPEC-542`.
- [Architektur](../../spec/architecture.md) mit `ARC-009`, `ARC-027`, `ARC-064` und `ARC-072`.
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) und
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung).
- [ADR-0038](../plan/adr/0038-postgresql-als-produkt-des-persistenzadapters.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7,
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 und 8,
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 und 6 und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §3.7, §3.8 und §4. Vorherige Review-Befunde aus `slice-348`.

---

## Findings

Die Klassifikation folgt `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Mandant an neuer Naht unbeobachtet | §3 | Befehle und Protokoll | ja | Tragende Stelle ohne Fall |
| F-2 | LOW | KDoc sagt weitergehende Prüfung zu | §3.7 | Protokollseite | ja | Tag nennt mehr als der Fall prüft |
| F-3 | MEDIUM | Argumentabweisung unbeobachtet | §3 | Vier Adapterpfade | ja | Tragende Stelle ohne Fall |

**F-1.** Auf `ca9177565` erfassten `CommandBatchProbe` und `DeletionLogProbe` das Mandantenargument ihrer Aufträge
nicht. Der Plan sagt zu, dass der Unit-Fall die Weitergabe des jeweiligen Aufrufmandanten beobachtet. `make test`
trägt die Assertions für den Mandanten in den gebundenen Aufträgen.

**F-2.** Auf `ca9177565` nannte `PostgresObjectDeletionLogTest` bei der ausstehenden Seite „Seitengröße und
Reihenfolge der ausstehenden Einträge“. Der Test prüfte das übergebene Limit und den Erhalt der gelieferten Folge.
Die tatsächliche Abfrage und ihre Reihenfolge trägt der PostgreSQL-Fall `PERS-CT-22`.

**F-3.** Auf `395394017` blieb offen, ob die Unit-Fälle die in §3 zugesagte Prüfung des Mandanten im Argument
beobachten. Der Anker ist „Der Unit-Fall beobachtet den Argumentvergleich“. `make test` trägt die Assertions zur
Abweisung und zum Ausbleiben des Speicherauftrags in den vier Adapterpfaden.

## Nachschau

| Befund | Ausgang | Beleg |
|---|---|---|
| F-1 | Behoben in `395394017`. | Die Probes erfassen den Mandanten. Die Fälle prüfen ihn je aufgezeichnetem Auftrag. |
| F-2 | Behoben in `395394017`. | Der KDoc nennt Limit-Weitergabe und den Erhalt der gelieferten Reihenfolge. |
| F-3 | Behoben in `eb8e1ea95`. | Vier reguläre Fälle erwarten `ScopeViolation` und keinen SQL- oder Speicherauftrag. |

Die abschließende Sichtung auf `4a8ac7367` bestätigt diese drei Korrekturen. Der Plan ordnet die Unit-Fälle und
nativen Träger je Argument zu. Der Check `git diff --check fd4f68976..4a8ac7367` ist grün.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Hauptcode des PostgreSQL-Adapters | Keine weitere Vertragsabweichung im statischen Vergleich. |
| Unit-Quellen des PostgreSQL-Adapters | Keine weiteren Befunde zur geprüften Fallbindung. |
| Integration und DDL | Lauf auf der zusammengeführten Basis mit gültigen Belegen. |
| Sensoren und Coverage | Testbindung nachgezogen. Untergrenze von 40 % auf 50 % angehoben. |

Die internen Testnähte behalten die Transaktion des Aufrufers. Schlüssel, Zeitauflösung, Abfragefolge und
Erfolgsausgänge sind im Adaptervergleich für reguläre Werte gleich. Alle JDBC-Klassen zählen zur Modulmessung.
Auf dem zusammengeführten Stand meldete `make coverage-check` 50,7 % Zeilenabdeckung (1618/3190).
`make contract-test` meldete 558 PASS und `make spec-abdeckung` meldete 0 Befunde. Der Lieferdiff berührt
keinen E2E-Auslöser nach `SPEC-542` Anm. 10 Nr. 7.

`make integration-test-blf-persistence-postgresql` lief auf `a0292fbb4` mit Exit 0. Die 30 JUnit-Suites nennen
139 Tests auf JDK 21, ohne Fehler und übersprungene Fälle. Das Laufprotokoll nennt den frischen Integrationsstempel.
Sein Hash stimmt mit dem auf `4a8ac7367` eingecheckten Stempel überein. Die DDL-Einheit übernahm ihren gültigen PASS.
Seit dem Lauf änderten sich der Planabsatz zum Beleg und der Integrationsstempel.

## Summary

| Kategorie | Gefunden | Offen |
|---|---|---|
| HIGH | 0 | 0 |
| MEDIUM | 2 | 0 |
| LOW | 1 | 0 |
| INFO | 0 | 0 |

**Finding-Klassen dieses Laufs:** Tragende Stelle ohne Fall · Tag nennt mehr als der Fall prüft.

**Review-Urteil:** Die geprüfte Teillieferung auf `4a8ac7367` ist konform. Das Vollgate des Implementers
endete am 2026-12-16 um 04:32 MEZ mit Exit 0. Der Gate-HEAD-Stempel nennt `4a8ac7367`.
Die Belege für die einzelnen ausstehenden Gegenproben und der Abschluss von `slice-338` bleiben offen.
