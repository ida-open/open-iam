# Review-Report: slice-469 — 2026-12-16

**Review-Art:** Code-Review gegen Slice-Plan §3, Spezifikation und Repo-Konventionen.

**Gegenstand:** Veröffentlichter Planstand `484e042c21dcc374a19fb7a39e88e268aba831ed` bis zum technischen
Kandidaten `ae435def0f41a38dd3a974283afa29c741665253`. Die Erstsichtung prüfte `rollen-worker-messmodell.diff`
auf `7a94687d6943e8e7ec9baca0efbb83e8b4816de0`. Der Plan korrigiert F-3. Der erste Quellstand
`22fca549eb0538c4bdf02a7f5ed481eb156445d8` korrigiert F-1. Die Nachschau auf
`34590bd1ce3fb5880eaa9830643e57316ef08d03` bestätigt F-2. Der Kandidat ergänzt die Matrix und die im Lauf
geschriebenen Unit-Stempel.

**Skill:** `.harness/skills/reviewer.md` @ `3ec2742b8` · <!-- d-check:ignore (Repo-spezifischer Skill) -->
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-16.

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext**

- Slice 469 §1 und §3, [Welle 011 §3 und §5](../plan/planning/done/wave-011-testabdeckung.md).
- `SPEC-386` Nr. 6, `SPEC-387` Nr. 9 b), `SPEC-388` Nr. 1 c) und e) (1), `SPEC-453` Nr. 1,
  `SPEC-511`, `SPEC-512`, `SPEC-538`, `SPEC-539` und `SPEC-542` Anm. 10. [Spezifikation](../../spec/specification.md)
- `ARC-069`, `ARC-082`, `ARC-083`, `ARC-101` und `ARC-103` für Referenzkomposition, Policy und Worker.
  [Architektur](../../spec/architecture.md)
- [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) und
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell).
- [ADR-0037](../plan/adr/0037-aufbau-der-referenzanwendung.md),
  [ADR-0039](../plan/adr/0039-keycloak-als-identity-provider-der-referenzanwendung.md),
  [ADR-0056](../plan/adr/0056-ausdrueckliche-initialisierung-und-integrationen.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §3.5 bis §3.9, §4 und §6 sowie die vorangegangenen Reviews für
  [Slice 465](2026-12-16-slice-465-abschluss-review.md), [Slice 466](2026-12-16-slice-466-abschluss-review.md),
  [Slice 467](2026-12-16-slice-467-abschluss-review.md) und [Slice 468](2026-12-16-slice-468-abschluss-review.md).

---

## Findings

Die Klassifikation folgt `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

### F-1 · MEDIUM · Beschreibung reicht über das Orakel hinaus

- **Befund.** Der frühe Plan sagte zwei konkrete Anzeigenamen in den Prüffalleingaben zu. Der frühe Test las nur
  die Paketdaten und Kandidatenergebnisse. Ein gemeinsam geänderter Name in Regel und Positivfall bliebe grün.
- **Quelle.** `AGENTS.md` §3.7, `SPEC-387` Nr. 9 b) und die Satz- und Zustandsmatrix des frühen Plans.
- **Pfad.** `plan-469-entwurf.md` · `Die Lesefälle tragen` und `BlfModelMeasurementTest.kt` im Vorabdiff ·
  `assertEquals(expected, report.testResults)`.
- **Durch ein Gate verifizierbar.** Der Unit-Lauf prüft die tatsächlichen Fallwerte. Die Reichweite der Aussage
  ergibt sich aus dem Abgleich von Plan und Quelltext.
- **Nachschau.** Geschlossen in `22fca549e`, bestätigt in `34590bd1c`. Der Test liest Prüffälle aus dem geparsten
  Paket und vergleicht ihre Anfrage, Ressource und Zustandswerte mit eigenständigen Literalen. Für die beiden
  Lesezustände prüft er `Vorname1 Familie1` und `Anderer Name` als Werte von `x_display_name`. Der Anlagezustand
  prüft Aktion, Ressourcentyp und leeren Objektbestand. Der produktive Kandidatenprüfer meldet keine Inhaltsfehler
  und liefert die drei erwarteten Fälle in Paketreihenfolge. Der Plan benennt beide Festlegungen als fachliche
  Herkunft. Die zwei Modelltests tragen keine Spec-Tags.

### F-2 · LOW · Fall schreibt Ist fest, wo die Spezifikation schweigt

- **Befund.** Der frühe Test verlangte einen Modellzugriff vor dem Zielzugriff. Vertauschte Reihenfolge im selben
  Lesestand änderte das fachliche Ergebnis der Projektion nicht, ließ den Test aber fehlschlagen.
- **Quelle.** `SPEC-386` Nr. 6 und Slice 469 §3 sowie §8.
- **Pfad.** `ReferenceRecalculationRightsTest.kt` auf `22fca549e` ·
  `assertEquals(listOf(Read("Modell", tx, workshop), Read("Ziele", tx, workshop)), reads)`.
- **Durch ein Gate verifizierbar.** Nein. Die Überbestimmung ist am Vergleich von Liste und zugesagtem Zustand
  ablesbar.
- **Nachschau.** Geschlossen in `34590bd1c`. Der Fall prüft Anzahl zwei, die Menge beider Zugriffe und die
  Identität der gebundenen Transaktion. Damit bleiben doppelte, fehlende oder mandantenfremde Aufrufe sichtbar.
  Die Produktionsfolge bleibt beim Modellzugriff vor dem Zielzugriff.

### F-3 · LOW · Beschreibung reicht über das Orakel hinaus

- **Befund.** Die frühe Beschreibung stellte die vorbefüllte Rollenliste bei fehlender Identität als regulären
  Eingang dar. Der reguläre Anfrageaufbau initialisiert in diesem Zustand eine leere Rollenliste.
- **Quelle.** `AGENTS.md` §3.7, `SPEC-388` Nr. 1 e) (1) und Maintainability.
- **Pfad.** `ReferencePolicyRolesTest.kt` · `Ohne aufgelöste Identität bleiben die Rollen leer und die Quelle
  unberührt`, abgeglichen mit `DefaultAuthorizationStep.kt` · `subject = Subject(`.
- **Durch ein Gate verifizierbar.** Nein. Die Reichweite ergibt sich aus Anfrageaufbau und Testeingabe.
- **Nachschau.** Geschlossen im veröffentlichten Plan `484e042c2`. §2 und §3 nennen den defensiven internen Fall.
  Der ungetaggte Test zeigt die Bereinigung der vorbefüllten Rolle ohne Zugriff auf Uhr oder Rollenquelle.

### Produktionsbindung und Aussagegrenzen

- `Basiskomposition.policyWithRoles` übergibt die produktive Rollenquelle verzögert an den internen Helfer.
  Für vorhandene Identität erhält sie dieselbe Transaktion, den Mandanten, dieselbe UUID und die Aufrufzeit
  beziehungsweise die gebundene Uhr. Derselbe Policy-Aufruf erhält dieselbe Lesesicht und die angereicherte
  Anfrage. Die Fälle beobachten diese Weitergabe. Der Durchstich trägt die fachliche Entscheidung und Datenlesung.
- Die Modellquelle ruft weiterhin `tenantPolicy?.mutationModel` auf. Die Projektion übernimmt den Stand, bildet
  Attributmengen je Typ und ergänzt die Zielstände aus `ReferenceRecalculationRights` im selben Lesestand. Die
  Fälle zeigen zwei Typen mit gleich benanntem Attribut, Zielversionen bei vorhandenem und fehlendem Modell
  sowie die leere Zielprojektion eines ungebundenen Mandanten. Sperre, Wiederholung und Zielwirkung liegen bei
  den bestehenden Durchstichen.
- Der Paketgenerator nutzt dieselben Paketwerte und denselben Encoder im vorhandenen Companion. Die bisherigen
  öffentlichen Signaturen der Messanwendung und der Basiskomposition bleiben erhalten. Die internen Helfer
  übernehmen die bisherigen Bindungen, Eingaben und Ergebnisse. Aktivierung und Auswirkung am Bestand trägt
  `ModelRecalculationPostgresTest`.
- Die Worker-Fälle prüfen gültige Konfigurationen und die Abweisung beider Untergrenzen an der Factory. Der
  gültige Worker wird vor dem Start geschlossen. `accessReads()` meldet im unregistrierten Profil vor einer
  Leihe `PORT_NOT_CONFIGURED`. Laufende Worker, Zeitverhalten und registrierte Zugriffslesesicht tragen bestehende
  Fälle. Die sechs Tag-Nennungen decken diese lokalen Ausschnitte in fünf Fällen ab.

### Sensoren und Sperrklinke

- `harness/README.md` §Sensors nennt „Referenzbindung“ in der Zeile `make test`. Die Beschreibung umfasst 197 von
  höchstens 200 Zeichen. `harness/sensors/test.md` nennt Rollen-, Modell- und Zielstände, Worker-Konfiguration,
  unregistrierte Zugriffslesesicht und Kandidatenprüfung der beiden Messpakete. Beide Bindungen stehen im selben
  Quellcommit wie die Tests.
- `SPEC-539`, die Spezifikationshistorie und `tools/repo/coverage/untergrenzen.txt` führen 80 % für die
  Referenzanwendung. Die Konfigurationszeile und der Wert in `SPEC-539` stimmen bytegleich überein. Bei 982 von
  1.218 gedeckten Unit-Zeilen (80,6 %) ist 80 % das größte zulässige Vielfache von fünf. Gegenüber Slice 468
  steigen Zähler und Nenner um 58 und 6. Der Zähler liegt sieben Zeilen über der Zielmarke von 975.
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7.

## Negativbefunde

- `referenzanwendung/src/main/` ist geprüft, ohne Befund. Öffentliche Signaturen, Standardbindung und produktive
  Aufruffolge entsprechen dem Ausgang.
- `referenzanwendung/src/test/` ist geprüft, ohne offenen Befund. Prüffalleingaben, Projektionen und Tags
  entsprechen der Satzmatrix nach Nachschau.
- `harness/`, `spec/` und `tools/repo/coverage/` sind geprüft, ohne Befund. Sensorbeschreibung, Index, Regel,
  Historie und Konfiguration sind aufeinander abgestimmt.
- `docs/plan/planning/` ist geprüft, ohne offenen Befund. Die veröffentlichte Satzmatrix trifft den korrigierten
  Quellstand und benennt die Grenzen der Unit-Fälle.
- `docs/developer/` und `stempel/` sind geprüft, ohne Befund. Der erzeugte Diff erhöht die Unit-Zähler für
  `SPEC-386` um zwei und für `SPEC-388`, `SPEC-453`, `SPEC-511` und `SPEC-512` um je einen. Den technischen
  Stempelabgleich führt der Verifier.

## Gelesene Laufbelege

- Der protokollierte Lauf auf `34590bd1ce3fb5880eaa9830643e57316ef08d03` endete um 13:58:31 MEZ mit Exit 0.
  Er weist 982 von 1.218 Zeilen und 470 von 749 Zweigen aus. Der Matrixlauf meldet 2.353 Fälle mit Kennung,
  504 Festlegungen ohne Nachweis und null Formbefunde. Die acht XML-Berichte weisen für die vier betroffenen
  Suiten 13 Fälle je JDK aus, darunter die zehn neuen, jeweils ohne Fehler oder Auslassungen.
  `git diff --check` für den vollständigen Kandidatendiff blieb leer.
- Das statische Review hält den fachlichen Diff und die gelesenen Unit-Belege fest. Technische DoD, Gate und
  Stempel prüft der Verifier. Die Slice-Closure trägt die E2E-Belege.
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)

## Summary

| Kategorie | Gefunden | Offen |
|---|---:|---:|
| HIGH | 0 | 0 |
| MEDIUM | 1 | 0 |
| LOW | 2 | 0 |
| INFO | 0 | 0 |

**Finding-Klassen dieses Laufs:** Beschreibung reicht über das Orakel hinaus · Fall schreibt Ist fest, wo die
Spezifikation schweigt.

## Verdikt

**Merge-blockierend:** nein. F-1, F-2 und F-3 sind am technischen Kandidaten `ae435def0` geschlossen.

**Übergabe:** Dieser Bericht begleitet den geprüften Diff zur unabhängigen Verifikation. Die Finding-Klassen gehen
in die Closure von Slice 469 §7 ein.
