# Review-Report: slice-347 — Nachschau — 2026-12-15

**Review-Art:** Code, gezielte Nachschau gegen Slice-Plan, Spezifikation, ADRs und Hard Rules.

**Gegenstand:** `slice-347`, Diff von `42e22cff455bb3332a24b78f573f3b3e388ee128` bis
`2cb6c893739114a1bfbc48245fa3f20fe137018c` auf Hauptzweigbasis `615c79822ac2079d011edc85672e8c39232f4890`.
Erstbericht `docs/reviews/2026-12-15-slice-347-review.md` in `8bbb0711f68023989da18f2bc5f543cd68995987`.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 ·
**Modell:** GPT-6 (Codex) · **Datum:** 2026-12-15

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

- Slice-347 §§1 und 3, Welle 011 §5 und der Erstbericht mit F-1 bis F-5. Die Architektur beschreibt Transaktionen,
  Driven Adapter und Mandantenisolation in `ARC-002`, `ARC-009` und `ARC-072`. Slice-448 trägt Zuordnungen
  bestehender Fälle in den angrenzenden Persistenzbereichen.
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) und
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung).
  `SPEC-300` Nr. 5, `SPEC-441` Nr. 2, `SPEC-446` Nr. 2 und 3, `SPEC-470` Nr. 4 sowie `SPEC-539` und
  `SPEC-542` Anm. 10.
- [ADR-0022](../plan/adr/0022-mandantenfaehigkeit-gemeinsame-tabellen.md),
  [ADR-0038](../plan/adr/0038-postgresql-als-produkt-des-persistenzadapters.md) und
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) zur Persistenz und Transaktionsführung.
- [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) zu Messung und Prüfgrenzen.
- `AGENTS.md` §§3, 4 und 6. Die Reviews zu slice-419, slice-426, slice-429, slice-439 und slice-421 dienen
  dem Abgleich von Fallbeleg, Rollenübergabe und Generator- bzw. Integrationsnachweisen.

---

## Findings

Keine neuen Findings. Die Ausgänge der fünf Erstbefunde stehen in der folgenden Tabelle.

| Erstbefund | Ausgang | Nachschau |
|---|---|---|
| F-1 · HIGH · Typentscheidung in der JDBC-Naht | geschlossen | `JdbcRecordMetadata` delegiert rohe Werte von `ResultSetMetaData` einzeln. `RecordColumn.columns` entscheidet nach der Typzuordnung über das Auslesen von Präzision und Skala. Das Dezimalorakel liest die Spaltenform durch die Fake-Naht und prüft darstellbare Werte, Überlauf sowie nicht darstellbare Skala. Die beiden Metadatenmutationen sind rot. |
| F-2 · MEDIUM · Tag nennt mehr, als der Fall prüft | geschlossen | `technische Ausnahmen und Verletzungen ohne Serverfeld bleiben ursprüngliche SQL-Fehler` beobachtet die Identität der weitergereichten SQL-Ausnahme. Die Tag-Zeile zur Transaktionswirkung ist entfernt. Diese Wirkung tragen weiterhin `PostgresUnitOfWorkTest` und `PersistenzVertragsfaelleTest`. Die frühere Einzelprobe zur Fehlerweitergabe steht als technische Beobachtung außerhalb der normativen Matrix. |
| F-3 · MEDIUM · Interne Aufrufsequenz als Portzusage gezählt | geschlossen | Das Savepoint-Modell erfasst die gehaltene Schlüsselmenge. Die Tests vergleichen gelieferte Sätze und Schlüssel nach geänderter Mitgliedschaft, nach bloßer Neusortierung und bei neu sichtbaren Zeilen. Die zulässige Neusortierung bleibt grün. Die Freigabeaufrufe und der Sperrversuch am Anlageschlüsselfragment sind technische Beobachtungen. Der Pflichtspaltenfall beobachtet Tabelle und Constraint und trägt nur `SPEC-446` Nr. 3 g). |
| F-4 · MEDIUM · Bestehende Katalog-Kompatibilität als Portzusage gezählt | geschlossen | Der getaggte Fall hält die deklarierten Spaltenformen einschließlich `varchar` und begrenztem `numeric`. `bestehende Katalogformen bleiben typstabil` behandelt `bpchar`, `int2`, `int4` und unbeschränktes `numeric` als separaten technischen Nachweis. Die vier Varianten sind aus dem normativen Zähler herausgenommen. |
| F-5 · MEDIUM · Tragende Stelle ohne Fall | geschlossen | Die lokale DDL-Probe erlaubt SQL-NULL für `active`. Der PostgreSQL-Fall liest erst geschriebenes `false`, setzt dieselbe Spalte per CAS auf SQL-NULL und liest diesen Wert im Datensatz zurück. Bei Wegfall von `wasNull()` im BOOLEAN-Getter liefert der reale Lauf an genau dieser Stelle `false` statt SQL-NULL. |

Die Auswahl der JDBC-Setter und die Nullabbildung primitiver Getter übersetzen die JDBC-Repräsentation.
Die Typentscheidung zu Präzision und Skala liegt nach Nr. 7 von
[ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md)
oberhalb dieser Zuordnung. Nr. 8 bindet eine Klassenausnahme an den gesonderten Nachweis der Zweigfreiheit. Die
JaCoCo-Auswertung für `JdbcRecordRows` zählt vier Zuordnungszweige. Sämtliche JDBC-Klassen zählen im Modul.

## Laufbelege

- `mutationen/review/altbelege.tsv` bindet 67 ältere Einzelproben. Die Nachschau hat die alten und aktuellen
  Quellblobs, die beiden identischen Fallkörper-Hashes und das jeweilige grüne sowie rote JUnit-Orakel auf JDK 21
  und 25 abgeglichen. Der Fake vergleicht dieselben SQL-Aufträge, Parameter und Advisory-Identitäten. Die von
  diesen Store- und Query-Fällen gelesenen Text- und Ganzzahlmetadaten tragen dieselben Werte über die neue Naht.
  Die direkten Wert- und JSON-Fälle führen ihr Orakel ohne SQL-Fake aus.
- `mutationen/review/neubelege.tsv` bindet 24 Einzelvarianten mit je einem Patch-Hunk. Die Nachschau hat
  Patch-SHA-256, Quellblob auf der Probenbasis und am Prüfstand sowie je vier JUnit-Orakel abgeglichen.
  19 normative und vier technische Varianten sind auf beiden JDKs rot. Der Vergleich derselben Schlüsselmenge
  bei geänderter Reihenfolge ist auf beiden grün. Die Probenbasis ist in §3 mit ihrem Vorgänger auf `main`
  und den Dokumentationspfaden der nachträglichen Sensorzuordnung belegt.
- Der isolierte Patch `mutationen/review/rot.patch` entfernt allein die BOOLEAN-Nullabfrage. Das grüne und
  das rote JUnit-XML benennen denselben Fall. Der reale PostgreSQL-Gegenlauf meldet 139 Fälle, davon genau
  einen Fehler. Die Fehlermeldung unterscheidet `active=null` von `active=Bool(value=false)`. Der grüne
  PostgreSQL-Lauf belegt 139 JUnit-Fälle und 109 Integrationsvertragsfälle.
- Der Implementer-Lauf `review-final-vollgate.log` hat auf `2cb6c8937` Exit 0. Die Inhalts- und
  Stempeltabelle bestätigt denselben Kopf und Hash, fünf gültige Integrations- und Generatorstempel,
  558 bestandene Vertragsfälle und eine grüne Umzugsbilanz mit einem Paar. Die aktuelle Fallliste enthält
  2.094 Fälle mit Kennung, 511 Festlegungen ohne Beleg und null Formbefunde. PostgreSQL erreicht
  33,2 Prozent Zeilen und 34,2 Prozent Zweige bei einer Untergrenze von 30.

Die Nachschau hat vorhandene Rohbelege gelesen. Eine unabhängige Verifikation folgt als eigener Lauf.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| PostgreSQL-Adapter und Testnaht | Geprüft, ohne Befund. Portsignaturen, Geltungsraumprüfung und dieselbe Transaktionsverbindung tragen den Diff. Abfrage, Bindung und Spaltenabbildung liegen in der JDBC-Klasse. Katalogentscheidung und Wertsemantik liegen oberhalb. |
| Unit- und Integrationsorakel | Geprüft, ohne Befund. Der interne Fake trägt die Unit-Orakel, der PostgreSQL-Lauf die echte NULL-, Sperr- und Constraint-Wirkung. |
| Sensoren nach `AGENTS.md` §4 | Geprüft, ohne Befund. Testquellen, beide Einträge im Sensorindex und die Beschreibungen für Unit- und Integrationslauf stehen gemeinsam in `7473b063a`. Die späteren Formatkorrekturen tragen dieselbe Prüfbindung im Sensorindex. |
| Spec, Stempel und Coverage-Konfiguration | Geprüft, ohne Befund. `SPEC-539` und die Gate-Konfiguration führen dieselbe Untergrenze. Sämtliche JDBC-Klassen zählen im Modul. Der Laufbeleg entspricht dem gebundenen Inhalt. |
| Teststufen und E2E-Auslöser | Geprüft, ohne Befund. Der tatsächliche Pfaddiff gegenüber `615c79822` enthält keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7. |
| Plan, Dokuform und Commit-Bezüge | Geprüft, ohne Befund. Der Korrekturpfad benennt Vorgänger und betroffene Dateien. Die Code-Diffs und die Sensorbeschreibung enthalten keine Inline-Suppression. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen. F-1 bis F-5 des Erstberichts sind geschlossen.

## Verdikt

**Merge-blockierend:** nein.

**Übergabe:** Der geprüfte Kopf geht zur unabhängigen Verifikation. Die Closure erhält die Befundklassen
des Erstberichts und die dokumentierten Ausgänge für §7.
