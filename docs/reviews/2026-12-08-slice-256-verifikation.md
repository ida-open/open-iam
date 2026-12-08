# Verifikation slice-256 — CommandStore in PostgreSQL

**Rolle:** Verifier · **Datum:** 2026-12-08 · **Stand:** `e38f43e49b97febeecfe83f351c2d4812fef5275` auf `main`.

**Gegenstand:** `slice-256`, integriert durch `46099e58`, `54a6b319` und `b898bb38`. DoD und Risiken nach §§2, 5 und 6
des Slice-Plans. Grundlage sind `SPEC-441` Nr. 8, `SPEC-443` Nr. 4 und 6 bis 9, `SPEC-226` Nr. 4,
`SPEC-470` Nr. 4 und [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a).

## Plan-vs-Code und DoD

| Zusage | Nachweis am integrierten Stand |
|---|---|
| Gespeicherter Datensatz und Sperre bei anfänglich fehlender Zeile | `PostgresCommandStore` speichert in `blf_command`. Gruppierung nach Mandant, Aufrufer, Operation und Kennung stimmt mit der Sperre und dem Primärschlüssel überein. `PERS-CT-08` beobachtet Sichtbarkeit nach Commit, die ergänzenden Konkurrenzfälle belegen Sperre auch beim direkten `put` und unabhängige Schlüssel. Die Feldtreue für `createdAt` bleibt wegen V-1 offen. |
| Löschung, Digest und Geltungsraum | Die PostgreSQL-Fälle `PERS-CT-17` und `PERS-CT-19` belegen die strikte Mikrosekundengrenze, Löschung je Aufrufer und Mandant, Digest-Entzug mit unveränderten übrigen Feldern sowie die Geltungsraum-Abweisung. Bei der vom Port zugelassenen Nanosekundenauflösung scheitert die strikte Grenze an V-1. |
| Grenze zu anderen Slices | `slice-053` trägt Ledger, Inhaltsvergleich und Reihenfolge der erneuten Berechtigung. Der Adapter speichert Fragen mit Kennungen; vorgeschlagene Werte gehören zum erneuten Aufruf. Keine der DoD-Zeilen greift die Ledger-Arbeit vor. |
| Unabhängiger Review | Die Nachschau schloss F-1 und F-2. Der neue Verifikationsbefund betrifft die Abbildung der Zeitwerte, die das bisherige Testorakel mit Mikrosekunden prüft. |

## Belege

- `make gates` auf `e38f43e4`: Exit 0. Der Gradle-Lauf meldete `BUILD SUCCESSFUL in 12m 47s`. `make contract-test`
  bestätigte 556 von 556 Fällen, `make stempel-check` war grün.
- `make durchstich` auf `e38f43e4`: Exit 0, 86 Fälle ohne Fehler oder Skip. Der bestehende PostgreSQL-CommandStore hat
  drei grüne Fälle einschließlich der beiden Sperrfälle.
- `make durchstich-keycloak` und `make durchstich-ganzer-weg` auf `e38f43e4`: je Exit 0. Die XML-Berichte
  zeigen 13 Keycloak-Fälle sowie einen Fall für den ganzen Weg, jeweils ohne Fehler oder Skip.
- Implementer-Gates und drei Durchstiche auf Vorschau-Stand `c7896bcd`; Implementierung und Testklassen des
  CommandStore stimmen mit dem integrierten Stand überein.
- Die isolierten Gegenproben lassen `PERS-CT-08`, `PERS-CT-17` und `PERS-CT-19` an den veränderten Zusagen scheitern.
  Die Sperr-Gegenprobe erkennt die ausgelassene Sperre beim direkten Schreiben und die verkürzte Schlüsselbildung.

## Befunde

### V-1 · MEDIUM · Feldtreue und Zeitgrenze bei Nanosekunden

`PostgresCommandStore.put` bindet `createdAt` an `blf_command.created_at` vom Typ `timestamp with time zone`.
`purge` bindet die Grenze in derselben Auflösung und entscheidet per `created_at < ?`. Der Port nimmt `Instant` an;
`SPEC-443` Nr. 7 nimmt die Zeit aus `Clock`. `Basiskomposition` verwendet standardmäßig `Instant.now()`. Die sechs
Nachkommastellen in `SPEC-443` Nr. 3 normieren Zeitpunkte im kanonisierten Befehlsinhalt. Für den aus `Clock`
bezogenen Entstehungszeitpunkt in Nr. 7 enthält die Spezifikation keine entsprechende Normierung.

Die aus dem Repo gepinnte PostgreSQL-Instanz meldet für `.123456000Z` und `.123456001Z` als `timestamptz`
`false` für den Vergleich `<` und `true` für `=`. Dadurch kann der Adapter einen Zeitpunkt mit Nanosekunden nicht
verlustfrei ausgeben und behält einen Datensatz über die strikte Grenze aus `SPEC-441` Nr. 8 a) hinaus.

**Erforderlicher Nachweis:** Ein PostgreSQL-Portfall prüft einen unverändert zurückgelesenen Zeitpunkt mit
Nanosekundenanteil sowie Zeilen genau vor, auf und nach einer Grenze, die innerhalb derselben Mikrosekunde liegen.

Der Verifier hat den bestehenden Durchstich in einem eigenen Wegwerfklon von `e38f43e4` um zwei Assertions
ergänzt und `make durchstich` gefahren. 85 weitere Fälle bestanden. Der gezielt erweiterte Fall
meldete beide Abweichungen. Bei der Grenze `.123456001Z` und einer Zeile von `.123456000Z` löschte `purge` 0
statt 1. Nach Commit las `lock` für das geschriebene `.123456001Z` den Zeitpunkt `.123456Z`. Der Patch und das
JUnit-XML des Wegwerflaufs liegen bei den Arbeitsbelegen des Verifiers.

## Verdikt

V-1 hält die Closure von `slice-256` auf. Die Standardläufe auf `e38f43e4` sind vollständig grün.
Die DoD-Zeilen zu Feldtreue und Zeitgrenze verlangen eine Korrektur und erneute Verifikation.
