# Slice slice-463: Offene Prozess-, Broker-, Tresor- und Keycloak-Nachweise zuschneiden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-007-kompositionen](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-22](../../../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises) ·
[LH-FA-23](../../../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e) ·
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[LH-QA-22](../../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen) ·
[LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md).

**Berührte Spec-Stellen:** SPEC-084 bis SPEC-087 · SPEC-117 · SPEC-155 · SPEC-242 · SPEC-466 · SPEC-488
(Abgleich von Katalog und Nachweis).

**Verantwortlich:** —

**Autor:** Codex (Planner, Closure von Slice 431). **Datum:** 2026-12-14.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Architect legt für die noch ungetragenen Katalog-Orakel aus Slice 431 den fachlichen Nachweis
in der verlangten Komposition und für die übrigen betroffenen Fälle den fachlich passenden Prüfplatz fest.

Eingang sind die Fälle in §7 von Slice 431 und die zugehörigen Berichtszeilen. Dazu kommt aus `SEC-95` der Teil
„gleichzeitige `advance`-Aufrufe führen genau einen Schritt aus“, den
[slice-153](../done/slice-153-pruefwert-fall-szenarien-und-e2e-der-prozess-und-messaging-ports.md) mit dem
Satzspeicher des Testkits nicht prüfen kann. Entscheidend für die Zuordnung ist
der vollständige Aufbau und Ausgang der Katalogzeile. Ein Folgeplan kann mehrere Teile mit demselben Fixture tragen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Laufwege und Orakel werden in den tragenden Slices implementiert. Dieser Slice liefert den Zuschnitt und
  die verlinkte Zuordnung, sobald die aufrufbaren Produktpfade der vorgelagerten Wellen feststehen.
- [slice-450](../done/wave-011-testabdeckung/slice-450-kennungen-der-vertragsfaelle-und-form-der-matrix-der-festlegungen-entscheiden.md)
  trägt die Form von Vertragsfall-Tags.
  Die Zuordnung stützt sich auf fachliche Ergebnisse nach Teststufe.
- [slice-455](../done/wave-011-testabdeckung/slice-455-offene-e2e-nachweise-der-referenzanwendung-zuschneiden.md)
  hat bereits Träger für Objektkonflikt und Objektlöschung (456), Regelaktivierung und Rückschreibvorrang (457) sowie
  Mandantenlöschlauf (458) benannt. Für gemeinsame Orakel übernimmt die Zuordnung deren Beleg und weist den
  verbleibenden Satz seiner Zielstelle zu.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Je Zeile aus §3 stehen Katalogsatz, passender fachlicher Teilbeleg und verbleibendes Orakel mit Komposition.
      Die Entscheidung nennt je offenem Orakel den konkreten Träger mit Fall, Prüfplatz und Gegenprobe.
- [ ] Die 56 Fälle aus §7 von Slice 431 sind diesen Entscheidungen zugeordnet. Ein reiner Prüffall einer
      tieferen Teststufe erhält dort seine prüfbare Klausel. Eine neue Katalog-Zeile kommt mit eigener vertraglicher
      Zusage und formalem Nachweis zustande. Ein bestehender vollständiger Nachweis wird wiederverwendet.
- [ ] `SEC-95`, gleichzeitige `advance`-Aufrufe: Träger mit Fall, Prüfplatz (PostgreSQL mit Prozesskern) und
      Gegenprobe ist benannt.

- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update mit Review, falls eine Katalogstelle fortgeschrieben wird.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang
      ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| Dieser Plan §3 und §7 | update | Rückverfolgbare Entscheidung anhand der Katalogzeilen und der 56 Fälle aus Slice 431. |
| Roadmap, Wellenplan oder bestehende Slice-Pläne mit zugeordnetem Prüfausgang | update | Der gewählte Träger enthält die übernommene Gegenprobe mit fachlicher Zusage, Prüfplatz und auslösendem Zustand. |
| Spezifikation, betroffene Katalogstelle aus §3 | bedingt update | Wenn aus dem Lastenheft eine bisher fehlende eigenständige Katalog-Zusage folgt. |

### Noch zu entscheidende Orakel und formale Nachweise

Der Architect liest je Katalogzeile Aufbau, Orakel und vorgeschriebene Komposition gemeinsam. Der verteilte
Nachweis für E2E-027 und E2E-049 braucht den eingerichteten Broker nach der Welle 006. Der Keycloak-Nachweis
nutzt die echte Instanz, die vorgesehene Provisionierung und die Profile nach SPEC-117 und SPEC-155.

| Katalog-Zeile | Zu prüfender offener Nachweis |
|---|---|
| E2E-004, E2E-005 | Einmalige externe Wirkung einer idempotenten Activity und Status der Instanz; Crash nach festgeschriebener Fachwirkung mit Neustart und Replay. Prozessinstanz, fachliche Wirkung, Audit und Outbox vor und nach Wiederaufnahme beobachten. |
| E2E-013, E2E-023, E2E-024 | Ergebnisse aus [289](../done/slice-289-prozess-wirkbeginn-und-abbrueche-bei-paketaktivierung-binden.md), [296](../done/slice-296-deklarierte-prozessereignisse-erzeugen.md) und [297](slice-297-registrierte-prozess-activities-ausfuehren.md) zusammenführen. Im formalen Bericht fehlen die Bindung der Freigabe und die laufende Instanz bzw. Activity über Standwechsel, das Replikat nach Neustart und der eindeutige Start bei doppelter Zustellung mit den Gegenproben zu ungültigen Deklarationen. |
| E2E-040, E2E-046, REG-E2E-018 | [slice-153](../done/slice-153-pruefwert-fall-szenarien-und-e2e-der-prozess-und-messaging-ports.md) trägt `get` und `list` je Status, `process.read`, Objektleserecht und Mandant sowie die vier `advance`-Wartezustände mit unverändertem Zustand. [Slice 310](../done/slice-310-korrelationskennungen-beim-prozesswiederanlauf-erhalten.md#7-closure-notiz) trägt die technische Probe für E2E-046. In den formalen Profilen sind insbesondere Initialisierungsfehler, buchstabengleiche gespeicherte Kennung, Formwechsel und Abschluss derselben wartenden Instanz gemeinsam nachzuweisen. |
| SEC-95 (gleichzeitige `advance`) | Zwei gleichzeitige `advance`-Aufrufe für dieselbe fällige Instanz führen genau einen Schritt aus; die Zusage hängt am Compare-and-Set auf `lease_version` der Datenhaltung. |
| REG-E2E-009, REG-E2E-015 | Regulärer Durchlauf, Umkehrung der Ereignisreihenfolge, Doppel und fremde Kennung; Frist und Timer mit Neustart; Grenzzeit, Anlage bei Gleichzeitigkeit und Bereinigung auch im gesperrten Mandanten. Orakel: einmaliger Verbrauch, fachliche Wirkung, Audit und Ausbleiben einer Wirkung bei zu früher oder fremder Nachricht. |
| E2E-027, E2E-028, E2E-049, REG-E2E-011 | Frist relativ zu `sentAt` mit Standardwert, ungültigem Wert und Neustart im gesperrten Mandanten; Aufruf während Initialisierung/Abschaltung, mit realem Fristablauf und beendetem oder später wiederholtem Auftrag; parallele Verbraucher, Broker-Unterbrechung, Rollenverteilung, intakte gegenüber veränderter Nachricht, Sperre und wertfreier Umschlag. Der Scanner- und Bytevergleich gilt je Ereignistyp, auch nach Quittungsverlust und Objektlöschung. |
| E2E-032, PSEUDO-E2E-011, PSEUDO-E2E-017, PSEUDO-E2E-021 | Writer und Schlüsselabgleich aus [317](../done/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md) und [280](../done/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md), Läufe aus [739](../done/slice-739-laeufe-der-pseudonymisierung-ausfuehren-und-suchformen-entfernen.md) und [740](../done/slice-740-tresor-auf-den-neuen-schluessel-umstellen.md) anbinden. PSEUDO-E2E-011 übernimmt den Writer-Ausfallpfad mit Wiederaufnahme. Offen sind die formale Fehlerinjektion an Schreib- und Commit-Grenzen, konkurrierende Objekt- und Relationsmutationen, Schlüsselwechsel mit `REKEY_VAULT` und die fortlaufend überlappenden fachlichen Mutationen am selben Mandanten. `E2E-007` in [Slice 456](slice-456-versionskonflikt-und-objektloeschung-im-e2e-belegen.md) deckt den konkurrierenden Versionskonflikt ab. |
| KC-E2E-003, KC-E2E-004, KC-E2E-005, KC-E2E-006 | Gemeinsamer Nachweis der Rollen- und Gruppenzuweisung samt Entzug, autoritativem Zielzustand und Audit; tatsächlich verlorene Antwort nach Zielwirkung mit Replay und Command-ID; 403, 429, 5xx und Ausfall mit Retry, Quarantäne und Wiederanlauf; Fehlbindung und Drift mit fremdem Mandanten und ausbleibender Cross-Realm-Wirkung. |
| KC-E2E-008, KC-E2E-010, KC-E2E-012, PROV-E2E-004, PROV-E2E-005, PROV-E2E-008, PROV-E2E-014 | Benutzeranlage, Gruppen/Rollen, geänderter Stammdatensatz, Paginierung sowie fremde und mehrdeutige Konten. Service-Account-Gegenfälle am vorhandenen Konto und beide Präfix-Schreibweisen. Für zielübergreifende Orakel sind Reconciliation nach abgelaufener Lease, Erschöpfung der Leseversuche, der verifizierte Konten-Lebenszyklus je Zielfähigkeit und der unbekannte Ausgang mit und ohne Wirkung einschließlich Fremd- und Ausnahmefall zuzuordnen. |
| KC-E2E-007 (g) | Selbsttest in der Komposition: technische Identität mit zusätzlichem `view-realm`, mit zusätzlichem `manage-users`, mit `view-events` aus einer Gruppe und ohne Sicht auf `realm-management`; Bestandsaufnahme, Sicherheitssperre und Zuordnen eines Service-Accounts mit Verwaltungsrolle aus einer Gruppe enden ohne Schreiben. Den Selbsttest im Connector baut [slice-551](../done/slice-551-selbsttest-des-keycloak-connectors-bauen.md). |

Der Ladeabweisungs- und Budgetpfad aus
[slice-311](../done/slice-311-ladeaudit-in-prozess-und-aktivierungsarbeit-anbinden.md#7-closure-notiz) belegt die
Prozessreaktion. E2E-022 vergleicht den gesonderten Freigabe- und Signaturlauf.
E2E-002, E2E-055, E2E-059 und REG-E2E-014 prüfen ebenfalls eigene fachliche Abläufe. Der Architect entscheidet
über einen Nachweis aus §3 nur, wenn der konkrete Ausgang dazu gehört. Bei E2E-059 ist das etwa die endgültige
Abweisung des eigenen Vorteils mit genau einem Versuch und Audit oder das Scheitern und Nachholen der Abweisung
an der festgelegten Schreibgrenze. Ein ähnlicher Fehlerpfad oder eine bloße Formabweichung am Fall begründet
keinen zusätzlichen Szenariowunsch.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die geplante Welle 007 ist eröffnet. §7 von Slice 431 enthält den
tatsächlichen Berichtsnachweis für die betroffenen Teilbelege. Der Wellenplan benennt die vorhandenen
Kompositionen und den Runner für ihre gemeinsamen Fixtures sowie die Produktpfade aus Welle 005 und 006.
[slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md) (`wave-014-nachtraege-am-kern`) liegt in `done/`;
E2E-024 führt seine Ergebnisse zusammen.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next`: Eine Entscheidung erfordert eine getrennt zu prüfende Produktänderung.
  Der Planner gibt dem konkreten Fall im Wellenplan einen eigenen Ziel-Slice.
- `in-progress` → `open`: Der Bericht oder die Zuordnung eines im Wellenplan angekündigten Produktpfads fehlt.
  Der Slice wartet auf das konkrete Artefakt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Zuordnung verlinkt je verbleibendem Orakel einen bestätigten Zieltext mit Gegenprobe und Komposition.
Die Entscheidungen zu den Fallgruppen und ihren Prüfplätzen sind unabhängig geprüft. §7 hält den Lerneintrag fest.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die formale Profilprüfung kann denselben Aufbau als technische Teilprobe und als Szenario ausweisen. Der
  Prüfauftrag verlangt die konkrete beobachtete Produktwirkung je Lauf und den vollständigen Ausgang der
  Katalogzeile. Der Ausgang wird bei Closure festgehalten.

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

Die Closure-Notiz folgt nach der Entscheidung und dem Review.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt die eine Sub-Area (`*`, Kürzel `ALL`). Der Schnitt
berührt die Planung der Prüfplätze und die Referenz auf deren Katalogstellen.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-14 gesichtet.
[Fehlender Träger](../observations/BEO-ALL/uebergebener-befund-ohne-traeger/observation.md) (54 Belege)
und [Beleggrenze](../observations/BEO-ALL/test-belegt-nicht-was-sein-name-sagt/observation.md) (4 Belege)
sind verkörpert. Der Slice weist die offenen Soll-Orakel ihren Trägern zu und hält vorhandene Belege an ihrem
konkreten Prüfausgang.

Alle berührten Sub-Areas GF.
