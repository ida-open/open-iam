# Slice slice-448: Abweichungen zwischen Fällen und Festlegungen der Port-Module angleichen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md) — der Slice ändert Hauptcode und Double nach den Festlegungen wie
die übrigen Träger der Welle (etwa
[slice-446](../done/slice-446-abweichungen-zwischen-faellen-und-festlegungen-von-blf-testing-entscheiden.md)).

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) ·
[LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung) ·
[LH-FA-27](../../../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen) ·
[LH-QA-03](../../../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz) ·
[ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Nr. 5).

**Berührte Spec-Stellen:** `SPEC-441` Nr. 2 g) und h), Nr. 4 c) und d), Nr. 6 und Zeile `PERS-CT-12` ·
`SPEC-382` Nr. 1 h) · `SPEC-383`
· `SPEC-387` Nr. 9 b) · `SPEC-403` Nr. 3 · `SPEC-128` · `SPEC-236` g) · `SPEC-446` Nr. 3 h) und i)
· `SPEC-256` Nr. 2 · `SPEC-470` Nr. 2
· `SPEC-222` Nr. 2 c) · `SPEC-314` Nr. 4 b) · `SPEC-123` · `SPEC-382` Nr. 1 b) und Nr. 2 c) · `SPEC-532` Anm. 7 ·
`SPEC-402` Nr. 1 · `SPEC-204` Nr. 2 · `SPEC-004` i) · `SPEC-239` · `SPEC-501` · `SPEC-366` · `SPEC-483` · `SPEC-514` ·
`SPEC-515` · `SPEC-530` · `SPEC-341` Nr. 10 · `SPEC-349` Nr. 7 · `SPEC-366` Nr. 10 · `SPEC-441` Nr. 2 e) ·
`SPEC-401` Nr. 3 c) · `SPEC-445`.

**Verantwortlich:** Codex (slice-448)

**Autor:** Claude (Planner, Closure von
[slice-419](../done/wave-011-testabdeckung/slice-419-testkommentare-von-api-persistenz-und-archiv-in-tag-form-bringen.md)).
**Datum:** 2026-12-13; fortgeschrieben 2026-12-25 und 2026-12-29 (Codex, Implementer).

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Rest dieses Slice:** Nr. 2, 4, 14, 15 und 18. Der Hauptcode erfüllt die Festlegungen bis auf die Prüfung von
`objectId` an `Resource`; sonst ändern sich Fälle, KDocs und Tags. Nr. 13 ist erfüllt: Die vier Fälle bleiben ohne
Tag, und ihre KDocs nennen den Grund (F62). Kein Fall entfällt.

**Ziel:** Je Stelle aus der Liste unten steht danach eine Entscheidung: Die Spezifikation legt die Reaktion fest, oder
der Fall prüft nur noch, was die Stelle sagt, oder der Fall entfällt mit Entscheidung als Ziel der Umzugsbilanz. Die
Stellen sind beim Review und der Verifikation von slice-419 aufgefallen (Abweichungen 1 bis 6 des Reviews, V-2 bis V-5
der Verifikation); dort bekam keine eine Entscheidung, weil der Slice nur Kommentare ändert. Die KDocs der Fälle nennen
das Ist („gilt so im Code“, „die Spezifikation nennt … nicht“) ohne Nummer des Trägers; die Entscheidung löst sie auf
oder ergänzt die Nummer (wave-011-testabdeckung §5, Regel 7 des Eintrags „seit slice-424“). Es sind elf Fälle: sechs
ohne Tag, fünf mit Tag. Die Nummern 9 bis 12 kamen mit der Closure von slice-445 dazu (`blf-security`, Review F-1 bis
F-6, Verifikation V-1 bis V-5, Abweichungen): sieben Fälle mit Tag, deren KDoc das Ist nennt; sie stehen hier, weil
`SPEC-441` Nr. 2 g) und `SPEC-128` schon in Nr. 1 und Nr. 4 entschieden werden. Die Nummern 13 bis 17 hat die Closure
von
[slice-449](../done/wave-011-testabdeckung/slice-449-bestandsfaelle-ohne-kennung-von-api-persistenz-und-archiv-taggen.md)
ergänzt: Fälle, deren Rumpf kein Satz der Spezifikation trägt, und Ist-Anteile getaggter Fälle; die Fälle ohne Tag
stehen dort in §7.

1. **Mandant des Entwurfs aus `seal`:** `PostgresAuditLogTest` „ein Entwurf eines anderen Mandanten führt zu keinem
   Ereignis-Insert“ (ohne Tag) erwartet `IllegalStateException` nach zwei ausgeführten Statements (Kopf anlegen, Kopf
   sperren). `SPEC-441` Nr. 2 g): „ein Mandant, der nicht zum `scope` passt, ist ein Fehler“; (1) „Programmfehler …
   `ScopeViolation`“, (2) „Die Prüfung geschieht vor jedem Zugriff auf die Datenhaltung, sie liest und schreibt
   nichts“, (3) ein Argument mit eigenem Mandanten. Lesart A: (3) betrifft Argumente; der Entwurf kommt aus `seal`, die
   Spezifikation schweigt, der Fall bleibt Ist ohne Tag. Lesart B: Das Ergebnis von `seal` gilt als Mandant im
   Argument; dann weichen Ausnahmetyp und Zeitpunkt der Prüfung ab.
   **Festgelegt** (slice-558 §3, F50, 2026-12-18): Lesart B, angepasst, mit `SPEC-441` Nr. 7. Das Ereignis aus `seal`
   gehört zur Kette von `scope`; sonst wirft `append` nach `seal` und vor dem Schreiben von Ereignis und Kopf
   `ScopeViolation`, die Ausnahme steht an Nr. 2 g) (2). `PERS-CT-18` nennt drei `append` mit fremdem Ereignis. Der Fall
   erwartet `ScopeViolation` statt `IllegalStateException`; die zwei Statements davor rollen zurück.
2. **`typeId` je Art und Typ bei `TENANT` und `RECORD`:** `ResourceTest` (zwei Fälle mit Tag): `OBJECT`, `NEW`,
   `ALL_OF_TYPE` und `ANY_OF_TYPE` ohne `typeId` ergeben `IllegalArgumentException` (`SPEC-382` Nr. 1 h)); `TENANT`
   und `RECORD` mit `typeId` oder `objectId` ebenso (Tag `SPEC-383`). `SPEC-382` Nr. 1 führt `typeId?` wahlfrei;
   `SPEC-387` Nr. 9 b) (1) nennt „Fehlt … `typeId` bei `OBJECT`, `NEW`, `ALL_OF_TYPE` oder `ANY_OF_TYPE`“ für die
   Modelldatei; `SPEC-383` ordnet `T` und `R(art)` den Arten zu, sagt nicht, dass sie keinen Typ führen. Lesart A: Die
   Pflicht je Art folgt aus der Art, die Abweisung im API-Typ steht in der Spezifikation. Lesart B: Die
   Spezifikation schweigt zur Abweisung im API-Typ; der erste Fall behält den Tag für die Arten, der zweite verliert
   `SPEC-383`.
   **Festgelegt** (slice-558 §3, F51, 2026-12-18): Lesart A mit `SPEC-382` Nr. 1 h): `typeId` genau bei `OBJECT`, `NEW`,
   `ALL_OF_TYPE` und `ANY_OF_TYPE`, `objectId` Pflicht bei `OBJECT`, wahlfrei bei `NEW`, sonst nicht; eine andere Form
   ist `IllegalArgumentException` beim Bilden. Beide Fälle tragen `SPEC-382` Nr. 1 h) statt `SPEC-383`.
3. **Rollback und Prüfung beim Verleihen:** `PostgresConnectionPoolTest` (zwei Fälle mit Tag `Nr. 2 h) (2)`): ein
   scheiterndes Rollback bei der Rückgabe und eine Ausnahme der Prüfung machen die Verbindung unbrauchbar.
   `SPEC-441` Nr. 2 h) (2): „eine, die die Prüfung nicht besteht, deren letzte Verwendung mit einem Fehler der
   Verbindung endete …, schließt er und verleiht eine neu geöffnete“. Lesart A: Ein Rollback-Fehler ist ein „Fehler
   der Verbindung“, eine Ausnahme der Prüfung „nicht bestanden“; der Wortlaut trägt beide. Lesart B: Der Wortlaut meint
   Fehler der Verwendung und ein Ergebnis `false`; die Fälle halten das Ist und verlieren den Tag.
   **Festgelegt** (slice-558 §3, F52, 2026-12-18): Lesart A, ausdrücklich in `SPEC-441` Nr. 2 h) (2): Ein scheiterndes
   Zurückrollen bei der Rückgabe ist ein Fehler der Verbindung, eine Ausnahme der Prüfung heißt nicht bestanden.
4. **Textform der Typen des Einlesens:** `EntryTypesTest` „die Textform der Vorschau nennt weder Wert noch
   `previewDigest`“ (Tag `SPEC-403` Nr. 3, trägt den Teil „Wert“) und „die Textform der Eingaben der Laufzeit nennt
   keinen Wert“ (ohne Tag). `SPEC-403` Nr. 3: „Der Wert steht allein in der Antwort, nie in Log, Trace, Audit oder
   Ereignis; Eingaben zeigt die Vorschau nicht“; `SPEC-128` (letzter Satz): „Logeinträge, Spans und Fehlerantworten
   tragen keine Attributwerte (nur Kennungen)“. Lesart A: `toString` ist ein Weg ins Log; die Sätze tragen beide Fälle.
   Lesart B: `toString` ist kein genannter Weg, die Spezifikation schweigt; beide Fälle bleiben Ist, der Tag am ersten
   Fall entfällt.
   **Festgelegt** (slice-558 §3, F53, 2026-12-18): Lesart A mit `SPEC-128`: Die Textform von `ValidationRequest`,
   `EvaluationRequest` samt `change`, `AttributeQuery` und `UndeterminedPreview` nennt weder Attributwert noch
   `previewDigest`. Beide Fälle tragen `SPEC-128`.
5. **`limit` unter 1 beim Löschen des Mandanten:** `RecordErasureTest` „limit 0 und darunter ist ein Programmfehler
   vor jedem Zugriff“ (ohne Tag). `SPEC-441` Nr. 4 d): „`eraseTenant` jedes Speichers entfernt höchstens `limit`
   Datensätze des Mandanten und nennt ihre Zahl“; `SPEC-236` g) (Tresor): „`eraseTenant` verlangt `limit` größer als
   0. Bei 0 und negativen Werten wirft es `IllegalArgumentException` vor Zugriff auf die Datenhaltung“; `SPEC-446`
   Nr. 3 i) für den Satzspeicher nennt kein Minimum. Lesart A: Der Satz des Tresors gilt für jeden Speicher („jedes
   Speichers“), der Fall trägt `SPEC-441` Nr. 4 d). Lesart B: Er steht nur im Abschnitt des Tresors; für den
   Satzspeicher schweigt die Spezifikation, „höchstens 0“ wäre gültig, der Fall bleibt Ist.
   **Festgelegt** (slice-558 §3, F54, 2026-12-18): Lesart A mit `SPEC-441` Nr. 4 d): `limit` größer als 0 bei
   `eraseTenant` jedes Speichers, des `RecordStore` und des Tresors sowie bei `removeForms`, `purgeSent` und `purge`; 0
   und negativ sind `IllegalArgumentException` vor jedem Zugriff. Lesende Operationen mit `limit` sind ausgenommen.
6. **Abweisung unbestimmter und pseudonymisierter Werte beim Binden:** `BindTest` „ein unbestimmter und ein
   pseudonymisierter Wert werden abgewiesen, ohne zu binden“ (ohne Tag) erwartet `IllegalArgumentException`.
   `SPEC-256` Nr. 2: Bei einem Typ mit berechneten Attributen steht ein unbestimmter Wert als `NULL` in der
   Attributspalte; `SPEC-446` Nr. 3 h): „ein Wert falschen Typs ist ein Programmfehler (Ausnahme ohne Fehlercode)“.
   Lesart A: Die Abbildung auf `NULL` bzw. die Form geschieht vor `bind`, und `bind` weist allein ab, was dort nicht
   ankommen darf; der Fall bleibt Ist. Lesart B: `SPEC-446` Nr. 3 h) trägt die Abweisung für den Weg des
   Satzspeichers; der Fall bekommt den Tag.
   **Festgelegt** (slice-558 §3, F55, 2026-12-18): Lesart A für die Stelle, Lesart B für den Fall. `SPEC-441` Nr. 4 a)
   (3) nennt den unbestimmten Wert, die Form bei einem Attribut ohne `TOKENIZED` und einen Klartext bei einem Attribut
   mit `TOKENIZED` als Programmfehler vor jedem Zugriff; bei `TOKENIZED` vergleicht `COLUMN` die Formen aus
   `equalityForms`. Die Stelle trägt `PERS-CT-21` über `pageByValue`. `BindTest` prüft das interne `bind`, das jede Form
   abweist, weil `pageByValue` sie vorher in Text umsetzt; er ruft den Vertrag nicht und bleibt ohne Tag, wie der Fall
   in Nr. 16.
7. **Schemaergänzung ohne Tabelle:** `PostgresSchemaTest` „Eine Schemaergänzung braucht mindestens eine Tabelle“ (ohne
   Tag) fordert das für `PostgresSchema.deriveExtension`. `SPEC-470` Nr. 2 trägt „`tables` … mindestens eine“ für die
   Schemadatei; `deriveExtension` und „Schemaergänzung“ nennt die Spezifikation nicht. Lesart A: Die Ergänzung ist eine
   Schemadatei desselben Formats, Nr. 2 trägt den Fall. Lesart B: Die Spezifikation schweigt zur Ableitung der
   Ergänzung; der Fall bleibt Ist.
   **Festgelegt** (slice-558 §3, F56, 2026-12-18): Lesart A mit dem neuen `SPEC-256` Nr. 1 a): Die Schemaergänzung ist
   eine Schemadatei nach `SPEC-470` Nr. 2 mit mindestens einer Tabelle; ohne Tabelle, mit unbekannter Tabelle oder mit
   einer Modulressource, die eine Tabelle des Grundschemas deklariert, entsteht keine Datei
   (`IllegalArgumentException`).
8. **Bereichsregeln der Outbox-Spalten:** `PostgresSchemaTest` „Outbox-Bereichsregeln bleiben in Vollschema und
   Schemaergänzung erhalten“ (ohne Tag) erwartet je Zeitspalte `handled_at`, `occurred_at`, `sent_at` die Prüfung
   `<Spalte>_submicro BETWEEN 0 AND 999` in beiden Ableitungen. Das Wort `submicro` steht in `spec/specification.md`
   nirgends. Lesart A: Die Spezifikation legt die Teilspalte und ihren Bereich fest (Ergänzung an `SPEC-256`). Lesart
   B: Die Form der Spalten ist Sache des Adapters; der Fall bleibt Ist ohne Tag.
   **Festgelegt** (slice-558 §3, F57, 2026-12-18): Lesart B für die Form der Spalten, mit `SPEC-441` Nr. 5 für den Wert:
   Die Zeitpunkte der Outbox kommen auf die Nanosekunde unverändert zurück (`PERS-CT-13`); Teilspalte und Bereich wählt
   der Adapter. Dass die Ergänzung dieselben Bereichsregeln führt wie die volle Datei, trägt `SPEC-256` Nr. 1 a) (F56).
9. **Long-Darstellung der Prüfpunkte:** `AuditCheckpointSignaturesTest` „Unterschiede in exakter Long-Darstellung und
   ungültiger Unicode werden sichtbar“ (Tag `SPEC-222` Nr. 2 c)) erwartet für unzulässige Zeichenketten eine
   `IllegalArgumentException`; `SPEC-222` Nr. 2 c) nennt „abgewiesen“, nicht die Art. Lesart A: Die Spezifikation nennt
   die Ausnahme. Lesart B: Der Fall prüft nur die Abweisung; die Art bleibt Ist.
   **Festgelegt** (slice-558 §3, F58, 2026-12-18): Lesart A mit `SPEC-222` Nr. 2 c): Bei der Erzeugung ist die Abweisung
   `IllegalArgumentException` vor `sign`; es entstehen weder Signatur noch Prüfpunkt noch `AUDIT_CHECKPOINT`. Der Fall
   ruft allein die kanonische Form (`AuditCheckpointSignatures.bytes`): Der Tag trägt die Long-Darstellung, das KDoc
   nennt die `IllegalArgumentException` der kanonischen Form, die der Fall prüft, und keine Abweisung bei der Erzeugung.
   Diese belegt ein Fall über die Erzeugung eines Prüfpunkts (kein Aufruf von `sign`, kein Prüfpunkt, kein Ereignis);
   ihn baut slice-514 mit der Erzeugung, die es bisher nicht gibt.
10. **I-JSON-Werte, Kettengeltungsraum und `before`/`after` des Audits:** `ChainedAuditWriterTest` „Audit prüft alle
    I-JSON-Werte vor dem ersten Append eines Pakets“ (Tag `SPEC-123` Manipulationserkennung a) (1) bis (3)), „der
    übergebene Kettengeltungsraum gilt auch aus einer Installationstransaktion“ (`SPEC-441` Nr. 2 g): Ereignis eines
    anderen Mandanten, `IllegalArgumentException`) und „before und after tragen nur JSON-Werte“ (`SPEC-314` Nr. 4 b)):
    Die Spezifikation nennt für Ereignisse die Form nach RFC 8785, für den Mandanten im Argument `ScopeViolation` und
    „Kennungen, codierte Werte, Kennzeichen und Zeitpunkte“. Lesart A: Die Sätze tragen Abweisung, Ausnahmetyp und
    Zeitpunkt vor dem ersten Append. Lesart B: Die Fälle prüfen die Abweisung; Typ und Zeitpunkt bleiben Ist.
    Entscheidet zusammen mit Nr. 1.
    **Festgelegt** (slice-558 §3, F59, 2026-12-18): Lesart A mit `SPEC-440` Nr. 6 d) und `SPEC-314` Nr. 4 c):
    `AuditWriter.append` prüft jedes Ereignis vor dem ersten Anfügen, ein fremder Mandant ist `ScopeViolation` (nicht
    `IllegalArgumentException`), ein Wert außerhalb I-JSON `IllegalArgumentException`; `before` und `after` führen
    allein JSON-Werte ohne Zyklus und Bruchzahl.
11. **Feldwerte des Abbruchs im Log:** `SecurityTest` „Laufzeitabbrueche aus Lesesicht und Policy bleiben unveraendert
    und tragen die Korrelations-ID im Log“ (Tags `SPEC-382` Nr. 1 b), `SPEC-128`) erwartet `outcome` und `result`
    `ABORTED` und `code` ohne Wert; die Spezifikation nennt, dass das Log den Abbruch mit `correlationId` nennt, keine
    Werte dieser Felder. Lesart A: Die Spezifikation nennt die Werte. Lesart B: Der Fall prüft die `correlationId`; die
    Werte bleiben Ist.
    **Festgelegt** (slice-558 §3, F60, 2026-12-18): Lesart A mit `SPEC-382` Nr. 1 b): Der Logeintrag des Abbruchs trägt
    die Felder nach `SPEC-128`, `outcome` und `result` `ABORTED`, `code` ohne Wert, und weder Typ noch Meldung noch
    Stapel des Fehlers.
12. **Werfender Handler des Loggers:** `SecurityTest` „Abweisung inaktiver Identitaet wird auch ohne Policyfrage
    korreliert protokolliert“ und „Provider-Ausfall bleibt POLICY_UNAVAILABLE wenn der Log-Handler wirft“ (Tags
    `SPEC-382` Nr. 2 c), `SPEC-128`): Ein werfender Handler des JDK-Loggers ändert die Abweisung nicht; die
    Spezifikation nennt für den Empfänger des Observability-Ports „keine Ausnahme, keine Blockade“ (OBS-CT-03), nicht
    für den Handler. Lesart A: Der Satz gilt für den Handler. Lesart B: Der Fall hält das Ist und verliert den Tag für
    diesen Teil.
    **Festgelegt** (slice-558 §3, F61, 2026-12-18): Lesart A, eng, mit `SPEC-382` Nr. 2 f): Wirft das Schreiben des
    Logeintrags eines Schritts, bleiben Abweisung, Code und Entscheidung unverändert. Die Fälle tragen diese Stelle.
13. **JVM-Konstruktoren der Audit-Typen:** vier Fälle ohne Tag, `AuditEventDraftTest` „der vollständige bisherige
   JVM-Konstruktor bleibt für Java sichtbar“ und „die bisherige Installationsform bleibt über ihre JVM-Konstruktoren
   verwendbar“, `AuditIdentityChangesTest` „frühere JVM-Konstruktoren und beide neuen Defaultmasken bleiben
   aufrufbar“, `AuditSourceAndTargetChangesTest` „JVM Defaultkonstruktor berücksichtigt frühere und neue Felder in zwei
   Masken“. Kein Satz nennt JVM-Konstruktoren oder Defaultmasken; `SPEC-532` Anm. 7 Nr. 1: Der Stand von `make
   port-signaturen-check` ist keine Kompatibilitätsaussage. Lesart A: Die Spezifikation sagt zu, dass die früheren
   Konstruktoren für Java-Aufrufer bleiben; die Fälle bekommen den Tag. Lesart B: Die Spezifikation sagt nichts für
   Java-Aufrufer; die Fälle bleiben Ist ohne Tag.
    **Festgelegt** (slice-558 §3, F62, 2026-12-18): Lesart B mit `SPEC-532` Anm. 7 Nr. 1: Vor dem ersten Release sagt
    die Spezifikation keinen früheren Konstruktor, keine frühere Signatur und keine frühere Voreinstellung der
    Port-Module zu, auch nicht für Java-Aufrufer; ab dem Release gilt `SPEC-079`. Die vier Fälle entfallen mit Ziel F62
    in der Umzugsbilanz oder bleiben ohne Tag.
14. **Gleichheit, Namensform, Meldung und Aktivierungsursache in `blf-api`:** vier Fälle ohne Tag. `CauseSetTest`
    „gleich sind zwei CauseSet bei gleichen Mengen, unabhaengig von der Reihenfolge“: `SPEC-402` Nr. 1 nennt das
    Vereinigen, nicht die Gleichheit. `ErrorCodeTest` „jeder Code hat einen eindeutigen Namen aus Grossbuchstaben und
    Unterstrichen“: `SPEC-204` Nr. 2 verlangt `[A-Z][A-Z0-9_]*` und nennt die Prüfung des Fehlerkatalogs; „eine
    BlfException ohne Meldung traegt den Namen des Codes“: kein Satz nennt die Standardmeldung. `RecalculationJobTest`
    „Aktivierungsursache gehoert zum Paket des Regelstands“: `SPEC-004` i) nennt das Paket der `ruleVersion` und legt
    die
    Gleichheit nahe, sagt sie nicht; der Fall „Aktivierungsursache weist ungueltige Paketkennungen ab“ trägt einen Tag
    und nennt im KDoc, dass die Prüfung der Form „so im Code gilt“. Lesart A: Die Spezifikation legt je Satz fest
    (Gleichheit, Namensform mit Träger, Standardmeldung, Bindung der Ursache an das Paket); die Fälle bekommen den Tag.
    Lesart B: Die Sätze bleiben offen; die Fälle bleiben Ist, die Namensform in `SPEC-204` Nr. 2 verliert oder erhält
    ihren Träger.
    **Festgelegt** (slice-558 §3, F63, 2026-12-18): Lesart A: `SPEC-402` Nr. 1 nennt die Gleichheit von `CauseSet`
    (Mengen und `unknown`); `SPEC-204` Nr. 2 nennt `ErrorCode` mit Muster und Träger in `make test` und die Meldung
    einer `BlfException` ohne eigene; `SPEC-004` i) bindet einen Auftrag aus einer Aktivierung an das Paket seiner
    `ruleVersion`. Der Fall zum Muster prüft `[A-Z][A-Z0-9_]*`.
15. **Ist-Anteile getaggter Audit-Fälle:** Die Tags tragen den genannten Teil, das KDoc nennt den Rest „gilt so im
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
    **Festgelegt** (slice-558 §3, F64, 2026-12-18): Lesart A: `SPEC-239` Nr. 5 (`grantId` allein bei `REQUESTED`,
    `APPROVED`, `REJECTED`, `EXECUTED`), `SPEC-501` Nr. 7 a) und `SPEC-483` Nr. 9 d) (`actor` ist der Aufrufer, bei
    `STARTED`, `COMPLETED` bzw. `EXECUTED` nie ein Systemkontext; die Abweisung eines Systemkontexts trägt ihn als
    `actor`), `SPEC-366` Nr. 3 e) (eigene Kopie der Bytes) und c) (Ausgänge `EXECUTED` oder `REJECTED` für die genannten
    Ereignisse).
16. **Einstellungen, Einrichtung und Bindung der Persistenz:** fünf Fälle ohne Tag. `PersistenceSettingsTest` „die
    Meldung nennt den Wert, der ungueltig ist“ und im KDoc des getaggten Falls „die Untergrenzen sind gueltig …“ die
    Ausnahme `IllegalArgumentException` mit dem Code am Anfang der Meldung: `SPEC-514`, `SPEC-515` und `SPEC-530` nennen
    den Code `INSTALLATION_CONFIGURATION_INVALID`, weder Ausnahmetyp noch Meldung. `PostgresVaultSetupTest` (drei
    Fälle: „Eigentümerrolle“, „Laufzeitrolle“, „Quellschema muss ein zulässiger Bezeichner sein“): Die Form der
    Bezeichner der Einrichtung steht nicht in der Spezifikation (`SPEC-236`). `BindTest` „Text, Zahl und Wahrheitswert
    werden gebunden“: Die Bindung der JDBC-Werte steht nicht dort; verwandt mit Nr. 6 (`SPEC-446` Nr. 3 h)). Lesart A:
    Die Spezifikation legt die Form fest; die Fälle bekommen den Tag. Lesart B: Die Form ist Sache des Adapters; die
    Fälle bleiben Ist ohne Tag.
    **Festgelegt** (slice-558 §3, F65, 2026-12-18): Lesart A für Ausnahme und Bezeichner, Lesart B für die Meldung.
    `SPEC-441` Nr. 2 h) (1): ein ungültiger Wert des Vorrats ist `InitializationFailed` mit
    `INSTALLATION_CONFIGURATION_INVALID` und dem Namen in `parameter`; der Inhalt der Meldung ist nicht zugesagt. Die
    Fälle rufen `PersistenceSettings`, die öffentliche Eingabe der Komposition an den Adapter, und tragen die Stelle für
    Ausnahme und `parameter`, nicht für die Meldung. `SPEC-256` Nr. 7: Bezeichner `[a-z][a-z0-9_]{0,62}`, verschiedene
    Rollen, Quellschema außerhalb des Tresors; die drei Fälle rufen den Text der Anlage und tragen die Stelle. Der Fall
    „Text, Zahl und Wahrheitswert“ bleibt ohne Tag (internes `bind`, über `PERS-CT-20` sichtbar).
17. **Vorrat und Transaktionsträger der Persistenz:** `PostgresConnectionPoolTest`, acht Fälle ohne Tag (zweites
    `close` derselben Leihe, Rückgabe nach fehlschlagendem `abort`, Leihe nach `close`, Unterbrechung beim Warten,
    Öffnen der Ersatzverbindung scheitert, Öffnen beim Bau scheitert, Rückgabe nach dem Schließen, Ausnahme der
    verliehenen Verbindung unverpackt): `SPEC-441` Nr. 2 h) (1) bis (3) nennt keinen dieser Zweige; verwandt mit Nr. 3.
    `PostgresUnitOfWorkTest` „Konflikte und gleichzeitiges Anlegen desselben Schluessels sind CONFLICT, anderes
    UNAVAILABLE“ (Tag): Die Zuordnung der Zustände `40001`, `40P01`, `55P03` und `23505` zu den Ursachen gilt so im
    Code; die Stelle nennt die Ursachen, nicht die Zustände. Lesart A: `SPEC-441` Nr. 2 nennt die Zweige und die
    Zustände; die Fälle bekommen den Tag. Lesart B: Die Zweige und Zustände sind Sache des Adapters; die acht Fälle
    bleiben ohne Tag, das KDoc des getaggten nennt den Rest mit der Nummer dieses Slice.
    **Festgelegt** (slice-558 §3, F66, 2026-12-18): Lesart A mit `SPEC-441` Nr. 2 h) (4) Randformen des Vorrats und (5)
    Einstufung nach SQL-Zustand. Die acht Fälle rufen den Vorrat und tragen (4). Der getaggte Fall trägt (5), wenn er
    `23505` an einer Operation, die einen gelesenen, vom Aufrufer bestimmten Schlüssel anlegt (`TenantRegistry.insert`,
    Zähler, `RecalculationStore.insert`, `insertActivation`, `CommandStore.put`), als `CONFLICT` erwartet und einen
    anderen `23505` als `UNAVAILABLE`. Zwei gleichzeitige `insert` desselben Mandantensatzes prüft `PERS-CT-11`
    (`TenantRegistryContract`) gegen Adapter und Double; die zweite endet mit `CONFLICT`.

18. **Voreinstellung an Ports ohne Satz, Lesart von „nach `SPEC-341` Nr. 10“ (festgelegt, F49):**
    `JavaCallersTest` `keineOperationTraegtEineVoreinstellung` (`open-iam-api`) prüft vierzehn Ports, für die ein Satz
    „ohne Voreinstellung“ im Wortlaut steht (`SPEC-301` Nr. 8, `SPEC-314` Nr. 8, `SPEC-341` Nr. 10). `SPEC-349` Nr. 7
    und `SPEC-366` Nr. 10 verlangen für `PrincipalLinkPort`, `PrincipalBootstrapPort`, `SourcePort` samt drei Teilen,
    `InventoryPort`, `TargetMappingPort`, `TargetAdoptionPort`, `ProvisioningOrderPort` und die fünf Verträge „Typen und
    Kennungen nach `SPEC-341` Nr. 10“. Lesart A: Der Verweis schließt den Satz zur Voreinstellung ein; dann prüft die
    Schleife alle Ports von `PORTS`. Lesart B: Der Verweis nennt nur Typen und Kennungen; dann bleibt eine
    Voreinstellung an diesen Ports zulässig und der Fall prüft nur die vierzehn. `SPEC-366` Nr. 10 verweist selbst auf
    `SPEC-441` Nr. 10 und `SPEC-181`, was für B spricht (vgl. slice-440 Nr. 7).
    **Festgelegt** (slice-558 §3, F49, 2026-12-18): Lesart A mit `SPEC-341` Nr. 10. Keine Operation der Ports und
    Verträge in `open-iam-api` trägt eine Voreinstellung, auch wo ihre Signaturen allein Typen und Kennungen nach
    dieser Nummer nennen; die Prüfung erfasst jede Operation jedes Ports und Vertrags in `open-iam-api`, und `PORTS`
    führt sie alle. Lesart B ist verworfen: Kotlin- und
    Java-Aufrufer sähen verschiedene Verträge.

19. **Doppelter Relationsschlüssel auf der Altform:** `ObjektUndRelationsspeicherIntegrationTest` „ein doppelter
Schluessel der Relation ist keine RELATION_INVALID“ ruft `RelationStore.insert` zweimal mit derselben Relation auf
`durchstich-objekte.sql` über `PostgresRelationStore()` ohne registrierte Snapshots auf. Der Fall schließt
`StoreViolation` aus. `SPEC-441` Nr. 4 c) verlangt `UNIQUENESS_VIOLATED` für die Eindeutigkeitsverletzung.
`PostgresStores.kt` übersetzt die Eindeutigkeitsverletzung auf dem registrierten Pfad bereits in diesen Code. Lesart A:
Der Portvertrag umfasst die Altform, dann muss auch dort der fachliche Fehler beobachtbar werden. Lesart B: Die Zusage
gilt für den registrierten Pfad, dann bleibt das Orakel zur Altform als technischer Bestandsbeleg abgegrenzt, und die
Zusage wird am registrierten Pfad gehalten. Eingang:
[slice-426](../done/wave-011-testabdeckung/slice-426-integrationsfaelle-der-persistenz-zu-audit-tresor-und-signaturen-taggen.md)
§7 und Verifikation A-2. **Festgelegt** (slice-558 §3, F67, 2026-12-18): Lesart B mit `SPEC-441` Nr. 4 c): Eine zweite
Relation mit derselben `relationId` im Mandanten ist `UNIQUENESS_VIOLATED` mit `relationTypeId`; die Zusage gilt am
registrierten Pfad, eine Bindung ohne registrierte Typen ist keine Bindung nach `SPEC-256` Nr. 3. Der Fall auf der
Altform bleibt ohne Tag; ein Fall über den registrierten Pfad trägt die Stelle, mit derselben `relationId` in einem
zweiten Mandanten als Gegenfall.

20. **Zeile `PERS-CT-12` des Pflichtfall-Katalogs ohne `due`:** Die Zeile `PERS-CT-12` in `SPEC-441` nennt
    `RecalculationStore` mit offenen Einträgen, `unattachedCauses`, `list`, `countQuarantined` und den
    Aktivierungsaufträgen, aber nicht `due`. Die Vertragsfälle `dueSelectsTheDueJobs` und `dueSkipsOwnChanges` in
    `RecalculationStoreContract.kt` (`blf-testing`) laufen als „Teil von `PERS-CT-12`“ gegen das Double in `make test`
    und gegen PostgreSQL in `make integration-test-blf-persistence-postgresql`; ihre Tags zeigen auf `SPEC-441` Nr. 6,
    Absatz zu `due`. Lesart A: Die Zeile nennt `due` mit Aufbau (Fälligkeit, Reihenfolge, Grenze, fremde Sperre,
    eigene Änderung derselben Transaktion) und Orakel nach `SPEC-441` Nr. 6. Lesart B: `due` bekommt eine eigene Zeile
    im Katalog. Eingang: slice-454, Review 2 F-6.
    **Festgelegt** (slice-558 §3, F68, 2026-12-18): Lesart A mit `SPEC-441` Nr. 6: Die Zeile `PERS-CT-12` nennt `due`
    mit Aufbau und Orakel; fällig heißt `nextRunAt` ≤ `now`, abgelaufen `leaseUntil` ≤ `now`, ein gesperrter Auftrag
    wird nicht geliefert; Nr. 6 g) nennt `PERS-CT-12`.

21. **Ende erschöpfter Wiederholungen und zweite Verwendung von `TRANSACTION_MAX_ATTEMPTS`:** `SPEC-401` Nr. 3 c)
    lässt eine Ausführung, die mehr als `TRANSACTION_MAX_ATTEMPTS` Wechsel der Sperre verlangt, „ohne Wirkung mit
    `CONFLICT`“ enden; `SPEC-441` Nr. 2 e) nennt als Ergebnis erschöpfter Wiederholungen `PERSISTENCE_UNAVAILABLE`.
    Beide sind nach `SPEC-401` Nr. 3 e) ein gescheiterter Versuch, und der Kern behandelt `TransactionFailed(CONFLICT)`
    so. Die Zeile von `SPEC-445` nennt allein die „Höchstzahl der Ausführungen eines Transaktionsskripts bei
    `CONFLICT`“, nicht die Grenze der Wechsel. Lesart A: Nr. 2 e) und die Zeile von `SPEC-445` nennen die Grenze der
    Wechsel und ihr Ende mit `CONFLICT`. Lesart B: Nr. 3 c) endet mit dem Code von Nr. 2 e), der Kern folgt. Eingang:
    slice-444, Nachschau F-1 und F-2.
    **Festgelegt** (slice-558 §3, F69, 2026-12-18): Lesart A mit `SPEC-441` Nr. 2 e) und der Zeile von `SPEC-445`:
    Derselbe Wert begrenzt die Wechsel der Sperre; ihr Ende ist `CONFLICT` ohne Wirkung und ein gescheiterter Versuch
    nach `retryPolicy`.

**Schnitt** (2026-12-19, Planner, Einsortierung nach
[slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md); Eingang: der
[Einordnungsbericht](../../../reviews/2026-12-19-slice-558-einordnung-wave-004.md), Zeile slice-448): Die Entscheidung
ist erledigt; die Angleichung über drei Modulgruppen ist zu groß für einen Lauf. Dieser Slice gleicht die Nummern der
Port-Module an, **Nr. 2, 4, 13, 14, 15 und 18** (`blf-api`, `open-iam-api`);
[slice-570](../done/slice-570-abweichungen-von-blf-security-angleichen.md) die Nr. 9 bis 12 (`blf-security`),
[slice-571](../done/slice-571-abweichungen-von-persistenz-und-archiv-angleichen.md) die Nr. 1, 3, 5 bis 8,
16, 17 und 19 bis 21
(Persistenz, Testkit-Verträge, Kern). Die Liste oben bleibt hier
vollständig, weil beide Folge-Slices auf sie zeigen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Nummern 9 bis 12 — [slice-570](../done/slice-570-abweichungen-von-blf-security-angleichen.md);
  die Nummern 1, 3, 5 bis 8, 16, 17 und 19 bis 21 —
  [slice-571](../done/slice-571-abweichungen-von-persistenz-und-archiv-angleichen.md). Schnitt vom
  2026-12-19,
  je Modulgruppe ein Lauf.
- Keine Fälle über die hinaus, die die Festlegung je Nummer nennt (slice-558 §3, F49 bis F69, Spalte „Erwartung für
  den Bau“).
- Keine Änderung der Spezifikation — die Festlegungen stehen je Nummer bei der Nummer (slice-558).
- Kein Tag für Bestandsfälle ohne Kennung, die ein Satz der Spezifikation trägt — das trägt
  [slice-449](../done/wave-011-testabdeckung/slice-449-bestandsfaelle-ohne-kennung-von-api-persistenz-und-archiv-taggen.md).
- Keine Änderung des Lastenhefts — keine dieser Reaktionen steht dort; ein Widerspruch wäre ein Change Request.
- Keine Entscheidung zu den Sätzen anderer Module außer `blf-security` (Nr. 9 bis 12) und `open-iam-api` (Nr. 18) —
  `blf-testing` trägt
  [slice-446](../done/slice-446-abweichungen-zwischen-faellen-und-festlegungen-von-blf-testing-entscheiden.md),
    die
  Typregistrierung und den Katalog
  [slice-444](../done/slice-444-reaktionen-der-typregistrierung-der-schemaabfrage-und-des-snapshot-vergleichs-des-katalogs-festlegen.md),
  die Keycloak-Anbindung und das Testkit
  [slice-440](../done/slice-440-abweichungen-zwischen-faellen-und-festlegungen-der-keycloak-anbindung-und-des-testkits-entscheiden.md);
  keine der Stellen dort ist eine dieser einundzwanzig (`SPEC-441` Nr. 10 b) in slice-440 gilt einem anderen Satz). Nr.
  20 steht hier, obwohl die Fälle in `blf-testing` liegen, weil sie eine Zeile von `SPEC-441` betrifft.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Entscheidung: Je Nummer 1 bis 21 steht eine Festlegung in slice-558 §3 (F49 bis F69); wo die Spezifikation die
      Reaktion nennt, steht sie in `spec/specification.md` (`SPEC-441`, `SPEC-382`, `SPEC-383`, `SPEC-387`, `SPEC-403`,
      `SPEC-128`, `SPEC-236`, `SPEC-446`, `SPEC-256`, `SPEC-470`, `SPEC-222`, `SPEC-314`,
      `SPEC-123`, `SPEC-349`, `SPEC-366`, `SPEC-401`, `SPEC-445`), ohne ADR und Slice im Text.
- [ ] **Angleichung:** Jede Zelle aus §3 hat ihren Fall mit dem genannten Tag und wird unter ihrer Mutation rot; kein
      KDoc dieser Fälle nennt die Festlegung noch als offen oder als „gilt so im Code“.
- [ ] `make gates` grün; die Stempel sind committet; `make spec-abdeckung` endet ohne Befund der Form.
      `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)); ändert der Diff einen Auslöser nach
      `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die E2E-Targets nach Nr. 1 dort.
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
| `Authorization.kt` (`blf-api`) | update | N2: Prüfung und KDoc an `Resource` |
| `ResourceTest`, `EntryTypesTest`, `CauseSetTest`, `ErrorCodeTest`, `RecalculationJobTest`, `AuditIdentityChangesTest`, `AuditSourceAndTargetChangesTest` (`blf-api`) | update | N2 bis N15c |
| `JavaCallersTest.java`, `JavaFremdeSignaturen.kt` (`open-iam-api`, Testquellsatz) | update | P1; Klassenkommentar und `PORTS_MIT_VOREINSTELLUNGSSATZ` entfallen für diesen Fall |
| `docs/user/autorisierung-einrichten.md` | update | N2: zulässige Felder am API-Typ der Policy |
| `harness/README.md`, `harness/sensors/test.md` | update | Geänderte Fälle am Port und Gegenprobe an den öffentlichen Interfaces |
| `tools/repo/ports/signaturstand.txt` | geprüft | `make port-signaturen-check` meldet nach der Prüfung im Konstruktor keine geänderte Signatur. |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix, Stempel aus den Läufen |

**Abgleich am 29.12.2026:** Die Fälle der Nummern 2, 4, 14, 15 und 18 liegen in den genannten Testklassen.
In `ErrorCodeTest` bleibt der Fall zur Konfiguration der Pseudonymisierung aus slice-280 bestehen. Die Fälle zu
früheren JVM-Konstruktoren in Nr. 13 tragen keine Festlegung. P1 nutzt die Klassen des Hauptquellsatzes aus
`publicInterfaces()`. Der gestellte Port liegt im Testquellsatz. N4 prüft den Wert in jedem Eingabetyp, den
`previewDigest` an der Vorschau, die als einziger der Typen dieses Feld trägt. Die neue Vorbedingung in N2
ändert keine Signatur. Die Port-Vertragsfälle, die Freigabe einer inkompatiblen API und die Isolation von
Mandanten bleiben außerhalb des Schnitts. Gelesen wurden auch `SPEC-301` Nr. 3 c) und 8, `SPEC-463` Nr. 1 a)
sowie `SPEC-542` Anmerkung 10 Nr. 6 und 7.

**Matrix nach Klassen:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| N2 | `Resource` je Art: `typeId` und `objectId` je vorhanden und fehlend, 24 Formen; Tag `SPEC-382` Nr. 1 h) an beiden Fällen, `SPEC-383` entfällt | bilden lassen sich allein `OBJECT` mit beiden, `NEW` mit Typ und mit oder ohne Objekt, `ALL_OF_TYPE` und `ANY_OF_TYPE` allein mit Typ, `TENANT` und `RECORD` ohne beide; sonst `IllegalArgumentException` | Unit | Prüfung von `objectId` bei `ALL_OF_TYPE` entfernt; Pflicht bei `OBJECT` entfernt; bei `NEW` verlangt |
| N4 | Textform von `ValidationRequest`, `EvaluationRequest` mit `change`, `AttributeQuery`, `UndeterminedPreview` mit gesetztem Wert und Digest; Tag `SPEC-128` | weder Wert noch `previewDigest` | Unit | je Typ die Textform der Datenklasse; bei `EvaluationRequest` die von `ProposedChange` |
| N14a | `CauseSet` in anderer Reihenfolge, mit anderem `unknown`; Tag `SPEC-402` Nr. 1 | gleich; ungleich | Unit | Vergleich als Liste; `unknown` nicht verglichen |
| N14b | jeder Name von `ErrorCode` gegen genau `[A-Z][A-Z0-9_]*`, dazu Proben `X1`, `X_` und `1X`, `x`, `X-`; Meldung einer `BlfException` ohne eigene; Tag `SPEC-204` Nr. 2 | jeder Name passt; Proben passen bzw. passen nicht; Meldung ist der Name | Unit | Muster des Falls auf `[A-Z][A-Z_]*[A-Z]` zurückgesetzt; Meldung leer |
| N14c | Auftrag aus einer Aktivierung mit fremdem und mit gleichem Paket; Tag `SPEC-004` i) | `IllegalArgumentException`; bildet sich | Unit | Prüfung entfernt; jede Aktivierung abgewiesen |
| N15a | `grantId` bei `TARGET_APPLY`, `MIGRATION` und bei den vier übrigen Phasen; Tag `SPEC-239` Nr. 5 | wirft; bildet sich | Unit | Bedingung entfernt; `grantId` überall abgewiesen |
| N15b | Verweisentfernung mit Systemakteur bei `STARTED`, `COMPLETED` und `REJECTED`; Kontofreigabe bei `EXECUTED` und `REJECTED`; Tags `SPEC-501` Nr. 7 a), `SPEC-483` Nr. 9 d) | wirft bei `STARTED`, `COMPLETED` und `EXECUTED`; `REJECTED` trägt ihn | Unit | allein `STARTED` geprüft; Systemakteur auch bei `REJECTED` verboten |
| N15c | Suchwert nach Änderung des Eingabe- und des Ausgabepuffers; Ausgang außerhalb von `EXECUTED` und `REJECTED`; Tags `SPEC-366` Nr. 3 e) und c) | unverändert; wirft | Unit | Kopie entfernt; Ausgang ungeprüft |
| P1 | jedes Interface aus `publicInterfaces()`; Gegenprobe: ein gestelltes Interface des Testquellsatzes mit Voreinstellung; Tag `SPEC-341` Nr. 10 | kein Befund; Gegenprobe genau ein Befund | Unit | Voreinstellung an einem Parameter von `SourcePortRuns`; Prüfung liest `DefaultImpls` nicht |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-382` Nr. 1 h): Form je Art | N2; `PolicyRequest` gebaut (`PolicyRequestTest`) |
| `SPEC-128`: Textform der vier Typen | N4 |
| `SPEC-402` Nr. 1 / `SPEC-204` Nr. 2 / `SPEC-004` i) | N14a / N14b / N14c |
| `SPEC-204` Nr. 2: Fehlerkatalog | Die Prüfung der Hinweise und Fehlerstellen liegt außerhalb von N14b. |
| F64 | N15a bis N15c |
| `SPEC-341` Nr. 10 | P1 |
| F62 | keine Zelle: keine Zusage, vier Fälle ohne Tag |
| DoD Angleichung | N2 bis P1 |

### Fall → Ziel

Die neue Bezeichnung von N14b deckt auch die Ziffern ab, die das Muster zulässt.

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `ErrorCodeTest` „jeder Code hat einen eindeutigen Namen aus Grossbuchstaben und Unterstrichen“ | `ErrorCodeTest` „jeder Code hat einen eindeutigen Namen im Muster des Fehlerkatalogs“ | Ziel hält alles |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Keine offene Bedingung;
[slice-545](../done/slice-545-eigenaenderungen-mit-positionsbelegen.md),
[slice-419](../done/wave-011-testabdeckung/slice-419-testkommentare-von-api-persistenz-und-archiv-in-tag-form-bringen.md) und [slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md) liegen in `done/`. Der Nutzer hat den Bau nach Angabe des Koordinators am 2026-12-25 freigegeben. [slice-280](../done/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md) ergänzt `ErrorCodeTest.kt`: Wer als Zweiter auf `main` geht, gleicht die Datei ab. Jede Änderung am Hauptquelltext von `blf-api` macht die Stempel aller Einheiten ungültig, die das Modul lesen; laufende Zweige fahren sie nach ihrem Merge
neu. Deshalb geht dieser Slice in einem Stück auf `main`. Das
[Planreview](../../../reviews/2026-12-25-slice-448-plan-review.md) ist eingearbeitet.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Eine Nummer zieht eine Änderung der Schnittstelle eines Moduls über die
  Prüfungen im Konstruktor (F51) hinaus nach sich; dann trennt der Planner sie ab.
- `in-progress` → `open` (blockiert): Ein Fall widerspricht einer Festlegung so, dass sie eine Änderung des
  Lastenhefts verlangt (Change Request).

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Jede der Nummern 2, 4, 13, 14, 15 und 18 hat einen Träger außerhalb des Codes, Hauptcode und Fälle entsprechen ihm,
`make gates` ist grün.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Festlegungen ändern das Ist des Hauptcodes (etwa F51); dann ändern sich die Stempel der Einheit des Moduls und
  jeder Einheit, die es im Klassenpfad nennt, und die drei Integrationsstempel. — **Ausgang:** bei Closure.
- `blf-api` ist Eingang jeder Test-Einheit; eine Änderung von `ResourceTest` oder `EntryTypesTest` ändert alle
  Stempel der Test-Einheiten. — **Ausgang:** bei Closure.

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
Testquellen und Hauptcode von `blf-api`, Testquellen von `open-iam-api`, Stempel und die Matrix
dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-13 durchgegangen. Treffer:
`BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt` — die Klasse dieses Slice;
`BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` — der Tag am Fall, dessen Rumpf die Festlegung nicht nennt (Nr. 2).

Alle berührten Sub-Areas GF.
