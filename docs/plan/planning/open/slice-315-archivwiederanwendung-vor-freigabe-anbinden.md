# Slice slice-315: Aktive Archivwiederanwendung vor Freigabe anbinden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) ·
[LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) ·
[ADR-0052](../../adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md).
· Träger der Positionen [LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) nach
[slice-490](../done/wave-015-restabdeckung/slice-490-positionen-des-lastenhefts-ohne-nachweis-traegern-zuordnen.md)
(Klasse Produkt nach [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4).

**Berührte Spec-Stellen:** SPEC-125 · SPEC-362 · SPEC-411 · SPEC-428.

**Verantwortlich:** —

**Autor:** Codex (Planner). **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Eine Referenzinstallation mit aktiver Ablage verarbeitet auch vorhandene Archivdaten, bevor
sie Aufrufe annimmt. Gelöschte oder beendete Daten kehren bei Wiederherstellung nicht zurück.

**Abgrenzung**

- Slice 301 trägt die Bindung der Identity-Komposition und die Validierung der bereitgestellten Archivports.
  Die vollständige Wiederanwendung mit gespeicherten Löschungen und Vermerken gehört hierher.
- Die PostgreSQL-Ablage aus Slice 260 ist die I/O-Bindung. Dieser Slice verbindet die produktiven
  Teilnehmer der in W4 registrierten Module. W5 verbindet seine weiteren fachlichen Teilnehmer mit demselben
  Initialisierungsvertrag.
- Das Einschränkungsprotokoll nach
  [LH-FA-55](../../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) a) bis f) (Lastenheft
  0.102.0) und sein Anwenden in der Initialisierung trägt
  [slice-534](slice-534-einschraenkungsprotokoll-in-der-ablage-fuehren-und-nach-dem-restore-anwenden.md), die
  Wiederanlaufsperre g) bis i)
  [slice-535](slice-535-erlaubende-provisionierungsauftraege-nach-dem-restore-zurueckhalten-und-freigeben.md). Dieser
  Slice baut die Wiederanwendung von Löschprotokoll und Vermerken so, dass slice-534 einen weiteren Schritt vor
  `READY` anfügen kann; slice-534 startet erst nach diesem Slice.
- Beim Anwenden einer Löschung aus dem Löschprotokoll läuft `MutationParticipant.removing` nicht (`SPEC-440` Nr. 6
  i)); Umfang und Folgen stehen in `SPEC-125` g) (1) bis (6). Über welchen Vertrag `open-iam-access`,
  `open-iam-governance` und `open-iam-provisioning` dort g) (2), (3) und (5) ausführen, steht im folgenden Absatz
  (F77).

**Angenommen, Spec-Sätze geschrieben** (slice-558 §3, F77, 2026-12-19): Der Weg steht in
[ADR-0129](../../adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md) (`Accepted`):
`MutationParticipant.replayDeletion` je Eintrag in der Transaktion, die die Löschung anwendet, für jeden Typ, mit
den Urhebern `unknown` und der Bindung der Module nach Objekten des Mandanten; die Fälle mit roten Mutationen stehen
in der Zeile F77 von slice-558 §3. Die Spec-Sätze stehen an `SPEC-125` g) (1) bis (9). Die Bindung der Module
folgt dem Modulverzeichnis nach
[ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 3
(`SPEC-125` g) (8)), nicht den Objekten des Mandanten; das Verzeichnis und die Prüfung der Bindung baut
[slice-564](../in-progress/slice-564-modulverzeichnis-und-bindung-beim-loeschprotokoll-bauen.md),
564 liefert auch DurableMarkLedger und UnapprovedAssignments samt produktiver Bindung. Dieser Slice wendet danach bis READY an.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Die aktive Komposition bindet Löschprotokoll und Vermerkarchiv. Vor `READY` wendet sie je Mandant
      Löschungen und danach Vermerke über die Modulteilnehmer an. Fehlende oder unlesbare Bindung verhindert
      die Freigabe. Die Fälle beobachten die Ergebnisse auch bei vorhandenen Archivdaten. Für die positive Gegenprobe
      aus 564 §2 nennt das Modulverzeichnis das nicht gebundene Modul nicht; alle verlangten Module und Teilnehmer
      sind gebunden. Bei anzuwendendem Eintrag läuft die fachliche Wiederanwendung vor READY. Die Initialisierung
      derselben Komposition gelingt nach der Anwendung. Ein Fall in `make test` belegt am produktiven
      Initialisierungseinstieg die Wirkung des Eintrags und die anschließende Freigabe als `READY`.
- [ ] Die echte Zuweisungsschranke und die vorhandenen Cleanup-Wege folgen SPEC-125 g). Der gespeicherte
      Beleg einer beendeten Markierung verhindert beim Replay ihr erneutes Auftreten. PostgreSQL belegt
      Wiederholung, unveränderte Fachinvarianten und die Mandantengrenze.
- [ ] Die neutral erzeugte Schemapflege und der ausstehende `SET`-/`CLEAR`-Pfad halten Zustand und Audit
      bei Wiederanlauf konsistent. Die Tests belegen die einschlägigen Teile aus E2E-025, E2E-026 und E2E-028
      für die registrierten W4-Module.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [ ] Die Positionen [LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) tragen je
      mindestens einen bestandenen Fall, dessen `@spec`-Tag sie mit Kennung und Kriterium nennt und der ihren Wortlaut
      prüft; die mit `make spec-abdeckung` erzeugte [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis) führt
      sie nicht mehr unter „Ohne Nachweis“.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Betroffene öffentliche Verträge und Bedienung dokumentiert.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben.
      Neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder Beleg in dessen `evidence/`. Der Ausgang steht in §7.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| Initialisierung, Modulteilnehmer und PostgreSQL-Ablage | Update | Löschungen und Vermerke vor Freigabe anwenden. |
| Neutrale Schemata und PostgreSQL-Durchstich | Update | Wiederanwendung über den in 564 gebundenen DurableMarkLedger, Wiederholung und Bestandserhalt. |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |

- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der bestehende PostgreSQL-Archivadapter und der lokale Lösch-Cleanup
sind verfügbar. Die Bindung der Identity-Pflichtports aus Slice 301 und die echte Zuweisungsschranke aus
Slice 300 stehen für den gemeinsamen Restore-Durchstich bereit.
[slice-564](../in-progress/slice-564-modulverzeichnis-und-bindung-beim-loeschprotokoll-bauen.md) liegt in `done/`.

**Rückführungen**

- `in-progress` → `next`: Ein für das W4-Profil notwendiger fachlicher Teilnehmer benötigt einen eigenen Träger.
  Bei einem Schnitt übernimmt der Teil mit der produktiven Wiederanwendung auch den Nachweis aus §2, dass
  die Initialisierung mit offenem Löschprotokolleintrag erst nach dessen Anwendung `READY` erreicht.
- `in-progress` → `open`: Die aktive Archivbindung oder der produktive Löschpfad fehlt.

## 5. Closure-Trigger

Der produktive Pfad und sein PostgreSQL-Nachweis liegen auf `main`. `make gates` besteht.
Unabhängiger Review und Verifikation sind verankert. §7 enthält den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Aufruf könnte einen teilweise wiederhergestellten Stand sehen. **Ausgang:** bei Closure.
- Ein fremder oder unbehandelter Archivbestand könnte unbemerkt übersprungen werden. **Ausgang:** bei Closure.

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

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register:** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (`ALL` in `harness/conventions.md`).
Die Pfade gehören zum bestehenden BLF-Kern.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus`
Die Durchstichfälle prüfen Paketannahme und tatsächliche Schrittwirkung.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
