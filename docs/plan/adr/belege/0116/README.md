# Belege der ADR-0116

Proben der [ADR-0116](../../0116-restweg-der-persistenz-zum-zeilenziel.md): die Startmessung von
`blf-persistence-postgresql` und die Einteilung ihrer ungedeckten Zeilen. Kein Image: Beide Proben laufen mit dem JDK
und dem Klassenpfad, die `make test` in `build/stempel/abdeckung/werkzeug` ablegt (JDK 21, `org.jacoco.core` aus
`gradle/libs.versions.toml`, `build-logic`). Die Auswertung ist der [Messbericht](messbericht-startmessung.md).

| Datei | Inhalt |
|---|---|
| `coverage-check.txt` | Ausgabe von `make coverage-check` je Modul und je JDBC-Ausnahme, unverändert aus dem Lauf |
| `roh.txt` | `build/reports/coverage-check/roh.txt` desselben Laufs, unverändert |
| `KlassenAbdeckung.java` | Zählt Zeilen je Quelldatei, Klasse und Methode eines Klassenverzeichnisses aus Messdateien nach der Form des Gates; nimmt die Klassen der Ausnahmeliste aus wie die Auswertung des Gates |
| `messen.sh` | Ruft `KlassenAbdeckung.java` zweimal: allein mit den Messdateien des Moduls und mit allen Messdateien der Herkunft |
| `allein.tsv` | Ausgabe mit `stempel/test-blf-persistence-postgresql-jdk*.abdeckung` |
| `alle.tsv` | Ausgabe mit allen Messdateien aus `build/stempel/abdeckung/herkunft`; ihre Zeile `summe` ist die Modulzeile des Gates |
| `einteilung.awk` | Urteil je ungedeckter Zeile: Logik, JDBC oder Messung; die Listen im Kopf sind das Urteil |
| `einteilung.tsv` | Ausgabe von `einteilung.awk` über `alle.tsv` |

Aufruf aus der Wurzel des Arbeitsbaums, nach `make test` und `make coverage-check`:

```bash
bash docs/plan/adr/belege/0116/messen.sh docs/plan/adr/belege/0116/KlassenAbdeckung.java allein.tsv alle.tsv
awk -v wurzel=blf/adapters/driven/blf-persistence-postgresql/src/main/kotlin \
  -f docs/plan/adr/belege/0116/einteilung.awk alle.tsv > einteilung.tsv
```

Die Proben liefen im Scratch-Verzeichnis des Laufs und wurden unverändert hierher kopiert; die Kopfzeile von
`messen.sh` nennt die Argumente. Kein Gate führt sie aus.
