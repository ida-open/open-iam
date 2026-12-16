# Slice slice-459: Unit-Testkommentare der Referenzanwendung in Tag-Form bringen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Nr. 1 und 5) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) (Nr. 4) ·
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) ·
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) (Closure-Läufe).

**Berührte Spec-Stellen:** `SPEC-545` Anm. 12 (Tag-Form) · `SPEC-187` Nr. 13 und `SPEC-253` Nr. 7, 8, 10 und 12 d)
(Fallzuordnung) · `SPEC-542` Anm. 10 Nr. 1, 6 und 7 (Closure).

**Verantwortlich:** —

**Autor:** Codex (Planner, Unit-Teil aus Slice 431). **Datum:** 2026-12-14.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die verbliebenen Kennungen in den Kommentaren der Unit-Fälle der Referenzanwendung stehen als `@spec`
bei dem Fall, der die jeweilige Festlegung belegt. §3 misst neun Testdateien mit 64 Fällen am Planstand. Der
Startabgleich bestimmt den Rest nach der Closure der Modul-Slices.

**Übernimmt:** Den Unit-Teil aus
[slice-431](../done/slice-431-e2e-faelle-zu-prozessen-broker-pseudonymen-und-keycloak-taggen.md)
mit denselben Dateien und Zuordnungsgrenzen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Zuordnung der E2E-Fälle im Quellsatz `src/durchstich` trägt Slice 431. Beide Quellsätze haben eigene
  Start-Trigger.
- Neue Tests, geänderte Assertions und neue Zuordnungen für Fälle ohne Kennung gehören zu den Modul-Slices 351 bis
  353 oder in einen eigenen Nachweisplan. Hier werden vorhandene zutreffende Kennungen im Kommentar umgeformt.
- Die fünf Hilfsdateien aus §3 haben keinen Fall als Tag-Ziel. Ihre Zuordnung wird nur inventarisiert.
- Die Stufen, die Ergebnislogik der Matrix und der strenge Modus bleiben außerhalb des Kommentarschnitts. Die
  Teststufen stehen in [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md). Die Aufnahme der Ergebnisse aus
  Integration und E2E trägt
  [slice-432](../in-progress/slice-432-ergebnis-der-integrations-und-e2e-faelle-in-die-matrix-aufnehmen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Tags: Jede verbliebene Kennung im Kommentar der Unit-Fälle aus §3 steht als `@spec`, soweit der zugeordnete Fall
      die Festlegung prüft. §7 nennt je Datei die Fälle ohne Kennung und die Abweichungen zwischen Kommentar und Orakel.
- [ ] Matrix: `make spec-abdeckung` endet mit Exit 0 ohne Formbefund. Die nach dem letzten Merge von `main` erzeugte
      Matrix liegt als Commit vor.
- [ ] Läufe: `make gates` ist grün. `make stempel-check` belegt am Stand der Verifikation gültige Integrations- und
      Generatorstempel. Bei einem ungültigen Stempel fährt der Implementer `make integration-test` und committet
      die erzeugten Stempel. Bei einem Auslöser fährt die Closure die bestehenden E2E-Targets nach `SPEC-542`
      Anm. 10 Nr. 1 je einmal nacheinander auf dem Stand, der nach `main` geht. §7 nennt je Target Exit 0 und Commit.
- [ ] Review und Verifikation aus getrennten Rollenkontexten sind in `docs/reviews/` dokumentiert.
      Der Rollenwechsel folgt dem Minimal Agent Workflow (`AGENTS.md` §6, Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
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
| Fallführende Dateien aus der Tabelle unter `referenzanwendung/src/test/` | update | Vorhandene Kennungen in Tag-Form nach Nr. 1 und 5 der ADR, ausschließlich KDoc und Kommentare im Testquelltext |
| `docs/developer/spec-abdeckung.md` | update | Matrix mit `make spec-abdeckung` auf dem gemeinsamen Stand neu erzeugen |
| `stempel/` | update | Stempel der Einheiten, deren Eingang sich mit den Kommentaren ändert (`AGENTS.md` §3.8) |

**Bestand am gepushten Planstand `fccc7f678`:** Die Dateiliste umfasst 14 Dateien.

```bash
git ls-files -- 'referenzanwendung/src/test/**/*.kt' 'referenzanwendung/src/test/**/*.java'
```

Eine Zählung mit
`rg -c '^\s*@(Test|TestFactory|ParameterizedTest|RepeatedTest)\b'` je Datei ergibt neun Testdateien mit 64 Fällen.
Vier Dateien mit insgesamt 35 Fällen enthalten Kennungen im Kommentar, fünf Dateien mit insgesamt 29 Fällen
enthalten keine. Fünf Hilfsdateien tragen keinen Fall, keine Datei trägt ein `@spec`. Die Kennungen der Tabelle
stammen aus der Kommentar-Inventur vor den Modul-Slices 351 bis 353. Der Startabgleich nach Slice 353 misst
Dateien, Fälle, vorhandene Tags und verbliebene Kommentar-Kennungen neu und schreibt Abweichungen in §1 bis §3 fort.
Die vier Zuordnungen unten gelten für die am Planstand gelesenen Orakel.

| Datei | Fälle | `@spec`-Zeilen | Kennungen im Kommentar | erwartete Festlegungen |
|---|---|---|---|---|
| `AuditKopplungCoreTest.kt` | 3 | 0 | — | am Start zu messen |
| `BasiskompositionTest.kt` | 19 | 0 | — | am Start zu messen |
| `DateiSecretProviderTest.kt` | 16 | 0 | SPEC-187 | Nr. 13 a) bis d) je beobachteter Teilzusage |
| `DdlFixtureCoreTest.kt` | 10 | 0 | SPEC-542 | Bezug im Kopplungskommentar |
| `DurchstichAltformTest.kt` | 4 | 0 | — | am Start zu messen |
| `ListenobjektTestTypes.kt` | 0 | — | — | kein Fall, kein Tag-Ziel |
| `PolicyDatenTestTypes.kt` | 0 | — | — | kein Fall, kein Tag-Ziel |
| `PrincipalpaarKopplungTest.kt` | 1 | 0 | — | am Start zu messen |
| `ProvisionierungsauftragKopplungTest.kt` | 2 | 0 | — | am Start zu messen |
| `RealmRechteKopplungTest.kt` | 1 | 0 | SPEC-212 | Bezug im Kopplungskommentar |
| `RegistryStoreTestTypes.kt` | 0 | — | — | kein Fall, kein Tag-Ziel |
| `SchemaAbleitungTestTypes.kt` | 0 | — | — | kein Fall, kein Tag-Ziel |
| `TestZertifikate.kt` | 0 | — | — | kein Fall, kein Tag-Ziel |
| `TypartefakteTest.kt` | 8 | 0 | SPEC-076 SPEC-253 | SPEC-253 je Fall, SPEC-076 als Begründung des Testorts |

Ein Klassentag gilt für alle Fälle. Aus den vorhandenen Kommentaren folgen diese Zuordnungsgrenzen nach
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 e) und Nr. 5:

- `DateiSecretProviderTest` belegt in `SPEC-187` Nr. 13 a) das Format der vier Arten und den äußeren Leerraum,
  in b) die Abweisung der gezeigten Dateifehler und in c) Referenz und Pfad im Fehlertext. Der Dateiinhalt bleibt
  aus dem Fehlertext ausgespart. Der Dateitausch belegt Nr. 13 d) am
  nächsten `resolve`. Der direkte `resolve` ohne Pfad belegt den Portausgang.
  Die Initialisierung mit `PORT_NOT_CONFIGURED` braucht ihren eigenen Aufruf. Die konkrete Byteobergrenze
  der Implementierung ist keine Zusage dieser Spec-Stelle.
- `DdlFixtureCoreTest` vergleicht Snapshots ohne Versionshash, ausgewählte neutrale Schemata und Modulkopien
  mit dem Core. Den Pflichtvergleich aus `SPEC-542` Anm. 10 Nr. 8 a) führt `DdlFixtureTest` im Adapterprojekt.
  Der Vergleich in der Referenzanwendung belegt die Kopplung und behält den Bezug im Kommentar.
- `RealmRechteKopplungTest` vergleicht die Rollen und Gruppen zweier Realm-Dateien. `KeycloakIntegrationTest`
  prüft die Menge der `realm-management`-Rollen aus der Pflichteinrichtung nach `SPEC-212` am laufenden Keycloak.
- `TypartefakteTest` belegt aus `SPEC-253` die registrierte Typmenge (Nr. 7), Erweiterungen (Nr. 8),
  deklarierte Attribute und Relationen (Nr. 10) sowie die gelesenen Markierungen (Nr. 10 d) und Nr. 12 d)).
  `SPEC-076` d) begründet den Testort. Die Kanten der Typmodule prüft `make architecture-check`.

Jede Änderung unter `referenzanwendung/` löst die E2E-Läufe aus (`SPEC-542` Anm. 10 Nr. 7). Am Planstand
bestehen `make e2e-embedded` und `make keycloak-e2e-embedded`. Die Closure gleicht die vorhandenen Targets
mit `make help` ab und fährt sie nach dem letzten Merge von `main` in den Zweig je einmal nacheinander auf dem
Stand, der nach `main` geht. Dabei hält sie den Docker-Slot frei von E2E-Läufen anderer Slices
([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)). Ändert sich nach dem Lauf
bis zum Merge eine Datei außerhalb der Ausnahme nach `SPEC-542` Anm. 10 Nr. 6 b), fährt die Closure alle
E2E-Targets erneut. Die Unit-Fälle in `src/test/` liefern den Kommentarschnitt. Die E2E-Zuordnung trägt Slice 431.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-353](../open/slice-353-versionswechsel-und-auditpruefung-der-referenzanwendung-abdecken.md)
liegt in `done/` und ist auf `main` gemergt. Der Startabgleich hält in §3 den verbliebenen Bestand nach den Modul-Slices
fest. `make spec-abdeckung` liegt auf `main`. Kein Slice in `in-progress/` ändert die Testdateien oder die
Komposition der Referenzanwendung in großem Umfang. Die Closure fährt die E2E-Targets auf dem freien Docker-Slot.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Startabgleich zeigt zusätzliche Sachgruppen mit einer
  eigenen Zuordnungsentscheidung, die kein vorhandener Kommentar trägt. Der Planner verankert sie im passenden
  Nachweisplan.
- `in-progress` → `open` (blockiert): Ein laufender Slice ändert gleichzeitig die betroffenen Unit-Dateien, die
  Referenzkomposition oder hält den E2E-Lauf für seine Closure. Der Start wartet auf dessen Closure.
- Zurück an den Implementer: Ein rotes E2E-Target hält den Merge nach
  [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b) auf.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die verbliebenen tragenden Kommentar-Kennungen stehen mit geprüftem Tag in den Unit-Fällen. Die Matrix liegt als
Commit vor, `make gates` ist grün, und die bestehenden E2E-Targets laufen auf dem Closure-Stand mit Exit 0.
§7 trägt die Laufbelege, den unabhängigen Review und die Lerneinträge.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein vorhandener Kommentar kann mehr behaupten, als der Test belegt. Das Review liest die Assertion gegen den
  Wortlaut der Festlegung. §7 nennt die Kennung und den beobachteten Teil, falls der Kommentar zu weit reicht.
- Nach Slice 353 kann die Restmenge kleiner sein. §3 misst den Stand vor der Umstellung und ordnet bereits getaggte
  Fälle dem jeweiligen Modul-Slice zu.
- Auch der Kommentar-Diff unter `referenzanwendung/src/test` braucht vor dem Merge einen vollständigen, seriellen
  E2E-Lauf. Die Closure prüft den Stand nach dem letzten Merge von `main` und nennt je Target Exit und Commit.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`). Der Slice berührt
Unit-Testkommentare der Referenzanwendung, die Matrix und davon abhängige Stempel.

**Vorgelagert — offene Beobachtungen sichten:** Am 2026-12-14 gesichtet. Für
`BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet` enthält §2 die Neuerzeugung nach dem letzten Merge von `main`.
Das verkörperte `BEO-ALL/test-belegt-nicht-was-sein-name-sagt` gilt auch bei bestehenden Kommentaren, siehe §6.

Alle berührten Sub-Areas GF.
