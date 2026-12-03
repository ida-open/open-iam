# Slice slice-028-abweisung-am-aussteller-und-laufausgang: Audit der Abweisung am Aussteller und Ausgang des Laufs

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:**
[`LH-FA-36`](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[`LH-FA-33`](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[`MR-004`](../../../../harness/conventions/MR-004-bedrohungsregister.md).

**Berührte Spec-Stellen:** `SPEC-241` (geändert), `PSEUDO-E2E-014` und `PSEUDO-E2E-017` (geändert),
`SPEC-300`, `SPEC-301`, `SPEC-352`, `SPEC-213`, Bedrohungsregister
(gelesen, nicht geändert, siehe §3);
`ARC-056`, `ARC-082`.

**Verantwortlich:** open-iam-w1 (Agent), Zweig slice-028.

**Autor:** Claude Code. **Datum:** 2026-11-30.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die drei MEDIUM der zweiten Nachschau zu `slice-013`
(`2026-11-30-slice-013-nachschau-2.md` (Archiv `docs/plan/planning/done/wave-009-spec-review/archive.zip`)) haben
einen Ausgang: NS2-M-3 in der Spezifikation; NS2-M-2 und die Kette der Installation als Lastenheft-Entscheidung des
Operators bei
[`slice-129`](../open/slice-129-lastenheft-aenderungen-zu-ausstellern-und-zur-kette-der-installation.md) (Optionen
und Empfehlung dort).

**Szenarien je Finding:**

- **NS2-M-1, Bedrohung ohne Ausgang.** Ein Principal eines konfigurierten Ausstellers, ohne jede Berechtigung, ruft
  wiederholt für einen Mandanten auf, für den sein Aussteller nicht gilt. Jeder Aufruf erzeugt ein Ereignis
  `ISSUER_TENANT_REJECTED` in der einen Kette der Installation, mindestens 12 Monate aufbewahrt, ohne regulatorische
  Frist unbegrenzt. Die Kette wächst ohne Grenze, und am Kettenkopf stauen sich auch die Ereignisse der
  Initialisierung und der Aufbewahrung. Das Bedrohungsregister nennt dafür keinen Ausgang; `SPEC-300` Nr. 11 nennt
  allein geteilte Betriebsmittel.
- **Kette der Installation, Klasse NS2-M-1, ohne Eintrag im Bedrohungsregister.**
  Abgewiesene Aufrufe gegen nicht vorhandene Mandanten lassen die Kette der
  Installation unbegrenzt wachsen: Jede abgewiesene Aktion der Mandantenverwaltung gegen einen nicht vorhandenen
  Mandanten erzeugt ein `TENANT_CHANGE` mit `REJECTED` in der Kette der Installation (`SPEC-301` Nr. 4, `SPEC-352`
  Nr. 6), mindestens 12 Monate aufbewahrt, ohne regulatorische Frist unbegrenzt (`SPEC-123`). Grenze: `ARC-056`
  (Audit-Komponente) und `ARC-082` (Autorisierungsschritt, der die Aktion abweist). Beide Wege tragen einen Ausgang:
  Die Entscheidung der Minderung (Aggregation, Begrenzung, Aufbewahrung nach
  [`LH-FA-06`](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit)) trifft der Architect nach
  dem Bericht (2026-12-03: Option 1); die Lastenheft-Änderung trägt
  [`slice-129`](../open/slice-129-lastenheft-aenderungen-zu-ausstellern-und-zur-kette-der-installation.md). Eine
  Hinnahme per ADR trägt nicht, weil die Kette ohne Grenze wächst.
- **NS2-M-2, abschließende Ausnahmeliste.** Das Lastenheft führt abschließend, welche Aufrufe eines Driving Ports ohne
  Mandantenkontext in Eingabe und Sicherheitskontext sind. Ein Driving Adapter erfasst eine Abweisung über
  `IssuerRejectionPort.record`, ohne Sicherheitskontext und mit wahlfreiem Mandanten; die Liste nennt diesen Aufruf
  nicht, Spezifikation und Sicht führen ihn.
- **NS2-M-3, erwarteter Zwischenzustand zählt als Fehlversuch.** Während der Umstellung übernimmt ein Worker, der den
  erfassten Schlüssel nicht als aktiven führt, eine Gruppe von `REKEY_VAULT` und beendet den Versuch mit Fehler. Nach
  8 Versuchen mit zusammen wenigen Minuten Backoff steht der Lauf in `QUARANTINED`, obwohl die zugelassene Umstellung
  den Fehler selbst behebt. Das Lastenheft unterbricht einen Lauf allein durch Fehler, die die Wiederholung nicht
  behebt; weder Anleitung noch Pflichtfall nennen den Ausgang.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- NS2-H-1 (Siegeln unter einem früheren Schlüssel) — in `slice-013` behoben.
- Die LOW der Berichte zu `slice-013` — sie bleiben nach dem Leitfaden in den Berichten.
- Code und Testdateien — dieser Slice ändert allein Verträge und Anleitung.
- Die Lastenheft-Änderung zu NS2-M-1 und NS2-M-2 — sie trägt `slice-129` und wartet auf die Freigabe des Operators.
- Registereinträge und Spezifikation zum Wachstum der Kette — sie folgen nach der Freigabe.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Ausgang je Bedrohung der Klasse „Kette wächst ohne Grenze“ (NS2-M-1): Der Plan (§3) führt jede mit dem Ausgang
      „offen“ und dem Träger
      [`slice-129`](../open/slice-129-lastenheft-aenderungen-zu-ausstellern-und-zur-kette-der-installation.md) (Punkt
      b). Eintrag im Bedrohungsregister und Lastenheft-Gleichstand zu den Wachstumswegen: weiter offen, Träger
      [`slice-129`](../open/slice-129-lastenheft-aenderungen-zu-ausstellern-und-zur-kette-der-installation.md).
- [ ] NS2-M-2: Der Plan (§3) führt die Ausnahmeliste von
      [`LH-FA-36`](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) und die
      Verträge mit dem Ausgang „offen“ und dem Träger
      [`slice-129`](../open/slice-129-lastenheft-aenderungen-zu-ausstellern-und-zur-kette-der-installation.md) (Punkt
      a). Lastenheft-Gleichstand: weiter offen, Träger
      [`slice-129`](../open/slice-129-lastenheft-aenderungen-zu-ausstellern-und-zur-kette-der-installation.md).
- [ ] NS2-M-3: Spezifikation und Anleitung nennen, was ein Versuch auf einer noch nicht umgestellten Instanz für den
      Lauf bedeutet, mit Pflichtfall.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update in `docs/user/`, soweit sich beschriebenes Verhalten ändert.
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
| `spec/specification.md` | update | NS2-M-3: Zählregel des Laufs `REKEY_VAULT`, Pflichtfälle `PSEUDO-E2E-014`, `-017`, Historie |
| `docs/user/pseudonymisierung.md` | update | NS2-M-3: Anleitung zum Versuch auf der nicht umgestellten Instanz und zur Grenze |
| `docs/plan/planning/open/slice-129-*.md` | update | Träger zu NS2-M-1 und NS2-M-2: Rate statt Summe, Zitat der Negative |
| `spec/lastenheft.md` | nicht geändert | NS2-M-2 und NS2-M-1 warten auf die Freigabe; Träger `slice-129` |
| `spec/architecture.md`, `docs/plan/adr/` | nicht geändert | keine Korrektur in `spec/` berührt sie |

Kein Code, keine Testdatei; geprüft wird mit `make gates`.

### Fortschreibung des Plans (Implementer)

**Gelesen wurden:** `AGENTS.md`, `harness/README.md`, `harness/conventions.md` (Adaptions-Block), `MR-004`, im
Regelwerk `modul-04-adrs.md` §Bedrohung, Grenze, Ausgang, `modul-03-spec.md`, `modul-09-implementierung.md`,
`modul-01-entwicklungszyklus.md`; der Bericht der zweiten Nachschau zu `slice-013` (Archiv von
`wave-009-spec-review`); im Lastenheft
[`LH-FA-36`](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) und Boundary,
[`LH-FA-06`](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) a), b), f), n),
[`LH-FA-37`](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) Negative und e),
[`LH-FA-33`](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) Rückführung und
c), Glossar *Audit der Installation*; in der Spezifikation `SPEC-300` (Nr. 2 e), Nr. 3 f), Nr. 11), `SPEC-301` Nr. 4,
`SPEC-352`, `SPEC-123` (Aktionen, `objectRef`), `SPEC-004`, `SPEC-007`, `SPEC-213`, `SPEC-236` Nr. 5 und Nr. 7,
`SPEC-241`, `SPEC-495`, `PSEUDO-E2E-009`, `-014`, `-017`, das Bedrohungsregister (`THR-012`, `THR-072`, `THR-077`,
`THR-078`), `docs/user/pseudonymisierung.md`; [`ADR-0027`](../../adr/0027-pseudonymisierung-im-framework.md) (nur
Treffer zu `REKEY_VAULT`),
[`ADR-0077`](../../adr/0077-hingenommene-offenlegung-ueber-fehlerkennung-possible-und-weitergabe.md) und
[`ADR-0081`](../../adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md)
nur dem Titel nach (Muster der Hinnahme).

**Nummernblock dieses Slice:** `THR-090` bis `THR-094`, `SEC-111` bis `SEC-115`, `E2E-056` bis `E2E-058`,
ADR-Vorschlag ADR 0087; keine Nummer ist vergeben, weil die Spec-Änderung zum Wachstum nach der Freigabe des
Lastenhefts folgt (siehe Tabelle).

**Ausgang je Finding** (Stand dieser Fortschreibung):

| Finding | Ausgang | Träger | Zustand |
|---|---|---|---|
| NS2-M-3 | gemindert | `SPEC-241` Nr. 2 b), `PSEUDO-E2E-014`, `PSEUDO-E2E-017` (g), `docs/user/pseudonymisierung.md` | umgesetzt, Spec-Commits `fe2cc105` und `98b8c2f5` |
| NS2-M-2 | weiter offen, Träger [`slice-129`](../open/slice-129-lastenheft-aenderungen-zu-ausstellern-und-zur-kette-der-installation.md) (Punkt a) | Klausel in der Ausnahmeliste von [`LH-FA-36`](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) (Option 1, Entscheidung des Architects 2026-12-03) | **nicht umgesetzt:** wartet auf die Freigabe des Operators für die Lastenheft-Änderung |
| NS2-M-1 (Aussteller) und Klasse NS2-M-1 (Mandantenverwaltung gegen nicht vorhandenen Mandanten) | weiter offen, Träger [`slice-129`](../open/slice-129-lastenheft-aenderungen-zu-ausstellern-und-zur-kette-der-installation.md) (Punkt b) | Obergrenze je Aussteller und Fenster (Option 1, Entscheidung des Architects 2026-12-03); die Spec-Änderung (Register `THR-090`, `THR-091`, `SEC-111` bis `SEC-113`, `E2E-056`, ADR 0087, Werte von N und Fenster) folgt nach der Freigabe in einem eigenen Lauf | **nicht umgesetzt:** Register und Spec bleiben unverändert |

**Entscheidung des Architects (2026-12-03):** NS2-M-2: Option 1. Wachstum: Option 1 für beide Wege (je Aussteller und
Zeitfenster bis N einzeln, darüber ein Sammelereignis mit Anzahl und Zeitbereich, dazu ein Zähler als Metrik; N und
Fenster sind Konfigurationswerte der Spezifikation, Vorschlag 1 Stunde und N = 100, gesetzt nach der Freigabe). Beides
ändert das Lastenheft und liegt in
[`slice-129`](../open/slice-129-lastenheft-aenderungen-zu-ausstellern-und-zur-kette-der-installation.md);
dort steht die Freigabe als Start-Trigger. Für den
Zwischenzustand von NS2-M-3 gibt es keine ADR: Die Festlegung in `SPEC-241` Nr. 2 b) genügt als Spec-Festlegung.

**Abweichung von `SPEC-004` b) (NS2-M-3):** Die Rückführung von `attempts` weicht für den Lauf `REKEY_VAULT` von
`SPEC-004` b) ab, wonach jede Übernahme einen Versuch zählt; `SPEC-241` Nr. 2 b) trägt die Ausnahme und nennt sie beim
Namen („Ausnahme zu SPEC-004 b) für diesen Lauf“); `SPEC-004` b) und `SPEC-213` bleiben unverändert, die Ausnahme
steht allein in `SPEC-241`, entschieden vom Architect. **Benannte Grenze:** Ein Lauf darf unbegrenzt `PENDING`
bleiben, ohne `QUARANTINED`, wenn keine Instanz je umstellt; der Auflösungs-Trigger ist „ein Betreiber meldet
stehendes `processed`“, und die Anwenderdokumentation (`docs/user/pseudonymisierung.md`) weist darauf hin.

Beide Wachstumswege sind **ein** Mechanismus (eine Kette, ein Kettenkopf, ein Ereignis je Abweisung); ein Ausgang
„akzeptiert" per ADR trägt nicht, weil die Kette ohne Grenze wächst (§1).

**NS2-M-2, Optionen (Lastenheft-Änderung):** Die Liste in
[`LH-FA-36`](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) ist abschließend;
`IssuerRejectionPort` steht nicht darunter, `SPEC-300` Nr. 3 f) führt ihn. Eine Spec-Änderung allein behebt es nicht.

1. **Eine Klausel in der Ausnahmeliste:** „die Erfassung einer Abweisung am Aussteller, die ohne Sicherheitskontext
   den Mandanten, soweit der Aufrufer einen nennt, als Eingabe nimmt". Ändert das Lastenheft (Draft; eigene, reviewte
   Änderung, Historie, Version). Trade-off: eine Zeile, Spec und Sicht bleiben.
2. **Den Port mit Sicherheitskontext:** Der Adapter bildet einen Kontext aus dem abgewiesenen Principal. Trade-off:
   der Kontext trägt dann einen unverifizierten Mandanten, den `SPEC-042` ausschließt; widerspricht dem Zweck der
   Abweisung.
3. **Die Erfassung aus dem Driving Port nehmen** (Adapter ruft einen Treiber im Kern ohne Port). Trade-off: der
   Adapter braucht eine zweite Schnittstelle, `ISO-09` ist nicht mehr der Vertragsfall eines Ports.

Empfehlung: **Option 1.**

**NS2-M-1 und Klasse, Optionen der Minderung des Wachstums.** Das Lastenheft sagt: „Jede Abweisung am Aussteller steht
im Audit der Installation"
([`LH-FA-36`](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) Negative (Aussteller
eines anderen Mandanten), a)); Glossar und
[`LH-FA-06`](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) führen die abgewiesenen
Aktionen der Mandantenverwaltung ohne vorhandenen Mandanten als Ereignisse der Installation
([`LH-FA-37`](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) verlangt für sie selbst nichts, nur für
vorhandene Mandanten); [`LH-FA-06`](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) a) und
b) verlangen append-only und 12 Monate online, ohne regulatorische Frist unbegrenzt. Jede Option, die ein Ereignis je
Abweisung ersetzt, ändert damit
[`LH-FA-36`](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) (und
[`LH-FA-06`](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f), Glossar); **keine Option
begrenzt das Wachstum ohne Lastenheft-Änderung**, außer die Hinnahme (Option 0), die es nicht begrenzt.

0. **Hinnahme** (Muster ADR 0081 und ADR 0077). Keine Änderung. Trade-off: Der Ausgang trägt nicht (Kette ohne Grenze,
   Stau am Kettenkopf mit Initialisierung und Aufbewahrung); nicht empfohlen.
1. **Obergrenze je Fenster mit Sammelereignis:** je Aussteller und Fenster (Vorschlag 1 Stunde) die ersten N
   (Vorschlag 100) Abweisungen einzeln, danach ein Sammelereignis je Fenster mit Anzahl und Zeitbereich, ohne
   Principal; ein Zähler (Metrik) zählt jede. Gleiche Regel für die Mandantenverwaltung gegen nicht vorhandene
   Mandanten (Schlüssel: Aussteller des Principals). Das begrenzt die Rate je Fenster, nicht die Summe über die
   Aufbewahrungsfrist: höchstens (N+1) Ereignisse je Aussteller und Fenster, unabhängig vom Angreifer, weil die
   Aussteller konfiguriert sind; mit N = 100 und einer Stunde als Fenster rund 885.000 Ereignisse im Jahr je Aussteller.
   Die Kette endet allein mit der Aufbewahrung
   ([`LH-FA-06`](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) b), ohne regulatorische
   Frist nie). Verlust: Principal und Mandant der Abweisungen oberhalb N, und der Nachweis eines echten Angreifers
   hinter dem Lärm der ersten N. Eine Obergrenze der Summe begrenzt nur die Aufbewahrung oder braucht einen Zusatz;
   welche, entscheidet der Operator.
   Lastenheft: [`LH-FA-36`](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) und
   Negative (Aussteller eines anderen Mandanten; „Jede Abweisung … steht im Audit" wird „… steht im Audit,
   oberhalb der Grenze je Fenster als Anzahl"),
   [`LH-FA-06`](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f), Glossar. Zählerstand
   je Fenster in der Transaktion, die den Kettenkopf ohnehin sperrt.
2. **Zusammenfassung je Principal und Fenster ohne feste Obergrenze:** ein Ereignis je Aussteller, Principal und
   Fenster mit Anzahl, erstem und letztem Zeitpunkt. Behält, wer es war. Wachstum: Principals × Fenster, also vom
   Aussteller bestimmt und nicht vom Angreifer begrenzt (ein Aussteller mit vielen Principals, ein Angreifer mit
   vielen Mandantenkennungen im Aufruf bleibt in einem Ereignis, weil der Mandant nicht im Schlüssel steht); die
   Kennungen der angefragten Mandanten gehen verloren. Lastenheft wie Option 1.
3. **Zähler statt Ereignis** für Abweisungen gegen nicht vorhandene Mandanten (Mandantenverwaltung) und ungültige
   `tenantId`; die Abweisung am Aussteller bleibt je Aufruf, aber nur bis N je Fenster wie Option 1. Metrik und
   Protokoll tragen den Rest. Verlust: Nachweis des Versuchs gegen einen nicht vorhandenen Mandanten in der Kette,
   ohne Manipulationserkennung. Lastenheft:
   [`LH-FA-06`](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f), Glossar, dazu wie
   Option 1.

Empfehlung: **Option 1 für beide Wege** — ein Mechanismus, ein Parameter-Paar (N, Fenster), die Rate je Aussteller
begrenzt (die Summe über die Aufbewahrung nicht, siehe oben), der Verlust (Principal oberhalb N) ist benannt und über
Zähler und die ersten N je Fenster eingegrenzt, und der Nachweis, dass geprobt wurde, bleibt in der Kette. Option 2
lässt das Wachstum beim Aussteller; Option 3 trennt die zwei Wege und lässt Spuren aus der Kette.

**Folge einer Wahl (nicht umgesetzt):** je Weg eine Bedrohung im Register (`THR-090`, `THR-091`), Pflichtfälle
(`SEC-111` bis `SEC-113`, `E2E-056`), Änderung in `SPEC-300` Nr. 2 e) und Nr. 11, `SPEC-301` Nr. 4, `SPEC-352` Nr. 6,
`SPEC-123` (Aktion des Sammelereignisses), dazu Lastenheft. **ADR-Vorschläge** (der Architect schreibt sie): ADR 0087
— Obergrenze der Ereignisse für Abweisungen am Aussteller und gegen nicht vorhandene Mandanten (Schärft `SPEC-352`,
`ARC-056`; Bezug [`LH-FA-36`](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung);
Trigger: ein Betreiber meldet den Verlust des Principals oberhalb N als untragbar).

**Gegenbeispiel zu NS2-M-3:** Eine Umsetzung, die einen Versuch auf der Instanz mit dem früheren Schlüssel zählt,
lässt `PSEUDO-E2E-017` (g) nach der achten Übernahme in `QUARANTINED` enden und damit rot; eine, die den
Zwischenzustand vor dem fehlenden gebrauchten Schlüssel prüft, lässt den zweiten Teil von (g) rot (der Lauf bleibt
`PENDING`, statt in `QUARANTINED` zu enden). Gesehen wurde das nicht:
kein Code, kein Lauf des Falls (der Fall braucht Code und Testumgebung). Belegt ist allein, dass `make
docs-check-host` die Festlegung und die Fälle als Dokument annimmt.

**Fall (g), Siegelzeile:** Die Zeile `PseudonymSealState` (`SPEC-236` Nr. 7) ändert allein der Abgleich einer
Instanz, deren Sicht V2 als aktiven nennt (Nr. 7 d)). Der Fall nennt das jetzt: Die Zeile steht auf V2, weil ein
solcher Abgleich sie gesetzt und den Lauf angelegt hat. Nennt keine Instanz V2 als aktiven, bleibt die Zeile auf V1
und es entsteht kein Lauf aus dem Wechsel; eine Regel, die sie weiterschiebt, gibt es nicht, und der Fall prüft das
nicht.

**`PSEUDO-E2E-014`:** Der Vorrang (ein fehlender gebrauchter Schlüssel geht dem nicht genannten aktiven vor) ist für
`MAC` wie für `VAULT` mit „zählt“ gepinnt.

**Überschneidung mit `slice-029`:** Beide Slices haben `SPEC-241` und `SPEC-236` geändert (`slice-029` Absatz vor a)
von Nr. 2 und Nr. 7 e), dieser Nr. 2 b)); die Stellen berühren sich in der Historie-Tabelle, ein Rebase-Konflikt
dort ist zu erwarten (beide Zeilen bleiben). Ein Widerspruch im Wortlaut besteht nicht.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-013` liegt in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Eine Minderung zu NS2-M-1 verlangt eine neue Funktion.
- `in-progress` → `open` (blockiert — Carveout?): Der Ausgang zu NS2-M-1 braucht eine Entscheidung des Nutzers, die
  nicht vorliegt.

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

- Eine Begrenzung der Ereignisse zu NS2-M-1 verliert Nachweise von Zugriffsversuchen, die
  [`LH-FA-36`](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) zusagt. —
  **Ausgang:** weiter offen, Träger
  [`slice-129`](../open/slice-129-lastenheft-aenderungen-zu-ausstellern-und-zur-kette-der-installation.md).
- NS2-M-2 und die zwei Wachstumswege (NS2-M-1) hängen an der Lastenheft-Änderung. — **Ausgang:** weiter offen,
  Träger [`slice-129`](../open/slice-129-lastenheft-aenderungen-zu-ausstellern-und-zur-kette-der-installation.md).
- NS2-M-3: Ein Lauf bleibt `PENDING`, wenn keine Instanz je umstellt (benannte Grenze, Trigger „ein Betreiber meldet
  stehendes `processed`“). — **Ausgang:** gemindert durch `SPEC-241` Nr. 2 b) und den Hinweis der Anwenderdoku; die
  Grenze bleibt benannt. Das Dauer-Nichtnennen braucht keine ADR: Es ist eine Grenze der Zusage mit Trigger, kein
  Ausgang „akzeptiert“ einer Bedrohung.
- Ein fehlgeschlagener Aufruf des Providers oder des Tresors und die Siegelungsgrenze zählen weiter als Versuch,
  kein eigener Fall (benannte Grenze; `SPEC-241` Nr. 2 b)). — **Ausgang:** gemindert durch die Zählregel; kein Fall
  prüft es.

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

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/zugesagte-handlung-ohne-port` liegt im Umfeld von
NS2-M-2.

**Überschneidung mit `slice-029`:** `SPEC-241` und `SPEC-236` ändern beide Slices; die Historie-Tabelle der
Spezifikation trägt beide Zeilen, kein Widerspruch (§3).

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
