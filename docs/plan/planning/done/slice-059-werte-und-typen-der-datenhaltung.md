# Slice slice-059: Werte und Typen der Datenhaltung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-003-persistenz](../wave-003-persistenz.md).

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung);
[ADR-0028](../../adr/0028-persistenzschema-ableitung-der-schemadatei.md),
[ADR-0034](../../adr/0034-migrationsschritt-generator-d-migrate.md),
[ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md),
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md),
[ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md),
[ADR-0096](../../adr/0096-sql-ausdruecke-allein-im-postgresql-adapter.md).

**Berührte Spec-Stellen:** `SPEC-042` · `SPEC-124` · `SPEC-268` · `SPEC-402` · `SPEC-441` · `SPEC-446` ·
`SPEC-451` · `SPEC-454` · `SPEC-470`

**Verantwortlich:** Codex (Zweig slice-059).

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der PostgreSQL-`RecordStore` hält einen vollständigen Sperrschlüssel auch vor Anlage einer Zeile.
Die gelieferten Persistenzwerte folgen `SPEC-470` Nr. 4. Die Referenzwege bewahren die Korrelationskennung
buchstabengenau bis 128 Zeichen. Prozesszeitpunkte und Prozesskennungen liegen in ihren fachlichen SQL-Typen.

Löst [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-2, R-7 und R-17 auf.

- Die Schemaableitung und die Registrierung der Ressourcen trägt `slice-053`. Hier werden deklarierte Spaltentypen
  und die vorhandenen Schreib- und Leseroutinen gemeinsam umgestellt.
- Schlüssel und Aufbewahrung des `CommandStore` trägt `slice-256` . Mandantensatz und Sperrhistorie trägt
  `slice-262` .
  Ihre PostgreSQL-Fälle halten die bereits gelieferten Verträge.
- Die produktiven Ergänzungen am Prozesszustand und der Prozessschritt tragen `slice-057` und Wave 004.
  Die Prozessspalten des vorhandenen Wegs werden hier typisiert. Der vorhandene Abfrage- und Seitenvertrag gilt
  weiter.
- Die IAM-Fachpfade in Wave 005 tragen `valid_to` und Zeitindizes für Zuweisung (SPEC-309 und SPEC-316),
  die Datierungsspalten und ihre fünf Indizes (SPEC-341 Nr. 5), `grant_key` (SPEC-366 Nr. 5) sowie
  `stable_id`, `trace_context`, `activation_pending` und das fachliche Entfernen von `desired` (SPEC-451).
  Hier zählen vorhandene Spalten, etwa Auftragszeiten und JSON-Payloads sowie vorhandene Korrelationskennungen.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] `PERS-CT-09` belegt am produktiven `RecordStore` die Sperre fehlender Schlüssel, den Vorrang für wartendes
      `EXCLUSIVE` und den sofortigen Wiederaufruf des geteilten Halters bei `get` und `find`. Gegenfälle belegen
      getrennte Mandanten, Installationsbereich, Tabellen, Schlüsselbestandteile und `TEXT` - gegenüber `UUID`
      -Werten.
- [x] PostgreSQL hält alle acht Wertarten aus `SPEC-470` Nr. 4. Der SQL-Fall beobachtet Spaltentyp, Rücklesewert,
      fehlenden Wert und die typgerechten Vergleiche in Schlüssel, CAS und Abfrage. Er weist einen falschen
      Port-Werttyp als Programmfehler aus. Die Migration liest vorhandene Werte nach der Umstellung gleichwertig.
- [x] Im Prozessdurchstich belegen der native UUID- und UTC-Zeitwert, der JSON-Prozessstand und der fällige
      Arbeitsindex Anlage und Fortsetzung einer Instanz. Korrelationsspalten halten 128 Zeichen und ursprüngliche
      Schreibweise in beiden Auditketten, Instanz und Provisionierungsauftrag. `PERS-CT-14` belegt die Trennung
      zweier Textschreibweisen. Die vorgesehenen Referenzdurchstiche sind grün.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder
  eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-api`, Attributpfade und Testdoubles | update | Persistenzwertformen und bestehende Attributtypgrenzen |
| PostgreSQL-`RecordStore` | update | Typgerechte SQL-Bindung und transaktionsgebundene Sperren |
| `blf-process`, vorhandene IAM-Wege, Schemadateien und Referenz-SQL | update | Typisierte Schreiber und Bestandsmigration |
| PostgreSQL-Durchstich und Sensorbindung | update | Schlüsselwartefolge, SQL-Rohwerte und weiterhin ausführbarer Arbeitsweg |

**Sperren.** `get`, `find` und Primärschlüssel-Schreiber koordinieren sich über denselben transaktionsgebundenen
Schlüssel. Der Schlüssel bindet den RecordStore-Namensraum, die Tabelle, den Installations- oder Mandantenbereich
und jeden typisierten Primärschlüsselwert in Spaltenreihenfolge. Seine Kodierung trennt Komponenten eindeutig.
`TEXT` behält Groß- und Kleinschreibung. `UUID`, numerisch gleichwertiges `DECIMAL` und gleichwertige
Zeitpunkte und JSON-Werte verwenden ihre SQL-Vergleichssemantik. Falsche Schlüsseltypen werden vor der Sperre
abgewiesen. Die Sperre wird vor Zugriff und Schlüsselschreiben angefordert, bei `find` in Abfragereihenfolge
für die gelieferte Seite. Die Zusatzabfrage für `next` bleibt sperrfrei.

Die Gegenprobe beobachtet wartende Datenbanksitzungen über `pg_locks` oder `pg_blocking_pids`. Auf eine gehaltene
geteilte Sperre folgt ein nachweislich wartendes `EXCLUSIVE`. Der Halter erhält erneut `SHARED` und beendet
mit noch wartendem `EXCLUSIVE`. Eine neu geteilte Anfrage wartet bis diese exklusive Transaktion endet.
Ein fehlender Schlüssel belegt die Konkurrenz vor Anlage und Freigabe bei Commit und Rollback.

**Werte und Bestand.** `TEXT`, `BIGINTEGER` und `BOOLEAN` behalten ihren Port-Vertrag. `DECIMAL`, `DATE`,
`DATETIME`, `UUID` und `JSON` erhalten explizite additive Persistenzwertformen. Die Attributtypen aus
Typ-Snapshots behalten ihre Bedeutung. Die Abbildung unterscheidet SQL-NULL vom JSON-Wert `null` und vergleicht
`jsonb` als Wert. `DATETIME` bleibt ein UTC-Zeitpunkt mit Mikrosekunden. Exakt zu erhaltende JSON-Dokumentbytes
und Base64url-Bytefolgen behalten `TEXT` gemäß SPEC-470 Nr. 4.

Schemaressource, SQL und laufender Aufrufer wechseln gemeinsam. Die Bestandsprobe startet mit den bisherigen
Spaltentypen und prüft nach Migration negative und positive Epoch-Millisekunden, ISO-Zeit, UUID, JSON und SQL-NULL.
Der Migrationsschritt prüft vorab Länge, Konvertierbarkeit und mögliche Schlüsselkollisionen. Ungültige
Bestandswerte
brechen die Migration atomar ab. Der in
[ADR-0034](../../adr/0034-migrationsschritt-generator-d-migrate.md) beschriebene Konvertierungsweg verwendet
bei Typwechseln `USING`. Der PostgreSQL-Adapter trägt die dialektspezifische Konvertierung. Der gepinnte
[Overlay-Resolver von d-migrate 1.17.0](https://github.com/pt9912/d-migrate/blob/v1.17.0/adapters/driven/driver-postgresql/src/main/kotlin/dev/dmigrate/driver/postgresql/PostgresUsingOverlayResolver.kt)
beschränkt Ausdrücke auf Bezeichner wie `CAST` und `TIMESTAMP`. Die für exakte Epoch-Millisekunden nötigen
`INTERVAL`- und UTC-Ausdrücke fehlen. Der Adapter liefert dafür `postgresql-record-types.sql` als atomaren
Vorschritt vor dem d-migrate-Abgleich mit dem neutralen Zielschema. Der Vorschritt übernimmt Prozesskennungen,
den Prozessmandanten, Prozess- und IAM-Zeitwerte, die strukturierten JSON-Spalten und die vier Korrelationsspalten.
Er sperrt die betroffenen Tabellen bis zum Ende und weist Überlänge, ungültige Casts und normalisierte
Schlüsselduplikate ab.

**Prozess und Korrelation.** `instance_id`, `trigger_event_id` und `subject_id` sind UUID. Die vorhandenen Felder
`trigger_occurred_at`, `next_run_at` und `lease_until` sind UTC-Zeitpunkte. `results` ist JSONB.
`causes` behält in Prozessinstanz und Provisionierungsauftrag seinen kanonischen JSON-Text einschließlich
maskiertem U+0000 in Urheberkennungen. `desired` und `verification` halten die kanonischen Dokumente mit den
freien Zeichenfolgen aus der Zielzuordnung einschließlich maskiertem U+0000. Der Rücklesefall für
`verification.externalId` belegt das verschachtelte Dokument. Die separate skalare Spalte `external_id` behält
ihren Vertrag. `subject_person_ids` bleibt ein JSON-Wert.
Die Typumstellung erhält die bestehende Auswahl und Fencing-Prüfung. Das Rohwert-Orakel vergleicht UTC und
Mikrosekunden, gleiche UUIDs aus zwei Schreibweisen und die Reihenfolge von JSON-Arrays. SPEC-268 formatiert
Zeitstempel an der vorgesehenen Ausgabegrenze auf Millisekunden. Korrelationskennungen sind SQL-`varchar(128)`
gemäß Schema-`text` mit `max_length: 128`. Der Datenspeicher akzeptiert bereits vergebene Kennungen unabhängig
vom aktuellen Konfigurationsmodus. Der Eingangsvertrag aus SPEC-042 h) bleibt an der Driving-Grenze.

Der Ist-Stand hat Zeilensperren, die für einen fehlenden Schlüssel keine Wirkung haben. Der RecordStore
verwendet für Leser und Schreiber zuerst denselben transaktionsgebundenen Schlüssel. Eine gesperrte Suche
vergleicht ihre Seitenschlüssel nach der Wartezeit erneut. Ein Savepoint gibt die seit der Auswahl erworbenen
Sperren frei, wenn sich die Seite geändert hat. Wiederholte Änderungen enden im Konfliktbudget der Operation.

Der gemeinsame Record-Obertyp `RecordValue` trägt `TypedValue` und die fünf nativen Record-Varianten als
Geschwister. Die erschöpfenden Fallunterscheidungen für Objekt- und Policy-Werte bleiben vollständig. Aufrufer
können ihre `List<TypedValue>` weiter als Schlüssel nutzen. Explizite Typen beim Lesen von `Record.fields`,
`RecordCursor.position` und `RecordQuery.equals` wechseln auf `RecordValue`. Eigene `RecordStore`-Implementierungen
stellen Schlüssel, Felder, Indexvergleiche und Cursor auf `RecordValue` um und binden die deklarierten Wertformen.
Auf der JVM ändern sich die Deskriptoren von `Bound`-Konstruktor, Wert-Getter und den davon abgeleiteten Methoden.
Gegen den früheren Stand kompilierte `Bound`-Aufrufer bauen neu. Der API-/ABI-Vergleich gegen den letzten Release
beginnt nach [ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md) ab dem ersten
Release. `make port-signaturen-schreiben` führt den Quell-Signaturstand nach.
Die Spaltenmetadaten prüfen Bindungen aller RecordStore-Zugänge vor dem Schreiben oder Vergleichen. Die SQL-Proben
prüfen Schlüsselsperren, den Wechsel der ersten Indexseite unter Konkurrenz, falsche Werttypen und den Abbruch einer
ungültigen Bestandskonvertierung. Der Katalogvergleich prüft die fünf vollständigen Tabellen vom Ausgangsschema
gegen den tatsächlich von d-migrate ergänzten Referenzaufbau.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress` ): `wave-003-persistenz` ist eröffnet und führt diesen Slice in ihrer Slice-Liste,
und
`slice-053` liegt in `done/`; beide ändern die Tabellen des Wegs.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Typumstellung setzt eine Änderung an einem
  fachlichen Objektwert oder einen über SPEC-446 und SPEC-470 hinausgehenden Port-Vertrag voraus.
- `in-progress` → `open` (blockiert — Carveout?): Die Ableitung der Schemadatei legt die Typen anders fest.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Bestehende Textwerte sind nicht verlustfrei konvertierbar. Der Vorabtest prüft auch Kollisionen durch die
  Gleichheit des neuen SQL-Typs. **Ausgang:** entfallen für konvertierbare Altdaten. UUID-Kollision, Überlänge und
  ein später JSON-Fehler rollen vollständig zurück.
- Die kanonischen Urheberdokumente benötigen den byteerhaltenden Spaltentyp `text` nach SPEC-470 Nr. 4.
  [SPEC-454 Nr. 11](../../../../spec/specification.md#spec-454--prozess-port) und
  [SPEC-451](../../../../spec/specification.md#spec-451--provisionierungsauftrag-datensatz-und-persistenz) Nr. 7
  benennen diese Speicherform ausdrücklich. Die Bestandsprobe prüft Typ, Dokument und Rücklesen über den Codec
  für Prozessinstanz und Provisionierungsauftrag. **Ausgang:** entfallen durch Abgleich der Feldregeln.
- `desired` und `verification` tragen freie Zeichenfolgen aus der Zielzuordnung. Die SQL- und Rücklesefälle prüfen
  vollständig erhaltene Strings aus Alt- und Neubestand.
  [SPEC-451](../../../../spec/specification.md#spec-451--provisionierungsauftrag-datensatz-und-persistenz) Nr. 7
  nennt für diese Dokumente `text`. **Ausgang:** entfallen durch Abgleich der Feldregel.
- Eine Sicherung hält im Code ohne Fall, der unter ihrem Bruch rot wird (`BEO-ALL/tragende-stelle-ohne-fall`) —
  **Ausgang:** entfallen. Gezielt entnommene Schlüsselsperre, Seitenprüfung, Dezimalpräzision, Epochumrechnung und
  Scope-Bindung färben ihre Fälle rot.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

- **Was hat funktioniert.** Alle acht Speicherwertarten und alle fünf migrierten Tabellen sind im echten Katalog
  geprüft. Der Adapter sperrt fehlende Schlüssel in Mandant und Installation und prüft nach dem Warten die Seite
  erneut.
- **Was ging anders als geplant.** Urheber, Sollzustand und Verifikation bleiben kanonische JSON-Dokumente in
  Textspalten. Die Testgegenproben halten U+0000 und den genauen Übergang zwischen Sekunde und Millisekunde fest.
- **Steering-Loop-Eintrag.** Seiten- und Schlüsselorakel beobachten eine blockierte Transaktion in PostgreSQL.
  Gleichheit des logischen Installationsschlüssels wird über unterschiedliche Transaktionsscopes geprüft.
- **Beobachtungs-Register.**
  [BEO-ALL/tragende-stelle-ohne-fall](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-059.md)
  trägt den zuerst fehlenden Seiten- und Installationsfall.
- **Folge-Slices.** Slice 257 bindet die Objekt- und Relationsspeicher an das Registry-Schema.
  Wave 007 trägt den Produktions-Migrationslauf und die Kompositionsparität.
- **Risiken aus §6.** Ungültige Altdaten lassen den ursprünglichen Stand bestehen. Die Gegenproben und die
  öffentliche
  Umstellungsnotiz halten die Speicher- und API-Grenzen fest.
- **Belege auf `main` (`1acc8e21`).** `make gates` und die drei Durchstiche sind grün.
  Die XML-Berichte zählen 148 PostgreSQL-Fälle, 13 Keycloak-Fälle und einen Gesamtpfad.
  [Unabhängige Nachschau](../../../reviews/2026-12-08-slice-059-r2.md) ·
  [Verifikation](../../../reviews/2026-12-08-slice-059-verifikation.md).

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` als Risiko in §6.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
