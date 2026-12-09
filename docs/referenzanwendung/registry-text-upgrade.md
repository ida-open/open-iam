# Registry-Objekttext in PostgreSQL umstellen

Dieser Ablauf betrifft gewöhnlichen skalaren Objekttext in der typregistrierten PostgreSQL-Komposition.
Die Anwendung führt das Upgrade vor der Initialisierung durch. Der Persistenzadapter leitet die neutrale
Schemadatei ab. d-migrate erzeugt die PostgreSQL-DDL.
[ADR-0028](../plan/adr/0028-persistenzschema-ableitung-der-schemadatei.md) ·
[ADR-0097](../plan/adr/0097-postgresql-hash-regeln-fuer-gewoehnlichen-objekttext.md)

## Migrationspaket vorbereiten

1. Das unveränderte Schema des installierten Registry-Stands als `source.yaml` ablegen. Das mit der neuen
   Registry abgeleitete Schema daneben als `target.yaml` ablegen. Beide Stände führen dieselben Tabellen.
2. Aus beiden Dateien mit dem JVM-Image-Pin aus `tools/repo/durchstich-schema.sh` je ein frisches
   PostgreSQL-Skript mit `schema generate --strict --deterministic --target postgresql --target-version 19`
   erzeugen. Jedes Skript in eine eigene leere Prüfdatenbank einspielen.
3. Im selben gepinnten JVM-Image den Vorwärtsplan Datei gegen Datei erzeugen. Beim Typwechsel prüft der
   Generator die Bindung eines neutralen `type-conversion`-Overlays. Für jede betroffene Spalte
   deklariert das Overlay `text-to-json-string`. Den erwarteten Quell- und Ziel-Fingerabdruck sowie den
   Overlay-Hash meldet der Generator. Das Overlay wird geprüft und unter `overlay.json` abgelegt.
   [d-migrate-Migrationsleitfaden](https://github.com/pt9912/d-migrate/blob/v1.18.0/docs/user/migrations-leitfaden.md)

   ```sh
   d-migrate schema migrate --strict --dialect=postgresql --target-version=19 \
     --source=target.yaml --target=file:source.yaml --migration-overlay=overlay.json \
     --output=up.sql --report=report.json --report-format=json
   ```

4. `REGISTRY_UPGRADE_DIR` auf das Paketverzeichnis setzen. Die JDBC-Verbindungen der Prüfdatenbanken als
   `OPENIAM_REGISTRY_PLAN_SOURCE_JDBC_URL` und `OPENIAM_REGISTRY_PLAN_TARGET_JDBC_URL` bereitstellen. Die
   Migrationsrevision als `OPENIAM_REGISTRY_PLAN_REVISION` setzen. `make registry-text-upgrade-plan`
   prüft die Generatorausgabe, erfasst die beiden Kataloge und erzeugt die gebundene `upgrade.properties`.

## Migrationspaket installieren

`OPENIAM_REGISTRY_UPGRADE_JDBC_URL` auf die betroffene Datenbank setzen und
`make registry-text-upgrade REGISTRY_UPGRADE_DIR=/pfad/zum/paket` ausführen. Die Anwendung sperrt die
von den Schemaartefakten benannten Tabellen exklusiv und vergleicht den physischen Ausgangskatalog.
Nach der Anwendung des unveränderten Up-Skripts prüft dieselbe Transaktion den Zielkatalog. Abweichungen
brechen die Installation ab. Nach erfolgreichem Commit kann die neue Registry-Komposition starten.

Der physische Vergleich erfasst Tabellen, Spalten mit Typ und Kollation, Constraints und Indizes des
Registry-Schemas im Namensraum `public`. Die zugehörigen Tabellen bleiben während der Ausführung gesperrt.
Der Generator markiert den Rückweg der Textumwandlung als manuell. Ein Abbruch der Up-Transaktion erhält
den Ausgangsstand.

## Neuberechnungsaufträge separat umstellen

Das Paar für die Registry-Textprobe liegt unter
[`registry-text-v1.yaml`](../../referenzanwendung/src/durchstich/resources/schema/registry-text-v1.yaml) und
[`registry-text-v2.yaml`](../../referenzanwendung/src/durchstich/resources/schema/registry-text-v2.yaml).
Der historische Durchstichtest leitete das Ziel auf Commit `752c1dfb33064bfc2a2cf6fc8332f1f83093e599` ab.
Die abgelegten Zieldaten haben den SHA-256-Wert `5ff6128e9f8bb60b162d65094be5e1b01114dd64f12483cd36b42a485a4540e0`.

Der Übergang der Auftragstabelle in der typregistrierten Komposition verwendet das neutrale Schema des
installierten Stands und die aktuell abgeleitete Fassung als eigenes Paar. Das gepinnte d-migrate erzeugt
Vorwärts- und Rückwärtsskript. Neue Datenbanken des Legacy-Referenzprofils erhalten die Auftragstabelle aus
ihrer erzeugten Modulergänzung.

```sh
d-migrate schema migrate --strict --dialect=postgresql --target-version=19 \
  --source=target.yaml --target=file:source.yaml --output=up.sql \
  --generate-rollback --rollback-output=down.sql
```

Die Installation verwendet eine Transaktion je Skript. Vor dem Commit muss der neue Katalog dem Katalog
einer frischen Installation aus dem Ziel-YAML entsprechen. Das Vorwärtsskript erhält alle UUID-Aufträge.
Das Rückwärtsskript setzt die UUID-Spalte wieder auf `NOT NULL`. Eine vorhandene Textursache bricht deshalb
seine Transaktion ab, bevor sie eine Auftragszeile verändern kann. Die Aufträge und der Zielkatalog bleiben erhalten.

## Versionswechsel mit Berechnungsständen

Halten Sie die alte Referenzanwendung einschließlich aller schreibenden Replikate, Worker und angebundenen
Verbraucher an und sichern Sie die Datenbank im angehaltenen Zustand. Setzen Sie
`OPENIAM_RECALCULATION_UPGRADE_JDBC_URL` auf die PostgreSQL-Datenbank und führen Sie
`make recalculation-stand-upgrade` aus. Der Einstieg leitet die neutrale Tabellenergänzung aus dem Adapter ab
und lässt das gepinnte d-migrate das SQL erzeugen. Der Installer sperrt Auftrags-, Aktivierungs- und
Quittungstabellen gegen Schreiber. Er prüft den Altbestand und installiert die Ergänzung in derselben
Transaktion. Nach dem erfolgreichen Commit starten ausschließlich Replikate der neuen Version.

Die neue Tabelle ist anfangs leer. Ein älterer offener Auftrag und ein bereits höher abgeschlossener Auftrag
für dasselbe Objekt und Paket blockieren die Installation. Das gilt auch für eine noch offene ältere
Aktivierungsgruppe, deren Cursor das Objekt des neueren Abschlusses noch erreichen kann. Lässt sich die Folge
eines möglicherweise konkurrierenden Auftrags aus seinem Paketstand nicht eindeutig bestimmen, stoppt die
Prüfung ebenfalls. Der Installer nennt den Mandanten und die beteiligten Auftragskennungen oder die
Aktivierungsgruppe. Aufträge, Cursor, offene Urheber und Objektwerte bleiben erhalten.

Ermitteln Sie für die gemeldeten Kennungen die Paketquittungen, die offenen Eingaben und den zuletzt bestätigten
Wert je Attribut. Der erfolgreiche Auftragsabschluss allein belegt den Stand eines einzelnen Attributs nicht.
Solange der Konflikt besteht oder die Quellen den Stand nicht klären, bleibt die neue Worker-Version angehalten.
Fehlt zu einem offenen Auftrag ohne konkurrierenden Abschluss die Paketquittung, folgt er nach dem Upgrade dem
regulären Fehlerpfad der Neuberechnung.

Bei verloren gegangener Commit-Bestätigung oder bereits vorbereiteter Zieltabelle wiederholen Sie denselben
Upgrade-Aufruf bei angehaltener Anwendung. Er prüft zuerst den Altbestand unter Sperre. Findet er einen
Vorrangkonflikt, meldet er ihn auch bei vorhandener Zieltabelle. Liegt die Zieltabelle bereits vor, endet der
Aufruf anschließend mit einer Startsperre. Ein Katalogvergleich allein klärt den Vorrang im Altbestand nicht.

Halten Sie die Worker bei dieser Meldung weiterhin an. Stellen Sie die Sicherung aus dem angehaltenen Zustand
vor dem Upgrade in einer getrennten Datenbank wieder her. Lassen Sie die bisherige Datenbank bestehen und
prüfen Sie, ob seit der Sicherung Schreibvorgänge stattgefunden haben. Klären Sie gegebenenfalls diese Änderungen
vor der Umschaltung. Setzen Sie die JDBC-Adresse auf die wiederhergestellte Datenbank und führen Sie
`make recalculation-stand-upgrade` erneut aus. Schalten Sie erst nach Exit 0 auf diese Datenbank um und starten Sie
die Worker der neuen Version. Bei einem gemeldeten Vorrangkonflikt bleibt die Startsperre bestehen.
