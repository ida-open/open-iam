# ADR-0087: Ein abweichender Aussteller wird erst angenommen, wenn die Kette des Mandanten das Ereignis trägt

**Status:** Accepted

**Datum:** 2026-12-03

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[`LH-FA-24`](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung),
[`LH-QA-12`](../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates),
[ADR-0023](0023-audit-aufbewahrung-und-manipulationserkennung.md),
[ADR-0029](0029-zulassung-von-rs256-trotz-tr-02102-1.md)

**Schärft:** [`ARC-055`](../../../spec/architecture.md#arc-055),
[`SPEC-480`](../../../spec/specification.md#spec-480--oidc-adapter-konfiguration-und-sicherheitskontext),
[`SPEC-497`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-300`](../../../spec/specification.md#spec-300--mandantenkontext-und-isolation),
[`SPEC-441`](../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler),
[`SPEC-481`](../../../spec/specification.md#spec-481--port-zum-lesen-der-audit-ereignisse),
[`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis),
[`SPEC-113`](../../../spec/specification.md#spec-113--stride-risikoregister),
[`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel),
[`SPEC-096`](../../../spec/specification.md#spec-096--authentisierungs--und-connector-negativtests),
[`SPEC-098`](../../../spec/specification.md#spec-098--veröffentlichung-und-nachweise),
[`SPEC-053`](../../../spec/specification.md#spec-053--abdeckungsmatrix-der-kompositionen)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR) und §Bedrohung, Grenze, Ausgang.

---

## Kontext

[`LH-FA-24`](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) i) lässt je Aussteller eine
abweichende Mindestlänge der Signaturschlüssel zu und sagt: „Solange sie nicht so erfasst ist, nimmt das Framework kein
Token dieses Ausstellers an.“
[`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) nennt das Ereignis
`SECURITY_POLICY_RELAXED` für jeden nicht gelöschten Mandanten, für den der Aussteller gilt, ohne Ausnahme.
[ADR-0029](0029-zulassung-von-rs256-trotz-tr-02102-1.md) nennt den Fall mehrerer verschieden konfigurierter Prozesse
nicht.

Bedrohung (Befund `NS5-H-1`, HIGH, Nachschau 5 des Spec-Reviews; Register `THR-090`): Führen zwei
Prozesse für denselben Aussteller verschiedene Mindestlängen, entfernt die Initialisierung des Prozesses ohne Abweichung
den Eintrag der Installation, während der andere weiter mit dem abweichenden Wert prüft. Ein danach angelegter Mandant
erhält kein Ereignis, obwohl die Abweichung für seine Tokens wirkt; sein Audit ist lückenhaft, in der lockernden
Richtung. Das geschieht bei einem gewöhnlichen rollierenden Update. Grenze: das Token des Ausstellers am OIDC-Adapter
([`ARC-055`](../../../spec/architecture.md#arc-055)).

Der Weg hat Architektur-Wirkung: ein lesender Driving Port in `blf-api` und eine Leseabhängigkeit des Adapters auf die
Ketten. Der Port liest die Kette, die [ADR-0023](0023-audit-aufbewahrung-und-manipulationserkennung.md) an
`AuditChainStore` bindet; `SPEC-441` Nr. 7 nennt ihn unter den Nutzern, und `SPEC-481` Nr. 2 legt fest, was das Lesen
liefert (Online-Speicher und Archiv). Ein Rest der Bedrohung ist kein Teil dieser Entscheidung: Ein selbst
geschriebenes Ereignis fällt unter die bestehende Bedrohung `THR-003`.

## Entscheidung

Wir wählen **die Prüfung je Mandant am Adapter**: Ein abweichender Aussteller wird für einen Mandanten erst
angenommen, wenn dessen Kette (Online-Speicher und Archiv) `SECURITY_POLICY_RELAXED` mit dem eigenen `minBits` trägt.
Der Adapter liest sie über den lesenden Port `IssuerKeyRecordPort.isRecorded(tenantId, issuer, minBits)`; fehlt das
Ereignis, weist er mit `TOKEN_REJECTED` ab, auch bei 3000 Bit und mehr. Er legt das Ereignis nie an; es entsteht allein
bei der Initialisierung eines Prozesses mit der Abweichung. Der Port nimmt keinen Sicherheitskontext und ändert nichts;
eine bestätigte Antwort (ein Ereignis steht in der Kette, und die Kette entfernt keines vor Ablauf der Aufbewahrung)
darf der Adapter je Mandant, Aussteller und Wert bis zum Ende des Prozesses behalten, eine verneinende nicht.

Nennt der Aufrufer den Mandanten, prüft der Aufrufer die Mandanten des Ausstellers selbst, der Adapter allein die
Erfassung über `acceptsTenant`. Ohne genannten Mandanten prüft der Adapter mit dem größeren Wert aus der Voreinstellung
(`TOKEN_RSA_MIN_BITS`, 3000) und dem Wert des Ausstellers: Eine lockernde Abweichung entfällt, eine verschärfende gilt
weiter (fail-closed). Der Rest „Aufrufer lässt `acceptsTenant` aus“ ist damit gemindert: Ein Token ohne Mandanten wirkt
für keinen Mandanten mit einer lockernden Abweichung, und die angehobene Mindestlänge von
[`LH-FA-24`](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) i) bleibt auch ohne Mandanten
gehalten.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A — Prüfung je Mandant am Adapter** | kein Change Request des Lastenhefts; die Zeile der Installation bleibt, wie sie ist; der Adapter schreibt nie | ein lesender Port und ein Abruf je Mandant, Aussteller, Wert und Prozess; ein Mandant bleibt bis zur nächsten Initialisierung mit der Abweichung abgewiesen (Verfügbarkeit, nicht Sicherheit) |
| B — Eintrag der Installation nicht entfernen, solange ein Prozess ihn braucht | Der Eintrag bleibt für alle Prozesse wahr | braucht ein Register laufender Prozesse mit Anmeldung, Lebenszeichen und Ablauf, einen Datensatz mit Zeitverhalten; ohne es entfernt keine Initialisierung den Eintrag mehr, der Rückbau braucht eine neue Operation des Betreibers; zwei Werte desselben Ausstellers passen nicht in einen Eintrag je Aussteller |
| C — Der Adapter legt das fehlende Ereignis beim ersten Token selbst an | heilt sofort, ohne Neustart | schreibt im Pfad der Authentisierung, braucht einen schreibenden Port auf der Driving-Seite und einen Akteur ohne Initialisierung; bei zwei Adaptern ein Wettlauf |
| D — Gleiche Werte erzwingen: Die Initialisierung scheitert bei abweichender Zeile | kein Fenster | verbietet die schrittweise Umstellung; ein Prozess sieht nicht, ob der andere noch läuft |
| E — Hinnahme des Fensters | kein Aufwand | widerspricht der unbedingten Zusage von [`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) und bräuchte einen Change Request des Lastenhefts; das Fenster entsteht im Regelfall (rollierendes Update), nicht im Ausnahmefall |

## Konsequenzen

- Positiv: Kein Token wirkt für einen Mandanten ohne Ereignis; das Lastenheft bleibt unverändert; die Prüfung liegt
  am Adapter, der Rest der Initialisierung ändert sich nicht.
- Negativ: Jedes Token eines Mandanten ohne Ereignis löst einen Abruf der Kette aus, denn die verneinende Antwort wird
  nicht behalten; der Re-Evaluierungs-Trigger nennt die Grenze. Ein Mandant, den ein Prozess ohne die Abweichung
  anlegt, bleibt bei den Prozessen mit Abweichung abgewiesen, bis eine Initialisierung mit der Abweichung das Ereignis
  anfügt; der Betreiber liest das in der Anleitung zur Komposition. Ist die Kette nicht lesbar, endet der Aufruf mit
  `PERSISTENCE_UNAVAILABLE`.
- Folgepflicht: Port `IssuerKeyRecordPort` mit seiner Umsetzung, die Prüfung je Mandant und der Fall `SEC-111`
  bekommen ihre Träger in der Roadmap; die Spezifikation führt sie bereits.

## Hinnahmen

Das Register führt das **inhärente** Risiko: `THR-094` steht auf „Mittel“, und `residualRisk` bleibt dort „Mittel“,
denn die Last ist nicht gemindert. Die Hinnahme ist **keine Risikoakzeptanz** des Security Owners und ersetzt keine;
[`LH-QA-12`](../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates) verlangt sie nur für
hoch oder kritisch eingestufte Bedrohungen, bei „Mittel“ weder eine geprüfte Gegenmaßnahme noch eine Risikoakzeptanz.
Die Hinnahme hält fest, dass das Framework die Last nicht beseitigt und warum das tragbar ist. `THR-090` (Hoch) ist
anders gestellt: Ihre geprüfte Gegenmaßnahme ist `SEC-111`, und sie gilt als geprüft erst, wenn der Fall mit dem Code
läuft (Abschnitt Fitness Function).

| Bedrohung | Grenze | Warum tragbar | Erneut prüfen, wenn |
|---|---|---|---|
| Erschöpfung: Ein Mandant ohne Ereignis löst je Token einen vollen Lauf über Online-Speicher und Archiv aus (`THR-094`, Mittel) | `ARC-055` | Der Zustand besteht nur bis zur nächsten Initialisierung mit der Abweichung und nur für einen abweichenden Aussteller; eine verneinende Antwort zu behalten hieße, ein später angefügtes Ereignis zu übersehen (Heilung ohne Neustart wäre nicht mehr gegeben); die bestätigte Antwort kostet den Lauf nur einmal je Mandant, Aussteller und Wert; ein Zwischenspeicher mit Frist verlängerte die Abweisung eines Mandanten über das Anfügen hinaus | ein Betreiber erhöhte Last der Datenhaltung bei Tokens eines Mandanten ohne Ereignis meldet |

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Sicherheitsfall `SEC-111` | Mit Aussteller I (`rsaMinBits = 2048`) in Prozess P1 und ohne Abweichung in P2 nimmt P1 nach der Anlage eines Mandanten durch P2 kein Token von I für ihn an, bis eine Initialisierung von P1 das Ereignis anfügt | `make oidc-security-check` |

Rot wäre der Fall, wenn der Adapter allein die Zeile der Installation befragte: P1 nähme dann das Token für den
Mandanten an. Weitere Fälle von `SEC-111`: ein Aufruf ohne Mandanten mit lockerndem Wert nimmt kein Token unter 3000
Bit an, einer mit angehobenem Wert (4096) keines unter diesem, und zwei Prozesse mit verschiedenen abweichenden Werten
lassen den Mandanten bei dem Prozess abgewiesen, dessen Wert die
Kette nicht trägt; bei nicht lesbarer Kette endet `acceptsTenant` mit `PERSISTENCE_UNAVAILABLE` und nimmt das Token
nicht an. **Nicht rot gesehen:** Es gibt noch keinen Code; der Fall liegt in der Spezifikation fest, und das
Target steht als Soll-Zustand, bis der Code ihn trägt.

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- `SEC-111` an einem Adapter scheitert;
- ein Register laufender Prozesse entsteht (dann ist B neu zu bewerten);
- ein Betreiber eine Heilung ohne Neustart verlangt (dann ist C neu zu bewerten);
- ein Betreiber erhöhte Last der Datenhaltung bei Tokens eines Mandanten ohne Ereignis meldet (Beobachtung des
  Betreibers; die Leistungsmessung enthält keinen Mandanten ohne Ereignis und misst den Abruf nicht).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-03 | Proposed | Entwurf aus Befund `NS5-H-1` |
| 2026-12-08 | Accepted | Freigabe des Operators für die vorliegende Fassung |
