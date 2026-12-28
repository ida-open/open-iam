# Verifikation von slice-561

Lieferstand `78567eb75` mit der neu erzeugten Matrix auf Codebasis `ec36c0304` gegen `f66b4185d` auf main.
Geprüft sind §2, §3 und §5 des Plans, der
[Erstbericht](2026-12-28-slice-561.md), die [Nachschau](2026-12-28-slice-561-nachschau.md) und die
[Integrationsnachschau](2026-12-28-slice-561-nachschau-2.md) nach der Übernahme von slice-279.

## Zusage und Lieferung

1. O1 bis O6. `StandKey.Offers` trennt Relationsarten. `JdbcStandCauses` bildet den Schlüssel aus
   dem Präfix `offers` und
   der Relationsart innerhalb des Mandanten. Der Träger hat keinen Objektbezug. Die PostgreSQL-Sperre gilt bereits
   vor der ersten Vereinigung. `MemoryStandCauseStore` und der SQL-Adapter liefern bei fehlendem Träger die
   Ersatzmenge `OPERATION`.
   `StandCauseStoreContract` liest fremde Art und fremden Mandanten vor deren eigener Vereinigung.
   Das trennt Schlüsselverwechslungen von einer bloßen Überschreibung beim zweiten Schreiben. Die Teilmarkierung
   zu `PERS-CT-29` grenzt Schutzlage und Bestätigung auf 563 und 562 ein.
2. L1 bis L15. `ProcessCommandChecks.guarded` liest die von allen Wächtern genannten Stände und ergänzt die
   Validierungsstände vor der Ermittlung der Auslöser. `ObjectMutationHooks.processRejection` vergleicht jeden
   genannten Stand einzeln nach der Prüfung. Damit zählt auch ein bereits an anderer Stelle bekannter Urheber.
   `ObjectProcessObjectCommands` erhält die angeforderten Attributnamen, der Relationspfad die verlangten
   Kanten einschließlich wirkungsloser Befehle. `IdentityMutationGuard.stands` trennt die Neuanlage von der
   vorhandenen Identität mit geführten Attributen. Die Reihenfolge folgt
   [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) Nr. 3, 4 und 8.
3. B1. `BasiskompositionTest` vergleicht die gebundenen Deklarationen mit der statischen Liste und prüft
   zusätzlich jede Befehlsart der laufenden Komposition gegen die erlaubte Menge.

Die Schlüsselsperre ordnet bei L8 die Lesung der Quellrevision vor dem Lesen der Verknüpfung ein.
Bei L9 fordert die gesperrte Lesung im Rechtesnapshot zusätzlich `FOR SHARE` an. Die konkurrierende
Fortschreibung der bestehenden Revision führt zum Konflikt, der nächste Versuch zur fachlichen Abweisung.
Die erstmalige Anlage einer Quellrevision außerhalb des Snapshots bleibt gemäß §3 außerhalb der Probe.

## Gegenproben

Die Zuordnung beruht auf den Fehlerstellen in den Protokollen des Implementers. Die Gegenproben liefen in
getrennten Arbeitsbäumen. Den positiven Stand tragen die Unit-, Vertrags- und Integrationsbelege.

| Zelle | Änderung und beobachtete Wirkung |
|---|---|
| O1, O3 | Fehlende Art bzw. fehlender Mandant im Schlüssel lassen die erste fremde Lesung im Vertrag scheitern (`561w-unit-O1.log`, `561w-unit-O3.log`). |
| O2, L10b | `unknown` als Ersatzmenge ohne Träger trifft die erste Lesung. Ohne Vergleich des neuen `unknown` fehlt der Konflikt bei der zweiten Lesung (`561w-O2-L10b.log`). |
| O4, L10a | Ersetzen statt Vereinigen trifft die Sicht der schreibenden Transaktion. Ohne Prüfung der hinzugekommenen Urheber fehlt der Konflikt des Prozessbefehls (`561w-O4-L10a.log`). |
| O5 | Ein an die gleichnamige Objektart gebundener Angebotsträger verschwindet mit dem Objekt. Die Prüfung nach der Löschung schlägt fehl (`561w-O5.log`). |
| O6 | Ohne Schlüsselsperre scheitert der PostgreSQL-Vertrag bei gleichzeitiger Vereinigung (`561-m12.log`). |
| L1–L3, L8–L9 | Fehlende Verknüpfungslage und übergangene Wächterstände treffen jeweils die Prozess- und Sperrfälle (`561-m14.log`, `561-m15.log`). L2 ist der erlaubte Vergleichsfall. Ohne Zeilensperre fällt allein L9 aus (`561-m16.log`). |
| L4–L7, L11–L13 | Die Beschränkung der Wächterstände trifft die erste gemeinsame Prüfung und die Ablehnung (`561-m7.log`). Die ausgelassene leere Verknüpfungslage fällt in `561-m17.log` auf, die falsche Bindung bei Anlage in `561-m1.log`. Die Proben zu gleichen Werten, fehlender Kante und angeforderten Attributen treffen die Prüfungen in `561-m18.log`, `561-m22.log` und `561-m19.log`. |
| L14, L15 | Späte oder abgebrochene Lesungen und vorgezogene Fehler verändern die beobachtete Ablehnung in `ProcessGuardTest` (`561-m17.log` bis `561-m22.log`). Die verlorene Weitergabe bei Entzug trifft den Löschfall in `561-m1.log`. |
| B1 | Der zusätzliche Zugriffsbefehl scheitert an der Teilmengenprüfung in `BasiskompositionTest` (`561-m1.log`). |

Die erste gemeinsame Probe in `561-m4.log` reicht als Nachweis der späteren Vertragszusagen allein
nicht aus. Der Vertrag bricht beim ersten fehlgeschlagenen Orakel ab. Die getrennten Proben prüfen deshalb
die Ersatzmenge, die eigene Vereinigung und das Löschen in getrennten Läufen. Die positive Kontrolle der
Wächter verbindet `ProcessGuardTest` mit `GuardStandPostgresTest`: Eine fremde Person in der Menge lässt die
Änderung zu, der eigene Urheber verhindert sie. Die Prüfung umfasst die gespeicherte Version und den Auditcode.

## Sensoren und Übergabe

- Eigenes `make stempel-check` mit Exit 0. Sämtliche Integrations- und Generatoreinheiten sind gültig.
  `561w-all.log` zeigt fünf bestandene Einheiten, davon vier neu ausgeführt. Die Unit-Bindung umfasst die
  Einzelschreiberprüfungen `ARCH-NEG-41` und `ARCH-NEG-42`. Die Prüfsumme der Prozessformen stimmt auf
  beiden JDKs bei jeweils 3.955 Formen. Alle 602 Vertragsfälle bestehen.
- Eigenes `make spec-abdeckung` mit Exit 0, 4.482 Fälle mit Kennung und null Formbefunde. Die neuen Fälle
  in `ProcessGuardTest` tragen die Kennungen an Klasse und Methode. Die Matrix erhält zehn zusätzliche
  Unitfälle bei `SPEC-366`, fünf Unit- und vier Durchstichfälle bei `SPEC-402`.
- Die Zugriffsschranke und die produktiven Angebotsschreiber bleiben bei 750 und 508. Der Umgang mit fremden
  Wächtern, die gelesene Stände verschweigen, bleibt als Vertragsgrenze in §6. Die Closure hält diesen Ausgang,
  den Lerneintrag und die Beobachtungen fest. Die drei Paarungen prüft die Wellen-Closure.
- Beide E2E-Abschlussläufe gehören an die Closure auf dem gemeinsamen Stand.

## Ergebnis

Alle drei Lieferpunkte bestätigt. Keine offenen Verifikationsbefunde. Übergabe an die unabhängige Validierung.
