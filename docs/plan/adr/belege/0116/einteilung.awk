# Teilt jede ungedeckte Zeile von blf-persistence-postgresql in eine von drei Klassen ein. Das Kriterium gilt je Zeile:
#   JDBC    - die Zeile ruft eine Methode eines Typs aus java.sql oder einen Binde- oder Lesehelfer mit einem solchen
#             Objekt (`it.`, `statement.`, `rows.`, `connection.`, `setX`, `bindX`, `tx.jdbc(...)`), sie deklariert,
#             hält, erzeugt oder übergibt ein solches Objekt (Kopf einer Klasse mit `Connection`, `ResultSet`,
#             `PreparedStatement`), ihr Ergebnis ist SQL-Text oder ein Teil davon (auch über `sql.update`), oder sie
#             verteilt über Typen aus java.sql (Proxy des Policy-Budgets). Eine Zeile, die nur Teil eines solchen
#             Ausdrucks ist (Argument, Klammer, `buildList` einer Zeilenschleife), folgt ihm.
#   Logik   - jede andere ungedeckte Zeile: Entscheidung, Umrechnung, Fehlerzweig, Weitergabe an einen Typ des Moduls.
#             Ein Unit-Fall kann ihr Ergebnis gegen Fakes einer Naht zusichern (ADR-0101 Nr. 7), wenn die Naht besteht
#             oder eingezogen wird; die Zahl ist deshalb eine Obergrenze.
#   Messung - Ereignisse und Zähler des Messlaufs über JFR (make skalierungsmessung).
# Aufruf: awk -v wurzel=<Quellwurzel> -f einteilung.awk <Ausgabe von KlassenAbdeckung>
# Ausgabe: je ungedeckter Zeile "zeile <Klasse> <Datei> <Nummer> <Text>", je Datei
# "datei <Datei> <ungedeckt> <Logik> <JDBC> <Messung>", zuletzt "summe" mit denselben vier Zahlen. Eine als Logik
# genannte Zeile, die nicht ungedeckt ist, steht als "fehler".
# Die Listen unten sind das Urteil des Architekten je Zeile nach diesem Kriterium; alle übrigen ungedeckten Zeilen
# außer der Messung sind JDBC.
BEGIN {
	FS = "\t"
	logik["PostgresStores.kt"] = "102,123,133,165,168,169,170,171,204,311,312,313,337,351,363,368,373,378,383,445,508," \
		"733,734,896,899,1094,1104,1111,1113"
	logik["PostgresAuditChainStore.kt"] = "28,114,116,118,120,123,155"
	logik["PostgresAuditLog.kt"] = "93,94,96,99,100,101,117,126,127,128,164,165,166,193"
	logik["PostgresCounterStore.kt"] = "56,61,63,74,82,93,94,95,104,137"
	logik["PostgresAuditChain.kt"] = "17,18,23,35,40,42,45,48,50,52,55,121,122"
	logik["PostgresRecalculationStandUpgrade.kt"] = "14,26,27,37,38,43,44,50,52"
	logik["PostgresOutboxStore.kt"] = "21,44,47,48,51,63,66,69,72,75,78,81"
	logik["PostgresPolicyBudget.kt"] = "62,63,64,66,70,82,83,107"
	logik["PostgresObjectVersionProvenance.kt"] = "22,23,25,38,64,65"
	logik["PostgresUnitOfWork.kt"] = "43,44,46,76,77,78,79,80,88,142,144,145,146,148,157,158"
	logik["PostgresRegisteredObjectStore.kt"] = "76,84,85,86,294,314,337"
	logik["PostgresPolicyDataSource.kt"] = "36,37,44,49,56,57,58,60,61,62,63,64"
	logik["RecordErasure.kt"] = "20,21,22,31"
	logik["PostgresRecordValues.kt"] = "38,102"
	logik["RegisteredObjectValues.kt"] = "42,108"
	logik["RecalculationBaselineJson.kt"] = "25,61"
	logik["PostgresConnectionPool.kt"] = "27"
	logik["SnapshotSchemaTables.kt"] = "42"
	logik["SchemaYamlReader.kt"] = "38"
	logik["SchemaTableValidation.kt"] = "35"
	logik["SchemaTable.kt"] = "26"
	logik["PostgresSchema.kt"] = "67"
	logik["PostgresAuditRows.kt"] = "90"
	logik["OutboxReadValues.kt"] = "93"
	logik["JdbcOutboxReadAccess.kt"] = "91,92,93"
	logik["PostgresPseudonymVault.kt"] = "211"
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
