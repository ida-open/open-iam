# Review-Report: Slice 475 — 2026-12-16

**Review-Art:** Code und begleitende Dokumentation gegen Slice-Plan und Konventionen.

**Gegenstand:** `slice-475`, veröffentlichter Anspruch `7f5234edb04e2e57ca820aa71776f184913d8249`.
Der erste Technikcommit war `f5ecc43ab55de359f8919c3fb2a9b5cdc01b772e`. Die Nachschau umfasst
`c525ccee2477dbebc0c02595b65bb79f2f3a6eb8` mit dem aufgeteilten Unit-Diff, dem aktualisierten Plan,
der Sensorbindung sowie der erzeugten Matrix und den Stempeln.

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

- Slice 475 §1 bis §3, §5 und §8, Welle 011 und der Diff zur veröffentlichten Anspruchsbasis.
- Berechnete Attribute und Prozesse mit gebundenem Regelstand.
  [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse).
- `SPEC-030`, `SPEC-457` Nr. 1 und 2, `SPEC-463` Nr. 5, `SPEC-513` Anm. 6,
  `SPEC-542` Anm. 10 und `SPEC-545` Anm. 12. [Spezifikation](../../spec/specification.md)
- `ARC-003`, `ARC-004` und `ARC-019`. [Architektur](../../spec/architecture.md)
- Stempel, Teststufen, Testquelltext-Tags und E2E-Auslöser.
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §3.7, §3.8, §4 und §6 sowie die Reviews zu
  [Slice 472](2026-12-16-slice-472-abschluss-review.md) und
  [Slice 473](2026-12-16-slice-473-abschluss-review.md).

---

## Findings

Die Klassifikation folgt `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die neue Testmethode vergrößert `RecalculationTest` über die Klassenlängengrenze. Das Vollgate am ersten Technikcommit bricht bei `MAX_LINES_PER_CLASS` ab. | `MAX_LINES_PER_CLASS` in `make solid-check` | `RecalculationTest.kt` auf `f5ecc43ab` · „internal class RecalculationTest“ | ja · `make solid-check` | Testklasse überschreitet die Klassenlängengrenze |

| Finding | Ausgang der Nachschau |
|---|---|
| F-1 | Geschlossen auf `c525ccee`. Die bisherige Klasse ist bytegleich mit dem Anspruch. Die neue Klasse übernimmt die vollständige Methode samt Tag und nutzt dieselbe `RecalculationFixture`. Der erneute Eingangslauf bringt `make solid-check` ohne FAIL durch. |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `RecalculationRuleStandTest` und aktiver Regelstand | Geprüft, ohne offenen Befund. Der erste Objektaufruf erzeugt einen Nachberechnungsauftrag. Der gespeicherte Regelstand bleibt gleich, und die frische Komponente prüft ihn gegen das boolesche statt textuelle berechnete Zielattribut. Die gültigen Eingabefelder bleiben Text. Der Vergleich von Fehlercode und Typursache bindet das Orakel an die Regeltypprüfung. |
| `RecalculationRuleStandTest` und Transaktionsrücknahme | Geprüft, ohne offenen Befund. Der aktuelle Schreibpfad erreicht Objekt, Historie und Outbox vor der erneuten Typprüfung. Der Test vergleicht Objektbestand, Historie, Outbox, Befehlsbuch und Aufträge nach Rückkehr aus der Transaktion. |
| `ProcessStepEvaluationTest` und gebundener Stand | Geprüft, ohne Befund. Die bestehende Integritätsassertion lädt den gebundenen Stand und bleibt im Test erhalten. Danach verschwindet nur dessen Kataloginhalt. Die Auswertung erwartet für denselben gebundenen Stand `RULE_SNAPSHOT_UNAVAILABLE`, und der Test vergleicht die ausstehenden Schreiboperationen der Aufrufertransaktion vor und nach dem Versuch. |
| Plan und Sensorbindung | Geprüft, ohne Befund. Die Unit-Bindungen ordnen beide Fehlerzweige gezielt `SPEC-030` zu und unterscheiden sichtbaren Zustand nach Rücknahme von ausstehenden Schreiboperationen im Aufrufer. Die `make test`-Zelle misst 199 Zeichen. |
| Matrix und Stempel | Geprüft, ohne Befund. Der wiederholte Matrixlauf nennt beide konkreten Unit-Fälle mit `PASS`. Die drei Adapterstempel sind bytegleich mit den archivierten Laufbelegen. Der einzige Abgang aus der veröffentlichten Ausgangsmatrix ist `SPEC-030`. |
| Produktionsquellen, Portverträge und E2E-Auslöser | Geprüft, ohne Befund. Der Diff `7f5234edb..c525ccee` enthält zwei Unit-Testdateien, Plan-, Sensor- und Matrix-Markdown sowie erzeugte Stempel. Er berührt weder `referenzanwendung/` noch E2E-Skripte oder den Rahmen nach `SPEC-513` Anm. 6 Nr. 3. Damit liegt kein Auslöser nach `SPEC-542` Anm. 10 Nr. 7 vor. |

### Beobachtete Laufbelege

Der Vorablauf auf `d85f4f8dd314fb9e6fb8e44988fe5436ff1bce6d` mit dem Unit-Diff endete um 16:32:30 MEZ mit Exit 0.
Die Berichte beider JDKs führen 31 Fälle in `RecalculationTest` und fünf in `ProcessStepEvaluationTest`,
jeweils ohne Auslassungen und Fehler. Die Fallliste führt beide konkreten Methoden als Unit-`PASS` zu `SPEC-030`.
Der Unit-Diff ist bytegleich mit dem Unit-Anteil von `7f5234edb..f5ecc43ab`.

Die Läufe auf der Anspruchsbasis mit Unit-Diff endeten laut `native-exits.tsv` jeweils mit Exit 0 für
`make contract-test`, `make integration-test`, `make spec-abdeckung` und `make stempel-check`. Der Vertragsbericht
weist 558 bestandene Fälle aus übernommenen Testkit-Einheiten aus. Die Integrationsberichte zeigen acht gelaufene
Archivfälle, 143 gelaufene PostgreSQL-Persistenzfälle und sechs gelaufene Keycloak-Connectorfälle, jeweils ohne
Auslassungen und Fehler. Die DDL-Einheit des Archivs besteht in der Stichprobe, die der Persistenz mit gültigem
übernommenen Stempel. Die danach erzeugte Matrix führt `SPEC-030` mit zwei Unit-Fällen, die drei
betroffenen Adapter-Einheiten als `Einheit PASS` und 495 Positionen ohne Nachweis bei null Befunden.
Der Vergleich mit der veröffentlichten Ausgangsmatrix ergibt 496 → 495, ausschließlich `SPEC-030` als Abgang
und null Zugänge. Das Vollgate auf `f5ecc43ab` endete um 16:42:51 MEZ mit Exit 2. Der Doku-Lauf meldete
null Befunde. Detekt meldete die Überschreitung der Klassenlänge in `RecalculationTest`.

Der Eingangslauf nach dem Aufteilen der Klasse endete um 16:47:15 MEZ mit Exit 0. `make solid-check` meldete
null FAIL. Auf JDK 21 und JDK 25 stehen je ein Fall in `RecalculationRuleStandTest` und fünf in
`ProcessStepEvaluationTest` mit null Auslassungen und Fehlern. Die erneut gebildete Matrix führt 495 Positionen
ohne Nachweis bei null Befunden. Sie nennt nach wie vor `Einheit PASS` für die drei nativen Adapter. Der
abschließende Vollgatelauf auf `c525ccee` liegt beim Review mit Startbeleg vor. Gegenproben und die finale
Gate-Quittung gehören zum Verifier-Bericht.

## Summary

| Kategorie | Anzahl | Offen |
|---|---:|---:|
| HIGH | 0 | 0 |
| MEDIUM | 1 | 0 |
| LOW | 0 | 0 |
| INFO | 0 | 0 |

**Finding-Klassen dieses Laufs:** Testklasse überschreitet die Klassenlängengrenze.

## Verdikt

**Merge-blockierend:** nein aus Sicht des Code-Reviews auf `c525ccee`. F-1 ist geschlossen.

**Übergabe:** Der geprüfte Technikdiff geht mit seinen Belegen an den Verifier. DoD, Vollgate,
Stempelgültigkeit, Gegenproben und Lieferstand hält er in seinem eigenen Bericht fest.
