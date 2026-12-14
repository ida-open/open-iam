# Slice slice-448: Abweichungen zwischen Fällen und Festlegungen von API, Persistenz und Archiv entscheiden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md) — der Slice ändert Spezifikation und, wo die Entscheidung das Ist
ändert, Hauptcode und Double wie die übrigen Träger der Welle (etwa
[slice-446](slice-446-abweichungen-zwischen-faellen-und-festlegungen-von-blf-testing-entscheiden.md)).

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) ·
[LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Nr. 5).

**Berührte Spec-Stellen:** `SPEC-441` Nr. 2 g) und h), Nr. 4 d) · `SPEC-382` Nr. 1 h) · `SPEC-383` · `SPEC-387` Nr. 9 b)
· `SPEC-403` Nr. 3 · `SPEC-128` · `SPEC-236` g) · `SPEC-446` Nr. 3 h) und i) · `SPEC-256` Nr. 2 · `SPEC-470` Nr. 2 ·
`SPEC-532` Anm. 7 · `SPEC-402` Nr. 1 · `SPEC-204` Nr. 2 ·
`SPEC-004` i) · `SPEC-239` · `SPEC-501` · `SPEC-366` · `SPEC-123` · `SPEC-483` · `SPEC-514` · `SPEC-515` · `SPEC-530`.

**Verantwortlich:** —

**Autor:** Claude (Planner, Closure von
[slice-419](../done/slice-419-testkommentare-von-api-persistenz-und-archiv-in-tag-form-bringen.md)).
**Datum:** 2026-12-13.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Je Stelle aus der Liste unten steht danach eine Entscheidung des Architects: Die Spezifikation legt die
Reaktion fest, oder der Fall prüft nur noch, was die Stelle sagt, oder der Fall entfällt mit Entscheidung als Ziel der
Umzugsbilanz. Die Stellen sind beim Review und der Verifikation von slice-419 aufgefallen (Abweichungen 1 bis 6 des
Reviews, V-2 bis V-5 der Verifikation); dort bekam keine eine Entscheidung, weil der Slice nur Kommentare ändert. Die
KDocs der Fälle nennen das Ist („gilt so im Code“, „die Spezifikation nennt … nicht“) ohne Nummer des Trägers; die
Entscheidung löst sie auf oder ergänzt die Nummer (wave-011-testabdeckung §5, Regel 7 des Eintrags „seit slice-424“).
Es sind elf Fälle: sechs ohne Tag, fünf mit Tag. Die Nummern 9 bis 13 hat die Closure von
[slice-449](../in-progress/slice-449-bestandsfaelle-ohne-kennung-von-api-persistenz-und-archiv-taggen.md) ergänzt:
Fälle,
deren Rumpf kein Satz der Spezifikation trägt, und Ist-Anteile getaggter Fälle; die Fälle ohne Tag stehen dort in §3.

1. **Mandant des Entwurfs aus `seal`:** `PostgresAuditLogTest` „ein Entwurf eines anderen Mandanten führt zu keinem
   Ereignis-Insert“ (ohne Tag) erwartet `IllegalStateException` nach zwei ausgeführten Statements (Kopf anlegen, Kopf
   sperren). `SPEC-441` Nr. 2 g): „ein Mandant, der nicht zum `scope` passt, ist ein Fehler“; (1) „Programmfehler …
   `ScopeViolation`“, (2) „Die Prüfung geschieht vor jedem Zugriff auf die Datenhaltung, sie liest und schreibt
   nichts“, (3) ein Argument mit eigenem Mandanten. Lesart A: (3) betrifft Argumente; der Entwurf kommt aus `seal`, die
   Spezifikation schweigt, der Fall bleibt Ist ohne Tag. Lesart B: Das Ergebnis von `seal` gilt als Mandant im
   Argument; dann weichen Ausnahmetyp und Zeitpunkt der Prüfung ab.
2. **`typeId` je Art und Typ bei `TENANT` und `RECORD`:** `ResourceTest` (zwei Fälle mit Tag): `OBJECT`, `NEW`,
   `ALL_OF_TYPE` und `ANY_OF_TYPE` ohne `typeId` ergeben `IllegalArgumentException` (`SPEC-382` Nr. 1 h)); `TENANT`
   und `RECORD` mit `typeId` oder `objectId` ebenso (Tag `SPEC-383`). `SPEC-382` Nr. 1 führt `typeId?` wahlfrei;
   `SPEC-387` Nr. 9 b) (1) nennt „Fehlt … `typeId` bei `OBJECT`, `NEW`, `ALL_OF_TYPE` oder `ANY_OF_TYPE`“ für die
   Modelldatei; `SPEC-383` ordnet `T` und `R(art)` den Arten zu, sagt nicht, dass sie keinen Typ führen. Lesart A: Die
   Pflicht je Art folgt aus der Art, die Abweisung im API-Typ steht in der Spezifikation. Lesart B: Die
   Spezifikation schweigt zur Abweisung im API-Typ; der erste Fall behält den Tag für die Arten, der zweite verliert
   `SPEC-383`.
3. **Rollback und Prüfung beim Verleihen:** `PostgresConnectionPoolTest` (zwei Fälle mit Tag `Nr. 2 h) (2)`): ein
   scheiterndes Rollback bei der Rückgabe und eine Ausnahme der Prüfung machen die Verbindung unbrauchbar.
   `SPEC-441` Nr. 2 h) (2): „eine, die die Prüfung nicht besteht, deren letzte Verwendung mit einem Fehler der
   Verbindung endete …, schließt er und verleiht eine neu geöffnete“. Lesart A: Ein Rollback-Fehler ist ein „Fehler
   der Verbindung“, eine Ausnahme der Prüfung „nicht bestanden“; der Wortlaut trägt beide. Lesart B: Der Wortlaut meint
   Fehler der Verwendung und ein Ergebnis `false`; die Fälle halten das Ist und verlieren den Tag.
4. **Textform der Typen des Einlesens:** `EntryTypesTest` „die Textform der Vorschau nennt weder Wert noch
   `previewDigest`“ (Tag `SPEC-403` Nr. 3, trägt den Teil „Wert“) und „die Textform der Eingaben der Laufzeit nennt
   keinen Wert“ (ohne Tag). `SPEC-403` Nr. 3: „Der Wert steht allein in der Antwort, nie in Log, Trace, Audit oder
   Ereignis; Eingaben zeigt die Vorschau nicht“; `SPEC-128` (letzter Satz): „Logeinträge, Spans und Fehlerantworten
   tragen keine Attributwerte (nur Kennungen)“. Lesart A: `toString` ist ein Weg ins Log; die Sätze tragen beide Fälle.
   Lesart B: `toString` ist kein genannter Weg, die Spezifikation schweigt; beide Fälle bleiben Ist, der Tag am ersten
   Fall entfällt.
5. **`limit` unter 1 beim Löschen des Mandanten:** `RecordErasureTest` „limit 0 und darunter ist ein Programmfehler
   vor jedem Zugriff“ (ohne Tag). `SPEC-441` Nr. 4 d): „`eraseTenant` jedes Speichers entfernt höchstens `limit`
   Datensätze des Mandanten und nennt ihre Zahl“; `SPEC-236` g) (Tresor): „`eraseTenant` verlangt `limit` größer als
   0. Bei 0 und negativen Werten wirft es `IllegalArgumentException` vor Zugriff auf die Datenhaltung“; `SPEC-446`
   Nr. 3 i) für den Satzspeicher nennt kein Minimum. Lesart A: Der Satz des Tresors gilt für jeden Speicher („jedes
   Speichers“), der Fall trägt `SPEC-441` Nr. 4 d). Lesart B: Er steht nur im Abschnitt des Tresors; für den
   Satzspeicher schweigt die Spezifikation, „höchstens 0“ wäre gültig, der Fall bleibt Ist.
6. **Abweisung unbestimmter und pseudonymisierter Werte beim Binden:** `BindTest` „ein unbestimmter und ein
   pseudonymisierter Wert werden abgewiesen, ohne zu binden“ (ohne Tag) erwartet `IllegalArgumentException`.
   `SPEC-256` Nr. 2: Bei einem Typ mit berechneten Attributen steht ein unbestimmter Wert als `NULL` in der
   Attributspalte; `SPEC-446` Nr. 3 h): „ein Wert falschen Typs ist ein Programmfehler (Ausnahme ohne Fehlercode)“.
   Lesart A: Die Abbildung auf `NULL` bzw. die Form geschieht vor `bind`, und `bind` weist allein ab, was dort nicht
   ankommen darf; der Fall bleibt Ist. Lesart B: `SPEC-446` Nr. 3 h) trägt die Abweisung für den Weg des
   Satzspeichers; der Fall bekommt den Tag.
7. **Schemaergänzung ohne Tabelle:** `PostgresSchemaTest` „Eine Schemaergänzung braucht mindestens eine Tabelle“ (ohne
   Tag) fordert das für `PostgresSchema.deriveExtension`. `SPEC-470` Nr. 2 trägt „`tables` … mindestens eine“ für die
   Schemadatei; `deriveExtension` und „Schemaergänzung“ nennt die Spezifikation nicht. Lesart A: Die Ergänzung ist eine
   Schemadatei desselben Formats, Nr. 2 trägt den Fall. Lesart B: Die Spezifikation schweigt zur Ableitung der
   Ergänzung; der Fall bleibt Ist.
8. **Bereichsregeln der Outbox-Spalten:** `PostgresSchemaTest` „Outbox-Bereichsregeln bleiben in Vollschema und
   Schemaergänzung erhalten“ (ohne Tag) erwartet je Zeitspalte `handled_at`, `occurred_at`, `sent_at` die Prüfung
   `<Spalte>_submicro BETWEEN 0 AND 999` in beiden Ableitungen. Das Wort `submicro` steht in `spec/specification.md`
   nirgends. Lesart A: Die Spezifikation legt die Teilspalte und ihren Bereich fest (Ergänzung an `SPEC-256`). Lesart
   B: Die Form der Spalten ist Sache des Adapters; der Fall bleibt Ist ohne Tag.
9. **JVM-Konstruktoren der Audit-Typen:** vier Fälle ohne Tag, `AuditEventDraftTest` „der vollständige bisherige
   JVM-Konstruktor bleibt für Java sichtbar“ und „die bisherige Installationsform bleibt über ihre JVM-Konstruktoren
   verwendbar“, `AuditIdentityChangesTest` „frühere JVM-Konstruktoren und beide neuen Defaultmasken bleiben
   aufrufbar“, `AuditSourceAndTargetChangesTest` „JVM Defaultkonstruktor berücksichtigt frühere und neue Felder in zwei
   Masken“. Kein Satz nennt JVM-Konstruktoren oder Defaultmasken; `SPEC-532` Anm. 7 Nr. 1: Der Stand von `make
   port-signaturen-check` ist keine Kompatibilitätsaussage. Lesart A: Die Spezifikation sagt zu, dass die früheren
   Konstruktoren für Java-Aufrufer bleiben; die Fälle bekommen den Tag. Lesart B: Die Spezifikation sagt nichts für
   Java-Aufrufer; die Fälle bleiben Ist ohne Tag.
10. **Gleichheit, Namensform, Meldung und Aktivierungsursache in `blf-api`:** vier Fälle ohne Tag. `CauseSetTest`
    „gleich sind zwei CauseSet bei gleichen Mengen, unabhaengig von der Reihenfolge“: `SPEC-402` Nr. 1 nennt das
    Vereinigen, nicht die Gleichheit. `ErrorCodeTest` „jeder Code hat einen eindeutigen Namen aus Grossbuchstaben und
    Unterstrichen“: `SPEC-204` Nr. 2 verlangt `[A-Z][A-Z0-9_]*` und nennt `make usability-check`, das Target gibt es in
    diesem Repo nicht, den Satz trägt kein Wächter und kein Fall, der Fall prüft ein anderes Muster; „eine
    BlfException ohne Meldung traegt den Namen des Codes“: kein Satz nennt die Standardmeldung. `RecalculationJobTest`
    „Aktivierungsursache gehoert zum Paket des Regelstands“: `SPEC-004` i) nennt das Paket der `ruleVersion` und legt
    die
    Gleichheit nahe, sagt sie nicht; der Fall „Aktivierungsursache weist ungueltige Paketkennungen ab“ trägt einen Tag
    und nennt im KDoc, dass die Prüfung der Form „so im Code gilt“. Lesart A: Die Spezifikation legt je Satz fest
    (Gleichheit, Namensform mit Träger, Standardmeldung, Bindung der Ursache an das Paket); die Fälle bekommen den Tag.
    Lesart B: Die Sätze bleiben offen; die Fälle bleiben Ist, die Namensform in `SPEC-204` Nr. 2 verliert oder erhält
    ihren Träger.
11. **Ist-Anteile getaggter Audit-Fälle:** Die Tags tragen den genannten Teil, das KDoc nennt den Rest „gilt so im
    Code“. `AuditIdentityChangesTest` „Rückführung bindet Zweck und Bezug an die Phase und zählt Objekte allein bei
    Migration“: `grantId` fehlt bei `TARGET_APPLY` und `MIGRATION`, `SPEC-239` Nr. 5 nennt `grantId?` ohne Bedingung;
    „Verweisentfernung unterscheidet Abschluss und Abweisung ohne Suchwerte“: `actor` einer ausgeführten Entfernung ist
    nicht der Systemkontext, `SPEC-501` Nr. 7 nennt den Akteur nicht (die Abweisung trägt `SPEC-501` Nr. 3).
    `AuditSourceAndTargetChangesTest` „Suchwert bleibt nach Änderungen am Eingabe- und Ausgabepuffer gleich“: getrennte
    Puffer, `SPEC-366` Nr. 3 e) nennt die 32 Bytes des Suchwerts; „Quellenlauf Bestandsaufnahme und gewöhnliche
    Zielaktionen prüfen ihre Ergebnisse“: jeder andere Ausgang als `EXECUTED` und `REJECTED` wird abgewiesen, `SPEC-366`
    Nr. 3 c) nennt allein `REJECTED`, `SPEC-123` d) die Menge allgemein; „Kontofreigabe unterscheidet bestätigte Ziele
    und Abweisung“: `actor` ist nicht der Systemkontext, `SPEC-483` Nr. 9 d) nennt `confirmedBy`. Lesart A: Die
    Spezifikation nennt jeden Rest; der Tag deckt ihn. Lesart B: Der Rest bleibt Ist; das KDoc nennt die Nummer dieses
    Slice, bis die Entscheidung steht.
12. **Einstellungen, Einrichtung und Bindung der Persistenz:** fünf Fälle ohne Tag. `PersistenceSettingsTest` „die
    Meldung nennt den Wert, der ungueltig ist“ und im KDoc des getaggten Falls „die Untergrenzen sind gueltig …“ die
    Ausnahme `IllegalArgumentException` mit dem Code am Anfang der Meldung: `SPEC-514`, `SPEC-515` und `SPEC-530` nennen
    den Code `INSTALLATION_CONFIGURATION_INVALID`, weder Ausnahmetyp noch Meldung. `PostgresVaultSetupTest` (drei
    Fälle: „Eigentümerrolle“, „Laufzeitrolle“, „Quellschema muss ein zulässiger Bezeichner sein“): Die Form der
    Bezeichner der Einrichtung steht nicht in der Spezifikation (`SPEC-236`). `BindTest` „Text, Zahl und Wahrheitswert
    werden gebunden“: Die Bindung der JDBC-Werte steht nicht dort; verwandt mit Nr. 6 (`SPEC-446` Nr. 3 h)). Lesart A:
    Die Spezifikation legt die Form fest; die Fälle bekommen den Tag. Lesart B: Die Form ist Sache des Adapters; die
    Fälle bleiben Ist ohne Tag.
13. **Vorrat und Transaktionsträger der Persistenz:** `PostgresConnectionPoolTest`, acht Fälle ohne Tag (zweites
    `close` derselben Leihe, Rückgabe nach fehlschlagendem `abort`, Leihe nach `close`, Unterbrechung beim Warten,
    Öffnen der Ersatzverbindung scheitert, Öffnen beim Bau scheitert, Rückgabe nach dem Schließen, Ausnahme der
    verliehenen Verbindung unverpackt): `SPEC-441` Nr. 2 h) (1) bis (3) nennt keinen dieser Zweige; verwandt mit Nr. 3.
    `PostgresUnitOfWorkTest` „Konflikte und gleichzeitiges Anlegen desselben Schluessels sind CONFLICT, anderes
    UNAVAILABLE“ (Tag): Die Zuordnung der Zustände `40001`, `40P01`, `55P03` und `23505` zu den Ursachen gilt so im
    Code; die Stelle nennt die Ursachen, nicht die Zustände. Lesart A: `SPEC-441` Nr. 2 nennt die Zweige und die
    Zustände; die Fälle bekommen den Tag. Lesart B: Die Zweige und Zustände sind Sache des Adapters; die acht Fälle
    bleiben ohne Tag, das KDoc des getaggten nennt den Rest mit der Nummer dieses Slice.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Fälle für neue Festlegungen über die hinaus, die eine Entscheidung verlangt — wo die Lesart B gilt, ändert der
  Slice den Tag, nicht den Fall.
- Keine Entscheidung zwischen den Lesarten durch den Slice-Autor — Sache des Architects.
- Kein Tag für Bestandsfälle ohne Kennung, die ein Satz der Spezifikation trägt — das trägt
  [slice-449](../in-progress/slice-449-bestandsfaelle-ohne-kennung-von-api-persistenz-und-archiv-taggen.md).
- Keine Änderung des Lastenhefts — keine dieser Reaktionen steht dort; ein Widerspruch wäre ein Change Request.
- Keine Entscheidung zu den Sätzen anderer Module — `blf-testing` trägt
  [slice-446](slice-446-abweichungen-zwischen-faellen-und-festlegungen-von-blf-testing-entscheiden.md), die
  Typregistrierung und den Katalog
  [slice-444](slice-444-reaktionen-der-typregistrierung-der-schemaabfrage-und-des-snapshot-vergleichs-des-katalogs-festlegen.md),
  die Keycloak-Anbindung und das Testkit
  [slice-440](slice-440-abweichungen-zwischen-faellen-und-festlegungen-der-keycloak-anbindung-und-des-testkits-entscheiden.md);
  keine der Stellen dort ist eine dieser dreizehn (`SPEC-441` Nr. 10 b) in slice-440 gilt einem anderen Satz).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Entscheidung: Der Architect legt je Nummer 1 bis 13 eine der Lesarten fest; wo die Spezifikation die Reaktion
      nennt, steht sie in `spec/specification.md` (`SPEC-441`, `SPEC-382`, `SPEC-383`, `SPEC-387`, `SPEC-403`,
      `SPEC-128`, `SPEC-236`, `SPEC-446`, `SPEC-256`, `SPEC-470`), ohne ADR und Slice im Text.
- [ ] Angleichung: Hauptcode und Fälle stimmen mit der Entscheidung überein; je Nummer trägt der Fall den Tag nur für
      den Teil, den die Festlegung nennt, oder die Abweichung steht im KDoc mit der Nummer dieses Slice, bis sie
      aufgelöst ist. Eine Mutation je geänderter Reaktion wird in einem eigenen Arbeitsbaum rot gesehen.
- [ ] `make gates` grün; die Stempel sind committet; `make spec-abdeckung` endet ohne Befund der Form.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (`SPEC-441`, `SPEC-382`, `SPEC-383`, `SPEC-387`, `SPEC-403`, `SPEC-128`, `SPEC-236`, `SPEC-446`, `SPEC-256`, `SPEC-470`, Historie) | update | je Lesart: Reaktion genannt |
| `blf/ports/blf-api/src/test/` (`ResourceTest`, `EntryTypesTest`, die Audit-Tests, `CauseSetTest`, `ErrorCodeTest`, `RecalculationJobTest`) | update | die Fälle der Nummern 2, 4 und 9 bis 11, ihre KDocs und Tags |
| `blf/adapters/driven/blf-persistence-postgresql/src/test/` (`PostgresAuditLogTest`, `PostgresConnectionPoolTest`, `RecordErasureTest`, `BindTest`, `PostgresSchemaTest`, `PersistenceSettingsTest`, `PostgresVaultSetupTest`, `PostgresUnitOfWorkTest`) | update | die Fälle der Nummern 1 und 3 bis 8, 12 und 13, ihre KDocs und Tags |
| `blf/ports/blf-api/src/main/`, `blf/adapters/driven/blf-persistence-postgresql/src/main/` | update (bedingt) | nur wo die Entscheidung das Ist ändert |
| `docs/plan/adr/` | neu (bedingt) | nur bei einer Entscheidung mit Architektur-Wirkung |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix nach `make spec-abdeckung`; Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

- Vor dem Code: der Architect entscheidet je Nummer; der Plan wird um die Lesarten fortgeschrieben.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-419](../done/slice-419-testkommentare-von-api-persistenz-und-archiv-in-tag-form-bringen.md) liegt in
`done/` und ist auf `main` gemergt (die KDocs des Ist stehen dort); kein Slice in `in-progress/` ändert die
Testdateien aus §3 und kein Slice aus `wave-004-kern`, der `SPEC-441` ändert, hält `in-progress/` (Ort: die Pläne in
`in-progress/`, insbesondere
[slice-434](slice-434-reaktionen-der-objektpfade-der-engine-in-der-spezifikation-festlegen.md) und
[slice-440](slice-440-abweichungen-zwischen-faellen-und-festlegungen-der-keycloak-anbindung-und-des-testkits-entscheiden.md)).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Eine Nummer zieht eine Änderung der Schnittstelle eines Moduls nach sich; dann
  trennt der Planner sie ab.
- `in-progress` → `open` (blockiert): Eine Lesart verlangt eine Änderung des Lastenhefts (Change Request).

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Jede der dreizehn Nummern hat einen Träger außerhalb des Codes, Hauptcode und Fälle entsprechen ihm, `make gates` ist
grün.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Entscheidung ändert das Ist des Hauptcodes (Nr. 1, 2, 3, 5 oder 6, Lesart A mit anderem Verhalten); dann ändern
  sich die Stempel der Einheit des Moduls und jeder Einheit, die es im Klassenpfad nennt, und die drei
  Integrationsstempel.
- `blf-api` ist Eingang jeder Test-Einheit; eine Änderung von `ResourceTest` oder `EntryTypesTest` ändert alle
  Stempel der Test-Einheiten.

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

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt
Spezifikation, Testquellen von `blf-api` und `blf-persistence-postgresql`, bedingt Hauptcode, Stempel und die Matrix
dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-13 durchgegangen. Treffer:
`BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt` — die Klasse dieses Slice;
`BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` — der Tag am Fall, dessen Rumpf die Festlegung nicht nennt (Nr. 2).

Alle berührten Sub-Areas GF.
