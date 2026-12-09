# Verifikation von Slice 281 — 2026-12-09

**Rolle:** Verifier · **Modell:** Codex · **Datum:** 2026-12-09.

**Prüfgegenstand:** Produktfixpunkt `e9316094e4a81992ee7b5de821bc005bd0641eb8`. Vergleichsbasis `3af2c3545`.
Integrationsstand `77638520abceceefac5a78552e7fcfe5c22f9203`.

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

**Prüfkontext:** `slice-281` §1 bis §7, `SPEC-043`, `SPEC-047`, `SPEC-186` Nr. 3, `SPEC-441` Nr. 4 b),
`SPEC-460`, `SPEC-461`; [ADR-0061](../plan/adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md),
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) und
[LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung).

## Lieferpunkte und Belege

1. Paketleser und Regelprüfung lassen skalare `resource`-Pfade an berechneten Attributen zu. Der Checker hält die
   Relationenkette und das Attribut des Endtyps zusätzlich zur flachen Projektion fest. Der Test über zwei Typen
   prüft die exakte Kante und erzeugt eine abzuweisende zyklische Abhängigkeit. Leere und zu tiefe Pfade,
   unbekannte Relationen, nicht passende Endtypen und Mehrfachkanten haben getrennte Gegenproben.
2. Die Vorbereitung löst Max-1-Pfade im Mandanten über `RelationStore` auf. Die reine Auswertung erhält das
   Pfadbild mitsamt Ziel, Eingabegröße und Abweisung. Das Testorakel unterscheidet leere Pfadeingaben von einem
   typisierten Wert. Deterministische Grenzen und deren Namen sind geprüft. Strukturtyp `UUID` zählt mit 16 Byte,
   auch bei Objektkennung und Attribut am Relationsziel. Formatgleicher Text behält seine UTF-8-Länge.
3. Zwei PostgreSQL-Fälle laden ein signiertes wirksames Regelpaket in der Basiskomposition und legen vorhandene
   Aufträge im abgeleiteten Schema an. Vollständiger Zweischrittpfad und fehlender zweiter Schritt erzeugen
   unterschiedliche gespeicherte Ergebnisse. Im ersten Fall endet jeder Auftrag in `COMPLETED`. Der zweite Fall
   ändert das Zielobjekt mit einer weiteren Verbindung nach dem ersten Commit der Verarbeitung des bereits
   übernommenen Auftrags. Dieser Commit schließt `prepare` ab. Das Orakel erwartet `COMPLETED`, den neuen Endwert
   und genau eine Versionserhöhung. Im Abschluss löst der
   Runner dieselbe Grundlage unter sortierten Quell- und Zielzeilensperren erneut auf. Ein abweichendes Lesebild
   löst einen internen Konflikt mit Wiederholung aus.

Der Scheduler unterscheidet direkte Eingaben von Pfadkanten auf demselben Typ. Eine Objektanlage erzeugt
weiterhin Aufträge für berechnete Attribute. Der transitive Rechtefall bleibt ohne vollständige Urheberbindung
bei `PENDING` und lässt das Objekt unverändert. Mehrfachpfade, produktive Rückwärtssuche und ihre Urheberbindung,
konfigurierbare Laufzeitgrenze sowie der geöffnete Modellpfad behalten ihre eigenen Träger.

Produktionsänderungen, die Prüfungen berühren, sind in der Sensorbeschreibung für `make test` und `make durchstich`
verankert. Review, Risikoausgänge, Register und Paarungen gehören zur jeweiligen Übergabe an den Planner.

## Sensorbelege

- `make docs-check` im Verifikationsklon meldete auf dem Produktfixpunkt und dem Integrationsstand null Befunde.
  `git diff --check` war für den Produktdiff und für den Integrationsdiff zum ersten Elternstand grün.
- Das Vollgate des Implementers nennt `e9316094e4a81992ee7b5de821bc005bd0641eb8` und Exit 0. Es übernahm 36 von
  44 stempelbaren Einheiten. Die Vertragsprüfung meldete 556 PASS und null FAIL. Architektur und SOLID meldeten
  null Befunde, die Stempelprobe 254 erwartete Ergebnisse ohne Abweichung.
- Die zugehörigen XML-Berichte weisen für JDK 21 und 25 je 27 `RecalculationTest`-, vier
  `RelationEvaluationBudgetTest`-, 15 `RuleCheckerTest`- und zehn `RulePackageReaderTest`-Fälle ohne Fehler,
  Fehlschläge oder ausgelassene Tests aus.
- Der Integrationsstand enthält den Produktfixpunkt und den separaten Stempelnachweis. Gegenüber dem Fixpunkt
  bleibt die Engine des Slice unverändert. Der zusätzliche PostgreSQL-Prozessfall aus Slice 244 und die gemeinsame
  Sensorzeile sind im Integrationsdiff enthalten.

- `make gates` auf `77638520` endete mit Exit 0. Die Vertragsprüfung meldete 556 PASS und null FAIL.
  Architektur und SOLID meldeten null Befunde, die Stempelprobe 254 erwartete Ergebnisse ohne Abweichung.
- `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten auf `77638520`
  jeweils mit Exit 0. Die XML-Suites enthalten 206, 13 und 1 Tests, jeweils ohne Fehlschläge, Fehler oder
  ausgelassene Tests. Beide `RelationPathDurchstichTest`-Fälle finden sich erfolgreich im PostgreSQL-XML.

## Verdikt

Die technische DoD für Slice 281 ist am integrierten Stand erfüllt. Pfadbindung, die Abgrenzung der Skalarform,
Budget und erneute Vorbereitung haben unabhängige Belege. Die Nachschau trägt ihren eigenen Prüfstand. Die
Übergänge der Lifecycle-Ablage, der Registerbeleg und die Risikoausgänge bleiben beim Planner.

**Verifiziert durch:** Codex in unabhängiger Verifier-Rolle.
