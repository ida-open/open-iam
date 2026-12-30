# Nachverifikation von slice-448 am 2026-12-29

**Rolle** Verifier, Codex in unabhängigem Kontext. Gegenstand sind die Korrekturen zur
[Verifikation](2026-12-29-slice-448-verifikation.md) bis einschließlich „Prüfstempel der korrigierten
Textformen übernehmen“, Baum `e4e0d28e1fb0e92c59d7402fb37b8490fc8cd162` auf `slice-448`.

## V-1 geschlossen

Die Textformen der gebauten Klassen stimmen mit `Runtime.kt` und `UndeterminedValues.kt` überein.
`EvaluationRequest` nennt Typ-, Objekt- und Korrelationskennung, `AttributeQuery` Typ-, Attribut- und
Korrelationskennung. Die Simulation mit Änderung und der Aufruf ohne Simulation und ohne Änderung ergeben
denselben Text. Die drei Verwendungen der Anfrageadresse ergeben ebenfalls denselben Text.
`ProposedChange` gibt die Attributkennungen aus. Der Fall prüft die Änderung auch für sich.
Beide Fälle in `EntryTypesTest` vergleichen die vollständigen Texte. Die Tags tragen die Beschränkung auf
Kennungen nach `SPEC-128`. Die konkrete Auswahl und Reihenfolge erläutert das KDoc als Eigenschaft der Methoden.

Ich habe den Patch der Wegwerfkopie, die Zuordnung zu den beiden Fällen und die XML-Berichte des
Implementers verglichen. Auf JDK 21 und 25 werden dieselben 16 einzeln geschalteten Eingriffe rot.

| Eingriff | Beobachteter Ausfall |
|---|---|
| `simulate` zusätzlich ausgeben | Bei `true` und bei `false` enthält der Text der Auswertung genau die zusätzliche Angabe. |
| `addressUse` zusätzlich ausgeben | Die Abfrage weicht jeweils allein um `NONE`, `VALUE` bzw. `OTHER` mit Feldnamen ab. |
| Textform der Datenklasse für jeden der vier Typen und die Änderung | Die Auswertung fällt bereits wegen der weiteren Felder auf. In den übrigen vier Texten findet der Fall den Attributwert. |
| Attributwert je Typ und für die Änderung einzeln ausgeben | Der Fall erkennt den Wert auch bei direkter Ausgabe aus `change.properties` durch die Auswertung. |
| `previewDigest` allein zusätzlich ausgeben | Der Vorschaufall erkennt den Digest ohne Ausgabe des Attributwerts. |

Die grünen XML-Berichte der Klasse stimmen mit denen im geprüften Arbeitsbaum je JDK bytegleich überein.
Beide N4-Zeilen der Fallliste tragen `PASS`. Die Dateitabelle, die Matrix und die Beschreibung von
`make test` erfassen die Änderung. Der neu erzeugte Signaturstand enthält die beiden Textformen.
Die aufrufbaren Signaturen der Ports bleiben gleich. `make port-signaturen-check` bestand nach der Erzeugung
gemäß [ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md).

## V-2 geschlossen

Der Plankopf nennt [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a) und
`SPEC-542` Anm. 10 Nr. 1, 6 und 7. Damit sind die in §2 genannten Prüfpflichten zugeordnet.

## Ergebnis und Übergabe

Der Gate-Beleg hat denselben Baum wie der Prüfstand. Der Lauf des Implementers endete mit Exit 0.
44 Unit-Einheiten liefen, neun Stempel wurden übernommen. 602 Vertragsfälle und fünf Integrationseinheiten
bestanden. Archiv, Persistenz und Keycloak liefen neu. Die Matrix enthält 4636 Fälle mit Kennung ohne
Formbefund. Die 3959 Formen je JDK, SOLID und die Abdeckungsuntergrenzen blieben ohne Befund.

Eigenes `make stempel-check` mit Exit 0 ohne Hinweis auf ungültige oder fehlende Integrations- oder
Generatorstempel. `git diff --check` ab `4c4a3ca23` auf `main` blieb ohne Befund.
Der Diff enthält keinen E2E-Auslöser nach `SPEC-542` Anm. 10 Nr. 7.

**Beide Lieferpunkte bestätigt. Keine offenen Verifikationsbefunde.** Die Abgrenzung aus §1 bleibt gewahrt.
Der Planner ergänzt Lerneintrag, Registerausgang und die Ausgänge der beiden Risiken aus §6. Bei einem Merge
sind die Stempel auf dem Lieferstand zu prüfen. Die drei Paarungen prüft die Wellen-Closure.
