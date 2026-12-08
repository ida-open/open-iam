# Rohbelege der Neuberechnungsdiagnose

Der [Messbericht](../messbericht-slice-275.md) verwendet die Referenzmessung auf dem Commit
`d8016a7aadeaa78a67151ae51d7c8ee51f6221d9`. Der kontrollierte Sperrbeleg stammt aus
`aa35cb33654f310e5cd27d815005d6989a619e69`. Die PostgreSQL-Sperrfixture und ihre produktiven Messgrenzen
sind zwischen diesen Ständen unverändert. Für die spätere Vorprobe kamen strengere Aufnahmeprüfungen,
die Protokollierung der Rohbelege und die Einstiegshilfe hinzu.

| Komponente | Gepinntes Image |
|---|---|
| PostgreSQL | `postgres:19-alpine@sha256:cac45fb483caee3668946088a1c0532db89d5285c28dbfeac889b4068296e06f` |
| Worker/JDK | `eclipse-temurin@sha256:d77e090ae1f6970c047b443c6f0a6c1358b0426d44432bb5a7753408cd43de0d` (21.0.13.1+2) |
| Schema | `ghcr.io/pt9912/d-migrate:1.17.0@sha256:ff2c2d8ce5f359ba0607d17ed3bd6d95b619941d31e456db7d557e5e75e39f2e` |

Die vollständigen Prüf- und Archivbefehle der Messung stehen in der
[Sensoranleitung](../../../../../../harness/sensors/skalierungsmessung.md).
Für den tatsächlichen Lauf galten zusätzlich
`MESSUNG_KERNE=6,8,10`, `MESSUNG_KERN_STEUERUNG=0` und auf dem Host `taskset -c 19` für den Wrapper.
Der Diagnosemodus benutzt die Quelle [skalierungsmessung.sh](../../../../../../tools/repo/skalierungsmessung.sh)
und die gepinnte [Compose-Umgebung](../../../../../../referenzanwendung/compose-messung.yaml).

## Inhalt

- [Diagnoseprotokoll](diagnose.log) und [Lauf-TSV](laeufe.tsv) tragen die unveränderten Ausgaben der sieben Läufe.
- [Paardifferenzen](paare.tsv) wiederholen `koordinator_ns` je Arm sowie absolute und relative Differenz.
- [Sperrsicht](postgresql-sperren.tsv), [Sperrprotokoll](sperren.log) und [Vorprobe](vorprobe.log) halten
  kontrollierte Beobachtungen und die tatsächlichen Ausgänge der Gegenproben fest.
- [Roharchiv](rohbelege.tar.gz) enthält die ungekürzten JFR-Dumps, Manifeste, Ereignis-/Zeit-TSV,
  bisherigen Ausleihe-/Katalog-CSV sowie die Host-Stichproben des Laufs und der zwei geprüften Startfenster.
  Es enthält auch die originäre Vorprobe und ihre beiden weiterhin lesbaren JFR-Mutanten.
- [Prüfsummen](sha256.txt) binden die abgelegten Dateien. Die Eingangsbytes im Roharchiv sind bis auf
  das Archivformat unverändert. Kopierte Protokolle behalten ihre ursprünglichen absoluten Rohpfade.

Das Roharchiv enthält keine Compose-Ausgaben mit Anmeldedaten. Es enthält keine vollständigen Worker-Signalordner.
Die JFR-Rohdaten enthalten geschlossene technische Marker, und die PostgreSQL-Sperrsicht trägt Rollen,
PIDs, Wartearten, Modi und Freigabezustand.

```bash
cd docs/plan/adr/belege/0023/skalierung-slice-275
sha256sum -c sha256.txt
roh=$(mktemp -d)
tar -xzf rohbelege.tar.gz -C "$roh"
(cd "$roh" && sha256sum -c sha256.txt)
```
