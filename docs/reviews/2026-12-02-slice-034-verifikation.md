# Verifikation slice-034: Grenze der Verweis-Funktionen und Rücknahme — 2026-12-02

**Vorbehalt:** Auftraggeber w3 hat slice-034 nicht gebaut und nicht reviewt. Der Git-Verlauf belegt das weder noch
widerlegt er es: Alle zwölf Commits des Slices (`be99da0` bis `de66a9e`, Closure am 2026-11-30) tragen den Autor
`pt9912`, keinen `Co-Authored-By`-Vermerk und keine Rechnerangabe; die beiden Review-Reports nennen das Modell
(`claude-sonnet-5-5`) und „die ausführende Session“, keinen Rechner. Andere Läufe tragen den Rechner im Commit-Text
(„Reviewer-Lauf auf open-iam-w3“), die von slice-034 nicht. Der Vorbehalt ruht allein auf der Aussage des Auftraggebers.
Gegenläufig ist belegt: Die Closure-Notiz der Welle `wave-010-durchstich`, die slice-034 am 2026-12-02 archivierte,
nennt als Verantwortlichen „Claude Code (Planner, open-iam-w3)“. Dieser Lauf hat keine Einschätzung des Slices oder
seiner Reports übernommen; jede Aussage unten steht auf dem Stand von `main` (`7b184e2`) oder auf dem Closure-Stand
`de66a9e`.

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`), nachträglich. Geprüft wird gegen DoD (§2), Plan
(§1, §3, §6) und Spezifikation, nicht gegen den Diff; das hat das Review getan. Der Slice wurde ohne Verifikation
geschlossen (§7: „Ein eigener Verifikationslauf fand nicht statt“); die Kästchen der DoD hat der Slice selbst gesetzt.

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-02 · Rechner open-iam-w3, Arbeitsbaum `open-iam-verif-034`.

**Eingang:**

- Slice-Plan slice-034 §1 bis §8 im Stand der Closure (aus `docs/plan/planning/done/wave-010-durchstich/archive.zip`;
  Byte-Vergleich mit der entpackten Kopie des Auftrags: gleich), Plan slice-033 und slice-035 zum Vergleich.
- Review `2026-11-30-slice-034.md` (2 HIGH, 6 MEDIUM, 2 LOW, 3 INFO, Verdikt „Blockierend“) und Nachschau
  `2026-11-30-slice-033-und-slice-034-nachschau.md` (0 HIGH, 2 MEDIUM, 4 LOW, 2 INFO, „Nicht blockierend“); beide
  liegen im Archiv der Welle und dort byte-gleich mit den Kopien des Auftrags.
- Lastenheft 0.93.0, `spec/specification.md`, `spec/architecture.md`,
  [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) (Status `Proposed`),
  `docs/user/ziele-und-quellen.md`, `docs/user/betrieb-rechte-im-ziel.md`,
  `docs/user/eigenen-adapter-schreiben.md`, `docs/user/pseudonymisierung.md`, Beobachtungs-Register
  `BEO-ALL/korrektur-erzeugt-neue-luecke`, Closure-Notiz der Welle.
- [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
  [LH-FA-29](../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) (Bezug des Plans).

## Urteil

**DoD bestätigt: teilweise.** In der Sache sind die drei Liefer-Punkte umgesetzt: Die Grenze der Verweis-Funktionen,
die eine Definition des Entzugs (auch für die Rücknahme eines Werts) und die erweiterte Sperrliste für `ldap` stehen in
Lastenheft, Spezifikation, ADR und Anwenderdoku, mit Pflichtfällen. Die Vermutung des Operators, abgehakte Punkte
seien nicht umgesetzt, trifft für die Liefer-Punkte **nicht** zu. Nicht belegt ist, was die Kästchen sonst behaupten:

- `make gates` grün hat keinen dauerhaften Beleg; reproduzierbar ist allein `make docs-check` am Closure-Stand (V-3).
- Das Kästchen der drei Paarungen blieb ungesetzt, und die Closure der Welle hält ihre Prüfung nicht fest (V-2).
- Das Ziel „wirken nicht über die Grenze eines Mandanten“ gilt nur bei überschneidungsfreier Festlegung; der Rest ist
  ohne dokumentierte Entscheidung des Nutzers akzeptiert (V-1, MEDIUM).
- Vier LOW der Nachschau und eine INFO haben keinen Ausgang (V-4).

Kein HIGH. Die Durchstich-Targets sind nicht verlangt: Der Slice ändert allein Markdown unter `docs/` und `spec/`
(geprüft mit `git diff --name-only be99da0~1 de66a9e`), und §3 sagt „Kein Code, keine Testdatei“.

## DoD je Punkt

| DoD-Punkt | Urteil | Beleg |
|---|---|---|
| Verweis-Funktionen auf Basen begrenzt, die nicht der Aufrufer festlegt; Audit nennt, wessen Verweise wo entfernt wurden; Pflichtfälle, darunter zwei Mandanten in einem Verzeichnis | bestätigt, mit V-1 und V-5 | s. unten, Absatz 1 |
| Rücknahme eines Werts läuft wie ein Entzug; `SPEC-239` und `SPEC-137` bestimmen den Entzug gleich; Pflichtfälle | bestätigt | s. unten, Absatz 2 |
| Sperrliste für `ldap` führt Felder für Anmeldegeheimnis und Gültigkeit, samt Pflichtfall | bestätigt | s. unten, Absatz 3 |
| `make gates` grün | teilweise (V-3) | s. unten, Absatz 4 |
| Review durchgeführt, Report liegt vor | bestätigt; Ausgang der Nachschau-Befunde teilweise (V-4) | s. unten, Absatz 5 |
| Doku-Update in `docs/user/` | bestätigt | s. unten, Absatz 6 |
| Closure-Notiz mit Steering-Loop-Lerneintrag | bestätigt, mit V-1 | s. unten, Absatz 7 |
| Beobachtungs-Register fortgeschrieben | bestätigt | s. unten, Absatz 8 |
| Jedes Risiko aus §6 trägt einen Ausgang | bestätigt | s. unten, Absatz 9 |
| Die drei Paarungen sind getragen | nicht bestätigt (V-2) | s. unten, Absatz 10 |

**1. Verweis-Funktionen.** `SPEC-501` Nr. 4 a) bis e): Die Such- und Konto-Basen legt allein der Betreiber in den
`settings` der Zielbindung fest (`referenceSearchBaseDns`, `referenceAccountBaseDns`); fehlen sie, ist es
`CONNECTOR_CONFIGURATION_INVALID` ohne Verbindung. Jede Basis des Aufrufs und `formerDn` müssen darin liegen, sonst
`ACCESS_DENIED`; „liegt in“ ist `within` nach RFC 4514, nie als Textende. Ein Name mit `=` ist
`SCHEMA_VALIDATION_FAILED`, Attributbezeichnungen sind geprüft, die Höchstzahl ist `SPEC-503` (1000, in der Tabelle der
Defaults). Der Weg über den Namen, den das Review als H-2 fand, ist damit geschlossen: `formerNames` nimmt keinen
Distinguished Name. Audit: `SPEC-501` Nr. 7 führt `accountRef`, `entryRef` und `valueRef` als Suchwerte (Schlüssel
`keyId`), ohne Namen, ohne ungeprüften Text, auch bei Aufrufen ohne Berechtigung; ohne Schlüsselverwaltung wird nichts
entfernt. Pflichtfälle: `REF-CT-03` (`within`), `LDAP-E2E-013` und `-014` (Audit, Abweisungen), `LDAP-E2E-015` (zwei
Mandanten in einem Verzeichnis, getrennte Teilbäume, gemeinsame Gruppe, DN als Name in vier Schreibweisen, Alias,
Bindung ohne Festlegung), `SEC-83` und `THR-060`; im Lastenheft die Kriterien „Negative (Grenze des Mandanten)“ und
„Boundary (Audit des Entfernens)“ bei [LH-FA-29](../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel).
Gelesen, nicht ausgeführt: Es gibt keinen Code; die Fälle sind Zeilen der Spezifikation.

**2. Rücknahme als Entzug.** `SPEC-137` Nr. 11 definiert „Entzug“ einmal: Deaktivieren, Löschen, Entziehen einer
Zuordnung und Entfernen eines Werts aus einem freigeschalteten Feld; „jede Stelle, die von einem Entzug in einem Ziel
spricht, meint diese vier“. `SPEC-239` Nr. 2 verweist in a) und b) darauf („Entzug bestimmt SPEC-137 Nr. 11“) und
nennt die zurückgenommenen Werte; `SPEC-119` Nr. 3 und `SPEC-450` Nr. 2 d) sowie Nr. 6 f), `SPEC-382` Nr. 5 g) und
`SPEC-340` verweisen auf dieselbe Nummer. Eine Suche nach den alten Aufzählungen („Deaktivieren, Löschen und Entziehen
einer Zuordnung“) in `spec/` und `docs/user/` findet keine zweite Definition;
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) trägt die vier Arten,
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) verweist auf p).
Pflichtfälle: `TGT-CT-12` (acht Fälle, auch Abgleichsmerkmal und Kennzeichen, einschränkendes Feld, Wert ohne
Nachfolger), `PROV-E2E-019`, `POL-E2E-034` (Rückführung verweigert oder nicht auswertbar). Die Ausnahme der
einschränkenden Felder steht in `SPEC-452` Nr. 2 l) (5) und im Lastenheft p); `UntagUser` steht in `SPEC-206` Nr. 1.

**3. Sperrliste `ldap`.** `SPEC-452` Nr. 2 l), Zeile `ldap`: `authPassword` (Anmeldung), `pwdStartTime`, `pwdEndTime`
und `shadowMax` (Zustand) stehen in der Spalte „Fest gesperrt“, dazu weitere Samba-, Kerberos- und Password-Policy-
Felder; die Zeile `active-directory` und die Anwenderdoku stimmen überein (Zeichenvergleich der vier Namen in
Spezifikation und `docs/user/ziele-und-quellen.md`). Pflichtfall `TGT-CT-08` verlangt je Ziel und je Feld beider Spalten
eine Abbildung ohne Freischaltung. Ob die Felder im Schema stehen und richtig eingeordnet sind, ist nicht geprüft (I-3).

**4. `make gates`.** Im Slice steht kein Beleg: kein Lauf in §7, kein Commit-Text, kein Stempel; die beiden Reports
sagen ausdrücklich „Kein Gate-Lauf“. Der Gate-Nachweis `.harness/state/gates-passed.*` liegt nicht im Repo. Dieser Lauf
hat auf einer Wegwerfkopie von `de66a9e` (dem Closure-Commit nach `slice-mv`) `make docs-check` gefahren:
`241 Datei(en) geprüft, 0 Befund(e)`. Das ist das einzige Gate der Kette, das Dokumente liest; die übrigen
(`test`, `architecture-check`, `solid-check`, Pins, Stempel) lesen weder `docs/` noch `spec/`. Ein Volllauf wurde
auftragsgemäß nicht gefahren. Bestätigt ist damit die docs-relevante Teilmenge, nicht der ganze Satz (V-3).

**5. Review.** Beide Reports liegen vor, in `docs/reviews/` der Closure und heute im Archiv der Welle (die Kurzfassungen
wurden bei der Archivierung entfernt). Das Review war ein getrennter Lauf („Ein Lauf, kein Folgelauf“), die Nachschau
begrenzt („Danach wird nichts mehr korrigiert“). Ausgang je Befund, an `main` gelesen:

- H-1 (alte Entzugsdefinition in `SPEC-239`): behoben, siehe Absatz 2.
- H-2 (DN als Name): behoben, siehe Absatz 1 (Nr. 4 d), `SEC-83`, `LDAP-E2E-015`).
- M-1 bis M-6, L-1, L-2: behoben, Fundstellen laut Nachschau; an Stichproben gelesen (Nr. 4 e), Nr. 7 a) bis e),
  `TGT-CT-12` Fälle 6 bis 8, `PROV-E2E-019`).
- Nachschau N-M-1 (Sperrliste ohne Mindestumfang) und N-M-2 (Entzug bei Tresorausfall): Ausgang `slice-035`, in `done/`;
  im Lastenheft 0.91.0 und in `SPEC-239` Nr. 2 c) und d) sichtbar.
- Nachschau N-L-1 bis N-L-4, N-I-2: kein Ausgang, siehe V-4. N-I-1 (`slice-033` ohne `Gegenstand:`): behoben,
  `slice-033` trägt „übernommen von `slice-034`“.

**6. Doku.** Vier Dateien unter `docs/user/` im Diff des Slices; Inhalt stimmt mit der Spezifikation überein:
Festlegung der Basen und der Überschneidungs-Hinweis (`ziele-und-quellen.md`, „Überschneidungen zwischen Mandanten
erkennt das Framework nicht“), Namen mit `=`, Höchstzahl 1000, Fehlercodes, Rücknahme eines Werts, Rechte des
Verweiskontos je Mandant mit Prüfung am Verzeichnis selbst (`betrieb-rechte-im-ziel.md`).

**7. Closure-Notiz.** Alle Zeilen da; der Lerneintrag („Benannte Spec-Lücke: Mindestumfang der Feldsperre im
Lastenheft (slice-035)“) trägt einen Folge-Slice, der existiert und in `done/` liegt. Zur Aussage „Rückführungs-Trigger
aus §4 nicht gezogen“ siehe V-1.

**8. Register.** `evidence/slice-034.md` liegt in `BEO-ALL/korrektur-erzeugt-neue-luecke` (Vorgang, Fund), kein Zähler
gesetzt; die Notiz in §7 nennt es.

**9. Risiken.** Ein Risiko in §6, Ausgang „entfallen: Die Grenze steht in der Spezifikation, bevor ein Slice die
Funktionen baut“. Stimmt: `SPEC-501` Nr. 4 steht, ein Slice für den Bau existiert nicht. Kein Risiko ohne Ausgang.

**10. Paarungen.** Das Kästchen steht in der Closure-Fassung auf `[ ]`; der Plan nennt als Träger „die nächste
Welle-Closure“. Die Closure-Notiz von `wave-010-durchstich` nennt `slice-033` bis `slice-035` nur beim Archiv und
enthält kein Wort „Paarung“ für sie. In der Sache sind die drei Glieder da (Folge-Slice `slice-035` in `done/`, Register
`evidence/slice-034.md`; ein Anker wird nicht behauptet, weil nichts verkörpert wurde). Dokumentiert geprüft hat es
niemand (V-2).

## Plan gegen Stand (§3)

| Plan-Zeile | Stand auf `main` |
|---|---|
| `spec/lastenheft.md` | Version 0.90.0 im Slice; Basen, Audit, eine Entzugsdefinition, Grenze der gesperrten Felder: vorhanden (heute 0.93.0) |
| `SPEC-501`, `SPEC-357`, `SPEC-440`, `SPEC-364`, `SPEC-503` | alle im Diff des Slices; Basen heute in `OperatorDeclarations.targetSettings` (späterer Nachzug), `SPEC-501` Nr. 4 a) nennt `referenceScope` als Sammelname |
| `SPEC-137`, `SPEC-239`, `SPEC-119`, `SPEC-340`, `SPEC-382`, `SPEC-450` | alle im Diff; Inhalt stimmt mit Absatz 2 |
| `SPEC-452` | `ldap`, `active-directory`, `google`; freischaltbare und einschränkende Felder: vorhanden |
| `SPEC-206` | `UntagUser` in Nr. 1 |
| Pflichtfälle `REF-CT-03`, `TGT-CT-08`, `TGT-CT-12`, `LDAP-E2E-013` bis `-015`, `PROV-E2E-019`, `POL-E2E-034`, `SEC-83` | alle da, Orakel decken die Aussagen |
| `spec/architecture.md`, [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md), `docs/user/` | `ARC-112` nennt die Basen aus der Betreiberbindung; die ADR trägt neue Entscheidungen (Nr. 29 bis 31, Optionstabellen, Folgen) und bleibt `Proposed`; Anwenderdoku s. Absatz 6 |

Außerhalb der Tabelle im Diff: `SPEC-120`, `SPEC-350`, `SPEC-280`, `SPEC-057`, `SPEC-399`, `SPEC-113`, `SPEC-152`,
`SPEC-155` (Fehlercodes, Rückverfolgbarkeit, Testkatalog, Bedrohungsregister `THR-060`) — Folgepflege der genannten
Stellen, kein Umfang über den Plan hinaus. `slice-031` (zwei Zeilen), `slice-033` und die Roadmap sind im Diff,
beides mit dem Plan vereinbar („Übernimmt: slice-033“). Kein Code, keine Testdatei.

## Befunde

| ID | Kategorie | Befund |
|---|---|---|
| V-1 | MEDIUM | Ziel des Slices nur bei überschneidungsfreier Festlegung erfüllt; der Rest ist ohne belegte Entscheidung akzeptiert |
| V-2 | LOW | Kästchen „drei Paarungen“ ungesetzt; die Welle-Closure hält die Prüfung nicht fest |
| V-3 | LOW | `make gates` grün ohne dauerhaften Beleg; nur `make docs-check` am Closure-Stand reproduziert |
| V-4 | LOW | Nachschau-Befunde N-L-1 bis N-L-4 und N-I-2 ohne Ausgang; vier stehen an `main` unverändert |
| V-5 | LOW | `accountRef` beim Entfernen allein nach Namen: Orakel und Festlegung lesen sich verschieden |
| I-1 | INFO | Bewusstes Brechen: `make docs-check` bleibt grün, wenn die Grenze der Basen aus `SPEC-501` fehlt |
| I-2 | INFO | Rollen-Unabhängigkeit des Slices nicht aus dem Verlauf belegbar (Vorbehalt oben) |
| I-3 | INFO | Einordnung der Felder je Schema weiterhin nicht gegen die Schemata gehalten |
| I-4 | INFO | Die Reports liegen nur noch im Archiv; Verweise darauf sind Kennungen |

### V-1 — Ziel nur bei überschneidungsfreier Festlegung; Restfall ohne belegte Entscheidung

- **Kategorie:** MEDIUM (Abweichung zwischen Ziel in §1 und Stand; Entscheidungsgrundlage fehlt).
- **Quelle:** slice-034 §1 „Ziel: Die Verweis-Funktionen wirken nicht über die Grenze eines Mandanten“, §4
  Rückführung `in-progress` → `open`, §7 „Freigaben des Nutzers“.
- **Pfad:** `spec/specification.md` · `SPEC-501` Nr. 9 „In einer festgelegten Suchbasis, die auch Verweise eines anderen
  Mandanten führt, finden und entfernen berechtigte Principals auch diese: nach Namen jeden“;
  [LH-FA-29](../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) h) „Nicht zugesagt ist, dass das System
  Überschneidungen der Festlegungen verschiedener Mandanten erkennt“.
- **Befund:** Die DoD-Zeile ist erfüllt (Basen allein durch den Betreiber), das Ziel nicht ganz: Nennt der Betreiber
  eine gemeinsame Gruppe für zwei Mandanten, entfernt ein Principal von A Mitgliedschaften nach Namen (`memberUid`),
  die B gehören. Das ist als Grenze ausgeschrieben, in der Anwenderdoku mit Warnung, im Lastenheft als „nicht
  zugesagt“ und in [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) als akzeptierte Grenze mit
  Trigger. Aber: Die ADR ist `Proposed`, und §7 hält keine Entscheidung des Nutzers dazu fest. Das Review hielt in
  I-3 genau diese Entscheidung offen („zuständig: ausführende Session bzw. Nutzer“); §4 nennt „Eine neue
  Zusage im Lastenheft ist nötig und nicht entschieden“ als Grund zur Rückführung, und §7 stellt fest, der Trigger sei
  „nicht gezogen“, ohne die Entscheidung zu nennen. Belegt sind allein „ein eigener Slice“ (§1) und die als Empfehlung
  angenommene Aufnahme von N-M-4 und N-M-6 („Bitte nicht unötig pausieren“). Die Nachschau empfahl außerdem, N-M-1
  dem Nutzer vor der Closure vorzulegen; dessen Entscheidung fiel erst am 2026-12-01 in `slice-035`, einen Tag nach
  der Closure. Der Endstand (Lastenheft 0.91.0) ist heil; die Closure am 2026-11-30 stand ohne diese Entscheidung.
- **Fehlerszenario:** Zwei Mandanten teilen ein Verzeichnis und eine Gruppe; der Betreiber folgt dem Muster der
  Anleitung. Ein Principal von A entfernt B's Namensverweise; die Zusage zur Mandantentrennung
  ([LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), „Berechtigungen gelten je
  Mandant“) ist für die Daten im Ziel an dieser Stelle zurückgenommen, ohne dass das Lastenheft es dort nennt.
- **verifizierbar:** nein (Entscheidung, kein Test).

### V-2 — Paarungen ungesetzt, Prüfung nicht festgehalten

- **Kategorie:** LOW (DoD-Punkt formal nicht erfüllt, in der Sache getragen).
- **Quelle:** slice-034 §2 letzter Punkt.
- **Befund:** Siehe Absatz 10. Das Kästchen blieb `[ ]`, und die Closure-Notiz der Welle belegt die Prüfung für
  `slice-034` nicht. Nachholbar ohne Änderung am Slice: ein Satz in einer Folge-Closure.
- **verifizierbar:** ja (Absatz 10 trägt die drei Glieder).

### V-3 — `make gates` ohne dauerhaften Beleg

- **Kategorie:** LOW.
- **Quelle:** slice-034 §2 „`make gates` grün“, §5.
- **Befund:** Siehe Absatz 4. Bestätigt ist `make docs-check` am Closure-Commit (0 Befunde), nicht der ganze Satz.
  Nicht erneut gefahren, weil der Auftrag es ausschloss und der Slice keine Datei liest, die die übrigen Gates lesen.
- **verifizierbar:** nein für den Stand von damals; heute `make docs-check` grün auf `main` (`509 Datei(en)
  geprüft, 0 Befund(e)`).

### V-4 — Nachschau-Befunde ohne Ausgang

- **Kategorie:** LOW.
- **Quelle:** Nachschau, Tabelle „Neue Findings“; slice-035 §1 „Die LOW der Nachschau — sie bleiben im Bericht“.
- **Befund:** Weder `slice-034` §7 noch `slice-035` führt N-L-1 bis N-L-4 oder N-I-2 mit einem Ausgang (Slice,
  Entscheidung, entfallen). An `main` gelesen stehen sie noch: N-L-1 (`SEC-24` (e) sagt „vor dem Zielaufruf“ ohne den
  Vorbehalt der Aufträge mit Entzug nach `SPEC-239` Nr. 2), N-L-2
  ([LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) „Boundary (Entzug ohne Erlaubnis)“: „wirkt jeder
  Entzug im Ziel“ ohne Vorbehalt für Werte, die das Ziel nicht ohne Nachfolger entfernt), N-L-3 (`SPEC-501` Nr. 7 d):
  über 1000 References fehlt `references`, das Lastenheft nennt die Ausnahme nicht), N-L-4
  (`docs/user/betrieb-rechte-im-ziel.md`, Schritt 3 prüft das Hinzufügen eines Werts in der eigenen Basis nicht).
  N-I-2 (Auflösung ohne eigenes Kriterium) steht ohne Antwort.
- **verifizierbar:** ja (je Stelle an `main`).

### V-5 — `accountRef` beim Entfernen allein nach Namen

- **Kategorie:** LOW.
- **Quelle:** [LH-FA-29](../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) h) „auch beim Entfernen
  allein nach Namen“.
- **Pfad:** `spec/specification.md` · `SPEC-501` Nr. 7 a) „`accountRef` ist der Suchwert von `formerDn`“;
  `LDAP-E2E-013` „deren `accountRef`, `entryRef` und `valueRef`, auch allein nach Namen“.
- **Befund:** Ohne `formerDn` hat `accountRef` keinen Wert; „wessen“ trägt dann allein `valueRef` in der Form `NAME`.
  Das genügt der Zusage, aber das Orakel von `LDAP-E2E-013` verlangt in seinem Wortlaut auch ein `accountRef` für
  diesen Fall. Eine Umsetzung kann beides lesen.
- **verifizierbar:** nein.

### I-1 — Bewusstes Brechen

Für einen Test gilt Modul 11 §Bewusstes Brechen; hier gibt es keinen, die Pflichtfälle sind Zeilen. Die engste Probe
auf die Aussage „`make gates` grün belegt die Punkte 1 bis 3“: Auf einer Wegwerfkopie von `main` wurden die Punkte a)
bis d) von `SPEC-501` Nr. 4 (Festlegung, Basen, `within`, kein DN als Name) gelöscht. `make docs-check` meldete danach
weiter `509 Datei(en) geprüft, 0 Befund(e)`. Das Gate schützt die Form, nicht diese Aussagen; sie hält allein das
Review. Das ist kein Mangel dieses Slices, aber der Grund, warum V-3 den Punkt nicht trägt.

### I-2 — Unabhängigkeit

Siehe Vorbehalt. Das Review ist ein getrennter Lauf, nach eigener Angabe „auftragsgemäß nicht selbst geschrieben“;
die ausführende Session legte den Text wortgleich ab. Ob diese Session die des Implementers war, steht nirgends.

### I-3 — Schemata

Die Felder der Sperrliste und der Spalten „Freischaltbar“ und „einschränkend“ stammen nach dem Review und
[ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) aus Schemawissen „ohne Beleg im Repository“.
Dieser Lauf hat sie ebenfalls nicht gegen die Schemata gehalten (Nr. 2 l) (4) der Spezifikation sagt es selbst).
DoD 3 ist bestätigt als „die genannten Felder stehen, mit Pflichtfall“, nicht als „die Einordnung stimmt“.

### I-4 — Ablage

Auf `main` liegen unter `docs/reviews/` keine Dateien zu slice-034; sie stehen in
`docs/plan/planning/done/wave-010-durchstich/archive.zip`. Das entspricht der Archivierung der Welle, und der Inhalt
ist byte-gleich mit den Kopien des Auftrags. Die DoD-Zeile „Report unter `docs/reviews/` liegt vor“ gilt damit
für den Stand der Closure.

## Nicht geprüft

- Kein Volllauf und kein `make gates`; `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg`
  nicht (nicht verlangt, der Slice ändert allein Markdown).
- Keine Messung gegen ein Verzeichnis; die Aussagen über LDAP, Samba und Kerberos stammen aus der Spezifikation.
- Nicht jede Fundstelle der Review-Behebungen: Stichproben zu M-1 bis M-6 und L-1; die Nachschau hat sie gelesen.
- Die Frage, ob die Zusage in [LH-FA-29](../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) h) die
  richtige ist („Bauen wir das Richtige?“): Sache des Validators.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 (V-1) |
| LOW | 4 (V-2 bis V-5) |
| INFO | 4 (I-1 bis I-4) |

## Verdikt

**DoD bestätigt: teilweise.** Die drei Liefer-Punkte sind umgesetzt und belegt; kein abgehaktes Kästchen verdeckt
fehlende Spec-Arbeit. Nicht bestätigt sind die Kästchen „`make gates` grün“ (nur die docs-relevante Teilmenge) und
„drei Paarungen“, und das Ziel der Mandantengrenze ist an einem ausgeschriebenen Restfall offen, dessen Annahme kein
Beleg einer Entscheidung trägt. Der Slice kann so bleiben, wie er ist; V-1 braucht eine Antwort des Nutzers (bestätigen
und in [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) bei der Annahme tragen, oder
Folge-Slice),
V-4 braucht je Punkt einen Ausgang.
