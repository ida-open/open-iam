# Slice slice-260: Löschprotokoll und Vermerke in der PostgreSQL-Ablage

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-003-persistenz](../wave-003-persistenz.md).

**Bezug:**
[LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung),
[ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md),
[ADR-0052](../../adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md).

**Berührte Spec-Stellen:** `SPEC-411` · `SPEC-362` · `SPEC-052` · `SPEC-095` · `SPEC-187` · `SPEC-267` ·
`SPEC-282` · `SPEC-416` · `SPEC-417` · `SPEC-470`.

**Verantwortlich:** Codex (Zweig slice-260).

**Autor:** Codex. **Datum:** 2026-12-08.

---

## 1. Ziel und Abgrenzung

**Ziel:** Die PostgreSQL-Ablage speichert Löschprotokoll und dauerhafte Vermerke außerhalb der primären
Datenhaltung. Die Datenbankfälle prüfen Idempotenz, Byteordnung über Seitengrenzen und den erneuten Zugriff
auf festgeschriebene Löschprotokolleinträge und Vermerke nach Neustart der Ablageinstanz.

[slice-168](../open/slice-168-szenarien-der-rueckfuehrung-und-der-laeufe-mit-dem-kern.md) prüft den physischen Zustand
`EXPIRED` von `ReidentificationGrant` in der primären PostgreSQL-Datenhaltung für `PSEUDO-E2E-006.24`.
Der Nachweis bindet [SPEC-239 Nr. 3 g) und 4](../../../../spec/specification.md#spec-239--rückführung) und
[SPEC-441 Nr. 6](../../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler).

Der führende Restore- und Freigabeablauf liegt bei seinen Aufrufern. Der Adapter liefert dafür die persistente
Ablage.

## 2. Definition of Done

- [x] Beide Ports speichern erfolgreich erst nach Commit. Die Datenbankfälle belegen Wiederholung, leere
      Objektkennung, Byteordnung und Mandantengrenze über Seiten sowie erneutes Lesen nach Ablage-Neustart.
- [x] Der Adapter veröffentlicht das kanonische Ablage-Schema 1.0. Der separate Schema-Eigentümer wendet es an.
      PostgreSQL-Gegenproben belegen die getrennten Rechte der Schreib- und Bereinigungsrolle.
- [x] Die zweite digestgepinnte PostgreSQL-Instanz ist im Datenbank-Durchstich über das wirksame TLS-Profil
      `archive` erreichbar. Der TLS-Fall umfasst Hostname, Vertrauenspfad, Sperrstatus und die Transport-Ablehnung.
- [x] `make gates` und die vorgesehenen Datenbank-Durchstiche sind grün.
- [x] Unabhängiger Review und Verifikation sind belegt.
- [x] Closure-Notiz, Lerneintrag und die Ausgänge der Risiken liegen vor.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-archive-postgresql` | neu | Beide Ablageports, Rollenauflösung, TLS-Verbindung und Veröffentlichung des Schemas |
| Ablage-Vertragsfälle und Datenbank-Durchstich | update | Rollen, Ordnung, Ausfall und dauerhafte Commit-Wirkung |
| `referenzanwendung/compose-archive.yaml`, Durchstichskript | neu / update | Zweites PostgreSQL mit eigenem Volume, Eigentümer und TLS |
| `blf-testing`, Keycloak-Unit-Tests | update | Gemeinsame Test-PKI über eine reine Testabhängigkeit von Keycloak |
| `harness/README.md` | update | Bindung des Datenbank-Durchstichs |

Die Ablageverbindung löst das jeweilige Rollen-Secret bei Verbindungsaufbau über `SecretProvider` auf.
Die Schreibrolle darf beide Tabellen lesen und ergänzen. Die Bereinigungsrolle darf Vermerke lesen und löschen.
Der Eigentümer richtet Schema und Rechte ein. Der Adapter prüft beim Start das Fehlen von `blf_tenant`
in der Ablagedatenbank und die Lesbarkeit seiner beiden Tabellen. Er prüft dies mit der Schreibrolle.
Der Verbindungsaufbau bindet `verify-full` und die Socket-Fabrik des effektiven Profils `archive`.
Der eigenständige Adapter verwendet das TLS-Standardprofil mit REQUIRE und CA-Vertrauensankern.
Abweichungen sind Sache der gemeinsamen Initialisierung mit Installationsbezug, Audit und `tlsDeviations`
nach SPEC-267 Nr. 11. Die PostgreSQL-Fälle prüfen auch direkt im Trust Store eingetragene Serverblätter
auf Mindestschlüssellänge und verfügbaren Rückrufstatus.
Die Datumsfelder bleiben `datetime` mit Zeitzone. PostgreSQL hält sechs Nachkommastellen; der additive
Nanosekundenrest ergänzt den logischen `Instant` wie beim `CommandStore` aus
[slice-256](../done/slice-256-commandstore-in-postgresql.md). Der spezifizierte Index auf Mandant, `deleted_at`
und Schlüssel bleibt erhalten. Abfrage und Cursor vergleichen den Rest zwischen `deleted_at` und `entry_key`,
sodass `since` und Zeitreihenfolge innerhalb einer Mikrosekunde dieselbe Grenze haben.
Der Durchstich prüft die TLS-Namens- und Vertrauensbindung sowie Zertifikatswiderruf mit synthetischer Test-PKI.
Die Test-PKI gehört zum Testkit, weil Keycloak-Unit-Tests und Referenz-Durchstich in getrennten Gradle-Projekten liegen.

## 4. Trigger

**Start** (`next` → `in-progress`): Die Welle ist eröffnet und ein Beleg der vorgelagerten Umgebungsprobe
auf dem vorgesehenen Hauptzweigstand liegt vor. Die separate, digestgepinnt ausführbare PostgreSQL-Instanz
mit eigenem Volume ist über TLS mit Hostnamenprüfung, Test-PKI und getrennten Rollen erreichbar.

Die Umgebungsprobe nutzt einen Wegwerfklon, eine temporäre Compose-Überlagerung und temporäre Schemaobjekte.
Sie belegt erfolgreiche TLS-Verbindung, eine TLS-Ablehnung und die erlaubten und verweigerten SQL-Operationen
der beiden Laufzeitrollen. Die Probe ändert keine getrackten Dateien. Die dauerhafte Bindung des Durchstichs
und die Lieferfälle folgen nach dem Claim in diesem Slice.

Die Vorprobe auf `67a89ba3` beobachtet beide Datenbankcluster, TLS, Rollenrechte und erneutes Lesen
nach Archiv-Neustart. [Umgebungsbeleg](../../../reviews/2026-12-08-slice-260-umgebungsprobe.md)

- `in-progress` → `next`: Eine Port-Änderung oder eine unabhängig lieferbare Schemaänderung wird separat geplant.
- `in-progress` → `open`: Ein benötigter Vertrag des produktiven Speichers ist ungeklärt.

## 5. Closure-Trigger

Der produktive Fall, seine Gegenprobe und die unabhängige Verifikation liegen vor.

## 6. Risiken und offene Punkte

- Die Sortierung des Servers hängt an der Locale. Eine Gegenprobe über Seiten unterscheidet Zeichen- und
  Byteordnung. **Ausgang:** entfallen.
  Die NFC-Gegenprobe liefert eine andere erste Seite für zwei verschiedene Bytefolgen.

## 7. Closure-Notiz

- **Was hat funktioniert:** Beide Ablageports schreiben erst mit Commit dauerhaft. Die separate PostgreSQL-Instanz
  hält Vermerke und Löschprotokoll nach Neustart. UTC-Zeiten und UTF-8-Reihenfolge bleiben über Cursorgrenzen exakt.
- **Was ging anders als geplant:** Die Nachschau verschärfte den Vertrauenspfad für Serverzertifikate. Der
  Rollenfall benennt seine SQL-Prüfung getrennt von Rotation und erneuter Verbindung.
- **Steering-Loop-Eintrag:** Ein Neustartbeleg liest den Zustand über eine neu bestimmte Adresse. Die Rollenorakel
  beobachten direkte PostgreSQL-Operationen und die Wirkung aus Sicht des Ports.
- **Beobachtungs-Register:** BEO-ALL/szenario-der-nachweisliste-ohne-fall und BEO-ALL/tragende-stelle-ohne-fall
  gesichtet.
- **Folge-Slices:** Der Freigabe- und Restorepfad bleibt bei den im Slice verankerten Aufrufern.
- **Belege auf `main` (`0a4512ef`):** `make gates` und die drei Durchstiche.
  Der PostgreSQL-Lauf enthält 134 bestandene Fälle.
  [Unabhängige Nachschau](../../../reviews/2026-12-08-slice-260-r3.md) ·
  [Verifikation](../../../reviews/2026-12-08-wave-003-ablage-tresor-verifikation.md).

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*`, Default des Repos.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/szenario-der-nachweisliste-ohne-fall` und
`BEO-ALL/tragende-stelle-ohne-fall` tragen den Abgleich und die Gegenproben.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
