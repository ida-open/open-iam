# Slice slice-098: Ablage der archivierten Nachweise und des Vertrauensankers

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** ohne Welle.

**Bezug:** [LH-QA-18](../../../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin),
[LH-QA-12](../../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates),
[ADR-0013](../../adr/0013-sbom-und-software-supply-chain-security.md),
[ADR-0011](../../adr/0011-threat-modeling-und-security-architecture.md).

**Berührte Spec-Stellen:** `SPEC-071` Nr. 2 c) und Nr. 3 · `SPEC-090` · `SPEC-498` Nr. 5 · `SPEC-198` · `SPEC-127` Nr. 2
a) · `SPEC-116` (`SC-17`, `SC-18`) · `SPEC-115` (`THR-016`, `THR-017`, neu `THR-080`, `THR-081`). Gelesen, nicht
geändert (Ausgang in §6): `SPEC-056`, `SPEC-146` Nr. 11, `SPEC-212`.

**Verantwortlich:** Claude Code (Maschine w2, Zweig `slice-098`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

**Ziel:** Drei Stellen der Spezifikation zur Lieferkette nennen einen Ablageort nicht oder lassen eine Grenze
unbenannt. N-M-3: `SPEC-071` Nr. 2 c) zählt die „in den Nachweisen früherer Releases archivierten“ Records;
`SPEC-090` und `SPEC-498` Nr. 5 legen nur Kennungen ab, und wie das Gate ohne Netz an die früheren Nachweise kommt,
steht nirgends. N-M-9: `SPEC-198` nennt den Ablageort des Vertrauensankers nicht, den `SC-14` gegen `SPEC-127` Nr. 2
a) abweist. N-I-1 und N-I-2 (INFO) gehen mit.

Befunde: Verifikation `slice-031` N-M-3, N-M-9, N-I-1 und N-I-2 der Nachschau zu `slice-031` (Bericht im Archiv von
`wave-009-spec-review`; Teil „Gates, Release, Lieferkette“). N-I-1:
[LH-QA-12](../../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates) und `SPEC-056`
begrenzen die Akzeptanz einer Bedrohung auf zwei Records, auch mit anderem `scope`. N-I-2: Variante N mit `deny` ist
nicht als eine Form gemessen, für Vault fehlt ein Pflichtfall zur Eskalation am Ziel. Ausgang je Befund: eine Zeile
in der Closure-Notiz dieses Slice.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Das Anwenderdoku-Stück N-M-10 der Nachschau (`refint`) — geht an `slice-096`, ein anderer Gegenstand.
- Eine Änderung von [LH-QA-12](../../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates)
  zu N-I-1 — wäre ein Change Request; der Slice nennt, ob die Begrenzung beabsichtigt ist, und ändert das Lastenheft
  nicht.
- Eine Messung der Variante N mit `deny` und ein Bau der Prüfung (N-I-2) — die Messung braucht eine Testinstanz; der
  Slice schreibt höchstens den Pflichtfall.
- Die Gates `supply-chain-check` und `release-evidence-check` selbst — sie kommen mit `wave-008-release`.

## 2. Definition of Done

- [ ] N-M-3: Die Ablage, aus der das Gate ohne Netz die Records früherer Releases zählt, steht in der Spezifikation
      (Feld und Ort im Release-Nachweis nach `SPEC-090` und `SPEC-498` Nr. 5), mit Pflichtfall bei fehlender Ablage.
- [ ] N-M-9: `SPEC-198` nennt Ablageort des Vertrauensankers und Aussteller bzw. Workflow-Kennung, oder überlässt
      sie ausdrücklich der Harness-Konfiguration; `SC-14` (gelesen, unverändert) und `SPEC-127` Nr. 2 a) lesen sich dazu
      gleich.
- [ ] N-I-1 und N-I-2: je ein Ausgang (Fassung · Pflichtfall · akzeptiert mit Begründung · entfällt · weiter offen mit
      Träger) in der Closure-Notiz.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel
      nach Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder
      eine weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine
      Beobachtung angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (`SPEC-071` Nr. 2 c), neu Nr. 3) | update | N-M-3: Ablage `release-nachweise/<linie>/<version>.json` und Liste `versionen.txt` je Versionslinie (`blf`, `iam`); das Gate liest allein sie, ohne Netz; `ERROR` bei Version ohne Datei, nicht lesbarer Datei, Record ohne `record` |
| `spec/specification.md` (`SPEC-498` Nr. 5, `SPEC-090`) | update | N-M-3: Feld `record` je angewandter Genehmigung im Nachweis; Abgleich und Gegenprobe führen es |
| `spec/specification.md` (`SPEC-116` `SC-17`, Verzeichnis der Anforderungen) | update | N-M-3: Pflichtfall der Ablage: Zählung einmal, Verbot, widerrufener Schlüssel, `RiskAcceptance`, drei Negativfälle |
| `spec/specification.md` (`SPEC-115` `THR-017`, `THR-080`, `THR-081`) | update | Ausgang der Bedrohungen zu Ablage und Eintrag des Ankers; `THR-017` nennt die nicht erneute Prüfung |
| `docs/plan/planning/in-progress/roadmap.md` (Zeile `wave-008-release`) | update | Schreibweg der Ablage und Stufe und Weg von `THR-080`, `THR-081` |
| `spec/specification.md` (`SPEC-198`, `SPEC-127` Nr. 2 a)) | update | N-M-9: Aussteller und Kennung im Eintrag der Harness-Konfiguration, im Repository versioniert; kein Schlüssel der Gate-Konfiguration; Grenze |
| `spec/specification.md` (`SPEC-116` `SC-18`, `SPEC-115` `THR-016`) | update | N-M-9: Pflichtfall zum fehlenden, leeren oder unvollständigen Eintrag (`ERROR`) |
| `spec/specification.md` (Historie) | update | je Änderung eine Zeile |
| `docs/user/`, `docs/developer/` | keine | Beide Gates entstehen mit `wave-008-release`; keine Anleitung nennt sie (`grep` auf Lieferkette, Release-Nachweis, Vertrauensanker) |
| `SPEC-056`, `SPEC-146`, `SPEC-212` | keine | N-I-1 und N-I-2: Ausgang in §6, keine Änderung der Spezifikation |

## 4. Trigger

**Start** (`next` → `in-progress`): `slice-069` liegt nicht in `in-progress/` (er ändert Berichtsfelder in
`SPEC-090` und `SPEC-498`, dieselben Abschnitte wie Punkt 1) und `slice-054` ändert `SPEC-127` nicht gleichzeitig
(beobachtbar: `grep` der Kennungen über `docs/plan/planning/in-progress/`).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Ablage verlangt ein neues Gate oder einen neuen Berichtstyp — der Punkt geht
  als eigener Slice an die Zerlegung.
- `in-progress` → `open` (blockiert): `slice-069` ändert die Felder des Release-Nachweises so, dass Punkt 1 neu zu
  lesen ist.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- Die Ablage der Nachweise widerspricht `SPEC-073` oder `SPEC-168` an anderer Stelle — **Ausgang:** bei Closure. Lesung
  vor dem Code: kein Widerspruch zu `SPEC-073` (Gate-Lauf ohne Netz), `SPEC-168` (Verfahren unberührt),
  [ADR-0013](../../adr/0013-sbom-und-software-supply-chain-security.md) Nr. 7 und Nr. 8 (Records und
  Vertrauensanker-Satz im Repository) und [ADR-0064](../../adr/0064-betriebsart-der-genehmigungen.md) Nr. 5 (Betriebsart
  bei der Prüfung).
- Eine Fassung öffnet eine neue Lücke (`BEO-ALL/korrektur-erzeugt-neue-luecke`) — **Ausgang:** bei Closure. Die Grenzen
  der Fassung stehen in der Spezifikation (`SPEC-071` Nr. 3 d), `SPEC-198`): Das Gate erkennt nicht, dass eine Version,
  die kein Bericht als `previousVersion` nennt, nie eingetragen oder samt Datei entfernt wurde, und nicht, wer den
  Eintrag des Ankers geändert hat. Archivierte Records prüft es nicht erneut; eine gefälschte Datei erhöht die Zählung
  und kann über `expiresAt` und `extends` die zulässige Höchstdauer der Verlängerung weiten. Ausgang beider Bedrohungen:
  je eine Zeile des Registers (`THR-080`, `THR-081`, Hoch) mit Gegenmaßnahme, Fall (`SC-17`, `SC-14`, `SC-18`), „Nicht
  verhindert“ und dem Weg nach
  [LH-QA-12](../../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates); Träger der
  Entscheidung des Security Owners ist die Zeile `wave-008-release` der Roadmap. Die Ablage führt die Versionslinie
  (`blf`, `iam`, getrennt versioniert nach `SPEC-200`) als Unterverzeichnis, damit zwei Linien mit gleicher Nummer nicht
  dieselbe Datei wählen. Schreibweg der Ablage: eigene Änderung nach dem Release, die `make gates` durchläuft (der Hook
  `.githooks/pre-push` weist eine JSON-Datei ohne Gate-Lauf ab; er ist ein Stolperdraht, seine Grenzen stehen in
  `harness/README.md` §Sensors); das nächste Release beginnt erst nach ihrer Übernahme, `make release-evidence-check`
  hält es über `previousVersion`. Der fehlende Record ist am früheren Release `ERROR` (fehlender Nachweis, Exit 2), am
  laufenden ein Befund (`FAIL`, Exit 1).
- Verglichene Wege, N-M-3 (Ablage): **(A, gewählt)** Datei und Liste im Repository, vom Release-Prozess nach der
  Veröffentlichung abgelegt — ohne Netz lesbar, kein neuer Berichtstyp, kein neues Gate. (B) Ablage des
  Release-Prozesses wie der Advisory-Snapshot, Ort offen — löst N-M-3 nicht. (C) Nachweis als veröffentlichte Datei der
  Release — braucht das Netz beim Gate oder einen Schritt mit Netz, und die Publikationsmatrix wächst.
- Verglichene Wege, N-M-9 (Anker): **(b, gewählt)** Eintrag der Harness-Konfiguration, im Repository versioniert (Muster
  von `SPEC-199` und `SPEC-201`; [ADR-0013](../../adr/0013-sbom-und-software-supply-chain-security.md) Nr. 8 nennt den
  „im Repository versionierten Vertrauensanker-Satz“). (a) die Werte in der Spezifikation — das Repo hat noch keinen
  Release-Workflow, der Wert wäre erfunden. (c) geschützte Einstellung wie `SPEC-499` — das Gate prüft den Schutz der
  Einstellung nicht, die Genehmigungen brauchen sie, weil der geprüfte Stand sich nicht selbst genehmigen darf, die
  Identität des Workflows nicht.
- Dieselbe Frage („woher ohne Netz?“) stellen `SPEC-081` (Referenzartefakte bestehender Releases) und `SPEC-197`
  (veröffentlichte SBOMs). Sie sind nicht Gegenstand von N-M-3 — **Ausgang:** weiter offen; **Träger:** die Zeile
  `wave-008-release` der Roadmap (Ablage wie `SPEC-071` Nr. 3, `SPEC-081` und `SPEC-197` vor dem Bauen lesen).
- **N-I-1 — Begrenzung der Akzeptanz auf zwei Records, auch mit anderem `scope`.** Beabsichtigt ist die Begrenzung je
  `threatId` nach dem Wortlaut:
  [LH-QA-12](../../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates) („eine weitere
  Akzeptanz derselben Bedrohung ist die Verlängerung“) und die Messmethode prüft „zweimal verlängerte“ Akzeptanzen;
  `SPEC-056` führt `threatId` als Schlüssel. Dass auch ein anderer `scope` zählt, ist eine Folge, die weder das
  Lastenheft noch [ADR-0011](../../adr/0011-threat-modeling-und-security-architecture.md) gesondert entscheidet. Das
  Lastenheft ändert dieser Slice nicht (Change Request, Draft 0.93.0). Verglichen: (1) beibehalten — der `scope` der
  `RiskAcceptance` hat keine Wertemenge (das Register führt in der Spalte Scope `Basis`, `Beide` und `Weitere`), ein
  Schlüssel `threatId` plus `scope` ließe die Grenze mit jedem neuen Wert umgehen; (2) Schlüssel `threatId` plus `scope`
  mit geschlossener Menge — lockert allein, wo der `scope` eine echte Einheit benennt; (3) Zähler zurücksetzen, wenn die
  Bedrohung zwischenzeitlich `MITIGATED` war — ändert die Lebenszeit-Aussage. Entscheidung des Architects: Option 1. —
  **Ausgang:** akzeptiert mit dieser Begründung, Fassung unverändert; die Annahme braucht keinen Träger. Sie kippt
  beobachtbar mit der ersten zweiten Akzeptanz mit anderem `scope`, die abläuft, ohne dass die Gegenmaßnahme steht; dann
  ist das eine neue Entscheidung über (2) oder (3), nicht Teil dieses Slice.
- **N-I-2 — Vault, Form N mit `deny` nicht als eine Form gemessen; kein Pflichtfall zur Eskalation am Ziel.** Beides
  nennen schon [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) (Option N: „N mit `deny` ist nicht
  als eine Form gemessen“; die Probe `vault-varianten-2.2.2` misst `deny` an den Formen P und T) und `SPEC-212` („Für …
  HashiCorp Vault gibt es keinen Pflichtfall“). Ein Pflichtfall in der Spezifikation entsteht hier nicht: Die einzige
  Testumgebung der Spezifikation für Vault ist OpenBao, als `EMULATION` ausgewiesen (`SPEC-205`), und
  [ADR-0024](../../adr/0024-testumgebungen-der-cloud-ziele.md) hat das Vault-Image wegen der Lizenz verworfen (Option
  C); die Aussagen der Tabelle in `SPEC-212` gelten ausdrücklich nicht für OpenBao. Ein Fall gegen OpenBao belegte
  nichts von dem, was die Tabelle zu Vault sagt. — **Ausgang:** weiter offen (die Spezifikation führt das Fehlen als
  benannt, es zählt nicht höher). **Träger:** `slice-006` (offen; der Vault-Teil nennt „es gibt keinen Pflichtfall am
  Ziel“; der Schnittvorschlag führt ihn als Liefer-Punkt „Pflichtfall am Ziel“); **Trigger:** der Schnitt von
  `slice-006` bei der Planung von `wave-006-adapter` oder eine Testinstanz mit echtem Vault. Entwurf des Falls, benannt
  statt gebaut, nach dem Muster von `CLOUD-E2E-014`: mit dem Token der Identität unmittelbar an Vault in der
  Pflichtkonfiguration mit `deny` (a) die eigene Entity über Kennung und über den Namen ändern (auch mit Großbuchstaben
  im Namen), eine Gruppe ohne Präfix anlegen, sich in eine Gruppe mit nicht gelisteter Policy aufnehmen, eine nicht
  gelistete Policy setzen: verweigert; (b) Entzug, Gruppe mit Präfix: gelingt; Gegenprobe mit Überschussrechten. Der
  Vault-Teil von `slice-006` nennt die Form N mit `deny` noch nicht; die Zeile gehört dorthin (Planer).

## 7. Closure-Notiz

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/zugesagte-grenze-als-verstellbarer-default` und
`BEO-ALL/zusage-ohne-prueffall` — beide treffen den Gegenstand; Zähler bleiben, der Slice setzt keinen.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
