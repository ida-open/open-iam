# Review-Report: Nachschau zum Zielbild der Nachweisprofile, Vertrauensanker und des Notfallentzugs — 2026-12-17

**Review-Art:** Nachschau nach [MR-005](../../harness/conventions/MR-005-spec-review.md) zum Spec-Review
`2026-12-17-zielbild-nachweise-review.md`; sie prüft die Korrektur der dortigen Findings F-1 bis F-25, die Lesarten des
Architekten und die Sauberkeit des Merge. Es ist die einzige Nachschau; danach wird nichts mehr korrigiert.

**Gegenstand:** Zweig `zb-nachweise`, vier Commits über `eaa6f47cd`: `accb8b749` (Merge von `main` auf `5ef13f637`),
`aec1d9722` (Spezifikation), `6a6e3c307` (Sicht), `f9c277fe2` (Pläne `slice-536`, `slice-537`, `slice-538`).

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

**Eingangs-Kontext** (wörtlich gelesen):

- Lastenheft des Zweigs:
  [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) ganz,
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) i) bis k),
  [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) g),
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) Abschnitt „Ablage außerhalb der
  Datenhaltung“,
  [LH-FA-56](../../spec/lastenheft.md#lh-fa-56--providerneutrale-verifikation-und-principal-bindung) f) und Negative
- Der Diff `eaa6f47cd..f9c277fe2` in `spec/specification.md`, `spec/architecture.md` und den drei Plänen; dazu
  `SPEC-336`, `SPEC-348` Nr. 3, Nr. 8 und Nr. 13, `SPEC-411` ganz, `SPEC-382` Nr. 3 im Stand des Zweigs
- Der Merge gegen `main`: `git diff 2271acea1 5ef13f637` gegen `git diff eaa6f47cd accb8b749` in der Spezifikation

## Ausgang der Findings F-1 bis F-25

| Finding | Ausgang | Beleg |
|---|---|---|
| F-1 Freigabe vor der Allowlist | geschlossen | `SPEC-554` Nr. 2 a) (1) bis (4): ausstehend bis zur Übernahme, erneute Prüfung je Übernahme, Schlüssel ohne `principal` gibt nicht frei; `SPEC-480` Nr. 1 d) nachgezogen; `TCF-SC-10`, `SEC-126` |
| F-2 Filter vor der Prüfung | geschlossen | `SPEC-549` Nr. 1: `entries` ohne Filter nach Mandant, allein `check` sagt `NotPermitted` |
| F-3 Replay je Instanz | geschlossen | `SPEC-553` Nr. 1 c) mit `recordAssertion` und `restoredAt`, Tabellen in `SPEC-446` Nr. 5, Grenze aus `THR-104` entfernt, `SEC-122` mit zwei Instanzen |
| F-4 Identität statt Person | geschlossen | `SPEC-554` Nr. 4 b) nach `SPEC-348` Nr. 5, Vergleichsstelle in `SPEC-348` Nr. 8, `TCF-SC-09` |
| F-5 geschlossene Menge erweitert | geschlossen | Zeile aus `SPEC-348` Nr. 1 und `E` aus `SPEC-383` entfernt; Lesart siehe unten |
| F-6 Neubewertung ohne Träger | geschlossen | `SPEC-555` Nr. 6 a) bis d), `THR-108`, `SEC-129` |
| F-7 Manipulation gleich Ausfall | geschlossen | `SPEC-555` Nr. 1 c) mit `STATUS_INVALID`; Lesart siehe unten |
| F-8 Ablageform der Sperre der Installation | **Klasse nicht vollständig abgedeckt** | in Port, `MarkEntry`, `SPEC-555` Nr. 3, `SPEC-557` und Sicht geschlossen; der mitgelieferte Adapter in `SPEC-411` nicht, siehe N-1 |
| F-9 Port-Art in der Sicht | geschlossen | `TrustStatePort` aus den Verträgen entfernt, in `ARC-116` als Driving Port; Formfehler N-4 |
| F-10 OIDC bildet nur `Blocked` ab | geschlossen | `SPEC-091` Nr. 6 |
| F-11 Kennung außerhalb ihres Kanals | geschlossen | `TRUST_ARCHIVE_UNAVAILABLE` in `SPEC-558` und `SPEC-129` (503) |
| F-12 Pflicht der Ablage | geschlossen | `SPEC-557` Nr. 1 c) |
| F-13 Ausfall des `SystemRoleProvider` | geschlossen | `SPEC-556` Nr. 2 a), `EMR-SC-09`; Lesart L6 siehe unten |
| F-14 Notfallentzug ohne IAM | geschlossen | `SPEC-556` Nr. 2 a'), `EMR-SC-10`; Lesart L7 siehe unten, Folge N-5 |
| F-15 Schnitt der Pläne | geschlossen | `SEC-128` und `PROOF_CONFLICT` in `slice-537`, Status-Mutationen in `slice-537`, `SEC-122` über Instanzen und `SPEC-555` Nr. 6 in `slice-538` |
| F-16 Sammelstellen | geschlossen | `SPEC-053` mit `SEC-121` bis `SEC-129`, `SPEC-085` mit `E2E-059` bis `E2E-062`, `POL-CT-21` bis `POL-CT-23`, Bereiche `PRV-SC`, `TCF-SC`, `EMR-SC` |
| F-17 Kryptographie-Inventar | geschlossen | `SPEC-251` Nr. 31 bis Nr. 35 und Abgleichsatz |
| F-18 Verlustfenster der Sperre | geschlossen | `SPEC-556` Nr. 4, `SPEC-557` Nr. 1 b) und Nr. 5; Lesart siehe unten |
| F-19 Attestierung ohne Pflichtfall | geschlossen | `PRV-SC-26` bis `PRV-SC-29` |
| F-20 bis F-24 | geschlossen | `DF-20`, Vergleichsstelle, `SPEC-549` Nr. 2 e), Ablageort `ARC-100`, `EMERGENCY_SCOPE_EXCEEDED` als `reasonCode` |
| F-25 Selbstausschluss ohne Wirkung | geschlossen | `SPEC-556` Nr. 2 c) |

## Lesarten des Architekten

| Lesart | Urteil | Begründung |
|---|---|---|
| F-5: Freigabe der Vertrauenskonfiguration ist keine entscheidende Handlung | nächstliegend | [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) zählt abschließend auf und nennt sie nicht; die Trennung verlangt [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) g), den Vergleich der Person k). Ohne IAM der Principal, wie bei der Zielkonfiguration (`SPEC-348` Nr. 3, Nr. 13). |
| F-7: allein die manipulierte Antwort wird bei `statusRequired = false` abgewiesen | nächstliegend | Das Negative-Kriterium von [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) trennt den „manipulierten Statusnachweis“ (ohne Bedingung) vom „unbekannten erforderlichen Widerrufsstatus“ (nur bei Pflicht). Eine abgelaufene, unbekannte oder fehlende Antwort ist keine Manipulation. Das Boundary-Kriterium (keine stillschweigend verlängerte Gültigkeit) hält, weil der Kontext dann kein Merkmal einer Statusprüfung trägt. |
| F-18: Sperre wirkt bei nicht erreichbarer Ablage, steht aus und wird nachgeholt | nächstliegend, keine Weitung | [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h) legt den Nachweis in „die bestehende Ablage … nach [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung)“. Dort gelingt ein Vermerk bei nicht erreichbarer Ablage, und ein beim Verlust ausstehender Eintrag wird nach dem Restore nicht angewendet. Für jede Sperre, die in der Ablage steht, hält das Negative-Kriterium zum Restore mit älterem Sperrstand; der Rest ist das Fenster des Lastenhefts selbst, mit Meldung des Rückstands (`SPEC-411` Nr. 2). |
| L6: Ausfall des `SystemRoleProvider` ist `POLICY_UNAVAILABLE` ohne Sperre | nächstliegend | Das Negative-Kriterium setzt einen „Principal mit `security-officer`“ voraus; ist die Systemrolle nicht feststellbar, ist die Voraussetzung nicht gegeben. Die Policy fällt dabei nicht aus (`SPEC-382` Nr. 3 trennt Rolle und Entscheidung). Der Aufruf ist wiederholbar, und keine Sperre entsteht ohne festgestellte Rolle. |
| L7: ohne IAM endet der Notfallentzug des Security Officers mit `IDENTITY_CONTEXT_MISSING` | wörtlich | [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h) verlangt die Bedingung nach [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j), also eine zugeordnete Identität `PERSON`. Ohne IAM ist sie nicht erfüllbar, und j) nimmt allein drei andere Handlungen aus. Folge siehe N-5. |
| L8: eine Installation nur mit OIDC nimmt bis zur ersten Allowlist kein Token an | nächstliegend, keine Abschwächung | OIDC-Aussteller sind Teil der Vertrauenskonfiguration nach [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) a). Für sie gilt die Trennung nach [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) g). [LH-FA-56](../../spec/lastenheft.md#lh-fa-56--providerneutrale-verifikation-und-principal-bindung) f) betrifft den Vertrag des Tokens, [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) b) den Widerruf; beide bleiben unberührt. Das Fenster reicht von der ersten Initialisierung bis zur ersten Übergabe der Allowlist, die die Anwendung nach jeder Initialisierung liefert (`SPEC-336` Nr. 1). Auf `main` trägt die OIDC-Konfiguration keine Freigabe: Jede bestehende Konfiguration braucht `version`, `createdBy` und `approval`, sonst scheitert die Initialisierung. Das ist ein Umstellungsschritt, kein Bruch einer Zusage; geplant ist er nicht (N-3). |

## Findings

**Blockierend** sind N-1 (HIGH, Wiederholung der Klasse von F-8) und N-2 (MEDIUM, Widerspruch zum Lastenheft). Beide
betreffen allein Ablage und Initialisierung, also `slice-538`.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | HIGH | **Klasse von F-8 erneut: Ablageform der Vertrauensstände ohne Mandant.** Port, `MarkEntry` und `SPEC-557` legen Fassung und Sperren der Installation ohne `tenantId` ab und schreiben Sperren vor dem Commit. Der mitgelieferte Adapter in `SPEC-411` ist nicht nachgezogen: Nr. 4 macht beide Tabellen mandantengebunden, mit `tenant_id` an erster Stelle des Primärschlüssels, also nie leer. Nr. 5 lässt `list` allein Einträge des genannten Mandanten liefern, Nr. 9 lässt jede Anweisung `tenant_id` führen. Nr. 8 liest je Mandant, Nr. 2 schreibt jeden Eintrag nach dem Commit. Mit diesem Adapter scheitert das Schreiben jeder Sperre der Installation, und die Zusage nach [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h) bricht. `slice-538` führt den Adapter als „update“ und müsste Form, Schlüssel, Schemaversion von `open-iam-archive` und die Umstellung einer bestehenden Ablage raten. **Verlangt ist die vollständige Abdeckung der Klasse:** jede Stelle von `SPEC-411` (Nr. 2, Nr. 4, Nr. 5, Nr. 8, Nr. 9), die Port-Contract-Fixtures um einen Fall ohne Mandant, die Schemadatei und ihre Umstellung. | [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h), [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) | `spec/specification.md` · „Beide Tabellen sind mandantengebunden, `tenant_id` steht im Primärschlüssel an erster Stelle“ (SPEC-411 Nr. 4, Z. 3699) gegen „`tenantId` fehlt allein in den Kategorien `TRUST_CONFIGURATION` und `TRUST_BLOCK` für die Installation“ (SPEC-411 Nr. 1, Z. 3672) | ja — Port-Contract-Fall `append` ohne `tenantId` gegen den Adapter | Ablageform einer mandantenübergreifenden Sperre offen (Wiederholung) |
| N-2 | MEDIUM (blockiert) | **Übernahme aus der Ablage ohne Audit.** Fassung und Sperre stehen zuerst in der Ablage. Scheitert danach die Transaktion in der Datenhaltung, etwa mit `PERSISTENCE_UNAVAILABLE`, erhält der Aufrufer einen Fehler. Die nächste Initialisierung übernimmt die Fassung bzw. legt die Sperre an (`SPEC-557` Nr. 2), ohne `TRUST_CONFIGURATION_CHANGE` bzw. `TRUST_EMERGENCY_REVOCATION`. Damit wird eine Änderung der Vertrauenskonfiguration wirksam, die nicht im Audit steht. Für Sperren entsteht der Fall neu durch die Reihenfolge nach F-18. Fehlt: das Audit-Ereignis bei der Übernahme mit Akteur und `reasonCode` sowie ein Fall. | [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) a), [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) g) | `spec/specification.md` · „Eine Fassung der Ablage mit höherer Version als die der Datenhaltung wird übernommen, eine Sperre der Ablage, die der Datenhaltung fehlt, wird angelegt“ (SPEC-557 Nr. 2) | ja — Fehlerinjektion nach `append`, vor dem Commit; danach Initialisierung und Audit prüfen | Wirksamkeit über einen zweiten Weg ohne dessen Audit |
| N-3 | MEDIUM | Folge von L8: `slice-538` plant die Umstellung bestehender OIDC-Konfigurationen nicht. Betroffen sind die Referenzanwendung, die Keycloak-E2E und die Testkonfigurationen, die `version`, `createdBy`, `approval` und einen Freigabeschlüssel mit `principal` in der Allowlist der Installation brauchen. Die Anwenderdokumentation muss den Umstellungsschritt nennen. [LH-QA-42](../../spec/lastenheft.md#lh-qa-42--nachweis-der-identitätsnachweise) e) verlangt die bestehenden OIDC-Regressionstests. | [LH-QA-42](../../spec/lastenheft.md#lh-qa-42--nachweis-der-identitätsnachweise) e) | `docs/plan/planning/open/slice-538-…` · Datei-Tabelle nennt allein „Konfiguration der Installation mit Freigabe“ für `blf-security-oidc` | ja — `make keycloak-e2e-embedded` nach der Umsetzung | Umstellungsschritt einer Verschärfung nicht geplant |
| N-4 | LOW | Die entfernte Zeile `TrustStatePort` hinterlässt eine Leerzeile mitten in der Tabelle der Verträge der Sicht; die folgenden Zeilen stehen ohne Kopf und werden nicht mehr als Tabelle dargestellt. In `SPEC-348` Nr. 1 stehen nach der entfernten Zeile zwei Leerzeilen. | — | `spec/architecture.md` · Leerzeile nach der Zeile `InitializationParticipant` (Z. 386) | ja — Darstellung | Rest eines früheren Stands |
| N-5 | LOW | Folge von L7: Ohne IAM kann niemand einen Notfallentzug an einem Eintrag eines Mandanten auslösen. Der Security Officer scheitert an der Bedingung, und der Weg des Betreibers gilt allein Einträgen der Installation. `SPEC-556` Nr. 2 a') nennt nur den Weg für Einträge der Installation; die Grenze für Einträge eines Mandanten fehlt dort und in der Anwenderdokumentation. Ob das Lastenheft das so will, ist eine Frage für einen Antrag nach [MR-006](../../harness/conventions/MR-006-change-requests-im-repository.md), nicht für die Spezifikation. | [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h) | `spec/specification.md` · „einen Notfallentzug an Einträgen der Installation löst dort der Betreiber nach Nr. 3 aus“ (SPEC-556 Nr. 2 a')) | nein | Grenze einer wörtlichen Lesart nicht benannt |
| N-6 | LOW | Ein festgehaltener `jti` wird „frühestens nach `expiresAt` entfernt“; wer ihn entfernt und wann, steht nicht fest, und `blf_installation_proof_replay` wächst sonst ohne Grenze. | — | `spec/specification.md` · „Ein Eintrag wird frühestens nach `expiresAt` entfernt“ (SPEC-553 Nr. 1 c)) | ja — Zeilenzahl nach Ablauf | Aufräumen ohne Träger |
| N-7 | INFO | Der Merge `accb8b749` ist sauber: Die Änderungen von `main` an der Spezifikation (`2271acea1..5ef13f637`) stehen zeilengleich im Merge (`eaa6f47cd..accb8b749`), kein Konfliktmarker ist geblieben. Neue Kennungen (`THR-108`, `SEC-129`, `PRV-SC-25` bis `PRV-SC-29`, `TCF-SC-09`, `TCF-SC-10`, `EMR-SC-09`, `EMR-SC-10`) sind auf `main` nicht vergeben. | — | `git diff 2271acea1 5ef13f637` gegen `git diff eaa6f47cd accb8b749` | ja | Merge ohne Inhaltskonflikt |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Decken-Regel in den geänderten Zeilen von Spezifikation und Sicht, auch der neuen Historie-Zeile | geprüft, ohne Befund: keine ADR, kein Slice, keine Welle, kein CR, kein Commit-Hash |
| Kanten der geänderten Diagramme (Datenfluss, Prüfweg, beide Notfallentzüge, Initialisierung) gegen `SPEC-549`, `SPEC-554` Nr. 2 a), `SPEC-555` Nr. 6, `SPEC-556`, `SPEC-557` | geprüft, ohne Befund |
| Zahl der Vertragsfälle `PRV-SC-01` bis `PRV-SC-25` gegen die Gründe nach `SPEC-558` | geprüft, ohne Befund: 21 Gründe ohne `LIMIT_EXCEEDED` und `REEVALUATION_DUE` plus sechs Grenzfälle |
| Prüfform je neuer Zusage (`STATUS_INVALID`, `recordAssertion`, ausstehende Freigabe, Prüfung des Kontexts, `TRUST_ARCHIVE_UNAVAILABLE`, Attestierung) | geprüft: je ein Fall in `SEC-122`, `SEC-123`, `SEC-126`, `SEC-129`, `TCF-SC-06`, `TCF-SC-10`, `PRV-SC-26` bis `PRV-SC-29`; offen allein N-2 und N-6 |
| Träger je neuem Fall in den Plänen | geprüft, ohne Befund: `slice-537` trägt `PRV-SC-01` bis `PRV-SC-29`, `SEC-123`, `SEC-128`; `slice-538` trägt `TCF-SC-01` bis `TCF-SC-10`, `EMR-SC-01` bis `EMR-SC-10`, `SEC-122`, `SEC-129` |
| Ausgang je Bedrohung nach der Änderung (`THR-103`, `THR-104`, `THR-108`) | geprüft, ohne Befund außer N-1 an der Ablage |

Nicht geprüft: die übrigen Änderungen von `main` außerhalb der Spezifikation; sie gehören nicht zum Zielbild.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 2 |
| LOW | 3 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Ablageform einer mandantenübergreifenden Sperre offen (Wiederholung aus der ersten
Runde) · Wirksamkeit über einen zweiten Weg ohne dessen Audit · Umstellungsschritt einer Verschärfung nicht geplant ·
Rest eines früheren Stands · Grenze einer wörtlichen Lesart nicht benannt · Aufräumen ohne Träger · Merge ohne
Inhaltskonflikt

## Verdikt

**Merge-blockierend:** ja, für den Bereich von `slice-538`. N-1 wiederholt die Klasse von F-8; die Korrektur hat
Port und Fachabschnitte erreicht, den mitgelieferten Adapter nicht. Verlangt ist die vollständige Abdeckung der Klasse
in `SPEC-411`, keine Einzelkorrektur. N-2 widerspricht der Zusage, Änderungen der Vertrauenskonfiguration auditiert zu
führen. F-1 bis F-7 und F-9 bis F-25 sind geschlossen, die sechs Lesarten tragen. Die Zielbilder für `slice-536` und
`slice-537` berühren N-1 und N-2 nicht und sind freigegeben.

**Übergabe:** Dies ist die einzige Nachschau. N-1 und N-2 gehen als Slice in `open/` an den Architekten und schließen
vor dem Start von `slice-538`. N-3 geht an den Planner von `slice-538`, N-4 bis N-6 an den Verfasser oder einen
Folge-Slice. N-5 kann einen Antrag nach
[MR-006](../../harness/conventions/MR-006-change-requests-im-repository.md) auslösen. Die Finding-Klassen gehen in die
Closure-Notiz des Slice, der das Zielbild schließt.
