# Validierung von slice-073

**Rolle** Validator · **Stand** `b61eda71a` · **Empfänger** Planner

**Bedarf.** Eine Mandantenverantwortliche muss den ersten Zugang kontrolliert einrichten und später entziehen
können. Ein fest konfigurierter Zugang neben ihren Regeln würde einen Entzug unterlaufen.
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)

**Erste Freigabe.** Die [Anleitung](../user/autorisierung-einrichten.md) erklärt, wie zwei Personen das erste Modell
freigeben. In der Basiskomposition mit `role` kann die Administration vor der Aktivierung keine Fachobjekte anlegen.
Die fünf bestandenen PostgreSQL-Fälle von `MutationRightsPostgresTest` zeigen unter anderem die Anlage nach
Aktivierung des signierten Beispiels und die Ablehnung bei gesperrter Identität oder fehlender zweiter Freigabe.
Der Modellbezug im Audit erlaubt die Zuordnung der verweigerten Aktion zur betroffenen Fassung.

**Entzug im Betrieb.** Ich habe die Ergebnisdateien von `TenantPolicyGraphDurchstichTest`,
`ProzessRechtePostgresTest` und `MutationRightsBackgroundPostgresTest` geprüft. Alle 20 Fälle bestanden.
Die [Verifikation](2026-12-28-slice-073-verifikation.md) belegt die Gegenproben. Bei derselben Person wechselt der
Lesezugriff mit der Rollenzuweisung und entfällt nach deren Ende. Eine umbenannte Zielressource kann die Erlaubnis
verlieren, obwohl die Rolle gleich bleibt. Auch bei einer späteren Prozessentscheidung bleibt die eigene
Begünstigung gesperrt. Damit kann der Mandant wirksame Rechte über sein Modell und die Zuweisungen steuern.

**Übergabe.** Bedarf für die Basiskomposition mit Rollen erfüllt. Das Profil ohne Rollen bleibt bei slice-769.
Die persönliche Abnahme durch den Betreiber steht aus. Beide Abschlussläufe liegen beim Planner.
