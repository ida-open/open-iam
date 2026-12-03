# Slice slice-092-sicht-ablaeufe-ohne-sequenzdiagramm: Abläufe ohne Sequenzdiagramm in der Sicht

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:** [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[LH-FA-42](../../../../spec/lastenheft.md#lh-fa-42--rezertifizierung),
[LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten).

**Berührte Spec-Stellen:** `SPEC-041` · `SPEC-005` Nr. 4 · `SPEC-222` Nr. 3 · `SPEC-236` Nr. 4 · `SPEC-241` · `SPEC-363`
· `SPEC-312` · `ARC-025` · `ARC-056` · `ARC-062` · `ARC-095` · `ARC-079`; dazu die Stellen, auf die Diagramme und Prosa
der Sicht sich zusätzlich stützen: `SPEC-005` Nr. 6 · `SPEC-386` Nr. 6 · `SPEC-440` Nr. 6 g) · `SPEC-486` · `SPEC-531` ·
`SPEC-458` · `SPEC-222` Nr. 2 und Nr. 6 a) · `SPEC-236` Nr. 3 d) und Nr. 7 d) · `SPEC-239` Nr. 7 b) · `SPEC-140` c) ·
`SPEC-366` Nr. 3 · `SPEC-314` Nr. 4 · `SPEC-315` Nr. 4 und Nr. 5 · `ARC-061` · `ARC-098`; geändert in der Spezifikation
(§3): [`LH-FA-03.a`](../../../../spec/specification.md#lh-fa-03a--recalculation) Nr. 4 · `SPEC-441` Nr. 6 samt
Vertragsfall `PERS-CT-12` · `SPEC-222` Nr. 3 · `SPEC-363` Nr. 2 (samt Lesart zu
[LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) a)) ·
`SPEC-531` Nr. 1 · `SPEC-085` (`E2E-053`, Orakel je Auftrag) · `SPEC-367` (`BES-E2E-014`) · `SPEC-057` (`SEC-97`) · die
Zeilen der Rückverfolgung zu
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) und
[LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) · die
Historie der Spezifikation

**Verantwortlich:** w1 (Zweig slice-092)

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Sicht zeigt als Sequenzdiagramme die Abläufe, die die Spezifikation festlegt und die kein Diagramm
führen: Aktivierung eines Regelpakets mit Abbruch der Instanzen und Aktivierungsauftrag, Prüfpunkt der Audit-Kette,
Schlüsselwechsel der Pseudonymisierung, Lauf der Bestandsaufnahme und Rezertifizierung.

**Herkunft:** Der Abgleich in §3 von `slice-076-sicht-zustandsmaschinen-verlinkung-ablaeufe-telemetrie` fand die
Lücke; die Sicht führt für diesen Gegenstand kein Diagramm.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Ein Diagramm, das etwas zeichnet, was die Spezifikation nicht sagt — die Sicht ist abgeleitet. Eine Lücke der
  Spezifikation, die beim Zeichnen auffällt, schließt der Slice in `spec/specification.md` (Regel „Lücke in der
  Spezifikation schließen“, nicht Gegenstand der Sicht); sie steht in §3 als Lücke, nicht im Diagramm.
- Die Verlinkung der `SPEC-*`- und `ARC-*`-Nennungen — Gegenstand von `slice-077-sicht-verlinkung-der-kennungen`; die
  Prosa unter den neuen Diagrammen folgt der dort gesetzten Form.
- Zustandsmaschinen und Abläufe, die dieser Slice nicht nennt — sie stehen im Abgleich von
  `slice-076-sicht-zustandsmaschinen-verlinkung-ablaeufe-telemetrie` und tragen je einen eigenen Slice.
- Inhaltliche Änderungen an der Sicht über die Diagramme dieses Slice hinaus — anderer Vorgang.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] **Katalog.** Ein Sequenzdiagramm der Aktivierung eines Regelpakets (`ARC-025`, `SPEC-041`) mit Abbruch der
  Instanzen (`SPEC-005` Nr. 4) und Aktivierungsauftrag der Neuberechnung.
- [x] **Audit und Schlüssel.** Sequenzdiagramme des Prüfpunkts der Audit-Kette (`ARC-056`, `SPEC-222` Nr. 3) und des
  Schlüsselwechsels mit Lauf der Pseudonymisierung (`ARC-062`, `SPEC-236` Nr. 4, `SPEC-241`).
- [x] **Bestand und Kampagne.** Sequenzdiagramme des Laufs der Bestandsaufnahme (`ARC-095`, `SPEC-363`) und der
  Rezertifizierung (`ARC-079`, `SPEC-312`).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update in `docs/user/`: `auftraege-und-warteschlangen.md` (Aktivierungsauftrag je betroffenem Typ, je Objekt
  seines Typs) und `ziele-und-quellen.md` (verwaister Lauf der Bestandsaufnahme) sind nachgeführt; die Prüfung gegen die
  übrigen Seiten und das Häkchen folgen bei der Closure.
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
| `spec/architecture.md` | update | Sequenzdiagramme der Abläufe samt Verweisen auf die Abschnitte |
| `spec/specification.md` ([`LH-FA-03.a`](../../../../spec/specification.md#lh-fa-03a--recalculation) Nr. 4, `SPEC-441` Nr. 6, `PERS-CT-12`, `SPEC-222` Nr. 3, `SEC-97`, `SPEC-363` Nr. 2, `SPEC-531` Nr. 1, `E2E-053`, `BES-E2E-014`) | update | die drei Lücken unten, in der Spezifikation geschlossen (Regel „Lücke in der Spezifikation schließen“, §1) |

Kein Code, keine Testdatei; die Änderung an `spec/specification.md` betrifft allein die drei Lücken unten; geprüft
wird mit `make gates`.

- Vor jedem Diagramm wird der Abschnitt der Spezifikation vollständig gelesen; was er zu einem Zustand, Übergang oder
  Anfangszustand offen lässt, ist eine Lücke und kein Diagramminhalt.
- Die Diagramme folgen der Form der vorhandenen Zustandsdiagramme und Sequenzen der Sicht (Mermaid, Zeilen ≤ 120
  Zeichen).

**Stand der Umsetzung:** Sechs Sequenzdiagramme stehen in `spec/architecture.md`, je im Abschnitt ihrer Komponente:
die Aktivierung eines Regelpakets in `ARC-025` (nach dem Zustandsdiagramm), der Prüfpunkt der Audit-Kette in einem
neuen Abschnitt `ARC-056` (vor `ARC-058`), die Bestandsaufnahme in Bestandsaufnahme und Zielkonfiguration (nach dem
Zustandsdiagramm des Laufs, vor dem Ablauf der Zielkonfiguration), der Schlüsselwechsel mit Lauf der Pseudonymisierung
in Pseudonymisierung (nach dem Zustandsdiagramm des Laufs) und die Rezertifizierung als zwei Diagramme in Governance
(Anlegen und Start; Entscheidung und Fristende), vor dem Ablauf der Zugriffsanfrage. Der Frische-Marker `Letzte
Änderung` steht auf `2026-12-03`. Die Prosa unter jedem Diagramm verlinkt die Abschnitte in der Form von `slice-077`.
Drei Lücken der Spezifikation hat die Zeichnung gefunden; alle drei sind in der Spezifikation geschlossen (Regel „Lücke
in der Spezifikation schließen“, §1), und die Sicht folgt ihnen:

- **Befund 1, Aktivierungsauftrag je Typ:**
  [`LH-FA-03.a`](../../../../spec/specification.md#lh-fa-03a--recalculation) Nr. 4 legt den Auftrag je betroffenem
  Typ an; der Datensatz `ActivationJob` trägt `typeId` und ist je `(packageId, sequence, typeId)` einmal vorhanden
  (`SPEC-441` Nr. 6). Die Aufträge eines Stands schließen unabhängig ab, und die Aktivierung wartet auf keinen;
  Pflichtfall `E2E-053`, Eindeutigkeit je Schlüssel im Vertragsfall `PERS-CT-12`. Die Sicht sagt „je Objekt seines Typs“
  in Nachricht und Prosa (`ARC-025`).
- **Befund 2, Lauf der Bestandsaufnahme ohne Worker:** `SPEC-531` Nr. 1 sagt „beginnt oder setzt fort“, der Datensatz
  `InventoryRun` führt weder Lease noch Cursor. Den verwaisten Lauf in `RUNNING` beginnt der nächste Aufruf von vorn
  (`SPEC-363` Nr. 2, `SPEC-531` Nr. 1); Pflichtfall `BES-E2E-014`. Die Lease nach `SPEC-486` Nr. 1 gilt nicht für
  `InventoryRun` (`SPEC-531` Nr. 1). Die Sicht nennt das im Abschnitt der Bestandsaufnahme (`ARC-095`). Die Grenze des
  Laufs, der den Worker jedes Mal abstürzen lässt, steht in §6.
- **Befund 3, Sperre des Kettenkopfs bei Signaturausfall:** `SPEC-222` Nr. 2 d) sperrt den Kettenkopf bis zum Commit,
  Nr. 3 lässt die Appends weiterlaufen und sagt nicht, wann die Sperre fällt. Sie gilt je Versuch und fällt mit seinem
  Ende; zwischen den Versuchen der Wiederholung hält die Erzeugung keine (`SPEC-222` Nr. 3, Folge des „Appends laufen
  weiter“, kein neuer Mechanismus); Pflichtfall `SEC-97` fügt einen Append in der Pause ein. Das Diagramm des Prüfpunkts
  zeichnet die Wiederholung als Schleife über ganze Versuche.

Die Verifikation fand drei Reste, eingearbeitet: das Orakel von `E2E-053` gilt je Auftrag und hängt nicht von der
Reihenfolge der Aufträge von T1 und T2 ab (der Auftrag von Stand 1 bleibt neben dem von Stand 2, gestützt auf `SPEC-441`
Nr. 6); `BES-E2E-014` baut je Fall einen frischen Abbruch, der erste Fall endet mit `COMPLETED`; die Anwenderdoku
`ziele-und-quellen.md` sagt, dass der Lauf nach dem Neubeginn wieder in Arbeit ist und die Abweisung bleibt.

Die Reihenfolge der Schritte innerhalb der Transaktion der Aktivierung legt die
Spezifikation nur zu Teilen fest (Rechtezähler als erste Anweisung, Kettenkopf des Audits zuletzt); das Diagramm sagt
das in seiner Notiz. Dieselbe Notiz tragen der Entzug in der Entscheidung der Rezertifizierung (`SPEC-312` Nr. 3 b):
in derselben Transaktion, Reihenfolge nicht festgelegt) und der Abgleich des Schlüsselwechsels (`SPEC-236` Nr. 7 e):
Siegelzeile vor dem Kettenkopf). `RecertificationEscalated.v1` ist ein Ereignis der Outbox, das `open-iam-governance`
atomar mit der Änderung schreibt (`SPEC-314` Nr. 5), und steht deshalb als Kante der Rezertifizierung neben dem
Audit-Ereignis; die Beschriftungen des Starts, der Zustimmung und der Entscheidung nennen `CLOSED` ohne Position bzw.
sobald keine Position `OPEN` oder `OVERDUE` ist, auch vor `deadline` (`SPEC-312` Nr. 2 b), Nr. 4 b), Nr. 7).

Kanten und ihre Stütze in der Spezifikation (Sicht gegen Stelle gelesen, Beschriftung gegen Beschriftung):

- Aktivierung (`ARC-025`): `activate` mit `rulepackage.activate` vor den Inhalten nach `SPEC-041` g) (4); die Prüfung
  von Digest, Installation, `scope`, Unterschriften gegen die Allowlist und Bedingungen an Ersteller und Freigebenden
  nach d) und c), die Reihenfolge der `sequence` nach f); Abweisung mit `RULE_PACKAGE_CHANGE` `REJECTED` nach e) und
  h). Transaktion: Rechtezähler als erste Anweisung und Kettenkopf zuletzt nach `SPEC-386` Nr. 6; aktiver Stand und
  höchste `sequence` per Compare-and-Set, bisheriger Stand `RETIRED` nach f) (2); `ActivationParticipant.activated`
  mit Abbrüchen und Wirkbeginn nach `SPEC-440` Nr. 6 g), `SPEC-005` Nr. 4 a) und Nr. 6; Aktivierungsauftrag nach
  [`LH-FA-03.a`](../../../../spec/specification.md#lh-fa-03a--recalculation) Nr. 4 („je betroffenem Typ“);
  `RULE_PACKAGE_CHANGE` `ACTIVATED` nach h). Nach dem Commit: kein Schritt der Instanzen nach `SPEC-005` Nr. 4 b);
  `PROCESS_ABORT` mit `PROCESS_INSTANCE_ABORT` und `ABORTED` nach Nr. 4 c) und `SPEC-486`; `RULE_ACTIVATION` mit
  Aufgaben je Objekt seines Typs nach [`LH-FA-03.a`](../../../../spec/specification.md#lh-fa-03a--recalculation) Nr. 4.
- Prüfpunkt (`ARC-056`): `runDue` `AUDIT_CHECKPOINT` nach `SPEC-486` für den fälligen Prüfpunkt; die Fälligkeit für
  `runDue` (Abstand, Aufbewahrungsverfahren) nach `SPEC-222` Nr. 3; Restore, Löschlauf und `compromisedFrom` sind keine
  Fälligkeit von `runDue`: der Restore erzeugt den Prüfpunkt sofort mit `gap` nach Nr. 5 (d), der Löschlauf den letzten
  nach Nr. 3, `compromisedFrom` entsteht beim Lesen von `keys` nach Nr. 6 a) und `SPEC-458` Nr. 3; je Versuch Kettenkopf
  sperren, lesen, signieren, speichern, `AUDIT_CHECKPOINT` anfügen nach `SPEC-222` Nr. 2 d); `keys` vor jedem Signieren
  und Wahl des Schlüssels nach `SPEC-458` Nr. 2 und Nr. 3; Metrik und `INFO` nach `SPEC-222` Nr. 2 e); Ausfall nach Nr.
  3 (Appends laufen weiter, Wiederholung als weiterer Versuch im Abstand `AUDIT_CHECKPOINT_RETRY`, Befund, Metrik
  `blf.audit.checkpoint.age`, `WARN` je Versuch, nachgeholter Prüfpunkt, `CHECKPOINT_OVERDUE`).
- Schlüsselwechsel (`ARC-062`, `ARC-061`): Einführen und Aktivieren als zwei Schritte nach `SPEC-236` Nr. 3 d);
  Abgleich durch den Worker `PSEUDONYMIZATION_RUN` (`SPEC-486`) je Mandant in eigener Transaktion mit geteilt
  gesperrtem Mandantensatz, Compare-and-Set auf `version`, `PSEUDONYM_KEY_CHANGE` nach Nr. 4 a) und c); Siegelzeile
  nach Nr. 7 d); Läufe in `PENDING` nach `SPEC-241` Nr. 2 a); Übernahme mit Lease nach `SPEC-241` Nr. 2 und `SPEC-004`
  b); je Gruppe die Prüfung von `activeKeyId` und `keys` und die drei Ausgänge nach Nr. 2 b); `open`, `seal`, `mac`
  und `reseal` nach `SPEC-241` Nr. 2 b) und `SPEC-236` Nr. 1; `COMPLETED` nach `SPEC-004` c); `PSEUDONYMIZATION_RUN`
  nach `SPEC-241` Nr. 2 c), `REIDENTIFICATION` mit `objectCount` nach `SPEC-239` Nr. 7 b).
- Bestandsaufnahme (`ARC-095`): `request` mit den Abweisungen und `RUNNING` nach `SPEC-363` Nr. 2; Audit
  `INVENTORY_RUN` nach `SPEC-366` Nr. 3; `runDue` `INVENTORY_RUN` nach `SPEC-531`; alle Seiten mit `listAccounts` nach
  `SPEC-363` Nr. 3 und `SPEC-140` c); Einstufung nach Nr. 7; Bericht und `COMPLETED` in einer Transaktion nach Nr. 8;
  `FAILED` mit `INVENTORY_FAILED` ohne Eintrag nach Nr. 3. Restore und Entfernen des Ziels stehen im Zustandsdiagramm,
  nicht in der Sequenz.
- Rezertifizierung, Anlegen und Start (`ARC-079`): Anlegen mit Prüfreihenfolge nach `SPEC-312` Nr. 2 a), d), c); Start
  ohne `autoRevoke` nach Nr. 2 b); Vorlage, Vorschau, `APPROVE`, `REJECT`, Rücknahme und Verfall nach Nr. 7 (Tabelle,
  a), b), c), e), g)); Audit je Übergang und Abweisung nach Nr. 7 d) und `SPEC-314` Nr. 4. Entscheidung und Fristende:
  `decide` nach Nr. 3 a) bis c); Fristende nach Nr. 4 und `SPEC-315` Nr. 4; Sperre und Restore nach Nr. 8. Zwei Kanten
  sind Schlüsse aus dem Zusammenhang, keine Aussage einer Nummer: der Entzug am Fristende läuft über die Schranke
  (`ARC-079`: „Bestätigen und Entziehen über `ARC-076` bzw. `ARC-109`“, `SPEC-312` Nr. 4 und Nr. 2 b)), und die
  Kampagne geht nach der Entscheidung des Security Officers nach `CLOSED` nach Nr. 4 b).

Gelesen wurden `SPEC-041` a) bis i), `SPEC-336` Nr. 1, `SPEC-005` Nr. 1 bis Nr. 6, `SPEC-004` a) bis l),
[`LH-FA-03.a`](../../../../spec/specification.md#lh-fa-03a--recalculation) Nr. 1 bis Nr. 5, `SPEC-440` Nr. 5 und Nr. 6,
`SPEC-441` Nr. 6 und Nr. 7, `SPEC-386` Nr. 6 bis Nr. 8, `SPEC-402` Nr. 2 und Nr. 3, `SPEC-486` und `SPEC-531` im Ganzen,
`SPEC-420`, `SPEC-175`, `SEC-97` und `SEC-98` in `SPEC-057`, `PERS-CT-12` in `SPEC-441`, `E2E-053` und `BES-E2E-014`,
`SPEC-314` Nr. 5, `SPEC-222` Nr. 1 bis Nr. 7, `SPEC-458`, `SPEC-352` Nr. 1 bis Nr. 6, `SPEC-236` Nr. 1 bis Nr. 7,
`SPEC-241` Nr. 1 bis Nr. 3, `SPEC-239` Nr. 4 bis Nr. 7, `SPEC-363` Nr. 1 bis Nr. 9, `SPEC-140`, `SPEC-366` Nr. 3,
`SPEC-450` (die Zeile `AccountListRequest`), `SPEC-312` Nr. 1 bis Nr. 8, `SPEC-314` Nr. 4, `SPEC-315` Nr. 1 bis Nr. 8,
die Sicht in den Abschnitten der sechs Diagramme samt ihrer Nachbardiagramme sowie
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) und
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) (Beschreibung),
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) (Beschreibung und a)
bis c)), [LH-FA-42](../../../../spec/lastenheft.md#lh-fa-42--rezertifizierung) (Beschreibung und a) bis i)),
[LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) (Beschreibung
und a) bis e)) und
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) (a)
bis f)). Nicht gelesen wurden die Akzeptanzkriterien dieser Anforderungen im Ganzen und
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-077-sicht-verlinkung-der-kennungen` liegt in `done/`, weil die Prosa unter
den neuen Diagrammen die Abschnitte verlinkt; die Reihenfolge unter den wellenlosen Folge-Slices steht im Drift-Log
der Roadmap.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Ein Abschnitt der Spezifikation trägt mehr Zustände, als ein
  Lauf prüfen kann; der Diff ist nicht in *einer* Review-Sitzung prüfbar. Der Schnitt dann je Zustandsmaschine.
- `in-progress` → `open` (blockiert — Carveout?): Die Spezifikation widerspricht sich zu einem Zustand oder Übergang;
  die Auflösung braucht eine Änderung an `spec/specification.md`.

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

- Die Diagramme veralten, wenn sich Zustände oder Abläufe in der Spezifikation ändern. — **Ausgang:** weiter offen,
  ohne Träger im Slice: Das Risiko ist die Pflege der Sicht, die Regel „ein Diagramm der Sicht wird nach jeder Änderung
  der Spezifikation gegen deren Stelle gelesen“ (`.claude/commands/implement-slice.md`, seit
  slice-089) hält sie; sie trug hier (Review und Verifikation lasen die Kanten nach jedem Spec-Commit).
- Giftlauf der Bestandsaufnahme: Ein Lauf, der den Worker jedes Mal abstürzen lässt, bleibt `RUNNING`; jede neue
  Anforderung für das Ziel ist `INVENTORY_RUN_ACTIVE`, und der Datensatz zählt keine Versuche (`SPEC-363` Nr. 2). —
  **Ausgang:** akzeptiert, mit Re-Evaluierungs-Trigger unten (Closure-Notiz bestätigt); die Spezifikation hält den Fall
  fest und erfindet keine Versuchsgrenze. Grund: Der
  Lauf liest nur, speichert bis zum Abschluss nichts und ändert kein Ziel (`SPEC-363` Nr. 3, Nr. 8); es ist ein Ziel
  betroffen, und Entfernen des Ziels oder Restore beenden den Lauf. **Re-Evaluierung:** die Meldung eines Betreibers
  über einen dauernd laufenden Lauf, oder eine Versuchsgrenze wird ohnehin für andere Läufe festgelegt; die Anwenderdoku
  (`docs/user/ziele-und-quellen.md`) nennt Grenze und Anlass, die Spezifikation trägt die Grenze ohne Trigger.
  **Lesart:** `SPEC-363` Nr. 2 benennt sie als Lesart der Spezifikation zu
  [LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) a) (ein
  Lauf, der nie abschließt, weist keinen unvollständigen Bericht aus und „scheitert“ nicht im Sinn von a)); die Frage
  nach der Lesart geht an den Operator, die Closure-Notiz nennt seine Antwort. Kein Eintrag im Bedrohungsregister
  (`MR-004`): Der Fall ist ein Robustheitsrand eines lesenden Laufs an einem Ziel, keine Bedrohung an einer
  Vertrauensgrenze, und trägt keinen eigenen Ausgang.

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

- **Was hat funktioniert:** Die sechs Diagramme (Aktivierung, Prüfpunkt, Schlüsselwechsel, Bestandsaufnahme,
  Rezertifizierung in zwei Teilen) tragen: Review und Verifikation lasen die Kanten je gegen die Stelle der
  Spezifikation; die Verifikation bestätigte DoD (1) bis (3), `make gates` (Exit 0), Review und Doku-Update, und
  `make docs-check-host` meldet 0 Befunde. Drei Lücken der Spezifikation schloss der Slice selbst, wie
  `slice-089` es verlangt (Aktivierungsauftrag je Typ, verwaister Lauf der Bestandsaufnahme, Sperre des Kettenkopfs je
  Versuch). Die Verifikation lief auf gleicher Maschine (w1), in anderem Kontext und eigenem Arbeitsbaum, ohne
  unabhängigen Prüfer.
- **Was ging anders als geplant:** Der Plan verbot zuerst Änderungen an der Spezifikation (§1); drei Lücken ließen
  sich nur dort schließen, `f717ce1e` zog §1, Kopf und §3 nach (Review F-1). Der Review fand vier MEDIUM nach der
  Spec-Schließung (F-1 bis F-4), die Verifikation zwei MEDIUM nach deren Einarbeitung (V-1: Aufbau von `E2E-053`
  hängt doch an der Gruppengröße, die Korrektur von F-6 trug die neue Lücke; V-2: Giftlauf gegen den Wortlaut von
  [LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) a)). V-1
  bis V-5 sind eingearbeitet: `3e166c92` (V-1, V-2, V-5: Orakel je Auftrag ohne Reihenfolge, `BES-E2E-014` je Fall mit
  frischem Abbruch, Lesart in `SPEC-363` Nr. 2), `170bc696` (V-3: Notiz zum Auslöser des Prüfpunkts), `6ea01616` (V-4:
  Anwenderdoku), `9e9be744` (Plan). Offen und ohne Handlung bleiben INFO-Befunde (Mermaid nicht gerendert, I-3 bis I-6).
- **Zweitleser der Spec-Commits** (`implement-slice.md` Schritt 21): Maschine w2 hat `2c68073a` und `b6a7f469`
  zweitgelesen: 0 HIGH, 1 MEDIUM (Aufbau von `E2E-053`, behoben in `5b6ca55c` und `3e166c92`), LOW zu `SEC-97`
  (Indikativ, behoben in `5b6ca55c`). **Ohne zweiten Leser einer anderen Maschine; das Zweitlesen steht aus** für
  `9ad09c1e` (Sicht), `3e166c92` (Spezifikation: Orakel `E2E-053`, `BES-E2E-014`, Lesart zu
  [LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) a)),
  `170bc696` (Sicht: Notiz des Prüfpunkts), `6ea01616` (Anwenderdoku) und `9e9be744` (Plan); gelesen haben sie allein
  Kontexte der Maschine w1 (`9ad09c1e`, `3e166c92`, `170bc696`, `6ea01616` die Verifikation bzw. keiner). Die Closure
  fragt nicht selbst; der Operator fragt über NATS.
- **Lesart des Lastenhefts (Verifikation V-2), weiter offen:**
  [LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) a) („Kann
  der Bestand nicht vollständig gelesen werden, scheitert sie und weist kein Ergebnis als vollständig aus“) schweigt zu
  einem Lauf, der nie abschließt. `SPEC-363` Nr. 2 liest ihn so: Ein Lauf, der den Worker jedes Mal abstürzen lässt,
  weist keinen unvollständigen Bericht aus und gilt nicht als gescheitert im Sinn von a); er endet mit Entfernen des
  Ziels oder Restore. Wer „scheitert“ als Ende bei Dauerabsturz liest, findet Nr. 2 zu weit. **Träger:
  Operator-Entscheidung.** Bestätigt er die Lesart, entfällt der Vermerk; weicht er ab, ist es ein Change Request am
  Lastenheft oder eine Versuchsgrenze in der Spezifikation (eigener Slice, hier nicht angelegt) und zieht `SPEC-363`
  Nr. 2, `BES-E2E-014`, die Diagramme der Bestandsaufnahme und `docs/user/ziele-und-quellen.md` nach.
- **Doku-Update in `docs/user/`:** geleistet in `b8d9b8d0` (`auftraege-und-warteschlangen.md`: Aktivierungsauftrag je
  betroffenem Typ, Gruppen je Objekt seines Typs; `ziele-und-quellen.md`: verwaister Lauf) und berichtigt in `6ea01616`
  (`INVENTORY_RUN_ACTIVE` bleibt nach dem Neubeginn bis `COMPLETED` oder `FAILED`, Grenze des Laufs ohne Abschluss).
  Geprüft gegen die übrigen Seiten: `grep` nach Aktivierungsauftrag und verwaistem Lauf in `docs/user/` trifft allein
  diese beiden Seiten.
- **Steering-Loop-Eintrag:** Keine neue Regel, kein neuer Sensor, eine benannte Spec-Lücke offen (Lesart zu
  [LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) a), oben).
  Sechs Fälle tragen vorhandene Klassen, je eine Datei `evidence/slice-092.md`; die Zahl ist gemeldet, nichts
  verkörpert, der Operator entscheidet. (1) Ein Pflichtfall mit nicht herstellbarem Aufbau, zum zweiten Mal
  (`slice-090` `GOV-E2E-010`, hier `E2E-053`: Orakel hängt an einer Gruppengröße und einer Reihenfolge, die keine Stelle
  festlegt; der Review fand es, die Korrektur trug es weiter, die Verifikation fand es erneut):
  `BEO-ALL/zusage-ohne-prueffall`, verkörpert, nun 16 Belege. (2) Spec-Lücken, die beim Zeichnen auffielen, wurden in
  der Spezifikation geschlossen: `BEO-ALL/spec-luecke-ohne-traeger-diagramm-schweigt`, verkörpert seit slice-089, nun
  4 Belege; die Regel trug. (3) Nach der Spec-Schließung fand der Review vier MEDIUM, die Korrektur von F-6 trug V-1:
  `BEO-ALL/korrektur-erzeugt-neue-luecke`, verkörpert, nun 38 Belege. (4) Der Giftlauf-Satz der Spezifikation ging
  über den Wortlaut von a) hinaus: `BEO-ALL/spezifikation-ueber-das-lastenheft-gebaut`, nun 4 Belege (`slice-004`,
  `slice-090`, `slice-091`, `slice-092`). (5) Der Plan verbot, was der Slice tat (§1 gegen §3, Review F-1):
  `BEO-ALL/kopf-des-plans-hinter-diff-und-dod`, verkörpert, nun 24 Belege. (6) Spec-Commits ohne Zweitleser anderer
  Maschine: `BEO-ALL/spec-commit-nach-dem-review`, verkörpert, nun 18 Belege.
- **Beobachtungs-Register (`../observations/`):** sechs Belege nach vorhandenen Klassen, keine neue:
  `BEO-ALL/zusage-ohne-prueffall`, `BEO-ALL/spec-luecke-ohne-traeger-diagramm-schweigt`,
  `BEO-ALL/korrektur-erzeugt-neue-luecke`, `BEO-ALL/spezifikation-ueber-das-lastenheft-gebaut`,
  `BEO-ALL/kopf-des-plans-hinter-diff-und-dod`, `BEO-ALL/spec-commit-nach-dem-review`.
- **Folge-Slices:** keiner angelegt. Die Lesart trägt die Operator-Entscheidung; eine Versuchsgrenze oder ein Change
  Request bekäme bei abweichender Lesart einen eigenen Slice.
- **Risiken aus §6:** (1) Veralten der Diagramme: weiter offen, gehalten von der Regel „seit slice-089“. (2) Giftlauf
  der Bestandsaufnahme: akzeptiert; Re-Evaluierungs-Trigger: die Meldung eines Betreibers über einen dauernd laufenden
  Lauf, oder eine Versuchsgrenze wird für andere Läufe festgelegt. Die Spezifikation (`SPEC-363` Nr. 2) trägt Grenze
  und Lesart ohne Trigger, die Anwenderdoku nennt die Grenze; der Trigger steht allein hier. Kein Eintrag im
  Bedrohungsregister (`MR-004`), wie in §6 begründet.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Kein Treffer auf den Gegenstand dieses Slice (die Titel der offenen
Beobachtungen sind gesichtet).

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
