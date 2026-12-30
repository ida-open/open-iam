# Übergabe zur Nachschau von slice-648

Ergänzung zu /tmp/648-handoff.md und /tmp/648-review.md. Der Unterschied vom geprüften Stand d1183750b
zu e669d30c598e6c7981c2c923094224b9ef4d177e auf slice-648 umfasst die Korrekturen und die Belege im
Plan, im Kern, in den Tests sowie in den Sensorbeschreibungen. Der Stand ist bereits an 316 gemeldet.
Review, Nachschau, Verifikation und Closure obliegen den nachfolgenden Rollen.

## Behauptung des Implementers

Der erste mögliche Entzug mit bestehendem Ziel trägt für jeden unterscheidenden Branch ein zu seinem Weg
passendes Regelresultat. Die Suche wertet jeden Schritt weiterhin höchstens einmal aus. Sie hält am
Zusammenlauf getrennt, ob der Weg dem bereits gelaufenen Anfang folgt und welche noch abgefragten
Regelergebnisse vorliegen. Gleiche Fortsetzungen teilen den ersten Weg in der Reihenfolge then vor otherwise.
Die Wahl und die Ausführung nennen weiterhin REVOKED_IN_DOUBT. Der Vorrang von N, die Einschränkungen
des Plans bei berechneten und unbestimmten Attributen sowie die Abgrenzung von Z2 gelten unverändert.

- F-1, Z17. Die gelaufene kürzere Variante passiert die schon ausgeführte Schreibung oder Meldung.
  Die davor zusätzlich erreichbare Regel auf then schneidet den späteren Entzug nicht ab. Der Branch
  des Wegwechsels heißt wahl, die Folgeinstanz nennt die nach der ersten Wirkung gesetzte Version 5.
  Nach dem Wegwechsel und der Ausführung steht genau ein Entzug und genau eine Folgeinstanz.
  Eine bereits emittierte Meldung wird nicht wiederholt.
- F-2, Z17. Ohne zusatz gilt otherwise. Die Wahl führt zum Branch weg und von dort zur Regel zusatz.
  Die Ausführung von zusatz, der weitere tatsächlich aufgerufene Entzug, die gespeicherte Entscheidung,
  eine Wirkung und die identische Folgeinstanz sind im Fall geprüft.
- F-3, Z7. Die erste unterscheidende Verzweigung bindet die offene Regel auf dem Weg. Der Entzug über
  then und danach otherwise desselben Resultats entfällt. Es gibt keine Vorbereitung dieses Entzugs.
- F-4, Z8. Die gebundene Bedingung bestimmt die direkt gelesenen Eingänge auf O auch bei Abbruch
  wegen einer offenen Position. Der Urheber des weiteren Eingangs stammt allein aus einem anderen
  Eintrag der Ereignisgrundlage. Er steht bei der Vorbereitung im Urheberkreis. Die Abweisung
  OWN_ADVANTAGE_REJECTED steht im Audit und es gibt keine Wirkung. Beide Varianten sind geprüft,
  einmal mit einem bekannten und einmal mit einem weiteren offenen Eingang.
- F-5. Die KDoc von Z1 führt die beiden geprüften Anforderungen
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) und
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g).
- F-6. Die Auswertung aller neuen und geänderten src/main-Kotlin-Zeilen von ac5c36d5d bis e669d30c5
  meldet keine Zeile über 120 Zeichen. git diff --check meldet keinen Befund.

## Rote Gegenfälle und Gegenproben

Alle drei fokussierten Prüfungen liefen mit make test in der getrennten Arbeitskopie open-iam-648-probe
mit eigener .cache-gradle unter MemoryMax 3 GiB, CPUQuota 300 % und Frist 3900 s. Die lokale
Testauswahl ist auf blf-process und die angegebenen Klassen beschränkt. Keine Stempelübertragung.

1. /tmp/648-reviewred.log und /tmp/648-red.xml auf d1183750b mit den neuen Gegenfällen vor der
   Korrektur. Alle sechs neuen Fälle scheiterten bei der Erwartung des Wegs oder der Wirkung.
2. /tmp/648-reviewfocus.log und /tmp/648-green.xml mit dem korrigierten Prozesskern, 28 von 28 Fällen
   in ProcessRevocationTest bestanden. Der lokale Testaufbau ist unter aee13f445 festgehalten.
3. /tmp/648-reviewmutation.log mit Aufbau 849a5ce70 auf e669d30c5 in der Wegwerfkopie. Der Diff liegt
   in /tmp/648-review-mutation.patch. Pro Gegenfall ist genau ein Fehler aktiv. Sechs rote Gegenproben
   in /tmp/648-reviewmutation.xml und 28 grüne Kontrollfälle in /tmp/648-reviewcontrol.xml.
   F-1 vernachlässigt den gelaufenen Anfang. Die beiden Schritte enden mit FAILED statt STEPPED.
   F-2 erlaubt then bei fehlendem Ergebnis. Die Wahl nennt wahl statt weg.
   F-3 hebt die Bindung der ersten Verzweigung auf. STEPPED tritt an die Stelle von FAILED.
   F-4 beschränkt die Ursachen auf die zuerst offene Position. Beide Abweisungen bleiben aus und
   der Zustand ist STEPPED statt FAILED.

Weder der Start noch die Verdrahtung der Komposition ist berührt. Der Z1-Durchstich hat außer den
Anforderungstags keine Änderung. Die vollständigen E2E-Läufe gehören zur Closure nach
[ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).

## Stand zur Nachschau

**46028214d93b3eace6f30d41e80d7c80a8efab50** auf slice-648. Der Commit über e669d30c5 enthält
ausschließlich die generierte Matrix und die vom Lauf erzeugten Stempel. git diff --check ab ac5c36d5d
und git status --short sind leer. Kein Push oder Eingriff auf main.

Der Lauf auf e669d30c5 mit make -k test contract-test integration-test spec-abdeckung stempel-check gates
dauerte am 30.12.2026 von 10:49:29 bis 10:56:58 MEZ, Exit 0. Das Protokoll liegt in
/tmp/648-reviewgates.log. Er lief mit 300 % CPU, MemoryMax 4 GiB und 3900 s Frist. Die Reservierung
schloss für Dienste weitere 200 % und 1,5 GiB ein. Am Start standen 14.866.604.032 Byte zur Verfügung.
Messwerte im Scope waren 3.503.005.696 Byte Spitze, 448,7 s Dauer, 1062,6 s CPU und 393,5 s Drosselung.
Die Parallelbelegung samt Arbeitsbäumen steht am Anfang des Protokolls.

- JDK 21 und 25 bestätigen je 28 Fälle in ProcessRevocationTest. 637 Vertragsfälle bestanden.
  Fünf Integrationseinheiten einschließlich der DDL wurden mit gültigen Stempeln übernommen.
- F-5 ist in build/spec-abdeckung/faelle.tsv belegt. Z1 steht unter
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) und
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) sowie
  SPEC-123 und SPEC-401. Die Matrix erhält je einen weiteren E2E-Fall unter
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) und
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) und
  sechs weitere Unit-Fälle unter SPEC-401. Gesamt 4861 Fälle mit Kennung, 576 Festlegungen ohne Nachweis,
  0 Befunde.
- Alle Stempel sind gültig. Auf beiden JDKs sind 3968 Quell- und JVM-Formen ohne Befund.
  Die Umzugsbilanz gegen f0f58b843 meldet keine Befunde. Alle 23 Module erreichen die Untergrenze.
  blf-process deckt 96,0 % der Zeilen und 83,1 % der Zweige ab.
