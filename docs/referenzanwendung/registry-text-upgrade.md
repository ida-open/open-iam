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

Das neutrale Zielschema ergänzt die Tabelle für festgeschriebene Berechnungsstände. Verwenden Sie für die Migration
das neutrale Ausgangsschema Ihrer Installation und das aktuelle abgeleitete Zielschema. Stoppen Sie alle Replikate,
die Aufträge verarbeiten, bis das Schema eingespielt und der neue Worker auf allen Replikaten verfügbar ist.

Die neue Tabelle ist anfangs leer. Vor der Übernahme offener Aufträge prüfen Sie je Mandant, Objekt und Paket, ob
bereits abgeschlossene Aufträge mit höherer Aktivierungsfolge bestehen. Die Folge stammt aus der Quittung der
gepinnten Paketversion. In diesen Fällen muss zuerst das tatsächlich bestätigte Ergebnis je Attribut feststehen und
im neuen Worker nachvollzogen werden. Ein Auftragsstatus allein belegt den Stand eines Attributs nicht.
Fehlt zu einem offenen Auftrag die historische Paketquittung, folgt er dem regulären Fehlerpfad der Neuberechnung.
