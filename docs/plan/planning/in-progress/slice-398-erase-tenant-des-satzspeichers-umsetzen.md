# Slice slice-398: eraseTenant des Satzspeichers umsetzen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-012-teststufen](../wave-012-teststufen.md).

**Bezug:** [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) (Nr. 1 b)) ·
[ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md).

**Berührte Spec-Stellen:** `SPEC-446` Nr. 3 i) · `SPEC-301` Nr. 5 b) · `SPEC-542` Anm. 10 Nr. 2.

**Verantwortlich:** Claude (Zweig `slice-398`).

**Autor:** Claude (Planner). **Datum:** 2026-12-12.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `PostgresRecordStore.eraseTenant` setzt `SPEC-446` Nr. 3 i) um; die Vertragsfälle von `record-store`
laufen grün in der Integration der Persistenz gegen das Paar `satztabellen`, und `record-store` steht in `ports`.

**Übernimmt** aus
[slice-397](../done/slice-397-systemfaelle-der-postgresql-persistenz-auf-die-integrationsstufe-umstellen.md)
den Befund `record-store` (§3 dort): `eraseTenant` wirft `UnsupportedOperationException`; `PERS-CT-01`, `PERS-CT-10`,
`PERS-CT-18` und `ISO-03` scheitern.

**Sicherheitsrelevant:** `eraseTenant` ist Teil des Austritts eines Mandanten
([LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)). Bleiben
Datensätze stehen, überdauern Daten des Mandanten seinen Austritt; trifft das Löschen einen anderen Mandanten, bricht
die Trennung. Beides prüft der Slice mit Fall und Mutation (Satztabelle in §2); das Review führt ihn mit
Sicherheitsbezug.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Systemfälle der Persistenz — [slice-399](../open/slice-399-systemfaelle-der-persistenz-umstellen.md).
- Kein Umbau des Testkits — ein Fall kommt allein für einen Satz der Satztabelle ohne Fall hinzu.
- Keine Prüfung, dass allein der Löschlauf `eraseTenant` ruft — Zusage an den Aufrufer im Core, nicht an den Adapter.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `eraseTenant` nach `SPEC-446` Nr. 3 i): `PERS-CT-01`, `PERS-CT-10`, `PERS-CT-18` und `ISO-03` laufen grün in
      der Integration gegen `satztabellen`; `record-store` steht in `src/integration/ports` mit der Menge des
      Fake-Laufs.
- [ ] Mutationsprobe: Je Zeile der Satztabelle unten macht eine Mutation des Hauptcodes einen dieser Fälle rot; §7
      nennt Mutation, Fall und Commit.
- [ ] `make gates` grün; die Closure fährt die drei Durchstiche nach
      [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) (Hauptcode eines teilweise
      umgestellten Adapters) und belegt `make stempel-check`.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).

**Zustandsraum und Satztabelle** (`SPEC-446` Nr. 3 i)):

| Satz | Stände | Ausgang |
|---|---|---|
| höchstens `limit` Datensätze | Bestand unter, gleich, über `limit` | Fall `PERS-CT-10` oder neu; Mutation: `limit` ignoriert |
| des Mandanten | A mit Daten, B mit Daten | Fall `PERS-CT-10` („B unverändert“); Mutation: ohne Filter |
| aus allen deklarierten Tabellen | eine, mehrere Tabellen | Fall `PERS-CT-10`; Mutation: erste Tabelle allein |
| verweisende vor verwiesenen | Verweis zwischen Tabellen | Fall `PERS-CT-10`; Mutation: Reihenfolge umgekehrt |
| nennt ihre Zahl | 0, Teil, Rest | Fall `PERS-CT-10` oder neu; Mutation: Zahl `+ 1` |
| ruft allein der Löschlauf | — | Ausnahme: Zusage an den Aufrufer (§1) |

`PERS-CT-01`, `PERS-CT-18` und `ISO-03` scheitern heute an der Ausnahme; nach der Korrektur belegen sie, was ihre
Zeile zusagt, für `eraseTenant` den Geltungsraum, soweit `PERS-CT-18` ihn nennt.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/adapters/driven/blf-persistence-postgresql/src/main/…/PostgresRecordStore.kt` | update | `eraseTenant` nach Nr. 3 i) |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/ports` | update | `record-store` aufnehmen |
| `harness/sensors/integration-test.md` | update | Inhalt der Einheit |
| `stempel/` | update | Stempel der Läufe |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-397` liegt in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Umsetzung braucht eine Änderung an `RecordStore` oder am Testkit.
- `in-progress` → `open` (blockiert): Die deklarierten Verweise bilden einen Zyklus, für den Nr. 3 i) keine
  Reihenfolge setzt; die Spec-Lücke geht an den Architect.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD erfüllt, `make gates` auf `main` grün, Stempel der Persistenz gültig, Closure-Notiz mit Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Zyklische Verweise zwischen deklarierten Tabellen lassen keine Reihenfolge zu.
- Ein Löschen über `limit` in Schritten lässt verweisende Datensätze ohne Ziel zurück, wenn die Grenze zwischen zwei
  Tabellen fällt.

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

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Eine Sub-Area (`*`, Kürzel `ALL`).

**Vorgelagert — offene Beobachtungen sichten:** beim Start.

Alle berührten Sub-Areas GF.
