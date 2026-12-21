# Slice slice-073: Ausgelieferte Policy statt fester Zuteilung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) (Scope);
[ADR-0043](../../adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md),
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md).

**Berührte Spec-Stellen:** `SPEC-384` · `SPEC-126`

**Verantwortlich:** —

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Referenzanwendung autorisiert über die ausgelieferte Policy aus `blf-policy` , die ein
Berechtigungsmodell
auswertet (`SPEC-384`); ohne aktives Modell verweigert sie alles, worüber sie entscheidet
([ADR-0043](../../adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md) Nr. 4). Die feste Zuteilung
`GrantPolicy`
ist heute deny-by-default, also kein Rechte-Loch, aber nicht die ausgelieferte Policy. Der Slice gehört zum Umfang
von
`wave-004-kern`, die die Policy baut; die Roadmap führt ihn dort.

Wave 003 liefert die Modellaktivierung für das Messprofil in
[slice-267](../done/wave-003-persistenz/slice-267-signierten-mandantenmodellstand-aktivieren.md) und bindet sie in
[slice-268](../done/wave-003-persistenz/slice-268-aktives-modell-in-neuberechnungs-messkomposition-binden.md) an
Policy und Worker.
[Slice 294](../done/slice-294-signiertes-mandantenmodell-und-policy-lesesicht.md) liefert Modellreader,
Compiler und lesende Policy am PostgreSQL-Bestand.
[Slice 291](../done/slice-291-rechtewirksame-objektmutation-und-sperrwahl-anbinden.md)
bindet den Vorteilsweg des Objektpfads. Dieser Slice stellt die Referenzkomposition auf diese Bausteine um.
Die `Basiskomposition` bindet den Vorteilsweg nur mit `tenantPolicyEnabled = true`; mit dem Default `false` bleibt
`GrantPolicy` die Policy. Mit DoD 2 entfällt dieser Default.
[Slice 321](../done/slice-321-loeschen-und-relationsbefehle-unter-aktivem-modell-pruefen.md) bindet Löschen und
Relationsbefehle unter aktivem Modell, die der Relationswechsel und die Löschung einer gelesenen Relation brauchen.
Vor dem Start der Referenzkomposition mit Identity-Typartefakt sind die Teilnehmer nach SPEC-341 Nr. 1 angebunden.

[Slice 298](../done/slice-298-mandantengebundene-principal-und-ruhenssicht-anbinden.md) und
[Slice 299](../done/slice-299-produktive-policy-leser-fuer-zugriffsdaten-binden.md)
liefern Principal- und Ruhenssicht sowie produktive
Access-Quellen. [Slice 301](../done/slice-301-geschuetzte-identitaetsmutation-und-pflichtbindung-anbinden.md)
bindet den geschützten Identity-Objektpfad.
[Slice 300](../done/slice-300-prozesszuweisung-und-entzug-geschuetzt-ausfuehren.md)
führt die geschützte Prozesszuweisung und den Entzug aus. Welle 004 nutzt dafür die Referenzinstallation ohne
Governance-Antragsweg nach SPEC-314 Nr. 1.

Die Vorteilsprüfung für rechtewirksame Relationswerte vereinigt die offenen Urheber aller tatsächlich gelesenen
Kanten und Endobjekte nach `SPEC-386` Nr. 8 b) und e). Der gemeinsame Durchstich belegt, dass die Policy einen
aus einer Relationsänderung neu berechneten Wert zur Zuweisung und zum Entzug einer Rolle verwendet.

Der Policy-Graph aus
[slice-455](../done/wave-011-testabdeckung/slice-455-offene-e2e-nachweise-der-referenzanwendung-zuschneiden.md)
§3 trägt die Gegenprobe für `SPEC-384` Nr. 2 f) am bestehenden Nachweis der Modellbindung. Sie vergleicht dieselbe
Relationsfrage bei unverändert wirksamer Rolle, erreichbarem Ziel desselben Typs und unverändertem Pfad. Eine
neutrale Quellressource hält das unabhängige Verbot aus dem Fall heraus. Der Zielwert allein entscheidet zwischen
`ALLOW` und `DENY`.

Löst [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-32 auf.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Modell der Installation für die Mandantenverwaltung — `wave-005-iam`.
- Eingebaute Policy-Datensatzpfade bei Zuweisungen, Anträgen und Kampagnen — `wave-005-iam` mit ihren
  produktiven IAM-Datensatzlesern. Die Referenzkomposition belegt hier den Objekt- und Relationsweg.
- Vertragsfälle des Policy-Ports ([ADR-0044](../../adr/0044-vertrag-des-policy-ports.md)) — Contract-Fixtures von
  `wave-002-ports`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Die Referenzkomposition bindet die nach SPEC-384/385 nachgewiesene Policy und die beim Kompositionsstart
      erforderlichen Verträge. Ohne aktiven Stand verweigert der integrierte Weg, worüber die Policy entscheidet.
      Beim aktiven Stand belegt die Gegenprobe derselben Relationsfrage `ALLOW` bei passendem und `DENY` bei
      abweichendem Zielattribut. Rolle, Zieltyp und Pfad bleiben wirksam. Der Fall wird bei einem Bruch des
      eingebundenen Verhaltens rot.
- [ ] Die Referenzanwendung liefert ein Modell für die Berechtigungen des Wegs und aktiviert es; `GrantPolicy` steht
      in keiner Komposition mehr; `make e2e-embedded` und `make keycloak-e2e-embedded`
      grün.
      Ein tatsächlicher Relationswechsel ändert den berechneten Wert. Zuweisung und Entzug der Rolle werden für
      denselben Mandanten in PostgreSQL, im Policy-Entscheid und am Ziel Keycloak sichtbar. Ein fehlender aktiver
      Modellstand sowie eine fehlende Pflichtbindung haben ihren eigenen Abweisungsfall.
- [ ] Das Fixture für E2E-042 führt die Nachholarbeit aus Slice 284 und die Rechtewirkung des aktiven Modells
      zusammen. Es beschreibt beide Ausgangszustände der Outbox-Zeile und die Orakel nach SPEC-085. Die
      Basiskomposition belegt die vorhandenen Nachhol- und Prozesspfade. Den Lauf des Fixtures im verteilten
      Betriebsmodell trägt [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) in Welle
      007.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder
  eine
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
| `blf-policy` in der Referenzkomposition | update | Den lesenden Kernvertrag aus Slice 294 mit den produktiven Aufrufern verbinden |
| Basiskomposition, Modell der Referenzanwendung | update | Modell liefern und aktivieren |
| Tests | update | Fälle mit und ohne Modell. `TenantPolicyGraphDurchstichTest.kt` trägt die Zielattribut-Gegenprobe. |
| `tests/e2e/` | neu / update | Fixture E2E-042 nach SPEC-083 mit beiden Ausgangszuständen und den Orakeln aus SPEC-085; Übergabe an den Runner in Welle 007. |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |

- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Welle 004 ist eröffnet. Slices 294, 291, 298, 299, 300, 301 und 321 liegen in
`done/`.
Die Teilnehmer nach SPEC-341 Nr. 1 und die Pflichtverträge nach SPEC-388 und SPEC-366 sind für die
Referenzkomposition bindbar. Die Nachholarbeit aus Slice 284 und der Prozesspfad der Basiskomposition
sind für den Aufbau des E2E-042-Fixtures produktiv gebunden.
Der Relations- und Rollenaufbau kann die geprüften Quellen im gleichen Mandanten
aufrufen. Fällt sein produktives Prozessprofil unter SPEC-401 Nr. 4, liegt
[slice-543](../done/slice-543-standwahl-ohne-eigenaenderungen.md) mit dem Kandidatenweg in `done/`; führt das
Profil über
einen `BRANCH`, auch [slice-544](../done/slice-544-wegwechsel-mit-rueckwechselgrenze.md), und schreibt es mit
einem
Objektbefehl am auslösenden Objekt, auch [slice-545](../in-progress/slice-545-eigenaenderungen-mit-positionsbelegen.md).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Das Modell des Wegs verlangt Bedingungen, die die
  Regelsprache der Welle noch nicht auswertet; DoD Punkt 2 wartet dann auf deren Slice.
- `in-progress` → `open` (blockiert — Carveout?): Eine Folge-ADR zu
  [ADR-0043](../../adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md) ändert den Startweg ohne Modell.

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

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` als Risiko in §6.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
