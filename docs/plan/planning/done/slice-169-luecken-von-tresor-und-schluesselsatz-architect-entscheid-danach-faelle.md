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
`SPEC-440` Nr. 5 c) und j), `SPEC-443` Nr. 3 und 4 sowie `SPEC-235` Nr. 4 (`G-218-4`) · `SPEC-304` Nr. 1

**Verantwortlich:** Codex (Zweig `slice-169`)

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

- **G-165-1 und G-165-3:** `eraseTenant` und `insert` weisen 0 und negative Werte in `limit` beziehungsweise
  `refCount` mit `IllegalArgumentException` vor Zugriff ab (`SPEC-236` Nr. 8 c) und g)). `VLT-CT-06` prüft
  beide Grenzen je Operation und kontrolliert den unveränderten Tresorbestand.
- **G-165-4:** Eine lokale Verwahrung meldet bei widersprüchlich als aktiv bestimmten Schlüsseln eine Ausnahme.
  In sich konsistente Sichten verschiedener Instanzen bleiben zulässig (`SPEC-236` Nr. 3 d) und 8 h)).
  Die Aktivierung hinter dem Port hat im bestehenden Fixture keinen eigenen Eingabepfad. `PKP-CT-05` hält die
  beobachtbare Ausnahme bei fehlendem aktiven Schlüssel. §7 erfasst die Grenze der widersprüchlichen Aktivierung.
- **G-165-5:** Scope, Aufrufmandant und Mandant im `AttributeContext` folgen `SPEC-236` Nr. 8 b).
  `ISO-01`, `ISO-02` und `ISO-06` prüfen `get` und `find` mit passenden und widersprüchlichen Aufrufen.
  `ISO-03` prüft den Widerspruch bei `insert`, `addRef`, `release` und `reseal` und kontrolliert den Bestand.
  Eine passende Anfrage nach einem unbekannten Eintrag behält die Form nach Nr. 8 b), d) und e).
- **G-218-1 und G-218-3:** Bei neuen Mutationen zählt der tatsächlich benötigte Schlüsselzweck
  (`SPEC-236` Nr. 5 und 7). `OCP-SC-17` und `OCP-SC-19` unterscheiden fehlenden oder unbrauchbaren
  `MAC`-Bestand von einem fehlenden `VAULT`-Schlüssel außerhalb des Siegelpfads. `OCP-SC-18` belegt die
  Siegelungsgrenze. Die Siegelzeile und Token-Wiederverwendung trägt
  [Slice 225](../in-progress/slice-225-weitere-ursachen-von-pseudonymization-unavailable-am-objectcommandport.md).
- **G-218-2:** `OCP-SC-17` prüft die widersprüchliche Sicht mit als aktiv genanntem Schlüssel und `retiredAt`.
  Die Lesbarkeit eines ruhenden Schlüssels bleibt Gegenkontrolle (`SPEC-236` Nr. 3 und 5).
- **G-218-4:** Neue Befehle erreichen den MAC ihres Befehlsinhalts nach Berechtigung, Version und Schema.
  Die Wiederholung prüft in Schritt c) mit der Schlüsselkennung der Aufzeichnung (`SPEC-440` Nr. 5,
  `SPEC-443` Nr. 3 und 4). Die Gegenproben in `OCP-SC-17` halten den neuen Aufruf mit konkurrierenden Fehlern
  fest. Die Wiederholung mit vernichtetem Schlüssel trägt `slice-225`.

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

- [x] Signaturen und KDoc von `PseudonymVault` und `PseudonymKeyProvider` entsprechen der Festlegung zu G-165-1,
      G-165-3, G-165-4 und G-165-5; jede Form, die davon abweicht, ist nachgezogen, jede, die übereinstimmt, ist
      belegt (Kennung der Stelle im Bericht).
- [x] `VLT-CT` und `PKP-CT` führen je Festlegung, die am Port sichtbar ist, einen Fall, grün gegen ein
      vertragskonformes Testdouble und rot gegen eines mit Verletzung (Katalog `PseudonymDefect`); `ISO-01`, `ISO-02`
      und `ISO-06` prüfen für den Kontext mit fremdem `tenantId` die festgelegte Form statt „kein Ergebnis oder
      Ausnahme“, und `ISO-03` prüft für `addRef`, `release` und `reseal` unter dem eigenen Mandanten die Form nach
      `SPEC-236` Nr. 8 d) und e) statt „jede Ausnahme“. Eine Festlegung, die der Architect hinter den Port legt,
      steht mit dieser Angabe in §7.
      Zu `G-218-1` bis `G-218-4` (Verfügbarkeit nach `SPEC-236` Nr. 5, Reihenfolge nach `SPEC-440` Nr. 5 c)) folgen
      Orakel und Teil-Vermerk von `OCP-SC-17` bis `-19` der Festlegung. Jeder sichtbare Fehler hat einen Fall und
      eine Gegenprobe in `ObjectPortDefect`. Eine Festlegung ohne
      Wirkung am Port steht mit dieser Angabe in §7.
- [x] Doku-Update (`docs/user/eigenen-adapter-schreiben.md`), soweit die Festlegung die Form für Adapter-Autoren
      ändert.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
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
| `blf/testing/blf-testing/src/test` (`MemoryPseudonymVault.kt`, `MemoryKeyProviders.kt`, `PseudonymDefect.kt`, `PseudonymViolationTest.kt`) | update | Tresorvalidierung, lesbare ruhende Schlüssel und Gegenproben |
| `blf/testing/blf-testing` (`ObjectPseudonymScenarios`, `ObjectPortDefect`, `memory/MemoryObjectPseudonyms`) | update | Orakel, Teil-Vermerk und Verletzungen von `OCP-SC-17` bis `-19` nach der Festlegung zu `G-218-1` bis `G-218-4` |
| `harness/README.md`, `docs/user/eigenen-adapter-schreiben.md` | update | Vertrag der Ports und Sensorbindung der geschärften Fälle |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

Die bestehenden Aufrufsignaturen tragen die Fälle. `VLT-CT-06` prüft `0`, `-1` und `1` für `refCount`
und `limit` mit passenden Mandanten. Gegenproben nehmen die 0 und die negative Eingabe je Operation an oder
weisen die 1 ab. `ISO-01`, `ISO-02` und `ISO-06` trennen `ScopeViolation` mit abweichendem Kontext von `null`
bei einer passenden Suche. `ISO-03` prüft beide Geltungsräume, abweichenden Kontext und Aufrufmandant, sowie
die unbekannten Einträge mit passenden Mandanten. Eine Gegenprobe umgeht die Kontextprüfung des Tresors.
`PKP-CT-05` prüft die Lesbarkeit ruhender Schlüssel. Die Einrichtung mehrerer zugleich als aktiv bestimmter
Schlüssel ist kein öffentlicher Aufbau des Testkits.

`OCP-SC-17` liefert aktive, ruhende und widersprüchlich als aktiv bezeichnete Schlüssel in getrennten
Provider-Sichten. Die Fälle prüfen die Priorität von Berechtigung, Version, Schema und Relationsziel beim
neuen Aufruf. Vorgezogene Schlüsselprüfung, Annahme eines ruhenden aktiven Schlüssels und ein Schlüsselzwang
bei Fortführung oder Entfernung sind gesonderte Gegenproben. `OCP-SC-19` prüft den fehlenden früheren
`VAULT`-Schlüssel bei beiden Attributarten und hält den jeweils benötigten aktiven Schlüssel bereit.
`OCP-SC-18` behält die Prüfung an der Siegelungsgrenze. Die Siegelzeile, Wiederverwendung oder der
Inhaltsvergleich bei einer Wiederholung tragen die Folgeszenarien von `slice-225`.

Gelesen wurden `SPEC-235` Nr. 4 und 7, `SPEC-236` Nr. 3 bis 8, `SPEC-237` Nr. 4,
`SPEC-304` Nr. 1, `SPEC-441` Nr. 2 g), `SPEC-440` Nr. 5 und `SPEC-443` Nr. 3 bis 5.
Der Repo-Lauf prüft Dokumentation, Architektur und SOLID. `make gates` fährt die Testmatrix mit den vorhandenen
Fallkennungen und dem genauen Mutationskatalog. Die produktive Persistenz und die weiteren Ausfallpfade folgen §1.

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

- Die Festlegung ändert die Signatur einer Operation nach dem ersten Textstand — **Ausgang:** entfallen.
  Der Port behält seine Aufrufsignaturen, der Textstand entsteht in `slice-147`.
- Vorrangprüfung und Wiederholung vermischen ihre Gegenproben — **Ausgang:** entfallen. `OCP-SC-17` prüft
  ausdrücklich neue Aufrufe. `slice-225` führt die erneute Aufzeichnungsauswertung mit vernichtetem Schlüssel.
- Schlüsselwahl ohne Gegenprobe — **Ausgang:** eingetreten und behoben. `PKP-CT-05` unterscheidet den Schlüssel
  unter und an der Mindestlänge. Die widersprüchliche lokale Festlegung bleibt an der vorhandenen Fixture-Grenze.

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

- **Was hat funktioniert:** Die Vertragsfälle unterscheiden Scope-Verletzung von ungültigen Zahlen und zeigen
  den kleinsten positiven Wert. Ruhende Schlüssel bleiben im jeweils vereinbarten Lesepfad nutzbar. Neue Befehle
  prüfen ihren Inhalt erst nach Berechtigung, Version, Schema und den übrigen aufgesetzten Vorbedingungen.
- **Was ging anders als geplant:** Der Review fand die fehlende Mindestlängengrenze der aktiven Schlüsselwahl.
  Das Orakel beobachtet den vorhandenen Mandanten mit ruhendem Vorgänger und unterscheidet 127 von 128 Bit.
  Der Probelauf zeigte zusätzlich bei vier alten Objekt-Mutanten den Fall `OCP-SC-17`. Die Nachschau bestätigt
  diese vier Änderungen am Katalog und die Fehlerklassifizierung für die Mindestlängenprobe.
- **Nachweis:** `make gates` endete auf `3b4c6ea7` mit Exit 0. Die drei Durchstiche waren auf `90e7fc3c` grün.
  Bis zum Gate-Stand änderte sich nur die Erwartungsmenge in `ObjectPortViolationTest.kt`.
  [Erstreview](../../../reviews/2026-12-08-slice-169-code-review.md) ·
  [Letzte Nachschau](../../../reviews/2026-12-08-slice-169-code-review-r5.md) ·
  [Verifikation](../../../reviews/2026-12-08-slice-169-verifikation.md).
- **Steering-Loop-Eintrag:** Die Schlüsselwahl benötigt einen erreichbaren Bestand mit genau einem Kandidaten
  unter der Schwelle und eine anschließende erfolgreiche Kontrolle mit zulässiger Länge.
- **Beobachtungs-Register:** Neuer Beleg in `BEO-ALL/pflichtfall-widerspricht-der-zusage`.
- **Folge-Slices:** `slice-225` belegt Siegelzeile, ausgefallenen Provider oder Tresor, Token-Wiederverwendung
  und die Wiederholung mit vernichtetem MAC-Schlüssel. Die produktive Verwahrung und der Tresoradapter folgen
  in `wave-003-persistenz`. Der kontrollierte produktive Lauf in `wave-004-kern` prüft die verbleibende Grenze
  der widersprüchlichen Aktivierung einer Verwahrung.
- **Risiken aus §6:** Die Fälle prüfen die gesetzten beobachtbaren Zustände. Für den VAULT-Pfad bleibt die
  getrennte Gegenprobe im Aufbau mit Siegelzeile bei `slice-225`.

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
(verkörpert): je Festlegung ein Fall mit Einbau im Katalog. `BEO-ALL/randwert-ohne-fall` (verkörpert) trägt die
Prüfungen für `limit` und `refCount` unterhalb und auf der Grenze.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

- **Konventionen-Dichte:** Öffentliche Port-KDoc, Fallkennungen und Sensorbindung folgen den bestehenden Konventionen.
- **Phase-Reife:** Port-Signaturen und Runner stehen. Der Slice schärft Verhalten und Belege in der Port-Welle.
- **Evidenz-/Diskrepanz-Risiko:** Fehlerart, Datenhaltung und konkurrierende Rechte-, Versions- oder Schemafehler
  sind je Eingabepfad auseinanderzuhalten. Die Gegenproben prüfen die erwarteten Fallmengen.
- **Reconciliation-Aufwand:** Es gibt keinen produktiven Adapter in diesem Slice. Das Testkit hält die beobachtbare
  Port-Sicht, die übrigen Ausfallpfade hat `slice-225`.
