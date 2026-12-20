# Nachverifikation des Lieferbelegs zu V-2 von slice-377 am 2026-12-20

**Verdikt. V-2 bleibt für beide Zählstellen offen.** Beide Portmethoden bestanden auf JDK 21 und 25. Die Lieferklassen zeigen die vorgesehene Buchungsreihenfolge. Für keine der beiden Stellen enthält das neue Paket ein beobachtetes Scheitern des Porttests, das sich einem einzelnen Bedingungsglied zuordnen lässt.

**Prüfstand.** Hauptzweig-Vorgänger `98d91439a`, Lieferstand des Slice-Zweigs `182f7f091`, Planstand `42831ba0c`. Der Diff zwischen Liefer- und Planstand betrifft ausschließlich den Slice-Plan. Verifier, GPT-6, unabhängiger Kontext. Prüfauftrag sind die ergänzten Belege zu slice-377 §§2–3 für [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), SPEC-385 Nr. 6 und SPEC-391. Maßstab ist `v7.0.0` · `regelwerk/modul-11-verification.md` §Bewusstes Brechen für DoD-Testbehauptungen. Der frühere Teilnachweis an Testkopien steht in der [Erstverifikation](2026-12-20-slice-377-verifikation.md).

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

## Zuordnung zum Lieferstand und zu den Testläufen

Im Paket `open-iam-377-lieferbeleg.E0KF3r8n` stimmen die Prüfsummen in `SHA256SUMS`. Die archivierten Quellen und Stempel stimmen byteweise mit den Git-Objekten von `182f7f091` überein. Aus der archivierten `blf-policy.jar` mit SHA-256 `30b9b668dc4a1bf0ec62788481c577216e464fd06304ff6cf35a49670b4402a3` ergeben sich die fünf archivierten einfachen Bytecode-Listings. Der Quellpfad beider Portfälle führt über `DecisionFixture.decide` an `TenantModelPolicy.decide`. Der Bytecode bindet den Graph-Callback an den Aufwandszähler der jeweiligen Evaluation.

Die XML-Suiten beginnen laut `test.xml` und `testJdk25.xml` am 20. Dezember um 16:15:53.748 bzw. 16:16:01.339 UTC. Beide melden 29 bestandene Methoden. Damit liegen die Läufe zeitlich vor dem Commit `182f7f091` um 16:22:50 UTC. Die XML nennt Methoden und Laufzeiten. Klassenhash und Ladepfad der damaligen Testprozesse fehlen. Die JDK-Zuordnung folgt den Gradle-Taskpfaden in `herkunft.txt`. Das spätere Gate-Protokoll `377-gates-affin-42831ba0c.log` führt Kompilat und JAR als `UP-TO-DATE`, beide Testtasks als `SKIPPED` und die zwei passenden PASS-Stempel als übernommen. Daraus ergibt sich kein weiterer Ausführungszeitpunkt für diese Methoden.

## Einzelbefunde

**Gelesene Beziehung.** Die Portmethode „ruhende Beziehung ohne Wirkung laesst ALLOW und Grenzen gelten je Durchlauf“ verwendet aktive und ruhende Beziehungen. Bei 9994 Berechtigungseinträgen prüft sie ALLOW und den ersten Zugriff am Quellende des Dokuments, bei 9995 den Grenzfehler. Beide JDKs führen die Methode als bestanden. In der archivierten Lieferklasse ruft `ModelPath$neighbors$1.invokeSuspend` nach dem Lesen der Beziehung den Callback bei Offset 124 auf, vor der Abfrage des Ruhezustands bei 132. Der erste Zugriff identifiziert das Ende der Expansion. Die Portausgabe ordnet den Grenzfehler keiner bestimmten Kante und keinem bestimmten Durchlauf zu. Der gesonderte Zähltest verwendet einen lokalen Callback. Im neuen Paket fehlt für diese Stelle ein beobachteter Einzelfehler am Port.

**Vorgeschlagene Beziehung.** Die Portmethode „Vorschlaege kosten je Weg einen Schritt an der Aufwandsgrenze“ variiert Vorschlag und Wiederholungsmaß. Eine Regel und ein Vorschlag führen zu Assertions bei 9996 und 9997 Einträgen. Weitere Assertions gelten mehreren Regeln, mehreren Vorschlägen und einem rückwärts gerichteten Pflichtanfang. Beide XML-Dateien erfassen die gesamte Methode jeweils als einen bestandenen Fall. In der archivierten Lieferklasse bucht `ModelPath.matchesProposed` bei Offset 88 vor dem Lesen der Relationsart bei 96 und vor der Prüfung des Anfangs. Zu den einzelnen Matrixaufrufen fehlen Laufereignisse, die einen konkreten Vorschlag, eine Regel und das betreffende Bedingungsglied mit einem beobachteten Testfehler verbinden.

## Übergabe an den Planner

Für die wiederkehrende Befundklasse „Einzelnachweis der zugesagten Gegenproben unvollständig“ fordert §2 weiterhin vollständige Deckung. Die statische Belegprüfung bestätigt die positiven Ergebnisse beider Portfälle und die Verdrahtung im archivierten Lieferartefakt. Eine Closure auf Grundlage dieser Unterlagen bleibt blockiert. Nach dieser dritten Nachrunde liegt die Wahl zwischen Weiterarbeit an slice-377 und einer ausdrücklichen Umplanung des offenen Rests in einen Slice unter `open/` beim Menschen.
