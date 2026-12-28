# Validierung von slice-279

**Rolle** Validator · **Stand** `7782788bb` · **Empfänger** Planner

**Bedarf.** Für eine Auskunft braucht die berechtigte Person ausnahmsweise den ursprünglichen Wert.
Der gewöhnliche Lesezugriff soll weiter das Pseudonym liefern. Eine zweite Person muss den konkreten Zweck und
die betroffenen Attribute prüfen können. Die Entscheidung darf nur eine befristete Ausgabe erlauben.
[LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)

**Vier Augen.** Die [Anleitung](../user/pseudonymisierung.md#einen-klartext-zurückführen) führt vom Antrag für ein
Objekt über die Einsicht und Entscheidung bis zur einmaligen Ausgabe an den Antragsteller. Ich habe die
Ergebnisdateien von `ReidentificationPostgresTest` und `GrantWorkflowTest` geprüft. Alle vier PostgreSQL-Fälle
und alle 22 Kernfälle bestanden. Eine zweite Anmeldung derselben Person genügt bei angebundener Identitätsverwaltung
nicht. Ohne diese Anbindung muss der Betreiber selbst dafür sorgen, dass die beiden Konten verschiedenen Personen
gehören. Die Prüfungen zum Fristende und zur Trennung der Mandanten begrenzen die Nutzung der Freigabe.

**Störung und Wiederholung.** Nach einem Tresorausfall kann der Antragsteller die gültige Freigabe noch nutzen.
Bei zwei gleichzeitigen Aufrufen erhält nur einer den Wert. Genau ein Erfolg im Audit erlaubt dem Prüfer, die
Ausgabe der Freigabe zuzuordnen. Geht die Antwort nach dem Commit verloren, muss die Person neu anfordern.
Diese Unterscheidung ist für den Support dokumentiert. Die [Nachverifikation](2026-12-28-slice-279-nachverifikation.md)
belegt auch die Erkennung eines doppelten Erfolgseintrags.

**Übergabe.** Der Bedarf am Kernport der Basiskomposition ist erfüllt. Die persönliche Betreiberabnahme steht aus.
Beide E2E-Abschlussläufe liegen beim Planner.
