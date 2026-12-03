# Slice slice-030-abweichung-signaturschluessel-neue-mandanten: Audit der Schlüsselabweichung bei neuen Mandanten

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:** [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung);
[ADR-0029](../../adr/0029-zulassung-von-rs256-trotz-tr-02102-1.md),
[ADR-0087](../../adr/0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md).

**Berührte Spec-Stellen:** `SPEC-480` Nr. 1 b) sowie Nr. 6 c), d) und f), `SPEC-497`, `SPEC-441` Nr. 7,
`SPEC-300` Nr. 3 f), `SPEC-279`, `SPEC-053`, `SPEC-096`, `SPEC-098`, `SPEC-113` (`THR-090`, `THR-094`),
`SPEC-057` (`SEC-111`, neben `SEC-82`), `ARC-055`.

**Verantwortlich:** open-iam-w1 (Agent), Zweig slice-030.

**Autor:** Claude Code. **Datum:** 2026-11-30.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Kein Mandant, für dessen Tokens eine abweichende Mindestlänge wirkt, bleibt ohne Audit-Ereignis zur
Abweichung.

Befund NS5-H-1 (**HIGH**) aus `2026-11-30-slice-013-nachschau-5.md` (Archiv
`docs/plan/planning/done/wave-009-spec-review/archive.zip`): Führen zwei Prozesse für denselben
Aussteller verschiedene Mindestlängen, entfernt die Initialisierung des Prozesses ohne Abweichung den Eintrag der
Installation, während der andere weiter mit dem abweichenden Wert prüft. Ein danach angelegter Mandant erhält kein
`SECURITY_POLICY_RELAXED`.

Bevorzugte Lösung: Eine abweichende Instanz nimmt Tokens eines Mandanten erst an, wenn dessen Audit das Ereignis trägt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die übrigen offenen Befunde zum Aussteller — Gegenstand von `slice-028`.
- Die gleichartige Frage für die globalen und verbindungsbezogenen TLS-Abweichungen bei verschieden konfigurierten
  Prozessen (`SPEC-267` Nr. 11 i)): Der Bericht nennt sie als nicht geprüft (Grenzen), sie ist kein Befund dieses
  Slice und kein Bedrohungsausgang: Das Modell behauptet keine Bedrohung, es führt einen **Prüfauftrag**; bestätigt die
  Prüfung eine Lücke, entsteht dafür ein Slice in `open/` (Modul 4). Träger: die
  Zeile `wave-006-adapter` der Roadmap mit der Kennung `slice-030` NS5-H-1 und dem Trigger „liest vor dem Bauen“ (wie
  bei `slice-083`; kein eigener Slice, die Frage wird dort gestellt, wo der Code der TLS-Einstellungen der Adapter
  entsteht).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Für jeden Mandanten, für dessen Tokens eine Abweichung wirkt, steht das Ereignis in seinem Audit, auch bei
      verschieden konfigurierten Prozessen: festgelegt samt Pflichtfall; die Umsetzung im Adapter und der Beleg stehen
      aus (Träger: Roadmap-Zeile der Welle, die `blf-security` baut, `wave-003-persistenz`, und die Zeile
      `wave-006-adapter`).
- [x] Ein Pflichtfall zur Anlage eines Mandanten während einer schrittweisen Umstellung (`SEC-111`): festgelegt; die
      Umsetzung im Adapter und der Beleg stehen aus (Träger: Roadmap-Zeile der Welle, die `blf-security` baut).
- [ ] Die Hinnahme zu `THR-094` und die gewählte Lösung (A) gelten: nach der Entscheidung des Operators ist
      [ADR-0087](../../adr/0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md)
      angenommen (`Proposed`). Die Zeile bleibt bis dahin offen (bewusst, siehe §6).
- [x] `make gates` grün.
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
| `spec/specification.md` — `SPEC-480` Nr. 1 b), Nr. 6 c), d) und neu f), `SPEC-497`, `SPEC-300` Nr. 3 f), `SPEC-279` (Port-Verzeichnis), `SPEC-441` Nr. 7 (Nutzer von `AuditChainStore`) | update | Der Adapter nimmt ein Token eines abweichenden Ausstellers für einen Mandanten erst an, wenn dessen Kette das Ereignis mit dem eigenen Wert trägt; neuer lesender Port `IssuerKeyRecordPort`; nennt der Aufrufer den Mandanten, prüft er die Mandanten des Ausstellers selbst und der Adapter allein die Erfassung (`acceptsTenant`); ohne genannten Mandanten gilt der größere Wert aus `TOKEN_RSA_MIN_BITS` und dem des Ausstellers (lockernde Abweichung entfällt, verschärfende gilt weiter; fail-closed) |
| `spec/specification.md` — Register (`THR-090`), `SEC-111`, `SPEC-053`, `SPEC-096`, `SPEC-098` | update | Registerzeile und Pflichtfall der schrittweisen Umstellung; `SEC-111` steht dort, wo `SEC-82` steht |
| `spec/architecture.md` — `ARC-055`, Zeile „Driving Ports“ | update | die Annahme je Mandant und der Port, in der Aufzählung der Driving Ports neben `IssuerRejectionPort` |
| `docs/user/komposition.md` | update | Port bei der Konstruktion, `acceptsTenant`, Fehlerbild und Ursache (Kette nicht lesbar), Grenze bei Prozessen mit verschiedenen Werten, Aufruf ohne Mandanten |
| `docs/plan/planning/in-progress/roadmap.md` | update | Drift-Log: Träger des Codes und des Falls `SEC-111` (`wave-006-adapter`, Port in `wave-002-ports`, Umsetzung in `blf-security`: `wave-003-persistenz`); die TLS-Frage und `NS5-L-1` als „liest vor dem Bauen“ in `wave-006-adapter` |
| `spec/specification.md` — `SEC-82` (f), `SPEC-480` Nr. 1 b) und Nr. 6 d) | update | `NS5-L-2` und `NS5-I-1`, je ein Satz (Tabelle unten); (f) führt einen Aussteller mit ungültigem Wert |

**Nummern:** `THR-090`, `THR-094`, `SEC-111` und
[`ADR-0087`](../../adr/0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md) gehören diesem
Slice; `slice-129` (Wachstum der Kette) und die Spec-Änderung dazu nehmen später `THR-091`, `THR-092`, `SEC-112` bis
`SEC-114`, `E2E-056` und ADR 0088; `THR-093` und `SEC-115` (aus dem Block von `slice-028`) sind frei, nicht belegt;
`slice-028` liegt in `done/` und bleibt unverändert.

Kein Code, keine Testdatei; geprüft wird mit `make gates`. Der Pflichtfall `SEC-111` läuft mit dem Code, den ein
späterer Slice liefert; dieser Slice legt ihn fest. Das Lastenheft bleibt unverändert:
[`LH-FA-24`](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) i) sagt „Solange sie nicht so
erfasst ist, nimmt das Framework kein Token dieses Ausstellers an“, und
[`LH-FA-06`](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) nennt das Ereignis für
jeden nicht gelöschten Mandanten, für den der Aussteller gilt; die Festlegung je Mandant liest beide Sätze genau, sie
erweitert sie nicht. Der Slice führt einen Port ein (Rückführung nach `next` bei mehr als einem, §4).

**Tests-Zeile:** gemessen an [`LH-FA-24`](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) i)
(Kriterium „Negative (nicht erfasste Abweichung)“) und
[`LH-FA-06`](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f); Fälle `SEC-111` (neu) und
`SEC-82` (unverändert, bleibt ohne Widerspruch lesbar: dort läuft ein Prozess, und der Mandant D trägt das Ereignis aus
`SPEC-480` Nr. 6 c)).

**Ausgang je Punkt** (Regelwerk `modul-04-adrs.md` §Bedrohung, Grenze, Ausgang; Grenze: `ARC-055`, Token des Ausstellers
am OIDC-Adapter, DF-01/02):

| Punkt | Bedrohung | Ausgang | Träger |
|---|---|---|---|
| NS5-H-1 | `THR-090` | **gemindert** | `SPEC-480` Nr. 6 f), `SPEC-497`, `SEC-111`; Code und Fall: Zeile `wave-006-adapter` der Roadmap (`blf-security-oidc`), Port: `wave-002-ports` |
| NS5-H-1, Rest „Aufrufer lässt `acceptsTenant` aus“ | `THR-090` | **gemindert** | Ohne genannten Mandanten prüft der Adapter mit dem größeren Wert aus `TOKEN_RSA_MIN_BITS` und dem des Ausstellers (`SPEC-480` Nr. 6 f) (5)); ein Token ohne Mandanten wirkt für keinen Mandanten mit einer lockernden Abweichung, die angehobene Mindestlänge bleibt gehalten; Fälle `SEC-111` (e) und (g); Register, Plan und ADR sagen dasselbe |
| NS5-H-1, Rest „Last des Abrufs je Token“ | `THR-094` | **akzeptiert**, gilt mit der Annahme der ADR (`Proposed`) | Hinnahme in [`ADR-0087`](../../adr/0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md) (Tabelle der Hinnahmen: Warum, Grenze `ARC-055`, Trigger „ein Betreiber meldet erhöhte Last der Datenhaltung bei Tokens eines Mandanten ohne Ereignis“, keine Messgröße der Leistungsmessung); Register `THR-094` (Mittel, `residualRisk` Mittel, keine Risikoakzeptanz nach [`LH-QA-12`](../../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates) nötig), kein Fall prüft die Last |
| NS5-H-1, Rest „Ereignis selbst geschrieben“ | `THR-090` „Nicht verhindert“ | **bestehende Bedrohung** | `THR-003` (Anm. 1 des Registers) mit `SEC-03`, `SEC-13`; kein neuer Ausgang nötig |

**Vorbehalt:** Die Spezifikation trägt die Entscheidung vor der Annahme von
[ADR-0087](../../adr/0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md)
(`Proposed`). Die Hinnahme zu `THR-094` und die Lösung (A) gelten mit der Annahme; entscheidet der Operator anders,
ist die Spezifikation nachzuziehen.

**Nach der Verifikation** (`docs/reviews/2026-12-03-slice-030-verifikation.md`): V-1 (Trigger der Hinnahme ohne
Messgröße der Leistungsmessung, `residualRisk` von `THR-094`), V-2 und V-6 (`SEC-111`: Zustand je Fall, Orakel für A
an P2), V-5 (`acceptsTenant` bei nicht lesbarer Kette, `SEC-111` (h)), V-3 (Kopf und Nummern dieses Plans) und V-4
(ADR-Index) sind eingearbeitet; N-3 (Historie-Zeile zu „ohne Mandanten gilt die Abweichung nie“) bleibt als
Protokoll, die spätere Zeile ersetzt sie.

**Gewählte Lösung (genau eine):** Prüfung je Mandant am Adapter (A). Der Adapter fragt vor der Annahme die Kette des
Mandanten und legt das Ereignis nie an; es entsteht allein bei der Initialisierung eines Prozesses mit der Abweichung
(`SPEC-480` Nr. 6 b): „erzeugt dieselbe Initialisierung ein Audit-Ereignis“, also bei jeder Initialisierung, in der
Kette jedes nicht gelöschten Mandanten, für den der Aussteller gilt). Gelesen wird die Kette in Online-Speicher und
Archiv (`SPEC-481` Nr. 2, `AuditChainStore.records`, `SPEC-441` Nr. 7), sodass die Aufbewahrung des Online-Speichers das
Ereignis nicht entzieht.

- Wer legt das Ereignis an? `CREATE` aus dem Eintrag der Installation (c) und jede Initialisierung mit der Abweichung
  (b); nie der Adapter beim Prüfen.
- Was geschieht beim Entfernen des Eintrags durch einen Prozess ohne Abweichung? Die Zeile verliert ihn (a), die Ketten
  vorhandener Mandanten behalten ihr Ereignis, ein danach angelegter Mandant erhält keines; der abweichende Prozess
  weist dessen Tokens des Ausstellers ab (`TOKEN_REJECTED`, auch bei 3000 Bit und mehr, gespiegelt zu d)), bis eine
  Initialisierung mit der Abweichung es anfügt. Der Prozess ohne Abweichung nimmt Tokens mit 3000 Bit und mehr an und
  weist die kürzeren ab, wie bisher.
- Alternativen (je mit Trade-off): (A) wie beschrieben (gewählt: kein Lastenheft-Change, die Zeile bleibt, wie sie ist;
  kostet einen lesenden Port und einen Abruf je Mandant, Aussteller und Wert und Prozess, und ein Mandant bleibt bis zur
  nächsten Initialisierung mit der Abweichung abgewiesen); (B) den Eintrag der Installation nicht entfernen, solange ein
  Prozess ihn braucht (bräuchte ein Register laufender Prozesse mit Anmeldung, Lebenszeichen und Ablauf, einen neuen
  Datensatz mit Zeitverhalten; ohne es entfernt keine Initialisierung den Eintrag mehr, und der Rückbau braucht eine
  neue Operation des Betreibers; zwei verschiedene Werte desselben Ausstellers passen nicht in einen Eintrag je
  Aussteller); (C) der Adapter legt das fehlende Ereignis beim ersten Token selbst an (heilt sofort, schreibt aber im
  Pfad der Authentisierung, braucht einen schreibenden Port auf der Driving-Seite, einen Akteur ohne Initialisierung und
  hat bei zwei Adaptern einen Wettlauf); (D) gleiche Werte erzwingen, die Initialisierung scheitert bei abweichender
  Zeile (verbietet die schrittweise Umstellung, und ein Prozess sieht nicht, ob der andere noch läuft); (E) Hinnahme
  (widerspricht der unbedingten Zusage von
  [`LH-FA-06`](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) und bräuchte
  einen Change Request des Lastenhefts).
- Fitness Function: `SEC-111` (`make oidc-security-check`, sobald Code vorliegt); rot würde sie, wenn der Adapter allein
  die Zeile der Installation befragte: dann nähme P1 in (a) das Token für D an. Das ist **nicht rot gesehen**, weil es
  keinen Code gibt; der Fall liegt fest, bis der Code ihn trägt.
- Ein neues Audit-Ereignis entsteht nicht: Der Adapter liest und weist mit `TOKEN_REJECTED` ohne Ereignis ab. Der Fall
  „Anhängen scheitert“ gehört darum nicht zu diesem Slice; der Pfad des Anfügens (b), (c) ist unverändert.

**ADR:** geschrieben als
[`ADR-0087`](../../adr/0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md) (`Proposed`):
*Ein abweichender Aussteller wird erst angenommen, wenn die Kette des Mandanten das Ereignis trägt.* Der Weg hat
Architektur-Wirkung (neuer Driving Port `IssuerKeyRecordPort` in `blf-api`, Leseabhängigkeit des Adapters auf die
Ketten); Alternativen (A) bis (E), Fitness Function `SEC-111` und Re-Evaluierungs-Trigger stehen dort.

**Gelesen wurden:** `AGENTS.md`; `harness/README.md`; `harness/conventions.md` und `MR-004`; Baseline-Regelwerk
`modul-04-adrs.md` §Bedrohung, Grenze, Ausgang, `modul-03-spec.md` (Straten, Sicht), `modul-09-implementierung.md`;
`.claude/commands/implement-slice.md`; dieser Slice; der Bericht `2026-11-30-slice-013-nachschau-5` (aus
`wave-009-spec-review`); `SPEC-480` Nr. 1 bis 6, `SPEC-497`, `SPEC-441` Nr. 7, `SPEC-300` Nr. 2 e) und Nr. 3,
`SPEC-428` Nr. 1 und Nr. 3, `SPEC-442`, `SPEC-481`, `SPEC-123` (`SECURITY_POLICY_RELAXED`), `SPEC-267` Nr. 11 f) und
i), `SPEC-279` (Port-Verzeichnis), `SPEC-053`, `SPEC-096`, `SPEC-098`, `SPEC-057`/`SPEC-113` (Register, `THR-071` bis
`THR-078`, `THR-095`, `THR-096`), `SEC-82`;
[`LH-FA-24`](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) i) samt Kriterien,
[`LH-FA-06`](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f); `ARC-055`;
`docs/user/komposition.md`; die Roadmap; der Slice `slice-029` (Form von Ausgang und ADR-Vorschlag);
[`ADR-0077`](../../adr/0077-hingenommene-offenlegung-ueber-fehlerkennung-possible-und-weitergabe.md),
[`ADR-0081`](../../adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md)
und [`ADR-0089`](../../adr/0089-vernichtung-des-tresorschluessels-beim-betreiber-wechsel-der-zeile-wartet.md) (Form
der Hinnahme, nur gelesen; keine gilt hier).

**Weitere Punkte des Berichts** (`NS5-L-1`, `NS5-L-2`, `NS5-I-1`; §1 wies sie `slice-028` zu, der sie nicht nennt und in
`done/` liegt; keiner ist ein Lastenheft-Bedarf), je genau ein Ausgang:

| Punkt | Inhalt | Ausgang | Träger |
|---|---|---|---|
| NS5-L-2 | `SEC-82` (f) prüft von J allein die Annahme mit 3072 Bit, nicht die Abweisung mit 2048 Bit | Spec-Festlegung | `SEC-82` (f) in `spec/specification.md`: J mit 2048 und 3072 Bit; 2048 Bit `TOKEN_REJECTED` |
| NS5-I-1 | Ohne Teilnahme scheitert ein ungültiger Wert nicht bei der Initialisierung, sondern an jedem Token | Spec-Festlegung | `SPEC-480` Nr. 6 d) nennt die Teilnahme als Voraussetzung der Prüfung nach Nr. 1 b); keine Schutzwirkung fehlt |
| NS5-L-1 | „Ohne erfasste Abweichung“ in [ADR-0029](../../adr/0029-zulassung-von-rs256-trotz-tr-02102-1.md) hat eine zweite Lesart | Roadmap-Halbsatz | Zeile `wave-006-adapter` („liest vor dem Bauen“); `SPEC-480` Nr. 6 d) legt die erste Lesart fest |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-009-spec-review` liegt in `done/`, oder der Nutzer zieht den Slice vor.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Prüfung je Mandant verlangt neue Ports oder Datensätze
  über eine hinaus.
- `in-progress` → `open` (blockiert — Carveout?): Eine Voraussetzung im Lastenheft ist nötig und nicht entschieden.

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

- Bis zur Umsetzung kann das Audit eines neuen Mandanten die wirkende Abweichung nicht nennen. — **Ausgang:** weiter
  offen; Träger des Codes: Zeile `wave-006-adapter` der Roadmap (Prüfung je Mandant, `SEC-111`), der Umsetzung des
    Ports:
  Zeile `wave-003-persistenz` (`blf-security`).
- Ein Mandant, den ein Prozess ohne die Abweichung anlegt, bleibt bei den Prozessen mit Abweichung abgewiesen, bis eine
  Initialisierung mit der Abweichung das Ereignis anfügt (Verfügbarkeit, nicht Sicherheit; in `docs/user/komposition.md`
  genannt). — **Ausgang:** weiter offen; Träger
  [ADR-0087](../../adr/0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md), dessen
  Re-Evaluierungs-Trigger „ein Betreiber verlangt eine Heilung ohne Neustart“ Alternative (C) neu bewertet.
- Die Hinnahme zu `THR-094` und die Lösung (A) gelten erst mit der Annahme von
  [ADR-0087](../../adr/0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md)
  (`Proposed`). — **Ausgang:** weiter offen bis zur Annahme durch den Operator; die dritte DoD-Zeile bleibt bis
  dahin offen. Träger: die Entscheidung über die ADR.
- Prüfauftrag, kein Bedrohungsausgang: Ob die TLS-Abweichungen bei verschieden konfigurierten Prozessen
  (`SPEC-267` Nr. 11 i)) dieselbe Lücke tragen, ist nicht geprüft; eine Bedrohung wird nicht behauptet. Bestätigt die
  Prüfung eine Lücke, entsteht dafür ein Slice in `open/` (Modul 4). — **Ausgang:**
  weiter offen; Träger: Zeile `wave-006-adapter` der Roadmap (Kennung `slice-030` NS5-H-1, Trigger „liest vor dem
  Bauen“).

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

- **Was hat funktioniert:** Der Slice liefert allein Spezifikation, Sicht, Fälle, Anleitung, ADR-Vorschlag und
  Roadmap-Träger; es gibt keinen Produktcode im Diff. Review ([Review](../../../reviews/2026-12-03-slice-030.md), w2,
    Stand
  `9f9b4339`) und Verifikation ([Verifikation](../../../reviews/2026-12-03-slice-030-verifikation.md), w3, Stand
    `318c75fb`) liefen
  auf anderen Maschinen als der Bau. Der Implementer fand, dass die Vorgabe des Architects „ohne Mandant gilt der Wert
  der Installation“ nicht fail-closed war (eine verschärfende Abweichung entfiele); festgelegt ist der größere Wert
  (`b581acda`, `SEC-111` (e), (g)). `make gates` ist im Closure-Arbeitsbaum mit dem Inhalt der Closure grün.
- **Was ging anders als geplant:**
  - Review F-1 bis F-14 (0 HIGH, 8 MEDIUM, 6 LOW; dazu 5 INFO), eingearbeitet bis `f28bc110`: TLS-Frage als Bedrohung
    unter Risiken statt als Prüfauftrag (F-1), Nummernblock von `slice-028` doppelt belegt (F-2), Aufrufer und Adapter
    bei genanntem Mandanten (F-3), Rest „Aufruf ohne Mandanten“ dreifach verschieden (F-4), `AuditChainStore`-Nutzer
    (F-5), Last des Lesepfads (F-6), Anleitung gegen Spezifikation (F-7, F-13), DoD sagte Laufzeitverhalten zu (F-8),
    Träger des Ports (F-9), Rand zwei abweichende Werte (F-10), Teilnahme (F-11), Sicht (F-12), Kopf (F-14).
  - **Spec-Commits nach dem Review:** `456ec4f3`, `b581acda` und `0f787514` liegen nach dem Review; die Verifikation
    hat sie als zweiter Leser gelesen. Das Zweitlesen fand V-1 (Trigger der Hinnahme zu `THR-094` ohne Messgröße) und
    V-2 (`SEC-111` (c) gegen das Behalten der bestätigten Antwort), beide durch die Einarbeitung selbst geöffnet;
    dazu V-3 bis V-6 (LOW). Eingearbeitet in `8e23ad0c`, `aceca829`, `463b349b`, `6ded2ae7`, `f28bc110`. Kein Review hat
    die Einarbeitung ein zweites Mal gelesen; N-3 (Historie-Zeile „ohne Mandanten gilt die Abweichung nie“) bleibt als
    Protokoll, die spätere Zeile ersetzt sie.
  - **Nicht gelaufen:** Kein Fall (`SEC-111`, `SEC-82`) ist gefahren; es gibt keinen Code, und `make
    oidc-security-check` führt das Makefile nicht. Belegt ist allein, dass das Doku-Gate Festlegung und Fälle annimmt.
    `THR-090` steht „gemindert“ als Festlegung samt Pflichtfall, ungebaut.
  - **Hingenommen, gilt erst mit der Annahme:** Der Ausgang „akzeptiert“ zu `THR-094` und die Lösung (A) tragen allein
    [ADR-0087](../../adr/0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md) (`Proposed`);
    die Spezifikation trägt die Entscheidung vor der Annahme (Vorbehalt in §3). DoD Zeile 3 bleibt bewusst offen, bis
    der Operator entschieden hat; entscheidet er anders, ist die Spezifikation nachzuziehen.
  - **Punkte des Berichts:** `NS5-H-1` gemindert (`THR-090`, Spezifikation und `SEC-111`) bzw. hingenommen (`THR-094`,
    wie oben). Die TLS-Variante (`SPEC-267` Nr. 11 i)) ist ein Prüfauftrag, kein Ausgang einer Bedrohung; Träger Zeile
    `wave-006-adapter` der Roadmap, bestätigt die Prüfung eine Lücke, entsteht dafür ein Slice in `open/`. `NS5-L-2` und
    `NS5-I-1` je ein Satz der Spezifikation (`SEC-82` (f), `SPEC-480` Nr. 6 d)); `NS5-L-1` ein Halbsatz der Zeile
    `wave-006-adapter`.
- **Berichte:** [Review](../../../reviews/2026-12-03-slice-030.md) (0 HIGH, 8 MEDIUM, 6 LOW, 5 INFO),
  [Verifikation](../../../reviews/2026-12-03-slice-030-verifikation.md) (0 HIGH, 2 MEDIUM, 4 LOW, 5 INFO). Die Closure
    ist von einem
  Planner geschrieben, der seine eigene Notiz nicht reviewt.
- **Folge-Slices:** keiner neu; die Träger sind Zeilen der Roadmap und die Entscheidung über die ADR.
  **Carveouts:** keiner; kein Gate ist rot. **Validation:** nicht nötig; der Slice ändert Spezifikation und Anleitung,
  ein Wert für End-Nutzer entsteht erst mit dem Code.
- **Risiken aus §6:** (1) Audit eines neuen Mandanten nennt die Abweichung erst mit dem Code: weiter offen, Träger
  Zeilen
  `wave-006-adapter` und `wave-003-persistenz` der Roadmap. (2) Mandant bleibt bei Prozessen mit Abweichung abgewiesen:
  weiter offen, Träger
    [ADR-0087](../../adr/0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md)
  (Trigger „Heilung ohne Neustart“). (3) Hinnahme und Lösung (A) gelten erst mit der Annahme: weiter offen, Träger die
  Entscheidung des Operators über die ADR. (4) TLS-Prüfauftrag: weiter offen, Träger Zeile `wave-006-adapter`
  („liest vor dem Bauen“).
- **Beobachtungs-Register** (Zähler folgen den Evidence-Dateien; nichts gesetzt): neun vorhandene Klassen zitiert, je
  `evidence/slice-030.md`. Sieben stehen auf `verkörpert`:
  - [`BEO-ALL/tragende-stelle-ohne-fall`](../observations/BEO-ALL/tragende-stelle-ohne-fall/observation.md)
  - [`BEO-ALL/korrektur-erzeugt-neue-luecke`](../observations/BEO-ALL/korrektur-erzeugt-neue-luecke/observation.md)
  - [`BEO-ALL/kopf-des-plans-hinter-diff-und-dod`](../observations/BEO-ALL/kopf-des-plans-hinter-diff-und-dod/observation.md)
  - [BEO-ALL/uebergebener-befund-ohne-traeger](../observations/BEO-ALL/uebergebener-befund-ohne-traeger/observation.md)
  - [BEO-ALL/abweichung-gedeckt-von-proposed-adr](../observations/BEO-ALL/abweichung-gedeckt-von-proposed-adr/observation.md)
  - [`BEO-ALL/spec-commit-nach-dem-review`](../observations/BEO-ALL/spec-commit-nach-dem-review/observation.md)
  - [`BEO-ALL/dod-sagt-ungebautes-zu`](../observations/BEO-ALL/dod-sagt-ungebautes-zu/observation.md)
  Zwei stehen auf `offen`:
  - [`BEO-ALL/fall-legt-verstoss-gegen-die-spezifikation-fest`](../observations/BEO-ALL/fall-legt-verstoss-gegen-die-spezifikation-fest/observation.md) (mit diesem Slice 3×)
  - [`BEO-ALL/last-der-pruefung-beim-laden-ungemessen`](../observations/BEO-ALL/last-der-pruefung-beim-laden-ungemessen/observation.md) (2×)
  Neu, Stand `offen` (1×):
  - [`BEO-ALL/vorgabe-ohne-richtungspruefung-nicht-fail-closed`](../observations/BEO-ALL/vorgabe-ohne-richtungspruefung-nicht-fail-closed/observation.md)
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert):** Eine Vorgabe, die
  zwischen zwei Zahlenwerten wählt, wird vor der Übergabe gegen die Richtung der Boundary-Kriterien geprüft: Kann der
  gewählte Wert die Grenze lockern, ist sie nicht fail-closed (hier: „ohne Mandant gilt der Wert der Installation“ ließ
  eine verschärfende Abweichung entfallen; der Implementer fand es). Ein Fall, der auf einen anderen folgen kann, nennt
  seinen Ausgangszustand je Prozess (V-2); die Einarbeitung nach dem Review wird ein zweites Mal gelesen, weil sie die
  Lücken der Verifikation selbst geöffnet hat (V-1, V-2). `fall-legt-verstoss-gegen-die-spezifikation-fest` erreicht mit
  diesem Slice 3× und ist nicht verkörpert; der Lese-Schritt gehört zur nächsten Welle-Closure, Anker dann
  `seit slice-030`. Verkörpert wurde mit diesem Slice nichts; keine Datei einer Regel. **Benannte Lücke:** Ob die
  Datenhaltung den Abruf der Kette je Token ohne Ereignis trägt, ist ungemessen; `SPEC-203` fährt keinen Mandanten ohne
  Ereignis; Träger ist `THR-094` mit dem Trigger der ADR.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** keine Treffer.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
