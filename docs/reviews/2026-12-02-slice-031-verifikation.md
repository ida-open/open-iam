# Verifikationsbericht: slice-031-korrekturen-spec-review — 2026-12-02

**Vorbehalt:** Verifier hat den Slice weder gebaut noch reviewt; Nachverifikation nach Abschluss.

**Rolle und Frage:** Verifier (Modul 11): Bauen wir es richtig, gemessen an Plan und DoD? Dies ist keine Review-Art
und keine Validierung. Der Bericht ändert nichts, er setzt keine DoD-Kästchen (das Archiv ist eingefroren).

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-02

**Gegenstand:** `slice-031-korrekturen-spec-review` (Welle `wave-009-spec-review`, geschlossen 2026-11-30), geprüft am
heutigen Stand des Hauptzweigs `main`, Commit `7b184e2`. Die Slice-Datei und die Berichte zu `slice-014` bis `slice-017`
und zur Nachschau lagen entpackt aus dem Archiv der Welle vor; der Nachschau-Bericht ist byte-identisch mit dem im
Archiv (`archive.zip` unter `docs/plan/planning/done/wave-009-spec-review/`).

**Eingang:** der Plan mit DoD (§2), die vier Spec-Review-Berichte, der Nachschau-Bericht, die Ergebnisnotiz
`docs/plan/planning/done/wave-009-spec-review-results.md`, `AGENTS.md`, `harness/README.md`, Modul 4 und Modul 11 des
Regelwerks. Der Implementer hat keine Sensor-Belege mitgegeben; §7 der Closure-Notiz nennt keinen Lauf.

**Methode:** nur Lesen und `grep`/`git`. Kein `make gates`, kein Volllauf, kein Docker, kein Netz. Jede Fundstelle in
`spec/` ist am heutigen Stand gelesen, nicht aus dem Nachschau-Bericht übernommen. Spätere Änderungen an der Stelle
sind als solche genannt und kein Mangel.

**Durchstich-Targets:** Der Slice ändert nur `spec/` und `docs/`; die drei Durchstich-Targets sind nicht einschlägig
([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)).

## Ergebnis

**DoD teilweise bestätigt.** Inhaltlich bestätigt sind alle 29 HIGH (26 behoben, 2 getragen, 1 teilweise behoben und
über N-H-1 inzwischen vollständig behoben), die Vault-Variante N, die Nachschau und die Ausgänge der Risiken. **Nicht
bestätigt** ist das offene Kästchen zu den drei Paarungen (die Anker-Paarung der benannten Spec-Lücke fehlt); **nicht
prüfbar** ist `make gates` grün. Keine HIGH-Befunde dieses Berichts.

## DoD-Punkte (§2)

| Nr | Behauptung | Beleg | bestätigt |
|---|---|---|---|
| 1 | Jedes HIGH der vier Berichte ist behoben oder führt einen Slice | 29 Zeilen, siehe Tabelle unten | ja |
| 2 | Die Vault-Variante N ist in `spec/` eingearbeitet | alle vier Punkte belegt, siehe unten | ja |
| 3 | Bericht der Nachschau liegt unter `docs/reviews/` | im Commit `5c48165`, heute im Archiv | ja |
| 4 | `make gates` grün | nur Behauptung; Notiz der Welle nennt Stand `f4719cb` | nicht prüfbar |
| 5 | Review durchgeführt, Report liegt vor | der Nachschau-Bericht ist der Report; Lauf getrennt | ja, mit L-2 |
| 6 | Doku-Update in `docs/user/`, falls berührt | sieben Dateien im Diff `102fa86..5c48165` | ja |
| 7 | Closure-Notiz mit Steering-Loop-Lerneintrag | §7 vorhanden; Lerneintrag ohne LH-Kennung | ja, mit M-1 |
| 8 | Beobachtungs-Register fortgeschrieben | zwei Dateien `evidence/slice-031.md`, Zähler 3× | ja |
| 9 | Jedes Risiko aus §6 trägt einen Ausgang | ein Risiko, zwei Ausgänge genannt | ja, mit L-1 |
| 10 | Die drei Paarungen sind getragen | Folge-Slice und Register ja, Anker nein | nein |

Zu 3: Das Kästchen verlangt „unter `docs/reviews/`“. Der Bericht stand dort im Commit `5c48165`; die Archivierung der
Welle hat ihn ins Archiv der Welle verlegt.

Zu 4: Die Ergebnisnotiz der Welle behauptet „`make gates` grün; `make doc-trace`: 106 Anforderungen, 0 Waisen“ am Stand
`f4719cb`, der auf `main` liegt. Der Slice selbst trägt keinen Lauf-Anker; ich habe nichts gefahren.

Zu 5: Der Nachschau-Bericht nennt Modell und „Keine Datei geändert“, die Ablage hat die ausführende Session
übernommen. Dass der Lauf ein anderer Kontext war, ist am Bericht nicht prüfbar; er sagt es nicht aus, er schließt
es nicht aus.

Zu 7: Die Zeile „Benannte Spec-Lücke: Neue LDAP-Einträge tragen keine zusätzlichen Objektklassen (slice-032)“ trägt
keine LH-Kennung (siehe M-1).

Zu 8: `korrektur-erzeugt-neue-luecke` hat in `5c48165` genau drei Dateien unter `evidence/` (slice-012, slice-013,
slice-031), also 3×, wie §7 sagt; `empfehlung-auf-ungepruefter-annahme` ist neu und hat eine Datei.

Zu 10: siehe M-1 und die Prüfung unten.

## Die drei Paarungen (Kästchen 10)

| Paarung | Prüfung | Stand |
|---|---|---|
| Folge-Slice | `slice-032` in `open/`, `slice-033` in `done/` (Archiv `wave-010-durchstich`) | getragen |
| Register | `evidence/slice-031.md` in beiden Beobachtungen; Zähler folgt aus den Dateien | getragen |
| Anker | Steering-Loop-Eintrag zur Spec-Lücke ohne LH-Kennung; Notiz der Welle führt sie nicht | nicht getragen |

Die Welle hat am 2026-11-30 geschlossen (Notiz im Commit `1d13af5`), das Kästchen blieb trotzdem offen. Die Notiz
führt unter „Steering-Loop-Einträge“ nur die vier 3×-Beobachtungen; die Spec-Lücke aus `slice-031` (und die aus
`slice-034`) steht dort nicht, die Vorlage der Ergebnisnotiz verlangt sie mit LH-Kennung. Das Kästchen ist zu Recht
offen.

## Vault-Variante N (§1) und die zweite Entscheidungstabelle

| Punkt | Stelle am heutigen Stand | bestätigt |
|---|---|---|
| Policies am Objekt, Gruppen allein unter Namenspräfix | [LH-FA-30](../../spec/lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-provisionierungsziele) (Vault-Absatz), SPEC-146 Nr. 12 | ja |
| Pflicht-Policy verbietet eigene Entity nach Kennung und Namen | SPEC-212 Voraussetzung (c); [LH-FA-30](../../spec/lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-provisionierungsziele) | ja |
| Betreiberpflichten zu Gruppen und `metadata` | SPEC-212 Voraussetzung (a), (b); [LH-FA-30](../../spec/lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-provisionierungsziele) | ja |
| Entzug scheitert bei nicht gelisteter Policy, nie ausgeführt | SPEC-146 Nr. 9; [LH-FA-30](../../spec/lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-provisionierungsziele) („nie erfolgreich“) | ja |
| Sperrliste, Status und Passwort fest, Rest freischaltbar | SPEC-452 Nr. 2 l) (1), (2); SPEC-408 Nr. 2 e); PROV-E2E-021 | ja |
| LDAP, einziges Mitglied: Platzhalter, nachgemessen | SPEC-144 Nr. 8 b), c); Beleg `ldap-refint-2.6.16` R1, R2, R6 | ja |
| Verweise nach Namen: Betreiberpflicht, Funktionen | SPEC-144 Nr. 9, SPEC-501, ARC-112; [LH-FA-29](../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) g), h) | ja |
| Gescheiterter Entzug: keine neuen Rechte | SPEC-137 Nr. 11 e); `TGT-CT-12`; `JDBC-E2E-014`; [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) | ja |
| Vault: `metadata` auch bei Gruppen | SPEC-212 Voraussetzung (b); [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) Entscheidung 23 | ja |
| Ausnahmen: Betriebsart einstellbar, Vorgabe Zwei-Personen | [LH-QA-18](../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin) f); SPEC-498 Nr. 7; SPEC-502; `SC-15`, `SC-16` | ja |

Die Festlegungen des Bearbeiters (Mitgliedschaftsfelder fest gesperrt, Verweisfunktionen nur auf Aufruf, Vorgabe
Zwei-Personen) stehen in SPEC-452 Nr. 2 l) (1) („Mitgliedschaften und Rollen“), SPEC-144 Nr. 8 und
[LH-QA-18](../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin) f). Im Beleg `run.out` stehen
die Abschnitte R1 bis R4 und R6; ihren Inhalt habe ich nicht nachgemessen.

## HIGH der vier Berichte

Ausgang: **behoben** heißt, die Stelle in `spec/` am heutigen Stand trägt die Entscheidung aus §1.

| Befund | Ausgang | Beleg am heutigen Stand |
|---|---|---|
| 014 H-1 Antragsfrist | behoben | SPEC-310 Nr. 4 (`now` < `dueAt` in der Prüfreihenfolge), SPEC-315 Nr. 6, GOV-E2E-004 |
| 014 H-2 Ruhende Benennung | behoben | `OFFER_APPROVER` in SPEC-340, SPEC-346 Nr. 9, SPEC-423, SPEC-425 Nr. 3; GOV-E2E-043 |
| 014 H-3 Audit-Liste | behoben | SPEC-314 Nr. 4 a) nennt alle vier Codes; GOV-E2E-010, GOV-E2E-029, IDN-E2E-015 |
| 014 H-4 Korrelationsmerkmal | getragen | `slice-009` in `open/` §1: „anderes Korrelationsmerkmal … (`THR-043`)“ |
| 015 H-1 Entzug neben Teil | behoben | SPEC-137 Nr. 11, SPEC-450 Nr. 6 f), `TGT-CT-12`; Rest N-H-1, siehe unten |
| 015 H-2 Gemeinsame Ziele | behoben | SPEC-137 Nr. 12, SPEC-450 Nr. 6 g), `TGT-CT-13`, PROV-E2E-020; [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) q) |
| 015 H-3 LDAP-Verweise | behoben | SPEC-144 Nr. 8, LDAP-E2E-012; [LH-FA-29](../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) f) |
| 015 H-4 Bezug der Meldung | behoben | SPEC-123 g), PROV-E2E-018; [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) o) |
| 015 H-5 Felder der Abbildung | behoben | SPEC-452 Nr. 2 l), `TGT-CT-08`; [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) e) |
| 015 H-6 Eigene Entity (Vault) | behoben | SPEC-212 Voraussetzung (c), SPEC-146 Nr. 11; [LH-FA-30](../../spec/lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-provisionierungsziele) |
| 015 H-7 Zurückschreiben | behoben | SPEC-146 Nr. 9 („ein von ihm entfernter kann zurückkehren“); [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) q) |
| 015 H-8 `metadata` | behoben | SPEC-212 Voraussetzung (b); [LH-FA-30](../../spec/lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-provisionierungsziele); [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) Entscheidung 23 |
| 016 H-1 Threat-Model-Abdeckung | behoben | SPEC-049 Nr. 1 a), b), `TM-01` bis `TM-05`; DF-06 und DF-12 bis DF-16 je in einer THR-Zeile |
| 016 H-2 Pflichtgate ohne Stufe | behoben | SPEC-088 Release-Zeile nennt beide Targets; SPEC-090 |
| 016 H-3 `P-05` | behoben | SPEC-066 `P-05d` bis `P-05g`; SPEC-079 |
| 016 H-4 Ohne CVSS-3.1-Wert | behoben | SPEC-195 Anm. 3 (blockiert bis bewertet); [LH-QA-18](../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin) b); `SC-08` |
| 016 H-5 Disposition | behoben | SPEC-070 („allein durch eine gültige Ausnahme“), SPEC-071; `SC-03`, `SC-11` |
| 016 H-6 Nachweis der Genehmigung | behoben | SPEC-498 Nr. 2, 3 (Signatur, eigener Anker), SPEC-499; [LH-QA-18](../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin) d); Rest N-M-2 |
| 016 H-7 Eine Verlängerung | behoben | SPEC-071 Nr. 2 a); `SC-09`; [LH-QA-18](../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin) a) |
| 016 H-8 Advisory-Snapshot | behoben | SPEC-073 (Manifest, Attestation), `SC-12`; [LH-QA-18](../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin) e) |
| 016 H-9 Dateien nach Veröffentlichung | behoben | SPEC-064 (SHA-256 und Signatur gegen Manifest), SPEC-067 g), `P-09` |
| 016 H-10 Modulversionen | behoben | SPEC-428 Nr. 10, SPEC-062 (`blfMinVersion`, `blfMaxVersion`), `LIB-E2E-011` |
| 016 H-11 Liste der Ports | behoben | SPEC-299 Nr. 1 b), Nr. 6, SPEC-500, `OWN-ADAPTER-05` |
| 016 H-12 Schwelle ohne Ausnahme | getragen | `slice-005` (inzwischen `done/`): Überschreitung nur mit Ausnahme nach SPEC-080 |
| 016 H-13 Verstellbare Defaults | behoben | SPEC-127 Nr. 2 a) (kein Schlüssel für feste Werte), `SC-14` |
| 016 H-14 Abhängigkeitsbaum Kern | behoben | SPEC-106 (Kern-Artefakte, direkt und transitiv) |
| 017 H-1 CVSS 6,9 | behoben | [LH-QA-18](../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin) b) (ab 4,0) und Messmethode (3,9; 4,0; 6,9; 7,0), SPEC-195, `SC-08` |
| 017 H-2 Leistungswerte | behoben | SPEC-127 Nr. 2 (SPEC-284, SPEC-285, SPEC-189, SPEC-190 fest), SPEC-203 Nr. 8 |
| 017 H-3 Art. 17 DSGVO | behoben | SPEC-250 Zeile Art. 17 Abs. 1, „teilweise“, ohne nicht abgeschlossene Ereignisse |

Zählung gegen die Nachschau: 26 behoben (014: 3, 015: 7, 016: 13, 017: 3), 1 teilweise (015 H-1), 2 getragen
(014 H-4, 016 H-12), zusammen 29. Die Zählung stimmt mit §7 des Slice überein. Die Berichte nennen 4 + 8 + 14 + 3 HIGH.

**016 H-12.** `slice-005` liegt heute in `done/wave-001-geruest-und-gates/`; sein Ziel sagt: „eine Überschreitung
lässt es allein mit einer gültigen Ausnahme nach `SPEC-080` durch“, mit rotem Fall je Schwelle. Der widersprechende
Wortlaut in [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md) („Hinweise für das Designreview“,
N-L-1) steht seit dem Commit `7f6ca32` nicht mehr dort.

**015 H-1 und N-H-1.** `slice-033` in `done/` (Archiv `wave-010-durchstich`) trägt den Gegenstand „übernommen von
`slice-034`“. SPEC-239 Nr. 2 lautet heute: „kommt für ihn kein Entzug in Betracht, etwa beim Anlegen, endet er so vor
dem Zielaufruf“; Nr. 2 verweist auf a) und b). Der Widerspruch zu SPEC-137 Nr. 11 ist behoben (Commit `6f9a931`).
Die Gegenlesart der ausführenden Session („nicht zutreffend“) war nur zum Teil richtig: a) und b) bestanden, der
einleitende Satz aber nicht (`slice-033` §6 nennt genau das als eingetretenes Risiko).

## Nachschau-Befunde und ihre Ausgänge

| Befund | Ausgang | Beleg |
|---|---|---|
| N-H-1 | Slice, behoben | `slice-033` → `slice-034`; SPEC-239 Nr. 2 heute stimmig |
| N-M-4, N-M-5, N-M-6, N-M-7 | Slice, behoben | `slice-034` §1 und DoD, Closure „H-1, H-2, N-H-1 behoben“ |
| N-M-1, N-M-8, N-M-10 | im Bericht, Teil Provisionierung | Ergebnisnotiz, Tabelle je Teil |
| N-M-2, N-M-3, N-M-9 | im Bericht, Teil Gates und Lieferkette | Ergebnisnotiz, Tabelle je Teil |
| N-L-1 | aufgelöst | [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md) Wortlaut geändert (`7f6ca32`) |
| N-L-2 | ohne Folge | SPEC-356 Nr. 3 f) heute „Verknüpfungen oder Sperren“; Deckung der Sperrvermerke offen |
| N-L-3 | ohne Folge | `docs/user/ziele-und-quellen.md`, „Teilweise ausgeführt“: Wortlaut unverändert |
| N-I-1, N-I-2 | im Bericht | ohne Folge-Slice, nicht gezählt |

Die Welle hat die MEDIUM am 2026-11-30 gesichtet und bewusst keinem Slice gegeben (Ergebnisnotiz „Entscheidungen der
Closure“); das deckt §1 („die Welle-Closure entscheidet“). Heutiger Stand zweier dieser Punkte: SPEC-137 Nr. 11 c)
trägt unverändert „trägt er dessen `reasonCode`, sonst den des anderen Teils“ (N-M-1); SPEC-079 führt kein
`approvalMode` und kein `approvals[]`, während SPEC-090 es verlangt (N-M-2, siehe L-3).

## Plan gegen Diff (§3) und Entscheidungs-Konformität

**§3 gegen den Diff `102fa86..5c48165`** (die beiden Commits des Slice): geändert sind allein `spec/` (3 Dateien),
`docs/plan/adr/` samt Beleg, `docs/user/` (7 Dateien), `docs/plan/planning/` und `docs/reviews/`. Kein Code, keine
Testdatei, nichts außerhalb von `docs/` und `spec/`. §3 nennt `docs/plan/planning/` nicht; die dortigen Dateien sind
die Folge-Slices und das Register der Closure.

**Abweichungen vom Plan:** (a) Die Messung `ldap-refint-2.6.16` steht gegen die Zeile „Neue Messungen“ in §1; §1 trägt
selbst die Entscheidung „Nachmessen“ und §7 nennt die Abweichung ausdrücklich (I-2). (b)
[ADR-0064](../plan/adr/0064-betriebsart-der-genehmigungen.md) ist neu; §3 führt nur „update“.

**ADR-Konformität.** Alle bis dahin berührten ADRs (0012, 0013, 0016, 0017, 0018) waren zum Zeitpunkt
`Proposed`: Die Hard Rule zu `Accepted` (`AGENTS.md` §3.5) war nicht berührt. Die neue
[ADR-0064](../plan/adr/0064-betriebsart-der-genehmigungen.md) trägt Bezug, Fitness Function und Re-Evaluierungs-Trigger
und deckt die Lockerung durch den Ein-Personen-Betrieb (`AGENTS.md` §3.6). Die Belege nach §1 existieren
(`vault-varianten-2.2.2/`, `ldap-refint-2.6.16/`).

**Decken-Regel und Sicht (`AGENTS.md` §3.4).** In den hinzugefügten Zeilen von `spec/architecture.md`,
`spec/lastenheft.md` und `spec/specification.md` steht keine ADR-, Slice-, Wellen- oder Hash-Kennung; im Lastenheft
steht keine `SPEC-` oder `ARC-`-Kennung (Diff `102fa86..5c48165`, per `grep`). Heute führen alle drei Dateien keine
ADR-, Slice- oder Wellen-Kennung. Die Aussage der Nachschau („ohne Befund“) ist damit bestätigt.

**Spätere Änderungen, kein Mangel.** Lastenheft heute 0.93.0 (Closure: 0.89.0). Seit der Closure ändern die Stellen:
SPEC-501 (Such- und Konto-Basen, 0.90.0, `slice-034`), SPEC-452 Nr. 2 l) (Kernfelder als Mindestumfang, 0.91.0,
`slice-035`), SPEC-239 Nr. 2 und SPEC-119 Nr. 3 (Tresorausfall, 0.91.0). Die Ankerstellen oben tragen sie unverändert.

## Befunde

### HIGH

Keine.

### MEDIUM

**M-1 · Spec-Lücke ohne LH-Kennung (Anker-Paarung).** §7 des Slice nennt als Steering-Loop-Eintrag eine „Benannte
Spec-Lücke“ (slice-032) ohne `LH-*`-Kennung, und die Ergebnisnotiz der Welle führt sie nicht. Das Regelwerk (`v7.0.0`
· `regelwerk/grundlagen-traceability.md` §Herkunfts-Anker) verlangt als Gegenstück die `LH-*`-ID. `slice-032` §Bezug
nennt [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) und
[LH-FA-29](../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel); am Eintrag selbst fehlt sie. Folge:
Kästchen 10 bleibt offen; einen Wächter für den Fall kenne ich nicht. Dieselbe Form trägt die Spec-Lücke von
`slice-034` (slice-035).

### LOW

**L-1 · Zwei Ausgänge für ein Risiko.** §6 nennt für das eine Risiko „eingetreten: slice-033 (N-H-1)“ und „weiter
offen → `BEO-ALL/korrektur-erzeugt-neue-luecke`“. Das Regelwerk sieht je Risiko genau einen Ausgang vor
(`modul-05-planning-harness.md` §Offene Risiken); §7 sagt nur „eingetreten“.

**L-2 · Reviewter Stand ist kein Commit.** Die Nachschau prüfte den Arbeitsbaum auf `main` (HEAD `35cdbff`, „dazu
uncommittete und unversionierte Dateien“). `AGENTS.md` §6 verlangt für einen Beleg einen Commit auf dem
Hauptzweig. Dass `5c48165` genau diesen Stand trägt, folgt allein aus „Lastenheft 0.89.0“ in beiden; ich kann es am
Diff nicht beweisen.

**L-3 · MEDIUM ohne bindenden Träger, ein Fall noch lebendig.** N-M-2 (Berichtsfelder `approvalMode`, `approvals[]`,
`commit`, `artifactDigest` fehlen in SPEC-079 und SPEC-074) besteht heute fort, und kein Slice in `open/` nennt ihn
(`grep` auf `N-M-2`, `approvalMode`, `ApiCompatibilityReport`: kein Treffer). Die Welle hat die Entscheidung getroffen
(„liest der Slice, der den Teil baut“); der Anker liegt allein in der Tabelle der archivierten Ergebnisnotiz. Das
schwächt die Behebung von 016 H-6 nicht, wohl aber ihre Nutzbarkeit.

**L-4 · Ergebnisnotiz der Welle überholt.** Sie nennt `slice-034` als Träger von N-M-7 und N-M-5 und führt N-M-4 und
N-M-6 unter „Kein Slice führt diese vier“. `slice-034` hat N-M-4 und N-M-6 am selben Tag dazugenommen und behoben
(Commit `6f9a931`, nach der Notiz); der Nachtrag der Notiz zieht das nicht nach.

### INFO

**I-1 · Lastenheft im Slice.** Der Slice ändert das Lastenheft von 0.84.0 auf 0.89.0, auch Zusagen. `harness/README.md`
nennt das Lastenheft einen Draft, dessen Änderung „eine eigene, reviewte Änderung — nicht Nebenprodukt eines Slice“
ist. Hier ist die Änderung der Gegenstand (§1, Nutzerentscheidung vom 2026-11-30) und die Nachschau hat sie gelesen;
ich bewerte das als konform.

**I-2 · §1 und die Messung.** §1 schließt „Neue Messungen“ aus und erlaubt sie in der zweiten Entscheidungstabelle
(„Nachmessen“); der Ausschluss blieb stehen. §7 hält die Abweichung fest. Kein Befund über das Gesagte hinaus.

**I-3 · Gegenlesart bestätigt nur halb.** Siehe 015 H-1: Die Einschätzung in §7 („nicht zutreffend“) war am Wortlaut
von SPEC-239 Nr. 2 a) und b) richtig, am einleitenden Satz falsch; `slice-033` bestätigt es. Die Beobachtung
`BEO-ALL/empfehlung-auf-ungepruefter-annahme` trägt diese Klasse bereits.

Zählung: HIGH 0 · MEDIUM 1 · LOW 4 · INFO 3.

## Grenzen

- Kein `make gates`, kein `make docs-check-host` der geprüften Stände, keine Durchstich-Targets: DoD-Punkt 4 ist
  nicht geprüft.
- Die Fundstellen sind am Wortlaut gegen die Entscheidung gelesen, nicht gegen jede Folgezeile; ob eine Umsetzung nach
  der Stelle das Verhalten trägt, ist nicht Gegenstand (das prüfen die Pflichtfälle beim Bau).
- Von den Beleg-Läufen (`vault-varianten-2.2.2`, `ldap-refint-2.6.16`) habe ich nur die Abschnittsköpfe gelesen,
  nichts nachgemessen.
- Die Nachschau-Befunde N-M-3, N-M-8 und N-M-9 habe ich nicht einzeln gegen den heutigen Stand gelesen.
- Die zehn Zeilen der Entscheidungstabellen sind je an einer Stelle belegt, nicht Satz für Satz.
- Der Kontext der Nachschau-Rolle (anderer Lauf) ist an ihrem Bericht nicht überprüfbar.
