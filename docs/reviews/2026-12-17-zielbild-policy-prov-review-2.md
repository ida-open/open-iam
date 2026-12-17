# Review-Report: Nachschau Zielbild dynamische Policy und Provisionierungsbibliothek — 2026-12-17

**Review-Art:** Nachschau zum Spec-Review nach [MR-005](../../harness/conventions/MR-005-spec-review.md) aus
`2026-12-17-zielbild-policy-prov-review.md` (Befunde F-1 bis F-19); einzige Nachschau

**Gegenstand:** Zweig `zb-policy-prov` nach `da47ab688` bis `9afe1b582`: `2f746e193` (Merge `main` `5ef13f637`),
`ef1b84403` (Spezifikation), `54c600d26` (Sicht, ADRs, slice-542), `1a897aa66` (Typen), `3969cc590` (Merge `main`
`61143a25a` mit `zb-nachweise`), `9afe1b582` (Bindung an die Vertrauensstände)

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

- `git show` der vier eigenen Commits auf `spec/` und `docs/plan/adr/` ganz; `git show --cc` beider Merges auf `spec/`
- Spezifikation am Stand `9afe1b582`: `SPEC-646` bis `SPEC-682` ganz; dazu `SPEC-123` (Aktionen, Objektbezüge),
  `SPEC-362` Nr. 1, `SPEC-382` Nr. 5 h), `SPEC-348` Nr. 1, `SPEC-386` Nr. 4 und Nr. 6, `SPEC-341` Nr. 1 c),
  `SPEC-366` Nr. 1 a), `SPEC-384` Nr. 4 und Nr. 5, `SPEC-440` Nr. 5, `SPEC-441` Nr. 2 d), `SPEC-549` Nr. 1,
  `SPEC-555` Nr. 3 und Nr. 5, `SPEC-556`, `SPEC-557` Nr. 1 und Nr. 2
- Lastenheft: [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) Beschreibung bis n),
  [LH-FA-58](../../spec/lastenheft.md#lh-fa-58--fachdomänenunabhängige-zugriffsentscheidung) „Negative“,
  [LH-FA-59](../../spec/lastenheft.md#lh-fa-59--vertrauenswürdige-sicherheitsinformationen-und-verpflichtende-auflagen)
  d), [LH-FA-60](../../spec/lastenheft.md#lh-fa-60--generische-trust-infrastruktur) e),
  [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) k),
  [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) j) und l)
- ADRs: [ADR-0118](../plan/adr/0118-pruefung-der-nachweisprofile-mit-der-kryptographie-des-jdk.md) Kopf,
  [ADR-0119](../plan/adr/0119-externe-zugriffsentscheidung-als-optionales-blf-modul.md) und
  [ADR-0120](../plan/adr/0120-provisionierung-als-optionale-blf-bibliothek.md) Diff
- Suche nach doppelten Kennungen (Abschnitte, `ARC-*`, Fälle) am Stand und auf `5ef13f637`
- `AGENTS.md` §3

---

## Ausgang je Befund der ersten Runde

| Befund | geschlossen | Beleg bzw. Rest |
|---|---|---|
| F-1 | ja | `SPEC-657` Nr. 2: Aktionen `ACCESS_DECISION`, `ACCESS_INVALIDATION`, `ENFORCEMENT_EVIDENCE` u. a. in der Kette des Mandanten, Absicherung, Prüfung und Aufbewahrung „wie jedes Ereignis des Mandanten“, a) Ausfall: ohne Ereignis keine Wirkung; `DPOL-E2E-022`. Rest: N-6. |
| F-2 | ja | `SPEC-653` Nr. 2 „einen Weg nach dem Commit gibt es nicht“, `MutationParticipant.apply`, `DecisionInvalidation`, f) Köpfe je Schlüssel; Sicht und [ADR-0119](../plan/adr/0119-externe-zugriffsentscheidung-als-optionales-blf-modul.md) Nr. 5 gleichlautend; `PEP-CT-07`, `DEC-CT-12`. Rest: N-4. |
| F-3 | ja | `SPEC-649` Nr. 4 h), Nr. 5 (`epoch` kleiner: `UNTRUSTED`), `SPEC-655` Nr. 2 e), Vermerk `SIGNAL_REVOCATION`; `SIG-CT-07`, `DPOL-E2E-018`. Die Grenze ohne Angabe und ohne erhöhte Epoche ist genannt. |
| F-4 | teilweise | `SPEC-648` Nr. 7 mit `MutationGuard` und `ActorSubjects`, unabhängig von `blf-policy`; `DEC-CT-13`, `DPOL-E2E-004`. Klasse nicht vollständig: N-1. |
| F-5 | ja | `TrustBlockView` entfällt; `TrustProtection.blockAnchor` legt eine Sperre `ANCHOR` mit `reason = PROTECTIVE` an, `TrustStatePort.check` beantwortet die Sperre für Nachweis und Aussage, `trustChanged` invalidiert; `SIG-CT-08`, `DPOL-E2E-019`. Rest: N-2, N-5. |
| F-6 | teilweise | Die genannten Verträge, Ports und Typen tragen Signaturen; kein `...` außer der Ausdruckssyntax `relation(...)`. Rest der Klasse: N-3, N-5. |
| F-7 | ja | `SPEC-674` Nr. 4 und `SPEC-679` Nr. 3: Ziele der Fachdomäne `iam` stehen in `blf_prov_binding`; `PRV-CT-19`. Folge: N-3. |
| F-8 | ja | `SPEC-651` Nr. 2 „die übrigen Grenzen bleiben im Minimum“; `DEC-CT-09`. Lesart unten. |
| F-9 | ja | `SPEC-677` Nr. 1 a) bis c) nach `presenceGrants`, `membersGrant`, `grants`; `SPEC-680` Nr. 2; `PRV-CT-08`. Lesart unten. |
| F-10 | ja | `DEC-CT-14` bis `DEC-CT-16`, `PRV-CT-26`; die doppelten `PRV-CT-19`/`PRV-CT-20` aus `ef1b84403` sind am Stand aufgelöst. |
| F-11 | ja | Kapitelkopf bestimmt „Lesart der Spezifikation“ ohne Vorgang. |
| F-12 | ja | `SPEC-382` Nr. 5 h), `SPEC-348` Nr. 1 und `SPEC-654` Nr. 3 a) trennen Schutzoperation und Notfallentzug; beide festgelegt. |
| F-13 | ja | `SPEC-646` Nr. 4 nennt `TB-121`, `TB-122` und `RevocationHandler` ohne eigene Grenze. |
| F-14 | ja | Kante `RevocationHandler` entfernt, `PLB` „hängt ab“ von `PLP`. |
| F-15 | ja | `DomainInventoryPort`. |
| F-16 | ja | [ADR-0119](../plan/adr/0119-externe-zugriffsentscheidung-als-optionales-blf-modul.md) nennt [ADR-0052](../plan/adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md), prüft den eingetretenen Trigger und bestätigt sie. |

## Findings

Neue Befunde dieser Nachschau. Die Klasse „Zusage ohne Mechanismus und ohne Fall“ und die Klasse „Vertrag genannt,
Signatur offen“ tauchen erneut auf (N-1, N-3, N-5); verlangt ist ihre vollständige Abdeckung, nicht die Korrektur der
einzelnen Stelle.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | HIGH | Die Prüfung auf eigene Vorteile der externen Entscheidung fehlt für zwei Fälle, die `SPEC-386` für die interne ausdrücklich fasst. Nebenläufigkeit: `SPEC-386` Nr. 6 serialisiert jede Änderung eines rechterelevanten Werts über den Rechtezähler, damit „zwei Änderungen, die nur zusammen einen Vorteil bilden, nie beide eine Bestätigung“ ergeben; `SPEC-648` Nr. 7 nennt keinen Zähler und keine Sperre für entscheidungsrelevante Werte, und `SPEC-386` Nr. 6 zählt sie nicht auf. Zwei gleichzeitige Änderungen desselben Principals, je für sich ohne Vorteil, bestehen beide. Berechnete Werte: Der `MutationGuard` läuft in `SPEC-440` Nr. 5 i), berechnete Werte entstehen erst in k); Nr. 7 c) nennt als offen allein `call.*`, `call.context.*` und `signal.*`, nicht den Wert nach der Änderung eines berechneten Attributs. Eine Umsetzung, die dort den alten Wert liest, übersieht einen Vorteil über ein berechnetes Attribut. `DEC-CT-13` prüft keinen der beiden Fälle. | [LH-FA-58](../../spec/lastenheft.md#lh-fa-58--fachdomänenunabhängige-zugriffsentscheidung) e), „Negative“ | `spec/specification.md` · „Ausgewertet wird dreiwertig nach SPEC-386 Nr. 4 a) und b), mit `call.*`, `call.context.*` und `signal.*` als offen“ (`SPEC-648` Nr. 7 c)) | nein | Zusage ohne Mechanismus und ohne Fall |
| N-2 | HIGH | Eine Schutzoperation `BLOCK_TRUST_ANCHOR` kann ohne Audit wirken. `TrustProtection.blockAnchor` hat keinen Parameter `tx` und schreibt die Sperre außerhalb der Transaktion der Schutzoperation; `SPEC-654` Nr. 4 a): „Scheitert die Transaktion der Schutzoperation danach, bleibt die Sperre bestehen“. Das Audit `PROTECTIVE_OPERATION` steht in dieser gescheiterten Transaktion; dass `blockAnchor` selbst ein Audit-Ereignis oder das Ereignis nach `SPEC-555` Nr. 5 schreibt, sagt keine Stelle (der Notfallentzug schreibt `TRUST_EMERGENCY_REVOCATION` in derselben Transaktion wie die Sperre, `SPEC-556` Nr. 2 d)). Ohne Wiederholung durch den Aufrufer bleibt eine Sperre ohne Ereignis. Dasselbe gilt nach einem Restore: `SPEC-557` Nr. 2 a) nennt das Audit der Übernahme für `EMERGENCY` und `STATUS_REVOKED`, nicht für `PROTECTIVE`. | [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) k) („separat autorisierte und auditierte Schutzoperationen“), [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e) | `spec/specification.md` · „`blockAnchor(tenantId: TenantId, operationId: UUID, entryId: Text, anchorRef: Text, reason: Text): TrustBlock`“ (`SPEC-646` Nr. 3); „bzw. bei `reason = EMERGENCY` `TRUST_EMERGENCY_REVOCATION`“ (`SPEC-557` Nr. 2 a)) | nein | Wirkung ohne Audit im Fehlerpfad |
| N-3 | HIGH | Die Fachdomäne `iam` hat keine Festlegung, die ihre Zielbindungen freigibt. Seit F-7 schreibt ein IAM-Ziel „erst nach deren Freigabe“ (`SPEC-674` Nr. 4), und jede Operation von `DomainProvisioningPort` fragt `ProvisioningAuthority`; ohne Umsetzung „ist jede `DENY` mit `PORT_NOT_CONFIGURED`“ (`SPEC-674` Nr. 3). Welche IAM-Aktion `BINDING_PROPOSE`, `BINDING_APPROVE`, `BINDING_BLOCK`, `ORDER_DECISION`, `RESTORE_RELEASE` und `INVENTORY` für die Fachdomäne `iam` tragen, wer die Bindung eines bestehenden Ziels vorlegt und was ein Ziel zwischen Upgrade und Freigabe tut, nennt keine Stelle; `SPEC-383` führt keine Aktion dafür. slice-541 müsste raten, und je nach Wahl stoppt die bestehende IAM-Provisionierung beim Upgrade, was [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) l) („bleiben unverändert gültig“) berührt. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c), l) | `spec/specification.md` · „`open-iam-provisioning` legt sie aus seiner Zielkonfiguration (SPEC-366 Nr. 3) vor, und ein Ziel schreibt erst nach deren Freigabe“ (`SPEC-674` Nr. 4) | nein | Vertrag genannt, Umsetzung der IAM-Fachdomäne offen |
| N-4 | MEDIUM | Die Sperre der Köpfe (`SPEC-653` Nr. 2 f)) hat drei offene Stellen. Die Entscheidung sperrt „vor dem Lesen ihrer Eingaben“, kennt aber Relationsziele, `TYPE:`-Schlüssel und die `dependencies` eines `DecisionEvaluator` erst nach der Auswertung; für diese bleibt allein die Prüfung „keine Folgenummer nach ihrem Lesestand“, und welche Zahl dabei mit dem Lesestand (`SPEC-446` Nr. 10, ein Zeitpunkt, keine Zahl) verglichen wird, ist offen. Eine Reihenfolge der Köpfe untereinander und ihr Platz in der Sperrfolge nach `SPEC-386` Nr. 6 fehlen; die Invalidierung sperrt exklusiv erst in `SPEC-440` Nr. 5 l), also nach allen übrigen Sperren. Zwei Invalidierungen oder eine Invalidierung und eine Entscheidung über zwei gemeinsame Schlüssel verklemmen sich in ungeordneter Folge; das endet als `CONFLICT` mit Wiederholung (`SPEC-441` Nr. 2 d)), also ohne Verlust der Zusage, aber mit Abbrüchen unter Last, die `SPEC-660` b) nicht misst. Die Sperre des `TYPE:`-Kopfs durch jede Änderung eines Objekts dieses Typs serialisiert zudem alle Schreiber des Typs. | [LH-FA-60](../../spec/lastenheft.md#lh-fa-60--generische-trust-infrastruktur) h), [LH-QA-43](../../spec/lastenheft.md#lh-qa-43--nachweis-der-dynamischen-policy) | `spec/specification.md` · „Eine Entscheidung legt vor dem Lesen ihrer Eingaben die Zeilen ihrer Schlüssel an bzw. sperrt sie geteilt und prüft vor ihrem Commit, dass keine Folgenummer nach ihrem Lesestand liegt“ | nein | Sperrfolge ohne Ordnung und Vergleichsmaß |
| N-5 | MEDIUM | `SPEC-649` Nr. 4 d) holt die Anker der Einträge aus `trustRefs` über `TrustStatePort.entries`; dessen Signatur ist `entries(profile, authority, tenantId?)` und liefert keine Einträge nach `entryId`. Welches Profil und welche `authority` eine Quellenbindung hat, legt keine Stelle fest, ebenso nicht das Format von `signature` über die Aussage im Verhältnis zu den Profilen von `SPEC-549`. Zwei Umsetzungen lesen verschiedene Einträge. | [LH-FA-60](../../spec/lastenheft.md#lh-fa-60--generische-trust-infrastruktur) g) | `spec/specification.md` · „mit den Ankern bzw. Schlüsseln der Einträge aus `trustRefs` (`TrustStatePort.entries`)“ | nein | Vertrag genannt, Signatur offen |
| N-6 | LOW | Das Audit einer externen Entscheidung trägt keine Kennung von Subjekt, Ressource und Aktion; diese stehen „allein im Entscheidungssatz“, der nach `DECISION_RECORD_RETENTION` entfällt, während das Audit nach [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) b) bleibt. Danach nennt das Audit eine Entscheidung ohne ihren Gegenstand. [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e) erlaubt Kennungen. | [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) b), e) | `spec/specification.md` · „ohne Werte von Aussagen und Kontext und ohne Kennungen von Subjekt und Ressource; diese stehen allein im Entscheidungssatz“ (`SPEC-657` Nr. 2) | nein | Audit verliert den Gegenstand mit dem Satz |
| N-7 | LOW | `SPEC-653` Nr. 2 a) und `SPEC-648` Nr. 1 verweisen für die Aktivierung auf `SPEC-384` Nr. 4; Nr. 4 sind die Prüffälle, die Aktivierung steht in Nr. 5 (bzw. `SPEC-041` g)). | Maintainability | `spec/specification.md` · „Die Aktivierung (SPEC-384 Nr. 4) ruft `DecisionInvalidation.modelActivated`“ | nein | Querverweis auf falsche Nummer |
| N-8 | LOW | Die Kante `SIQ` nach `DEC` mit „SignalIntakePort, SignalSource“ legt `SignalSource` in die Richtung der Quelle; `SignalSource` ist ein Driven Port, den `blf-decision` ruft. | Auftrag Prüffrage 4 | `spec/architecture.md` · `SIQ -->\|"SignalIntakePort, SignalSource"\| DEC` | nein | Diagrammkante gegen die Richtung des Ports |
| N-9 | INFO | Lesarten der zweiten Runde, gegen den Wortlaut gelesen und tragfähig: Die Ersatzgrenze tritt allein an die Stelle der nicht bestimmbaren Grenze (`SPEC-651` Nr. 2) und hält [LH-FA-59](../../spec/lastenheft.md#lh-fa-59--vertrauenswürdige-sicherheitsinformationen-und-verpflichtende-auflagen) d). Die Restore-Sperre hält allein erweiternde Aufträge (`SPEC-680` Nr. 2) und folgt [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) j) „allein“; die Flags stehen ohne Angabe auf `true`, für `iam` immer, und ihre Deklaration wird mit der Bindung freigegeben, ein neutraler Auftrag läuft erst nach dem einschränkenden. `TRUST_BLOCK` mit `PROTECTIVE` (`SPEC-555` Nr. 3) nimmt keine Zusage aus `zb-nachweise` zurück: Sperren bleiben unaufhebbar, `TrustStatePort.check` bleibt die einzige Antwort, und der neue Wert gilt allein für `ANCHOR` mit `scope = TENANT`; die Lücke im Audit steht in N-2. | Auftrag Prüffragen 2 und 3 | `spec/specification.md` · `SPEC-651` Nr. 2, `SPEC-677` Nr. 1, `SPEC-680` Nr. 2, `SPEC-555` Nr. 3 | nein | — |
| N-10 | INFO | [ADR-0118](../plan/adr/0118-pruefung-der-nachweisprofile-mit-der-kryptographie-des-jdk.md) schärft `SPEC-555` Nr. 1, [ADR-0119](../plan/adr/0119-externe-zugriffsentscheidung-als-optionales-blf-modul.md) Nr. 3 und Nr. 5; beide `Proposed`, die geschärften Teile überschneiden sich nicht, keine schärft etwas der anderen zurück. Das Verhältnis ist sauber. | Auftrag Prüffrage 4 | `docs/plan/adr/0119-externe-zugriffsentscheidung-als-optionales-blf-modul.md` · „`SPEC-555` Nr. 3 (`reason = PROTECTIVE`) und Nr. 5“ | nein | — |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Decken-Regel: neue Zeilen in `spec/specification.md` und `spec/architecture.md` aus vier Commits und zwei Merges | geprüft, ohne Befund |
| Merge mit `zb-nachweise`: `SPEC-123` (Aktionen, Blöcke, Objektbezüge), `SPEC-362` Nr. 1 (Kategorien), `SPEC-382` Nr. 5 h), `SPEC-348` Nr. 1, `SPEC-383`, Sicht §1 | geprüft, ohne Befund; Abgrenzung siehe F-12 |
| Doppelte Kennungen (`SPEC-*`, `ARC-*`, `THR`/`SEC`/`TB`/`DF`, Fälle) | geprüft, ohne Befund dieses Zweigs; die Dubletten `AKP-CT-03`, `HEX-01` bis `HEX-06`, `ISO-01`, `LKP-CT-03`, `PKP-CT-03`, `PRC-CT-06`, `SPV-CT-03` bestehen schon auf `5ef13f637` |
| Entfernte Namen (`TrustBlockView`, `GuardChanges`, `OrderDecisionAuthority`, `blf_dp_consumer`, `TRUST_ANCHOR_BLOCK`) in Spec, Sicht, ADRs, offenen Plänen | geprüft, ohne Befund |
| Sicht: Kanten des Komponentendiagramms, Abläufe der Invalidierung und des Restores | geprüft, Befund N-8 |
| ADRs 0119, 0120, Index | geprüft, Befund N-10 |
| Neue Widersprüche zum Lastenheft | geprüft, Befunde N-1, N-2, N-3 |

Nicht geprüft: `docs/plan/planning/` außer der Zeile in slice-542; die übrigen Teile des Merges von `zb-nachweise`
außerhalb der genannten Abschnitte.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 3 |
| MEDIUM | 2 |
| LOW | 3 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Zusage ohne Mechanismus und ohne Fall · Wirkung ohne Audit im Fehlerpfad · Vertrag
genannt, Umsetzung der IAM-Fachdomäne offen · Sperrfolge ohne Ordnung und Vergleichsmaß · Vertrag genannt, Signatur
offen · Audit verliert den Gegenstand mit dem Satz · Querverweis auf falsche Nummer · Diagrammkante gegen die Richtung
des Ports

## Verdikt

**Merge-blockierend:** ja, für den Start von slice-539, slice-540 und slice-541. F-1 bis F-16 sind bis auf die Reste
in N-1, N-3 und N-5 geschlossen. N-1 widerspricht
[LH-FA-58](../../spec/lastenheft.md#lh-fa-58--fachdomänenunabhängige-zugriffsentscheidung) „Negative“ unter
Nebenläufigkeit und bei berechneten Werten, N-2 der Zusage auditierter Schutzoperationen, N-3 lässt slice-541 raten.
Alle drei sind örtlich behebbar: N-1 durch Aufnahme der entscheidungsrelevanten Werte in den Mechanismus von
`SPEC-386` Nr. 4 f) und Nr. 6, N-2 durch ein Ereignis in der Transaktion von `blockAnchor` und eine Zeile in
`SPEC-557` Nr. 2 a), N-3 durch die Umsetzung von `ProvisioningAuthority` der Fachdomäne `iam` samt Übergang
bestehender Ziele. MEDIUM, LOW und INFO blockieren nicht; sie gehen an den Verfasser oder einen Folge-Slice.
slice-532 und slice-533 bleiben unberührt.

**Übergabe:** Findings gehen an den Architect. Dies ist die einzige Nachschau; die Korrektur von N-1 bis N-3 prüft der
Verifier der betroffenen Slices gegen diesen Report, nicht eine weitere Review-Runde.
