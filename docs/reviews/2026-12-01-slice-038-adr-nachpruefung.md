# Nachprüfung, Stand 7f6ca32. Arbeitsbaum sauber. Nichts geändert, kein Commit, kein Netz, keine Gates.

**Ablage:** Der Lauf hat die Datei auftragsgemäß nicht selbst geschrieben. Die ausführende Session hat seinen Text
wortgleich bis auf verlinkte Kennungen und umbrochene Zeilen abgelegt.

Dieser Bericht ersetzt die Verdikte des ersten Laufs.

## Verdikte

| ADR | Verdikt | Offen |
|---|---|---|
| [ADR-0001](../plan/adr/0001-hexagonale-kotlin-module.md) | annahmefähig | nichts |
| [ADR-0008](../plan/adr/0008-generischer-framework-kern.md) | annahmefähig | 1 INFO |
| [ADR-0012](../plan/adr/0012-maven-modularisierung-bom-versionierung.md) | annahmefähig | nichts |
| [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md) | nicht annahmefähig | 3 MEDIUM, 1 LOW |
| [ADR-0057](../plan/adr/0057-laufzeitversionen-je-baustein.md) | annahmefähig | nichts |
| [ADR-0063](../plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) | annahmefähig | 1 INFO (betrifft AGENTS.md, nicht die ADR) |

## Verkettung

ADR-Bezüge im Text: 0001 keine; 0008 auf 0001; 0012 auf 0008; 0014 auf 0001, 0008, 0012;
0057 auf 0012; 0063 keine.

- Jetzt gemeinsam annehmbar: 0001, 0008, 0012, 0057, 0063. Die Menge ist abgeschlossen: keine davon
  bezieht eine Proposed-ADR, auch 0014 nicht.
- 0014 bleibt Proposed. Damit ist der Start-Trigger von slice-003 noch nicht erfüllt, er verlangt auch 0014.
- Nach Korrektur kann 0014 allein nachfolgen.

## F1 bis F15

| Finding | Stand | Wodurch |
|---|---|---|
| F1 | behoben | 0001 führt keine eigene Fixture-Liste mehr, verweist auf SPEC-279 Nr. 4 |
| F2 | behoben | 0008 entscheidet Abhängigkeit und Import; neutrale Begriffe zulässig; SPEC-025/279 gleich |
| F3 | behoben | Ports in `blf-api` (SPEC-107) statt allein SPEC-025 |
| F4, F5 | behoben | Zeile `make dependency-check`; doppelter Absatz zusammengeführt |
| F6 | behoben | Geltungsbereich je Nummer; SPEC-110 in Nr. 3 und Schärft |
| F7, F8, F9 | behoben | Publikationszeile ergänzt; JAR-Ausnahmen genannt; Messgröße ablesbar |
| F10 | behoben | keine Zusage zum Scheitern beim Auflösen; Trigger und negative Konsequenz |
| F11 | behoben | Kotlin-Achse ausdrücklich offen, mit Trigger und Prüfzeitpunkt |
| F12 | behoben | zwei Orte benannt |
| F13 | behoben | Host-Programme gegen Build-Bezug getrennt; SPEC-487 Anm. 4 gleichlautend |
| F14 | behoben | Cluster-Umgebung und Testdoubles ohne Image ausgenommen |
| F15 | behoben | Annahme/Konsequenz verträglich, Fitness-Zeile Review, SPEC-086 in Schärft |

## [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md)

K1 MEDIUM | quelle: innerer Widerspruch, SPEC-076 a) | verifizierbar: nein | klasse: Richtung verkehrt
- Anker: "ohne Kante zum Kern konfiguriert sind" (Fitness Function, Zeile a-check).
- Befund: Die Entscheidung sagt "ohne erlaubte Kante vom Kern zu ihnen". Die Tabelle verlangt das
  Gegenteil: keine Kante zum Kern. Der Commit hat nur die Stelle in der Entscheidung korrigiert.
- Szenario: Wer `.a-check.yml` nach der Tabelle schreibt, verbietet die erlaubte Abhängigkeit IAM auf Kern
  und lässt die verbotene Richtung offen.
- Zu klären: Tabelle und Entscheidung auf dieselbe Richtung.

K2 MEDIUM | quelle: SPEC-279 Nr. 3 und 4, SPEC-082 | verifizierbar: nein | klasse: Regel-ID nicht an Spec gebunden
- Anker: "folgen Regel-ID und Datei aus der Befundzeile".
- Befund: Die ADR nennt als Regeln allein die a-check-Namen (`core-impurity`, `tech-leak`,
  `wrong-direction`). SPEC-279 verlangt die geschlossene Menge `HEX-01` bis `HEX-06` als `ruleId`; die
  Fixtures erwarten etwa Befund `HEX-01` oder `HEX-03`. Die ADR nennt weder `HEX-*` noch SPEC-279, auch
  nicht in Schärft.
- Szenario: Der Überführungsschritt übernimmt den a-check-Namen als Regel-ID; die Fixtures gelten als
  fehlgeschlagen, oder die Umsetzung weicht von der unveränderlichen ADR ab.
- Zu klären: ob die Regel-ID übernommen oder auf die Kennungen der Spezifikation abgebildet wird.

K3 MEDIUM | quelle: [ADR-0008](../plan/adr/0008-generischer-framework-kern.md) | verifizierbar: nein | klasse: überholte
Wiedergabe einer anderen ADR
- Anker: "den Kern ohne IAM-Wissen".
- Befund: [ADR-0008](../plan/adr/0008-generischer-framework-kern.md) entscheidet jetzt "hängt von keinem IAM-Modul ab"
  und lässt neutrale Begriffe zu.
  0001, 0008 und 0012 sind nachgezogen, 0014 nicht.
- Szenario: Eine Accepted-[ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md) schreibt die vom
  Nutzer verworfene Lesart fest; ein Review hält
  `identityId` in einem Kern-Vertrag unter Berufung darauf für einen Verstoß.
- Zu klären: Wortlaut wie [ADR-0008](../plan/adr/0008-generischer-framework-kern.md).

K4 LOW | quelle: Maintainability | klasse: missverständlicher Wortlaut
- Anker: "Nach der Annahme formuliert a-check Verbote".
- Befund: Gemeint ist offenbar "nach der (unbelegten) Annahme"; in einer ADR liest es sich als
  "nach dem Accept".

Sonst ohne Befund: Werkzeugaussagen sind als unerprobte Annahmen gekennzeichnet und haben einen Trigger;
Suppression-Prüfung, Schwellwert als Befund (jetzt auch SPEC-077), Ausnahmevertrag, Contract- und
ABI-Teil ohne erkannten Widerspruch zu
[LH-FA-20](../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln),
[LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
[LH-QA-20](../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität); Alternativen vorhanden;
Links und Anker lösen auf; keine Slice- oder Wellen-Nennung.

## Übrige ADRs

- [ADR-0001](../plan/adr/0001-hexagonale-kotlin-module.md): ohne Befund. Die Liste der Module mit zweiter Rolle deckt
  sich weiter mit SPEC-279.
- [ADR-0008](../plan/adr/0008-generischer-framework-kern.md): annahmefähig. I1 INFO, nicht vertieft geprüft: "Der Kern
  bietet keine IAM-Fachfunktionen"
  steht neben `blf-policy` (Berechtigungsmodell im Kern, SPEC-107). Ich lese das als Autorisierung des
  Frameworks, nicht als IAM-Fachfunktion; wer es anders liest, sollte es vor dem Accept sagen.
- [ADR-0012](../plan/adr/0012-maven-modularisierung-bom-versionierung.md): ohne Befund.
- [ADR-0057](../plan/adr/0057-laufzeitversionen-je-baustein.md): ohne Befund.
- [ADR-0063](../plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md): ohne Befund an der ADR. I2 INFO: AGENTS.md §3.1
  nennt als Orte der Versionen d-check.mk,
  tool-pins.txt und die Inventare, die Build-Konfiguration noch nicht.

## Spec-Änderung Suchbasen

Mandantengrenze: bleibt erhalten, soweit am Text prüfbar.
- Die Werte kommen weiter allein über `OperatorBindingPort.apply`; kein Principal, keine
  Mandantenkonfiguration und kein Regelpaket ändert eine Bindung (SPEC-357 Nr. 1).
- Gelesen wird je `tenantId` und `targetId` über `OperatorDeclarations.targetSettings`; die Werte gehen in
  keinen `TargetAccess` ein, der Connector sieht sie nicht.
- Fehlender Schlüssel, leere Liste, leerer Eintrag: `CONNECTOR_CONFIGURATION_INVALID` ohne Verbindung
  (SPEC-501 Nr. 4 a)). Ein Tippfehler im Schlüssel wirkt ebenso schließend.
- Eine Überschneidungsprüfung zwischen Mandanten gab es auch vorher nicht (Anwenderdoku nennt das).

Verschiebung der Abweisung: für die Sicherheit unschädlich.
- Es wird nie weiter geöffnet; `find` und `remove` weisen vor jeder Verbindung ab, ein abgewiesenes
  `remove` bleibt auditiert (SPEC-501 Nr. 7 d)).
  [LH-FA-29](../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) h) ("ohne diese Festlegung wirken sie
  nicht")
  ist erfüllt. SEC-83 und die Anwenderdoku sind nachgezogen.
- Betriebliche Folge, benannt: Eine fehlerhafte Angabe wird übernommen, ersetzt eine gültige, erzeugt
  kein `OPERATOR_BINDING_CHANGE` mit `REJECTED` und fällt erst beim Aufruf auf.

S1 LOW | quelle: SPEC-357, SPEC-453, SPEC-501 | verifizierbar: nein | klasse: Trennung ohne Pflichtfall
- Anker: "Zielbindung liest allein `open-iam-provisioning` über `OperatorDeclarations.targetSettings`".
- Befund: Es gibt nun zwei Abbildungen namens `settings`: Zielbindung (Betreiber) und
  `TargetConfiguration` (geht in `TargetAccess`). Kein Pflichtfall prüft, dass `referenceSearchBaseDns`
  in der Zielkonfiguration nichts öffnet. Für mitgelieferte Connectoren weist SPEC-453 Nr. 3 unbekannte
  Schlüssel ab.

I3 INFO: SPEC-501 verlangt die Abweisung auch, wenn nur einer der beiden Schlüssel fehlt; SEC-83 nennt
"ohne `referenceScope`", leere Liste und leeren Eintrag, den halben Fall nicht ausdrücklich.

S1 und I3 blockieren keine der sechs ADRs.

## Negativbefunde und Ungeprüftes

- docs/plan/adr/: sechs ADRs geprüft; 0014 vollständig, die übrigen gegen F1 bis F15 und den Diff.
- spec/: geänderte Abschnitte per Diff, dazu SPEC-501, SPEC-453, `TargetAccess`; außer den Genannten ohne
  Befund.
- docs/user/: geänderte Datei im Diff gelesen, ohne Befund.
- Ungeprüft: Werkzeugverhalten (a-check, Detekt, Konsist, ArchUnit, Gradle, Maven); alle Gates;
  ob spezifizierte Ports die nun blockierende Schwelle SPEC-181 (11 Funktionen je Interface) überschreiten;
  Datensatz der Bindung (Persistenz von `settings`); ADR-Index; slice-003 erneut (INFO I1/I2 des ersten
  Laufs nicht nachgeprüft).
