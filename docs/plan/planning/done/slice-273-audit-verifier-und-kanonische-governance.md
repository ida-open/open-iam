# Slice slice-273: AuditVerifier und kanonische Governance-Werte

**Lifecycle:** Das Verzeichnis bezeichnet den Zustand. Ein Wechsel erfolgt durch reines `git mv`
(Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:**
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) ·
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität)
·
[ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) ·
[CO-004 Teil 4b](../../carveouts/done/CO-004-persistenz-ohne-commandledger-und-verletzungen.md).

**Berührte Spec-Stellen:** SPEC-121 Nr. 4 · SPEC-123 Manipulationserkennung a) · SPEC-207 ·
SPEC-222 Nr. 2, 4 und 6 · SPEC-314 Nr. 4 b) und c) · SPEC-352 · SPEC-441 Nr. 7 · SPEC-458 · SPEC-482.

**Verantwortlich:** Codex (Zweig `slice-273`).

**Autor:** Codex (Architect/Planner). **Datum:** 2026-12-08.

## 1. Ziel und Abgrenzung

**Ziel:** Der Betreiber kann gespeicherte Mandanten- und Installationsketten offline mit dem produktiven
`AuditVerifier` prüfen. Der Prüfpfad bildet die kanonischen Bytes einschließlich leerer Governance-Strukturen
aus den von PostgreSQL zurückgelesenen Ereignissen neu.

Der Slice schließt den dokumentierten Rest von CO-004 nach produktiver Verifikation. Der Betreiber kann
die Prüfoperation periodisch aufrufen. Der separate Prüfpunkt-Worker erzeugt und signiert Prüfpunkte nach
SPEC-222 Nr. 2/3 und SPEC-482 Nr. 3. Aufbewahrung und Restore bleiben eigene Anwendungsfälle. Deren geplanter
Nach-Commit- bzw. Initialisierungsaufruf kann denselben Verifier nutzen. Dieser Slice prüft bereits vorhandene
Prüfpunkte und ausgewiesene Restore-Lücken. Die Aufbewahrungs-, Signaturerzeugungs- und Restorepfade
bekommen eigene Träger, sobald die entsprechende W004-Arbeit geschnitten wird.

## 2. Definition of Done

- [x] SPEC-123 und SPEC-314 Nr. 4 c) führen die Lesart leerer optionaler Governance-Felder in der Hashprojektion.
      Eine gemeinsame Projektion verarbeitet sie im bestehenden Writer und in der Prüfung. Fest gespeicherte
      Altwerte und unabhängige Byte-/Hashvektoren belegen die Kompatibilität, die W003-Rückleseform bleibt belegt.
- [x] `blf-security` implementiert beide `AuditVerifier`-Operationen mit Konsistenz über Kopf, Prüfpunkte und
      Archiv-/Online-Seiten. Bekannte Kettenzustände, Separierung der Schlüssel, Hash-/Sequenz-/Signaturbefunde
      und `OK`/`FINDINGS`/`NOT_EXECUTED` entsprechen SPEC-222 Nr. 4 und SPEC-482. Eine spezifizierte
      Checkpoint-Byteform und unabhängige Vektoren beider Signaturverfahren binden die Prüfung an den späteren
      Signer.
- [x] Die Referenz bindet den produktiven Verifier und einen für den Betreiber aufrufbaren Prüfweg an die
      PostgreSQL-Datenhaltung und einen geladenen öffentlichen Schlüsselbestand. Der Slice legt das in
      SPEC-482 vorgesehene Make-Target samt Sensorbeschreibung an. Ein echter PostgreSQL-Lauf enthält
      AVR-SC-01–03 und die zusätzlichen Prüfvektoren aus §3. Ein gemeinsamer Betreiberlauf prüft alle
      Mandanten und die Installationskette und ordnet jedem Befund seinen Scope sowie den Exit-Code zu.
- [x] `make gates` und der produktive PostgreSQL-Lauf sind auf dem festen Kandidaten belegt.
- [x] Unabhängiger Review und Verifikation sind belegt. Doku nennt den abgesicherten, periodischen Betreiberaufruf.
- [x] Closure-Notiz, Steering-Loop-Eintrag, Registersichtung und Risikoausgänge liegen vor.
- [ ] Die Wellen-Closure prüft Anker-, Folge-Slice- und Register-Paarung.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| SPEC-123/314, `AuditJson`, `ChainedAuditWriter` | präzisieren | Hashprojektion unabhängig prüfen und W003-Hashes stabil halten. |
| `blf-security` sowie bei Bedarf Lesebindung der Persistenz | ergänzen | Audit-Rollenzone aus 271, `AuditChainStore`, `AuditKeyProvider.keys`, vorhandene Tenant-/Installationsbindung. |
| Referenzkomposition, `blf-testing`, Produktionsdurchstich, `repo.mk` und Sensorzeile | ergänzen | Betreiberweg und Portorakel auf realem PostgreSQL statt auf dem vorhandenen Testdouble. |

**Kanonisierung.** `AuditJson.eventContent` und `ChainedAuditWriter.eventHash` sind vorhandene Einstiegspunkte.
`storedGovernanceText` speichert die fachlichen Rohfelder verlustfrei. In der Hashprojektion fehlen leere
optionale Objektfelder und Listen samt Schlüssel, auch verschachtelt in `before` und `after`. Erforderliche
Listen bleiben erhalten. Nichtleere Listen behalten Reihenfolge und Anzahl ihrer Elemente. Die
Spezifikationslesart grenzt die vollständigen Definitionsfelder nach SPEC-314 Nr. 4 c) gegen diese Hashform ab.
Unterscheide ein leeres Listenfeld in einem Stufenobjekt von einem leeren Listen-/Objektelement. Der aktuelle
`element()`-Pfad ersetzt eine leere Liste als Element durch `{}`. Vor Änderung anhand des Feldvertrags und
bereits schreibbarer Formen klären, was ein gültiges Governance-Ereignis darstellen kann. Bereits gespeicherte
gültige Ketten benötigen eine eindeutige kompatible Prüfform. Keine nachträgliche Änderung gespeicherter
Hashes, keine stillen Mehrfachversuche mit alternativen Hashformen. `requireAppendable` prüft bereits die I-JSON-
Domäne für neue Ereignisse. Eine allgemeine Umstellung des von anderen Modulen genutzten `CanonicalJson`
gehört nur mit eigenem Scope in die Planung. Das Nachlesen von Altständen folgt dem tatsächlich belegten
Schreibprofil.

**Prüfpfad.** Nutze `AuditChainStore.records` für die Reihenfolge mit Cursor und `checkpoints` für die
Prüfpunkte. Bestimme das geprüfte Lesebild pro Kette, bevor aufeinander bezogene Kopf-, Prüfpunkt- und
Record-Informationen ausgewertet werden. Das derzeitige PostgreSQL-UnitOfWork ist `READ COMMITTED`;
eine Transaktion allein macht mehrere Abfragen nicht zu einem konsistenten Lesebild. Belege dazu einen
isolierten Snapshot oder eine gleichwertige Lesebindung, auch bei parallelem Append und Retention.
`lockHead` eignet sich nicht als schreibfreier Verifier-Einstieg, weil er einen fehlenden Kopf anlegt.
Die prüfspezifischen Methoden lesen dieselben Zeilen und liefern bei beschädigter Struktur allein die
Ereigniskennung oder Prüfpunktsequenz. Der Verifier läuft über diese Stelle hinweg und meldet den
passenden Manipulationscode. Ein SQL-Ausfall liefert `NOT_EXECUTED`. Die normalen Speicherleser
behalten ihren Fehlervertrag. Der jüngste signierte Prüfpunkt mit passendem Kopf begrenzt das ungeschützte
Fenster. Die Fälle verändern die Signatur, den signierten Kopfhash und den noch lesbaren Inhalt des jüngeren
Kopfes. Ein Inhaltsbefund an einem früheren Ereignis lässt einen späteren eigenständig bestätigten Kopf
wirksam. Bei regulärer Kürzung belegt der jüngste gültig signierte Anker den verbliebenen Anfang auch
bei einem Befund am zugehörigen Kopf.
Der produktive Pfad ruft keine Signaturerzeugung, fragt keine Policy und verändert weder Ereignisse noch
Prüfpunkte. Die Prüfgrenzen und die Verifikation aller relevanten Signaturen, Sequenzen sowie Köpfe folgen
SPEC-222 Nr. 4 b)–h). Schlüssel stammen ausschließlich aus `keys(scope)`. Eine geladene Liste ohne die
konkrete `keyId` ergibt Manipulation, ein nicht verfügbarer Bestand ergibt `NOT_EXECUTED`. ECDSA-P-256-DER
und Ed25519 prüfen die festgelegten Bytes und den lokalen Schlüsselbestand. Ein nicht geladener Bestand
oder ein Datenhaltungsfehler der eigentlichen Prüfung erzeugt keinen erfundenen Kettenbefund.
Eine fehlende Initialisierung bzw. ein nie angelegter Mandant bleibt ein Fehler aus dem Portvertrag.
Ein anwendungsseitiger Eingang dokumentiert den Schutz des Betreiberaufrufs. Die Make-Probe benutzt
den gleichen Prüfpfad.

**Erste gezielte Orakel.**

- Unabhängige feste Signaturvektoren für Ed25519 und ECDSA-P-256-DER prüfen nach Rücklesen einen
  Mandantenprüfpunkt und einen Installationsprüfpunkt ohne `tenantId` und `installationId`, jeweils mit
  und ohne Gap. Ein gültig signierter und passend begrenzter Installations-Restore-Gap ergibt
  `RESTORE_GAP`. Feste Bytes und der Speicher-Rundlauf unterscheiden `2^53`, `2^53 + 1` und
  `Long.MAX_VALUE`; große Grenzen von `gap.fromSequence` und `gap.toSequence` sind separat gebunden.
  Für beide Algorithmen bleibt die ursprüngliche Signatur fest. Je Gegenprobe ändert sich genau eines
  von `tenantId`, `sequence`, `headAuditId`, `headHash`, `anchorHash`, `signedAt`, `keyId`,
  der Präsenz von `gap`, `gap.fromSequence`, `gap.toSequence`, `gap.from` oder `gap.to`.
  Die drei Zeitänderungen bleiben in derselben Anzeigemillisekunde. Das isolierte Signaturorakel
  verwendet auch für geänderte `keyId` und `tenantId` dasselbe öffentliche Schlüsselmaterial.
  Die getrennte Scope-Probe belegt die Schlüsselauswahl. Ein gültiger mehrbyteiger Schlüsselname wird
  unverändert kodiert; ein isoliertes Surrogat scheitert vor UTF-8, bei lesbarem Prüfpunkt mit
  `CHECKPOINT_SIGNATURE_INVALID`. Anwendung und späterer Signer teilen diese Byteform.
  Derselbe feste Korpus läuft durch PostgreSQL und den produktiven Verifier. Eine um eine Nanosekunde
  veränderte Signaturzeit wird mit der unveränderten ursprünglichen Signatur abgewiesen.
  Die Signaturerzeugung bleibt ein separater Lieferpunkt.

- Feste Governance-Vektoren mit fehlendem und leerem optionalem Feld, rekursiv leerem Objekt, leeren Listen
  als Objektfeld in einer Genehmigungsstufe und nichtleeren Positionswerten. Erwartete kanonische UTF-8-Bytes und
  Hash stammen aus einer unabhängig erstellten Vorlage. Die direkt gelesene Speicherform erhält die leeren
  Feldwerte. Ein semantisch tragender Wertwechsel gibt `HASH_MISMATCH`; Weglassen äquivalenter leerer
  optionaler Felder führt in der Hashprojektion zu demselben Ergebnis. Zwei gespeicherte Rohvarianten
  desselben Rollenwerts mit leerer `permissions` und mit ausgelassenem Eintrag liefern im gemeinsamen
  Prüfpfad dieselben festen Projektionsbytes und denselben fest erwarteten Hash. Nichtleere Principal-Paare
  und die Folge der Stufen bleiben erhalten. Der archivierte generische W003-Altfall mit festem Hash
  `c896e471…` besteht am produktiven Verifier. Eine Abweichung löst keine zweite Hashprüfung aus.
- PostgreSQL-Probe mit intakter Archiv-/Online-Kette über eine Seitengrenze, getrennten Mandanten und
  Installationskette, gültigen gespeicherten Prüfpunkten, korrekter Schutzgrenze sowie einem gelöschten
  Mandanten mit erhaltener Kette. Die kleinste rote Mutation ändert einen archivierten Inhalt oder die
  Vorgängerkante. Die Prüfoperation muss den Fehler aus den gelesenen Daten erkennen. Probe mit gleichzeitigem
  Append bzw. Wechsel zwischen Archiv und Online hält ein konsistentes Lesebild.
- AVR-SC-02 und -03 auf PostgreSQL. Falscher, aber korrekt signierter Kopf, fremder Schlüssel mit derselben
  Kennung, bekannter jüngerer und fehlender Prüfpunkt sowie nicht geladene Schlüssel unterscheiden. Eine gültig
  signierte ausgewiesene Restore-Lücke erzeugt `RESTORE_GAP` als `NOTICE`, eine nicht ausgewiesene Lücke
  weiterhin Manipulation. `CHECKPOINT_OVERDUE` und `KEY_COMPROMISED_WINDOW` halten Code, NOTICE,
  validierten Schlüssel und genaue Zeit- bzw. Sequenzfenster fest. Ein gemeinsamer Betreiberlauf
  über alle Mandanten und die Installationskette ordnet die Befunde den verursachenden Scopes zu
  und zeigt Exit 0 bei OK oder ausschließlich NOTICE, 1 bei Manipulation und 2 bei nicht ausführbarer Prüfung.
  Keine Ereignisinhalte im Ergebnis oder Log.

## 4. Trigger

**Start** (`next` → `in-progress`): W004 ist eröffnet, W003 geschlossen. Die Speicherbelege aus 265
und der Audit-Rollenpfad aus 271 sind verfügbar. Die Spec-Lesart der Governance-Feldtypen und die
Signer-/Verifier-Byteform wurden anhand der kanonischen Quellen und Produktionsaltwerte geprüft.
[Vorabreview](../../../reviews/2026-12-09-slice-273-spec.md) und
[Nachschau](../../../reviews/2026-12-09-slice-273-spec-r2.md) belegen die Festlegung.

- `in-progress` → `next`: Die kompatible Prüfform erfordert eine Migration produktiver Altketten oder
  der Einstieg benötigt erst einen eigenen Operator-Konfigurationsschnitt.
- `in-progress` → `open`: Eine nicht geklärte Hashform oder ein notwendiger Adapter-Leseschnitt blockiert
  den belastbaren produktiven Nachweis.

## 5. Closure-Trigger

Der tatsächlich gebundene Verifier rekonstruiert kanonische Inhalte aus gespeichertem Audit, weist intakte
Ketten und Manipulation an denselben Pfaden nach und ist für den Betreiber aufrufbar. Die Verifikation
enthält den Abschlussbeleg für CO-004 Teil 4b. Danach Prüfdatum und Geschichte aktualisieren und den
vollständig aufgelösten Carveout per Lifecycle-Move nach `done/` verschieben.

## 6. Risiken und offene Punkte

- Ein nachgeschärfter Hashpfad erklärt gültige Altstände fälschlich als manipuliert. Festen Altbestand
  unabhängig vom heutigen Writer prüfen und die Kompatibilitätsentscheidung protokollieren.
  **Ausgang: entfallen.** Der unabhängig erfasste W003-Hash besteht auf dem produktiven Verifier.
- Eine Prüfung sieht wechselnde Zustände aus mehreren SQL-Lesebildern. Konkurrenzprobe belegt den
  konsistenten Snapshot und dass der Operatorpfad keine neuen Kettenköpfe anlegt.
  **Ausgang: entfallen.** Der read-only Snapshot hält das Lesebild während paralleler Schreibvorgänge.
- Der Betreiberpfad wird mit Schlüssel-Testdoubles belegt, ohne die tatsächliche Lesegrenze zu erreichen.
  Ein realer öffentlicher Test-Schlüsselbestand aus Betreiber-Eingabe und echte Krypto-Prüfung belegen
  die Bindung. Testschlüssel materialisieren reine Prüfdaten.
  **Ausgang: entfallen.** Der Betreiberprozess lädt die öffentliche Schlüsseldatei und prüft feste Signaturen.

## 7. Closure-Notiz

- **Prüfstand:** `1fc7198b` bestand `make gates` und die drei Durchstiche. Die Nachverifikation auf
  `1515e922` und die unabhängige Integrationsnachschau verankern die Prüfgegenstände.
- **Was hat funktioniert:** Writer und Verifier teilen die Governance-Hashprojektion. Der produktive
  Betreiberaufruf prüft beide Kettenarten in einem konsistenten PostgreSQL-Snapshot. Er meldet korrekte
  Scopes, Prüfzeitfenster und Exit-Codes. Die acht festen Ed25519- und ECDSA-Signaturen bestehen nach
  dem Lesen aus PostgreSQL. Die Kontrollprobe mit einer zusätzlichen Nanosekunde schlägt fehl.
- **Was ging anders als geplant:** Gespeicherte fehlerhafte Felder brauchen beim Dekodieren einen
  fachlichen Befund mit Kettenposition. Der Betreiberpfad belegt den NOTICE-Exit mit geladenem
  Schlüsselbestand und einem separaten Prozess.
- **Steering-Loop-Eintrag:** Signatur- und Fristorakel vergleichen dieselbe gespeicherte Präzision,
  die Produktionsleser und Signaturprüfung verwenden. Der Prozessfall bindet den NOTICE-Befund
  an Exit-Code, Scope und Zeitfenster zusammen.
- **Review:** [Erstbericht](../../../reviews/2026-12-09-slice-273-code.md),
  [Nachschau](../../../reviews/2026-12-09-slice-273-code-r4.md) und
  [Integrationsprüfung](../../../reviews/2026-12-09-slice-273-slice-283-integration.md).
- **Verifikation:** [Nachweis](../../../reviews/2026-12-09-slice-273-verifikation-r2.md).
- **Beobachtungs-Register:** [Beleg](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-273.md).
- **Carveout:** CO-004 Teil 4b ist aufgelöst. Die Aufbewahrung, die Erzeugung von Prüfpunkten und der
  Restore-Ablauf behalten die in §1 genannten Grenzen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Audit-Sicherheitslogik, Audit-Datenhaltung und ihr Einschaltpunkt
bilden einen vorhandenen fachlichen Pfad mit unabhängigem Nachweis. Das Repo führt den Defaultbereich `ALL`.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` sowie Beleganbindung
an den gemeinsamen Prüfstand vor Start gegen §2/§3 lesen.

Alle berührten Sub-Areas sind Greenfield.
