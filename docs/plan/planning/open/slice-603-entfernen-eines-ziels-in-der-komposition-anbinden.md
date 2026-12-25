# Slice slice-603: Entfernen eines Ziels in der Komposition anbinden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und m) ·
[ADR-0161](../../adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md) Nr. 1 und Nr. 3 ·
[ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 2 a)

**Berührte Spec-Stellen:** `SPEC-357` Nr. 2 und Nr. 4 · `SPEC-348` Nr. 4 und Nr. 5 · `SPEC-365` Nr. 4 g) · `SPEC-402`
Nr. 6 (`CAU-E2E-21` a) bis d)) und Nr. 7 b) (6) · `SPEC-440` Nr. 6 g) · `SPEC-367` (`BES-E2E-009`) — gelesen, nicht
geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-22.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Betreiber kann in der Referenzkomposition ein Ziel entfernen. Offene Aufträge enden, die Abbildung
entfällt, und wer entfernt hat, kann daraus über einen Prozess keinen Vorteil ziehen.

**Herkunft:** [ADR-0161](../../adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md) §Konsequenzen und
§Fitness Function; CO-008 R-45. Es gibt noch kein Release.

**Warum ein eigener Slice:** Heute bindet die Komposition keinen `TargetRemovalParticipant`, und das Entfernen endet mit
`PERSISTENCE_UNAVAILABLE` ([CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-45). Bis zu diesem
Slice trug das keiner.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Prüfung des Principals — [slice-602](../in-progress/slice-602-ziel-nur-mit-handelndem-principal-entfernen.md)
  hat sie gebaut: Den Teilnehmer erreicht allein eine Übergabe mit geprüftem Principal, als `OPERATION` mit
  `ActorRecord` aus Aussteller und Kennung. Hier kommen Identität und Person hinzu. Ohne gebundenen Teilnehmer endet das
  Entfernen vor dieser Prüfung.
- Keine übrigen Wege der Schutzlage und kein `CAU-E2E-21` e) —
  [slice-563](slice-563-schutzlage-und-angebotslage-beim-loeschprotokoll-bauen.md) und
  [slice-562](slice-562-bestaetigung-von-staenden-mit-unbekannten-urhebern-bauen.md).
- Kein vierter und fünfter Fall von `BES-E2E-009` — sie brauchen den Lauf der Bestandsaufnahme aus
  [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Teilnehmer:** `open-iam-provisioning` setzt `TargetRemovalParticipant` um: Die Abbildung entfällt, offene
      Aufträge werden `DISCARDED` mit `TARGET_REMOVED`, kein Aufruf geht mehr an das Ziel, alles in der Transaktion der
      Übergabe. Die Basiskomposition bindet ihn; R-45 aus CO-008 ist aufgelöst.
- [ ] **Schutzlage:** Verlässt ein Mitglied mit dem Entfernen den Beitrag oder dessen Konfigurationsteil, führt
      `Protection` sofort `OPERATION` und den Handelnden, auch bei laufendem Auftrag. Schützt ein anderes Ziel weiter,
      bleibt sie unverändert. `CAU-E2E-21` a) bis d) belegt es. Die `causes` tragen Identität und Person des
      `changedBy`, aufgelöst in der Transaktion der Übergabe; ein Principal ohne Identität bleibt zulässig.
- [ ] **Restore:** `BES-E2E-009` belegt in den ersten drei Fällen das Entfernen und sein Wiederholen nach einem Restore
      mit `removedBindingIds` und `changedBy`, soweit sie ohne Bestandsaufnahme laufen; §3 nennt vor dem Start den
      übrigen Teil und seinen Träger.

### Abnahme- und Closure-Pflichten

- [ ] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
- [ ] Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor dem Review und nennt Exit und Commit im Bericht:
      Dieser Slice ändert Start oder Verdrahtung der Komposition. Die Läufe an der Closure bleiben geschuldet.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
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
| `iam/application/open-iam-provisioning/src/main/` | update | `TargetRemovalParticipant`; Vergleich des Beitrags und seines Konfigurationsteils aus slice-563 auf diesem Weg |
| `blf/core/blf-security/src/main/` (`AdoptOperatorBindings.kt`) | update | `notifyRemoval` löst Identität und Person des `changedBy` über `PrincipalIdentity` auf |
| `referenzanwendung/src/main/` (`Basiskomposition.kt`) | update | `targetRemoval` und `PrincipalIdentity` der Übergabe gebunden |
| `referenzanwendung/src/durchstich/`, Einheitsfälle in `open-iam-provisioning` | neu | `CAU-E2E-21` a) bis d), `BES-E2E-009`, Einheitsfälle je Zustand des Auftrags |
| `docs/plan/carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md` | update | R-45 aufgelöst |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Prüfformen und rote Mutationen** (Mindestumfang; je Mutation wird mindestens ein Fall rot):

| Prüfform | Umfang hier | Rote Mutationen |
|---|---|---|
| Teilnehmer (Unit) | Auftrag je offenem Zustand; ohne Auftrag; ohne Abbildung; zwei Mandanten | ein Zustand übergangen; Abbildung bleibt; Aufträge des anderen Mandanten verworfen |
| Konfigurationsteil (Unit) | Mitglied verlässt ihn, ein Auftrag schützt es noch | „Vergleich allein des ganzen Beitrags“ |
| Identität und Person des `changedBy` (Unit) | Principal nach dem Entfernen einer anderen Identität zugeordnet; Principal ohne Identität | „`ActorRecord` ohne Person“; Principal ohne Identität abgewiesen |
| `CAU-E2E-21` a) bis d) | wie `SPEC-402` Nr. 6 | „`changedBy` nicht übernommen“; „Übergabe ohne `changedBy` angenommen“; „Vergleich allein des ganzen Beitrags“; „Vergleich je Ziel statt je Beitrag“; „Abweisung allein beim Ende eines Schutzes“ |
| `BES-E2E-009`, Fälle 1 bis 3 | Entfernen vor und nach der Sicherung, Ersatz der Bindung | wiederhergestellter Auftrag wird ausgeführt; Entfernen wirkt nur mit bestehender Bindung; Abbildung mit früherer Kennung bleibt |

Die Matrix je Eingang und die Satztabelle trägt der Planner vor `next` → `in-progress` hier ein.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-005-iam` ist eröffnet, und
[slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md),
[slice-563](slice-563-schutzlage-und-angebotslage-beim-loeschprotokoll-bauen.md) und
[slice-602](../in-progress/slice-602-ziel-nur-mit-handelndem-principal-entfernen.md) liegen in `done/`.

**Bindung nach außen:**
[slice-613](slice-613-rechte-an-mehrfach-genutzten-zielobjekten-in-abbildung-und-zuordnung-pruefen.md) startet erst,
wenn dieser Slice in `done/` liegt. Der Teil von
[slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) mit der Bestandsaufnahme nimmt die
Fälle vier und fünf von `BES-E2E-009` und, was dieser Slice aus den ersten drei nicht ausführen kann.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Teilnehmer und Nachweise gehen nicht in einem Review durch;
  der dritte Liefer-Punkt wird ein eigener Slice.
- `in-progress` → `open` (blockiert): Das Entfernen wirkt auf einen Bestand, den `SPEC-357` Nr. 4 nicht nennt; der
  Architect entscheidet.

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

- Die ersten drei Fälle von `BES-E2E-009` nennen auch Bestandsaufnahmen und Ausnehmungen; wie viel ohne sie läuft, steht
  erst nach dem Lesen beim Start fest. — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `open-iam-provisioning`,
`blf-security` und die Basiskomposition.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-22, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/urheberregeln-oeffnen-ketten`,
`BEO-ALL/abschliessende-liste-unvollstaendig`.

Alle berührten Sub-Areas GF.
