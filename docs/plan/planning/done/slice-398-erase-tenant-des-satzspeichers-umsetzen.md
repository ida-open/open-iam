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

**Berührte Spec-Stellen:** `SPEC-446` Nr. 3 i) (Sperren, Zyklus) · `SPEC-301` Nr. 5 b) · `SPEC-542` Anm. 10 Nr. 2.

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

**Zum Schnitt gehört** die Anpassung des Durchstich-Falls „jede Operation mit dem Mandanten B ist in TENANT von A
eine ScopeViolation ohne Kennung“ (`RecordstoreUndMandantensatzTest`): `eraseTenant` mit dem eigenen Mandanten
gelingt; der Fall löscht A, bis 0 zurückkommt, und B bleibt unverändert; die `ScopeViolation` für den fremden
Mandanten bleibt. Dafür deklariert die Modulressource `durchstich-record` die Tabellen des Falls
(`blf_durchstich_record_parent`, `blf_durchstich_record_child` mit Verweis).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Systemfälle der Persistenz — [slice-399](../in-progress/slice-399-systemfaelle-der-persistenz-umstellen.md).
- Kein Umbau des Testkits — ein Fall kommt allein für einen Satz der Satztabelle ohne Fall hinzu.
- Keine Prüfung, dass allein der Löschlauf `eraseTenant` ruft — Zusage an den Aufrufer im Core, nicht an den Adapter.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] `eraseTenant` nach `SPEC-446` Nr. 3 i): `PERS-CT-01`, `PERS-CT-10`, `PERS-CT-18` und `ISO-03` laufen grün in
      der Integration gegen `satztabellen`; `record-store` steht in `src/integration/ports` mit der Menge des
      Fake-Laufs.
- [x] Mutationsprobe: Je Zeile der Satztabelle unten macht eine Mutation des Hauptcodes einen dieser Fälle rot; §7
      nennt Mutation, Fall und Commit.
- [x] `make gates` grün; die Closure fährt die drei Durchstiche nach
      [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) (Hauptcode eines teilweise
      umgestellten Adapters) und belegt `make stempel-check`.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).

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
| `…/blf-persistence-postgresql/src/main/…/PostgresStores.kt` (`PostgresRecordStore`) | update | Nr. 3 i) |
| `…/blf-persistence-postgresql/src/main/…/RecordErasure.kt` | neu | Reihenfolge, Löschen je Aufruf |
| `…/blf-persistence-postgresql/src/main/…/PostgresSchema.kt` | update | deklarierte Tabellen an den Speicher |
| `…/blf-persistence-postgresql/src/test/…/RecordErasureTest.kt` | neu | Reihenfolge und Zyklus |
| `…/blf-persistence-postgresql/src/integration/…/PersistenzVertragsfaelleTest.kt` | update | Fälle `record-store` |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/ports` | update | `record-store` aufnehmen |
| `blf/testing/blf-testing/src/main/…/RecordStoreQueries.kt` | update | `PERS-CT-10`: `limit` gleich, unter |
| `harness/sensors/integration-test.md` | update | Inhalt der Einheit |
| `stempel/` | update | Stempel der Läufe |

**Bau:** Der Speicher mit Modulressourcen kennt die deklarierten Mandantentabellen (Präfix nicht
`blf_installation_`, Spalte `tenant_id`). Ihre Reihenfolge folgt den deklarierten Fremdschlüsseln unter ihnen: Eine
Tabelle steht nach allen, die auf sie verweisen, bei Gleichstand nach Namen. `eraseTenant` prüft den Geltungsraum,
löscht in dieser Reihenfolge je Tabelle höchstens den Rest von `limit` Zeilen mit der `tenant_id` des Aufrufs und
erreicht die nächste Tabelle erst, wenn die vorige für den Mandanten leer ist; es nennt die Summe. Damit bleibt
zwischen zwei Aufrufen kein verweisender Datensatz ohne Ziel (Risiko 2 in §6). Ein Verweis auf eine nicht deklarierte
Tabelle setzt keine Reihenfolge. Ein Zyklus unter den deklarierten Verweisen, auch auf die eigene Tabelle, lässt keine
Reihenfolge zu: Schon der Bau des Speichers scheitert mit einer Ausnahme ohne Fehlercode (`SPEC-446` Nr. 3 i), nach
h)); kein Modul deklariert heute einen Fremdschlüssel (Risiko 1 in §6). Der Speicher ohne Modulressourcen kennt keine
deklarierten Tabellen und wirft weiter `UnsupportedOperationException`. `limit` ist größer als 0 wie bei den
Nachbarspeichern. `eraseTenant` nimmt keine Schlüsselsperren; die Sperren des Löschlaufs nach `SPEC-301` Nr. 5 b) hält
der Aufrufer, und unter ihnen gilt die Reihenfolge (`SPEC-446` Nr. 3 i)).

**Stufe je Fall** ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 1): Die Vertragsfälle von
`record-store` sind Integration der Persistenz; `RecordErasureTest` ist Unit der Persistenz. Kein Fall kommt in den
Quellsatz `durchstich`.

**Matrix der Stände** (Satztabelle in §2, `SPEC-446` Nr. 3 i)):

| Satz | Stand | Erwartung | Fall |
|---|---|---|---|
| höchstens `limit` | Bestand über `limit` (15, 11, 7 bei 4) | höchstens 4 entfernt | `PERS-CT-10` |
| höchstens `limit` | Bestand gleich `limit` (ab 4 abwärts) | höchstens der Bestand | `PERS-CT-10` (ergänzt) |
| höchstens `limit` | Bestand unter `limit` (B: 3 bei 4) | B leer | `PERS-CT-10` (ergänzt) |
| des Mandanten | A gelöscht, B mit Daten | B unverändert, danach B gelöscht | `PERS-CT-10`, `ISO-03` |
| aus allen deklarierten Tabellen | zwei Tabellen mit Verweis | beide für A leer | `PERS-CT-10` |
| verweisende vor verwiesenen | Verweis `child` → `record` | kein `child` ohne Ziel | `PERS-CT-10`, `RecordErasureTest` |
| nennt ihre Zahl | 0, Teil, Rest | Zahl gleich entfernten | `PERS-CT-10`, `PERS-CT-01`, `ISO-03` |
| Zyklus | Verweis auf sich, über zwei Tabellen | Ausnahme beim Bau | `RecordErasureTest` |
| `limit` größer als 0 | 0, −1 | Ausnahme vor jedem Zugriff | `RecordErasureTest` |

Die Ergänzung von `PERS-CT-10` ändert keine Fallmenge: `limit` folgt dem Bestand (über 4 ist es 4, sonst der Bestand,
mindestens 1), und nach den Prüfungen an B löscht der Fall B mit `limit` 4. Die Fehlerarten des Fake-Laufs
(`ERASE_IGNORES_LIMIT`, `ERASE_COUNT_IS_LIMIT`, `RECORD_ERASE_*`) bleiben rot.

**Gelesen wurden:** `SPEC-446` Nr. 2 und `SPEC-301` Nr. 5 b) (im `RecordStore` Reihenfolge allein, wo ein Verweis
sie verlangt).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-397` liegt in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Umsetzung braucht eine Änderung an `RecordStore` oder einen Umbau des
  Testkits; ein Fall oder Stand für einen Satz der Satztabelle ohne Fall ist erlaubt (§1).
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
- Der Mandantenpfad des Speichers bedient auch nicht deklarierte Tabellen, `eraseTenant` leert allein die deklarierten:
  Mandantendaten anderer Module überdauern den Austritt (Durchstich an der Closure). Träger:
  [slice-400](../in-progress/slice-400-satzspeicher-bedient-nur-deklarierte-tabellen.md).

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

**Belege des Implementers** (Commit `951a08627`, Mutationen in einem Wegwerf-Arbeitsbaum dieses Commits, je eine
Mutation in `RecordErasure.kt`, gefahren mit `make integration-test-blf-persistence-postgresql`):

| Zeile der Satztabelle | Mutation | rote Fälle von `record-store` |
|---|---|---|
| höchstens `limit` | `LIMIT` gebunden an `Int.MAX_VALUE` | `PERS-CT-10` |
| des Mandanten | `WHERE tenant_id = ? OR TRUE` | `PERS-CT-10`, `PERS-CT-18`, `ISO-03` |
| aus allen deklarierten Tabellen | allein die erste Tabelle | `PERS-CT-01`, `PERS-CT-10`, `PERS-CT-18`, `ISO-03` |
| verweisende vor verwiesenen | Reihenfolge umgekehrt | `PERS-CT-10` |
| verweisende vor verwiesenen | Reihenfolge nach Namen statt Verweisen | `PERS-CT-10` |
| nennt ihre Zahl | Zahl `+ 1` | `PERS-CT-01`, `PERS-CT-10`, `ISO-03` |

- **Was hat funktioniert:** Die Reihenfolge nach Verweisen und das Löschen je Aufruf hielten `PERS-CT-10`; jede
  Mutation der Satztabelle schlug an (Tabelle oben). F-2 und F-3 schlossen mit Unit-Fällen in `RecordErasureTest`.
- **Was ging anders als geplant:** Die Closure lief zweimal rot zurück an den Implementer. Auf `edf119368` erwartete
  `RecordstoreUndMandantensatzTest` noch die `UnsupportedOperationException` von `eraseTenant` (`make durchstich`
  Exit 2, 422 Fälle, 1 rot); angepasst in `98c14e586`. Auf `2f8c0d71a` blieb der Datensatz von A stehen (Exit 2,
  422 Fälle, 1 rot): Der Speicher des Durchstichs kannte `parent` und `child` nicht als deklarierte Tabellen;
  `470bab4cf` deklariert sie in der Modulressource `durchstich-record`. Der Zyklus-Ausgang ging nicht an den
  Architect; die Lesart steht in `SPEC-446` Nr. 3 i) (V-1).
- **Doku-Update:** KDoc von `PostgresRecordStore` und `RecordErasure` (Sperren beim Aufrufer); `SPEC-446` Nr. 3 i)
  mit Zeile in der Historie; `harness/sensors/integration-test.md`.
- **Review:** [Review](../../../reviews/2026-12-12-slice-398-review.md). F-1 (MEDIUM, Kommentar sagt mehr als der
  Code) behoben; F-2 bis F-4 (LOW) behoben; F-5 (INFO, Reichweite an die Verdrahtung gebunden) mit Träger
  [slice-399](../in-progress/slice-399-systemfaelle-der-persistenz-umstellen.md); F-6 (INFO) behoben; F-7 (INFO, Commit
  auf dem Zweig) erledigt, weil ohne Rebase gemergt wird.
- **Verifikation:** [Verifikation](../../../reviews/2026-12-12-slice-398-verifikation.md), bestanden; V-1 und V-2
  (LOW) ohne Auflage. Der Mutationsbeleg `951a08627` liegt unverändert im Zweig und mit dem Merge auf `main`.
- **Belege mit Commit:** `main` (`42a02a413`) liegt im Zweig, der Merge meldete „bereits aktuell“. Auf `f796d589b`
  liefen `make gates` (Exit 0, `make stempel-check` grün, keine Einheit ohne gültigen Stempel) und nach
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) nacheinander
  `make durchstich` (Exit 0, 422 Fälle, 619 s), `make durchstich-keycloak` (Exit 0, 13 Fälle, 62 s),
  `make durchstich-ganzer-weg` (Exit 0, 1 Fall, 54 s) und `make integration-test` (Exit 0, 4 Einheiten PASS,
  `integration-blf-persistence-postgresql-jdk21` als Stichprobe mit 12 Fällen gefahren, drei übernommen, 75 s).
  Danach ändern die Commits des Zweigs allein `docs/`.
- **Befund Verdrahtung mit Träger:** Ein `PostgresRecordStore` bedient Tabellen, die seine Module nicht deklarieren;
  `eraseTenant` erreicht sie nicht, und Daten eines Mandanten überdauern seinen Austritt
  ([LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), sicherheitsrelevant).
  Träger: [slice-400](../in-progress/slice-400-satzspeicher-bedient-nur-deklarierte-tabellen.md).
- **Risiken aus §6:**
  - Zyklische Verweise: **behoben** — ein Zyklus, auch auf die eigene Tabelle, scheitert mit Ausnahme beim Bau des
    Speichers; belegt in `RecordErasureTest`.
  - Verweisende Datensätze ohne Ziel: **entfallen** — eine Tabelle kommt erst an die Reihe, wenn die vorige für den
    Mandanten leer ist; belegt durch `PERS-CT-10` und die Mutationen der Reihenfolge.
- **Lerneintrag (geschärfte Regel, Review):** Ein Durchstich-Fall, der den alten Zustand lehrt (hier die Ausnahme
  von `eraseTenant`), gehört in den Schnitt des Slice, der den Zustand ändert; §3 schloss den Quellsatz `durchstich`
  aus, und erst die Closure fand ihn. Ein neuer Löschpfad über deklarierte Tabellen deckt Speicher auf, die mehr
  bedienen, als sie deklarieren; der Plan prüft, welche Tabellen die Speicher tatsächlich bedienen (slice-400).
- **Beobachtungs-Register:** Evidenz `slice-398` zu `BEO-ALL/kommentar-beschreibt-nicht-den-code`
  ([Eintrag](../observations/BEO-ALL/kommentar-beschreibt-nicht-den-code/observation.md), F-1). Keine neue Beobachtung.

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
