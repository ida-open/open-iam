# Review-Report: Slice 474 — 2026-12-16

**Review-Art:** Code und begleitende Dokumentation gegen Slice-Plan und Konventionen.

**Gegenstand:** `slice-474`. Erster geprüfter Technikstand `33e486599485abf04c235edcab34747e1b6394c4`
auf Anspruchsbasis `d12718ce89f2479461a0620549c123689954fea5`. Zweiter geprüfter Stand `505e76353`
mit festen SQL-Abfragen und dem geprüften Vorschlag für die JDBC-Klassenausnahme.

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

- Slice 474 §1 bis §3 und §5, der Pfadabgleich mit Slice 350 sowie der Quell-, Sensor- und Plan-Diff.
- Mandantenbindung und Wiederanlauf.
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf).
- `SPEC-402` Nr. 3 b), `SPEC-441` Nr. 2 und 5, `SPEC-513` Anm. 6 Nr. 3, `SPEC-537` Anm. 8 Nr. 5 a) und
  `SPEC-542` Anm. 10. [Spezifikation](../../spec/specification.md)
- PostgreSQL-Adapter, persistente Outbox und Transaktionsführung. [Architektur](../../spec/architecture.md)
- Adapter, Scope, Coverage, JDBC-Rand und Integrationspflichten.
  [ADR-0038](../plan/adr/0038-postgresql-als-produkt-des-persistenzadapters.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md).
- `AGENTS.md` §3.6 bis §3.8, §4 und §6 sowie die Reviews zu
  [Slice 426](2026-12-14-slice-426-review.md) und [Slice 473](2026-12-16-slice-473-abschluss-review.md).

---

## Findings

Die Klassifikation folgt `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Messung 2 fügte der öffentlichen Store-Klasse einen auf der JVM sichtbaren Konstruktor mit `Function2` hinzu. Die bereits veröffentlichten JVM-Felder `MAX_FETCH_SIZE` und `EVENT_ORDER` fehlten an dieser Klasse. | Slice 474 §2 · stabile öffentliche Schnittstelle | `PostgresOutboxStore.kt` in Messung 2 · „internal constructor“ | ja · Vergleich der JVM-Deskriptoren und Konstanten mit `javap` | Refactoring ändert veröffentlichte JVM-Oberfläche |

| Finding | Ausgang der Nachschau |
|---|---|
| F-1 | Geschlossen auf `33e486599`. `PostgresOutboxStore` behält den parameterlosen Konstruktor, die Portmethoden sowie alle drei Konstanten mit ihren Werten. Die Injektion sitzt im internen `OutboxReader`. Der Vergleich mit JDK-21-`javap -public -s -constants` ist nach Herausnahme der zwei nachweislich `ACC_SYNTHETIC` markierten bisherigen `access$`-Getter und leerer Zeilen bytegleich. |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Abfragen und Parameter | Geprüft, ohne offenen Befund. Der zweite Stand wählt den Seitenzugriff im internen `OutboxReader`. Drei feste Seitenabfragen entsprechen nach Normalisierung der Leerzeichen den bisherigen Selects. Mandanten- und Statusfilter, Projektion und Keyset-Ordnung bleiben je Zugriff erhalten. Die Einzelspur verwendet denselben SQL-Text. Die Seiten setzen `fetchSize` vor dem Mandantenparameter. Die Fortsetzung bindet UTC-Mikrosekunde, Nanosekundenrest und Ereigniskennung an Position 2, 3 und 4. Die Einzelspur bindet Mandant und Ereigniskennung an Position 1 und 2. |
| Transaktion und Ressourcen | Geprüft, ohne offenen Befund. Der Reader bindet den Zugriff vor der Limitprüfung an die laufende Mandantentransaktion. Jeder Zugriff führt genau einen Select aus. Der Callback läuft innerhalb der beiden `use`-Blöcke. Der Cursorschritt, das Überspringen fachlich unbrauchbarer Zeilen sowie die Abbruchgrenze bleiben erhalten. Die Einzelspur liest die Metadaten ohne Nutzinhalt. |
| JVM-Oberfläche und fachlicher Umfang | Geprüft, ohne offenen Befund. `PostgresOutboxStore` bleibt im Patch für feste Abfragen unverändert. Damit bleiben der öffentliche parameterlose Konstruktor, die JVM-Konstanten und die Portmethoden aus dem ersten geprüften Stand erhalten. Die Schreib-, Versand- und Löschpfade behalten SQL und Bindestellen. Die geteilte Zeitbindung übernimmt UTC-Mikrosekunde und Nanosekundenrest über `Instant.postgresTimestamp()`. |
| Unit-Orakel und Sensoren | Geprüft, ohne offenen Befund. Der fünfte Fall beobachtet die separate erste Seite ohne Anker, eine bearbeitete unversandte Zeile und den einzelnen Cursorschritt bei Limit eins. Die übrigen Fälle beobachten Fortsetzung, unbehandelte Seite, Limit und Spur, einschließlich der vorhandenen Text- und JSONB-Ursprünge, Headerformen und optionalen Werte. Das Fake trägt die Auswahl und Werte an der Lesenaht. Die physische SQL-Wirkung trägt der native Adapterlauf. Die Vertragszelle in `harness/README.md` umfasst 198 Zeichen. Die Sensorbeschreibung führt die drei Seitenzugriffe und die Einzelspur. |
| JDBC-Klassenausnahme | Geprüft, ohne offenen Befund. Die physische Klasse `JdbcOutboxReadAccess` führt feste Abfragen aus, bindet Parameter und verwaltet deren JDBC-Ressourcen hinter dem schmalen Modulinterface. Der TSV-Pfad und sein Dateistamm treffen gemäß `SPEC-537` Anm. 8 Nr. 5 a) genau diese JVM-Klasse. Die archivierte Klassenmessung weist 0/22 Zeilen und 0/0 Zweige aus. Der separat aufgelöste `JdbcOutboxCursor` bleibt mit 0/25 Zeilen und 0/9 Zweigen im Nenner. Auswahl und fachliche Abbildung im Reader zählen weiter. Der TSV-Vorschlag enthält für die eine Klasse den Grund `trägt der Durchstich`. Die Untergrenze der PostgreSQL-Persistenz beträgt 65 %, das Ziel 80 %. |
| Abgrenzung zu Slice 350 und Slice 476 | Geprüft, ohne offenen Befund. Slice 474 liefert die Outbox-Lesenaht und ihren Nachweis. Die übrigen Persistenzfälle und die 80-%-Abnahme gehören zu Slice 350. Die Happy-/Negative-Fälle zu [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung), deren Katalogfixtures und beide Matrixabgänge gehören zum getrennten Diff und Review von Slice 476. |
| E2E-Auslöser | Am ersten Technikdiff und an der Fortsetzung mit dem Klasseneintrag geprüft, ohne Befund. Betroffen sind PostgreSQL-Adapter und Unit-Tests, Plan-, Sensor- und Matrix-Markdown, erzeugte Stempel und der einzelne Eintrag für das Coverage-Gate. `referenzanwendung/`, E2E-Skripte und der Rahmen nach `SPEC-513` Anm. 6 Nr. 3 liegen außerhalb dieser Änderungen. Damit ergibt sich aus dem geprüften Umfang kein Auslöser nach `SPEC-542` Anm. 10 Nr. 7. |

### Beobachtete Laufbelege

Der erste geprüfte Technikstand hat jeweils vier bestandene `PostgresOutboxReadTest`-Fälle auf JDK 21 und 25.
Die gemessene Modulabdeckung umfasst 2.223/3.264 Zeilen und 1.337/1.994 Zweige. Die 389 bis 80 %
fehlenden Zeilen folgen aus der damaligen Messbasis. `JdbcOutboxReadAccess` hatte sechs JaCoCo-Zweige und
zählte in diesem Stand zur Modulmessung. Für die damalige PostgreSQL-Persistenzeinheit liegen 143 tatsächlich
ausgeführte Integrationsfälle, der geprüfte native Stempel sowie 495 Matrixpositionen ohne Nachweis und null
Matrixbefunde vor. Der Vertragsbeleg führt 558 bestandene Fälle aus übernommenen Testkit-Einheiten.

In der Vorabmessung mit den festen SQL-Abfragen und vor dem Klasseneintrag weisen die XML-Suiten auf JDK 21
und 25 jeweils fünf `PostgresOutboxReadTest`-Fälle ohne Auslassung oder Fehler aus. Der gemessene Modulwert
beträgt 2.227/3.269 Zeilen und 1.339/1.990 Zweige. `outbox-klassenzweige.tsv` belegt die Werte der beiden
JDBC-Klassen. Der reguläre `make integration-test` endete für diesen Quellenstand um 17:41:24 MEZ mit Exit 0.
`native-junit.tsv` summiert 143 ausgeführte PostgreSQL-Persistenzfälle ohne Fehler oder Auslassung. Darunter sind
die nativen Outbox-Fälle für erste Seite, Keyset-Fortsetzung und Einzelspur sowie der Outbox-Persistenzvertrag
mit der Bearbeitungsseite. Die Ausnahmeklasse erfüllt damit Klassenform, Nullzweigkriterium und fachlichen
nativen Nachweis. Der Verifier bindet die Quittung, finalen Modulwerte, Stempel und Vollgate an den Liefercommit.

## Summary

| Kategorie | Anzahl | Offen am geprüften Quellstand |
|---|---:|---:|
| HIGH | 0 | 0 |
| MEDIUM | 1 | 0 |
| LOW | 0 | 0 |
| INFO | 0 | 0 |

**Finding-Klassen dieses Laufs:** Refactoring ändert veröffentlichte JVM-Oberfläche.

## Verdikt

**Merge-blockierend:** nein im Code-Review. F-1 ist geschlossen. Der Ausnahmeeintrag für die exakt gemessene
physische JDBC-Klasse ist fachlich bestätigt.

**Übergabe:** Der Reviewer prüft Diff, Plan, Vereinbarungen und Hard Rules. Der Verifier hält die DoD, den
exakten Lieferdiff, die nativen Prüfträger und die Gültigkeit von Stempeln und Vollgate in seinem Bericht fest.
