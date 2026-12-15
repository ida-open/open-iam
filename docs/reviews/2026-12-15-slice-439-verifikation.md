# Review-Report: slice-439 — Verifikation — 2026-12-15

**Review-Art:** Verifikation der DoD, der Entscheidungen und des Lieferdiffs.

**Gegenstand:** `slice-439` · `2498d9bca2e3fea742f8b7a21839922c96bd34e5` bis
`4139de2236259fb9cb356302f1c46eaf2d6a839c`.

**Skill:** `.claude/agents/verifier.md` · `v7.0.0` · `regelwerk/modul-11-verification.md`
**Modell:** Codex (GPT-6, unabhängiger Verifier) · **Datum:** 2026-12-15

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

## Eingangs-Kontext

- Slice 439 §1 bis §7. Die Verifikation von Slice 334 nennt V-5 und V-6. Slice 437 trägt die Reihenfolgen,
  Slice 438 die Mandantenkennung und Slice 434 §1 Nr. 18 die noch zu präzisierende Bedeutung der Vergleichsinformation.
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) Negative (Löschen)
  und Boundary (Löschen),
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation).
- `SPEC-123` d) und e), `SPEC-125` b) und c), `SPEC-126`, `SPEC-356` Nr. 7, `SPEC-366` Nr. 1 a),
  `SPEC-386` Nr. 9 a) (2) und (3), `SPEC-440` Nr. 2 f) und h) sowie Nr. 3, `SPEC-441` Nr. 4 b) und c),
  `SPEC-442` Nr. 1, `SPEC-542` Anm. 10 Nr. 6 und 7 und `SPEC-545` Anm. 12.
- [ADR-0049](../plan/adr/0049-vertraege-fuer-mitwirkende-module-organisation-und-dienstidentitaeten.md),
  [ADR-0051](../plan/adr/0051-fuehrende-quellen-und-bestandsaufnahme.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §3, §4 und §6. Erstbericht `a6da1690` zu `f0ddb1a9`, Nachreview `14063fa00` zu `4139de22`.
  Die Gates, die Fallliste und die JUnit-Rohbelege stammen aus dem abgelegten Laufbestand des Implementers.

---

## Findings

Keine offenen DoD- oder Entscheidungsbefunde. Der unabhängige Nachreview schließt F-1 auf dem geprüften Kopf.
Die Verifikation hat den vollständigen Vergleich der erfolgreichen Lösch-Audits und die drei Gegenproben bestätigt.

## DoD- und Entscheidungskonformität

| DoD | Urteil | Beobachtung |
|---|---|---|
| Referenziertes Löschen, Negative und Boundary | bestätigt | Mit zwei und nach Entfernen der ersten Kante mit einer gewöhnlichen Referenz meldet der Port `OBJECT_REFERENCED`. Gelesene vollständige Objekte mit Werten und Versionen, Kanten und Outbox bleiben erhalten. Die Liste erfolgreicher Lösch-Audits ist je Aufruf unverändert. Nach Entfernen der letzten Referenz ergibt `get` für das Ziel `OBJECT_NOT_FOUND`. Die Referenzierer bleiben lesbar. Audit und Outbox weisen die erfolgreiche Löschung für Ziel und Korrelation aus. Der injizierte Speicherfehler hat einen eigenen Übersetzungsfall. |
| Rechtewirkung der Neuberechnung | bestätigt | Die Satzmatrix unterscheidet den Worker-Guard, die Zugriffsentscheidung am Port und die offenen Antwort- und Ereignisorakel. Der neue Fall beobachtet `POLICY_UNAVAILABLE` und leere Listen für Schreiben und Löschen des bestehenden Vermerks. Die Freigabe mit demselben Vermerk ergibt den neuen Wert und entfernt ihn mit seiner gelesenen Version. Der Versuchszähler bleibt beim getrennten Worker-Beleg. |
| N-4 | bestätigt | Der ausführbare Test einschließlich Annotation ist zum veröffentlichten Start bytegleich. Die Fallliste führt ihn ohne fachliche Zuordnung. Slice 434 §1 Nr. 18 konkretisiert den Auftrag zum offenen Vertragsfeld. |
| Reiner Test-Slice und Bindung des Sensors | bestätigt | Drei Engine-Testdateien, Teststempel mit Messdateien, erzeugte Matrix, Slice-Plan und die beiden in §3 geplanten Sensordokumente bilden den Diff. `40b02162e` ändert die Sensor-Zeile und die Beschreibung zusammen mit den Tests. `4139de22` enthält keine Änderung an Produktquellen, öffentlichem Vertrag, Architektur, Spec oder ADR. |
| Gates und Teststufen | bestätigt auf dem Prüfstand | Implementer-Vollgate Exit 0. Der eigene Stempelcheck bestätigt drei Integrations- und zwei Generatorstempel. Der geschlossene E2E-Auslöser trifft auf keinen Pfad des Lieferdiffs zu. |
| Review | bestätigt | Erstbericht und Nachreview liegen als getrennte Commits vor. F-1 ist durch Änderung, beide rote Audit-Proben und die grüne Abweisung belegt. |
| Doku bei Änderung des öffentlichen Vertrags | keine Vertragsänderung | Die Sensorbeschreibung zeichnet die neue Testbindung auf. Der Änderungsauftrag zum Guard-Feld bleibt bei Slice 434. |
| Closure-Notiz, Register, Risiken und drei Paarungen | Übergabe an den Planner | Der Slice liegt in `in-progress/`. Der Planner hält die Risikoausgänge, die Rollenbelege und den Steering-Loop-Eintrag fest. Die Wellen-Closure prüft die drei Paarungen. |

## Direkte Fall-Tags und Grenzen

Die eigene Fallliste stimmt bytegleich mit der Implementer-Fallliste überein. Alle acht Zeilen der fünf
neuen oder umgetaggten Fälle stehen auf `PASS`. Die drei betroffenen Klassen tragen keine Klassen-Tags.
Die Zeilen sind wie folgt durch die Assertions eingegrenzt.

| Fall | Geprüfte Zuordnung und Grenze |
|---|---|
| Abgewiesene Löschung | Zwei Zeilen. Negative (Löschen) und `SPEC-125` b) belegen `OBJECT_REFERENCED` und den erhaltenen Zustand bei gewöhnlichen eingehenden Relationen. Der lokale Kantenbestand liegt außerhalb des Rückrollabbilds. PostgreSQL-Atomarität wird an der Adaptergrenze belegt. |
| Erfolgreiche Löschung | Drei Zeilen. Boundary (Löschen) und `SPEC-125` b) belegen den Erfolg nach der letzten Referenz sowie den fehlenden Zielzustand. `SPEC-440` Nr. 2 h) ist auf die beobachteten Ereignisse `OBJECT_DELETE` und `ObjectChanged.v2` eingegrenzt. |
| Verlorenes Löschschreiben und injizierter Speicherfehler | Je eine Zeile zu `SPEC-440` Nr. 3. Beobachtet werden die gemeldeten Portcodes `OBJECT_VERSION_CONFLICT` und `OBJECT_REFERENCED` bei erhaltenem Objekt. Die Speicherbedingungen und der Wettbewerb zweier Aufrufer haben getrennte Nachweise. |
| Bestehender Vermerk | Eine Zeile zu `SPEC-386` Nr. 9 a) (2) und (3). Sie nennt die beobachtete Freigabe bei geänderten Eingaben und die Schreibfreiheit bei `POLICY_UNAVAILABLE`. Der Fall weist keinen vollständigen Nachweis der Policy- und Isolationseigenschaften aus. |
| N-4 | Keine Fallzeile. Die SHA-256 der Methode einschließlich der Testannotation ergibt am Start und am geprüften Kopf `b9c5f8c0d015bb60a651fd43d6eabd11cc6c24514c110422bfd0cd14b756eb94`. |

## Ausführungsbelege

- **Implementer-Vollgate:** `make -j2 gates` auf `4139de2236259fb9cb356302f1c46eaf2d6a839c` endete nach 319 s
  mit Exit 0. Das Protokoll weist 558 Vertragsfälle `PASS`, 22 Module innerhalb ihrer Abdeckungsgrenzen und die gültigen
  Stempel aus. Nachgerechneter Gate-Inhaltshash
  `2ad695f0f843435ec9a7a3fc55cb1d76cb165b8199f3d51d781dded5f65f637b`; nachgerechneter SHA-256 des Binärdiffs
  `0df18f46653bff0fd21c05fe5d3f4e58488a1f07830a2b8c2d5f14be2455a567`.
- **Erste Probenserie:** `40f003c59` ist die protokollierte Basis, der neu gebundene Partner `35955f48b`.
  Gegenüber dem Partner unterscheiden sich Slice-Datei, `harness/README.md` und `harness/sensors/test.md`.
  Der veröffentlichte Hauptzweigvorgänger ist `2498d9bca`. Die Positivläufe und die getrennten Proben sind
  an diesen Stand gebunden. Für 17 Einzelpatches sind Prüfsumme, Quellblob, frische JUnit-Zeitfenster und
  erwartete Assertion auf JDK 21 und 25 geprüft. 16 Fälle endeten mit Make-Exit 2, die zulässige interne
  Prüfreihenfolge mit Exit 0.
- **F-1:** Die Probenbasis `1adf73d98` und der geprüfte Kopf unterscheiden sich allein in der Slice-Notiz.
  Die beiden `EXECUTED`-Varianten für Ziel und Referenzierer treffen auf beiden JDKs den Vergleich der
  erfolgreichen Audit-Entwürfe mit Exit 2. Die zulässige `REJECTED`-Variante ist auf beiden JDKs Exit 0.
  Prüfsummen, Basisblobs und Zeitfenster aller drei Einzelpatches sind nachgerechnet.
- **Eigener Sensorlauf:** `make -j2 stempel-check spec-abdeckung` auf `4139de22` endete nach 86 s mit Exit 0.
  Die festgelegten Stichproben `test-blf-api-jdk21` und `test-blf-engine-jdk21` meldeten `PASS`.
  Die fünf Integrations- und Generatorstempel sind gültig und bytegleich. Die Matrix meldet 1.999 Fälle
  mit Kennung, 511 Festlegungen ohne Nachweis und 0 Formbefunde. Der Prüfworktree war danach sauber.
- **E2E-Auslöser:** Der statische Vergleich gegen `SPEC-542` Anm. 10 Nr. 7 umfasst die Referenzanwendung,
  den E2E-Rahmen und die dort benannten Laufskripte. Slice 439 berührt diese Pfade nicht.

## Summary

| Kategorie | Anzahl |
|---|---:|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Keine. Der geschlossene Review-Befund F-1 liefert die Beobachtung für die Closure.

## Verdikt

**Merge-blockierend:** nein. Die fachliche DoD und die Rollen- und Sensorbelege sind auf dem Prüfstand bestätigt.

**Übergabe:** Der Planner erhält den geprüften Commit, den unabhängigen Stempelbeleg und die Grenzen der
Testorakel für die Closure. Der Bericht weist die noch offenen Portbelege aus.
