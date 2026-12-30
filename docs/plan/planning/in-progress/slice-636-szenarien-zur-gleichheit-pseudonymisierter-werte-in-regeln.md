# Slice slice-636: Szenarien zur Gleichheit pseudonymisierter Werte in Regeln

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) (Regeln,
c)) · [LH-QA-33](../../../../spec/lastenheft.md#lh-qa-33--reproduzierbare-pseudonymisierungs-e2e) ·
[ADR-0163](../../adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) (Fitness Function, Zeile E2E)

**Berührte Spec-Stellen:** `SPEC-242` (`PSEUDO-E2E-005`, `-011`, `-014`, `-015`, `-023`, `-024`) · `SPEC-238` Nr. 1 ·
`SPEC-401` Nr. 1 b), Nr. 4 c) und f) · `SPEC-461` Nr. 3 b) · `SPEC-124` · `SPEC-128` · `SPEC-166` · `SPEC-236`
Nr. 3 · `SPEC-237` Nr. 4 · `SPEC-684` · `SPEC-542` Anm. 10 Nr. 7 — gelesen, nicht geändert.

**Verantwortlich:** Codex (slice-636)

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Szenarien der Spezifikation zur Gleichheit in Regeln laufen in der Basiskomposition mit PostgreSQL: über
einen Schlüsselwechsel, nach einer Vernichtung, bei einem Ausfall und im Prozess.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Bau des Laufs `PURGE_KEY_FORMS` —
  [slice-739](../done/slice-739-laeufe-der-pseudonymisierung-ausfuehren-und-suchformen-entfernen.md);
  die Teilfälle danach
  stehen hier.
- Keine übrigen Teile von `PSEUDO-E2E-005` (Typdeklaration, Policy), `-011` (Provider, Tresor, Siegelungsgrenze:
  [slice-317](../done/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md)) und `-014`
  (Eindeutigkeit, Auswahl, `TOKENIZED`) — anderer Gegenstand.
- Kein eigenes Target `make pseudonymization-e2e-embedded` — die Fälle laufen in `make e2e-embedded`, bis ein Slice
  das Target nach `SPEC-242` baut.
- Keine Änderung am Hauptcode; ein Befund geht an den Slice, der die Stelle gebaut hat.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Regeln:** Der Regelteil von `PSEUDO-E2E-005`, `-014` und `-015` und der Relationsteil von `-011` laufen grün.
- [ ] **Prozess:** `PSEUDO-E2E-023` (a) bis (f) läuft grün, (c) vor und nach dem Lauf `PURGE_KEY_FORMS`; ebenso
      `PSEUDO-E2E-024` (d) und (e).

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Der Diff ändert `referenzanwendung/` und ist damit Auslöser nach `SPEC-542` Anm. 10 Nr. 7: Die Closure fährt alle
      E2E-Targets nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit.
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/`: `PseudonymRegelvergleichDurchstichTest.kt` | neu | E1, E2, E3, E11, auf `ProtectedValuesFixture` |
| ebenda, `PseudonymProzessvergleichDurchstichTest.kt` | neu | E4 bis E8 mit Rolle und `END_ASSIGNMENT` |
| ebenda, `ProzessPseudonymDurchstichTest.kt` | update | E9, E10 neben (a) bis (c), (g), (h) |
| ebenda, `PseudonymSignals.kt` | gemeinsam mit slice-795 | Signale beider Testaufbauten vor der Puffergrenze erfassen |
| ebenda, `ProtectedValuesFixture.kt`, `ProzessPseudonymFixture.kt` | update | Berechneter Text als Ziel, Regelpaket, Ausfall und konkurrierende Schreibung |
| ebenda, `PseudonymVergleichSpeicher.kt`, `ReferenzStartarchiv.kt` | neu bzw. update | Tabellen beider Ablagen, Scanner samt Archiv, Fehlerinjektion |
| `harness/sensors/durchstich.md`, `harness/README.md` §Sensors, `docs/developer/spec-abdeckung.md` | update | Neue Fälle, Matrix |

**Größe:** 8 Kotlin-Dateien, davon eine gemeinsame Testhilfe.

**Abgleich vor dem Bau:** `PseudonymRegelDurchstichTest` trägt die Typ- und Policyfälle aus dem Bestand.
Die neuen Fälle laufen in eigenen Mandanten. Der Scanner prüft auch den dekodierten Rumpf der Outbox. In E9
und E10 setzt der Ausdruck den Testwert aus zwei Teilen zusammen, damit der Auftrag selbst den Klartext des
pseudonymisierten Attributs weder im Auslöser noch in der Historie führt. Die zweite Transaktion in E9
schreibt das Partnerobjekt im Zeitfenster zwischen Vorbereitung und Festschreiben der Form.
Beim Siegeln in `apply` vor dem Einfügen des Tresoreintrags schreibt sie über `PseudonymWriteForms` und
`ObjectStore` eine eigene Version mit Urheberbeleg. Der vollständige Befehlsweg wartet hier an der von
der ersten Transaktion gehaltenen Sperre.

**Nacharbeit zu den Prozessfällen:** Jeder Aufbau gibt die Tokenfolge vor. In E9 erhält V zunächst
einen eigenen Wert. Im ersten Durchlauf vergleicht die Regel zwei vorhandene verschiedene Token, bei der
Wiederholung zwei gleiche. Auch der konkurrierende Schreiber verwendet die vorgegebene Folge.
Der Scanner erfasst Signale vor der Puffergrenze des Empfängers. Die Gegenprobe gibt erst jenseits der
Grenze eine gespeicherte Form aus.

**Benannt statt gebaut:** Die Kriterien zu Regeln, gemeinsamem Schlüssel und Ausfall des Zusatzwissens aus
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) prüfen E1 bis E11
im Umfang der Satztabelle. Die übrigen Grenzen und Verbote zu Wertebereich, Abfragen und Rechten, Bestandswechsel,
Eindeutigkeit, Migration, Kennungen, Rückführung, Löschprotokoll, Mandantentrennung und Restore gehören zu den
anderen Szenarien in `SPEC-242`. Der Release-Nachweis je Komposition bleibt außerhalb der Basiskomposition offen.
Die Übergaben aus slice-635 (Prozessvergleich), slice-650 (P6, P7) und slice-704 (Regeln) sind erfasst.

**Gelesen wurden** außerdem `SPEC-087` (Fehlerinjektion) und `SPEC-007` (Versuche).

**Beobachtung von E5:** Der Worker bucht einen gescheiterten Versuch. Der Fall prüft den Fehlercode zusätzlich
am Auswertungsport mit demselben Katalog, demselben Schlüsselanbieter und der Ereignisversion aus PostgreSQL.

**Zeit in E3 und E6:** Die Frist für `keys` läuft an der monotonen Uhr der Komposition. Die Testhilfe hält den
Aufruf bis zum Abbruch an der Frist fest. Die Rückstellungen im Prozess folgen der gestellten Uhr. Nach jedem
Durchlauf setzt der Test sie auf den in der Instanz eingetragenen nächsten Termin.

**Aufbau zu E4 bis E8:** Ein Prozess desselben Regelpakets vergibt P zuvor die Rolle mit `ASSIGN_ROLE`. X löst das
Ereignis aus, indem X O von L auf K ändert. X und P sind verschiedene Personen. In (b) und (c) ändert P danach O auf
L; P ist damit hinzugekommen, und der Schritt folgt nach `SPEC-401` Nr. 4 c) der Ereignisversion.

**Regel in E2 und E11:** Die Regel ist eine Validierung (`REJECT`) mit `eq` über einen Pfad von O3 zu O1. Ausgewertet
wird sie, indem der Fall ein anderes, nicht pseudonymisiertes Attribut von O3 ändert. „Wahr“ heißt
`VALIDATION_RULE_REJECTED`; nach der Vernichtung endet dieselbe Änderung mit `EVALUATION_ERROR`, `version` von O3
bleibt. Gegenprobe vor der Vernichtung: Mit verschiedenem Klartext in O1 wird die Änderung geschrieben. In E11 bleibt es
bei „wahr“, je nach Widerruf und nach Kompromittierung; der Teil „nach der Vernichtung“ gilt dort nicht.

**Matrix nach Klassen:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| E1 | `PSEUDO-E2E-005`: Paket mit `exists` und `eq` über einen Pfad; je ein Paket mit `concat`, `lower`, Literal, berechnetem Attribut | das erste veröffentlicht und ausgewertet, die übrigen `RULE_PACKAGE_REJECTED`, aktiver Stand unverändert | E2E | Prüfung oder Sperre in `RuleChecker` entfernt bzw. zurückgesetzt |
| E2 | `PSEUDO-E2E-014`: O1 mit K unter S1, S2 eingeführt, O3 mit K; Regel `eq` zwischen O1 und O3; danach S1 vernichtet | wahr; danach `EVALUATION_ERROR` ohne Mutation, vor und nach dem Lauf `PURGE_KEY_FORMS` | E2E | nur die Form im Objektzustand; vernichtete MAC-Schlüssel im Dekorator mitzählen |
| E3 | `PSEUDO-E2E-011`: `keys` nicht lesbar bzw. über der Frist; Relation anlegen unter `REJECT` mit `eq`; danach behoben | `PSEUDONYMIZATION_UNAVAILABLE`, keine Relation, kein Ereignis, kein Klartext; danach gelingt sie | E2E | Ausfall als leere Liste |
| E4 | `PSEUDO-E2E-023` (a) und (b); Gegenprobe zu (b): X statt P ändert O auf L | (a) und (b) wahr für die Ereignisversion, die Rolle endet genau einmal; in (b) nennt das Audit die Wahl der Ereignisgrundlage. Gegenprobe: Der heutige Stand wirkt, die Rolle bleibt | E2E | Formen des geltenden Werts für die Ereignisversion |
| E5 | (c): S1 vor dem Schritt vernichtet, je vor und nach dem Lauf `PURGE_KEY_FORMS` | `EVALUATION_ERROR`; nach dem Lauf keine Form unter S1 mehr, auch nicht je Wert | E2E | unlesbarer Schlüssel zählt |
| E6 | (d) mit `END_ASSIGNMENT`, (e) mit `DELETE_RELATION`: Ausfall über mehr als `MAX_RECALC_ATTEMPTS` Durchläufe | `RUNNING`, kein Versuch, wachsende Wartezeit, Zähler mit Code; danach Entzug genau einmal | E2E | Durchlauf zählt als Versuch |
| E7 | (f): gespeicherte Form von M beschädigt, danach berichtigt | wie E6; Log nennt Objekt und Attribut, nicht die Form | E2E | `EVALUATION_ERROR` bei beschädigter Form; Form im Log |
| E8 | O löschen; Scanner über Speicher, Audit, Log und Fehlerantworten | keine Form von O, auch nicht je Wert; kein Canary | E2E | Zeilen in `pfv_` bleiben beim Löschen |
| E9 | `PSEUDO-E2E-024` (d): Schritt setzt Y (`TOKENIZED`), das kein Modell liest, auf einen Klartext ohne Eintrag; Validierung verlangt `ne` zu Y eines verbundenen Objekts V; zwischen Vorbereitung und `apply` schreibt eine zweite Transaktion denselben Klartext in Y von V fest | kein Teilzustand; der Schritt läuft genau einmal neu, die Validierung weist ab, Y und `refCount` 1 bleiben | E2E | `apply` übernimmt das fremde Token ohne neue Prüfung, verschiedene Token gelten als gleich, der zweite Schreiber nutzt einen fremden Zufallsstrom |
| E10 | `PSEUDO-E2E-024` (e): kein nutzbarer `VAULT`-Schlüssel über mehr als `MAX_RECALC_ATTEMPTS` Durchläufe, danach wieder | `PSEUDONYMIZATION_UNAVAILABLE` ohne Rückgriff auf O und ohne gezählten Versuch, `RUNNING`; danach wirkt N genau einmal | E2E | Ausfall löst den Rückgriff auf O aus; Durchlauf zählt als Versuch |
| E11 | `PSEUDO-E2E-015`: O1 mit K unter S1, S2 eingeführt, S1 widerrufen bzw. als kompromittiert gemeldet; ein Objekt mit K im Attribut ohne `@Unique`; Regel `eq` zwischen beiden | wahr, je Widerruf und Kompromittierung (`SPEC-236` Nr. 3 a)) | E2E | widerrufener bzw. kompromittierter Schlüssel zählt als unlesbar |

**Scanner:** Jeder Fall E1 bis E11 endet mit ihm. Er sucht den Canary in allen Tabellen des Mandanten, Archiven,
Audit, Log, Spans, Metriken, Decision Traces und Fehlerantworten und die gebildeten Formen in den letzten sechs.
Mutationen: Die Meldung des gescheiterten Vergleichs nennt die Form. Ein später Span trägt die Form.

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `PSEUDO-E2E-005`: Pakete, Auswertung, Abweisung, aktiver Snapshot | E1; `D1`-Werte ohne gemeinsamen Schlüssel: E2 |
| `PSEUDO-E2E-005`: Typdeklarationen; Anfrage an die Policy | Ausnahme: Träger [slice-615](../done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md), Y1, Y2, P1 bis P7 |
| `PSEUDO-E2E-011`: Relation bei Ausfall von `keys` und nach Wiederherstellung | E3; die übrigen Teile [slice-317](../done/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md) |
| `PSEUDO-E2E-014`: Regel `eq` vor und nach der Vernichtung | E2 |
| `PSEUDO-E2E-014`: Eindeutigkeit, Auswahl, gleichzeitige Anlagen, `TOKENIZED`, `REKEY_VAULT` | Ausnahme: anderer Gegenstand (§1); Träger [slice-740](../done/slice-740-tresor-auf-den-neuen-schluessel-umstellen.md), die Auswahl nach dessen §1 |
| `PSEUDO-E2E-015`: Regel `eq` nach Widerruf und nach Kompromittierung | E11; die übrigen Teile [slice-280](../done/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md) |
| `PSEUDO-E2E-023` (a) bis (f), Löschen | E4 bis E8 |
| `PSEUDO-E2E-024` (d), (e) | E9, E10; (a) bis (c), (g) und (h) [slice-650](../done/slice-650-pseudonymisierte-werte-im-prozessbefehl-schreiben.md), erledigt; (f) [slice-787](../done/slice-787-pseudonymisierte-werte-auf-der-ereignisgrundlage.md), O14 |
| `SPEC-242`: Test-Provider, gesteuerte Zeit ohne reales Warten | E3, E6 und die Fixture |
| `SPEC-242`: Scanner | jeder Fall; E8 nach dem Löschen |
| [ADR-0163](../../adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md), Fitness Function, Zeile E2E | E2 bis E7 |
| DoD Regeln / Prozess | E1 bis E3, E11 / E4 bis E10 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-317](../done/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md),
[slice-302](../done/slice-302-validierungsregeln-am-objektpfad-anbinden.md),
[slice-696](../done/slice-696-validierungen-am-prozessbefehl-auswerten.md),
[slice-704](../done/slice-704-validierungen-ueber-gleichheitsformen-vergleichen.md),
[slice-635](../done/slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md) und
[slice-739](../done/slice-739-laeufe-der-pseudonymisierung-ausfuehren-und-suchformen-entfernen.md)
liegen in `done/`: Alle Fälle
schreiben über den produktiven Writer, E3 braucht `REJECT` mit Vergleich über einen Pfad (slice-704), E9 und E10
brauchen ihn am Prozessbefehl (slice-696), dazu neue Werte im Prozessbefehl
([slice-650](../done/slice-650-pseudonymisierte-werte-im-prozessbefehl-schreiben.md), Vorgänger von slice-635),
E2 und E5 den Lauf `PURGE_KEY_FORMS`. Kein anderer Slice wartet auf diesen. Der Nutzer hat den Bau nach Angabe des
Koordinators am 2026-12-25 freigegeben.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): E1 bis E3 mit E11 und E4 bis E10 trennen sich.
- `in-progress` → `open` (blockiert): Ein Szenario zeigt einen Fehler im Hauptcode; der Slice wartet auf dessen
  Korrektur.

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

- Die übrigen Teile von `PSEUDO-E2E-014` trägt
  [slice-740](../done/slice-740-tresor-auf-den-neuen-schluessel-umstellen.md),
  die zu Typdeklaration und Policy aus `PSEUDO-E2E-005`
  [slice-615](../done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md). —
  **Ausgang:**
  entfallen, beide führen sie in ihrer DoD.
- Die Wartezeiten in E6 brauchen die gesteuerte Uhr; mit realem Warten liefe der Fall Minuten — **Ausgang:** bei der
  Closure.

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

Entsteht bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert die Tests der
Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/szenario-der-nachweisliste-ohne-fall`.

Alle berührten Sub-Areas GF.
