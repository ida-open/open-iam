# Verifikation slice-015: Review Provisionierung und Zielsysteme — Nachverifikation — 2026-12-02

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen die DoD (§2), den Plan (§3 bis
§7) und die Spezifikation, nicht gegen einen Diff; der Slice liefert keinen. Es ist eine **Nachverifikation**: Der Slice
liegt seit `wave-009-spec-review` abgeschlossen im Archiv, ein eigener Verifikationslauf fand damals nicht statt, die
DoD-Kästchen hat der Slice selbst gesetzt. Der Mensch hat am 2026-12-02 gefordert, die DoD nach dem Regelwerk der
Verifier-Rolle zu prüfen.

**Vorbehalt:** Nachverifikation am 2026-12-02 durch w2; w2 war an slice-015 nicht beteiligt (Verantwortlich laut Plan:
Claude Code, Zweig slice-015).

**Gegenstand:** slice-015 mit seiner Lieferung, dem Bericht `docs/reviews/2026-11-30-slice-015.md`. Geprüft auf
`origin/main` `7b184e2` im Arbeitsbaum `verif-w009`. Der Bericht prüft den Stand `89afd60`; die Commits des Slice sind
`c070842` (Planung), `b1c9eb5` bis `c3bb64b` (Anspruch), `bd44583` (Bericht), `16fc373` (Closure-Notiz), `cdedf67` und
`2ba43c4` (Move nach `done/` und Verweis-Nachzug). Slice-Datei und Bericht liegen nicht mehr im Baum: Die Datei steht
als Stub unter `docs/plan/planning/done/wave-009-spec-review/`, der Volltext beider im Archiv
`docs/plan/planning/done/wave-009-spec-review/archive.zip`. Gelesen habe ich eine entpackte, schreibgeschützte Kopie
(Plan: `docs/plan/planning/done/wave-009-spec-review/slice-015-review-provisionierung.md`, Bericht:
`docs/reviews/2026-11-30-slice-015.md`, jeweils im Archiv); der Bericht ist byte-gleich zu `bd44583` und zum Eintrag im
`archive.zip` des Repos. Die Berichte im Archiv verlinke ich nicht.

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-02 · Rechner open-iam-w2. Eine Implementer-Datei liegt nicht vor; die
Behauptung sind die gesetzten DoD-Kästchen und §7 des Slice.

**Eingang:**

- Plan §1 bis §8 des Slice (Archiv); Welle `wave-009-spec-review` (Plan und Ergebnisnotiz); `slice-031` und dessen
  Nachschau (Archiv), die Nachschau zu `slice-033` und `slice-034` (Archiv von `wave-010-durchstich`)
- [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
  [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel),
  [LH-FA-28](../../spec/lastenheft.md#lh-fa-28--scim-20-als-provisionierungsziel),
  [LH-FA-29](../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel),
  [LH-FA-30](../../spec/lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-provisionierungsziele),
  [LH-FA-31](../../spec/lastenheft.md#lh-fa-31--jdbc-datenbank-connector-als-provisionierungsziel),
  [LH-FA-44](../../spec/lastenheft.md#lh-fa-44--active-directory-als-provisionierungsziel) auf `89afd60` und heute
- `spec/specification.md` und `spec/architecture.md` auf `89afd60` (`git show`) und heute
- [MR-005](../../harness/conventions/MR-005-spec-review.md), `.harness/skills/reviewer.md` §Spec-Review (heute Version
  8; der Bericht nennt Version 5), `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Ziel-Form: Slice und §Offene
  Risiken, `modul-06-roadmap.md` §Wellen-Closure-Prozedur, `modul-11-verification.md`
- [ADR-0016](../plan/adr/0016-identity-provider-und-provisioning-connector-integration.md),
  [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) und die Belege
  `docs/plan/adr/belege/0018/vault-varianten-2.2.2/`, `ldap-rechte-2.6.16/`, `ldap-refint-2.6.16/`
- Beobachtungs-Register `docs/plan/planning/observations/BEO-ALL/`; `.d-check.yml`; `AGENTS.md` §3

## Urteil

**Die Lieferung ist bestätigt: Der Bericht tut, was die DoD sagt, und seine Angaben halten der Nachprüfung stand.** Alle
28 Findings sind nachgezählt (8 HIGH, 11 MEDIUM, 6 LOW, 3 INFO, wie in Summary und §7), alle sieben Kennungen aus §Bezug
stehen in der Tabelle „Je Kennung“, und von 28 Kurzzitaten im Pfad-Feld stehen 28 wörtlich in der Spezifikation, im
Lastenheft bzw. in der Anleitung auf dem geprüften Stand `89afd60`. Bei sechzehn Findings habe ich die Prämisse gegen
Spezifikation und Belege gelesen; keine ist falsch. Das Review-Gebiet war so groß wie behauptet (3 329 Zeilen
nachgemessen gegen „rund 3344“).

**Keiner der acht HIGH des Berichts ist heute offen.** Jeder ist in `spec/specification.md` bzw. im Lastenheft behoben,
über `slice-031` und, für H-1, über `slice-033` und `slice-034`; die Stellen und Pflichtfälle stehen unten und lösen am
heutigen Stand auf. Die Behebung ist Text der Spezifikation, kein Code, und keine Messung bestätigt sie.

**Von den sieben DoD-Zeilen sind sechs bestätigt, eine ist offen und bleibt offen.** Offen ist die letzte (die drei
Paarungen): Der Plan überlässt sie der Closure der Welle, deren Ergebnisnotiz nennt sie nicht (V-1). Ich habe sie heute
selbst geprüft; Folge-Slice und Register tragen, der Anker-Teil hat nichts zu prüfen. `make gates` hat der Slice ohne
Beleg behauptet; `docs-check` und `baseline-verify` laufen auf dem Closure-Stand und auf dem Stand nach dem Move mit
Exit 0 (V-2). Kein Befund ist HIGH, einer ist MEDIUM (V-1), sechs LOW, vier INFO. **Die Behauptungen ohne Beleg sind
klein: Aufwand, Unabhängigkeit des Review-Laufs und Wortgleichheit der Ablage stehen nur im Slice.**

## DoD je Punkt

| DoD-Zeile | Urteil | Beleg |
|---|---|---|
| **1 Bericht** mit Befund oder Negativbefund je Kennung aus §Bezug, nennt Ungeprüftes | bestätigt | Tabelle „Je Kennung“ Zeilen 102 bis 108: [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung), 25, 28, 29, 30, 31, 44, je mit Findings und Negativzeile; 28 von 28 Findings in mindestens einer dieser Zeilen; „Ungeprüft und Grenzen“ Zeilen 131 bis 142. Einzelproben siehe unten. Vier Vault-Befunde aus `bedfefc`: Tabelle Zeilen 86 bis 91 ordnet sie H-6, M-1, H-7 und H-2, M-2 zu, wie die Nachricht von `bedfefc` sie nennt |
| **2 `make gates` grün** | bestätigt, Beleg fehlte (V-2) | Weder §7 noch ein Commit nennt Lauf, Hash oder Zahl. Nachgeprüft auf `16fc373` und `2ba43c4`: `d-check` (gleicher Digest wie heute) 227 Dateien, 0 Befunde, Exit 0; `baseline-verify` Exit 0. Die Umgebungsprüfungen der Kette (`environment-check`, `environment-check-repo`, `d-check-verify`) habe ich nicht gefahren |
| **3 Review durchgeführt**, Report liegt vor, kein Self-Review | Report bestätigt, Unabhängigkeit nicht belegbar (V-4) | Report in `bd44583` vor der Closure-Notiz `16fc373` vor dem Move `cdedf67`, Name `2026-11-30-slice-015.md` nach `.harness/skills/reviewer.md`. Der Bericht nennt Modell und Skill, nicht Rolle oder Agenten-Typ des Laufs |
| **4 Closure-Notiz** mit Steering-Loop-Lerneintrag | bestätigt, mit V-3 | §7 trägt alle Felder; Lerneintrag „Benannte Spec-Lücke: Die Rechtegrenze prüft allein die Zuordnungen …“ ohne `LH-*`-Kennung |
| **5 Beobachtungs-Register** fortgeschrieben, kein Zähler gesetzt | bestätigt | `BEO-ALL/gebiet-fuer-einen-lauf-zu-gross`, `BEO-ALL/zusage-ohne-prueffall`, `BEO-ALL/umschnitt-verliert-entschiedenes` je mit `observation.md`, `state.md` und `evidence/slice-015.md`; `state.md` führt einen Stand, keinen Zähler. Stand heute: `verkörpert` (5 und 6 Belege), `offen` (1 Beleg). Beleg-Inhalt: V-8 |
| **6 Risiko aus §6** trägt einen Ausgang | bestätigt, Ausgang trägt in der Form (V-5) | Ein Risiko, Ausgang „weiter offen → `BEO-ALL/gebiet-fuer-einen-lauf-zu-gross`“, §7 „Risiken aus §6: weiter offen“; das Verzeichnis liegt und trägt den Beleg |
| **7 Drei Paarungen** getragen | **offen**, Kästchen leer (V-1) | Eigene Prüfung heute: (b) `slice-031` ist eine Datei im Lifecycle (`done/`); (c) alle drei Beobachtungen sind Verzeichnisse mit Beleg; (a) §7 hat kein `liegt in`, nichts zu prüfen. Die Welle-Closure vermerkt die Prüfung nicht |

**Plan gegen Lieferung (§3):** Der Plan nennt genau eine neue Datei, `docs/reviews/<Datum>-slice-015.md`, und „Kein
Code, keine Testdatei“. Die Commits des Slice ändern außerhalb von `docs/` allein `.harness/skills/reviewer.md`, im
Planungs-Commit `c070842`; `spec/` bleibt unberührt (der Leitfaden verbietet Review-Slices die Änderung). Der Slice
ändert keine Datei, die kein Markdown ist, außerhalb der Pfade, die `.claude/agents/verifier.md` ausnimmt; die drei
Durchstich-Belege sind für ihn nicht gefordert. Größe: ein Liefer-Punkt, unter der Grenze von drei.

## Proben am Bericht

| Probe | Ergebnis |
|---|---|
| Zählen der Finding-Zeilen je Kategorie | H-1 bis H-8, M-1 bis M-11, L-1 bis L-6, I-1 bis I-3 = 28; Summary (Z. 145) und §7 sagen dasselbe |
| Kurzzitate im Pfad-Feld, Whitespace normalisiert, gegen `git show 89afd60:<Datei>` | 28 von 28 gefunden (23 `spec/specification.md`, 3 `spec/lastenheft.md`, 2 `docs/user/`) |
| Dieselben Zitate gegen den heutigen Baum | 23 von 28; nicht mehr: H-2, H-6, H-7, M-1, L-6, also die Sätze, die `slice-031` umschrieb |
| Kennungs-Links des Berichts (11) und des Plans (7) gegen die Überschriften von `spec/lastenheft.md` | alle lösen auf |
| H-1, H-4, H-5: Prämisse am alten Stand | `SPEC-452` Nr. 2 e) „Ein `grant` außerhalb von `positiveList` wird nicht beim Vorlegen …“; `AuditEvent` ohne Feld für die Drift, `DRIFT_REPORTED` mit „Anzahl der gemeldeten Zielobjekte“; `SPEC-452` Nr. 2 d) schließt allein `correlation.target`, den Eigentumsnachweis und das Passwort-Attribut aus |
| H-2, H-6, H-7, H-8, M-1, M-2 gegen `vault-varianten-2.2.2/run.out` | V-d6 (Z. 411) „entzogene Entity ist wieder Mitglied: True“; V-f1 P/mit-Grossbuchstaben (Z. 475) „Aenderung der eigenen Entity gelungen“; V-r-3 (Z. 1131 bis 1135) „Entferntes wieder da: True“; V-d10 P (Z. 419) „403->200“; V-t05 P (Z. 187) „NEIN neue Gruppe anlegen“; V-t09b P (Z. 193) „altes Token liest app: 200->200“ |
| H-3 gegen `ldap-rechte-2.6.16/run.out` | Abschnitt C1 „Kennungen ohne refint-Overlay“ steht (Z. 112); die Messzeilen darunter habe ich nicht gelesen |
| L-1, L-3, M-5, M-7, M-8, M-10, I-1 | `SPEC-280`: [LH-FA-28](../../spec/lastenheft.md#lh-fa-28--scim-20-als-provisionierungsziel) bis 31 ohne `SPEC-212`, 25 und 44 mit; `SPEC-093` ohne `checkMapping`; Metriken nur für die Neuberechnung (`SPEC-490`) und `blf.provisioning.derivation.failed`, keine für Aufträge in `QUARANTINED`; `TGT-CT-08` und `AD-E2E-001` bis 013 prüfen keine Abweisung einer Abbildung mit Passwort-Attribut (`AD-E2E-013` prüft die Eskalation am Ziel); „Klassenwechsel“ nur in `SPEC-452` Nr. 2 i) und `SPEC-137`, in keinem Fall; `DRIFT_CHECK_INTERVAL` nur als Zeile in `SPEC-183`; `SPEC-408` Nr. 7 d) (2) „Kein Auftrag entzieht sie“ |
| Prüffragen-Tabelle gegen die Spalte „Quelle“ der Findings | jedes Finding mit P-Nummer steht in der Zeile dieser Prüffrage; L-1 und die INFO tragen keine |
| Budget (§4): Gebiet nachgemessen auf `89afd60` | sieben Abschnitte des Lastenhefts 872 Zeilen, 36 `### SPEC-`-Abschnitte aus `SPEC-280` 2 457 Zeilen, zusammen 3 329 gegen „rund 3344“; 8 Minuten je 1 000 Zeilen ergeben 27, 1,3 HIGH je 1 000 ergeben 4 |

## Die HIGH des Berichts am heutigen Stand

| Finding | Wo heute behoben | Pflichtfall | Urteil |
|---|---|---|---|
| H-1 Entzug scheitert an anderer Änderung | `SPEC-137` Nr. 11 a) bis h), `SPEC-450` Nr. 6 f), `SPEC-239` Nr. 2 mit a) und b); [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) | `TGT-CT-12`, `PROV-E2E-019`, `JDBC-E2E-014`, `POL-E2E-034` | behoben; nach `slice-031` blieb die Abbruchregel in `SPEC-239` (N-H-1), `slice-033` und `slice-034` schlossen sie, heute sagt `SPEC-239` Nr. 2 „führt der Auftrag allein seine Entzüge aus“ |
| H-2 gemeinsame Liste, verlorener Entzug | `SPEC-137` Nr. 12, `SPEC-450` Nr. 6 g) (`lockShared`); [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) q) | `TGT-CT-13`, `PROV-E2E-020` | behoben, Grenze in Nr. 12 d) benannt |
| H-3 LDAP-Verweise ohne `refint` | `SPEC-144` Nr. 8 (Betreiberpflicht, `olcRefintNothing`); [LH-FA-29](../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) f) | `LDAP-E2E-012` | behoben; Messung `ldap-refint-2.6.16` vorhanden, nicht nachgelesen |
| H-4 Meldung ohne Bezug | `SPEC-123` g): `drift { targetId, finding, count?, identityId?, accountRef?, found?, foundAccountRef? }`; [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) o) | `PROV-E2E-018` | behoben; ein Rest für Quellobjekte ohne Identität ist N-M-8 der Nachschau (MEDIUM) |
| H-5 Felder der Abbildung | `SPEC-452` Nr. 2 l): fest gesperrt und freischaltbar je Ziel | `TGT-CT-08`, `PROV-E2E-021` | behoben |
| H-6 eigene Entity bei Vault | `SPEC-212` (Vault-Zeile, Voraussetzung (c): `deny` auf Kennung und Namen), `SPEC-146` Nr. 11 | `CLOUD-E2E-019` | behoben im Text; die Form ist nicht als eine gemessen (V-9) |
| H-7 Zurückschreiben | `SPEC-146` Nr. 9: „ein von ihm entfernter kann zurückkehren“ | im Wortlaut | behoben als benannte Grenze |
| H-8 `metadata` | `SPEC-212` Voraussetzung (b): keine Policy leitet Rechte aus `metadata` von Entity oder Gruppe ab | `CLOUD-E2E-019` | behoben als Betreiberpflicht |

Im Bericht standen H-1 bis H-5 und H-8 ohne Slice; die Nachschau von `slice-031` (Archiv) nennt 26 von 29 HIGH der vier
Berichte als behoben. Für `slice-015` stimmt das mit dem Text von heute überein; ein offenes HIGH aus `slice-015` fand
ich nicht.

## Befunde

### V-1 MEDIUM — DoD-Zeile 7 bleibt offen, ihr Träger vermerkt sie nicht

Der Plan lässt die Paarungen im Repo mit Wellen von der nächsten Welle-Closure prüfen; das Kästchen blieb leer, wie
vorgesehen. Die Ergebnisnotiz von `wave-009-spec-review` hat in „Verifikation“ weder diese Prüfung noch ein Ergebnis
(`modul-06-roadmap.md` Schritt 3: „Zum Schluss alle drei Paarungen prüfen“; die Ergebnisnotiz von
`wave-001-geruest-und-gates` nennt sie). Kein Sensor prüft sie. **Heute geprüft:** (b) `slice-031` liegt im Lifecycle;
(c) die drei Beobachtungen stehen als Verzeichnis im Register und tragen `evidence/slice-015.md`; (a) kein Eintrag mit
`liegt in`, aber der Spec-Lücken-Eintrag trägt keine `LH-*`-Kennung (V-3). Die Substanz hält, der Nachweis stand
nirgends.

### V-2 LOW — `make gates` grün ohne Beleg in der Closure

DoD-Zeile 2 und §5 verlangen den Lauf; §7 sagt zur Prüfung nur „mechanisch nachgezählt; ein eigener Verifikationslauf
fand nicht statt“ und nennt weder Lauf noch Hash. Zwischen Bericht (`bd44583`, 13:15:16) und Closure (`16fc373`,
13:16:08) liegen 52 Sekunden. Nachgeprüft auf `16fc373` und `2ba43c4`: die beiden Gates, die vom Inhalt abhängen, sind
grün (siehe DoD-Tabelle); die drei rechnerabhängigen habe ich nicht gefahren. Bestätigt für den Inhalt, nicht für die
Kette.

### V-3 LOW — Lerneintrag als Spec-Lücke ohne `LH-*`-Kennung

§7 führt „Steering-Loop-Eintrag: Benannte Spec-Lücke …“ ohne `liegt in` und ohne Kennung der Anforderung
([LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) e)). `grundlagen-traceability.md` §Herkunfts-Anker: Die
benannte Spec-Lücke trägt kein `liegt in` und ist verkörpert, ihr Gegenstück ist die `LH-*`-Kennung. Ohne sie ist der
Eintrag nach der Paarung (a) „gezählt, nicht verkörpert“, und die Spezifikation, in der die Lücke steht, ist nicht
auffindbar. Die Nennung von `slice-031` ersetzt sie nicht.

### V-4 LOW — Unabhängigkeit des Review-Laufs und Wortgleichheit der Ablage nicht belegbar

DoD-Zeile 3 verlangt Rollenwechsel und „kein Self-Review“. Der Bericht sagt „ein Lauf“, nennt Modell und Skill-Version,
aber weder Rolle noch Agenten-Typ; die Ablage lag bei der „ausführenden Session“, also bei der Session des Slice
(Verantwortlich: Claude Code). „Wortgleich bis auf die Anweisung zur Ablage“ lässt sich nicht prüfen, die Ausgabe des
Laufs liegt nicht vor. Der Inhalt widerlegt die Unabhängigkeit nicht (die Findings sind gegen die Spezifikation belegt);
bestätigt ist sie am Artefakt nicht.

### V-5 LOW — Risiko-Ausgang „weiter offen“, obwohl der Eintritt im eigenen Beleg steht

§6: „Das Gebiet ist für einen Review-Lauf zu groß; Befunde bleiben unentdeckt“. Der Bericht führt ungelesene Abschnitte
(`SPEC-067`, `095`, `120`, `121`, `150`, `202`, `401`, `407`, `485`), und der Beleg unter
`gebiet-fuer-einen-lauf-zu-gross/evidence/slice-015.md` sagt „Ein Lauf ließ Teile des Gebiets ungelesen“. Das ist der
Eintritt; Modul 5 nennt dafür „eingetreten“ mit Carveout oder Folge-Slice. Die Form ist erfüllt (eine geschlossene
Menge, ein auflösbares Register-Ziel), und das Register hat die Folge gezogen (Stand `verkörpert`, Leitfaden „Budget und
Ende“ Nr. 1). Ob der Ausgang trägt, ist Urteil: Er trägt, aber „weiter offen“ sagt weniger als der Beleg.

### V-6 LOW — Aufwand ohne Messung, Vergleich uneinheitlich

§7: „15 Agentenminuten gegen 27 je Gebiet für Prüfung und Korrektur“. Eine Messung nennt der Slice nicht; die Zeit
zwischen Anspruch (`72874bb`, 12:38:30) und Bericht (`bd44583`, 13:15:16) beträgt 36 Minuten 46 Sekunden für vier
gleichzeitige Läufe. §4 setzt die 27 als Aufwand für das Gebiet an, `slice-031` rechnet die zweite Hälfte der
Gebietsbudgets für die Korrektur; gegen die halbe Schätzung (13,5) läge die Prüfung darüber, gegen die ganze darunter.
Welche Lesart gilt, sagt der Slice nicht.

### V-7 LOW — Form des Berichts und des Plan-Kopfs gegenüber Leitfaden und Vorlage

- Die Spalte „Quelle“ trägt vor der Kennung die Prüffrage (`P1 ·`); das Schema nennt ADR-ID, `LH-*`-ID, Hard-Rule-Name
  oder „Maintainability“.
- Der Befund soll 1 bis 2 Sätze tragen; H-1 und H-3 haben vier.
- H-6 endet mit „`deny` auf die eigene Entity verhinderte es“, ein Hinweis auf die Korrektur; der Leitfaden schließt
  Lösungsvorschläge aus.
- Die Spalte „Negativbefund (gelesene Stellen)“ nennt Themen, keine Stellen; das ist nicht nachzulesen.
- Bei neun Findings (H-2, H-3, H-5, H-6, H-7, H-8, L-1, L-6, M-11) weicht die Zeile unter „Je Kennung“ von der Spalte
  „Quelle“ ab (etwa H-3 unter [LH-FA-29](../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel), nicht unter
  05); keines fällt aus der Tabelle.
- Der Plan-Kopf umschreibt „Berührte Spec-Stellen“ („die Abschnitte …, die die Rückverfolgbarkeit … zuordnet“), statt
  die Kennung `SPEC-280` zu nennen; Modul 5 verlangt die Kennung, wo das Ziel eine trägt.

### V-8 INFO — Register-Beleg nennt eine Teilmenge

`zusage-ohne-prueffall/evidence/slice-015.md`: „Fünf Zusagen zu Zielsystemen hatten keinen Prüffall.“ Das sind M-7 bis
M-11. Die Prüffrage 4 des Berichts führt zusätzlich H-1, H-2, H-3, H-5 und H-8 „ohne Fall“. Der Zähler bleibt (eine
Datei je Vorgang); der Wortlaut des Belegs ist enger als der Bericht.

### V-9 INFO — Was die Behebung nicht belegt

Die acht HIGH sind im Text behoben; ein Code-Lauf oder eine Messung dazu existiert nicht, die Pflichtfälle sind
Spezifikation. Die Nachschau (Archiv) nennt für Vault (N-I-2), dass Variante N mit `deny` nicht als eine Form gemessen
ist, und für H-4 den Rest N-M-8. M-6 (`SPEC-451` Nr. 3 gegen `SPEC-225` Nr. 3 b), zwei Lesarten von „unbekannter
Ausgang“) führt laut Ergebnisnotiz der Welle kein Slice; ob sie heute noch gilt, habe ich nicht geprüft.

### V-10 INFO — Negativzeilen tragen nur so weit wie „Ungeprüft“

Die Zeile zu [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) nennt „Fehlerklassen, … Lieferung: ohne
weiteren Befund“; `SPEC-280` ordnet dieser Kennung `SPEC-120`, `121`, `202`, `401`, `407`, `485` und `067` zu, die der
Bericht selbst als nicht oder nur in Zeilen gelesen führt. Der Bericht sagt das offen („Nicht jeder Satz der sieben
Anforderungen einzeln gegen ein Kriterium gehalten“). Eine Negativzeile ist hier „nicht gefunden“, nicht „frei von
Befund“.

### V-11 INFO — Gebiet über der heutigen Grenze

3 329 Zeilen liegen über der Grenze von 3 000 im Leitfaden („Budget und Ende“ Nr. 1, Version 8). Der Skill hatte auf
`89afd60` Version 5 und die Regel nicht; sie ist Folge dieses Laufs (Register, `verkörpert seit wave-009-spec-review`).
Der Plan nannte das Risiko vorab (§6). Keine Verletzung.

## Was die Selbstbestätigung wert war

Sechs gesetzte Kästchen, ein leeres. **In der Sache sind alle sechs richtig:** Der Bericht liefert, was die DoD sagt;
die Nachzählung („mechanisch nachgezählt“) hält; Register, Closure-Notiz und Risiko-Ausgang liegen vor und lösen auf.
Das leere Kästchen war ehrlich leer. Belegt war wenig: Für `make gates`, den Aufwand und die Unabhängigkeit des Laufs
stand allein die Behauptung, und der Satz „ein eigener Verifikationslauf fand nicht statt“ war richtig und hat nichts
verdeckt. Die Nachprüfung findet keinen Fehler in der Lieferung, sondern Lücken in den Belegen (V-2, V-4, V-6) und in
der Form (V-3, V-7); die einzige DoD-Zeile ohne Träger ist V-1.

## Nicht geprüft

- Kein `make gates`, kein Docker-Lauf (Auftrag). Von der Gate-Kette des Closure-Stands fuhr ich `docs-check` und
  `baseline-verify` auf einem Export von `16fc373` und `2ba43c4`; `environment-check`, `environment-check-repo` und
  `d-check-verify` nicht.
- Von den 28 Findings habe ich die Prämisse bei sechzehn gegen Spezifikation oder Beleg gelesen (H-1, H-2, H-4 bis H-8,
  M-1, M-2, M-5, M-7, M-8, M-10, L-1, L-3, I-1), den Rest nur auf die Fundstelle. Die Kategorie und die Klasse jedes
  Findings habe ich nicht neu beurteilt.
- Keine Messung nachgefahren: `vault-varianten-2.2.2`, `ldap-rechte-2.6.16` und `ldap-refint-2.6.16` nur in den
  genannten Zeilen gelesen, `probe.py` nicht.
- Nicht nachgelesen, ob der Bericht über seine Negativzeilen hinaus Befunde in den ungelesenen Abschnitten (V-10)
  übersehen hat; das wäre ein neues Review.
- Die Nachschau zu `slice-031` und die zu `slice-033` und `slice-034` habe ich gelesen, ihre Befunde nicht neu geprüft;
  die Behebung der HIGH habe ich am heutigen Text bestätigt, nicht an ihrem damaligen Stand.
- Die Angaben zu Rolle, Agenten-Typ und Laufzeit des damaligen Review-Laufs: keine Erfassungsdaten im Repo.
- M-6 und die übrigen MEDIUM, LOW und INFO des Berichts: ihre Auflösung ist nicht Teil dieser DoD.
