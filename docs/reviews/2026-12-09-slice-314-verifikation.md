# Verifikation zu slice-314 — 2026-12-09

**Review-Art:** Verifikation gegen Definition of Done, Spezifikation und Liefergrenzen.

**Gegenstand:** `slice-314`, Quellstand `a3ed37da58e6502360234d67171e9ed0efffde28`.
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

- Definition of Done und Liefergrenzen in `slice-314`, geschützter Objektpfad aus `slice-301`
  und gespeicherter Schlüsselbestand aus `slice-318`.
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) und
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen).
- [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md).
  SPEC-235 Nr. 4 und 7, SPEC-236 Nr. 2 und 5, SPEC-240 Nr. 1 und SPEC-356 Nr. 7.
- `AGENTS.md` §3.9 und §6. Erstreview und Nachschauen R2 und R3 des gemeinsamen Stands.

## Abgleich mit der Definition of Done

| Lieferpunkt | Beleg |
|---|---|
| Mandantenbezogene Gleichheitsformen | Die PostgreSQL-Quelle verwendet den erfassten MAC-Schlüsselbestand, einen lesbaren älteren Stand und eine aktuelle Form. Der Fall vergleicht zulässige verschiedene Unicode-Kodierungen desselben Werts. Die gebundene Normalisierung erhält die gespeicherte ältere Form. Die Befehlswiederholung folgt derselben Aufrufform. |
| Gleichheit und Änderung am geführten Attribut | Die reguläre Komposition verwendet den aufgeschlossenen Tresoreintrag für den Vergleich. Gleichheit erhält Objektversion, Token und Referenzzahl. Abweichung und Entfernung führen zu `ATTRIBUTE_SOURCE_MANAGED`; das Abweisungs-Audit ist wertfrei und der Fachzustand bleibt unverändert. Ein ungeführter Wert behält den regulären Fehlerweg. |
| Fehlender oder nicht lesbarer Schlüssel | Der Fall verwendet den erfassten, über die Verwahrung fehlenden Schlüssel und bestätigt den vorgesehenen Fehler bei unverändertem Zustand. Die Orakel prüfen Antwort, gespeichertes Audit und erkennbare Diagnosedaten auf die Abwesenheit von Klartext und Gleichheitsformen. |

**F-6.** Eine echte neue Version mit fortgeführtem Token erhöht dessen Referenzzahl. Die direkte
Mutation und das Rückschreiben des Workers belegen dies am PostgreSQL-Bestand. Der No-op und
die Wiederholung am Ledger lassen Version und Referenzzahl unverändert. Die Referenzoperation
verwendet dieselbe Mandantentransaktion wie die Versionsschreibung. Die Löschprobe belegt die
spätere Freigabe der tatsächlich gespeicherten Referenzen.

**F-9.** Der reguläre PostgreSQL-Durchstich prüft die nicht verfügbare Referenzerhöhung an der
bestehenden eingeschränkten Anwendungsrolle. Die Mutation liefert `PSEUDONYMIZATION_UNAVAILABLE`
mit bereinigter Fehlerausgabe. Der separate Leseschritt beobachtet den Rollback der Objektmutation
und die unveränderte Referenzzahl. SQL-Konflikte folgen dem bestehenden Transaktionswiederholungsweg.

Die produktiven Quellenläufe und ihre legitimen Schreibanlässe liegen in Welle 005. Die reguläre
Schreibwirkung für pseudonymisierte Werte folgt in `slice-317`, die typisierte Gleichheitsauswahl
in `slice-305`.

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

Die drei technischen Lieferpunkte des Quellvergleichs und die Referenzkorrekturen F-6 und F-9
sind bestätigt. Die formale Closure verankert Integration, Review, Risikoausgänge und Lerneintrag.
