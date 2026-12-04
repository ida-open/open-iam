# Slice slice-169: Lücken von Tresor und Schlüsselsatz: Architect-Entscheid, danach Fälle

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute);
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung);
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) (Scope);
[ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md),
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-236` (Nr. 5 und Nr. 7 für `G-218-1` bis `G-218-3`) · `SPEC-441` · `SPEC-500` ·
`SPEC-440` Nr. 5 c) und `SPEC-443` Nr. 3 (`G-218-4`) · `SPEC-235` Nr. 4 (`G-218-4`)

**Verantwortlich:** —

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die vier Lücken, die `slice-165` benannt statt gebaut hat, und die vier Lücken von `slice-218`
(`G-218-1` bis `G-218-4`) stehen in der Spezifikation fest, und `PseudonymVault` und `PseudonymKeyProvider` in
`blf-api`, ihre Doubles und ihre Fälle (`VLT-CT`, `PKP-CT`), dazu `OCP-SC-17` bis `-19` am `ObjectCommandPort`
(Orakel, Teil-Vermerk, Erwartungsmengen im Katalog `ObjectPortDefect`) folgen ihr, soweit die Festlegung am Port
sichtbar ist:

- **G-165-1:** `eraseTenant` mit `limit` 0 oder negativ. `SPEC-236` Nr. 8 g) und `SPEC-441` Nr. 4 d) nennen den Rand
  nicht; bei `limit` 0 liefert ein Adapter 0, obwohl Einträge bestehen, und ein Aufruf in einer Schleife bis 0 endet
  nie.
- **G-165-3:** `insert` mit `refCount` 0 oder negativ. Nr. 2 entfernt Einträge bei 0, Nr. 8 c) legt den Eintrag „mit
  seinem `refCount`“ an.
- **G-165-4:** `activeKeyId` bei mehreren möglichen aktiven Schlüsseln desselben Zwecks. `SPEC-236` Nr. 3 sagt „genau
  ein Schlüssel“; die Wahl bestimmt die Aktivierung hinter dem Port.
- **G-165-5:** `get`, `find` und die Änderungen mit einem `AttributeContext`, dessen `tenantId` vom Mandanten des
  Aufrufs abweicht. Gelesen ist `SPEC-441` Nr. 2 g) (3) („Trägt ein Argument einer Operation selbst einen Mandanten
  …, ist er gleich dem `tenantId` des Aufrufs“): Der Wortlaut trifft `AttributeContext` (Argument mit `tenantId`), aber
  die Beispiele der Stelle sind `CommandKey`, `CommandRecord` und Datensätze, Nr. 2 g) (1) setzt die Geltung auf „jeden
  Speicher dieses Abschnitts und den `RecordStore`“, Nr. 1 führt `PseudonymVault` getrennt von „allen Ports dieses
  Abschnitts“, und `SPEC-236` Nr. 8 schweigt. Die Stelle entscheidet es nicht: Es bleibt eine Lücke und eine Frage an
  den Architect (gilt Nr. 2 g) für den Tresor — dann `ScopeViolation` —, oder legt `SPEC-236` für diesen Fall `null`
  fest).
- **G-218-1:** Welche Mutation braucht welchen Schlüsselzweck? `SPEC-236` Nr. 5 nennt „die Operation“, die Formen
  oder Suchschlüssel bildet; `SPEC-443` Nr. 3 braucht den `MAC`-Schlüssel für jeden genannten Wert, `SPEC-236` Nr. 7 a)
  den `VAULT`-Schlüssel nur für die Siegelung. Dass ein `DETERMINISTIC`-Wert ohne aktiven `VAULT`-Schlüssel gelingt,
  trägt `SPEC-236` Nr. 7 a) nahe (Tresor allein für Klartext im Tresor). Nur diese Hälfte ist offen: Die
  Wiederverwendung eines Tokens ohne aktiven `VAULT`-Schlüssel entscheidet `SPEC-236` Nr. 7 a) ausdrücklich (wer
  einen vorhandenen Eintrag wiederverwendet, fährt nur fort, wenn `activeKeyId(VAULT)` den Schlüssel der Zeile nennt,
  sonst `UNAVAILABLE`); sie ist ungeprüft, weil das Double keine Siegelzeile führt, und gehört dem Folge-Slice
  [`slice-220`](slice-220-weitere-ursachen-von-pseudonymization-unavailable-am-objectcommandport.md), nicht der Frage
  an den Architect. Vorschlagstext für `SPEC-236` Nr. 5: „Eine Mutation braucht die Schlüssel der Zwecke, die sie für
  ihre genannten pseudonymisierten Werte nutzt: den aktiven `MAC`-Schlüssel für jeden (`SPEC-443` Nr. 3, `SPEC-237`
  Nr. 3), den aktiven `VAULT`-Schlüssel allein für eine Siegelung (`TOKENIZED`, neuer Eintrag). Eine Mutation ohne
  genannten pseudonymisierten Wert ist von dieser Nummer nicht betroffen.“ Die Fälle `OCP-SC-17` bis `-19` behaupten
  davon die erste Hälfte (Lesart `L-218-1`, Verletzung `CMD_PSEUDO_BLOCKS_PLAIN_MUTATIONS`).
- **G-218-2:** Nennt der Provider einen Schlüssel mit `retiredAt` als aktiv, endet die Mutation nach `SPEC-236` Nr. 5
  nicht ausdrücklich mit `UNAVAILABLE`: Die Aufzählung nennt `revokedAt`, `compromisedFrom`, `destroyedAt` und zu kurze
  Länge, `SPEC-236` Nr. 3 sagt, ein Schlüssel mit `retiredAt` „bildet nichts Neues“. Vorschlagstext: „…, `retiredAt`,
  `revokedAt`, `compromisedFrom`, `destroyedAt` oder zu kurzer Länge als aktiv nennt“.
- **G-218-3:** Fehlt ein erfasster `VAULT`-Schlüssel in `keys`? `SPEC-236` Nr. 5 spricht von „einem Schlüssel“ ohne
  Zweck, die Operation bildet Formen und Suchschlüssel allein mit `MAC`-Schlüsseln. Vorschlagstext: „…, in `keys` ein
  `MAC`-Schlüssel fehlt …; ein fehlender `VAULT`-Schlüssel hält eine Mutation nur an, wenn sie einen Eintrag mit
  diesem `sealKeyId` öffnen müsste (`SPEC-236` Nr. 7 c))“.
- **G-218-4:** `SPEC-440` Nr. 5 c) legt die `commandId` vor Berechtigung (e), Version (g) und Schema (h); `SPEC-443`
  Nr. 3 bildet ihren Inhalt für jeden genannten pseudonymisierten Wert mit dem aktiven `MAC`-Schlüssel und nennt bei
  nicht nutzbarem Schlüssel `UNAVAILABLE`; `SPEC-235` Nr. 4 setzt die Pseudonymisierung hinter Berechtigung, Version
  und Schema. Bei fehlendem oder untauglichem `MAC`-Schlüssel ist die Reihenfolge damit nicht eindeutig; das Orakel
  von `OCP-SC-17` lässt für Zeilen des `MAC`-Schlüssels beide zu (`lenient`), für `VAULT`, Siegelungsgrenze und
  fehlenden Schlüssel gilt die Reihenfolge von `SPEC-235` Nr. 4. Vorschlagstext für `SPEC-440` Nr. 5 c): „Der Inhalt
  der `commandId` mit einem pseudonymisierten Wert wird erst nach Schritt h) gebildet; bei einer Wiederholung
  (Vergleich in c)) gilt `UNAVAILABLE` bei nicht nutzbarem Schlüssel schon dort.“ Entscheidet der Architect für die
  frühe Reihenfolge, wird das Orakel der `MAC`-Zeilen von `OCP-SC-17` strenger oder in die andere Richtung gezogen und
  `precedes` angepasst.

**Geprüft vor dem Schnitt, nicht doppelt getragen:** `slice-166` (Typen und Abweisungen der Driving Ports und der
Ablage), `slice-167` (Fälle zu drei Fehlercodes und zur `commandId`) und `slice-147` (Signaturstand) tragen keine der
vier Lücken; `slice-168` trägt Szenarien mit dem Kern. Mitgetragen wird die Hinnahme der Fälle `ISO-01`, `ISO-02` und
`ISO-06` für den Kontext mit fremdem `tenantId` (`expectNotFound`, Teil von G-165-5) und die von `ISO-03`, das für
ein Token nur in B unter A `addRef`, `release` und `reseal` mit `runCatching` aufruft und das Ergebnis nicht auswertet
(Verifikation V-4; die Form ist mit `SPEC-236` Nr. 8 d) und e) schon festgelegt, die Lücken-Liste von `slice-165`
nannte sie nicht).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Festlegung selbst — sie ist eine Änderung der Spezifikation und gehört dem Architect; dieser Slice ändert keine
  Stelle der Spezifikation und startet erst, wenn sie auf `main` liegt.
- Kennungen, Typen und Abweisungen von Rückführung, Läufen und Ablage — `slice-166`; eine eigene Familie von Ports mit
  eigener Festlegung.
- Fälle zu `NOT_INITIALIZED`, `IDENTITY_CONTEXT_MISSING`, `PSEUDONYMIZATION_UNAVAILABLE` und zur `commandId` —
  `slice-167`; ihre Festlegung steht schon auf `main`.
- Eine Wahl unter mehreren Schlüsseln, die die Festlegung hinter den Port legt (Aktivierung): ein Fall am Port wäre
  nicht herstellbar. Der Slice nennt sie dann in §7, statt einen Fall zuzusagen.
- Tresor und Schlüsselsatz im Persistenzadapter — `wave-003-persistenz`; hier Deklaration, Double und Fälle.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Signaturen und KDoc von `PseudonymVault` und `PseudonymKeyProvider` entsprechen der Festlegung zu G-165-1,
      G-165-3, G-165-4 und G-165-5; jede Form, die davon abweicht, ist nachgezogen, jede, die übereinstimmt, ist
      belegt (Kennung der Stelle im Bericht).
- [ ] `VLT-CT` und `PKP-CT` führen je Festlegung, die am Port sichtbar ist, einen Fall, grün gegen ein
      vertragskonformes Testdouble und rot gegen eines mit Verletzung (Katalog `PseudonymDefect`); `ISO-01`, `ISO-02`
      und `ISO-06` prüfen für den Kontext mit fremdem `tenantId` die festgelegte Form statt „kein Ergebnis oder
      Ausnahme“, und `ISO-03` prüft für `addRef`, `release` und `reseal` unter dem eigenen Mandanten die Form nach
      `SPEC-236` Nr. 8 d) und e) statt „jede Ausnahme“. Eine Festlegung, die der Architect hinter den Port legt,
      steht mit dieser Angabe in §7.
      Zu `G-218-1` bis `G-218-4` (Verfügbarkeit nach `SPEC-236` Nr. 5, Reihenfolge nach `SPEC-440` Nr. 5 c)) folgen
      Orakel und Teil-Vermerk von `OCP-SC-17` bis `-19` der Festlegung (`lenient` der `MAC`-Zeilen fällt oder bleibt);
      je Festlegung, die am Port sichtbar ist, ein Fall und ein Eintrag in `ObjectPortDefect`; eine Festlegung ohne
      Wirkung am Port steht mit dieser Angabe in §7.
- [ ] Doku-Update (`docs/user/eigenen-adapter-schreiben.md`), soweit die Festlegung die Form für Adapter-Autoren
      ändert.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-api/src/main` (`PseudonymVault.kt`, `PseudonymKeys.kt`) | update | Form von `eraseTenant`, `insert`, `activeKeyId` und der Aufrufe mit fremdem Kontext nach der Festlegung; KDoc |
| `blf/testing/blf-testing/src/main` (`PseudonymVaultContract.kt`, `PseudonymKeyContract.kt`) | update | Fälle zu `limit`, `refCount`, Wahl des aktiven Schlüssels (soweit am Port sichtbar); `ISO-01`, `-02`, `-03`, `-06` prüfen die festgelegte Form |
| `blf/testing/blf-testing/src/test` (`MemoryPseudonymVault.kt`, `MemoryKeyProviders.kt`, `PseudonymDefect.kt`, `PseudonymViolationTest.kt`) | update | Doubles folgen der Festlegung; Katalog `PseudonymDefect`: je Festlegung ein Einbau |
| `blf/testing/blf-testing` (`ObjectPseudonymScenarios`, `ObjectPortDefect`, `memory/MemoryObjectPseudonyms`) | update | Orakel, Teil-Vermerk und Verletzungen von `OCP-SC-17` bis `-19` nach der Festlegung zu `G-218-1` bis `G-218-4` |
| `docs/user/eigenen-adapter-schreiben.md` | update | öffentlicher Vertrag für Adapter-Autoren, soweit die Form sich ändert |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

Der Implementer ergänzt die Zeilen, sobald die Festlegung steht: Welche der vier Lücken eine Signatur ändert und welche
allein ein Verhalten festlegt, sagt erst sie.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Spezifikation auf `main` schließt die Lücken G-165-1, G-165-3, G-165-4,
G-165-5 und `G-218-1` bis `G-218-4` (Architect hat sie festgelegt oder als am Port nicht beobachtbar erklärt),
`slice-165` liegt in `done/`, und kein Slice,
der dieselbe Datei in `blf-api` ändert, liegt in `in-progress/`. Der Slice geht `slice-147` voraus: der
Signaturstand legt keine Form ab, die die Spezifikation noch nicht trägt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Festlegungen für Tresor und Schlüsselsatz wachsen
  auseinander; sie teilen sich dann in zwei Slices nach Port.
- `in-progress` → `open` (blockiert — Carveout?): Die Festlegung der Spezifikation wird vor dem Start wieder geändert
  oder ist nicht eindeutig.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Festlegung ändert die Signatur einer Operation, nachdem `slice-147` den Signaturstand abgelegt hat —
  **Ausgang:** bei Closure.
- Die Festlegung zu `G-218-4` zieht die Reihenfolge von `UNAVAILABLE` gegen Berechtigung, Version und Schema anders
  als das Orakel von `OCP-SC-17` und färbt bestehende Fälle von `slice-218` rot — **Ausgang:** bei Closure.
- Eine Sicherung hält im Code ohne Fall, der unter ihrem Bruch rot wird (`BEO-ALL/tragende-stelle-ohne-fall`) —
  **Ausgang:** bei Closure.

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
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen: `BEO-ALL/dod-sagt-ungebautes-zu` (verkörpert):
die DoD sagt nur zu, was die Festlegung trägt und am Port sichtbar ist; `BEO-ALL/tragende-stelle-ohne-fall`
(verkörpert): je Festlegung ein Fall mit Einbau im Katalog; `BEO-ALL/randwert-ohne-fall` (verkörpert): `limit` und
`refCount` sind Ränder und bekommen einen Fall, sobald sie festgelegt sind.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
