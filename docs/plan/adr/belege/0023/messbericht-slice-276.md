# Paketladepfad — Historienzugriffe und Laufzeit

**Datum:** 2026-12-09. **Bezug:** Slice 276, [ADR-0023](../../0023-audit-aufbewahrung-und-manipulationserkennung.md),
[LH-FA-14](../../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) und
[LH-QA-06](../../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung).

## Zugriffsorakel im PostgreSQL-Durchstich

Der Zählfall in `TenantAllowlistPostgresTest` prüft den warmen Aufruf `standContent` über die `lease`
der Referenzkomposition. Die JDBC-Naht zählt ausgeführte `SELECT`s auf `blf_allowlist` während des
Ladeaufrufs. Vorher liest die Fixture den persistenten Empfangsnachweis und bestätigt zwei
gespeicherte Signaturen mit derselben Allowlist-Version. `make durchstich` fährt den Fall gegen
die gepinnte PostgreSQL-Umgebung.

| Stand | Historien-`SELECT`s je erfolgreichem Ladeaufruf | Ergebnis des Zählfalls |
|---|---:|---|
| `90c2ce5d` (Bezugsstand mit Zählprobe) | 2 | Soll 1, Rot |
| `4ad3d79b` (Kandidat) | 1 | Soll 1, Grün |

Im Bezugsstand war der Zählfall der einzige Fehler von 198 Tests. Der Kandidat bestand alle
201 Tests, einschließlich des Zählfalls und der Gegenproben.

Die drei weiteren fachlichen Anweisungen im regulären Erfolgsfall lesen den Paketartzustand, die
Lifecycle-Daten und den Empfangsnachweis. Aus dem Adapterpfad ergibt sich für diesen Fall 5 → 4.
Der JDBC-Zählfall beobachtet allein die Historienabfragen. Warmup, Metadatenauflösung und äußere
Transaktionsbefehle liegen außerhalb dieser Zählung.

Die Historie wird beim ersten Auftreten der versionierten Signatur gelesen. Jede Signatur behält
Tupel, Schlüsselbindung und ihren einzelnen Verifikationsschritt. Zwei unterschiedliche gespeicherte
Versionen ergeben zwei Abfragen. Ein früher Signaturfehler beendet die Prüfung vor dem späteren
Historienzugriff. Digest und Scope werden weiterhin vor dem Zugriff geprüft. Unversionierte Belege
verwenden die bestehende Altschlüsselquelle. Je Mandant und Aufruf gilt die eigene Historie. Die
kontrollierte Löschung zwischen den Signaturen prüft die Sicht unter `READ COMMITTED`. Der laufende
Aufruf verwendet die gelesene Version. Der nächste Aufruf erkennt die fehlende Zeile bereits in derselben
Transaktion. Die bestehende Sperrfolge regulärer Lösch-, Aktivierungs- und Worker-Schreibpfade liegt
außerhalb dieser Gegenprobe.

## Zeitmessung und Versionsbindung

`make skalierungsmessung` fährt die Referenzkomposition mit gepinntem PostgreSQL. Die Diagnose verwendet
`AUFTRAEGE=1000`, `MESSUNG_DIAGNOSE=an`, Kerne 6, 8 und 10 für Anwendung und Datenbank, Kern 0 für die
Steuerung. Sie erzeugt drei A-Paare und einen B-Lauf. Die Reihenfolge für A ist aus/an, an/aus, aus/an. Die
Zeitwerte stammen aus `RULE_LOAD REFERENCE` auf den drei eingeschalteten A-Läufen. Dieses Fenster
umfasst den produktiven Aufruf einschließlich Datenbankzugriffen, deserialisiertem Inhalt und
Signaturprüfung. Es liefert keine separate Dauer für einzelne `SELECT`s.

Die beiden regulären Zeitläufe säen unabhängig. Jeder Arm klont den Stand seines Profils, startet
zwei frische Replikate und wartet vor der Freigabe auf ihre Bereitschaft. Das Messfenster enthält die
Verarbeitung ab der ersten Auftragsübernahme. Der Identitätsbestand und das Ergebnis jedes Arms
werden gegen seinen eigenen Seed geprüft. Ein Lauf-Digest gilt innerhalb dieser Prüfung. Beide Stände liefen
nacheinander auf demselben Rechner. Der Ein-Minuten-Lastmittelwert des Hosts lag beim Start bei
4,25 im Bezugsstand und 8,22 beim Kandidaten. Als weiterer Container lief in beiden Zeitreihen
`k3d-viper-registry`. Die Mediane liegen im Kandidaten in allen drei Armen niedriger. Die getrennten
Seeds und die kurze Reihe begrenzen die Aussage auf diese Beobachtung.

In beiden Reihen prüfen die sechs A-Arme je 1.000 verarbeitete Aufträge, null Restbestand,
null mehrfach übernommene Aufträge, Rechtezähler 1 und 2.003 Audit-Kettenglieder. Je Reihe stimmen
alle A-Arme mit ihrem gemeinsamen Seed- und Ergebnisorakel überein. B bestätigt je 1.000 Aufträge,
null Restbestand, null mehrfach übernommene Aufträge, Rechtezähler 3 → 1.003 und 2.007 Audit-Kettenglieder.
Die sieben Arme und die Diagnoseauswertung enden je Reihe mit Exit 0.

| Messstand | A-An-Arm 1, p50 / p95 (ms) | A-An-Arm 2, p50 / p95 (ms) | A-An-Arm 3, p50 / p95 (ms) |
|---|---:|---:|---:|
| `b6fa282d4353d38f776a435c49cbade7fc10a0f9` | 2,246 / 6,698 | 2,198 / 6,198 | 2,135 / 6,914 |
| `4ad3d79b3f72d973802eba1b73ea6e168c75f999` | 1,987 / 6,044 | 1,988 / 5,648 | 1,955 / 6,260 |

Die Auswertung liest `dauer_ns` der `RULE_LOAD`-Marken mit Pfad `REFERENCE` aus allen
`marker-*.tsv` der drei `A-*-an`-Verzeichnisse. Pro Arm gehen beide Replikate und 1.000
Marken ein. p50 ist der Mittelwert der Ränge 500 und 501, p95 der Wert auf Rang 950.
Die [anonymisierten Einzelwerte](regel-ladezeiten-slice-276.tsv.gz) enthalten je Zeile Messstand,
A-Paar und Dauer in Nanosekunden. Die Datei hat die SHA-256-Prüfsumme
`d84336c782ed2b8fe8819efed0fb1b75e0e0d42b95658b045a37a8542cfb650b`.

Die separate Seedabfrage bündelt tatsächliche Datenbankzeilen pro Empfang und exportiert nur
Rolle, Versionsnummer und Anzahl. A baut ein Referenzpaket auf. B verwendet einen initialen und
einen nachfolgenden Modellstand sowie ein Referenzpaket. Auf dem Bezugsstand lief diese Abfrage in
einem separaten Seed mit vier Aufträgen bei gleichem Generatorcode. Beim Kandidaten läuft sie auf
dem 1.000er-Seed. Die Abfrage erfolgt jeweils nach dem Laden aus `bestand_a` bzw. `bestand_b`.

| Empfangsnachweise | Bezugsstand, kurze Probe | Kandidat, Mess-Seed |
|---|---|---|
| A | ein Empfang mit `AUTHOR=1,APPROVER=1` | ein Empfang mit `AUTHOR=1,APPROVER=1` |
| B | drei Empfänge mit `AUTHOR=1,APPROVER=1` | drei Empfänge mit `AUTHOR=1,APPROVER=1` |

Die Reproduktion startet auf dem jeweiligen Stand in einem eigenen Klon und schreibt in ein frisches
Verzeichnis. Das reguläre `make`-Target legt die Seed-Kopie an und prüft das Ergebnis nach der Auftragsverarbeitung.

```sh
MESSUNG_KERNE=6,8,10 MESSUNG_KERN_STEUERUNG=0 MESSUNG_DIAGNOSE=an \
  make skalierungsmessung AUFTRAEGE=1000 PROTOKOLL="$beleg/lauf.log"
```

Für die Versionsprobe lässt sich `AUFTRAEGE=4` verwenden. Zum `LADEN`-Marker des laufenden
Seeds liest `psql` in dessen PostgreSQL-Container je Datenbank dieses Aggregat.

```sql
BEGIN READ ONLY;
WITH je_empfang AS (
    SELECT string_agg((s.value->>'role') || '=' || coalesce(s.value->>'allowlistVersion', 'unversioniert'),
                      ',' ORDER BY s.ordinality) AS rollen_versionen
    FROM blf_rule_package_receipt AS r
    CROSS JOIN LATERAL jsonb_array_elements(r.signatures::jsonb->'signatures') WITH ORDINALITY AS s(value, ordinality)
    GROUP BY r.tenant_id, r.package_id, r.version, r.digest
)
SELECT rollen_versionen, count(*) FROM je_empfang GROUP BY rollen_versionen ORDER BY rollen_versionen;
COMMIT;
```
