# Review-Report: slice-699 — 2026-12-30

**Review-Art:** Code, gezielte Nachschau zur Korrektur von F-20 und zur Zuordnung der beiden Timerfälle.

**Gegenstand:** slice-699, gemeinsamer Vorgänger auf main `2b630e52bff72b04f8d9646126cc53626e5e96b9`.
Der Vergleich auf dem Zweig `slice-699` umfasst `ProcessFallbackRouteTest.kt` und die zugehörigen Stempel.

| Stand | Geprüfter Commit |
|---|---|
| Voriger Reviewstand | `5ff31d72cb12c5c7a215436296f63af570cd01c0` |
| Korrektur und Lauf | `7071cbceeb3d3694228a47d526ed6400dff3921e` |
| Lieferstand einschließlich Stempel | `826e2a98bea4392efd35355d74829bda876ccacf` |

Die Pfadliste stimmt mit dem Git-Vergleich überein. Ohne `stempel/` ergeben sich folgende SHA-256-Werte.

| Umfang bis zum Lieferstand | SHA-256 |
|---|---|
| Seit dem gemeinsamen Vorgänger | `8cc1b7480e91dcd8f5587fd37dba8df7ec63379d01da943877cc9ee10ac9dc60` |
| Seit dem vorigen Review | `66d97f99bbb1fee3e1d65df27807bb1fb2d586050d9c79a53bd8618dffbea309` |

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-30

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

- slice-699 §3, vierter Reviewbericht zu F-18 bis F-20, Übergabe zur fünften Nachschau,
  Git-Vergleiche, beide Falllisten, Laufprotokoll und XML-Belege.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [ARC-004](../../spec/architecture.md#arc-004),
  [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 4,
  [ADR-0208](../plan/adr/0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md) Nr. 1 und 2,
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5.
- [SPEC-401](../../spec/specification.md#spec-401--befehle-eines-prozesses) Nr. 4 a) (6), c), e), k) (1), (7)
  und [SPEC-462](../../spec/specification.md#spec-462--prozessdefinition-auslöser-schritte-fristen-und-activities)
  Nr. 1 bis 4. Suchbegriffe der fachlichen Nachschau waren unter anderem `SPEC-401`, `originalState`,
  `CommandRejected`, `afterRejection`, `branchReturns` und `rejectedCode`.
- `AGENTS.md` §§3.7 und 3.8, `harness/README.md`, `.claude/agents/reviewer.md` und
  `.claude/commands/implement-slice.md` Schritte 18 und 20–22.

## Findings

Keine neuen Befunde.

### Ausgang von F-20

**Behoben.** Der Diff außerhalb der Stempel ändert allein zwei KDoc-Zeilen in
`ProcessFallbackRouteTest.kt` Z. 304–305. Der Fall in Z. 309–340 prüft die gespeicherte Kopie in Version 3,
ihre Herkunft, den Entzug und das Ausbleiben einer vorzeitigen Auswertung hinter dem Timer. Er umfasst
beide historischen Eingänge mit und ohne Liste. Die Zuordnung zu SPEC-401 Nr. 4 a) (6), c) und
[LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)
entspricht dem Ablauf. Die Klasse trägt keinen ergänzenden Tag. Der Bezug zu Z1 und R11 entfällt an diesem Fall.

Der getrennte Fall in Z. 139–166 stellt mit `collide()` die Kollision her. Er prüft das Warteziel,
`afterRejection`, den Auswahlcode und die fehlende Wirkung. Hier bleibt die Zuordnung zu
SPEC-401 Nr. 4 c), e), k) (1), (7) und
[LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) begründet.

Der vollständige Vergleich der archivierten Falllisten aus `r3final` und `r4final` zeigt allein in Zeile 3213
den entfallenen Zusatz k) (1) beim Beleg der Kopie. Beide Fälle stehen mit `PASS` in der Fallliste.
Die gezählten Kennungen und die Matrix blieben gleich.

### Laufbelege und Grenzen

Die Nachschau lief lesend in einer eigenen Wegwerfkopie aus `git archive`. Ich habe keine Tests,
Builds oder Mutationen gestartet. Der gelieferte Lauf mit `make gates` endete um 20:43:09 MEZ mit Exit 0.
Die archivierte XML-Auswahl enthält auf JDK 21 und 25 je 58 erfolgreiche Fälle, darunter alle elf aus
`ProcessFallbackRouteTest`. Der Lieferstand ergänzt zum Lauf allein die Stempel samt Abdeckung.
Die sechs Eingangshashes der neu gelaufenen Einheiten stimmen mit den Stempeln und ihrem `PASS` überein.
47 weitere Einheiten wurden übernommen. `make contract-test` meldet 637 erfolgreiche Vertragsfälle,
`make spec-abdeckung` 4943 gekennzeichnete Fälle und null Befunde. Die JVM-Prüfung meldet je JDK
4056 Formen ohne Befund.

`make stempel-check` meldet für Archiv und Keycloak weiterhin ungültige Integrationseingänge.
Auf dem gemeinsamen Stand mit slice-562 bleiben `make integration-test`, erneute Gates und die Prüfung der
Stempel offen. Der E2E-Abschluss und die Verifikation gehören zur weiteren Übergabe.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-process/src/test` · KDoc und Tags beider Timerfälle | geprüft, ohne Befund |
| `docs/developer` · Zuordnung der beiden Fälle und unveränderte Zählung | geprüft, ohne Befund |
| `stempel/` · Zuordnung der sechs neu gelaufenen Einheiten | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine

## Verdikt

**Merge-blockierend:** nein. F-20 ist geschlossen. Aus der Nachschau bleibt kein offener Reviewbefund.

**Übergabe:** Review für den geprüften Stand freigegeben. Die Verifikation der Lieferpunkte und der
abschließenden Laufbelege erfolgt in getrenntem Kontext.
