# Slice slice-048: Mandantenbindung und Verbote am Keycloak-Ziel

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel),
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) (Scope);
[ADR-0001](../../adr/0001-hexagonale-kotlin-module.md).

**Berührte Spec-Stellen:** `SPEC-453` · `SPEC-220` · `SPEC-141`

**Verantwortlich:** open-iam-w3 (Agent), Zweig slice-048.

**Autor:** Claude Code. **Datum:** 2026-12-01.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Das Keycloak-Ziel des Durchstichs hält die Verbote, die der Weg aus `slice-041` auslässt: Ein Auftrag
erreicht allein die Ziele seines Mandanten, ein Konto eines Programms entsteht nie, und eine Weiterleitung endet mit
dem Grund-Code der Spezifikation.

Löst [CO-002](../../carveouts/CO-002-keycloak-ziel-ohne-mandantenbindung-und-verbote.md) zusammen mit `slice-058` auf,
dazu R-30 von [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) (Review der Closure von
`wave-010-durchstich` F-2).
Gegenstand sind drei Befunde aus `2026-12-01-slice-041-verifikation.md` (Archiv
`docs/plan/planning/done/wave-010-durchstich/archive.zip`), die die Closure von `slice-041` (§7, Folge-Slices) als
diesen Slice vorschlägt:

- V-3 (LOW): Ein gebundenes Ziel gilt für jeden Mandanten mit derselben Geheimnis-Referenz
  ([LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) i)).
- V-2 (LOW): Ein Abgleichswert mit `service-account-` legt einen Keycloak-Benutzer an
  ([LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) f), `SPEC-220` Nr. 8 c)).
- V-5 (INFO): Eine Weiterleitung endet mit `OPERATION_REJECTED` statt mit dem Grund-Code nach `SPEC-141` Nr. 5.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Folgen einer Weiterleitung innerhalb des Zielservers (`SPEC-141` Nr. 5, erster Satz) — `wave-006-adapter`, die den
  Keycloak-Connector vollständig baut. Der Weg folgt nie, Zugangsdaten gehen damit nicht hinaus; dieser Slice ändert
  allein den Grund-Code.
- Konten von Programmen über das Verbot der Anlage hinaus (`SPEC-220` Nr. 8 übrige Buchstaben, Dienstidentitäten) —
  `wave-005-iam` und `wave-006-adapter`; der Weg verwaltet allein Personen, und hier wird nur das Verbot gehalten.
- Zielkonfiguration über die Bindung je Mandant hinaus (`SPEC-453` Nr. 2 und 3, Bindung durch den Betreiber nach
  `SPEC-357`) — `wave-005-iam`; der Weg führt eine Konfiguration je Mandant aus der Komposition.
- `SecretProvider` für den Betrieb und `PORT_NOT_CONFIGURED` an seiner Stelle — `slice-056`.
- Rechtebegrenzung im Ziel (`manage-users` statt feingranularer Rechte) — `slice-058` für die Testinstanz, offene
  Fragen in `slice-006`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Eine Zielkonfiguration und ihre Bindung gelten allein im Mandanten, für den sie übergeben sind (`SPEC-453`
      Nr. 1): Ein Auftrag eines Mandanten erreicht nur dessen Ziele, und ein Mandant kann die Referenz eines anderen
      im Aufruf nicht nutzen (`TargetRef.tenantId` und `access` kommen aus seiner Bindung)
      ([LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) i),
      [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)); Fall mit zwei
      Mandanten und derselben Referenz, rot unter Mutation. Ein Auftrag, dessen Mandant das Ziel nicht bindet, ist ohne
      Zielwirkung `RETRYABLE`, und der Worker läuft für die übrigen Mandanten weiter. Was hinter einer Referenz an
      Zugangsdaten steht und deren Bindung an die Gegenstelle, ist „Benannt statt gebaut“ (§3).
- [x] Ein Abgleichswert mit dem Präfix `service-account-` wird in `apply` vor jedem Aufruf mit
      `MAPPING_VIOLATION` abgewiesen (der Vorab-Abgleich liest zuvor), und in Keycloak entsteht kein Benutzer
      ([LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) f), `SPEC-220` Nr. 8 c));
      durch Test belegt, rot unter Mutation. Eine Vorgabe mit der Standard-Rolle `default-roles-<realm>` ordnet sie
      nie zu (`SPEC-220` Nr. 6 a)); Fall.
- [x] Eine Weiterleitung auf einen anderen Server endet vor dem Folgen dauerhaft mit `SCOPE_VIOLATION`, eine auf
      niedrigere Transportsicherheit mit `TRANSPORT_NOT_SECURED` (`SPEC-141` Nr. 5); durch Test belegt, rot unter
      Mutation.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Pflichtläufe nach [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) auf dem Stand der
      Verifikation (`0988f9a`): `make durchstich`, `make durchstich-keycloak` (zweimal), `make durchstich-ganzer-weg`,
      je Exit 0 (Verifikation, Läufe 1 bis 5).
- [x] R-30 in [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) aufgelöst;
      [CO-002](../../carveouts/CO-002-keycloak-ziel-ohne-mandantenbindung-und-verbote.md) für das Gebaute aufgelöst,
      bleibt `Aktiv` mit der Zeile „Gegenstelle“ (§7).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen, siehe §7 — im Repo **mit** Wellen von der
      nächsten Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `open-iam-provisioning` (`ProvisioningTargetBinding`, `DesiredStateRecorder`, `OrderProcessor`, `ProvisioningWorker`) | update | Die Bindung trägt ihren Mandanten; Sollzustand und Auftrag nutzen nur die Bindungen des eigenen Mandanten (`SPEC-453` Nr. 1); V-3. `ProvisioningWorker` fängt die Ausnahme eines Mandanten und führt `lastFailure` (Verifikation V-1: die Zeile fehlte im Plan, der Diff trägt die Datei) |
| `open-iam-connector-keycloak` (`KeycloakTarget`, `UserGrants` in `Grants.kt`) | update | Abweisung von `service-account-` vor dem Aufruf (`SPEC-220` Nr. 8 c)), Standard-Rolle nie zugeordnet (`SPEC-220` Nr. 6 a)), Grund-Code einer Weiterleitung (`SPEC-141` Nr. 5); V-2, V-5 |
| Komposition der Referenzanwendung (`Basiskomposition.keycloak`) | update | Der Mandant ist der erste Parameter der Zielkonfiguration; ein Ziel eines Mandanten gilt nur dort |
| Tests der drei Module | neu / update | Negative nach [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) i), [LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) f) und `SPEC-141` Nr. 5 |
| `stempel/` (sechs Einheiten der drei Module) | update | Stempel allein aus dem Lauf der Einheit (`AGENTS.md` §3.8), eigener Commit |
| `harness/README.md` §Sensors | update | Die Zeile von `make durchstich-keycloak` nennt die neuen Fälle und [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) |
| Tests und Fixture der Durchstiche (`src/durchstich`) | update | Die Komposition bekommt ihre Mandanten beim Bau; die Fälle ziehen sie aus einem im Voraus gebundenen Vorrat |

Ansatz:

- Vor dem ersten Code hält der Lauf jedes Negative-Kriterium aus dem Bezug gegen den Weg und nennt je Kriterium den
  Fall, der unter seinem Bruch rot wird, oder die Zeile in „benannt statt gebaut“ (Lerneintrag aus `slice-041`).
- Liegen die Fälle allein in `make durchstich-keycloak`, gilt die Entscheidung der Closure von `wave-010-durchstich`,
  welches Target in `make gates` kommt.
- Die Bindung trägt `tenantId` als erstes Feld; `ref()` bildet `TargetRef` mit ihm. `DesiredStateRecorder` gruppiert die
  Bindungen nach Mandant, `OrderProcessor` führt sie unter (Mandant, `targetId`). Die Typen in `open-iam-api` und
  `blf-api` bleiben unverändert (Rückführung nach `next` entfällt).
- `KeycloakTarget.create` weist `service-account-` (ohne Groß-/Kleinschreibung, am Anfang) ab, bevor Kennzeichen, Token
  oder Aufruf entstehen; `UserGrants.plan` bekommt den Realm und nimmt `default-roles-<realm>` nie in die Zuordnung auf.
- `Call.check` leitet eine 3xx-Antwort an `redirectReason` weiter: Die Autorität des Ortes wird im Text gelesen (nicht
  über `java.net.URI`); steht sie nicht als dieser Server fest (Host, bei `https` Port, Port ohne Zahl;
  die Userinfo bis zum letzten `@` zählt nicht zum Host), ist es `SCOPE_VIOLATION`, auch bei zugleich niedrigerer
  Transportsicherheit; ein Ort ohne `https` auf demselben Host `TRANSPORT_NOT_SECURED`, sonst `OPERATION_REJECTED`.
  Der Connector folgt nie.
- Ohne Bindung des Mandanten gibt `OrderProcessor` einen übernommenen Auftrag über `readFailed` frei
  (`SPEC-357` Nr. 5 letzter Satz): `RETRYABLE`, Backoff `PROVISIONING_BACKOFF` (`SPEC-166`), `CONNECTOR_RETRYABLE`
  (`SPEC-139`, „Temporär, ohne Zielwirkung“), der Versuchszähler bleibt, die lesende Wiederholung zählt gegen
  `PROVISIONING_MAX_READ_RETRIES` (`SPEC-210`), kein Aufruf des Ziels; Log mit Mandant und Ziel. `ProvisioningWorker`
  fängt die Ausnahme eines Mandanten, loggt sie mit seiner Kennung und läuft weiter.

### Fälle je Zusage (jeder wird unter dem Bruch rot)

| Zusage | Fall | Weitergabe, die er beobachtet |
|---|---|---|
| Ziel nur im Mandanten ([LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) i)) | `MandantenbindungTest`: Bindung allein für `t-1`; die Meldung für `t-2` ergibt weder Paar noch Auftrag, das Ziel bleibt unberührt | — |
| Auftrag erreicht nur die Ziele seines Mandanten | `MandantenbindungTest`: zwei Mandanten, gleiche `targetId`, gleiche Geheimnis-Referenz, zwei Ziel-Doubles; jeder Auftrag erreicht allein das Ziel seines Mandanten | `TargetRef.tenantId` und `access` kommen mit dem Wert des Auftrags beim Ziel an |
| Auftrag ohne Bindung seines Mandanten | `MandantenbindungTest`: ein gespeicherter Auftrag von `t-2` zu einem Ziel, das nur `t-1` bindet, `RETRYABLE` ohne Versuch, `t-1` bedient, Mandanten in beiden Reihenfolgen; nach neun Läufen `RETRIES_EXHAUSTED`; die Ausnahme eines Mandanten im Worker, beide Reihenfolgen | — |
| Zielkonfiguration der Komposition je Mandant | `BasiskompositionTest`: `keycloak(tenant, …)` trägt den Mandanten in Bindung und `ref()`; `KeycloakDurchstichTest`: Mandant ohne Bindung bekommt keinen Auftrag | `tenantId` von `keycloak` in die Bindung |
| `service-account-` nie anlegen (`SPEC-220` Nr. 8 c)) | `KeycloakTargetVerbotTest`: `apply` ohne Kennung endet `MAPPING_VIOLATION`, kein Aufruf, kein Token, kein `beforeWrite`; Schreibweisen; Grenzfälle `service-accounts`, Namensanfang nicht am Anfang legen an; `KeycloakDurchstichTest`: in Keycloak entsteht kein Benutzer | — |
| Standard-Rolle nie zuordnen (`SPEC-220` Nr. 6 a)) | `KeycloakTargetVerbotTest`: Vorgabe mit `default-roles-ziel` in und außerhalb der Positivliste, auch in anderer Schreibweise: kein Schreiben, Lesen endet `MAPPING_VIOLATION` | `realm` von `Call` in `plan` |
| Weiterleitung (`SPEC-141` Nr. 5) | `KeycloakTargetVerbotTest`: anderer Host, anderer Port, Unterstrich, IDN, `\@`, Port ohne Zahl, IPv6, Standardport, protokollrelativer Ort, anderer Server mit `http`, `http` am selben Host; Ort am selben Server, ohne Autorität, ohne `Location`; lesend, schreibend und beim Token; ein Aufruf, nie ein zweiter | Ort aus dem Header gegen den Endpunkt der Bindung |

### Mutationen (je Zusage mindestens eine; Lauf in einer Wegwerfkopie des committeten Stands)

Die Zahlen unter „Rot“ nennen den Stand des Bauers; der Verifier fuhr 18 eigene Mutationen (alle rot, Verifikation
V1 bis V16 mit V4b und V5b), nicht alle der Tabelle. Jede Mutation lief allein in einer Wegwerfkopie des committeten
Stands (eigener Arbeitsbaum, `make test` bzw. bei D
`make durchstich-keycloak`), eine je Lauf, danach zurückgesetzt. „Rot“ zählt die verschiedenen roten Fälle.
M12 bis M14 gelten dem Stand vor dem Review; ihre Zusagen halten N15 bis N17 am neuen `redirectReason`. Eine Mutation
(Prüfung auf Rückwärtsschrägstrich entfernt) blieb grün, weil die Userinfo-Grenze den Fall deckt; die Prüfung ist
gestrichen.

| Nr. | Mutation (Stelle) | Zusage | Rot |
|---|---|---|---|
| M1 | `DesiredStateRecorder`: Bindungen aller Mandanten statt `bindings[tenantId]` | Ziel nur im Mandanten | 1: `MandantenbindungTest` (Meldung ohne Bindung) |
| D1 | wie M1, gegen Keycloak | Ziel nur im Mandanten | 1: `KeycloakDurchstichTest` (Mandant ohne Zielkonfiguration) |
| M2 | `OrderProcessor`: Bindungen allein unter `targetId` | Auftrag erreicht nur die Ziele seines Mandanten | 2: `MandantenbindungTest` (zwei Mandanten; gespeicherter Auftrag ohne Bindung) |
| M3 | `ProvisioningTargetBinding.ref()`: falscher Mandant im `TargetRef` | Weitergabe des Mandanten | 1: `MandantenbindungTest` (zwei Mandanten; Verifikation V3, allein das Modul `open-iam-provisioning` gefahren). `BasiskompositionTest` (Modul `referenzanwendung`) prüft `ref().tenantId` und ist dem Plan nach ebenfalls rot; der Verifier fuhr ihn nicht, ein roter Lauf ist nicht belegt (V-5) |
| M3b | `ref()`: anderer Zugang (`bindingId`) im `TargetRef` | Weitergabe des Zugangs | 1: `MandantenbindungTest` (zwei Mandanten) |
| M4 | `Basiskomposition.keycloak`: fester Mandant statt des übergebenen | Weitergabe von `tenantId` | 1: `BasiskompositionTest` |
| M5 | `KeycloakTarget.create`: Prüfung auf `service-account-` entfernt | Nie anlegen | 2: `KeycloakTargetVerbotTest` (vor jedem Aufruf; Vorab-Abgleich ohne Treffer) |
| D2 | wie M5, gegen Keycloak | Nie anlegen, kein Benutzer | 1: `KeycloakDurchstichTest` (service-account-) |
| M6 | Präfix mit Groß-/Kleinschreibung verglichen | Nie anlegen | 1: `KeycloakTargetVerbotTest` (Schreibweisen) |
| M7 | `contains` statt `startsWith` | Grenze: nur am Anfang | 1: `KeycloakTargetVerbotTest` (Grenzfälle) |
| M8 | Präfix `service-account` ohne Bindestrich | Grenze: mit Bindestrich | 1: `KeycloakTargetVerbotTest` (Grenzfälle) |
| M8b | Prüfung hinter Kennzeichen und `beforeWrite` | Vor jedem Aufruf | 1: `KeycloakTargetVerbotTest` (vor jedem Aufruf) |
| M9 | `UserGrants.plan`: Standard-Rolle nicht blockiert | Standard-Rolle nie zuordnen | 2: `KeycloakTargetVerbotTest` (in und außerhalb der Positivliste) |
| M10 | Standard-Rolle mit Groß-/Kleinschreibung verglichen | Standard-Rolle nie zuordnen | 1: `KeycloakTargetVerbotTest` (andere Schreibweise) |
| M10b | Standard-Rolle nur bei Nennung in der Positivliste blockiert | Auch außerhalb der Positivliste | 1: `KeycloakTargetVerbotTest` |
| M18 | `plan` im Lesen mit festem Realm `master` | Weitergabe von `call.realm` | 2: `KeycloakTargetVerbotTest` |
| M19 | `plan` in `apply` mit festem Realm `master` | Weitergabe von `call.realm` | 2: `KeycloakTargetVerbotTest` |
| M11 | `Call.check`: Zweig der Weiterleitung entfernt | Grund-Code | 4: `KeycloakTargetVerbotTest` (anderer Server, Transport, schreibend, Token) |
| M15 | `HttpClient` folgt Weiterleitungen (`ALWAYS`) | Nie folgen | 5: `KeycloakTargetVerbotTest` (alle Weiterleitungsfälle) |
| M16 | Token-Antwort ohne `check` (fester Code) | Grund-Code beim Token | 1: `KeycloakTargetVerbotTest` (Token-Endpunkt) |
| M17 | Antwort der Anlage ohne `check` (fester Code) | Grund-Code beim Schreiben | 2: `KeycloakTargetVerbotTest` (schreibend), `KeycloakTargetTest` (409 bei der Anlage) |
| N1 | `OrderProcessor`: Ausnahme statt Freigabe, wenn der Mandant das Ziel nicht bindet | Auftrag ohne Bindung `RETRYABLE` | 3: `MandantenbindungTest` (beide Reihenfolgen, `RETRIES_EXHAUSTED`) |
| N2 | `ProvisioningWorker`: Ausnahme des Mandanten nicht gefangen | Lauf der übrigen Mandanten | 2: `MandantenbindungTest` (Worker), `KontoTest` |
| N3 | Auftrag ohne Bindung endet dauerhaft statt `RETRYABLE` | `RETRYABLE` | 3: `MandantenbindungTest` |
| N4 | Auftrag ohne Bindung zählt die lesende Wiederholung nicht | `SPEC-210` | 3: `MandantenbindungTest` |
| N7 | `redirectReason` liest den Server allein über `URI.host` (Stand vor dem Review) | Unterstrich, IDN, `\@` | 1: `KeycloakTargetVerbotTest` (Ort, den `URI` nicht liest) |
| N8 | Ort am selben Server ergibt `SCOPE_VIOLATION` | `OPERATION_REJECTED` am selben Server | 1: `KeycloakTargetVerbotTest` (selber Server) |
| N9 | Standardport gleich dem Port der Bindung | `https` ohne Port | 1: `KeycloakTargetVerbotTest` (Standardport) |
| N10 | Ort ohne Host ergibt `SCOPE_VIOLATION` | Ort ohne Autorität | 1: `KeycloakTargetVerbotTest` (ohne Autorität) |
| N11 | nicht lesbarer Ort und Antwort ohne `Location` ergeben `SCOPE_VIOLATION` | Ort ohne Autorität | 2: `KeycloakTargetVerbotTest` (ohne Autorität; selber Server) |
| N12 | Transportsicherheit vor anderem Server | Vorrang `SCOPE_VIOLATION` | 1: `KeycloakTargetVerbotTest` (Vorrang) |
| N13 | Punkt am Ende des Hosts nicht abgeschnitten | derselbe Server | 1: `KeycloakTargetVerbotTest` (selber Server) |
| N14 | Userinfo nicht abgeschnitten | derselbe Server | 1: `KeycloakTargetVerbotTest` (selber Server) |
| N15 | Host der Weiterleitung nicht verglichen (neuer Code) | `SCOPE_VIOLATION` anderer Host | 3: `KeycloakTargetVerbotTest` |
| N16 | Port der Weiterleitung nicht verglichen (neuer Code) | `SCOPE_VIOLATION` anderer Port | 3: `KeycloakTargetVerbotTest` |
| N17 | Schema der Weiterleitung nicht geprüft (neuer Code) | `TRANSPORT_NOT_SECURED` | 1: `KeycloakTargetVerbotTest` |

### Benannt statt gebaut

- Folgen einer Weiterleitung innerhalb des Zielservers: der Connector folgt nie; ein Ort am selben Server endet wie
  bisher mit `OPERATION_REJECTED` (`SPEC-141` Nr. 5 erster Satz, `wave-006-adapter`).
- Lücke in `SPEC-141` Nr. 5: Die Spezifikation legt den Vorrang bei einer Weiterleitung auf einen anderen Server
  **und** niedrigere Transportsicherheit nicht fest, und nicht, was „anderer Server“ für einen Ort ohne `https` heißt.
  Der Architect entscheidet: `SCOPE_VIOLATION` gewinnt (Fall); ein Ort ohne `https` gilt am selben Server, wenn der Host
  gleich ist. Die Schärfung der Spezifikation trägt `slice-108`.
- „Vor jedem Aufruf“ (`SPEC-220` Nr. 8 c)) gilt für die Aufrufe von `apply`: Der Vorab-Abgleich (`readState`) liest
  ohne Treffer, danach endet `apply` ohne Aufruf; die Spezifikation nennt ihn selbst als Voraussetzung. Der Fall
  „wird in apply vor jedem Aufruf abgewiesen“ prüft daher allein `apply` (`calls.isEmpty()` nach `apply`); den
  Lesezugriff
  des Vorab-Abgleichs hält ein zweiter Fall (Verifikation V-2). Ein Benutzer mit bekannter Kennung und Namen
  `service-account-…` geht an `change`, nicht an `create`, und ist von der Abweisung nicht betroffen.
- `SPEC-220` Nr. 8 übrige Buchstaben (Erkennen als `serviceAccount`, Finden, Schreiben ohne Attribute, eigener
  Account, Verwaltungsrechte): ein vorhandener Benutzer mit diesem Namensanfang wird wie jeder Benutzer gelesen.
- Zugangsdaten hinter einer Referenz ([LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) i)):
  `SecretProvider.resolve` bekommt allein die Referenz; trägt die Bindung eines zweiten Mandanten dieselbe Referenz,
  löst der Connector sie für beide auf. Gebaut ist, dass ein Mandant die Referenz eines anderen im Aufruf nicht nutzen
  kann. Zwei Träger laut [Roadmap](../in-progress/roadmap.md): die Belegung der Zugangsdaten je Mandant (`SPEC-357` Nr.
  2 a))
  trägt `wave-003-persistenz`, die Bindung an die Gegenstelle („nur gegenüber dieser Gegenstelle“, letzter Satz von
  [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) i)) `wave-005-iam` bei
  `open-iam-provisioning`; `slice-056` bleibt bei den vier Arten und `PORT_NOT_CONFIGURED`. Die Closure
  führt beides als Zeile in [CO-002](../../carveouts/CO-002-keycloak-ziel-ohne-mandantenbindung-und-verbote.md), mit
  der Roadmap als Träger; ein Slice entsteht nicht (Entscheidung des Architects, Verifikation V-4).
- Die Bindung ist die Liste der Komposition. `SPEC-453` Nr. 2 verlangt je Installation eine `targetId`; die Prüfung der
  Liste (doppelte `targetId`, Ziel ohne Eintrag, `CONNECTOR_CONFIGURATION_INVALID`, `PORT_NOT_CONFIGURED`, Nr. 2 und 3)
  trägt `wave-005-iam`. `MandantenbindungTest` nutzt dieselbe `targetId` in zwei Mandanten als Tiefenverteidigung und
  prüft, dass die Bindung selbst den Mandanten trennt.
- Grenze der Komposition: `Basiskomposition.keycloak(tenant, …)` hat keinen `targetId`-Parameter und kann keine
  konforme Liste für zwei Mandanten bilden; ihre Voreinstellung `secret = KEYCLOAK_SECRET` gibt jedem Mandanten dieselbe
  Referenz, was `SPEC-357` Nr. 2 a) in einer Installation abweist. Beides gilt nur im Test und ist im Kommentar der
  Funktion so benannt; keine Prüfung hält es (Träger `wave-003-persistenz` und `wave-005-iam`). Eine Prüfung in der
  Komposition ist nicht gebaut.
- Standard-Rolle in der Vorgabe: Lücke in `SPEC-220` Nr. 6 a) (nennt allein das Urteil von `checkMapping` und „ordnet
  sie nie zu“, nicht den Ausgang am Auftrag); gewählt ist `MAPPING_VIOLATION` wie bei einer unbekannten Art, der
  Architect bestätigt es. Die Schärfung trägt `slice-108`. `checkMapping` selbst ist `wave-006-adapter`.
- Ein Auftrag ohne Bindung seines Mandanten bleibt fällig, bis die Bindung kommt oder `RETRIES_EXHAUSTED` ihn nach
  `SPEC-210` in die Quarantäne führt (Wiederaufnahme zulässig); ein Mandant mit sehr vielen solcher Aufträge belegt die
  Gruppe von `runDue` mit ihnen.
- Fehler der Laufzeit (`java.lang.Error`): `ProvisioningWorker` fängt `RuntimeException` je Mandant, keinen `Error`;
  ein `Error` beendet den Lauf weiter. Bewusst, fail-closed: Er erreicht den Aufrufer unverändert
  (`SPEC-382` Nr. 1 b)), der Prozess endet, der Betrieb startet neu; Richtung in
  [slice-062](../open/slice-062-pruefungen-von-kern-und-regelpaket.md) §6. Keine Lücke, kein Träger.
- `CONNECTOR_RETRYABLE` (`SPEC-139`) ist die Abbildung der Fehlerklasse; der Auftrag speichert den Code nicht
  (`readFailed` schreibt keinen `reasonCode`), kein Fall prüft ihn. Gehalten sind Zustand `RETRYABLE`, Backoff und
  Zähler (Verifikation V-3).
- Der Vergleich des Hosts einer Weiterleitung ist textlich: Ein Ort mit Unicode-Host gilt als anderer Server, auch wenn
  seine Punycode-Form der Host der Bindung wäre.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Closure von `wave-010-durchstich` liegt vor (`wave-010-durchstich-results.md` in
`done/`), und `slice-060` liegt in `done/`; nach `slice-054` und `slice-060` ändert dieser Slice `OrderProcessor.kt`,
`KeycloakTarget.kt` und die Basiskomposition, und der Entzug allein und der Sollzustand nach dem Lebenszyklus gehen vor.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Bindung je Mandant verlangt eine Änderung an Port- oder
  Typdeklarationen in `open-iam-api` oder `blf-api`; die gehört dann in einen eigenen Slice davor.
- `in-progress` → `open` (blockiert — Carveout?): `wave-002-ports` legt den Signaturstand von `ProvisioningTarget` oder
  der Zielkonfiguration anders fest, als dieser Slice ihn braucht.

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

- Was der Weg von Bindung und Connector weiter auslässt, fehlt in der Liste (`BEO-ALL/auslassung-ohne-benennung`) —
  **Ausgang:** entfallen. Review und Verifikation fanden keine Festlegung auf dem Weg, die weder Code noch Liste
  trägt; die zwei Lücken der Spezifikation (Vorrang und „anderer Server“, Standard-Rolle) stehen in der Liste und in
  `slice-108`.
- Eine Sicherung hält im Code ohne Fall, der unter ihrem Bruch rot wird (`BEO-ALL/tragende-stelle-ohne-fall`) —
  **Ausgang:** eingetreten und behoben. Review F-5: vier Stellen von `redirectReason` ohne Fall (X1, X3, X5, X6 grün);
  Fälle N7 bis N17 in §3, Verifikation V11 bis V14 rot.
- Der Rest von V-3 („Zugangsdaten je Mandant“, „Gegenstelle“) hat Träger in der Roadmap, aber keinen Slice in `open/`
  — **Ausgang:** weiter offen, als Zeile in
  [CO-002](../../carveouts/CO-002-keycloak-ziel-ohne-mandantenbindung-und-verbote.md); Träger sind die Zeilen
  `wave-003-persistenz` (Belegung der Zugangsdaten je Mandant, `SPEC-357` Nr. 2 a)) und `wave-005-iam` bei
  `open-iam-provisioning` (Bindung an die Gegenstelle) in [roadmap.md](../in-progress/roadmap.md). Kein Slice, wie die
  Verifikation V-4
  vermerkt: Die Träger sind Wellen-Umfang, nicht ein schneidbarer Slice dieser Zeit.
- Die Closure von `wave-010-durchstich` entscheidet V-2, V-3 oder V-5 anders als mit diesem Slice (Spezifikation
  geändert statt Code) — **Ausgang:** entfallen. Die Spezifikation blieb; V-2, V-3 (für das Gebaute) und V-5 sind mit
  Code gelöst, die zwei Lücken tragen die Schärfung in `slice-108`; §7 trägt keine Zeile `Gegenstand:`.
- Der Auftrag eines Mandanten ohne Bindung bricht den Worker für die übrigen Mandanten ab (Review F-3, Giftauftrag) —
  **Ausgang:** eingetreten und behoben. Der Auftrag endet über `readFailed` `RETRYABLE` ohne Zielwirkung
  (`SPEC-357` Nr. 5, `SPEC-139`), `ProvisioningWorker` fängt die Ausnahme je Mandant; Fälle in beiden Reihenfolgen,
  Verifikation V6, V7, V15, V16 rot.
- Ein Auftrag ohne Bindung läuft nach acht lesenden Wiederholungen in die Quarantäne (`RETRIES_EXHAUSTED`) —
  **Ausgang:** entschieden. `SPEC-210` gilt; ein Fall hält neun Läufe, Wiederaufnahme ist zulässig.
- Keine Metrik für Aufträge ohne Bindung (nur Log mit Mandant und Ziel) — **Ausgang:** benannte Grenze, kein Träger
  nötig; das Log genügt, Metriken gehören der Observability-Welle.
- `Basiskomposition.keycloak` nimmt `secret = KEYCLOAK_SECRET` als Voreinstellung (Review F-7) — **Ausgang:** benannte
  Grenze, im KDoc der Funktion genannt, keine Prüfung hält sie; Träger `wave-003-persistenz` (`SPEC-357` Nr. 2 a)) und
  `wave-005-iam`, beide in der Zeile von CO-002.
- Ein Ort mit Unicode-Host gilt immer als anderer Server, auch wenn seine Punycode-Form der Host der Bindung wäre —
  **Ausgang:** benannte Grenze (§3), ohne Träger; die Folge ist `SCOPE_VIOLATION` statt `OPERATION_REJECTED`, der
  Connector folgt nie.
- Ein Mandant mit sehr vielen Aufträgen ohne Bindung belegt die Gruppe von `runDue` bis zur Erschöpfung —
  **Ausgang:** benannte Grenze (§3), ohne Träger; die Quarantäne begrenzt es nach `SPEC-210`.
- `KontoTest` prüft jetzt `lastFailure` statt des Weiterwerfens: der Worker wirft die Ausnahme eines Mandanten nicht
  mehr — **Ausgang:** eingetreten, Verhaltensänderung benannt.
  [slice-114](../in-progress/slice-114-nacharbeit-zu-konto-und-sollzustand.md)
  Gruppe 1 (F-11) führt das Fangen der Ausnahme im Konto-Pfad noch als offen; der Planner von `slice-114` liest es bei
  Start nach (Aufnahme durch w1, nicht hier geändert).
- Ein `Error` bricht den Worker weiter ab (Verifikation V-3) — **Ausgang:** benannte Grenze, bewusst: fail-closed,
  der Prozess endet (`SPEC-382` Nr. 1 b), [slice-062](../open/slice-062-pruefungen-von-kern-und-regelpaket.md) §6);
  kein Träger.
- `CONNECTOR_RETRYABLE` wird nicht gespeichert und von keinem Fall geprüft (Verifikation V-3) — **Ausgang:** benannte
  Grenze (§3); Zustand, Backoff und Zähler sind rot unter Mutation.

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

**Vorbehalt:** Der Planner schreibt diese Notiz und ist kein Reviewer von ihr; ein anderer Kontext hat sie nicht
gelesen.

- **Ergebnis:** Das Keycloak-Ziel hält die Mandantenbindung (Bindung trägt `tenantId`, Sollzustand und Auftrag nutzen
  allein die Bindungen des eigenen Mandanten), das Verbot von `service-account-` in `apply` und der Standard-Rolle in
  der Vorgabe, und eine Weiterleitung endet vor dem Folgen mit `SCOPE_VIOLATION` oder `TRANSPORT_NOT_SECURED`. Ein
  Auftrag ohne Bindung seines Mandanten ist `RETRYABLE` ohne Zielwirkung. Review (w2) auf `181ad78`/`60c785f`: 0 HIGH,
  7 MEDIUM, 5 INFO; Verifikation (w1) auf `0988f9a`: 0 HIGH, 0 MEDIUM, 2 LOW, 3 INFO, 18 eigene Mutationen alle rot,
  `make gates` und die drei Durchstich-Targets Exit 0 (Pflichtläufe nach
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)).
- **Was hat funktioniert:** Die Fälle je Zusage mit zwei Mandanten, gleicher `targetId` und gleicher Referenz zeigen
  die Trennung durch die Bindung selbst. Das Review las gegen die Spezifikation und fand den Giftauftrag, den Rand
  der Weiterleitung und zwei DoD-Zeilen, die mehr zusagten als der Plan; die Einarbeitung kam vor der Verifikation.
- **Was ging anders als geplant:**
  - Der Plan führte den Ausgang des Giftauftrags als „nicht festgelegt“; `SPEC-357` Nr. 5 letzter Satz legt ihn fest
    (`readFailed`, `RETRYABLE`), und der erste Bau brach stattdessen den Worker ab (F-3).
  - Der Plan las `SPEC-453` Nr. 2 falsch: „je Installation eindeutig“ stand dort, der Plan sagte, die Spezifikation
    lege es nicht fest (F-6). Berichtigt; die Prüfung der Liste ist `wave-005-iam`.
  - Das Quarantäne-Ende der Aufträge ohne Bindung entschied der Architect erst anders und nach der Spezifikation
    (`SPEC-210`: acht lesende Wiederholungen, dann `RETRIES_EXHAUSTED`) richtig.
  - Die Weiterleitung las die erste Fassung am Feld `host` von `java.net.URI`; Unterstrich, IDN und `\@` ergaben
    `OPERATION_REJECTED` (F-4). Die Autorität wird jetzt im Text gelesen.
  - DoD (1) und (2) sagten „auch bei gleichem Wert“ und „vor jedem Aufruf“ zu, wo der Plan es als benannt führte
    (F-1, F-2); die DoD sagt jetzt nur, was gebaut ist.
  - Verifikation V-1, V-2, V-5: Datei-Tabelle ohne `ProvisioningWorker`, Fallname enger als der Satz der DoD, Zahl der
    roten Fälle von M3; in §3 nachgezogen.
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert):** Ein Plan, der
  schreibt „die Spezifikation legt X nicht fest“, nennt die gelesene Stelle mit Nummer und Satz; eine Aussage über
  die Spezifikation ohne Zitat ist die Quelle von F-3 und F-6 gewesen (zwei Fälle in diesem Slice, in beiden stand der
  Satz in der Spezifikation). Der Fall übernimmt sonst die falsche Lesart
  (`BEO-ALL/fall-legt-verstoss-gegen-die-spezifikation-fest`).
  **Benannte Spec-Lücken:** Vorrang bei „anderer Server“ und niedrigerer Transportsicherheit zugleich
  (`SPEC-141` Nr. 5) und Ausgang der Standard-Rolle in der Vorgabe (`SPEC-220` Nr. 6 a)); beide stehen in
  [slice-108](../in-progress/slice-108-spec-luecken-aus-dem-review-von-slice-065.md)
  Punkt 2. Es wurde nichts verkörpert,
  deshalb steht kein Feld `liegt in`.
- **Beobachtungs-Register (`../observations/`):** Je eine Datei `evidence/slice-048.md`, kein Zähler gesetzt:
  - `BEO-ALL/tragende-stelle-ohne-fall` (F-5: vier Stellen der Weiterleitung; behoben)
  - `BEO-ALL/dod-sagt-ungebautes-zu` (F-1, F-2; die DoD berichtigt)
  - `BEO-ALL/kommentar-beschreibt-nicht-den-code` (F-1 KDoc zu `access`, F-4 KDoc zu `redirectReason`; berichtigt)
  - `BEO-ALL/plan-tabelle-neben-dem-code` (V-1, V-5, F-12; nachgezogen)
  - `BEO-ALL/uebergebener-befund-ohne-traeger` (F-1: der benannte Träger `slice-056` trug den Rest von V-3 nicht;
    Zeile in CO-002)
  - `BEO-ALL/waechter-zusage-gilt-am-rand-nicht` (F-4)
  - `BEO-ALL/zugesagte-grenze-als-verstellbarer-default` (F-7; benannte Grenze)
  - `BEO-ALL/fall-legt-verstoss-gegen-die-spezifikation-fest` (F-6)
  - Keine Klasse trifft: F-3 (Fehlerweg des Workers, kein Fall in der Reihenfolge; die Klasse
    `tragende-stelle-ohne-fall`
    meint eine Sicherung im Code, hier fehlte eine Sicherung), F-8 bis F-10, F-12 (Nachzug), V-3.
    `flackernder-fall-unter-last` und `randwert-ohne-fall` fanden Review und Verifikation nicht.
- **Folge-Slices:** keine. Der Rest von V-3 steht als Zeile in CO-002 mit Trägern der Roadmap (`wave-003-persistenz`,
  `wave-005-iam`); die zwei Spec-Lücken in `slice-108`.
- **Carveouts:** [CO-002](../../carveouts/CO-002-keycloak-ziel-ohne-mandantenbindung-und-verbote.md) für das Gebaute
  aufgelöst, bleibt `Aktiv` mit der Zeile „Gegenstelle“ und „Belegung je Mandant“;
  [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-30 aufgelöst mit diesem Slice.
- **Risiken aus §6:** alle mit Ausgang (siehe §6): zwei entfallen, drei eingetreten und behoben oder benannt (F-5,
  F-3, `KontoTest`), eines entschieden (Quarantäne), eines weiter offen mit Träger (Gegenstelle), sechs benannte
  Grenzen.
- **Drei Paarungen:** Anker: keine Regel verkörpert, kein Anker nötig. Folge-Slice: keiner nötig, siehe oben.
  Register: die acht Dateien oben.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/auslassung-ohne-benennung` (5×) und
`BEO-ALL/tragende-stelle-ohne-fall` (3×), je als Risiko in §6; `BEO-ALL/zugesagte-grenze-als-verstellbarer-default`
(3×) berührt den Connector, aber keinen der drei Punkte.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
