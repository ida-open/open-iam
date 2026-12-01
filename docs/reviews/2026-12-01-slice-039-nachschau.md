# Nachschau slice-039, Commits d8c900d und 62489b2 (ein Lauf, geprüft allein F-1 bis F-13 und neue Lücken daraus)

**Gegenstand:** `git diff ff5777a..d8c900d` (Implementer) und `62489b2` (Architect,
[ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md)), Stand `62489b2`.
**Skill:** `.harness/skills/reviewer.md` Version 6 · **Modell:** claude-opus-5-5 · **Datum:** 2026-12-01.
Bezugsreport: `docs/reviews/2026-12-01-slice-039.md`.

Verdikt
Beide HIGH (F-1, F-2) und alle MEDIUM außer F-7 sind behoben; F-7 liegt bei slice-004 und trägt jetzt eine
Folgepflicht in [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md). Die Korrektur zu F-1 öffnet eine neue
Lücke: 1 neues MEDIUM (N1), dazu 1 LOW und 1 INFO. Mit offenem N1 merge-blockierend.

## Stand der Findings

| Finding | Stand | Beleg und Rest |
|---|---|---|
| F-1 Audit der Abweisung | behoben, neu N1 | Mutation „Ereignis der Abweisung nicht schreiben“: Durchstich rot in Mandantenfall und Fall „unbekannte Attributkennung“ |
| F-1 Auswahl | gedeckt | `SPEC-123` e) verlangt `REJECTED` allein bei verwaltetem Typ, unbekannter Typ-, Attribut- oder Relationskennung und `OBJECT_NOT_FOUND`; „übrige Ablehnungen protokolliert das Log“. `ACCESS_DENIED`, fehlendes Pflichtattribut, falscher Werttyp und Versionskonflikt gehören zu den übrigen. Reihenfolge Version vor Attributkennung folgt `SPEC-440` Nr. 5 g) vor h) |
| F-1 Transaktion | gedeckt | Erste Transaktion vollständig zurückgerollt und geschlossen, bevor die zweite beginnt (`SPEC-442` Nr. 1 b), Nr. 2); Geltungsraum und `tenantId` des Ereignisses sind der aufgelöste Mandant, `PostgresAuditLog` prüft beides; Kopf `FOR UPDATE`, Reihenfolge der Kette = Commits ([ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md), [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) Nr. 4); Code erst nach Commit, Ausfall `PERSISTENCE_UNAVAILABLE` (Nr. 3, Unit-Test). Rechtezähler der Abweisungstransaktion in Plan §3 benannt |
| F-2 `HIDE` | behoben | `POLICY_UNAVAILABLE` ist der Code nach `SPEC-382` Nr. 1 b) für eine unbekannte Antwort. Mutation „`HIDE` wieder durchlassen“: `SecurityTest` rot; Rest N2 |
| F-3 Treiber | behoben | Eigenes Gradle-User-Home im Scratchpad (nur Wrapper-Distribution): `gradle.sh fetch` Exit 0, Treiber im Cache, `durchstich.sh` offline 7/7 grün |
| F-4 Filter in `update` | behoben | Mutation `tenant_id` im `UPDATE` entfernt: genau der neue Fall „ohne vorheriges Lesen“ rot |
| F-5 ADR-Entwürfe | behoben | [ADR-0051](../plan/adr/0051-fuehrende-quellen-und-bestandsaufnahme.md) Nr. 1 und [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) nennen `open-iam-api`, je mit Zeile in der Geschichte. Beide waren vor `62489b2` `Proposed` (`git show d8c900d:…`); Hard Rule §3.5 nicht berührt |
| F-6 Zuschnitt ohne ADR | behoben | [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md) (Proposed) in Ziel-Form: Bezug aufwärts (`LH-*`, [ADR-0001](../plan/adr/0001-hexagonale-kotlin-module.md), [ADR-0008](../plan/adr/0008-generischer-framework-kern.md)), `Schärft:` mit Kennungen, Kontext ohne Slice-Verweis, fünf Alternativen mit Trade-off, Konsequenzen, Fitness Function (zwei Zeilen offen, als Folgepflicht benannt), vier Re-Evaluierungs-Trigger; Index-Zeile vorhanden. Rest N3 |
| F-7 Regel ohne ID | übergeben, offen | slice-004; Folgepflicht in [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md) §Konsequenzen und Fitness-Zeile „Regel-ID offen“ |
| F-8 `docker-compose*` | behoben | Versionierte `docker-compose.yml` mit `postgres:latest`: Exit 1 |
| F-9 Plan §3 | behoben | `TenantRegistry.insert`, `RecordStore` ohne `get`, `SPEC-346`, Systemrollen und `CauseSet` stehen in §3 |
| F-10 Spec-Lücke Hash | übergeben | Closure bzw. Planner |
| F-11 Durchstich übersetzt | behoben | `make test` führt `compileDurchstichKotlin` aus |
| F-12 Kommentar | behoben | `connectionFor` nennt die Grenze im Geltungsraum der Installation |
| F-13 Schemaressource | übergeben | Bestätigung von [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) |

## Zu den Fragen des Auftrags

- **Auswahl der Abweisungen:** gedeckt (Tabelle). Das Log der übrigen Ablehnungen (`SPEC-123` e), letzter Halbsatz)
  entsteht nicht; Telemetrie ist nicht auf dem Weg, das prüft der Verifier.
- **Mandantentrennung und Kette:** Keine Verletzung gefunden. Die Abweisungstransaktion liest den Mandantensatz nicht
  erneut; das Ereignis entsteht aber nur nach erfolgreichem `resolve` in derselben Operation.
- **Lesart nach [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md) Nr. 6:** zulässig. Die einzige
  Accepted-ADR mit dem Begriff ist
  [ADR-0008](../plan/adr/0008-generischer-framework-kern.md), und dort steht er im Kontext als Wiedergabe von
  `SPEC-100`, nicht in der Entscheidung. Die frühere Bedeutung (alle IAM-Module über dem Kern) bleibt, hinzu kommt das
  neue Modul `open-iam-domain`. [ADR-0008](../plan/adr/0008-generischer-framework-kern.md) ist unverändert,
  [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md) nennt sie im Bezug. Das ist eine Folge-ADR mit
  Verweis auf die Vorgängerin, kein Pfad-Nachzug und keine Überschreibung; ein `Supersedes` braucht es nicht, weil keine
  Entscheidung von [ADR-0008](../plan/adr/0008-generischer-framework-kern.md) wechselt.
- **Index-Spalte Bezug ohne 0067 bei 0051/0018:** richtig. Der Index spiegelt das Feld `**Bezug:**` der Datei. Dieses
  Feld blieb unverändert, und der Index wird bei neuer ADR und Statuswechsel mitgezogen. Dieselbe Form hat schon
  [ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md) in der Geschichte von
  [ADR-0051](../plan/adr/0051-fuehrende-quellen-und-bestandsaufnahme.md). Ein Verweis vom Bezugsfeld einer älteren auf
  eine jüngere ADR wäre keine
  Grundlage im Sinn der Lineage.

## Neue Findings

N1  MEDIUM  Freie `typeId` gelangt ungeprüft in die unveränderliche Kette
- quelle: `SPEC-440` Nr. 5 (Form der Anfrage vor jedem Zugriff), `SPEC-253` Nr. 2 (`[a-z][a-z0-9_]*`, Länge nach
  `SPEC-262`), `SPEC-123` f) (nur Kennungen, keine Klartext-Personendaten)
- pfad: `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ObjectComponent.kt` ·
  `catalog.snapshot(command.typeId) ?: throw rejection.of(ErrorCode.SCHEMA_VALIDATION_FAILED)` (Z. 75), ebenso Z. 92
- befund: Die Form der `typeId` prüft der Weg nicht. Seit der Korrektur schreibt eine Anlage oder Änderung mit
  unbekannter `typeId` diese wortgleich als `objectRef.typeId` in die Kette. Probe: `typeId` aus Name, E-Mail-Adresse
  und 100 000 Zeichen landet unverändert im Ereignis `REJECTED`.
- Szenario: Eine Policy erlaubt `object.create` auf Typebene breit; ein Principal schickt Personendaten oder
  Megabytes als `typeId`. Das Ereignis lässt sich nach `SPEC-123` d) nicht entfernen. In der Basiskomposition fängt
  `GrantPolicy` das ab (Zuteilung je bekanntem Typ, `DENY`), der Kern selbst nicht.
- verifizierbar: ja — Unit-Test wie die Probe · klasse: Eingabe ohne Formprüfung im unveränderlichen Audit

N2  LOW  `FAILED` mit beliebigem Code erreicht den Aufrufer
- quelle: `SPEC-382` Nr. 1 b), `SPEC-126` (Absatz Port, Rechte und Ausnahmen)
- pfad: `blf/core/blf-security/src/main/kotlin/io/github/pt9912/openiam/blf/security/DefaultAuthorizationStep.kt` ·
  `throw BlfException(decision.code ?: ErrorCode.POLICY_UNAVAILABLE)` (Z. 67)
- befund: `FAILED` trägt nach der Spec `POLICY_UNAVAILABLE` oder `POLICY_LIMIT_EXCEEDED`; jede andere Antwort gilt als
  unbekannt. Eine eigene Policy, die `FAILED` mit `OBJECT_NOT_FOUND` oder `ACCESS_DENIED` liefert, gibt diesen Code
  weiter. Kein Fail-open, aber dieselbe Klasse wie F-2 am Rand. Vor der Korrektur schon so, durch sie nicht erfasst.
- verifizierbar: ja — Unit-Test · klasse: Unbekannte Policy-Antwort wird nicht auf `POLICY_UNAVAILABLE` abgebildet

N3  INFO  Begründung in [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md) §Konsequenzen trägt nur für eine
der betroffenen ADRs
- pfad: `docs/plan/adr/0067-port-module-und-domain-modelle.md` · „weil Accepted-ADRs nicht nachgebessert werden“
- befund: Den Begriff führen außer [ADR-0008](../plan/adr/0008-generischer-framework-kern.md) (Accepted) sechs
  Proposed-ADRs (0018, 0019, 0021, 0027, 0036, 0038), die
  sich nachziehen ließen. Die Lesart nach Nr. 6 deckt sie; die Begründung nennt nur den Accepted-Fall. Zuständig:
  Architect, keine erwartete Aktion.

## Proben

Klon im Scratchpad auf `d8c900d` mit eigenem Werkzeugverzeichnis (JDKs verlinkt, Gradle-User-Home neu, nur die
Wrapper-Distribution kopiert); der gemeinsame Cache dieses Rechners blieb unberührt.

| Probe | Ergebnis |
|---|---|
| `gradle.sh fetch`, dann `durchstich.sh` im frischen Gradle-User-Home | Exit 0, Treiber geholt; 7/7 grün |
| Mutation: Ereignis der Abweisung nicht geschrieben | Durchstich rot (2 Fälle) |
| Mutation: `tenant_id` im `UPDATE` entfernt | Durchstich rot (1 Fall, der neue) |
| Mutation: `HIDE` bei jeder Aktion durchgelassen | `SecurityTest` rot |
| Probe: unbekannte `typeId` mit 100 000 Zeichen und E-Mail-Adresse | im Ereignis `REJECTED` wortgleich (N1) |
| Versionierte `docker-compose.yml` ohne Pin | `compose-pin-check` Exit 1 |
| `make gates` im Repository (`62489b2`) | grün; d-check 257 Dateien, 0 Befunde; 5 Image-Zeilen |
| `make durchstich` im Repository | grün, 7 Tests |

## Ungeprüft

- Parallele Läufe von `make durchstich`; Lauf auf JDK 25 außerhalb von `make test`.
- Die Herkunft der Prüfsummen von `postgresql` und `checker-qual` (Restrisiko des Implementers).
- Unveränderte Teile von [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) und
  [ADR-0051](../plan/adr/0051-fuehrende-quellen-und-bestandsaufnahme.md) außer den geänderten Stellen.

Kein Commit. Über diese Datei hinaus nichts geändert; Änderungen nur im Klon und im eigenen Werkzeugverzeichnis im
Scratchpad.
