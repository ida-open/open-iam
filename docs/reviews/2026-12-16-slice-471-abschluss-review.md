# Review-Report: slice-471 — 2026-12-16

**Review-Art:** Code-Review gegen Slice-Plan §3, Spezifikation und Repo-Konventionen.

**Gegenstand:** Veröffentlichter Planstand `c8d9cc8703c8d093b3e02b26bf9cd98d552164dc` bis zum technischen
Kandidaten `fdfdb0f684028727255b243421823710f818cd97`. Die Erstsichtung prüfte zwei isolierte Testpatches auf
`c85b344317f452810d372b5c9c2232c9990300c8`. Der Quellstand `e0b716bb1613bac7ca284b79d76273d8b5e780ee`
enthält dieselben Kotlin-Blobs wie `versuchsquellen.diff` aus dem Belegordner `matrix-versionsnachweise-nach-470`.
Bis zum Kandidaten kommen die Dokumentationskorrektur `1ed3543d6d4114f8997fd087a5e79d0c89028d0a`, die Matrix
und die im Unit-Lauf geschriebenen Stempel hinzu.

**Skill:** `.harness/skills/reviewer.md` @ `3ec2742b8` · <!-- d-check:ignore (Repo-spezifischer Skill) -->
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-16.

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

- Slice 471 §1 und §3, [Welle 011 §3](../plan/planning/done/wave-011-testabdeckung.md#3-closure-trigger-welle-schließt).
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), Happy Path.
- `SPEC-009`, `SPEC-126`, `SPEC-249`, `SPEC-440`, `SPEC-441`, `SPEC-542` Anm. 10 Nr. 6 und 7 und `SPEC-545`
  Anm. 12. [Spezifikation](../../spec/specification.md)
- `ARC-002`, `ARC-039` und `ARC-069` für Objektmutation, fachliche Orakel und Referenzkomposition.
  [Architektur](../../spec/architecture.md)
- [ADR-0037](../plan/adr/0037-aufbau-der-referenzanwendung.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §3.7 bis §3.9, §4 und §6 sowie die Reviews zu
  [Slice 342](2026-12-13-slice-342-review.md), [Slice 469](2026-12-16-slice-469-abschluss-review.md) und
  [Slice 470](2026-12-16-slice-470-abschluss-review.md).

---

## Findings

Die Klassifikation folgt `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

### F-1 · MEDIUM · Beschreibung reicht über das Orakel hinaus

- **Befund.** Der frühe Unit-Entwurf verglich nur Ereigniskennung, Digest und Body. Ein veränderter
  Bearbeitungszeitpunkt oder Header einer vorhandenen Outbox-Zeile bliebe bei unverändertem Tripel unbemerkt.
- **Quelle.** `SPEC-009`, `AGENTS.md` §3.7 und §3.9 sowie
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5.
- **Pfad.** `spec-009-stale-version.patch` im frühen Entwurf ·
  `Triple(entry.eventId, entry.messageDigest, entry.body.toList())`.
- **Durch ein Gate verifizierbar.** Der Unit-Lauf hält die erfassten Werte. Der vollständige Umfang ergibt sich
  aus dem Abgleich mit den Feldern von `OutboxEntry` und dem Mandantenschlüssel des Speichertestträgers.
- **Nachschau.** Geschlossen vor dem Vorablauf und im Quellstand `e0b716bb1` bestätigt. `outboxMessages()` liest
  jeden fachlichen Wert einschließlich Mandant, Header, Trace, Ursachen und Bearbeitungszeitpunkt. Es kopiert
  Bodybytes und Sammlungen für den Wertvergleich. Die Objektmap wird einschließlich der Schlüssel verglichen.

### F-2 · LOW · Beschreibung reicht über das Orakel hinaus

- **Befund.** Der erste Durchstich-Sensortext bezog die Prüfung von Version 6 auch auf Audit- und Outbox-Folgen.
  Die Folgeorakel halten die Auditkette und den Digest der gespeicherten Zeilen. Eine falsche Versionsangabe
  innerhalb eines konsistent gehashten Ereignisses bliebe darin unbemerkt.
- **Quelle.** `AGENTS.md` §3.7 und §4 sowie Slice 471 §3.
- **Pfad.** `harness/sensors/durchstich.md` auf `e0b716bb1` · `der ausgeführten Audit- und Outbox-Folgen`.
- **Durch ein Gate verifizierbar.** Nein. Die Reichweite ergibt sich aus dem Abgleich der Aussage mit dem Orakel.
- **Nachschau.** Geschlossen in `1ed3543d6` und im Kandidaten bestätigt. Der Sensortext ordnet Version 6 der
  Antwort, dem Rücklesen und der Historie zu. Eine zweite Aussage nennt Auditfolge und Kette sowie die Digests
  der gespeicherten Outbox. Die dokumentierte Prüfreichweite entspricht den Assertions.

### Versionskonflikt nach regulärer Berechtigung

- `ObjectComponentTest.kt` erzeugt Version 1 und speichert mit dem regulär berechtigten `writer` Version 2.
  Ein weiterer Aufruf desselben Objektports mit erwarteter Version 1 und eigener Befehlskennung erhält
  `OBJECT_VERSION_CONFLICT`. Die aufgezeichnete `object.update`-Frage adressiert dasselbe bestehende Objekt.
- Die Auswertungsreihenfolge ist im Produktpfad ablesbar. `ObjectComponent.update` ruft `authorize` vor
  `applyWrite`; dort läuft `validateVersion` vor dem fachlichen Schreiben. Die Übereinstimmung von Objekten,
  Historie, Befehlen, Teilnehmerwirkungen und Outboxwerten begrenzt das Änderungsverbot auf den Geschäftsstand.
  Die Auditspur einer Abweisung folgt ihrem eigenen Vertrag. Der native Konkurrenzfall bleibt sein eigener Träger.

### Gespeicherte Änderung von Version 5 auf 6

- `DurchstichTest.kt` verwendet den regulär berechtigten `iam-admin` mit nativer Basiskomposition. Die Methode
  bereitet Version 5 durch normale Schreibaufrufe vor, liest Version 5 und schreibt den neuen Wert ausdrücklich
  mit erwarteter Version 5. Die Antwort nennt dieselbe Objektkennung und Version 6. Ein neuer Leseaufruf prüft
  Version 6 und den geänderten E-Mail-Wert. Die PostgreSQL-Historie führt die Versionen 1 bis 6.
- Die bestehende Auditprüfung hält Wurzel, Verknüpfung und Hash, jetzt für eine Anlage und fünf ausgeführte
  Änderungen. Die sechs gespeicherten Outbox-Einträge behalten die eigenständige Digest-Prüfung. Das
  Lebenszyklusorakel beobachtet weiterhin denselben aktiven Identitätseintrag und dieselbe Lifecycle-Version.
- Der erfolgreiche Updatefall beobachtet die dauerhaft sichtbaren Folgen. Der unveränderte native
  Fehlerfall löst den Abbruch bei der Anlage aus. Die Anlage und das Update verwenden den gemeinsamen
  Transaktionsrahmen `plannedMutation` und die Unit of Work. Ein Fehler im Update selbst wurde hier nicht
  injiziert. Der neue Tag beansprucht das Happy-Kriterium des berechtigten Versionsschritts.
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung)

### Sensorbindung und Auslöser

- `harness/README.md` §Sensors nennt „Objektversionen“ für `make test` und `make e2e-embedded`. Die beiden
  Beschreibungsfelder haben 193 bzw. 197 von höchstens 200 Zeichen. `harness/sensors/test.md` nennt die
  Berechtigungsfrage und die verglichenen Geschäftswerte. `harness/sensors/durchstich.md` beschreibt die
  native Objektänderung. Index und beide Erstbeschreibungen stehen im Quellcommit. Der Kandidat enthält die
  nachgeschärfte E2E-Beschreibung.
- Der Produktquelltext bleibt bytegleich. Die Änderung unter `referenzanwendung/src/durchstich/` löst beide
  E2E-Targets an der Slice-Closure aus. Die Bindung des Keycloak-Targets bleibt ihrem eigenen Quellsatz treu.
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)

## Negativbefunde

- `blf-engine/src/test/` ist geprüft, ohne offenen Befund. Der Konfliktfall belegt seinen fachlichen Ausgang.
- `referenzanwendung/src/durchstich/` ist geprüft, ohne Befund. Die Methode trägt den Versionsschritt und
  führt die bestehenden Folgeorakel fort. Die Tags entsprechen dem beobachteten fachlichen Umfang.
- `docs/plan/planning/` ist geprüft, ohne Befund. Satzmatrix und Rollengrenzen treffen den Quelltext.
- `harness/` ist geprüft, ohne offenen Befund. Beide Sensorzeilen und Beschreibungen passen zum Diff.
- `docs/developer/` und `stempel/` sind im Kandidatendiff geprüft, ohne Befund. Die erzeugte Matrix enthält den
  einen Unit- und den einen E2E-Fall. Die zwölf Stempeldateien gehören zu acht protokolliert gelaufenen Einheiten.
  Technischen Stempelabgleich und Vollgate prüft der Verifier separat.

## Gelesene Laufbelege

- Der Vorablauf auf `c85b34431` endete um 14:48:27 MEZ mit Exit 0. Die XML-Suiten des `ObjectComponentTest`
  weisen 33 Fälle je JDK aus, jeweils ohne Fehler oder Auslassungen. Der Build übersetzte den Durchstichquellsatz.
- Der Matrixabgleich weist 502 auf 500 Festlegungen ohne Nachweis und genau zwei Abgänge aus. `SPEC-009`
  ist als bestandene Unit zugeordnet. Die Happy-Zuordnung steht auf E2E-Stufe mit `nicht bewertet`. Die
  früher gelaufene native Methode aus Slice 469 belegt den vorhandenen Träger. Das aktuelle Fallergebnis
  gehört zur Slice-Closure auf gültigem Lieferstand.
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung)
- Der offizielle Unit-Lauf auf `e0b716bb1` endete um 14:50:55 MEZ mit Exit 0. Die XML-Suiten bestätigen
  auf beiden JDKs jeweils 33 Fälle ohne Auslassungen oder Fehler. `blf-engine` weist 3.027 von 3.191 Zeilen
  und 2.079 von 2.540 Zweigen aus. Die Matrix meldet 2.354 Fälle mit Kennung, 500 offene Festlegungen und
  null Formbefunde. Der technische Schlüsselabgleich ergibt dieselben zwei Abgänge und null Zugänge.
  `git diff --check` zum technischen Kandidaten blieb leer.
- Das statische Review hält den fachlichen Diff und die gelesenen Belege fest. Die unabhängige Verifikation
  prüft technische DoD, Gate und Stempel.

## Summary

| Kategorie | Gefunden | Offen |
|---|---:|---:|
| HIGH | 0 | 0 |
| MEDIUM | 1 | 0 |
| LOW | 1 | 0 |
| INFO | 0 | 0 |

**Finding-Klassen dieses Laufs:** Beschreibung reicht über das Orakel hinaus.

## Verdikt

**Merge-blockierend:** nein. F-1 und F-2 sind am Kandidaten `fdfdb0f68` geschlossen.

**Übergabe:** Dieser Bericht begleitet den geprüften Diff zur unabhängigen Verifikation. Die Finding-Klasse geht
in die Closure von Slice 471 §7 ein.
