# Review-Report: CR dynamische BLF-Policy und CR kryptografische Identitätsnachweise — 2026-12-13

**Review-Art:** Plan/Dokument (Spec-Review nach MR-005, ohne Diff) — die beiden Anträge gegen Lastenheft,
Spezifikation, Entscheidungen und die Form der Change Requests (MR-006). Die DoD gibt es nicht; ein Antrag ist keine
Quelle.

**Gegenstand:** `docs/plan/cr/CR-dynamische-blf-policy.md` (Policy-CR) und
`docs/plan/cr/CR-kryptografische-identitaetsnachweise.md` (Security-CR), beide untracked in `main`, Status
„Vorgeschlagen“. Vergleichsbasis: `docs/plan/cr/CR-fachdomaenenunabhaengige-provisionierung.md` (Provisionierungs-CR).

**Skill:** `.harness/skills/reviewer.md` @ Version 12 (Abschnitt Spec-Review, sinngemäß; Gebiet = die Kennungen der
Folgeänderungs-Tabellen)
**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-13

**Eingangs-Kontext:**

- [MR-006](../../harness/conventions/MR-006-change-requests-im-repository.md): Ein CR ist ein Antrag, kein Rang der
  Source Precedence.
- `spec/lastenheft.md`: [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) samt
  Akzeptanzkriterien, [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) bis g),
  [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen),
  [LH-QA-01](../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik),
  [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
  [LH-QA-14](../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler),
  [LH-RB-07](../../spec/lastenheft.md#lh-rb-07--authentisierung-über-oidc),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten), §1 (Ablage außerhalb der
  Datenhaltung) und §5 (globale Out-of-Scope-Punkte)
- `spec/specification.md`: `SPEC-382`, `SPEC-385`, `SPEC-388` (Stichproben); `SPEC-341` und `SPEC-345` gelesen, ohne
  Berührung
- [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md),
  [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md)
- Build-Dateien von `blf-policy` und `blf-security` (Aussage des Security-CR, keine direkte IAM-Abhängigkeit: bestätigt)

**Budget:** Zwei Anträge, rund 480 Zeilen; ein Lauf, kein Folgelauf. Nicht geprüft: der Wortlaut von
[LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-15](../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz),
[LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation),
[LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) über den
Titel hinaus (nur als „fehlt in der Tabelle“ geführt); `SPEC-386` bis
`SPEC-388` jenseits der Stichproben.

**Verdikt: annehmbar mit Änderungen.** Zwei HIGH sind Lücken in der Folgeänderungs-Tabelle (ein Satz je Antrag behebt
sie); keine Abschwächung der in Frage 2 genannten Zusagen. Kein Widerspruch zu einer Accepted-ADR, den ein Antrag nicht
durch eine Folge-ADR auflösen dürfte.

---

## Findings

### HIGH

**H1 — Security-CR widerspricht [LH-RB-07](../../spec/lastenheft.md#lh-rb-07--authentisierung-über-oidc) und einem
globalen Out-of-Scope-Punkt und nennt beide nicht**

- `kategorie`: HIGH
- `quelle`: [LH-RB-07](../../spec/lastenheft.md#lh-rb-07--authentisierung-über-oidc), Lastenheft §5,
  [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) Beschreibung
- `pfad`: `CR-kryptografische-identitaetsnachweise.md` · „Unterstützte Nachweisprofile umfassen OIDC-Access-Tokens,
  X.509-Client-Authentisierung mit mTLS, SPIFFE X.509-SVID und SPIFFE JWT-SVID“; Tabelle „## 3. Folgeänderungen“
  (kein Eintrag [LH-RB-07](../../spec/lastenheft.md#lh-rb-07--authentisierung-über-oidc), kein Eintrag §5)
- `befund`: [LH-RB-07](../../spec/lastenheft.md#lh-rb-07--authentisierung-über-oidc) gibt als Randbedingung vor
  „Authentisierung erfolgt über OpenID Connect (OIDC)“, und §5 sagt
  „Keine eigene Anmeldung … Aufrufer authentisiert es über die Tokens eines Identity Providers außerhalb des
  Frameworks ([LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung))“. Nach Annahme der
  Profile mTLS und SVID stünde das Lastenheft gegen sich: Wer
  [LH-RB-07](../../spec/lastenheft.md#lh-rb-07--authentisierung-über-oidc) liest,
  baut allein OIDC, wer [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) neu liest,
  vier Profile. Weder [LH-RB-07](../../spec/lastenheft.md#lh-rb-07--authentisierung-über-oidc) noch der §5-Punkt noch
  die Beschreibung
  von [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) („über OIDC-Access-Tokens“)
  steht als Änderungsauftrag da; auch eine neue Randbedingung für die
  Protokollprofile fehlt (siehe M9).
- `verifizierbar`: ja (Durchsicht der Folgeänderungs-Tabelle gegen `grep OIDC spec/lastenheft.md`)
- `klasse`: Folgeänderung lässt betroffene Anforderung aus (Randbedingung und globaler Ausschluss)

**H2 — Policy-CR widerspricht „ohne zweiten Datenbestand“ und „kein eigener Rechtespeicher“ und sagt nicht, wo sein
Zustand liegt**

- `kategorie`: HIGH
- `quelle`: [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a), Lastenheft §5 (Punkt „Kein
  eigener Autorisierungsserver und kein eigener Rechtespeicher“),
  `SPEC-382` Nr. 1 („führt keinen eigenen Datenbestand“)
- `pfad`: `CR-dynamische-blf-policy.md` · „Für fortdauernde Zugriffe werden Entscheidung, Zugriffskorrelation,
  relevante Abhängigkeiten, Gültigkeit und zuständiger Enforcement Point nachvollziehbar geführt“; „Ereignisse werden
  dauerhaft und wiederaufnehmbar verarbeitet“; „Quellen besitzen eine stabile Kennung … versionierten
  Konfigurationsstand“
- `befund`: Entscheidungsregister, Abhängigkeitsindex, Signalstand, Quellenregister und dauerhafte Ereignisverarbeitung
  sind persistenter Zustand. [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) und §5 sagen für
  die ausgelieferte Policy „im Prozess der Anwendung … ohne
  zweiten Datenbestand“ und schließen „wählbare Konsistenzstufen“ aus; der CR nennt dagegen „Offline-Nutzung“ und
  ein „Konsistenzmodell“ (§6, §7). Der CR lässt offen, ob der Zustand in der Datenhaltung der Installation liegt
  (dann kein zweiter Bestand) oder daneben; die Folgeänderung zu
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) sagt nur „Generische Auswertung von
  IAM-Fachsemantik trennen“, §5 fehlt.
- `verifizierbar`: nein (Antragstext; die Auflösung entscheidet der Auftraggeber)
- `klasse`: Folgeänderung lässt betroffene Anforderung aus (globaler Ausschluss, Datenbestand)

### MEDIUM

**M1 — Zwischenspeicherungsverbot und befristete Entscheidung: Geltungsbereich offen**

- `kategorie`: MEDIUM · `quelle`: [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) und f),
  [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md) Nr. 3
- `pfad`: `CR-dynamische-blf-policy.md` · „Ein bereits begonnener Zugriff kann bis zur wirksamen Einschränkung
  fortbestehen; diese Grenze ist dokumentiert“; „bestehende Freigaben enden spätestens an ihrer konservativen
  Gültigkeitsgrenze“
- `befund`: [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) verlangt von jeder Umsetzung des
  Ports „keine Zwischenspeicherung verzögert einen Entzug“,
  [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md) Nr. 3 hält „nichts außer dem … Modell … über eine
  Entscheidung bzw. Seite hinaus“. Eine mit Gültigkeitsgrenze
  ausgestellte Entscheidung, die ein PEP bis zur Grenze verwendet, ist für den Entzug eines Rechts während der
  Restlaufzeit genau das. Der CR sagt „neue Entscheidungen verwenden den wirksamen Stand“, nimmt aber die ausgestellte
  Entscheidung nicht ausdrücklich von der Zusage aus; zwei Umsetzungen lesen a) verschieden.
- `verifizierbar`: nein · `klasse`: Ausnahme von einer Zusage unausgesprochen

**M2 — Zwei Aktualitätssemantiken für dasselbe berechnete Attribut, „extern“ nicht definiert**

- `kategorie`: MEDIUM · `quelle`: [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) f),
  [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung)
- `pfad`: `CR-dynamische-blf-policy.md` · „Ein alter berechneter Wert darf bei externen Entscheidungen nicht über seine
  nachgewiesene Aktualitätsgrenze hinaus als gültiger Sicherheitsnachweis dienen“
- `befund`: Ein Bedingungsattribut sieht nach [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) f)
  bis zum Abschluss der Neuberechnung den bisherigen Wert; der
  CR verlangt für „externe Entscheidungen“ das Gegenteil, verbietet aber einen zweiten Regelinterpreter. Welche
  Anfrage extern ist (Aufruferkennung, Komposition, Ressourcentyp), steht nicht da; dieselbe Policy ergäbe je Lesart
  verschiedene Ergebnisse.
- `verifizierbar`: nein · `klasse`: Begriff mit Schutzwirkung nicht definiert

**M3 — Ausnahme von Deny-by-default für Schutzoperationen ohne benannten Berechtigungsweg**

- `kategorie`: MEDIUM · `quelle`: [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) und g),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) und k),
  [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog)
- `pfad`: Policy-CR · „Eng begrenzte, separat autorisierte und auditierte Schutzoperationen bleiben bei Ausfall
  gewöhnlicher Policy möglich“ (Neubewertung k)) und „Sicherheitsentzüge werden nicht durch fehlende gewöhnliche
  Policy-Erlaubnis blockiert, soweit ausdrücklich als Schutzmaßnahme autorisiert“ (d)); Security-CR · „Separat
  autorisierte, auditierte Notfallentzüge bleiben ohne gewöhnliche Policy möglich“ (Widerruf h))
- `befund`: [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) führt die Wege ohne Erlaubnis der
  Policy abschließend auf. Die beiden CR ergänzen einen Weg,
  ohne zu sagen, wer „separat autorisiert“ (Systemrolle? Berechtigung des Sicherheitskontexts?), ob die
  Vier-Augen-Regel und die Selbstausschlussregeln gelten und welche Aktion im geschlossenen Aktionssatz
  ([LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog))
  dafür steht. Ein Weg an der Policy vorbei ohne benannte Autorisierung ist eine Vertrauensgrenze ohne Ausgang. Beide
  CR beanspruchen den Weg; keiner führt ihn (siehe M6).
  [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) steht in keiner
  Folgeänderungs-Tabelle, obwohl
  „Registrierung, Änderung, Sperrung“ von Quellen und Ankern „berechtigt“ sein sollen.
- `verifizierbar`: nein · `klasse`: Weg ohne Berechtigungsweg

**M4 — Restore-Vertrag: Sperrobjekt verschieden, Verhältnis zu RTO und zur vorhandenen Ablage ungeklärt**

- `kategorie`: MEDIUM · `quelle`: [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit)
  b), Lastenheft §1 („Ablage außerhalb der Datenhaltung“),
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
- `pfad`: Security-CR · „Nach Restore ist die aktuelle autoritative Vertrauenskonfiguration einschließlich
  Sperrständen vor neuen Freigaben zu bestätigen; andernfalls keine neue Authentisierung im betroffenen Bereich“ (c));
  Policy-CR · „Ohne nachweislich aktuellen Stand … keine neuen betroffenen Freigaben“ (j))
- `befund`: Drei Anträge führen einen Restore-Schutz (Provisionierung, Policy, Security). Der Policy-CR sperrt
  Freigaben, der Security-CR sperrt schon die Authentisierung, obwohl h) „gemeinsamer Wiederanlaufvertrag“ sagt. Ohne
  verfügbaren Nachweis kann sich dann auch der Betreiber im Bereich nicht authentisieren, der den Nachweis bestätigen
  oder den Notfallentzug auslösen soll; die RTO von einer Stunde nach
  [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) b) steht daneben ohne Aussage.
  Weder
  Policy- noch Security-CR nennen die bestehende Ablage außerhalb der Datenhaltung (der Provisionierungs-CR nennt sie);
  ein „unabhängiger autoritativer Stand“ ohne Bezug lädt zu einer zweiten Ablage ein.
- `verifizierbar`: nein · `klasse`: Wiederanlauf-Vertrag mehrfach und uneinheitlich geführt

**M5 — Folgeänderungs-Tabellen unvollständig (Vollständige Zuordnung)**

- `kategorie`: MEDIUM · `quelle`: Skill „Vollständige Zuordnung“
- `pfad`: Policy-CR „## 4. Folgeänderungen“; Security-CR „## 3. Folgeänderungen“
- `befund`: Ein betroffener Text ohne Änderungsauftrag. Policy-CR:
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) und
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) (dauerhafte, wiederaufnehmbare
  Ereignisverarbeitung, Duplikate),
  [LH-FA-15](../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz)
  (deterministische Grenzen in jeder Komposition; Pull-Adapter und
  Zeitgrenzen), [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) und
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) (Evidenz, Erklärung, historische
  Entscheidungen mit personenbezogenen Rohdaten),
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) und
  [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität)
  (Isolation und Audit-Integrität der neuen Register),
  [LH-QA-03](../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz) (Telemetrie ohne Secrets),
  [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) (neue Aktionen), Lastenheft §5 (H2),
  [LH-FA-27](../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen) (öffentliche
  API). Security-CR: [LH-RB-07](../../spec/lastenheft.md#lh-rb-07--authentisierung-über-oidc) und §5 (H1),
  [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete)
  (die zugelassenen Freigabeschlüssel sind ebenfalls kryptografische Vertrauensanker; „ausschließlich durch den
  gemeinsamen Security-Vertrag verwaltet“ nach Policy-CR Trust g) lässt offen, ob sie gemeint sind),
  [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog),
  [LH-FA-27](../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen),
  [LH-FA-15](../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz),
  [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
  [LH-QA-03](../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz). Umgekehrt nennt die Tabelle
  [LH-FA-17](../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases) und
  [LH-QA-16](../../spec/lastenheft.md#lh-qa-16--veröffentlichungsqualität-und-kompatibilität) (Policy), die
  nichts ändern müssen, ohne Auftrag.
- `verifizierbar`: ja (Abgleich Tabelle gegen die Querverweise der Zusagen) · `klasse`: Folgeänderung lässt
  betroffene Anforderung aus

**M6 — Grenze der beiden Anträge: gemeinsame Änderungsziele ohne Reihenfolge, Notfallweg ohne Eigentümer**

- `kategorie`: MEDIUM · `quelle`: Maintainability (zwei Anträge, ein Lastenheft)
- `pfad`: beide Folgeänderungs-Tabellen ·
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen),
  [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
  [LH-QA-15](../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
  [LH-QA-16](../../spec/lastenheft.md#lh-qa-16--veröffentlichungsqualität-und-kompatibilität)
- `befund`: Beide Anträge ändern dieselben Anforderungen, und der Provisionierungs-CR ändert
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
  und [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit)
  ebenfalls. Die Annahmereihenfolge und wer die Überschneidung
  ([LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a):
  Aussteller-Mandanten-Liste für Aussteller
  im Security-CR, für Quellen im Policy-CR) zusammenführt, steht nirgends. Die Zuständigkeitsgrenze selbst ist
  sauber gezogen (Security allein Vertrauensanker und Identitätsnachweise, Trust autorisiert Aussagen); der
  Notfallentzug (M3) liegt auf beiden Seiten. Die Wiederanlauf-Verträge widersprechen sich im Wortlaut nicht,
  sperren aber verschiedene Gegenstände (M4).
- `verifizierbar`: nein · `klasse`: Überlappende Änderungsaufträge ohne Ordnung

**M7 — Normativer Text verweist auf andere Anträge**

- `kategorie`: MEDIUM · `quelle`: Modul 3 (Decken-Regel), MR-006
- `pfad`: Policy-CR · „Die Verifikation kryptografischer Identitätsnachweise ist Gegenstand des begleitenden
  Security-CR“ (Trust-Infrastruktur, Beschreibung) und „dem gemeinsamen Security-Vertrag“ (g)); Security-CR ·
  „gemäß begleitendem PDP-CR“ (d)), „gemeinsamen Wiederanlaufvertrag des PDP-CR“ (h)); Policy-CR · „dem generischen
  Provisionierungsvertrag“ (Neubewertung k))
- `befund`: Übernähme man die Beschreibungen in das Lastenheft, nennte es einen Antrag, der keine Quelle ist und keine
  `LH-*`-Kennung trägt: Verstoß gegen die Decken-Regel (dann HIGH). Die beiden Anträge benennen sich zudem
  verschieden („Security-CR“, „PDP-CR“) und verlinken einander nicht; der Provisionierungs-CR nennt keinen der beiden.
  Die Anträge vergeben noch keine `LH-FA-<NN>`; ein Verweis kann erst bei Annahme auflösen.
- `verifizierbar`: ja · `klasse`: Verweis auf Antrag im normativen Wortlaut

**M8 — Akzeptanzkriterien fehlen für Zusagen mit Schutzwirkung**

- `kategorie`: MEDIUM · `quelle`: Skill Prüffrage 4,
  [LH-QA-01](../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik)
- `pfad`: siehe Liste
- `befund`: Ohne Kriterium (Happy/Boundary/Negative) stehen:
  - Policy-CR Sicherheitsinformationen e): Pflichtauflagen nach Art (Vorbedingung, fortlaufend, nachgelagert,
    Ereignismaßnahme); Ausfall einer fortlaufenden Bedingung löst die Einschränkung aus; nachgelagerter Nachweis fehlt =
    Verletzung. Das Negative „PEP kann Aufzeichnung nicht erzwingen“ deckt nur die Vorbedingung.
  - Policy-CR Trust: Selbstfreigabe (Quelle erweitert eigene Grenzen, a)), Offline-Nutzung erlaubt gegen verlangte
    Live-Prüfung (h)), Testkit für unabhängige Adapter (f)).
  - Policy-CR Neubewertung: Lebenszyklus mit Quarantäne und Eskalation (i)), PEP-Authentisierung und fremder PEP (c)),
    Schutzoperation bei Policy-Ausfall darf keine Rechte erweitern (k)), Restore ohne verfügbaren Nachweis (j)).
  - Policy-CR Zugriffsentscheidung: nicht zusammenführbare Eingabestände (d)), historische Entscheidung mit gelöschter
    Evidenz (g)), Selbsterhöhung (e)).
  - Security-CR Profile: Algorithmus-Downgrade, Profilverwechslung, JWT-SVID als Besitznachweis, Proxy-Replay
    (Negative nennt nur „gefälschter Proxy-Header“), Migration bestehender OIDC-Zuordnungen (g)), widersprüchliche
    Mehrfachnachweise (g)).
  - Security-CR Widerruf: Notfallentzug gegen reguläre Rotation (f)), langlebige TLS-Verbindung (g)), keine Secrets in
    Audit und Fehlerantworten (e)).
- `verifizierbar`: ja · `klasse`: Zusage ohne Prüfform

**M9 — Randbedingungen des Auftraggebers stehen als funktionale Zusage**

- `kategorie`: MEDIUM · `quelle`: Modul 3 (Randbedingung `LH-RB`),
  [LH-RB-07](../../spec/lastenheft.md#lh-rb-07--authentisierung-über-oidc)
- `pfad`: Security-CR · „Die verpflichtenden Profile werden gegen dokumentierte normative Fassungen geprüft: … RFC 9068
  …, RFC 8725, RFC 5280, RFC 8446 …, SPIFFE“ (Profile f)); Policy-CR, kein Eintrag
- `befund`: Protokolle und Standards (mTLS, TLS 1.3, X.509-Pfadprüfung nach RFC 5280, SPIFFE, CRL/OCSP) sind
  Vorgaben des Auftraggebers wie [LH-RB-07](../../spec/lastenheft.md#lh-rb-07--authentisierung-über-oidc) bis
  [LH-RB-09](../../spec/lastenheft.md#lh-rb-09--ldap-v3-standard), mit Nachweis; hier stehen sie unter einer `LH-FA`
  ohne
  Nachweisform. Fehlende `LH-RB`: Standards der Identitätsnachweise (Security); für die Policy keiner für die Form
  eingehender Sicherheitsinformationen, und
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) und
  [LH-RB-14](../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) (DSGVO, BSI) sind nicht als
  betroffen genannt.
- `verifizierbar`: nein · `klasse`: Randbedingung als funktionale Zusage

**M10 — Verantwortung für den Besitznachweis der Verbindung offen; Out-of-Scope ohne Abgrenzung**

- `kategorie`: MEDIUM · `quelle`:
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
  (kein Netzwerkdienst), Lastenheft §5 (keine eigene Anmeldung)
- `pfad`: Security-CR · „Bei verbindungsgebundenen Nachweisen wird der Besitz des privaten Schlüssels an der
  tatsächlichen Verbindung bzw. dem Aufruf nachgewiesen“ (a) bis c)); Out-of-Scope-Block endet bei „Workload-
  Attestierungsdienst und Certificate Lifecycle Governance“
- `befund`: Das Framework ist eine Bibliothek ohne Server. Wer die TLS-Verbindung terminiert, den Handshake prüft und
  das Ergebnis liefert (Adapter der Anwendung oder Framework), steht weder im Antrag noch unter Out-of-Scope. Ein
  Lauf legt die Grenze beim Bauen fest.
- `verifizierbar`: nein · `klasse`: Systemgrenze nicht benannt

**M11 — Qualitätsanforderungen ohne Zielwert und ohne Eigentümer des Zielwerts**

- `kategorie`: MEDIUM · `quelle`: Skill Prüffrage 4 (Messmethode),
  [LH-QA-14](../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler)
- `pfad`: Policy-CR · Tabelle „## 5“ Zeilen „Entscheidungslatenz“, „Invalidierung“, „Resilienz“, „Audit“; Security-CR ·
  Tabelle „## 4“ Zeilen „Leistung“, „Datenschutz“, „Resilienz“
- `befund`: Die Zeilen nennen Testarten, aber keine Messmethode mit Schwelle oder Entscheidungsregel (etwa „Perzentile
  messen“, „Prüfung von Audit … auf unzulässige Nachweisinhalte“, anders als
  [LH-QA-03](../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz) mit synthetischen Secrets und
  null Treffern). Die Zielwerte sind „vor verbindlicher Abnahme festzulegen“ — dass nichts erfunden wird, ist richtig;
  aber nirgends steht, wer sie wann festlegt und dass die Abnahme ohne sie nicht erfolgt. Die Auswertungsgrenzen der
  neuen Kontextbedingungen und Auflagen
  ([LH-QA-14](../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler): Schritte, Datenvolumen) fehlen
  als Messzeile.
- `verifizierbar`: ja · `klasse`: Qualitätsanforderung ohne Messmethode

**M12 — Besitzstand der Schlüssellänge: neue Profile ohne Untergrenze**

- `kategorie`: MEDIUM · `quelle`: [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) i)
- `pfad`: Security-CR · „Zulässige Algorithmen innerhalb der verbindlichen Nachweisprofile“ (§6, offene Entscheidung)
- `befund`: [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) i) nimmt kein Token mit
  RSA-Schlüssel unter 3000 Bit an, je Aussteller nie unter 2048. Für X.509
  und JWT-SVID gibt es keine Untergrenze; der CR verschiebt die Algorithmen auf später, ohne zuzusagen, dass sie nicht
  schwächer sind als die für OIDC geltende. Eine Schwächung der OIDC-Zusage selbst ist das nicht (siehe
  Negativbefunde), aber ein neuer Pfad, der dieselbe Grenze unterläuft.
- `verifizierbar`: ja · `klasse`: Neue Profile ohne Mindeststärke

### LOW

- **L1 — Zusage „Aufzeichnung“ im Happy Path.** Policy-CR, Sicherheitsinformationen, Happy Path „befristete Erlaubnis
  mit verpflichtender Aufzeichnung“. §5 schließt „Sitzungsaufzeichnung“ aus (kein Privileged Access Management); der CR
  sagt, dass der PEP die Auflage durchsetzt. Ein Satz im Antrag, dass §5 unberührt bleibt, vermeidet die Lesart
  als Funktion. `klasse`: Begriff nahe einem Ausschluss.
- **L2 — Verweisform.** Der Policy-CR verlinkt [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)/51
  usw. wie der Provisionierungs-CR; der Security-CR zitiert
  „blf-security und blf-security-oidc“ als Bestand (Aussage des §1, Build-Dateien geprüft, bestätigt) — ein Bestandssatz
  im Antrag altert; das Lastenheft führt ihn nicht. `klasse`: Stand statt Zielbild im Antragstext.
- **L3 — Überschriftenform.** Der Policy-CR trägt `Änderungsart` im Kopf, der Security-CR nicht; kein Ablageverstoß,
  die Dateien folgen MR-006 (Titel statt Kennung, Status in der Datei).

### INFO

- **I1 — ADR-Folge.** Der „Port-Ergebnis-Satz“ von [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md) Nr. 1 ist
  geschlossen (`ALLOW`, `DENY`, `HIDE`, `FAILED`); ein „bedingtes Ergebnis“, Gültigkeitsgrenze und Auflagen
  (`SPEC-382` Nr. 1, `PolicyDecision`) brauchen eine Folge-ADR mit `Supersedes`. Als Fortschreibung der Spezifikation
  ist das zulässig; kein Widerspruch, solange der CR nicht die Port-Form vorgibt.
  [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) (Änderungen zu eigenen
  Gunsten) wird nicht berührt.
- **I2 — Konfliktauflösung der Signale.** Trust c) „Konfliktauflösung“ deklarativ je Regel: Der Antrag sagt nicht,
  dass sie den Vorrang ausdrücklicher Verbote ([LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) c))
  nicht umkehrt; im Text „kein zweiter Interpreter“ liegt es
  nahe, ausdrücklich ist es nicht.
- **I3 — [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) f).** Neue Signale gelten als
  aufrufabhängige Regeln, wenn sie vom Kontext des Aufrufs stammen; der CR
  sagt „f) und g) bleiben gültig“, ohne die Signale unter die Liste (Sicherheitskontext, Zeit) zu stellen.
- **I4 — Provisionierungs-CR.** Er verweist nicht auf die beiden neuen Anträge; Policy-CR und Provisionierungs-CR
  treffen sich bei „Sicherheitsentzug“ und Restore (M4).

---

## Antworten auf die Fragen

1. **Widerspruch zu Spezifikation und Entscheidungen.** Keine Festlegung in `SPEC-382` bis `SPEC-388`, `SPEC-341`,
   `SPEC-345` legt Vorrang, Gültigkeit, Auflagen, Aktualität oder Invalidierung anders fest, als der CR beantragt: Die
   Spezifikation kennt weder Gültigkeitsgrenze noch Auflagen noch laufende Neubewertung. Reibungspunkte sind
   [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md) Nr. 3 („nichts … über eine Entscheidung … hinaus
   gehalten“, M1) und die geschlossene Ergebnismenge
   ([ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md) Nr. 1, I1); beides löst eine Folge-ADR, kein Widerspruch
   zum Antrag. `SPEC-382` Nr. 1 b) (Ausfall gilt
   als `FAILED`, nicht gehalten) stützt die Fail-closed-Zusagen des CR.
2. **Abschwächung.** Keine der genannten Zusagen schwächt der Antrag ab, jeder bekräftigt sie ausdrücklich.
   [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) a) bis d): Principal aus Aussteller
   und Kennung, eine Identität je Mandant, Zuordnung maßgeblich — vom
   Security-CR in d) und g) gehalten;
   [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a): Mandantenbindung für
   alle Profile (Security d), h)); [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) c),
   f), g): Policy-CR b), Trust h), Neubewertung b);
   [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) f), g): Policy-CR b), d);
   [LH-QA-01](../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik),
   [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
   [LH-QA-14](../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler):
   genannt. Die Spannungen liegen im Geltungsbereich, nicht im Wortlaut: M1, M2, M3, M12.
3. **Lücken und Prüfbarkeit:** M5, M8, M11.
4. **Grenze der Anträge:** M3, M4, M6, M7, I4. Dieselbe Zuständigkeit beanspruchen sie nur beim Notfallentzug (M3);
   die Verweise stimmen inhaltlich („Security allein Vertrauensanker“ gegenüber „Trust autorisiert Aussagen“), aber
   nicht in der Benennung (M7).
5. **Spec-Straten.** Bis auf Einzelstellen Lastenheft-Ebene. Spezifikations- bzw. ADR-Inhalt im Antrag:
   Lebenszyklus-Zustandsnamen und Wiederholungs-/Quarantäne-Regeln (Policy-CR Neubewertung i)), „eindeutige monotone
   Ordnungssemantik“ (h)), `blf-policy`-Modulliste und Abhängigkeitsindex in §1 und §6 (als Bestand und Folgearbeit
   ausdrücklich der Spezifikation und den ADRs zugewiesen, kein Verstoß). Der Zuschnitt von Modulen („Open PKI“) steht
   im Security-CR §6 als Entscheidung; sie gehört in eine ADR, nicht ins Lastenheft. Alle Algorithmen und Defaults
   sind ausgespart („keine erfundenen Zielwerte“).
6. **Out-of-Scope und `LH-RB`.** Die Out-of-Scope-Blöcke sind je Anforderung vorhanden, aber unvollständig bei der
   Verbindungs-Terminierung (M10) und dem Verhältnis zu §5 (H2, L1). `LH-RB` fehlen (M9, H1).

## Negativbefunde (geprüft, ohne Befund)

- `docs/plan/cr/CR-dynamische-blf-policy.md`: Prinzip „Deny bei fehlender Information“ gegen
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) c) — kein Befund;
  Mandantentrennung gegen [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) —
  kein Befund.
- `docs/plan/cr/CR-kryptografische-identitaetsnachweise.md`: Principal-Zuordnung gegen
  [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) a) bis d), g), h);
  Mandantenbindung gegen [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a)
  einschließlich Audit der Abweisung gültig authentisierter Aufrufe — kein Befund;
  „ID-Tokens nicht als Access-Tokens“ gegen die Negativkriterien von
  [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) — kein Befund.
- `spec/specification.md` (`SPEC-341`, `SPEC-345`, `SPEC-382` bis `SPEC-388` in Stichproben): kein Widerspruch zu den
  beantragten Zusagen, keine Festlegung, die der CR bereits anders trifft.
- `docs/plan/adr/` ([ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md),
  [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md)):
  [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) nicht berührt;
  [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md) nur über M1 und I1.
- `blf/core/blf-policy/build.gradle.kts`, `blf/core/blf-security/build.gradle.kts`: keine Abhängigkeit von IAM, wie der
  Security-CR §1 sagt.
- Decken-Regel in den Antragsdateien: keine `SPEC-*`, `ARC-*`, ADR- oder Slice-Kennung im normativen Teil; Antrag
  steht in keinem Rang (MR-006).
- Zitate und Querverweise: alle Links der Folgeänderungs-Tabellen lösen auf `spec/lastenheft.md` auf (vom Doku-Gate
  gehalten, siehe unten).

## Lauf

`make docs-check-host`: 0 Befunde, mit Bericht und beiden Anträgen im Arbeitsbaum.
