# ADR-0161: Entfernen eines Ziels nur mit handelndem Principal, unbekannte Urheber bei Handlungen des Betreibers

**Status:** Proposed

**Datum:** 2026-12-22

**Autor:** Claude (Architect)

**Supersedes:**
[ADR-0132](0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) teils: Nr. 2 a) (wann die
Schutzlage geschrieben wird und welche Urheber `OPERATION` dabei führt) und Nr. 4 (Genehmigungspflicht als Teil der
Kataloge; Erklärung zur Eindeutigkeit als benannte Ausnahme vom Kriterium);
[ADR-0125](0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) teils: Nr. 5 c), allein der Grund für die
Genehmigungspflicht einer Rolle. Die übrige Entscheidung beider gilt unverändert. Ergänzen reicht nicht: ADR-0132 Nr. 2
a) nennt Zeitpunkt und Wege abschließend, und Nr. 4 verlangt für jede Prüfung, die eine Person allein lockern kann,
einen Stand.

**Bezug:** [LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) i), j), m) und n),
[LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), h) und m),
[LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k),
[LH-FA-14](../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
[LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a),
[ADR-0131](0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md)

**Schärft:** [SPEC-402](../../../spec/specification.md#spec-402--urheber-erzeuger-causes-und-träger) Nr. 2, 5, 6 und 7,
[SPEC-365](../../../spec/specification.md#spec-365--erstübernahme-und-schutz-des-abgleichsmerkmals) Nr. 4 g),
[SPEC-357](../../../spec/specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber) Nr. 2 und 4,
[SPEC-388](../../../spec/specification.md#spec-388--autorisierung-verträge-datensätze-audit-mandant-und-datenschutz)
Nr. 1 b),
[SPEC-368](../../../spec/specification.md#spec-368--fehlercodes-zu-quellen-bestandsaufnahme-und-betreiberbindung),
[SPEC-406](../../../spec/specification.md#5-metriken-und-tracing-felder),
[ARC-004](../../../spec/architecture.md#arc-004), [ARC-090](../../../spec/architecture.md#arc-090)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Das Abgleichsmerkmal eines Ziels ist geschützt: Ein Prozess ändert es nur mit ausdrücklicher Erlaubnis. Entfernt der
Betreiber das Ziel, endet der Schutz. Wer ihn beendet hat, darf danach über einen Prozess nichts gewinnen. Der Betreiber
übergibt Bindungen ohne Sicherheitskontext, und die Angabe `changedBy` war dabei freiwillig. Drei Lücken folgten:

1. Fehlte `changedBy`, blieb die Liste der Urheber leer. Eine leere Liste heißt aber, dass kein Urheber zu prüfen ist.
2. Schützte ein laufender Auftrag das Merkmal noch, schrieb das Entfernen nichts. Beim Ende des Auftrags standen dessen
   Urheber in der Schutzlage, nicht die Person, die das Ziel entfernt hatte.
3. ADR-0125 und ADR-0132 begründen die Ausnahme der Genehmigungspflicht damit, dass zwei Personen jede Änderung
   freigeben. Die Erklärung zur Eindeutigkeit gibt der Betreiber dagegen allein ab.

**Was das Lastenheft zum Pflichtfeld sagt.**
[LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) m) gibt das Entfernen allein dem Betreiber, verlangt
es ausdrücklich und lässt es nach einem Restore wiederholen. Eine Abweisung wegen einer fehlenden Angabe nennt es nicht,
schließt sie aber auch nicht aus. Der Betreiber verliert nichts: Er wiederholt dieselbe Übergabe mit dem Principal, und
eine Identität braucht er dafür nicht. Im laufenden Betrieb hält die Abweisung keinen Entzug auf: Das Entfernen ändert
im Ziel nichts, und der übernommene Stand gilt weiter. Nach einem Restore warten Entzüge in allen Zielen des Mandanten
auf eine gelungene Übergabe; der Betreiber nennt den Principal oder übergibt zuerst ohne das Entfernen.
[LH-FA-14](../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) macht die Angabe
ausdrücklich freiwillig, aber allein für die Freigabeschlüssel; für das Entfernen eines Ziels steht eine solche Regel
nicht da. [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) m) regelt, was gilt, wenn sich der
Auslöser nicht feststellen lässt. Hier lässt er sich feststellen; das Framework muss nur danach fragen. Die Pflicht ist
damit die Form einer Eingabe und keine neue Zusage.

**Bedrohungen und Ausgang** (Grenzen `ARC-090` und `ARC-004`):

| Bedrohung | Ausgang |
|---|---|
| U entfernt als Betreiber ein Ziel und lässt danach einen Prozess das nicht mehr geschützte Merkmal an der eigenen Identität setzen | gemindert: [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und m); Nr. 1 und 3, `CAU-E2E-21` a) bis d) |
| Eine Initialisierung mit geändertem Schema beendet den Schutz, und niemand steht als Urheber fest | gemindert: [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) m); Nr. 2, `CAU-E2E-21` e) |
| U nennt einen fremden Principal oder ein Betriebskonto ohne Identität und gewinnt danach über einen Prozess | akzeptiert: Wer Bindungen übergeben darf, prüft das Framework nicht, und der Betreiber sichert den Zugang ab. Die Angabe steht im Audit. Eine Identität zu verlangen, nähme einem Betreiber ohne Identität im Mandanten das Entfernen, das [LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) m) ihm zusagt; ohne Zuordnung ist ein Principal nur als Principal unterscheidbar ([LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k)). Wird er später zugeordnet, zählt die Person |
| U gibt als Betreiber die Erklärung zur Eindeutigkeit ab und erhält danach über einen Prozess eine Rolle mit Rechten in diesem Ziel ohne Genehmigung | akzeptiert: Nr. 5 |

## Entscheidung

Wir wählen **ein Entfernen nur mit handelndem Principal; „unbekannt“ bleibt den Handlungen, bei denen niemand gefragt
werden kann**.

1. **Entfernen eines Ziels.** Eine Übergabe, die ein Ziel entfernt, nennt mit `changedBy` den handelnden Principal.
   Fehlt er, ist er leer oder ist sein Aussteller `system`, wird die Übergabe mit `OPERATOR_BINDING_ACTOR_MISSING`
   abgewiesen: Nichts wird übernommen, die Abweisung ist auditiert, und dieselbe Übergabe mit Principal ist zulässig.
   Das gilt bei jedem Entfernen, auch nach einem Restore und auch, wenn kein Schutz endet; so steht die Regel vorher
   fest und hängt nicht davon ab, was andere Ziele schützen. Ersatz einer Bindung und jede andere Änderung brauchen die
   Angabe nicht. Eine zugeordnete Identität verlangt das Framework nicht, und es prüft die Angabe nicht.
2. **Übrige Handlungen des Betreibers ohne bekannten Principal.** Eine Transaktion mit `OPERATION` ohne bekannten
   Principal führt `unknown`, wenn sie ihre `causes` in einen Stand, eine Zeile der Outbox, einen Provisionierungs- oder
   einen Neuberechnungsauftrag schreibt, sonst eine leere Liste. Das Verwerfen eines bestehenden Auftrags zählt nicht.
   Die Ersatzmenge nach ADR-0132 Nr. 2 c) bleibt leer. Für die Schutzlage bleiben davon die Initialisierung mit
   geändertem Schema und, wie bisher, das Anwenden des Löschprotokolls und des Einschränkungsprotokolls und das Ende
   eines Auftrags, der selbst `unknown` führt, wenn seine Abbildung nicht mehr gilt.
3. **Ende des Schutzes während eines laufenden Auftrags.** `Protection` schreibt auch die Transaktion, nach der ein
   Mitglied nicht mehr zum Konfigurationsteil des Beitrags gehört, selbst wenn ein offener Auftrag oder Lauf es noch
   schützt. Der Abschluss des Auftrags oder Laufs schreibt weiter wie nach ADR-0132 Nr. 2 a).
4. **Genehmigungspflicht.** Soweit sie aus `approvalRequired`, den `permissions` der Rolle oder der Abbildung folgt,
   geben zwei Personen ihre Änderung frei; sie bleibt Ausnahme.
5. **Erklärung zur Eindeutigkeit.** Sie bleibt Ausnahme, obwohl eine Person sie allein abgibt und sie keinen Stand
   schreibt. Grund: [LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) n) lässt sie ohne Freigabe wirken,
   kein Mandant gibt sie ab, und [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) m) zählt sie
   nicht zu den Angaben. Das Kriterium nach ADR-0132 Nr. 4 gilt im Übrigen weiter. **Akzeptierte Grenze:** Wer sie als
   Betreiber abgibt, kann danach über einen Prozess eine Rolle mit Rechten in diesem Ziel ohne Genehmigung erhalten.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A: Entfernen nur mit Principal, sonst `unknown` (gewählt)** | Der Urheber steht fest, niemand muss bestätigen; die Regel ist vor der Übergabe bekannt | Eine Übergabe ohne die Angabe, die bisher gelang, wird abgewiesen |
| B: Entfernen ohne Principal gelingt mit `unknown` | Keine neue Abweisung | Kein Prozess setzt das Merkmal, bis zwei Personen ohne das Merkmal bestätigen; tragen es alle Berechtigten, etwa eine Personalnummer, bestätigt niemand |
| C: Leere Liste belassen | Kein Umbau | Wer den Schutz als Betreiber beendet, gewinnt über einen Prozess; widerspricht [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) m) |
| D: Abweisung allein, wenn ein Schutz endet | Weniger Abweisungen | Hängt von Abbildungen anderer Ziele und laufenden Aufträgen ab; der Betreiber sieht es erst an der Abweisung |
| E: Principal mit zugeordneter Identität verlangen | Schließt die Person auch bei einem Betriebskonto aus | Ein Betreiber ohne Identität im Mandanten könnte kein Ziel entfernen, gegen [LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) m) |
| F (zu Nr. 5): Stand „Erklärungslage“ je Ziel, den jede Zuweisung der Verarbeitung liest | Schließt die Grenze | Weiterer Träger; ohne Principal sperrt er jede solche Zuweisung, und für die Bestätigung nennt [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) m) keinen Weg |

## Konsequenzen

- Positiv: Das Entfernen eines Ziels bringt selbst keinen unbekannten Urheber mehr in die Schutzlage.
- Negativ: Wer Übergaben selbsttätig wiederholt, etwa nach einem Restore, gibt den Principal mit. Fehlt er, übernimmt
  die Übergabe auch keine andere Bindung ihrer Liste. Nach einem Restore mit `RestoreNotice` gilt bis zur gelungenen
  Übergabe kein Stand. Die Anwenderdokumentation nennt das.
- Negativ: Nach einer Initialisierung mit geändertem Schema, nach dem Anwenden des Löschprotokolls oder des
  Einschränkungsprotokolls und nach dem Ende eines Auftrags mit unbekannten Urhebern, dessen Abbildung nicht mehr gilt,
  kann die Schutzlage weiter `unknown` führen. Tragen alle Berechtigten das Merkmal, bestätigt es niemand, und kein
  Prozess setzt es mehr; Personen und Läufe einer Quelle setzen es weiter.
- Benannte Grenze dazu: [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) m) lässt allein Personen
  bestätigen, die das betroffene Merkmal nicht tragen, und bleibt so. Ausweg: zwei Berechtigte ohne das Merkmal, eine
  davon Security Officer. Der Fall des Schemas betrifft die Attribute, die die Regel des Merkmals las, und ist
  vermeidbar: Wird vor dem Release ein Stand des Regelpakets ohne diese Regel aktiviert, endet der Schutz durch die
  Aktivierung, und die Urheber stehen fest. Die Betreiberanleitung nennt beides.
- Folgepflicht: Fehlercode, Prüfung in `blf-security`, Vergleich des Konfigurationsteils in `open-iam-provisioning` und
  `open-iam-identity`, Anwenderdokumentation zum Entfernen und Wiederholen,
  Betreiberanleitung zur Reihenfolge von Regelpaket und Release.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| `CAU-E2E-21` a) bis e) | Mit U als `changedBy` ist U ausgeschlossen, auch bei laufendem Auftrag; ohne Principal Abweisung ohne Wirkung, auch wenn ein anderes Ziel weiter schützt; Initialisierung mit geändertem Schema ergibt `unknown`. Je Teilfall rot unter seiner Mutation in SPEC-402 Nr. 6 | `make e2e-embedded` |
| Einheitsfälle der Übergabe | `changedBy` fehlt, `issuer` bzw. `principalId` leer, `issuer` `system`: je `OPERATOR_BINDING_ACTOR_MISSING` und ein Ereignis `REJECTED`; Gegenproben ohne `changedBy`: Ersatz, wirkungslose Kennung und Hinzufügen gelingen. Rot unter „Prüfung entfällt“ und „Prüfung bei jeder Übergabe“ | `make test` |
| Einheitsfall je Beitrag | Mitglied verlässt den Konfigurationsteil, ein Auftrag bzw. Lauf schützt es noch: Der Träger enthält die `causes` sofort. Rot unter „Vergleich allein des ganzen Beitrags“ | `make test` |

## Re-Evaluierungs-Trigger

- Das Lastenheft regelt, ob die Erklärung zur Eindeutigkeit als Handlung einer auslösenden Person zählt.
- Das Lastenheft regelt neu, wer das Ende des Schutzes eines Merkmals bestätigen darf.
- Ein weiterer Weg des Betreibers lockert eine Prüfung, ohne einen Stand zu schreiben.
- Ein Anwendungsfall verlangt das Entfernen eines Ziels durch einen Ablauf, für den kein Principal genannt werden kann.
