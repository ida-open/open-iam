# Review-Report: Zielbild dynamische Policy, Provisionierungsbibliothek und Person im Bericht — 2026-12-17

**Review-Art:** Spec-Review nach [MR-005](../../harness/conventions/MR-005-spec-review.md) der neuen Festlegungen in
Spezifikation und Sicht, dazu Design-Review der zwei vorgeschlagenen ADRs und Plan-Review der Verweise in sechs Slices

**Gegenstand:** Zweig `zb-policy-prov`, Basis `2271acea1`, Commits `392819055` (Spezifikation), `c1bf1cfdf` (Sicht),
`2836bbd5f` (Neunummerierung), `beae9dada` (ADRs, Index, `SPEC-119` Nr. 3, `ARC-043`, Zeile in
[ADR-0077](../plan/adr/0077-hingenommene-offenlegung-ueber-fehlerkennung-possible-und-weitergabe.md)), `8a9382e09`
(Pläne slice-539, slice-540, slice-541, slice-542, slice-532, slice-533). Die Commits liegen bisher nur auf dem Zweig.

**Skill:** `.harness/skills/reviewer.md` @ Version 12
**Modell:** claude-opus-5-5 · **Datum:** 2026-12-17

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

**Eingangs-Kontext:**

- Lastenheft, wörtlich und mit allen Buchstaben und Kriterien gelesen:
  [LH-FA-58](../../spec/lastenheft.md#lh-fa-58--fachdomänenunabhängige-zugriffsentscheidung),
  [LH-FA-59](../../spec/lastenheft.md#lh-fa-59--vertrauenswürdige-sicherheitsinformationen-und-verpflichtende-auflagen),
  [LH-FA-60](../../spec/lastenheft.md#lh-fa-60--generische-trust-infrastruktur),
  [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung),
  [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung),
  [LH-QA-43](../../spec/lastenheft.md#lh-qa-43--nachweis-der-dynamischen-policy),
  [LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte); aus
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) Beschreibung und a) bis n); Glossar
  „Externe Entscheidung“
- Spezifikation: `git diff 2271acea1..zb-policy-prov -- spec/specification.md` ganz, dazu `SPEC-386` Nr. 1 bis 4,
  `SPEC-383` (Ressourcen von `principal.link.read` und `access.report.read`), `SPEC-428` Nr. 3 d) und f)
- Sicht: `git diff 2271acea1..zb-policy-prov -- spec/architecture.md` ganz, Mermaid-Kanten einzeln gegen die
  Spezifikation
- ADRs: [ADR-0119](../plan/adr/0119-externe-zugriffsentscheidung-als-optionales-blf-modul.md),
  [ADR-0120](../plan/adr/0120-provisionierung-als-optionale-blf-bibliothek.md) ganz;
  [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) Kopf und Entscheidung Nr. 1;
  [ADR-0077](../plan/adr/0077-hingenommene-offenlegung-ueber-fehlerkennung-possible-und-weitergabe.md) Kopf und Diff;
  [ADR-0052](../plan/adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md) Kopf und
  Re-Evaluierungs-Trigger
- Pläne: Diff von `8a9382e09`; slice-540 §1 und §4; slice-534 §1 (Folge-ADR zu
  [ADR-0052](../plan/adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md))
- Abgleich: `git diff 2271acea1 5ef13f637 -- spec/` (`main`) und `git diff 2271acea1 zb-nachweise -- spec/`
- `AGENTS.md` §3, `.harness/skills/reviewer.md` §Spec-Review

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Die Spezifikation nimmt externe Entscheidungen, ihre Invalidierung und die Durchsetzungsnachweise aus dem Audit: `SPEC-657` Nr. 2 führt als Arten Abweisungen, Änderungen von Quelle und Enforcement Point, Schutzoperation, Sperre, Maßnahmen-Entscheidung, Eskalation, verletzte Auflage und Epoche und sagt „Entscheidungen selbst stehen im Entscheidungssatz, nicht je im Audit“. [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e) sagt: „Ebenso sind externe Entscheidungen, ihre Invalidierung, Auflagen und Durchsetzungsnachweise auditiert (...); Datenschutz und Ausfallsemantik dieser Anforderung gelten auch dort.“ Der Entscheidungssatz ist kein Audit: Er steht ohne Kette und Prüfung nach a) und c), wird nach `DECISION_RECORD_RETENTION` entfernt statt nach der Frist nach b), und ohne Audit-Ereignis gilt n) nicht. Damit hat auch [LH-QA-43](../../spec/lastenheft.md#lh-qa-43--nachweis-der-dynamischen-policy) f) („Entscheidung und Wirkung korrelierbar“) keinen Träger im Audit. Die Lesart stützt sich allein auf [LH-FA-58](../../spec/lastenheft.md#lh-fa-58--fachdomänenunabhängige-zugriffsentscheidung) g) und verengt den Wortlaut von e). | [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) a), b), c), e), n); [LH-QA-43](../../spec/lastenheft.md#lh-qa-43--nachweis-der-dynamischen-policy) f) | `spec/specification.md` · „Entscheidungen selbst stehen im Entscheidungssatz, nicht je im Audit“ (`SPEC-657` Nr. 2) | nein — kein Gate liest die Spezifikation gegen das Lastenheft | Lesart verengt eine Audit-Zusage des Lastenhefts |
| F-2 | HIGH | Die Invalidierung nach einer Änderung von Objekt, Relation oder Attribut und nach einem Wechsel des Subjekts liegt zugleich „in der Transaktion des Anlasses und vor deren Commit“ und bei einem Verbraucher der Outbox nach dem Commit. `SPEC-653` Nr. 2 Satz 1 sagt das Erste, b) „Quelle ist die Outbox des Kerns (SPEC-026), gelesen von einem Verbraucher des Moduls“, d) ein Ereignis der Outbox (`GuardChanges`). die Verfeinerung von [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) in §1 der Spezifikation (Nr. 1), die Sicherheitsinvariante der Sicht („invalidiert sie vor ihrem Commit“) und der Ablauf in `ARC-218` sagen das Erste. Zwei Umsetzungen verhalten sich verschieden: Nach der zweiten gelingt `open` (`SPEC-652` Nr. 3 a)) eines ausgestellten Zugriffs zwischen dem Commit der Änderung und der Verarbeitung des Ereignisses; das bricht [LH-FA-60](../../spec/lastenheft.md#lh-fa-60--generische-trust-infrastruktur) h) („invalidieren ... sofort im autoritativen Stand“) und [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) h). Die erste verlangt einen Aufruf aus dem Schreibweg des Kerns in das optionale Modul, für den kein Port festgelegt ist. | [LH-FA-60](../../spec/lastenheft.md#lh-fa-60--generische-trust-infrastruktur) h), [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) a), h) | `spec/specification.md` · „je in der Transaktion des Anlasses und vor deren Commit im autoritativen Stand“ gegen „Quelle ist die Outbox des Kerns (SPEC-026), gelesen von einem Verbraucher des Moduls“ (`SPEC-653` Nr. 2); `spec/architecture.md` · „invalidiert sie vor ihrem Commit“ | nein | Zwei Stellen derselben Festlegung sagen verschiedene Zeitpunkte |
| F-3 | HIGH | Nach einem Restore gelten Aussagen aus dem Stand der Sicherung wieder. `SPEC-655` nennt [LH-FA-60](../../spec/lastenheft.md#lh-fa-60--generische-trust-infrastruktur) e) als ausgeführt, erhöht aber allein die Epoche der Entscheidungen; Aussagen in `blf_dp_signal` behalten Zustand und `validUntil`, und ein im Verlustfenster eingelieferter `revokes` steht nicht in der Ablage (Nr. 1 führt Epoche, Modellstand und Sperren von Quelle, Anker und Enforcement Point). Nach der Freigabe (Nr. 3 b)) begründet eine im Verlustfenster widerrufene Aussage wieder eine Erlaubnis bis zu ihrem `validUntil`. [LH-FA-60](../../spec/lastenheft.md#lh-fa-60--generische-trust-infrastruktur) e) sagt „Nach Neustart oder Restore werden alte Aussagen nicht allein aufgrund lokaler Speicherung erneut vertrauenswürdig“, „Negative“ „wiederhergestellte widerrufene Evidenz führen zu keiner Freigabe“. `DPOL-E2E-017` und `DPOL-E2E-018` prüfen Sperre und Epoche, kein Fall die Aussagen nach dem Restore. | [LH-FA-60](../../spec/lastenheft.md#lh-fa-60--generische-trust-infrastruktur) e), „Negative“ | `spec/specification.md` · „Nach der Freigabe entscheidet der Mandant nach dem dann wirksamen Stand, und die Epoche bleibt erhöht.“ (`SPEC-655` Nr. 3 b)) | nein | Restore-fester Zustand unvollständig aufgezählt |
| F-4 | HIGH | Die Abweisung einer Änderung eines sicherheitsrelevanten Attributs zu eigenen Gunsten fehlt für die externe Entscheidung. [LH-FA-58](../../spec/lastenheft.md#lh-fa-58--fachdomänenunabhängige-zugriffsentscheidung) „Negative“: „Principal ändert ein sicherheitsrelevantes Attribut, eine Quelle oder eine Zuordnung zu eigenen Gunsten; die Änderung“ wird abgewiesen und auditiert. Die Spezifikation deckt Quelle (`SPEC-649`), Zuordnung und Stellvertretung (`SPEC-648` Nr. 1 e)), nicht die Attribute und Beziehungen, die `decisionModel` liest: Die Prüfung auf Vorteile (`SPEC-386`) liest allein das aktive Berechtigungsmodell und gehört zu `blf-policy`; ohne `blf-policy` ist nichts geschützt, mit ihr nur, was zufällig auch dort rechterelevant ist. Auch wann ein Principal und ein Subjekt eines anwendungseigenen Typs dieselbe Person sind, ist offen. `DPOL-E2E-004` prüft „eigene Quelle bzw. Zuordnung“, kein Attribut. | [LH-FA-58](../../spec/lastenheft.md#lh-fa-58--fachdomänenunabhängige-zugriffsentscheidung) e), „Negative“ | `spec/specification.md` · „Principal ändert eigene Quelle bzw. Zuordnung“ (`DPOL-E2E-004`); „Rechterelevant sind, aus dem aktiven Modell eines Mandanten ablesbar“ (`SPEC-386` Nr. 1) | nein | Zusage ohne Mechanismus und ohne Fall |
| F-5 | HIGH | Die Sperre eines Vertrauensankers durch die Schutzoperation wirkt nirgends. `BLOCK_TRUST_ANCHOR` setzt `TrustBlockView.blocked`; `SPEC-646` Nr. 3 c) sagt: „wo sie das tut, legt der Abschnitt der Vertrauensanker fest.“ Weder dieser Zweig noch `zb-nachweise` noch `main` führt eine Stelle der Nachweisprüfung, die `TrustBlockView` liest. [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) „Boundary (Reichweite eines Vertrauensankers)“ verlangt, dass ein Nachweis mit dem Anker in A nicht mehr angenommen wird; nach der Spezifikation gilt die Schutzoperation als ausgeführt und auditiert und wirkt nicht. Das Orakel von `DPOL-E2E-019` prüft „allein in A“ und „in B unverändert“, nicht die Abweisung des Nachweises in A. | [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) k), „Boundary (Reichweite eines Vertrauensankers)“; [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) | `spec/specification.md` · „wo sie das tut, legt der Abschnitt der Vertrauensanker fest“ (`SPEC-646` Nr. 3 c)) | nein | Verweis auf eine Stelle, die es nicht gibt |
| F-6 | HIGH | Klasse „Vertrag genannt, Signatur offen“; die Bau-Slices müssten raten. slice-539: `DecisionEvaluator.evaluate(input: EvaluationInput): EvaluationResult` ohne Felder beider Typen; `SPEC-648` Nr. 6 nennt als Schritte vor der eigenen Umsetzung „die Bindung nach SPEC-647 Nr. 2 a) bis c) und die Guards“ und „ersetzt deshalb allein Nr. 3 e) bis g)“ – ob Stellvertretung (Nr. 2 d)), Sperre, Rückfall und Modell (Nr. 3 a) bis c)) bei eigener Umsetzung laufen, bleibt zweideutig, und `DEC-CT-03`, `DEC-CT-05`, `DEC-CT-11` prüfen Schritte, die nach Nr. 6 nicht zum Vertrag gehören; `DecisionView`, `DecisionExplanation`; Ort des Typs `decision_delegation` („Typmodul von `blf-decision`“, ohne Zeile in der Modulmatrix). slice-540: lesende Operationen von `DecisionAdminPort`; Parameter von `approve` und `reject` an `SecuritySourcePort` und von `register`, `change`, `block`, `approve` an `EnforcementPointPort`; `EnforcementNotice`, `MeasureRequest`, `SignalQuery`, `SignalBatch`; Ereignistyp und Form von `GuardChanges`. slice-541: `OrderStore { load(tenantId, orderId), claim(...), compareAndSet(...), ... }` mit Auslassungen; `DesiredStateRecorder.record` ohne Typen; `DriftHandler.decide(...)`; `OrderDecisionAuthority` und `ProvisioningRestorePort` ohne Vertrag; der Schnitt zur Fachdomäne `iam` (F-7). Verlangt ist die vollständige Abdeckung der Klasse in 18a und 18b: jeder dort genannte Port, Vertrag und Datentyp mit Operationen und Feldern, nicht allein die aufgezählten Stellen. | Auftrag „Vollständigkeit als Zielbild“; `.harness/skills/reviewer.md` §Spec-Review | `spec/specification.md` · „`OrderStore        { load(tenantId, orderId), claim(...), compareAndSet(order, leaseVersion, next): Boolean, ... }`“ (`SPEC-674` Nr. 3); „eine eigene Umsetzung ersetzt deshalb allein Nr. 3 e) bis g)“ (`SPEC-648` Nr. 6) | ja, erst mit Code — `make port-signaturen-check` hält dann den Stand, nicht das Zielbild | Vertrag genannt, Signatur offen |
| F-7 | HIGH | Die Prüfung überlappender Bindungen deckt die Fachdomäne `iam` nicht sicher. `SPEC-675` Nr. 3 prüft bei der Freigabe einer `TargetBinding` gegen alle Bindungen der Installation; die Fachdomäne `iam` führt Ziele und Aufträge nach `SPEC-674` Nr. 3 a) und Nr. 4 in eigenen Datensätzen, und keine Stelle sagt, dass ein IAM-Ziel als `TargetBinding` in `blf_prov_binding` steht. Bindet eine weitere Fachdomäne dasselbe Ziel wie ein IAM-Ziel, findet die Prüfung nichts; das bricht [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c) und „Negative (überlappende Bindungen)“ „auch bei unterschiedlichen Mandanten oder Fachdomänen“. Kein `PRV-CT` läuft gegen eine Bindung der Fachdomäne `iam`. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c), „Negative (überlappende Bindungen)“ | `spec/specification.md` · „`open-iam-provisioning` setzt ihn über seine Datensätze nach SPEC-451 um“ (`SPEC-674` Nr. 3 a)) | nein | Schnitt zwischen Bibliothek und IAM-Fachdomäne offen |
| F-8 | MEDIUM | Zwei Lesarten der Ersatzgrenze: `SPEC-651` Nr. 2 „Lässt sich eine dieser Grenzen nicht bestimmen ..., gilt `issuedAt` + `DECISION_MIN_VALIDITY`“ lässt offen, ob der Wert allein die nicht bestimmbare Grenze im Minimum ersetzt oder das ganze Minimum. Nach der zweiten Lesart gilt eine Entscheidung länger als eine verwendete Aussage; das bräche [LH-FA-59](../../spec/lastenheft.md#lh-fa-59--vertrauenswürdige-sicherheitsinformationen-und-verpflichtende-auflagen) d). `DEC-CT-09` („Minimum minus Uhrabweichung; `DECISION_MIN_VALIDITY`“) entscheidet die Frage nicht. | [LH-FA-59](../../spec/lastenheft.md#lh-fa-59--vertrauenswürdige-sicherheitsinformationen-und-verpflichtende-auflagen) d) | `spec/specification.md` · „gilt `issuedAt` + `DECISION_MIN_VALIDITY`“ (`SPEC-651` Nr. 2) | nein | Ersatzwert ohne Reichweite |
| F-9 | MEDIUM | Die Restore-Sperre der Bibliothek hält mehr zurück, als das Lastenheft zusagt: `SPEC-677` Nr. 1 nennt „erweiternde (alle übrigen)“ Operationen, also jedes `UPDATE` eines Felds, das weder Berechtigung noch Zugang trägt, und `SPEC-680` Nr. 2 hält jeden erweiternden Auftrag. [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) j): „Gesperrt sind allein Änderungen, die eine Berechtigung oder einen Zugang herstellen oder erweitern“. Keine Schutzwirkung fällt aus; die Fachdomäne kann ein Feld nicht als ohne Zugangswirkung deklarieren. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) j) | `spec/specification.md` · „erweiternde (alle übrigen)“ (`SPEC-677` Nr. 1) | nein | Konservative Menge weiter als der Wortlaut |
| F-10 | MEDIUM | Tragende Stellen ohne Fall: die Freigabe eines Enforcement Points durch eine andere Person (`SPEC-652` Nr. 1, weder `PEP-CT` noch `DPOL-E2E`); die Abweisung einer Stellvertretung zu eigenen Gunsten (`SPEC-648` Nr. 1 e); `DEC-CT-03` prüft die Verwendung, nicht das Anlegen); die Unabhängigkeit der Auflagen von der Reihenfolge der Regeln ([LH-FA-59](../../spec/lastenheft.md#lh-fa-59--vertrauenswürdige-sicherheitsinformationen-und-verpflichtende-auflagen) e) „deterministisch“); die Ausführung des einschränkenden vor dem erweiternden Auftrag (`SPEC-677` Nr. 1). Unter dem Bruch jeder dieser Stellen wird kein genannter Fall rot. | `.harness/skills/reviewer.md` §Spec-Review („Zusage ohne Prüfform“) | `spec/specification.md` · „`approve` (`decision.pep.approve`, entscheidende Handlung, andere Person)“ (`SPEC-652` Nr. 1) | nein | Tragende Stelle ohne Fall |
| F-11 | MEDIUM | Der Kapitelkopf von 18a trägt einen Vorgang statt des Zielbilds: „Eine Lesart dieses Kapitels ist als „Lesart der Spezifikation“ gekennzeichnet und dem Operator vorgelegt.“ Ob der Operator eine Lesart annimmt, ist kein Gehalt der Festlegung; nach der Annahme wird der Satz falsch. | `.harness/skills/reviewer.md` §Spec-Review | `spec/specification.md` · „gekennzeichnet und dem Operator vorgelegt“ | nein | Vorgang im Spec-Text |
| F-12 | MEDIUM | Inhaltlicher Zusammenführungskonflikt mit `zb-nachweise`, keine doppelte Nummer: Beide Zweige schreiben `SPEC-382` Nr. 5 h) und die Zeile der Notfallentzüge und Schutzoperation in der Tabelle von `SPEC-348` Nr. 1 um. `zb-nachweise` legt den Notfallentzug fest und führt die Schutzoperation als „noch nicht festgelegt“, dieser Zweig umgekehrt. Eine Auflösung zugunsten einer Seite stellt eine Festlegung wieder auf „noch nicht festgelegt“. | Auftrag Prüffrage 6 | `spec/specification.md` · „Ausführung und Grenze der Schutzoperation auf den Mandanten des Aufrufs stehen in SPEC-654“ (`SPEC-382` Nr. 5 h)) | ja — der Merge meldet den Textkonflikt, nicht den Inhalt | Paralleler Zweig ändert dieselbe Zeile |
| F-13 | LOW | `SPEC-646` Nr. 4 ordnet die Adapter der Driven Ports den Grenzen „`TB-120` bzw. `TB-121`“ zu; der Adapter von `EnforcementPointNotifier` liegt nach `SPEC-112` an `TB-122`, und für `RevocationHandler` nennt `SPEC-112` keine Grenze. | Maintainability | `spec/specification.md` · „Jeder Adapter ist Teil der Vertrauensgrenze `TB-120` bzw. `TB-121`“ | nein | Kennung im Querverweis passt nicht zur Tabelle |
| F-14 | LOW | Zwei Kanten der Komponentensicht sagen mehr als die Spezifikation: Die Kante `RevocationHandler` von `DEC` nach `PRV` setzt die IAM-Provisionierung als Umsetzung, `SPEC-646` Nr. 4 sagt „etwa über die Provisionierung“; die Kante „setzt um“ von `PLB` nach `PLP` lässt `blf-provisioning` das Port-Modul umsetzen, nach `SPEC-674` hängt es davon ab und setzt allein `OrderStore` für Fachdomänen ohne eigenen Speicher um. | Auftrag Prüffrage 4 | `spec/architecture.md` · Kanten `DEC` nach `PRV` („RevocationHandler“) und `PLB` nach `PLP` („setzt um“) | nein | Diagrammkante ohne Festlegung |
| F-15 | LOW | `SPEC-679` Nr. 1 führt einen zweiten Port `InventoryPort` in `blf-provisioning-api`; `open-iam-api` führt schon einen `InventoryPort` (`SPEC-366`), und `open-iam-provisioning` hängt von beiden Modulen ab. | Maintainability | `spec/specification.md` · „`InventoryPort.run(context, commandId, bindingId)`“ (`SPEC-679` Nr. 1) | nein | Gleicher Port-Name in zwei Port-Modulen |
| F-16 | LOW | [ADR-0119](../plan/adr/0119-externe-zugriffsentscheidung-als-optionales-blf-modul.md) legt fünf neue Kategorien in die Ablage nach [ADR-0052](../plan/adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md) und nennt diese ADR weder in `Bezug:` noch im Kontext; deren Re-Evaluierungs-Trigger (weiterer Zustand, der einen Restore überstehen muss) trifft genau diesen Zustand. | `v7.0.0` · `regelwerk/modul-04-adrs.md` §Kernidee (Modul 4) | `docs/plan/adr/0119-externe-zugriffsentscheidung-als-optionales-blf-modul.md` · Kopf `Bezug:` ohne die Ablage | nein | Eingetretener Trigger einer Rahmen-ADR nicht genannt |
| F-17 | INFO | Lesarten, die die nächstliegenden sind und den Wortlaut weder verengen noch erweitern: `ACCESS_DENIED` als „eindeutige Zugriffsverweigerungs-Fehlerkennung“ der Schutzoperation in einem fremden Mandanten; kein signiertes Token, Bindung serverseitig über `bindingDigest` (der Prüfwert ist kein Geheimnis, der Schutz liegt im Vergleich mit `blf_dp_decision`); Sperre externer Freigaben je bei der Initialisierung bestehendem Mandanten; eine Bindung je Mandant für eine Quelle mehrerer Mandanten; `byOffer` allein mit `personId`; die Person im Bericht abweichend von `PrincipalIdentity` (folgt dem Wortlaut von [LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) e)); die Stellvertretung als Modellobjekt (Lücken siehe F-6); der eigene `DecisionEvaluator` als Lesart (Zweideutigkeit siehe F-6). Die Reichweite der Schutzoperation nach Lastenheft 0.107.0 ist bis auf F-5 ausgeführt. | Auftrag Prüffrage 1 | `spec/specification.md` · `SPEC-654` Nr. 2 b), `SPEC-647` Nr. 4, `SPEC-655` Nr. 3 d), `SPEC-649` Nr. 1 a), `SPEC-313` Nr. 8 | nein | — |
| F-18 | INFO | [ADR-0120](../plan/adr/0120-provisionierung-als-optionale-blf-bibliothek.md) löst [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) allein im Satz zum Ort der Zustandsmaschine ab; die Form hat Vorgänger im Bestand, [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) ist im Diff unberührt, der Index nennt „Supersedes teils“; AGENTS.md §3.5 gewahrt. `beae9dada` ändert [ADR-0077](../plan/adr/0077-hingenommene-offenlegung-ueber-fehlerkennung-possible-und-weitergabe.md) mit Status `Proposed`; zulässig. Beide neuen ADRs führen mindestens vier Alternativen mit Trade-off, Re-Evaluierungs-Trigger und Fitness Function. | AGENTS.md §3.5 | `docs/plan/adr/0077-hingenommene-offenlegung-ueber-fehlerkennung-possible-und-weitergabe.md` · „**Status:** Proposed“ | nein | — |
| F-19 | INFO | slice-540 startet ohne die Folge-ADR zu [ADR-0052](../plan/adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md): tragfähig. Die Sperre externer Freigaben entsteht nach `SPEC-655` Nr. 3 in `SPEC-428` Nr. 3 d), Epoche und Vermerke in f), ohne Bezug auf das Einschränkungsprotokoll; dessen offene Stellung betrifft slice-534. F-3 und F-16 bleiben davon unberührt. | Auftrag Prüffrage 5 | `docs/plan/planning/open/slice-540-trust-infrastruktur-neubewertung-und-schutzoperation-bauen.md` · „Die Sperre externer Freigaben hängt nach `SPEC-655` nicht an der Darstellung des Einschränkungsprotokolls.“ | nein | — |

## Antworten auf die Prüffragen

1. **Treue zum Lastenheft:** Die Lesarten sind bis auf das Audit die nächstliegenden (F-17). Die Lesart zum Audit
   verengt [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e) (F-1). Die Reichweite
   nach 0.107.0 ist bis auf den Vertrauensanker ausgeführt (F-5). Außerhalb der Lesarten: F-3, F-4, F-8, F-9.
2. **Vollständigkeit als Zielbild:** nein für slice-539, slice-540 und slice-541 (F-2, F-6, F-7). Fehlerkennungen und
   Defaults sind vollständig; die Werte, die auf die Messungen nach
   [LH-QA-43](../../spec/lastenheft.md#lh-qa-43--nachweis-der-dynamischen-policy) warten, sind als technische Defaults
   gekennzeichnet. slice-532 und slice-533 haben alles, was sie brauchen.
3. **Prüfform:** `THR-201` bis `THR-208` haben ihre `SEC`-Fälle, die Kriterien von
   [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) ihre `PRV-CT`, die neuen
   Kriterien von [LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) e) ihre `GOV-E2E`. Ohne Fall:
   F-3, F-4, F-5 und die Stellen aus F-10.
4. **Decken-Regel und Sicht:** Spezifikation und Sicht nennen keine ADR, keinen Slice, keine Welle und keinen Antrag;
   der Vorbehalt eines Change Request nach
   [LH-QA-43](../../spec/lastenheft.md#lh-qa-43--nachweis-der-dynamischen-policy) nennt kein Artefakt. Die Sicht ist
   meilensteinfrei. Die Kanten passen bis auf F-14 und die Invariante aus F-2. ADRs: F-16, F-18.
5. **slice-540:** F-19.
6. **Konflikte:** keine doppelte Nummer. `main` führt neu `SPEC-546`, `zb-nachweise` `SPEC-547` bis `SPEC-573`,
   `ARC-115` bis `ARC-119`, `THR-101` bis `THR-107`, `SEC-121` bis `SEC-128`, `TB-20`, `TB-21`, `DF-31` bis `DF-33`;
   dieser Zweig `SPEC-646` bis `SPEC-682`, `ARC-215` bis `ARC-223`, `THR-201` bis `THR-208`, `SEC-221` bis `SEC-228`,
   `TB-120` bis `TB-123`, `DF-131` bis `DF-135`, `A-121` bis `A-123`, `ARCH-NEG-36` bis `ARCH-NEG-39`, `GOV-E2E-057`
   bis `GOV-E2E-061`. Die Änderungen auf `main` an `SPEC-224`, `SPEC-227`, `SPEC-346`, `SPEC-348`, `SPEC-202` und
   `THR-025` widersprechen den neuen Festlegungen nicht; Textkonflikte in der Tabelle von `SPEC-348` Nr. 1 sind zu
   erwarten. Inhaltlicher Konflikt mit `zb-nachweise`: F-12, dazu F-5.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `spec/specification.md` §1, Verfeinerungen von [LH-FA-58](../../spec/lastenheft.md#lh-fa-58--fachdomänenunabhängige-zugriffsentscheidung) bis [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) | geprüft, Befund F-2 |
| `spec/specification.md` `SPEC-646` bis `SPEC-660` | geprüft, Befunde F-1 bis F-6, F-8, F-10, F-11, F-13 |
| `spec/specification.md` Fehlercodes und Defaults in 18a und 18b | geprüft, ohne Befund |
| `spec/specification.md` `SPEC-674` bis `SPEC-682` | geprüft, Befunde F-6, F-7, F-9, F-10, F-15 |
| `spec/specification.md` `SPEC-313` Nr. 8, `SPEC-349`, `GOV-E2E-057` bis `GOV-E2E-061`, `THR-035` | geprüft, ohne Befund |
| `spec/specification.md` Rückverfolgbarkeit, Modulmatrix, `SPEC-112` (Assets, Grenzen, Flüsse, Bedrohungen) | geprüft, Befund F-13 |
| `spec/specification.md` Historie-Zeile | geprüft, ohne Befund |
| `spec/architecture.md` `ARC-005`, `ARC-043`, `ARC-215` bis `ARC-223`, Abläufe, Datenflüsse, Invarianten | geprüft, Befunde F-2, F-14 |
| Decken-Regel beider Straten (Suche nach ADR, Slice, Welle, Antrag, Commit) | geprüft, ohne Befund |
| `docs/plan/adr/` 0119, 0120, Index, Zeile in 0077 | geprüft, Befunde F-16, F-18 |
| `docs/plan/planning/open/` slice-532, slice-533, slice-539 bis slice-542 (Diff) | geprüft, Befund F-19 |
| Nummernräume gegen `main` und `zb-nachweise` | geprüft, Befund F-12 |

Nicht geprüft: die Spezifikation außerhalb der geänderten und der im Eingangs-Kontext genannten Stellen; weitere
offene Zweige; die Pläne über ihre Verweise hinaus.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 7 |
| MEDIUM | 5 |
| LOW | 4 |
| INFO | 3 |

**Finding-Klassen dieses Laufs:** Lesart verengt eine Audit-Zusage des Lastenhefts · Zwei Stellen derselben
Festlegung sagen verschiedene Zeitpunkte · Restore-fester Zustand unvollständig aufgezählt · Zusage ohne Mechanismus
und ohne Fall · Verweis auf eine Stelle, die es nicht gibt · Vertrag genannt, Signatur offen · Schnitt zwischen
Bibliothek und IAM-Fachdomäne offen · Ersatzwert ohne Reichweite · Konservative Menge weiter als der Wortlaut ·
Tragende Stelle ohne Fall · Vorgang im Spec-Text · Paralleler Zweig ändert dieselbe Zeile · Kennung im Querverweis
passt nicht zur Tabelle · Diagrammkante ohne Festlegung · Gleicher Port-Name in zwei Port-Modulen · Eingetretener
Trigger einer Rahmen-ADR nicht genannt

## Verdikt

**Merge-blockierend:** ja. F-1 widerspricht dem Lastenheft; F-2 bis F-5 lassen eine Schutzwirkung still ausfallen oder
sagen sie ohne Mechanismus und Prüfform zu; F-6 und F-7 sind Lücken, bei denen slice-539, slice-540 und slice-541
raten müssten. Für F-6 ist die Klasse abzudecken, nicht die einzelne Stelle. Soll die Lesart aus F-1 bleiben, braucht
sie einen Antrag nach [MR-006](../../harness/conventions/MR-006-change-requests-im-repository.md), keine Lesart.
MEDIUM, LOW und INFO blockieren nicht; sie gehen an den Verfasser oder einen Folge-Slice. slice-532 und slice-533 sind
von den blockierenden Befunden nicht betroffen.

**Übergabe:** Findings gehen an den Architect (Spezifikation, Sicht, ADRs); eine Nachschau mit eigenem Bericht prüft
die Korrektur von F-1 bis F-7. Der Report ersetzt keine Verifikation.
