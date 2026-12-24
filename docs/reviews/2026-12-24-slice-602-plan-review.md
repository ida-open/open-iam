# Review-Report: slice-602 — Ziel nur mit handelndem Principal entfernen — 2026-12-24

**Review-Art:** Plan — Slice-Plan gegen Spezifikation, ADR und den Code, auf dem er baut.

**Gegenstand:** Plan von `slice-602`, `main`, Commit `6d89b3191`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Eingangs-Kontext:**

- Pläne von `slice-602`, `slice-603` und `slice-563`; für die Überschneidungen `slice-735`, `slice-296`, `slice-280`
  und `slice-632` samt ihren Zweigen
- [SPEC-357](../../spec/specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber) Nr. 2 bis Nr. 5,
  [SPEC-368](../../spec/specification.md#spec-368--fehlercodes-zu-quellen-bestandsaufnahme-und-betreiberbindung),
  SPEC-348 Nr. 4 und Nr. 5, SPEC-402 Nr. 6 (`CAU-E2E-21`), SPEC-279 Nr. 2 f)
- [ADR-0161](../plan/adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md),
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung)
- Code: `AdoptOperatorBindings.kt`, `OperatorBindingChanges.kt`, `OperatorBindingRecords.kt`,
  `OperatorBindingValidation.kt`, `Errors.kt`, Vertragsszenarien, Double und Fälle der Betreiberbindung

**Nicht gefahren.** Dieses Review liest allein. Aussagen über rote oder grüne Fälle sind am Code hergeleitet, nicht
durch einen Lauf belegt.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | **„Prüfung vor jeder Wirkung“ ergibt den falschen Code, und die Rangfolge hat keine Zelle.** SPEC-357 Nr. 2 ist eindeutig: `OPERATOR_BINDING_ACTOR_MISSING` gilt nur, wenn die Übergabe „sonst gültig“ ist. Zur Gültigkeit gehört auch die Belegung durch einen anderen Mandanten; die prüft der Code erst in der Transaktion, in `store.claims`, das dabei schon schreibt. **Fehlerszenario:** Eine Übergabe ohne `changedBy` entfernt ein Ziel und nennt eine `SecretRef`, die ein anderer Mandant hält. Nach dem Plan geprüft, meldet sie `ACTOR_MISSING` statt `OPERATOR_BINDING_INVALID`; der Betreiber ergänzt den Principal und scheitert erneut. Die Rückführung „Rangfolge nicht eindeutig, Architect“ hat keinen Gegenstand. | SPEC-357 Nr. 2 und Nr. 2 a) | Plan §3, erste Zeile der Dateitabelle; §4, zweite Rückführung; `AdoptOperatorBindings.kt` · `adopt` | ja — Einheitsfall in `make test` | Rangfolge ohne Zelle |
| F-2 | MEDIUM | **Die Dateitabelle lässt das Double und seine Verletzungen aus.** `MemoryOperatorBindings.kt` setzt den Port um und läuft durch dieselben Szenarien. Ein neues Szenario ohne die Regel im Double ist dort rot; ohne neue Einträge in `DrivingDefect.kt` und `DrivingViolationTest.kt` belegt nichts, dass das Szenario eine Verletzung findet. **Fehlerszenario:** Der Vertrag gilt als erweitert, ein fremder Adapter ohne die Prüfung besteht ihn. | SPEC-299, Skill (Mutation je Zelle) | Plan §3, Dateitabelle | ja — `make test`, `make contract-test` | Dateitabelle unvollständig |
| F-3 | MEDIUM | **Niemand trägt die Auflösung von Identität und Person.** SPEC-357 Nr. 4 verlangt `changedBy` „mit seiner Identität und Person aufgelöst“. `notifyRemoval` baut heute `ActorRecord(issuer, principalId)` ohne beides. Der Plan beschreibt nur „übergibt `changedBy`“ (das geschieht schon), und `slice-603` nennt die Auflösung nicht. **Fehlerszenario:** U entfernt das Ziel, danach wird sein Principal einer anderen Identität zugeordnet. Die Schutzlage kennt die damalige Person nicht, und ein Prozess schreibt das Merkmal an der Identität von U. | SPEC-357 Nr. 4, SPEC-348 Nr. 4 und Nr. 5 | Plan §1, Ausschlüsse; `AdoptOperatorBindings.kt` · `notifyRemoval` | ja — Fall in `slice-603` | Zusage ohne Träger |
| F-4 | MEDIUM | **Matrix und Satztabelle fehlen; die Prüfformen decken die Sätze nicht.** Ohne Zelle sind: Entfernen über `targetsNaming` ohne übernommenen Stand (der Fall nach einem Restore), zwei Ziele in einer Übergabe, Ersatz neben Entfernen, Entfernen einer Quellbindung, `reasonCode` der Abweisung, weiter bestehender Zugang und freie Belegungen nach der Abweisung. **Fehlerszenario:** `reject` und `event` tragen `OPERATOR_BINDING_INVALID` fest. Wird allein die Ausnahme geändert, steht im Audit der falsche Grund, und kein genannter Fall wird rot: `BindingChange` des Testkits führt `reasonCode` nicht. | SPEC-357 Nr. 2 bis Nr. 4, SPEC-368 | Plan §3, Prüfformen; `AdoptOperatorBindings.kt` · `reject`, `event` | ja — Einheitsfälle in `make test` | Satz ohne Zelle |
| F-5 | LOW | **Die Zelle „Schutz endet nicht (Unit)“ hat hier keinen Eingang.** `blf-security` kennt keinen Schutz, und `TargetRemovalParticipant` meldet keinen. Die Mutation „Abweisung allein beim Ende eines Schutzes“ lässt sich hier nicht bauen; `slice-603` führt sie schon bei `CAU-E2E-21` d). | SPEC-402 Nr. 6, [ADR-0161](../plan/adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md) Fitness Function | Plan §3, dritte Prüfform | nein — Lesart am Code | Mutation ohne Wirkung auf das Orakel |
| F-6 | LOW | Der Plan sagt „leer“; SPEC-357 sagt „nichts nennt“. Dieselbe Nr. 2 zählt bei anderen Feldern Leerraum dazu, und `OperatorBindingValidation.kt` prüft dort mit `isNotBlank()`. Ein `issuer` aus einem Leerzeichen gälte sonst als Principal. | SPEC-357 Nr. 2 | Plan §2, erster Punkt; §3, Prüfform „Angabe“ | ja — Einheitsfall | Randwert ohne Zelle |
| F-7 | LOW | Ein eigenes Szenario `OBP-SC-12` verlangt eine Änderung der Bereichstabelle der Spezifikation (`OBP-SC` steht auf `01–11`). Der Plan nennt sie nicht und liest die Spezifikation nur. Die Erweiterung von `OBP-SC-07` und `OBP-SC-08` braucht sie nicht. | Bereiche der Vertragskennungen | Plan §3, Prüfform „Wirkung der Abweisung“ | ja — `make spec-abdeckung` | Vertragskennung außerhalb des Bereichs |
| F-8 | LOW | Die Startbedingung nennt `Errors.kt` nicht. `slice-280` ändert `Errors.kt`, `ErrorCodeTest.kt` und `signaturstand.txt` gerade in seinem Arbeitsbaum, noch ohne Commit, `slice-735` den Signaturstand. Es fehlen außerdem `ErrorCodeTest.kt`, `signaturstand.txt` und `docs/developer/bauen-und-testen.md` (beschreibt die Szenarien `OBP-SC`) als Zeilen. | `AGENTS.md` §4 und §6 | Plan §3 und §4 | nein — Lesart am Plan | Dateitabelle unvollständig |

## Wortlaut für den Plan

**F-1, Dateitabelle, erste Zeile:** „Prüfung in der Transaktion der Übernahme, nach `removals` und `store.claims`, vor
`store.change` und `notifyRemoval`; die Transaktion rollt zurück, samt neuer Belegungen. Eigene Ausnahme neben
`InvalidOperatorBinding`; `reject` und `event` erhalten den Code und tragen ihn als Fehler und als `reasonCode`.“

**F-1, §2, zweiter Punkt, letzter Satz:** „Ist die Übergabe auch sonst ungültig, endet sie mit
`OPERATOR_BINDING_INVALID`, auch bei der Belegung durch einen anderen Mandanten; ein nicht aktiver Mandant geht beidem
vor.“

**F-1, §4:** Die zweite Rückführung lautet: „`in-progress` → `open` (blockiert): Eine Festlegung, auf der eine Zelle
beruht, trägt nicht; der Architect entscheidet.“

**F-2, neue Zeile der Dateitabelle:** „`MemoryOperatorBindings.kt`, `DrivingDefect.kt`, `DrivingViolationTest.kt`
(`blf-testing`) | update | Regel im Double nach seiner Prüfung der Gültigkeit; je Mutation der Vertragszellen eine
Verletzung mit ihrem Szenario“

**F-3, §1, neuer Ausschluss:** „Keine Auflösung von Identität und Person des `changedBy` (`SPEC-357` Nr. 4,
`SPEC-348` Nr. 4) — `slice-603`: Erst dort gibt es einen Teilnehmer, der die `causes` schreibt, und eine Komposition,
die `PrincipalIdentity` bindet.“ In `slice-603` dazu ein Satz im Liefer-Punkt „Schutzlage“: „Die `causes` tragen
Identität und Person des `changedBy`, aufgelöst in der Transaktion der Übergabe; ein Principal ohne Identität bleibt
zulässig.“ Zelle dort: Principal nach dem Entfernen einer anderen Identität zugeordnet; rot unter „`ActorRecord` ohne
Person“.

**F-4, Matrix.** Unit läuft in `make test` (`OperatorBindingOperationsTest.kt`), Vertrag in denselben Szenarien am
Double, am Kern (`OperatorBindingAdoptionTest.kt`) und an PostgreSQL (`OperatorBindingPostgresTest.kt`). Wo nichts
anderes steht, entfernt die Übergabe ein Ziel, und `changedBy` fehlt.

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| P1 | `changedBy` fehlt; `issuer` leer, Leerraum; `principalId` leer, Leerraum; `issuer` `system` mit anderer `principalId` als `operator-binding` | je `OPERATOR_BINDING_ACTOR_MISSING` | Unit | Prüfung entfällt; je Teilbedingung entfernt; `isEmpty` statt `isBlank`; Vergleich mit dem ganzen Systemkontext |
| P2 | Kennung mit Stand; Kennung ohne Stand, die `targetsNaming` einem Ziel zuordnet; zwei Kennungen ohne Stand, erst die zweite trifft; Ersatz des einen und Entfernen des anderen Ziels | je `OPERATOR_BINDING_ACTOR_MISSING` | Unit | Prüfung allein der Kennungen mit Stand; allein der ersten Kennung; ein Ersatz befreit die ganze Übergabe |
| P3 | Hinzufügen; Ändern; Ersatz einer Bindung mit Stand; Ersatz bei einer Kennung ohne Stand; Entfernen einer Quellbindung; wirkungslose Kennung | gelingt ohne `changedBy` | Unit | Prüfung bei jeder Übergabe; bei jeder nicht leeren `removedBindingIds`; Ersatz gilt als Entfernen |
| P4 | außerdem ungültig: Form der `bindingId`; weggelassene Bindung; `SecretRef` eines anderen Mandanten | je `OPERATOR_BINDING_INVALID` und ein `REJECTED` mit diesem `reasonCode` | Unit | Principal vor der Form, vor der Vollständigkeit bzw. vor der Belegung geprüft |
| P5 | Mandant fehlt, `SUSPENDED` | `TENANT_UNKNOWN`, `TENANT_SUSPENDED`; kein Ereignis | Unit | Principal vor dem Mandanten geprüft |
| P6 | Liste entfernt zwei Ziele, ändert eine Bindung und fügt eine mit neuer `SecretRef` hinzu | Stand, Version, Rechtezähler und Zielentfernungen unverändert; genau ein `REJECTED` mit `reasonCode` `OPERATOR_BINDING_ACTOR_MISSING`; der Zugang zum bisherigen Ziel besteht weiter; ein anderer Mandant kann die `SecretRef` binden | Unit; Stand, Ereignis und Belegung auch Vertrag | übrige Liste übernommen; Ereignis fehlt, doppelt oder mit `OPERATOR_BINDING_INVALID`; Zugang gesperrt; Belegung bleibt |
| P7 | das Ereignis der Abweisung lässt sich nicht erfassen | `PERSISTENCE_UNAVAILABLE`, Zugang gesperrt, bis eine Übergabe gelingt | Unit | Fehler beim Erfassen verschluckt |
| P8 | die Übergabe aus P6 danach mit Principal U | gelingt; `removed` je Ziel einmal, mit `OPERATION` und U; `actor` des `EXECUTED` ist U | Unit; Gelingen auch Vertrag | `changedBy` nicht übernommen; nur ein Ziel erhält U |

**F-4, Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-357` Nr. 2: Entfernen ohne Principal, „mit denselben Folgen“ | P1, P2, P6, P7 |
| Nr. 2: „sonst gültig“ | P4, P5 |
| Nr. 2: „gleich ob das Entfernen den Schutz eines Merkmals beendet“ | Ausnahme: `CAU-E2E-21` d) in `slice-603`; `blf-security` kennt keinen Schutz |
| Nr. 2: Ersatz, wirkungslose Kennung und jede andere Änderung | P3 |
| Nr. 2: Treffer von `TargetBindingParticipant.foreign`; Nr. 2 b): `DOMAIN_TARGET` | Ausnahme: beides ist nicht gebaut; der bauende Slice setzt die Prüfung des Principals dahinter |
| Nr. 4: `causes` ist `OPERATION` mit `changedBy` | P8 |
| Nr. 4: Identität und Person | Ausnahme: `slice-603` |
| Nr. 4 i): Wiederholen nach einem Restore mit `changedBy` | P2 (Kennung ohne Stand); ganzer Weg `BES-E2E-009` in `slice-603` |
| Nr. 4 h): Rechtezähler | P6; beim Gelingen Probe: `Entfernen einer Zielbindung nimmt den Rechtezaehler …` |
| `SPEC-368`: Code; dieselbe Übergabe mit `changedBy` ist zulässig | P1, P8; Name des Codes in `ErrorCodeTest` |
| Anwenderdokumentation: Pflichtangabe, Restore, übrige Liste, Empfehlung | Review |

**F-5:** Die Zeile „Schutz endet nicht (Unit)“ entfällt; der Satz steht als Ausnahme in der Satztabelle.

**F-6, §2, erster Punkt:** „… nennt `issuer` oder `principalId` nichts (leer oder allein Leerraum) …“

**F-7, §3:** „Die Vertragszellen erweitern `OBP-SC-07` und `OBP-SC-08`; eine neue Kennung entsteht nicht.“

**F-8, §4, Start:** „… `AdoptOperatorBindings.kt`, `OperatorBindingScenarios.kt` oder `Errors.kt` als Datei, die er
ändert, ohne dass die Änderung auf seinem Zweig committet ist. Den Konflikt in `Errors.kt`, `ErrorCodeTest.kt` und
`signaturstand.txt` löst, wer später einmischt, mit `make port-signaturen-schreiben`.“

**Zu §6, bestehende Fälle.** Den Principal erhalten allein Aufrufe, die ein Ziel entfernen. Das sind in
`OperatorBindingOperationsTest.kt` `ein spaeter genanntes Ziel …`, `Entfernen einer Zielbindung …` (nur der letzte
Aufruf) und `ein Ziel zweier Kennungen …`, in `OperatorBindingPostgresTest.kt` `Claims werden erst nach dem letzten
Verweis frei …` und in den Szenarien Aufrufe in `OBP-SC-05` bis `-08` und `-10`. Bekäme `apply` in
`OperatorBindingScenarios.kt` stattdessen einen Principal als Voreinstellung, verschwänden die Gegenproben aus P3 und
der Fall „ohne `changedBy` ist der Urheber `operator-binding`“ (`OBP-SC-01`). `OBP-SC-11` bleibt ohne Principal: Der
Fall belegt schon heute, dass eine fremde `tenantId` vorgeht.

## Antworten zu den Fragen des Auftrags

1. **Ist-Beschreibung, Dateien, Signaturen:** Sie passen zu `main`. Alle genannten Dateien bestehen am genannten Ort,
   `BuildNachweisTest.kt` liegt noch im falschen Paket, und bestehende Fälle entfernen Ziele ohne `changedBy`. Eine
   Übergabe ohne Principal ruft `removed` heute mit leerer Liste auf. Es fehlen die Dateien aus F-2 und F-8.
2. **Fehlercode:** Ein neuer Wert in `ErrorCode`, KDoc am Port, Signaturstand neu geschrieben. Die Signatur des Ports
   bleibt: `changedBy: Actor? = null` besteht. Die erste Rückführung in §4 kann entfallen.
3. **Rangfolge:** eindeutig, keine Blockade (F-1).
4. **Testkit:** Double und Verletzungen fehlen (F-2). `reasonCode` gehört in die Einheitsfälle; `BindingChange` bleibt,
   wie es ist.
5. **Startbedingung:** heute erfüllt; keiner der vier laufenden Slices ändert die beiden genannten Dateien. Zu
   `Errors.kt` siehe F-8.
6. **Überschneidungen:**

   | Slice | Dateien | Stempel |
   |---|---|---|
   | `slice-735` | `signaturstand.txt`, Matrix, `harness/sensors/test.md` | alle Test-Einheiten über `blf-api` |
   | `slice-280` | `Errors.kt`, `ErrorCodeTest.kt`, `signaturstand.txt` (im Arbeitsbaum geändert, noch nicht committet), Modul `blf-security` in anderen Dateien | `blf-security` und abhängige; mit `Errors.kt` alle |
   | `slice-296` | `harness/sensors/test.md` | auf dem Zweig noch keine geändert; gemeinsame Einheiten möglich |
   | `slice-632` | Matrix, `harness/README.md`, `harness/sensors/test.md` | alle Test-Einheiten |

   Konflikte in Stempeln sind harmlos (`AGENTS.md` §3.8), kosten aber je Einmischen einen vollen Lauf von `make test`,
   weil dieser Slice `blf-api` ändert.
7. **Ein Review:** ja. Der Produktcode ist klein (Kern, ein Code, ein KDoc); der Umfang liegt in Fällen und Double. Der
   Umzug von `BuildNachweisTest.kt` ist sachfremd, aber begründet, und mit eigenem Commit gut trennbar.

## Fragen an den Architect

- **A-1 (blockiert nicht):** Welchen `actor` trägt das `REJECTED`, wenn `changedBy` zwar übergeben ist, aber keinen
  Principal nennt? SPEC-357 Nr. 3 sagt „`changedBy`, sonst `{ system, operator-binding }`“. Wörtlich stünde ein leerer
  Name oder ein fremder Systemkontext wie `{ system, provisioning-worker }` als Handelnder im Audit. Empfehlung: Nennt
  `changedBy` nach Nr. 2 keinen Principal, gilt `{ system, operator-binding }`, auch bei einer Übergabe, die kein Ziel
  entfernt. Bis zur Antwort bleibt das heutige Verhalten, und keine Zelle legt den `actor` dieses Falls fest.

## Negativbefunde

- Der Plan widerspricht [ADR-0161](../plan/adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md)
  Nr. 1 nicht; Nr. 2 bis Nr. 5 sind mit Träger ausgeschlossen.
- Die Referenzkomposition bindet keinen Teilnehmer. Dort endet das Entfernen bis `slice-603` mit
  `PERSISTENCE_UNAVAILABLE`, mit und ohne Principal (CO-008 R-45). Mit der Stelle aus F-1 bleiben die beiden Fälle mit
  `restore-old` in den E2E-Tests unverändert grün.
- Beide Anwenderseiten nennen `changedBy` beim Entfernen und Wiederholen heute nicht; der dritte Liefer-Punkt hat einen
  Gegenstand.
- Am leeren `issuer` scheitert das Erfassen nach dem gelesenen Code nicht: `AuditJson` verlangt das Feld, nicht einen
  Inhalt. Gefahren ist das nicht.
- Kein anderer Slice zieht `BuildNachweisTest.kt` um; der Test liest seine Klasse relativ und übersteht den Umzug.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 3 |
| LOW | 4 |
| INFO | 0 |

**Finding-Klassen:** Rangfolge ohne Zelle · Dateitabelle unvollständig (2) · Zusage ohne Träger · Satz ohne Zelle ·
Mutation ohne Wirkung auf das Orakel · Randwert ohne Zelle · Vertragskennung außerhalb des Bereichs

## Verdikt

**Noch nicht startbereit; nach Einarbeiten von F-1 bis F-4 ja.** Alle vier lassen sich mit dem Wortlaut oben im Plan
beheben, F-3 zusätzlich mit einem Satz in `slice-603`. Eine weitere Planrunde und eine Antwort des Architects sind vor
dem Start nicht nötig. F-5 bis F-8 gehen im selben Zug mit.

**Übergabe:** an den Planner, dieser Report.
