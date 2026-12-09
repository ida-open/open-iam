# Verifikation zu slice-062 — 2026-12-09

**Review-Art:** Verifikation gegen Definition of Done, Spezifikation und Liefergrenzen.

**Gegenstand:** `slice-062`, Quellstand `229d86f741e10bc6cdaa5d69dc65f69a7c182dfe`.
Gemeinsamer Prüfstand `22138e2a0823255b21de05ac165f627971478a5f` auf Hauptstand
`4c2896faea5c203f9095019ee338c1d642727c1d`.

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

- Definition of Done und Liefergrenzen in `slice-062` mit
  [CO-008](../plan/carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md).
- [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) und
  [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete).
- SPEC-004, SPEC-041 i), SPEC-042 h), SPEC-442, SPEC-486 und SPEC-494.
- [ADR-0003](../plan/adr/0003-deklarative-ausdruckssprache.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) und
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md).
- `AGENTS.md` §3.9 sowie `v7.0.0` · `regelwerk/modul-11-verification.md`.
  Code-Erstprüfung und zwei Nachschauen bis R5 mit den Befunden F-1, F-2 und F-2b.

## Abgleich mit der Definition of Done

| Lieferpunkt | Beleg |
|---|---|
| Installationsweite Form der Korrelationskennung | Objekt-, Schema- und Katalogports verwenden die an der Komposition gebundene Kennungsform vor dem Datenzugriff. Testfälle prüfen Standard-UUID, erhaltene Groß-/Kleinschreibung, konfigurierte Token-Zeichen, Grenzwerte und ungültige Installationseinstellungen. Beide Schemaport-Fälle in PostgreSQL bestätigen die tatsächlich gebundene Tokenform und die Abweisung oberhalb der Grenze. Damit ist F-1 geschlossen. |
| Ladeaudit und ausbleibende Fachwirkung | Die Fälle für Objektmutation, Katalogaktivierung und Neuberechnung beobachten `RULE_PACKAGE_CHANGE` mit `LOADED`, Korrelationskennung, Paketbezug, Digest und Fehlercode. Die Assertions zu Objektversion, Auftragsstatus und Outbox belegen die ausbleibende Fachwirkung bis zum erfolgreichen Wiederanlauf. |
| Abweisung fremder Arbeit | `RecalculationTest` prüft alle vorhandenen `BackgroundWork`-Werte außer `RECALCULATION` auf `SCHEMA_VALIDATION_FAILED`, ebenso den falschen Geltungsbereich der unterstützten Arbeit. Der Fall beobachtet null gestartete Datenhaltungstransaktionen vor der Geltungsbereichs- und Formabweisung. |

## Wiederanlauf der Ladeabweisung

**F-2.** Bei vorübergehend unverfügbarer Audit-Datenhaltung bleibt die letzte Lease beobachtbar fällig.
Wenn die erneute Ladeprüfung dieselbe Abweisung feststellt, schreibt die Wiederholung das reguläre
Ladeaudit und die Quarantäne gemeinsam. Lease-Version und Versuchszähler bleiben erhalten. Der
vorige Worker kann keine Fachwirkung für diese Lease nachholen. Der PostgreSQL-Fall verwendet einen
kontrollierten Ausfall am Audit-Schreibpfad und prüft beide Zustände und das Ereignis.

**F-2b.** Bei der erneuten Prüfung des relevanten aktuellen Modells hält ein vorübergehender Lese- oder
Audit-Ausfall die abgelaufene Lease fällig. Ein unbestimmter Policy-Fehler liefert denselben Ausgang.
Eine typisierte Modell-Ladeabweisung schreibt atomar das Ereignis und setzt den Auftrag auf `PENDING`
mit geltendem Backoff und um eins verringertem Versuchszähler. Der Test beobachtet genau ein Ereignis,
unveränderte Objektversion und Outbox und den späteren erfolgreichen Lauf mit derselben Historie.
Die beiden Lease-Fälle sind auf JDK 21 und JDK 25 nachgewiesen.

Der Auftrag hält den gepinnten Regelstand. Die Nachprüfung betrachtet das beim Wiederanlauf wirksame
Modell und auditiert die dort beobachtete Abweisung. Eine Garantie für die nachträgliche Benennung
eines inzwischen abgelösten Modells setzt einen dauerhaft gespeicherten Abweisungsbezug oder ein eigenes
Transaktionsprotokoll voraus.

Die aktuellen Ausdrucksfamilien und die produktiven Laufzeitpfade folgen den geplanten Trägern.
R-19 verbleibt bei den Ausdrucks- und Laufzeit-Slices. Weitere Ladeauditpfade aus R-20 gehören zu
`slice-302`, `slice-303`, `slice-304` und `slice-311`. Der Wiederanlauf für E2E-046 gehört zu `slice-310`.

## Laufbelege

- `make gates` liefert auf `22138e2a` Exit 0. Das JUnit-Archiv enthält 13471 Fälle
  in 216 Suiten. Der Vertragsbericht zählt 556 bestandene Fälle. SOLID meldet null Befunde
  und die Stempelprüfung besteht.
- Auf demselben Prüfstand liefern `make durchstich` 315 bestandene PostgreSQL-Fälle in
  59 Suiten, `make durchstich-keycloak` 13 und `make durchstich-ganzer-weg` 1.
  Alle vier Läufe liefern Exit 0 und ihre Rohberichte weisen null Fehlschläge, Fehler und Auslassungen aus.
- Der OOM-Kill-Zähler bleibt über alle vier Läufe bei 268. Der Arbeitsbaum-Inhaltshash
  bleibt nach den Durchstichen gleich. Der erzeugte Git-Diff enthält allein authentische Prüf-Stempel.

Der vorherige Qualifikationsversuch `51a314cb` erreichte die Testmatrix. Die SOLID-Prüfung wies die
Klassengröße von `RecalculationTest` ab. Der Prüfdiff zum endgültigen Stand umfasst drei Testdateien.
Alle 32 Testmethodenkörper sind bytegleich. Die Ladeauditfälle stehen im endgültigen Stand in
`RecalculationLoadAuditTest`. Produktquellen, PostgreSQL-Fälle und Schwellen bleiben identisch.

- R3 auf `7d90f30df` belegt 307 PostgreSQL-Fälle in 56 Suiten. Das Manifest enthält 62 geprüfte Einträge.
- R5 auf `229d86f74` belegt 124 fokussierte Fälle in sechs Suiten und die zugehörigen Sensoren. Die 22
  Manifest-Einträge stimmen. Die Verifikation wertet die Rohberichte und ihre Fehlerorakel aus.

## Verdikt

Alle drei technischen Lieferpunkte im abgegrenzten Umfang sind bestätigt. Die Rückkehr zur Arbeit nach
einem Laufzeitfehler außerhalb der gewöhnlichen Ausnahmebehandlung bleibt eine Betriebsfrage aus §6.
Die formale Closure hält Produktintegration, Review, Risikoausgänge und den Lerneintrag fest.
Die Wellen-Closure prüft Anker, Folge-Slices und Register.
