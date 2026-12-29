# Verifikation von slice-738 am 29.12.2026

**Ergebnis.** Die drei Lieferpunkte sind belegt. Es gibt keinen offenen Verifikationsbefund.
Geprüft ist der Zweig `slice-738` vom gemeinsamen Vorgänger `2078f632b` auf dem Hauptzweig bis zum
[Review](2026-12-29-slice-738.md). Grundlage sind der Plan §§1 bis 8, die Übergabe, die Quelltexte,
die Protokolle und die XML-Berichte der regulären Fälle und der Gegenproben.

## Lieferpunkte und Entscheidungen

[LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) beschränkt Auslöser
und Warten auf Ereignisse des Frameworks und deklarierte Typen.
[ADR-0021](../plan/adr/0021-workflow-engine.md) Nr. 5 legt die gemeinsame Ableitung des Objekts aus
dem Ereignis fest. Die Zuordnung in §3 stimmt für alle elf zusätzlichen Ereignisse mit der Objektspalte
von SPEC-465 Nr. 4 und der Tabelle in der [Anleitung](../user/regelpakete.md) überein.

- **Lesen, F1 bis F4.** `RulePackageReader.frameworkTrigger` prüft die Bindung und die erlaubten Felder.
  `ProcessDeclarations.acceptsWait` verlangt beim Warten die Bindung des erzeugenden Moduls.
  `RuleChecker.subjectType` unterscheidet den genannten vom abgeleiteten Typ nach SPEC-463 Nr. 1 b).
  `FrameworkTriggerTest` prüft die Felder je Ereignis und den Ort der Abweisung.
  `RuleCheckerTest` deckt die neun festen Typzuordnungen einschließlich der Rollenzuweisung und die
  drei objektlosen Auslöser ab. Bei diesen scheitern die Regel und der Zugriff auf `resource` jeweils
  am betroffenen Schritt. Die Paketübergabe ohne Governance weist `AccessRequestChanged.v1` am Auslöser
  und beim Warten mit `PROCESS_DEFINITION_INVALID` zurück.
- **Lesen, F9.** `FrameworkEventTableTest` vergleicht die Namen aus der Spezifikation mit den reservierten
  Namen und dem Katalog einschließlich Objekt und Relation. Für die Basis prüft er die Teilmenge von
  Identity und Access. Die eigenen Testaufgaben der JVM-Matrix führen die Spezifikation als Eingang.
- **Beginn, F5 bis F7.** `EventTrigger` liest die UUID aus dem zugeordneten Feld. `ProcessEvents.create`
  und `ProcessStart.NewStart.matching` verwenden beide `canStart`. `FrameworkStartTest` liest die Instanz
  in der Schreibtransaktion und beobachtet danach das Objekt der Regel. Bei Antrag, Vertretung und
  Zugriff unterscheiden sich Aggregat und Objekt. Fehlt bei einem der acht Typen das Objektfeld oder
  ist die UUID unlesbar oder nicht kanonisch, bleiben Instanz und Outbox-Zeile aus. Ohne Objekt wirkt
  der Literalbefehl je einmal. Das Folgeereignis trägt die Instanzkennung als Aggregat und kein `typeId`.
- **Komposition, F8.** `AssignmentGate.DECLARATIONS` und `Basiskomposition.PROZESS_DEKLARATIONEN`
  binden die Erzeuger. `ArchivwiederanwendungPostgresTest` verbindet beide Zugriffsereignisse über
  Mandant und Ereigniskennung mit ihren Instanzen. Er prüft für den aktiven und den geplanten Zugriff
  die Identität, bei `RUNNING` die gleiche Schreibtransaktion über `xmin` und die unbekannten Urheber.
  Beide Beziehungen bestehen vor den Schritten. Nach `DELETE_RELATION` fehlen sie und beide Instanzen
  sind `COMPLETED`. Das entspricht dem Entzug nach SPEC-402 Nr. 8.

## Prüfung der Gegenproben

| Zellen | Beobachtete Folge in der getrennten Kopie |
|---|---|
| F1 bis F4 | Ohne Katalogtreffer scheitern elf Lesefälle. Die Verwechslung von genanntem und abgeleitetem Typ trifft je neun Fälle. Fehlende Modulprüfung lässt die Übergabe am Auslöser und beim Warten zu. Ohne Feldprüfung scheitern je elf Gegenfälle. Ein unterstelltes Objekt verletzt die drei objektlosen Fälle. |
| F5 bis F7 | Das Aggregat als Objekt ergibt drei falsche Kennungen. Ohne Feldablesung fehlen acht Instanzen. Ein Objektzwang an nur einer der beiden Startprüfungen verhindert jeweils drei Starts. Die Duldung ungültiger Felder verletzt alle 24 Abweisungen. |
| F8 | Ohne Modulbindung scheitert der Neustart mit `RULE_SNAPSHOT_UNAVAILABLE`. Der Austausch der Urheber ergibt `OPERATION` mit bekanntem statt `DELETION` mit unbekanntem Ursprung. Die beiden Kontrollfälle der Archivprobe bestehen. |
| F9 | Auf beiden JDKs zeigen die XML-Berichte den fehlenden Namen `SourceRunHeld.v1` und die zusätzliche Zeile `Extra.v1`. Bei der alleinigen Tabellenänderung wurden alle 53 Stempel übernommen. Die Grünkontrolle mit denselben Stempeln besteht. Ohne Eingangsdeklaration nennen beide Aufgaben den fehlenden Eingang. |

## Planabgleich und Übergabe

Der Diff umfasst die acht Hauptcode-Dateien aus §3, die vorgesehenen Testträger, die JVM- und
Architekturformen einschließlich B41, die Sensorbeschreibungen, Anleitung, Matrix und Stempel.
Der Stand der Portsignaturen blieb unverändert. `738full2.log` belegt 602 Vertragsfälle und
`make spec-abdeckung` mit 4601 gekennzeichneten Fällen und null Befunden. Alle fünf Hashes der
Integrations- und Generatoreinheiten stimmen mit den PASS-Eingängen überein.
Nach der Korrektur der Sensorzellen und der Build-Form belegt `738gates4.log` den erfolgreichen
Lauf von `make gates` einschließlich `make stempel-check` und 3955 geprüfter Formen je JDK ohne
Befund. Der Gate-Baum stimmt mit dem Lieferbaum vor dem Review überein. Allein der Reviewbericht kam
hinzu. Der zusätzliche Embedded-Lauf des Implementers bestand vor dem Review mit 404 Fällen.

Die Ausnahmen aus §§1 und 3 sind gewahrt. Deklarierte Auslöser und Kreisprüfung liegen bei slice-736.
Die Erweiterung ändert weder Schrittarten noch Wiederanlauf, Wirkbeginn oder Brokerverfügbarkeit.
Für zehn Typen fehlen produktive Erzeuger. Die gestellten Zeilen belegen das Verhalten ab dem Schreiben.
Die Closure nennt zu §6 die Träger der späteren Durchstiche. Ausstehend sind die Integration mit
`main`, der gemeinsame Abgleich bei Übernahme von slice-704, beide E2E-Abschlussläufe auf dem
Lieferstand, die Closure-Notiz mit Lerneintrag und der Registerausgang. Die Wellen-Closure prüft
die drei Paarungen.
