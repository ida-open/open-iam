# Verifikation zu slice-306 — 2026-12-09

**Review-Art:** Verifikation gegen Definition of Done, Spezifikation und Liefergrenzen.

**Gegenstand:** `slice-306`, Quellstand `0d25afefce0e2f235917fb8b1105513155249af5`.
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

- Definition of Done und Liefergrenzen in `slice-306`.
- [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) und
  [LH-QA-14](../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler).
- [ADR-0003](../plan/adr/0003-deklarative-ausdruckssprache.md). SPEC-254 Nr. 2,
  SPEC-387, SPEC-460 Nr. 6, 7 und 10 b). `AGENTS.md` §3.9 und §6.
- Erstreview und Nachschauen des numerischen Katalog- und Policy-Prüfpfads. Der isolierte Prüfstand
  `9eb4cc67` liefert Vollgate und alle drei Durchstiche. Die 389 archivierten Manifest-Einträge stimmen.

## Abgleich mit der Definition of Done

| Lieferpunkt | Beleg |
|---|---|
| Paketannahme und Typprüfung | Der signierte PostgreSQL-Paketpfad belegt verortete Abweisungen bei ungültigen Zahlenliteralen und Argumenten, einem falschen Argumenttyp und fehlerhaften oder dynamisch vorgegebenen Rundungsstellen. Das angenommene Paket verwendet die numerischen Operator- und Funktionssignaturen bis in den produktiven Worker. Die signierten Policy-Prüffälle prüfen die Attributgrenzen von skalaren und Listenwerten am registrierten Snapshot. |
| Produktive Zahlenwerte | Der Worker speichert eine neue korrekte Version mit gemischten Ganzzahl- und Dezimaleingaben, typisierten Ergebnissen, leeren Sammlungen und durch das Zielattribut begrenzter Dezimalform. Der Produktfall prüft den wertgleichen Dezimalvergleich und den benachbarten Wert in einem signierten Berechtigungsmodell auf dem echten PostgreSQL-Objekt. Die Einheitsfälle prüfen auf beiden JDKs die Rundung halber Werte beider Vorzeichen sowie die Rundungsstellen 0 und 18. |
| Fehler und Transaktion | Die Einheitsfälle prüfen 64-Bit-Überlauf, die Obergrenze von 38 Dezimalstellen, Nulldivision, unzulässigen Zahlentext und den ungewählten Zweig. Der produktive Schritt meldet `EVALUATION_ERROR` am gespeicherten Stand. Beim Worker bleiben im Versuch mit unzulässigem Zielwert und weiteren Auswertungsfehlern Objektversion und Ereignisse gleich. Der Auftrag bleibt für seinen regulären Retry erhalten. |

Der gemeinsame Zahlentypvergleich bindet die Gleichheit an den Dezimalwert unabhängig von seiner
Skala. Die Prüfungen der Policy-Fixture verwenden dieselben registrierten Zahlen- und Listengrenzen
wie der Objektpfad. Die PostgreSQL-Orakel belegen den Betriebsweg über Paketannahme und Rückschreiben
sowie die vollständige Abweisung ohne Teilschreibung.

Der reguläre Schrittfall belegt den Fehlercode am Produktpfad. Der gerichtete Einheitsfall hält die
Nulldivision als eigenen Fehlergrund im geprüften Ausdruck fest. Die folgenden Ausdrucksfamilien und
die in Slice 290 geführte Laufzeitgrenze behalten ihre im Wellenplan ausgewiesenen Träger.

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

Die drei technischen Lieferpunkte im abgegrenzten numerischen Umfang sind bestätigt. Die formale
Closure verankert Integration, Review, Risikoausgänge und den Lerneintrag.
