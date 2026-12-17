# Slice slice-439: Löschen und Rechteprüfung der Engine zu den restlichen Zusagen belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md) — Test-Slice ohne eigene Untergrenze; er trägt die
DoD-Zeilen 2 und 3 von slice-334, die dessen Klassen nicht trugen.

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md).

**Berührte Spec-Stellen:** `SPEC-125` b) und c) · `SPEC-126` · `SPEC-386` Nr. 9 a) · `SPEC-440` Nr. 2 f) und h) ·
`SPEC-440` Nr. 3 · `SPEC-441` Nr. 4 c) · `SPEC-442` · `SPEC-366` Nr. 1 a) · `SPEC-356` Nr. 7.

**Verantwortlich:** Codex (Implementer, Zweig `slice-439-umsetzung`).

**Autor:** Claude (Planner, Closure von slice-334). **Datum:** 2026-12-13.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Fälle zum referenzierten Löschen prüfen den sichtbaren Zustand nach Abweisung und nach Löschung.
Für die Rechteprüfung ist jeder Beleg der Zusage seines Aufrufpfads zugeordnet. Die Zuordnung des Bestandsfalls zum
Vergleich pseudonymisierter Werte ist geklärt und die fachliche Präzisierung hat einen Träger.

Herkunft: Verifikation von [slice-334](../done/slice-334-objektbefehle-und-rechtepruefung-der-engine-belegen.md), V-5
und
V-6.

1. **Referenziertes Löschen:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung)
   verlangt die Abweisung mit Fehlerkennung und den unveränderten Zustand von O und seiner Referenzierer. Nach
   Entfernen der letzten blockierenden Referenz ist O nach der Löschung nicht mehr lesbar und die Löschung ist
   auditiert. `ObjectComponent.delete` prüft gewöhnliche eingehende Referenzen über `ObjectRelationWriter`.
   Der Pfad für eine Verletzung aus `ObjectStore.delete` übersetzt separat `StoreViolation(OBJECT_REFERENCED)`.
   §3 benennt die Unit-Zustände und den jeweiligen Portbeleg.
2. **Rechteprüfung:** `RecalculationRightCheck` beurteilt mit `RightsChangeGuard` die Rechtewirkung des geplanten
   Rückschreibens für dessen Urheber. `SPEC-386` Nr. 9 a) trägt die Reaktion des Workers auf dieses Ergebnis.
   `SPEC-126` und [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) betreffen die
   Zugriffsentscheidung und die beobachtbare Antwort. §3 nennt die konkreten Aufrufe, Belege und offenen Zellen.
3. **N-4 (Architect, 2026-12-14):** `SPEC-366` Nr. 1 a) verlangt den transaktionalen Guard-Aufruf mit `change`.
   `SPEC-356` Nr. 7 bestimmt die Gleichheit pseudonymisierter Werte und schützt geführte Attribute, solange eine
   Identität verknüpft ist. Die Bedeutung der vom Kern für den Guard mitgegebenen Vergleichsinformation bleibt offen.
   Das Feld `comparedPseudonymAttributes` gehört zum öffentlichen Port in `blf-api`. Der `IdentityMutationGuard`
   unterscheidet damit bei einem abweichenden geplanten Zustand eines geführten pseudonymisierten Attributs zwischen
   einem durchgeführten Vergleich und einem fehlenden Vergleichsergebnis. Diese Informationsgrenze folgt der
   Aufteilung in [ADR-0049](../../adr/0049-vertraege-fuer-mitwirkende-module-organisation-und-dienstidentitaeten.md)
   Nr. 1 und dem Quellschutz aus
   [ADR-0051](../../adr/0051-fuehrende-quellen-und-bestandsaufnahme.md).
   [slice-434](../open/slice-434-reaktionen-der-objektpfade-der-engine-in-der-spezifikation-festlegen.md) §1 Nr. 18
   trägt die fachliche Präzisierung des Portvertrags und deren späteren Beleg. Slice 439 entfernt die unbelegte
   Zuordnung zu `SPEC-356` Nr. 7 aus dem KDoc. Der ausführbare Feldtest bleibt als technische Regression erhalten.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Festlegung des Portvertrags und der daran gebundene fachliche Nachweis zu Nr. 3 liegen bei
  [slice-434](../open/slice-434-reaktionen-der-objektpfade-der-engine-in-der-spezifikation-festlegen.md) §1 Nr. 18.
- Keine Änderung von `src/main` — ein Fall zu Nr. 1 oder Nr. 2, der gegen die Spezifikation rot wird, bekommt einen
  Träger.
- Keine Fälle der Mandantenkennung
  ([slice-438](../done/slice-438-mandantenkennung-der-aufrufe-der-engine-belegen.md)) und der
  Reihenfolgen
  ([slice-437](../done/slice-437-reihenfolgen-und-schritte-der-objektpfade-der-engine-auf-die-spezifikation-stellen.md))
  — andere Klassen.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Löschen: Die Zustandsfälle in §3 belegen für
      [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) Negative Fehlercode und
      unveränderte Objekte und Relationen sowie für Boundary den erfolgreichen Übergang nach Entfernen der letzten
      Referenz. Die Übersetzung der Speicherverletzung hat ihren eigenen Fall. Eine Löschung trotz Referenz und
      eine persistierte Änderung eines Referenzierers trotz Abweisung machen die Negativfälle rot.
- [x] Rechte: Die Satzmatrix in §3 nennt zu `SPEC-126` und
      [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) den belegten Teil, den Träger und
      die offenen Zellen. Ein Fall zum Fehlerpfad des `RightsChangeGuard` belegt den Code und den Zustand der
      Neuberechnungsvermerke nach `SPEC-386` Nr. 9 a). Ein `@spec` zählt für die tatsächlich geprüfte Stelle.
- [x] N-4: Der Bestandsfall führt die ausführbare Prüfung des Guard-Arguments weiter. Sein KDoc beschreibt diese
      Prüfung. Die unbelegte Tag-Zuordnung ist entfernt und in §3 mit Grund und Träger erfasst. Der fachliche Nachweis
      nach Präzisierung des Vertrags steht in der DoD von
      [slice-434](../open/slice-434-reaktionen-der-objektpfade-der-engine-in-der-spezifikation-festlegen.md)
      (§1 Nr. 18).
- [x] Reiner Test-Slice, belegt in §7 mit `git diff --stat` vom Start- bis zum Closure-Commit: Außer den Plan- und
      Review-Dokumenten unter `docs/plan/` und `docs/reviews/` ändern sich nur `blf/core/blf-engine/src/test/` und
      `stempel/`, die Matrix `docs/developer/spec-abdeckung.md` sowie die Sensor-Zeile und die Testbindung in
      `harness/README.md` und `harness/sensors/test.md` nach `AGENTS.md` §4. `src/main` bleibt unberührt. Die
      Fälle der Zeilen 1 und 2 prüfen die fachlichen Zusagen.
- [x] `make gates` grün; ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die
      bestehenden E2E-Targets nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-engine/src/test/` (`ObjectReferencedDeleteTest`) | neu | Zustandsfälle am Driving Port mit `InMemoryUnitOfWork`, `InMemoryObjects`, `InMemoryAudit`, `OutboxEventWriter` und einem lokalen Relationsspeicher |
| `blf/core/blf-engine/src/test/` (`ObjectMutationCommandRightsTest`) | KDoc | Bestehende Übersetzungsfälle und technischer Feldtest N-4 |
| `blf/core/blf-engine/src/test/` (`RecalculationRightCheckTest`) | update | Fehler bei der Rechteprüfung des Rückschreibens nach `SPEC-386` Nr. 9 a) |
| `blf/core/blf-engine/src/test/` (`ObjectAttributeChecksTest`) | Bestandsabgleich | `SPEC-126`, vorhandener `HIDE`-Fall |
| `harness/README.md` §Sensors und `harness/sensors/test.md` | update | Testbindung der Unit-Fälle für referenziertes Löschen, die letzte Referenz und den Vermerk bei Policy-Ausfall nach `AGENTS.md` §4 |
| `docs/developer/spec-abdeckung.md` | update | Matrix nach `make spec-abdeckung` |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

**Startinventur nach Slice 437.** Auf `2498d9bca` führt `git ls-files` die drei Bestandsdateien mit insgesamt
53 Fällen. `rg -c '^[[:space:]]*@(Test|TestFactory|ParameterizedTest|RepeatedTest)\b'` zählt die Fälle,
`rg -c '@spec'` die Tagzeilen. Die neue Löschklasse hält die Fälle getrennt vom Rechteaufbau, dessen
Klassenlänge in Slice 437 eine Auslagerung erforderte. Der Sensor `make coverage-check` belegt vor den neuen
Fallrümpfen den Stand des Moduls.

Die Startmessung auf `2498d9bca` endete nach 80 s mit Exit 0. `blf-engine` erreicht 94,8 % der Zeilen
(3037/3201) und 82,1 % der Zweige (2122/2584) bei Untergrenze 90 %. Für beide JDKs waren die übernommenen
Stempel gültig. Die Messung nennt 22 Module, alle auf oder über ihrer Untergrenze.

| Datei | Fälle | `@spec`-Zeilen | Gegenstand |
|---|---|---|---|
| `ObjectMutationCommandRightsTest.kt` | 30 | 22 | [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) Löschfehler am Driving Port, `SPEC-441` Nr. 4 c), N-4 |
| `RecalculationRightCheckTest.kt` | 19 | 20 | `SPEC-386` Nr. 9 a), Rechtewirkung des Rückschreibens |
| `ObjectAttributeChecksTest.kt` | 4 | 6 | `SPEC-126`, Auslassung des mit `HIDE` entschiedenen Attributs |

**Zustände beim Löschen** ([LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
`SPEC-125` b) und c), `SPEC-440` Nr. 2 f) und h)).

| Kriterium und Ausgangslage | Orakel nach dem Aufruf | Fallträger |
|---|---|---|
| Negative (Löschen), mindestens eine gewöhnliche eingehende Referenz | `OBJECT_REFERENCED`. O, sämtliche Referenzierer mit Werten und Versionen sowie ihre Kanten bleiben erhalten. Für den abgewiesenen Löschaufruf sind kein `OBJECT_DELETE` mit `EXECUTED` und kein löschendes `ObjectChanged.v2` sichtbar. | Neuer Unit-Fall in `ObjectReferencedDeleteTest`. Zwei gewöhnliche Links auf ein Ziel, Ablehnung mit zwei und nach Entfernen eines Links mit einer verbleibenden Referenz. `OCP-SC-07` prüft am Driving Port bereits die Abweisung und den Stand des Zielobjekts und seiner ausgehenden Relationen. |
| Boundary (Löschen), letzte gewöhnliche eingehende Referenz entfernt | Nach Entfernen des letzten Links und autorisierter Löschung mit aktueller Version ergibt erneutes Lesen `OBJECT_NOT_FOUND`. Zum Ziel sind `OBJECT_DELETE` mit `EXECUTED` und das löschende `ObjectChanged.v2` sichtbar. | Neuer Unit-Fall in `ObjectReferencedDeleteTest` mit derselben Ausgangslage und der regulären Relationslöschung. `OCP-SC-07` beobachtet bereits die erfolgreiche Löschantwort und die entfernten ausgehenden Relationen. |
| `SPEC-441` Nr. 4 c), Verletzung beim Entfernen der Objektzeile | Am Driven Port wird die referenzierte Zeile mit `StoreViolation(OBJECT_REFERENCED)` abgewiesen. Die Engine meldet `ErrorCode.OBJECT_REFERENCED` für diese Speicherverletzung. | `PERS-CT-04` in `ObjectStoreContract` prüft ein- und ausgehende Relationen. Der PostgreSQL-Fall in `ObjektUndRelationsspeicherIntegrationTest` prüft den Adapter. Der vorhandene Übersetzungsfall in `ObjectMutationCommandRightsTest` injiziert die Speicherverletzung und prüft Code und vorhandene Zeile. `SPEC-440` Nr. 3 trägt den beobachteten Fehlercode des Driving Ports. |

Beide Unit-Fälle verwenden `person` als Ziel und gewöhnliche `link`-Kanten von zwei `note`-Objekten. Der
Löschbefehl und das Entfernen der Referenzen laufen am Driving Port mit eigenen Befehlskennungen. Vor jeder
Abweisung liest der Fall vollständige Instanzen mit Werten und Versionen sowie die eingehenden Relationen.
Danach vergleicht er dieselben Zustände und das Fehlen erfolgreicher Löschwirkungen für den Zielaufruf. Der
lokale Relationsspeicher hält seinen Zustand außerhalb des Rückrollabbilds von `InMemoryUnitOfWork` und macht
stehen gebliebene Kantenänderungen dadurch sichtbar. Atomarität in PostgreSQL trägt der Persistenzvertrag.

Nach Entfernen der letzten Referenz belegen die Antwort des `get` und die Fortexistenz der Referenzierer die
Zustandsgrenze. `OBJECT_DELETE` mit `EXECUTED` und `ObjectChanged.v2` mit `change = DELETED` werden für das
Ziel und die Korrelationskennung des Löschaufrufs beobachtet. `SPEC-442` regelt ein gegebenenfalls eigenes
Audit des Abweisungspfads. Die IAM-Ausnahmen und die Prüfreihenfolge nach `SPEC-125` c) bleiben bei ihren
Port- und Modulbelegen.

**Zugriffsentscheidung nach `SPEC-126`.** `RecalculationRightCheck` ruft einen `RightsChangeGuard` für den
geplanten Rechteunterschied auf. `DefaultAuthorizationStep` ruft den `PolicyPort` für die Zugriffsentscheidung auf.
Die Unit-Fälle in §3 weisen nur die jeweilige Wirkung am aufgerufenen Pfad aus.

| Satz oder Satzgruppe | Fallträger, beobachtete Zusage und offene Zelle |
|---|---|
| Policy-Aufruf für Objekte und Attribute; ohne Erlaubnis `DENY`; Ausnahmen nach `SPEC-382` Nr. 5 | `DefaultAuthorizationStep` mit der angebundenen Policy (`SPEC-382`, `SPEC-383`). Die rollenbasierten Objektport-Fälle prüfen konkrete Antworten. Das Rückschreiben des Workers fällt unter `SPEC-382` Nr. 5 f) und `SPEC-004` h). |
| Schreibberechtigung vor Versionsprüfung | Objekt-Commands und deren Policy-Aufruf. Die Fälle zur Reihenfolge gehören zu slice-437. Die Rechtewirkung des geplanten Rückschreibens folgt `SPEC-386`. |
| Geschütztes Attribut: `HIDE` lässt andere Werte sichtbar, `DENY` ergibt `ACCESS_DENIED`; Vorgabe ohne Festlegung beim Lesen und Schreiben | `ObjectAttributeChecksTest` prüft für vorgegebenes `HIDE` die Auslassung eines Attributs und die Attributabfragen. Entscheidung, Ausschließlichkeit sowie die Vorgaben ohne Festlegung gehören zur Policy nach `SPEC-385` Nr. 7 und ihrer Portbindung. Die Zellen bleiben durch den `HIDE`-Fall allein offen. |
| Geschützte Werte fehlen in Antworten, Ereignis-Payloads und Fehlermeldungen | Der vorhandene `HIDE`-Fall belegt die Antwort eines Objektabrufs. Ereignisse und Fehlermeldungen brauchen eigene Ausgabefälle am jeweiligen Port. `SEC-01`, `SEC-12` und `SEC-31` benennen die Kriterien in `SPEC-057`. |
| Existenzaussagen: fehlend oder nicht lesbar; Typrecht `ALL_OF_TYPE`; `ACCESS_DENIED` bzw. `OBJECT_NOT_FOUND` | `OQP-SC-01` (`ObjectQueryScenarios`) am Driving Port prüft den Code bei eingeschränktem und uneingeschränktem Typrecht und gleiche Texte für die Fälle mit `ACCESS_DENIED`. |
| `RELATION_INVALID` unterscheidet fehlende und nicht lesbare Ziele nicht; `OBJECT_REFERENCED` nennt nur lesbare Referenzierer | `OCP-SC-08` prüft gleichen Code und Text der Relationsabweisung. `OCP-SC-07` prüft, dass die Kennung des nicht lesbaren Referenzierers fehlt. Die Ausgabe einer lesbaren Kennung wird dort nicht geprüft. Die Speicherverletzung trägt keine Leseberechtigung. |
| Ausnahme `decide`: Freigabe ohne Lese-/Listenrecht; unbekannter oder mandantenfremder Vorschlag nur mit uneingeschränktem Leserecht unterscheidbar | Die IAM-Command- und Query-Pfade nach `SPEC-308` Nr. 2 f) und Nr. 3 sowie `SPEC-423` Nr. 2 und Nr. 3 tragen diesen Vertrag. Sie gehören nicht zum Rückschreiben des Workers. |
| Ausnahme `FAILED`: `POLICY_UNAVAILABLE` oder `POLICY_LIMIT_EXCEEDED` auch bei einem nicht lesbaren Objekt | Die Auflösung einer `PolicyDecision.FAILED` und die Antwort am Objektport gehören zur Zugriffsentscheidung. Ein injiziertes `RightsCheck.Reject` prüft den Worker unter `SPEC-386`. |
| Mandant des Aufrufs; bei fremder Kennung gleicher Code und Text wie bei fehlender Kennung | `OQP-SC-01` prüft die Codes für beide Ausgänge und gleiche Texte bei `ACCESS_DENIED`. Der Textvergleich für `OBJECT_NOT_FOUND` steht als eigene Zelle am Objektport. `RecalculationRightCheckTenantTest` aus slice-438 prüft die interne Mandantenweitergabe für Guard und Speicher. |

**Messmethode von [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation).**
Die folgenden Träger ergänzen den Unit-Beitrag, soweit ihre Orakel die jeweilige Zelle beobachten.

| Kriterium | Träger und Reichweite |
|---|---|
| Rollenmatrix für Lesen, Schreiben, Listen, Referenzen, Fehlermeldungen | Objektport-Fälle `OQP-SC-01`, `OQP-SC-04`, `OCP-SC-07` und `OCP-SC-08` und Policy-Fälle nach `SPEC-057`. Die Satzmatrix hält die konkreten lokalen Belege fest. |
| Mandantenfremde Objekte, Listen, Referenzen, Ereignisse und Fehler sowie Zugriffsentscheidungen und -abfragen | Objekt- und Relationsports, Ereignisauslieferung und IAM gemäß `SPEC-300` und den verknüpften Kriterien in `SPEC-057` und `SPEC-085`. `E2E-006`, `E2E-010` und `E2E-020` sind Katalogkriterien. Ein Unit-Fall zum Guard deckt diese Pfade nicht ab. |
| Weitere mandantenfremde IAM- und Organisationsressourcen, Rechte aus Beziehungen, Erklärungen/Stapel/Listen, Quell- und Zielzugänge, Principal-Zuordnungen und Bindung an die Authentisierung | Jeweilige IAM-, Quellen-, Ziel- und Driving-Adapter-Verträge gemäß den Verweisen der Messmethode. Diese Vertragsgrenzen liegen außerhalb des Löschens und des Rückschreibens. |

**Unit-Orakel zum Worker.** `RecalculationRightCheckTest` beobachtet bereits die geprüften Urheber bei `Allow` und
`UndeterminedValue` mit Vermerk bei `OWN_ADVANTAGE_REJECTED` bzw. `POLICY_LIMIT_EXCEEDED`. Bei
`POLICY_UNAVAILABLE` prüft der vorhandene Fall den geworfenen Code und die Liste neu geschriebener Vermerke.
Der zusätzliche Zustand für `SPEC-386` Nr. 9 a) (2) und (3) ist ein bestehender Vermerk, dessen Eingaben alle
neu geschrieben sind, bei einem Wert, der von `baseline` abweicht. Bei `POLICY_UNAVAILABLE` wirft der Aufruf diesen
Code, und der Vermerk wird im Unit-Aufbau weder ersetzt noch entfernt. Bei `Allow` liefert derselbe Aufbau den
neuen Wert und entfernt den Vermerk mit dessen Version. Die Abschlusstransaktion des Workers und die Wiederholung
des Auftrags folgen `SPEC-004` h) und j). `RecalculationTest` prüft bereits den Versuchszähler bei Policyfehlern.
Die bestehende Fixture zeichnet den Aufruf von `putBlock` oder `removeBlock` getrennt auf. Für das lokale
Orakel zählt die am Speicher beobachtete Schreibfreiheit. `Allow` verwendet denselben Vermerk und liefert
als Gegenbild die neue `summary` sowie den Löschaufruf mit seiner Version.

**Tag-Zuordnung N-4:** `ObjectMutationCommandRightsTest` „eine Aktualisierung mit Relationen gibt die verglichenen
Pseudonyme an den Guard“ prüft den Inhalt der Map für einen verglichenen Wert und für eine Änderung eines anderen
Attributs. `SPEC-356` Nr. 7 beschreibt den Quellschutz für verknüpfte Identitäten. Der Bestandsfall nutzt ein Objekt
vom Typ `note` mit einem Guard-Double. `SPEC-366` Nr. 1 a) bestimmt den Aufruf und die Wirkung eines ablehnenden Guards.
Der Wortlaut lässt die Vergleichsinformation im Argument offen. Daher hat die reine Feldprüfung gemäß
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5 keine belegte Kennung.
KDoc und Matrix folgen dieser Zuordnung. Name, Quellsatz, Aufbau und beide Assertions des Falls sind am
Startstand gesichert. `sed` von der Testannotation bis zur schließenden Methodenklammer und `sha256sum`
ergeben `b9c5f8c0d015bb60a651fd43d6eabd11cc6c24514c110422bfd0cd14b756eb94`. Die Fallliste belegt den
Entfall der fachlichen Zuordnung. Die Speicherübersetzungen in derselben Klasse werden am Fehlercode
nach `SPEC-440` Nr. 3 eingeordnet. Der nachgestellte Versionsfehler beobachtet allein den abgewiesenen
Löschaufruf mit erhaltenem Stand. Der Portfall OCP-SC-04 beobachtet den Versionsfehler und den erhaltenen Stand.
Der spätere fachliche Nachweis liegt bei
[slice-434](../open/slice-434-reaktionen-der-objektpfade-der-engine-in-der-spezifikation-festlegen.md) §1 Nr. 18.

**Benannt statt gebaut.** Die Beiträge zu den anderen Kriterien aus
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) bleiben bei ihren
Port-, Adapter- und Durchstichbelegen. Die Tabelle grenzt die noch nicht vollständig beobachteten Teilzusagen ein.

| Kriterium | Träger oder offene Beobachtung |
|---|---|
| Boundary (zwei Clients), Boundary (Relation löschen), Negative (Kardinalität oder unbekanntes Ziel) | `OCP-SC-04` belegt Versionsfehler und erhaltenen Stand. Der Parallelfall im Durchstich belegt eine erfolgreiche und eine abgewiesene Änderung gegen dieselbe Version. `OCP-SC-09`, `OCP-SC-08` und `OCP-SC-10` tragen die Relationspfade. |
| Boundary (Löschumfang), Negative (Löschumfang gehaltener Bestände) | Der Payload-Scanner nach `SPEC-125` d) und die IAM-Löschpfade tragen den Datenumfang. Getrennt davon prüft der neue Boundary das gewöhnliche Objekt nach Entfernen seiner letzten Referenz. |
| Boundary (Löschen nach Restore), Boundary (Löschen nach Restore mit Beziehungen), Boundary (Ablage in eigener Datenbank), Boundary (Ablage abgeschaltet) | Restore, Löschprotokoll und Initialisierung gehören zu `SPEC-125` f) und g) und den E2E-Szenarien der Ablage. |
| Boundary (Identität mit Konto), Boundary (Konto an entferntem Ziel), Boundary (nie verwaltetes Konto) | Die IAM-Löschverträge nach `SPEC-125` h) und i) tragen diese Ausnahmen. |
| Negative (autoritativer Writer) | Die Persistenz- und Architekturprüfung trägt den Versuch außerhalb des autoritativen Writers. Der Unit-Aufbau verwendet den Driving Port. |

Der Startabgleich zu `SPEC-126` am veröffentlichten Stand bestätigt die Fallträger der obigen Satzmatrix. Der
Unit-Fall zu `HIDE` beobachtet die Antwort bei vorgegebener Attributentscheidung. Der Guard-Fall prüft die
Worker-Reaktion. Die übrigen Antwort- und Ereigniszellen bleiben bei den dort benannten Pfaden.

**Mutationsläufe (geplant, vor dem Review nach dem letzten Fall):** Jede Mutation einzeln, in einem Wegwerfbaum des
committeten Stands neben dem Repo (`AGENTS.md` §6), Sensor `:blf-engine:test` über `make test`-Wege des Moduls; bleibt
sie dort grün, läuft zusätzlich `:blf-testing:test`, und der Fall gehört dann in `blf-engine`, nicht dorthin
verschoben. Jeder Lauf unter `systemd-run --user --scope -q -p MemoryMax=8G` mit `timeout`, nach `free -g` und
`pgrep -ax make`, nie neben einem fremden `make`. Die Tabelle aus Stelle, Mutation und rotem Fall steht in §3; eine
Mutation, die grün bleibt, bekommt einen Fall oder steht in §7 als benannte Grenze mit Träger.

Die geplanten Einzelproben trennen die Beobachtungen des Satzes und der Testgrenze.

| Stelle | Einzeländerung | Erwartetes rotes Orakel |
|---|---|---|
| `ObjectRelationWriter.objectRemovalRelations` | Gewöhnliche eingehende Referenzen aus der Löschprüfung auslassen | `OBJECT_REFERENCED` im Negative-Fall |
| `ObjectRelationWriter.objectRemovalRelations` | Genau eine verbleibende Referenz aus der Löschprüfung auslassen | `OBJECT_REFERENCED` im Negative-Fall nach Entfernen der ersten Kante |
| `ObjectRelationWriter.objectRemovalRelations` | Leere Eingangsmenge abweisen | Erfolgreicher Löschaufruf im Boundary-Fall |
| Fixture am Ausgang eines abgewiesenen Aufrufs | Persistierte Abweichung im Wert oder der Version eines Referenzierers, je einzeln | Vollständiger Vergleich seiner gelesen Instanz im Negative-Fall |
| Fixture am Ausgang eines abgewiesenen Aufrufs | Eine verbliebene Kante entfernen | Vergleich der eingehenden Kanten im Negative-Fall |
| Fixture am Ausgang eines abgewiesenen Aufrufs | Ein erfolgreiches Löschereignis oder Löschaudit hinzufügen, je einzeln | Keine zusätzliche Outbox-Zeile bzw. kein erfolgreiches Löschaudit im Negative-Fall |
| `ObjectComponent.deleteObjectRow` | Beim erfolgreichen Aufruf die Zielzeile stehen lassen | `OBJECT_NOT_FOUND` nach dem Löschen im Boundary-Fall |
| `ObjectWriteEffects.deletedObject` | Löschereignis auslassen oder seine Löschwirkung umstellen, je einzeln | Sichtbare Löschwirkung in der Outbox im Boundary-Fall |
| `ObjectComponent.delete` | Erfolgreiches Löschaudit auslassen | `OBJECT_DELETE` mit `EXECUTED` im Boundary-Fall |
| `ObjectComponent.deleteObjectRow` | Injizierte Speicherverletzung in einen anderen Fehler übersetzen | `OBJECT_REFERENCED` im vorhandenen Übersetzungsfall |
| `RecalculationRightCheck.check` | Den Fehlercode ersetzen, den bestehenden Vermerk schreiben oder entfernen, je einzeln | Code bzw. kein Speicheraufruf für den Vermerk bei `POLICY_UNAVAILABLE` |

Der Positivlauf `make -j2 solid-check test` auf `df1eb9d66` meldete Exit 0 nach 133 s. SOLID meldete 0 FAIL.
Die neuen Fälle einschließlich des erlaubten Gegenbilds zum Worker und die bestehende Speicherübersetzung
sind auf JDK 21 und 25 PASS. `40f003c59` hält die durch diesen Lauf geschriebenen Stempel. Die isolierten
Einzelproben beginnen auf diesem Commit.

Die Läufe auf `df1eb9d66`, `40f003c59` und `0ae34b4e3` stammen beim veröffentlichten Hauptzweigvorgänger
`2498d9bca`. Der Sensor-Doku-Abgleich änderte zwischen den jeweiligen Prüfständen ausschließlich diese
Slice-Datei, `harness/README.md` und `harness/sensors/test.md`. Die entsprechenden Stände mit Sensor-Doku
sind `40b02162e`, `35955f48b` und `fc1e6f5e7`. Alle ausführbaren Test- und Produktblobs stimmen in jedem
Paar überein. Bis zum Gate-Stand kam seit der Mutationsbasis außerdem die erzeugte Matrix
`docs/developer/spec-abdeckung.md` hinzu. Die beobachteten Stempel der Mutationsbasis sind bytegleich.

Bei den Fixture-Varianten liegt der veränderte Testzustand nach dem beobachteten Abbruch vor dem erneuten Lesen.
Damit prüfen sie empfindliche Zustandsorakel an der Testgrenze. Die daneben gelaufenen Mutationen machen getrennt
sichtbar, wie die Engine auf eine verbleibende oder leere Referenzmenge und den injizierten Speicherfehler reagiert.
Eine grüne Kontrolle ändert die interne Reihenfolge der Prüfung gewöhnlicher Referenzen. Der Bestand an
Kanten und das Ergebnis der Abweisung sind bei beiden Reihenfolgen gleich.

**Beobachtete Gegenproben.** Alle 16 roten Einzelvarianten der Tabelle endeten auf `40f003c59` mit Make-Exit 2.
Je Einzelpatch weist der frische JUnit-Bericht auf JDK 21 und 25 den vorgesehenen Fall nach. Die zulässige
Umkehrung der internen Prüfung gewöhnlicher Referenzen endete mit Exit 0 und bestand auf beiden JDKs. Bei der
Fixture-Abweichung an Wert, Version, Kante, Audit und Outbox bleibt die Fehlerantwort bestehen und das zugehörige
Zustands- oder Wirkungsorakel wird rot. Nach dem letzten Restore ist der Scratch-Worktree sauber entfernt.

**Nacharbeit zu F-1 aus dem unabhängigen Review `a6da1690` auf `f0ddb1a90`.**
`ObjectReferencedDeleteTest.assertRejected` vergleicht unmittelbar vor und nach jedem einzelnen abgewiesenen
Löschaufruf alle beobachteten `OBJECT_DELETE`-Audits mit `EXECUTED`. Die Zuordnung zum Aufruf folgt aus der
Änderung im lokalen Testspeicher. Der Filter erfasst erfolgreiche Lösch-Audits unabhängig von Objektkennung,
Mandant und Korrelation. `SPEC-123` d) und e) und `SPEC-442` Nr. 1 bestimmen das Audit einer Abweisung.

| Einzelprobe am Ausgang desselben abgewiesenen Aufrufs | Erwarteter Befund |
|---|---|
| `OBJECT_DELETE` mit `EXECUTED` und der Kennung eines Referenzierers hinzufügen | Der Audit-Vergleich im Negative-Fall wird rot, der Fehlercode bleibt `OBJECT_REFERENCED`. |
| `OBJECT_DELETE` mit `EXECUTED` und der Kennung des Löschziels hinzufügen | Die bestehende rote Gegenprobe bleibt am Audit-Vergleich rot. |
| `OBJECT_DELETE` mit `REJECTED` für das Löschziel als zulässiges Abweisungs-Audit hinzufügen | Der Negative-Fall bleibt grün. |

Die drei Varianten laufen einzeln in einem getrennten Prüfworktree über `make test` für beide JDKs.

Der Positivlauf `make -j2 solid-check test` auf `1fa9de311` endete nach 83 s mit Exit 0 und 0 SOLID-Fehlern.
Beide Löschfälle sind auf JDK 21 und 25 PASS. `1adf73d98` hält die dabei geschriebenen Unit-Stempel
und ist die Basis der drei Einzelproben. Ihr veröffentlichter Hauptzweigvorgänger ist `2498d9bca`.
Beide `EXECUTED`-Varianten endeten mit Make-Exit 2 und trafen auf beiden JDKs das Audit-Orakel des
Negative-Falls. Die `REJECTED`-Variante endete mit Exit 0 und bestand auf beiden JDKs. Der Prüfworktree
wurde nach dem Restore sauber entfernt. Seit der Probenbasis ergänzt diese Slice-Datei die Laufbelege.

**Beobachtete Zuordnungen.** Auf `0ae34b4e3` endeten `make contract-test`, `make stempel-check`,
`make spec-abdeckung` und `make coverage-check` im gemeinsamen Lauf nach 29 s mit Exit 0. Die Fallliste führt
1.999 Fälle mit Kennung, 511 Festlegungen ohne Nachweis und 0 Formbefunde. Das Testkit meldet 558 Vertragsfälle
PASS. Alle drei Integrations- und zwei Generatorstempel sind gültig und bytegleich. Die gemessene
Modulabdeckung bleibt auf dem Startwert und die Untergrenze beträgt 90 %.

| Geänderter Fall oder Bezug | Wirksame Zeilen in der erzeugten Fallliste |
|---|---|
| Abgewiesene Löschung bei zwei und einer verbleibenden Referenz | `SPEC-125` b) sowie [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) Negative (Löschen). Der Code und die vollständigen gelesenen Instanzen und Kanten tragen die Zuordnung. |
| Erfolg nach Entfernen der letzten Referenz | `SPEC-125` b), `SPEC-440` Nr. 2 h) und [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) Boundary (Löschen). Der Fall liest das Ziel erneut und beobachtet Audit und löschende Outbox. |
| Injizierter Speicherfehler und verlorenes Versionsschreiben | Je `SPEC-440` Nr. 3 mit dem tatsächlich geprüften Fehlercode; die Fälle unterscheiden die abgewiesenen Löschpfade. |
| Vermerk bei Policy-Ausfall und Freigabe | `SPEC-386` Nr. 9 a) (2) und (3) für den Fehlercode, die Schreibfreiheit am Vermerk und das Freigabeergebnis. |
| Guard-Feldtest N-4 | Die Startzeile `SPEC-356 Nr. 7` entfällt. Der ausführbare Methodenhash stimmt bytegleich mit `2498d9bca` überein. |

Die drei geänderten Testklassen haben keine Klassen-Tags. Der Vergleich prüft alle acht emittierten
Zeilen der neuen oder umgetaggten Fälle sowie die fehlende Zuordnung zu N-4.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`open` → `next` → `in-progress`):
[slice-334](../done/slice-334-objektbefehle-und-rechtepruefung-der-engine-belegen.md)
liegt in `done/` und ist auf `main` gemergt. Die Entscheidung zu N-4 steht in §1 Nr. 3 und der Präzisierungsauftrag in
[slice-434](../open/slice-434-reaktionen-der-objektpfade-der-engine-in-der-spezifikation-festlegen.md) §1 Nr. 18.
Die Closure von
[slice-437](../done/slice-437-reihenfolgen-und-schritte-der-objektpfade-der-engine-auf-die-spezifikation-stellen.md)
liegt nach der [Engine-Folge in Welle §5](../wave-011-testabdeckung.md#5-abhängigkeiten) auf `main`. Die
Testdateien von `blf-engine` sind frei von laufenden Änderungen in großem Umfang.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Satztabelle von `SPEC-126` hat mehr Zellen mit Fall, als ein Lauf mit
  Mutationen belegt; dann trennt der Planner die Rechteprüfung vom Löschen.
- `in-progress` → `open` (blockiert): Ein Satz von `SPEC-126` verlangt eine Reaktion, die der Code nicht zeigt; dann
  trägt ein eigener Slice mit Spezifikationsstelle die Korrektur.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, und die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Zustandsfälle verwenden gewöhnliche, blockierende Links. **Ausgang: entfallen.** Die Portfälle beobachten
  den Bestand vor und nach jeder Abweisung. Der Bestandsfall belegt separat die Übersetzung der Speicherverletzung.
- Die Antwortzellen der Policy übersteigen die im Worker beobachtete Guard-Prüfung. **Ausgang: weiter offen.**
  Die Zuständigkeiten der produktiven Policy-Bindung und des Sicherheitsnachweises stehen in §7.
- Die Tag-Zuordnung N-4 hätte den Guard-Feldtest als fachlichen Beleg gezählt. **Ausgang: entfallen.**
  §3 belegt die entfallene Fallzeile und den gleich gebliebenen Ausführungshash. Die Präzisierung trägt Slice 434
  Nr. 18.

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

### Gelieferte Nachweise

- **Referenziertes Löschen:** Die beiden Portfälle beobachten unveränderte Ziel- und Referenziererobjekte und
  Kanten bei einer oder zwei verbliebenen Referenzen. Bei jeder Abweisung bleiben die erfolgreichen Lösch-Audits
  und die Outbox unverändert. Nach Wegfall der letzten Kante zeigen Objektport, Audit und Outbox die Löschung.
  Der Bestandsfall mit der Speicherverletzung belegt die Übersetzung am Objektpfad.
- **Worker:** Bei `POLICY_UNAVAILABLE` bleibt der vorhandene Neuberechnungsvermerk bestehen. Die Gegenkontrolle
  mit `Allow` liefert den neuen Wert und entfernt den Vermerk mit seiner Version.
- **N-4:** Der Vergleich der ausführbaren Methode ergibt denselben Hash wie auf `2498d9bca`. In der erzeugten
  Fallliste entfällt der unbelegte Bezug zu `SPEC-356` Nr. 7. Die verbindliche Zuordnung trägt
  [slice-434](../open/slice-434-reaktionen-der-objektpfade-der-engine-in-der-spezifikation-festlegen.md) §1 Nr. 18.
- **Gegenproben:** Auf JDK 21 und 25 sind 16 rote Varianten und eine zulässige Prüfreihenfolge in §3 belegt.
  F-1 ergänzt zwei rote Varianten mit erfolgreichen Lösch-Audits sowie einen grünen Fall mit `REJECTED`.
- **Sensoren:** Vertragsbericht 558 PASS. `make spec-abdeckung` meldet 1.999 Fälle mit Kennung, 511 Festlegungen
  ohne Nachweis im Gesamtbestand und 0 Formbefunde. Die acht relevanten Fallzeilen und die gültigen, bytegleichen
  Integrations- und Generatorstempel sind in der Verifikation belegt. `blf-engine` erreicht 94,8 % der Zeilen
  und 82,1 % der Zweige bei Untergrenze 90. Die Sensor-Zeile und ihre Beschreibung stehen im Testcommit.
- **Rollenbelege:** [Review](../../../reviews/2026-12-15-slice-439-review.md) in `a6da1690`,
  [Nachreview](../../../reviews/2026-12-15-slice-439-nachreview.md) in `14063fa00` und
  [Verifikation](../../../reviews/2026-12-15-slice-439-verifikation.md) in `e0e735c7d`. F-1 ist geschlossen.
  Für den internen Test-Slice entfällt die Validierung auf End-Nutzer-Wert.
- **Gates:** Vollgate des Implementers auf `4139de223` Exit 0 nach 319 s. Hauptzweig-Vollgate auf `71bc5d546`
  Exit 0 nach 320 s. Beide festen Unit-Stichproben nach `SPEC-024` Nr. 6 sind PASS.
  Der Lieferdiff umfasst drei Dateien in den Engine-Testquellen, die Sensor-Dokumentation,
  die erzeugte Matrix, zwölf Unit-Stempel/Messdateien und Planungs- und Prüfdokumente. Nach dem Pfadabgleich zu
  `SPEC-542` Anm. 10 Nr. 7 entfällt der E2E-Lauf für diesen Slice. Die Wellen-Closure trägt ihre E2E-Pflichtläufe.

### Steering Loop und verbleibende Träger

- **Steering-Loop-Eintrag:** Ein Orakel für ausbleibende Löschwirkungen erfasst vor und nach jedem einzelnen
  Portaufruf die betroffene Zustandsmenge. Bei erfolgreichen Lösch-Audits umfasst sie auch falsch zugeordnete
  Ereignisse. Zulässige Abweisungsereignisse prüft eine getrennte Gegenprobe.
- **Beobachtungs-Register:**
  [`BEO-ALL/tragende-stelle-ohne-fall`](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-439.md).
- **Offene Antwortzellen:** §3 unterscheidet den beobachteten Vertragsstand von offenen Antworten am Objektport.
  [slice-073](../open/slice-073-ausgelieferte-policy-statt-fester-zuteilung.md) trägt die produktive Policy-Bindung
  für den Objekt- und Relationsweg. Die geplante
  [Welle 007](../in-progress/roadmap.md#nächste-wellen) trägt die Sicherheits- und Kompositionsnachweise.
  Für die offenen Ausgabezellen gelten die Katalognachweise aus `SPEC-126` und `SPEC-057`.
- **Drei Paarungen:** Die Wellen-Closure prüft Anker, Folge-Slices und Register.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt Testquellen von
`blf-engine`.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-13 gesichtet. Treffer:
`BEO-ALL/spec-zeile-sagt-mehr-als-ihre-tragende-stelle`, `BEO-ALL/tragende-stelle-ohne-fall` (verkörpert) — jede
Zeile der DoD nennt, was die Klasse trägt, nicht was der Titel des Slice sagt.

Alle berührten Sub-Areas GF.
