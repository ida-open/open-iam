# Zeitzerlegung zu Slice 274

Der [Messbericht](../messbericht-slice-274.md) wertet Bestand A des veröffentlichten
[Primärbelegs](../skalierung-slice-049/README.md) aus. Das Roharchiv stammt aus
`dc5c903267712f3a09b8aa7ab5f8d6ba4d994cb8`. Bericht, Betreiberentscheid und unabhängige Verifikation entsprechen
`39bc5cbceb2e5694a45e0a82d95c7910f7b273b6`. Der Messlauf selbst steht auf
`3cb76851d3a09796959bdbd6c755f7273ccefb67`. Image-Tags und Digests stehen im
[Primärprotokoll](../skalierung-slice-049/protokoll/hauptlauf.txt). Die Auswertung läuft netzlos als Offline-Beleg
nach [MR-001](../../../../../../harness/conventions/MR-001-belege-der-adrs.md).

## Reproduktion

Vom Repository-Wurzelverzeichnis aus die archivierten CSV-Dateien in ein Arbeitsverzeichnis entpacken und beide
Ausgaben vergleichen. `quellen.sha256` bindet Berichtsfassung, Betreiberentscheid, Verifikation, unveränderte
Laufdaten und das Primärmanifest. Das Skript vergleicht die entpackten Bytes mit den CSV-Hashwerten des Manifests.

```bash
(
  set -e
  export LC_ALL=C
  beleg=docs/plan/adr/belege/0023
  diagnose=$beleg/skalierung-slice-274
  roh=$beleg/skalierung-slice-049/protokoll
  arbeit=$(mktemp -d)
  trap 'rm -rf -- "$arbeit"' EXIT
  gzip -dc "$roh/hauptlauf.txt.rechte.csv.gz" > "$arbeit/rechte.csv"
  gzip -dc "$roh/hauptlauf.txt.katalog.csv.gz" > "$arbeit/katalog.csv"
  bash "$diagnose/auswerten.sh" "$arbeit/rechte.csv" "$arbeit/katalog.csv" > "$arbeit/auswertung.tsv"
  awk -f "$diagnose/vergleich.awk" "$arbeit/auswertung.tsv" > "$arbeit/vergleich.tsv"
  bash "$diagnose/probe.sh" > "$arbeit/probe.txt"
  cmp "$diagnose/auswertung.tsv" "$arbeit/auswertung.tsv"
  cmp "$diagnose/vergleich.tsv" "$arbeit/vergleich.tsv"
  cmp "$diagnose/probe.txt" "$arbeit/probe.txt"
)
```

[Auswertung](auswertung.tsv) verwendet Nanosekunden und meldet jede Zeitklasse je Replikat. Die gemeinsame
Wandzeit eines Laufs steht in jeder seiner Replikatzeilen. `schreib_commits` nennt die tatsächlich bestätigten
Schreibvorgänge dieses Replikats. [Vergleich](vergleich.tsv) zeigt je Konfiguration Median und Spannweite der
fünf pro Lauf normierten Zeiten in Nanosekunden pro Commit. Er gibt die Vorzeichen der gepaarten Differenzen in
Paarreihenfolge aus. Die Katalogspalten stehen außerhalb der disjunkten Zeitklassen.

Die [feste Probe](probe.txt) enthält eine Replikat-Rückgabe hinter ihrem terminalen Schreib-Commit, eine
Überlappung, einen Rollback, eine unbelegte Nanosekunde und einen Sekundenwechsel. Der positive Sollwert prüft
die Klassenzugehörigkeit. Ein fehlender Marker, ein fremdes A-Paar und abweichende CSV-Bytes müssen jeweils
Exit 2 liefern.
