# Verifikation von slice-488 am 2026-12-20

**Prüfstand** Hauptzweig-Vorgänger `1303cd821` bis Zweigstand `e22b134c7`, einschließlich der fünf Konstruktoren,
der Modellprüfung, der Unit-Fälle und Fixtures, der Stempel, der Abdeckungsmatrix, der Sensorbeschreibungen, des
Carveouts und der Plandokumente. Rolle Verifier, GPT-6, unabhängiger Kontext.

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

## Lieferpunkte und Entscheidungen

SPEC-445 legt je Installation den Standard 5 und die inklusive Untergrenze 1 fest. Die Fehlercodetabelle ordnet der
ungültigen Einstellung bei der Initialisierung einen Bootstrap-Fehler zu. Die Transaktionsführung folgt
[ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md). Vertragsbezüge sind
[LH-FA-08](../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung) und
[LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete).

| Eingang | Geprüfte Stelle und beobachtete Folge |
|---|---|
| Objekttransaktionen | Der öffentliche Konstruktor von `ObjectComponent` reicht das Budget an `ObjectTransactions` durch. Der Unit-Fall beobachtet null Transaktionsversuche. |
| Neuberechnung | `RecalculationRunner` prüft `transactionAttempts` bei gültigem Auftragsbudget und gültiger Claim-Größe. Der Unit-Fall beobachtet null Transaktionsversuche. |
| Regelpaketkatalog | Der einstellbare Konstruktor reicht das Budget an den primären Konstruktor weiter. Die Fixture zählt null Ausführungen der Unit of Work. |
| Schemaabfrage | Die Prüfung erfolgt bei der Konstruktion vor einer Leseoperation. Der Test zählt null Ausführungen der Unit of Work. Er ersetzt den früheren Fall zur Ausnahme bei 0. |
| Prozesskern | Die Prüfung erreicht bei gültigen Handlern, Aufbewahrungsdauer und Claim-Größe die Budgetgrenze. Prozesszeilen, Befehle und Audit bleiben nach jeder Abweisung leer. |

Alle fünf mit `@spec SPEC-445` gekennzeichneten Fälle prüfen bei 0 und −1 den Typ `InitializationFailed`, den Code
`INSTALLATION_CONFIGURATION_INVALID` und den Parameternamen `TRANSACTION_MAX_ATTEMPTS`. Jeder Fall konstruiert
anschließend mit 1. Im Code greift die gemeinsame Prüfung für jedes `Int` unter 1. Die Standardwerte, die
Verarbeitung fälliger Aufträge und der Leerlauf aus slice-454 liegen außerhalb der Änderung. Die Kompositionen
verwenden die Standards, beim expliziten Budget reicht der Objektkonstruktor die typisierte Ausnahme durch. Das
Weitergaberisiko aus §6 ist damit für den untersuchten Pfad entfallen.

R-46 in CO-008 benennt die Auflösung und ihre vier Testklassen. Die Welle verweist auf den Beleg. Für die drei
Kernmodule halten unter anderem R-20, R-23 und R-44 weitere Arbeit fest. Der Sammel-Carveout bleibt im aktiven
Index.

## Plan, Diff und Laufbelege

- Die fünf Produktionsstellen und der gemeinsame Modellprüfer entsprechen §3. Die Fixtures machen die Budgets für
  die Tests einstellbar. Erstbericht und Nachschau liegen vor. F-1 ist behoben, die Engine-Testdatei steht als neu
  im Plan. `git diff --check` auf dem Prüfbereich ist sauber.
- Der Rot-Lauf zeigt für alle fünf Eingänge die ursprüngliche `IllegalArgumentException` auf beiden JDKs. Die beiden
  Engine-Fälle liefen dort noch in den Vorgängerklassen. Die endgültigen JUnit-XML-Dateien für `test` und
  `testJdk25` führen alle fünf Fälle erfolgreich, darunter beide in `TransactionAttemptsTest`. Eine Verschärfung der
  Grenze auf `<= 1` träfe in jedem Fall den abschließenden Konstruktoraufruf.
- Der unabhängig gelesene Gate-Nachweis nennt `437b5a349`. Bis zum Prüfstand folgten erzeugte Laufartefakte, Matrix,
  Review und Plankorrektur. Das Laufprotokoll weist 589 erfolgreiche Vertragsfälle aus. Von 22 gemessenen Modulen
  liegt keines unter einer geltenden Untergrenze. Die beiden Testkit-Module haben kein Ziel. Die JDBC-Ausnahmen und
  die geltenden Schwellen für Engine und Prozess bleiben im Bericht ausgewiesen.
- Das Integrationsaggregat weist drei ausgeführte Adaptereinheiten, eine DDL-Stichprobe und eine übernommene
  DDL-Einheit mit PASS aus. Eigenes `make stempel-check` am Prüfstand endete mit Exit 0. Die Einzelprüfung meldete
  gültige Stempel ohne fehlende Integrations- oder Generatoreinheit.
- Die geschlossene Pfadliste aus SPEC-542 Anm. 10 Nr. 7 trifft keine Datei des Diffs. Die Stempel mit dem Modulnamen
  der Referenzanwendung liegen unter `stempel/`. Für diesen Diff ist an der Slice-Closure kein E2E-Lauf fällig.
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)

## Verdikt

Fachliche Lieferpunkte und Sensorbelege bestätigt. Kein offener Verifikationsbefund. Die Slice-Closure trägt §7 mit
Lerneintrag, Registerausgang und Ausgang des Weitergaberisikos ein. Die drei Paarungen prüft die Wellen-Closure.
