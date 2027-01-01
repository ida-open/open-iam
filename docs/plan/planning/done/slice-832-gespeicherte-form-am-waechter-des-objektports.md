# Slice slice-832: Gespeicherte Form am Wächter des Objektports

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md). Der Objektport der Engine gehört zum gemeinsamen Stand des Kerns, mit
dem die Welle schließt.

**Bezug:** [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)

**Berührte Spec-Stellen:** `SPEC-366` Nr. 1 a) · `SPEC-440` Nr. 5 i), j) und l) · `SPEC-235` Nr. 4 · `SPEC-236` Nr. 1 ·
`SPEC-356` Nr. 7. Die Texte liegen auf `main`; der Slice baut sie.

**Verantwortlich:** pt9912, Zweig `slice-832`.

**Autor:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein `MutationGuard` erhält am Objektport für jedes pseudonymisierte Attribut eine gespeicherte Form und nie
den Klartext: bei gleichem Klartext die bestehende, sonst die neue. Am Prozessbefehl gilt das schon.

**Gebauter Stand:** `ObjectComponent.applyWrite` bildet die Formen mit `writer.proposeVersion` und ruft danach die
Wächter mit `writer.guardedPlan`, wie `ObjectProcessObjectCommands` am Prozessbefehl; geschrieben wird mit der Änderung.
Vor dem Bau rief es die Wächter vor der Formbildung, und ein neuer Wert stand im Nachher als Klartext, auch beim
Anlegen. Der mitgelieferte Wächter der Identitäten gab ihn nicht weiter, ein selbst gebundener hätte ihn speichern oder
protokollieren können. Löschen und Beziehungen tragen keinen neuen Wert.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Das Vergleichsergebnis bei Gleichheit —
  [slice-568](../done/slice-568-rechte-und-pruefreaktionen-der-objektpfade-der-engine-bauen.md) hat es gebaut.
- Der Vertrag von `MutationGuard` — Signatur und Felder bleiben; der Wert folgt der bestehenden Festlegung.
- `MutationParticipant.applied` — es läuft nach der Formbildung und trägt schon die gespeicherte Form.
- ADR — `SPEC-366` Nr. 1 a) legt die Form fest; es entsteht keine neue Entscheidung.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Form am Wächter:** Bei Anlage und Änderung über den Objektport trägt das Nachher für jedes pseudonymisierte
      Attribut eine gespeicherte Form nach `SPEC-366` Nr. 1 a), am Kern und im Double (WF-1 bis WF-5), am Kern auch
      bei Wiederholung, Anlage durch ein führendes Modul und Schreiben mit Beziehungen (WF-12 bis WF-15)
      sowie nach einer gescheiterten Lesung des Wächters (WF-16).
- [x] **Reihenfolge und Fehler:** Der Vorrang der Abweisungen folgt der ergänzten Spezifikation, und eine Abweisung des
      Wächters hinterlässt weder Form noch Tresoreintrag (WF-6 bis WF-11).

### Abnahme- und Closure-Pflichten

- [x] §3 nennt je Zelle den Ausgang am Stand vor dem Bau (rot oder grün), und jede Zelle wird unter ihrer Mutation rot;
      die Satztabelle stimmt mit dem gebauten Stand überein.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
      `make e2e-embedded` startet dafür über den Budget-Runner im Modus `auto` mit `--closure`; §7 nennt auch
      Betriebsart und Grund.
- [x] `make gates` grün.
- [x] Unabhängiges Review und unabhängige Verifikation mit Berichten unter `docs/reviews/`.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben, oder §7 nennt, dass keine Beobachtung anfiel.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (Stellen im Kopf) | read | Constraint; die Sätze liegen auf `main` |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ObjectComponent.kt` (`applyWrite`) | update | Formen vor den Wächtern bilden, Wächter mit `guardedPlan` rufen, Eindeutigkeit und MAC danach |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/EngineObjectWriter.kt` | update | gemeinsamer Weg für Objektport und Prozessbefehl: `proposeVersion`, `guardedPlan`, `requireUnique`; `formVersion` entfällt; KDoc |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/PseudonymVersionForms.kt` | update | `form` entfällt: kein Weg des Kerns ruft es mehr, `propose` gilt für beide |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/ObjectPseudonymForms.kt` | update | Umsetzung ohne `form`; die Bindung bleibt |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/ObjectVersionProvenancePostgresTest.kt` | update | der gestellte Formbildner nennt seine Form in `propose` |
| `blf/core/blf-engine/src/test/` (`GuardedPseudonymTest.kt`, `ObjectProcessObjectCommandsTest.kt`, `ObjectComponentTest.kt`) | update | WF-2 bis WF-4 mit gestellter Formbildung; Doubles ohne `form`; der Prüfwert des Befehls folgt der Formbildung |
| `blf/testing/blf-testing/src/test/` (`ObjectPseudonymGuardTest.kt`) | neu | WF-6 bis WF-16 am Kern mit Formbildung, Tresor und Sperren aus `blf-security` |
| `blf/testing/blf-testing/src/test/` (`ObjectPortKernelPseudonyms.kt`, `ObjectPortKernelFixture.kt`, `ObjectPortViolationTest.kt`, `ObjectTokenWriteTest.kt`) | update | Formbildung ohne `form`; beobachtete Wächter am Kern; Verletzungen; Folge der Tresoraufrufe: erst lesen, dann schreiben |
| `blf/testing/blf-testing/src/main/` (`ObjectPseudonymFixture.kt`, `ObjectPseudonymFailureScenarios.kt`), neu `ObjectPseudonymGuardProbe.kt` | update | WF-1 bis WF-5 und WF-7 a) in den Vertragsfällen `OCP-SC-20` (stabil) und `OCP-SC-21` (rückführbar) |
| `blf/testing/blf-testing/src/testFixtures/` (`MemoryObjectCommands.kt`, `MemoryObjectPseudonyms.kt`, `ObjectWorld.kt`, `ObjectPortDefect.kt`), neu `MemoryObjectGuards.kt` | update | Wächter am Double; je Zusage eine Verletzung |
| `docs/user/pseudonymisierung.md`, `docs/developer/bauen-und-testen.md` | update | eigene Wächter sehen die gespeicherte Form; Beschreibung der Fixture |
| `tools/repo/process-proof/soll.tsv` | update, wenn nötig | Sollform neu abgeleitet, falls sich Aufrufe ändern |
| `harness/README.md`, `harness/sensors/`, `docs/developer/spec-abdeckung.md`, `stempel/` | update | Zeilen der geänderten Targets, Matrix und Stempel aus den Läufen |

**Festlegung** (`SPEC-440` Nr. 5 i), j) und l)): `propose` vor den Wächtern, dann Wächter, MAC, Eindeutigkeit, Regeln;
`record` beim Schreiben. Lässt sich eine Form nicht bilden, endet der Aufruf, bevor er einen Wächter ruft. Ein
Platzhalter für den Wächter wäre falsch: `SPEC-366` Nr. 1 a) verlangt die gespeicherte oder neue Form, und der Wächter
urteilte über einen Wert, der nie geschrieben wird.

**Vertragsfälle ohne neue Kennung:** Der Bereich `OCP-SC` der Spezifikation endet bei `26`. Die Wächterzellen stehen
deshalb in den beiden Fällen, die schon den Ausfall je Verfahren prüfen. Das Double lässt jede Änderung zu und nennt
allein die Objektänderung; die Abweisungen (WF-6, WF-8, WF-10) prüft der Kern.

**Aufrufe an Driven Ports, deren Stelle sich ändert** (`ObjectComponent.applyWrite`):

| Aufruf | Ausnahme | Satz | Ausgang | Fall |
|---|---|---|---|---|
| `propose` (Schlüsselverwaltung, Tresor lesend und bindend) | Ausfall, als `BlfException` | `SPEC-440` Nr. 5 i), `SPEC-236` Nr. 5 | `PSEUDONYMIZATION_UNAVAILABLE` vor jedem Wächter | WF-7 |
| `propose` | `TransactionFailed` | `SPEC-236` Nr. 8 | wie jede Datenhaltung: `CONFLICT` wiederholt | Bestand `ObjectPseudonymFailureTest` |
| `record` (Siegeln, Tresor schreibend) | Ausfall, als `BlfException` | `SPEC-440` Nr. 5 l) | `PSEUDONYMIZATION_UNAVAILABLE`, nichts geschrieben | WF-10 a) |
| `record` | `CONFLICT` mit `PseudonymConflict` | `SPEC-237` Nr. 4 | eine Wiederholung des ganzen Aufrufs | Bestand `ObjectPseudonymFailureTest`, `OCP-SC-25` |
| `propose`, `record` | `ScopeViolation` | `SPEC-236` Nr. 1 | geht unverändert weiter; der Schreiber öffnet im Geltungsraum des Mandanten | Bestand `PseudonymEqualityFormsTest` (fremder Geltungsraum) |

**Zustandsraum:** Befehl (Anlage, Änderung) mal Verfahren (`DETERMINISTIC`, `TOKENIZED`) mal Vergleich (gleich,
abweichend, ohne Ergebnis, kein gespeicherter Wert); dazu Pseudonymisierung verfügbar, ausgefallen bei `propose`,
ausgefallen bei `record`.

| Zelle | Aufbau | Erwartung | Rote Mutation | Vor dem Bau | Stufe |
|---|---|---|---|---|---|
| WF-1 | Anlage mit pseudonymisiertem Attribut, je Verfahren | Nachher trägt die neue Form, das Attribut ist nicht als verglichen genannt | Wächter vor der Formbildung | rot | Unit |
| WF-2 | Änderung mit abweichendem Klartext, je Verfahren | als verglichen genannt, Nachher trägt die neue Form | Nachher mit Klartext | rot | Unit |
| WF-3 | Änderung mit gleichem Klartext, je Verfahren | genannt, Nachher trägt die gespeicherte Form; geschrieben wird nach `SPEC-235` Nr. 7 a) | neue Form im Nachher | grün | Unit |
| WF-4 | Änderung ohne Ergebnis des Vergleichs | nicht genannt, Nachher trägt die neue Form | als verglichen genannt | rot | Unit |
| WF-5 | zwei gebundene Wächter; Aufruf ändert ein Attribut, ein anderes pseudonymisiertes bleibt ungenannt | beide erhalten dieselben Formen; das ungenannte steht mit seiner gespeicherten Form | allein der erste Wächter erhält Formen | rot | Unit |
| WF-6 | ein Wächter weist ab, je Befehl und Verfahren; bei `TOKENIZED` mit und ohne vorhandenen Tresoreintrag | nichts geschrieben, kein neuer Tresoreintrag, kein Verweis und kein Zähler geändert, Audit ohne Wert und Form; eine zweite Transaktion erhält danach sofort die Zeile des Siegelschlüssels und den Tresoreintrag | a) Tresoreintrag bleibt; b) Transaktion bleibt nach der Abweisung offen | rot (Nachher mit Klartext) | Unit |
| WF-7 | Pseudonymisierung nicht verfügbar; a) Wächter ließe zu, b) Wächter wiese ab | a) und b) `PSEUDONYMIZATION_UNAVAILABLE`, kein Wächter gerufen, nichts geschrieben | Wächter vor der Formbildung | rot | Unit |
| WF-8 | Wert verletzt zugleich Wächter und Eindeutigkeit | Abweisung des Wächters, kein Hinweis auf den anderen Träger des Werts | Eindeutigkeit vor dem Wächter | grün | Unit |
| WF-9 | Gegenfälle: Attribut ohne Pseudonymisierung; Prozessbefehl; Löschen; Beziehungen | wie im Bestand | Klartextwert ohne Pseudonymisierung umgewandelt | grün; neben einem pseudonymisierten Wert rot | Unit |
| WF-10 | `propose` gelingt, `record` scheitert; a) Wächter lässt zu, b) Wächter weist ab | a) `PSEUDONYMIZATION_UNAVAILABLE`, nichts geschrieben; b) Abweisung des Wächters, `record` nicht gerufen | `record` vor den Wächtern | grün | Unit |
| WF-11 | Änderung, die allein ein Attribut ohne Pseudonymisierung setzt, Pseudonymisierung nicht verfügbar | gelingt wie im Bestand | Formbildung für nicht gesetzte Attribute | grün | Unit |
| WF-12 | Anlage und Änderung enden beim ersten Durchlauf mit `CONFLICT` | der Wächter läuft erneut und erhält beide Male Formen, zuletzt die gespeicherten | Klartext allein in der Wiederholung | rot | Unit |
| WF-13 | Anlage durch ein führendes Modul über den gebundenen Eingang | Nachher trägt die gespeicherten Formen | Klartext allein bei diesem Weg | rot | Unit |
| WF-14 | Anlage und Änderung mit neuer, Änderung mit entfernter Beziehung | dieselbe Änderung nennt die Beziehung und die gespeicherten Formen | Klartext allein beim Schreiben mit Beziehungen | rot | Unit |
| WF-15 | `DETERMINISTIC` und `TOKENIZED` gesetzt, zwei `MAC`-Schlüssel erfasst | der Wächter erhält allein für den stabilen Wert die gespeicherten Gleichheitsformen | Gleichheitsformen fehlen am Wächter | rot | Unit |
| WF-16 | eine Lesung des Wächters scheitert nach der Formbildung; a) `UNAVAILABLE`, b) `CONFLICT` im ersten Durchlauf | a) `PERSISTENCE_UNAVAILABLE` ohne Form, Tresoreintrag und Audit; b) Wiederholung mit Formen, ein Tresoreintrag | a) und b) Fehler als Abweisung gemeldet; a) `record` vor den Wächtern | rot | Unit |

**Gemessen** am Code vor dem Bau mit den Fällen dieses Slice (`GuardedPseudonymTest`, `ObjectPseudonymGuardTest`,
`OCP-SC-20` und `OCP-SC-21` am Kern). Unter ihrer Mutation wird jede Zelle rot, auch die vorher grünen. WF-3 ist bei
`TOKENIZED` unter „neue Form im Nachher“ grün, weil gleicher Klartext dort dasselbe Token ergibt; den Unterschied zeigen
`DETERMINISTIC` nach einem Schlüsselwechsel und die gestellte Formbildung. Prozessbefehl, Löschen und Beziehungen aus
WF-9 belegt der Bestand (`ObjectPseudonymProcessTest`, `ObjectMutationCommandRightsTest`).

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-366` Nr. 1 a): gleich, abweichend, ohne Ergebnis | WF-3, WF-2, WF-4; Anlage: WF-1; Wiederholung, führendes Modul, Beziehungen: WF-12 bis WF-14 |
| `SPEC-366` Nr. 1 a): Vorher und Nachher tragen alle Attribute | WF-5 |
| `SPEC-366` Nr. 1 a): die gespeicherte Form gilt allein für die Prüfung | WF-3 |
| `SPEC-440` Nr. 5 i): Formen vor den Wächtern, Ende vor dem ersten Wächter | WF-1, WF-2, WF-7 |
| `SPEC-388` Nr. 1 b): Gleichheitsformen der Änderung | WF-15; Prozessbefehl: Bestand `ObjectPseudonymProcessTest` |
| `SPEC-440` Nr. 5 i): nur Werte, die der Aufruf setzt | WF-11 |
| `SPEC-440` Nr. 5 j): Eindeutigkeit nach den Wächtern | WF-8 |
| `SPEC-356` Nr. 7: Ende vor der Prüfung geführter Attribute | WF-7 b) |
| `SPEC-440` Nr. 5 l): `record` beim Schreiben | WF-6, WF-10 |
| `SPEC-235` Nr. 4: fail-closed, kein Klartext-Fallback | WF-6, WF-7 |
| Prozessbefehl, Löschen, Beziehungen | Bestand, WF-9 |
| DoD Form am Wächter / Reihenfolge und Fehler | WF-1 bis WF-5, WF-12 bis WF-15 / WF-6 bis WF-11, WF-16 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Freigabe:** Der Nutzer hat den Bau am 2027-01-01 erlaubt.

**Start** (`next` → `in-progress`), alle Bedingungen:

- [slice-568](../done/slice-568-rechte-und-pruefreaktionen-der-objektpfade-der-engine-bauen.md) liegt in `done/`
  (erfüllt).
- Die Sätze zu den Spec-Stellen im Kopf liegen gegengelesen auf `main` (erfüllt).
- Das unabhängige Planreview ist bestanden ([Planreview](../../../reviews/2027-01-01-slice-832-836-plan-review.md),
  erfüllt).
- Kein Slice in `in-progress/` nennt in §3 `ObjectComponent.kt` oder `EngineObjectWriter.kt`. Das betrifft
  [slice-822](../open/slice-822-pruefung-am-lesbaren-bestand-und-vorhanden-allein-unter-dem-genannten-typ.md);
  die Folge beider
  ist frei.

**Bindung nach außen:** Dieser Slice geht jedem weiteren Wächter voraus:
[slice-750](../open/slice-750-zugriffsschranke-und-datensaetze-der-zugriffe-bauen.md)
(Zugriffsschranke) und dem Wächter der
Provisionierung. Er geht auch
[slice-569](../open/slice-569-auswertung-tresor-und-pseudonyme-der-objektpfade-der-engine-bauen.md) voraus, der an
derselben Stelle Folge und Fehler von `addRef` belegt. Dieser Slice liegt vor dem ersten Release in `done/`
([Roadmap](../in-progress/roadmap.md#nächste-wellen), `wave-008-release`).

**Rückführungen:**

- `in-progress` → `next`: Der Bau verlangt eine Änderung am Vertrag von `MutationGuard` oder am Tresor.
- `in-progress` → `open`: Die ergänzte Reihenfolge widerspricht einer anderen Stelle; der Architect entscheidet.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist grün, Review und Verifikation liegen vor, und die Closure-Notiz nennt
den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine abgewiesene Änderung bildet Formen und liest Schlüssel und Tresor, bevor der Wächter sie abweist. —
  **Ausgang:** eingetreten wie in `SPEC-440` Nr. 5 i) festgelegt, ohne Folge-Slice: WF-6 und WF-10 zeigen, dass weder
  Form noch Eintrag, Verweis oder Sperre bleibt.
- Eine Anwendung, deren Wächter am Objektport den Klartext liest, verliert ihn. Die Festlegung sagte ihn nie zu, und ein
  Release gibt es noch nicht. — **Ausgang:** entfallen: Den Klartext nicht zu zeigen, ist das Ziel des Slice, und
  `docs/user/pseudonymisierung.md` beschreibt, was ein eigener Wächter erhält.
- `propose` bindet die Tresoreinträge der gesetzten Werte, `record` danach die der fortgeführten, jeweils aufsteigend
  nach `attributeId`. Teilen zwei Objekte zwei Einträge, können zwei gleichzeitige Befehle gegenläufig warten. Die
  Datenbank bricht einen ab; er endet als `CONFLICT` und wird ohne Teilzustand wiederholt. Die Folge steht so in
  `SPEC-440` Nr. 5 i) und l), der Prozessbefehl verhält sich ebenso. — **Ausgang:** weiter offen als hingenommene
  Grenze, `BEO-ALL/tresoreintraege-in-zwei-durchgaengen-gesperrt`.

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

**2027-01-01** · Beide Liefer-Punkte sind gebaut. Das [Review](../../../reviews/2027-01-01-slice-832-review.md) ist
bestanden, mit zwei LOW (F-1, F-2) und zwei INFO (F-3, F-4). F-2 ist behoben, F-1 steht als hingenommene Grenze in §6.
Die [Verifikation](../../../reviews/2027-01-01-slice-832-verifikation.md) ist bestanden; V-1 und V-3 schließen vier neue
Fälle, V-2 ist unten nachgetragen, und der Nachtrag im Bericht bestätigt das auf `5425da259`. Die Übernahme von
slice-825 mit WF-16 kam danach und ist auf `fd47fb0c9` bestätigt. Vor dem Bau las ein
[Planreview](../../../reviews/2027-01-01-slice-832-836-plan-review.md) den Plan. Beide E2E-Läufe sind grün.

### Geliefert

- Ein Wächter am Objektport sieht für ein pseudonymisiertes Attribut eine gespeicherte Form, nie den Klartext: bei
  gleichem Klartext die bisherige, sonst die neue.
- Lässt sich eine Form nicht bilden, endet der Befehl mit `PSEUDONYMIZATION_UNAVAILABLE`, bevor ein Wächter läuft.
- Geschrieben wird erst mit der Änderung. Eine Abweisung des Wächters hinterlässt nichts und geht der Eindeutigkeit vor.
- Das Testkit prüft die Form am Wächter in `OCP-SC-20` und `OCP-SC-21`. `ObjectPseudonymFixture` verlangt dafür
  `guardedChanges` und `comparePseudonyms`; wer sie außerhalb dieses Repositorys umsetzt, ergänzt beide (F-4).

### E2E-Läufe an der Closure

Ausgelöst nach `SPEC-542` Anm. 10 Nr. 7 durch Dateien unter `referenzanwendung/`. Beide Targets liefen nacheinander auf
`5d023e47d`; der Stand enthält den Code von slice-824 und slice-825. `main` auf `fc22929df` unterscheidet sich davon
neben den Änderungen dieses Slice allein in Markdown-Dateien unter `docs/` und `spec/`; der Lauf zählt nach `SPEC-542`
Anm. 10 Nr. 6 b).

| Target | Commit | Zeit | Exit | Fälle | Wartezeit | Laufzeit |
|---|---|---|---|---|---|---|
| `make e2e-embedded` | `5d023e47d` | 2027-01-01, Ende 19:18:23 | 0 | 518 | nicht erfasst | 1757 s |
| `make keycloak-e2e-embedded` | `5d023e47d` | 2027-01-01, Ende 19:22:34 | 0 | 15 | nicht erfasst | nicht erfasst |

- **Betriebsart:** `make e2e-embedded` lief über den Runner (`auto`, `--closure`) in zwei Gruppen mit 99 Klassen, Profil
  „Freigabe“.
- **Fälle von `make keycloak-e2e-embedded`:** 14 mit Keycloak und einer über den ganzen Weg.
- **Limits:** Build 600 % CPU und 3 GiB; je Gruppe PostgreSQL 200 % und 1 GiB, die übrigen Dienste je 100 % und 256 oder
  384 MiB. `make keycloak-e2e-embedded` lief mit 300 % CPU und 6 GiB.
- **Zeitgleich:** kein anderes E2E-Target, aber `make gates` auf `main` und Probe- und Integrationsläufe anderer Slices.

### Weitere Belege

- **Mutationen:** jede rot, je in einem eigenen Klon; je Zelle steht ihre Mutation in §3. Die 14 zu WF-1 bis WF-11
  liefen auf einer Fassung vor `341c223b0`, die sich davon allein in `ObjectComponentTest.kt` unterscheidet, einer
  Klasse außerhalb ihrer Auswahl. Drei davon bestätigt die Verifikation auf `66e76e95a`. Danach ändert sich am Kern des
  Slice allein ein Kommentar. Die sechs zu WF-12 bis WF-15 und die Messung vor dem Bau dazu liefen auf `f6f8d9b79`.
  WF-16 entstand nach der Übernahme von slice-825; Messung vor dem Bau und beide Mutationen liefen auf `b9a65cf41`.
  Keine Stelle der 14 Mutationen ändert sich durch slice-825.
- **Gates und Verträge:** Nach der Übernahme von slice-824 endet `make gates` auf `98fd7524a` mit 0. Auf `1947108d7`
  enden `make contract-test`, `make integration-test`, `make spec-abdeckung` und `make stempel-check` nacheinander
  mit 0. Auf `5d023e47d` endet `make gates` mit 0; danach kommen allein Markdown-Dateien unter `docs/` und `spec/`
  hinzu.
- **Nach dem Merge von slice-829:** `make process-proof-check` Exit 0 mit der Sollform von `main`.

### Verlauf und Lerneintrag

- **Was hat funktioniert:** Die Zellen standen mit ihrer Mutation vor dem Code, und der Prozessbefehl gab die Folge vor.
- **Was ging anders als geplant:**
  - Der Bereich der Vertragsfälle endet bei `OCP-SC-26`. Die Zellen stehen deshalb in zwei vorhandenen Fällen.
  - Drei Wege zum Wächter hatten keinen Fall mit geschütztem Wert: Wiederholung, führendes Modul und Beziehungen (V-1).
  - `ObjectTokenWriteTest` hielt eine gemeinsame aufsteigende Folge aller Tresoraufrufe. Er hält jetzt Lesen vor
    Schreiben, beides aufsteigend.
- **Lerneintrag, neuer Sensor:** `ObjectPseudonymGuardTest` hält in `make test`, was eine Abweisung am Objektport
  hinterlässt und welcher Fehler vorgeht;
  liegt in: `harness/sensors/test.md` `§Geschützte Werte am Objektport` · seit slice-832
- **Gelernt:** Teilt ein Umbau einen Durchgang über gesperrte Zeilen in zwei, prüft der Plan die Sperrfolge über beide,
  nicht allein die Folge in jedem.

**Verbleib:** `PseudonymWriteForms.formsForVersion` und `formForVersion` bleiben (F-3). Sie bilden und schreiben in
einem Schritt, wie `pseudonymize` nach `SPEC-236` Nr. 1; im Repository rufen sie allein Tests und E2E-Aufbauten.

**Beobachtungs-Register:** neu ist `BEO-ALL/tresoreintraege-in-zwei-durchgaengen-gesperrt` (F-1). Wieder aufgetreten und
schon verkörpert sind `BEO-ALL/kommentar-beschreibt-nicht-den-code` (F-2) und `BEO-ALL/tragende-stelle-ohne-fall` (V-1,
V-3).

**Folge-Slices:** keine aus diesem Slice. Auf ihn wartet
[slice-569](../open/slice-569-auswertung-tresor-und-pseudonyme-der-objektpfade-der-engine-bauen.md).

**Paarungen:** Der Zielort trägt `seit slice-832`, und jede Kennung des Registers hat ihren Beleg. Das Kästchen in §2
setzt die Closure der Welle.

**Übernahme:** ohne Rebase und ohne Squash, damit die genannten Commits auf `main` liegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)); der Slice ändert
`blf-engine` und das Testkit.

**Vorgelagert — offene Beobachtungen sichten:** Einschlägig ist
`BEO-ALL/regel-gilt-nur-an-einem-von-zwei-waechtern`. Die übrigen Einträge sichtet
der Übergang nach `next/`.

Alle berührten Sub-Areas GF.
