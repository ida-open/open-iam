# Review-Report: slice-346 — Nachschau — 2026-12-14

**Review-Art:** Code-Review, gezielte unabhängige Nachschau.

**Gegenstand:** slice-346 · Korrekturdiff `d229e85cd..3b42b6425` ·
geprüfter Kopf `3b42b6425`.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 · <!-- d-check:ignore (Repo-spezifischer Skill) -->
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-14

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

- Erstbericht zum Kopf `d229e85cd`, Nacharbeit im Plan von `slice-346` §3, `wave-011-testabdeckung` §5
  und AGENTS.md §§3, 4 und 6.
- [LH-FA-03.a](../../spec/specification.md#lh-fa-03a--recalculation) Nr. 1 und 4, `SPEC-001`, `SPEC-004`,
  `SPEC-255`, `SPEC-300`, `SPEC-402`, `SPEC-428`, `SPEC-440`, `SPEC-465`, `SPEC-486`,
  `SPEC-510` bis `SPEC-512`, `SPEC-539`.
- [ADR-0061](../plan/adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
  [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md).
- Implementer-Belege aus `nacharbeit/` mit getrennten Ergebnislisten und Einzelprotokollen für Mutationen,
  `snapshot-digests.log`, `gates-abschluss.log` und `integration.log`.

---

## Findings

Das Output-Schema folgt dem Reviewer-Skill und
`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | MEDIUM | Die Testkit-Fixture baut `PERSON` und `TEAM` mit dem zweiparametrigen Snapshot-Konstruktor, der `version` als Leerstring setzt. Diesen Leerstring speichert `newObject` als `schemaVersion` der regulären Person- und Team-Objekte, einschließlich aller drei Versionen des No-op-Aufbaus. Eine Anlage im Produktpfad trägt die kanonische Snapshot-Version. | `SPEC-001`, `SPEC-255` Nr. 2, `SPEC-440` Nr. 2 g), §3 des Slice-Plans | `RecalculationWorkFixture.kt` · `private val PERSON = SchemaSnapshot(TYPE, listOf(` und `return ObjectInstance(tenant, id, snapshot.typeId, snapshot.version, 1,`; `Schema.kt` · `constructor(typeId: String, attributes: Map<String, AttributeDeclaration>)` | nein · Vergleich von Fixture, Konstruktor und Anlagevertrag | Fixture verletzt eine Eingabeinvariante |
| N-2 | LOW | Der Tag zur Weitergabe der Urheber nennt `SPEC-402` Nr. 2. Die Urheber des Aktivierungsauftrags sind vorgegeben, und der Fall vergleicht ihre Weitergabe an die Objektaufträge nach Nr. 3. | [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5, `SPEC-402` Nr. 2 und 3, `wave-011-testabdeckung` §5 | `RuleActivationWorkTest.kt` · `@spec SPEC-402 Nr. 2 Weitergabe der Urheber einer Aktivierung`, `assertEquals(activation.causes, job.causes)` | nein · Tag und Festlegung gegen das Orakel lesen | Tag nennt mehr, als der Fall prüft |

N-1 gehört zur bereits gemeldeten Fixture-Klasse (Erstbefunde F-1, F-2 und F-5). Die Korrekturprüfung betrifft
reguläre Eingänge in beiden Test-Tasks und deren gespeicherte Vorzustände. N-2 bleibt bei derselben Tag-Klasse wie F-8.

## Nachschau der Befunde

| Befund | Ausgang | Beleg im Korrekturdiff |
|---|---|---|
| F-1 | Objektkennungen geschlossen, Fixture-Klasse offen | Der Runner vergibt getrennte Objekt- und Auftragskennungen pro Mandant und vergleicht den gespeicherten Auftragsbezug. Die Aktivierungsfälle vergeben getrennte IDs für fremde Objekte und `newObject` weist ein Doppel im Aufbau ab. Die weiterhin leere Typversion ist N-1. |
| F-2 | geschlossen | Drei Paketstände verwenden `trim`, `lower` und `upper` in der Regel für denselben Typ. Der Materialisierungsfall hält zwei wirksam verschiedene Stände zugleich offen und vergleicht Aufträge je Version und Sequenz. |
| F-3 | geschlossen | Aktivierung und Nachholen verwenden unterschiedliche Doubles. Das Aufruforakel beobachtet Bindung, Arbeitskennung und Scope gemeinsam. Beide Einzelvertauschungen und das gemeinsame Vertauschen sind rot. |
| F-4 | geschlossen | Der Threadgruppenfall zählt nach dem Start zwei gleichzeitig belegte Fäden und lässt den dritten Faden rot werden. Die Leerlaufprobe liest auf dem gepinnten JDK die nominelle Schlafdauer für 13 und 37 ms an den jeweiligen Fäden. Ein fester Wert von 37 ms bricht den ersten Fallwert. |
| F-5 | geschlossen | Objektanlage, -änderung und -löschung sowie Relationsanlage und -löschung erhalten getrennte Ereigniskennungen. Jeder offene Eintrag bindet seine tatsächliche Ereigniskennung. Der `person`-Snapshot trägt die nachgerechnete Version und deklariert die Relation zum registrierten Typ `organisation`. Die Objekthülle übernimmt genau diesen Digest. |
| F-6 | Orakel geschlossen, Fixture-Klasse offen | Die Anlage trägt Version 1 ohne berechnetes Attribut. Version 2 setzt `display`, Version 3 ändert den gelesenen Namen bei gleichem Ergebnis nach `trim`. Der Fall vergleicht aktuelle Objektzeile, Versionshistorie und Outbox. Die stumme Erhöhung der Objektversion macht das Orakel rot. Die Snapshot-Version dieser drei Zeilen bleibt N-1. |
| F-7 | geschlossen | Der Sensorindex zeigt auf `harness/sensors/test.md`. Die Sensorbeschreibung nennt beide Unit-Testeinheiten und ihre Aufgaben. Die Bauanleitung verweist auf den Sensor. |
| F-8 | konkreter Erstbefund geschlossen, Klasse teilweise offen | Ereignistags beziehen sich auf Ursache und Umschlag. Der Worker taggt Arbeit und Scope am Aufruf, der Lifecycle-Fall die gemeinsame Koordination. Ladeaudit und Cache-Prüfung tragen eingeschränkte Tags. Der Urheber-Tag verweist weiterhin auf den Erzeuger-Unterpunkt (N-2). |

## Mutations- und Messbelege

Die Tabellen für Engine und Testkit belegen 84 rote Mutationen nach der Review-Korrektur. Die 20 Ereignismutationen
liefen erneut mit den im Katalog-Snapshot verankerten Hüllen, jeweils mit Testfehler. Zwischen dem ersten Teststand
der Nacharbeit und dieser Katalogkorrektur änderte sich unter `blf/` einzig `CalculationEventTest.kt`.
Die Einzelprotokolle der vertauschten Worker-Bindungen, des zusätzlichen Fadens, der festen Leerlaufdauer und des
stillen Versionsschreibens weisen Fehler in den erwarteten Fällen aus.

Das Implementer-Gate meldet abschließend für `blf-engine` 2.961 von 3.201 Zeilen (92,5 %) und 2.039 von 2.584
Zweigen (78,9 %). Die 90-Prozent-Untergrenze stimmt mit der Sperrklinke überein. Das Protokoll weist die beiden
Engine- und Testkit-Einheiten je JDK 21 und 25 mit PASS aus. Das Integrationsprotokoll weist fünf PASS aus,
der Abschlusslauf bestätigt die Gültigkeit der Stempel. Die Nachschau las diese Belege und führte die Doku-Prüfung
für den neuen Bericht aus.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-engine/src/test/` | Geprüft, ohne Befund an den Korrekturen von Ereignishüllen, Worker-Orakeln, Regelstand-Cache und Lifecycle. |
| `blf/testing/blf-testing/src/test/` | Geprüft, ohne Befund an Kennungsvergabe, Regeländerungen, Materialisierung, No-op-Orakel und Testkit-Kante. N-1 und N-2 bleiben an Fixture und Tag. |
| `harness/`, `docs/developer/` | Geprüft, ohne Befund an Sensorbeschreibung, Zeigern und den in der Matrix abgebildeten Kennungen. |
| `docs/plan/planning/`, `stempel/` | Geprüft, ohne Befund an der Zuordnung der erneuerten Gegenproben und der Belegkette der Teststände. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Fixture verletzt eine Eingabeinvariante · Tag nennt mehr, als der Fall prüft.

## Verdikt

**Merge-blockierend:** ja, N-1. Die vollständige Quellenprüfung der Fixture-Klasse muss auch die von den
Objektfällen gespeicherten Snapshot-Versionen abdecken.

**Übergabe:** N-1 und N-2 gehen an den Implementer. Die im Erstbericht benannten Produktabweichungen bei der
Restmeldung der letzten vollen Claim-Gruppe und beim positiven Sub-Millisekunden-Intervall bleiben Gegenstand der
Closure-Übergabe an den Planner.
