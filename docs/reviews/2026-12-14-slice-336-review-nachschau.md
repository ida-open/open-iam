# Review-Report: slice-336 — 2026-12-14

**Review-Art:** Gezielte Nachschau der fünf Befunde aus dem Erstreview.

**Gegenstand:** `slice-336` · geprüfter Korrekturdiff `9896c6e6c..ff6bdaed7` · Code `9cbaf411c`.
Der Prüfzweig steht auf `09a47519d`. Der Merge übernimmt `565b9e0c4` und ändert gegenüber `ff6bdaed7`
keine Kotlin-Haupt- oder Unit-Testquellen.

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

- `slice-336` §3, Erstreview `01080af4b` und Nachschau von `slice-346`.
- [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf).
- `SPEC-026`, `SPEC-300` Nr. 4 und 8, `SPEC-402` Nr. 3, `SPEC-428` Nr. 1 und 7, `SPEC-429` Nr. 6,
  `SPEC-465` Nr. 1, 4 und 5, `SPEC-492` Nr. 3 e) und 8 e) sowie `SPEC-493`.
- [ADR-0055](../plan/adr/0055-messaging-port-ohne-produktvorgabe.md),
  [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und `AGENTS.md` §3 und §6.

---

## Findings

Die Nachschau ergab keine neuen Befunde.

## Nachschau der Befunde

| Befund | Ausgang | Beobachtung |
|---|---|---|
| F-1 | geschlossen | Die vier `GraphIds` des ersten Mandanten unterscheiden sich von den vier des zweiten. Beide Objekt- und Relationsbestände führen gültige Typversionen bzw. gleichmandantige Enden. `update` vergleicht Objektversion und offenen Ursacheneintrag über Mandant und Ereigniskennung. Das Auftragsorakel vergleicht Mandant, Wurzel, Ursache, Ursachenversion und Urheber. |
| F-2 | geschlossen | `groupingBy { it }.eachCount()` vergleicht die Häufigkeit der Zählerereignisse. Die WARN-Felder werden ebenfalls mit Häufigkeit verglichen. Die drei Einzelproben auf doppelten Zähler, falsches Delta und doppelte Warnung sind rot. |
| F-3 | geschlossen | Der Handler erhöht einen Zähler in seiner Transaktion und hält dann am Signal. Der getrennte Leseaufruf sieht beim Halten null. Nach Abschluss vor Fristende sieht der Fall beim erhaltenen ACK genau eins. Der Fall beobachtet auch die bei `CLOSED` noch offene Arbeit und deren spätere Rückgabe `RETRY`. Rollback mit ACK scheitert am festgeschriebenen Stand. |
| F-4 | geschlossen | Gültige Objekthüllen führen `typeId`, `change` und die Version des registrierten Snapshots. Deklarierte Hüllen führen `definitionId` und `instanceId`. Relationshüllen führen Typ, Enden, Version und Änderung samt Quelle als Schlüssel. Der absichtlich falsche Mandantenanteil des Prüfwerts liegt auf einer zweiten, eigenen Ereigniskennung. |
| F-5 | geschlossen | `@spec SPEC-428 Nr. 1 Freigabe am Worker-Teilnehmer` benennt den tatsächlich aufgerufenen Teilnehmer. Die Reihenfolge der vollständigen Initialisierung bleibt beim bestehenden Lifecycle-Vertrag. |

Die Nachschau der wiederholten Fixture-Klasse umfasst alle regulären Vorzustände und Hüllen im Korrekturdiff.
`BrokerEventRow.kt` bildet eine vollständige gespeicherte Eingabe. Sein Prüfwert schreibt die Länge jedes der vier
Werte als acht Byte vor dessen Inhalt. Typ, Header und Inhalt der empfangenen Nachricht stammen aus derselben Zeile.
Die Prüfwertfälle variieren die Transportfelder oder den gespeicherten Prüfwert gezielt. Der Consumer-Fall erhält
seine vollständige Relationshülle vom `OutboxEventWriter` und setzt `sentAt` am Speicher.

Der Calculation-Test ruft die produktive Objektkomponente mit einem gebundenen `EventWriter` auf. Dieser ergänzt
die registrierte Snapshot-Version in der Hülle. Mutation und offener Ursacheneintrag kommen aus der Objektkomponente
und werden separat im festgeschriebenen Speicher beobachtet. Die fehlende `schemaVersion` des produktiven Schreibers
bleibt bei den [Anschlussbedingungen](../plan/planning/wave-004-kern.md#anschlussbedingungen-aus-der-roadmap)
aus `slice-145` und ist in `slice-336` §6 verankert. Der Test belegt den Empfang der gültigen Hülle.

## Mutations- und Messbelege

Die Ergebnisliste der Nacharbeit nennt 13 rote Einzelproben auf `9cbaf411c`, jeweils mit Make-Exit 2.
Die Protokolle zeigen die Assertion für den doppelten Zähler in `BrokerConsumerIntakeTest.kt` und die Assertion
für den fehlenden festgeschriebenen Stand in `BrokerMessageIntakeTest.kt`. Die Proben auf falsche Wurzel,
falsche Ursachenversion und Materialisierung ohne offene Eingabe treffen die Calculation-Orakel.
Die JUnit-Berichte enthalten je 21 bestandene Broker-Fälle auf JDK 21 und JDK 25.
Der Unit-Lauf meldet 0 Formbefunde und 558 bestandene Portvertragsfälle. Die Nachschau las die aufgezeichneten
Implementer-Läufe. Der gemeinsame Stand erhält seine eigene Matrix und seine eigenen Gate- und Integrationsergebnisse.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/testing/blf-testing/src/test/` · reguläre persistierte Vorzustände und Ereignishüllen | Nachschau ohne offenen Befund |
| `blf/testing/blf-testing/src/test/` · Zustellzählung, Quittung und Teilnehmerfreigabe | Nachschau ohne offenen Befund |
| `docs/plan/planning/` · Zusage, Prüfgrenze und Träger | Nachschau ohne offenen Befund |
| Hauptquellen und Build | Im Korrekturdiff ohne Änderung |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** nein. F-1 bis F-5 sind geschlossen.

**Übergabe:** Der Korrekturstand geht mit diesem Bericht und den Laufbelegen an den unabhängigen Verifier.
Die Closure übernimmt die Befundklassen aus dem Erstreview und hält den Träger für die offene Writer-Grenze fest.
