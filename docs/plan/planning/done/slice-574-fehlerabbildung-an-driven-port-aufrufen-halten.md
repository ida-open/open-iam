# Slice slice-574: Fehlerabbildung an Driven-Port-Aufrufen halten

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-019-pruefregeln-und-pruefwerkzeuge](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[LH-QA-14](../../../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler);
[Beobachtung](../observations/BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung/observation.md).

**Berührte Spec-Stellen:** `SPEC-082`, `SPEC-658`, `SPEC-677`, `SPEC-681` (bestehende Vertrags- und
Prüfgrundlagen, lesender Abgleich).

**Verantwortlich:** Claude (slice-574)

**Autor:** Codex (Planner). **Datum:** 2026-12-22.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die wiederholt beobachtete Lücke (Belege in §8) in der Zuordnung der vertraglich geschuldeten
Fehlerabbildung zu tatsächlichen Driven-Port-Aufrufstellen hat eine dauerhafte, im Rollenablauf verankerte
Review-Regel. Ein regulärer Plan und ein unabhängiges Review können anhand der konkreten Aufrufstellen, geltenden
Ausnahme-/Fehlerverträge und zugehörigen bereits geschuldeten Fallbelege feststellen, ob jede geänderte Aufrufgrenze
ihren vereinbarten Ausgang trägt. Die Lücke ist bei Closure durch die tatsächlich geschriebene Regel und einen konkret
nachvollziehbaren Anwendungsbeleg geschlossen. Der Träger räumt die vorgefundene übergreifende Beobachtung aus; er
startet keinen W16-Produktbau.

**Abgrenzung:**

- Bestehende fachliche Schutz-, Ausnahme-, Fehler- und Testverträge gelten weiter. Die Regel macht die tatsächliche
  Zuordnung im vorhandenen Plan-/Review-/Verifikationsweg prüfbar. Sie legt keine neue Portoperation, neue
  fachliche Abweisung, neue Schutzabnahme oder Gate-Schwelle fest.
- Produktcode, Produkt-Testfälle und die vollständigen regulären Abnahmeläufe liegen in den jeweils zuständigen
  Produkt-Slices. Dieser Harness-Slice liest zur Anwendung die tatsächlichen früheren Aufruf- und Fallbelege.
- Die bestehende geschlossene spezifische Nacharbeit in slice-531 und slice-550 wird als Beleg ausgewertet.
  Der Gegenstand dieses Slice ist die wiederkehrende, übergreifende Review-Lücke, nicht der erneute Bau dieser
  bereits geschlossenen Slices.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] **Verkörperte Review-Regel mit Anwendungsbeleg:** Das Implementer-Vorgehen und der Reviewer-Skill
      verankern die Aufrufstellen-/Ausgangszuordnung aus §3. Ein unabhängiger schriftlicher Abgleich an tatsächlich
      vorhandenen Aufrufstellen und vorhandenen regulären Fällen zeigt nachvollziehbar, dass die Zuordnung die
      konkrete wiederkehrende Beobachtung erfasst. Der Bericht benennt die tatsächlich geprüften Stellen und
      ihre vertraglichen Ausgänge. Die Regel bleibt innerhalb der bereits bindenden Fehler- und Nachweispflichten.
      Der Registereintrag trägt anschließend `verkörpert` mit tatsächlichen Zielorten, Herkunftsanker und Beleg.
- [x] `make gates` grün.
- [x] Unabhängiger Review und unabhängige Verifikation mit Berichten unter `docs/reviews/`.
- [x] `make stempel-check` nennt keine Integrations-/Generator-Einheit ohne gültigen Stempel; eine genannte
      Einheit wird nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a) regulär gefahren.
- [x] Die Dateiliste in §7 belegt die E2E-Auslöser nach `SPEC-542` Anm. 10 Nr. 7; bei einem Auslöser fährt die
      Closure die dort geschuldeten Läufe nach
      [ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register fortgeschrieben; bestehende Evidence-Belege bleiben erhalten.
- [x] Jedes Risiko aus §6 trägt einen Ausgang.
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register, auch für wellenlose Arbeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `.claude/commands/implement-slice.md` Schritt 18 | update | Bestehende Plan-/Nachweispflichten konkret auf die tatsächlichen geänderten Driven-Port-Aufrufgrenzen und geltenden normierten Ausnahme- und Fehlerausgänge bezogen. |
| `.harness/skills/reviewer.md` §Prüfungen im Plan- und Code-Review, Version 19 | update | Unabhängiger Abgleich der tatsächlichen Aufrufstellen und der vertraglich geschuldeten Ausgänge gegen die vorgesehenen regulären Fallträger. |
| `docs/reviews/` | neu | Unabhängige Prüfung und Verifikation der Regel und der tatsächlichen Anwendung, mit auflösbaren Belegen. |
| `docs/plan/planning/observations/BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung/state.md` | update | Tatsächlich verkörperter Ausgang mit Herkunfts-Anker erst bei bestätigter Closure. |
| Dieser Plan, ggf. betroffene Registerbelege | update | Closure und tatsächliche Anwendung. |

**Konkrete Regelwirkung:** Bei einem neuen oder geänderten Driven-Port-Aufruf, dessen Vertragsgrundlage eine
bestimmte Ausnahme- oder Fehlerfolge zusagt, ordnet §3 des betroffenen Slice die tatsächliche Aufrufstelle,
den geltenden Normsatz, dessen regulären Ausgang und den zugeordneten bereits geschuldeten Fallbeleg zu.
Bei mehreren betroffenen Aufrufen oder unterscheidbaren Ausnahmearten hält die Zuordnung die tatsächlich
verschiedenen vertraglichen Ausgänge vollständig. Das Review liest die Aufrufstellen und den regulären
Beleg gegen die geltende Zusage. Eine allgemeine Fehlerklasse oder eine Aussage über ausschließlich die
schon abgefangenen Fälle ersetzt den Abgleich nicht. Eine tatsächlich nicht geregelte fachliche Folge geht
an den Architect nach dem bestehenden Verfahren. Die geltenden Kriterien zur Prüfung von Fällen, zur
Nachweisform und zu Schutzgrenzen sind vollständig erhalten.

**Anwendungsbeleg:** Der unabhängige Lauf liest die vorhandenen, bereits geschlossenen Belege zu slice-531
und slice-550 und die tatsächlichen zugehörigen Aufruf-/Teststellen des heutigen Bestands. Er hält in seinem
Bericht die normierte Wirkung, die tatsächlichen betreffenden Aufrufe und vorhandenen regulären Beobachtungen
in einer vollständigen konkreten Zuordnung fest. Er prüft anhand der belegten früheren Abweichung, dass die
neue explizite Regel die fehlende Zuordnung erfasst, die im ursprünglichen Review erst später erkannt wurde.
Für die geplanten 539, 540, 541 und 660 benennt er die tatsächliche Anwendung des Regelwegs auf deren bestehende
fachliche Zulassungs-, Fehler- und Port-Verträge. Die Produktfälle bleiben ihren dortigen Lieferträgern
zugeordnet. Es entsteht kein eigener Sensor und keine neue Schwelle oder fachliche Fallverpflichtung.

### Messung vor der Änderung (Implementer, 2027-01-01)

**Bestand.** Das Register führt acht Belege (§8). Sie zeigen vier Formen derselben Lücke. Die Review-Regel nennt sie
als Zeichen (1) bis (4):

| Zeichen | Belege |
|---|---|
| (1) Aufruf oder Vorbereitung außerhalb des Fangs | slice-137 (`policyData.view`), slice-572 (Schlüsselermittlung) |
| (2) Art der Ausnahme nicht erfasst | slice-789 (`IOException`) |
| (3) Code oder Stand aus einem anderen Vertrag, oder Abbildung statt Weitergabe | slice-376, slice-531, slice-317 (SQL-Fehler als Ausfall der Pseudonymisierung) |
| (4) Fall oder Double zählt jede Ausnahme | slice-137 (`endsUnavailable`), slice-446, slice-562 |

slice-789 änderte allein den Fang, nicht den Aufruf. Die Regel nennt deshalb beides; das Ziel in §1 spricht von der
geänderten Aufrufgrenze.

**Abgrenzung zu bestehenden Regeln.** Schritt 18 verlangt schon, dass eine *Umsetzung* eines Ports ihre Zusagen hält
(seit wave-012-teststufen). Die neue Regel gilt dem *Aufrufer*. Die Regeln zu tragender Stelle, Prüffall und
Spec-Lücke bleiben unverändert; die Regel verweist für die Lücke auf Schritt 9.

**Gelesen wurden** `SPEC-041` i), `SPEC-236` Nr. 8, `SPEC-382` Nr. 1 b), `SPEC-388` Nr. 1 a) und d) und Nr. 7 e),
`SPEC-401` Nr. 3 e), `SPEC-441` Nr. 1 a), Nr. 2 a) und d), `SPEC-442` Nr. 1, `SPEC-646`, `SPEC-649`, `SPEC-654` und
`SPEC-674` Nr. 3. Die vier Stellen im Kopf bestehen weiter.

### Vorgeschlagene Aufrufstellen für den Abgleich

Die Auswahl deckt die Stellen aus slice-531 und slice-550 und je Zeichen mindestens eine weitere. Ausgang und Urteil
trägt der Bericht des Reviewers; er darf Stellen ergänzen.

| Nr. | Aufrufstelle heute | Norm | Vorhandener Fall | Grund der Auswahl |
|---|---|---|---|---|
| 1 | `RulePackageCatalog.Rejection.unless` und `modelCandidate`, Aufruf von `RecordStore` | `SPEC-041` e), h), i) | `FremderVertragInDerAktivierungTest`, `ModellKatalogTest` „ein Lesefehler beim Laden des Modellstands …“ | slice-531; `modelCandidate` fand erst die Messung im Slice, (3) |
| 2 | `ObjectTransactions.executePrepared`, Aufruf von `ObjectStore` | `SPEC-041` i), `SPEC-441` Nr. 2 a), `SPEC-442` Nr. 1 | `FremderVertragInDerObjektoperationTest` | slice-531, (3) |
| 3 | `RecalculationRunner.processJob` und `expireFailure`, Aufruf von `ObjectStoreReads` | `SPEC-004` d), e), h), j), `SPEC-041` i) | `RecalculationLoadAuditTest` „Ausnahme eines anderen Vertrags im Versuch …“ und „… in der Pruefung der letzten Lease …“ | slice-531, (3) |
| 4 | `RuleActivationWork.materialize` und `verifiedStand` | `SPEC-041` i), `SPEC-441` Nr. 2 a) | `RuleActivationWorkTest` „Ladeabweisung eines anderen Vertrags im Lauf …“ | slice-531, enger Fang, (1) und (3) |
| 5 | `ProcessCommandChecks.checkActiveModel` (früher in `ObjectProcessRelationCommands`) | `SPEC-386` Nr. 5, `SPEC-041` i) | `ObjectProcessRelationCommandsTest` „ohne gebundene Pruefung traegt allein das Laden des Modells den Stand“ | slice-531; die Stelle ist seither umgezogen |
| 6 | `ProcessKernel.step` mit `stepSource` | `SPEC-041` i), `SPEC-401` Nr. 3 e), `SPEC-005` Nr. 3 | `ProcessKernelLoadRejectionTest` | slice-550, die in slice-531 erst spät erkannte Stelle, (3) |
| 7 | `ProcessClaimPlanner.plan` und `verifyExpiredLease` | `SPEC-041` i), `SPEC-441` Nr. 2 a) | `ProcessKernelGrundlageTest` „eine Ausnahme eines anderen Vertrags in der Leseprobe der Uebernahme …“ | slice-550, (3) |
| 8 | `DefaultAuthorizationStep.authorize`, Aufruf von `PolicyDataSource.view` und `PolicyPort.decide` | `SPEC-382` Nr. 1 b), `SPEC-388` Nr. 7 e), `SPEC-441` Nr. 2 d) | `SecurityTest`, vier Fälle zu Ladeabweisung, geprüfter Ausnahme, Transaktion und Laufzeitfehler | slice-137 und slice-531; fünf Arten mit verschiedenem Ausgang, (1) bis (3); der rohe SQL-Fehler hat noch keinen Fall, Befund V-2 im [Review](../../../reviews/2027-01-01-slice-574-review.md) |
| 9 | `ModelRightsChangeGuard.open` und `check` | `SPEC-388` Nr. 1 a) und Nr. 7 e), `SPEC-441` Nr. 2 d) | `RightsChangeGuardTest` „Ausnahme beim Bilden der Sicht …“, `ChangeEvaluationGuardTest` „Ausnahme der Sicht oder eines Vertrags …“, `PendingValueRightsTest` | slice-376 und slice-789, (3); der rohe SQL-Fehler ist eine Art mit eigener Folge und hat noch keinen Fall, Befund V-1 im [Review](../../../reviews/2027-01-01-slice-574-review.md) |
| 10 | `RuleGraphCalculationPreview.preview` | `SPEC-388` Nr. 1 a), d) und Nr. 7 e), `SPEC-441` Nr. 2 d) | `PendingValueRightsTest` „bei einer IOException nennt die Abweisung …“ und „die Vorschau reicht Transaktionsfehler … weiter“ | slice-789, (2) und (3); der rohe SQL-Fehler ist eine Art mit eigener Folge und hat noch keinen Fall, Befund V-1 im [Review](../../../reviews/2027-01-01-slice-574-review.md) |
| 11 | `pseudonymOperation` über `JdbcVaultAccess.vaultQuery` | `SPEC-236` Nr. 8, `SPEC-441` Nr. 2 d) | `ProtectedValuesDurchstichTest` „ein Datenbankfehler im Tresor …“ (E2E), `PostgresPseudonymVaultIntegrationTest` | slice-317, (3) an der Grenze zum Adapter |
| 12 | `StandCauseOperationTest` „die erwartete Ausnahme am falschen Aufruf verletzt den Vertrag“ | `SPEC-087`, `SPEC-441` Nr. 2 a) | derselbe | slice-562, (4) am Testkit |

Für die geplanten Slices sind die Einstiege: 539 mit der Prüfung der Komposition (`SPEC-646` Nr. 3 a)) und den Quellen
(`SPEC-649` Nr. 5) gegen `SPEC-658`; 540 mit `SignalSource` und der Schutzoperation (`SPEC-649`, `SPEC-654`); 541 mit
`ProvisioningAuthority`, `ReleaseCheck` und dem Connector (`SPEC-674` Nr. 3, `SPEC-677` Nr. 2 und Nr. 4) gegen
`SPEC-681`;
660 mit den Umsetzungen von `iam` zu denselben Verträgen (`SPEC-674` Nr. 4).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die unabhängig geprüfte Planung ist freigegeben, die vorhandenen
Beobachtungs- und historischen Fallbelege stehen auf `main`; die konkrete Reservierung der beiden Guide-Dateien
ist bestätigt und der Operator hat den Start des Harness-Slice gesondert erlaubt. Die formale W16-Eröffnung
kann vor dem Start dieses Slice liegen. 539, 540, 541 und 660 setzen weiterhin W4-Closure und ihre bisherigen
Produktstarttrigger voraus und übernehmen die verkörperte Review-Regel nach der tatsächlichen 574-Closure.

**Rückführungen:**

- `in-progress` → `next`: Der geprüfte Entwurf enthält neben dem konkreten Regelgegenstand eine eigenständige
  fachliche Produktfestlegung, deren Umsetzung eigene Planung erfordert.
- `in-progress` → `open`: Die unabhängig gelesenen historischen Belege erlauben keine konkrete Zuordnung zur
  wiederkehrenden Beobachtung; der Planner und Reviewer bestimmen den tatsächlich tragenden Regelgegenstand.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die dauerhaft geschriebene Regel mit Herkunftsanker sowie der konkrete unabhängige Anwendungsbeleg liegen auf
`main`. Der Registerstand verweist auf den tatsächlichen Regelort und den verankerten Beleg. `make gates` ist grün,
§7 enthält den Lerneintrag und die vollständigen Nachweise.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine Formulierung kann nur die bereits bekannten konkreten Aufrufe wiederholen. Die Überprüfung hält die
  normierte Ausnahmeklasse und die tatsächliche Aufrufstellen-/Ausgangszuordnung auf allgemein anwendbarer
  Review-Ebene; die konkreten Beispiele verankern diese Zuordnung. — **Ausgang:** entfallen. Die Regel spricht von
  Aufrufstelle und Art der Ausnahme und nennt keine Klasse des Produkts. Der Abgleich wandte sie auf zwei Stellen
  außerhalb der Vorschlagsliste an (E1, E2) und fand mit ihr V-1 und V-2.
- Ein übergreifender Prüfsatz kann unbeabsichtigt fachliche neue Abnahmebedingungen vorgeben. Der gemeinsame
  Review-Abgleich gegen vorhandene Vertrags- und Harness-Regeln hält die bestehende Pflichtmenge. — **Ausgang:**
  entfallen. Die Regel sagt selbst, dass sie geschuldete Fälle zuordnet und keine neue Fallpflicht schafft; Review und
  Verifikation bestätigen es.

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

**2027-01-01** · Die Regel steht in beiden Guide-Dateien. Das [Review](../../../reviews/2027-01-01-slice-574-review.md)
hat sie an 14 Aufrufstellen angewandt; die
[Verifikation](../../../reviews/2027-01-01-slice-574-verifikation.md) bestätigt Regel und Abgleich. F-1 und F-2 des
Reviews sind behoben, N-1 stellt der Verifikationsbericht richtig, N-2 (Welle in der Roadmap) diese Closure.

**Lerneintrag — geschärfte Regel:** Eine Zusage zur Ausnahme eines Ports gilt je Aufrufstelle und je Art. Wer nur die
schon gefangenen Typen liest, übersieht die Art, die der Fang falsch abbildet.

- liegt in: `.claude/commands/implement-slice.md` Schritt 18 · seit slice-574
- liegt in: `.harness/skills/reviewer.md` `§Prüfungen im Plan- und Code-Review` · seit slice-574

**Beobachtung:** `BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung` steht auf „verkörpert“ und hat mit V-1 und V-2
einen weiteren [Beleg](../observations/BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung/evidence/slice-574.md).

**Folge-Slice:** V-1 und V-2, ein SQL-Fehler beim Lesen der Rechteprüfung als `POLICY_UNAVAILABLE`, behebt
[slice-825](../in-progress/slice-825-datenbankfehler-beim-lesen-der-rechtepruefung-weitergeben.md) (`wave-004-kern`).

**Läufe:** `make gates` auf `6116ac154` grün, `make stempel-check` Exit 0 ohne genannte Integrations- oder
Generator-Einheit (Verifikation). Danach ändern sich allein Dateien unter `docs/`; `make gates` läuft nach dem Übergang
nach `done/` noch einmal auf dem letzten Stand des Zweigs.

**E2E-Auslöser nach `SPEC-542` Anm. 10 Nr. 7:** keiner, kein Lauf geschuldet. Geändert sind:

- `.claude/commands/implement-slice.md` und `.harness/skills/reviewer.md`
- `docs/reviews/2027-01-01-slice-574-review.md` und `docs/reviews/2027-01-01-slice-574-verifikation.md`
- unter `docs/plan/planning/`: dieser Plan, slice-825, der Registereintrag mit `state.md` und `evidence/slice-574.md`,
  `wave-004-kern`, `wave-016-fachdomaenenunabhaengiges-blf`, die Roadmap sowie Verweise und Startbedingungen in
  slice-539, slice-540, slice-541 und slice-824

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
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)). Der Slice betrifft
Harness-Regeln des gemeinsamen Produkt- und Review-Ablaufs sowie deren Anwendung auf konkrete Port-Verträge.

**Vorgelagert — offene Beobachtungen sichten:** Die Eröffnungsprüfung von W16 am 2026-12-22 hat
`BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung` mit drei tatsächlichen Belegen (`slice-137`, `slice-376`,
`slice-531`) festgestellt. Dieser Slice übernimmt die übergreifende Regelbildung aufgrund des erreichten Triggers.
Die anderen bereits verkörperten allgemeinen Review- und Vertragsregeln gelten weiter.

Beim Start am 2027-01-01 erneut gesichtet: Der Eintrag führt acht Belege (`slice-137`, `slice-317`, `slice-376`,
`slice-446`, `slice-531`, `slice-562`, `slice-572`, `slice-789`) und den Stand „geplant“ mit diesem Slice als Träger.

Alle berührten Sub-Areas GF.
