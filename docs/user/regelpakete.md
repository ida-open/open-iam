# Regelpakete schreiben und unterschreiben

**Art dieses Dokuments:** Anleitung. Sie enthält keine Anforderungen und keine Festlegungen; verbindlich ist
die [Spezifikation](../../spec/specification.md) des Frameworks. Weicht diese Anleitung von ihr ab, gilt die
Spezifikation.

**Für wen:** für alle, die Fachlogik eines Mandanten als Daten pflegen, und für die beiden Personen, die einen Stand
unterschreiben. Übergeben und aktivieren steht unter
[Ein Regelpaket oder Modell freigeben](autorisierung-einrichten.md#ein-regelpaket-oder-modell-freigeben-und-aktivieren).

## Eine Paketdatei schreiben

**Anlass:** neue oder geänderte berechnete Attribute, Validierungen, Entscheidungen, Prozesse,
Funktionstrennungsregeln oder ein Berechtigungsmodell.

**Voraussetzungen:** Die Typen, auf die das Paket zugreift, sind registriert. Kundenlogik ist ausschließlich
deklarativ: keine Skripte.

**Schritte:**

1. Legen Sie ein JSON-Objekt in UTF-8 ohne Byte-Order-Mark an, mit den
   [Feldern der Datei](#nachschlagen-felder-der-datei).
2. Nennen Sie in `schemaRefs` jede `typeId`, die Regeln und Prozesse an `typeId`, `trigger` und `fields` verwenden.
3. Schreiben Sie [Regeln](#nachschlagen-regeln), [Ausdrücke](#nachschlagen-ausdrücke) und
   [Prozesse](#nachschlagen-prozesse).
4. Beachten Sie die Einschränkungen: **keine JSON-Zahl und kein `null`** (Zahlen stehen als Text), Schlüssel allein aus
   `[A-Za-z0-9_]`, kein doppelter Schlüssel, kein unbekanntes Feld. Mandant, Installation, Digest und Unterschriften
   stehen nicht in der Datei.
5. Ein Berechtigungsmodell (`policyModel`) steht in einem eigenen Paket ohne `rules`, `processes` und
   `segregationRules`; ob eine `packageId` ein Modell oder ein Regelpaket ist, ändert sich nie.

**Erfolg:** Die Übergabe nimmt den Stand an (nächste Aufgaben).

**Wenn es scheitert:** `RULE_PACKAGE_REJECTED` mit Feld- bzw. Ausdruckspfad, innerhalb eines Prozesses
`PROCESS_DEFINITION_INVALID`; bei der Aktivierung auch `RULE_CYCLE_DETECTED` (Zyklus berechneter Attribute). Nichts wird
gespeichert bzw. geändert.

**Grenzen:** Beim Start bindet die Komposition die Einstellungen mit `engineLimits = EngineLimits(...)`. Jeder Wert
ist positiv. Bei einer unzulässigen Einstellung scheitert der Start mit `INSTALLATION_CONFIGURATION_INVALID` und dem
Namen in `parameter`.

| Einstellung | Vorgabe | Bereich | Wirkung |
|---|---:|---|---|
| `maxSteps` | 100 000 | ab 1 | Anzahl der Auswertungsschritte |
| `maxDepth` | 32 | 1 bis 32 | Tiefe samt Relationsschritten |
| `maxDuration` | 1 000 ms | ab 1 ms | Rechenzeit ohne vorgelagerte Speicherzugriffe |
| `maxInputBytes` | 1 048 576 | ab 1 Byte | Umfang der Eingabe |
| `maxValueBytes` | 1 048 576 | ab 1 Byte | Größe jedes Zwischen- und Ergebniswerts |

Die Grenze selbst ist zulässig. Eine Überschreitung beendet die Auswertung mit `EVALUATION_BUDGET_EXCEEDED` und
dem Namen in `limit`, bei Zeitüberschreitung mit `EVALUATION_TIMEOUT`. Die Transaktion verwirft die Änderung samt
Ereignissen. Ein Schritt teilt die Grenzen unter seinen Befehlsfeldern auf. Die Eingabe zählt einmal je Auswertung.

**Vor dem Senken von `maxDepth`:** Prüfen Sie aktive Regeln und Schritte. Übergabe und Aktivierung prüfen den
eingestellten Wert. Beim Laden eines bestehenden Stands gilt 32. Jedes Replikat meldet beim ersten Laden je zu tiefer
Regel oder zu tiefem Schritt eine Warnung mit `depth` und `max_depth`. Die Auswertung scheitert am tiefen Ausdruck.
Aktivieren Sie ein flacheres Paket oder erhöhen Sie die Grenze. Nehmen Sie Aufträge in `QUARANTINED` anschließend
wieder auf. Bis dahin bleibt der bisherige Wert gespeichert und seine Neuberechnung offen. Prozesse in `FAILED`
bleiben beendet. Prüfen Sie ausstehende Entzüge, die ein solcher Prozess ausführen sollte.

Für Ausdrücke von Berechtigungs- und Entscheidungsmodellen gilt die Profiltiefe 32. Ausdrücke lesen keine aktuelle Zeit.

### Teilbericht zu SEC-05 an der Basiskomposition

Die PostgreSQL-Fälle in `EngineLimitsDurchstichTest` prüfen die Auswertungsgrenzen für
[LH-FA-15](../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) und
[LH-QA-14](../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler).
Je Fall gelten außer den angegebenen Einstellungen die Vorgaben der Tabelle. Eine abgebrochene Auswertung
erzeugt weder eine neue Objektversion noch einen Eintrag in der Outbox.

| Fall | Eingabe und Einstellung | Geprüftes Ergebnis |
|---|---|---|
| a | Textvergleich beim Ändern, zwei Schritte oder Tiefe eins | Abbruch bei `maxSteps` bzw. `maxDepth` |
| b | 1 KiB Text, 16 Verdopplungen in eigenen Paketen, 4 MiB Eingabe | `maxValueBytes` auf Ebene elf, Ebenen eins bis zehn gespeichert |
| c | Drei Textbytes, zwei Bytes Eingabegrenze | Zweimal `maxInputBytes` |
| d | Uhr springt je Ablesung um 1 000 001 ns bei 1 ms | `EVALUATION_TIMEOUT` |
| e | An „Ada“ ein „!“ anfügen, vier Schritte, Tiefe zwei, drei Eingabe- und vier Wertbytes | „Ada!“ gespeichert |
| f | Direkter und transitiver Zyklus, Pfad A → B → A | `RULE_CYCLE_DETECTED`, Pfadwert „A“, bei Tiefe eins `maxDepth` |

Für den Vergleich mit einer weiteren Komposition zählen Ergebnis, Fehlercode und die betroffene Grenze.
Die Zeitprobe läuft je Komposition einzeln.

## Den Digest bilden

**Anlass:** Beide Unterschriften decken den Digest.

**Voraussetzungen:** die fertige Datei und ein Werkzeug für die kanonische Form nach RFC 8785; für eine zulässige
Datei erzeugt `jq -cjS .` (jq 1.7) dieselben Bytes.

**Schritte:**

```bash
digest="sha256:$(jq -cjS . onboarding.json | sha256sum | cut -d' ' -f1)"
```

**Erfolg:** `sha256:` und 64 Hexziffern in Kleinschreibung. Leerraum und Reihenfolge der Schlüssel der Datei ändern den
Digest nicht; das Framework bildet ihn selbst. Für das [Beispiel](#nachschlagen-beispiel) ist er
`sha256:5b1b911e6c3abffc0ff223dcf5dd37634e86c04f75924121188101f07c48f4b3`.

**Wenn es scheitert:** Weicht Ihr Digest ab, nimmt die Übergabe den Nachweis nicht an
(`RULE_PACKAGE_INTEGRITY_FAILED`).

**Grenzen:** Der Digest deckt den Inhalt der Datei, nicht Mandant, Installation oder Unterschriften.

## Einen Stand unterschreiben

**Anlass:** jede Version braucht zwei Unterschriften, die des Erstellers (`AUTHOR`) und die des Freigebenden
(`APPROVER`).

**Voraussetzungen:** Beide Schlüssel (`ED25519` oder `ECDSA_P256`) stehen mit ihrem Principal in der
[Liste der Freigabeschlüssel](autorisierung-einrichten.md#die-liste-der-freigabeschlüssel-übergeben), sind
verschieden und gehören verschiedenen Personen. Sie kennen `INSTALLATION_ID` und den Mandanten.

**Schritte:**

1. Bilden Sie je Rolle die unterschriebenen Bytes: die kanonische Form dieses JSON-Arrays aus Zeichenketten, in dieser
   Reihenfolge:

   ```text
   ["rule-package", role, installationId, scope.kind, scope.tenantId, packageId, version, digest,
     approvalPolicyVersion, signedAt]
   ```

   `scope.kind` ist `TENANT`; beim Modell der Installation `INSTALLATION`, dann entfällt `scope.tenantId`. `signedAt`
   hat die Form `2026-11-28T10:00:00.000Z`. `approvalPolicyVersion` (1 bis 64 Zeichen `[A-Za-z0-9._-]`) wird
   festgehalten, nicht gedeutet.
2. Unterschreiben Sie. Beispiel für den Ersteller (Installation `iam-prod`, Mandant `acme`):

   ```bash
   jq -cjn --arg d "$digest" '["rule-package","AUTHOR","iam-prod","TENANT","acme",
     "onboarding","1.0.0",$d,"2026-1","2026-11-28T10:00:00.000Z"]' > author.tuple
   openssl pkeyutl -sign -rawin -inkey author-ed25519.pem -in author.tuple | base64 -w0   # ED25519
   openssl dgst -sha256 -sign author-p256.pem author.tuple | base64 -w0                   # ECDSA_P256
   ```

3. Der Freigebende prüft den Inhalt und unterschreibt dasselbe Array mit `APPROVER` und seinem `signedAt`.
4. Stellen Sie den Freigabenachweis zusammen: `installationId`, `scope`, `packageId`, `version`, `digest`,
   `approvalPolicyVersion`, `author { keyId, signedAt, signature }`, `approver { … }`. `signature` ist Base64 mit
   Auffüllzeichen in kanonischer Form; ein anderer Wert ist eine ungültige Unterschrift.
5. [Übergeben und aktivieren Sie](autorisierung-einrichten.md#ein-regelpaket-oder-modell-freigeben-und-aktivieren):
   `RuleCatalogPort.submit` mit den Bytes der Datei und dem Nachweis, dann `activate`.

**Erfolg:** Im Audit steht zur Übergabe und zur Aktivierung je ein `RULE_PACKAGE_CHANGE` mit `EXECUTED`, der
`packageId` und der `sequence` des Stands; der Stand ist aktiv. Ersteller und Freigebenden nennt das Audit bei
Regelpaketen noch nicht; sie stehen in `blf_rule_package_receipt`.

**Wenn es scheitert:**
[Fehlerkennungen der Freigabe](autorisierung-einrichten.md#nachschlagen-fehlerkennungen-der-freigabe).

**Grenzen:** Eine Unterschrift gilt nur für ihre Rolle, die genannte Installation und den genannten Mandanten. Ein
geänderter Inhalt braucht neue Unterschriften; wurde die `version` schon aktiviert, auch eine neue `version`. Aktiviert
wird nur, solange beide Schlüssel gültig sind. Scheitert die Prüfung eines gespeicherten Stands beim Laden, steht jeder
abgewiesene Vorgang als `RULE_PACKAGE_CHANGE` mit `LOADED` und `REJECTED` im Audit, **ohne Obergrenze**: Ein
veränderter gespeicherter Stand füllt das Audit mit jedem Aufruf. Wer ihn verändern kann, schreibt in die Datenhaltung;
begrenzen Sie diesen Zugriff und die Rate der Aufrufe.

Beim Prozessschritt trägt der Eintrag die Korrelationskennung der Instanz. Bei der fälligen Aktivierungsarbeit
trägt er die aus dem Auftrag gebildete Systemkennung. Diese Kennung bleibt bei weiteren Versuchen desselben
Auftrags gleich. Scheitert der Audit-Commit, meldet der Aufruf `PERSISTENCE_UNAVAILABLE` und die Arbeit bleibt
für einen weiteren Versuch offen. Am Ende des Versuchsbudgets prüft die Prozessarbeit den gebundenen Stand bei
abgelaufener Lease erneut. Eine bestätigte Ladeabweisung hält sie gemeinsam mit dem Endzustand fest.

## Ein Paket ersetzen, dessen aktiver Stand nicht lädt

**Anlass:** Eine Aktivierung oder die Arbeit mit Regeln endet mit `RULE_PACKAGE_INTEGRITY_FAILED`,
`RULE_PACKAGE_SCOPE_MISMATCH` oder `RULE_SNAPSHOT_UNAVAILABLE`, obwohl der Stand, den Sie übergeben, in Ordnung ist.

**Voraussetzungen:** Sie haben die Paketdatei, beide Unterschriften für eine neue `version` und dürfen Regelpakete
übergeben und aktivieren. Für das Wiederherstellen brauchen Sie Zugriff auf die Datenhaltung oder ihre Sicherung.

**Schritte:**

1. Bestimmen Sie das Paket, dessen Stand nicht lädt. Im Audit nennt `RULE_PACKAGE_CHANGE` mit `LOADED` und `REJECTED`
   Paket, `version` und `digest`. `RULE_SNAPSHOT_UNAVAILABLE` hinterlässt kein Ereignis mit `LOADED`: Vergleichen Sie
   dann die Objekttypen, Ereignistypen und Befehle der aktiven Pakete mit denen, die Ihre Anwendung einbindet.
2. Laden mehrere Pakete nicht, prüfen Sie zuerst die gemeinsame Ursache: `INSTALLATION_ID`, die Historie der
   Freigabeschlüssel, die eingebundenen Typen und Deklarationen. Stellen Sie danach Entgegennahmen und Inhalte aus der
   Sicherung wieder her, bis höchstens ein Paket übrig ist. Solange zwei nicht laden, ist keines von beiden ersetzbar.
   Ein erneutes `submit` desselben Stands stellt nichts wieder her.
3. Geben Sie dem übrigen Paket eine neue `version`, [lassen Sie sie unterschreiben](#einen-stand-unterschreiben),
   übergeben und aktivieren Sie sie. Danach sind auch die anderen Pakete wieder aktivierbar.

**Erfolg:** Der neue Stand ist aktiv. Das Framework berechnet jedes Attribut neu, das er berechnet, auch bei
unveränderter Regel, und beendet offene Aktivierungsaufträge früherer Stände des Pakets. Hat der ersetzte Stand die
Prüfung beim Laden nicht bestanden, steht sein Ereignis mit `LOADED` im Audit vor dem der Aktivierung.

**Wenn es scheitert:**

| Fehlerkennung | Ursache | Abhilfe |
|---|---|---|
| `RULE_PACKAGE_INTEGRITY_FAILED`, `RULE_PACKAGE_SCOPE_MISMATCH` oder `RULE_SNAPSHOT_UNAVAILABLE` | Ein anderes Paket lädt nicht, oder allein ein nicht lesbarer früherer Stand führte eine Definition aus `processAborts` | Schritt 1; zum Abbruch zuerst eine `version` aktivieren, die die Definition führt, ohne sie abzubrechen, und mit der nächsten abbrechen. Fehlt die Entgegennahme des früheren Stands, sie zuerst wiederherstellen |
| `PORT_NOT_CONFIGURED` | Der Regelkatalog hat keinen Zugang zu den Aktivierungsaufträgen | Zugang in der Anwendung einbinden |
| `PERSISTENCE_UNAVAILABLE` | Datenhaltung nicht lesbar; der aktive Stand bleibt | Datenhaltung prüfen, erneut aktivieren |

**Grenzen:** Lädt der aktive Stand und hält der Auftrag eines früheren Stands die Aktivierungsarbeit auf, hilft keine
neue `version`: Stellen Sie den früheren Stand wieder her.

## Prüfen, was Regeln zu einer Änderung sagen

**Anlass:** Sie wollen vor einer Änderung wissen, ob sie abgewiesen würde, oder eine Entscheidung abfragen.

**Voraussetzungen:** Sie dürfen **alles lesen, was die ausgewerteten Regeln lesen**: jedes Objekt, auch verbundene, und
jedes geschützte Attribut. Für `validate` eines neuen Objekts zusätzlich das Anlegen. Geben Sie selbst einen Wert eines
pseudonymisierten Attributs vor, den eine Regel vergleicht, brauchen Sie außerdem
[`pseudonym.query`](pseudonymisierung.md#nach-einem-pseudonymisierten-wert-suchen).

In der Referenzanwendung erhalten Sie den lokalen Port über `Basiskomposition.runtime` oder
`BlfModelComposition.runtime`. Sie können für einen Start der Basiskomposition eine `RuntimeBinding()` vorab
erzeugen und als `runtime` übergeben. Verwenden Sie für jeden Start eine eigene Bindung. Vor `READY`,
nach fehlgeschlagenem Start und nach dem Schließen liefert der Port `NOT_INITIALIZED`.

1. Rufen Sie `validate(context, request)` für ein neues Objekt ohne `objectId` auf. Geben Sie für die Änderung
   eines gespeicherten Objekts seine Kennung mit. Die Antwort führt die Schemafehler in `schemaViolations`
   und die Abweisungen der aktiven Validierungen mit Regel und Code in `rejections`. Die Prüfung umfasst
   die Relationen. Eindeutigkeit prüft erst der Schreibbefehl.
2. Geben Sie bei `evaluate(context, request)` das Objekt und das Paket an. Ohne `rulePackageVersion` gilt der
   aktive Stand. Sie können einen früher aktivierten Stand und mit `ruleId` eine einzelne Regel
   `DECIDE` oder `REQUEST_ACTION` des Typs wählen.
3. Setzen Sie für eine Vorschau `simulate = true`. Geben Sie die Änderung als `change` mit. Ein Eintrag
   mit dem Wert `null` entfernt die Eigenschaft. Die Antwort nennt auch Abweisungen der aktiven
   Validierungen und die lesbaren betroffenen Objekte. Bei einer eingeschränkten Liste gilt
   `restrictedToReadable = true`.

Der Trace nennt Paket, Version, `decisionId`, die zutreffenden Regeln und deren Wirkungen in Paketfolge.
Die Abfrage ändert kein Objekt und löst keine Folgeaktion aus. Sie erhalten `persisted = false`.
Für die Gleichheitsabfrage eines vorgegebenen pseudonymisierten Werts und für einen Integritätsfehler
beim Laden entsteht ein Audit-Ereignis.

**Wenn es scheitert:** `ACCESS_DENIED` (eine ausgewertete Regel liest etwas, das Sie nicht lesen dürfen; Sie erhalten
dann weder Teilergebnis noch Regelkennung), `OBJECT_NOT_FOUND`, `SCHEMA_VALIDATION_FAILED`,
`UNSUPPORTED_CONTRACT_VERSION` (Ihre `schemaVersion` ist nicht die der Installation zum Typ; lassen Sie sie weg oder
nennen Sie die geltende), `RULE_SNAPSHOT_UNAVAILABLE`, `POLICY_UNAVAILABLE`, `POLICY_LIMIT_EXCEEDED`.

**Grenzen:** Die Abweisung zeigt, dass eine Regel etwas liest, das Sie nicht lesen dürfen. Wer ändern darf, erfährt beim
Ändern weiterhin, ob eine Validierung zutrifft; diese Abweisung steht im Audit. Halten Sie Werte, die niemand
erschließen soll, aus Validierungen fern, die Ändernde ohne Leserecht auslösen können.

## Nachvollziehen, welche Regeln eine Änderung ausgewertet hat

**Anlass:** Eine Prüfung fragt, nach welchem Stand eine Änderung zugelassen oder abgewiesen wurde.

**Voraussetzungen:** `audit.read` und die Paketdateien der aktivierten Stände; bewahren Sie jede auf.

**Schritte:**

1. [Lesen Sie das Audit](betrieb-audit.md#das-audit-eines-mandanten-lesen) und suchen Sie das Ereignis zur Änderung.
2. `evaluations` führt je Auswertung einen Eintrag mit Paket und Version, wo vorhanden der `decisionId`, und den Regeln,
   die das Ergebnis bestimmt haben (`matchedRuleIds`). Jede Validierung ist eine eigene Auswertung: Ein Paket mit zwei
   Validierungen erscheint zweimal mit derselben Version. Das Berechtigungsmodell steht je Stand einmal.
3. Bei einem Prozessbefehl finden Sie auch für jeden vorangegangenen Regelschritt des gewählten Wegs einen Eintrag,
   selbst wenn der Befehl abgewiesen wurde. Bei erneuter Auswertung nennt `decisionId` die neue Entscheidung.
   Wird der Befehl abgewiesen, übernimmt die Instanz diese neuen Ergebnisse nicht. Bei einem Treffer enthält
   `matchedRuleIds` die Regelkennung. Sonst bleibt die Liste leer, auch bei einer Wahl im Zweifel ohne `decisionId`.
4. Bei einer Vorschau vor dem Schreiben finden Sie je ausgewertetem Attribut einen Eintrag, auch für Zwischenwerte.
   Die Zahl der betroffenen Objekte und die Berechnung mit und ohne ruhende Beziehungen ändern diese Anzahl nicht.
   Bei mindestens einer erfolgreichen Berechnung steht die rechnende Regel in `matchedRuleIds`, auch bei fehlendem
   Wert. Scheitern alle Auswertungen des Attributs, ist die Liste leer.
5. Lesen Sie die Regeln, Codes und Erklärungstexte in der Paketdatei dieser Version; ihr Digest steht im Audit der
   Aktivierung.

**Erfolg:** Sie haben zu jeder Auswertung den Stand und die Regeln.

**Wenn es scheitert:** Fehlt `evaluations`, wurde für diese Änderung keine Regel ausgewertet. Eine eigene Policy ohne
Angabe ihres Modellstands erscheint nicht.

**Grenzen:** Die Werte, auf denen eine Auswertung beruhte, hält das Framework nicht. Abfragen mit `validate` und
`evaluate` erzeugen kein solches Ereignis; wer ihr Ergebnis braucht, hält es selbst.

## Nachschlagen: Felder der Datei

| Feld | Inhalt |
|---|---|
| `formatVersion` | `"1"` |
| `packageId`, `version` | je `[A-Za-z0-9._-]{1,64}` |
| `metadata` | Objekt aus Zeichenketten; mit unterschrieben, nie ausgewertet |
| `schemaRefs` | Liste der verwendeten `typeId` |
| `rules` | Regeln |
| `processes` | Prozessdefinitionen |
| `processAborts` | `[{ "definitionId": … }]`: Abbruch früherer Instanzen |
| `segregationRules` | [Funktionstrennungsregeln](zugriffe-verwalten.md#eine-funktionstrennungsregel-festlegen): `sodRuleId`, `roleIds` (mindestens zwei), `rationale` |
| `policyModel` | [Berechtigungsmodell](autorisierung-einrichten.md#das-erste-berechtigungsmodell-erstellen) |

## Nachschlagen: Regeln

Eine Regel ist `{ ruleId, typeId, when?, effect }` mit genau einer Wirkung. `ruleId` entspricht
`[a-z][a-z0-9_]{0,63}` und ist je Paket eindeutig; ohne Angabe von `when` ist die Bedingung wahr. Fehlt ihr
**Ergebnis** (etwa wegen eines nicht gesetzten Attributs), weist `REJECT` ab, und `DECIDE` bzw. `REQUEST_ACTION`
treffen nicht zu.

| `effect.kind` | Weitere Felder | Wirkung |
|---|---|---|
| `SET_CALCULATED_ATTRIBUTE` | `attributeId`, `value` | setzt ein `@Calculated`-Attribut; ohne `when`; je Attribut höchstens eine Regel in allen aktiven Ständen |
| `REJECT` | `code` | Validierung: weist Anlegen und Ändern ab, wenn `when` wahr ist oder kein Ergebnis hat (`VALIDATION_RULE_REJECTED`); sie liest kein `@Calculated`-Attribut |
| `DECIDE` | `decision`, `explanation` | wird nur auf Anforderung ausgewertet; schreibt nichts |
| `REQUEST_ACTION` | `action` | bezeichnet die Aktion mit `[A-Za-z][A-Za-z0-9_]{0,63}`. Die Auswertung führt sie nicht aus. |

Eine `REJECT`-Regel ist für verwaltete Typen (`role`, `account`, `org_unit`, `access_offer`) nicht zulässig.

Eine Validierung wird beim Anlegen und Ändern eines Objekts des Typs ausgewertet und beim Anlegen oder Entfernen einer
nicht verwalteten Relation, deren Quelle das Objekt ist, nicht beim Entfernen durch das Löschen eines Objekts und nicht
beim Zurückschreiben berechneter Werte.

**Validierungen gelten auch für Prozesse.** Ändert ein `APPLY_COMMAND` mit `CREATE_OBJECT`, `UPDATE_OBJECT`,
`CREATE_RELATION`, `DELETE_RELATION` oder `REPLACE_RELATION` ein Objekt oder eine Beziehung, gelten dieselben Regeln wie
bei einer Änderung von Hand. Eine Verletzung weist den Befehl mit `VALIDATION_RULE_REJECTED` ab. Bleibt diese
Abweisung der maßgebliche Fehler des Schritts, scheitert der Versuch. Nach dem letzten Versuch der `retryPolicy`
endet die Instanz in `FAILED`. Ein Befehl, der nichts ändert, wird nicht geprüft.
Lässt sich ein Regelstand nicht laden, wirkt kein solcher Befehl. Für den Prozess folgt daraus:

- **Wer einen gelesenen Wert geschrieben hat, zählt mit.** Hat eine Person ein Attribut oder eine Beziehung geschrieben,
  die eine Validierung für den Befehl liest, gilt sie als Urheberin des Befehls, auch wenn die Validierung nicht
  zutrifft. Würde der Befehl ihr selbst ein Recht geben, wird er mit `OWN_ADVANTAGE_REJECTED` abgewiesen. Den Wert,
  den der Befehl selbst überschreibt, betrifft das nicht.
- **Unbekannte Urheber lassen nur noch den Entzug zu.** Liest eine Validierung einen Stand, dessen Urheber unbekannt
  sind, endet jeder dieser Befehle außer `DELETE_RELATION` mit `CAUSES_MISSING`, bis zwei Personen den Stand bestätigt
  haben.
- **Der eigene Vorteil geht vor.** Verletzt derselbe Befehl eine Validierung und würde er zugleich einem seiner
  Urheber ein Recht geben, hat bei der Vorbereitung `OWN_ADVANTAGE_REJECTED` Vorrang. Bei `ObjectChanged.v2`
  führt diese Abweisung am aktuellen Stand zur Prüfung des Ereignisstands. Für den verworfenen Versuch am
  aktuellen Stand entsteht kein Wirkungs-Audit.

Bei `ObjectChanged.v2` kann die Instanz nach einer Abweisung in der Vorbereitung ohne Fehlversuch weiterlaufen.
Sie kann etwa den zulässigen Entzug auf dem Ereignisstand ausführen oder den Befehl vor einem späteren Entzug
auslassen. Bei `CAUSES_MISSING` ist beides ausgeschlossen. Die Voraussetzungen finden Sie unter
[Befehle eines Prozesses](#nachschlagen-befehle-eines-prozesses) im Absatz „Wenn eine spätere Änderung den
Schritt scheitern lässt“.

Lassen Sie eine Validierung deshalb nur lesen, was sie braucht.

**Entzug halten Validierungen nicht auf.** Ausgewertet wird auch nicht, wenn eine solche Relation entfernt wird durch

- einen Austritt,
- das Fristende eines Zugriffs,
- den Widerruf eines Zugriffs oder die Ausführung einer Anfrage, die ihn entfernt,
- den Entzug in einer Rezertifizierung, auch den automatischen.

Dabei entsteht weder `VALIDATION_RULE_REJECTED` noch ein Fehler der Auswertung, und das Audit nennt dafür keinen
Regelstand. Jedes andere Entfernen bleibt geprüft, auch von Hand und durch `DELETE_RELATION` eines Prozesses. Auch
ein [Lauf einer führenden Quelle](ziele-und-quellen.md#einen-lauf-der-quelle-ausführen-und-freigeben)
wendet ein Austrittsdatum an, wenn eine Validierung die übrigen Änderungen des Datensatzes abweist.

**Zurückschreiben halten Validierungen nicht auf.** Schreibt das Framework einen berechneten Wert zurück, auch einen
unbestimmten oder bestätigten, wertet es keine Validierung aus.

**Validierungen lesen keine berechneten Attribute.** Nennt die Bedingung einer `REJECT`-Regel ein
`@Calculated`-Attribut, auch an einem anderen Objekt über einen Pfad, wird das Paket bei der Übergabe mit
`RULE_PACKAGE_REJECTED` abgewiesen. Soll ein berechneter Wert etwas verhindern, drücken Sie das in der Berechnung oder
im Berechtigungsmodell aus.

**Folge:** Eine Validierung kann danach am Objekt verletzt sein. Die nächste geprüfte Änderung wird dann abgewiesen.
Verlassen Sie sich bei einer Validierung nicht darauf, dass jedes Objekt sie erfüllt.

## Nachschlagen: Ausdrücke

Ein Ausdruck ist genau eine dieser Formen:

```text
{ "op": "literal", "type": Typ, "value": Wert }
{ "op": "attr",    "source": "resource", "name": Name, "path"?: [relationId, …] }
{ "op": "result",  "stepId": stepId }                       // nur in Feldern von APPLY_COMMAND
{ "op": Operator oder Funktion, "args": [Ausdruck, …] }
```

`name` ist eine `attributeId` oder `$id` (die Objektkennung). Ein fehlender Wert macht das Ergebnis fehlend, außer bei
`exists`, `isNull` und `coalesce`; ausgewertet wird jedes Argument, ohne Kurzschluss.

| Gruppe | Operatoren und Funktionen |
|---|---|
| Logik und Vergleich | `and`, `or`, `not`, `eq`, `ne`, `lt`, `le`, `gt`, `ge`, `in`, `if` |
| Fehlende Werte | `exists`, `isNull`, `coalesce` |
| Zahlen | `add`, `sub`, `mul`, `div`, `abs`, `min`, `max`, `round`, `floor`, `ceil`, `toNumber` |
| Text | `concat`, `lower`, `upper`, `trim`, `length`, `substring`, `contains`, `startsWith`, `endsWith`, `replaceLiteral`, `toText` |
| Sammlungen | `size`, `isEmpty`, `containsItem`, `distinct` |
| Datum | `dateAdd`, `dateDiff` |

**Pseudonymisierte Attribute:** Ein Ausdruck darf den Wert eines
[pseudonymisierten Attributs](pseudonymisierung.md) nur auf diese Arten verwenden, in `when`, im Wert eines berechneten
Attributs und in den Feldern eines Befehls samt `properties`:

- `exists` und `isNull`,
- `eq` und `ne`, wenn beide Argumente dasselbe Attribut lesen.

Alles andere wird bei Übergabe und Aktivierung abgewiesen: jede andere Funktion, der Vergleich mit einem Literal oder
einem anderen Attribut, die Weitergabe des Werts durch `if` oder `coalesce` und der Wert selbst als Ergebnis. Der
Fehlercode ist in einer Regel `RULE_PACKAGE_REJECTED`, in einem Prozess `PROCESS_DEFINITION_INVALID`; die Meldung nennt
die Stelle im Ausdruck. Der aktive Stand bleibt. In `SET_CALCULATED_ATTRIBUTE`, im `when` von `DECIDE`,
`REQUEST_ACTION` oder `REJECT` und in Feldern von `APPLY_COMMAND` samt `properties` darf der Ausdruck über eine
Relation auf das Attribut zugreifen. Jeder
Schritt des Pfads darf dabei höchstens ein Ziel haben. Eine Sammlung bleibt für diese Werte gesperrt.

`eq` und `ne` vergleichen stabile Pseudonyme auch nach einem Schlüsselwechsel. Sie benötigen einen gemeinsamen
lesbaren Schlüssel. Fehlt er, endet die Auswertung mit `EVALUATION_ERROR`. Ein Schlüsselwechsel allein macht zwei
gleiche Werte also nicht verschieden. Bei einem Ausfall des Schlüsselbestands meldet die Auswertung
`PSEUDONYMIZATION_UNAVAILABLE`. Sie schreibt in beiden Fällen keinen berechneten Wert. Das gilt auch beim Vergleich
eines stabilen Pseudonyms mit sich selbst. Zwei Token vergleicht die Regel direkt.

Eine Validierung prüft den vorgesehenen Stand. Setzt die Änderung einen neuen Wert, zählt er auch dann, wenn
der Pfad zum geänderten Objekt zurückführt. Ein Vergleich ohne gemeinsamen lesbaren Schlüssel, etwa nach dessen
Vernichtung, und ein Ausfall des Schlüsselbestands lassen die Änderung scheitern. Fehlt ein Wert, liefert der Vergleich
kein Ergebnis. Steht er selbst als `when` der Validierung, weist sie die Änderung mit `VALIDATION_RULE_REJECTED` ab.

Im Prozess gilt die gelesene Form. Vergleicht ein Schritt die Ereignisversion mit einem Objekt am Ende eines
Relationspfads, bleibt der Wert aus dem Ereignis auch nach einer Zwischenänderung für diese Version maßgeblich. Bei der
erneuten Auswertung früherer Befehlsfelder zählen die damals gelesenen Versionen beider Seiten. Fehlt ein gemeinsamer
lesbarer Schlüssel, bleibt die betroffene Position der Ereignisgrundlage offen. Bei `PSEUDONYMIZATION_UNAVAILABLE`
wiederholt der Prozess den Schritt ohne Anrechnung auf die Versuche.

Als Ziel in `properties` bleibt ein pseudonymisiertes Attribut zulässig, etwa mit einem Literal oder dem Wert eines
gewöhnlichen Attributs.

## Nachschlagen: Typen und Textform der Werte

| Typ | Textform |
|---|---|
| `TEXT` | Zeichenkette |
| `INTEGER`, `DECIMAL` | Dezimaltext, etwa `"12"` bzw. `"1.5"` |
| `BOOLEAN` | JSON `true` oder `false` |
| `DATE`, `DATETIME` | `JJJJ-MM-TT` bzw. `JJJJ-MM-TTThh:mm:ssZ` |
| `UUID` | 8-4-4-4-12 Hexziffern in Kleinschreibung |
| `ENUM` | Name der Konstante |
| `LIST<T>` | JSON-Array aus Textformen von `T` |

## Nachschlagen: Prozesse

Eine Definition ist `{ id, trigger, steps[], retryPolicy?, timeoutPolicy? }`; `trigger` ist
`{ eventType, typeId?, relationTypeId?, change? }`. `id` und `stepId` entsprechen `[a-z][a-z0-9_]{0,63}`. Die
Ereignistypen stehen unter [Ereignistypen](betrieb-messaging.md#nachschlagen-ereignistypen).

`typeId` filtert bei `ObjectChanged.v2` und deklarierten Ereignissen, `relationTypeId` steht allein bei
`RelationChanged.v2`, `change` allein bei `ObjectChanged.v2` und `RelationChanged.v2`.

Bei `RelationChanged.v2` ist das Objekt an der **Quelle** der Relation das auslösende. Sein Typ folgt aus
`relationTypeId`; ohne diese Angabe darf die Definition weder eine Regel auswerten noch `resource` lesen
(`PROCESS_DEFINITION_INVALID`).

**Beginn durch ein Ereignis des Frameworks.** Für `trigger` und `WAIT_FOR_EVENT` muss das
[erzeugende Modul](betrieb-messaging.md#nachschlagen-ereignistypen) an der Initialisierung teilnehmen.
Andernfalls meldet die Paketprüfung `PROCESS_DEFINITION_INVALID` am Feld `eventType`. Bei einem festen
Objekttyp können Sie `typeId` weglassen. Geben Sie ihn an, muss er dem Tabelleneintrag entsprechen und in
`schemaRefs` stehen. Bei einem Ereignis ohne Objekt sind `typeId`, `EVALUATE_RULE` und Zugriffe auf
`resource` unzulässig. Die Instanz kann etwa einen Befehl mit Literalen ausführen. Erzeugt sie ein Ereignis,
steht ihre Instanzkennung in `aggregateId` und im Inhalt fehlt `typeId`.

| Ereignis | Objekt | Objekttyp |
|---|---|---|
| `ObjectChanged.v2` | `aggregateId` | `payload.typeId` |
| `RelationChanged.v2` | `payload.sourceId` | Quelltyp der Relationsart |
| `IdentityLifecycleChanged.v1`, `RoleAssignmentChanged.v1`, `AccessGrantChanged.v1`, `AccessRequestChanged.v1`, `SodConflictDetected.v1` | `payload.identityId` | `identity` |
| `DeputyshipChanged.v1` | `payload.representedIdentityId` | `identity` |
| `ServiceIdentityResponsibilityLost.v1` | `payload.serviceIdentityId` | `identity` |
| `RoleChanged.v1` | `payload.roleId` | `role` |
| `AccessOfferChanged.v1` | `payload.offerId` | `access_offer` |
| `RecertificationCampaignChanged.v1`, `RecertificationEscalated.v1`, `SourceRunHeld.v1` | keines | — |

| `type` eines Schritts | Felder |
|---|---|
| `EVALUATE_RULE` | `ruleId` (eine `DECIDE`- oder `REQUEST_ACTION`-Regel desselben Stands) |
| `BRANCH` | `on`, `then`, `otherwise` |
| `APPLY_COMMAND` | `commandType`, `fields` |
| `EMIT_EVENT` | `eventType` (ein [deklarierter](komposition.md#prozesse-ausführen)) |
| `WAIT_FOR_EVENT` | `eventType`, `change?`, `timeoutSeconds` |
| `WAIT_FOR_TIMER` | `durationSeconds` |
| `INVOKE_ACTIVITY` | `activityId`, `parameters?` |

Mit `EVALUATE_RULE` prüft der Prozess die Bedingung der Regel und hält Treffer und `decisionId` fest. Geben Sie
in `BRANCH.on` die `stepId` dieser Auswertung an. Bei einem Treffer geht es mit `then` weiter, sonst mit
`otherwise`. Liest eine Regel `REQUEST_ACTION` über einen Pfad eine ruhende Beziehung, muss die Bedingung
mit und ohne diese Beziehung zutreffen. Bei einem berechneten Attribut zählt der gespeicherte Wert.
Eine Aktion, die Daten ändern soll, braucht einen eigenen Befehl in `APPLY_COMMAND`.

In `fields` und in den Attributen unter `properties` können Sie mit `result` den Treffer eines früher in der
Schrittliste stehenden `EVALUATE_RULE` lesen. Geben Sie seine `stepId` an. Das Ergebnis ist ein `BOOLEAN`.
Die Urheber der gelesenen Regel gehen auch dann in die Prüfung des Befehls ein, wenn die Regel keinen Treffer
hat oder ein `if` den anderen Zweig wählt.

Hat der Prozess den Regelschritt auf diesem Weg übersprungen, fehlt der Wert. Ein Feld ohne Wert führt zu
`EVALUATION_ERROR`. Dieser Ausdruck setzt für den übersprungenen Schritt `pruefen` den Ersatzwert `false` ein.

```json
{"op":"coalesce","args":[{"op":"result","stepId":"pruefen"},{"op":"literal","type":"BOOLEAN","value":false}]}
```

Ohne `next` folgt der nächste Schritt, nach dem letzten `END`. `next`, `then` und `otherwise` nennen einen **späteren**
Schritt oder `END`. Fristen und Zahlen stehen als Text. Eine Prozessinstanz wertet den Stand aus, an den sie gebunden
ist. Eine Definition beginnt keine Instanz für ein Ereignis aus der Zeit vor ihrem Wirkbeginn. Synchronisieren Sie die
Uhren aller Instanzen: Weichen sie ab, ist die richtige Einordnung eines Ereignisses nahe der Aktivierung nicht
zugesagt.

**Ereignisse eines Schritts:** Jede festgeschriebene Ausführung eines `EMIT_EVENT` erzeugt ein eigenes Ereignis. Führt
eine geänderte Entscheidung die Instanz auf einen anderen Weg, kann sie denselben Schritt erneut erreichen und erzeugt
dann ein weiteres Ereignis mit eigener `eventId`. Empfänger dürfen je Instanz nicht mit genau einem rechnen.

**Beginn durch ein deklariertes Ereignis:** Tragen Sie den deklarierten Namen in `trigger.eventType` ein. Mit
`typeId` beginnt der Prozess nur bei genau diesem Objekttyp. Ohne Filter beginnt er auch ohne Objekt oder bei einem
gelöschten Objekt. Für `EVALUATE_RULE` und Zugriffe auf `resource` ist eine feste `typeId` erforderlich. Fehlt sie,
weist der Katalog das Paket bei der Übergabe mit `PROCESS_DEFINITION_INVALID` ab. Liest ein zugelassener Schritt
ein inzwischen gelöschtes Objekt, scheitert er mit `EVALUATION_ERROR`. Ein Beispiel für einen Auslöser mit Filter
ist `{"eventType":"Gemeldet.v1","typeId":"identity"}`.

Bei der Übergabe prüft der Katalog das Paket, bei der Aktivierung zusätzlich die übrigen aktiven Pakete des Mandanten.
Sendet ein Prozess ein Ereignis, das über weitere Sendeschritte wieder zu seinem eigenen Auslöser führen kann,
weist der Katalog die Definition mit `PROCESS_DEFINITION_INVALID` ab. Der Fehlerpfad nennt den Sendeschritt.
Dabei zählen nur Ketten mit durchgehend demselben Objekttyp. Ein offener Filter lässt den Typ der Kette unverändert.
Eine Definition, die ihr eigenes auslösendes Ereignis sendet, bildet bereits allein einen Kreis. `WAIT_FOR_EVENT` setzt
eine bestehende Instanz fort. Aktivitäten und Verbraucher außerhalb der Prozessdefinitionen liegen außerhalb dieser
Prüfung. Das gilt auch für Kreise über Änderungen von Objekten, Relationen und Rollenzuweisungen durch Befehle.
Prüfen Sie solche Rückwirkungen gesondert.

**Warten auf ein Ereignis:** `WAIT_FOR_EVENT` zählt ein passendes Ereignis derselben Korrelationskennung, gleich ob es
verarbeitet wird, bevor oder nachdem die Instanz besteht. Ein Ereignis, das vor dem auslösenden entstand, zählt nicht.
Nicht zugesagt ist:

- bei abweichenden Uhren die richtige Einordnung eines Ereignisses nahe dem auslösenden,
- dass ein Ereignis zählt, dessen Verarbeitung mehr als die
  [Aufbewahrungsfrist](betrieb-messaging.md#rückstände-und-aufbewahrung-versandter-ereignisse-überwachen)
  versandter Ereignisse vor der des auslösenden liegt.

| Angabe | Wert |
|---|---|
| `retryPolicy` | `{ maxAttempts }`, 1 bis 100; ohne Angabe `MAX_RECALC_ATTEMPTS` (8) |
| `timeoutPolicy` | `{ stepTimeoutSeconds }`, 1 bis 86400; ohne Angabe 300 |
| `timeoutSeconds` (`WAIT_FOR_EVENT`), `durationSeconds` (`WAIT_FOR_TIMER`) | 1 bis 315360000 |

`retryPolicy` und `timeoutPolicy` gelten je Schritt für `EVALUATE_RULE`, `APPLY_COMMAND`, `EMIT_EVENT` und
`INVOKE_ACTIVITY`, mit wachsendem Abstand zwischen den Versuchen. Bei `CAUSES_MISSING` sind die Urheber unbekannt.
Ist `CAUSES_MISSING` oder `OWN_ADVANTAGE_REJECTED` der maßgebliche Fehler des Schritts, endet die Instanz ohne
Wiederholung in `FAILED`. Ein Auditeintrag über einen abgewiesenen eigenen Vorteil genügt dafür bei `ObjectChanged.v2`
allein nicht. Prüfen Sie beim [Rückgriff auf den Ereignisstand](#nachschlagen-befehle-eines-prozesses), ob die
Instanz den Befehl ausgelassen hat oder ein anderer Fehler über die Wiederholung entscheidet.

Läuft `timeoutSeconds` ab, ohne dass das erwartete Ereignis kam, endet die Instanz in `FAILED`. Ein fehlendes oder
unbekanntes Feld, ein Sprung nach hinten oder eine Frist außerhalb der Grenzen ist `PROCESS_DEFINITION_INVALID`.

**Wer als Urheber zählt:** Neben der auslösenden Person zählt jede, die einen Wert oder eine Relation geschrieben hat,
die der Schritt liest oder der Befehl prüft, auch über einen `path` und auch, wenn andere den Wert später überschrieben
haben. Dazu gehören die Regelergebnisse der `BRANCH`-Schritte auf dem Weg zum Befehl. Zu ihren Gunsten wirkt der Befehl
nicht. Näheres steht unter
[Urhebermengen bei automatisierten Wirkungen](betrieb-restore.md#urhebermengen-bei-automatisierten-wirkungen).

## Nachschlagen: Befehle eines Prozesses

Ein Prozess wirkt allein über diese Befehle, in `APPLY_COMMAND` und in einer Activity. Ein `?` kennzeichnet ein
wahlfreies Feld.

Jede Befehlsart, die ein Paket nennt, braucht einen Handler, den Ihre Komposition anbindet. `ASSIGN_ROLE` und
`END_ASSIGNMENT` stellt `open-iam-access`, `REQUEST_ASSIGNMENT` `open-iam-governance`, die übrigen die
Objektkomponente. Fehlt der Handler, endet die Aktivierung mit `PROCESS_DEFINITION_INVALID`.

| `commandType` | `fields` | Wirkung | Ohne Wirkung, wenn |
|---|---|---|---|
| `CREATE_OBJECT` | `typeId`, `properties` | Objekt eines nicht verwalteten Typs anlegen | – |
| `UPDATE_OBJECT` | `typeId`, `objectId`, `properties` | Attribute eines Objekts eines nicht verwalteten Typs ändern | die Werte den gespeicherten gleichen |
| `CREATE_RELATION` | `relationTypeId`, `sourceId`, `targetId` | nicht verwaltete Relation anlegen | sie besteht |
| `DELETE_RELATION` | `relationTypeId`, `sourceId`, `targetId` | nicht verwaltete Relation entfernen | sie nicht besteht |
| `REPLACE_RELATION` | `relationTypeId`, `sourceId`, `previousTargetId`, `targetId` | in einer Transaktion die Relation zum bisherigen Ziel entfernen und zum neuen anlegen; ohne die bisherige nur anlegen | die neue besteht und die bisherige nicht; bei bisherigem Ziel gleich neuem Ziel, wenn die Relation besteht (sie bleibt mit Kennung und Version) |
| `ASSIGN_ROLE` | `identityId`, `roleId`, `validFrom?`, `validTo?` | Rolle direkt zuweisen | eine nicht beendete Zuweisung der Rolle besteht |
| `END_ASSIGNMENT` | `identityId`, `roleId` | die Zuweisung beenden, die ein Prozess desselben Regelpakets unmittelbar angelegt hat | es keine solche gibt |
| `REQUEST_ASSIGNMENT` | `identityId`, `roleId`, `justification`, `validFrom?`, `validTo?` | Zugriffsanfrage zum Zuweisen anlegen | die Rolle ohne Ende zugewiesen oder eine solche Anfrage offen ist |

- `typeId` und `relationTypeId` sind Literale vom Typ `TEXT`. `properties` ist ein Objekt von `attributeId` zu
  Ausdruck. Jedes andere Feld ist ein Ausdruck: die Kennungen vom Typ `UUID`, `validFrom` und `validTo` `DATETIME`,
  `justification` `TEXT` mit 1 bis 2000 Zeichen.
- Die Übergabe prüft Befehlsart, Feldnamen und Typen, bei `CREATE_OBJECT` und `UPDATE_OBJECT` auch, dass `properties`
  allein Attribute des Typs `typeId` mit passendem Typ nennt (`PROCESS_DEFINITION_INVALID`). Gehört `objectId` bei der
  Ausführung nicht zu `typeId`, ist das `OBJECT_NOT_FOUND`.
- `properties` ist bei `CREATE_OBJECT` und `UPDATE_OBJECT` Pflicht und nennt mindestens ein Attribut. Es nennt kein
  berechnetes Attribut; ein Ausdruck vom Typ `INTEGER` passt auch zu einem Attribut vom Typ `DECIMAL`. Bei einem
  anderen Befehl gibt es `properties` nicht. `typeId` ist ein Literal vom Typ `TEXT` und steht in `schemaRefs`; ein
  anderer Ausdruck an `typeId` ist `PROCESS_DEFINITION_INVALID`.
- `properties` setzt Attribute vom Typ `DATE`, `DATETIME` und `ENUM` mit Ausdrücken desselben Typs. Eine
  `ENUM`-Konstante gehört zur Werteliste des registrierten Attributs. Ein `TEXT`-Literal oder eine fremde
  `ENUM`-Konstante an einem `ENUM`-Attribut ist `PROCESS_DEFINITION_INVALID`.
- `UPDATE_OBJECT` schreibt auf die aktuelle Version des Objekts, nicht genannte Attribute bleiben. Gleich heißt gleicher
  Wert, nicht gleiche Schreibweise: `2.0` und `2.00` sind derselbe Wert. Ein Befehl entfernt keinen Wert. Nennt er ein
  pseudonymisiertes Attribut, wirkt er stets und ist nie ohne Wirkung. Einen neuen Wert eines pseudonymisierten
  Attributs, auch beim Anlegen, setzen Sie im Klartext; der Befehl speichert seine geschützte Form. Was bei einem
  Ausfall gilt, steht unter
  [Pseudonymisierung](pseudonymisierung.md#die-pseudonymisierung-einrichten).
- Ändert sich das Schema von `typeId` nach der Aktivierung so, dass ein genanntes Attribut fehlt oder nicht mehr passt,
  lädt das Paket nicht mehr (`RULE_SNAPSHOT_UNAVAILABLE`).
- Fehlt bei der Ausführung der Wert eines genannten Felds oder Attributs, scheitert der Schritt mit `EVALUATION_ERROR`
  ohne Wirkung. Ein unbestimmter Wert, etwa eines noch nicht berechneten Attributs, und ein pseudonymisierter Wert
  zählen in einem Feld außerhalb von `properties` als fehlend. Lassen Sie ein nicht gewolltes Feld weg.
- Ein Wechsel einer Rolle sind zwei Befehle und zwei Transaktionen: erst beenden, dann zuweisen. Eine Relation mit
  höchstens einem Ziel wechseln Sie mit `REPLACE_RELATION`.
- Alles andere ist ausgeschlossen, etwa Objekte löschen, vom Framework geführte Relationen ändern, andere Zuweisungen
  beenden, den Lebenszyklus ändern oder über Anfragen entscheiden.
- Für Befehle gelten die übrigen Bedingungen wie für Principals, darunter Funktionstrennung und die Prüfung auf eigene
  Vorteile. Eine Abweisung ist auditiert.
- Schreibt ein Prozess ein Merkmal, prüft er auch, wer dessen Schutz beendet hat. Zählt diese Person als Auslöser,
  darf der Prozess das Merkmal an ihrer Identität nicht zu ihrem Vorteil ändern.
  Es gelten die [Ausnahmen](autorisierung-einrichten.md#ändern-ohne-an-eigenen-vorteilen-zu-scheitern).
  Gilt etwa die Ausnahme für die Aktivierung eines Regelpakets, das zwei verschiedene Personen mit Identität
  unterschrieben haben, zählen die Unterzeichnenden und die aktivierende Person für die alleinigen Folgen dieser
  Aktivierung nicht als Auslöser. Wer auch auf einem Weg ohne Ausnahme zur Änderung beigetragen hat, zählt weiterhin.

**Stand eines Befehls bei `ObjectChanged.v2`:** Hat sich das auslösende Objekt seit dem Ereignis geändert, bildet
`APPLY_COMMAND` den Befehl zweimal, auf dem Stand des Ereignisses und auf dem aktuellen, je mit Weg und Feldern:

- Eine eigene Schreibung hält je Attribut fest, was sie auf dem Ereignisstand bewirkt. Fehlt bei der späteren
  Lesung etwa das gespeicherte Ziel einer Beziehung, ist die Position offen. Ein Entzug am aktuellen Stand wirkt.
  Sonst wirkt der aktuelle Stand nur bei erlaubtem Zweig und wenn weder er noch ein möglicher nächster Befehl
  des Ereignisstands eine hinzugekommene Identität betrifft. Bei offener Kennung zählt jede hinzugekommene.
  Greift nach der Vorbereitung keiner dieser Fälle, prüft die Instanz die möglichen nächsten Befehle auf dem
  Ereignisstand. Sie folgt bei offenen Bedingungen beiden Zweigen, zuerst `then`, dann `otherwise`.
  Der erste zulässige `END_ASSIGNMENT` oder `DELETE_RELATION` mit bestehendem Ziel und ohne offenes Befehlsfeld
  wirkt im Zweifel. Ein Warteschritt zählt zum Weg, danach wählt der Befehl neu. Ein noch ausstehendes
  `EMIT_EVENT` beendet die Suche auf diesem Weg. Auch ein einschränkendes `UPDATE_OBJECT` wirkt nie im Zweifel.
  Zur Prüfung eigener Vorteile zählen die Urheber beider Stände. Weist die Vorbereitung den Entzug ab oder
  fehlt ein bestehendes Ziel auf allen geeigneten Wegen, endet die Instanz mit `PROVENANCE_MISSING`.
  Bei Betroffenheit und belegtem Auslöser entsteht die Folgeinstanz auch in diesem Fehlerabschluss.
- Die Versionshistorie nennt die tatsächlich geänderten Attributkennungen. Eine erneut geschriebene
  pseudonymisierte Position zählt auch bei gleicher Speicherform. Ein reguläres Update kann einen bereits fehlenden
  optionalen Pseudonymwert ausdrücklich mit `null` nennen. Die neue Version belegt dann diese Position.
  Die Herkunft eines unveränderten Nachbarn bleibt
  erhalten. Bei Altständen ohne Positionsmenge entscheidet die belegte Historie über die benötigte Position.
- Eine Feldkopie bewahrt die Herkunft eines fremd geänderten Werts. Fehlt für eine benötigte Position der Beleg,
  endet der Schritt mit `PROVENANCE_MISSING` im Audit.
- Gleicher Weg und gleiche Felder: Der Befehl wirkt mit den Urhebern des Ereignisses und der gelesenen Stände.
- Nennt einer der beiden Befehle eine Identität, die das Objekt seit dem Ereignis geändert hat, wirkt der Stand des
  Ereignisses. Für die spätere Änderung entsteht eine Folgeinstanz derselben Definition.
- Sonst wirkt der aktuelle Stand, geprüft auch gegen die Urheber der späteren Änderungen. Weist die Prüfung auf eigene
  Vorteile ihn ab, wirkt der Stand des Ereignisses.
- Führt der gewählte Stand an einem `BRANCH` einen anderen Weg als den gelaufenen, wechselt die Instanz den Weg: Der
  Befehl entfällt, die Instanz setzt am anderen Ziel dieses `BRANCH` fort, und dieser Schritt läuft erst beim nächsten
  Aufruf. Schon ausgeführte Befehle bleiben wirksam. Endet der andere Weg ohne Befehl, endet die Instanz; betraf der
  entfallene Befehl eine Identität, die das Objekt seit dem Ereignis geändert hat, entsteht auch hier die Folgeinstanz.
- Je Instanz und Änderung, die zur Folgeinstanz führt, entsteht höchstens eine: Ein weiterer Befehl derselben Instanz,
  der wegen derselben Änderung den Stand des Ereignisses wählt, legt keine zweite an. Ein Befehl, der das wegen einer
  neueren Änderung tut, auch ein nach einem Wegwechsel erneut erreichter, legt die Folgeinstanz zu dieser Änderung an.
- Wechselt die Instanz an einem `BRANCH` vom aktuellen Stand zurück auf den des Ereignisses, wählt sie dort den
  aktuellen Stand erst wieder nach einer weiteren Änderung des Objekts durch andere an einem Attribut, das die Regel
  dieses `BRANCH` liest.
- Liest der aktuelle Stand auf seinem Weg oder in einem Feld ein unbestimmtes Attribut, wirkt der Stand des
  Ereignisses, wenn sein nächster Befehl ein Entzug ist (`END_ASSIGNMENT` oder `DELETE_RELATION`), auch hinter einem
  Warteschritt. Das gilt auch für ein `EVALUATE_RULE`: Es hält dann das Ergebnis aus dem Stand des Ereignisses fest.
  Voraussetzung ist, dass die Instanz noch kein Attribut des auslösenden Objekts geschrieben hat und nicht aus einem
  früheren Stand der Anwendung stammt, der das nicht festhielt. In jedem anderen Fall scheitert der Versuch, und nichts
  wirkt.
- Fehlt die Herkunft einer Version des Objekts, endet die Instanz ohne Wirkung mit `EVALUATION_ERROR` in `FAILED`.
  Ebenso endet eine Instanz ohne festgehaltene Version des Ereignisses an einem noch nicht ausgeführten Befehl.

Diese Auswahl braucht für jede Befehlsart einen Kandidaten-Handler der Komposition. Lesen und Aktivierung eines Pakets
weisen unter `ObjectChanged.v2` jedes `APPLY_COMMAND` ohne ihn mit `PROCESS_DEFINITION_INVALID` ab.

**Wenn eine spätere Änderung den Schritt scheitern lässt.** Eine Person ändert ihre Abteilung, während der
Prozess noch die neue Rolle zuweisen und die alte beenden soll. Scheitert die Zuweisung wegen der Änderung,
kann die Instanz trotzdem die alte Rolle beenden. Sie lässt die Zuweisung aus. Ein endgültig abgewiesener
eigener Vorteil genügt dafür auch bei gleichen Angaben.

Das gilt bei `ObjectChanged.v2`, wenn auf dem Weg des Ereignisstands noch ein `END_ASSIGNMENT`,
`DELETE_RELATION` oder `REPLACE_RELATION` ansteht. Ein Entzug hinter einem Warteschritt oder einer Meldung
zählt mit. Eine Einschränkung durch ein geschriebenes Attribut zählt nicht. Es gelten diese Regeln.

- Scheitert die Auswertung einer Regel oder eines Befehls am aktuellen Stand mit `EVALUATION_ERROR` oder
  `EVALUATION_BUDGET_EXCEEDED`, verwendet der Schritt den auswertbaren Ereignisstand. Eine Abweisung bei der
  Vorbereitung greift bei verschiedenen Befehlen oder Wegen. Die Prüfung eigener Vorteile hat Vorrang.
- Ein Entzug muss auf dem Ereignisstand zulässig sein. Eine Ersetzung setzt die bisherige Beziehung voraus.
  Andere Befehle lässt die Instanz aus. Ein ausgelassenes Feld bleibt unverändert. Führt die Instanz die
  Liste `originalState`, schützt der Eintrag auch ohne weiteren Entzug vor einer Zuweisung nach dem stehen
  gebliebenen Wert, wenn ein späterer Schritt das Feld unmittelbar am auslösenden Objekt liest.
  Nach einer fremden Änderung gilt die gewöhnliche Wahl. Ältere Instanzen ohne diese Liste lassen den
  Befehl ebenfalls aus. Bei einer späteren Lesung gilt für sie die gewöhnliche Wahl ohne diese Sperre.
- Bei einem anderen Auslöser, bei einem erst beim Schreiben bemerkten Konflikt, bei fehlender Herkunft,
  Versionskonflikt, fehlendem Port oder Ausfall der Policy oder Pseudonymisierung gilt der jeweilige Fehlerweg.
  Belegt ein anderes Objekt den eindeutigen Wert und sind beide Kandidaten gleich, scheitert der Versuch.
  Eine offene Position unterliegt den Regeln zum Entzug im Zweifel.

Beim Rückgriff zählt das Weiterlaufen nicht als Fehlversuch. Scheitert auch der Befehl auf dem Ereignisstand
und darf die Instanz ihn nicht auslassen, entscheidet der Fehler des aktuellen Stands über die Wiederholung.
Fehlt ein solcher Fehler oder zählt der Fehler des Ereignisstands keinen Versuch, gilt der des Ereignisstands.
Eine Abweisung wegen eines eigenen Vorteils auf dem Ereignisstand bleibt zusätzlich im Audit, auch beim Auslassen.
Scheitert etwa die letzte Ersetzung einer Beziehung am aktuellen Stand mit `RELATION_INVALID` und am Ereignisstand
mit `OWN_ADVANTAGE_REJECTED`, zählt ein Versuch wegen `RELATION_INVALID`.

Der Prozess kann regulär enden. Prüfen Sie im [Audit](betrieb-audit.md#das-audit-eines-mandanten-lesen)
die ausgelassenen Befehle und tragen Sie nötige Änderungen von Hand nach.

Wirkt ein anderer Stand als der des Ereignisses, wirkt der Rückgriff, wechselt der Weg, entsteht eine Folgeinstanz
oder wählt der Prozess einen Entzug im Zweifel (Grund `REVOKED_IN_DOUBT`) oder bei einem unbestimmten Attribut
(Grund `UNDETERMINED_ATTRIBUTE` oder `ADDED_IDENTITY`), schreibt das Audit
`PROCESS_STEP_SELECTION` mit `EXECUTED` und dem Feld `processSelection`; beim Wegwechsel nennt es den `BRANCH`. Fehlt
die Herkunft, schreibt es `PROCESS_STEP_SELECTION` mit `REJECTED`. Werte, die eine
Regel über Relationen liest, und andere Auslöser wertet der Schritt auf dem aktuellen Stand aus.

Beispiel eines Schritts:

```json
{"stepId": "link", "type": "APPLY_COMMAND", "commandType": "CREATE_RELATION", "fields": {
  "relationTypeId": {"op": "literal", "type": "TEXT", "value": "x_mentor"},
  "sourceId": {"op": "attr", "source": "resource", "name": "$id"},
  "targetId": {"op": "attr", "source": "resource", "name": "x_mentor_id"}
}}
```

Beispiel eines Schritts, der ein Attribut des auslösenden Objekts setzt:

```json
{"stepId": "status", "type": "APPLY_COMMAND", "commandType": "UPDATE_OBJECT", "fields": {
  "typeId": {"op": "literal", "type": "TEXT", "value": "identity"},
  "objectId": {"op": "attr", "source": "resource", "name": "$id"},
  "properties": {
    "x_status": {"op": "literal", "type": "TEXT", "value": "onboarding"}
  }
}}
```

## Nachschlagen: Beispiel

Datei `onboarding.json`; die Attribute `x_…` sind Erweiterungen des Typs `identity`:

```json
{
  "formatVersion": "1",
  "packageId": "onboarding",
  "version": "1.0.0",
  "schemaRefs": ["identity"],
  "rules": [
    {
      "ruleId": "display_name", "typeId": "identity",
      "effect": {
        "kind": "SET_CALCULATED_ATTRIBUTE", "attributeId": "x_display_name",
        "value": {"op": "concat", "args": [
          {"op": "attr", "source": "resource", "name": "x_given_name"},
          {"op": "literal", "type": "TEXT", "value": " "},
          {"op": "attr", "source": "resource", "name": "x_family_name"}
        ]}
      }
    },
    {
      "ruleId": "family_name_blank", "typeId": "identity",
      "when": {"op": "eq", "args": [
        {"op": "trim", "args": [{"op": "coalesce", "args": [
          {"op": "attr", "source": "resource", "name": "x_family_name"},
          {"op": "literal", "type": "TEXT", "value": ""}
        ]}]},
        {"op": "literal", "type": "TEXT", "value": ""}
      ]},
      "effect": {"kind": "REJECT", "code": "FAMILY_NAME_BLANK"}
    },
    {
      "ruleId": "joins_finance", "typeId": "identity",
      "when": {"op": "eq", "args": [
        {"op": "attr", "source": "resource", "name": "x_department"},
        {"op": "literal", "type": "TEXT", "value": "finance"}
      ]},
      "effect": {"kind": "DECIDE", "decision": "FINANCE", "explanation": "Abteilung ist finance"}
    }
  ],
  "processes": [
    {
      "id": "finance_onboarding",
      "trigger": {"eventType": "ObjectChanged.v2", "typeId": "identity", "change": "CREATED"},
      "steps": [
        {"stepId": "check", "type": "EVALUATE_RULE", "ruleId": "joins_finance"},
        {"stepId": "route", "type": "BRANCH", "on": "check", "then": "assign", "otherwise": "END"},
        {"stepId": "assign", "type": "APPLY_COMMAND", "commandType": "ASSIGN_ROLE", "fields": {
          "identityId": {"op": "attr", "source": "resource", "name": "$id"},
          "roleId": {"op": "literal", "type": "UUID", "value": "6f1c2a9e-3b57-4d0a-9c1e-8a4f2b7d5e10"}
        }}
      ]
    }
  ]
}
```
