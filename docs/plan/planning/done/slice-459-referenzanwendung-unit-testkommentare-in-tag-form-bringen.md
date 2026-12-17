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

**Verantwortlich:** Codex · Zweig: `slice-459`.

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
bei dem Fall, der die jeweilige Festlegung belegt. §3 hält den Bestand nach dem veröffentlichten Slice 352 fest.
Neue und geänderte Fälle in Slice 353 erhalten ihre Tags im selben Modul-Slice gemäß Welle §5.

**Übernimmt:** Den Unit-Teil aus
[slice-431](../done/slice-431-e2e-faelle-zu-prozessen-broker-pseudonymen-und-keycloak-taggen.md)
mit denselben Dateien und Zuordnungsgrenzen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Zuordnung der E2E-Fälle im Quellsatz `src/durchstich` trägt Slice 431. Beide Quellsätze haben eigene
  Start-Trigger.
- Neue Tests, geänderte Assertions und neue Zuordnungen für Fälle ohne Kennung gehören zu den Modul-Slices 351 bis
  353 oder in einen eigenen Nachweisplan. Hier werden vorhandene zutreffende Kennungen im Kommentar umgeformt.
- Die sechs Hilfsdateien aus §3 tragen die Testaufbauten. Ihre Zuordnung steht im Inventar.
- Die Stufen, die Ergebnislogik der Matrix und der strenge Modus bleiben außerhalb des Kommentarschnitts. Die
  Teststufen stehen in [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md). Die Aufnahme der Ergebnisse aus
  Integration und E2E trägt
  [slice-432](../done/slice-432-ergebnis-der-integrations-und-e2e-faelle-in-die-matrix-aufnehmen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Tags: Jede verbliebene Kennung im Kommentar der Unit-Fälle aus §3 steht als `@spec`, soweit der zugeordnete Fall
      die Festlegung prüft. §7 nennt je Datei die Fälle ohne Kennung und die Abweichungen zwischen Kommentar und Orakel.
- [x] Matrix: `make spec-abdeckung` endet mit Exit 0 ohne Formbefund. Die nach dem letzten Merge von `main` erzeugte
      Matrix liegt als Commit vor.
- [x] Läufe: `make gates` ist grün. `make stempel-check` belegt am Stand der Verifikation gültige Integrations- und
      Generatorstempel. Bei einem ungültigen Stempel fährt der Implementer `make integration-test` und committet
      die erzeugten Stempel. Bei einem Auslöser fährt die Closure die bestehenden E2E-Targets nach `SPEC-542`
      Anm. 10 Nr. 1 je einmal nacheinander auf dem Stand, der nach `main` geht. §7 nennt je Target Exit 0 und Commit.
      `make coverage-check` bestätigt die veröffentlichte Untergrenze der Referenzanwendung von 35 %.
- [x] Review und Verifikation aus getrennten Rollenkontexten sind in `docs/reviews/` dokumentiert.
      Der Rollenwechsel folgt dem Minimal Agent Workflow (`AGENTS.md` §6, Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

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

Der ursprüngliche Planstand enthält neun Dateien mit insgesamt 64 Fallannotationen und fünf Hilfsdateien.
Die veröffentlichte Lieferbasis nach Slice 352 ist `a910a8728`. Auf diesem Stand erfasst der Startabgleich
23 Dateien mit 109 lokalen Fallannotationen aus `@Test`, `@TestFactory`, `@ParameterizedTest` und `@RepeatedTest`.
17 Dateien tragen Fälle, sechs weitere liefern Testaufbauten. 55 Zeilen tragen bereits `@spec`. Die Zuordnung
aus dem Ursprung gilt für die in der Tabelle bezeichneten Kommentar-Kennungen, soweit das Orakel sie trägt.

| Datei | Fälle | `@spec`-Zeilen | Kennungen im Kommentar ohne Tag | Zuordnung |
|---|---:|---:|---|---|
| `AuditKopplungCoreTest.kt` | 3 | 0 | — | Fälle ohne Kommentarzuordnung |
| `BasiskompositionTest.kt` | 27 | 10 | — | Vorhandene Tags sind der Ausgangsbestand |
| `BetreibergebundenesZielTest.kt` | 7 | 8 | — | Vorhandene Tags sind der Ausgangsbestand |
| `DateiSecretProviderTest.kt` | 16 | 0 | SPEC-187 | `SPEC-187` Nr. 13 je beobachteter Teilzusage |
| `DdlFixtureCoreTest.kt` | 10 | 0 | SPEC-542 | Bezug im Kopplungskommentar |
| `DurchstichAltformTest.kt` | 4 | 0 | — | Fälle ohne Kommentarzuordnung |
| `FreigabeTest.kt` | 4 | 5 | — | Vorhandene Tags sind der Ausgangsbestand |
| `ListenobjektTestTypes.kt` | 0 | 0 | — | Hilfsdatei ohne Fall |
| `PolicyDatenTestTypes.kt` | 0 | 0 | — | Hilfsdatei ohne Fall |
| `PolicyLesesichtTest.kt` | 4 | 2 | — | Vorhandene Tags sind der Ausgangsbestand |
| `PrincipalpaarKopplungTest.kt` | 1 | 0 | — | Fälle ohne Kommentarzuordnung |
| `ProvisionierungsauftragKopplungTest.kt` | 2 | 0 | — | Fälle ohne Kommentarzuordnung |
| `RealmRechteKopplungTest.kt` | 1 | 0 | SPEC-212 | Bezug im Kopplungskommentar |
| `ReferenceBrokerReceptionTest.kt` | 2 | 3 | — | Vorhandene Tags sind der Ausgangsbestand |
| `RegistryStoreTestTypes.kt` | 0 | 0 | — | Hilfsdatei ohne Fall |
| `SchemaAbleitungTestTypes.kt` | 0 | 0 | — | Hilfsdatei ohne Fall |
| `TestZertifikate.kt` | 0 | 0 | — | Hilfsdatei ohne Fall |
| `TypartefakteTest.kt` | 8 | 0 | SPEC-076 SPEC-253 | `SPEC-253` je Fall, `SPEC-076` als Begründung des Testorts |
| `AuditVerificationCompositionTest.kt` | 5 | 6 | — | Vorhandene Tags sind der Ausgangsbestand |
| `BlfModelCompositionTest.kt` | 4 | 5 | — | Vorhandene Tags sind der Ausgangsbestand |
| `CompositionReadProbe.kt` | 0 | 0 | SPEC-301 | Hilfsdatei ohne Fall |
| `IdentityArchiveStartupTest.kt` | 5 | 7 | — | Vorhandene Tags sind der Ausgangsbestand |
| `IdentityReadAuthorizationTest.kt` | 6 | 9 | — | Vorhandene Tags sind der Ausgangsbestand |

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
[slice-352](../done/slice-352-ziele-freigabe-und-modellkomposition-der-referenzanwendung-abdecken.md) liegt auf `main`
in `done/`. Der Startabgleich hält in §3 den verbliebenen Bestand und die veröffentlichte Untergrenze fest.
`make spec-abdeckung` liegt auf `main`. Slice 353 befindet sich in Planung. Der Anspruch prüft die tatsächlichen
Unit- und Kompositionspfade gegen die laufenden Slices, in Welle 004 insbesondere 073, 279, 315 und 316.
Die Closure fährt die E2E-Targets auf dem freien Docker-Slot.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Startabgleich zeigt zusätzliche Sachgruppen mit einer
  eigenen Zuordnungsentscheidung, die kein vorhandener Kommentar trägt. Der Planner verankert sie im passenden
  Nachweisplan.
- `in-progress` → `open` (blockiert): Ein laufender Slice ändert gleichzeitig die betroffenen Unit-Dateien oder
  die Referenzkomposition. Der Start wartet auf dessen Closure.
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
- Der veröffentlichte Bestand nach Slice 352 enthält bereits zugeordnete und noch offene Kommentare. §3 misst den
  Stand vor der Umstellung und ordnet vorhandene Tags dem jeweiligen Modul-Slice zu.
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

**Implementer-Befund.** In `DateiSecretProviderTest` und `TypartefakteTest` sind 23 vorhandene Fälle
mit ihrer tragenden Spec-Kennung versehen. Nur KDoc änderte sich. Die Bestandsmessung hielt 109
Fallannotationen in 23 Dateien. Nach der Umformung tragen 65 Fälle einen oder mehrere Tags. Die
55 bereits vorhandenen Tagzeilen und die Fallkörper bleiben erhalten.

Die Tests des Dateiproviders belegen das beobachtete Dateiformat, Abweisungen, Meldungen, die
referenzbezogene Pfadwahl und das erneute Lesen nach Dateitausch. Die konkrete Byteobergrenze
bleibt eine technische Probe. Der direkte Portaufruf ohne Pfad belegt den Fehler beim Auflösen.
Die Vorprüfung der Basiskomposition hat ihren eigenen Fall `eine Referenz ohne angebundenen Provider
endet den Bau mit PORT_NOT_CONFIGURED vor der Datenhaltung`. Der Gerätedateifall ordnet allein
die beobachtete Diagnose der Spec zu. Der Typfall prüft Deklarationsmarkierungen in der Registratur.
Die Abhängigkeitsbeziehung in `SPEC-076` d) begründet den Testort und wird durch `make architecture-check`
geprüft.

| Datei | Fälle ohne Tag auf eine Festlegung |
|---|---|
| `AuditKopplungCoreTest.kt` | Alle drei Kopplungsfälle zu Audit-Entwürfen und Signaturvektoren |
| `BasiskompositionTest.kt` | Die ersten 19 Fälle bis einschließlich „Provisionierungstyp verlangt den Wächter vor der ersten Datenbankverbindung“ |
| `BetreibergebundenesZielTest.kt` | „Datenhaltungsfehler der Bindungsabfrage erreicht den Aufrufer vor jedem Connector-Auftrag“ |
| `DateiSecretProviderTest.kt` | „eine Datei mit genau MAX_BYTES wird gelesen, eine mit einem Byte mehr nicht“ |
| `DdlFixtureCoreTest.kt` | Alle zehn Snapshot-, Schema- und Kopplungsfälle. Der Spec-Bezug benennt den Pflichtvergleich im Adapterprojekt. |
| `DurchstichAltformTest.kt` | Alle vier Fälle zu Altformabschnitten und Ressourcenkopien |
| `PolicyLesesichtTest.kt` | „Die begrenzte Objektsicht meldet den fehlenden Relationsport“ und „Die feste Zuteilung erhält eine leere Aufrufsicht im Mandanten“ |
| `PrincipalpaarKopplungTest.kt` | „die Felder des Testtyps gleichen denen des Moduls“ |
| `ProvisionierungsauftragKopplungTest.kt` | Beide Kopplungsfälle zum offenen und zum geprüften Auftrag |
| `RealmRechteKopplungTest.kt` | „der Service-Account traegt in beiden Realm-Dateien dieselben Rollen und Gruppen“. Der Spec-Bezug benennt die Pflichteinrichtung am laufenden Connector. |

Die übrigen fallführenden Dateien aus §3 haben Tags für jeden vorhandenen Fall. Die sechs Hilfsdateien
haben keine Fallannotation.

**Technischer Stand.** `8ccab5715` enthält den finalen Kommentar-Diff und die daraus erzeugte Matrix. Der
Unit-Lauf meldet je 16 Dateiprovider- und acht Typfälle auf JDK 21 und 25. Alle 24 Fälle je JDK bestanden,
einschließlich des an eine vorhandene Gerätedatei gebundenen Falls. Die Messung hält 422/1.187 Zeilen (35,5 %)
bei Untergrenze 35 %. Die Klassendaten und Abdeckungsproben der Referenzmessdatei blieben gleich.

Die Matrix meldet 2.329 Fälle mit Kennung, 506 Festlegungen ohne Nachweis und 0 Formbefunde. Ihre neuen
Zuordnungen betreffen `SPEC-187` (15 Unit-Fälle) und `SPEC-253` (acht weitere Unit-Fälle). Der vollständige
Gate-Lauf endete mit Exit 0 um 09:59:39. `make stempel-check` bestätigte die bestehenden Integrations-
und Generatorbelege, darunter drei Integrationseinheiten und zwei DDL-Generatoren.
Der Gate-Lauf meldet 558 bestandene Vertragsfälle.

**Serielle E2E am Lieferstand.** Beide Ziele liefen nach dem Abgleich mit `main` (`6af075040`) auf dem
sauberen Commit `8ccab5715`. `make e2e-embedded` lief von 10:00:12 bis 10:04:44 mit Exit 0.
`make keycloak-e2e-embedded` lief von 10:04:44 bis 10:07:03 mit Exit 0.
Die JUnit-Berichte enthalten 172 PostgreSQL-Durchstichfälle, 12 Keycloak-Fälle und
1 systemübergreifenden Fall. Die drei Laufbelege nennen je denselben Commit und Artefakt-Digest.

**Unabhängige Prüfung.** [Review](../../../reviews/2026-12-16-slice-459-abschluss-review.md) und
[Verifikation](../../../reviews/2026-12-16-slice-459-abschluss-verifikation.md) belegen die Grenzen der
Fallzuordnung und das technische DoD-Urteil. Die Rollen berücksichtigten die drei im Review präzisierten
Dateifehlerbeschreibungen. Der Slice berührt die Nachweiszuordnung bestehender Fälle.

**Risikoausgänge.** Der Kommentarumfang war bei den benannten Dateifehlern und beim bedingten Gerätezweig
zu präzisieren. Die fallgenauen Kennungen entsprechen den tatsächlich beobachteten Zusagen. Das
Bestandsrisiko ist durch Startinventar und Fallbilanz aufgelöst. Die E2E-Pflicht ist durch die seriellen
Laufbelege auf dem festen Stand erfüllt.

**Steering-Loop.** Änderte der übernommene Kommentar die Reichweite der Aussage, hielt der neue Fallkommentar
konkreten Aufbau, Ergebnis und Bedingung fest. Die Matrix kann daraus die geprüfte Spec-Kennung führen. Die
Abweichungen sind im Review und in der Fallbilanz belegt.
Der [Registerbeleg](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/evidence/slice-459.md)
verankert die Nachschau für diesen Vorgang.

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
