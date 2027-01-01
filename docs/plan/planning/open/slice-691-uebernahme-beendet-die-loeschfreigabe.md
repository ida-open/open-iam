# Slice slice-691: Übernahme beendet die Löschfreigabe

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c), e), f), h) ·
[LH-FA-63](../../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) c), e) ·
[ADR-0200](../../adr/0200-uebernahme-beendet-die-loeschfreigabe.md) Teil A,
[ADR-0206](../../adr/0206-auftraege-einer-uebernahme.md) (andere
Aufträge und offene Übernahme)

**Berührte Spec-Stellen:** `SPEC-675` Nr. 2 c) und Nr. 5 d) · `SPEC-679` Nr. 2 · `SPEC-681` · `SPEC-682` (`PRV-CT-174`,
`PRV-CT-175` ohne Lesesicht)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Wird unter dem Namen eines zum Löschen freigegebenen Objekts ein anderes übernommen, endet die Freigabe. Das
übernommene Objekt löscht die Bibliothek erst nach einer neuen Freigabe.

**Herkunft:** einer von neununddreißig Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), am 2026-12-23 mit
[ADR-0200](../../adr/0200-uebernahme-beendet-die-loeschfreigabe.md) angelegt. Er setzt Übernahme,
Löschfreigabe, Merkmal und Aufgeben des Belegs voraus (slice-673, 666, 677, 682). Der Operator hat Schnitte als Planung
freigegeben, nicht den Bau.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `removalRelease` in der Lesesicht aus `PRV-CT-174` und `PRV-CT-175` —
  [slice-656](slice-656-lesesichten-bericht-und-fehlender-connector-der-zielbindungen.md). Hier prüft der Test den
  gespeicherten Stand und die Wirkung.
- Erneute Übernahme einer eigenen Ressource nach einer Ablösung —
  [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md).
- Vergleich von Personen statt Principals (Teil B der Entscheidung) —
  [slice-694](slice-694-personenvergleich-der-provisionierungsbibliothek.md).
- Je Art ein Auftrag, gemeinsamer Abschluss und Ende ohne `ADOPTED` (`PRV-CT-177`, `PRV-CT-178`) —
  [slice-695](slice-695-auftraege-und-ende-einer-uebernahme.md).
- Leerender Aufruf vor einem Deaktivieren oder Löschen —
  [slice-658](slice-658-erweiterndes-entfernen-und-zurueckhalten-je-zielbindung.md); `absenceGrants` entsteht
  erst dort.
- `iam` — die Löschfreigabe nach `SPEC-675` Nr. 2 c) gibt es dort nicht.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Ende der Freigabe:** Wirkung auf Freigabe, alten Auftrag und Bedarf; LU-1 bis LU-7 sind grün, ihre Mutationen
      rot.
- [ ] **Laufendes Löschen, Abweisung und Wiederholung:** LU-8 bis LU-17 sind grün, ihre Mutationen rot.
- [ ] **Dokumentation:** Die Anwenderdokumentation nennt, dass eine Übernahme die Löschfreigabe beendet, `KEEP` bestehen
      bleibt und ein Bedarf mit `ABSENT` danach eine neue Freigabe braucht.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aus slice-541, 839, 681, 673, 675, 674, 678, 733, 741, 734, 716, 671, 666, 676, 677 und 682
      bleiben grün, auch G-1 bis G-4. Den Übergangsfall „Übernahme neben einer Löschfreigabe bis slice-691“ aus
      slice-666 ersetzen LU-1, LU-8 und LU-11; „Fall → Ziel“ nennt ihn (`make umzugsbilanz`).
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] Der Signaturstand der Ports ist unverändert (`make port-signaturen-check`).
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure jedes E2E-Target nacheinander auf
      dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review;
      unabhängige Verifikation belegt die DoD.
- [ ] Doku-Update für die geänderten öffentlichen Verträge (§3).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area?

Die Pfade in `blf-provisioning` legen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) und slice-839 an, die in
`blf-provisioning-api` legen [slice-824](../in-progress/slice-824-connector-vertrag-der-provisionierungsbibliothek.md)
und slice-541 an; vor `next/` wird die Tabelle gegen den Bestand gelesen.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-provisioning/`, `blf-provisioning.yaml` <!-- d-check:ignore (geplante Datei) --> | update | Ende der Löschfreigabe und des alten Auftrags in der Transaktion der Übernahmeabsicht; Sperre bei laufendem oder ungeklärtem Löschen; `RELEASE` bei offener Übernahme; Vorschau |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | `PRV-CT-174`, `PRV-CT-175` ohne Lesesicht |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | update | Lauf gegen Bibliothek, Beispiel-Fachdomäne und Fake-Connector |
| `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) --> | update | dritter Liefer-Punkt |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

Träger B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne und Fake-Connector in `make test`. Sagt eine
Zelle nichts anderes, ist die Fachdomäne nicht `iam`, die Klasse trägt `REMOVE`, der Vollständigkeitsbeleg liegt vor,
das Löschen war freigegeben und `APPLIED`, der Test hat ein Objekt gleichen Namens mit anderer Kennung angelegt, und der
Löschauftrag steht in `QUARANTINED`. Jede Abweisung ist auditiert.

**Ende der Freigabe** (`SPEC-675` Nr. 5 d)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| LU-1 Aufnahme der Übernahme | B, `PRV-CT-174` | `adopt` nach Vorschau und Freigabe: keine Löschfreigabe mehr, genau ein Audit-Ereignis zu ihrem Ende, der alte Löschauftrag und jeder andere offene Auftrag der Ressource `DISCARDED` mit `ORDER_SUPERSEDED`, danach `ADOPTED` | Allein der Löschauftrag ist überholt; Freigabe überdauert die Übernahme; der alte Löschauftrag bleibt offen; das Ende wird nicht auditiert |
| LU-2 Nichts mehr zu löschen | B, `PRV-CT-174` | `RESUME` des alten Auftrags sendet nichts; das Objekt steht, ebenso ein Mitglied, das altes und neues führen, auch nach einer weiteren Ableitung | Was wegen des Löschens zu entfernen war, bleibt geschuldet |
| LU-3 Neue Freigabe | B, `PRV-CT-174` | Erneutes `releaseRemoval`: genau ein `DELETE`, `VERIFIED` | Nach einer Übernahme wirkt keine Freigabe mehr |
| LU-4 Merkmalsbefund | B, `PRV-CT-174` | Bedarf `ABSENT`, Freigabe erteilt, danach zeigt das Objekt kein eigenes Merkmal: wie LU-1 bis LU-3 | Freigabe überdauert die Übernahme nach einem Merkmalsbefund |
| LU-5 Schutzmaßnahme mit `ABSENT` | B, `PRV-CT-174` | Nach `ADOPTED` kein `DELETE`, `PROTECTIVE_MEASURE_BLOCKED`; nach neuer Freigabe gelöscht | `ABSENT` löscht ohne neue Freigabe; `ABSENT` gilt als entfallen |
| LU-6 `KEEP` | B, `PRV-CT-174` | Überdauert die Übernahme, danach kein `DELETE` | `KEEP` endet mit der Übernahme |
| LU-7 Übriges und Vorschau | B, Zusatz nach `SPEC-675` Nr. 5 d) | Ein unabhängig vom Löschen zu entfernendes Mitglied trägt der einschränkende Auftrag der Übernahme. Die Vorschau nennt es, den Bedarf mit `ABSENT` und das Ende der Freigabe. Eigener Lauf, die Freigabe deckt es nicht: `ACCESS_DENIED`, alter Auftrag und Löschfreigabe unverändert | Der alte Auftrag ist trotz Abweisung überholt; das Mitglied fehlt im Auftrag der Übernahme; alles Geschuldete entfällt; die Vorschau verschweigt das Ende der Freigabe |

**Laufendes Löschen, Abweisung und Wiederholung** (`SPEC-675` Nr. 2 c) und Nr. 5 d)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| LU-8 Auftrag läuft oder Löschen ist ungeklärt | B, `PRV-CT-175`; anderer Auftrag als Zusatz nach `SPEC-675` Nr. 5 d) (2) | Je einzeln anderer Auftrag in `IN_PROGRESS` und in `RECONCILING`, Löschauftrag in `IN_PROGRESS`, in `RECONCILING`, Aufruf eines überholten Löschauftrags in `calls`: `adopt` `WRITE_LOCKED`, keine Übernahmeabsicht, Freigabe unverändert; nach der Klärung gelingt es | Sperre gilt allein bei einem laufenden Löschauftrag; `adopt` gelingt bei laufendem Löschen; es gelingt bei einem Aufruf in `calls` |
| LU-9 Aufruf nach `KEEP` | B, `PRV-CT-175` | Freigabe durch `KEEP` beendet, Aufruf noch in `calls`: `WRITE_LOCKED` | Sperre gilt allein bei geltender Freigabe |
| LU-10 Abgewiesenes `adopt` | B, `PRV-CT-175` | Ohne Berechtigung und mit anderer `targetIdentity` als der freigegebenen: abgewiesen, Freigabe unverändert | Ein abgewiesenes `adopt` beendet die Freigabe |
| LU-11 Freigabe während der Übernahme | B, `PRV-CT-175` | Übernahme offen, auch wenn einer ihrer Aufträge schon `VERIFIED` ist: `releaseRemoval` mit `RELEASE` ist `WRITE_LOCKED` | `RELEASE` gelingt während offener Übernahme; es gelingt nach dem ersten verifizierten Auftrag |
| LU-12 Gescheiterte Übernahme | B, `PRV-CT-175` | Der Test ersetzt das Objekt erneut, die Übernahme scheitert und bleibt offen: keine Freigabe, `RELEASE` weiter `WRITE_LOCKED`. Das Ende durch Verwerfen oder neue Sollversion prüft slice-695 (EA-29) | Eine gescheiterte Übernahme gibt `RELEASE` frei; Freigabe endet erst mit `ADOPTED`; sie lebt nach dem Scheitern auf |
| LU-13 Wiederholung nach neuer Freigabe | B, `PRV-CT-175` | Nach `ADOPTED` neue Freigabe bei lebendem Bedarf, dann dasselbe `adopt`: Die neue Freigabe besteht | Die Wiederholung beendet eine neue Freigabe |
| LU-14 Wiederholung bei neuem Löschen | B, `PRV-CT-175` | Nach `ADOPTED` und neuer Freigabe steht das Löschen in `IN_PROGRESS`: Dasselbe `adopt` liefert den vorhandenen Beleg | Die Wiederholung wird gesperrt |
| LU-15 Abbruch | B, `PRV-CT-175` | Aufnahme mit zwei Aufträgen, Abbruch vor dem Commit: Freigabe und alter Auftrag unverändert, kein Auftrag der Übernahme, keine Absicht | Ein Auftrag der Aufnahme bleibt stehen; das Ende der Freigabe steht in eigener Transaktion |
| LU-16 Deaktivieren ungeklärt | B, Zusatz nach `SPEC-675` Nr. 5 d) | `onLastDemand = DISABLE`, letzter Bedarf entfallen, `DISABLE` mit unbekanntem Ausgang, der Auftrag danach überholt, sein Aufruf noch in `calls`; Objekt ersetzt: `adopt` `WRITE_LOCKED`, keine Übernahmeabsicht; nach der Klärung gelingt es | Sperre gilt allein für Aufrufe eines Löschauftrags |
| LU-17 `KEEP` während der Übernahme | B, Zusatz nach `SPEC-675` Nr. 2 c) | Übernahme offen, kein Auftrag der Behandlung: `KEEP` gelingt und gilt nach `ADOPTED` weiter | `KEEP` ist wie `RELEASE` gesperrt |

**Satztabelle:** Stellen ohne Nummer davor gehören zu `SPEC-675` Nr. 5 d).

| Satz | Ausgang |
|---|---|
| Freigabe endet in der Transaktion der Übernahmeabsicht | LU-1, LU-4, LU-15 |
| Ebenso bei der erneuten Übernahme einer eigenen Ressource | [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md) |
| `KEEP` bleibt | LU-6, LU-17 |
| Sie lebt nicht auf; die Wiederholung beendet keine spätere | LU-12; LU-13 |
| Offener Auftrag, der sie braucht: `DISCARDED` mit `ORDER_SUPERSEDED` | LU-1 |
| Allein wegen des Löschens zu Entfernendes entfällt; Übriges bleibt und steht in der Vorschau | LU-2; LU-7 |
| `WRITE_LOCKED`, solange dieser Auftrag in `IN_PROGRESS` oder `RECONCILING` steht | LU-8 |
| `WRITE_LOCKED` bei einem Aufruf in `calls`: löschend · deaktivierend · dafür leerend; gleich ob die Freigabe gilt | LU-8 · LU-16 · [slice-658](slice-658-erweiterndes-entfernen-und-zurueckhalten-je-zielbindung.md); LU-9 |
| Dabei weder Auftrag noch Übernahmeabsicht; eine geltende Freigabe bleibt | LU-8, LU-10 |
| Die Wiederholung einer abgeschlossenen Übernahme ist kein neues `adopt` | LU-14 |
| Bedarf mit `ABSENT` bleibt, sein Löschen verlangt eine neue Freigabe; Meldung der Schutzmaßnahme | LU-4, LU-5; LU-5 |
| Vorschau nennt diesen Bedarf und das Ende der Freigabe | LU-7 |
| Bindung an `targetIdentity`; Abweichung endet mit `OWNERSHIP_MISSING` | LU-10, LU-12; sonst [slice-673](slice-673-klassifikation-und-vollstaendigkeitsbeleg-der-bibliothek.md) |
| Übrige Sätze zu Absicht, Versand, Verifikation und Antwort | [slice-673](slice-673-klassifikation-und-vollstaendigkeitsbeleg-der-bibliothek.md); unbekannter Ausgang [slice-674](slice-674-restore-sperre-und-unbekannter-ausgang-der-bibliothek.md) |
| Aufträge der Übernahme (2): anderer Auftrag läuft · jeder andere offene ist überholt · der einschränkende trägt jeden geschuldeten Entzug | LU-8 · LU-1 · LU-7 |
| Aufträge der Übernahme: übrige Sätze; Fitness Function [ADR-0206](../../adr/0206-auftraege-einer-uebernahme.md) | [slice-695](slice-695-auftraege-und-ende-einer-uebernahme.md) |
| `SPEC-675` Nr. 2 c): `RELEASE` ist bei offener Übernahmeabsicht `WRITE_LOCKED`; `KEEP` nicht | LU-11; LU-17 |
| `SPEC-675` Nr. 2 c) (2): Ende mit der Aufnahme einer Übernahme | LU-1 |
| `SPEC-675` Nr. 2 c): übrige Sätze | [slice-666](slice-666-loeschfreigabe-und-loeschumfang-der-bibliothek.md); neben einer Schutzmaßnahme [slice-676](slice-676-freigabe-neben-einer-schutzmassnahme-und-aufgeben-eines-entzugs.md); mit Merkmalsbefund [slice-677](slice-677-nicht-gefuehrte-objekte-nennen-und-entfernen.md); mit `absenceGrants` [slice-658](slice-658-erweiterndes-entfernen-und-zurueckhalten-je-zielbindung.md) |
| `SPEC-679` Nr. 2: Ende der Freigabe und jede Abweisung auditiert | LU-1; LU-8 bis LU-11, LU-16; übrige Sätze [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) und [slice-666](slice-666-loeschfreigabe-und-loeschumfang-der-bibliothek.md) |
| `SPEC-681`: `WRITE_LOCKED`, `ORDER_SUPERSEDED`, `PROTECTIVE_MEASURE_BLOCKED` | LU-8, LU-11; LU-1; LU-5 |
| Fitness Function [ADR-0200](../../adr/0200-uebernahme-beendet-die-loeschfreigabe.md): `PRV-CT-174` und `PRV-CT-175` in `make contract-test`; `PRV-CT-176` | LU-1 bis LU-6, LU-8 bis LU-15, der Lauf liest den Bericht aus `make test`; [slice-694](slice-694-personenvergleich-der-provisionierungsbibliothek.md) |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Löschfreigabe | keine · `RELEASE` · `KEEP` · nach der Übernahme neu erteilt |
| Anderer Auftrag | keiner · wartend · `IN_PROGRESS` · `RECONCILING` |
| Löschauftrag | keiner · `IN_PROGRESS` · `RECONCILING` · `QUARANTINED` · überholt mit Aufruf in `calls`; deaktivierender überholt mit Aufruf in `calls` |
| Anlass der Übernahme | fremdes Objekt nach eigenem `DELETE` · Objekt ohne eigenes Merkmal |
| Bedarf | keiner · `PRESENT` · `ABSENT` · Schutzmaßnahme mit `ABSENT`; Mitglied unabhängig zu entfernen |
| Übernahme | abgewiesen · aufgenommen · offen · gescheitert · `ADOPTED` · wiederholt |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat LU-1 bis LU-17 gegen die Spezifikation gelesen; der Bericht liegt
nach der Vorlage unter `docs/reviews/`.

**Start** (`next` → `in-progress`):
[slice-682](slice-682-eigentumsbeleg-eines-ersetzten-objekts-aufgeben.md) liegt in
`done/`. Kein Slice in `in-progress/` nennt in §3 `blf-provisioning`, und der Operator hat den Bau freigegeben.

**Bindung nach außen:** in `done/`, bevor
[slice-695](slice-695-auftraege-und-ende-einer-uebernahme.md) beginnt; kein Release der Bibliothek vor
slice-687.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Ende und Abweisungen gehen nicht in einem Review durch;
  die Naht liegt zwischen den ersten beiden Liefer-Punkten. LU-8, LU-9, LU-11 und LU-16 gehören zum ersten Teil; sonst
  gelänge `adopt` neben einem laufenden Löschen.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Bis slice-695 endet eine gescheiterte Übernahme nicht: Verwerfen ist abgewiesen, und `RELEASE` bleibt gesperrt. Vor
  slice-687 gibt es kein Release. — **Ausgang:** bei der Closure.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register und
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)).

**Vorgelagert — offene Beobachtungen sichten:** beim Übergang nach `next/` gegen das
[Register](../observations/README.md).

Alle berührten Sub-Areas GF.
