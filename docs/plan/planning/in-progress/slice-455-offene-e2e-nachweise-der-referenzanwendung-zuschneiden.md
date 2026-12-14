# Slice slice-455: Offene E2E-Nachweise der Referenzanwendung zuschneiden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md).

**Berührte Spec-Stellen:** [`SPEC-085`](../../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog)
(`E2E-007`, `E2E-011`, `E2E-053`) ·
[`SPEC-304`](../../../../spec/specification.md#spec-304--mandantentrennung-im-nachweis) (`TEN-E2E-004`) ·
[`SPEC-384`](../../../../spec/specification.md#spec-384--berechtigungsmodell-struktur-prüffälle-und-aktivierung)
Nr. 2 f) ·
`SPEC-004` j) · `SPEC-545` Anm. 12 Nr. 6.

**Verantwortlich:** Codex (Architect, Zweig `slice-455`).

**Autor:** Codex (Planner). **Datum:** 2026-12-14.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Architect legt den Zuschnitt und die Träger für die konkret fehlenden Nachweise der Referenzanwendung
aus [slice-429](../done/slice-429-e2e-faelle-zu-policy-rechten-mandanten-identitaet-und-audit-taggen.md) §7 fest.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Neue Assertions und fachliche Änderungen gehören in die Träger, die der Architect in §2 benennt.
- Die übrige Fallinventur aus slice-429 bleibt der Beleg des Nachtaggens. Eine technische Variante oder ein
  Teilbeleg begründet für sich keine weitere Pflichtzeile des Katalogs.
- Form und Verlinkung von Vertragsfall-Kennungen führen
  [slice-450](../open/slice-450-kennungen-der-vertragsfaelle-und-form-der-matrix-der-festlegungen-entscheiden.md) und
  [slice-451](../open/slice-451-make-spec-abdeckung-prueft-fallkennungen-im-code-gegen-die-spezifikation.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] **Objektmutation und Löschung.** Die Satztabelle ordnet `E2E-007` den Konkurrenzfall aus `DurchstichTest.kt`
      und das Rücklesen des Gewinnerwerts samt aktueller Objektversion nach Erfolg und Versionskonflikt zu. Für
      `E2E-011` vergleicht sie die Löschprobe mit der Nutzlast- und Auditvorgabe sowie der vollständigen Form des
      Löschprotokolls. Für `TEN-E2E-004` grenzt sie die geprüften direkten Modulaufrufe vom Nachweis über den
      Mandanten-Löschlauf ab. Der produktive Lauf erhält die Bestände von B und leert für A jeden zu löschenden
      Bestand. Sein erster Commit enthält das Löschprotokoll. Jede nach dem Abgleich fehlende Pflicht erhält
      einen Träger.
- [x] **Aktivierung und Neuberechnung.** Die Satztabelle für `E2E-053` ordnet den bestehenden Aktivierungs-,
      Prozessabbruch- und Prioritätsfällen ihre Schritte und Orakel je Komposition zu. Sie weist die fehlende Folge
      für den alleinigen Stand 1 nach Aktivierungsfehlern vor Commit und beim Audit, mit Prozessabbruch nach der
      ersten festgeschriebenen Gruppe und Wiederaufnahme, gesondert aus. Die Satztabelle hält die Wirksamkeit
      mit dem Commit und die Auftrags- und Aufgabendatensätze nach jedem Schritt fest. Regelentfall und
      fehlender gepinnter Stand lassen das Objekt unverändert. Bei vollständiger Auslassung endet der
      Auftrag ohne Objektmutation in `COMPLETED` und entfällt aus den offenen Einträgen. Jede fehlende Pflicht
      erhält einen Träger. Die Auftrags- und Abschlussorakel für T1, T2 und T3 gelten je Stand.
- [x] **Policy-Graph.** Die Satztabelle zu `SPEC-384` Nr. 2 f) trägt die Gegenprobe als Pflicht-Orakel. Dieselbe
      wirksame Rolle und ein erreichbares Ziel gleichen Typs bleiben erhalten. Nur das geprüfte Zielattribut
      wechselt zwischen Übereinstimmung und Abweichung. Erwartet sind `ALLOW` und `DENY` ohne wirksames
      Quellenverbot. Ort und Träger der Probe stehen fest.

Die Träger führen den übernommenen Satz oder Pflichtfall mit Ort und erwarteter Wirkung im Ziel oder in der DoD.
Der Architect hält je Katalogzeile fest, welche Teilbelege zusammen das geltende Orakel tragen und ob dafür eine
Präzisierung der Zeile nötig ist.

- [x] `make gates` grün. Die Closure hält die Stempelpflicht für Integrations- und Generator-Einheiten ein.
- [x] Review und Verifikation durch getrennte Kontexte. Die Reports liegen unter `docs/reviews/`.
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags entfällt (interne Nachweisplanung).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft Anker, Folge-Slice und Register.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| Dieser Plan, §3 und §7 | update | Satztabelle der Pflicht-Orakel mit Beleg, Komposition, konkretem Rest und Träger. |
| [slice-456](../open/slice-456-versionskonflikt-und-objektloeschung-im-e2e-belegen.md#2-definition-of-done), [slice-457](../open/slice-457-regelaktivierung-und-rueckschreibvorrang-im-e2e-belegen.md#2-definition-of-done), [slice-458](../open/slice-458-mandantenloeschlauf-im-e2e-belegen.md#2-definition-of-done) | neu | Gemeinsame E2E-Fixtures für die noch fehlenden Pflichtorakel der Katalogzeilen. |
| [slice-073](../open/slice-073-ausgelieferte-policy-statt-fester-zuteilung.md#2-definition-of-done), §1–3 | update | Gegenprobe zum Zielattribut am vorhandenen Nachweis der Policy-Bindung. |
| [Roadmap §Nächste Wellen](../in-progress/roadmap.md#nächste-wellen) | update | Die geplante Welle 007 führt die drei E2E-Träger. |

### Belegstand und Wahl der Teststufe

[slice-429](../done/slice-429-e2e-faelle-zu-policy-rechten-mandanten-identitaet-und-audit-taggen.md#fallzuordnung)
hält den Beleg auf `f0b9bdb7b` fest. Die drei Berichte für `durchstichTest`,
`keycloakTest` und `ganzerWegTest` unter `embedded` enthalten 171, 12 und einen bestandenen Fall. Die hier
abgeglichenen JUnit-Fälle haben im Laufbericht `scenarioId: []`. `make e2e-report` meldete nach ihrem Abgleich die
126 erwarteten Fälle ohne Szenario im Zuschnitt von Slice 429. Die Berichte und JUnit-Zeilen liegen im Laufarchiv
dieser Closure. Ein Lauf für `distributed` steht in der heutigen Liste der Läufe noch aus.

Die vier Katalogzeilen behalten ihre Katalogfassung. `SPEC-085` nennt für `E2E-007`, `E2E-011` und `E2E-053`
„beide“. `SPEC-304` Nr. 3 bindet `TEN-E2E-004` mit demselben Fixture an beide Kompositionen. Der Bericht bildet
`PASS` je vorhandener Komposition aus den mit der Kennung versehenen Fällen. Die fachliche Prüfung der Assertions
trägt das Review. Nach [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 f)
trägt die Katalogkennung erst ein vollständiger, gemeinsam ausgewerteter Nachweis der Zeile. Bestehende
Teilbelege tragen weiterhin ihre belegte Klausel. Das Zielattribut in `SPEC-384` Nr. 2 f) ist eine solche
Klausel und bekommt eine Gegenprobe ohne eigene Katalogkennung.

### Trägerabgleich

- `E2E-007` und `E2E-011` teilen Objektport, Komposition und Zustandssichten. Slice 338 übt Objekt-, Befehls-
  und Löschspeicher in `src/test`. Slice 351 und Slice 353 prüfen Teile der Basiskomposition in `src/test`.
  Für den fachlichen Lauf beider Zeilen ist
  [slice-456](../open/slice-456-versionskonflikt-und-objektloeschung-im-e2e-belegen.md#2-definition-of-done) zuständig.
- Slice 346 belegt den Core der Aktivierung samt Auftragsgruppen. Slice 454 trägt Restarbeit und Leerlauf.
  Ihr Gegenstand reicht bis zum Worker-Vertrag. Den kombinierten Aktivierungs-, Abbruch- und Vorrangablauf
  der Katalogzeile trägt
  [slice-457](../open/slice-457-regelaktivierung-und-rueckschreibvorrang-im-e2e-belegen.md#2-definition-of-done).
- `AustrittUeberAlleModuleTest.kt` prüft Modul-Speicher direkt. In der Referenzanwendung fehlt die Bindung des
  produktiven `TenantAdministrationPort` samt Worker nach `SPEC-301` Nr. 5. Die Roadmap trägt die
  Mandantenverwaltung in Welle 005.
  [slice-458](../open/slice-458-mandantenloeschlauf-im-e2e-belegen.md#2-definition-of-done) trägt den E2E-Nachweis,
  sobald diese Implementierung in beiden Kompositionen angebunden ist.
- Slice 352 prüft Modellkomposition in `src/test`. Slice 377 schärft Wege und Aufwand der Relationsauswertung,
  Slice 378 Antworten bei fehlendem oder unbekanntem Ziel. Die Gegenprobe bei einem **vorhandenen** erreichbaren
  Ziel passt als Ergänzung zur vorhandenen DoD der produktiven Policy-Bindung in
  [slice-073](../open/slice-073-ausgelieferte-policy-statt-fester-zuteilung.md#2-definition-of-done).
- Slice 431 trägt weitere Tags für den Bestand. Die neuen Orakel bleiben eine Aufgabe der hier benannten
  Träger. Die vier Katalogzeilen gehen in die geplante Welle 007 für E2E und Parität. Deren Roadmap-Trigger
  sind Wellen 005, 006 und 012 in `done/` sowie die dort genannten Entscheidungen auf `Accepted`. Die
  Folgepläne setzen zusätzlich den aufrufbaren Weg und gemeinsamen Runner voraus.

### Satztabelle der Pflicht-Orakel

Vorhandene Teilbelege in der Tabelle sind aus dem Lauf `embedded-durchstichTest`. Fallnamen und Befunde lassen
sich über
[slice-429](../done/slice-429-e2e-faelle-zu-policy-rechten-mandanten-identitaet-und-audit-taggen.md#fallzuordnung)
auflösen. Für `distributed` steht der Nachweis in allen vier Katalogzeilen aus.

| Stelle und Pflicht | Vorhandener Beleg | Fehlendes Orakel und Träger |
|---|---|---|
| `E2E-007`: zwei Schreibversuche derselben Version, Konflikt statt Lost Update | `DurchstichTest.kt`: genau ein Erfolg über den Objektport, der andere `OBJECT_VERSION_CONFLICT`, je zwei Zeilen in Historie und Audit (Anlage und Änderung). | Das erfolgreiche Resultat seinem Eingabewert zuordnen und aktuellen Wert und Version über den Objektport und im persistierten Zustand rücklesen. Der Stand des Gewinners bleibt erhalten. [slice-456](../open/slice-456-versionskonflikt-und-objektloeschung-im-e2e-belegen.md#2-definition-of-done) |
| `E2E-011`: O ohne eingehende Referenzen, Historie und wartendes Ereignis | `ObjectDeletionCleanupDurchstichTest.kt` vergleicht den gespeicherten Bestand. O und seine Historie sind entfernt. Der Outbox-Vergleich hält sämtliche alten Zeilen im Datenbankabbild. | Über den Objektport die Nichtlesbarkeit prüfen. Das konkret wartende Ereignis an O binden und seine unveränderte Struktur und Wertfreiheit prüfen. [slice-456](../open/slice-456-versionskonflikt-und-objektloeschung-im-e2e-belegen.md#2-definition-of-done) |
| `E2E-011`: kein synthetischer Wert im Löschumfang | Derselbe Fall prüft synthetische Marker in Tabellenabbildern und das Entfernen der wartenden Werte. | Die im Fixture eingegebenen Werte an den Scopes Objekt, Historie, Outbox und Aufträge vollständig prüfen, die Wertfreiheit der Ereignisausgaben am strukturierten Inhalt. [slice-456](../open/slice-456-versionskonflikt-und-objektloeschung-im-e2e-belegen.md#2-definition-of-done) |
| `E2E-011`: Audit mit Kennungen und vollständiges Löschprotokoll | Derselbe Fall prüft das Wachstum der Auditkette um eine Zeile und eine Löschprotokollzeile mit der Kennung von O. | Den fachlichen Inhalt des konkreten `OBJECT_DELETE` auf die zulässigen Kennungen begrenzen. Audit-Umschlag nach `SPEC-123`, keine zusätzlichen Fachfelder oder Klartexte. Genau den gespeicherten Eintrag `{ tenantId, objectId, deletedAt }` nach `SPEC-125` f) prüfen und für den zugehörigen Mandanten die Leserprojektion `{ objectId, deletedAt }` beobachten. [slice-456](../open/slice-456-versionskonflikt-und-objektloeschung-im-e2e-belegen.md#2-definition-of-done) |
| `E2E-011`: Provisionierung und Restore | Die Katalogzeile weist auf eigene Abnahmefälle. | `PROV-E2E-011` und Restore-Test nach `SPEC-203` Nr. 4 (c) bleiben die benannten Träger. |
| `TEN-E2E-004`: Frist, A und unverändertes B | `AustrittUeberAlleModuleTest.kt` bestückt Modultabellen für A und B, ruft `eraseTenant` direkt je Speicher auf und zählt danach keine Zeile für A und je eine für B. | Vormerkung über Verwaltungsport, wartendes Ereignis und mehr Objekte als die Gruppengröße. Eine Sekunde vor Fälligkeit keine Löschung, zum Termin Gruppenlauf. B bleibt auch bedienbar. [slice-458](../open/slice-458-mandantenloeschlauf-im-e2e-belegen.md#2-definition-of-done) |
| `TEN-E2E-004`: erster Commit, Abbruch, Fortsetzung, Löschumfang | Derselbe Fall zählt die verbleibenden Modulzeilen nach dem direkten Aufruf. | Der erste Commit setzt `erasureStartedAt` und enthält genau `{ tenantId, deletedAt }` für A mit `deletedAt = erasureStartedAt`. Prozess nach erster festgeschriebener Gruppe abbrechen und neu starten. Protokoll bleibt unverändert und eindeutig. Je löschpflichtigem Bestand nach `SPEC-301` Nr. 5 b) A und B vorher belegen und am Ende über den produktiven Lauf prüfen: A leer, B unverändert. Getrennt davon Scanner in Objekt, Historie, Outbox, Aufträgen und Tresor. [slice-458](../open/slice-458-mandantenloeschlauf-im-e2e-belegen.md#2-definition-of-done) |
| `TEN-E2E-004`: Provider antwortet `PENDING`, unvollständig `DESTROYED`, vollständig `DESTROYED` | Der Modul-Speicherfall ruft keinen Provider. | Vor Abschluss `DELETION_PENDING`, Metrik für A, `CANCEL_DELETION` und Anwendungsaufruf in A abgewiesen, B wirksam. Vollständige Pseudonymisierungsschlüsselvernichtung, genau ein Ereignis je Schlüssel einschließlich bereits zuvor vernichteter, seit Start kein neuer Bestandsdatensatz. [slice-458](../open/slice-458-mandantenloeschlauf-im-e2e-belegen.md#2-definition-of-done) |
| `TEN-E2E-004`: terminaler Zustand und Aufbewahrung | Der Modul-Speicherfall beobachtet keinen Zustandsübergang der Verwaltung. | `DELETED`, Wiederanlage mit A ausgeschlossen. Audit-Signatur- und Verifikationsschlüssel bleiben verfügbar. Kettenprüfung `OK` auch nach Löschung und `HASH_MISMATCH` für A nach Änderung eines aufbewahrten Ereignisses. [slice-458](../open/slice-458-mandantenloeschlauf-im-e2e-belegen.md#2-definition-of-done) |
| `E2E-053`, Lauf 1: erster Commit und Pause | `RuleActivationPostgresTest.kt`, „abgeloester Stand und sein Nachfolger …“: T1/T2-Aufträge offen, Aufgabenliste leer, anschließend eine Gruppe T1 mit Cursor und richtiger Menge. | Jeder erfolgreich aktivierte Stand ist mit dem Commit wirksam, vor der Aufgabenanlage für diesen Stand. Aktiven Stand und gespeicherte Auftrags- und Aufgabendatensätze nach jedem Schritt lesen. Je Auftrag `packageId`, `sequence`, `typeId` und `completed` prüfen. T1 größer, T2 kleiner als die konfigurierte Gruppe. Haltepunkt nach dem ersten **festgeschriebenen** T1-Gruppencommit. [slice-457](../open/slice-457-regelaktivierung-und-rueckschreibvorrang-im-e2e-belegen.md#2-definition-of-done) |
| `E2E-053`, Lauf 1: Stand 2, T2 getrennt, zwei T1-Aufträge | Derselbe Fall liest zwei offene T1-Aufträge und einen T2-Auftrag. T2 schließt bei noch offenem T1-Auftrag aus Stand 1. Die Endliste prüft Objektmenge je Typ und Ursachenversion. | Offenheit und Abschluss je Typ **und** Stand über den ganzen Lauf beobachten. T1 aus Stand 1 setzt erst nach Lösen der Pause fort und schließt erst mit der letzten Aufgabe. T2 schließt unabhängig. Keine Aufgabe für T3. [slice-457](../open/slice-457-regelaktivierung-und-rueckschreibvorrang-im-e2e-belegen.md#2-definition-of-done) |
| `E2E-053`, Lauf 1: Stand 3 erst nach Abarbeitung | Derselbe Fall beobachtet den wirksamen Prozessstand ohne zusätzliche Aktivierungsaufträge. Die Aktivierung von Stand 3 liegt dort vor dem Leeren der Aufgabenanlage. | Stand 3 nach dem Leeren der fälligen Arbeit aktivieren und unmittelbar wirksamen Stand ohne Auftrag beobachten. [slice-457](../open/slice-457-regelaktivierung-und-rueckschreibvorrang-im-e2e-belegen.md#2-definition-of-done) |
| `E2E-053`, Lauf 2: Fehler vor Commit und beim Audit, dann Erfolg | `RuleActivationPostgresTest.kt`, „Audit und Abbruch vor dem Commit …“: unveränderter aktiver Stand, gleiche Zahl Auditzeilen und keine offenen Aufträge oder Aufgaben nach beiden Fehlern. Erfolgreicher Versuch erzeugt die erwartete Auftragsanlage. | Beide Fehler und der Erfolg laufen in **derselben** Folge für allein Stand 1 bis zum festgeschriebenen Gruppencursor. Nach jedem Versuch aktiven Stand und korrelierte Aktivierungsereignisse prüfen sowie die gespeicherten Auftrags- und Aufgabendatensätze lesen. Beide Fehlversuche erzeugen weder Auftrag noch Aufgabe noch Aktivierungsereignis und behalten den bisherigen aktiven Stand. Der erfolgreiche Stand ist mit dem Commit vor Aufgabenanlage wirksam. [slice-457](../open/slice-457-regelaktivierung-und-rueckschreibvorrang-im-e2e-belegen.md#2-definition-of-done) |
| `E2E-053`, Lauf 2: echter Abbruch und Wiederanlauf | `RuleActivationProcessTest.kt` beendet eine Kind-JVM nach erster festgeschriebener T1-Gruppe. Eine zweite JVM setzt fort. Die Endmenge weist keine Aufgabe doppelt aus, umfasst dort aber zwei Stände. | Allein Stand 1 nach den zwei Aktivierungsfehlern. Prozessidentität, Fortschritt und Aufgabenmengen je Typ lesen. Genau eine Aufgabe je Objekt von T1 und T2 mit `causeId` gleich `packageId` und `causeVersion` gleich `sequence`. Der Worker kann T2 bei offenem T1 fertigstellen. Der Auftrag für T1 bleibt bis zur letzten Aufgabe offen. `openActivations` führt T1 und T2 aus Stand 1 bis zum jeweiligen Abschluss. T3 hat keinen Auftrag und keine Aufgabe. [slice-457](../open/slice-457-regelaktivierung-und-rueckschreibvorrang-im-e2e-belegen.md#2-definition-of-done) |
| `E2E-053` und `SPEC-004` j): älterer Auftrag schreibt bei ausstehendem neuerem | `RecalculationPriorityPostgresTest.kt`, „alter Auftrag schreibt weitergefuehrtes Attribut …“: alter Wert und Version festgeschrieben, während der neuere Auftrag offen ist. Danach schreibt der neuere den neuen Wert. | Das Orakel in das gemeinsame Fixture für beide Kompositionen übernehmen. [slice-457](../open/slice-457-regelaktivierung-und-rueckschreibvorrang-im-e2e-belegen.md#2-definition-of-done) |
| `E2E-053`: neuerer gewinnt, auch bei Gleichwert mit pausiertem altem Vergleich | `RecalculationPriorityPostgresTest.kt`, „neuer Gleichwert sperrt nur den betroffenen alten Schreibvorgang …“: älteres Ergebnis pausiert vor der atomaren Fortschreibung, neueres bestätigt den bisherigen Wert. Objekt, Version und Ereignisliste bleiben erhalten und der alte Auftrag verschwindet aus den offenen Einträgen. | Beide Fälle mit wechselndem und bestätigtem neuerem Ergebnis ausführen. Im Konkurrenzfall den alten Vergleich nach Abschluss des neueren Auftrags freigeben. Abschluss und Nutzlast-/Versionswirkung pro Auftrag lesen. [slice-457](../open/slice-457-regelaktivierung-und-rueckschreibvorrang-im-e2e-belegen.md#2-definition-of-done) |
| `E2E-053`: Regelentfall | Die obigen Prioritätsfälle rechnen eine im Nachfolger weitergeführte Regel. | Den Nachfolger ohne die einzige vom Altauftrag berechnete Regel aktivieren. Prüfen, dass der Altauftrag den Wert und die Objektversion unverändert lässt. [slice-457](../open/slice-457-regelaktivierung-und-rueckschreibvorrang-im-e2e-belegen.md#2-definition-of-done) |
| `E2E-053`: fehlender gepinnter Stand | Die vorhandene Probe zur veränderten historischen Quittung beobachtet den Auftragsaufbau. | Den fehlenden gepinnten Stand vor dem Rückschreiben auslösen. `RULE_SNAPSHOT_UNAVAILABLE` prüfen und beobachten, dass das Objekt ohne Rückschreiben unverändert bleibt. [slice-457](../open/slice-457-regelaktivierung-und-rueckschreibvorrang-im-e2e-belegen.md#2-definition-of-done) |
| `E2E-053`: vollständig ausgelassene Ergebnisse | Der Gleichwert-Konkurrenzfall zeigt bereits abgeschlossene Aufträge, unveränderte Objektdaten und leere offene Einträge im kontrollierten Aufbau. | Im gemeinsamen Fixture die vollständige Auslassung für einen Auftrag explizit halten. `COMPLETED`, kein Objektupdate einschließlich Version und Ereignis, der Auftrag fehlt in den offenen Einträgen. [slice-457](../open/slice-457-regelaktivierung-und-rueckschreibvorrang-im-e2e-belegen.md#2-definition-of-done) |
| `SPEC-384` Nr. 2 f): Zieltyp, Pfad und `target.condition` treffen gemeinsam zu | `TenantPolicyGraphDurchstichTest.kt` verwendet den erreichbaren Zieltyp mit `name = oben` und wirksamer Rolle. Die Abweisungen greifen über entzogene Berechtigung oder das Verbot auf der Ressource. | Dieselbe Relationsanfrage, derselbe Mandant, dieselbe Rolle, derselbe erreichbare Zieltyp und Pfad. Bei neutraler Quellressource ausschließlich das Zielattribut auf einen abweichenden Wert setzen. `ALLOW` beim passenden, `DENY` beim abweichenden Wert. [slice-073](../open/slice-073-ausgelieferte-policy-statt-fester-zuteilung.md#2-definition-of-done) |

Der Haltepunkt unterscheidet die Läufe. In Lauf 1 wird der Prozess nach dem ersten Commit für T1 weiter
verwendet und erst nach Wirksamwerden von Stand 2 freigegeben. In Lauf 2 wird der Prozess nach diesem
Commit beendet und der offene Cursor nach dem Neustart gelesen. Der Prozessbeleg umfasst die gespeicherte
Gruppe und die Identität der laufenden Testinstanz.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): slice-429 liegt in `done/`. Der abgelegte E2E-Bericht und die Fallliste aus §7
weisen die in §2 genannten fehlenden Zuordnungen oder Orakel aus.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next`: Die Satztabelle findet einen Widerspruch zwischen Katalog und Lastenheft, der eine
  Vertragsentscheidung über die in §2 genannten Nachweise hinaus verlangt. Der Planner trennt diese Entscheidung ab.
- `in-progress` → `open`: Eine laufende Änderung ersetzt eine der hier betroffenen Katalogzeilen. Die Entscheidung
  wartet auf den integrierten Wortlaut.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Satztabelle weist jeden Pflichtschritt aus §2 mit Beleg oder auflösbarem Träger aus. Review und Verifikation
bestätigen die Zuordnung und `make gates` ist grün. §7 enthält den Steering-Loop-Eintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Gleiche Kennungen an mehreren Teilbelegen können einen unvollständigen Szenarioablauf als grün ausweisen.
  Die Satztabelle hält die Pflicht-Orakel und die Bestückung je Komposition fest. **Ausgang: entfallen.** Die Träger
  vergeben die Katalogkennung nach dem vollständigen Nachweis.
- Eine plausible Alternative zum ausgeschriebenen Haltepunkt kann einen anderen Auftragsübergang beobachten.
  Die Entscheidung hält fest, nach welcher festgeschriebenen Gruppe gelesen, angehalten oder neu gestartet wird.
  **Ausgang: entfallen.** Die Satztabelle nennt beide unterschiedlichen Laufpfade und deren gemeinsame Grenze.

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

**Architect-Entscheid:**
[slice-456](../open/slice-456-versionskonflikt-und-objektloeschung-im-e2e-belegen.md#2-definition-of-done),
[slice-457](../open/slice-457-regelaktivierung-und-rueckschreibvorrang-im-e2e-belegen.md#2-definition-of-done)
und [slice-458](../open/slice-458-mandantenloeschlauf-im-e2e-belegen.md#2-definition-of-done)
tragen die offenen fachlichen E2E-Nachweise in der geplanten Welle 007.
[slice-073](../open/slice-073-ausgelieferte-policy-statt-fester-zuteilung.md#2-definition-of-done)
trägt die zusätzliche Zielattribut-Probe als Klauselnachweis der vorhandenen Policy-Bindung.
Die Teilbelege in §3 halten den belegten Stand der Basiskomposition fest. Die Katalogzeilen und ihre Teststufen
gelten fort.

**Steering-Loop-Eintrag:** Die fachliche Zuordnung für ein Katalogszenario bleibt offen, bis der in der
Satztabelle benannte Nachweis jedes seiner Pflichtorakel in jeder geforderten Komposition trägt.
Die beobachtete Abweichung zwischen Testlauf und fachlichem Szenarionachweis ist im vorhandenen Eintrag
`BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` mit dem Beleg aus Slice 429 verankert.

Die vier unabhängigen Berichte sind in `aa2b93e42` übernommen.

| Rolle | Verdikt und Beleg |
|---|---|
| Review | F-1 bis F-4 an den Trägerplänen, [Erstbericht](../../../reviews/2026-12-14-slice-455-review.md). |
| Nachschau | F-1 bis F-4 behoben auf `2c18f101a`, [Bericht](../../../reviews/2026-12-14-slice-455-review-nachschau.md). |
| Verifier | V-1/V-2 zum Aktivierungs- und Rückschreiborakel, [Bericht](../../../reviews/2026-12-14-slice-455-verifikation.md). |
| Nachverifikation | V-1 und V-2 geschlossen auf `6675fb93c`, [Bericht](../../../reviews/2026-12-14-slice-455-nachverifikation.md). |

**Läufe:** `make -j2 gates` auf `main` bei `491f0612c` Exit 0 nach 322 s einschließlich Stempelprüfung. Der gemeinsame Diff zur Ausgangsbasis umfasst ausschließlich Planungs- und Review-Dokumente.
Ein E2E-Closure-Auslöser nach `SPEC-542` Anm. 10 Nr. 7 entfällt.

**Beobachtungs-Register:** Der [Beleg zur Übergabe der Pflichtorakel](../observations/BEO-ALL/uebergebener-befund-ohne-traeger/evidence/slice-455.md) hält die Nacharbeit an den E2E-Trägern fest.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt die Sub-Area `*` (Kürzel `ALL`). Der Slice berührt darin
die Szenarien-Kataloge und die Planung ihrer Nachweise.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-14 gesichtet.
`BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` führt den Beleg zur unvollständigen fachlichen Zuordnung.
Die Ausgangsfälle stehen in slice-429 §7.

Alle berührten Sub-Areas GF.
