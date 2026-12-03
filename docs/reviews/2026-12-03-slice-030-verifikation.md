# Verifikation slice-030: Abweichung des Signaturschlüssels bei neuen Mandanten — 2026-12-03

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§1, §3, §6),
[LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f),
[LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) i) und die Befunde des Reviews
([`2026-12-03-slice-030`](2026-12-03-slice-030.md), Stand `9f9b4339`, 0 HIGH, 8 MEDIUM, 6 LOW, 5 INFO). Gegenstand sind
die Spezifikations- und Sichtcommits `a519bd8c`, `9f9b4339`, `1abcd296`, `62eb8615`, `456ec4f3`, `bc2ab528`,
`b581acda`, `0f787514`, die Anleitung (`f7d464ca`, `b581acda`),
[ADR-0087](../plan/adr/0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md) (`3fd3dbe5`,
`e6d8dbaa`, `0f787514`, `b581acda`), die Roadmap (`b6a388e0`, `067c19b4`, `f2cca547`), `slice-129` (`90dbd4e0`) und der
Plan (`377a24a9`, `318c75fb`). Es ist kein zweites Review.

**Vorbehalt:** Der Verifier hat weder gebaut noch reviewt. Keine Aussage einer Commit-Nachricht ist ohne eigenes Lesen
oder eigenen Lauf übernommen. Es lag kein Sensor-Beleg des Implementers vor; gefahren ist `make docs-check-host` (889
Dateien, 0 Befunde, vor diesem Bericht). `make gates` und die Durchstiche sind nicht gefahren: Der Diff berührt allein
Markdown unter `docs/` und `spec/` (selbst geprüft an den Commits des Slice;
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) greift nicht).

**Stand:** `318c75fb`, Arbeitsbaum detached, außerhalb des Repos. **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

**Ergebnis:** Die acht MEDIUM des Reviews sind behoben, F-6 nur zur Hälfte (V-1). Die Liefer-Punkte 1 und 2 der DoD
sind als Festlegung erfüllt, der dritte gilt erst mit der Annahme von
[ADR-0087](../plan/adr/0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md). Die Einarbeitung
nach dem Review (`456ec4f3`, `b581acda`, `0f787514`) hat zwei neue Lücken geöffnet: Der Trigger der Hinnahme zu
`THR-094` nennt eine Messgröße, die die Leistungsmessung nicht liefert (V-1), und der Fall `SEC-111` (c) widerspricht
dem Behalten der bestätigten Antwort, wenn er auf (b) folgt (V-2).

## Zählung

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 0 | 2 | 4 | 5 |

## Befunde

**MEDIUM**

- **V-1 Trigger der Hinnahme zu `THR-094` ohne Messgröße.** Der Trigger in
  [ADR-0087](../plan/adr/0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md) (Hinnahmen und
  Re-Evaluierungs-Trigger) und im Register `THR-094` („die Messgröße ist der Lasttest (`SPEC-203`)“) nennt „Abrufe je
  Sekunde der Datenhaltung im Lasttest belastend“. `SPEC-203` Nr. 1 fährt ein Lastprofil in einem Mandanten, 90 %
  Lesen, 10 % Schreiben; kein Mandant ohne Ereignis kommt darin vor, und der Bericht nennt Perzentile je Operationsart,
  Fehlerrate, Commit-Latenz, Wartezeit am Kettenkopf und die Größen des Rechtezählers, keinen Abruf der Kette (Suche
  nach `isRecorded`, Abruf, „ohne Ereignis“ und Archiv über Nr. 1 bis Nr. 7: nichts außer der WAL-Archivierung).
  „Belastend“ hat keine Schwelle. Der Trigger ist damit auf dem Papier beobachtbar und im Betrieb nie auslösbar; das
  Review (F-6, F-19) hat genau das verlangt, die Einarbeitung (`e6d8dbaa`, `0f787514`) hat den Namen der Messgröße
  geliefert, nicht die Messung. Klasse `last-der-pruefung-beim-laden-ungemessen` des Registers. Träger: Planner,
  entweder `SPEC-203` nennt die Messung (Fall: Mandant ohne Ereignis, Zahl der Abrufe) oder der Trigger nennt eine
  andere beobachtbare Bedingung.
- **V-2 `SEC-111` (c) widerspricht dem Behalten der bestätigten Antwort.** `SPEC-480` Nr. 6 f) (4) lässt den Adapter
  eine bestätigte Antwort je Mandant, Aussteller und Wert bis zum Ende des Prozesses behalten (`456ec4f3`, nach dem
  Review). Der Fall (c) (`1abcd296`) steht im Alphabet hinter (b), nennt keinen Ausgangszustand und erwartet für D
  `PERSISTENCE_UNAVAILABLE` und „kein Token für D akzeptiert“. Folgt (c) auf (b) im selben Prozess P1, hat P1 in (b)
  die Antwort für D bestätigt und behalten; die Kette von D wird nicht mehr gelesen, die Tokens für D sind akzeptiert.
  Der Fall ist dann rot gegen die Spezifikation (Klasse `fall-legt-verstoss-gegen-die-spezifikation-fest`); gelesen als
  „Neustart von P1“ oder „nach (a)“ ist er richtig, steht aber nicht da. Selbst geprüft an `SPEC-480` Nr. 6 f) (4) und
  der Zelle `SEC-111`. Träger: Planner, der Fall nennt den Ausgangszustand von P1 (Neustart oder Stand nach (a)).

**LOW**

- **V-3 Kopf und Nummernabsatz des Plans nennen `THR-094` nicht.** Die „Berührten Spec-Stellen“ nennen `SPEC-113` mit
  `THR-090`, der Absatz „Nummern“ in §3 nennt `THR-090`, `SEC-111` und
  [ADR-0087](../plan/adr/0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md); `THR-094` (seit
  `0f787514` im Register und in der ADR) fehlt in beiden, ebenso die ADR im `Bezug:` des Plans. `slice-129` nimmt
  `THR-091`, `THR-092`; `THR-093` und `SEC-115` (beide im Block von `slice-028`) trägt keiner der beiden Slices. Kein
  Doppelbezug (die Suche nach doppelten Kennungen ist leer), aber die Reservierung ist unvollständig beschrieben.
  Klasse `kopf-des-plans-hinter-diff-und-dod`.
- **V-4 ADR-Index nennt [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) nicht im
  `Bezug`.** Der Kopf von
  [ADR-0087](../plan/adr/0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md) führt seit
  `e6d8dbaa` [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) im `Bezug:`; die Zeile in
  `docs/plan/adr/README.md` nennt vier statt fünf Verweise (der Commit hat den Index nicht berührt).
- **V-5 `acceptsTenant` bei nicht lesbarer Kette ohne Festlegung.** Nr. 6 f) (3) legt `PERSISTENCE_UNAVAILABLE` für den
  Aufruf des Adapters fest; `acceptsTenant(issuer, tenantId): Boolean` hat keinen Fehlerkanal, und weder Nr. 6 f) (2)
  noch die Anleitung sagen, was der Aufrufer bei nicht lesbarer Kette erhält (falsch, also `TOKEN_REJECTED` statt
  `PERSISTENCE_UNAVAILABLE`, oder eine Ausnahme). `SEC-111` (c) prüft allein den Weg über das Token.
- **V-6 `SEC-111` (a) ohne Erwartung für A an P2.** Die Eingabe nennt Tokens „für A und für D an P1 und an P2“, die
  Erwartung nennt für P2 allein D. Für A an P2 (2048 Bit gegen 3000) fehlt das Orakel; die Spezifikation legt es fest
  (Aussteller ohne Abweichung an P2), der Fall sagt es nicht.

**INFO**

- **N-1** `make gates` und die Durchstiche nicht gefahren (Grund oben). Ein rotes Gate ist dadurch nicht
  ausgeschlossen; nichts im Diff wird von einem anderen Gate als `docs-check` gelesen.
- **N-2** Die TLS-Frage ist als Prüfauftrag geführt (Plan §1, §6; Roadmap-Zeile `wave-006-adapter`, Kennung `slice-030`
  `NS5-H-1`, Trigger „liest vor dem Bauen“). Das trägt die Vorgabe der Anweisung. Modul 4 kennt für eine Bedrohung
  allein die drei Ausgänge; der Wortlaut der Roadmap-Zeile („ein Mandant also ohne das Ereignis entsteht“) ist die
  Hypothese einer Bedrohung. Bestätigt die Prüfung sie, braucht sie dann einen Slice in `open/`.
- **N-3** Die Historie-Zeile zu `1abcd296` sagt „ohne Mandanten gilt die Abweichung nie“; die Zeile zu `b581acda`
  ersetzt das (größerer Wert, verschärfende Abweichung gilt). Eine Historie-Zeile ist ein Protokoll und bleibt; wer nur
  sie liest, liest das Überholte.
- **N-4** `THR-090` steht auf „Hoch“ und „gemindert“ mit einem Fall, der nicht läuft
  ([LH-QA-12](../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates): geprüfte Gegenmaßnahme
  erst mit dem Code, wie F-15 des Reviews).
  [ADR-0087](../plan/adr/0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md) sagt zu
  `residualRisk` nichts; die Linie von
  [ADR-0081](../plan/adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md)
  und [ADR-0089](../plan/adr/0089-vernichtung-des-tresorschluessels-beim-betreiber-wechsel-der-zeile-wartet.md) gilt
  für Hoch-Reste, die hingenommen werden; die Hinnahme hier ist `THR-094` (Mittel) und nennt selbst „keine
  Risikoakzeptanz des Security Owners“. Verträglich, nicht widersprüchlich.
- **N-5** Das Review liegt auf `9f9b4339`; `456ec4f3` (Behalten der bestätigten Antwort), `b581acda` (ohne Mandanten
  der größere Wert) und `0f787514` (`THR-094`) sind danach entstanden und von keinem Review gelesen. V-1 und V-2
  stammen aus ihnen (Klasse `korrektur-erzeugt-neue-luecke`).

## Gegenprobe zu den Befunden des Reviews

| Nr. | Wortlaut des Befunds | Stand | behoben |
|---|---|---|---|
| F-1 | TLS-Variante als Bedrohung unter Risiken | Plan §1 und §6: Prüfauftrag, „kein Bedrohungsausgang“; Roadmap Zeile `wave-006-adapter` mit `slice-030` `NS5-H-1` und „liest vor dem Bauen“, dazu Drift-Zeile | ja (N-2) |
| F-2 | Nummernblock von `slice-028` doppelt belegt | Plan §3 „Nummern“ und `slice-129` §3 sagen dasselbe: `THR-090`, `SEC-111`, [ADR-0087](../plan/adr/0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md) bei `slice-030`; `THR-091`, `THR-092`, `SEC-112` bis `SEC-114`, `E2E-056`, ADR 0088 bei `slice-129`; doppelte Kennungen in `THR`, `SEC`, `E2E`, `PERS-CT`, `PSEUDO-E2E`: keine | ja; Rest V-3 |
| F-3 | Wer prüft bei vom Aufrufer genanntem Mandanten | Nr. 6 f) (2): der Aufrufer `permitsTenant`, der Adapter allein `acceptsTenant`; Anleitung Schritt 5 gleich | ja; Rest V-5 |
| F-4 | Rest „Aufruf ohne Mandanten“ dreifach verschieden | Plan §3 Zeile „Aufrufer lässt `acceptsTenant` aus“ (gemindert), Register `THR-090`, ADR, `SPEC-497`, Nr. 6 d) und f) (5), Anleitung: eine Aussage, der größere Wert; kein Widerspruch außer der überholten Historie-Zeile (N-3) | ja |
| F-5 | Neuer Leser von `AuditChainStore` nicht nachgezogen | `SPEC-441` Nr. 7 nennt `IssuerKeyRecordPort` neben Prüfpunkt, Prüfoperation, Restore, Aufbewahrung, Lesen; `Schärft:` der ADR nennt `SPEC-441` und `SPEC-481`, `Bezug:` nennt [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) | ja; Rest V-4 |
| F-6 | Last des Lesepfads ohne Grenze | (4): bestätigte Antwort darf behalten werden, verneinende nicht; Spec, ADR, Register, Plan sagen es gleich; `THR-094` (Mittel) mit Hinnahme und Trigger | zur Hälfte: V-1 |
| F-7 | Anleitung „gleich welcher Prozess ihn anlegt“ | Anleitung „Erfolg“: erhält das Ereignis, „wenn die Abweichung bei seiner Anlage in der Installation steht; legt ihn ein Prozess ohne die Abweichung an, gilt die Grenze unten“ | ja |
| F-8 | DoD sagt Laufzeitverhalten zu | Zeilen 1 und 2: „festgelegt“, „Umsetzung im Adapter und Beleg stehen aus“ mit Träger; §3 „Kein Code“, „nicht rot gesehen“ | ja (DoD unten) |
| F-9 | Träger der Umsetzung des Ports | Roadmap `wave-003-persistenz` nennt `blf-security` mit `IssuerKeyRecordPort`, Drift-Zeile; `wave-006-adapter` mit `SEC-111`; Port in `wave-002-ports` allein im Drift-Log | ja |
| F-10 | Rand zwei abweichende Werte ohne Fall | `SEC-111` (f), Rechnung unten | ja |
| F-11 | Einschränkung am Ort der Regel | Nr. 1 b): „die Werte der Mindestlänge prüft sie nur mit der Teilnahme nach Nr. 6 d)“; `SEC-82` (f) führt L mit 1024 Bit | ja |
| F-12 | Port-Aufzählung der Sicht | `architecture.md` Zeile „Driving Ports“ nennt `IssuerKeyRecordPort` (`ARC-055`) | ja |
| F-13 | Fehlerursache in der Anleitung | Zeile `PERSISTENCE_UNAVAILABLE`: „oder die Kette des Mandanten ließ sich nicht lesen“ | ja |
| F-14 | Kopf nennt Nr. 6 d) nicht | Kopf: „Nr. 1 b) sowie Nr. 6 c), d) und f)“, dazu `SPEC-441` Nr. 7 | ja |
| F-15 bis F-19 | INFO | F-15 unverändert (N-4); F-16 durch den Vorbehalt in §3 benannt; F-17 unverändert (Soll-Target); F-18 unverändert; F-19 siehe V-1 | F-16 ja |

**Rechnungen.** `SEC-111` (g): K mit `rsaMinBits` 4096; ohne Mandanten gilt max(3000, 4096) = 4096, ein Token mit 3072
Bit ist `TOKEN_REJECTED`, eines mit 4096 Bit akzeptiert, mit Mandant A und bestätigtem Ereignis ist 3072 Bit ebenso
abgewiesen: stimmt. (e): I mit 2048, ohne Mandanten max(3000, 2048) = 3000, 2048 Bit abgewiesen, 3072 akzeptiert:
stimmt. (f): P1 mit 2048, danach P3 mit 2560, D von P3 angelegt: D trägt allein 2560, A beide; an P1 sind die Tokens
für D abgewiesen (Ereignis 2048 fehlt), für A 2048 und 2560 akzeptiert; an P3 für A und D 2048 abgewiesen, 2560 und
3072 akzeptiert: stimmt. 1024 Bit liegt unter der Grenze von
[LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) i) („nie darunter“); `SEC-111` nutzt
2048, `SEC-82` (e) und (f) nutzen 1024 mit Absicht als ungültigen Wert.

## DoD Zeile für Zeile

Die DoD setzt keine Kästchen der Verifikation; „bestätigt“ ist das Ergebnis dieser Prüfung. Alle Kästchen sind offen,
nichts liegt in `done/`.

| Nr. | Zusage | Beleg (selbst geprüft) | bestätigt |
|---|---|---|---|
| (1) | Ereignis im Audit jedes Mandanten, für den eine Abweichung wirkt, auch bei verschieden konfigurierten Prozessen: festgelegt samt Pflichtfall; Umsetzung und Beleg stehen aus | `SPEC-480` Nr. 6 f) (1) bis (5), `SPEC-497`, Register `THR-090`, `SEC-111` (a) bis (g), `SPEC-053`, `SPEC-096`, `SPEC-098`; Träger `wave-003-persistenz`, `wave-006-adapter` (Roadmap, Zeilen der Wellen und Drift-Log); die Zusage sagt „festgelegt“, kein Laufzeitverhalten (F-8 behoben); Vorbehalt: gilt mit der Annahme von [ADR-0087](../plan/adr/0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md); Rest V-2 | ja, als Festlegung |
| (2) | Pflichtfall der Anlage während der schrittweisen Umstellung (`SEC-111`): festgelegt; Umsetzung und Beleg stehen aus | `SEC-111` in `SPEC-057`: fünf Zellen, `THR-090` und `SEC-111` zeigen aufeinander, sieben Fälle (a) bis (g); `SPEC-098` nennt ihn im Gate-Abschnitt von `make oidc-security-check` (Target nicht im Makefile, Soll-Zustand wie bisher in `SPEC-098`; nicht zugesagt); Rest V-2, V-6 | ja, als Festlegung |
| (3) | Hinnahme zu `THR-094` und Lösung (A) gelten: ADR angenommen | [ADR-0087](../plan/adr/0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md) steht auf `Proposed` (Kopf und Index), Plan §6 und DoD nennen die Zeile offen; Hinnahme mit Trigger vorhanden, Trigger ohne Messgröße (V-1) | **nein**, bleibt offen (bewusst) |
| (4) | `make gates` grün | kein Beleg des Implementers, nicht gefahren; `make docs-check-host` grün | **nein**, kein Beleg |
| (5) | Review durchgeführt, Report liegt vor | `docs/reviews/2026-12-03-slice-030.md` (`3a3714a5`, auf `origin/main`); Stand `9f9b4339`, die Einarbeitung ist nicht gegengelesen (N-5) | ja |
| (6) | Doku-Update in `docs/user/` | `komposition.md`: Konstruktion mit beiden Ports, `acceptsTenant`, Fehlerbild und Ursache, Grenze bei Prozessen mit verschiedenen Werten, Aufruf ohne Mandanten; deckt Nr. 6 f) (1) bis (5) | ja |
| (7) | Closure-Notiz mit Lerneintrag | §7: „offen bis zur Closure“ | **nein** |
| (8) | Beobachtungs-Register fortgeschrieben | keine Datei unter `observations/` nennt `slice-030`; §7 „offen bis zur Closure“ | **nein** |
| (9) | Jedes Risiko aus §6 trägt einen Ausgang | §6 nennt je Risiko einen Ausgang („bei Closure“, „weiter offen bis zur Annahme“, „weiter offen“); §7 „Risiken aus §6“ offen | **nein**, erst bei Closure |
| (10) | Drei Paarungen getragen | Anker, Folge-Slice, Register erst mit der Closure prüfbar | **nein**, erst bei Closure |

**Listen „Benannt statt gebaut“ und „Ausdrücklich NICHT“ (Plan §1, Vorgänger-Slices).** Keine DoD-Zeile sagt zu, was
dort steht: Die TLS-Abweichungen (§1) kommen in der DoD nicht vor; der Code des Adapters, die Umsetzung des Ports in
`blf-security` und der Lauf von `SEC-111` stehen als „stehen aus“. `slice-028` (in `done/`) nennt weder die
Mindestlänge noch `NS5` (Suche ohne Treffer) und bleibt unverändert; `slice-129` hat den Nummernblock verschoben (F-2).
Die Register-Klasse `dod-sagt-ungebautes-zu` trifft die DoD nicht mehr.

## Entscheidungs-Konformität

- **Ausgang je Bedrohung (Modul 4).** `THR-090` **gemindert**: Spezifikation (Nr. 6 f)) und Fall `SEC-111`, Grenze
  `ARC-055`; Fall nicht gelaufen (N-4). Rest „Aufrufer lässt `acceptsTenant` aus“ **gemindert** durch Nr. 6 f) (5) und
  (e), (g). Rest „Ereignis selbst geschrieben“ **bestehende Bedrohung** `THR-003`. `THR-094` **akzeptiert** mit Warum
  und Trigger in der ADR; Trigger ohne Messgröße (V-1). TLS-Variante Prüfauftrag mit Kennung und Trigger (N-2).
- **Register.** `THR-090` und `THR-094` je sieben Zellen (acht Trennstriche, wie `THR-095`), `SEC-111` fünf Zellen
  (sechs Trennstriche, wie `SEC-82`); Registerzeilen, keine Zeilen der Testtabelle.
- **[ADR-0087](../plan/adr/0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md).** Form der
  Vorlage: Kopf mit `Bezug:` und `Schärft:`, Kontext mit der Bedrohung im Wortlaut, Entscheidung, Alternativen A bis E
  mit Pro und Contra, Konsequenzen, Hinnahmen, Fitness Function, Trigger, Geschichte. Fitness Function `SEC-111` mit
  „Nicht rot gesehen“ ehrlich benannt, `make oidc-security-check` als Soll-Zustand. Status `Proposed`; die Änderungen
  `e6d8dbaa`, `0f787514`, `b581acda` verletzen die Hard Rule für `Accepted` nicht (AGENTS.md §3.5). Der Index führt die
  ADR (V-4); alle Verweise lösen auf (`d-check`).
- **Schärft gegen Diff.** Die zwölf genannten Stellen decken die geänderten Stellen; geändert, aber nicht genannt:
  keine.
- **Straten.** Die Suche nach ADR-, Slice- und Wellen-Kennungen über die in `git diff 6adc5ed1 HEAD -- spec`
  hinzugefügten Zeilen: kein Treffer. Das Lastenheft ist im Diff unberührt. Die Historie-Zeilen der Spezifikation haben
  zwei Zellen. Das Ereignis `SECURITY_POLICY_RELAXED` ist nicht neu: `SPEC-123` führt es, das Lastenheft nennt „die von
  der Voreinstellung abweichenden Mindestlängen ... zusätzlich im Audit jedes nicht gelöschten Mandanten, für den der
  Aussteller gilt“ ([LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f)) und
  [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) i) „ein Audit-Ereignis“. Kein neues
  Ereignis, kein Wachstum der Liste.
- **Commit-Nachrichten.** Die Commits des Slice nennen eine `LH-*`-, `ADR-*`- oder `slice-*`-Kennung und keine
  `SPEC-*`- oder `ARC-*`-Kennung.

## Zweitlesen der Commits

- `a519bd8c`: legt Nr. 6 f), `SPEC-497`, `THR-090`, `SEC-111` (a) bis (e), `ARC-055` und den Port im Verzeichnis
  `SPEC-279` und in der Liste von `SPEC-300` Nr. 3 f) fest, das Lastenheft unberührt; die Rechnung von (a) und (b)
  stimmt gegen Nr. 6 a) bis c).
- `9f9b4339`: `SEC-82` (f) prüft von J 2048 und 3072 Bit (2048 `TOKEN_REJECTED`, 3072 akzeptiert), Nr. 6 d) nennt die
  Teilnahme als Voraussetzung der Werteprüfung, die Roadmap trägt den Halbsatz zu `NS5-L-1`; keine Dehnung über
  [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) i) hinaus, da ohne Teilnahme jedes
  Token eines Ausstellers mit Abweichung abgewiesen wird.
- `1abcd296`: trennt Aufrufer und Adapter bei genanntem Mandanten (`acceptsTenant`), fügt (f) zwei abweichende Werte
  und (e) Aufruf ohne Mandanten hinzu; der erste Entwurf von „ohne Mandanten“ ist in `b581acda` ersetzt; der Fall (c)
  ist gegen (4) nicht abgestimmt (V-2).
- `62eb8615`: `SPEC-441` Nr. 7 nennt `IssuerKeyRecordPort` unter den Nutzern von `AuditChainStore` und die Sicht führt
  ihn in der Zeile „Driving Ports“; beide Stellen stimmen mit Nr. 6 f) (1) überein.
- `456ec4f3`: Nr. 6 f) (4) lässt den Adapter die bestätigte Antwort je Mandant, Aussteller und Wert behalten und die
  verneinende nicht; Spec, ADR, Register und Plan sagen es gleich, die Grundlage („die Kette entfernt kein Ereignis vor
  Ablauf der Aufbewahrung“) steht in `SPEC-441` Nr. 7; öffnet V-2.
- `bc2ab528`: Nr. 1 b) sagt „die Werte der Mindestlänge prüft sie nur mit der Teilnahme“ und `SEC-82` (f) führt L mit
  1024 Bit als ungültigen Wert ohne Teilnahme; das Orakel „jedes Token von L `TOKEN_REJECTED`“ stimmt mit Nr. 6 d)
  überein.
- `b581acda`: ohne genannten Mandanten gilt der größere Wert aus 3000 und dem des Ausstellers, eine lockernde
  Abweichung entfällt, eine verschärfende gilt; `SPEC-497`, Register, ADR, Plan, Anleitung und `SEC-111` (e), (g) sagen
  dasselbe, die Rechnung stimmt (oben); die Historie-Zeile zu `1abcd296` ist überholt (N-3).
- `0f787514`: führt `THR-094` (Mittel, Erschöpfung durch verneinte Abrufe) und die Hinnahme in der ADR mit Warum,
  Grenze `ARC-055` und Trigger ein; die Registerform stimmt, der Trigger nennt eine Messung, die `SPEC-203` nicht fährt
  (V-1); der Absatz „Nummern“ des Plans kennt die Kennung nicht (V-3).

## Negativbefunde (gesucht, nicht gefunden)

- Ein Widerspruch zwischen „gilt nur mit genanntem Mandanten“ und „größerer Wert ohne Mandanten“: Suche nach „ohne
  Mandant“, „ohne genannten Mandanten“, `acceptsTenant`, `isRecorded` über `spec/`, `docs/user`, ADR, Plan, Roadmap:
  nur die Historie-Zeile zu `1abcd296` (N-3).
- Eine Doppelung in den Kennungsreihen `THR`, `SEC`, `E2E`, `PERS-CT`, `PSEUDO-E2E` (leer). Lücken: `THR` 080 bis 089
  und 093, `SEC` 102 bis 110 und 115; `THR-080` bis `THR-089` und `SEC-102` bis `SEC-110` bestanden vor dem Slice,
  `THR-091`, `THR-092`, `SEC-112` bis `SEC-114` sind für `slice-129` vorgemerkt, `THR-093` und `SEC-115` hat keiner.
- Eine ADR-, Slice-, Wellen- oder Hash-Kennung in `spec/` (Diff `6adc5ed1` bis `318c75fb`): keine.
- Eine Änderung des Lastenhefts im Diff: keine.
- Eine Datei außerhalb von Markdown unter `docs/` und `spec/` im Diff des Slice: keine; ein Beleg der Durchstiche ist
  nicht verlangt.
- Ein Widerspruch zwischen Anleitung und Nr. 6 f) (Konstruktion, `acceptsTenant`, Fehlerbild, Grenze, Aufruf ohne
  Mandanten): keiner.
- Eine DoD-Zeile, die ein Laufzeitverhalten ohne den Zusatz „festgelegt“ zusagt: keine.
- Ein Hinweis in der ADR oder im Plan auf `residualRisk` für `THR-090`: keiner (N-4).
- Ein Slice in `open/` für die TLS-Frage: keiner (gewollt, N-2).

## Grenzen dieser Verifikation

- Die Durchsicht der Spezifikation gilt den Stellen, die Diff und DoD nennen, nicht der ganzen Datei; Doppelte sind
  über alle genannten Kennungsreihen geprüft.
- Ob ein Adapter nach Nr. 6 f) die Fälle (a) bis (g) besteht, ist nicht erprobt; kein Code liegt vor, und das Target
  `make oidc-security-check` führt das Makefile nicht.
- Ob die Datenhaltung die Abrufe der Kette je Token trägt, ist nicht gemessen (V-1).
- `make docs-check-host` brauchte im Arbeitsbaum die verlinkte Werkzeugablage (`.harness/state`, ausgeschlossen).
