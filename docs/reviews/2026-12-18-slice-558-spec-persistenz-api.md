# Review-Report: slice-558 — 2026-12-18 (Spec-Review Persistenz, API, Archiv und Testkit)

**Review-Art:** Spec-Review nach MR-005, Liefer-Punkt 3 „Persistenz, API, Archiv und Testkit“ (F50 bis F75), vor
jedem Code. Geprüft gegen Lastenheft, die übrigen Stellen der Spezifikation und die Sicht (Widerspruch, Decken-Regel,
Zusage ohne Prüfform), gegen die Fehlerklassen der Reviews zu Liefer-Punkt 1 und 2 und auf Baubarkeit je Zeile.

**Gegenstand:** slice-558, Bereich `3717d191e..f8df81faa` auf dem Zweig `slice-558`, geprüft am Stand `f8df81faa`
allein über `git show` und `git diff`: die Festlegungen in `spec/specification.md` (`SPEC-004` i), `SPEC-440` Nr. 6 d),
`SPEC-441` Nr. 2 a), e), g) (2), h) (1), (2), (4), (5), Nr. 4 a) (3), c), d), Nr. 5, Nr. 6 und g), Nr. 7, Nr. 9 mit
`PERS-CT-12`, `-13`, `-18`, `-28`, `SPEC-443` Nr. 7, `SPEC-446` Nr. 3 g), `SPEC-222` Nr. 2 c), `SPEC-382` Nr. 1 b),
h), Nr. 2 f), `SPEC-402` Nr. 1, Zeile `SPEC-445`, `SPEC-128`, `SPEC-454` Nr. 12 f), `SPEC-455` Nr. 7, `SPEC-532`
Anm. 7 Nr. 1, `SPEC-204` Nr. 2, `SPEC-087`, `SPEC-483` Nr. 9 d), `SPEC-501` Nr. 7 a), `SPEC-314` Nr. 4 c), `SPEC-366`
Nr. 3 c) und e), `SPEC-239` Nr. 5, `SPEC-256` Nr. 1 a) und Nr. 7, `SPEC-299` Nr. 2 c), Historie), die Tabellen
„Festlegungen Persistenz/API/Testkit“ und „Satztabelle Persistenz/API/Testkit“ und §6 des Plans von slice-558 sowie
die nachgezogenen Pläne slice-446, slice-448 und slice-557.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 (`3ec2742b8`) ·
**Modell:** claude-opus-5-5 · **Datum:** 2026-12-18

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

**Eingangs-Kontext** (die Verträge, gegen die geprüft wurde — ohne
diese Liste ist der Lauf nicht reproduzierbar):

- slice-558 §3 (Festlegungen und Satztabelle Persistenz/API/Testkit) und §6
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation),
  [LH-QA-20](../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität),
  [LH-QA-03](../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz),
  [LH-QA-31](../../spec/lastenheft.md#lh-qa-31--usability-einstieg-und-fehlermeldungen),
  [LH-QA-34](../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung)
- Unveränderte Nachbarstellen: `SPEC-441` Nr. 1, Nr. 2 b) bis d), g) (1) und (3), Nr. 3, Nr. 4 b) und e), Nr. 8 a)
  und b); `SPEC-446` Nr. 3 a) bis j); `SPEC-123` Manipulationserkennung a) und b); `SPEC-222` Nr. 1 und Nr. 2 a) bis
  c); `SPEC-401` Nr. 3 c); `SPEC-079`; `SPEC-236` Nr. 8 a) bis g); `SPEC-237` Nr. 4; `SPEC-256` Nr. 1 bis 3;
  `SPEC-280` (Zeile der Port-Contracts); `SPEC-428` Nr. 3; `SPEC-408` Nr. 9; `SPEC-501` Nr. 3 und Nr. 7 b) bis d);
  `SPEC-483` Nr. 9 a) bis e); `SPEC-647` Nr. 5; `SPEC-653`; Zeilen `SPEC-514`, `SPEC-515`, `SPEC-530`; Tabelle der
  Fehlercodes (`INSTALLATION_CONFIGURATION_INVALID`); Verfeinerung Nr. 4 zu
  [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung);
  `spec/architecture.md` unverändert im Bereich
- Code am Stand `f8df81faa`, soweit eine Prüffrage es verlangte: `ErrorCode` und `ErrorCodeTest` (`blf-api`),
  `RecalculationJobTest`, `BindTest` und `bind` in `PostgresStores.kt`, `PostgresRegisteredObjectStore.kt`,
  `ProcessEngineFixture` in `ProcessExecutionContract.kt`, `InitializationFailed` und `ScopeViolation` (`blf-api`),
  der Treiber `org.postgresql:postgresql` 42.7.7 aus `gradle/libs.versions.toml`
- Vorberichte `2026-12-18-slice-558-spec-prozesskern.md`, `-spec-prozesskern-nachschau.md`,
  `-spec-policy-iam.md`, `-spec-policy-iam-nachschau.md`
- `AGENTS.md` (Hard Rules)

---

## Findings

Jedes Finding folgt dem **§Output-Schema des Reviewer-Skills**. Quelle der Spalten:
`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die neue Ausnahme in Nr. 2 a) und `SPEC-446` Nr. 3 g) regeln allein die normale Rückkehr nach einer `RecordViolation`. Ruft `work` nach der Verletzung eine weitere Operation, meldet PostgreSQL `25P02`, das nach dem neuen Nr. 2 h) (5) `UNAVAILABLE` ist und als `PERSISTENCE_UNAVAILABLE` endet; für das Double sagt keine Stelle etwas. Eine `StoreViolation` nach Nr. 4 c) bricht die Transaktion in PostgreSQL ebenso ab, steht aber nicht in der Ausnahme, und `SPEC-237` Nr. 4 zieht nach einer `StoreViolation` von `PseudonymVault.insert` in derselben Transaktion ein neues Token. | Spec-Review Frage 1 (Widerspruch); Prüffrage 4 des Auftrags | `spec/specification.md` · „außer nach einer `RecordViolation` in der Transaktion“ (`SPEC-441` Nr. 2 a)) | ja — gestellter Fall in `PERS-CT-28`-Form mit einer zweiten Operation nach der Verletzung, gegen PostgreSQL und Double | Ausnahme erfasst nur einen Teil derselben Ursache |
| F-2 | MEDIUM | `SPEC-501` Nr. 3 weist Systemkontexte ab, Nr. 7 d) erfasst jede Abweisung von `remove` als `REFERENCE_REMOVAL` mit `REJECTED`, und der neue Satz in Nr. 7 a) verbietet einen Entwurf mit Systemakteur. Die Abweisung eines Systemkontexts lässt sich damit nicht erfassen; eine Umsetzung nach d) schreibt den Systemakteur, eine nach a) endet mit `IllegalArgumentException` statt Abweisung und ohne Ereignis. Dasselbe gilt für `confirmAccountRelease` (`SPEC-483` Nr. 9 a) und d)). | Spec-Review Frage 1 (Widerspruch in einer Stelle); [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) | `spec/specification.md` · „`actor` ist der aufrufende Principal, nie ein Systemkontext (Nr. 3)“ (`SPEC-501` Nr. 7 a)) | nein — kein Gate liest Spec gegen Spec | Abweisung eines Wegs ohne Handelnde widerspricht dem Verbot des Systemakteurs |
| F-3 | MEDIUM | slice-448 Nr. 6 sagt „Der Fall trägt diese Stelle“ für `BindTest`. Der Fall prüft das interne `bind`, das jeden `PseudonymizedValue` abweist; `pageByValue` setzt die Form vorher in Text um (`PostgresRegisteredObjectStore.kt`), und der neue Satz nimmt bei `TOKENIZED` gerade einen `PseudonymizedValue` an. F65 führt dasselbe `BindTest` als intern ohne Tag. Der Tag ordnete der Stelle einen Fall zu, der den Vertrag nicht ruft und das Gegenteil des Satzes prüft. | Maintainability; Spec-Review Frage 4 (Prüfbar) | slice-448 · „vergleicht `COLUMN` die Formen aus `equalityForms` mit dem Text der Form in der Spalte. Der Fall trägt diese Stelle.“ | ja — `make spec-abdeckung` führt den Fall dann unter `SPEC-441` Nr. 4 a) (3) | Verweis auf einen Aufrufer, der den Vertrag nicht ruft |
| F-4 | MEDIUM | `SPEC-454` Nr. 12 f) nennt die „Felder“ von `ProcessEngineFixture` und den Fall „fehlt eines“. `ProcessEngineFixture` ist eine Schnittstelle mit zwei nicht wahlfreien Methoden; ein fehlendes Mittel lässt sich nicht bilden. F75 erwartet „Fall ohne Feld: `ERROR` nicht ausführbar“, slice-446 §3 sagt für dieselbe Datei „die Signatur bleibt“. Die Erwartung und ihre rote Mutation sind so nicht baubar. | Spec-Review Frage 4 (Prüfbar); Prüffrage 4 des Auftrags | `spec/specification.md` · „Die Felder von `ProcessEngineFixture` im Testkit sind bei jedem Adapter Pflicht; fehlt eines“ (`SPEC-454` Nr. 12 f)) | nein | Festlegung setzt eine Form voraus, die der Plan ausschließt |
| F-5 | MEDIUM | Die rote Mutation „Muster ohne Ziffern: Fall rot“ zu F63 wird nicht rot: Kein Wert von `ErrorCode` trägt eine Ziffer, und der heutige Fall prüft schon `[A-Z][A-Z_]*[A-Z]`, also ohne Ziffern, und ist grün. slice-448 §3 verlangt, die roten Mutationen in einem eigenen Arbeitsbaum rot zu sehen. | Prüffrage 4 des Auftrags; Skill: Tragende Stelle ohne Fall | slice-558 §3 · „Muster ohne Ziffern: Fall rot“ (F63) | ja — Mutation in einem eigenen Arbeitsbaum, `ErrorCodeTest` | Genannte Mutation färbt den Fall nicht rot |
| F-6 | MEDIUM | Für `append` mit `scope` `INSTALLATION` und einem Ereignis von A nennt `PERS-CT-18` nicht den Geltungsraum von `execute`. In `execute(TENANT(A))` scheitert der Aufruf nach Nr. 2 g) vor `seal`, und die Mutation „Prüfung nach `seal` entfernt“ bleibt für ihn grün. Das Orakel der drei neuen `append` nennt zudem keine Prüfung der Meldung; dass sie keinen Mandanten nennt (Nr. 2 g) (2)), prüft der Fall für die Ausnahme nach `seal` nicht. | [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung); Spec-Review Frage 4 | `spec/specification.md` · „und mit `scope` `INSTALLATION`, dessen `seal` ein Ereignis von A liefert“ (`PERS-CT-18`) | ja — Mutation „Prüfung nach `seal` entfernt“ gegen `PERS-CT-18` | Mandantenfall lässt die trennende Eingabe offen |
| F-7 | MEDIUM | „die keine nicht erreichbare Infrastruktur anzeigt“ nennt kein Merkmal, an dem der Bericht das erkennt. Ein `TransactionFailed` mit `UNAVAILABLE` in einem Fall der Persistenz-Ports liest ein Leser als Anzeige (`ERROR`), ein anderer als unerwartete Ausnahme des Adapters (`FAIL`); zwei Testkits geben verschiedene Berichte. | Spec-Review Frage 4 (Prüfbar) | `spec/specification.md` · „die keine nicht erreichbare Infrastruktur anzeigt, ist `FAIL`“ (`SPEC-087`) | nein | Einstufung an ein Merkmal ohne Kriterium gebunden |
| F-8 | LOW | F71 begründet mit „pgjdbc schreibt still fest, d1 steht“ und verwirft „stilles Festschreiben (heutiges Treiberverhalten)“. PostgreSQL beantwortet `COMMIT` nach einem Abbruch mit `ROLLBACK`, der Treiber 42.7.7 meldet das nicht; slice-557 §1 sagt richtig „geht sein Commit verloren“. Ohne Merker wird der Fall rot, weil `execute` nicht wirft, nicht weil d1 steht. | Maintainability | slice-558 §3 · „Merker entfernt: pgjdbc schreibt still fest, d1 steht, Fall rot“ (F71) | ja — Mutation „Merker entfernt“ gegen `PERS-CT-28` | Plan begründet mit falschem Verhalten eines Fremdsystems |
| F-9 | LOW | `SPEC-401` Nr. 3 c) ist jetzt in Nr. 2 e) und in der Zeile `SPEC-445` als zweite Verwendung genannt. Die Zeile führt damit zwei Verwendungen auf; `SPEC-647` Nr. 5 und `SPEC-653` (Wiederholung der Auswertung) verwenden denselben Wert und stehen dort nicht. | Spec-Review §Vollständige Zuordnung | `spec/specification.md` · „und der Wechsel der Sperre je Ausführung eines Prozessschritts (SPEC-401 Nr. 3 c))“ (Zeile `SPEC-445`) | nein | Unvollständige Aufzählung |
| F-10 | LOW | Die Zeile [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) in `SPEC-280` führt „`PERS-CT-01` bis `PERS-CT-26`“; der neue `PERS-CT-28` (wie schon `PERS-CT-27`) fehlt in der Rückverfolgbarkeit. | Spec-Review §Vollständige Zuordnung | `spec/specification.md` · „`PERS-CT-01` bis `PERS-CT-26` (SPEC-441 Nr. 9)“ (`SPEC-280`) | nein | Unvollständige Aufzählung |
| F-11 | LOW | Die Zeile `PERS-CT-28` steht ohne die Einrückung des Listenpunkts Nr. 9; die übrigen Zeilen der Tabelle sind um drei Zeichen eingerückt. Gerendert endet die Tabelle vor ihr, und die Zeile steht außerhalb des Pflichtfall-Katalogs. | Maintainability | `spec/specification.md` · „\| `PERS-CT-28` \| `RecordStore` über die Probetabellen“ | ja — gerenderte Ansicht | Tabellenzeile außerhalb ihrer Tabelle |
| F-12 | LOW | F53 („Verworfen“) und §6 stützen die Textform auf [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) („Fehlermeldungen“). Diese Anforderung betrifft das Auslesen durch einen nicht autorisierten Akteur; der genannte Weg (Ausnahme und Debugger ins Log) ist Telemetrie nach [LH-QA-03](../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz). | Spec-Review Frage 1 (Lastenheft-Wortlaut) | slice-558 §6 · „die Textform in F53“ (mit Link auf die Anforderung und „Fehlermeldungen“) | nein | Begründung zitiert den falschen Punkt des Lastenhefts |
| F-13 | LOW | Die Menge der Textform nennt vier Typen; der Grund in F53 („die Textform gelangt über Ausnahmen und Debugger in Logs“) trifft jeden Typ der Port-Module, der Attributwerte trägt, etwa `ObjectInstance` (`SPEC-441` Nr. 4) und `Record` (`SPEC-446` Nr. 3). Warum die übrigen ausgenommen sind, sagt keine Stelle. | Maintainability | `spec/specification.md` · „Die Textform (`toString`) der Eingaben der Laufzeit“ (`SPEC-128`) | nein | Menge enger als ihr Grund ohne Abgrenzung |
| F-14 | LOW | `SPEC-441` Nr. 2 g) (1) sagt von `ScopeViolation` „sie gilt für jeden Speicher dieses Abschnitts und den `RecordStore`“. Der neue Satz in `SPEC-440` Nr. 6 d) lässt `AuditWriter` in `blf-security`, keinen Speicher, sie werfen; die Erweiterung steht nicht an der Regel. | Spec-Review Frage 1 (Widerspruch) | `spec/specification.md` · „sonst `ScopeViolation` (SPEC-441 Nr. 2 g))“ (`SPEC-440` Nr. 6 d)) | nein | Ausnahme steht nicht an der allgemeinen Regel |
| F-15 | LOW | „Felder nach SPEC-128: `operation`, `correlation_id`, `tenant_id`, `action`, `outcome` und `result`“ liest sich abschließend, lässt `timestamp` und `duration_ms` aus und nennt `tenant_id` ohne die Bedingung von `SPEC-128`; `decideInstallation` hat keinen Mandanten. | Maintainability | `spec/specification.md` · „als Eintrag mit den Feldern nach SPEC-128: `operation`, `correlation_id`, `tenant_id`“ (`SPEC-382` Nr. 1 b)) | nein | Unvollständige Aufzählung |
| F-16 | LOW | Der erste Satz entzieht den Digest jeder Aufzeichnung, „in deren Inhalt Werte des Objekts eingegangen sind“; der neue Satz entzieht auch eine, „deren Inhalt keinen Wert des Objekts trägt“. `SPEC-440` Nr. 6 e) bildet `subjects` gerade aus den eingegangenen Werten; „aus einem früheren Stand“ ist nicht bestimmt. | Spec-Review Frage 1 (Widerspruch in einer Stelle) | `spec/specification.md` · „auch eine aus einem früheren Stand, deren Inhalt keinen Wert des Objekts trägt“ (`SPEC-443` Nr. 7) | nein | Widerspruch zwischen Sätzen derselben Stelle |
| F-17 | LOW | „bei jeder Bindung des Speichers, auch ohne registrierte Typen“ ist die einzige Stelle, die eine Bindung ohne registrierte Typen nennt; Tabellen der Relationen entstehen nach `SPEC-256` Nr. 3 aus registrierten Typen. Der Satz bildet die Altform des Durchstichs ab (slice-448 Nr. 19). | Spec-Review Frage 3 (Stand statt Zielbild) | `spec/specification.md` · „auch ohne registrierte Typen“ (`SPEC-441` Nr. 4 c)) | nein | Stand statt Zielbild |
| F-18 | LOW | „etwa den Bereichsregeln der Zeitspalten der Outbox“ verweist auf Regeln, die keine Stelle festlegt; `SPEC-441` Nr. 5 überlässt die Form der Spalten dem Adapter. | Maintainability | `spec/specification.md` · „etwa den Bereichsregeln der Zeitspalten der Outbox“ (`SPEC-256` Nr. 1 a)) | nein | Verweis auf eine Festlegung, die nicht besteht |
| F-19 | LOW | „ein `23505`, den kein Speicher … übersetzt (gleichzeitiges Anlegen desselben Schlüssels nach d))“: d) nennt Zähler, Auftrag und `commandId`; wörtlich wird auch ein deterministischer Doppelschlüssel, etwa eine zweite `eventId` der Outbox, zu `CONFLICT` und wiederholt. Ob die Klammer die Menge begrenzt oder erläutert, sagt der Satz nicht. | Spec-Review Frage 1 | `spec/specification.md` · „den kein Speicher in eine Verletzung nach Nr. 4 c) oder SPEC-446 Nr. 3 g) übersetzt“ (`SPEC-441` Nr. 2 h) (5)) | nein | Quantor weiter als seine Grundmenge |
| F-20 | LOW | Die Startbedingung von slice-557 schützt allein `MemoryDatabase.kt`; §3 ändert jetzt auch `PostgresUnitOfWork`, und slice-448 ändert `PostgresUnitOfWorkTest` und den Vorrat (Nr. 17). | Maintainability (`v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang) | slice-557 · „kein Slice in `in-progress/` ändert `MemoryDatabase.kt`“ | nein | Startbedingung deckt erweiterten Umfang nicht |
| F-21 | LOW | Die Satztabelle nennt „Geschlossene Mengen … in den Zeilen F53, F54, F64 und F66“; ihre Mengen stehen bei `SPEC-441` Nr. 4 d) (F54), `SPEC-382` Nr. 1 h) (F51), `SPEC-128` (F53) und `SPEC-366` Nr. 3 c) (F64). F51 fehlt in der Aufzählung, F66 trägt keine Menge in der Tabelle. | Maintainability | slice-558 §3 · „stehen mit ihren Treffern in den Zeilen F53, F54, F64 und F66“ | nein | Unvollständige Aufzählung |
| F-22 | LOW | slice-448 Nr. 18 trägt im Titel weiter „(Frage an den Architect)“, obwohl F49 sie festlegt; §3 führt `docs/plan/adr/` als „neu (bedingt)“, obwohl slice-558 §3 für F49 bis F69 keine ADR festlegt. | Prüffrage 5 des Auftrags | slice-448 · „(Frage an den Architect)“ | nein | Architect-Teil im Plan stehen geblieben |
| F-23 | INFO | F62 hält [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) und [LH-QA-20](../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität) (Vergleich gegen die letzte freigegebene Version) und `SPEC-079` („Noch nicht freigegebene Erstversionen besitzen keine fiktive Referenzversion“). Der Satz steht im Abschnitt des Werkzeugs, nicht bei `SPEC-079`. | Maintainability | `spec/specification.md` · „Vor dem ersten Release sagt die Spezifikation keinen früheren Konstruktor“ (`SPEC-532` Anm. 7 Nr. 1) | nein | Aussage zur Kompatibilität außerhalb ihrer Stelle |
| F-24 | INFO | Für einen Klartext bei `COLUMN` und einem Attribut mit `TOKENIZED` sagt `SPEC-441` Nr. 4 a) (3) nichts; der Anwendungsfall bildet die Form vorher (`SPEC-238` Nr. 2), ein Weg mit Klartext ist nicht bekannt. | Maintainability | `spec/specification.md` · „Bei einem Attribut mit `TOKENIZED` nimmt `COLUMN` die Formen aus `equalityForms`“ | nein | Gegenrichtung einer Fallunterscheidung ungenannt |

## Antworten auf die Prüffragen

1. **Lastenheft sticht.** Die Festlegungen halten
   [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
   [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
   [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
   [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) und
   [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) im Wortlaut; keine verengt oder
   erweitert eine Zusage. „Kein CR“ hält. „Keine ADR“ hält: `ScopeViolation` und `InitializationFailed` liegen schon
   in `blf-api`, `AuditWriter` (`blf-security`) und der Adapter hängen schon an `blf-api`; F50 und F59 ändern weder
   Signatur noch Ausnahmetyp eines Ports, F65 den Ausnahmetyp des Adapters ohne neue Kante, F71 wirft eine Ausnahme
   ohne neuen Typ. Die Begründung zu F53 zitiert den falschen Punkt (F-12).
2. **Lesarten.** F62 ist richtig begründet (F-23). F57 (Form der Spalten beim Adapter), F65 (Meldung frei) und F54
   (lesende Operationen ausgenommen) sind als akzeptierte Negative mit Grund benannt. F71 ist richtig entschieden,
   seine Begründung nennt das Verhalten des Treibers falsch (F-8).
3. **Widersprüche, Decken-Regel, Historie, Sicht.** Kein Spec-Satz des Bereichs nennt ADR, Slice, Welle oder
   Commit-Hash; die Historie nennt allein Stellen. Die Sicht braucht keine Änderung. Widersprüche zu ungeänderten
   Stellen: F-1, F-2, F-14, F-16.
4. **Baubarkeit und rote Mutationen.** Nicht baubar: F-4. Nicht rot: F-5; für einen Teil von `PERS-CT-18`: F-6. Offene
   Frage des Gebiets: F-1, F-7.
5. **Pläne.** Der Architect-Teil ist in slice-446 und slice-557 entfernt, in slice-448 bis auf F-22. Die
   Startbedingungen sind stimmig bis auf F-20.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| F50 (`SPEC-441` Nr. 2 g) (2), Nr. 7, `PERS-CT-18`) | geprüft, ohne Befund außer F-6: Ausnahme steht an der Regel; Rückrollen nach Nr. 2 a) deckt den angelegten Kopf; mit `SPEC-123` a) (1) vereinbar |
| F51 (`SPEC-382` Nr. 1 h)) | geprüft, ohne Befund: Menge der sechs Arten vollständig, mit `SPEC-384` (Prüffall `RECORD` ohne `typeId`) vereinbar |
| F52, F65, F66 (`SPEC-441` Nr. 2 h) (1) bis (5)) | geprüft, ohne Befund außer F-1, F-19: `SPEC-428` trägt `parameter`, Zeilen `SPEC-514`, `SPEC-515`, `SPEC-530` nennen den Code; Zustände decken d) |
| F53 (`SPEC-128`) | geprüft, ohne Befund außer F-12, F-13 |
| F54 (`SPEC-441` Nr. 4 d)) | geprüft, ohne Befund: jede entfernende Operation mit `limit` der Spezifikation steht in der Menge, auch der Tresor (`SPEC-236` Nr. 8 g)) |
| F55 (`SPEC-441` Nr. 4 a) (3)) | geprüft, ohne Befund außer F-3, F-24 |
| F56 (`SPEC-256` Nr. 1 a)) | geprüft, ohne Befund außer F-18: Hilfe des Adapters nach dem Einleitungssatz von `SPEC-256`, mit [LH-QA-34](../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung) vereinbar |
| F57 (`SPEC-441` Nr. 5, `PERS-CT-13`) | geprüft, ohne Befund: Abgrenzung zu `DATETIME` an der Stelle; Mutation `timestamptz` rot |
| F58 (`SPEC-222` Nr. 2 c)) | geprüft, ohne Befund: Rückrollen der Aufbewahrung nach `SPEC-123` c) folgt |
| F59 (`SPEC-440` Nr. 6 d), `SPEC-314` Nr. 4 c)) | geprüft, ohne Befund außer F-14: keine Bruchzahl in den Definitionen nach `SPEC-308` Nr. 1 und `SPEC-423` Nr. 1 |
| F60, F61 (`SPEC-382` Nr. 1 b), Nr. 2 f)) | geprüft, ohne Befund außer F-15 |
| F62 (`SPEC-532` Anm. 7 Nr. 1) | geprüft, ohne Befund außer F-23 |
| F63 (`SPEC-402` Nr. 1, `SPEC-204` Nr. 2, `SPEC-004` i)) | geprüft, ohne Befund außer F-5: Muster aus `SPEC-204` Nr. 2; Meldung neben `hint` mit [LH-QA-31](../../spec/lastenheft.md#lh-qa-31--usability-einstieg-und-fehlermeldungen) vereinbar |
| F64 (`SPEC-239` Nr. 5, `SPEC-366` Nr. 3 c), e), `SPEC-483` Nr. 9 d), `SPEC-501` Nr. 7 a)) | geprüft, ohne Befund außer F-2: Liste der Ausgänge mit `SPEC-408` Nr. 9 c) vereinbar |
| F67 (`SPEC-441` Nr. 4 c)) | geprüft, ohne Befund außer F-17: Schlüssel `[tenant_id, relation_id]` (`SPEC-256` Nr. 3), keine Auskunft über einen anderen Mandanten |
| F68 (`SPEC-441` Nr. 6, `PERS-CT-12`) | geprüft, ohne Befund: Grenzen gleich `now`, Mandant, Sperre, eigene Änderung mit Fall; Mutationen rot |
| F69 (`SPEC-441` Nr. 2 e), Zeile `SPEC-445`) | geprüft, ohne Befund außer F-9: mit `SPEC-401` Nr. 3 c) gleichlautend |
| F70 (`SPEC-443` Nr. 7) | geprüft, ohne Befund außer F-16: Mandant gebunden, `dropDigests` nach `SPEC-441` Nr. 8 b) |
| F71 (`SPEC-441` Nr. 2 a), `SPEC-446` Nr. 3 g), `PERS-CT-28`) | geprüft, ohne Befund außer F-1, F-8, F-10, F-11: Orakel deckt auch das Schreiben vor der Verletzung |
| F72 bis F75 (`SPEC-087`, `SPEC-455` Nr. 7, `SPEC-299` Nr. 2 c), `SPEC-454` Nr. 12 f)) | geprüft, ohne Befund außer F-4, F-7 |
| Satztabelle und Tabelle der Festlegungen | geprüft, ohne Befund außer F-5, F-8, F-21: jede geänderte Spec-Stelle hat eine Zeile |
| slice-446, slice-448, slice-557 | geprüft, ohne Befund außer F-3, F-20, F-22: Festlegung je Nummer vorhanden, Zuordnung Nr. 1 bis 21 zu F49 bis F69 vollständig |
| `spec/architecture.md`, Lastenheft | nicht geändert; Decken-Regel im Bereich geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 7 |
| LOW | 15 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Ausnahme erfasst nur einen Teil derselben Ursache · Abweisung eines Wegs ohne
Handelnde widerspricht dem Verbot des Systemakteurs · Verweis auf einen Aufrufer, der den Vertrag nicht ruft ·
Festlegung setzt eine Form voraus, die der Plan ausschließt · Genannte Mutation färbt den Fall nicht rot ·
Mandantenfall lässt die trennende Eingabe offen · Einstufung an ein Merkmal ohne Kriterium gebunden · Plan begründet mit
falschem Verhalten eines Fremdsystems · Unvollständige Aufzählung · Tabellenzeile außerhalb ihrer Tabelle · Begründung
zitiert den falschen Punkt des Lastenhefts · Menge enger als ihr Grund ohne Abgrenzung · Ausnahme steht nicht an der
allgemeinen Regel · Widerspruch zwischen Sätzen derselben Stelle · Stand statt Zielbild · Verweis auf eine Festlegung,
die nicht besteht · Quantor weiter als seine Grundmenge · Startbedingung deckt erweiterten Umfang nicht ·
Architect-Teil im Plan stehen geblieben · Aussage zur Kompatibilität außerhalb ihrer Stelle · Gegenrichtung einer
Fallunterscheidung ungenannt

**Wiederkehrende Klassen aus Liefer-Punkt 1 und 2** (Regel seit slice-330: Klasse nennen, vollständige Abdeckung
verlangen):

- „Ausnahme steht nicht an der allgemeinen Regel“ (F-14, verwandt F-1) tritt zum dritten Mal auf (Liefer-Punkt 1 F-9,
  Liefer-Punkt 2 F-9 und Nachschau N-5). Der Architect prüft jede Regel, die dieser Liefer-Punkt um einen Fall erweitert
  oder ausnimmt (`ScopeViolation`, Rückkehr von `work`, Prüfung nach `seal`, Einstufung nach SQL-Zustand), daraufhin,
  ob die Erweiterung an der Regel steht.
- „Verweis auf einen Aufrufer, der den Vertrag nicht ruft“ (F-3) tritt zum dritten Mal auf (Liefer-Punkt 2 F-8,
  Nachschau N-4). Der Architect prüft jede Zuordnung „der Fall trägt diese Stelle“ in slice-446 und slice-448 gegen den
  Aufruf, den der Fall tatsächlich macht.
- „Mandantenfall lässt die trennende Eingabe offen“ (F-6) und „Begründung zitiert den falschen Punkt des Lastenhefts“
  (F-12) treten zum zweiten Mal auf, „Quantor weiter als seine Grundmenge“ (F-19) zum vierten. Für sie gilt dieselbe
  Abdeckung über alle Festlegungen F50 bis F75.

Nach `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Pflege ist bei dreimaligem Auftreten der Reviewer-Skill zu
prüfen; das gehört in die Closure von slice-558.

## Verdikt

**Merge-blockierend:** nein — kein Widerspruch zum Lastenheft, keine Verletzung der Decken-Regel und keine Zusage ohne
Prüfform (Regel für Spec-Reviews, slice-382). Die sieben MEDIUM zwingen einen Bau-Slice zu raten (F-1, F-2, F-4, F-7)
oder lassen eine Prüfung ins Leere laufen (F-3, F-5, F-6); sie gehen an den Architect zurück. Die LOW gehen an den
Architect zur Annahme oder Begründung; INFO ohne erwartete Aktion.

**Übergabe:** Findings gehen an den Architect von slice-558 (Rückkante Review → Spezifikation); eine Nachschau prüft
allein die behobenen Findings und die oben genannten Klassen über den ganzen Liefer-Punkt. Die **Finding-Klassen** gehen
in die Closure-Notiz von slice-558 und von dort in den Zähler. Dieser Report ersetzt keine Verifikation.
