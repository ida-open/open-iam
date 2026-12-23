# Review-Report: slice-061, Einrichtungsstufe — 2026-12-21

**Review-Art:** Code, gezielte Nachschau der Basisstufe und unabhängiger Teilstufenreview der Einrichtung.

**Gegenstand:** slice-061, Diff `0e8efbbd9..22af0ddf3`, eingefrorene Lesekopie des Commitstands.

**Skill:** `.harness/skills/reviewer.md` @ 12 · **Modell:** Codex · **Datum:** 2026-12-21

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext**

- slice-061, §1–3 mit Planpräzisierung R2 und der konkretisierten Einrichtungs- und Wiederkehrregel;
  Einrichtungs-Auslegung des Architects vom 2026-12-21 und Teilstufenreview der Basisträger vom
  2026-12-21 (F-1 bis F-3).
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-QA-03](../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz),
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation),
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) und
  [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit).
- Accepted [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md),
  [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md),
  [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md),
  [ADR-0072](../plan/adr/0072-entscheiden-und-wirken-in-einer-transaktion.md); SPEC-402 Nr. 1, 7 h) und j), SPEC-441
  Nr. 2,
  Nr. 4 g), Nr. 9; SPEC-256 Nr. 1, Nr. 2 b) und c), SPEC-123, SPEC-222 Nr. 1, SPEC-301 Nr. 5;
  SPEC-406, SPEC-455 Nr. 2, 4 und 5; SPEC-304 Nr. 1; ARC-004 und ARC-086.
- `AGENTS.md`, `harness/README.md`, `harness/conventions.md`, `v7.0.0` · `regelwerk/modul-10-review-harness.md`.
- Suchabgleich in der Spezifikation und dem Basis-/Einrichtungsdiff über `StandCauseStore`, `recordSetup`,
  `CAUSES_UNKNOWN`, `blf.causes.unknown`, `PERS-CT-18`, `ISO-03`, `SPEC-256`, `SPEC-402`, `SPEC-441`, `SPEC-455`,
  `replaySubjectCatalog`, `DELETED`, `PostgresStandCauseUpgrade`, `StandCauseUpgradePlan`, `LEGACY_OBJECT_TYPES`.

Der Reviewer hat die gelieferten regulären Implementierungen und Testorakel statisch gelesen. Die erneuten Läufe
`make test`, `make contract-test`, `make integration-test`, die DDL-Prüfung sowie SOLID- und Dokumentationsprüfungen
stammen aus dem Implementer-Kontext. Eigene Tests wurden in dieser Nachschau nicht gestartet. Der noch laufende
Objekt-/Relationsschreibvertrag, die übrigen PERS-CT-29-Basisfälle, Zuweisung und die fachliche Entfernerbindung
bleiben Gegenstand des laufenden Slice-Baus. Die Positionsbindung R2 (vorgesehene ADR-Nummer 0150) war im
geprüften Stand noch ein Entwurf.

## Nachschau der Basisstufe

| Befund | Ausgang | Beleg |
|---|---|---|
| F-1, PERS-CT-18 | geschlossen | `scopeIsChecked` richtet den zuvor uneingerichteten B im zulässigen Installationsgeltungsraum ein. Der Fall beobachtet die OPERATION-Ersatzmenge eines neuen Mitglieds und danach die Vereinigung und die Erasure. |
| F-2, ISO-03 | geschlossen | `writesStayInTenant` legt zunächst den B-Träger an, beobachtet die eigene Ersatzmenge in A und danach beide festgeschriebenen, getrennten Mengen. Erasure in A erhält den B-Träger. |
| F-3, Zeilenlänge | geschlossen | Die Bestandsseitenabfrage in `PostgresStandCauseStore.recordSetupMarked` ist über mehrere Zeilen aufgeteilt. |

## Findings der Einrichtungsstufe

Die folgenden Befunde verwenden das Output-Schema des Reviewer-Skills, `v7.0.0` ·
`regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| E-1 | HIGH | Das dokumentierte Standardprofil `legacy` bindet eine unvollständige Typmenge: Der Filter über `Basiskomposition.registry()` lässt allein `identity` übrig, obwohl der produktive Legacy-Bestand auch `role` und `account` führt. Die dort bestehenden Objekte erhalten keine Einrichtungsträger; ein Mandant mit ausschließlich solchen Objekten erhält auch keine geschuldete Zählung und kein Einrichtungs-Audit, obwohl der Abschlussbeleg geschrieben wird. | SPEC-402 Nr. 7 j), SPEC-441 Nr. 4 g) (1); slice-061 §3; [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) | `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/Referenzschema.kt` · `"legacy" -> StandCauseUpgradeProfile`; `Basiskomposition.registry()` · `listOf(IdentityTypeModule(), ReferenceIdentityTypes)`; `referenzanwendung/src/main/resources/schema/durchstich.sql` · `CREATE TABLE IF NOT EXISTS obj_role`, `CREATE TABLE IF NOT EXISTS obj_account` | ja, regulärer Legacy-Altbestand im Einrichtungsdurchstich mit Typen und beobachtetem Audit/Einrichtungsstand | Unvollständig gebundene Soll-Typenmenge bei Bestandsupgrade |
| E-2 | MEDIUM | Die Wiederkehr prüft bei vorhandenem Abschlussdatensatz allein dessen gebundene Revision und Digests. Die im Plan ausdrücklich zugesagte Abweisung eines unvollständigen Ziellayouts fehlt für einen unvollständig wiederhergestellten Bestand mit passendem Abschlussbeleg; der Lauf meldet in diesem Fall bereits erfolgte Einrichtung, ohne die fortbestehenden verpflichtenden Trägertabellen zu prüfen. | SPEC-256 Nr. 2 b); slice-061 §3, Einrichtungs- und Wiederkehrregel | `blf/adapters/driven/blf-persistence-postgresql/src/main/kotlin/io/github/pt9912/openiam/blf/persistence/postgresql/PostgresStandCauseUpgrade.kt` · `if (COMPLETION in tables)` | ja, regulärer Katalog-/Restore-Randfall im Einrichtungs-Integrationstest | Unvollständige Katalogprüfung bei abgeschlossener Migration |
| E-3 | MEDIUM | Das KDoc der öffentlich aufrufbaren `install`-Funktion nennt eine Rückgabe `false` beim gebundenen Abschluss. Die Funktion gibt einen ganzzahligen Mandantenzähler zurück, bei Wiederkehr `0`. | AGENTS.md §3.7, Reviewer-Skill | `blf/adapters/driven/blf-persistence-postgresql/src/main/kotlin/io/github/pt9912/openiam/blf/persistence/postgresql/PostgresStandCauseUpgrade.kt` · `Liefert` / `beim gebundenen Abschluss` | nein, statisch belegt | Kommentar sagt anderes als der Code |

**E-1, Abgleich der tatsächlichen Produktbindung:** Die verwendete Registry des Legacy-Profils enthält die Typen
`identity` und `org_unit`; `ReferenceIdentityTypes` ergänzt `identity`. `Basiskomposition` verwendet in Legacy dagegen
`PostgresObjectStore`, das auch die realen `obj_role`- und `obj_account`-Tabellen bedient. `legacyInventory()` nennt
alle drei Objektarten und die Legacy-Relationsarten. `PostgresStandCauseUpgrade.prepare` verlangt lediglich, dass die
gebundenen Snapshot-Typen im Inventar enthalten sind. Der tatsächlich an `StandCauseUpgrade.install` übergebene
Snapshot ist daher unvollständig für das ausgewählte Profil. Die genaue Mitglieder- und Relationsmenge muss
ebenfalls zum eingerichteten Legacy-Stand passen. Der neue Durchstich verwendet das Profil `modell`; der weitere PG-
Integrationsfall verwendet die eigenen registrierten Vertragsfalltypen. Beide erfassen den fehlerhaften Legacy-
Profilaufbau bislang nicht. Der Befund betrifft die normale dokumentierte Verwendung des externen Werkzeugs.

**E-2, Umfang der Wiederkehr:** Die Einrichtung erkennt einen gültig abgeschlossenen Upgrade-Auftrag dauerhaft. Neu
entstandene Typen und Mandanten sind nach SPEC-402 Nr. 7 j) ausdrücklich zulässig. Die Abweisung unvollständiger
Ziellayouts kann deshalb die zur Einrichtung gehörenden fortbestehenden Träger und ihre Katalogbindung prüfen, ohne
pauschal eine Gleichheit des gesamten aktuellen Katalogs mit dem historischen Zielstand als Voraussetzung zu fordern.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `StandCauseUpgradePlan`, Bindung der neutralen Dateien | geprüft, ohne Befund: Ausgangs- und Ziel-YAML, Erweiterung, Revision, DDL, Layoutinventur, Snapshot und physische Katalogdigests werden gemeinsam gebunden. Die Erweiterung stimmt mit der vom Adapter aus seinen Ressourcen abgeleiteten neutralen Ergänzung überein. |
| `PostgresCatalogDigest`, Wiederverwendung des bestehenden Kataloglesers | geprüft, ohne Befund: bestehende Digest-Bildung über Tabellen, Spalten, Constraints und Indizes ist ausgegliedert; Registry-Text-Upgrade nutzt diese weiterhin. Katalogvergleich für neue Einrichtungsinstallation läuft nach exklusivem Zugang und vor der Ausführung, Zielprüfung nach DDL und vor Abschluss. |
| Einrichtungs-Transaktion | geprüft, ohne Befund: eine reguläre PostgresUnitOfWork im INSTALLATION-Geltungsraum, transaktionsgebundene Einrichtersperre, exklusiver Zugriff auf Ausgangstabellen, eingebundene Stand- und Auditspeicher und atomare Aufnahme des Abschlussbelegs. An der Wiederkehr verbleibt E-2. |
| `JdbcStandCauses` und `PostgresStandCauseStore` | geprüft, ohne Befund: das Einrichten zählt tatsächlich neu geschriebene `$id`-Träger, stellt sie und den Typ-Einrichtungsstand gemeinsam fest und lässt einen bereits vorhandenen Einrichtungsstand unverändert. Kein gesonderter Pfad zur fachlichen Kennzeichnung. |
| `StandCauseUpgrade`, Audit und Zählung | geprüft, ohne Befund: pro Mandant mindestens eine tatsächliche neue Kennzeichnung führt zu einem einzigen `CAUSES_UNKNOWN`-Audit mit Mandantenreferenz, unabhängig von der Anzahl eingerichteter Typen. ChainedAuditWriter und PostgresAuditLog verwenden dieselbe Transaktion. Der übergebene Telemetrieport erhält nach bestätigter Rückkehr der UnitOfWork einen Zählschritt je neu kennzeichnendem Mandanten und allein das Attribut `origin`. Ohne Adapter entfällt Telemetrie gemäß SPEC-455 Nr. 5. Der Profilfehler E-1 begrenzt den tatsächlich erreichten Mandantenumfang. |
| `DELETED` und normale Wiederkehr | geprüft, ohne Befund: Mandantentombstones werden ausgenommen. Ein leerer betroffener Typ erhält seinen Einrichtungsstand ohne Audit; bei nachgewiesen abgeschlossenem Auftrag entsteht kein weiterer fachlicher Träger und keine Wiederholungszählung. |
| `StandCauseUpgradeIntegrationTest` und `StandCauseUpgradePostgresTest` | geprüft, ohne Befund für die ausgeführten Teilpfade: PostgreSQL-Vertragsfall bindet echten Ausgangs-/Zielkatalog, liest Fachwert/Version und Stand zurück, prüft spätere Mandanten und die unveränderte Schemafassung beim Abbruch. Der Durchstich bindet das reguläre externe Werkzeug an seinen Modelltyp und beobachtet Audit und gebundene Telemetrie. E-1 und E-2 liegen außerhalb der gegenwärtigen Fallumfänge. |
| `RecordErasure`, neue Schemaressource und Generatorpaare | geprüft, ohne Befund: die mandantenbezogenen beiden Trägertabellen nutzen die gemeinsame Erasure-Implementierung mit begrenzter Zahl, der installationsbezogene Abschluss hat keinen Mandantenbezug. Die Generator-, Dokumentations- und Sensoreinträge sind nachgezogen. |
| Offene fachliche Einrichtungsanteile | geprüft auf Zuordnung: `Offers` nach SPEC-402 Nr. 7 j) besitzt seinen bereits zugeordneten Träger in 561. Der spätere vollständige IAM-Einrichtungsweg muss diese Pflicht samt Bindung des Abschlusses tragen. Die 061-Einrichtungsstufe wird als BLF-Teil geführt. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 2 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Unvollständig gebundene Soll-Typenmenge bei Bestandsupgrade · Unvollständige
Katalogprüfung bei abgeschlossener Migration · Kommentar sagt anderes als der Code.

## Verdikt

**Merge-blockierend:** ja, E-1 und E-2 verlangen fachliche Nachführung im selben Slice; E-3 gehört zur selben
Korrektur. Alle drei Befunde wurden dem Implementer während seines laufenden Baus übergeben. Die weiteren regulären
Objekt-, Relations- und Erasure-Wege können unabhängig davon fertiggestellt werden. Die Nachschau der drei früheren
Basisbefunde ist geschlossen.

**Übergabe:** Der Bericht bleibt Teilstufenbeleg am festen Entwicklungsstand. Die finale vollständige Änderung
unterliegt dem vorgesehenen unabhängigen Review und der Verifikation auf dem integrierten Stand.
