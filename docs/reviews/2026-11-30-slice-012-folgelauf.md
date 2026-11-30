# Review-Report: slice-012-review-objektmodell-prozesse — 2026-11-30, Folgelauf

**Review-Art:** Spec-Review (Adaption `MR-005`), Folgelauf nach Ende-Regel 2 des Leitfadens. Er prüft allein, was der
erste Lauf (`2026-11-30-slice-012.md`) offen gelassen hat:

- a) die nur punktuell gelesenen Stellen der Sicht, gegen alle vier Prüffragen;
- b) die vierte Prüffrage (prüfbar) für alle elf Kennungen, an Beschreibung, Akzeptanzkriterien und Grenzen des
  Lastenhefts.

Findings des ersten Laufs sind nicht wiederholt; wo eines berührt ist, steht seine Kennung (`H-`, `M-`, `L-`, `I-`).

**Gegenstand:** Stand `a6f6175` auf `main`; `spec/` unverändert. Nicht festgeschrieben sind der Leitfaden (Version 4),
die Welle-Datei und der erste Bericht. Gebiet wie im ersten Lauf:
[`LH-FA-01`](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code),
[`LH-FA-02`](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[`LH-FA-03`](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
[`LH-FA-04`](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[`LH-FA-07`](../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich),
[`LH-FA-08`](../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung),
[`LH-FA-09`](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
[`LH-FA-10`](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[`LH-FA-11`](../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen),
[`LH-FA-12`](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
[`LH-FA-14`](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete).

**Skill:** `.harness/skills/reviewer.md` Version 4 (Arbeitsbaum über `a6f6175`)
**Modell:** claude-sonnet-5-5 · **Datum:** 2026-11-30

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

**Eingangs-Kontext:**

- `slice-012-review-objektmodell-prozesse` (Plan) und der erste Bericht
- Lastenheft: die elf Anforderungen im Wortlaut, dazu
  [`LH-FA-36`](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) für ein Finding
  außerhalb des Gebiets
- Sicht: der ganze Text (Architekturgrundsatz bis Schluss)
- Spezifikation: die Testfallreihen (Umfang unter „Ungeprüft“) und die Abschnitte, auf die ein Finding sich stützt
- [`ADR-0002`](../plan/adr/0002-code-first-objektmodell.md) (Status `Proposed`)
- Slices in `open/`: nach den Gegenständen der Findings durchsucht; keiner führt einen
- `AGENTS.md` (Hard Rules)

---

## Findings

Pfad-Kürzel: S = `spec/specification.md`, L = `spec/lastenheft.md`, A = `spec/architecture.md`. Das Zitat ist der
Anker, die Zeile Lesehilfe. „Gate: nein“ heißt: kein vorhandener Lauf bestätigt den Befund.

### HIGH

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F2-H-1 | HIGH | Das Lastenheft behandelt ein Pflichtfeld in einer Typerweiterung als inkompatible Änderung, die der Vergleich meldet und die Registrierung nicht abweist; `SPEC-253` Nr. 8 c) und [`ADR-0002`](../plan/adr/0002-code-first-objektmodell.md) weisen es mit `TYPE_REGISTRATION_INVALID` ab. **Szenario:** Eine Anwendung ergänzt die Identität um ein Pflichtfeld und plant die Nachpflege des Bestands selbst; nach dem Lastenheft startet sie, nach der Spezifikation scheitert die Initialisierung. Kein Akzeptanzkriterium und kein Fall nennt den Ausgang. | [`LH-FA-01`](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) c), [`LH-FA-07`](../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich) | L · „Ein Pflichtfeld in einer Erweiterung ist wie jedes neue Pflichtfeld eine“ (136); S · „Ein Erweiterungsattribut ist nullbar; ein Pflichtattribut ist“ (15572) | Gate: nein | Spezifikation weist ab, was das Lastenheft zulässt |

### MEDIUM: Zusagen ohne Prüfung (vierte Prüffrage)

Jede Zeile ist eine Zusage, die weder ein Akzeptanzkriterium noch ein gefundener Pflichtfall in der genannten
Richtung prüft. Die Zusage aus F2-H-1 ist ebenfalls ungeprüft und hier nicht erneut geführt.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F2-M-1 | MEDIUM | Verbot ungeprüft: Kein Fall ruft die Bestätigung zum Löschen ohne `provisioning.account.release`; das `ACCESS_DENIED` in `PROV-E2E-017` gehört zum Neustellen eines Auftrags. **Szenario:** Eine Umsetzung ohne diese Prüfung besteht alle Läufe, und ein Unberechtigter gibt Konten frei, die danach aktiv und unverwaltet bleiben. | [`LH-FA-02`](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) | L · „eigene Berechtigung (Deny-by-default), ist eine entscheidende Handlung“ (218) | Gate: nein | Zusage ohne Kriterium |
| F2-M-2 | MEDIUM | Verbot ungeprüft: Die Abfrage der zu bestätigenden Ziele wird allein im erlaubten Fall gerufen. **Szenario:** Ein Principal ohne Berechtigung erfährt zu einer Identitätskennung die Ziele mit offenen Konten; alle Läufe bestehen. | [`LH-FA-02`](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) | L · „gibt das System dem dazu Berechtigten auf Anfrage an“ (221) | Gate: nein | Zusage ohne Kriterium |
| F2-M-3 | MEDIUM | Kein Fall lässt nach der Bestätigung für ein nie verwaltetes Ziel den Beleg entfallen; `PROV-E2E-017` prüft den Verfall allein nach neuer Freigabe der Abbildung und nach Reaktivierung. **Szenario:** Das Paar wird nach der Bestätigung doch verwaltet, die gespeicherte Freigabe gilt weiter, und das Löschen entfernt die Aufzeichnung eines verwalteten Kontos. | [`LH-FA-02`](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) | L · „für ein Ziel ohne je verwaltetes Konto nur, solange das belegt ist“ (222) | Gate: nein | Zusage ohne Kriterium |
| F2-M-4 | MEDIUM | Von „offen oder in seinem Ausgang ungeklärt“ prüfen Akzeptanzkriterium und `PROV-E2E-017` allein den ungeklärten Ausgang. **Szenario:** Eine Umsetzung übersieht einen noch wartenden anlegenden Auftrag, hält das Ziel für nie verwaltet und lässt die Identität löschen. | [`LH-FA-02`](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) | L · „kein anlegender Auftrag ist offen oder in seinem Ausgang ungeklärt“ (216) | Gate: nein | Zusage ohne Kriterium |
| F2-M-5 | MEDIUM | Kein Fall ruft die Fortsetzung für eine nicht fällige Instanz und verlangt Wirkungslosigkeit: `PRC-CT` ersetzt `ProcessStepPort`, `PRC-E2E-001` prüft den doppelten Aufruf. `REG-E2E-009` erreicht den frühen Aufruf höchstens mittelbar und allein für den Timer, nicht für Backoff und Lease. **Szenario:** Code im Prozess ruft während des Backoffs fort und verbraucht die Versuche vorzeitig. | [`LH-FA-04`](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) | L · „Er bewirkt nur, was nach dem Zustand der Instanz fällig ist“ (368) | Gate: nein | Zusage ohne Kriterium |
| F2-M-6 | MEDIUM | Die Schwelle „mindestens drei Kopien“ ist an der Grenze ungeprüft: Akzeptanzkriterium und `MSG-E2E-005` verwenden eine Kopie, `MSG-CT` überlässt den verletzenden Wert dem Aufrufer. **Szenario:** Eine Prüfung, die zwei Kopien annimmt, besteht alle Läufe und versendet auf ein Ziel mit zwei Kopien ohne erklärte Abweichung. | [`LH-FA-04`](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) | L · „jedes Ereignis in mindestens drei Kopien“ (385) | Gate: nein | Zusage ohne Kriterium |
| F2-M-7 | MEDIUM | Der Default der Aufbewahrungsfrist hat weder Kriterium noch Fall; `E2E-027` prüft die Grenze der eingestellten Frist. **Szenario:** Eine Auslieferung mit einem Tag besteht alle Läufe, und Ereignisse verfallen nach einem Wochenende Stillstand. | [`LH-FA-04`](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) | L · „(Default 30 Tage ab dem Versand)“ (373) | Gate: nein | Zusage ohne Kriterium |
| F2-M-8 | MEDIUM | Die Bindung einer Auswertung an eine Schema-Version hat keinen Fall: `E2E-008` und `REG-E2E-012` binden Regelstände, `E2E-031` prüft eine abweichende `schemaVersion` allein beim Schreiben. **Szenario:** `evaluate` übergeht eine abweichende `schemaVersion` der Anfrage still; alle Läufe bestehen. | [`LH-FA-07`](../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich) | L · „Eine Auswertung legt sich auf eine“ (961) | Gate: nein | Zusage ohne Kriterium |
| F2-M-9 | MEDIUM | Verbot ungeprüft: Kein Fall setzt die Datenhaltung ohne Angabe zurück und verlangt, dass fällige aktivierende und löschende Übergänge nicht aufgeschoben werden (`LC-E2E-010`, `IDN-E2E-017` prüfen allein den Aufschub). **Szenario:** Eine Umsetzung, die einen Restore selbst zu erkennen versucht, schiebt auch ohne Angabe auf; ein Eintritt bleibt einen Tag aus. | [`LH-FA-09`](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework) | L · „schiebt aktivierende und löschende Übergänge auf“ (1030) | Gate: nein | Zusage ohne Kriterium |
| F2-M-10 | MEDIUM | Verbot ungeprüft: Kein Fall verlangt, dass eine offene Vorlage zum Kampagnenstart eine Initialisierung ohne Angabe übersteht; `GOV-E2E-041` prüft ohne Angabe allein den automatischen Entzug. **Szenario:** Vorlagen verfallen bei jeder Initialisierung, alle Läufe bestehen, und Kampagnen mit Entzug starten nach einem Neustart nicht. | [`LH-FA-09`](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework) | L · „lässt offene Vorlagen zum“ (1030) | Gate: nein | Zusage ohne Kriterium |
| F2-M-11 | MEDIUM | Die Beschreibung der Komposition mit verteilten Adaptern prüft nichts; das Kriterium zur Dokumentation setzt allein die Anwendung in einem JVM-Prozess zusammen. **Szenario:** Ein Release ohne diese Anleitung ist grün. | [`LH-FA-10`](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) | L · „eine Komposition mit verteilten Adaptern aus Kern“ (1070) | Gate: nein | Zusage ohne Kriterium |
| F2-M-12 | MEDIUM | Reihenfolge von Initialisierung und Betrieb und die Fehler einer falschen Reihenfolge prüft kein Kriterium an der Dokumentation; es verlangt allein den Fehler eines fehlenden Ports. **Szenario:** Die Anleitung nennt eine falsche Reihenfolge oder `NOT_INITIALIZED` nicht, und das Release ist grün. | [`LH-FA-10`](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) | L · „die Reihenfolge von Initialisierung und Betrieb sowie die Fehler“ (1071) | Gate: nein | Zusage ohne Kriterium |
| F2-M-13 | MEDIUM | Verbot ungeprüft: Kein Fall weist `submit` oder `activate` eines Principals im Mandantenkontext ohne `rulepackage.submit` bzw. `rulepackage.activate` ab; `SEC-31` b) endet schon an `TENANT_CONTEXT_MISSING`, `POL-E2E-013` verlangt das Gelingen bei Aussperrung. Berührt `M-11` (Prüfung). **Szenario:** Eine Umsetzung ohne Berechtigungsprüfung besteht alle Läufe, und ein Principal ohne Recht aktiviert einen gültig unterschriebenen Stand zum selbst gewählten Zeitpunkt. | [`LH-FA-14`](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) | L · „Erstellung, Prüfung und Freigabe privilegierter Regeländerungen werden getrennt“ (1218) | Gate: nein | Zusage ohne Kriterium |
| F2-M-14 | MEDIUM | Das Audit der Erstellung (gelungene Übergabe) verlangt kein Kriterium und kein Fall; geprüft werden Aktivierung und Abweisungen. **Szenario:** Eine Umsetzung schreibt für `submit` kein Ereignis, und wer einen Stand eingebracht hat, ohne ihn zu aktivieren, steht nicht im Audit. | [`LH-FA-14`](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) | S · „`submit` und `activate` erzeugen `RULE_PACKAGE_CHANGE`“ (1448) | Gate: nein | Zusage ohne Kriterium |
| F2-M-15 | MEDIUM | Dass eine Änderung der Freigabeschlüssel der Installation im Audit der Installation steht, prüft kein Fall; `SEC-36` nennt die Installation nicht, `E2E-022` dort allein Abweisungen. **Szenario:** Ein ausgetauschter Schlüssel für das Berechtigungsmodell der Installation hinterlässt dort keine Spur, und alle Läufe bestehen. | [`LH-FA-14`](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) | L · „wer freigeben darf, verantwortet der Betreiber, und die Ereignisse gehören zum“ (1237) | Gate: nein | Zusage ohne Kriterium |
| F2-M-16 | MEDIUM | Das Ende der Sperre ist ungeprüft: Kriterium und `SEC-36` prüfen die Abweisung nach gescheiterter Übernahme, keiner eine danach gelungene Übernahme und Aktivierung. **Szenario:** Die Sperre bleibt bis zum Neustart, und ein dringender Stand lässt sich nicht aktivieren. Berührt `L-4`. | [`LH-FA-14`](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) | L · „bis eine Übernahme gelingt.“ (1248) | Gate: nein | Zusage ohne Kriterium |

### MEDIUM: Sicht

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F2-M-17 | MEDIUM | Das Datenflussdiagramm „Betrieb mit Messaging-Adapter“ führt den Empfang über die Verarbeitung allein zur Provisioning-Komponente; Neuberechnung und Prozess, die beiden einzigen Verbraucherrollen, fehlen. **Szenario:** Wer Komposition oder Bedrohungsbild daraus ableitet, plant einen Verbraucher für die Provisionierung, den die geschlossene Rollenmenge nicht kennt, und übersieht, dass eine Nachricht Prozesse und damit Befehle auslöst. | [`LH-FA-04`](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), [`LH-FA-08`](../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung) | A · „Verarbeitung: setzt den Mandantenkontext aus dem Ereignis“ (875); S · „**Rollen:** eine geschlossene Menge“ (5001) | Gate: nein | Diagramm widerspricht Verbraucherrollen |
| F2-M-18 | MEDIUM | Die Invariante sagt, Löschungen und Vermerke überstehen einen Restore, solange die Ablage angebunden ist; nach Lastenheft und `SPEC-411` Nr. 2 geht ein noch ausstehender Eintrag verloren, auch bei angebundener, aber nicht erreichbarer Ablage. **Szenario:** Ein Betreiber setzt nach einem Ausfall der Ablage die Datenhaltung zurück, verlässt sich auf die Sicht und prüft nicht nach; gelöschte Personendaten sind wieder da. Nicht HIGH: Das Lastenheft geht im Rang vor, nennt die Grenze, und der Rückstand wird gemeldet. | [`LH-FA-02`](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) | A · „überstehen einen Restore, solange die Ablage angebunden ist“ (942); L · „noch nicht in der Ablage, wird er nach dem Restore nicht“ (246) | Gate: nein | Sicht lässt eine benannte Grenze weg |

### LOW

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F2-L-1 | LOW | Die Abbildung auf das Hexagon ordnet nach eigener Aussage die Komponenten den Rollen zu; `ARC-019`, `ARC-023`, `ARC-025`, `ARC-026` und `ARC-057` fehlen in Diagramm und Tabelle. `ARC-023` hat zudem in der Spezifikation weder Modul noch Port (berührt `M-4`). | [`LH-FA-12`](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik), [`LH-FA-14`](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) | A · „ordnet die Komponenten aus §1 und §2 den Rollen des Hexagons zu“ (376); A · „Business Logic Explorer“ (186) | Gate: nein | Zuordnungstabelle unvollständig |
| F2-L-2 | LOW | Das Komponentendiagramm startet nach `READY` allein den Relay und den Worker der Zuordnung (`ARC-098`), nicht den Worker des Kerns (`ARC-101`); in den Sequenzen zur Berechnung und zum Betrieb in einer JVM handeln Use Case bzw. Warteschlange selbst. Berührt `M-8`. | [`LH-FA-03`](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung), [`LH-FA-10`](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) | A · „WRK["ARC-098 Worker der Zuordnung, Quellen und Bestandsaufnahme"]“ (113); A · „later: recalculate via same engine“ (675) | Gate: nein | Diagramm lässt Komponente weg |
| F2-L-3 | LOW | Die Auslöser der Neuberechnung sind verkürzt: Die Tabelle der Betriebsmodelle nennt mit Messaging-Adapter allein die Ereignisse, obwohl Aktivierung und ruhende Beziehungen ohne Ereignis Aufgaben anlegen; der Absatz zur Aktivierung nennt allein neue, nicht geänderte Regeln. | [`LH-FA-03`](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) | A · „Durch den Calculation-Consumer aus den Ereignissen“ (554); A · „Aktivierung eines Regelpakets mit neuen Regeln“ (641) | Gate: nein | Sicht verkürzt die Bedingung |

## Befunde außerhalb des Gebiets

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F2-X-1 | LOW | Das Flussdiagramm zum Lebenszyklus führt als Teilnehmer der Transaktion `ARC-076`, `ARC-077`, `ARC-091`, `ARC-092`; der Text darüber nennt auch `ARC-109` (Zugriffe enden) und `ARC-111` (Vertretungen enden). Zuständig: `slice-014`. | Maintainability | A · „PART["ARC-076, ARC-077, ARC-091, ARC-092"]“ (1407) | nein | Diagramm lässt Komponente weg |
| F2-X-2 | LOW | Die Ausnahmen vom Mandantenkontext sind in der Sicht verschieden lang: Bei `ARC-071` und den Driving Ports fehlen Empfang einer Nachricht, Initialisierung und Hintergrundarbeit, in der Invariante die Hintergrundarbeit; vollständig sind der Abschnitt Mandantenfähigkeit und das Lastenheft. Zuständig: `slice-013`. | [`LH-FA-36`](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) | A · „ausgenommen sind Betreiber-Eingänge (Mandant als Parameter, ohne Sicherheitskontext)“ (219) | nein | Zwei abschließende Listen |
| F2-X-3 | INFO | Der Kopf der Sicht nennt eine Datei außerhalb von `spec/` (Wortlaut der Vorlage der Baseline). Der Leitfaden führt solche Nennungen unter der Decken-Regel; ein Versagen lässt sich dafür nicht erzählen, daher INFO. Zuständig: `slice-017`. | Decken-Regel (`AGENTS.md` §3.4, Leitfaden) | A · „Baseline-Regelwerk `modul-03-spec.md` §Ziel-Form: Architektur-Sicht.“ (6) | nein | Vorlagentext gegen Leitfaden |
| F2-X-4 | INFO | [`ADR-0002`](../plan/adr/0002-code-first-objektmodell.md) nennt als erweiterbar `identity`, `role` und `account`; `SPEC-253` Nr. 8 führt zusätzlich `access_offer`. Zuständig: Architect, mit F2-H-1. | [`ADR-0002`](../plan/adr/0002-code-first-objektmodell.md) | `docs/plan/adr/0002-code-first-objektmodell.md` · „`@Extensible`: `identity`, `role` und `account`“ (113) | nein | Entscheidung und Spezifikation driften |

## Zusagen ohne Prüfung je Kennung

„Neu“ zählt die Zusagen dieses Laufs; „erster Lauf“ nennt die dort schon geführten.

| Kennung | Neu | Findings | Erster Lauf | Summe |
|---|---|---|---|---|
| [`LH-FA-01`](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) | 1 | F2-H-1 | — | 1 |
| [`LH-FA-02`](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) | 4 | F2-M-1 bis F2-M-4 | — | 4 |
| [`LH-FA-03`](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) | 0 | — | — (`H-3` betrifft eine Zusage der Spezifikation) | 0 |
| [`LH-FA-04`](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) | 3 | F2-M-5 bis F2-M-7 | — | 3 |
| [`LH-FA-07`](../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich) | 1 | F2-M-8 | — | 1 |
| [`LH-FA-08`](../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung) | 0 | — | — | 0 |
| [`LH-FA-09`](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework) | 2 | F2-M-9, F2-M-10 | `M-4` (Abhängigkeitsanalyse) | 3 |
| [`LH-FA-10`](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) | 2 | F2-M-11, F2-M-12 | `M-10` (ohne Netzwerk) | 3 |
| [`LH-FA-11`](../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen) | 0 | — | — | 0 |
| [`LH-FA-12`](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) | 0 | — | `M-4` (Abhängigkeitsanalyse, dieselbe wie oben) | 1 |
| [`LH-FA-14`](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) | 4 | F2-M-13 bis F2-M-16 | `M-11` (Prüfstufe) | 5 |

Nicht gezählt:

- **Benannte Grenzen und Voraussetzungen:** „Nicht zugesagt“-Sätze, Out-of-Scope, die eigene Installationskennung, die
  Verantwortung des Security Officers, das Weiterlaufen abgebrochener Instanzen und der Stand der Kontoaufzeichnungen
  nach einem Restore.
- **Grenzfall Inhalt versandter Zeilen:** Dass nach dem Versand kein Inhalt bleibt, weist `SPEC-402` Nr. 3 e) den
  Port-Contract-Fixtures zu; das Orakel von `PERS-CT-05` nennt den Inhalt nicht.
- **Grenzfall Nachladen:** „kein Nachladen“ von Typen ist allein über das Kriterium zu Typen zur Laufzeit gedeckt.

## Je Kennung

| Kennung | Finding | Negativbefund dieses Laufs |
|---|---|---|
| [`LH-FA-01`](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) | F2-H-1 | Registrierung, Wertebereich, Eindeutigkeit, Typerweiterung ohne Pflichtfeld, Logik im Typmodul, Introspection: geprüft; Sicht zu Typregistrierung ohne eigenen Befund |
| [`LH-FA-02`](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) | F2-M-1 bis F2-M-4, F2-M-18 | Versionen, Restrict, Ausnahmen davon, Löschumfang, Ablage, Löschen nach Restore: geprüft; Sequenz der Objektänderung ohne Befund |
| [`LH-FA-03`](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) | F2-L-2, F2-L-3 | Jede Zusage hat Kriterium oder Fall |
| [`LH-FA-04`](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) | F2-M-5 bis F2-M-7, F2-M-17 | Freigabe, Bindung, Abbruch, Wirkbeginn, Ereignisinhalt, Prüfwert, Frist, Abweichung der Dauerhaftigkeit: geprüft |
| [`LH-FA-07`](../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich) | F2-M-8, F2-H-1 | Version aus dem Inhalt, Klassen des Lastenhefts, keine Abweisung und Migration: geprüft |
| [`LH-FA-08`](../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung) | F2-M-17 | Jede Zusage hat Kriterium oder Fall |
| [`LH-FA-09`](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework) | F2-M-9, F2-M-10 | Initialisierung, Integrationen, Ablage bei jedem Aufruf, Modulgrenzen: geprüft; Abschnitt „Initialisierung und Abschalten“ der Sicht ohne Befund |
| [`LH-FA-10`](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) | F2-M-11, F2-M-12, F2-L-2 | Transaktionsadapter, Grenzen von Transaktion und Outbox, Queue und Broker: geprüft |
| [`LH-FA-11`](../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen) | — | Jede Zusage hat Kriterium oder Fall, die gleiche Engine über `SPEC-066` (P-06); Sequenz der Parität ohne Befund |
| [`LH-FA-12`](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) | F2-L-1 | Entzug und Zurückschreiben trotz Validierung, Verbot für berechnete Attribute, Simulation, Katalog: geprüft |
| [`LH-FA-14`](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) | F2-M-13 bis F2-M-16, F2-L-1 | Unterschriften, Bindung, Reihenfolge, Allowlist des Mandanten, Manipulation: geprüft |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Sicht — Komponententabelle, Schichten, Verträge, eigene Adapter, externe Abhängigkeiten | geprüft; über die Findings hinaus ohne Befund im Gebiet; berührt `L-2`, `M-3`, `M-8`, `M-10` |
| Sicht — Sicherheitsinvarianten und Fehlermodelle | geprüft; berührt `L-2`, `H-1` (Zustellung ohne Reihenfolge) und `H-3` (die Zeile zu erschöpften Wiederholungen nennt auch das Verwerfen) |
| Sicht — Zustandsdiagramm Lebenszyklus gegen `SPEC-224`, Zustandsdiagramm der Anfrage gegen `SPEC-310` | geprüft, ohne Befund |
| Sicht — Diagramme zu Governance, Zugriffsangeboten, Autorisierung, Identitäten, Quellen, Zielkonfiguration, Pseudonymisierung, Mandanten | geprüft auf Widerspruch zum Text der Sicht und zu den Aussagen des Gebiets: ohne Befund über F2-X-1 hinaus |
| Sicht — Stand statt Zielbild, ADR, Slice, Welle | geprüft, ohne Befund über F2-X-3 hinaus |
| Sicht — Zusagen über Fremdsysteme und Schutzwirkungen im Gebiet | geprüft, ohne Befund über F2-M-18 hinaus |
| `docs/plan/planning/open/` | geprüft: kein Slice außerhalb der Welle führt einen Gegenstand dieser Findings |

## Ungeprüft und Grenzen des Laufs

- **Zusagen der Spezifikation:** Die vierte Prüffrage ist auftragsgemäß an den Texten des Lastenhefts abgeglichen.
  Die Festlegungen (`SPEC-*`) des Gebiets sind nicht systematisch gegen Fälle gehalten; Grund ist der Zuschnitt dieses
  Laufs.
- **Testfallreihen:** Ganz gelesen sind die Kataloge nach `SPEC-085`, `SPEC-466`, `SPEC-307`, `SPEC-488`,
  `PRC-CT` und die Consumer-Fälle nach `SPEC-105`. `SPEC-057` ist in Teilen gelesen; die übrigen Reihen (Policy,
  Governance, Lebenszyklus, Identitäten, Quellen, Bestandsaufnahme, Pseudonymisierung, Persistenz, Connectoren) sind
  nach Stichworten durchsucht und bei Treffern gelesen. „Kein Fall“ steht unter diesem Vorbehalt: Ein Fall mit anderem
  Wortlaut kann übersehen sein.
- **Contract-Szenarien der Driving Ports** (`SPEC-299` Nr. 2 b)) sind je Port verlangt, ihr Inhalt ist meist nicht
  aufgezählt; sie sind hier nicht als Prüfung gewertet.
- **Diagramme außerhalb des Gebiets:** gegen die Spezifikation ihrer Anforderungen nur die zwei Zustandsdiagramme; den
  Rest prüfen `slice-013` bis `slice-015`. Mermaid ist als Text gelesen, nicht gerendert.
- **Messungen:** keine; kein Netz, keine Container.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 18 (16 Zusagen ohne Prüfung, 2 Sicht) |
| LOW | 5 (davon 2 außerhalb des Gebiets) |
| INFO | 2 (beide außerhalb des Gebiets) |

**Finding-Klassen dieses Laufs:** Zusage ohne Kriterium (F2-M-1 bis F2-M-16) · Spezifikation weist ab, was das
Lastenheft zulässt · Diagramm widerspricht Verbraucherrollen · Sicht lässt eine benannte Grenze weg · Diagramm lässt
Komponente weg

## Verdikt

**Merge-blockierend:** ja — F2-H-1 ist offen und wird von keinem Slice in `open/` geführt. Die MEDIUM sind zu beheben
oder nach dem Skill begründet zu verschieben.

**Entscheidung des Nutzers nötig:** F2-H-1 (Pflichtfeld in einer Erweiterung zulassen, wie es das Lastenheft sagt,
oder das Lastenheft auf die Abweisung ändern).

**Übergabe:** Findings gehen an den Autor der Korrekturen; die Finding-Klassen in die Closure-Notiz des Slice. Der
Report ersetzt keine Verifikation.
