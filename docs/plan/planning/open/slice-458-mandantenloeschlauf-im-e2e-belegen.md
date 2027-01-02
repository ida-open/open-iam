# Slice slice-458: Mandantenlöschlauf im E2E belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-007-kompositionen](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) ·
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) ·
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) ·
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) ·
[ADR-0184](../../adr/0184-ueberschneidung-ueber-mandanten-und-uebergabe-der-zielbindungen.md)
(Teil C).

**Berührte Spec-Stellen:** `SPEC-304` Nr. 3 (`TEN-E2E-004`) · `SPEC-301` Nr. 2, 5 und 6 · `SPEC-125` f) · `SPEC-222`
Nr. 6 b).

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

**Ziel:** Der produktive Mandantenlöschlauf belegt Frist, Wiederaufnahme und Schlüsselabschluss ohne
Auswirkung auf den zweiten Mandanten in beiden Kompositionen.

Ausgang in §3 von
[slice-455](../done/wave-011-testabdeckung/slice-455-offene-e2e-nachweise-der-referenzanwendung-zuschneiden.md) und in
§7 von
[slice-429](../done/wave-011-testabdeckung/slice-429-e2e-faelle-zu-policy-rechten-mandanten-identitaet-und-audit-taggen.md).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Implementierung der Mandantenverwaltung und ihres Workers gehört zu `wave-005-iam`. Dieser Slice
  beginnt mit dem über die Komposition aufrufbaren Verwaltungsport und eingebundenem Löschlauf.
- Direkte Speicheraufrufe und Testkit-Fälle bleiben Teilbelege. Der E2E-Aufbau benutzt die gebundenen
  Speicher über die Anwendung. Ein steuerbarer Provider steht an der externen Schlüsselgrenze.
- Aus `E2E-029` liegt hier allein der Teil zum Mandanten: Bei abgeschalteter Ablage endet der Löschlauf ohne `purge` in
  `DELETED` (`SPEC-411` Nr. 10 c)). Die Abschaltung selbst baut und belegt
  [slice-316](../done/slice-316-explizite-archivabschaltung-anbinden.md).
- Objektbezogene Einzel-Löschung trägt [slice-456](slice-456-versionskonflikt-und-objektloeschung-im-e2e-belegen.md).

Kompositionen nutzen die gemeinsamen Fixtures der freigegebenen Referenzanwendung. Die bereits beobachteten
Embedded-Teilbelege bleiben einzeln kenntlich. Daten und Orakel stehen in einem Fixture für beide Laufwege nach
`SPEC-084`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Frist und Gruppen: A enthält mehr Objekte als die Gruppengröße samt Verlauf, Relationen, Aufträgen,
      Tresor- und wartendem Outbox-Eintrag. B bleibt bedienbar und unverändert. Vormerken über den
      Verwaltungsport. Eine Sekunde vor Fälligkeit sind die Bestände erhalten. Zum Termin startet der Worker.
      Die erste Transaktion des Löschlaufs setzt `erasureStartedAt` und speichert genau den Eintrag
      `{ tenantId, deletedAt }` für A mit `deletedAt = erasureStartedAt` nach `SPEC-301` Nr. 5 b).
      Prüfe den Eintrag am ersten Commit des Löschlaufs vor dem Prozessabbruch.
      Nach der ersten festgeschriebenen Gruppe bricht der Prozess ab. Der Neustart setzt ohne Doppelwirkung fort.
      Das Fixture belegt vorab A und B in jedem löschpflichtigen Bestand nach `SPEC-301` Nr. 5 b), etwa in den
      Moduldatensätzen für Zugriffsanfragen und auf Ebene der Installation in den Belegungen der Betreiberbindungen
      und den Einträgen der Bereiche. Am Ende des produktiven Laufs ist für A jeder dieser Bestände leer und für B
      jeder Vergleichsbestand in Inhalt und Umfang unverändert. Danach übernimmt B über die Übergabe des Betreibers
      eine Bindung mit einer `SecretRef`, die A gehörte. Rot wird der Fall, wenn der Löschlauf die Belegungen von B
      mit entfernt oder die von A stehen lässt. Der Scanner findet die synthetischen Testwerte von A in Objekt,
      Historie, Outbox, Aufträgen und Tresor nicht mehr.
- [ ] Schlüsselgrenze: gesteuerter Provider meldet nacheinander `PENDING`, `DESTROYED` mit einem Schlüssel ohne
      `destroyedAt` und vollständig `DESTROYED`. Bis dahin bleibt A `DELETION_PENDING` mit
      `iam.tenant.erasure.pending`, `CANCEL_DELETION` ergibt `TENANT_TRANSITION_INVALID` und A-Aufrufe bleiben
      `TENANT_SUSPENDED`. Danach `DELETED`. Je tatsächlich vernichtetem Pseudonymisierungsschlüssel genau ein
      `PSEUDONYM_KEY_CHANGE` mit `DESTROYED`, auch für vorher als vernichtet erfasste Schlüssel. Seit Löschbeginn
      kommt kein Eintrag des Schlüsselbestands hinzu. Signatur- und Verifikationsschlüssel verbleiben.
      Der Schritt zum Austritt in `GanzerWegTest` ruft den produktiven Löschlauf statt `eraseTenant`
      ([slice-861](../in-progress/slice-861-weg-des-tests-am-ganzen-vervollstaendigen.md)).
- [ ] Abschluss: Der mit der ersten Transaktion festgeschriebene Protokolleintrag bleibt nach Neustart und
      Abschluss unverändert und eindeutig.
      `verifyChain` bleibt auch nach `DELETED` `OK`. Die Änderung eines aufbewahrten Ereignisses ergibt
      `HASH_MISMATCH` für A. `CREATE` mit A ergibt `TENANT_ALREADY_EXISTS`.

- [ ] Jeder neue oder geänderte Fall ist fachlich getaggt. Die Katalogkennung wird erst am vollständigen
      Szenarionachweis vergeben. `make spec-abdeckung` endet ohne Formbefund und die erzeugte Matrix liegt vor.
- [ ] Dieselben Fixtures laufen mit denselben fachlichen Ergebnissen in `embedded` und `distributed`; der Lauf in
      `embedded` gehört zu `make e2e-embedded`, das `TEN-E2E-004` damit vollständig fährt. Der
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
| Fixture-Verzeichnis nach `SPEC-083` | neu oder ergänzen | Gleiche Uhr, Bestandsbelegung und Vergleichsmenge je löschpflichtigem Speicher in beiden Kompositionen. |
| `AustrittUeberAlleModuleTest.kt` und Mandanten-E2E der Referenzanwendung | Bestand als Speicherbeleg nutzen | Aufruf des Verwaltungsports, produktiver Worker, Persistenz und Testprovider im Szenario. |
| `docs/developer/spec-abdeckung.md` | erzeugen | `TEN-E2E-004` mit vollständigem Orakel. |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [wave-007-kompositionen](../in-progress/roadmap.md#nächste-wellen) ist eröffnet und
beide Kompositionen starten mit dem gemeinsamen Runner nach `SPEC-084`. Die produktive Mandantenverwaltung aus
`wave-005-iam` und der Worker nach `SPEC-301`
Nr. 5 sind in beiden Kompositionen gebunden. Die Mandantenlöschung ist über `TenantAdministrationPort` vormerkbar
und das Fixture kann Frist, erste festgeschriebene Gruppe, Neustart und Schlüsselantworten steuern.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next`: Der Aufbau von Lauf, Archiv und Schlüsselabschluss braucht eigene Fixture-Slices,
  deren gemeinsamer Nachweis der Katalogzeile getrennt erhalten bleibt.
- `in-progress` → `open`: Ein direkter Speicheraufruf ist möglich, der Verwaltungsport oder der Wiederanlauf
  des Löschworkers fehlt in einer der Kompositionen.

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

- Ein direkt leer geräumter Speicher zeigt keine richtige Reihenfolge oder Wiederaufnahme des Löschlaufs.
  Das Szenario prüft Zustände vor, an und nach der Frist über den produktiven Worker.
- Der Provider kann `DESTROYED` zu früh melden. Ein noch freigegebener Schlüssel verhindert den Abschluss und
  der Fall prüft in dieser Stufe auch das Signal für den offenen Löschlauf.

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
mit E2E-Fixtures für Mandantenverwaltung, Datenspeicher, Audit und Pseudonymisierung.

**Vorgelagert — offene Beobachtungen sichten:** Am 2026-12-14 gesichtet. `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft`
führt den Auslöser in
[slice-429](../done/wave-011-testabdeckung/slice-429-e2e-faelle-zu-policy-rechten-mandanten-identitaet-und-audit-taggen.md).
Die Orakel stehen in §2.

Alle berührten Sub-Areas GF.
