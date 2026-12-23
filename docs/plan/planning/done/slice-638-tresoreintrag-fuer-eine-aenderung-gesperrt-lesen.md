# Slice slice-638: Tresoreintrag für eine Änderung gesperrt lesen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität) ·
[ADR-0152](../../adr/0152-gebundener-tresoreintrag-bei-mutationen.md)

**Berührte Spec-Stellen:** `SPEC-236` Nr. 8 b), i) und j) · `SPEC-441` Nr. 2 c) · `SPEC-500` (`VLT-CT-01` bis
`VLT-CT-07`) · `SPEC-256` — gelesen, nicht geändert.

**Verantwortlich:** Claude (Implementer), Zweig slice-638.

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Wer einen Tresoreintrag ändern will, liest ihn mit `getForUpdate` gesperrt und vollständig. Kein anderer
Vorgang ändert ihn dann bis zum Ende der Transaktion. Der Port und seine beiden Adapter, PostgreSQL und Speicher,
halten das nach demselben Vertragsfall ein.

**Herkunft:** Aus [slice-317](../in-progress/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md)
herausgelöst, damit es und [slice-280](../open/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md) die Lesung
benutzen
können, ohne aufeinander zu warten.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Aufruf aus dem Schreiber der Objekte, kein `CONFLICT` bei verschwundenem Eintrag und keine gemeinsame Bildung
  der AAD — das trägt [slice-317](../in-progress/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md).
- Kein Aufruf aus dem Lauf `REKEY_VAULT` —
  [slice-280](../open/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md).
- Keine Änderung an `find` und `get`: Ihr Vertrag bleibt nach `SPEC-236` Nr. 8 j) der einer reinen Lesung.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Port und Adapter:** `getForUpdate` liefert an beiden Adaptern den vollständigen aktuellen Eintrag oder `null`
      und sperrt ihn bis zum Ende der Transaktion; `addRef`, `release` und `reseal` warten auf dieselbe Sperre.
- [x] **Vertrag:** `VLT-CT-07` läuft gegen Speicher und PostgreSQL; `VLT-CT-01` bis `VLT-CT-06` bleiben grün.

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/PseudonymVault.kt` | update | neue Operation |
| `blf/adapters/driven/blf-persistence-postgresql/src/main/resources/META-INF/open-iam/postgresql-vault.sql`, `PostgresPseudonymVault.kt` | update | Funktion mit Zeilensperre, Ausführungsrecht wie die bestehenden Funktionen |
| `PostgresPseudonymVaultTest.kt`, `PersistenzVertragsfaelleTest.kt`, `PostgresPseudonymVaultIntegrationTest.kt` | update | Vertragslauf mit V1 bis V7, Zelle V8, Geltungsraum vor dem Funktionsaufruf |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/PseudonymVaultContract.kt`, `PseudonymVaultBinding.kt`, `PseudonymContracts.kt` | update, neu | `VLT-CT-07` mit endlicher Wartefrist in eigener Datei (`SPEC-180`); `getForUpdate` in den Aufrufen von `ISO-03` |
| `blf/testing/blf-testing/src/testFixtures/kotlin/io/github/pt9912/openiam/blf/testing/memory/MemoryPseudonymVault.kt`, `MemoryDatabase.kt`, `PseudonymDefect.kt`, `PseudonymViolationTest.kt` | update | Sperre im Speicher, erneute Sperre des ausschließlichen Halters vor Wartenden, gezielte Verletzungen je Zelle |
| `EngineObjectWriterTest.kt`, `ObjectDeletionCleanupTest.kt`, `ObjectWriteBackTest.kt`, `PseudonymEqualityFormsTest.kt` | update | weitere Umsetzungen des Ports in Tests |
| `docs/user/eigenen-adapter-schreiben.md` | update | Vertrag der neuen Operation für eigene Adapter |
| `PostgresPseudonymVaultDurchstichTest.kt` (Referenzanwendung) | update | Zelle V8 mit der Rolle der Laufzeit |
| `tools/repo/ports/signaturstand.txt` | erzeugt | `make port-signaturen-schreiben` |
| `docs/developer/spec-abdeckung.md`, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Größe:** 17 Kotlin-Dateien, davon 5 mit wenigen Zeilen. **Gemeinsame Dateien:** `signaturstand.txt`, Sensor-
Beschreibungen und Stempel mit
[slice-582](../done/slice-582-neuberechnung-mit-unbekannten-urhebern-gegen-jede-identitaet-pruefen.md); Port
und Adapter mit [slice-317](../in-progress/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md), das danach
darauf aufsetzt.

**Nebeneinander mit [slice-630](../in-progress/slice-630-gleichheitsformen-je-wert-speichern-und-entfernen.md):**
möglich.
Dieser
Slice ändert kein abgeleitetes Schema und kein DDL-Paar; die Funktion steht in `postgresql-vault.sql`. Gemeinsam sind
`PersistenzVertragsfaelleTest.kt`, Matrix, Sensor-Beschreibungen und Stempel; wer als Zweiter nach `main` geht, erzeugt
sie nach dem Merge neu. Dieser Slice geht zuerst, weil
[slice-317](../in-progress/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md) auf ihn wartet.

**Matrix nach Klassen** (C ist `make contract-test` gegen den Speicher, I `make
integration-test-blf-persistence-postgresql`):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| V1 | Eintrag vorhanden | vollständig: alle Suchschlüssel, Siegelung, Referenzzahl | C, I | ein Suchschlüssel oder die Referenzzahl fehlt |
| V2 | Eintrag unbekannt | `null`, keine Sperre, kein Fehler | C, I | Ausnahme oder Platzhalter |
| V3 | anderer Mandant im Kontext; Eintrag nur im anderen Mandanten; falsche Transaktion | Abweisung wie bei `get`; `null`; Abweisung | C, I | Prüfung des Geltungsraums entfällt |
| V4 | erste Transaktion liest gesperrt und ändert Referenzzahl und Siegelung oder entfernt den Eintrag, zweite liest gesperrt; Commit | zweite wartet bis zum Ende der ersten und liefert den neuen Stand innerhalb der Frist, nach Entfernen `null` | C, I | Lesung ohne Sperre; Stand vor dem Warten wird geliefert |
| V5 | V4 mit Abbruch der ersten | zweite liefert den vorherigen Stand | C, I | geschriebener Stand entweicht der Transaktion |
| V6 | gesperrt gelesen, daneben je `addRef`, `release`, `reseal`, `eraseTenant` | jede wartet bis zum Transaktionsende und setzt auf dem dann geltenden Stand auf | C, I | andere Zeile oder schwächere Sperre |
| V7 | gesperrt gelesen, daneben `find` und `get` | beide antworten ohne Warten | C, I | Lesung nimmt dieselbe Sperre |
| V8 | Rolle der Laufzeit | darf die Funktion ausführen und die Tabelle weiterhin nicht selbst lesen | I, E2E | Recht fehlt; Recht an der Tabelle statt an der Funktion |

Die Zellen V1 bis V7 prüft `VLT-CT-07` (`PseudonymVaultBinding`) gegen beide Adapter. V6 läuft auch gegen den Speicher,
weil `SPEC-236` Nr. 8 j) Satz 3 jede Umsetzung bindet und `VLT-CT-07` nach Nr. 8 i) die Bindung nach j) prüft.

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-236` Nr. 8 j) Satz 1: prüft b), sperrt ausschließlich bis zum Ende der Transaktion, liefert den vollständigen Stand | V1, V3, V4, V5 |
| j) Satz 2: `null` für einen unbekannten Eintrag | V2 |
| j) Satz 3: ändernde und entfernende Operationen nutzen dieselbe Sperre | V6 |
| j) Satz 4: Vertrag von `find` und `get` bleibt | V7 |
| j) Satz 5 bis 11: Mutation bindet nach der Siegelschlüsselzeile, stützt sich auf den gebundenen Stand, `CONFLICT`, gemeinsamer Commit | Ausnahme: Aufrufer, [slice-317](../in-progress/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md) |
| j) Satz 12: `REKEY_VAULT` | Ausnahme: [slice-280](../open/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md) |
| j) Satz 13: Tresor-Varianten von `ISO-01`, `ISO-02`, `ISO-03` und `ISO-06` prüfen b) mit abweichendem Kontext | V3; `ISO-03` ruft dafür `getForUpdate` auf |
| j) Satz 14: Auswahl der aktiven Schlüssel ist keine Operation des Ports | Abgrenzung, kein Fall |
| `VLT-CT-07`, Ablauf und Orakel | V1 bis V5 |
| [ADR-0152](../../adr/0152-gebundener-tresoreintrag-bei-mutationen.md), Fitness Function, Zeile 1 (`VLT-CT-07` auf beiden Adaptern, `VLT-CT-01` bis `-06` bleiben) | V1 bis V5 in C und I |
| [ADR-0152](../../adr/0152-gebundener-tresoreintrag-bei-mutationen.md), Fitness Function, Zeile 2 (Produkt-Durchstich, gemeinsame Commit- und Rollback-Folgen; im Lauf der Gruppenfortschritt) | Ausnahme: [slice-317](../in-progress/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md); Lauf [slice-280](../open/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md) |
| [ADR-0152](../../adr/0152-gebundener-tresoreintrag-bei-mutationen.md), Fitness Function, Zeile 3 (Signaturen, Matrix, Gates) | `make gates`, `make spec-abdeckung` |
| DoD Port und Adapter / Vertrag | V1, V2, V4 bis V8 / V1 bis V5 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-582](../done/slice-582-neuberechnung-mit-unbekannten-urhebern-gegen-jede-identitaet-pruefen.md) liegt
in `done/`. Es ändert dieselben Textstände und Sensor-Beschreibungen.
[slice-317](../in-progress/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md) und
[slice-280](../open/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md) folgen diesem Slice.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Der Fall `MemoryObjectVault.kt` geht in den Aufrufer
  [slice-317](../in-progress/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md).
- `in-progress` → `open` (blockiert): Die Sperre lässt sich nicht nehmen, ohne der Rolle der Laufzeit ein Recht an
  der Tabelle zu geben; der Architect entscheidet.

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

- Eine bestehende Einrichtung des Tresors kennt die neue Funktion nicht. Vor dem Bau geprüft: `PostgresVaultSetup.sql`
  legt das Schema `blf_vault` einmalig an und hat keinen Weg, eine Funktion nachzutragen. Dieser Slice braucht kein
  Upgrade: Es gibt kein Release, jede Testumgebung richtet den Tresor neu ein, und die Funktion hat hier keinen
  Aufrufer. Mit dem ersten Aufrufer
  ([slice-317](../in-progress/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md)) braucht ein
  Entwicklungsbestand die Funktion — **Ausgang:** weiter offen. Träger ist
  [slice-317](../in-progress/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md),
  Zellen L8 und L9: ein wiederholbarer Nachtrag, den der Betreiber mit seiner DDL-Rolle ausführt.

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

**Closure, 2026-12-23.**

- **Was hat funktioniert:** `getForUpdate` liest einen Tresoreintrag vollständig und sperrt ihn bis zum Ende der
  Transaktion. Eine zweite gebundene Lesung, `addRef`, `release`, `reseal` und `eraseTenant` warten darauf; `find` und
  `get` antworten weiter. Speicher und PostgreSQL bestehen denselben Vertragsfall `VLT-CT-07`. Die Laufzeitrolle
  braucht dafür kein Recht an den Tabellen.
- **Was ging anders als geplant:** Der Speicher brauchte zusätzlich eine Änderung an `MemoryDatabase.kt`: Wer eine
  Zeile ausschließlich hält, sperrt sie erneut, ohne sich hinter Wartende zu stellen, wie in PostgreSQL. Das Review
  fand, dass ein wartendes `get` den Fall schon im Aufbau rot machte statt an seiner Prüfung (F-1); die Prüfung der
  Lesungen läuft jetzt zuerst. Der Nachtrag für einen bestehenden Tresor fehlte im Plan von slice-317 (F-2) und steht
  jetzt dort.
- **Berichte:** [Code-Review](../../../reviews/2026-12-23-slice-638-review.md) mit Fix-Nachweis;
  [Verifikation](../../../reviews/2026-12-23-slice-638-verifikation.md): 0 HIGH, 0 MEDIUM, 2 LOW, beide mit der
  Closure behoben. V-1: Die Satztabelle zählte die Sätze von `SPEC-236` Nr. 8 j) falsch und ließ zwei aus. V-2: Der
  Plan von slice-317 mit L8 und L9 lag nur auf dessen Zweig; er kommt mit diesem Slice auf den Hauptzweig.
- **Mutationen:** am Speicher 14 neue gezielte Verletzungen, alle an `VLT-CT-07` rot. An PostgreSQL 19 Mutationen vor
  dem Review und eine zu F-1 danach, in E2E drei zu V8; alle rot. Die Verifikation
  ergänzte zu V6 an PostgreSQL eine Mutation, bei der `addRef` und `release` warten, aber auf dem Stand von vor dem
  Warten rechnen; genau `VLT-CT-07` wird rot. `FOR NO KEY UPDATE` statt `FOR UPDATE` ist
  gleichwertig (Probe P-2 im Review).
- **Läufe an der Closure**, nach dem Einarbeiten von `main`:

  | Target | Commit | Exit |
  |---|---|---|
  | `make contract-test` | `923368fbb` | 0 |
  | `make integration-test` | `923368fbb` | 0 |
  | `make e2e-embedded` | `923368fbb` | 0 |
  | `make keycloak-e2e-embedded` | `21ef1678c` | 0 |
  | `make spec-abdeckung` | `21ef1678c` | 0 |
  | `make stempel-check` | `21ef1678c` | 0 |
  | `make gates` | `21ef1678c` | 0 |

  Auslöser der E2E-Läufe ist `PostgresPseudonymVaultDurchstichTest.kt` (`SPEC-542` Anm. 10 Nr. 7). Zwischen
  `923368fbb` und `21ef1678c` ändern sich allein Dateien unter `docs/`, `spec/` und `stempel/`; sie lösen nach Nr. 6
  dort keinen neuen Lauf aus.
- **Lerneintrag, neuer Sensor:** `VLT-CT-07` macht jeden Adapter des Tresors rot, der den gebundenen Eintrag nicht
  sperrt, den Stand von vor dem Warten liefert oder `find` und `get` warten lässt. Für die beiden Lesungen hält ein
  eigener Fall fest, dass der Bruch an der gemeinten Prüfung auffällt.
  liegt in `harness/sensors/contract-test.md` §Vertrag · seit slice-638
- **Beobachtungs-Register:** neu
  [Rot an anderer Stelle](../observations/BEO-ALL/fall-rot-an-anderer-stelle/evidence/slice-638.md);
  Belege zu
  [Benannt statt gebaut ohne Träger](../observations/BEO-ALL/benannt-statt-gebaut-ohne-traeger/evidence/slice-638.md),
  [Kommentar gegen Code](../observations/BEO-ALL/kommentar-beschreibt-nicht-den-code/evidence/slice-638.md),
  [Double und Adapter](../observations/BEO-ALL/double-und-adapter-weichen-an-randform-ab/evidence/slice-638.md) und
  [Datei-Tabelle des Plans](../observations/BEO-ALL/plan-tabelle-neben-dem-code/evidence/slice-638.md).
- **Finding-Klassen ohne eigene Beobachtung:** F-5 (Lauf an der Closure offen) ist mit `make integration-test` und der
  neu erzeugten Matrix erledigt. V-1 (Satztabelle weicht vom Wortlaut der Spezifikation ab) ist in §3 berichtigt.
- **Folge-Slices:** slice-317 (Aufruf im Objektschreiber, Nachtrag am bestehenden Tresor), slice-280 (Aufruf im Lauf
  `REKEY_VAULT`).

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert den Port in `blf-api`,
die Persistenz und das Testkit.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/double-und-adapter-weichen-an-randform-ab` und
`BEO-ALL/fake-eines-ports-ohne-vertragslauf`.

Alle berührten Sub-Areas GF.
