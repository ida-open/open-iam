# Validierungsbeleg für slice-648 am 30.12.2026

**Review-Art:** Unabhängige Validierung des Nutzerbedarfs für Berechtigungsverantwortliche und Betrieb.

**Gegenstand:** slice-648, eigener Archivabzug des Git-Baums
`ece6f0a1bf47d3f6d96c6a66278b7bf62ec45ccb` aus der Nachverifikation.

**Rolle:** Validator gemäß `.claude/agents/validator.md`, `.claude/commands/implement-slice.md`
Schritt 23 und `v7.0.0` · `regelwerk/modul-08-agentenrollen.md`.
**Berichtsform:** `.harness/skills/reviewer.md` @ 18 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-30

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

- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) und
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und h).
- SPEC-401 Nr. 4 a) (5), SPEC-123, ARC-004 und ARC-086,
  [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) Nr. 6 und
  Re-Evaluierungs-Trigger, [ADR-0167](../plan/adr/0167-ende-des-wartens-bei-fremder-aenderung.md) Nr. 4 und 5.
  Abgrenzung von slice-648 §1.
- Übergaben zu slice-648, Review und Nachschauen, Verifikation und Nachverifikation.
  Die Nachverifikation bestätigt beide Lieferpunkte nach Schließung von V-1 und V-2.
- Ergebnisse der Referenzanwendung und des Prozesskerns, Anleitungen für Regelpakete,
  Aufträge und Warteschlangen sowie Betrieb und Audit. Rangfolge nach AGENTS.md und `harness/README.md`.

## Findings

Keine neuen Befunde.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Schutz vor einem abgewendeten Entzug | Nach Löschung des früheren Beziehungsziels und Änderung durch den Rolleninhaber endet die bestehende Zuweisung. Genau eine Folgeinstanz kann die neuere Lage beurteilen. |
| Schutz vor einer falschen Wirkung | Bei offener Rollenkennung darf die heutige UUID kein Ziel bestimmen. Ein fehlendes Ziel, ein möglicher eigener Vorteil oder eine bloße Objektänderung begründen keinen Entzug. Die Prüfung umfasst die Urheber beider Stände. |
| Nachvollziehbarkeit | Beim Wechsel des Wegs kann die Rolle noch bestehen. Die Betriebsanleitung erklärt, wie man den Instanzstatus, die tatsächliche Zuweisung oder Beziehung und die Folgeinstanz prüft. |

## Bedarf und Beobachtung

Wer ein Recht verwaltet, muss sich darauf verlassen können, dass eine spätere Änderung einen
möglichen Entzug nicht allein deshalb vereitelt, weil die frühere Eingabe fehlt.
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g)
erlaubt für diesen Fall den Entzug als nächste Wirkung.
[ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) wählt ihn, wenn der
aktuelle
Stand keinen Vorrang hat, ein konkretes Ziel besteht und der Befehl zulässig ist.

Im Datenbankfall „nach Loeschung des Pfadziels endet die Rolle im Zweifel“ aus
`ProzessEreignisgrundlageDurchstichTest` zeigt die erste Auswahl noch die Zuweisung und zwei
laufende Instanzen. Nach dem nächsten Schritt ist die Zuweisung beendet. Die erste Instanz ist
abgeschlossen, die Folgeinstanz läuft. Die Objektversion blieb gleich. Beide Auswahlereignisse
tragen `REVOKED_IN_DOUBT` und `candidate = O`. Die fokussierte Probe aus
`648-mut2-results` bestand. Die Gegenprobe aus `648-mut-results` mit abgebrochener Suche
zeigte bereits beim Wegwechsel eine fehlgeschlagene erste Instanz.

Die Ergebnisberichte `648-z5jdk21.xml` und `648-z5jdk25.xml` zeigen je 37 erfolgreiche
Fälle von `ProcessRevocationTest`. Dazu gehören der Entzug hinter einem Warteschritt,
die Auswahl zwischen zwei Beziehungen, die offene Rollenkennung sowie die Abweisung eines
eigenen Vorteils für Urheber jeweils nur eines Stands. Beim Warteschritt bleibt die
Entscheidungskennung leer, weil die Wegwahl keine abgeschlossene Regelauswertung belegt.
Der spätere Aufruf prüft erneut, welcher Befehl wirken darf.

**Grenze des Belegs:** Die Validierung nutzt die vorhandenen Laufbelege und den vertraglich
beschriebenen Bedarf. Die Datenbankprobe war eine frühere fokussierte Prüfung. Es gab in
diesem Lauf weder eine neue Ausführung noch eine Befragung im Produktivbetrieb.
Offene berechnete Eingaben und unbestimmte Attribute auf dem aktuellen Stand liegen außerhalb
dieser Aussage.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** nein. Die beobachteten Wirkungen erfüllen den Nutzerbedarf für
direkte Eingaben im geprüften Umfang.

**Übergabe an den Planner:** Ein Recht kann entfallen, das bei sofortiger Verarbeitung
erhalten geblieben wäre. `docs/user/auftraege-und-warteschlangen.md` nennt dieses Risiko.
Wird nach `REVOKED_IN_DOUBT` eine Zuweisung von Hand wieder angelegt, verlangt
[ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md)
die Prüfung, ob zu häufig ohne Grund entzogen wird. Eine Folgeinstanz garantiert keine
Wiedervergabe. Den Risikoausgang dokumentiert die Closure.

Die vollständigen Läufe von `make e2e-embedded` und `make keycloak-e2e-embedded`,
`make gates` auf `main` sowie die weiteren Abschlussbelege stehen separat aus.
