# Review-Report: slice-302 — 2026-12-20

**Review-Art:** Design-Review am Spec-Entwurf vor der Operatorentscheidung.

**Gegenstand:** [SPEC-456](../../spec/specification.md#spec-456--eingaben-und-ergebnisse-der-laufzeit-decision-trace)
Nr. 2 b) im Entwurf `slice-302-type-mismatch-spec-entwurf.patch` gegen `1303cd821` auf main.

**Skill:** `.harness/skills/reviewer.md` v12 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-20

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

- slice-302, §1–3, §3-Arbeitsentwurf und Gegenproben in `entscheidung-und-review.md`.
- [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code),
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
  [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation), Architektur des Runtime-Ports und der Engine,
  [ADR-0003](../plan/adr/0003-deklarative-ausdruckssprache.md) und
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md).
- AGENTS.md, Harness-Einstieg und Konventionen, Reviewer-Rolle. Statische Gegenprüfung der Spezifikation nach
  `TYPE_MISMATCH`, `validate`, `REG-E2E-012`, `PSEUDONYM_QUERY`, `SPEC-457` und den Regeln zur Auswertung der Argumente.
  Gelesen wurden insbesondere SPEC-025, SPEC-456 Nr. 1/2/4/6, SPEC-457 Nr. 2, SPEC-460 Nr. 3/6/7/10/11, SPEC-461 Nr.
  1/3/6, SEC-79 und REG-E2E-005/006/012.
- BLR-SC-07 in `RuntimeScenarios.kt` prüft für den expliziten Typfehler Pfad, Code und `valid`. Sein Orakel liest dabei
  keine Regelabweisungen.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Ein leseberechtigter Aufrufer liefert Text für BOOLEAN `flag` und den INTEGER-Wert `0` für den Teiler `n`. Bei `when=and(gt(div(1,n),0),flag)` bleibt offen, ob die Regel vor ihrer Auswertung entfällt oder ob ihr erster Operand zuerst mit `EVALUATION_ERROR` scheitert. | [ADR-0003](../plan/adr/0003-deklarative-ausdruckssprache.md) „Fehlende Werte“, SPEC-456 Nr. 4, SPEC-457 Nr. 2, SPEC-460 Nr. 7 a), 10 b), 11 | `spec/specification.md` (Entwurf) · „trägt keinen Eintrag zu `rejections` bei“ | nein · BLR-SC-07 und REG-E2E-012 unterscheiden die zwei Ausgänge dieses Aufrufs nicht | Unbestimmter Vorrang bei mehreren Fehlern |
| F-2 | MEDIUM | Dieselbe betroffene Regel enthält zusätzlich einen zulässigen Gleichheitsvergleich mit einem zweiten, korrekt vom Aufruf vorgegebenen pseudonymisierten Wert. Nr. 2 b) bezieht die Regel in die Prüfung der Leserechte ein, lässt aber für Nr. 6 c) offen, ob sie den Vergleich als ausgewertete Regel ausführt und damit `pseudonym.query` und ein festgeschriebenes `PSEUDONYM_QUERY` verlangt. | [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation), SPEC-456 Nr. 1 und 6 a)–c), SEC-79 | `spec/specification.md` (Entwurf) · „Zur Prüfung der Leserechte nach Nr. 6 gehören auch die Regeln“ | nein · SEC-79 prüft Berechtigung und Audit einer ausgewerteten Regel, ohne einen Typfehler an der zweiten Position derselben Regel vorzugeben | Unbestimmter Auswertungsstatus an der Berechtigungsgrenze |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `spec/` · Vorprüfung | Objekte am Pfad und geschützte gespeicherte Attribute der betroffenen Regel fallen unter Nr. 6, einschließlich eines ungewählten Zweigs. Für den selbst gelieferten Wert gilt die Ausnahme in Nr. 6 a). HIDE/DENY verhindern das gesamte Ergebnis. Geprüft, ohne weiteren Befund. |
| `spec/` · Objektposition und Zweigauswertung | Für `if(true,true,flag)` gehört der dritte Operand nach SPEC-460 Nr. 10 b) zu den Eingaben. Liest die Regel das gleichnamige Feld an einem anderen Objekt, trifft der Typfehler am Ausgangsobjekt diese Position nicht. |
| `spec/` · Ergebnislisten | Bei erfolgreicher Prüfung des Aufrufs bleibt der Typfehler als `properties.flag / TYPE_MISMATCH` sichtbar. Die betroffene Regel liefert keinen Eintrag, weitere zutreffende Regeln liefern je einen, aufsteigend nach `packageId` und `ruleId`. Ein unabhängiger Auswertungsfehler bleibt dagegen nach Nr. 4 ein Aufruffehler. |
| `spec/` · Neuobjekt und Änderung | Text für ein BOOLEAN-Feld ersetzt bei einer Änderung den Prüfwert ohne Rückfall auf den gespeicherten Wert. Ein wirklich ungesetztes Feld folgt SPEC-460 Nr. 10 und SPEC-461 Nr. 3 b). Ein bei einem Update bloß ausgelassenes Feld behält seinen gespeicherten Wert. |
| `docs/plan/adr/` · Entscheidungsebene | Der Vorschlag präzisiert eine Rückgabe am bestehenden Port. Die Spezialregel für ein typwidriges Argument erfordert für sich keine Änderung an der DSL oder an der Transaktionsführung. |
| `blf/testing/` und §3-Entwurf | Der bestehende Fall prüft den Schema-Befund. Die Gegenproben des Architect decken unabhängige Treffer und vorhandene Werte ab. Die beiden zusammengesetzten Eingaben in F-1/F-2 fehlen. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Unbestimmter Vorrang bei mehreren Fehlern · Unbestimmter Auswertungsstatus an der
Berechtigungsgrenze

## Verdikt

**Merge-blockierend:** ja. Für die Kombinationen in F-1 und F-2 fehlt eine eindeutige Prüfform. Bei F-1 unterscheiden
sich Aufruffehler und Ergebnisliste, bei F-2 Berechtigungsentscheidung und Audit. Bei einer unabhängigen fehlerhaften
Regel ist der Aufruffehler bereits festgelegt. Die Leseberechtigung allein garantiert daher kein `ValidationResult`.

**Übergabe:** Architect und Planner erhalten die beiden Fälle für den Entscheidungsentwurf und seine Prüfmatrix. Eine
gezielte Nachschau umfasst allein F-1 und F-2, danach folgt die Operatorentscheidung. Statischer Entwurfsabgleich, keine
Gate-Ausführung.
