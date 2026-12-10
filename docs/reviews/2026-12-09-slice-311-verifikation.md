# Verifikation zu slice-311 — 2026-12-09

**Review-Art:** Verifikation gegen Definition of Done, Spezifikation und Liefergrenzen.

**Gegenstand:** `slice-311`, Quellstand `586e11f0eaf552eb4e96a3bb54158d54d5bad8d5`.
Gemeinsamer Prüfstand `db74fff90ba1fdb09957c16da227b0e2fb97f39e` in Welle 004.

**Rolle:** `.claude/agents/verifier.md` · **Datum:** 2026-12-09.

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

- Definition of Done und Liefergrenzen in `slice-311`. Slice 062 trägt die Form des gemeinsamen Ladefehlers,
  Slice 278 den produktiven Prozessport und Slice 283 den regulären Aktivierungsworker.
- [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) und
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit).
- [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md).
  SPEC-041 i), SPEC-442, SPEC-454, SPEC-457 und SPEC-486. `AGENTS.md` §6.
- Erstreview und Nachschauen R2 und R3 zu F-1 bis F-4. Der isolierte Prüfstand
  `586e11f0` liefert Vollgate und alle drei Durchstiche. Die 352 archivierten Manifest-Einträge stimmen.

## Abgleich mit der Definition of Done

| Lieferpunkt | Beleg |
|---|---|
| Prozessschritt und Korrelation | Die PostgreSQL-Probe liest den gebundenen Regelstand im regulären Prozessschritt und beobachtet den typisierten Ladefehler. Der Fachzustand bleibt unverändert. Zugleich beobachtet der Lauf im dauerhaften Audit Paketversion, Digest, Fehlercode und unveränderte Korrelationskennung. Der kalte Ladefehler vor Übernahme gibt nach dem Audit-Commit den ursprünglichen Fehlercode an `advance` zurück und erhält die offene, fällige Instanz. |
| Aktivierung und Cursor | Die PostgreSQL-Probe aktiviert den signierten Stand, bearbeitet eine erste Gruppe und beobachtet nach der späteren Ladeabweisung den vorhandenen Arbeitsstand, seinen unveränderten Cursor und dieselben Neuberechnungsaufträge. Die zwei getrennten Hintergrundaufrufe verwenden je einen eigenen Audit-Eintrag mit derselben UUID des gebundenen Vorgangs. |
| Atomarer Audit-Commit und Wiederholung | Beide produktiven Pfade belegen `RULE_PACKAGE_CHANGE`, `REJECTED`, `LOADED`, den Systemakteur `catalog` und die spezifizierten Felder. Bei Ausfall des Audit-Speichers bleibt der Commit aus, die Fachlage bleibt fällig und der Datenhaltungsfehler erreicht den Aufrufer. Der interne Konflikt-Retry verwendet beim Schreiben denselben Entwurf und hinterlässt genau einen dauerhaften Eintrag. |

Die abgelaufene letzte Lease prüft den Katalogstand lesend mit dem vorhandenen Auswertungsvertrag.
Eine erneut bestätigte Ladeabweisung beendet die Instanz mit `FAILED` und schreibt ihr Audit
im selben Commit. Ein überholter Lease-Stand schreibt kein Ereignis. Ein vorübergehender Lese- oder
Audit-Ausfall erhält die fällige Zeile. Der PostgreSQL-Fall beobachtet den einmaligen
Abschlusszähler `WorkResult(1, false)` und die erhaltene Zahl fachlicher Versuche.

Der Auswertungszeitgrenzen-Fall prüft den regulären Endzustand bei `EVALUATION_TIMEOUT` am
erschöpften Budget. Die Abbildung des Timeoutcodes ist von der gebundenen Ladeabweisung
getrennt. Der Slice prüft die Verarbeitung des Codes im Worker. Seine Entstehung an der
Engine-Zeitgrenze bleibt im vorhandenen Laufzeitumfang verankert.

## Laufbelege

- `make gates` liefert auf `db74fff9` Exit 0. Das JUnit-Archiv enthält 13700 Fälle
  in 256 Gate-Suiten. Der Vertragsbericht zählt 556 bestandene Fälle. SOLID meldet null Befunde
  und die Stempelprüfung besteht. Der Lauf übernimmt 0 der 44 stempelbaren Einheiten.
- Auf demselben Prüfstand liefern `make durchstich` 355 bestandene PostgreSQL-Fälle in
  65 Suiten, `make durchstich-keycloak` 13 und `make durchstich-ganzer-weg` 1.
  Alle vier Läufe liefern Exit 0 und ihre Rohberichte weisen null Fehlschläge, Fehler und Auslassungen aus.
- Der OOM-Kill-Zähler bleibt über alle vier Läufe bei 268. Der Arbeitsbaum-Inhaltshash
  bleibt nach den Durchstichen gleich. Der erzeugte Git-Diff enthält nur von den Prüfläufen geschriebene Stempel.

## Verdikt

Die drei technischen Lieferpunkte des Ladeaudits sind bestätigt. Die formale Closure hält
Integration, Review, Risikoausgänge und den Lerneintrag fest.
