# Verifikation von slice-377 am 2026-12-20

**Prüfstand:** Hauptzweig-Vorgänger `f80f31f2d` bis `c4c3753c8`. Rolle Verifier, GPT-6, unabhängiger Kontext.
Geprüft nach `.claude/agents/verifier.md` und `v7.0.0` · `regelwerk/modul-11-verification.md`.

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

**Eingangs-Kontext:** slice-377 §§1–3 und 5–8, slice-330 §6,
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) und g), SPEC-385 Nr. 6, 8 c) und 9,
SPEC-387 Nr. 9 b) (4), SPEC-542 Anm. 10,
[ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md),
[ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
[ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
[Erstreview](2026-12-20-slice-377-review.md) und [Nachschau](2026-12-20-slice-377-nachschau.md) liegen vor.

## Lieferpunkte und Findings

| ID | Lieferpunkt | Bestätigt | Offener DoD-Nachweis |
|---|---|---|---|
| V-1 | Anfang der Kette | Der Graphfall prüft alle neun Zellen der Anfangsmatrix mit gespeicherter Editorverbindung. Der optionale Direktanfang war vor der Korrektur auf beiden JDKs rot. Der Portfall mit alleiniger Erlaubnis verweigert für alle drei Wiederholungsmaße. | Die Anfangsmatrix in §3 verlangt die Portentscheidung je Zelle für eine Erlaubnis ohne Weg und ein Verbot mit Weg. Der Port-Budgettest benutzt eine leere Sicht. Beim Vorschlag zum Elterndokument erwartet er deshalb dreimal ALLOW, während die geplante verbundene Sicht dreimal DENY verlangt. Der Graphfall prüft dort einen booleschen Wegtreffer. |
| V-2 | Aufwand | Die Budgetpaare prüfen 10000 und 10001, die Zählfälle die gelesenen aktiven und ruhenden Kanten in beiden Durchläufen sowie Vorschläge je Weg. In den isolierten Zählproben zeigen die Fehlerausgaben 9999 bei erwarteten 10000 und 1 bei erwarteten 3. | Die beiden roten Tests instanziierten eine jeweils geänderte Kopie der Graphklasse im Testquellsatz. Der Hauptpfad und die übrigen Verbraucher liefen gegen die gelieferte Klasse. §2 verlangt den Einzelnachweis für die Glieder der geänderten Bedingungen. Die beiden Kopien und der rote Vorzustand des direkten optionalen Anfangs belegen diesen Umfang nur teilweise. |
| V-3 | Ansatz eines Schritts | Der Test vergleicht für Regel und Ziel die vollständigen Feldlisten bei beiden gültigen Richtungen, ungültiger Richtung, fehlerhaftem repeat, Zusatzfeld und kombinierten Fehlern. Die gesonderten Änderungen für repeat und das Zusatzfeld liegen im Hauptleser und erzeugten jeweils den fehlenden Relationsverstoß. | Die Richtungsprobe fügte bei ungültiger Richtung einen Relationsverstoß zur Fehlerliste hinzu. Die Auswahl des Anfangsendes für gültige Richtungen blieb unverändert. Damit ist der beobachtete Fehlerlistenunterschied belegt. Der in §3 benannte Nachweis für die Abhängigkeit des Ansatzes vom Richtungswert bleibt offen. |

Die drei Modellleserproben und die zwei Zählproben liefen in getrennten Kopien von `b5b1b9b1b`.
Ihre Arbeitsbaum-Diffs sowie die Ausgaben von `test` und `testJdk25` wurden mit den Sollwerten verglichen.
Die Nachschau bestätigt die beiden überarbeiteten Review-Punkte zur Vorwärtssuche und zur alleinigen Erlaubnis.

## Plan, Diff und Laufbelege

- Der fachliche Diff betrifft die beiden geplanten Hauptklassen und Testklassen. Die Bindung von
  `make test` und ihre Sensorbeschreibung sind nachgezogen. Die Verträge in Lastenheft, Spezifikation und
  öffentlichem Port gelten weiter. Die Abgrenzungen zu Tiefe, Bedeutung ruhender Beziehungen, Relationsfragen
  ohne Ziel, Nachbarfeldern und Fehlerreihenfolge verlangen keinen weiteren Lieferpunkt.
- Die JUnit-Berichte beider JDKs nennen je 29 erfolgreiche Fälle in `ModelPathDecisionTest` und 18 in
  `ModelRuleReadingTest`, einschließlich der Nacharbeit. Die Vertrags-XML nennt 589 Fälle und null Fehler.
  Das Integrationsprotokoll weist die Archiveinheit als erfolgreiche Stichprobe sowie zwei weitere
  Adapter- und beide DDL-Einheiten als übernommene PASS-Ergebnisse aus.
- Das Protokoll von `make spec-abdeckung` nennt 2829 gekennzeichnete Fälle und null Formbefunde. Die neuen
  Tests tragen die Kennungen im KDoc. Die Matrix steht nach dem Hauptzweig-Merge in `4146c622c`.
  Der lokale Gate-Nachweis nennt `306aae8a9`. Der darin enthaltene Stempel-Check meldet gültige Stempel
  ohne fehlende Integrations- oder Generatoreinheit. Bis zum Prüfstand folgen nur Matrix, erzeugte Teststempel
  und Nachschau. Die Verifikation hat die vorhandenen Belege gelesen.
- Die geschlossene Pfadliste aus SPEC-542 Anm. 10 Nr. 7 trifft keine Datei des Slice-Diffs. Die Stempel mit
  dem Namen der Referenzanwendung liegen unter `stempel/`. Für diesen Diff ist an der Slice-Closure kein E2E fällig.
- §7 mit Lernsignal, Beobachtungsregister und Risikoausgängen sowie der Gate-Beleg auf dem Hauptzweig gehören
  zur späteren Closure. Die Paarungen aus Anker, Folge-Slice und Register prüft die Wellen-Closure.

## Verdikt

**Closure blockiert.** Die grünen Läufe und die geschlossenen Review-Findings sind bestätigt. V-1 bis V-3
bleiben als Differenzen zwischen Lieferzusage und vorliegendem Beleg beim Planner und Implementer.
