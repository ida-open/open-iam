# Slice slice-456: Versionskonflikt und Objektlöschung im E2E belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-007-kompositionen](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) ·
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) ·
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).

**Berührte Spec-Stellen:** `SPEC-085` (`E2E-007`, `E2E-011`) · `SPEC-083` und `SPEC-084` ·
`SPEC-123` · `SPEC-125` b), d) und f) · `SPEC-440` Nr. 3 · `SPEC-465` Nr. 3.

**Verantwortlich:** —

**Autor:** Codex (Architect, mit Planungsauftrag). **Datum:** 2026-12-14.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Referenzanwendung belegt, dass ein konkurrierender Schreibvorgang die festgeschriebene
Objektversion wahrt und dass das Löschen eines Objekts den festgelegten Umfang einschließlich Löschprotokoll,
Audit und nicht zugestelltem Ereignis in beiden Kompositionen einhält.

Ausgang in §3 von
[slice-455](../done/wave-011-testabdeckung/slice-455-offene-e2e-nachweise-der-referenzanwendung-zuschneiden.md#satztabelle-der-pflicht-orakel)
und in §7 von
[slice-429](../done/wave-011-testabdeckung/slice-429-e2e-faelle-zu-policy-rechten-mandanten-identitaet-und-audit-taggen.md#fallzuordnung).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Wiederanwendung nach einem Restore und offene Provisionierungsaufträge bleiben die in `E2E-011` gelisteten
  eigenen Nachweise (Restore-Test nach `SPEC-203` Nr. 4 (c) und `PROV-E2E-011`).
- Löschung eines ganzen Mandanten trägt [slice-458](slice-458-mandantenloeschlauf-im-e2e-belegen.md).
- [slice-338](../done/wave-011-testabdeckung/slice-338-objekt-und-befehlsspeicher-der-postgresql-persistenz-abdecken.md)
  prüft Speicherlogik als
  Unit. Hier ist der beobachtete Weg der Objektport über die Referenzkomposition.

Kompositionen nutzen die gemeinsamen Fixtures der freigegebenen Referenzanwendung. Die bereits beobachteten
Embedded-Teilbelege bleiben einzeln kenntlich. Daten und Orakel stehen in einem Fixture für beide Laufwege nach
`SPEC-084`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `E2E-007`: Zwei berechtigte Aufrufer desselben Mandanten lesen dieselbe Version und schreiben verschiedene
      Werte mit derselben erwarteten Version. Der unterlegene Aufruf endet mit `OBJECT_VERSION_CONFLICT`
      nach `SPEC-440` Nr. 3. Objektport und persistierter Stand zeigen den Wert des erfolgreichen Aufrufs und
      genau eine neue Version.
      Historie und Audit belegen genau eine erfolgreiche Änderung.
- [ ] `E2E-011`: Lösche O ohne eingehende Referenzen mit Historie, synthetischen Testwerten und beobachtetem
      wartendem Ereignis. O ist über den Objektport nicht lesbar und die Historie entfernt. Das alte Ereignis
      bleibt unverändert und trägt keine Attributwerte. Der Scanner findet die Werte in Objekt, Historie, Outbox
      und Aufträgen nicht. Der fachliche Inhalt des konkreten `OBJECT_DELETE` besteht allein aus den zulässigen
      Kennungen. Das Orakel vergleicht den vollständigen Fachfeldsatz und weist zusätzliche Fachfelder oder
      Klartext als Fehler aus. Der Audit-Umschlag folgt `SPEC-123`.
      Dieselbe Transaktion speichert genau einen Eintrag `{ tenantId, objectId, deletedAt }` nach `SPEC-125` f).
      Prüfe die gespeicherte Mandantenkennung, Objektkennung und Löschzeit direkt am Datensatz. Die Lesesicht
      des zugehörigen Mandanten zeigt zusätzlich die Projektion `{ objectId, deletedAt }`.

- [ ] Jeder neue oder geänderte Fall ist fachlich getaggt. Die Katalogkennung wird erst am vollständigen
      Szenarionachweis vergeben. `make spec-abdeckung` endet ohne Formbefund und die erzeugte Matrix liegt vor.
- [ ] Dieselben Fixtures laufen mit denselben fachlichen Ergebnissen in `embedded` und `distributed`. Der
      E2E-Bericht weist das jeweilige Szenario pro Komposition als `PASS` aus und führt Commit und Artefakt-Digest.
- [ ] Die Closure fährt die bestehenden E2E-Targets nach `SPEC-542` Anm. 10 Nr. 1 sequenziell auf dem gemeinsamen
      Stand, hält Exit und Commit fest und prüft gültige Integrations- und Generatorstempel.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt wird.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft Anker, Folge-Slice und Register.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| Fixture-Verzeichnis nach `SPEC-083` | neu oder ergänzen | Gemeinsame Fixtures für die beiden Katalogzeilen. |
| `DurchstichTest.kt` und `ObjectDeletionCleanupDurchstichTest.kt` | ergänzen oder Fixture anbinden | Gewinnerwert rücklesen, Löschumfang und Audit-Fachfelder prüfen, gespeicherten Löschprotokolleintrag samt Lesesicht vergleichen. |
| `docs/developer/spec-abdeckung.md` | erzeugen | Zugehörige Anforderungen und Szenarien in den E2E-Fall-Tags. |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [wave-007-kompositionen](../in-progress/roadmap.md#nächste-wellen) ist eröffnet und
beide Kompositionen starten mit dem gemeinsamen Runner nach `SPEC-084`. Der Objektport ist in beiden Kompositionen
aufrufbar. Das Fixture kann eine
Objektversion je Schritt lesen, eine wartende Outbox-Zeile gezielt beobachten und das Löschprotokoll des Mandanten
auslesen.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next`: Objektkonkurrenz und Löschumfang benötigen getrennte Aufbauten, die sich nur
  unabhängig als E2E-Fixtures abnehmen lassen.
- `in-progress` → `open`: Das gemeinsame Fixture kann Status und Inhalt des wartenden Ereignisses oder den
  mandantengebundenen Löscheintrag in einer Komposition nicht beobachten.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Der Bericht weist je Komposition die in §2 benannten Szenarien als `PASS` aus. Review, Verifikation und
`make gates` sind grün. §7 hält den Laufbeleg und den Lerneintrag fest.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der persistierte Gewinnerwert und das öffentliche Rückleseergebnis können auseinanderfallen. Der Fall prüft
  beide Sichten.
- Der Test vergleicht den wartenden Outbox-Eintrag gezielt und korreliert Audit und Protokoll mit O, damit ein
  bloß gleich großer oder leerer Bestand keinen Treffer vortäuscht.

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

Offen bis zur Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Dieser Slice berührt die Sub-Area `*` (`ALL`)
mit Objektport, E2E-Fixtures und Beobachtung von Persistenz, Audit, Outbox und Löschprotokoll.

**Vorgelagert — offene Beobachtungen sichten:** Am 2026-12-14 gesichtet.
`BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` führt den Auslöser in
[slice-429](../done/wave-011-testabdeckung/slice-429-e2e-faelle-zu-policy-rechten-mandanten-identitaet-und-audit-taggen.md#fachliche-übergabe-und-steering-loop). Die Orakel stehen in §2.

Alle berührten Sub-Areas GF.
