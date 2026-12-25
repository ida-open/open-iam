# Slice slice-805: Weitere Beispiele und Schaubilder in der Anleitung zur Komposition

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** — (ohne Welle).

**Bezug:**
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
·
[LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen)
(Dokumentation der Komposition) ·
[LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-QA-31](../../../../spec/lastenheft.md#lh-qa-31--usability-einstieg-und-fehlermeldungen)

**Berührte Spec-Stellen:** `SPEC-428` Nr. 1, 4, 5 und 7 · `SPEC-432` · `SPEC-300` Nr. 2 c) und e) · `SPEC-480` ·
`SPEC-455` · `SPEC-513` — gelesen, nicht geändert.

**Verantwortlich:** Claude (Implementer), Zweig slice-805.

**Autor:** Claude (Planner). **Datum:** 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `docs/user/komposition.md` zeigt auch zu Initialisierung, Anwendungsframework, Mandant, Access Tokens und
Telemetrie ein kurzes Beispiel aus übersetztem Code und erklärt den Aufbau an zwei Schaubildern.

**Herkunft:** Auftrag des Nutzers; Bau freigegeben am 2026-12-25 (nach Angabe des Koordinators).
[slice-742](../done/slice-742-code-beispiele-in-der-anleitung-zur-komposition.md) ließ diese fünf Abschnitte ohne
Beispiel, weil der Code dahinter nicht gebaut ist.

**Ist, geprüft auf `a15a93941`:**

| Abschnitt | Was es auf `main` gibt | Folge für das Beispiel |
|---|---|---|
| Das Framework initialisieren | Port `FrameworkLifecycle` und das Double `MemoryLifecycle`; keine Umsetzung in `src/main`, die baut [slice-522](../open/slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md) | gegen den Port geschrieben, am Double ausgeführt |
| Mit Spring Boot oder Micronaut verdrahten | `blf-spring-boot-starter` und `blf-micronaut` ohne Quelltext; Bibliotheken von Spring und Micronaut weder im Versionskatalog noch in den Prüfsummen; beides trägt [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | rahmenneutral, ohne Bibliothek eines Anwendungsframeworks |
| Den Mandanten eines Aufrufs bestimmen | Port `IssuerRejectionPort` und Double; die Umsetzung baut [slice-745](../open/slice-745-abweisungen-am-aussteller-erfassen-und-begrenzen.md) | beide Bindungen im eigenen Driving Adapter, gegen den Port |
| Access Tokens eines Identity Providers annehmen | `blf-security-oidc` ohne Quelltext; ihn baut [slice-511](../open/slice-511-providerneutrale-authentisierung-bauen.md) | aus Angaben eines bereits geprüften Tokens den Sicherheitskontext bilden |
| Telemetrie und Protokoll anbinden | Port `ObservabilityPort` und Vertragsfälle `OBS-CT`; `blf-observability-otel` ohne Quelltext, ihn baut slice-512 | eigene Umsetzung des Ports |

**Warum ohne Welle:** Der Slice hat keine Closure-Bedingung, die mehr beobachtet als seine DoD (Baseline-Regelwerk
`modul-06-roadmap.md` §Wann Arbeit eine Welle braucht).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine neue Abhängigkeit, auch nicht allein für ein Beispiel — Spring und Micronaut brauchten Pin und Prüfsumme
  (`AGENTS.md` §3.1); das gehört zu dem Slice, der die Integration baut.
- Kein produktiver Code und keine Prüfung von Signaturen im Beispiel zu Access Tokens — ein selbst geschriebener Prüfer
  lüde zum Abschreiben ein; die Prüfung ist Sache von slice-511.
- Kein Beispiel, das `blf-spring-boot-starter`, `blf-micronaut`, `blf-security-oidc` oder `blf-observability-otel`
  aufruft — es ließe sich nicht übersetzen.
- Kein Baustand, keine Planung und keine Chronik in der Anleitung — der Nutzer will sie dort nicht. Was die Tabelle oben
  sagt, steht allein hier.
- Keine Änderung der Spezifikation und keine neue Gate-Regel für den Abgleich der Ausschnitte — wie in slice-742 hält
  ihn das Review.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Beispiele:** Unter `beispiele/` der Referenzanwendung liegt je ein übersetztes und in einem Fall ausgeführtes
      Beispiel zu den fünf Abschnitten aus §1, ohne neue Abhängigkeit. C1 bis C5 sind belegt, ihre Mutationen rot.
- [x] **Schaubilder:** Zwei Mermaid-Bilder mit heller Hintergrundbox: wie Bausteine und Ports zusammenhängen, und ein
      JVM-Prozess gegenüber mehreren Services. Beide sind gerendert angesehen, in heller und dunkler Umgebung; §7 nennt
      das Werkzeug.
- [x] **Anleitung:** Die fünf Abschnitte zeigen ihren Ausschnitt mit dem Link auf die Datei direkt davor. „Ohne
      Provisionierung“ und die Zelle zu `declaredEventTypes` sprechen zuerst von der Komposition des Lesers. Prosa, die
      ein Beispiel oder Schaubild ersetzt, entfällt; keine Aussage und kein Anker geht verloren.

### Abnahme- und Closure-Pflichten

- [x] Satztabelle: §3 stimmt mit dem gebauten Stand überein; jede Zelle hat ihren Fall in der genannten Teststufe und
      wird unter ihrer Mutation rot.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Der Diff ändert Dateien unter `referenzanwendung/` und damit einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7. Die
      Closure fährt alle E2E-Targets nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die nächste Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register), auch für wellenlose Arbeit.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/beispiele/` (`Initialisierung.kt`, `Behaelter.kt`, `Mandantenbindung.kt`, `Anmeldung.kt`, `Telemetrie.kt`) | neu | je Abschnitt eine Datei |
| `referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/beispiele/` (`KompositionsbeispieleTest.kt`, C1 bis C5) | neu | eigene Klasse neben `BeispieleTest`, weil die Fälle keinen Tabellenbestand brauchen |
| `docs/user/komposition.md` | update | Ausschnitte, Links, Schaubilder, zwei Stellen, gekürzter Text |
| `docs/developer/spec-abdeckung.md`, `harness/sensors/test.md`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Ansatz:**

- **Ausschnitt:** wie in slice-742. Höchstens etwa 25 Zeilen, zusammenhängend und wörtlich aus der Datei, ohne Importe
  und ohne gemeinsame Einrückung; keine Marken im Quelltext.
- **Initialisieren:** Eine Funktion ruft `initialize` am übergebenen `FrameworkLifecycle`, gibt `unreachable` und
  `tlsDeviations` des Berichts an die Überwachung der Anwendung, führt die Übergaben des Betreibers aus und nimmt erst
  dann Anfragen an. Bei `InitializationFailed` nennt sie Code und Gegenstand und nimmt keine an.
- **Anwendungsframework:** Eine Klasse mit `starten` und `close`, die ein Container als Bean führt: Sie bekommt das
  `FrameworkLifecycle` übergeben, das die Komposition aus den Ports bildet; `starten` ruft `initialize` vor der
  Bereitschaft, `close` ruft `shutdown`. Der Text sagt: Mit `blf-spring-boot-starter` oder `blf-micronaut` entfällt
  diese Klasse, weil die Integration beide Aufrufe selbst macht. Er behandelt beide gleich.
- **Mandant:** Das Beispiel hält je Aussteller eine nicht leere Liste oder alle Mandanten mit Begründung. Es weist einen
  Mandanten ab, den die Authentisierung nicht ausweist, und einen, für den der Aussteller nicht gilt; allein den zweiten
  Fall gibt es an `IssuerRejectionPort.record`.
- **Access Tokens:** Eingang sind die Angaben eines Tokens, dessen Signatur, Aussteller, Audience, Typ und Laufzeit
  bereits geprüft sind; Typname, KDoc und Text sagen das. Das Beispiel bildet daraus den Sicherheitskontext nach der
  Tabelle „Sicherheitskontext aus dem Token“ und nutzt die Bindung aus dem Beispiel zum Mandanten. `permissions` ist
  ohne benannten Claim leer. `sub` und `iat` sind Pflichtangaben des geprüften Tokens, ihr Fehlen ist Sache der Prüfung.
  Ein Berechtigungsclaim anderen Typs weist den Aufruf mit `ACCESS_DENIED` ab: `ErrorCode` führt `TOKEN_REJECTED` nicht,
  der Code gehört zu slice-511.
- **Telemetrie:** Eine eigene Umsetzung von `ObservabilityPort` mit begrenztem Puffer, die `OBS-CT` ganz besteht. Der
  Ausschnitt zeigt die Annahme ohne Warten und das Verwerfen bei Überlauf; der Empfänger ist eine Funktion.
- **Keine stillen Voreinstellungen:** Aussteller, ihre Mandanten, der Claim der Berechtigungen und die Größe des Puffers
  sind Parameter ohne Voreinstellung. Kein Beispiel enthält Zugangsdaten.
- **Schaubilder:** Form und Farben wie in
  [`auftraege-und-warteschlangen.md`](../../../user/auftraege-und-warteschlangen.md). Alle Adapter einer Art stehen
  gleichrangig, keiner ist hervorgehoben. Das erste zeigt Anwendung, Driving Ports, Kern, Driven Ports und Adapter; das
  zweite stellt beide Betriebsformen nebeneinander, mit genau einer Datenhaltung in beiden und dem Broker allein bei
  mehreren Services.
- **„Ohne Provisionierung“:** Der Leser lässt das Modul der Provisionierung und die Ziele weg; danach, in einem
  Nebensatz, `provisioningEnabled = false` für die Vorlage. Der Satz zu `PORT_NOT_CONFIGURED` bleibt.
- **`declaredEventTypes`:** Die Zelle sagt zuerst, was die eigene Komposition prüft und wem sie die Typen gibt, danach
  den Parameter der Vorlage.
- **Anker:** Überschriften bleiben wörtlich.

**Matrix** (alle Zellen: Unit, `make test`):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| C1 | Initialisierung gelingt; gelingt mit nicht erreichbarem Port; scheitert | Übergaben und Annahme von Anfragen erst nach `READY`, in dieser Reihenfolge; der Port ist gemeldet; bei `InitializationFailed` weder Übergabe noch Annahme, Zustand `CREATED` | Unit an `MemoryLifecycle` | Annahme vor `initialize`; Bericht verworfen; Fehler verschluckt |
| C2 | Behälter startet, startet nicht, hält an | bereit erst nach `initialize`; bei Fehler nicht bereit; `close` führt zu `CLOSED`, auch direkt nach einem gescheiterten Start; ein zweites `close` wirkt nicht | Unit an `MemoryLifecycle` | bereit vor `initialize`; `shutdown` fehlt; `shutdown` nur bei `READY` |
| C3 | Aussteller (Liste, alle, nicht konfiguriert) × Mandant (von der Authentisierung ausgewiesen, nicht ausgewiesen) × Mandant in der Liste (ja, nein); Konfiguration mit leerer Liste oder leerer Begründung | Mandant nur, wenn beide Bindungen gelten, sonst `ACCESS_DENIED`; erfasst allein die Abweisung am Aussteller, mit der `correlationId` des Aufrufs; scheitert das Erfassen, ist es dessen Fehler; ungültige Konfiguration abgewiesen | Unit, Erfassung als Double im Fall | je Bindung einmal ausgelassen; Erfassung fehlt; Erfassung auch bei nicht ausgewiesenem Mandanten |
| C4 | Mandantenclaim (einer, keiner, mehrere) × Zeit (`auth_time`, allein `iat`) × Berechtigungen (Claim nicht benannt, Array, Text mit Leerzeichen) | Felder nach der Tabelle; `TENANT_CONTEXT_MISSING` bzw. `TENANT_CONTEXT_AMBIGUOUS`; ohne benannten Claim leere Berechtigungen, auch wenn `scope` vorliegt; Claim anderen Typs `ACCESS_DENIED` ohne Erfassung; `correlationId` vom Aufrufer | Unit | erster von mehreren Mandanten genommen; `scope` still übernommen; `iat` vor `auth_time`; Bindung vor den Berechtigungen geprüft |
| C5 | `OBS-CT-01` bis `OBS-CT-04` | bestanden | Unit mit `ObservabilityContract` | bei vollem Puffer warten; Fehler des Empfängers durchreichen |

**Mutationen:** gelaufen am 2026-12-25 in Wegwerfkopien, JDK 21; die 18 ersten vor der Nacharbeit zum Review, die
davon berührten in der Verifikation erneut. Ohne Mutation alle Fälle grün, 20 von 20 rot.

- C1: Annahme vor `initialize`; `unreachable` verworfen; `tlsDeviations` verworfen; Fehler verschluckt.
- C2: bereit vor `initialize`; `shutdown` fehlt; `shutdown` nur bei `READY`.
- C3: Bindung an die Anmeldung fehlt; Aussteller ohne Angabe gilt; Liste nicht geprüft; Erfassung fehlt; Erfassung auch
  bei nicht ausgewiesenem Mandanten; leere Liste angenommen; Begründung aus Leerraum angenommen.
- C4: erster von mehreren Mandanten; `scope` still übernommen; `iat` vor `auth_time`; Bindung vor den
  Berechtigungen geprüft.
- C5: Warten bei vollem Puffer; Fehler des Empfängers durchgereicht.

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| DoD Beispiele, je Abschnitt | C1 bis C5 |
| DoD Beispiele: ohne neue Abhängigkeit | Review: kein Diff an `gradle/`, `settings.gradle.kts` und `build.gradle.kts` |
| DoD Schaubilder | Review sieht beide gerendert an und hält sie gegen `spec/architecture.md` |
| DoD Anleitung: Ausschnitt und Link | Review: wörtlich in der verlinkten Datei; das Ziel des Links prüft `make docs-check-host` |
| DoD Anleitung: zwei Stellen | Review |
| DoD Anleitung: keine Aussage geht verloren | Review hält jede gestrichene Zeile gegen die neue Fassung |
| DoD Anleitung: kein Anker geht verloren | `make docs-check-host`; dazu Vergleich der Überschriften vor und nach dem Diff |
| `SPEC-428` Nr. 1, 4, 5 und 7 | C1, C2; die Umsetzung der Schritte: Ausnahme, trägt slice-522 |
| `SPEC-432`: Aufruf durch die Integration | Ausnahme: nicht gebaut, trägt slice-512; C2 zeigt den Weg ohne Integration |
| `SPEC-300` Nr. 2 c) und e) | C3; Mandantenverwaltung und Liste der Mandanten: Ausnahme, der Text der Anleitung bleibt |
| `SPEC-480`: Sicherheitskontext aus dem Token | C4; Prüfung des Tokens: Ausnahme, trägt slice-511 |
| `SPEC-455` | C5 |
| `SPEC-513`: `docs/` ist kein Eingang eines Stempels | Ausnahme: Grenze in §6 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-280](../done/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md) und
[slice-775](../done/slice-775-gestoerten-mandanten-im-prozess-worker-ueberspringen.md) liegen in `done/`, weil
beide `docs/user/komposition.md` ändern. Kein anderer Slice in `in-progress/` nennt in §3 diese Datei (Ort: die Pläne in
`in-progress/`). Der Nutzer hat den Bau freigegeben (§1).

**Berührungen — sie halten den Start nicht an; wer als Zweiter auf `main` geht, zieht nach:**

- [slice-745](../open/slice-745-abweisungen-am-aussteller-erfassen-und-begrenzen.md) ändert denselben Abschnitt zum
  Mandanten und plant dort ein Beispiel. Es zeigt dann allein, wie die Komposition Port und Worker bindet.
- [slice-522](../open/slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md),
  [slice-511](../open/slice-511-providerneutrale-authentisierung-bauen.md) und
  [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) bauen, was hinter den
  Beispielen steht. Der Implementer dort prüft das Beispiel an seiner Umsetzung.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Beispiele und Schaubilder gehen nicht in einem Review durch;
  die Schaubilder und die zwei Stellen gehen dann als eigener Slice voraus.
- `in-progress` → `open` (blockiert): Ein Beispiel braucht eine neue Abhängigkeit oder produktiven Code; der Mensch
  entscheidet, ob der Abschnitt ohne Beispiel bleibt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- **Grenze:** Kein Lauf meldet, wenn Ausschnitt und Datei auseinanderlaufen; das Review hält beide gegeneinander. —
  **Ausgang:** weiter offen. Die Verifikation hat alle 13 Ausschnitte der Seite einmal per Skript verglichen, alle
  wörtlich; für die nächste Änderung gilt das nicht. Das Register führt es in
  [Ausschnitt ohne Abgleich](../observations/BEO-ALL/ausschnitt-der-anleitung-ohne-abgleich/evidence/slice-805.md). Ob
  ein Lauf den Abgleich übernimmt, entscheidet der Nutzer; ein Slice dafür ist nicht angelegt.
- C1 und C2 laufen am Double. Weicht die Umsetzung aus slice-522 davon ab, stimmt das Beispiel nicht mehr. —
  **Ausgang:** weiter offen, übernommen von
  [slice-522](../open/slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md) §3.
- Ein Leser hält das Beispiel zu Access Tokens für die ganze Prüfung und nimmt ungeprüfte Tokens an. —
  **Ausgang:** weiter offen, übernommen von [slice-511](../open/slice-511-providerneutrale-authentisierung-bauen.md) §3.
  Bis dahin steht vor dem Ausschnitt hervorgehoben, dass die Anwendung das Token vorher prüfen muss und was dazu gehört;
  der Typ heißt `GeprueftesToken`. Ob ein Leser den Hinweis beachtet, belegt kein Lauf.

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

**Closure vorbereitet am 2026-12-25; der Slice ist noch nicht geschlossen.** `docs/user/komposition.md` zeigt auch zu
Initialisierung, Anwendungsframework, Mandant, Access Tokens und Telemetrie einen Ausschnitt aus Code, der übersetzt und
in Fällen ausgeführt wird, je mit Link auf die Datei. Zwei Schaubilder zeigen den Aufbau und die Betriebsformen.

- **OFFEN, Einmischen von `main`:** nach dem Merge von slice-804; Matrix und Stempel neu erzeugen, `make stempel-check`
  ansehen, danach die zwei Häkchen dazu in §2.
- **OFFEN, Gates auf dem Endstand:** `make gates`; danach das Häkchen in §2.
- **OFFEN, E2E:** `make e2e-embedded` und `make keycloak-e2e-embedded` nacheinander auf dem Stand für `main`, je mit
  Exit und Commit in der Tabelle „Läufe“; danach das Häkchen in §2.
- **Werkzeug der Schaubilder:** Mermaid 11.16.0 im Browser Chromium, gesteuert mit puppeteer-core 25.3.0. Beide Bilder
  sind aus dem Text der Seite gerendert, je auf hellem und auf dunklem Grund, und angesehen. Die Bilder liegen nicht im
  Repository. Das Werkzeug ist weder gepinnt noch Teil eines Gates; es diente allein der Ansicht.
- **Was hat funktioniert:** Jedes Beispiel läuft in einem Fall. Deshalb ließ sich F-2 im Code beheben und mit einem Fall
  belegen, der ohne die Änderung rot wird.
- **Was ging anders als geplant:** Der erste Stand prüfte im Beispiel zu Access Tokens die Bindung an den Mandanten vor
  den Berechtigungen und erfasste so eine Abweisung zu früh (F-2). Zwei Beispiele ließen einen Schritt aus, ohne es zu
  sagen (F-4, F-6). Alles ist mit `55be8c0b6` behoben.
- **Review und Verifikation:** Das [Review](../../../reviews/2026-12-25-slice-805-review.md) ist frei: F-1 bis F-7 LOW,
  F-8 und F-9 INFO, alle umgesetzt. Die [Verifikation](../../../reviews/2026-12-25-slice-805-verifikation.md) ist frei,
  ohne E2E; ihre 16 eigenen Mutationen sind alle rot. V-1 (INFO) steht in §3.
- **Lerneintrag, benannte Lücke:** Ein grüner Fall belegt, dass das Beispiel tut, was es tut, nicht dass es vollständig
  ist. `FrameworkBean` meldete sich bereit, ohne dass der Leser vom Auswerten des Berichts und von den Übergaben erfuhr;
  `GepufferteTelemetrie` sendet nur, wenn jemand `exportieren` aufruft, und das stand allein im KDoc. Wer eines davon
  abschreibt, hat laufenden Code, dem ein Schritt fehlt. Gefunden hat das erst das Review, als es das Beispiel neben die
  Schritte des Abschnitts hielt.
- **Vorschlag für die Wellen-Closure, nicht eingetragen:** Die Satztabelle eines Beispiels führt jeden Schritt des
  Abschnitts mit seinem Ausgang: im Ausschnitt, im Text daneben als Aufgabe des Lesers benannt oder ohne Bezug.
- **Verkörpert:** nichts; dazu genügt das Register.
- **Beobachtungs-Register:** ein neuer Beleg in
  [Ausschnitt ohne Abgleich](../observations/BEO-ALL/ausschnitt-der-anleitung-ohne-abgleich/evidence/slice-805.md), ein
  neuer Eintrag
  [Beispiel ohne
  Hinweis](../observations/BEO-ALL/beispiel-laesst-schritt-ohne-hinweis-aus/evidence/slice-805.md)
  (F-4, F-6). Die drei übrigen Beobachtungen aus §8 erhalten keinen Beleg. Die übrigen Befunde sind im Slice behoben und
  stehen ohne Eintrag.
- **Folge-Slices:** keiner neu. slice-522 und slice-511 prüfen das Beispiel an ihrer Umsetzung.
- **Drei Paarungen:** Anker entfällt, es ist keine Regel verkörpert. Der Slice hat keine Welle; die nächste
  Wellen-Closure prüft auch ihn (Baseline-Regelwerk `modul-06-roadmap.md` §Wann Arbeit eine Welle braucht) und setzt das
  Häkchen.
- **Risiken aus §6:** alle drei weiter offen; Ausgänge dort.

### Läufe

| Target | Commit | Exit |
|---|---|---|
| `make process-proof-check`, `make test`, `make contract-test`, `make spec-abdeckung` | `1ec8346e6` | 0 |
| `make gates` | `9a6b17c44` | 0 |
| `make spec-abdeckung` nach dem Einmischen von `main` | OFFEN | OFFEN |
| `make stempel-check` nach dem Einmischen von `main` | OFFEN | OFFEN |
| `make gates` auf dem Endstand | OFFEN | OFFEN |
| `make e2e-embedded` | OFFEN | OFFEN |
| `make keycloak-e2e-embedded` | OFFEN | OFFEN |
| `make gates` auf `main` | folgt nach dem Merge | folgt nach dem Merge |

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert den Testquellsatz der
Referenzanwendung und eine Seite der Anwenderdokumentation.

**Vorgelagert — offene Beobachtungen sichten:** Gesichtet am 2026-12-25, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/beispiel-uebernimmt-still-voreinstellungen` (daher keine
Voreinstellungen in §3), `BEO-ALL/aussage-beim-kuerzen-verloren` (daher die Zeile in der Satztabelle),
`BEO-ALL/ausschnitt-der-anleitung-ohne-abgleich` (Grenze in §6) und `BEO-ALL/anleitung-nennt-weg-ohne-fall`.

Alle berührten Sub-Areas GF.
