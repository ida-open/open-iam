# Slice slice-283: Regelaktivierung in Gruppen abarbeiten

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung)
· [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) ·
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) ·
[ADR-0010](../../adr/0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md) ·
[ADR-0061](../../adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md)

**Berührte Spec-Stellen:** SPEC-004 · SPEC-041 · SPEC-402 · SPEC-441 · SPEC-486 · SPEC-531

**Verantwortlich:** Codex (Zweig `slice-283`).

**Autor:** Codex. **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Aktivierung legt je betroffenem Typ einen Auftrag an, den der Worker in wiederaufnehmbaren Gruppen
materialisiert.

**Abgrenzung**

- Der Schreibvorrang der materialisierten Aufgaben gehört zu Slice 286.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Die Aktivierung legt nur für neue oder geänderte Berechnungsregeln je Typ einen Auftrag mit der
      Aktivierungsfolge an. Fehler beim Audit rollen auch die Aufträge zurück.
- [x] Der Worker legt Aufgaben beim Fortschreiben des Cursors atomar und dedupliziert an. Neustart und
      Überschneidung zweier Stände belegen die vollständige Anlage nach E2E-053.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `RulePackageCatalog`, `PackageApprovals`, Referenzkompositionen | update | Aktivierungsaufträge im Katalog-Commit anlegen |
| `PackageContentReader` | neu | Digest, Freigabenachweis und Inhalt einer ausgewählten Quittung prüfen |
| `RuleActivationWork`, `RecalculationWorker` | neu / update | Offene Aufträge gruppenweise fortsetzen |
| Prüffall des Katalogs, produktiver Durchstich und Sensors | update | Rollback, Neustart und Standbindung beobachten |

- Verglichen werden die eingelesenen Berechnungsregeln des aktivierten Pakets mit denen seines Vorgängers.
  Neue oder geänderte Regeln liefern ihre Typkennung. Der Katalog schreibt je dieser Typkennungen einen Auftrag
  vor dem abschließenden Audit und in derselben Mandantentransaktion.
- Der Worker liest den historischen Stand über den eindeutigen Index der Quittung auf Mandant und Sequenz.
  Er prüft Paketkennung, Sequenz, Lebenszyklus, Digest und Signaturen. Der Stand kann inzwischen `RETIRED` sein.
  Ein Gegenfall ändert in der echten historischen Quittung nur die kanonischen Bytes. Der Worker meldet
  `PERSISTENCE_UNAVAILABLE` und lässt Cursor, Versionen und Neuberechnungsaufträge unverändert.
- Die Seite des Typs beginnt hinter dem gespeicherten Cursor. Compare-and-Set auf die Auftragsversion und die
  Einfügungen gehören zur selben Transaktion. Bei einer vollen Gruppe prüft der Worker, ob hinter dem Cursor
  noch eine Kennung steht. Der Worker übernimmt den gespeicherten Urhebersatz und verwendet typisierte Textursachen.
  Zwei Worker lesen in der Konkurrenzprobe denselben Startcursor. Nach dem verlorenen Compare-and-Set liest
  der zweite die offenen Aufträge neu. In den Bestandsfällen zu Objektänderungen endet die erste Aktivierung
  im leeren Mandanten vor der Objektanlage. Der öffentliche Worker verwendet das Initialisierungsflag seiner
  Komposition. Die Gruppentransaktion sperrt den Rechtezähler geteilt vor dem Mandantensatz.
- E2E-053 Lauf 2 beendet die erste Test-JVM nach beobachtetem Commit der ersten Gruppe. Eine zweite JVM öffnet
  dieselbe PostgreSQL-Datenbank mit frischen Verbindungen und startet den öffentlichen periodischen Worker ohne
  erneute Paketaktivierung. Die Probe belegt Cursor und Teilbestand vor dem Abbruch und die vollständige Anlage
  pro Typ und Stand nach dem Neustart. Beide JVMs erhalten dieselbe kleine Größe für
  `EVENT_CAUSES_CLEANUP_BATCH_SIZE`. Eine absolute Frist beendet ein Kind auch bei hängendem Datenbankzugriff.
- Die neutrale Komposition kennt die belegten Principals. Der Plantrigger für `onlyBy` ist die Anbindung einer
  Personenauflösung an `PackageApprovals`. `ReceivedSignature` trägt dann die belegte Identitäts- und Personenbindung
  beim Empfang je Rolle und Schlüssel. Vor Aktivierung vergleicht der Katalog die gespeicherten Bindungen und die
  aktuelle Auflösung nach SPEC-041 c). `CAU-E2E-19` und `GOV-E2E-021` belegen Zuweisung und Vier-Augen-Regel.
  Bis zu dieser Anbindung arbeitet der Worker mit dem persistierten Urhebersatz und lässt `onlyBy` leer.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Kernwelle ist offen. Voraussetzung für den Worker und die Textursache ist
[slice-292](../done/slice-292-ursachen-von-neuberechnungsauftraegen-typengetreu-speichern.md).
Der Aktivierungsweg kann die betroffenen Berechnungsregeln typbezogen vergleichen.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zurück zur Zerlegung): Der Produktionspfad benötigt einen eigenen vorgelagerten Slice.
- `in-progress` → `open` (blockiert): Eine genannte Vorbedingung ist nicht erfüllt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Alle Lieferpunkte sind belegt, `make gates` ist grün und die Closure-Notiz verankert den Review.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein abgelöster Aktivierungsstand braucht bis zur vollständigen Materialisierung seinen gepinnten Inhalt. Der Katalog
  kann aus der Quittung je Mandant und `sequence` die historische Paketversion auflösen. Paketkennung und Digest
  müssen mit dem geprüften historischen Stand übereinstimmen.
  **Ausgang: entfallen.** Überlappungs- und Gegenfälle halten die historische Quittung und prüfen den Digest.
- Die Ursache einer Aktivierungsaufgabe ist die Paketkennung als Text. Die bestehende UUID-Form der Objekt- und
  Relationsursachen bleibt lesbar und eindeutig. Der Upgrade-Beleg läuft mit vorhandener UUID-Zeile und einer
  Paketkennung, die nicht als UUID darstellbar ist. Das PostgreSQL-DDL entsteht aus dem neutralen Schema.
  **Ausgang: entfallen.** Der PostgreSQL-Upgrade-Beleg von Slice 292 enthält beide Ursachenformen.
- Der Aktivierungsauftrag übernimmt die Urheber bei der bestätigten Aktivierung. `onlyBy` folgt aus den belegten
  Personenbindungen nach `SPEC-402` Nr. 9 b), sobald diese vorliegen. Der Worker übernimmt den gespeicherten Satz.
  **Ausgang: weiter offen.** Der Trigger für historische und aktuelle Bindungen der Freigabesignaturen steht
  in der [Beobachtung](../observations/BEO-ALL/benannt-statt-gebaut-ohne-traeger/evidence/slice-283.md).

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

- **Prüfstand:** `1fc7198b` bestand `make gates` und alle drei Durchstiche. Auf dem separat geprüften
  `89db655d` belegt PostgreSQL den Neustart mit zwei unterschiedlichen JVMs und einem neuen Pool.
- **Was hat funktioniert:** Die Aktivierung legt je betroffenem Typ einen Auftrag an. Die Gruppen
  lesen historische Paketstände über die geprüfte Quittung und schreiben Cursor und Einzelfälle
  atomar. Der Elternprozess liest zwei festgeschriebene Aufgaben vor dem erzwungenen Abbruch.
  Ein neuer Prozess startet den gebundenen Worker am Bestand. PostgreSQL belegt anschließend
  sieben verschiedene Einzelaufträge, vollständige Ursachen und keine offenen Aktivierungsaufträge.
- **Was ging anders als geplant:** Die neue Worker-Instanz im ersten Test teilte sich die laufende
  Komposition. Die Nachverifikation hält Prozesswechsel, Commit-Grenze und Abschluss getrennt fest.
- **Steering-Loop-Eintrag:** Eine Neustartprobe beobachtet den festgeschriebenen Zwischenstand von außen,
  beendet den ersten Prozess und rekonstruiert die Komposition in einem zweiten Prozess am selben Bestand.
- **Review:** [Erstbericht](../../../reviews/2026-12-09-slice-283-code.md),
  [Nachschau](../../../reviews/2026-12-09-slice-283-code-r5.md) und
  [Integrationsprüfung](../../../reviews/2026-12-09-slice-273-slice-283-integration.md).
- **Verifikation:** [Nachweis](../../../reviews/2026-12-09-slice-283-verifikation-r2.md).
- **Beobachtungs-Register:**
  [Prozesswechsel](../observations/BEO-ALL/pflichtfall-aufbau-nicht-herstellbar/evidence/slice-283.md)
  und [Personenbindung](../observations/BEO-ALL/benannt-statt-gebaut-ohne-traeger/evidence/slice-283.md).
- **Folge-Slices:** Den Vorrang beim Abschließen überlappender Aufträge belegt
  [Slice 286](../in-progress/slice-286-vorrang-von-berechnungsstaenden-sichern.md).
  Prozess-Wirkbeginn und Abbrüche übernimmt
  [Slice 289](../open/slice-289-prozess-wirkbeginn-und-abbrueche-bei-paketaktivierung-binden.md).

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

**Vorgelagert — Sub-Area-Wahl prüfen.** Regelprüfung und produktive Verarbeitung sind durch eigene Verträge
und Prüfpfade getrennt. Der Slice arbeitet auf einem Bestand aus Reader, Ports und Repository-Gates.

**Vorgelagert — offene Beobachtungen sichten.** Die Welle führt die Sichtung unter §4. Für diesen Slice sind
die vorhandenen Erwartungen aus den produktiven Durchstichen und die Abdeckung der Gegenfälle relevant.

### Sub-Area: Regelverarbeitung im Framework

- **Modus:** GF.
- **Konventionen-Dichte:** Der Kern verwendet vorhandene Typregistratur, Ports und Testaufbauten.
- **Phase-Reife:** Der neue Pfad wird am bestehenden Persistenz- und Durchstichaufbau gebunden.
- **Evidenz-/Diskrepanz-Risiko:** Die E2E-Fälle unterscheiden angebundene und bloß vorhandene Funktionen.
- **Reconciliation-Aufwand:** Der Slice erfasst Abweichungen zwischen seinem Produktionspfad und den Lieferpunkten.
