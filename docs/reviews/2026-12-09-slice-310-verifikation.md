# Verifikation zu slice-310 — 2026-12-09

**Review-Art:** Verifikation gegen Definition of Done, Spezifikation und Liefergrenzen.

**Gegenstand:** `slice-310`, Quellstand `f5e8dfa188e8a387f4efc3abcde1f692f646ca58`.
Gemeinsamer Prüfstand `2bd399616d62a4af8add19ce3ad62e84f07f8694` auf Hauptstand `bfb77af94`.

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

- Definition of Done und Liefergrenzen in `slice-310`. Slice 062 trägt die Formprüfung für neue Aufrufe,
  Slice 278 den produktiven Prozessport.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) und
  [LH-FA-08](../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung).
- [ADR-0021](../plan/adr/0021-workflow-engine.md). SPEC-042 h), SPEC-085 E2E-046, SPEC-086,
  SPEC-454, SPEC-462 und SPEC-494. `AGENTS.md` §3.9 und §6.
- Erstreview und Nachschauen R2 und R3. Der im letzten Review geprüfte Testquelltext ist auf dem
  gemeinsamen Prüfstand bytegleich.

## Abgleich mit der Definition of Done

| Lieferpunkt | Beleg |
|---|---|
| Initialisierung und Aufrufform | Die PostgreSQL-Suite prüft 35, 129 und einen nichtnumerischen Wert auf `INSTALLATION_CONFIGURATION_INVALID` vor dem Datenzugriff. In beiden Referenzprofilen prüft sie ohne Einstellung und mit der Token-Grenze 40 die drei UUID-Schreibweisen, akzeptierte Tokens und Gegenfälle. Erfolgreiche Aufrufe behalten die Zeichenfolge in Ereignis, Audit und wartender Instanz. Abgewiesene Aufrufe lassen JDBC-Zugriffe, Bestandszähler, Outbox, Audit und beobachtete Logs unverändert. |
| Persistierter Token beim Wiederanlauf | In beiden Profilen startet eine Instanz mit einem gültigen Token und wartet. Die neu initialisierte Komposition ohne Token-Einstellung weist einen neuen Command mit der alten Kennung ab. Der Adapter sieht denselben `ProcessExecutionRef`. Im Brokerprofil empfängt die neue Komposition das zuvor gespeicherte Outbox-Ereignis. Im lokalen Profil verbraucht sie den vor dem Neustart gespeicherten Treffer. Beide Wege schließen dieselbe Instanz mit unveränderter Korrelationskennung und mit der Ereigniskennung als Verbrauchsnachweis ab. |
| Buchstabengenaue UUID | In beiden Profilen bleibt die mit Großschreibung gestartete Instanz nach dem Ereignis mit kleingeschriebener UUID unverändert wartend. Erst das Ereignis mit exakt gleicher Zeichenfolge führt über den beobachteten Prozessrückruf zu `COMPLETED`. Das Orakel belegt die Instanzkennung, die Korrelationskennung und das tatsächlich verbrauchte Ereignis. |

Die beiden Profile nutzen den registrierten neutralen Fachtyp `contract_object` und reguläre
Create- und Update-Commands für dessen ungeschütztes Attribut `name`. Die Registrierung bringt
weitere Attribute für andere Prüffälle mit. Ihre vollständige Pseudonymisierungsbindung folgt
in Slice 317 beziehungsweise in der formalen Profilprüfung. Der Nachweis gilt für die beobachteten
Referenzpfade. Die formale Parität aller Kompositionen nach SPEC-086 verbleibt bei M4.

## Laufbelege

- `make gates` liefert auf `2bd39961` Exit 0. Das JUnit-Archiv enthält 13694 Fälle
  in 254 Gate-Suiten. Der Vertragsbericht zählt 556 bestandene Fälle. SOLID meldet null Befunde
  und die Stempelprüfung besteht.
- Auf demselben Prüfstand liefern `make durchstich` 339 bestandene PostgreSQL-Fälle in
  62 Suiten, `make durchstich-keycloak` 13 und `make durchstich-ganzer-weg` 1.
  Alle vier Läufe liefern Exit 0 und ihre Rohberichte weisen null Fehlschläge, Fehler und Auslassungen aus.
- Der OOM-Kill-Zähler bleibt über alle vier Läufe bei 268. Der Arbeitsbaum-Inhaltshash
  bleibt nach den Durchstichen gleich. Der erzeugte Git-Diff enthält nur von den Prüfläufen geschriebene Stempel.

## Verdikt

Alle drei technischen Lieferpunkte im abgegrenzten Korrelations- und Wiederanlaufpfad sind bestätigt.
Die formale Closure verankert Integration, Review, Risikoausgänge und den Lerneintrag.
