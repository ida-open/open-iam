# Registry-Objekttext in PostgreSQL umstellen

Dieser Ablauf betrifft gewöhnlichen skalaren Objekttext in der typregistrierten PostgreSQL-Komposition.
Die Anwendung führt das Upgrade vor der Initialisierung durch. Der Persistenzadapter leitet die neutrale
Schemadatei ab. d-migrate erzeugt die PostgreSQL-DDL.
[ADR-0028](../plan/adr/0028-persistenzschema-ableitung-der-schemadatei.md) ·
[ADR-0097](../plan/adr/0097-postgresql-hash-regeln-fuer-gewoehnlichen-objekttext.md)

Legen Sie das Kennwort nicht in die Variablen `OPENIAM_…_JDBC_URL` dieser Seite, sondern in die Kennwortdatei des
PostgreSQL-Treibers (`~/.pgpass` oder die Datei, die `PGPASSFILE` nennt), lesbar allein für das Betriebskonto. Setzen
Sie die Variablen aus einer geschützten Prozessumgebung, nicht als Argument auf der Befehlszeile und nicht in einer
Datei im Repository.

Kommt keine Verbindung zustande, nennt die Meldung der Werkzeuge die Variable und den SQLSTATE, nicht die Adresse und
nicht den Text des Treibers. `08001` steht für einen nicht erreichbaren Server, einen Rechnernamen oder ein Schema
der Adresse, das der Treiber nicht kennt, `99999` in der Regel für eine Adresse, die er nicht lesen kann, `28P01` für
ein abgewiesenes Kennwort, `08004` meist für ein fehlendes Kennwort: Der Treiber hat in der Kennwortdatei keinen
passenden Eintrag gefunden. Die übrigen Werte des Servers erklärt die
[Liste der Fehlercodes von PostgreSQL](https://www.postgresql.org/docs/current/errcodes-appendix.html).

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


## Vermerke mit beitragenden Aufträgen

Ein Vermerk führt neben seinen Eingaben die Aufträge, die zu ihm beitrugen. Halten Sie die Referenzanwendung mit allen
Replikaten und Workern an und sichern Sie die Datenbank. Setzen Sie `OPENIAM_RECALCULATION_BLOCK_UPGRADE_JDBC_URL` auf
die PostgreSQL-Datenbank und führen Sie `make recalculation-block-upgrade` aus. Der Einstieg leitet die neutrale
Tabelle aus dem Adapter ab, lässt das gepinnte d-migrate die Spaltenergänzung erzeugen und installiert sie in einer
Transaktion. Danach starten ausschließlich Replikate der neuen Version.

Vorhandene Vermerke behalten jedes Feld und führen danach keinen Auftrag. Der nächste Auftrag, dessen Berechnung
abgewiesen wird, trägt sich als neuer ein. Eine Wiederholung des Aufrufs, etwa nach einer verlorenen Bestätigung,
meldet die vorhandene Spalte und ändert nichts. Die Referenzanwendung mit dem Schema `durchstich.sql` ergänzt die Spalte
beim Anwenden dieser Datei.

## Formtabellen der Werte füllen

Jedes stabil pseudonymisierte Attribut führt neben der Tabelle seiner geltenden Gleichheitsformen (`pfm_`) eine
Formtabelle der Werte (`pfv_`) mit den Formen früherer Werte. Dieser Lauf legt sie an einem bestehenden Bestand an und
füllt sie. **Er steht vor jeder anderen Migration, die eine `pfv_` anlegt**: Findet er alle Formtabellen der Werte
vor, meldet er „bereits eingerichtet“ und füllt nichts nach. Hat eine andere Migration sie vorher leer angelegt,
fehlen die früheren Formen ohne Meldung. Das gilt auch, wenn nur einzelne schon bestehen: Der Lauf füllt allein die
Tabellen, die er selbst anlegt und nennt.

1. Lassen Sie laufende Prozesse und die Verarbeitung der Ereignisse zu Ende kommen. Halten Sie danach die Anwendung mit
   allen Replikaten und Workern an und sichern Sie die Datenbank.
2. Setzen Sie `OPENIAM_VALUE_FORM_UPGRADE_SCHEMA` auf die neutrale Schemadatei Ihrer Anwendung im neuen Stand, wie sie
   der Build mit `PostgresSchema.derive` schreibt. Setzen Sie `OPENIAM_VALUE_FORM_UPGRADE_RETENTION_DAYS` auf die
   eingestellte Aufbewahrungsfrist der Ereignisse (`EVENT_CAUSES_RETENTION`) in ganzen Tagen. Beides ist Pflicht, einen
   Vorgabewert gibt es nicht: Die Typen der Referenzanwendung führen kein stabiles Attribut.
3. Setzen Sie `OPENIAM_VALUE_FORM_UPGRADE_JDBC_URL` auf die PostgreSQL-Datenbank und führen Sie
   `make value-form-upgrade` aus. Das gepinnte d-migrate erzeugt das DDL je Tabelle. Der Lauf sperrt alle Tabellen des
   Bestands, prüft ihn, legt die fehlenden Tabellen an und füllt sie in einer Transaktion.
4. Fahren Sie die übrige Migration und starten Sie danach allein Replikate der neuen Version.

Übernommen werden die geltenden Formen aus `pfm_` und je früherer Version die Form, die sie selbst trägt. Frühere Werte
erhalten keine Form unter einem weiteren Schlüssel; dafür fehlt ihr Klartext. Klartext aus der Zeit, bevor das Attribut
stabil war, bleibt in der Historie und wird weder übernommen noch ausgegeben.

Der Lauf bricht ohne Wirkung ab und nennt Art und Zahl, keine Werte:

| Meldung | Was zu tun ist |
|---|---|
| laufende Prozessinstanzen | Starten Sie die bisherige Version wieder, bis keine Instanz mehr `RUNNING` ist. |
| offene Ereignisse | Lassen Sie die bisherige Version die Ereignisse verarbeiten. Ein versandtes Ereignis ohne Eintrag der Prozesse gilt bis zum Ende der Aufbewahrungsfrist als offen, auch wenn seine Art nicht mehr lesbar oder sein Eintrag schon entfernt ist; danach zählt es nicht mehr. |
| Formen in `pfm_` ohne ihr Attribut in der Historie | Bestand und Schemadatei passen nicht zusammen; prüfen Sie, ob die Datei zu dieser Datenbank gehört. |
| Formen in der Historie ohne die Formtabelle `pfm_` | Der Bestand ist unvollständig; stellen Sie die Sicherung wieder her. |

Führt die neue Version ein weiteres stabiles Attribut oder einen neuen Typ ein, fehlt dem Bestand noch dessen `pfm_`
oder Objekttabelle. Der Lauf legt diese `pfv_` nicht an und nennt sie als Aufgabe der übrigen Migration. Eine
Wiederholung, etwa nach einer verlorenen Bestätigung, ändert an den gefüllten Tabellen nichts.
`make integration-test-blf-persistence-postgresql` belegt Übernahme, Abbruch und Wiederholung an PostgreSQL.

## Upgrade der Versionsherkunft

Die Herkunftsergänzung gehört vor die Initialisierung der Adapter mit dem neuen Versionsschreiber.
Beenden Sie alte Replikate, setzen Sie parallele Schemaänderungen aus und sichern Sie die Datenbank vor
der Installation. Der Plan bearbeitet
einen Altstand, dessen gebundene Objekthistorien die Herkunftsspalte noch nicht führen.

1. Wählen Sie ein neues Auftragsverzeichnis als `PROVENANCE_UPGRADE_DIR`. Setzen Sie
   `OPENIAM_PROVENANCE_UPGRADE_REVISION` auf die Kennung dieses Migrationslaufs.
   Für registrybasierte Installationen verweist `OPENIAM_PROVENANCE_UPGRADE_SCHEMA` auf die aus den
   gebundenen Typen abgeleitete Zielschema-Datei. Ohne diese Variable gilt die neutrale
   Historienprojektion der Legacy-Basiskomposition.
2. Setzen Sie `OPENIAM_PROVENANCE_UPGRADE_SOURCE_JDBC_URL` auf den Altstand.
   `OPENIAM_PROVENANCE_UPGRADE_TARGET_JDBC_URL` zeigt auf eine separat eingerichtete Referenz des
   neuen Schemas derselben Komposition. Beide Datenbanken sind in dieser Phase lesbar.
   `make object-version-provenance-upgrade-plan` erzeugt die nullable Herkunftsspalten mit dem
   gepinnten d-migrate und bindet Neutraldateien, DDL, Generatorbericht und die beiden physischen
   Kataloge im Auftragsverzeichnis.
3. Setzen Sie `OPENIAM_PROVENANCE_UPGRADE_JDBC_URL` auf die Zielinstallation des Upgrade-Laufs und
   rufen Sie `make object-version-provenance-upgrade` mit demselben Auftragsverzeichnis auf.
   Der Aufruf sperrt die vorhandenen und geplanten Historientabellen. Er vergleicht die vollständige
   Historienmenge mit dem Plan, prüft den Ausgangskatalog, installiert das gebundene DDL und prüft
   den Zielkatalog vor dem Commit. Alte Historienzeilen behalten SQL-NULL
   an der neuen Spalte. Eine Abweichung erzeugt einen Fehler und die Transaktion wird zurückgerollt.
4. Geben Sie die Replikate nach bestätigtem Commit frei. Ist der Commit-Ausgang unbekannt, prüfen Sie
   den installierten Zielkatalog vor der Startfreigabe. Der Plan erwartet unverändert den gebundenen
   Altstand. Ein Wiederholungslauf benötigt diesen Ausgangskatalog.

Der Ergänzungsplan ändert allein die nullable JSON-Spalte in den Objekthistorien. Die Rückkehr zum
vorigen Anwendungsstand folgt dem gesicherten Ausgangsstand. Bereits erfasste Herkunft ist an
die Historie des bestätigten Zielschemas gebunden.

## Prozesswartezeiten und Aufträge nachrüsten

Halten Sie die alte Referenzanwendung und alle Worker an und sichern Sie die Datenbank.
Stammt der Bestand aus der Zeit vor den nativen Datensatztypen, führen Sie zuerst den
[PostgreSQL-Vorschritt](../../blf/adapters/driven/blf-persistence-postgresql/src/main/resources/META-INF/open-iam/postgresql-record-types.sql)
des Adapters aus.

Das Upgrade besteht aus vier Paaren, die nacheinander laufen:

1. **Wartezeiten und Aufträge:** vom
   [Ausgangsschema](../../blf/adapters/driven/blf-persistence-postgresql/src/integration/fixtures/ddl/upgrade-vorher/module/process-waiting-upgrade-before.yaml)
   zum
   [Schema ohne Startschlüssel](../../blf/adapters/driven/blf-persistence-postgresql/src/integration/fixtures/ddl/upgrade-vorher/module/process-start-key-upgrade-before.yaml).
2. **Startschlüssel und Felder der Ereignisgrundlage:** vom Schema ohne Startschlüssel zum
   [Schema ohne Belegfelder](../../blf/adapters/driven/blf-persistence-postgresql/src/integration/fixtures/ddl/upgrade-vorher/module/process-original-state-upgrade-before.yaml).
3. **Belegfelder:** vom Schema ohne Belegfelder zum
   [Schema ohne Zahl der Durchläufe](../../blf/adapters/driven/blf-persistence-postgresql/src/integration/fixtures/ddl/upgrade-vorher/module/process-step-deferrals-upgrade-before.yaml).
   Das Paar ergänzt an der Prozessinstanz die Spalten `original_state`, `own_writes`, `start_revision` und
   `block_waits`.
4. **Durchläufe ohne Versuch:** vom Schema ohne Zahl der Durchläufe zur aktuellen neutralen
   [Prozessressource](../../blf/core/blf-process/src/main/resources/META-INF/open-iam/schema/blf-process.yaml). Das
   Paar ergänzt an der Prozessinstanz die Spalte `step_deferrals`.

Dazu kommen zwei Nachschritte des Adapters: der Nachschritt der gewöhnlichen Schlüssel (unten) und der
[Nachschritt der Folgeschlüssel](#folgeschlüssel-der-folgeinstanzen). Was läuft, richtet sich nach den Spalten, die die
Tabelle `blf_process_instance` schon hat:

| Bestand | Paare | Nachschritt der gewöhnlichen Schlüssel | Nachschritt der Folgeschlüssel |
|---|---|---|---|
| ohne Wartezeiten (`wait_until` fehlt) | 1, 2, 3, 4 | läuft | entfällt, der Bestand führt noch keine Folgeinstanzen |
| mit Wartezeiten, ohne Startschlüssel (`start_key` fehlt) | 2, 3, 4 | läuft | entfällt, der Bestand führt noch keine Folgeinstanzen |
| mit Startschlüssel, ohne Belegfelder (`original_state` fehlt) | 3, 4 | entfällt, jede Instanz hat ihren Schlüssel | läuft |
| mit Belegfeldern, ohne Zahl der Durchläufe (`step_deferrals` fehlt) | 4 | entfällt | läuft, wenn er an diesem Bestand noch nicht lief |
| mit Zahl der Durchläufe | keines | entfällt | läuft, wenn er an diesem Bestand noch nicht lief |

Ein zweiter Lauf des Nachschritts der Folgeschlüssel ändert nichts; im Zweifel führen Sie ihn aus.

Halten Sie für jedes Paar und jeden Nachschritt alle Prozesse an und starten Sie nach dem letzten Commit allein die neue
Anwendung; ein älterer Stand kennt die ergänzten Spalten nicht. Arbeitet ein älterer Kern nach dem Upgrade weiter,
hält er die Ergebnisse seiner Schreibschritte nicht fest. Ändert ein solcher Schritt keinen Wert, ist das später nicht
erkennbar; der Prozess rechnet dann mit dem alten Wert weiter, und ein Entzug kann ausbleiben.

Erzeugen Sie je Paar ein Vorwärtsskript; legen Sie dazu die Schemadateien des Paars als `before.yaml` und `after.yaml`
ab. Verwenden Sie das d-migrate-Image aus dem [Schemaskript der E2E](../../tools/repo/durchstich-schema.sh).

```sh
d-migrate schema migrate --strict --dialect=postgresql --target-version=19 \
  --source=after.yaml --target=file:before.yaml --output=up.sql
```

Spielen Sie bei angehaltener Anwendung in einer Transaktion die Skripte der Paare aus der Tabelle in ihrer Folge ein.
Lief darin Paar 2, führen Sie in derselben Transaktion danach den
[Nachschritt der gewöhnlichen Schlüssel](../../blf/adapters/driven/blf-persistence-postgresql/src/main/resources/META-INF/open-iam/postgresql-process-start-key.sql)
aus. Er gibt jeder Bestandsinstanz ihren gewöhnlichen Startschlüssel aus Definition und Auslöseereignis; erst danach
ist die Eindeutigkeit des Starts für den Bestand wirksam. `make e2e-embedded`
belegt am zuvor konvertierten Bestand, dass die bestehenden Instanzwerte erhalten bleiben und
die neuen Frist-, Vormerkungs- und Auftragsfelder mit SQL-NULL beginnen. Ereignisversion, ursprüngliche Urheber,
Wegwechsel, Rückwechsel, Folgeanlage und die vier Belegfelder einer Bestandsinstanz bleiben SQL-NULL; die
Wegwechselzahl gilt dann als 0. Das Fehlen eines Belegfelds ist weder eine leere Liste noch 0; es wird nicht
nachträglich gefüllt. Auch `step_deferrals` beginnt mit SQL-NULL und gilt dann als 0.
`make integration-test-blf-persistence-postgresql` fährt die vier Paare in dieser Folge mit dem Nachschritt und belegt
den Startschlüssel des Bestands und die Eindeutigkeit, dazu Paar 3 allein an einem Bestand mit Startschlüssel und
Paar 4 allein an einem Bestand mit Belegfeldern.
Der resultierende Katalog
entspricht dem Neuaufbau für Prozessinstanzen, Korrelationssperren, erwartete Ereignisse und
die übrigen Tabellen des Vorschritts. Für Kontoanlagen und Provisionierungsaufträge folgen die
[beiden Schemapaare der Provisionierung](#kontoanlage-und-ausnehmungen-nachrüsten).
Starten Sie die neue Anwendung erst, wenn alle Paare und Nachschritte aus der Tabelle bestätigt festgeschrieben sind.

### Kontoanlage und Ausnehmungen nachrüsten

Führt Ihr Bestand noch keine Tabelle `iam_account_exemption`, ergänzen Sie sie bei angehaltener Anwendung zusammen mit
den Spalten für die vom Ziel gelieferte Kennung und das ausstehende erste Aktivieren. Dabei wird die Zielvorgabe der
Provisionierungsaufträge optional, weil das Löschen einer Identität sie entfernt. Das Paar führt vom
[Ausgangsschema](../../blf/adapters/driven/blf-persistence-postgresql/src/integration/fixtures/ddl/upgrade-vorher/module/account-creation-upgrade-before.yaml)
zum
[Stand mit Ausnehmungen](../../blf/adapters/driven/blf-persistence-postgresql/src/integration/fixtures/ddl/upgrade-vorher/module/order-suspension-upgrade-before.yaml).
Erzeugen Sie das Vorwärtsskript wie oben und spielen Sie es in einer Transaktion ein. Bei eingerichtetem
[Modulnachweis](#nachweis-der-modultabellen) verwenden Sie für diese neue Tabelle `make module-origin-migrate`.
Bestehende Aufträge, Anlagenachweise und Zielpaare behalten ihre Werte. Leeres `activation_pending` bedeutet,
dass keine Aktivierung aussteht.

**Weiterer Versuch nach Mandantensperre.** Hat der Bestand bereits Ausnehmungen und fehlt
`iam_provisioning_order.retry_after_suspension`, beginnen Sie hier. Erzeugen Sie aus dem Stand mit Ausnehmungen
und der aktuellen
[Ressource der Provisionierung](../../iam/application/open-iam-provisioning/src/main/resources/META-INF/open-iam/schema/open-iam-provisioning.yaml)
das nächste Vorwärtsskript. Spielen Sie es bei angehaltener Anwendung in einer eigenen Transaktion ein.
Die neue Spalte ist im Bestand leer. Das gilt als falsch. Ein Rückweg nach einer Unterbrechung kann die
Berechtigung zu einem weiteren Versuch verlieren. `make integration-test-blf-persistence-postgresql` prüft
die Werte des Bestands und den Katalog beider Schritte gegen den Neuaufbau.

### Folgeschlüssel der Folgeinstanzen

Eine Folgeinstanz ist je Mandant, Elterninstanz und Auslöseereignis eindeutig; ihr Startschlüssel lautet
`["followUp",<Elterninstanz>,<Ereigniskennung>]`. Bestehende Folgeinstanzen tragen noch einen Schlüssel aus
Elterninstanz und Schritt. Der
[Nachschritt der Folgeschlüssel](../../blf/adapters/driven/blf-persistence-postgresql/src/main/resources/META-INF/open-iam/postgresql-process-follow-up-key.sql)
bindet sie ohne Schemaänderung an den neuen Schlüssel:

- Er betrifft jede Zeile mit `follow_up_of.instanceId` in jedem Status, deren `start_key` nicht der Schlüssel aus
  dieser Kennung und `trigger_event_id` ist. Zeilen ohne `follow_up_of` oder ohne diese Kennung darin bleiben
  unberührt.
- Ergeben mehrere Zeilen eines Mandanten denselben Schlüssel, erhält ihn die mit der kleinsten `instance_id`, verglichen
  als `uuid` Byte für Byte. Trägt schon eine Zeile den Schlüssel, erhält ihn keine weitere.
- Die übrigen Zeilen behalten Schlüssel, Kennung und Status und laufen zu Ende. Der Nachschritt löscht und beendet keine
  Instanz und ergänzt weder Ereignisversion noch Urheber. Ein zweiter Lauf ändert nichts.

Führen Sie ihn bei angehaltener Anwendung in einer Transaktion aus; er sperrt die Prozesstabelle selbst. Ob er an Ihrem
Bestand läuft und welche Paare dazukommen, sagt die
[Tabelle der Bestände](#prozesswartezeiten-und-aufträge-nachrüsten). An einem Bestand mit Startschlüssel und ohne
Belegfelder laufen die Paare 3 und 4 und danach dieser Nachschritt, in derselben oder in einer eigenen
Transaktion. Starten Sie die neue Anwendung erst nach dem letzten Commit.

Läuft die neue Anwendung vor dem Nachschritt, findet sie eine Bestandszeile mit altem Schlüssel nicht. Wählt dann ein
Schritt ihrer Elterninstanz bei der gesperrten Version ihres Ereignisses den Stand des Auslösers wegen einer
hinzugekommenen Identität, legt er eine weitere Folgeinstanz zu diesem Ereignis an. Der Nachschritt bindet die
Bestandszeile danach nicht mehr, weil ihr Schlüssel belegt ist; beide Folgeinstanzen laufen zu Ende.
`make integration-test-blf-persistence-postgresql` belegt den Nachschritt mit einer, zwei und drei Zeilen je Schlüssel,
mit belegtem Schlüssel, mit beendeten Folgezeilen und mit einem zweiten Lauf.

## Pseudonymisierungsläufe nachrüsten

Führt Ihr Bestand noch keine Tabelle `blf_pseudonymization_run`, ergänzen Sie sie vor dem Start der neuen Anwendung. Der
Abgleich des Schlüsselbestands legt darin die Läufe der Pseudonymisierung an. Halten Sie die Anwendung mit allen
Replikaten und Workern an und sichern Sie die Datenbank.

Das Paar führt vom
[Schema ohne Lauftabelle](../../blf/adapters/driven/blf-persistence-postgresql/src/integration/fixtures/ddl/upgrade-vorher/module/pseudonymization-run-upgrade-before.yaml)
zum
[Schema mit Lauftabelle](../../blf/adapters/driven/blf-persistence-postgresql/src/integration/fixtures/ddl/upgrade-vorher/module/reidentification-grant-upgrade-before.yaml).
Fehlen auch die Tabellen `blf_pseudonym_key` und `blf_pseudonym_seal_state`, führt vorher ein Paar vom
[Schema ohne Schlüsselstand](../../blf/adapters/driven/blf-persistence-postgresql/src/integration/fixtures/ddl/upgrade-vorher/module/pseudonym-state-upgrade-before.yaml)
zum Schema ohne Lauftabelle. Erzeugen Sie die Vorwärtsskripte wie bei den
[Prozesswartezeiten](#prozesswartezeiten-und-aufträge-nachrüsten) und spielen Sie sie in einer Transaktion ein.

Führt Ihr Bestand einen [Nachweis der Modultabellen](#nachweis-der-modultabellen), spielen Sie die Vorwärtsskripte statt
von Hand mit `make module-origin-migrate` ein. Sonst fehlt die Lauftabelle im Nachweis, und das Austragen des
Sicherheitsmoduls endet mit `IN_USE`.

Erfasster Schlüsselstand und Siegelzeile behalten ihre Werte, die Lauftabelle ist anfangs leer.
`make integration-test-blf-persistence-postgresql` belegt das und den Katalog der Neuinstallation.

## Freigaben zur Rückführung nachrüsten

Fehlt `blf_reidentification_grant`, halten Sie die Replikate und Worker an und sichern Sie die Datenbank.
Ergänzen Sie zuerst die Lauftabelle wie oben beschrieben, falls sie fehlt. Erzeugen Sie anschließend den Hinweg vom
[Schema mit Lauftabelle](../../blf/adapters/driven/blf-persistence-postgresql/src/integration/fixtures/ddl/upgrade-vorher/module/reidentification-grant-upgrade-before.yaml)
zum
[Schema mit Freigabetabelle](../../blf/adapters/driven/blf-persistence-postgresql/src/integration/fixtures/ddl/upgrade-vorher/module/issuer-rejection-upgrade-before.yaml)
wie bei den [Prozesswartezeiten](#prozesswartezeiten-und-aufträge-nachrüsten). Führen Sie ihn in einer Transaktion aus.
Bei eingerichtetem Modulnachweis verwenden Sie dafür `make module-origin-migrate`, damit die neue Tabelle am
Nachweis teilnimmt. Die vorhandenen Schlüssel, Siegel und Läufe bleiben erhalten. Die Freigabetabelle ist danach leer.
Nach der ersten Anforderung würde ein Zurückspielen des Rückwegs den Freigabestand vernichten.

## Zähler der Abweisungen am Aussteller nachrüsten

Fehlt `blf_installation_issuer_rejection`, halten Sie die Replikate und Worker an und sichern Sie die Datenbank.
Ergänzen Sie bei Bedarf zuerst die [Freigabetabelle](#freigaben-zur-rückführung-nachrüsten).
Erzeugen Sie den Hinweg vom
[Schema mit Freigabetabelle](../../blf/adapters/driven/blf-persistence-postgresql/src/integration/fixtures/ddl/upgrade-vorher/module/issuer-rejection-upgrade-before.yaml)
zum
[Schema mit Abweisungszähler](../../blf/adapters/driven/blf-persistence-postgresql/src/integration/fixtures/ddl/upgrade-vorher/module/rekey-count-upgrade-before.yaml)
wie bei den [Prozesswartezeiten](#prozesswartezeiten-und-aufträge-nachrüsten). Führen Sie ihn in einer Transaktion aus.
Bei eingerichtetem [Nachweis der Modultabellen](#nachweis-der-modultabellen) verwenden Sie
`make module-origin-migrate`. Die Tabelle ist anfangs leer und hat einen Index über `summary_due_at`.
Sie hält je Fenster Beginn, Ende und Höchstzahl in `window_start`, `window_end` und `window_limit` fest.
Nach der ersten Abweisung löscht der Rückweg den Zählerstand und damit auch den Inhalt ausstehender Sammelereignisse.

## Zähler der geöffneten Objekte nachrüsten

Fehlt an `blf_pseudonymization_run` die Spalte `opened_count`, halten Sie Replikate und Worker an und sichern Sie die
Datenbank. Ergänzen Sie bei Bedarf zuerst den [Abweisungszähler](#zähler-der-abweisungen-am-aussteller-nachrüsten).
Erzeugen Sie den Hinweg vom
[Schema mit Abweisungszähler](../../blf/adapters/driven/blf-persistence-postgresql/src/integration/fixtures/ddl/upgrade-vorher/module/rekey-count-upgrade-before.yaml)
zur
[Sicherheitsressource](../../blf/core/blf-security/src/main/resources/META-INF/open-iam/schema/blf-security.yaml)
wie bei den [Prozesswartezeiten](#prozesswartezeiten-und-aufträge-nachrüsten). Führen Sie ihn in einer Transaktion aus.
Bei bestehendem [Nachweis der Modultabellen](#nachweis-der-modultabellen) bleibt die Zuordnung unverändert.
Läufe behalten ihren Stand. Die neue Spalte beginnt mit SQL-NULL. Nach der ersten Gruppe einer Umstellung würde
der Rückweg die Zahl für das Migrationsereignis verlieren.

## Prozessaktivierung im Entwicklungsaltbestand

Für einen Entwicklungsstand ohne persistierte Wirkbeginne und Abbruchfestlegungen beenden Sie alle
alten schreibenden Replikate und sichern deren Datenhaltung. Die einmalige Einrichtung setzt eine
Datenhaltung ohne aktive Prozessdefinitionen voraus. Stellen Sie die Verbindungsangabe zur Datenhaltung
in der geschützten Prozessumgebung als `OPENIAM_PROCESS_ACTIVATION_UPGRADE_JDBC_URL` bereit und führen Sie
`make process-activation-upgrade` aus. Der Installer prüft aktiven Katalogzustand, eindeutige
Lifecycle-Quittung und kanonischen regulären Inhalt, bevor er beide aus der Modulressource
abgeleiteten Tabellen transaktional anlegt. Historische Stände und gebundene Instanzen bleiben erhalten.

Stoppt die Prüfung bei einer aktiven Prozessdefinition oder einem unklaren Stand, enthält die Meldung
Mandant und Paketstand. Eine reguläre fachlich freigegebene Änderung kann vor der Einrichtung die
betroffenen Definitionen beenden. Alternativ kann der Betreiber eine getrennte neue Datenhaltung
wählen. Bei einer erneuten regulären Aktivierung nach der Einrichtung beginnt die Definition mit
deren Aktivierungszeitpunkt.

Bei bereits einer oder beiden Zieltabelle(n) oder unbekanntem Commit-Ausgang halten Sie alte und neue
Anwendung angehalten. Erhalten Sie die betroffene Datenhaltung, stellen Sie die Sicherung vor der
Einrichtung in einer getrennten Datenhaltung wieder her und klären Sie tatsächliche Schreibvorgänge
nach der Sicherung. Wiederholen Sie erst auf dem gesicherten Ausgangsstand die vollständige Einrichtung.
Schalten Sie nach bestätigtem Exit 0 auf die geprüfte Datenhaltung um.

## Access-Daten für Policy-Leser ergänzen

Erzeugen Sie das neutrale Access-Schema aus den Modulressourcen des installierten und des neuen Stands.
Für dieses Paar verwenden Sie denselben Datei-gegen-Datei-Aufruf von d-migrate wie bei den
Neuberechnungsaufträgen. Der Vorwärtsplan ergänzt `iam_role_assignment.valid_to`, die Zeitindizes und
`iam_access_grant`. Bestehende Zuweisungen behalten ihre Version und bleiben mit `valid_to = NULL` unbefristet.

Halten Sie die Access-Schreiber und Replikate vor der Anwendung des erzeugten Skripts an. Prüfen Sie
den Plan an einer Kopie der Ausgangsdatenbank und wenden Sie das Skript in einer Transaktion an.
Nach erfolgreichem Commit kann die neue Komposition die Access-Datenquellen binden.
Die PostgreSQL-Integrationsprüfung beobachtet den Zugriff auf einen bereits vor der Ergänzung vorhandenen Satz.

## Einrichtung der Urheberträger im Entwicklungsaltbestand

Die Einrichtung der Urheberträger ist ein einmaliger Schemawechsel nach SPEC-402 Nr. 7 j). Halten Sie alle Schreiber
und Bereitstellungsvorgänge der Installation an. Sichern Sie den ursprünglichen Stand. Eine frische Installation mit
heutigem Schema legt die Urheberträger bei der Anlage der Objekte an.

Legen Sie in `STAND_CAUSE_UPGRADE_DIR` die vollständigen neutralen Schemadateien des tatsächlich installierten
Ausgangsstands (`source.yaml`) und des vorgesehenen Zielstands (`target.yaml`) ab. `layout.manifest` stammt aus der
dokumentierten vollständigen Layoutinventur des Ausgangsstands, einschließlich fortbestehender historischer
Tabellen. Die drei Tabellen der neutralen Ergänzung stehen im Zielstand. Die sonstigen Deklarationen sind identisch.

Setzen Sie `OPENIAM_STAND_CAUSE_UPGRADE_REVISION`, `OPENIAM_STAND_CAUSE_SOURCE_JDBC_URL` und
`OPENIAM_STAND_CAUSE_TARGET_JDBC_URL` für getrennte Prüfbestände auf dem jeweiligen Schemastand. Wählen Sie über
`OPENIAM_STAND_CAUSE_UPGRADE_PROFILE` die gebundene Referenztypregistrierung (`legacy`, `registry` oder `modell`).
`make stand-cause-upgrade-plan` erzeugt die neutrale Ergänzung mit dem Generator, prüft beide physischen Kataloge und
bindet Revision, Snapshot, Layoutinventur, Schemadateien, Kataloge und DDL in `upgrade.properties`.

Setzen Sie `OPENIAM_STAND_CAUSE_UPGRADE_JDBC_URL` für die angehaltene Ausgangsdatenbank. Führen Sie `make
stand-cause-upgrade` mit derselben Planablage und demselben Einrichtungsprofil aus. Der Lauf erzeugt das neutrale DDL
erneut und vergleicht es mit dem gebundenen Plan. Katalogprüfung, DDL, alle Einrichtungsstände und die Mandanten-
Audits liegen in einer Installationstransaktion. Jeder Mandant mit einer neuen Objektkennzeichnung erhält ein
`CAUSES_UNKNOWN`-Audit. Der bestätigte Abschluss ist ein installationsbezogener Datensatz. Der Lauf nennt die Zahl
der neu kennzeichnenden Mandanten, bei programmgesteuerter Bindung eines Telemetrieports zählt
`blf.causes.unknown` nach Commit je Mandant einmal.

Beim Aufruf desselben gebundenen abgeschlossenen Upgrades entsteht keine weitere Einrichtung. Ein Ziellayout ohne
passenden Abschlussbeleg und abweichende Kataloge erfordern die Klärung des
Bereitstellungsstands vor dem Start der neuen Schreiber.
Bei fehlender Commitbestätigung führen Sie denselben gebundenen Plan erneut unter Wartungsbedingungen aus.

## Bestätigungsfelder vorhandener Urheberträger

Bei einer Installation mit `blf_stand_cause` ohne `confirmed_from` und `confirmed_by` halten Sie vor dem
Versionswechsel alle Schreiber an und sichern die Datenbank. Schließen Sie eine angefangene Einrichtung mit
dem dafür gebundenen Plan und der bisherigen Version ab. Das aktuelle Erstinstallationsschema und die aktuelle
Einrichtung der Urheberträger enthalten beide Felder bereits.

Setzen Sie `OPENIAM_STAND_CAUSE_CONFIRMATION_UPGRADE_JDBC_URL` für die angehaltene Datenbank. Führen Sie
`make stand-cause-confirmation-upgrade` aus. Der Lauf erzeugt das Änderungsskript aus dem neutralen Schema
und ergänzt beide leeren Textfelder unter exklusiver Tabellensperre in einer Transaktion. Vorhandene Mengen
einschließlich `unknown` bleiben erhalten. Bei verlorener Commitbestätigung wiederholen Sie denselben Aufruf.
Eine Wiederholung prüft die Felder und lässt Bestätigungen bestehen. Bei einem abweichenden Format oder nur
einem der beiden Felder bricht der Lauf ab. Klären Sie den tatsächlichen Katalogstand vor dem Start der neuen
Schreiber.

## Bestandskatalog der installierten Tabellen

Was der Katalog belegt und wann Sie ihn übernehmen, steht im Leitfaden zum Restore:
[Tabellen übernehmen](../user/betrieb-restore.md#installierte-objekt--und-relationstabellen-übernehmen).

**Neue Installation:** Bei einer frischen Ableitung des Referenzschemas entstehen `replay-layouts.manifest` für die
Sicherungsunterlagen und zwei SQL-Dateien. Führen Sie `replay-locks.sql`, das erzeugte DDL und `replay-layouts.sql`
in dieser Reihenfolge in einer Transaktion aus. Bei Belegung bricht bereits der erste Schritt ab. Archivieren Sie die
Manifestdatei mit der eindeutigen Versions- und Sicherungszuordnung in den Installationsunterlagen.

**Ältere Sicherung ohne Katalog:** Beenden Sie alle Schreiber und verhindern Sie Neustarts bis zum Abschluss der
Bereitstellung. Übergeben Sie dem Migrationsprozess:

| Variable | Inhalt |
|---|---|
| `OPENIAM_REPLAY_CATALOG_JDBC_URL` | die PostgreSQL-Verbindung |
| `OPENIAM_BACKUP_LAYOUT_MANIFEST` | das Sicherungsinventar |
| `OPENIAM_MIGRATION_LAYOUT_MANIFEST` | die zur Übernahme vorgesehenen Layouts, in einer eigenen Datei |

`make replay-catalog-upgrade` vergleicht beide Dateien, sperrt die benannten Tabellen und installiert und befüllt den
Katalog in einer Transaktion. Bei einer Abweichung bleibt der alte Bestand erhalten.

## Nachweis der Modultabellen

Was der Nachweis belegt, steht im Leitfaden zum Restore:
[Nachweis der Modultabellen](../user/betrieb-restore.md#nachweis-der-modultabellen-einrichten-und-fortschreiben).
Die Zuordnung einer Komposition mit Typregistratur liefert `Referenzschema.moduleInventory` mit denselben
`typeArtifacts` wie in der Komposition.

**Neue Installation:** Die Ableitung des Modellprofils schreibt `module-tables.manifest` für die Installationsunterlagen
und nimmt den Nachweis in `replay-layouts.sql` auf. Der Aufbau ohne Typregistratur führt Rollen und Konten ohne Modul;
für ihn entsteht kein Nachweis, und das Austragen endet dort mit `IN_USE`.

**Vorhandener Bestand:** Beenden Sie alle Schreiber und sichern Sie die Datenbank. Der Bestandskatalog ist eingerichtet.
Übergeben Sie dem Migrationsprozess:

| Variable | Inhalt |
|---|---|
| `OPENIAM_MODULE_ORIGIN_JDBC_URL` | die PostgreSQL-Verbindung |
| `OPENIAM_BACKUP_MODULE_MANIFEST` | die Zuordnung aus den Unterlagen des Ausgangsstands |
| `OPENIAM_MIGRATION_MODULE_MANIFEST` | die zu übernehmende Zuordnung, in einer eigenen Datei |

`make module-origin-upgrade` vergleicht beide Dateien, prüft sie gegen die vorhandenen Tabellen und richtet den Nachweis
in einer Transaktion ein. Bei einer Abweichung bleibt der Bestand unverändert.

**Schemapaar mit Nachweis:** Ein Paar dieser Anleitung, das eine Modultabelle anlegt oder entfernt, spielen Sie bei
bestehendem Nachweis mit `make module-origin-migrate` ein. Es braucht dieselben Variablen, `BACKUP` mit der Zuordnung
vor und `MIGRATION` mit der nach dem Paar, dazu in `OPENIAM_MODULE_MIGRATION_DDL` das Vorwärtsskript ohne eigene
Transaktionsanweisungen. Schema und Nachweis entstehen in einer Transaktion. Ohne Nachweis läuft allein das Skript, und
der Lauf meldet das. Ändert ein Paar nur Spalten, bleibt der Nachweis gültig.

Meldet ein Lauf, dass das Skript die Transaktion beendet, können Tabellen ohne Nachweis bestehen. Folgen Sie der
[Anleitung zum Nachweis](../user/betrieb-restore.md#nachweis-der-modultabellen-einrichten-und-fortschreiben): Sicherung
wiederherstellen, Transaktionsanweisungen entfernen, Lauf wiederholen.

`make process-activation-upgrade` und `make value-form-upgrade` schreiben einen bestehenden Nachweis selbst fort. Einen
fehlenden legen sie nicht an; ein widersprüchlicher bricht den Lauf ohne Wirkung ab.
