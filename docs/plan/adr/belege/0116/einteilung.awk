# Teilt jede ungedeckte Zeile von blf-persistence-postgresql in eine von drei Klassen ein:
#   Logik  - ihr Ergebnis kann ein Unit-Fall zusichern, ohne Datenbank und ohne Doubles von JDBC: Entscheidung,
#            Umrechnung, Fehlerzweig, Weitergabe an ein Interface des Moduls (ADR-0101 Nr. 7).
#   JDBC   - SQL-Text, Parameterbindung, Ausführung, Zeilenschleife oder Lesen einer Spalte, oder die Zeile braucht ein
#            Objekt aus java.sql; ihre Wirkung zeigt allein die Datenbank.
#   Messung - Ereignisse und Zähler des Messlaufs über JFR (make skalierungsmessung).
# Aufruf: awk -v wurzel=<Quellwurzel> -f einteilung.awk <Ausgabe von KlassenAbdeckung>
# Ausgabe: je ungedeckter Zeile "zeile <Klasse> <Datei> <Nummer> <Text>", je Datei
# "datei <Datei> <ungedeckt> <Logik> <JDBC> <Messung>", zuletzt "summe" mit denselben vier Zahlen.
# Die Listen unten sind das Urteil des Architekten je Zeile; alle übrigen ungedeckten Zeilen sind JDBC.
BEGIN {
	FS = "\t"
	logik["PostgresStores.kt"] = "66,67,75,76,87,88,97,102,133,145,150,165,168,169,170,171,204,336,337,350,351," \
		"362,363,367,368,372,373,377,378,382,383,508,732,733,734,735,896,899,1094"
	logik["PostgresAuditChainStore.kt"] = "28,155"
	logik["PostgresAuditLog.kt"] = "99,100,101,117,193"
	logik["PostgresCounterStore.kt"] = "19,56,57,58,93,94,95"
	logik["PostgresAuditChain.kt"] = "17,18,19,20,21,22,23,35,40,45,48,50,52,55,122"
	logik["PostgresRecalculationStandUpgrade.kt"] = "12,13,14,22,23,24,25,26,27,31,32,33,34,35,36,37,38,42,43,44,49,50," \
		"51,52"
	logik["PostgresOutboxStore.kt"] = "21,44,46,47,48,54,57,63,66,69,72,75,78,81"
	logik["PostgresPolicyBudget.kt"] = "62,63,64,66,70,82,83,107"
	logik["PostgresObjectVersionProvenance.kt"] = "22,23,25,63,64,65"
	logik["PostgresUnitOfWork.kt"] = "43,44,46,76,77,78,79,80,88,157,158,159"
	logik["PostgresRegisteredObjectStore.kt"] = "75,76,294,314"
	logik["PostgresPolicyDataSource.kt"] = "36,37,44,49,56,57,58,60,61,62,63,64"
	logik["RecordErasure.kt"] = "20,21,22,23,31"
	logik["PostgresRecalculationInputs.kt"] = "89,101,102,104"
	logik["PostgresRecordValues.kt"] = "38,102"
	logik["RegisteredObjectValues.kt"] = "42,108"
	logik["RecalculationBaselineJson.kt"] = "25,61"
	logik["PostgresVaultSetup.kt"] = "9,15"
	logik["PostgresConnectionPool.kt"] = "27"
	logik["SnapshotSchemaTables.kt"] = "42"
	logik["SchemaYamlReader.kt"] = "38"
	logik["SchemaTableValidation.kt"] = "35"
	logik["SchemaTable.kt"] = "26"
	logik["PostgresSchema.kt"] = "67"
	logik["PostgresAuditRows.kt"] = "90"
	logik["OutboxReadValues.kt"] = "93"
	messung["PostgresJfr.kt"] = 1
	messung["PostgresMessmarken.kt"] = 1
}
$1 == "datei" && $7 != "-" {
	datei = $2
	sub(/^.*\//, "", datei)
	pfad = wurzel "/" $2
	n = 0
	delete text
	while ((getline zeile < pfad) > 0) text[++n] = zeile
	close(pfad)
	delete l
	m = split(logik[datei], liste, ",")
	for (i = 1; i <= m; i++) l[liste[i]] = 1
	k = split($7, nummern, ",")
	a = 0; j = 0; s = 0
	for (i = 1; i <= k; i++) {
		nr = nummern[i]
		if (datei in messung) { art = "Messung"; s++ }
		else if (nr in l) { art = "Logik"; a++; delete l[nr] }
		else { art = "JDBC"; j++ }
		printf "zeile\t%s\t%s\t%d\t%s\n", art, datei, nr, text[nr]
	}
	for (rest in l) printf "fehler\t%s\t%s ist als Logik genannt, aber nicht ungedeckt\n", datei, rest
	printf "datei\t%s\t%d\t%d\t%d\t%d\n", datei, k, a, j, s
	ga += k; gl += a; gj += j; gs += s
}
END { printf "summe\t%d\t%d\t%d\t%d\n", ga, gl, gj, gs }
