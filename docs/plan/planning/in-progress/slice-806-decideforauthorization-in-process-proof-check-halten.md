# Slice slice-806: decideForAuthorization und checkScope in process-proof-check halten

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) ·
[ADR-0149](../../adr/0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md) ·
[ADR-0237](../../adr/0237-eintrag-der-auswahlliste-ohne-treffer.md)

**Berührte Spec-Stellen:** `SPEC-082` (Struktur-Fitness, Auswahllisten) · `SPEC-300` Nr. 5 · `SPEC-382` Nr. 1 ·
`SPEC-385` Nr. 6 · `SPEC-388` Nr. 1 und Nr. 7 a) — gelesen, nicht geändert.

**Verantwortlich:** Codex (slice-806)

**Autor:** Claude (Planner). **Datum:** 2026-12-25.

---

## 1. Ziel und Abgrenzung

**Ziel:** `make process-proof-check` hält die Körper von `TenantModelPolicy.decideForAuthorization` und `checkScope`,
sodass jede Änderung daran eine Abweichung der Sollform ist und fachlich gelesen wird.

**Anlass:** [slice-804](../done/slice-804-gehaltene-koerper-ohne-treffer-in-process-proof-check-melden.md),
[Verifikation](../../../reviews/2026-12-25-slice-804-verifikation.md) V-2.
[slice-762](../done/slice-762-fremde-zeilen-in-der-policy-verwerfen.md) hat die Entscheidung der Policy geändert, und
der Lauf meldete nichts.

**Ist, gelesen auf `d90b748d9`:**

- `ExpressionProofPolicy.java` nennt an `TenantModelPolicy` den Namen `decide`. Diese Methode ruft allein
  `decideForAuthorization` und übersetzt `RejectedModelLoad` in `POLICY_UNAVAILABLE`.
- `decideForAuthorization` prüft den Geltungsraum, legt die Hülle gegen fremde Zeilen an und setzt die Zeitgrenze, in je
  einem Zweig für eine Sicht mit und ohne Zeitgrenze. In keiner Liste steht der Name.
  Die Transaktion prüft sie über die private Methode `checkScope`, die ebenfalls in keiner Liste steht.
- Die Komposition (`Basiskomposition.kt`, `BlfModelComposition.kt`) ruft `decideForAuthorization` direkt. Der gehaltene
  Körper `decide` liegt also nicht auf ihrem Weg.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung am Verhalten der Policy — es geht allein um den Wächter; ein fachlicher Fehler, der beim Lesen
  auffällt, geht an den Architect.
- Keine weiteren Körper auf dem Weg der Entscheidung. Ihr Verhalten halten Fälle in `make test`:
  - die Hülle in `CheckedPolicyView.kt` und `MutationReadView`: P1 bis P10 aus
    [slice-762](../done/slice-762-fremde-zeilen-in-der-policy-verwerfen.md); dass die Hülle angelegt wird, hält danach
    der neue Eintrag;
  - `checkedEnvelope` und `foreignOperation`: die Fälle zu Digest, Paket, Version und Operation in
    `TenantModelPolicyTest`;
  - `path`, `target`, `step`, `forms` und `pseudonymsEqual` an `ModelEvaluation` und die Klasse `ModelPath`:
    `ModelPathTest`, `ModelPathDecisionTest` und `PseudonymEqualityDecisionTest`.
- `decideInstallation` bleibt außerhalb — es antwortet fest mit `DENY`, die Entscheidung dazu baut
  [slice-712](../open/slice-712-berechtigungsmodell-der-installation-bauen.md).
- Der Eintrag `decide` bleibt — sein Körper übersetzt den Ladegrund, und eine Streichung nähme Schutz weg.

## 2. Definition of Done

### Liefer-Punkte

- [x] **Auswahl:** `decideForAuthorization` und `checkScope` stehen am Eintrag `TenantModelPolicy`; die Sollform
      gewinnt genau die Zeilen dieser Körper samt ihren synthetischen Teilen, keine andere Zeile ändert sich oder
      entfällt, auf beiden JDKs.
- [x] **Fachlich gelesen:** §3 nennt zu jeder neuen Zeile, was ihr Körper tut, geprüft gegen `SPEC-300` Nr. 5,
      `SPEC-382` Nr. 1, `SPEC-385` Nr. 6 und `SPEC-388` Nr. 1 und Nr. 7 a); das Review liest sie unabhängig noch
      einmal.

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 wird unter ihrer Mutation rot; die Satztabelle stimmt mit dem gebauten Stand überein.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `tools/repo/process-proof/ExpressionProofPolicy.java` | update | `decideForAuthorization` und `checkScope` am Eintrag `TenantModelPolicy` |
| `tools/repo/process-proof/soll.tsv` | update | neue Zeilen aus dem Lauf; das Delta wird vor dem Fortschreiben gelesen |
| dieser Plan, §3 | update | Tabelle „Neue Zeilen“ mit der fachlichen Prüfung |

Neue Testfälle in Kotlin entstehen nicht; die Matrix der Abdeckung bleibt deshalb gleich. Die Sensor-Beschreibung nennt
keine einzelnen Einträge und ändert sich nicht.

**Matrix**, Träger je Zelle ist `make process-proof-check` auf JDK 21 und JDK 25; vor dem Bau laufen E2 bis E6 und
E8 einmal ohne den neuen Eintrag und sind dort grün, das belegt den Gegenstand:

| Zelle | Stand des Körpers | Erwartung | Rote Mutation |
|---|---|---|---|
| E1 | unverändert | kein Befund | Eintrag entfällt, Sollform bleibt |
| E2 | Hülle fehlt allein im Zweig mit Zeitgrenze | Abweichung der Sollform | `view` statt `rows` in diesem Zweig |
| E3 | Hülle fehlt allein im Zweig ohne Zeitgrenze | Abweichung der Sollform | `view` statt `rows` in diesem Zweig |
| E4 | Vergleich des Geltungsraums mit dem Mandanten der Anfrage fehlt | Abweichung der Sollform | Zeile mit `ScopeViolation` entfällt |
| E5 | Prüfung der Transaktion fehlt | Abweichung der Sollform | `checkScope` entfällt |
| E6 | Zeitgrenze fehlt | Abweichung der Sollform | Lambda direkt aufrufen, ohne `withinPolicyBudget` |
| E7 | Methode umbenannt, Sollform nachgezogen | `PROCESS-STRUCTURE-06` mit dem Eintrag | Methode umbenannt |
| E8 | `checkScope` wirft nicht | Abweichung der Sollform | Rumpf von `checkScope` leer |

**Neue Zeilen:** Auf JDK 21 und 25 lief `make process-proof-check` mit der erweiterten Auswahl und der alten Sollform.
Je JDK kamen allein die vier Einträge unten hinzu. Die übrigen 3.916 Formen stimmten einschließlich der jeweiligen
JDK-Zeile mit dem bisherigen Stand überein. Vor dem Eintragen habe ich die vier Körper aus
`build/reports/process-proof/jdk<n>/jvm-bodies.txt` mit `TenantModelPolicy.kt` gelesen. Beide JDKs lieferten
bytegleiche Körper und Prüfsummen für diese vier Zeilen.

| JVM-Name an `TenantModelPolicy` | Aufruf und Wirkung im gelesenen Körper | Maßstab |
|---|---|---|
| `checkScope` | Vergleicht `tx.scope` mit dem geforderten Geltungsraum. Bei Ungleichheit wirft die Methode `ScopeViolation`, sonst kehrt es zurück. | `SPEC-382` Nr. 1 b), `SPEC-388` Nr. 1 und Nr. 7 a) |
| `decideForAuthorization$lambda$0$0` | Die innere Funktion ruft `decideFromActive` mit der geprüften Sicht, der Anfrage und dem Mandantenraum auf und reicht die Entscheidung zurück. | `SPEC-300` Nr. 5, `SPEC-388` Nr. 7 a) |
| `decideForAuthorization$lambda$0` | Bildet `rows` über `view.checked(request.tenantId)`. Ist die ursprüngliche Sicht eine `BudgetedPolicyReadView`, ruft die Funktion an ihr `withinPolicyBudget` mit 1.000 ms und der inneren Funktion auf. Sonst ruft sie `decideFromActive` direkt mit `rows` auf. | `SPEC-300` Nr. 5, `SPEC-382` Nr. 1 a), `SPEC-385` Nr. 6, `SPEC-388` Nr. 7 a) |
| `decideForAuthorization` | Bildet `TransactionScope.Tenant` aus `request.tenantId`, vergleicht `view.scope`, wirft bei Abweichung `ScopeViolation` und prüft dann `view.transaction` mit `checkScope` vor jedem fachlichen Lesen. Übergibt erst danach die äußere Funktion an `attempt` und gibt dessen Ergebnis zurück. | `SPEC-382` Nr. 1 a) und b), `SPEC-388` Nr. 1 und Nr. 7 a) |

`CheckedPolicyView.kt` reicht bei einem Prüffall die eigene Paketsicht durch und setzt sonst die Mandantenhülle ein.
`decideFromActive` fängt `RejectedModelLoad` allein an `checkedActive` und reicht sie in `LoadRejected` an `attempt`.
Dort wirft `attempt` den ursprünglichen Ladefehler weiter. Ohne aktiven Stand folgt `DENY`, sonst
die Entscheidung von `evaluate` mit Stand. `attempt` misst die Dauer, meldet bei Überschreitung und sonstigen
Laufzeit-Ausnahmen der Sicht `POLICY_UNAVAILABLE`, bei `PolicyLimitExceeded` den Grenzcode. `ScopeViolation` und
`TransactionFailed` wirft es weiter (`SPEC-382` Nr. 1 b), `SPEC-385` Nr. 6).

**Abgrenzung E6:** Ersetzt der Lauf die ganze Budgetzeile durch den direkten Aufruf, entfällt eine synthetische Methode.
Die Klassenform zählt die Methoden und meldet das schon vor der Erweiterung. Darum ruft E6 dieselbe Lambda über
`val work = { decideFromActive(rows, request, scope) }` und `work()` unmittelbar auf. So entfällt allein die Zeitgrenze
bei gleicher Methodenzahl. Die Kontrolle mit entfallener Lambda bleibt als eigener Beleg erhalten.

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| DoD Auswahl | E1, dazu der Vergleich von `actual.tsv` vor und nach dem Eintrag |
| DoD Fachlich gelesen | Tabelle „Neue Zeilen“, Gegenlesung im Review |
| `SPEC-082`, Auswahllisten: Ein Eintrag muss an den gebauten Klassen treffen | E7 |
| [ADR-0149](../../adr/0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md), Fitness Function „Tatsächliche Struktur und Konsum“ | E1 bis E6 und E8, `make process-proof-check` |
| [ADR-0149](../../adr/0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md), Fitness Function, übrige Zeilen | Ausnahme: Der Slice ändert keinen Hauptcode; ihre Fälle bestehen und laufen in `make gates` |
| [ADR-0237](../../adr/0237-eintrag-der-auswahlliste-ohne-treffer.md), Fitness Function: gebaute Klassen je JDK | E7, `make process-proof-check` |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der Nutzer hat den Bau nach Angabe des Koordinators am 2026-12-25 unter zwei
Bedingungen freigegeben, beide sind erfüllt: Das [Planreview](../../../reviews/2026-12-25-slice-806-plan-review.md) ist
bestanden, seine Befunde sind eingearbeitet, und
[slice-804](../done/slice-804-gehaltene-koerper-ohne-treffer-in-process-proof-check-melden.md) liegt auf `main` in
`done/`.

Dazu ändert kein Slice in `in-progress/` die Datei `tools/repo/process-proof/soll.tsv` (Ort: die Pläne in
`in-progress/` und je Zweig `git diff --name-only main...<zweig>`). Neben
[slice-642](../open/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md),
[slice-771](../done/slice-771-herkunft-der-modultabellen-im-installationsstand-nachweisen.md) und
[slice-784](../done/slice-784-faeden-abschalten-und-mandantensperre-im-prozess-worker.md) läuft er nicht; ihre
Zweige oder Pläne ändern sie.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Der Eintrag zieht Zeilen anderer Körper nach, deren fachliche Prüfung über
  `TenantModelPolicy` hinausgeht.
- `in-progress` → `open` (blockiert): Das Lesen findet einen fachlichen Fehler im Körper; er wird zuerst behoben, sonst
  hielte die Sollform den Fehler fest.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die neue Sollform hält die Körper so fest, wie sie heute sind, auch einen übersehenen Fehler. — **Ausgang:** entfallen.
  Die Verifikation
  gleicht die vier Körper mit den fachlichen Festlegungen ab.
- Ein weiterer tragender Körper der Policy steht in keiner Liste. — **Ausgang:** weiter offen.
  Die Auswahl bindet die vier in §3 benannten Körper. Weitere Auslagerungen erfordern einen neuen Abgleich.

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
**2026-12-27** · [Review](../../../reviews/2026-12-27-slice-806.md) und
[Verifikation](../../../reviews/2026-12-27-slice-806-verifikation.md) bestätigen die vier neuen Körper.
Auf `a9fd3ff59` endete `make gates` im Zweig und auf `main` mit Exit 0. Beide JDKs prüfen 3 920 Formen.
Alle Stempel sind gültig. Die Änderung an Auswahl und Sollform fügt keine Testfälle hinzu und trifft
keinen E2E-Auslöser nach SPEC-542 Anm. 10 Nr. 7.

**Lerneintrag:** Bei E6 änderte das Entfernen der Lambda die Methodenanzahl. Der direkte Aufruf derselben
Lambda isolierte die fehlende Zeitgrenze. E7 zeigte nach Anpassung der Sollform allein den fehlenden
Auswahleintrag. Der Registerabgleich ergab keine neue Beobachtung.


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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert ein Werkzeug unter
`tools/repo/`.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-25, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/waechter-verliert-gegenstand-beim-umbau` (verkörpert;
hier fehlte der Eintrag von Anfang an) und `BEO-ALL/waechter-vor-dem-bestand` (daher laufen E2 bis E6 und E8 zuerst
ohne den Eintrag).

Alle berührten Sub-Areas GF.
