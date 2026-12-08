# Slice slice-010: Fehlerklassen und Abgleich der Connectoren

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus
`open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD
bleiben leer.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-28](../../../../spec/lastenheft.md#lh-fa-28--scim-20-als-provisionierungsziel),
[LH-FA-30](../../../../spec/lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-provisionierungsziele),
[LH-FA-31](../../../../spec/lastenheft.md#lh-fa-31--jdbc-datenbank-connector-als-provisionierungsziel);
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md),
[ADR-0024](../../adr/0024-testumgebungen-der-cloud-ziele.md).

**Berührte Spec-Stellen:** `SPEC-139`, `SPEC-142`, `SPEC-143`, `SPEC-146`, `SPEC-147`, `SPEC-148`, `SPEC-149`,
`SPEC-151`, `SPEC-153`, `SPEC-154`, `SPEC-156`, `SPEC-205`, `SPEC-206`; `ARC-051`, `ARC-053`, `ARC-054`.

**Verantwortlich:** w3 (Zweig slice-010)

**Autor:** Claude Code. **Datum:** 2026-11-29.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Jede Antwort eines Ziels, die heute keiner oder der falschen Fehlerklasse zugeordnet ist oder ein falsches
Ergebnis ergeben kann, hat eine Festlegung mit Testfall.

Klasse ohne Register-Eintrag an der Grenze zum Zielsystem (`THR-020` ist allein die Rechte-Eskalation des Connectors):
Ein Auftrag gilt als erfolgreich, dauerhaft gescheitert oder wiederholbar, obwohl der Zustand im Ziel ein anderer ist.
Das ist ein Fehler der Zuordnung ohne Angreifer und bekommt keine Kennung im Register; wo ein Angriffsweg besteht
(Eskalationsversuch, ersetzte Definition, erneute Vergabe einer `id`), steht er im Kontext von
[ADR-0080](../../adr/0080-hingenommene-grenzen-der-fehlerklassen-der-ziele.md). Die Proben unter
[`belege/0018/`](../../adr/belege/0018/README.md) und [`belege/0024/`](../../adr/belege/0024/README.md) zeigen bzw.
lassen offen:

- PostgreSQL (`SPEC-149`): vorhandene und fehlende Rolle (`42710`, `42704`) fallen unter „übrige Klasse 42“;
  gleichzeitige Änderungen enden mit `23505` und `XX000`; `2BP01` beim Löschen ist nicht genannt.
- SCIM (`SPEC-143`): keine Zeile für eine fehlende Gruppe; Dienste nehmen nicht vorhandene Mitglieder an und führen
  gelöschte weiter; ein Dienst behält beim Ersetzen ein entferntes Attribut.
- AWS (`SPEC-147`, `SPEC-205`): Codes für ungültige Zugangsdaten sind nicht zugeordnet; der Proxy der Testumgebung
  prüft das Token nur bei der Anmeldung am STS; die Emulation führt nach einer Neuanlage die alte Kennung unter dem
  Namen, sodass ein Vergleich nach Namen falsch `VERIFIED` ergäbe; doppelte Zuordnungen und nie angelegte
  Berechtigungssätze nimmt sie an; in der Emulation behalten ersetzte Rollen und Policies ARN bzw. Namen; ob
  Gruppennamen im Identity Store eindeutig sind und Benutzernamen die Groß-/Kleinschreibung unterscheiden, ist nicht
  belegt.
- Cloud (`SPEC-147`): Eskalationsschutz und fehlendes Recht sind bei Vault nicht, bei Kubernetes nur am Meldungstext zu
  unterscheiden (`CLOUD-E2E-006`); ein fehlender Namespace sieht clusterweit wie „keine Bindungen“ aus.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Umsetzung in Code — es gibt noch keinen; die Wellen der Roadmap bringen die Connectoren.
- Die Rechtebegrenzung der Ziele — sie führt `slice-006-rechtebegrenzung-in-den-zielen`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Je Punkt der Liste in §1 steht ein Ausgang fest: Festlegung mit Testfall (Pflichtfall der Spezifikation),
      hingenommen (ADR mit Begründung und Re-Evaluierungs-Trigger) oder mit Begründung weiter offen mit Träger (die
      Roadmap-Zeile `wave-006-adapter`; „akzeptiertes Negativ“ ist kein vierter Ausgang, §3 benennt es).
      **Nicht abgehakt:** Die Hinnahmen tragen ihren Ausgang in
      [ADR-0080](../../adr/0080-hingenommene-grenzen-der-fehlerklassen-der-ziele.md), und die ist `Proposed`;
      „hingenommen“ gilt erst mit ihrer Annahme durch den Operator (§7). Bis dahin steht die Spezifikation der ADR
      voraus. Beleg der übrigen Ausgänge:
      [Verifikation](../../../reviews/2026-12-03-slice-010-verifikation.md), Tabelle „Ausgang je Punkt aus §1“.
- [x] Fehlerklassen und Testfälle der Spezifikation entsprechen dem Ausgang. Beleg:
      [Verifikation](../../../reviews/2026-12-03-slice-010-verifikation.md), Zeile 2 der Tabelle „DoD Zeile für
      Zeile“; die Lücke ohne Fall (LOW-4, Wiederaufnahme) schloss `2f9d4ad1` mit `CLOUD-E2E-006` (d).
- [x] Für jede neue Erprobung liegt der Beleg unter `docs/plan/adr/belege/`. Es gibt keine neue Erprobung; der Slice
      wertet die Proben unter `belege/0018/` und `belege/0024/` aus, kein Diff unter `belege/`.
- [x] `make gates` grün. Beleg: im Closure-Arbeitsbaum, siehe §7.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review.
      Beleg: [Review](../../../reviews/2026-12-03-slice-010.md) (w2, F-1 bis F-12).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist. Ja: `docs/user/ziele-und-quellen.md` und
      `docs/user/betrieb-rechte-im-ziel.md` sind geändert; die Verifikation bestätigt sie (Zeile 6).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag (§7).
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben (§7).
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind geprüft (§7).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` | update | Fehlerklassen und Testfälle |
| `docs/plan/adr/` | neu / update | Entscheidungen: [ADR-0080](../../adr/0080-hingenommene-grenzen-der-fehlerklassen-der-ziele.md) und der Index |
| `docs/plan/adr/belege/` | unverändert | keine neue Erprobung; die DoD-Zeile zu neuen Belegen ist leer erfüllt |
| `docs/plan/planning/in-progress/roadmap.md` | update | Träger der Erprobungen, die offen bleiben |
| `docs/user/` | update | Ursachencode, AWS IAM und SCIM: die hingenommenen Grenzen |

**Fortschreibung (Lauf):** Ausgang je Punkt aus §1, vor den Änderungen festgelegt. Keine neue Erprobung: Dieser Lauf
wertet die Proben unter `belege/0018/` und `belege/0024/` aus; wo ein Ausgang eine neue brauchte, bleibt der Punkt offen
und nennt die Erprobung als Voraussetzung.

| Punkt (§1) | Ausgang | Stelle |
|---|---|---|
| PostgreSQL: `42710` (Rolle besteht), `42704` (Rolle fehlt) | Festlegung mit Testfall | `SPEC-149`, `JDBC-E2E-017` |
| PostgreSQL: gleichzeitige Änderung (`23505`, `XX000`) | Festlegung mit Testfall | `SPEC-149`, `JDBC-E2E-017` |
| PostgreSQL: `2BP01` beim Löschen und beim Entziehen | Festlegung mit Testfall | `SPEC-149`, `SPEC-148` Nr. 10, `JDBC-E2E-018` |
| SCIM: keine Zeile für eine fehlende Gruppe | Festlegung mit Testfall | `SPEC-143`, `SCIM-E2E-011` |
| SCIM: Dienst nimmt nicht vorhandene Mitglieder an, führt gelöschte weiter | Festlegung mit Testfall; der Rest hingenommen | `SPEC-142` Nr. 2, `SCIM-E2E-011`; [ADR-0080](../../adr/0080-hingenommene-grenzen-der-fehlerklassen-der-ziele.md) |
| SCIM: Dienst behält beim Ersetzen ein entferntes Attribut | Festlegung mit Testfall | `SPEC-143`, `SCIM-E2E-006` |
| AWS IAM: Codes für ungültige Zugangsdaten | Festlegung mit Testfall | `SPEC-146`, `CLOUD-E2E-008` |
| AWS Identity Center: Codes für ungültige Zugangsdaten | weiter offen, Träger Roadmap `wave-006-adapter` | Voraussetzung: Erprobung der Codes |
| AWS: Proxy prüft das Token nur bei der Anmeldung am STS | Festlegung mit Testfall | `SPEC-205`, `CLOUD-E2E-015` |
| AWS: Emulation führt nach Neuanlage die alte Kennung unter dem Namen | Festlegung mit Testfall | `SPEC-206` Nr. 6, `CLOUD-E2E-020` |
| AWS: doppelte Zuordnungen, nie angelegte Berechtigungssätze | Festlegung mit Testfall | `SPEC-206` Nr. 6, `CLOUD-E2E-002`, `CLOUD-E2E-007` |
| AWS: ersetzte Rolle oder Policy behält ARN bzw. Namen | hingenommen | `SPEC-146` Nr. 1; [ADR-0080](../../adr/0080-hingenommene-grenzen-der-fehlerklassen-der-ziele.md) |
| AWS: Eindeutigkeit der Gruppennamen, Groß-/Kleinschreibung der Benutzernamen | akzeptiertes Negativ | s. u. |
| Cloud: Eskalationsschutz und fehlendes Recht | Festlegung mit Testfall; hingenommen | `SPEC-146` Nr. 2, `SPEC-147`, `CLOUD-E2E-006`; [ADR-0080](../../adr/0080-hingenommene-grenzen-der-fehlerklassen-der-ziele.md) |
| Cloud: fehlender Namespace sieht clusterweit wie „keine Bindungen“ aus | weiter offen, Träger Roadmap `wave-006-adapter` | Voraussetzung: Erprobung des Anlegens |

Der Ausgang „hingenommen“ gilt erst mit der Annahme von
[ADR-0080](../../adr/0080-hingenommene-grenzen-der-fehlerklassen-der-ziele.md) (`Proposed`) durch den Operator; bis
dahin steht die Spezifikation der ADR voraus, und die erste DoD-Zeile ist nicht abgeschlossen.

**Akzeptiertes Negativ (nicht belegt, ohne Folge für die Festlegung):** Ob Gruppennamen im Identity Store eindeutig
sind und Benutzernamen die Groß-/Kleinschreibung unterscheiden, belegt keine Probe unter `belege/0024/`; die
Emulation weist einen zweiten Benutzer und eine zweite Gruppe gleichen Namens ab (`R-ic-user-gegenprobe`,
`R-ic-group-gegenprobe`), AWS ist nicht belegt. `SPEC-206` Nr. 3 a) trägt beide Fälle schon: Das Merkmal gilt
zeichengenau, mehr als ein Treffer ist `MATCH_AMBIGUOUS`, und eine Anlage, die das Ziel als Namenskonflikt abweist,
folgt der 409-Zeile von `SPEC-147`. Die Antwort ändert keine Festlegung; ein Lauf gegen ein echtes Konto, das nicht
bereitsteht, ändert daran nichts.

**Geschrieben:** Die Festlegungen stehen in `spec/specification.md`, die Hinnahmen als
[ADR-0080](../../adr/0080-hingenommene-grenzen-der-fehlerklassen-der-ziele.md) (`Proposed`), je Änderung ein Commit mit
Historie-Zeile. Der Ausgang „Festlegung“ ändert das Lastenheft nicht; keiner der Punkte verlangte es.

**Weiter offen, Träger:** Die Erprobungen zu den Codes des Identity Store und zum Anlegen einer Bindung in einem
fehlenden Namespace gehören in die Slices der Connectoren `aws-identity-center` und `kubernetes` vor dem Code; ihr
Träger ist der Halbsatz in der Zeile `wave-006-adapter` der Roadmap. Ein eigener Slice entsteht nicht: Beide laufen mit
den Testumgebungen, die diese Slices ohnehin bauen. Die Codes eines echten AWS-Kontos (§6) bleiben offen.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Ein Verantwortlicher ist benannt; die Testumgebungen der betroffenen Ziele stehen
mit Docker Compose.

**Rückführungen:**

- `in-progress` → `next`: Die Ziele passen nicht in einen Lauf; je Zielfamilie ein Slice.
- `in-progress` → `open`: Eine Zusage des Lastenhefts ist nicht haltbar und braucht die Entscheidung des Auftraggebers.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Ausgänge in ADR, Anforderung oder Folge-Slice, Review-Report und Closure-Notiz liegen vor.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Für AWS steht kein Konto bereit, und Aussagen über den Anbieter bleiben offen. Die Codes und Zustände dieses Plans
  stammen aus der Emulation und nicht aus AWS. — **Ausgang:** weiter offen. Träger: die Slices der AWS-Connectoren
  (Roadmap `wave-006-adapter`); `SPEC-205` sagt über AWS nichts aus der Emulation zu. Die Zeile der Roadmap nennt keinen
  Lauf gegen ein AWS-Konto; der Trigger ist, dass ein Konto bereitsteht.
- Zwei Erprobungen stehen aus: die Fehlercodes des Identity Store und von SSO-Admin bei ungültigen Zugangsdaten und das
  Anlegen einer Bindung in einem fehlenden Namespace. — **Ausgang:** weiter offen. Träger: der Halbsatz in der Zeile
  `wave-006-adapter` der Roadmap (vor dem Code der Connectoren `aws-identity-center` und `kubernetes`, Beleg unter
  `docs/plan/adr/belege/`); bis dahin gilt die Interimsregel von `SPEC-146` (403 ohne Code ist `OPERATION_REJECTED`).
- Die Festlegungen stehen der Annahme von [ADR-0080](../../adr/0080-hingenommene-grenzen-der-fehlerklassen-der-ziele.md)
  voraus. — **Ausgang:** weiter offen bis zur Annahme durch den Operator; die erste DoD-Zeile bleibt bis dahin offen.
- Klasse XX gilt als wiederholbar (`SPEC-149`); ein dauerhafter Fehler des Servers wird bis zur Erschöpfung der Versuche
  wiederholt. — **Ausgang:** entfallen. `SPEC-165` begrenzt die Versuche (`PROVISIONING_MAX_ATTEMPTS` = 8), danach folgt
  `QUARANTINED` mit `RETRIES_EXHAUSTED`; die Verifikation und die Closure haben die Stelle gelesen.
- Die Aussage „Vault antwortet in jedem Fall mit `permission denied`“ gilt für die erprobten Versionen
  (`vault-rechte-2.2.2`, `kubernetes-rechte-1.37.3`); die Spezifikation nennt keine Version (Review F-11, Verifikation
  INFO-2). — **Ausgang:** weiter offen mit Trigger: Der Trigger von
  [ADR-0080](../../adr/0080-hingenommene-grenzen-der-fehlerklassen-der-ziele.md) greift bei einer Version mit
  unterscheidendem Merkmal; der Abgleich je Release (`SPEC-205`) liest Statuscodes von OpenBao gegen Vault, nicht die
  Eigenschaft „kein Unterschied zwischen Eskalationsschutz und fehlendem Recht“ (Grenze).
- Die Pflichtfälle `CLOUD-E2E-006` (d) und `JDBC-E2E-018` (b) sind festgelegt, nicht gegen ein Ziel gelaufen; es gibt
  keinen Code. — **Ausgang:** weiter offen, Träger: die Slices der Connectoren in `wave-006-adapter`, die die
  Pflichtfälle fahren; belegt ist das Verhalten des Ziels allein durch die Proben (`2BP01` beim `REVOKE`, `run.out`
  1245).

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

**Vorbehalt:** Der Planner schreibt diese Notiz und ist kein Reviewer von ihr; ein anderer Kontext hat sie nicht
gelesen. Gebaut hat den Slice open-iam-w3, das Review schrieb w2, die Verifikation w1.

- **Ergebnis:** Alle Punkte der Liste in §1 tragen einen Ausgang an einem Ort, der trägt; der erste Liefer-Punkt bleibt
  offen, weil [ADR-0080](../../adr/0080-hingenommene-grenzen-der-fehlerklassen-der-ziele.md) `Proposed` ist. **Die
  Hinnahmen gelten mit der Annahme; bis dahin steht die Spezifikation voraus** (Register `THR-020`, `SPEC-146` Nr. 1 und
  Nr. 2, Anleitung). Lehnt der Operator ab, stehen die Sätze der Spezifikation ohne ADR, und die Entscheidung liegt beim
  Architect. Es gibt keinen Produktcode im Diff; die Pflichtläufe von
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 entfallen. Review
  ([w2](../../../reviews/2026-12-03-slice-010.md), 0 HIGH, 5 MEDIUM, 4 LOW, 3 INFO, F-1 bis F-12) und Verifikation
  ([w1](../../../reviews/2026-12-03-slice-010-verifikation.md) auf `389fc821`, 0 HIGH, 0 MEDIUM, 4 LOW, 6 INFO) liegen
  unter `docs/reviews/`. Die Closure fuhr auf `ec0353e7` (Hauptzweig) `make gates` im eigenen Arbeitsbaum: Exit 0, die
  Stempel der Einheiten wurden übernommen.
- **Zweitlesen:** Den Spec-Commit `2f9d4ad1` (`CLOUD-E2E-006` (d), „Interimsregel“ in `SPEC-146`) hat w1 zweitgelesen,
  ohne Befund; Quelle ist die Kanalmeldung des Reviewers vom 2026-12-03, kein Report. Der Spec-Commit `5b377dbd`
  (`SPEC-139`) liegt nach dem Review und ist von der Verifikation gelesen.
- **Was hat funktioniert:** Der Ausgang je Punkt stand in §3 vor den Änderungen, und die Verifikation konnte Punkt für
  Punkt gegen Spec, ADR und Roadmap lesen. Jede Aussage über ein Ziel stützt sich auf eine vorhandene Probe unter
  `belege/0018/` oder `belege/0024/`; es brauchte keine neue Erprobung, und wo ein Ausgang eine gebraucht hätte,
  blieb der Punkt offen mit Träger (Identity Center, fehlender Namespace). Die Entscheidungen des Architect (Lesart von
  e), `INSUFFICIENT_RIGHTS` für die Verweigerung durch das Ziel) schlossen die Befunde F-1 und F-2.
- **Was ging anders als geplant:**
  - F-1 (MEDIUM): `SPEC-139` trug die Definition von `PRIVILEGE_EXCEEDED` doppelt; `5b377dbd` zog sie nach.
  - F-2 (MEDIUM): [ADR-0080](../../adr/0080-hingenommene-grenzen-der-fehlerklassen-der-ziele.md) trug die Hinnahme ohne
    die Lesart von [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) e); der Architect entschied die
    Lesart, sie steht als Absatz im Kontext der ADR (`389fc821`, `ec0353e7`).
  - F-3 (MEDIUM): Der Plan führte die Fehlzuordnung unter `THR-020`, das allein die Rechte-Eskalation trägt; der Plan
    sagt jetzt, dass sie ohne Angreifer keine Kennung bekommt, und das Register nennt den Angriffsweg beim Mitglied
    ohne Benutzer (`ce7d7462`).
  - F-4 (MEDIUM): `CLOUD-E2E-015` forderte für Identity Center `CREDENTIALS_INVALID`, `SPEC-146` sagt 403 ohne Code,
    `OPERATION_REJECTED`; `bff2183f` trennt die Ziele.
  - F-5 (MEDIUM): drei Zweige ohne Fall (`42704` beim Nachlesen, Klasse XX, `2BP01` beim `REVOKE`); `c0117472`.
  - F-6 bis F-9, F-12 (LOW, INFO): Ausgang ohne Slice (Träger ist die Roadmap-Zeile), Verweis `SPEC-148` Nr. 3,
    Plan-Kopf, Anleitung, elliptischer Satz; eingearbeitet (Verifikation, Tabelle „Einarbeitung des Reviews“).
  - Verifikation LOW-1 (DoD sagt „Folge-Slice“, der Plan führt eine Roadmap-Zeile und ein „akzeptiertes Negativ“):
    die DoD-Zeile 1 sagt jetzt „weiter offen mit Träger“ und nennt das Negativ als benannt, nicht als vierten
    Ausgang. LOW-2 (Plan-Kopf ohne `SPEC-139`) und LOW-3 (`Schärft:` ohne `SPEC-139`) schloss `ec0353e7`; LOW-4
    (Wiederaufnahme ohne Fall) schloss `2f9d4ad1`; INFO-3 (Wortlaut „Annahme“ der Lesart) und INFO-4
    („Interimsregel“) sind in `ec0353e7` und `2f9d4ad1` bereinigt.
  - F-10 (INFO) bleibt offen, wie geplant: Die Hinnahme steht vor der Annahme (siehe Ergebnis). F-11 (INFO) steht als
    Grenze mit Trigger in §6.
  - **Akzeptiertes Negativ:** Ob Gruppennamen im Identity Store eindeutig sind und Benutzernamen die Groß- und
    Kleinschreibung unterscheiden, belegt keine Probe; `SPEC-206` Nr. 3 a) trägt beide Fälle, die Antwort ändert keine
    Festlegung (§3). INFO-5 und INFO-6 der Verifikation (die Probe `R1` stützt die Annahme zur `id`, die Zählung
    `CLOUD-E2E-001` bis `-018` in der immutablen [ADR-0024](../../adr/0024-testumgebungen-der-cloud-ziele.md) ist
    überholt) haben keine Folge.
- **DoD-Zeilen gegen `dod-sagt-ungebautes-zu` geprüft:** Zeile 1 sagt „Festlegung mit Testfall“; der Testfall ist ein
  Pflichtfall der Spezifikation, kein gelaufener Test, und der Plan schließt den Code aus (§1); die Zeile sagt nichts
  zu, was dort steht. Zeile 3 (Belege neuer Erprobungen) ist leer erfüllt, weil es keine neue Erprobung gibt. Die
  übrigen Zeilen sagen Prüfungen zu, die vorliegen. Die Zeile 1 war der Fund (LOW-1), nicht der Ungebautes-Fall.
- **Steering-Loop-Eintrag:** **Geschärfte Regel (gezählt, nicht verkörpert):** Die Klassen dieses Slice sind alle schon
  verkörpert (`tragende-stelle-ohne-fall` seit `wave-010-durchstich`, `kopf-des-plans-hinter-diff-und-dod` seit
  `slice-093`, `abweichung-gedeckt-von-proposed-adr` seit `slice-009`, `uebergebener-befund-ohne-traeger` seit
  `wave-001-geruest-und-gates`, `plan-tabelle-neben-dem-code` seit `wave-010-durchstich`) und traten trotzdem auf;
  gefunden hat sie Review oder Verifikation, nicht der Lauf, der baute. Der Sensor dieser Klassen ist das Review,
  kein Gate. Neu ist das Muster hinter F-3 (siehe Register). Es wurde nichts verkörpert, deshalb steht kein Feld
  `liegt in`. **Benannte Spec-Lücken:** keine neue; die Lücken schloss die Spezifikation vor der Closure, die Grenzen
  stehen mit Träger in §6.
- **Beobachtungs-Register (`../observations/`):** Je Klasse eine Datei `evidence/slice-010.md`; der Zähler folgt aus
  den Dateien, keiner wurde gesetzt:
  - `BEO-ALL/tragende-stelle-ohne-fall` (F-5: drei Zweige; LOW-4: Wiederaufnahme)
  - `BEO-ALL/kopf-des-plans-hinter-diff-und-dod` (F-8, LOW-2; LOW-1: DoD gegen §3)
  - `BEO-ALL/abweichung-gedeckt-von-proposed-adr` (F-10)
  - `BEO-ALL/korrektur-erzeugt-neue-luecke` (INFO-3, INFO-4: Wortlaut der Korrektur)
  - `BEO-ALL/spec-commit-nach-dem-review` (`5b377dbd`; `2f9d4ad1`, zweitgelesen)
  - `BEO-ALL/kennung-der-bedrohung-fuehrt-auf-anderen-gegenstand` (neu; F-3, und der Fund F-2 aus `slice-008`, den
    dessen Closure ohne Eintrag nannte)
  **Lese-Schritt:** Keine Klasse, die diese Closure berührt, steht unverkörpert bei 3× oder mehr; alle Klassen mit
  ≥ 3 Dateien tragen ein verkörpertes `state.md`. Die neue Klasse steht bei 2.
  Funde ohne Klasse, je einmal, keine Beobachtung angelegt: die Definition eines Codes an einer Stelle nicht
  nachgezogen (F-1); ein Pflichtfall widerspricht einer Festlegung für ein Ziel (F-4); ein Verweis trägt weniger als der
  Satz (F-7); die Anleitung deckt weniger als die Festlegung (F-9).
- **Die drei Paarungen:** (a) Anker: kein Feld `liegt in` gesetzt, nichts verkörpert, die Prüfung ist leer erfüllt; (b)
  Folge-Slice: kein Folge-Slice genannt; der Träger der offenen Punkte ist die Roadmap-Zeile `wave-006-adapter`
  (`../in-progress/roadmap.md`, die Zeile liegt und nennt beide Erprobungen),
  [slice-006](../open/slice-006-rechtebegrenzung-in-den-zielen.md) liegt in `open/`; (c) Register: die sechs genannten
  Verzeichnisse liegen unter `BEO-ALL/`, jedes mit nicht leerem `evidence/`.
- **Folge-Slices:** keiner. **Carveouts:** keiner; kein Gate ist rot.
- **Validation:** nicht nötig. Der Slice ändert Spezifikation, Entscheidung und Anleitung; ein Wert für End-Nutzer
  entsteht erst mit dem Code.
- **Risiken aus §6:** (1) AWS ohne Konto: weiter offen, Träger Roadmap `wave-006-adapter`. (2) Zwei Erprobungen: weiter
  offen, Träger dieselbe Zeile. (3) Festlegungen vor der Annahme von
  [ADR-0080](../../adr/0080-hingenommene-grenzen-der-fehlerklassen-der-ziele.md): weiter offen bis zur Annahme. (4)
  Klasse XX: entfallen. (5) Vault und Kubernetes ohne Version: weiter offen, Trigger der ADR. (6) Pflichtfälle
  `CLOUD-E2E-006` (d) und `JDBC-E2E-018` (b) nicht gelaufen: weiter offen, Träger die Connector-Slices der Welle.
  (7) Weitere SQLStates (Klassen 53, 57): akzeptiertes Negativ; sie folgen der Auffangregel von `SPEC-139`
  (`OPERATION_REJECTED`), ohne eigenen Fall; Entscheidung des Architects vom 2026-12-03.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** Es gilt die Default-Sub-Area `*` aus `harness/conventions.md`; eine feinere
Sub-Area ist dort nicht deklariert.

**Vorgelagert — offene Beobachtungen sichten:** ein Eintrag in `*`, `BEO-ALL/urheberregeln-oeffnen-ketten` (1×). Er
betrifft Regeln zu auslösenden Personen, nicht diesen Gegenstand.

Alle berührten Sub-Areas GF.
