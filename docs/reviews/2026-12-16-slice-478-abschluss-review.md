# Review-Report: Slice 478 — 2026-12-16

**Review-Art:** Code und begleitende Dokumentation gegen den Slice-Plan und die Konventionen.

**Gegenstand:** `slice-478` auf der veröffentlichten Anspruchsbasis `fd91fa72ff01761f2d153e70af08bb4d67e0f8a6`.
Quellstand `81e2bd2079dd3fd3b24806414a0fb36d3b51de5e`, geprüfter Technikstand mit aktualisierter Matrix und
Stempeln `17cf49d33a2aa1946fc98b50f2af8766ce417df9`. Geprüft sind Diff, JVM-Oberfläche, Tests,
JDBC-Klasseneintrag und die beobachteten Laufbelege.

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

- `slice-478` §1 bis §5 und §8. Ausgelieferte Lesenaht aus `slice-474` und offene Restabnahme aus `slice-350`.
- Mandantenbindung und Wiederanlauf.
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf).
- `SPEC-441` Nr. 2 g), Nr. 4 d) und Nr. 5, `SPEC-537` Anm. 8 Nr. 5 a) sowie `SPEC-542` Anm. 10.
  [Spezifikation](../../spec/specification.md)
- `ARC-009` und `ARC-057` für Persistenzadapter und Outbox.
  [Architektur](../../spec/architecture.md)
- Teststufen, Klassen- und Stempelbindung.
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §3.6 bis §3.9, §4 und §6. Vorbefunde zur JVM-Oberfläche und zum Umfang eines JDBC-Ausnahmeeintrags
  aus dem Review der Outbox-Lesenaht in `slice-474`.

---

## Findings

Die Einordnung folgt `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | LOW | Der Anspruchsplan bezeichnet die Aufrufertransaktion als bereits mandantengebunden. `tx.jdbc(tenantId)` erlaubt den gewählten Mandanten auch im Installationsgeltungsraum. | `SPEC-441` Nr. 2 g), `PERS-CT-18` | `slice-478` §1 · „bereits mandantengebundene Aufrufertransaktion“ | ja · Abgleich mit `JdbcTransaction.connectionFor` und dem nativen Portvertrag | Beschreibung reicht über das Orakel hinaus |
| F-2 | LOW | Das KDoc für beide Löschoperationen verweist allein auf die Outbox-Aufbewahrungsregel. Die beobachtete Löschung `eraseTenant` gehört zu Nr. 4 d). | `SPEC-441` Nr. 4 d) und Nr. 5 a), [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 6 | `PostgresOutboxWriteTest.kt` · „Die Löschwege geben Frist und Limit weiter“ | ja · Abgleich der beiden Portaufrufe und ihrer Klauseln | Beschreibung reicht über das Orakel hinaus |
| F-3 | MEDIUM | Die Matrix von `81e2bd207` führt die PostgreSQL-Integration nach Änderung des Unit-KDocs als „nicht bewertet“. Der erste erfolgreiche native Lauf gehört zum vorherigen Eingangshash. | `SPEC-537` Anm. 8 Nr. 5 a), `SPEC-542` Anm. 10 Nr. 6 a), `AGENTS.md` §3.8 | `docs/developer/spec-abdeckung.md` · `integration-blf-persistence-postgresql-jdk21` | ja · PostgreSQL-Integrationslauf nach der KDoc-Korrektur und erneute Matrix | Aussage über den Messumfang hinaus |

F-1 und F-2 sind im Technikcommit geschlossen. §1 führt beide zulässigen Transaktionsgeltungsräume.
Das KDoc bindet die Versandlöschung an Nr. 5 a) und die Mandantenlöschung an Nr. 4 d).
Die Sensorzelle umfasst 200 Zeichen und behält die bestehende Backoff-Prüfung.
F-3 ist auf `17cf49d33` geschlossen. Der native Stempel und die erzeugte Matrix entsprechen bytegleich den
Belegen des regulären Wiederholungslaufs. Der Folgecommit ändert nur die Matrix, den nativen Stempel und die
beiden Coverage-Stempel für PostgreSQL-Persistenz und Referenzanwendung.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Öffentlicher Store und Zuständigkeit | Geprüft, ohne offenen Quellbefund. Der Store delegiert vier Schreiboperationen und behält seinen parameterlosen Konstruktor, die Outbox-Portmethoden, `MAX_FETCH_SIZE`, `EVENT_ORDER` und `SENT_ORDER`. Reader, `append` und gemeinsame Zeitbindung entsprechen dem veröffentlichten Stand. Der unabhängige Vergleich mit gepinntem JDK-21-`javap -public -s -constants` ist bytegleich. |
| SQL, CAS und Löschreihenfolge | Geprüft, ohne Befund. Alle vier SQL-Texte stimmen nach Auflösung der String-Konstanten und der früheren Interpolation bytegleich mit dem Ausgang überein. `markHandled` behält die Prüfung auf beide leeren Zeitmarkierungen. `markSent` behält die Versandprüfung und entfernt dieselben Inhalts- und Bearbeitungsspalten. `purgeSent` hält die inklusive Versandzeitgrenze und Versandordnung, `eraseTenant` hält Ereignisordnung und Limit. Beide Löschoperationen führen den Batch mit `FOR UPDATE` und die Löschung über Mandant und Ereigniskennung in einem Statement durch. |
| Parameter und Ressourcen | Geprüft, ohne Befund. Markierungen binden UTC-Mikrosekunde und Nanosekundenrest an 1 und 2, Mandant und UUID an 3 und 4. Purge bindet Mandant an 1, beide Zeitelemente an 2 und 3 und Limit an 4. `eraseTenant` bindet Mandant und Limit an 1 und 2. Der Binder entleiht die Connection aus derselben Aufrufertransaktion, speichert sie je Zugriff und schließt über `use` allein das jeweilige Statement. Geltungsraumprüfung und Rücknahme bleiben bei der vorhandenen Transaktion. |
| Fachlogik und Unit-Orakel | Geprüft, ohne offenen Codebefund. `OutboxWriter` bildet genau eine geänderte Zeile auf `true` ab. Der Fake erfasst die vollständigen Zeiten, Kennungen, Transaktion und Mandant sowie die Löschlimits und tatsächlichen Rückgabezahlen einschließlich null. Beide Löschpfade prüfen das Limit nach der Bindung und vor dem ersten Auftrag. Die Fälle beobachten bei null und negativem Limit die genaue `IllegalArgumentException` und ausbleibende Löschaufrufe. Der öffentliche Store beobachtet den vorgelagerten Bindungsfehler der Testtransaktion. |
| Native Prüfträger | Geprüft, ohne Befund auf Vertragsebene. `PERS-CT-01` umfasst Rücknahme nach jedem der vier Schreibaufrufe auf festgeschriebenem Ausgangsbestand. `PERS-CT-05` und `PERS-CT-13` tragen zuerst gesetzte und wiederholte Markierungen. `PERS-CT-18` trägt die Geltungsräume. `PERS-CT-23` trägt Löschanzahl, den inklusiven Stichtag, verbleibende Zeilen und die neutrale Markierungsrückgabe. Die nativen PostgreSQL-Fälle halten zusätzlich Nutzlastaussonderung, exakte Nanosekundengrenze, Keyset-Ordnung sowie `eraseTenant` mit Ergebnisfolge 2, 1, 0 und erhaltener Zeile des anderen Mandanten. |
| JDBC-Klassifikation | Geprüft, ohne Befund. `JdbcOutboxWriteAccess` enthält feste SQL-Texte, Bindung und Ausführung. Auswahl, Prüfung und boolesche Rückgabe liegen außerhalb der JDBC-Klasse. Die Ausnahme setzt die exakte JVM-Zuordnung, null gemessene Gesamtzweige und die tatsächlich bestandene PostgreSQL-Integration voraus. |
| Scope und E2E-Auslöser | Am exakten Technikdiff geprüft. Die vier Wege sind Teil dieses Slices. `slice-350` behält `append`, die übrigen fachlichen Persistenzorakel und die 80-%-Abnahme. Seine spätere Zielrechnung muss den veröffentlichten Schreibzuschnitt als Ausgang übernehmen. Der geprüfte Diff ändert weder `referenzanwendung/` noch E2E-Skripte oder den Rahmen nach `SPEC-513` Anm. 6 Nr. 3. Er enthält keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7. |

### Laufbelege

Die frische Ausgangsmessung auf `fd91fa72f` endete um 18:41:12 MEZ mit Exit 0. Für die PostgreSQL-Persistenz
liegen 2.234/3.247 Unit-Zeilen und 1.342/1.990 Zweige vor. Die Untergrenze beträgt 65 %.
Der Technikstand wird zunächst mit der JDBC-Klasse im Nenner gemessen.
Die Kandidatenmessung ohne weitere Ausnahme endete um 18:42:42 MEZ mit Exit 0. Die XML-Suiten auf JDK 21
und 25 zeigen je drei bestandene `PostgresOutboxWriteTest`-Fälle ohne Auslassungen und Fehler. Die Modulbilanz
beträgt 2.242/3.254 Zeilen und 1.346/1.988 Zweige. Die exakte Klasse `JdbcOutboxWriteAccess` zählt davon
0/21 Zeilen und 0/0 Zweige. `make contract-test` endete um 18:43:09 MEZ mit Exit 0.

Die PostgreSQL-Persistenzeinheit wurde tatsächlich ausgeführt und endete um 18:46:07 MEZ mit Exit 0.
Die archivierten JUnit-Suiten umfassen 143 bestandene Fälle ohne Auslassungen und Fehler. Enthalten sind
alle sieben Fälle von `PostgresOutboxStoreIntegrationTest`, der begrenzte `eraseTenant`-Fall aus
`OutboxUndNeuberechnungsspeicherIntegrationTest` und der Outbox-Vertrag in `PersistenzVertragsfaelleTest`.
Die Klassenform und die tatsächlich beobachtete native SQL-Wirkung belegen die fachliche Einordnung der
physischen JDBC-Klasse. Die nachfolgende KDoc-Korrektur änderte den Eingangs-Hash, da dieser den ganzen
Adapter-Projektpfad umfasst. Der kalte Wiederholungslauf auf dem exakten Quellstand `81e2bd207` endete
am 16. Dezember um 18:57:08 MEZ mit Exit 0. Die PostgreSQL-Persistenzeinheit lief mit 143 Fällen ohne
Auslassungen und Fehler. Die Vertragsprüfung führt 558 bestandene Testkit-Fälle. `make spec-abdeckung`
und `make stempel-check` endeten um 18:57:41 MEZ mit Exit 0. Die Matrix weist für die native Einheit
`Einheit PASS` aus. Die Quell- und Sensorpfade zwischen diesem Laufstand und `17cf49d33` sind bytegleich.

Der Folgelauf mit korrigiertem KDoc und dem neuen TSV-Eintrag endete um 18:47:27 MEZ mit Exit 0. Die Datei
`tools/repo/coverage/jdbc-ausnahmen.tsv` benennt den kanonischen Hauptquellpfad der Klasse
`io.github.pt9912.openiam.blf.persistence.postgresql.JdbcOutboxWriteAccess` genau einmal und enthält den Grund
`trägt der Durchstich`. Die Ausnahme zählt 21 unbedeckte Zeilen der physischen Klasse separat. Im Modul bleiben
2.242/3.233 Zeilen und 1.346/1.988 Zweige. Die Zahl der bis 80 % fehlenden Zeilen sinkt gegenüber der
Ausgangsmessung von 364 auf 362 im Nenner mit Schreibzugriff und auf 345 mit separat gezählter Schreibklasse.
Die Untergrenze beträgt 65 %. `SPEC-441` erhält zwei zusätzliche Unit-Fälle. Die Zahl der Festlegungen
ohne Nachweis beträgt weiterhin 492, der Sensor meldet null Matrixbefunde.

Die kalte Kompilierung hält die öffentliche JVM-Sicht bytegleich. `JdbcOutboxWriteAccess.class` und
`OutboxWriter.class` stimmen auch als Binärartefakte mit der warmen Messung überein. In den beiden betroffenen
Coverage-Dateien erneuert der Lauf je die Klassenzeile von `PostgresOutboxStore` mit tatsächlicher JaCoCo-Identität
und neuem Sondenvektor. Die Zahl gesetzter Sonden und die aggregierten Messwerte bleiben gleich.
Der Vollgate-Beleg enthält den Start auf `17cf49d33`. Der Abschluss gehört zur Verifikation.

## Summary

| Kategorie | Anzahl | Offen am geprüften Quellstand |
|---|---:|---:|
| HIGH | 0 | 0 |
| MEDIUM | 1 | 0 |
| LOW | 2 | 0 |
| INFO | 0 | 0 |

**Finding-Klassen dieses Laufs:** Beschreibung reicht über das Orakel hinaus · Aussage über den Messumfang hinaus.

## Verdikt

**Merge-blockierend:** nein im Code-Review auf `17cf49d33`. F-1 bis F-3 sind geschlossen.

**Übergabe:** Der Reviewer hält Code, Plan, Vereinbarungen und Hard Rules gegeneinander. Der Verifier
bindet DoD, Matrix, tatsächliche Lauf- und Stempelquittungen sowie den E2E-Auslöser an den Lieferstand.
