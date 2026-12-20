# Nachverifikation von slice-377 am 2026-12-20

**Prüfstand:** Hauptzweig-Vorgänger `ff91ed37f` mit den Änderungen von slice-377 bis `ed4282830`.
Die Nachprüfung betrifft die drei Befunde der [Erstverifikation](2026-12-20-slice-377-verifikation.md).
Verifier, GPT-6, unabhängiger Kontext. Maßstab sind §§2–3 des Slice-Plans und
`v7.0.0` · `regelwerk/modul-11-verification.md`.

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

**Vertragsstellen.** [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[SPEC-385](../../spec/specification.md#spec-385--auswertung-der-ausgelieferten-policy) Nr. 6 und 8 c),
[SPEC-387](../../spec/specification.md#spec-387--berechtigungsabfragen) Nr. 9 b) (4) und
[ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md).

## Befunde der ersten Verifikation

**V-1 erledigt.** Bei gespeicherter Editorverbindung prüft der Fall in `ModelPathDecisionTest` alle neun
Portentscheidungen mit einer Erlaubnis ohne Weg und einem Verbot mit Weg. Zum Elterndokument erwartet er dreimal
DENY, zum Editor nur bei ZERO_OR_MORE ein DENY und zur Einheit dreimal ALLOW. Auf JDK 21 und 25 ist der Fall grün.

**V-2 offen.** Die Budget- und Zählfälle sowie ihre früheren Rotbefunde sind in der Erstverifikation belegt.
§3 verweist auf diesen Befund. Ein zusätzlicher Laufbeleg für die Aufwandsbedingungen liegt der Nacharbeit nicht bei.
§2 verlangt weiterhin den Einzelnachweis für jedes Glied der geänderten Bedingungen im jeweiligen Arbeitsbaum.

**V-3 teilweise belegt.** Die neue Vergleichsprobe im gemeinsamen Hauptleser verlangt bei REVERSE zusätzlich
den Starttyp am ersten Relationsende. Der gültige Zielpfad über `identity_unit` erhält dadurch auf beiden JDKs
einen unerwarteten Verstoß an `target.path[0].relation`. Die Probe belegt, dass der Test diesen zusätzlichen
Anspruch an den Starttyp erkennt. Der Diff behält die richtungsabhängige Auswahl von `from` bei.
Ein beobachteter Rotlauf für die in §3 genannte ignorierte Richtung oder vertauschte Endauswahl fehlt weiterhin.
Die Erstverifikation belegt die Gegenproben zu `repeat` und dem zusätzlichen Feld.

## Laufnachweise und Verdikt

Die positiven JUnit-Berichte im Slice-Arbeitsbaum weisen auf jedem JDK 29 bestandene Fälle in
`ModelPathDecisionTest` und 18 in `ModelRuleReadingTest` aus. Die vier XML-Berichte enthalten beide benannten
Testmethoden jeweils in der zugehörigen Klasse. Das Verzeichnis `open-iam-377-integriert.OIrfEAyS` enthält den
positiven Testlauf. Die geänderte Leserbedingung, das Laufprotokoll und die zwei Fehlerauszüge liegen in
`open-iam-377-starttyp.hRDNUZrx` unter `aenderung.diff`, `test.log`, `test-befund.txt` und `testJdk25-befund.txt`.

**Closure blockiert.** V-2 und V-3 betreffen erneut die Klasse „Einzelnachweis der zugesagten Gegenproben
unvollständig“. Der Planner erhält beide offenen Nachweise zur vollständigen Deckung nach §2.
Der vorliegende Gate-Lauf endete an der Länge einer Sensorzelle. Die Zelle wurde anschließend gekürzt.
Der Nachweis von `make gates` nach der Hauptzweigübernahme steht aus.
