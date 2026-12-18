# Slice slice-370: Person einer Dienstidentität ohne wirksame Verantwortung belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) „Negative (eigene Vorteile)“ ·
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md)

**Berührte Spec-Stellen:** SPEC-348 Nr. 5 · SPEC-338 Nr. 3

**Verantwortlich:** pt9912 mit Claude, Zweig `slice-370`

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Fall hält die Zusage aus SPEC-348 Nr. 5, dass die Person einer Dienstidentität das Ziel von
`identity_responsible` ist, „auch während die Verantwortung nicht wirksam ist“, und dass die Dienstidentität dann zu
dieser Person gehört. Heute hält das allein die Form von `RecordIdentityDirectory.personIds` und `members`: Beide lesen
keinen Lebenszyklus. Liest eine der beiden Stellen künftig die Wirksamkeit, wird kein Fall rot. Ohne diese Zuordnung
verschafft sich der Handelnde über eine von ihm verantwortete Dienstidentität einen Vorteil, sobald seine eigene
Identität ruht oder ihr Austritt fällig ist ([LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)
„Negative (eigene Vorteile)“).

Herkunft: §6 Eintrag 3 von
[slice-322](../done/slice-322-eigene-vorteile-ueber-gruppe-vorgesetzte-und-abteilung-belegen.md), Ausgang „weiter
offen“ (Code-Review F-1, Verifikation Auflage A-1).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Fall im Durchstich (`MutationRightsSourcesPostgresTest`) mit Lebenszyklus-Übergang der verantwortlichen Identität —
  er braucht eine Regel ohne Berechtigung, weil die Zuweisungsschranke für Zuweisungen an eine Dienstidentität eine
  wirksame Verantwortung verlangt (`DirectoryAssignee.responsibleEffective`), und damit einen Aufbau außerhalb des
  bestehenden Modells. Der Fall in `RecordIdentityDirectoryTest` (`make test`) ist die günstigere Alternative: Er trifft
  genau die tragenden Stellen `personIds` und `members`, und den Weg von dort bis zur Abweisung halten die Fälle aus
  slice-322 (dort Mutationen M6 und M7). Der Durchstich verlängert sich nicht; seine Reserve zu Trigger T3 von
  [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) schrumpft schon
  (`BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger`). Zeigt der Fall im Verzeichnis eine Lücke, die nur der
  Befehlsweg sichtbar macht, gilt die Rückführung aus §4.
- Zweite Identität der Art `PERSON` desselben Menschen — keine Zusage des Lastenhefts; nach SPEC-348 Nr. 5 ist eine
  andere `PERSON` eine andere Person. Die Bedrohung hat ihren Ausgang „akzeptiert“ in
  [ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) (Tabelle der hingenommenen Bedrohungen).
- Änderung von `identity_responsible` oder des Lebenszyklus über Befehle — die Organisations- und
  Lebenszyklusbefehle baut `wave-005-iam`; der Fall legt den Zustand über die Ablage an wie die vorhandenen Fälle.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] `RecordIdentityDirectoryTest` belegt für eine Dienstidentität, deren Verantwortliche nicht wirksam ist (Zustand
      außer `ACTIVE` und fälliger Austritt, wie im vorhandenen Fall zur Wirksamkeit), dass `personIds` die
      Verantwortliche liefert und `members` der Verantwortlichen die Dienstidentität enthält. Die Fälle werden rot,
      wenn `personIds` oder `members` die Verantwortung nur bei Wirksamkeit zählen (Mutation je Stelle, Ergebnis in
      §3).
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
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
| `RecordIdentityDirectoryTest` | update | Liefer-Punkt 1 nach SPEC-348 Nr. 5 zu [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) „Negative (eigene Vorteile)“ |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |

Hauptcode ändert der Slice nicht; zeigt ein Fall eine Abweichung von SPEC-348 Nr. 5, nennt §3 sie vor dem Diff.

**Abgleich mit dem Ist-Stand (Implementer, 2026-12-18):** `RecordIdentityDirectory.personIds` liest allein `kind` und
die erste Relation `identity_responsible`; `members` liest über `presentPerson` dieselbe Stelle je Quelle der Relation.
Keine der beiden liest Zustand, Grund oder Austrittsdatum. Der Befehlsweg kommt nur über diese beiden Stellen zur
Person (`RecordPrincipalIdentity` über `presentPerson` und `members`, `IdentityMutationParticipant` über `personIds`,
über den Port `IdentityDirectory` außerdem `AssignmentGate` und `AssignmentPeople` in `open-iam-access` und
`DesiredStateRecorder` in `open-iam-provisioning`, für die `Basiskomposition` allein `RecordIdentityDirectory` bindet);
die Rückführung aus §4 tritt nicht ein. Kein vorhandener Fall prüft `personIds` oder `members` bei nicht wirksamer
Verantwortung; `members` prüft im Modul bisher kein Fall von `RecordIdentityDirectoryTest`.

**Zustandsraum der Verantwortlichen** — eine Dienstidentität `D` (`ACTIVE`) mit Relation `identity_responsible` auf
`P` (`PERSON`). Wirksamkeit nach SPEC-338 Nr. 3, Wegfall nach SPEC-338 Nr. 5. Erwartung nach SPEC-348 Nr. 5:
`personIds(D)` ist `[P]`, `members(P)` ist `{P, D}`; die Spalte „wirksam“ ist die Vorbedingung, gelesen über
`assignee(D).responsibleEffective` (SPEC-341 Nr. 1 a)).

| Zustand von `P` | Erreichbar mit Relation | wirksam | `personIds(D)` | `members(P)` | Fall |
|---|---|---|---|---|---|
| `ACTIVE`, ohne fälligen Austritt | ja | ja | `[P]` | `{P, D}` | neuer Fall, Vergleichszeile |
| `DISABLED`, `SECURITY_HOLD` | ja, SPEC-338 Nr. 5 speichert nichts am Datensatz von `D` | nein | `[P]` | `{P, D}` | neuer Fall |
| `DISABLED`, `TEMPORARY_ABSENCE` | ja, wie oben | nein | `[P]` | `{P, D}` | neuer Fall |
| `ACTIVE`, Austritt fällig (SPEC-339 Nr. 3 a)) | ja, bis zum Übergang `EXIT_DUE` | nein | `[P]` | `{P, D}` | neuer Fall |
| `DISABLED`, `LEFT` | ja, Relation bleibt, `lost` wird wahr (SPEC-338 Nr. 5) | nein | `[P]` | `{P, D}` | neuer Fall |
| `DELETED` (`LEFT`, SPEC-224 Nr. 1) | ja, Relation bleibt | nein | `[P]` | `{P, D}` | neuer Fall |
| `PLANNED` | nein: Benennen und Anlage verlangen `ACTIVE` (SPEC-338 Nr. 4, `RESPONSIBLE_INVALID`), mit `everActive` nie `PLANNED` (SPEC-224 Nr. 1) | — | — | — | kein Fall |
| gelöscht | nein: Die Relation entfällt (SPEC-338 Nr. 5, SPEC-337 Nr. 7); dann ist `D` ihre eigene Person | — | `[D]` | — | vorhandener Fall „ohne identity_responsible ist die Person die Identität selbst, die Liste nie leer“ |
| `ACTIVE` nach Rückkehr, `lost` wahr | ja | nein | `[P]` | `{P, D}` | Grenze: Die Ablage führt `responsibility.lost` nicht (KDoc von `RecordIdentityDirectory`); für das Verzeichnis gleicht der Zustand der Vergleichszeile; Träger der Rücknahme von `lost` am Benennen: [slice-462](../open/slice-462-identitaetsanlage-und-verantwortung-anbinden.md); Träger von Wegfall und Lesen von `lost` in der Wirksamkeit: [slice-553](../open/slice-553-wegfall-der-verantwortung-schreiben-und-in-der-wirksamkeit-lesen.md) |

Mutationen in einer Wegwerfkopie des committeten Stands, je tragender Stelle: M1 `personIds` liefert das Ziel nur, wenn
es `ACTIVE` ist; M2 `personIds` liefert es nur bei Wirksamkeit (Zustand und Austritt zur Wanduhr); M3 `members` nimmt
eine Quelle nur auf, wenn `P` `ACTIVE` ist; M4 `members` nur bei Wirksamkeit von `P`. Erwartet: jede rot im neuen Fall.

**Ergebnis der Mutationen** (Implementer, 2026-12-18; Wegwerfkopie aus `git archive` von `dd9754aa0`, engster Lauf
`:open-iam-identity:test --tests RecordIdentityDirectoryTest`): Jede Mutation endet mit genau einem roten Fall, dem
neuen Fall „die Person einer Dienstidentität bleibt die Verantwortliche, auch ohne wirksame Verantwortung“; die
übrigen elf Fälle der Klasse bleiben grün. Die Meldung nennt die Zeile und die Assertion.

| Mutation | Stelle | rot an Zeile | Assertion |
|---|---|---|---|
| M1 Ziel nur bei `ACTIVE` | `personIds` | `SECURITY_HOLD` | `personIds` |
| M2 Ziel nur bei Wirksamkeit zur Wanduhr | `personIds` | `SECURITY_HOLD` | `personIds` |
| M3 Quelle nur bei `ACTIVE` von `P` | `members` | `SECURITY_HOLD` | `members` |
| M4 Quelle nur bei Wirksamkeit von `P` | `members` | `SECURITY_HOLD` | `members` |
| Z1/Z2 genau `DISABLED`/`SECURITY_HOLD` ausgenommen | `personIds` / `members` | `SECURITY_HOLD` | `personIds` / `members` |
| Z3/Z4 genau `DISABLED`/`TEMPORARY_ABSENCE` ausgenommen | `personIds` / `members` | `TEMPORARY_ABSENCE` | `personIds` / `members` |
| Z5/Z6 genau `ACTIVE` mit fälligem Austritt ausgenommen | `personIds` / `members` | `Austritt fällig` | `personIds` / `members` |
| Z7/Z8 genau `DISABLED`/`LEFT` ausgenommen | `personIds` / `members` | `LEFT` | `personIds` / `members` |
| Z9/Z10 genau `DELETED`/`LEFT` ausgenommen | `personIds` / `members` | `DELETED` | `personIds` / `members` |

Die Zeilen Z1 bis Z10 schließen jede Zelle der Matrix einzeln: Eine Mutation, die nur diesen einen Zustand der
Verantwortlichen anders behandelt, färbt den Fall an genau dieser Zeile rot.

- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-322](../done/slice-322-eigene-vorteile-ueber-gruppe-vorgesetzte-und-abteilung-belegen.md) liegt in
`done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Befehlsweg liest die Wirksamkeit der Verantwortung an
  einer anderen Stelle als `personIds` und `members`; dann braucht es den Fall im Durchstich, und der Plan bekommt den
  Aufbau mit einer Regel ohne Berechtigung.
- `in-progress` → `open` (blockiert): —

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Liefer-Punkt 1 ist belegt, jede Mutation aus §3 (M1 bis M4, Z1 bis Z10) ist rot, `make gates` ist grün, und die
Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der Fall im Verzeichnis hält die Zuordnung, nicht die Abweisung am Befehl; die Verknüpfung beider hält die
  Zusammensetzung mit den Fällen aus slice-322. Ändert ein späterer Slice den Weg von `members` zur Menge `P`, trägt
  der Fall sie nicht mehr. — **Ausgang:** *entfallen.* Den heutigen Weg von `personIds` und `members` bis zur
  Abweisung halten die Fälle aus slice-322 (Mutationen M6 und M7) zusammen mit dem Fall dieses Slice; einen
  geänderten Weg baut ein späterer Slice, und dessen neue tragende Stelle bekommt dort ihren Fall und ihre Mutation.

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

Die Closure-Notiz entsteht aus den Lauf- und Review-Belegen.

**Ergebnis.** `RecordIdentityDirectoryTest` hält die Zusage aus `SPEC-348` Nr. 5 je Zustand der Verantwortlichen:
`personIds(D)` liefert `P` und `members(P)` enthält `D` bei `SECURITY_HOLD`, `TEMPORARY_ABSENCE`, fälligem Austritt,
`DISABLED`/`LEFT` und `DELETED`, mit der Wirksamkeit nach `SPEC-338` Nr. 3 als Vorbedingung je Zeile. Jede der
Mutationen M1 bis M4 und Z1 bis Z10 macht den neuen Fall an der erwarteten Zeile rot. Hauptcode unverändert.

**Belege.** Code-Review: [Report](../../../reviews/2026-12-18-slice-370-code.md) in `c4d91a725`, konform, drei INFO.
Verifikation: [Bericht](../../../reviews/2026-12-18-slice-370-verifikation.md) in `99f6bdbda`, Liefer-Punkte 1 bis 3
erfüllt und selbst belegt (Mutationen V1 und V2, `make stempel-check`, `make umzugsbilanz`, `make spec-abdeckung`
bytegleich), drei INFO.

**DoD.** Die Liefer-Punkte 1 bis 3 stützen sich auf die Verifikation. `main` steht auf `aadcce765`, dem Vorfahr des
Zweigs; es gab nichts zu mergen, die Matrix aus `6bd41148f` ist nach dem letzten Stand von `main` erzeugt, und die
Verifikation fand keine Integrations- oder Generator-Einheit ohne gültigen Stempel
([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)). Doku-Update: entfällt, kein öffentlicher
Vertrag berührt. `make gates` lief auf dem Stand dieser Notiz; der Gate-Nachweis nennt ihn. Offen bleibt die Prüfung
der Paarungen durch die Wellen-Closure.

**E2E.** Der Diff gegen `main` ändert keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7: keine Datei unter
`referenzanwendung/`, nichts am Rahmen nach `SPEC-513` Anm. 6 Satz 3, keines der Skripte der E2E-Targets (Verifier
bestätigt). Die Closure fährt keines.

**Befunde mit Ausgang.**

- Code-Review F-1 (Grenze `lost` nennt slice-462, der nur die Rücknahme trägt): Wegfall nach `SPEC-338` Nr. 5 und das
  Lesen von `lost` in der Wirksamkeit trägt der neue
  [slice-553](../open/slice-553-wegfall-der-verantwortung-schreiben-und-in-der-wirksamkeit-lesen.md) in Ziel und DoD,
  die Rücknahme beim Benennen weiter [slice-462](../open/slice-462-identitaetsanlage-und-verantwortung-anbinden.md).
  Die Zeile in §3 nennt beide; das KDoc des Falls nennt slice-462 für die Rücknahme und bleibt.
- Code-Review F-2 (Unerreichbarkeit von `PLANNED` an `SPEC-338` Nr. 2 belegt): in §3 auf Nr. 4 und
  `RESPONSIBLE_INVALID` berichtigt.
- Code-Review F-3 (Aufrufer von `personIds`): in §3 um `AssignmentGate`, `AssignmentPeople` und `DesiredStateRecorder`
  ergänzt; die Schlussfolgerung bleibt.
- Verifikation F-1 (Kopf ohne `SPEC-338` Nr. 3): Kopf ergänzt.
- Verifikation F-2 (§5 „beide Mutationen“): §5 nennt M1 bis M4 und Z1 bis Z10.
- Verifikation F-3 (`dd9754aa0` nur auf dem Zweig): erledigt sich mit dem Fast-Forward-Merge nach `main`; ein Rebase
  vor dem Merge verlangt nach `AGENTS.md` §6 den Vorgänger auf `main` und die Dateien bis zum belegten Stand.

**Ausgang des Risikos aus §6:** *entfallen*, Begründung in §6.

**Lerneintrag.**

- *Wiederkehr, gezählt — Grenze mit Träger nur für einen Teil:* Der Plan nannte für die Grenze `lost` einen Träger,
  dessen Ziel und DoD nur die Rücknahme führen; für Wegfall und Lesen gab es keinen. Die Regel aus
  `.claude/commands/implement-slice.md` Schritt 24 („ein genannter Träger führt den konkreten übernommenen Satz im
  Ziel, in der DoD oder in seiner Roadmap-Zeile“) griff beim Planen der Grenze nicht, erst das Review fand es. Gezählt
  in `BEO-ALL/trigger-nennt-slice-der-ihn-nicht-traegt` (verkörpert); neuer Träger slice-553, keine neue Regel.
- *Plan gegen Bau, gezählt:* §5 zählte zwei Mutationen, §3 plant vierzehn (Verifikation F-2); der Kopf blieb hinter den
  Tags zurück (Verifikation F-1). Gezählt in `BEO-ALL/plan-abschnitte-nennen-eine-verlassene-ausgangsmenge` und
  `BEO-ALL/kopf-des-plans-hinter-diff-und-dod`, beide verkörpert.

**Beobachtungs-Register.** `evidence/slice-370.md` angelegt in:

- `BEO-ALL/trigger-nennt-slice-der-ihn-nicht-traegt` (Code-Review F-1), verkörpert;
- `BEO-ALL/rang-zeiger-traegt-aussage-nicht` (Code-Review F-2, Zeiger in einer Plan-Zelle), verkörpert;
- `BEO-ALL/abschliessende-liste-unvollstaendig` (Code-Review F-3), verkörpert;
- `BEO-ALL/kopf-des-plans-hinter-diff-und-dod` (Verifikation F-1), verkörpert;
- `BEO-ALL/plan-abschnitte-nennen-eine-verlassene-ausgangsmenge` (Verifikation F-2), verkörpert;
- `BEO-ALL/review-zitiert-stand-vor-dem-rebase` (Verifikation F-3, Beleg-Commit nur auf dem Zweig), verkörpert.

Es gibt keine neue Klasse, und kein Eintrag erreicht mit diesem Slice 3×; alle sechs stehen schon darüber.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice bleibt in den Tests von
`open-iam-identity`.

**Vorgelagert — offene Beobachtungen sichten:** Beim Start gegen `../observations/` zu sichten;
`BEO-ALL/tragende-stelle-ohne-fall` liegt der Herkunft nach nahe.

Alle berührten Sub-Areas GF.
