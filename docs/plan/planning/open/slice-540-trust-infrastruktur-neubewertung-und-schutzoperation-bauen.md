# Slice slice-540: Trust-Infrastruktur, Neubewertung und Schutzoperation bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-60](../../../../spec/lastenheft.md#lh-fa-60--generische-trust-infrastruktur) a) bis h), Happy,
Boundary, Negative · [LH-FA-61](../../../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) a)
bis k), Happy, Boundary, Negative, k) mit der Reichweite je Mandant und „Boundary (Reichweite)“ aus Lastenheft 0.107.0
und „Boundary (Reichweite eines Vertrauensankers)“ aus 0.107.1 ·
[LH-FA-23](../../../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e)
(Schutzoperation an der Mandantengrenze) ·
[LH-FA-57](../../../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) d) (Vertrauensstatus als
Sicherheitsereignis) · Folgeänderungen aus Lastenheft 0.104.0 und 0.105.1:
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) und
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) (Reihenfolgewechsel reaktivieren
keine Erlaubnis), [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) i) und j),
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
(Sperre externer Freigaben bei der Initialisierung),
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a),
[LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) g),
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a), f) und g) (Register, Ausnahme für
ausgestellte externe Entscheidungen, Schutzoperation),
[LH-QA-03](../../../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz),
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation),
[LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) a),
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) g)
(Audit-Integrität der Register) ·
[ADR-0052](../../adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md) ;
[ADR-0119](../../adr/0119-externe-zugriffsentscheidung-als-optionales-blf-modul.md)

**Berührte Spec-Stellen:** `SPEC-383` (Aktionen `decision.restore.release`, `decision.protect`, `security.source.*`,
`decision.pep.*`, `decision.measure.decide`) · `SPEC-348` Nr. 1 · `SPEC-382` Nr. 5 h) · `SPEC-647` Nr. 2 b) · `SPEC-362`
(Kategorien der
Vermerke) · `SPEC-428` Nr. 3 d) und f) ·
[`LH-FA-60.a`](../../../../spec/specification.md#lh-fa-60a--generische-trust-infrastruktur),
[`LH-FA-61.a`](../../../../spec/specification.md#lh-fa-61a--neubewertung-und-kontrollierte-durchsetzung), `SPEC-649`,
`SPEC-652` bis `SPEC-655`, `SPEC-657` bis `SPEC-660`, `SPEC-666` bis `SPEC-672` · `ARC-216` bis `ARC-221`.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — Schnitt nach Lieferwert,
nicht nach Schichten; jeder Slice ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin des
Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des Ausschlusses stehen in **eben diesem Abschnitt** des
Baseline-Regelwerks, zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Quellen, Signale und Entscheidungen stehen in Registern der Datenhaltung der Installation; Änderungen
relevanter Policies, Rechte und Signale invalidieren oder bewerten fortdauernde externe Entscheidungen neu, ohne dass
Duplikate, Reihenfolgewechsel, Neustart oder Restore eine ältere Erlaubnis reaktivieren; nach einem Restore mit
Restore-Angabe sind externe Freigaben bis zur Bestätigung gesperrt, und der Security Officer löst eine Schutzoperation
aus; die Festlegungen stehen in [ADR-0119](../../adr/0119-externe-zugriffsentscheidung-als-optionales-blf-modul.md) und
den berührten Spec-Stellen.

**Herkunft:** Lastenheft 0.104.0 und 0.105.1, angenommener Antrag [CR — Fachdomänenunabhängige dynamische
Policy-Entscheidungen](../../cr/CR-dynamische-blf-policy.md); zweiter Slice nach
[slice-539](slice-539-fachdomaenenunabhaengige-zugriffsentscheidung-mit-sicherheitsinformationen-und-auflagen.md).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `EnforcementPort` und `EnforcementPointNotifier` mit ihren Typen, der simulierte Enforcement Point und der Einstieg
  für
  `PEP-CT-01` bis `PEP-CT-07` —
  [slice-828](../in-progress/slice-828-entscheidungs-schnittstellen-und-vertragstests-fuer-enforcement-points.md).
  Hier laufen diese
  Fälle mit `blf-decision` an der Stelle der Gegenseite, dazu
  `PEP-CT-08`, `DEC-CT-12`, mit `EnforcementPointPort` `DEC-CT-14` und die Ergebnisse und Ausnahmen nach `SPEC-652`
  Nr. 5. Maßnahme, Sperre und verbleibende Exposition nach `SPEC-652` Nr. 6 und `SPEC-653` Nr. 5 e) und f) baut dieser
  Slice (Zellen VE-1 bis VE-8), ebenso den gesperrten Enforcement Point nach `SPEC-652` Nr. 5 d) und die `sequence`
  nach einer Erhöhung der Epoche nach `SPEC-652` Nr. 3 b) (Zellen SP-1 bis SP-7).
- Die generische Entscheidung, Sicherheitsinformationen und Auflagen —
  [slice-539](slice-539-fachdomaenenunabhaengige-zugriffsentscheidung-mit-sicherheitsinformationen-und-auflagen.md).
- Der Notfallentzug ([LH-FA-57](../../../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h))
  — [slice-538](slice-538-vertrauensanker-widerruf-und-notfallentzug-bauen.md); er steht neben der Schutzoperation, mit
  eigener Autorisierung.
- Kryptografische Vertrauensanker ([LH-FA-60](../../../../spec/lastenheft.md#lh-fa-60--generische-trust-infrastruktur)
  g)) — sie liegen allein in der Vertrauenskonfiguration aus
  [slice-538](slice-538-vertrauensanker-widerruf-und-notfallentzug-bauen.md).
- Konkrete EDR-, SIEM- oder PEP-Produkte
  ([LH-FA-60](../../../../spec/lastenheft.md#lh-fa-60--generische-trust-infrastruktur) f),
  [LH-FA-61](../../../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) g)) — Out-of-Scope;
  geprüft wird mit simulierten Quellen und Enforcement Points.
- Die Einschränkung, die eine verweigernde Neubewertung in der Provisionierung auslöst
  ([LH-FA-61](../../../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) d)) — die Fachdomäne
  bestimmt sie; für die IAM-Provisionierung gilt [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
  für die generische [slice-839](slice-839-auftraege-der-provisionierungsbibliothek-ausfuehren.md);
  Zielzugriff anderer Fachdomänen gibt es ab
  [slice-657](slice-657-zugangsdaten-je-zielbindung-zuordnen.md).

**Keine Mindestzahl.** Ein Slice mit *einem* echten Ausschluss ist besser als einer mit vier erfundenen; die vier
Klassen sind ein Suchraster, keine Ausfüll-Liste. Suchreihenfolge: Was übernimmt ein **Folge-Slice** (mit Kennung — und
die Kennung muss den Punkt auch annehmen)? Was bleibt als **Bestand** bewusst stehen (mit Begründung)? Was wäre ein
**anderer Vorgang**? Welche **Schicht** rührt der Slice nicht an?

Was hier steht, ist die Grenze, an der ein wachsender Slice sich messen lässt: Wer später etwas mitnimmt, das hier
ausgeschlossen war, hat den Plan **geändert**, nicht nur ergänzt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr
heißt: der Slice ist zu groß und gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

Die Festlegungen stehen vor diesem Slice:
[ADR-0119](../../adr/0119-externe-zugriffsentscheidung-als-optionales-blf-modul.md); Register und Datensätze
`SPEC-649`, `SPEC-652`, `SPEC-657` Nr. 3; Neubewertung `SPEC-653`; Enforcement Points `SPEC-652`; Schutzoperation
`SPEC-654` mit Aktionen in `SPEC-657` Nr. 1 bzw. `SPEC-383`, `SPEC-348` Nr. 1 und `SPEC-382` Nr. 5 h); Sperre externer
Freigaben, Epoche und Vermerke `SPEC-655` mit `SPEC-428` Nr. 3 d) und f), ohne die Darstellung des
Einschränkungsprotokolls; Fälle `SIG-CT`, `PEP-CT` (`SPEC-659`) und `DPOL-E2E` (`SPEC-660`); Sicht `ARC-216` bis
`ARC-221`.

- [ ] **Register und Neubewertung:** Quellen mit Schutz gegen Selbstfreigabe, Signale mit Replay-Schutz und ohne
      Verlängerung durch Empfang, Entscheidungsregister, Invalidierung und Neubewertung samt Reihenfolgewechsel und
      Duplikaten; `EnforcementPointPort`; Fälle zu den Kriterien von
      [LH-FA-60](../../../../spec/lastenheft.md#lh-fa-60--generische-trust-infrastruktur) und
      [LH-FA-61](../../../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) a) bis e), g) bis
      i).
- [ ] **Restore-Sperre und Schutzoperation:** Sperre externer Freigaben nach einem Restore mit Restore-Angabe, ihre
      Freigabe, Schutzoperation auch bei nicht auswertbarer Policy, Audit, Wirkung allein im Mandanten des Security
      Officers mit Abweisung einer Wirkung in einem anderen; Fälle zu
      [LH-FA-61](../../../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) f), j) und k),
      darunter „Boundary (Reichweite)“ und „Boundary (Reichweite eines Vertrauensankers)“, und der Fall der
      Mandantengrenze aus dem Bezug. Ein Fall mit dem Tag zu
      [LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) a) stellt eine Sicherung
      mit einer alten externen Entscheidung wieder her: Sie wird nicht reaktiviert, und bis zur Freigabe der Sperre
      entsteht keine neue Erlaubnis.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor dem ersten Code-Commit die Matrix und
      jeden Satz der zitierten Kriterien und der neuen Stellen der Spezifikation mit Fall, Probe mit Träger oder
      Ausnahme mit Grund.
- [ ] Mutationen auf committetem Stand in einer Wegwerfkopie: ältere Erlaubnis bei Reihenfolgewechsel übernommen,
      Empfang verlängert die Gültigkeit, Sperre nach dem Restore entfernt, Quelle erweitert ihre eigenen Grenzen,
      Schutzoperation über die Policy statt an ihr vorbei; je mit dem Fall, der rot wird, in §3.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5); `make
      spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main`
      in den Zweig.
- [ ] Signaturstand der Ports nachgezogen, wenn `blf-api` oder `open-iam-api` sich ändern
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)); `JAV-01` deckt jede neue
      Operation.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure jedes E2E-Target nacheinander auf
      dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8); die Festlegungen (`SPEC-646`
      bis `SPEC-660`) bekommen ein Spec-Review nach [MR-005](../../../../harness/conventions/MR-005-spec-review.md) vor
      dem Code; unabhängige Verifikation belegt die DoD.
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area? — diese Liste liefert die
**Pfad-Kandidaten** für §8, nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine Aussagen-Berührung steht
hier gar nicht.

Reihenfolge: erst das Spec-Review der Festlegungen, dann Matrix und Satztabelle hier, dann Code.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md`, `spec/architecture.md` | update | nur wenn der Bau eine Festlegung präzisiert, mit Historie-Zeile |
| `docs/plan/adr/` und ADR-Index | neu, falls nötig | Register und Restore-Sperre |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/` (Ports der Register, der Neubewertung und der Enforcement Points) | neu | öffentliche Verträge nach [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) |
| `tools/repo/ports/signaturstand.txt` | update | Textstand |
| Modul der dynamischen Policy aus [slice-539](slice-539-fachdomaenenunabhaengige-zugriffsentscheidung-mit-sicherheitsinformationen-und-auflagen.md) | update | Register, Neubewertung, Restore-Sperre, Schutzoperation |
| `blf/adapters/driven/blf-persistence-postgresql/` (neutrales Schema, DDL) | update | Register in der Datenhaltung; `blf_dp_state` führt auch die ausstehende Erhöhung der Epoche (`SPEC-655` Nr. 2 b)) |
| `blf/testing/blf-testing/` | update | Vertragsfälle, simulierte Quellen und PEP |
| Testdateien der berührten Module | neu / update | Kriterien in **Bezug** |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Quelle | autorisiert · gesperrt · kompromittiert · global ohne Mandantenbindung |
| Signal | neu · Duplikat · verspätet · widerrufen · nicht vergleichbar (Konflikt) |
| Externe Entscheidung | ausgestellt · eröffnet · fortdauernd · verlängert · abgelaufen · invalidiert · beendet |
| Ereignisfolge | in Ordnung · Reihenfolgewechsel · verloren · nach Neustart |
| Initialisierung | mit Restore-Angabe · ohne · erneut mit derselben; nach Abbruch vor der Erhöhung der Epoche mit und ohne Angabe |
| Mandant | aus der Sicherung · nach dem Restore angelegt |
| Auslöser der Schutzoperation | Security Officer · ohne Systemrolle · Policy nicht auswertbar |

**Bau-Zelle zur Epoche nach einem Restore** (`SPEC-655` Nr. 2 b), `SPEC-428` Nr. 3 d) und Nr. 6). Die übrigen Zellen
entstehen mit der Satztabelle nach §2.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Epoche je Restore einmal | `DPOL-E2E-018`, Restore mit Angabe und Abbruch | Abbruch nach `SPEC-428` Nr. 3 d) und vor f): Die Wiederholung erhöht die Epoche einmal, je ein Lauf mit und ohne Angabe. Im Lauf mit Angabe danach: Sperre freigegeben, frische Aussage, offener Zugriff, ein neu angelegter Mandant N mit offenem Zugriff. Erneute Initialisierung mit derselben Angabe: Epoche, Aussage und Zugriff bleiben, auch in N, wo allein die Sperre entsteht | Jede Initialisierung mit Angabe erhöht die Epoche; die Erhöhung wird erst in Nr. 3 f) festgehalten und geht mit dem Abbruch verloren; sie wird auch für N festgehalten |

**Bau-Zellen zur verifizierten Beendigung** (`SPEC-652` Nr. 2 bis 4 und Nr. 6, `SPEC-653` Nr. 4 und Nr. 5 e) und f)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| VE-1 Nachweis je Art | Zusatz nach `SPEC-653` Nr. 5 e) | Je `TERMINATE` und `RESTRICT`: `report(TERMINATION_VERIFIED)` setzt die Maßnahme nach `VERIFIED`, auch aus `QUARANTINED` und `DISMISSED`. `DURABLE`: Der Bericht ändert sie nicht, `MeasureAck.VERIFIED` aus `request` und aus `status` setzt sie nach `VERIFIED`, und der Zugriff bleibt in seinem Zustand | Bericht verifiziert auch `DURABLE`; `MeasureAck.ACCEPTED` genügt; `DISMISSED` bleibt |
| VE-2 Ende der Sperre | `SPEC-653` Nr. 5 c) und e) | Nach `TERMINATION_VERIFIED` mit `NONE` und mit `POSSIBLE` ist eine neue `PERMIT` für das Paar möglich. Besteht daneben eine offene `DURABLE`, bleibt `DECISION_MEASURE_PENDING` bis zu ihrem Nachweis | `POSSIBLE` sperrt weiter; der Bericht hebt die Sperre trotz offener `DURABLE` auf |
| VE-3 Nachweis vor der Neubewertung | `SPEC-653` Nr. 5 f) | Der Bericht kommt nach der Invalidierung und vor der Neubewertung, je Ergebnis: `DURABLE` entsteht und sperrt; `TERMINATE` und `RESTRICT` entstehen nicht; `PERMIT` lässt `TERMINATED_VERIFIED` stehen. Dasselbe, wenn vor der Neubewertung die Fristprüfung `TERMINATE` anfordert: keine zweite Maßnahme, `PERMIT` lässt `TERMINATION_REQUESTED` stehen | Neubewertung entfällt, `DURABLE` fehlt; Zugriff geht nach `EXTENDED` |
| VE-4 Verbleibende Exposition | `SPEC-652` Nr. 6 d) | `POSSIBLE`: Eintrag in `exposure` mit `residualExposure`. `NONE` genau `DECISION_CLOCK_SKEW` nach dem `POSSIBLE`: Eintrag bleibt; eine Millisekunde mehr: Eintrag entfällt. Noch späteres `POSSIBLE` öffnet ihn wieder; ein verspätet eintreffendes `POSSIBLE`, das um mehr als die Toleranz älter ist als `NONE`, ändert nichts, eines innerhalb der Toleranz öffnet ihn; `observedAt` in der Zukunft zählt als Eingang. Zustand, Maßnahme und Sperre bleiben | Vergleich ohne Toleranz; ≥ statt >; zuletzt eingetroffener Bericht gilt; `POSSIBLE` nach `NONE` ohne Wirkung; erneutes Öffnen setzt die Sperre |
| VE-5 Eskalation und Ablauf | `SPEC-652` Nr. 6 e), `SPEC-653` Nr. 4 | Genau nach der Frist einmal `DECISION_MEASURE_ESCALATED`, nach `NONE` und erneutem `POSSIBLE` nach einer neuen Frist ein zweites Mal. An `validUntil` bleibt ein Zugriff in `TERMINATION_REQUESTED` mit seiner Maßnahme `TERMINATE`; keine zweite Anforderung. Je eigener Lauf entsteht an `validUntil` `TERMINATE`, der Zugriff geht nach `TERMINATION_REQUESTED`, das Paar ist gesperrt, und ohne Nachweis wird nach der Frist eskaliert: `INVALIDATED` mit verifizierter `DURABLE`; `INVALIDATED` vor der Neubewertung; `EXPIRED` durch `report`; `EFFECT_UNKNOWN` mit allein `RESTRICT` | Eskalation je Lauf des Workers; Frist läuft über `NONE` hinweg weiter; Fristprüfung fordert erneut an; sie wählt allein `ISSUED` bis `EXTENDED`; `DURABLE` oder `RESTRICT` zählt als Maßnahme `TERMINATE` |
| VE-6 Übergänge nach `EXTENDED` | `SPEC-652` Nr. 2, `SPEC-653` Nr. 5 | Neubewertung eines eröffneten Zugriffs in `INVALIDATED` mit `PERMIT` und gleichen Auflagen: `EXTENDED`, `validUntil` nicht nach dem alten. `decide` mit `PERMIT` für denselben Zugriff führt aus `INVALIDATED` nicht nach `EXTENDED`, aus `EXTENDED` erneut dorthin mit höherer `sequence` | `decide` belebt den invalidierten Zugriff; Neubewertung verlängert |
| VE-7 Gemeldeter laufender Zugriff | `SPEC-652` Nr. 2 und Nr. 3 c) | `INVENTORY` zu einem unbekannten und zu einem nicht eröffneten Zugriff in `ISSUED`, `INVALIDATED` und `EXPIRED`, auch mit veralteter `sequence`: `TERMINATE` angefordert, Eintrag in `exposure`, Eskalation nach der Frist. Ist die Entscheidung geführt, ist das Paar bis zum Nachweis gesperrt; sonst ist `MeasureView.subject` leer, und kein Paar ist gesperrt. Zu `CLOSED` und `TERMINATED_VERIFIED`, je eigener Lauf: `observedAt` genau `DECISION_CLOCK_SKEW` nach dem des Endes: Zustand bleibt; eine Millisekunde mehr: `TERMINATION_REQUESTED`, neue Maßnahme neben der verifizierten, Paar gesperrt | Zugriff ohne `open` fehlt in der Exposition; veraltete `sequence` verwirft die Meldung; `INVENTORY` nach gemeldetem Ende ohne Wirkung; verifizierte `TERMINATE` zählt als Maßnahme für den wieder gemeldeten Zugriff; unbekannte Entscheidung bricht die Aufnahme ab |
| VE-8 Wirksame Einschränkung | `SPEC-652` Nr. 6 f), `SPEC-653` Nr. 5 e) | `RESTRICTION_VERIFIED` nach strengerer `PERMIT`: Maßnahme `VERIFIED`, Zugriff `EXTENDED`, Sperre des Paars endet, keine Eskalation. Nach `DENY`, nach `onFailure` und neben `TERMINATE`: Maßnahme, Zustand und Sperre bleiben | Bericht hebt die Sperre nach `DENY` auf; `RESTRICT` bleibt offen |

**Bau-Zellen zur Sperre eines Enforcement Points und zur Ordnung nach einem Restore** (`SPEC-652` Nr. 3 b) und Nr. 5 d),
`SPEC-653` Nr. 2 h) und Nr. 5, `SPEC-655` Nr. 4). Herleitung:
[LH-FA-61](../../../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) d), e), h), i) und k).
Die Sperre soll laufende Zugriffe beenden, ihr Ende muss nachweisbar sein, und eine ältere Nachricht hebt keine neuere
auf.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| SP-1 Sperre beendet | `BLOCK_PEP` bei eröffnetem Zugriff; das Modell ergibt weiter `PERMIT`; eigener Lauf: das Modell verlangt `DURABLE` | `TERMINATION_REQUESTED`, kein `EXTENDED`; im eigenen Lauf entsteht `DURABLE` daneben; die Mitteilung wird zugestellt | Neubewertung ohne Blick auf die Sperre; Mitteilungen an gesperrte unterbleiben |
| SP-2 Anlässe der Sperre | je eigener Lauf: `EnforcementPointPort.block`; `PEP_BLOCK` allein in der Ablage nach einem Restore ohne Angabe | alle Zugriffe und offenen Entscheidungen des Enforcement Points `INVALIDATED`, die eines anderen unverändert | Invalidierung allein bei der Schutzoperation |
| SP-3 Nachweis des gesperrten | nach SP-1 `status`, dann `report(TERMINATION_VERIFIED)`; eigene Läufe mit `EFFECT_UNKNOWN` und ohne Bericht | `TERMINATED_VERIFIED`, Maßnahme `VERIFIED`, neue `PERMIT` für das Paar über einen anderen Enforcement Point möglich; Ereignis `ENFORCEMENT_EVIDENCE` mit `pepBlocked = true`, vor der Sperre ohne die Angabe; in den eigenen Läufen bleibt das Paar gesperrt, mit Eskalation | `report` für `BLOCKED` abgewiesen; Angabe fehlt im Ereignis; `EFFECT_UNKNOWN` hebt die Sperre auf |
| SP-4 Keine Freigabe | gesperrt: `decide`, `fulfil`, `open`, je Art des Berichts außerhalb von `SPEC-652` Nr. 5 d) | je `ENFORCEMENT_POINT_UNKNOWN`, Zustand und `sequence` unverändert, auditiert | jeder Bericht zugelassen; `fulfil` nicht geprüft |
| SP-5 Bestand nach Restore | Enforcement Point laut Ablage gesperrt, Zugriff im Verlustfenster eröffnet, Restore mit Angabe | `requestInventory` erreicht ihn; der gemeldete Zugriff wird beendet | Abfrage allein für `ACTIVE` |
| SP-6 Ordnung nach Restore | Sicherung mit `sequence` 2; danach zweimal verlängert bis 4; Restore mit Angabe; Zustellung über `EnforcementPointNotifier` an einen Enforcement Point, der nach `PEP-CT-02` vergleicht; dazu ein Zugriff, den allein `INVENTORY` bekannt macht | `INVALIDATE` mit `sequence` mindestens `e` · 2^32, Zugriff beendet; ein Bericht auf Grundlage von 4 `REFUSED` mit `ENFORCEMENT_REPORT_STALE`; beim gemeldeten Zugriff dieselbe Untergrenze. `PEP-CT-02` erhält den Sprung hier durch die Erhöhung der Epoche auf 1 | `sequence` zählt ab der Sicherung weiter; Untergrenze allein beim nächsten `decide` |
| SP-7 Zahlenform | Übergang mit `e` = 1 und `e` = 2.097.151 | `sequence` im Audit-Ereignis unverändert lesbar, Prüfung der Kette ohne Befund | Untergrenze `e` · 2^40 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die [Welle](../wave-016-fachdomaenenunabhaengiges-blf.md) ist eröffnet,
[slice-539](slice-539-fachdomaenenunabhaengige-zugriffsentscheidung-mit-sicherheitsinformationen-und-auflagen.md) liegt
in `done/`, und [ADR-0119](../../adr/0119-externe-zugriffsentscheidung-als-optionales-blf-modul.md) steht auf
`Accepted`. Die [ADR-0121](../../adr/0121-einschraenkungsprotokoll-und-wiederanlaufsperre-nach-dem-restore.md)
steht ebenfalls auf `Accepted`. Die Sperre externer Freigaben hängt nach `SPEC-655` nicht an der Darstellung des
Einschränkungsprotokolls.

[slice-578](../done/slice-578-restore-angabe-bei-der-initialisierung-im-audit-erfassen.md) (Restore-Angabe) liegt
in `done/`.

Der eigenständige Harness-Träger
[slice-574](../done/slice-574-fehlerabbildung-an-driven-port-aufrufen-halten.md)
liegt ebenfalls in `done/` (erfüllt);
seine belegte, verkörperte Aufrufstellen-/Ausgangsregel gilt beim Plan-/Review-Abgleich dieses Slice.

[slice-828](../in-progress/slice-828-entscheidungs-schnittstellen-und-vertragstests-fuer-enforcement-points.md) liegt
in `done/`.

Die Closure von [wave-004-kern](../wave-004-kern.md) ist keine Bedingung. Kein Slice in `in-progress/` ändert eine
Hauptcode-Datei, die auch dieser Slice ändert.

[LH-FA-61](../../../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) e) sagt ausdrücklich,
dass ein Zugriff mit dem nachgewiesenen Ende beim Enforcement Point verifiziert beendet ist und verbleibende Exposition
beim Ziel neue Freigaben nicht sperrt. Erfüllt mit Lastenheft 0.139.0.

**Entschieden (Auftraggeber):** Der Nachweis eines gesperrten Enforcement Points hebt die Sperre für Subjekt und
Ressource auf, wie der eines aktiven; das Audit-Ereignis weist mit `pepBlocked` aus, dass er gesperrt war (`SPEC-652`
Nr. 5 d), `SPEC-653` Nr. 5 e), Zelle SP-3).

**Vor dem Start festzulegen:** `RevocationHandler` (`SPEC-646` Nr. 4) hat keine Vertragsfälle und steht deshalb noch
nicht in den Listen nach `SPEC-279` Nr. 1 und `SPEC-299` Nr. 6, obwohl jeder Driven Port dort mit Fällen zu führen ist.
Der Architect legt Fälle und `portId` fest.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Festlegung a) verlangt für die Register ein eigenes Schema mit
  Generator-Einheit; dann trägt ein eigener Slice die Persistenz der Register.
- `in-progress` → `open` (blockiert): Festlegung a) zur Mandantenbindung globaler Quellen braucht eine Zusage, die das
  Lastenheft nicht trägt; ein Antrag nach
  [MR-006](../../../../harness/conventions/MR-006-change-requests-im-repository.md) liegt unter `docs/plan/cr/` und ist
  nicht angenommen.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Closure- und Lerneintrag-Regeln — zwei
beobachtbare Kriterien **und** ein Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz verankert
Spec-Review, Code-Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Offene Risiken werden bei Closure aufgelöst —
**jedes** Risiko bekommt genau **einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang dasteht.

- Nachschau L2 des Annahme-Reviews: Eine abgewiesene Quelle von Sicherheitsinformationen nennt
  [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) nicht; bleibt das
  nach Festlegung a) eine Lücke im Lastenheft, geht sie als Antrag nach
  [MR-006](../../../../harness/conventions/MR-006-change-requests-im-repository.md) an den Verfasser.
- Ohne Zielwerte nach [LH-QA-43](../../../../spec/lastenheft.md#lh-qa-43--nachweis-der-dynamischen-policy) prüfen die
  Grenzfälle gegen dokumentierte bzw. konfigurierte Werte; ändert eine Änderung des Lastenhefts sie, ziehen die Fälle
  nach.

- `BEO-ALL/freigabeweg-an-der-ausnahme-vorbei` (ein Beleg): Die regulären Schutzoperations- und Trust-Fälle
  halten die tatsächliche Autorisierung und die normierten Ausnahme- und Fehlerausgänge.
- `BEO-ALL/schluessel-ohne-dimension-des-datenmodells` (zwei Belege): Die tatsächlich gespeicherten
  Vertrauens- und Quellenbindungen tragen die im Normvertrag geschuldeten Mandanten-, Quellen- und
  Versionsdimensionen, belegt durch die vorgesehenen Vertrags-/Persistenzfälle.
- `BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung`: Die geschuldeten Fehlerausgänge bei der regulären
  Quellen-/Schutzoperationsbindung werden an den wirklichen Vertragsgrenzen beobachtet.
  Der eigenständige Harness-Träger 574 schließt
  die übergreifende Beobachtung vor dem Start dieses Slice.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register (vorhandene
`BEO-<KUERZEL>/<slug>` **zitieren** statt neu formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das Feld `liegt in` steht **nur**, wenn mit
diesem Slice wirklich etwas verkörpert wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt diese Sektion die Zeile `Gegenstand:` mit
Kennung oder Grund und jedes Risiko aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer übernimmt).

Die Closure-Notiz entsteht aus den Lauf- und Review-Belegen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Sub-Area-Modus-Begründung — dort
die **zwei vorgelagerten Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und Slice-Typ) und die **vier
Pflichtkriterien** (Konventionen-Dichte · Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen in **jedem** Slice-Plan — sie hängen
weder am Modus noch am Slice-Typ. Bedingt ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)); der Slice berührt die
Spezifikation, `blf-api`, das Modul der dynamischen Policy, die Persistenz und `blf-testing`.

**Vorgelagert — offene Beobachtungen sichten:** Das [Register](../observations/README.md) ist beim Anlegen am 2026-12-17
gesichtet. Treffer: `BEO-ALL/freigabeweg-an-der-ausnahme-vorbei` — die Schutzoperation ist eine Ausnahme von der Frage
an die Policy; `BEO-ALL/flackernder-fall-unter-last` — Fälle mit Reihenfolgewechsel laufen mit gesteuerter Reihenfolge,
nicht mit Fäden und Wanduhr. Beim Start erneut zu sichten.

Alle berührten Sub-Areas GF.
