# Slice slice-032-ldap-objektklassen: Zusätzliche Objektklassen für LDAP-Einträge

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-29](../../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel);
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md).

**Berührte Spec-Stellen:** `SPEC-452`, `SPEC-144`, `SPEC-145`, `SPEC-139`, `SPEC-450`, `SPEC-408`, `SPEC-152`,
`SPEC-057`, `SPEC-113`, `SPEC-280`.

**Verantwortlich:** open-iam-w1 (Agent), Zweig slice-032.

**Autor:** Claude Code. **Datum:** 2026-11-30.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Eine Abbildung kann für neue LDAP-Einträge zusätzliche Hilfs-Objektklassen nennen, sodass freigeschaltete
Felder wie `uidNumber`, `gidNumber` oder `sshPublicKey` auch an Einträgen stehen, die das System anlegt.

Heute legt das System Benutzer allein als `inetOrgPerson` an, und `objectClass` ist fest gesperrt. Entschieden vom
Nutzer am 2026-11-30: später, als eigener Slice.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Ändern der Objektklassen bestehender Einträge — eigener Vorgang mit eigenen Fehlerfällen.
- Active Directory — eigenes Ziel mit eigenem Schema.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Zulässige Hilfs-Objektklassen und ihre Prüfung stehen in `spec/`, samt Pflichtfällen; eine Klasse, die Rechte
      oder Anmeldung steuert, bleibt gesperrt oder verlangt dieselbe Freischaltung wie ein Feld.
      **Offen:** Der Inhalt steht und ist bestätigt (Verifikation); die Zeile hängt an der Annahme von
      [ADR-0088](../../adr/0088-wert-freigeschalteter-ldap-felder-ungeprueft-hilfsklassen-als-geschlossene-form.md)
      (`Proposed`, Ausgang „akzeptiert“ von `THR-098`) und an der Lesart von
      [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) e) (Review F-1); beides entscheidet der
      Operator, Stand Option A, Frage gestellt.
- [x] `make gates` grün (Lauf im Closure-Arbeitsbaum mit dem Inhalt der Closure, §7).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update in `docs/user/`.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zaehler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **ohne** Wellen-Betrieb hier
      geprüft, im Repo **mit** Wellen von der nächsten Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` | update | `SPEC-452` (Schema, Tabelle der freischaltbaren Felder, Nr. 2 m), Nr. 3), `SPEC-144` Nr. 10, `SPEC-145`, `SPEC-139` Anm. 1, `SPEC-450` Nr. 3, `SPEC-408` Nr. 2 e), `THR-097` bis `THR-099` (`SPEC-113`), `SEC-118` bis `SEC-120` (`SPEC-057`), `LDAP-E2E-016` bis `LDAP-E2E-020` (`SPEC-152`), `SPEC-280`, Historie |
| `docs/user/ziele-und-quellen.md`, `docs/user/README.md` | update | Abschnitt zu den Hilfsklassen, Schema der Abbildung, Tabellen der Ziele und der freischaltbaren Felder, Index |
| `docs/plan/adr/0088-wert-freigeschalteter-ldap-felder-ungeprueft-hilfsklassen-als-geschlossene-form.md` | neu, fortgeschrieben | Folge-ADR (`Proposed`) zu `THR-098` und zur Lesart von [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) e); nach dem Review um „Stufe und Weg“ und die Spannung von Wortlaut und Zweck ergänzt |
| `docs/plan/planning/in-progress/roadmap.md` | update | Zeile `wave-008-release`: Entscheidung des Security Owners zu `THR-098`; Fall `LDAP-E2E-016` bis `LDAP-E2E-020` bei `wave-006-adapter`; Drift-Log |

Kein Code, keine Testdatei; geprüft wird mit `make docs-check-host` und `make gates`. Der Lauf ändert keine angenommene
ADR; die Folge-ADR steht geschrieben (`Proposed`) im Ausgang unten.

**Fortschreibung (Lauf):** Grenze ist der LDAP-Connector
([`ARC-052`](../../../../spec/architecture.md#1-komponenten-übersicht)) zum Verzeichnis. Ausgang je Bedrohung nach
`modul-04-adrs.md` §Bedrohung, Grenze, Ausgang:

| Bedrohung | Ausgang | Träger |
|---|---|---|
| `THR-097`: Hilfsklasse mit Wirkung auf Zustand, Anmeldung oder Mitgliedschaft, `extensibleObject` oder `objectClass` als Feld; Freigabe ohne Blick auf die Klasse | gemindert | `SPEC-452` Nr. 2 m), Register `THR-097`, Pflichtfälle `SEC-118`, `SEC-120` |
| `THR-098`: Wert eines Felds der Hilfsklasse (`uidNumber` 0, Shell, Schlüssel) aus einem Quellattribut, das jemand ändert | akzeptiert, [ADR-0088](../../adr/0088-wert-freigeschalteter-ldap-felder-ungeprueft-hilfsklassen-als-geschlossene-form.md) (`Proposed`) | Register `THR-098` („Nicht verhindert“); kein Fall prüft den Wert; Stufe „Hoch“ und Weg im Abschnitt „Stufe und Weg“ der ADR, die Entscheidung des Security Owners steht in der Release-Zeile (`wave-008-release`) der Roadmap |
| `THR-099`: Klasse an einem Eintrag, den das System nicht angelegt hat | gemindert | `SPEC-144` Nr. 10 b), Register `THR-099`, `SEC-119`, `LDAP-E2E-018` |

Der Ausgang „akzeptiert“ gilt erst mit der Annahme von
[ADR-0088](../../adr/0088-wert-freigeschalteter-ldap-felder-ungeprueft-hilfsklassen-als-geschlossene-form.md)
(geschrieben, `Proposed`); bis dahin steht die Spezifikation der ADR voraus, und die erste DoD-Zeile ist nicht
abgeschlossen. Die ADR trägt beide Gegenstände (Wert nicht geprüft; `auxiliaryClasses` schärft Entscheidung 22 von
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md), ohne sie zu ändern) und liest das Lastenheft
ohne Change Request. Ein Ausgang „offen“ ist nicht entstanden.

**Prüfung der Kriterien im Bezug** (Boundary und Negative der `LH-*`, die der Weg berührt; nicht Genanntes berührt der
Slice nicht):

| Kriterium | Fall, der unter seinem Bruch rot wird |
|---|---|
| [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung): Negative (Feld für Zustand oder Rechte), Negative (Kernfeld) für `objectClass` | `SEC-118`: `objectClass` als Attribut, Abgleichsmerkmal, Kennzeichen, mit und ohne Eintrag in `releasedFields` |
| [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung): Happy Path (Freischaltung) für eine Hilfsklasse | `SEC-120` (offene Änderung, Audit), `LDAP-E2E-016` (Eintrag im Verzeichnis) |
| [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung): Negative (dauerhafter Validierungsfehler), [LH-FA-29](../../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel): Negative (Schemaverstoß) | `LDAP-E2E-017` |
| [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung): Negative (dauerhafter Validierungsfehler) für eine Klasse, die die wirksame Abbildung nennt und eine neuere Fassung nicht mehr zulässt | `LDAP-E2E-020` (`MAPPING_VIOLATION` ohne Add) |
| [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung): Boundary (Fremdbestand), Boundary (Drift); [LH-FA-29](../../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel): Boundary (vorhandener Eintrag, Wiederholung) | `LDAP-E2E-018`, `LDAP-E2E-019`, `SEC-119` |
| [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung): Negative (Rechtegrenze) für den Wert eines freigeschalteten Felds | ungehalten: kein Fall, `THR-098` |

**Benannt statt gebaut** (die DoD sagt es nicht zu):

- Code des Connectors und der Fälle: Die Pflichtfälle `SEC-118` bis `SEC-120` und `LDAP-E2E-016` bis `LDAP-E2E-020`
  sind Zeilen der Register; kein Fall ist gelaufen und keiner rot gesehen. Träger ist der LDAP-Connector in
  `wave-006-adapter` (`open-iam-connector-ldap`).
- Hilfsklassen an Gruppen (`groupOfNames`) und weitere Klassen: Die Tabelle von `SPEC-452` Nr. 2 m) (1) führt zwei.
- Ob die Pflichtattribute von `ldapPublicKey` im Schema der Testinstanz stehen, wie die Tabelle sie nennt: nicht am
  Verzeichnis gemessen, hier läuft kein OpenLDAP (§6).
- Der Wert eines freigeschalteten Felds (`THR-098`).

**Gelesen wurden:** `spec/specification.md` (`SPEC-452` ganz, `SPEC-144`, `SPEC-145`, `SPEC-139`, `SPEC-138` Nr. 4 und
Nr. 7, `SPEC-450` Nr. 3, `SPEC-408` Nr. 2 und Nr. 9, `SPEC-152`, `SPEC-155` Nr. 3, `SPEC-212` (Zeile LDAP und Nachweis
am Ziel), `SPEC-049`, `SPEC-057` (Fälle `SEC-14` bis `SEC-18`, `SEC-60`, `SEC-61`, `SEC-83`, `SEC-116`, `SEC-117`),
`SPEC-113` (Kopf und Zeilen `THR-044`, `THR-052`, `THR-059`, `THR-096`), `SPEC-280`), `spec/lastenheft.md`
([LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) e), seine Kriterien,
[LH-FA-29](../../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel)), `spec/architecture.md`
(`ARC-052`, `ARC-049`), `docs/user/ziele-und-quellen.md`, `docs/user/betrieb-rechte-im-ziel.md` (LDAP), die Roadmap
(Zeile `wave-006-adapter`) und [MR-004](../../../../harness/conventions/MR-004-bedrohungsregister.md).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-009-spec-review` liegt in `done/`, oder der Nutzer zieht den Slice vor.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Es braucht mehr als eine Angabe an der Abbildung.
- `in-progress` → `open` (blockiert — Carveout?): Eine Klasse lässt sich ohne Messung am Verzeichnis nicht einordnen.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Definition of Done ist erfüllt, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Pflichtattribute der Klassen in der Tabelle von `SPEC-452` Nr. 2 m) (1) sind nicht am Verzeichnis gemessen; weicht
  das Schema der Testinstanz ab, scheitern `LDAP-E2E-016` und `LDAP-E2E-017` am Anlegen. — **Ausgang:** weiter offen;
  Träger ist der LDAP-Connector in `wave-006-adapter`, der die Fälle bei seinem Bau fährt und die Tabelle an der
  Testinstanz belegt; die Zeile `wave-006-adapter` der Roadmap nennt die Messung der Pflichtattribute von
  `posixAccount` und `ldapPublicKey` an der Testinstanz.
- Die Pflichtfälle der Hilfsklassen sind Registerzeilen ohne Lauf. — **Ausgang:** weiter offen; Träger ist derselbe
  Connector in `wave-006-adapter`, dessen Roadmap-Zeile `LDAP-E2E-016` bis `LDAP-E2E-020` und `SEC-118` bis `SEC-120`
  nennt. Kein neuer Slice: Die Fälle brauchen den Code, den kein Slice vor der Welle baut.

Die Bedrohungen dieses Slice stehen mit ihrem Ausgang in §3, nicht hier.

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

- **Gegenstand:** Spezifikation, Anwenderdoku, Register und
  [ADR-0088](../../adr/0088-wert-freigeschalteter-ldap-felder-ungeprueft-hilfsklassen-als-geschlossene-form.md)
  (`Proposed`) zu den Hilfsklassen neuer
  LDAP-Einträge sind geliefert; der Slice liegt in `done/` mit **einer offenen DoD-Zeile** (1). Träger dieser Zeile ist
  die Annahme von
  [ADR-0088](../../adr/0088-wert-freigeschalteter-ldap-felder-ungeprueft-hilfsklassen-als-geschlossene-form.md) durch
  den Operator samt der Lesart von
  [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) e) (Option A empfohlen, Frage gestellt).
  Entscheidet er anders, sind Spezifikation und Anleitung nachzuziehen (bei Option B per Change Request am Lastenheft
  mit Version-Bump).
- **Was hat funktioniert:** Der Slice liefert allein Spezifikation, Anwenderdoku, Register, eine `Proposed`-ADR und
  Roadmap-Träger; es gibt keinen Produktcode im Diff. Die geschlossene Form `auxiliaryClasses` mit zwei Klassen,
  Freischaltung wie ein Feld (`objectClass:<Name>`) und der Ausgang je Bedrohung (`THR-097` gemindert, `THR-099`
  gemindert, `THR-098` akzeptiert mit ADR) trugen den Review und die Verifikation; die Verifikation las die Anwenderdoku
  aussage-weise gegen die Spezifikation (neun Aussagen, kein Widerspruch). Review
  ([Review](../../../reviews/2026-12-03-slice-032.md), 0 HIGH, 5 MEDIUM, 2 INFO) und Verifikation
  ([Verifikation](../../../reviews/2026-12-03-slice-032-verifikation.md), 0 HIGH, 1 MEDIUM, 1 LOW, 5 INFO) liefen in
  anderem Kontext als der Bau.
- **Was ging anders als geplant:**
  - Review F-2 bis F-7 eingearbeitet (`a9520d14`, `755c55ec`, `9f741ef0`, `4c9d5cc5`, `f671243d`): Namensraum
    `objectClass:<Name>` in l) und `TGT-CT-08` (F-2), Pflichtfall `LDAP-E2E-020` zur gestrichenen Klasse (F-3), Aufbau
    und Orakel von `LDAP-E2E-017` bis `-019` (F-4), `THR-098` mit „Stufe und Weg“ und Zeile in `wave-008-release` (F-5),
    Fallreihe lückenlos 016 bis 019 (F-6),
      [ADR-0088](../../adr/0088-wert-freigeschalteter-ldap-felder-ungeprueft-hilfsklassen-als-geschlossene-form.md)
    geschrieben (F-7). F-1 (Lesart) liegt beim Operator.
  - Nach der Verifikation: `f991f306` ergänzt `LDAP-E2E-019` um das Quellobjekt ohne Wert der Klasse (V-2, LOW,
    **erledigt**) und `GOV-E2E-017` um die Gegenprobe (das gehört zu `slice-089`, nicht zu diesem Slice). `44e566e1`
    ist ein Spec-Commit von `slice-089`.
  - V-6 (INFO, Aufzählung der `SEC-`-Kennungen in `SPEC-057` liest sich mit „und“ und „sowie“ holprig): **akzeptiert,
    gestrichen.** Stil ohne Wirkung auf eine Aussage; eine Änderung unter `spec/` nach der Verifikation brauchte einen
    weiteren zweiten Leser und stünde in keinem Verhältnis zum Gewinn. Kein Träger nötig, weil keine Lücke vorliegt.
  - V-3, V-4, V-5, V-7 sind INFO ohne Handlung: V-5 steht als Risiko in §6, V-4 ist unten beim Zweitlesen behandelt.
  - **Zweitlesen der Spec-Commits nach dem Review** (`implement-slice.md` Schritt 21): Spec-Commits nach dem Review sind
    `a9520d14`, `755c55ec`, `9f741ef0` und, nach der Verifikation, `f991f306` (`f671243d` ändert ADR und Roadmap, nicht
    `spec/`). Zweitleser w2 (andere Maschine): 0 HIGH, 1 MEDIUM, und zwar die Lesart von
    [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) e), die beim Operator liegt; sein Bericht liegt
    nicht im Repo, die Zeile stützt sich auf die Auskunft im Auftrag dieser Closure, und welche Hashes er einzeln las,
    ist dort nicht benannt. Aus dem Zweitlesen folgte `f991f306`. Die Verifikation las `a9520d14`, `755c55ec`,
    `9f741ef0`, `f671243d` im Stand; `f991f306` kam danach und las kein Review.
  - **Nicht gelaufen:** Kein Fall von `SEC-118` bis `SEC-120` und `LDAP-E2E-016` bis `-020`; kein OpenLDAP; kein Fall
    ist rot gesehen. Das Schema von `ldapPublicKey` mit `uid` und `sshPublicKey` ist nicht gemessen.
  - **Hingenommen, gilt erst mit der Annahme:** `THR-098` (Wert eines freigeschalteten Felds wie `uidNumber` 0, Shell
    oder Schlüssel nicht geprüft; Stufe „Hoch“) trägt allein
    [ADR-0088](../../adr/0088-wert-freigeschalteter-ldap-felder-ungeprueft-hilfsklassen-als-geschlossene-form.md)
    (`Proposed`); Spezifikation, Register und Anwenderdoku tragen die Hinnahme vor der Annahme. Die erste DoD-Zeile
    bleibt bis zur Entscheidung des Operators offen. Dasselbe Muster trugen `slice-004` und die Slices 007 bis 010, 018,
    019, 029 und 030. Die Entscheidung des Security Owners zu `THR-098` steht in der Zeile `wave-008-release` der
    Roadmap.
- **Berichte:** [Review](../../../reviews/2026-12-03-slice-032.md) (0 HIGH, 5 MEDIUM, 0 LOW, 2 INFO),
  [Verifikation](../../../reviews/2026-12-03-slice-032-verifikation.md) (0 HIGH, 1 MEDIUM, 1 LOW, 5 INFO).
  **Vorbehalt Verifikation:** gleiche Maschine, anderer Kontext (Baseline-Regelwerk `modul-08-agentenrollen.md`);
  sie hat `make docs-check-host` und `make gates` auf `7d8c594c` gefahren, kein Verzeichnis, keinen Connector.
  **Vorbehalt Closure:** Die Notiz ist von einem Planner geschrieben, der seine eigene Notiz nicht reviewt; kein Review
  hat sie gelesen.
- **Gates:** `make gates` im Closure-Arbeitsbaum (Stand `origin/main` mit dem Inhalt dieser Closure): Exit 0;
  `make docs-check-host` grün vor dem Push. **Docs-Slice:** Die Durchstiche (`make durchstich`,
  `make durchstich-keycloak`, `make durchstich-ganzer-weg`) entfallen nach
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a); der Slice ändert allein
  Dateien unter `docs/` und `spec/`.
- **Folge-Slices:** keiner neu. **Carveouts:** keiner; kein Gate ist rot. **Validation:** nicht nötig; ein Wert für
  End-Nutzer entsteht erst mit dem Code des LDAP-Connectors.
- **Risiken aus §6:** (1) Pflichtattribute der Klassen nicht am Verzeichnis gemessen: weiter offen, Träger der
  LDAP-Connector in `wave-006-adapter`, dessen Roadmap-Zeile die Messung nennt (vorhanden); kein neuer Slice.
  (2) Pflichtfälle ohne Lauf: weiter offen, Träger derselbe Connector, Roadmap-Zeile nennt `LDAP-E2E-016` bis `-020`
  und `SEC-118` bis `SEC-120`; kein neuer Slice. Bedrohungen: `THR-097` und `THR-099` gemindert, `THR-098` akzeptiert
  erst mit der Annahme von
  [ADR-0088](../../adr/0088-wert-freigeschalteter-ldap-felder-ungeprueft-hilfsklassen-als-geschlossene-form.md); bis
  dahin ist `THR-098` weder angenommen noch „offen“ im Sinn eines Slice, sondern von der Entscheidung des Operators
  abhängig (Träger:
    [ADR-0088](../../adr/0088-wert-freigeschalteter-ldap-felder-ungeprueft-hilfsklassen-als-geschlossene-form.md)
    ,
  `wave-008-release`).
- **Die drei Paarungen:** (a) Anker: keiner, denn der Steering-Loop-Eintrag trägt kein Feld `liegt in`; (b) Folge-Slice:
  keiner genannt; (c) Register: Alle genannten Kennungen `BEO-ALL/<slug>` liegen als Verzeichnis im Register, jedes mit
  nicht leerem `evidence/` (je `slice-032.md`).
- **Doku-Update in `docs/user/`:** ja, `docs/user/ziele-und-quellen.md` (Abschnitt zu den Hilfsklassen, Schema, Tabellen
  der Ziele und der freischaltbaren Felder, Warnung zu `THR-098` vor den Schritten) und `docs/user/README.md` (Index).
- **Beobachtungs-Register (`../observations/`):** vier Belege nach vorhandenen Klassen, keine neue, je
  `evidence/slice-032.md`; die Zähler folgen den Dateien, nichts ist gesetzt (alle vier Klassen standen schon auf
  `verkörpert`, keine erreicht mit diesem Slice erstmals 3×):
  - [`BEO-ALL/korrektur-erzeugt-neue-luecke`](../observations/BEO-ALL/korrektur-erzeugt-neue-luecke/observation.md)
    (F-2; 33 Dateien)
  - [`BEO-ALL/zusage-ohne-prueffall`](../observations/BEO-ALL/zusage-ohne-prueffall/observation.md)
    (F-3, F-4, V-2; 13 Dateien, ein Vorgang zählt einmal)
  - [`BEO-ALL/spec-commit-nach-dem-review`](../observations/BEO-ALL/spec-commit-nach-dem-review/observation.md)
    (`a9520d14`, `755c55ec`, `9f741ef0`, `f991f306`; 14 Dateien)
  - [`BEO-ALL/abweichung-gedeckt-von-proposed-adr`](../observations/BEO-ALL/abweichung-gedeckt-von-proposed-adr/observation.md)
    (`THR-098`,
      [ADR-0088](../../adr/0088-wert-freigeschalteter-ldap-felder-ungeprueft-hilfsklassen-als-geschlossene-form.md)
      ; 10 Dateien)
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert):** (1) Ein Zusatz zu
  einer Festlegung der Spezifikation, der einen neuen Namensraum oder eine zweite zulässige Form einführt, zieht die
  Grundregel und die Fälle der Grundregel im selben Commit nach (F-2: l) und `TGT-CT-08` führten jeden Eintrag mit
  Doppelpunkt als Verstoß, bis m) ihn trennte); (2) eine Festlegung mit Fehlercode für einen Zweig, der „still
  ausfallen“ könnte, hat einen Pflichtfall (F-3); (3) ein Fall nennt mit seinem Orakel den Aufbau, der es herstellt:
  Testinstanz, Vorab-Eintrag, Abbildung und Quellobjekt, und zwei Fälle derselben Reihe widersprechen sich nicht (F-4,
  V-2; schon `slice-100` M-2). Die Zahlen der vier Klassen stehen oben; alle vier sind `verkörpert` (Prüffrage 4 des
  Spec-Reviews, „Budget und Ende“ Nr. 4, Schritt 21 und Schritt 24 von `implement-slice.md`), und sie haben im Review
  und in der Verifikation getragen. Verkörpert wurde mit diesem Slice nichts; keine Datei einer Regel. **Benannte
  Spec-Lücke:** Die Lesart von [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) e) (sperrt das
  Lastenheft `objectClass` auch gegen die geschlossene Form `auxiliaryClasses`?) ist keine Spec-Aussage, sondern eine
  Entscheidung; Träger ist
  [ADR-0088](../../adr/0088-wert-freigeschalteter-ldap-felder-ungeprueft-hilfsklassen-als-geschlossene-form.md) bis
  zur Annahme, bei Option B der Change Request am Lastenheft.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** keine Treffer.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
