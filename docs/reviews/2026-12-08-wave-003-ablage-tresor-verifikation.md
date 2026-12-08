# Verifikation für Welle 003 · Ablage und Tresor · 2026-12-08

**Prüfstand** · `main` auf `0a4512efc933e09991b8fa66d386f937ece90388`. Gegenstand sind `slice-260` und `slice-261`. Der
Bericht gleicht die unabhängigen Reviews, Git-Objekte, vorhandene Ausführungsprotokolle und Roh-JUnit-Dateien ab.

**Verdikt** · Beide Slices erfüllen die fachlichen Lieferzusagen am Prüfstand. Die Gates und drei Durchstiche sind grün.
Die gezielten Gegenproben zeigen jeweils die erwarteten Fehler. Für die Closure bleiben die Lerneinträge, Beobachtungen
und dokumentierten Risikoausgänge der beiden Slices.

## Slice-260 · Löschprotokoll und Vermerke

| Lieferzusage | Verifikation |
|---|---|
| Speicherung und Ordnung | Die echten PostgreSQL-Adapter führen die Vertragsfälle für `DeletionLogArchive` und `DurableMarkArchive` aus. Sie prüfen Wiederholung, Commit-Wirkung, eine leere Objektkennung, Mandantengrenzen und die Reihenfolge über Seitengrenzen. Der Neustartfall verbindet sich mit einer frisch abgefragten Ablageadresse und liest die festgeschriebenen Daten aus dem eigenen Ablage-Volume wieder. Der Fall unterscheidet Zeitpunkte innerhalb einer Mikrosekunde und die UTF-8-Byteordnung unterschiedlich normalisierter Texte. |
| Getrenntes Schema und getrennte Rollen | Die zweite, per Digest gepinnte PostgreSQL-19-Instanz installiert über einen separaten Schema-Eigentümer die kanonische Ablage-Schemadatei 1.0. Der Schreiblogin liest und ergänzt beide Tabellen. Der Bereinigungslogin liest und löscht Vermerke. Das SQL-Orakel führt direkte Zugriffe mit beiden echten Rollen aus und beobachtet `42501` bei den jeweils unerlaubten Operationen. Die öffentliche Adapterprobe prüft die Passwortrotation, rollenbezogene Secret-Auflösung, Mandantentrennung und dass die Bereinigung das Löschprotokoll erhält. |
| TLS und Instanzgrenze | Der echte JDBC-Aufruf bindet `verify-full` und das Profil `archive`. Die PostgreSQL-Rohprobe beobachtet `ssl = true`. Der Adapter weist fremde Vertrauenskette, falschen Hostnamen, widerrufenes Zertifikat sowie fehlenden Rückrufstatus unter `REQUIRE` mit `TRANSPORT_NOT_SECURED` ab. Auch direkt eingetragene Serverblätter unterliegen dem Schlüsselprofil. Die Abweisung verändert keine gespeicherten Daten. Review R3 bestätigt, dass nach Start oder Zertifikatswechsel die aktuelle veröffentlichte Adresse verwendet wird. |

Vier getrennte PostgreSQL-Gegenproben liefen auf `6ce454ae`. Jede fuhr 134 Fälle und endete mit erwartetem Make-Exit 2.
Beim ausgelassenen Commit schlugen vier Ablagefälle fehl, unter anderem war für einen erfolgreich gemeldeten
Schreibvorgang die gelesene Seite leer. Die falsche Bereinigungsrolle brach zwei Fälle mit `ARCHIVE_UNAVAILABLE`. Die
gelockerte Statusprüfung brach zwei TLS-Fälle, darunter die erwartete Abweisung beim direkt eingetragenen Serverblatt.
Geänderte Textsortierung brach zwei Fälle mit abweichender Reihenfolge, darunter das dauerhafte Vermerk-Orakel
DMA-CT-01. In allen vier Läufen blieben die übrigen Testklassen ohne Befund und die XML zeigen null Skips.

Der produktive Restore- und Freigabeablauf liegt bei seinen Aufrufern. Slice-168 führt den separaten Nachweis des
physischen Zustands `EXPIRED` von `ReidentificationGrant` in der primären Datenhaltung.

## Slice-261 · PostgreSQL-Pseudonymtresor

| Lieferzusage | Verifikation |
|---|---|
| Dieselbe Objekttransaktion | `Basiskomposition` bindet `PostgresPseudonymVault`. Der Adapter verwendet die JDBC-Verbindung der übergebenen `UnitOfWork`. Eine unabhängige Beobachterverbindung sieht Objekt und Tresoreintrag erst nach gemeinsamem Commit. Nach Rollback und beim Ausfall der Tresorfunktion gehen beide Wirkungen verloren. |
| Portvertrag und Grenzen | Der echte PostgreSQL-Fall verwendet einen eingeschränkten Anwendungslogin und führt VLT-CT-01 bis VLT-CT-06 sowie ISO-01, ISO-02, ISO-03, ISO-04 und ISO-06 aus. Die Fälle unterscheiden fehlenden Wert, Konflikt, Scope- und Kontextfehler, Zahlengrenze und Speicherausfall. Die SQL-Probe mit entzogenem Ausführungsrecht hält die Abweisung des unzulässigen Kontexts vor der Tresor-SQL. Eine abgefangene Suchschlüsselkollision lässt keinen Teilzustand zurück. |
| Betreiber-DDL und Rollen | Die eingerichteten `SECURITY DEFINER`-Funktionen binden Mandant und Kontext, verwenden fest qualifizierte Tabellen und einen festen `search_path`. Für den Anwendungslogin sind nur die benötigten Funktionssignaturen freigegeben. Der reale Rechtefall weist direkte Tabellenzugriffe, Rollenwechsel und den Funktionsaufruf eines zweiten Logins ohne Freigabe ab. Die Betreiberanleitung hält Einrichtung, Rechte und spätere Migration fest. Review R2 schließt F-1 mit je einem Orakel für Quellschema, Eigentümer- und Laufzeitrolle. Im unveränderten Haupt-JDK-Lauf auf `305b7448` bestanden je JDK alle drei Bezeichnerfälle. `0a4512ef` übernimmt deren Ergebnisse bei unveränderten Eingängen über Stempel. |

Der eigenständige Positivlauf auf `3f3cebb4` hatte 107 PostgreSQL-, 13 Keycloak- und einen Ganzer-Weg-Test ohne Fehler
oder Skips. Die vier PostgreSQL-Gegenproben auf diesem Stand endeten mit erwartetem Make-Exit 2. Direkt gewährter
Tabellenzugriff ließ die erwartete SQL-Abweisung ausbleiben. Der übersprungene Kontextabgleich erreichte SQL statt der
erwarteten `ScopeViolation` und brach die Vertrags-Isolationsfälle. Die fehlende Teilrücknahme ließ einen abgewiesenen
Eintrag sichtbar werden. Ein vorzeitiger Commit machte das Objekt für die unabhängige Beobachterverbindung sichtbar und
brach VLT-CT-05. Die separat fokussierte Bezeichner-Gegenprobe ließ an allen drei Eingabepositionen je JDK die erwartete
`IllegalArgumentException` ausbleiben, drei Fehler pro JDK und Make-Exit 2.

Klartextverarbeitung, Schlüsselerzeugung beim Betreiber und Regeln der produktiven Rückführungsfreigabe bleiben bei den
aufrufenden Fachpfaden. Der Tresor-Nachweis verwendet gesiegelte Formen, Suchschlüssel und Referenzzähler.

## Übertragung und exakte Laufnachweise

- Der gemeinsame Kandidat `6ce454ae` fuhr 134 PostgreSQL-Fälle ohne Fehler oder Skips. Sein Delta zum Prüfstand enthält
  außerhalb von Planung, Reviews und Stempeln allein die Ablagetest-Extraktion und den abgeleiteten Port-Textstand. Der
  Produktcode ist bytegleich. Die Extraktion nach `assertDatabaseRoleRights` hält Aufrufposition und SQL-Assertions. Sie
  behebt den einzigen SOLID-Befund `MAX_LINES_PER_FUNCTION` auf `305b7448`. Auf `0a4512ef` ist der Sensor grün.
- Die eigenständige Tresorfassung und der Hauptstand haben bytegleiche `PostgresPseudonymVault.kt`,
  `PostgresVaultSetup.kt`, `postgresql-vault.sql`, `PostgresVaultSetupTest.kt` und
  `PostgresPseudonymVaultDurchstichTest.kt`. Die gemeinsame `Basiskomposition.kt` enthält zusätzlich die
  Audit-Leseeinbindung und hält die Bindung des Tresors unverändert.
- `make gates` endete auf `0a4512ef` mit Exit 0. Der gespeicherte Gate-HEAD nennt genau diesen Commit. `contract-test`
  meldet 556 PASS und 0 FAIL, `stempel-check` ist grün. 40 von 44 stempelbaren Einheiten wurden übernommen, vier liefen
  im Hauptstand.
- `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten auf `0a4512ef` jeweils mit Exit
  0. Das frische JUnit-XML zählt 134 PostgreSQL-Fälle, 13 Keycloak-Fälle und einen Ganzer-Weg-Fall. Es enthält keine
  Fehler, Fehlschläge oder Skips. Der PostgreSQL-Lauf enthält sechs grüne Ablage- und sechs grüne Tresorfälle.
- Der veröffentlichte Nachfolger `73688ae7` übernimmt ausschließlich die tatsächlich erzeugten Stempel. Sein Baumdelta
  zu `0a4512ef` enthält keine weiteren Pfade.
