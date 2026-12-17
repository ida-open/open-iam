# Review-Report: Zielbild der Nachweisprofile, Vertrauensanker und des Notfallentzugs — 2026-12-17

**Review-Art:** Spec-Review nach [MR-005](../../harness/conventions/MR-005-spec-review.md) der neuen und geänderten
Stellen in Spezifikation und Sicht, dazu Design-Review der ADR und Plan-Review der drei Bau-Slices gegen das Zielbild

**Gegenstand:** Zweig `zb-nachweise`, Basis `2271acea1`, vier Commits: `559667f97` (Spezifikation, neue Abschnitte und
Änderungen an bestehenden Stellen), `76e955dd4` (Sicht), `121f8f80d` (ADR und Index), `062489a7b` (Pläne `slice-536`,
`slice-537`, `slice-538`). Die Commits liegen bisher nur auf dem Zweig. Abgleich mit `main` auf `5ef13f637`.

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

- Lastenheft 0.108.1 des Zweigs:
  [LH-FA-56](../../spec/lastenheft.md#lh-fa-56--providerneutrale-verifikation-und-principal-bindung) und
  [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) ganz,
  [LH-RB-18](../../spec/lastenheft.md#lh-rb-18--normen-der-nachweisprofile),
  [LH-QA-42](../../spec/lastenheft.md#lh-qa-42--nachweis-der-identitätsnachweise),
  [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität)
  a) und g),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) i) bis k),
  [LH-FA-15](../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) c)
- Spezifikation: `SPEC-547` bis `SPEC-573` ganz; die geänderten Stellen `SPEC-042`, `SPEC-091` Nr. 6, `SPEC-123`,
  `SPEC-129`, `SPEC-300` Nr. 3 f), `SPEC-348` Nr. 1, `SPEC-352` Nr. 6, `SPEC-382` Nr. 5 h), `SPEC-383`, `SPEC-384`
  Nr. 2 d), `SPEC-411` Nr. 1, `SPEC-428` Nr. 2 und Nr. 3 f), `SPEC-446` Nr. 5, `SPEC-480` Nr. 1 d), Bedrohungsregister,
  `SPEC-057`, `SPEC-085`, `SPEC-280`; zum Abgleich `SPEC-336` Nr. 1 und Nr. 2, `SPEC-348` Nr. 2 bis Nr. 10, `SPEC-251`,
  `SPEC-053`, `SPEC-362`
- Sicht: `ARC-115` bis `ARC-119`, der neue Abschnitt mit vier Diagrammen, die geänderten Zeilen und Kanten
- [ADR-0118](../plan/adr/0118-pruefung-der-nachweisprofile-mit-der-kryptographie-des-jdk.md) und der ADR-Index
- Pläne `slice-536`, `slice-537`, `slice-538`
- `git diff 2271acea1 5ef13f637 -- spec/` und `git merge-tree` des Zweigs gegen `5ef13f637`
- `AGENTS.md` §3 (Hard Rules), Reviewer-Skill §Spec-Review

---

## Lesarten L1 bis L5

| Lesart | Ergebnis |
|---|---|
| L1 Einträge der Installation aus der Konfiguration mit Freigabesignatur eines anderen Principals | Nächstliegend: [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) g) trennt Erstellung und Freigabe, [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) a) verlangt Autorisierung; ein Principal-Vergleich trägt auf Ebene der Installation ohne Mandant. Die Ausführung scheitert an der Reihenfolge der Allowlist (F-1). |
| L2 Eigene Einträge eines Mandanten gelten allein für ihn | Nächstliegend; [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) und b) tragen es, kein Wortlaut verlangt mehr. |
| L3 Selbstausschluss beim Notfallentzug läuft, weist nie ab | Nächstliegend: [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k) kennt als Selbstausschluss das Benennen; ein Notfallentzug benennt niemanden. Die Prüfung hat keine beobachtbare Wirkung (F-25). |
| L4 Abgleich bei jeder Initialisierung, nicht lesbare Ablage lässt sie scheitern | Nächstliegend und gleich dem bestehenden Verhalten der Ablage (`SPEC-411` Nr. 7 und Nr. 8); [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) c) verbietet es ohne Restore-Angabe nicht. |
| L5 Algorithmen, 60 s, 3600 s, 7 Tage vorläufig | Deckt [LH-QA-42](../../spec/lastenheft.md#lh-qa-42--nachweis-der-identitätsnachweise) (Statusalter, Uhrtoleranzen, Rotationsfenster, Algorithmen). Die als fest gesetzten Werte (`SPEC-566`, `SPEC-567`, `SPEC-568`, `SPEC-572`) gehören zu keiner der vier Gruppen und dürfen fest sein. |

## Findings

**Blockierend** sind F-1 bis F-8 (HIGH) und die als „blockiert“ markierten MEDIUM F-10 bis F-14: Widerspruch zum
Lastenheft oder eine Lücke, die ein Bau-Slice raten müsste.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Die Freigabe der Konfiguration der Installation wird bei der Initialisierung gegen die Allowlist der Installation geprüft, die die Anwendung erst nach der Initialisierung übergibt (`AllowlistPort` weist vorher `NOT_INITIALIZED` ab, vor der ersten Übernahme ist der Stand leer); bei der ersten Initialisierung scheitert damit jede Installation mit `TRUST_CONFIGURATION_NOT_APPROVED`, auch eine allein mit OIDC, weil `SPEC-480` Nr. 1 d) die Freigabe für die OIDC-Konfiguration verlangt. Offen ist auch, ob ein Schlüssel ohne `principal` freigeben darf. | [LH-FA-56](../../spec/lastenheft.md#lh-fa-56--providerneutrale-verifikation-und-principal-bindung) f), [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) a) und b), [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) g) | `spec/specification.md` · „einem Schlüssel der Allowlist der Installation (SPEC-336), dessen Principal nicht `createdBy` ist“ (SPEC-554 Nr. 2 a)); „nach jeder Initialisierung und bei jeder Änderung“ (SPEC-336 Nr. 1) | nein — kein Fall prüft die erste Initialisierung mit Freigabe | Reihenfolge zweier Betreiber-Eingänge nicht festgelegt |
| F-2 | HIGH | `entries` liefert allein die Einträge, die für den genannten Mandanten gelten; ein Eintrag, der für den Mandanten nicht gilt, endet daher schon in Schritt c) mit `UNTRUSTED_AUTHORITY`, und Schritt f) (`TENANT_NOT_PERMITTED` nach der Prüfung, Erfassung über `IssuerRejectionPort`) wird nie erreicht. Eine Umsetzung nach Nr. 1 erfasst die Abweisung eines gültig authentisierten Aufrufs am Aussteller nicht im Audit der Installation. | [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) | `spec/specification.md` · „`entries` liefert die Einträge, die für `tenantId` gelten“ (SPEC-549 Nr. 1, Z. 12359) gegen Nr. 2 c) und f) | ja — Vertragsfall `TENANT_NOT_PERMITTED` in `PRV-SC` gegen eine Umsetzung nach Nr. 1 | Filter vor der Prüfung verschluckt eine Abweisung mit Audit |
| F-3 | HIGH | Der Replay-Schutz der Assertion eines Proxys liegt im Speicher je Instanz; ein Replay an eine andere Instanz oder nach einem Neustart innerhalb von `PROXY_ASSERTION_MAX_AGE` wird angenommen. Das Lastenheft sagt die Abweisung eines wiederholt eingespielten weitergeleiteten Aufrufs ohne Einschränkung zu, und [LH-QA-42](../../spec/lastenheft.md#lh-qa-42--nachweis-der-identitätsnachweise) verlangt den Nachweis in jeder weiteren Komposition; die benannte Grenze (THR-104) hebt die Zusage dort auf. | [LH-FA-56](../../spec/lastenheft.md#lh-fa-56--providerneutrale-verifikation-und-principal-bindung) h) und Negative, [LH-QA-42](../../spec/lastenheft.md#lh-qa-42--nachweis-der-identitätsnachweise) | `spec/specification.md` · „mehrere Instanzen teilen ihn nicht“ (SPEC-553 Nr. 1 c), Z. 12473) | ja — `SEC-122` mit zwei Instanzen im Lauf `distributed` | Benannte Grenze hebt eine Zusage auf |
| F-4 | HIGH | Die Trennung von Vorschlag und Freigabe vergleicht Principal und zugeordnete Identität, nicht die Person: Wer über den Principal einer von ihm verantworteten Dienstidentität vorschlägt und mit seinem eigenen freigibt, gibt die eigene Änderung frei. [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k) verlangt für jede Vier-Augen-Regel den Vergleich der Person; `SEC-126` prüft allein „derselben Identität“, und `SPEC-348` Nr. 8 führt keine Vergleichsstelle dafür. | [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k), [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) g) | `spec/specification.md` · „durch einen Principal, dem dieselbe Identität zugeordnet ist (SPEC-346) wie dem vorschlagenden“ (SPEC-554 Nr. 4 b), Z. 12551) | ja — Fall mit Dienstidentität und Verantwortlicher | Vier-Augen-Vergleich auf Identität statt Person |
| F-5 | HIGH | Die Freigabe einer Änderung der Vertrauenskonfiguration steht als neue entscheidende Handlung in der geschlossenen Menge, die [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) abschließend aufzählt; damit gilt für sie die Bedingung einer Identität `PERSON`, die das Lastenheft dort nicht verlangt. In einer Komposition ohne Identitätsverwaltung kann niemand eine Änderung eines Mandanten freigeben, und welcher Fehler dann entsteht, steht nicht fest. | [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j), [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) g), [LH-FA-56](../../spec/lastenheft.md#lh-fa-56--providerneutrale-verifikation-und-principal-bindung) d) | `spec/specification.md` · „Änderung der Vertrauenskonfiguration freigeben“ (SPEC-348 Nr. 1, Z. 20333); „`approve` ist eine entscheidende Handlung (`E`)“ (SPEC-554 Nr. 4 a)) | nein | Spezifikation erweitert eine geschlossene Menge des Lastenhefts |
| F-6 | HIGH | Ein Nachweis gilt höchstens `PROOF_REEVALUATION_INTERVAL` ab `verifiedAt`, danach „gilt der Kontext nicht mehr“ mit `REEVALUATION_DUE`; `ProofVerifier.verify` bekommt aber keinen früheren Kontext, und keine Stelle nennt, wer das Alter des Kontexts prüft und `REEVALUATION_DUE` bildet. Legt der Driving Adapter den Nachweis nicht erneut vor, bleibt ein nach dem Aufbau gesperrtes Zertifikat ohne Ende nutzbar; `SPEC-573` nimmt den Grund aus den Vertragsfällen aus, und kein SEC- oder E2E-Fall prüft die langlebige Verbindung. | [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) g) und Negative (langlebige TLS-Verbindung) | `spec/specification.md` · „sonst gilt der Kontext nicht mehr (`PROOF_REJECTED`, Grund `REEVALUATION_DUE`)“ (SPEC-555 Nr. 6, Z. 12615) | nein — kein Pflichtfall | Handlung ohne Port und ohne Fall |
| F-7 | HIGH | Bei `statusRequired = false` wird ein Nachweis mit falsch signierter Statusantwort angenommen. Das Negative-Kriterium sagt ohne Einschränkung auf Pflichtstatus zu, dass ein manipulierter Statusnachweis zu keiner neuen Freigabe führt; die Spezifikation behandelt die Manipulation wie eine nicht erreichbare Quelle, ohne Lesart. | [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) b) und Negative | `spec/specification.md` · „bei `false` wird der Nachweis angenommen“ (SPEC-555 Nr. 1 c), Z. 12582) | ja — `SEC-123` mit fremder Signatur bei `statusRequired = false` | Manipulation gleich Ausfall behandelt |
| F-8 | HIGH | Wie eine Sperre mit `scope = INSTALLATION` in der Ablage steht, ist offen: `MarkEntry` und `TrustBlock` tragen einen Mandanten, `SPEC-557` Nr. 1 regelt „je Mandant“ allein die Fassungen der Installation, und die Sicht zeichnet „TRUST_BLOCK je Mandant“. Werden die Sperren je beim Aufruf vorhandenem Mandanten abgelegt, fehlt nach einem Restore die Sperre für einen später angelegten Mandanten, für den `SPEC-556` Nr. 3 b) sie zusagt. | [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h) und c) | `spec/specification.md` · „Kategorie `TRUST_BLOCK` mit `markId = blockId`“ (SPEC-557 Nr. 1, Z. 12676); `spec/architecture.md` · „TRUST_BLOCK je Mandant nach dem Commit“ | nein | Ablageform einer mandantenübergreifenden Sperre offen |
| F-9 | MEDIUM | Die Sicht führt `TrustStatePort` in der Tabelle der Verträge zwischen den Modulen, die „keine Driving Ports“ sind; die Spezifikation nennt ihn Driving Port und führt ihn in der Liste der Driving Ports von `SPEC-076`. Signaturstand und Regeln der Driving Adapter folgen je nach Stelle verschieden. | Maintainability (Widerspruch Sicht/Spezifikation) | `spec/architecture.md` · „\| `TrustStatePort` \| `blf-api` \| `blf-security`“ (Z. 386) | ja — `make architecture-check` nach Umsetzung | Port-Art zwischen Straten widersprüchlich |
| F-10 | MEDIUM, blockiert | Für das Profil OIDC bildet allein `Blocked` eine Abweisung; was `Unconfirmed` und `NotPermitted` aus `TrustStatePort.check` für ein Token bedeuten, steht nicht fest, obwohl [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) c) die Annahme eines nicht bestätigten Nachweises verbietet. | [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) c) | `spec/specification.md` · „Ein Token, das eine Sperre nach SPEC-555 Nr. 3 trifft“ (SPEC-091 Nr. 6, Z. 11782) | nein | Ergebnismenge eines Ports nur teilweise abgebildet |
| F-11 | MEDIUM, blockiert | `approve` endet bei scheiternder Ablage mit `ARCHIVE_UNAVAILABLE` an den Aufrufer; die Spezifikation führt den Code als Bootstrap-Fehler, der „keinen Client“ erreicht, und `SPEC-129` hat keine REST-Abbildung dafür. | Maintainability | `spec/specification.md` · „scheitert die Ablage, ist das `ARCHIVE_UNAVAILABLE` ohne Änderung“ (SPEC-554 Nr. 4 c), Z. 12555) gegen „`ARCHIVE_UNAVAILABLE` ist Bootstrap-Fehler“ (Z. 6212) | nein | Fehlerkennung außerhalb ihres deklarierten Kanals |
| F-12 | MEDIUM, blockiert | `SPEC-411` Nr. 1 nimmt die abgeschaltete Ablage von der Pflicht aus, `SPEC-557` Nr. 1 macht `DurableMarkArchive` mit `blf-security-proof` zur Pflicht; ob das Binden bei abgeschalteter Ablage scheitert, ist offen. Ebenso offen ist `approve` in einer Installation allein mit OIDC ohne Eintrag mit Notfallentzug, in der `DurableMarkArchive` keine Pflicht ist, die Freigabe aber „zuerst in die Ablage“ schreibt. | [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h) | `spec/specification.md` · „ist Pflicht, sobald `blf-security-proof` gebunden ist oder ein Eintrag `emergencyRevocation` trägt“ (SPEC-557 Nr. 1, Z. 12680) | nein | Pflicht eines Ports ohne Abgleich mit seiner Ausnahme |
| F-13 | MEDIUM, blockiert | Der Notfallentzug prüft die Systemrolle über `SystemRoleProvider` und soll bei nicht auswertbarer Policy gelingen; `POL-CT-20` behandelt einen Ausfall dieses Providers als `POLICY_UNAVAILABLE`. Was der Notfallentzug bei ausgefallenem Provider tut, steht nicht fest. | [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h) und Negative | `spec/specification.md` · „der Weg gelingt auch bei `POLICY_UNAVAILABLE`“ (SPEC-556 Nr. 2 a)) | nein | Ausfallsemantik einer Vorbedingung offen |
| F-14 | MEDIUM, blockiert | Ohne eingebundene Identitätsverwaltung gibt es `PrincipalIdentity` nicht; die Bedingung nach `SPEC-348` Nr. 2, die der Notfallentzug des Security Officers verlangt, hat dort weder Ergebnis noch Fehlerkennung festgelegt (`IDENTITY_CONTEXT_MISSING` je Aufruf oder `PORT_NOT_CONFIGURED` bei der Initialisierung). | [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h), [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j), [LH-FA-56](../../spec/lastenheft.md#lh-fa-56--providerneutrale-verifikation-und-principal-bindung) d) | `spec/specification.md` · „dann gilt die Bedingung nach SPEC-348 Nr. 2“ (SPEC-556 Nr. 2 a), Z. 12641) | nein | Komposition ohne IAM nicht durchgespielt |
| F-15 | MEDIUM | Schnitt der Pläne: Die Statusprüfung liegt nach §1 beider Pläne bei `slice-537`, aber `slice-538` führt weiter die Mutationen „Statusprüfung bei unbekanntem Status übersprungen“ und „abgelaufener Cache-Eintrag angenommen“, die Achse „Status“ und `SPEC-571`, und `slice-537` hat keine Mutation zur Statusprüfung. `slice-536` übernimmt `SEC-128` und `PROOF_CONFLICT`, die den Prüfweg und die SPIFFE-Profile aus `slice-537` brauchen. | Reviewer-Skill §Prüfungen im Plan- und Code-Review | `docs/plan/planning/open/slice-538-vertrauensanker-widerruf-und-notfallentzug-bauen.md` · „Statusprüfung bei unbekanntem Status übersprungen“ | nein | Verschobener Gegenstand ohne Nachzug der Mutationen |
| F-16 | MEDIUM | Vollständige Zuordnung der Prüfformen: `SEC-121` bis `SEC-128` stehen in keiner Zeile der Kompositionsmatrix `SPEC-053`; `E2E-061` und `E2E-062` fehlen im Satz der verbindlichen Zielabdeckung von `SPEC-085`; `POL-CT-21` bis `POL-CT-23` fehlen in der Tabelle der Vertragsfälle des Policy-Ports. | [LH-QA-42](../../spec/lastenheft.md#lh-qa-42--nachweis-der-identitätsnachweise) | `spec/specification.md` · „Die Szenarien E2E-001 bis E2E-056, E2E-059 und E2E-060 sind verbindliche Zielabdeckung“ (Z. 11285); „`SEC-120` (Hilfsklassen neuer LDAP-Einträge) und“ (Z. 10668) | ja — `make spec-abdeckung` nach Umsetzung | Neue Kennungen nicht in die Sammelstellen eingetragen |
| F-17 | MEDIUM | `SPEC-563` wählt Verfahren (RSA PKCS#1 v1.5 und PSS, ECDSA, Ed25519 für Nachweise, CRL und OCSP) und `SPEC-554` eine Signatur über RFC 8785; `SPEC-251` hat dafür keine Zeile und verweist für die Abweichung allein auf Zeile 3, die der Access-Token-Prüfung gilt. Nach `SPEC-251` lässt eine Festlegung ohne Zeile die Prüfung der Vollständigkeit fehlschlagen. | [LH-FA-56](../../spec/lastenheft.md#lh-fa-56--providerneutrale-verifikation-und-principal-bindung) i), [LH-RB-14](../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) | `spec/specification.md` · „RSA PKCS#1 v1.5 ist die Abweichung von BSI TR-02102-1 nach SPEC-251 Nr. 3“ (Z. 5958) | ja — Vollständigkeitsprüfung nach `SPEC-251` | Kryptographie-Inventar nicht nachgezogen |
| F-18 | MEDIUM | Ein Notfallentzug schreibt die Sperre erst nach dem Commit in die Ablage; geht die Datenhaltung vorher verloren, gilt nach dem Restore der ältere Sperrstand. Das Negative-Kriterium sagt für einen Restore mit älterem Sperrstand ohne Einschränkung „keine neue Freigabe“ zu; die Spezifikation nennt das Fenster als Grenze (THR-103), eine Lesart des Lastenhefts dafür fehlt. | [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) Negative und h) | `spec/specification.md` · „geht die Datenhaltung vorher verloren, fehlt sie nach dem Restore (Grenze, THR-103)“ (SPEC-556 Nr. 4) | nein | Benannte Grenze ohne Lesart des Lastenhefts |
| F-19 | MEDIUM | Die Prüfung der Attestierung (Herkunft, Frische, Bindung, übernommene Eigenschaften) hat keinen benannten Pflichtfall; `PRV-SC` zählt Abweisungsgründe, und eine nicht belegte Attestierung weist nicht ab. Allein die DoD von `slice-537` nennt `SPEC-553` mit Testvektoren. | [LH-FA-56](../../spec/lastenheft.md#lh-fa-56--providerneutrale-verifikation-und-principal-bindung) e) und Negative | `spec/specification.md` · „Fehlt eines davon, entsteht kein `attestation`“ (SPEC-553 Nr. 2 e)) | nein | Kritische Festlegung ohne Pflichtfall |
| F-20 | MEDIUM | `DF-20` nennt den Notfallentzug in mehreren Mandanten weiter mit „Form noch nicht festgelegt“, während `DF-33` ihn mit Form führt. | Reviewer-Skill §Spec-Review (Stand statt Zielbild) | `spec/specification.md` · „der Gegenstand eines Notfallentzugs in mehreren Mandanten (SPEC-300 Nr. 3 f), Form noch nicht festgelegt)“ (Z. 13507) | nein | Rest eines früheren Stands |
| F-21 | LOW | `SPEC-348` Nr. 8 führt keine Vergleichsstelle für die Freigabe der Vertrauenskonfiguration und den Notfallentzug, obwohl Nr. 1 sie als entscheidende Handlungen nennt. | [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k) | `spec/specification.md` · SPEC-348 Nr. 8 Tabelle „Vergleichsstellen“ | nein | Vergleichsstellen-Tabelle unvollständig |
| F-22 | LOW | Falscher Verweis: `TRUST_UNCONFIRMED` entsteht in Schritt e), nicht c). | Maintainability | `spec/specification.md` · „bis dahin ist der Eintrag `TRUST_UNCONFIRMED` (SPEC-549 Nr. 2 c))“ (Z. 12690) | nein | Verweis auf falsche Nummer |
| F-23 | LOW | Die Sicht nennt `ARC-097` „Ablage hinter TB-15“; Ablageort und Adapter sind `ARC-100` und `ARC-102`. | Maintainability | `spec/architecture.md` · „Die Ablage ARC-097 hinter TB-15“ (Abschnitt Nachweisprofile, a)) | nein | Komponentenkennung verwechselt |
| F-24 | LOW | `EMERGENCY_SCOPE_EXCEEDED` steht als `reasonCode`, aber in keiner Tabelle der Codes. | Maintainability | `spec/specification.md` · „`ACCESS_DENIED` mit `reasonCode`“ (SPEC-556 Nr. 2 b), Z. 12644) | nein | Kennung ohne Eintrag in der geschlossenen Menge |
| F-25 | INFO | Die Selbstausschlussprüfung des Notfallentzugs „läuft“ ohne beobachtbare Wirkung; kein Fall kann sie von einer fehlenden unterscheiden. Für die Verifikation. | [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h) | `spec/specification.md` · „Die Selbstausschlussprüfung nach SPEC-348 Nr. 10 läuft“ (Z. 12647) | nein | Zusage ohne beobachtbare Wirkung |
| F-26 | INFO | [ADR-0118](../plan/adr/0118-pruefung-der-nachweisprofile-mit-der-kryptographie-des-jdk.md) ist formal vollständig (Bezug aufwärts, vier Alternativen, Trigger, Fitness Function) und `Proposed`; die drei Pläne bauen auf ihr. Vor dem Start von `slice-537` gehört sie angenommen. | `AGENTS.md` §3.5 | `docs/plan/adr/0118-pruefung-der-nachweisprofile-mit-der-kryptographie-des-jdk.md` · „**Status:** Proposed“ | nein | ADR vor Bau nicht angenommen |
| F-27 | INFO | Abgleich mit `main` `5ef13f637`: zwei Textkonflikte (Tabelle der Konstanten nach `SPEC-539`, letzte Historie-Zeile), beide durch Behalten beider Seiten lösbar; keine doppelte Nummer (`main` bis `SPEC-546`, Zweig ab `SPEC-547`); kein inhaltlicher Konflikt mit `SPEC-224`, `SPEC-227`, `SPEC-346`, `SPEC-348` Nr. 1 und Nr. 8, `SPEC-202` und `THR-025`. | Maintainability | `spec/specification.md` · Zeile `SPEC-546` auf `main` | ja — `git merge-tree` | Merge mit Textkonflikt ohne Inhaltskonflikt |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Decken-Regel in `spec/specification.md` und `spec/architecture.md` (neue und geänderte Zeilen, Historie) | geprüft, ohne Befund: keine ADR, kein Slice, keine Welle, kein CR, kein Commit-Hash |
| Sicht meilensteinfrei, keine eigene Anforderung unter `ARC-115` bis `ARC-119` | geprüft, ohne Befund |
| Kanten der vier neuen Diagramme gegen `SPEC-549` Nr. 2, `SPEC-556` Nr. 2 und Nr. 3, `SPEC-557` | geprüft, Befund allein F-8 (Ablage je Mandant) |
| Eindeutigkeit von `THR-101` bis `THR-107`, `SEC-121` bis `SEC-128`, `E2E-061`, `E2E-062`, `TB-20`, `TB-21`, `DF-31` bis `DF-33`, `A-21`, `ARC-115` bis `ARC-119`, `SPEC-547` bis `SPEC-573` | geprüft, ohne Befund; je einmal definiert, auf `main` nicht vergeben |
| Ausgang je Bedrohung `THR-101` bis `THR-107` | geprüft: jede mit Gegenmaßnahme und SEC-Fall; Restrisiken von THR-103 und THR-104 siehe F-18 und F-3 |
| Zahl der Vertragsfälle `PRV-SC-01` bis `PRV-SC-24` gegen die Gründe von `SPEC-558` und die drei Grenzen | geprüft, ohne Befund: 18 Gründe ohne `REEVALUATION_DUE` und `LIMIT_EXCEEDED` plus sechs Grenzfälle |
| Notfallentzug gegen die vier Reichweite-Kriterien von [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) (`SEC-125`, `EMR-SC`) | geprüft, ohne Befund |
| Namensräume und Migration der OIDC-Zuordnungen (`SPEC-548`) gegen [LH-FA-56](../../spec/lastenheft.md#lh-fa-56--providerneutrale-verifikation-und-principal-bindung) d) und g) | geprüft, ohne Befund |
| Grenzen nach [LH-FA-15](../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) c) (`SPEC-559` bis `SPEC-562`) | geprüft, ohne Befund |
| [ADR-0118](../plan/adr/0118-pruefung-der-nachweisprofile-mit-der-kryptographie-des-jdk.md) gegen die Ziel-Form (Bezug aufwärts, Alternativen, Trigger, Fitness Function) | geprüft, ohne Befund außer F-26 |
| `docs/plan/adr/README.md` (Indexzeile 0118) | geprüft, ohne Befund |

Nicht geprüft: die beiden CR-Dateien unter `docs/plan/cr/` (das Lastenheft ist die maßgebliche Quelle) und die
Normtexte selbst (RFC, SPIFFE) über die Zuordnung hinaus.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 8 |
| MEDIUM | 12 |
| LOW | 4 |
| INFO | 3 |

**Finding-Klassen dieses Laufs:** Reihenfolge zweier Betreiber-Eingänge nicht festgelegt · Filter vor der Prüfung
verschluckt eine Abweisung mit Audit · Benannte Grenze hebt eine Zusage auf · Vier-Augen-Vergleich auf Identität statt
Person · Spezifikation erweitert eine geschlossene Menge des Lastenhefts · Handlung ohne Port und ohne Fall ·
Manipulation gleich Ausfall behandelt · Ablageform einer mandantenübergreifenden Sperre offen · Port-Art zwischen
Straten widersprüchlich · Ergebnismenge eines Ports nur teilweise abgebildet · Fehlerkennung außerhalb ihres
deklarierten Kanals · Pflicht eines Ports ohne Abgleich mit seiner Ausnahme · Ausfallsemantik einer Vorbedingung offen ·
Komposition ohne IAM nicht durchgespielt · Verschobener Gegenstand ohne Nachzug der Mutationen · Neue Kennungen nicht in
die Sammelstellen eingetragen · Kryptographie-Inventar nicht nachgezogen · Benannte Grenze ohne Lesart des Lastenhefts ·
Kritische Festlegung ohne Pflichtfall · Rest eines früheren Stands · Vergleichsstellen-Tabelle unvollständig · Verweis
auf falsche Nummer · Komponentenkennung verwechselt · Kennung ohne Eintrag in der geschlossenen Menge · Zusage ohne
beobachtbare Wirkung · ADR vor Bau nicht angenommen · Merge mit Textkonflikt ohne Inhaltskonflikt

## Verdikt

**Merge-blockierend:** ja. F-1 bis F-8 widersprechen dem Lastenheft oder lassen eine Schutzwirkung offen, F-10 bis F-14
sind Lücken, die ein Bau-Slice raten müsste; die Pläne `slice-536` bis `slice-538` sagen „Die Spezifikation legt alles
fest“, und das trifft an diesen Stellen nicht zu. F-5, F-7 und F-18 brauchen eine Lesart des Architekten oder einen
Antrag nach [MR-006](../../harness/conventions/MR-006-change-requests-im-repository.md); die übrigen sind Präzisierungen
der Spezifikation. F-9 und F-15 bis F-24 blockieren nicht und gehen an den Verfasser oder einen Folge-Slice; F-15 gehört
vor den Start von `slice-537`.

**Übergabe:** Findings gehen an den Architekten als Verfasser von Spezifikation und Sicht und an den Planner für F-15;
die Finding-Klassen gehen in die Closure-Notiz des Slice, der das Zielbild schließt. Eine gezielte Nachschau prüft die
Korrektur der HIGH und der blockierenden MEDIUM.
