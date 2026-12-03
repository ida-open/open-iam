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
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update in `docs/user/`.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zaehler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **ohne** Wellen-Betrieb hier
      geprüft, im Repo **mit** Wellen von der nächsten Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` | update | `SPEC-452` (Schema, Tabelle der freischaltbaren Felder, Nr. 2 m), Nr. 3), `SPEC-144` Nr. 10, `SPEC-145`, `SPEC-139` Anm. 1, `SPEC-450` Nr. 3, `SPEC-408` Nr. 2 e), `THR-097` bis `THR-099` (`SPEC-113`), `SEC-118` bis `SEC-120` (`SPEC-057`), `LDAP-E2E-057` bis `LDAP-E2E-060` (`SPEC-152`), `SPEC-280`, Historie |
| `docs/user/ziele-und-quellen.md`, `docs/user/README.md` | update | Abschnitt zu den Hilfsklassen, Schema der Abbildung, Tabellen der Ziele und der freischaltbaren Felder, Index |

Kein Code, keine Testdatei; geprüft wird mit `make docs-check-host` und `make gates`. Der Lauf ändert keine ADR; der
Vorschlag steht unten.

**Fortschreibung (Lauf):** Grenze ist der LDAP-Connector
([`ARC-052`](../../../../spec/architecture.md#1-komponenten-übersicht)) zum Verzeichnis. Ausgang je Bedrohung nach
`modul-04-adrs.md` §Bedrohung, Grenze, Ausgang:

| Bedrohung | Ausgang | Träger |
|---|---|---|
| `THR-097`: Hilfsklasse mit Wirkung auf Zustand, Anmeldung oder Mitgliedschaft, `extensibleObject` oder `objectClass` als Feld; Freigabe ohne Blick auf die Klasse | gemindert | `SPEC-452` Nr. 2 m), Register `THR-097`, Pflichtfälle `SEC-118`, `SEC-120` |
| `THR-098`: Wert eines Felds der Hilfsklasse (`uidNumber` 0, Shell, Schlüssel) aus einem Quellattribut, das jemand ändert | akzeptiert, Vorschlag `ADR-0088` <!-- d-check:ignore (ADR noch nicht geschrieben) --> | Register `THR-098` („Nicht verhindert“); kein Fall prüft den Wert |
| `THR-099`: Klasse an einem Eintrag, den das System nicht angelegt hat | gemindert | `SPEC-144` Nr. 10 b), Register `THR-099`, `SEC-119`, `LDAP-E2E-059` |

Der Ausgang „akzeptiert“ gilt erst mit der Annahme von `ADR-0088` <!-- d-check:ignore (ADR noch nicht geschrieben) -->
(`Proposed`, schreibt der Architect); bis dahin steht die Spezifikation der ADR voraus, und die erste DoD-Zeile ist
nicht abgeschlossen. Ein Ausgang „offen“ ist nicht entstanden.

**Vorschlag an den Architect** für `ADR-0088` <!-- d-check:ignore (ADR noch nicht geschrieben) -->, `Bezug:`
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) e) („Nicht zugesagt“ zu Feldern weiterer
Schemata), `Schärft:` [`ARC-052`](../../../../spec/architecture.md#1-komponenten-übersicht). Gegenstand: Das System
prüft den Wert eines freigeschalteten Felds nicht; wer das Quellattribut ändern darf, bestimmt ihn. Zweiter
Gegenstand: Die Hilfsklassen heben die Sperre des Felds `objectClass` nicht auf, sondern führen daneben eine
geschlossene Form; die Folge-ADR schärft Entscheidung 22 von
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) (Accepted), ohne sie zu ändern: Strukturfelder
bleiben fest gesperrt, die Klassen der Tabelle stehen in `auxiliaryClasses`. Alternativen: (A) hinnehmen, Freigabe und
Anleitung tragen es; (B) ein Wertebereich je Feld in der Abbildung (etwa `uidNumber` ab einer Untergrenze), mehr
Mechanik und eine neue Fehlerklasse; (C) `uidNumber` und `gidNumber` auch mit Hilfsklasse sperren, womit der Zweck des
Slice entfällt. Warum tragbar: Dasselbe gilt schon für jedes freischaltbare Feld, etwa `sshPublicKeys` und
`posixAccounts` bei `google`; die Freischaltung steht in der offenen Änderung und im Audit, eine zweite Person gibt
sie frei (`THR-052`), und die Anleitung nennt die Wirkung. Erneut prüfen, wenn ein über das Framework angelegter
Eintrag `uidNumber` 0 oder die `gidNumber` einer privilegierten Gruppe trägt (Messgröße: ein Fall) oder das Lastenheft
einen Wertebereich verlangt.

**Prüfung der Kriterien im Bezug** (Boundary und Negative der `LH-*`, die der Weg berührt; nicht Genanntes berührt der
Slice nicht):

| Kriterium | Fall, der unter seinem Bruch rot wird |
|---|---|
| [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung): Negative (Feld für Zustand oder Rechte), Negative (Kernfeld) für `objectClass` | `SEC-118`: `objectClass` als Attribut, Abgleichsmerkmal, Kennzeichen, mit und ohne Eintrag in `releasedFields` |
| [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung): Happy Path (Freischaltung) für eine Hilfsklasse | `SEC-120` (offene Änderung, Audit), `LDAP-E2E-057` (Eintrag im Verzeichnis) |
| [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung): Negative (dauerhafter Validierungsfehler), [LH-FA-29](../../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel): Negative (Schemaverstoß) | `LDAP-E2E-058` |
| [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung): Boundary (Fremdbestand), Boundary (Drift); [LH-FA-29](../../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel): Boundary (vorhandener Eintrag, Wiederholung) | `LDAP-E2E-059`, `LDAP-E2E-060`, `SEC-119` |
| [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung): Negative (Rechtegrenze) für den Wert eines freigeschalteten Felds | ungehalten: kein Fall, `THR-098` |

**Benannt statt gebaut** (die DoD sagt es nicht zu):

- Code des Connectors und der Fälle: Die Pflichtfälle `SEC-118` bis `SEC-120` und `LDAP-E2E-057` bis `LDAP-E2E-060`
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
  das Schema der Testinstanz ab, scheitern `LDAP-E2E-057` und `LDAP-E2E-058` am Anlegen. — **Ausgang:** weiter offen;
  Träger ist der LDAP-Connector in `wave-006-adapter`, der die Fälle bei seinem Bau fährt und die Tabelle an der
  Testinstanz belegt.
- Die Pflichtfälle der Hilfsklassen sind Registerzeilen ohne Lauf. — **Ausgang:** bei Closure.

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

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** keine Treffer.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
