# Modelle der Messprofile

**Für wen:** für alle, die die Referenzanwendung in einem Messprofil starten. Wie Sie ein Modell in Ihrer Anwendung
einrichten, steht unter [Autorisierung einrichten](../user/autorisierung-einrichten.md).

## BLF-Messprofil

Die Referenzanwendung stellt für das BLF-Messprofil den Einstieg `BlfModelComposition` bereit. Installieren Sie
dessen neutrales Schema, initialisieren Sie den Mandanten und übergeben Sie dessen Freigeberliste. Reichen Sie das
komplett signierte Modell per `RuleCatalogPort.submit` ein und aktivieren Sie es mit Paketkennung, Version und Digest.
Vor dem ersten aktiven Modell verweigert die Policy Entscheidungen. Der erste Stand kann Erlaubnisse an
`call.permissions` knüpfen. Der Modellcompiler führt seine Prüffälle aus derselben Auswertung wie die Laufzeit aus.
Das BLF-Profil registriert einen neutralen Objekttyp. Ein Sicherheitskontext mit behaupteter IAM-Identität wird vor der
Policy abgewiesen. Das Profil unterstützt Mandanten- und Objektfragen, Attributschutz, Text und Boolean sowie
Bedingungen zu Aufrufberechtigungen und skalaren Objektattributen.

## Neutrales Neuberechnungsprofil

Im neutralen Neuberechnungsprofil lädt die Messsteuerung zuerst das Kontrollmodell und das signierte
Anzeigenamen-Regelpaket. Nach der Bestandsanlage aktiviert sie das Folgemodell. Dieses liest den gespeicherten
Anzeigenamen und bestimmt zugleich seine Rechterelevanz für den Worker. Steuerung und Replikate nutzen die
gleiche registrierte PostgreSQL-Komposition und denselben Vorrat für Verbindungen. Bei der ersten Bestimmung
verbindet der Worker Anlage, Ereignis, Eingaben und Auftrag. Fehlt der Beleg, bleibt der Wert erhalten und
der Auftrag wartet auf Wiederholung. Eine relevante Änderung nennt im Update-Audit die Attributkennungen.
