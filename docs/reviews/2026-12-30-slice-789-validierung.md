# Review-Report: slice-789, Validierung — 2026-12-30

**Review-Art:** Validierung des Nutzerbedarfs für die Prüfung eigener Vorteile im Audit.

**Gegenstand:** slice-789 auf `fe5e403fa` einschließlich des gemeinsamen Stands `19c79cf55`.
Eigene Archivkopie des Lieferstands.

**Skill:** Rollenbeschreibung `.claude/agents/validator.md` und Schritt 23 von
`.claude/commands/implement-slice.md`. Für den Validator sieht `v7.0.0` ·
`regelwerk/modul-08-agentenrollen.md` keine eigene Skill-Datei vor.
**Modell:** GPT-6 (Codex) · **Datum:** 2026-12-30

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

- [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), besonders e),
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
  [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) und
  [LH-QA-11](../../spec/lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz). SPEC-123 „Ausgewertete Regeln“ a)
  bis e),
  SPEC-388 Nr. 1 a) und d), ARC-056, ARC-085, [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- Anleitungen `docs/user/betrieb-audit.md` ab Zeile 161 und `docs/user/regelpakete.md` ab Zeile 191.
- Übergabe, Review, Nachbesserung, Nachschau, Verifikation, gemeinsamer Lieferstand und Nachverifikation
  V-1 zu slice-789. XML-Berichte von `PendingValueRightsTest` und `RecalculationBlockJobsTest` aus
  `/tmp/789vgreen` sowie Gegenprobe 9 in `/tmp/789red9`.
- `AGENTS.md`, `harness/README.md`. Berichtsform nach `v7.0.0` · `templates/docs/reviews/review-report.template.md`.

---

## Findings

Kein offener Befund zum Nutzerbedarf. Wer eine Änderung mit `audit.read` untersucht, kann am Ereignis
erkennen, welches Modell die Prüfung angewandt hat und welche Regelstände bis zur Entscheidung beteiligt
waren. Über Paketkennung und Version lässt sich die passende aufbewahrte Paketdatei nachschlagen.
Eine spätere Aktivierung ändert die Zuordnung im Ereignis nicht.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Objektänderung durch eine Person oder einen Prozess | Die belegten Befehlsfälle erhalten Validierungen und Prozesskontext neben der Vorschau. Die Zahl der betroffenen Objekte und Sichten vervielfacht die Einträge eines Attributs nicht. |
| Abweisung wegen eigener Vorteile oder Ausfall | Die bis zum Abbruch erreichten Stände bleiben sichtbar. Ein nur geöffnetes Modell erzeugt keinen Nachweis seiner Anwendung. |
| Ende einer Zuweisung und Neuberechnung | Die Fälle für das Beenden zeigen das angewandte Modell auch bei Abweisung. Beim Schreiben und Halten berechneter Werte erscheint ein Modellstand je Änderung einmal. Der unveränderte Vermerk ohne Prüfung nennt nur die Berechnung. |
| Datenschutz und Aussagekraft | Die Vorschau ergänzt keine Objektkennungen oder Eingabewerte. Ein eigener Wächter ohne Modellangabe kann die Liste leer lassen. Ein leeres Trefferfeld ist kein Beleg dafür, dass keine Auswertung stattfand. |

**Beispiel für die Prüfung eines Ausfalls.** Bei `POLICY_UNAVAILABLE` nach Anwendung des Modells sieht
die prüfende Person vor Beginn der Rechnung nur `modell` Version 1. Scheitert der erste Regelaufruf,
kommt das Paket `stufe` Version 1 mit leerer Trefferliste hinzu. Scheitert erst das nachfolgende Lesen,
steht dort auch die Regelkennung `stufe`. Der Kontrolllauf bestand alle 26 Fälle der beiden Klassen.
Die Gegenprobe 9 verlor das Paket in den letzten beiden Situationen. Beide Abweichungen sind im XML
sichtbar. Diese Probe belegt die Wächterantwort. Die Befehlsfälle der Verifikation belegen die Übernahme
der Antworten in Ereignisse.

**Grenze der Aussage.** Scheitern alle Berechnungen eines Attributs, ist gemäß SPEC-388 Nr. 1 d) nur
der Paketstand belegt. Bei mehreren solchen Regeln desselben Pakets lassen sich die einzelnen Regeln
anhand der leeren Trefferlisten nicht unterscheiden. Die Auswertungen bleiben einzeln zählbar.
Die Einträge wachsen mit der Zahl ausgewerteter Attribute. Eine Messung der Bytegröße liegt mir nicht vor.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**Merge-blockierend:** Aus dieser fachlichen Validierung ergibt sich kein Hindernis.
Der Nutzerbedarf ist für die belegten Fälle erfüllt. Dieses Urteil beruht auf dem Lastenheft,
der Bedienanleitung und den vorliegenden Prüfergebnissen. Eine Abnahme durch den Auftraggeber
oder eine eigene Ausführung der Referenzanwendung fand in diesem Lauf nicht statt.

**Übergabe:** An den Planner. Der vollständige E2E-Nachweis einschließlich `REG-E2E-013`
mit drei betroffenen Objekten, einer ruhenden Beziehung und beiden Befehlswegen steht für die Closure
nach [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) aus. Die abschließenden
  Gates, Matrix, Stempel und der Ausgang des Größenrisikos
sind separat zu belegen. Keine Builds in diesem Validierungslauf.
