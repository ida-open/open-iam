# Verifikation slice-016: Review Lieferung und Nachweis — 2026-12-02

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen die DoD (§2), die Pläne (§3, §6,
§7) und die Spezifikation am heutigen Stand, nicht gegen einen Diff. **Nachverifikation:** Der Slice liegt seit
`wave-009-spec-review` abgeschlossen im Archiv; ein eigener Verifikationslauf fand damals nicht statt, die DoD-Kästchen
hat der Slice selbst gesetzt. Der Mensch (operator) hat am 2026-12-02 gefordert, dass die DoD nach dem Regelwerk der
Verifier-Rolle geprüft wird.

**Gegenstand:** slice-016 mit Plan, Closure-Notiz (§7) und dem Bericht `docs/reviews/2026-11-30-slice-016.md`, den der
Slice als einzige Lieferung nennt (§3: eine neue Datei, kein Code). Geprüft auf `origin/main` `7b184e2` im Arbeitsbaum
`open-iam-verif-w009` (Zweig `verif-w009`). Plan und Bericht liegen im Archiv
`docs/plan/planning/done/wave-009-spec-review/archive.zip`; gelesen aus einer entpackten, schreibgeschützten Kopie. Der
Archiv-Pfad des Plans ist `docs/plan/planning/done/wave-009-spec-review/slice-016-review-lieferung-nachweis.md`, der des
Berichts `docs/reviews/2026-11-30-slice-016.md`. Eine Implementer-Datei liegt nicht vor; die Behauptung sind die
DoD-Kästchen, §7 und die Commits `bd44583` (Bericht), `16fc373` (Closure und Register) und `1ae9c6c` (Move nach
`done/`).

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-02 · Rechner open-iam-w2.

**Vorbehalt:** Nachverifikation am 2026-12-02 durch w2; w2 war an slice-016 nicht beteiligt (Verantwortlich laut Plan:
Claude Code, Zweig slice-016).

**Eingang:**

- Plan slice-016 §1 bis §8 (Archiv), Welle `wave-009-spec-review` samt Ergebnisnotiz
  `docs/plan/planning/done/wave-009-spec-review-results.md`
- Bericht `docs/reviews/2026-11-30-slice-016.md` (Stand `89afd60`, Skill Version 5); Plan und Nachschau von slice-031
  (`docs/reviews/2026-11-30-slice-031-nachschau.md`, Archiv) für die Auflösung der HIGH
- [LH-FA-13](../../spec/lastenheft.md#lh-fa-13--nachvollziehbares-threat-modeling),
  [LH-FA-16](../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom),
  [LH-FA-17](../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases),
  [LH-FA-18](../../spec/lastenheft.md#lh-fa-18--sbom-pro-veröffentlichtem-framework-artefakt-und-release),
  [LH-FA-19](../../spec/lastenheft.md#lh-fa-19--software-supply-chain-prüfung-und-nachvollziehbare-release-herkunft),
  [LH-FA-20](../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-22](../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises),
  [LH-FA-23](../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e),
  [LH-FA-26](../../spec/lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries),
  [LH-FA-27](../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen),
  [LH-FA-34](../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen)
- `spec/specification.md`, `spec/architecture.md` am Stand `89afd60` (Stand des Berichts) und am heutigen Stand
- [MR-005](../../harness/conventions/MR-005-spec-review.md), `.harness/skills/reviewer.md` §Spec-Review (heute Version
  8, Stand des Berichts Version 5), Beobachtungs-Register `docs/plan/planning/observations/`
- [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md) für H-12; `AGENTS.md` §3

## Urteil

**Der Liefer-Punkt ist erfüllt: Der Bericht tut, was die DoD sagt.** Alle zwölf Kennungen aus §Bezug stehen mit Befund
oder Negativbefund im Bericht, das Ungeprüfte ist einzeln genannt, die Zahlen der Closure-Notiz (14 HIGH, 10 MEDIUM, 5
LOW, 3 INFO; zwei HIGH und ein MEDIUM außerhalb des Gebiets; neun ungelesene Abschnitte; Gebiet 3923 Zeilen) stimmen
nach eigener Zählung, und alle 39 wörtlichen Fundstellen der Spalte „Pfad“ stehen am Stand des Berichts im Text; die
Stichproben zum Inhalt (H-1, H-3, H-11, L-1) bestätigen die Befunde.

**Alle 14 HIGH sind am heutigen Stand aufgelöst.** 13 durch slice-031 in `spec/`, H-12 durch slice-005 im Code (`make
solid-check`); keines ist offen. „Aufgelöst“ heißt hier: in der Spezifikation festgelegt und mit Pflichtfall versehen.
Die Gates, die diese Festlegungen prüfen sollen (`threat-model-check`, `supply-chain-check`, `dependency-check` und
weitere), gibt es im Repo nicht; das ist kein Mangel des Slice, aber die Grenze von „behoben“ (V-8).

**Nicht bestätigt oder offen sind vier Dinge.** Erstens: Das Risiko aus §6 („Gebiet zu groß, Befunde bleiben
unentdeckt“) ist laut §7 selbst eingetreten, und mindestens zwei zugeordnete Abschnitte (`SPEC-298`, `SPEC-405`) hat bis
heute kein Lauf gelesen; der Ausgang „weiter offen“ trägt das nicht (V-1, MEDIUM). Zweitens: `make gates grün` hat in §7
keinen Beleg (V-6). Drittens: Von 15 Finding-Klassen des Laufs stehen drei im Register (V-2). Viertens: Das Kästchen der
drei Paarungen ist leer, die Welle-Closure weist die Prüfung nicht aus; hier nachgeprüft, sie tragen (V-4).

**Was die Selbstbestätigung wert war:** Die Zusagen zum Bericht (Vollständigkeit der Kennungen, Zahlen, Ungelesenes)
waren richtig und ehrlich; „ein eigener Verifikationslauf fand nicht statt“ stimmt. Wo §7 etwas Weiteres behauptet —
Gate-Lauf, 13 Agentenminuten, Freigaben des Nutzers —, steht kein auflösbarer Beleg. Das DoD-Kästchen „Review
durchgeführt“ ist leer im Sinn der Regel: Der Bericht ist selbst das Review, ein zweiter Blick auf den Bericht fand vor
dieser Nachverifikation nicht statt (V-7).

## DoD je Punkt

| DoD-Punkt (§2) | Urteil | Beleg |
|---|---|---|
| **1** Bericht führt zu jeder Anforderung aus §Bezug Befund oder Negativbefund und nennt Ungeprüftes | bestätigt, mit V-3 | P1 bis P5: 12 von 12 Kennungen mit einer Zeile unter „Negativbefunde“ (je 3 bis 14 Nennungen im Bericht), 32 Findings, 39 von 39 Fundstellen am Stand `89afd60`, neun Abschnitte unter „Ungeprüft“ einzeln genannt (`SPEC-341`, `SPEC-349`, `SPEC-366`, `SPEC-405`, `SPEC-483`, `SPEC-298`, `SPEC-382`, `SPEC-253`, `SPEC-255`) |
| **2** `make gates` grün | nicht bestätigt, Beleg fehlt (V-6) | §7 nennt keinen Lauf und keinen Stand. Der Slice ändert nur Dateien unter `docs/`; `git diff 89afd60 bd44583 -- spec` ist leer. Die Welle-Closure nennt `make gates` grün auf `f4719cb`, nicht auf dem Stand dieses Slice. Ein Gate-Lauf wurde hier nicht gefahren (Auftrag) |
| **3** Review durchgeführt, Report liegt vor, kein Self-Review | bestätigt als Artefakt, leer als Regel (V-7) | Der Bericht ist der Report; „ein zweites volles Review gibt es nicht“ steht im Plan. Eine Prüfung des Berichts durch eine zweite Rolle fand nicht statt; dies ist die erste |
| **4** Closure-Notiz mit Steering-Loop-Lerneintrag | bestätigt, mit V-2 und V-5 | §7 trägt acht Felder und den Lerneintrag „Benannte Spec-Lücke“; er nennt keine `LH-*`-Kennung (V-5); die Finding-Klassen des Laufs fehlen bis auf drei (V-2) |
| **5** Beobachtungs-Register fortgeschrieben | bestätigt, mit V-2 | `evidence/slice-016.md` liegt in vier Verzeichnissen unter `docs/plan/planning/observations/BEO-ALL/`: `gebiet-fuer-einen-lauf-zu-gross`, `zusage-ohne-prueffall`, `regel-verweist-auf-fehlende-zuordnung`, `zugesagte-grenze-als-verstellbarer-default` (neu). Jede Datei trägt „Vorgang“ und „Fund“; die Zähler stehen nicht in den Dateien, sie folgen aus der Zahl der Evidence-Dateien (5, 6, 4, 3) |
| **6** Jedes Risiko aus §6 trägt einen Ausgang | Ausgang vorhanden, trägt nicht (V-1) | Ein Risiko, Ausgang „weiter offen → `BEO-ALL/gebiet-fuer-einen-lauf-zu-gross`“; das Verzeichnis und `evidence/slice-016.md` existieren. Das Risiko ist laut §7 und Bericht eingetreten (Abschnitt „Risiken“) |
| **7** Drei Paarungen getragen | Kästchen leer, wie geplant; hier nachgeprüft: tragen (V-4) | (a) kein `liegt in`-Feld im Lerneintrag, nicht fällig; (b) slice-031 und slice-005 existieren im Planning-Lifecycle (Stubs unter `done/`); (c) alle vier genannten Beobachtungen existieren und tragen den Beleg von slice-016. Die Ergebnisnotiz der Welle weist die Paarungsprüfung nicht aus |

## Sensoren und Proben

Alle Läufe lesend; Stand des Berichts aus `git show 89afd60:…`, heutiger Stand aus dem Arbeitsbaum. Ein Gate-Lauf und
Docker-Läufe sind auftragsgemäß nicht gefahren.

| Probe | Erwartet | Ergebnis |
|---|---|---|
| P1 Findings gezählt | Summary 14/10/5/3 | 32 Zeilen: HIGH 14 (H-1 bis H-12 im Gebiet, H-13 und H-14 außerhalb), MEDIUM 10 (M-1 bis M-9, M-10 außerhalb), LOW 5, INFO 3; Summary und §7 stimmen |
| P2 Kennungen aus §Bezug | je Kennung eine Zeile | 12 von 12 unter „Negativbefunde“; Verweise der Zeilen auf Findings lösen auf. Nicht in der Zeile genannt, obwohl das Finding die Anforderung nennt: H-3 bei [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität), H-6 bei [LH-FA-17](../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases), M-1 und L-1 bei [LH-FA-20](../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln) (V-3) |
| P3 Fundstellen („Pfad“, wörtliches Kurzzitat) | im Text der Datei | 39 von 39 am Stand `89afd60`; die Spezifikation ist zwischen `89afd60` und dem Bericht `bd44583` unverändert (`git diff` leer). Am heutigen Stand 31 von 39; die acht abweichenden (H-3, H-5, H-6 mit [ADR-0013](../plan/adr/0013-sbom-und-software-supply-chain-security.md), H-11, H-12 mit [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md), M-1, L-1, H-13) sind die Stellen, die später geändert wurden |
| P4 Kennungen im Bericht gegen `spec/` | existieren | 62 `SPEC-*`: 53 mit Abschnitt, neun als Tabellenzeile (`SPEC-024`, `SPEC-168`, `SPEC-194`, `SPEC-195`, `SPEC-197`, `SPEC-198`, `SPEC-259`, `SPEC-263`, `SPEC-405`), alle vorhanden. `ARC-*`, `E2E-*`, `LIB-E2E-*`, `SEC-*`, `THR-*`, `SC-*`, `HEX-*`, `DF-*` vorhanden. Einzige fehlende: `ARCH-NEG-13`, das ist Befund L-1 |
| P5 Inhalt gegengelesen | Befund stimmt | H-1: 24 Datenflüsse, ohne Bedrohung genau `DF-06`, `DF-12` bis `DF-16`. H-3: `SPEC-066` führt als Gegenfall den Bruch mit Minor-Anhebung vor 1.0 mit Migrationsnotiz, [LH-FA-17](../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases) Boundary (vor 1.0) verlangt dafür die gemeinsame Freigabe. H-11: keiner der fünf Ports (`SecretProvider`, `LookupKeyProvider`, `CursorKeyProvider`, `SystemRoleProvider`, `PseudonymVault`) hat eine `portId`; `SPEC-299` Nr. 1 b) wortgleich. L-1: `ARCH-NEG-01` bis `-12` und `-14` bis `-20` vorhanden, `-13` nicht |
| P6 Gebiet und Budget | 3923 Zeilen, 31 min, 5 HIGH | nachgerechnet: [LH-FA-13](../../spec/lastenheft.md#lh-fa-13--nachvollziehbares-threat-modeling) bis [LH-FA-34](../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) 348 Zeilen plus 80 von `SPEC-280` zugeordnete Abschnitte mit Überschrift 3575 Zeilen = 3923; 8 min je 1.000 Zeilen = 31,4; 1,3 HIGH je 1.000 = 5,1 |
| P7 Lifecycle und Grenzen des Plans | Start-Trigger, `git mv` | slice-011 `done/` am 2026-11-30 05:40, Start-Move 12:38:30; Closure-Inhalt `16fc373` vor dem reinen Move `1ae9c6c` ([AGENTS.md](../../AGENTS.md) §3.3); §1 „keine Korrekturen an `spec/`“: kein Spec-Diff zwischen Start `89afd60` und Bericht |
| P8 Register | Verzeichnisse, Belege | siehe DoD 5; `state.md` der vier Beobachtungen nennt Zielort mit Herkunfts-Anker (`seit wave-009-spec-review` bzw. `seit wave-010-durchstich`), die Anker im Skill stehen dort (Zeilen 83 bis 85, 150) |
| P9 Finding-Klassen im Register | 15 Klassen der Summary | 3 von 15 im Register (V-2): `Zusage ohne Kriterium` als `zusage-ohne-prueffall`, `Zugesagte Grenze als verstellbarer Default`, `Regel verweist auf fehlende Zuordnung`; kein Treffer für die übrigen zwölf |
| P10 Ungelesene Abschnitte | anderswo gelesen? | `SPEC-298` und `SPEC-405` nennt kein anderer Bericht der Welle und kein Dokument unter `docs/reviews/` oder `docs/plan/planning/` danach; die übrigen sieben nennen Berichte anderer Gebiete |
| P11 `make docs-check` mit diesem Bericht | grün | siehe Ende dieses Berichts |

## Auflösung der HIGH am heutigen Stand

Träger nach der Nachschau von slice-031 (Tabelle „Stand der behobenen Findings“, Archiv). Geprüft ist die Stelle in
`spec/specification.md` bzw. im Code, nicht die Behauptung der Nachschau.

| HIGH | Gegenstand | Träger | Stelle am heutigen Stand | Urteil |
|---|---|---|---|---|
| H-1 | Prüfumfang `threat-model-check` kleiner als die Zusage | slice-031 | `SPEC-049` Nr. 1 a) und Pflichtfälle `TM-01` bis `TM-05`; 25 Datenflüsse, keiner ohne Bedrohung | behoben |
| H-2 | `dependency-check`, `library-first-e2e` ohne Stufe | slice-031 | Release-Zeile von `SPEC-088` nennt beide und `make release-evidence-check`; `SPEC-090` mit Gegenprobe je fehlendem Bericht | behoben |
| H-3 | Gegenfall `P-05` widerspricht der Freigabe vor 1.0 | slice-031 | `SPEC-066` `P-05d` bis `P-05g` (ohne Freigabe blockiert, mit Freigabe zulässig) | behoben |
| H-4 | Befund ohne CVSS-3.1-Wert | slice-031 | `SPEC-195` Anm. 3: blockiert ohne gültige Ausnahme; `SC-08` | behoben |
| H-5 | Disposition ohne Befristung und Genehmiger | slice-031 | `SPEC-070`: Freigabe allein durch gültige Ausnahme (`SPEC-071`); markierter Lizenzbefund blockiert | behoben |
| H-6 | Genehmiger nicht prüfbar | slice-031 | `SPEC-498` (Signatur, Anker `SPEC-499` getrennt von `SPEC-198`, Prüfung Nr. 4, Grenze Nr. 6), `TM-06` bis `TM-09` | behoben, Grenze benannt |
| H-7 | „einmal verlängerbar“ ohne Darstellung | slice-031 | `SPEC-071`: `extends`; Ausnahme ohne `extends`, zweite Verlängerung und Verlängerung einer Verlängerung abgewiesen | behoben |
| H-8 | Advisory-Snapshot ohne Herkunft und Unversehrtheit | slice-031 | `SPEC-073`: `AdvisorySnapshotManifest` mit Quellen `CVSS`, `ADVISORY`, `KEV`, `LICENSE`; Abweichung `ERROR`, Exit 2 | behoben |
| H-9 | Geprüftes und Veröffentlichtes nicht gebunden | slice-031 | `SPEC-064` Dateivergleich nach der Veröffentlichung (SHA-256 gegen Manifest, Signatur); `P-09` in `SPEC-066` | behoben |
| H-10 | Bootstrapfehler bei unverträglichen Modulversionen ohne Mechanik | slice-031 | `SPEC-428` Nr. 10 a) bis d), `PORT_NOT_CONFIGURED`; Nachweis `LIB-E2E-011` | behoben |
| H-11 | Portliste folgt den vorhandenen `portId` | slice-031 | `SPEC-299` Nr. 1 b): geschlossene Liste nach `SPEC-279` Nr. 1; Nr. 6; `OWN-ADAPTER-05` | behoben |
| H-12 | Schwellwert-Überschreitung: Zusage und ADR verschieden | slice-005 | [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md): Überschreitung ist Befund, das Gate schlägt fehl, außer eine Ausnahme deckt; `make solid-check` in `repo.mk`; slice-005 §2: roter Fall je Schwelle (`H01` bis `H04`) | behoben, im Code |
| H-13 | Defaults der Lieferkette verstellbar (außerhalb des Gebiets) | slice-031 | `SPEC-127` Nr. 2: fest, Gate-Konfiguration mit einem dieser Werte ist `ERROR`; `SC-14` | behoben |
| H-14 | Abhängigkeitsbaum des BLF-Kerns (außerhalb des Gebiets) | slice-031 | `SPEC-106`: `dependency-check` prüft jedes veröffentlichte Artefakt des BLF-Kerns, Gegenprobe mit Spring und Kafka transitiv | behoben |

Zur Einordnung: Die Nachschau von slice-031 hat aus den Korrekturen zu H-6, H-7, H-13 und H-12 vier Folgebefunde gezogen
(`N-M-2`, `N-M-3`, `N-M-9`, `N-L-1`), MEDIUM und LOW; die Welle-Closure ordnet die MEDIUM „für den Bau“. Sie sind am
heutigen Stand nicht nachgeprüft. Von den MEDIUM des Berichts ist M-7 (`ReleaseArtifact` ohne Dateinamen) heute behoben:
`files[] { name, sha256 }` steht in `SPEC-067`.

## Risiken aus §6 und ihre Ausgänge in §7

§6 führt ein Risiko: „Das Gebiet ist für einen Review-Lauf zu groß; Befunde bleiben unentdeckt.“ Ausgang „weiter offen“
mit Ziel `BEO-ALL/gebiet-fuer-einen-lauf-zu-gross`; §7 wiederholt „Risiken aus §6: weiter offen“. Formal ist die Regel
erfüllt: genau ein Ausgang, das Ziel existiert, die Evidence-Datei trägt „Vorgang slice-016“. Der Zähler (5×) hat die
Regel im Skill ausgelöst (Gebiet über 3.000 Zeilen wird geteilt), und das Gebiet war mit 3923 Zeilen darüber; zum
Zeitpunkt des Laufs (Skill Version 5) galt diese Grenze noch nicht.

Inhaltlich trägt der Ausgang nicht: Der Bericht und §7 nennen neun zugeordnete Abschnitte als nicht gelesen und dreizehn
als nur in Teilen gelesen. Ein Risiko, das eintritt, bekommt nach Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken den Ausgang „eingetreten“ mit Kennung des Nehmers. Das Register führt die Ursache; die ungelesenen
Stellen führt es nicht. `SPEC-298` (Produktbindung der Adapter, Bestückung weiterer Kompositionen) ist allein
[LH-FA-27](../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen) zugeordnet, deren
Titel „weitere Kompositionen“ lautet; der Bericht gibt für diese Anforderung „Parität, Java-Build und ABI-Gate ohne
weiteren Befund“ an, ohne `SPEC-298` gelesen zu haben (V-1).

## Befunde

| ID | Kategorie | Befund | Quelle | Pfad |
|---|---|---|---|---|
| V-1 | MEDIUM | Das Risiko aus §6 ist eingetreten und hat den Ausgang „weiter offen“. Neun Abschnitte blieben ungelesen, dreizehn in Teilen. Von den neun hat für `SPEC-298` und `SPEC-405` kein Lauf der Welle und keiner danach einen Beleg; der Folgelauf ist nach Skill ausgeschlossen. Die Negativbefund-Zeile zu [LH-FA-27](../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen) („ohne weiteren Befund“) und der Satz der Welle-Closure „alle 106 Anforderungen mit Befund oder Negativbefund“ sagen mehr, als gelesen ist; der Bericht nennt die Lücke selbst, die Zeile zur Anforderung nicht. | Baseline-Regelwerk `modul-05-planning-harness.md` §Offene Risiken; [MR-005](../../harness/conventions/MR-005-spec-review.md) | Slice §6 · „weiter offen: →“; Bericht · „Nicht gelesen, obwohl zugeordnet“ (`docs/reviews/2026-11-30-slice-016.md`) |
| V-2 | LOW | Der Bericht übergibt 15 Finding-Klassen an die Closure-Notiz („die Finding-Klassen in die Closure-Notiz des Slice“). §7 trägt sie nicht; im Register stehen drei (P9). Zwölf Klassen, darunter „Abschließende Liste unvollständig“ (L-1 bis L-4) und „Prüfumfang eines Gates kleiner als die Zusage“ (H-1, H-14), beginnen bei einem Wiederauftreten wieder bei null. | Baseline-Regelwerk `modul-10-review-harness.md` §Pflege; Review-Vorlage „Klassen-Zeile“ | Bericht · „Finding-Klassen dieses Laufs“; Slice §7 · „Beobachtungs-Register“ |
| V-3 | LOW | Die Negativbefund-Tabelle ist kein vollständiger Index der Findings je Anforderung: H-3 fehlt bei [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität), H-6 bei [LH-FA-17](../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases), M-1 und L-1 bei [LH-FA-20](../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln), obwohl die Findings sie nennen. Jede Anforderung hat dennoch mindestens einen Befund. Dazu: Der Kopf sagt, die Spalte „Quelle“ nenne zuerst die Prüffrage; bei L-1 bis L-5, I-1 bis I-3 steht sie nicht. | Skill §Output-Schema | Bericht · „Spalte Quelle: Sie nennt zuerst die Prüffrage (P1 bis P5).“ |
| V-4 | LOW | Das Kästchen „Die drei Paarungen sind getragen“ blieb leer; die Closure der Welle weist die Prüfung nicht aus (anders als `wave-001-geruest-und-gates`, Ergebnisnotiz Zeile 278 „Drei Paarungen“). Hier nachgeprüft: tragen für slice-016 (DoD 7). | Baseline-Regelwerk `modul-06-roadmap.md` §Wellen-Closure-Prozedur, Schritt 3 | Slice §2 · „Die drei Paarungen (Anker · Folge-Slice · Register)“ |
| V-5 | LOW | Der Lerneintrag „Benannte Spec-Lücke“ nennt als Gegenstück keine `LH-*`-Kennung, sondern Befund-Nummern („H-1 bis H-9“) und einen Slice; die Befunde H-10, H-11, H-13 und H-14 kommen darin nicht vor. | Baseline-Regelwerk `grundlagen-traceability.md` §Herkunfts-Anker (benannte Spec-Lücke, Gegenstück `LH-*`) | Slice §7 · „Steering-Loop-Eintrag“ |
| V-6 | LOW | Behauptung ohne Beleg: „`make gates` grün“ (DoD 2), „13 Agentenminuten“ und die Freigaben vom 2026-11-30 (Zuschnitt, Ablage der Berichte) stehen in §7 ohne Stand, Lauf oder Fundstelle. Die Entscheidungen zu den HIGH sind in slice-031 §1 belegt; die Dauer ist mit dem Fenster 12:38 bis 13:15 (vier gleichzeitige Läufe) vereinbar, aber nicht belegt. Für einen reinen Dokument-Slice ist die Wirkung klein. | DoD 2 | Slice §7 · „Aufwand und Ertrag“, „Freigaben des Nutzers“ |
| V-7 | INFO | DoD 1 und 3 sind dieselbe Datei: Wer den Bericht schreibt, ist dessen Review, und „kein Self-Review“ ist leer. Eine zweite Rolle hat den Bericht erst in dieser Nachverifikation gelesen (für slice-011 bis slice-013 gab es Verifikationsberichte, für slice-014 bis slice-017 nicht). Die Nachschau von slice-031 hat die Auflösung der HIGH bestätigt, nicht die Richtigkeit des Berichts. | Baseline-Regelwerk `modul-11-verification.md` | Slice §2 · „Für diesen Slice ist es der Bericht aus dem ersten Punkt“ |
| V-8 | INFO | „Behoben“ gilt für die Spezifikation. Im Makefile steht von den Gates, die die HIGH-Festlegungen prüfen sollen, nur `solid-check`; `threat-model-check`, `supply-chain-check`, `dependency-check`, `library-first-e2e`, `release-evidence-check`, `publication-check`, `api-compatibility-check` fehlen (die Roadmap führt sie unter `wave-008-release`). Jedes Finding des Berichts trägt „Verifizierbar: nein — das Gate gibt es noch nicht“, und das gilt unverändert. | `harness/README.md` §Sensors | `repo.mk` · „solid-check“ |
| V-9 | INFO | Der Kopf des Plans nennt unter „Berührte Spec-Stellen“ die Abschnitte, „die die Rückverfolgbarkeit der Spezifikation … zuordnet“, ohne die Kennung `SPEC-280`, die sie trägt. | Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice (Kopf nennt Kennung) | Slice · „Berührte Spec-Stellen“ |

## Nicht geprüft

- `make gates` und Docker-Läufe (Auftrag); damit auch, ob der Slice auf seinem Stand grün schloss.
- Die Befunde des Berichts über P5 hinaus: Es ist belegt, dass jede Fundstelle existiert, nicht, dass jedes Gesagte
  stimmt; H-2, H-4 bis H-10, H-12 bis H-14, alle MEDIUM, LOW und INFO sind nicht gegen den Text gelesen.
- Ob der Bericht Befunde übersah. Verifikation prüft die Zusage, nicht die Vollständigkeit einer Prüfung; die Lücken,
  die der Bericht benennt, sind in V-1.
- Die Einordnung der Kategorien (Reviewer-Frage) und die Richtigkeit der Lesart des Skills.
- Die Folgebefunde `N-M-2`, `N-M-3`, `N-M-9`, `N-L-1` der Nachschau am heutigen Stand und die Auflösung der MEDIUM M-1
  bis M-6, M-8 bis M-10 (allein M-7 gesehen).
- Die Angaben „13 Agentenminuten“ und die Freigaben des Nutzers: keine Quelle im Repo.
- Die Anforderungen [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) und
  [LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) liegen in keinem Gebiet von
  slice-012 bis slice-016; sie sind jünger als die Welle und nicht Gegenstand dieses Slice.


## Lauf von `make docs-check`

`make docs-check` im Arbeitsbaum: Für diesen Bericht 0 Befunde (Zeilenlänge, Kennungen mit Link, Verweise). Ein erster
Lauf nannte fünf Kennungen dieses Berichts ohne Link (nachgezogen); danach lief der Gesamtlauf mit Exit 0 und
`d-check: 511 Datei(en) geprüft, 0 Befund(e)`. Der Baum trägt daneben die Berichte der parallel arbeitenden Verifier;
Befunde in deren Dateien gehören nicht zu diesem Bericht.
