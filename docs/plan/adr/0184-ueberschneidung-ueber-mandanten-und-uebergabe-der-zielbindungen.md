# ADR-0184: Überschneidung über Mandanten hinweg und Übergabe der Zielbindungen von `iam`

**Status:** Accepted

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Supersedes:** [ADR-0169](0169-abloesung-und-stilllegung-einer-zielbindung.md) Entscheidung Nr. 2 allein im Halbsatz
„alle anderen Bindungen schon“, soweit er nie freigegebene Bindungen erfasst (Teil A Nr. 3). Alles Übrige der ADR-0169
gilt fort.

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c), i), l),
[LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) b), c),
[LH-FA-37](../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung),
[LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) i)

**Schärft:**
[SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 3 a) und
Nr. 5 f),
[SPEC-674](../../../spec/specification.md#spec-674--module-blf-provisioning-api-und-blf-provisioning-schnitt-und-migration)
Nr. 4 b),
[SPEC-677](../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre) Nr. 2 a),
[SPEC-679](../../../spec/specification.md#spec-679--bestand-abweichungen-audit-und-datensätze-der-bibliothek) Nr. 3,
[SPEC-386](../../../spec/specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute) Nr. 6,
[SPEC-301](../../../spec/specification.md#spec-301--mandantenverwaltung) Nr. 5 b),
[SPEC-428](../../../spec/specification.md#spec-428--initialisierung-und-abschalten) Nr. 1,
[SPEC-440](../../../spec/specification.md#spec-440--objekt--und-relationsports) Nr. 6,
[SPEC-446](../../../spec/specification.md#spec-446--datensätze-und-recordstore) Nr. 5,
[SPEC-357](../../../spec/specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber) Nr. 2 und Nr. 3,
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek),
[ARC-222](../../../spec/architecture.md#arc-222)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

Die ADR hat drei Teile:

- **Teil A** regelt die Freigabe und die Prüfung auf Überschneidung in der Bibliothek.
- **Teil B** regelt den Weg der Betreiberübergabe von `iam` in die Bibliothek.
- **Teil C** regelt, wie der Löschlauf eines Mandanten dessen Datensätze in Tabellen der Installation entfernt.

Teil B und Teil C sind je für sich annehmbar. Teil A setzt Teil C voraus. Er verwendet die Frist aus
[ADR-0183](0183-entzug-und-wiederholung-nach-unbekanntem-ausgang.md); ohne deren Annahme hat kein Aufruf eine Frist, und
ein früherer Bereich zählt, bis der Ausgang geklärt ist. Wird nur Teil B angenommen, prüft die Übergabe wie bisher
beschrieben, und die Lücke von Teil A bleibt offen.

## Kontext

`SPEC-675` Nr. 3 a) prüft jede Freigabe gegen alle Bindungen der Installation, gleich welcher Mandant. Die Freigabe
läuft in einer Transaktion ihres Mandanten. Diese Transaktion kommt an `blf_prov_binding` eines anderen Mandanten nicht
heran: Der Persistenzadapter erzwingt den Mandanten in jeder Abfrage (`SPEC-300` Nr. 5, `SPEC-441` Nr. 2 g)). Daraus
folgen vier Lücken; die fünfte ist davon unabhängig.

1. **Lesen:** Kein Weg liefert der Freigabe die Bereiche der anderen Mandanten.
2. **Gleichzeitigkeit:** Zwei Freigaben in verschiedenen Mandanten teilen keine Sperre. Jede liest den Stand vor der
   anderen, und beide werden `ACTIVE`.
3. **Schreiben:** Überschneiden sich zwei Ziele von `iam`, werden beide `BLOCKED` (`SPEC-674` Nr. 4 b)). Die Übergabe
   des einen Mandanten kann weder die Bindung noch die Auditkette des anderen schreiben.
4. **Übergabe:** `blf-security` nimmt die Übergabe an und hat keine Kante auf ein IAM-Modul. Der einzige Vertrag,
   `TargetRemovalParticipant`, meldet allein das Entfernen; eine unveränderte Übergabe endet vorher.
5. **Löschen:** Tabellen der Installation erreicht `eraseTenant` nicht. `SPEC-301` Nr. 5 b) und `SPEC-357` Nr. 2 a)
   verlangen, dass der Löschlauf die Belegungen der Zugänge entfernt. Der Löschlauf liegt in `open-iam-identity`, die
   Belegungen führt `blf-security`, und kein Vertrag verbindet beide. Ohne ihn bliebe ein Zugang eines gelöschten
   Mandanten für immer belegt. Für die Bereiche aus Teil A gälte dasselbe.

Lücke 1 bis 3 betrifft jede Fachdomäne (Teil A), Lücke 4 allein `iam` (Teil B), Lücke 5 jeden Mandanten (Teil C).

**Technik oder Zusage?** Das Verhalten ist zugesagt:
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c) verlangt Abgrenzung „auch
über Zielbindungen, Mandanten und Fachdomänen hinweg“, und das Kriterium zu überlappenden Bindungen verlangt die
Abweisung „auch bei unterschiedlichen Mandanten“. Der Weg dorthin ist Technik, mit **einer Ausnahme**:
[LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) b) zählt abschließend auf,
welche Daten keinem Mandanten gehören. Die Aufzeichnung, welcher Mandant welchen Bereich eines Ziels belegt, steht nicht
darin; die gleichartige für Zugänge schon. Teil A braucht deshalb einen Satz im Lastenheft (Frage 1). `SPEC-501` Nr. 10
a) nennt Bindungen zwar Betreiberdaten der Installation. Das trägt aber nur einen Hinweis an den Betreiber, keine
Abweisung, und nicht für Bindungen, die Personen eines Mandanten vorlegen.

**Darf der Mandant erfahren, dass ein Bereich belegt ist?**
[LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c) lässt ein *Objekt* eines
anderen Mandanten wie ein nicht vorhandenes erscheinen. Eine Bindung ist kein solches Objekt, und die verlangte
Abweisung verrät notwendig, dass etwas den Bereich belegt. Mehr verrät sie nicht: weder wer noch was. Die Antwort sagt
auch nicht, dass es ein anderer Mandant ist; wer die eigenen Bindungen kennt, kann darauf schließen.

## Entscheidung

### Teil A — Prüfung und Freigabe über Mandanten

Wir wählen **ein Verzeichnis der belegten Bereiche in einer Tabelle der Installation und eine gemeinsame Sperrzeile, die
jede Transaktion nimmt, bevor sie darin prüft oder belegt**.

1. **Verzeichnis.** `blf_installation_prov_area` führt je Bereich einer freigegebenen Bindung einen Eintrag: Mandant als
   `holder`, Fachdomäne, `bindingId`, `endpoint`, Bereich, Klassen, `coordinationRef`. Eine Bindung hat beliebig viele
   Einträge, je `endpoint` und Teil einen. Das trägt schon heute mehrere `endpoints` einer Bindung von `iam` und mehrere
   Teile nach [ADR-0175](0175-zielbindung-mit-mehreren-teilen.md), ohne neue Regel. Maßgeblich für die Bindung selbst
   bleibt `blf_prov_binding`.
2. **Sperrzeile.** `blf_installation_prov_lock` hat eine Zeile. Wer prüft oder belegt, sperrt sie ausschließlich bis zum
   Commit. So sieht die zweite von zwei gleichzeitigen Freigaben den Eintrag der ersten. Freigaben sind selten; dass sie
   in der ganzen Installation nacheinander laufen, ist hinnehmbar. Worker nehmen die Zeile nie; sie sperren vor jedem
   Schreibaufruf die eigene Zielbindung geteilt, und eine Übergabe, die deren Bereich ändert, sperrt sie
   ausschließlich.
3. **Was zählt.** Einträge haben Bindungen, die je `ACTIVE` waren, und jede übergebene Bindung von `iam`, bis sie
   `RETIRED` sind. Eine nur vorgelegte Bindung zählt nicht mehr, auch nicht zwischen zwei Fachdomänen außer `iam`. Sonst
   könnte ein Mandant durch eine bloße Vorlage die Freigabe eines anderen verhindern, und von zwei vorgelegten Bindungen
   käme keine zur Freigabe. Sicher bleibt es: Nur eine freigegebene Bindung schreibt, und die zweite Freigabe wird
   abgewiesen.
   **Früherer Bereich:** Entfernt oder ersetzt der Betreiber ein Ziel von `iam` oder ändert er dessen Endpunkte oder
   `container`, kann ein alter Aufruf im bisherigen Bereich noch wirken. Der Eintrag bleibt deshalb für andere belegt,
   bis kein vorher begonnener Auftrag mehr läuft und die Frist jedes offenen Aufrufs vorbei ist
   ([ADR-0183](0183-entzug-und-wiederholung-nach-unbekanntem-ausgang.md)). Das Ende steht am Eintrag; niemand muss
   ihn dafür zum richtigen Zeitpunkt löschen.
4. **Beide gesperrt.** Überschneiden sich zwei Ziele von `iam` in verschiedenen Mandanten, sperrt die Übergabe die
   eigene Bindung und setzt an den Einträgen der anderen `contested`. Dieser Vermerk gilt sofort als Sperrgrund: Vor
   jedem Schreibaufruf und in jeder Lesesicht wird er gelesen. `BLOCKED`, `version` und Audit schreibt der andere
   Mandant in seiner nächsten eigenen Transaktion. Kein Mandant schreibt so in Bestand oder Kette eines anderen.
5. **Aufheben.** Wie bisher prüft jede Übergabe eine gesperrte Bindung ihres Mandanten erneut, jetzt auch eine mit
   `contested`. Fällt die Überschneidung weg, wird sie `ACTIVE`. Der Mandant, dessen Bindung wegfällt, hebt die Sperre
   des anderen nicht auf.
6. **Wer sieht was.** Der Mandant sieht `BINDING_OVERLAP`, immer in derselben Form, gleich ob die andere Bindung ihm,
   einer anderen Fachdomäne oder einem anderen Mandanten gehört. Der Betreiber sieht die Kennungen beider Bindungen: im
   Bericht der Initialisierung (`overlaps`) und in einem Logeintrag je Abweisung. Ohne ihn erführe er bei einer
   abgewiesenen Freigabe nie, welche Bindung im Weg steht, denn sie steht in keinem Bericht. Bereiche und Adressen nennt
   beides nicht.
7. **Mandant gesperrt oder gelöscht.** Ein gesperrter Mandant behält seine Bereiche. Beim Löschen gibt sie der Löschlauf
   frei, zusammen mit den Bindungen. Ein Aufruf mit unbekanntem Ausgang hält sie dann nicht mehr auf: Seit der Sperre
   des Mandanten geht kein Aufruf mehr hinaus, und bis zum Löschlauf vergeht mindestens ein Tag, in der Vorgabe 30.
8. **Restore.** Verzeichnis und Bindungen liegen in derselben Datenhaltung und kommen aus derselben Sicherung; sie
   passen zusammen. Die Einträge entfallen beim Restore deshalb nicht, anders als die Belegungen der Zugänge. Jede
   Initialisierung vergleicht sie dennoch je Mandant mit den Bindungen. Einen fehlenden Eintrag legt sie erst nach der
   Prüfung auf Überschneidung an: Hat inzwischen ein anderer den Bereich, wird die Bindung ohne Eintrag gesperrt, nicht
   die andere. Eine Bindung ohne eigenen Eintrag schreibt nicht.
9. **Reihenfolge der Sperren.** Die Sperrzeile kommt nach allen bisherigen Sperren des Mandanten und vor den
   Zielbindungen; der Kettenkopf des Audits bleibt der letzte.

**Warum kein Deadlock über Mandanten?** Wer die Sperrzeile hält, wartet danach nur noch auf Zeilen des eigenen Mandanten
und auf Einträge anderer. Einen Eintrag hält außer ihm nur, wer ihn entfernt oder sein Ende fortschreibt: ein Worker am
Ende eines Versuchs, eine Stilllegung oder der Löschlauf. Keiner davon fordert danach die Sperrzeile an, und jeder nimmt
mehrere Einträge in der Reihenfolge des Primärschlüssels. Übergabe und Freigabe desselben Mandanten ordnet die
Sperrzeile; den Löschlauf trennen Rechtezähler und Mandantensatz, die er ausschließlich hält, von beiden. Ein übriger
Deadlock ist wie bisher `CONFLICT` und wird wiederholt.

### Teil B — Übergabe von `iam` an die Bibliothek

Wir wählen **einen zweiten Vertrag neben `TargetRemovalParticipant`, den `blf-security` in der Transaktion jeder
Übergabe ruft**.

1. **Vertrag.** `TargetBindingParticipant` in `blf-api`, umgesetzt von `open-iam-provisioning`, Pflicht allein mit
   diesem Modul. `foreign` sagt vor dem ersten Schreiben, welche Kennungen einer anderen Fachdomäne gehören. `adopted`
   erhält nach der Annahme die vollständige Liste der Bindungen mit `TARGET` und die ausdrücklich entfernten Kennungen.
2. **Vollständige Liste statt Unterschied.** Der Teilnehmer vergleicht selbst mit `blf_prov_binding`. Damit braucht es
   für erste Initialisierung, Wiederholung, unveränderte Übergabe und Übergabe nach einem Restore nur einen Weg.
   **Weglassen entfernt nichts,** wie nach `SPEC-357` Nr. 4. Nach einem Restore gibt es keinen Stand, an dem eine Lücke
   der Liste auffiele. Eine gespeicherte Bindung, die weder genannt noch ausdrücklich entfernt ist, wird deshalb
   `BLOCKED` und nicht `RETIRED`: Ihre Entzüge bleiben offen und gemeldet, ihr Bereich bleibt belegt, und der Betreiber
   erfährt es. Nennt die Liste dasselbe Ziel unter einer anderen Kennung, ist es ein Ersatz; sonst hinge ein offener
   Entzug an der alten Bindung fest, obwohl das Ziel übergeben ist.
3. **Unveränderte Übergabe.** `adopted` läuft auch dann. Ist nichts zu ändern und nichts gesperrt, schreibt der Aufruf
   nichts und nimmt die Sperrzeile nach Teil A nicht. Sonst ändert er allein Zielbindungen; der Stand der Übergabe
   bleibt, und `OPERATOR_BINDING_CHANGE` entsteht nicht.
4. **Reihenfolge.** Prüfen samt `foreign`, Stand der Übergabe, Belegungen der Zugänge, `removed` je entferntem Ziel,
   dann `adopted`, zuletzt Audit.
5. **Fehler.** Eine Überschneidung ist kein Fehler. Eine Ausnahme rollt die ganze Übergabe zurück; es gibt keinen
   Zustand, in dem `blf-security` die neue Liste führt und die Bibliothek die alte.

### Teil C — Löschlauf und Tabellen der Installation

Wir wählen **einen gemeinsamen Vertrag, über den jedes Modul seine Datensätze eines Mandanten in Tabellen der
Installation freigibt**.

1. **Vertrag.** `TenantErasureParticipant` in `blf-api`. `releaseInstallationRecords` entfernt höchstens `limit`
   Datensätze des Mandanten und nennt ihre Zahl. Der Teilnehmer nennt sein Modul, damit ein fehlender auffällt, auch
   wenn ein anderer gebunden ist.
2. **Umsetzung.** Sofort `blf-security` für die Belegungen der Zugänge; `blf-provisioning` kommt mit Teil A hinzu.
3. **Aufruf.** Allein der Löschlauf ruft, je Transaktion einen Teilnehmer, unter denselben Sperren und mit derselben
   Gruppengröße wie sonst. Der Mandant wird erst `DELETED`, wenn jeder Teilnehmer 0 geliefert hat. Nach einem Abbruch
   setzt der nächste Lauf fort.
4. **Pflicht.** Fehlt der Teilnehmer eines Moduls, das solche Datensätze führt, scheitert die Initialisierung mit
   `PORT_NOT_CONFIGURED`.

**Zusage oder Technik?** Technik. Das Entfernen verlangt schon
[LH-FA-37](../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) mit `SPEC-301` Nr. 5 b); offen ist nur der Weg.

**Geprüfte Abläufe**

| Ablauf | Ergebnis | Fall |
|---|---|---|
| Freigaben in Mandant A und B gleichzeitig, B liegt im Teilbaum von A | eine gelingt, die andere `BINDING_OVERLAP` | `PRV-CT-135` |
| B legt nur vor, A gibt frei | A gelingt; die Freigabe von B danach nicht | `PRV-CT-135` |
| Übergabe in B überschneidet ein aktives Ziel von `iam` in A | beide schreiben nicht, ab dem Commit von B | `PRV-CT-136` |
| Danach entfernt B sein Ziel; A übergibt unverändert | A wird `ACTIVE`, seine Aufträge laufen | `PRV-CT-136` |
| Danach übergibt A nicht | A bleibt gesperrt, wie heute im selben Mandanten; der Bericht nennt es | `PRV-CT-136` |
| Entferntes Ziel mit unbekanntem Ausgang | belegt bis zum Ende der Frist, danach frei, auch ohne weiteren Auftrag | `PRV-CT-137` |
| Ziel von A wechselt von `container` a nach b, während ein Aufruf in a läuft; B erhält a | B `BLOCKED` bis zum Ende der Frist, A schreibt in b weiter | `PRV-CT-137` |
| Eintrag von A fehlt, B wird im selben Bereich `ACTIVE`, danach Initialisierung | A `BLOCKED`, B unverändert | `PRV-CT-137` |
| Neustart während des Löschlaufs | der Abgleich legt keinen freigegebenen Eintrag neu an | `PRV-CT-137` |
| Zwei letzte Aufträge eines entfernten Ziels enden gleichzeitig | der zweite sieht den ersten; das spätere Ende gilt | `PRV-CT-138` |
| Betreiber vergisst nach einem Restore ein Ziel mit offenem Entzug | Bindung `BLOCKED`, Entzug offen und gemeldet; nach einer Übergabe mit ihr läuft er | `PRV-CT-139` |
| Nach einem Restore nennt die Liste das Ziel unter neuer Kennung | Ersatz, der offene Entzug läuft unter der neuen | `PRV-CT-139` |
| Mandant gesperrt, dann gelöscht | bis zum Löschlauf belegt, danach frei | `PRV-CT-137` |
| Restore auf einen Stand vor der Löschung | Mandant wieder `DELETION_PENDING`, belegt bis zum Löschlauf | `PRV-CT-137` |
| Freigabe in A, Löschlauf in B, Worker in beiden | kein Stillstand | `PRV-CT-138` |
| Ziel von A wechselt von a nach b, während ein Worker einen Aufruf in a festhalten will | entweder sieht die Übergabe den Aufruf, und a bleibt belegt, oder der Worker sendet nicht mehr in a | `PRV-CT-138` |
| Abbruch in `adopted` | alter Stand in `blf-security` und Bibliothek | `PRV-CT-140` |
| Löschlauf bricht nach der ersten Gruppe der Belegungen ab | der nächste setzt fort; `DELETED` erst ohne Belegung | Testfall des Löschlaufs |

## Fragen an den Operator

1. **Lastenheft (Voraussetzung für Teil A).** Soll
   [LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) b) in der Aufzählung der
   Daten, die keinem Mandanten gehören, nach der Aufzeichnung der belegten Zugänge ergänzt werden um:

   ```text
   die Aufzeichnung, welcher Mandant welchen Verwaltungsbereich eines Ziels belegt und ob er sich mit dem eines
   anderen überschneidet (LH-FA-62 c)),
   ```

   **Empfehlung: ja.** Ohne den Satz lässt sich die zugesagte Abgrenzung über Mandanten nur prüfen, indem ein Aufruf
   Zeilen anderer Mandanten liest. Das widerspräche b) deutlicher. Lautet die Antwort nein, kommt Teil A nicht zur
   Annahme.
2. **Teil A** annehmen? **Empfehlung: ja**, nach Frage 1 und mit Teil C. Zu entscheiden ist dabei eine Folge: Eine
   freigegebene Bindung belegt ihren Bereich auch dann, wenn der Betreiber ihr keine Zugangsdaten zugeordnet hat. Zwei
   Personen eines Mandanten können so ein späteres Ziel eines anderen Mandanten sperren, ohne selbst schreiben zu
   können. Der Betreiber sieht beide Bindungen im Logeintrag, kann die fremde aber nicht selbst stilllegen.
   - **a) Hinnehmen (Empfehlung).** Der Vorgang braucht zwei berechtigte Personen, ist auditiert und schreibt nichts.
   - **b) Den Bereich erst mit einer passenden Zuordnung des Betreibers belegen.** Das schließt den Fall aus. Dafür muss
     jede Übergabe von Zugangsdaten selbst auf Überschneidung prüfen und kann eine freigegebene Bindung nachträglich
     sperren. Teil A müsste vor der Annahme entsprechend geändert werden.
3. **Teil B** annehmen? **Empfehlung: ja.** Er hängt nicht von Frage 1 ab.
4. **Teil C** annehmen? **Empfehlung: ja.** Er hängt von keiner anderen Frage ab.

## Verglichene Alternativen

**Teil A**

| Alternative | Vorteil | Nachteil |
|---|---|---|
| A1 — Freigabe in einer Transaktion der Installation | sieht alle Mandanten, keine neue Tabelle | Audit des Mandanten verlangt dessen Geltungsraum (`SPEC-441` Nr. 7); jede Freigabe und Übergabe liefe ohne den Schutz der Mandantengrenze |
| A2 — Lauf der Installation nach der Mandantentransaktion | Freigabe bleibt im Mandanten | Zwischenzustand „freigegeben, noch nicht geprüft“; die Freigabe kann ihr Ergebnis nicht mehr nennen; der Lauf schreibt danach doch in jeden Mandanten |
| A3 — Leseport über alle Mandanten, ohne Sperrzeile | wenig Neues | zwei gleichzeitige Freigaben gelingen beide; bricht die Isolation des Adapters |
| A4 — eindeutige Belegung mit `insertIfAbsent` wie bei Zugängen | Muster besteht, keine Sperrzeile | erkennt nur Gleichheit, weder Teilbaum noch Alias noch „nicht bestimmbar“ |
| A5 — Sperre je `endpoint` statt einer Zeile | Freigaben an verschiedenen Zielen laufen nebeneinander | Verschiedene Adressen können dasselbe Ziel sein; dann sperren beide Verschiedenes und sehen einander nicht |
| **A6 — Verzeichnis und eine Sperrzeile (gewählt)** | Prüfung und Freigabe in einer Transaktion des Mandanten; ein Vergleich für alle Formen | Freigaben laufen nacheinander; ein Satz im Lastenheft |

**Teil B**

| Alternative | Vorteil | Nachteil |
|---|---|---|
| B1 — `TargetRemovalParticipant` erweitern | ein Vertrag | seine Aufrufe gelten je Ziel und nur beim Entfernen; die vollständige Liste passt nicht hinein, und bestehende Umsetzungen brechen |
| B2 — `blf-security` ruft `blf-provisioning` direkt | kein Vertrag | Kante eines Kern-Moduls auf die optionale Bibliothek, durch `SPEC-674` Nr. 1 verboten |
| B3 — die Bibliothek liest den Stand der Übergabe später nach | `blf-security` bleibt unverändert | nicht dieselbe Transaktion; zwischen Übergabe und Nachlesen gilt die alte Bindung weiter, auch eine entfernte |
| **B4 — eigener Vertrag mit vollständiger Liste (gewählt)** | ein Weg für alle Übergaben, dieselbe Transaktion | ein Vertrag mehr |

**Teil C**

| Alternative | Vorteil | Nachteil |
|---|---|---|
| C1 — `open-iam-identity` ruft `blf-security` direkt | kein Vertrag | neue Kante auf die Umsetzung eines anderen Moduls; mit Teil A eine zweite auf die optionale Bibliothek |
| C2 — ein eigener Vertrag je Modul | jeder Vertrag nennt seinen Gegenstand | gleiche Regeln mehrfach; der Löschlauf wächst mit jeder Tabelle |
| C3 — `eraseTenant` erfasst auch Tabellen der Installation über die Spalte `holder` | kein Vertrag | `holder` ist nicht überall ein Mandant (`blf_installation_target_lock` führt darin den Halter der Sperre); das Schema bräuchte eine neue Angabe |
| **C4 — ein gemeinsamer Vertrag, je Modul ein Teilnehmer (gewählt)** | eine Regel für alle Tabellen; ein weiteres Modul ändert den Löschlauf nicht | ein Vertrag mehr |

## Konsequenzen

- **Aufwand,** getrennt von der Wahl: zwei Tabellen und ein Feld im Grundschema von `blf-provisioning` (Teil A),
  ein Vertrag für die Übergabe (Teil B), ein Vertrag für den Löschlauf (Teil C).
- **Längere Wartezeit:** Eine Übergabe mit sehr vielen Zielen hält andere Freigaben auf. Überschreitet das Warten die
  Sperrzeit, ist es `CONFLICT` und wird wiederholt, zuletzt `PERSISTENCE_UNAVAILABLE`.
- **Akzeptiert — belegter Bereich ohne Zugang:** Eine freigegebene Bindung belegt ihren Bereich auch ohne Zugangsdaten
  des Betreibers. Zwei Personen eines Mandanten können so ein späteres Ziel eines anderen sperren. Schreiben kann ihre
  Bindung nicht. Der Betreiber sieht sie im Logeintrag; freigeben muss sie der belegende Mandant (Frage 2).
- **Akzeptiert — Wartezeit nach einem Wechsel:** Ein früherer Bereich eines Ziels von `iam` ist nach einem unbekannten
  Ausgang erst mit dem Ende der Frist frei, ohne Angabe des Betreibers erst nach deren Nachtrag. Danach braucht die
  wartende Bindung eine erneute Übergabe oder Freigabe.
- **Akzeptiert — Rückschluss:** Ein Mandant kann durch Freigabeversuche erfahren, dass ein Bereich belegt ist. Die
  zugesagte Abweisung lässt sich davon nicht trennen. Jeder Versuch braucht zwei Personen und wird auditiert.
- **Akzeptiert — verzögertes Audit:** Zwischen `contested` und dem Audit des betroffenen Mandanten vergeht Zeit, bei
  einem gesperrten Mandanten bis zu seiner Freigabe oder der nächsten Initialisierung. Die Wirkung ist sofort da.
- **Akzeptiert — Adressen in einer gemeinsamen Tabelle:** `endpoint` und Bereich stehen im Klartext, weil ein Prüfwert
  keinen Teilbaum erkennt. Sie verlassen die Bibliothek nicht.
- **[ADR-0175](0175-zielbindung-mit-mehreren-teilen.md):** Der Satz, eine vorgelegte Fassung zähle „wie jede vorgelegte
  Bindung“, heißt mit Teil A Nr. 3: Sie zählt bis zur Freigabe nicht. Der Satz, zwei Freigaben am selben Ziel liefen
  nacheinander, ist mit der Sperrzeile erfüllt. Die Freigabe einer Fassung tauscht die Einträge aus.

## Fitness Function

| Prüfung | Gate |
|---|---|
| `PRV-CT-135` bis `PRV-CT-140` am Double | `make contract-test` |
| dieselben an PostgreSQL, mit echten Sperren | `make integration-test-blf-persistence-postgresql` |
| keine Tabelle `blf_installation_` mit `tenant_id` (`SPEC-256` Nr. 11 c)) | `make test` |
| Löschlauf mit der Umsetzung aus `blf-security`, zwei Mandanten, mehrere Gruppen, Abbruch (Teil C) | `make test` |
| `TEN-E2E-004`, erweitert (Teil C) | `make e2e-embedded` |
| keine Kante von `blf-security` auf die Bibliothek oder ein IAM-Modul, keine von `open-iam-identity` auf `blf-security` | `make architecture-check` |

## Entwurf der Spezifikation

### Zu Teil A

**SPEC-675 Nr. 3 a):** „Die Bibliothek prüft die Freigabe gegen alle Bindungen der Installation in `blf_prov_binding`“
wird „Die Bibliothek prüft die Freigabe gegen alle freigegebenen Bindungen der Installation (d))“. Der Teilsatz „für die
Prüfung einer Bindung von `iam` auch eine Bindung einer anderen Fachdomäne, die noch nie `ACTIVE` war,“ entfällt. Neu:

> - d) **Verzeichnis der Bereiche:** `blf_installation_prov_area` (SPEC-679 Nr. 3) führt je freigegebener Bindung und je
>   Paar aus `endpoint` und Bereich einen Eintrag. Freigegeben im Sinn von a) ist eine Bindung, die je `ACTIVE` war, und
>   jede übergebene Bindung der Fachdomäne `iam`, auch in `BLOCKED`; eine nur vorgelegte ist es nicht und hat keinen
>   Eintrag. Die Einträge bestehen, bis die Bindung `RETIRED` ist. Jede Transaktion, die auf Überschneidung prüft oder
>   Einträge anlegt oder ändert, sperrt vorher die Zeile in `blf_installation_prov_lock` ausschließlich und liest danach
>   jeden Eintrag, der sich nach a) mit ihr überschneiden kann, gleich welches Mandanten, auch unter einem Alias. Das
>   sind `approveBinding`, die Übergabe und die Übertragung nach SPEC-674 Nr. 4 b) und d) und der Abgleich nach SPEC-428
>   Nr. 1. Wer allein Einträge entfernt oder `countsUntil` fortschreibt, sperrt die Zeile nicht und nimmt sie danach in
>   derselben Transaktion auch nicht. Die Freigabe einer Ablösung (Nr. 7) ersetzt die Einträge der Vorgängerin. Die
>   Freigabe einer neuen Fassung (Nr. 5 b)) ersetzt in derselben Transaktion die Einträge der geltenden; eine vorgelegte
>   Fassung hat keine. Ausnahmen innerhalb eines Mandanten entscheidet die Bibliothek nach `blf_prov_binding`. Eine
>   Bindung eines anderen Mandanten liest oder ändert sie nie.
>   - (1) **Früherer Bereich:** Entfernt oder ersetzt eine Übergabe eine Bindung von `iam` oder nennt sie einen ihrer
>     Bereiche nicht mehr, bleibt dessen Eintrag als früherer (`former`) neben den neuen. Er sperrt andere, nicht eine
>     Bindung desselben Ziels, und berechtigt sie nicht zum Schreiben. Er zählt, solange ein Auftrag des Ziels, der vor
>     dem Entfernen bzw. der Änderung begonnen hat, in `IN_PROGRESS` steht, und danach bis `countsUntil`, dem spätesten
>     Ende der Frist der offenen Aufrufe des Ziels (SPEC-674 Nr. 4 b)). Hat einer keine Frist, bleibt `countsUntil`
>     leer, und der Eintrag zählt weiter. Ist kein Aufruf offen, entfällt der Eintrag mit dem Ende des letzten solchen
>     Auftrags, ohne einen solchen sofort. Welche Aufträge vorher begonnen haben, hält die Übergabe an der Zielbindung
>     fest (`areaOrders`), nicht am Eintrag. `countsUntil` schreiben die Übergabe, das Ende des Versuchs und
>     `checkBindings` fort. Ein Eintrag, der nicht mehr zählt, hält keine Freigabe auf; die nächste Transaktion unter
>     der Sperrzeile, die ihn liest, entfernt ihn. Solange `areaOrders` nicht leer ist, bleibt `countsUntil` leer. In
>     `countsUntil` gehen allein Aufrufe ein, die vor dem Entfernen bzw. der Änderung begonnen haben. Bei einem Ersatz
>     gehen `areaOrders` und frühere Einträge auf die neue Bindung über.
>   - (2) **Erneutes Lesen:** Wer Einträge entfernt, `countsUntil` fortschreibt oder wegen `contested` `BLOCKED`
>     schreibt, sperrt zuerst die Zielbindung ausschließlich und liest danach Aufträge, Bindung und Einträge erneut. Ein
>     nicht mehr zählender Eintrag eines anderen Mandanten braucht dessen Zielbindung nicht, ebenso der Löschlauf, der
>     den Mandantensatz ausschließlich hält.
> - e) **Sichtbarkeit:** Antwort, Fehler, Lesesicht und Audit eines Mandanten nennen bei `BINDING_OVERLAP` weder die
>   andere Bindung noch deren Mandanten, Fachdomäne oder Bereich und sind für jede überschneidende Bindung gleich. Je
>   Abweisung einer Freigabe und je Sperre nach SPEC-674 Nr. 4 b) schreibt die Bibliothek nach dem Ende der Transaktion
>   für den Betreiber einen Logeintrag der Stufe `WARN` mit `BindingKey` (SPEC-428 Nr. 1) der eigenen und jeder
>   überschneidenden Bindung, ohne Adresse und Bereich. `overlaps` und dieser Logeintrag gehen an keinen Principal.

**SPEC-675 Nr. 5 f),** nach dem Satz zu `findings`:

> Trägt ein Eintrag der Bindung `contested` (SPEC-674 Nr. 4 b)), zeigen `state`, `blockedCode` und `findings`
> `BLOCKED` und `BINDING_OVERLAP`, auch bevor der Mandant die Sperre festgeschrieben hat.

**SPEC-674 Nr. 4 b),** nach „werden beide `BLOCKED`“:

> Gehört die andere zu einem anderen Mandanten, setzt die Übergabe an deren Einträgen (SPEC-675 Nr. 3 d)) `contested`.
> Der Vermerk wirkt ab dem Commit als Sperrgrund `BINDING_OVERLAP`. An einem früheren Eintrag (SPEC-675 Nr. 3 d) (1))
> setzt sie ihn nicht; er sperrt allein die übergebene Bindung. `BLOCKED`, `version` und Audit-Ereignis schreibt die
> nächste Transaktion des anderen Mandanten, die die Bindung zum Schreiben sperrt: die Bearbeitung eines Auftrags,
> `checkBindings` oder eine Übergabe. Jede Übergabe prüft auch eine Bindung mit `contested` erneut. Ergibt die Prüfung
> keine Überschneidung, entfällt `contested` mit dem Sperrgrund; sonst entfernt ihn nichts.

**SPEC-674 Nr. 4 b),** statt des Satzes, nach dem eine entfernte Bindung weiter zählt, solange ein Auftrag ihres Ziels
in `IN_PROGRESS` steht oder `outcomeUnknown` trägt:

> Gegen eine Bindung mit anderer `targetId`, anderem Mandanten oder anderer Fachdomäne zählen eine entfernte oder
> ersetzte Bindung und ein Bereich, den eine geänderte Übergabe nicht mehr nennt, bei der Überschneidung weiter, solange
> SPEC-675 Nr. 3 d) (1) es verlangt.

Dahinter stehen die Sätze zur Frist aus [ADR-0183](0183-entzug-und-wiederholung-nach-unbekanntem-ausgang.md); sie gelten
damit auch für den geänderten Bereich. Das dort genannte gespeicherte Ende ist `countsUntil` am Eintrag.

**SPEC-677 Nr. 2 a),** Ziffer 2 am Ende:

> Als solcher Sperrgrund gilt auch `contested` an einem Eintrag der Bindung und das Fehlen eines Eintrags für einen
> ihrer Bereiche (SPEC-675 Nr. 3 d)); ein früherer zählt nicht als solcher. Vor jedem Schreibaufruf sperrt die
> Transaktion, die ihn festhält, die Zielbindung geteilt und prüft darunter Bindungsrevision, `contested` und Einträge.
> Erst nach ihrem Commit wird gesendet. Eine Übergabe, die eine Bindung entfernt, ersetzt oder ihren Bereich ändert,
> sperrt sie ausschließlich und liest erst danach Aufträge und offene Aufrufe. Die Sperrzeile der Bereiche nimmt der
> Worker nicht.

Diese Transaktion ist dieselbe, die den offenen Aufruf nach SPEC-677 Nr. 3 vor dem Senden speichert
([ADR-0183](0183-entzug-und-wiederholung-nach-unbekanntem-ausgang.md)). Deshalb sieht die Übergabe jeden Aufruf, der im
bisherigen Bereich noch gesendet wird. Die Reihenfolge nach SPEC-386 Nr. 6 bleibt.

**SPEC-679 Nr. 3,** neue Datensätze ohne `tenant_id`:

> `blf_installation_prov_area` mit dem Primärschlüssel `(holder, binding_id, position)`: `holder` ist die `tenantId`,
> dazu `domain_id`, `endpoint`, Art und Name des Teils (Art `target` ohne Namen für das ganze Ziel), die Klassen,
> `coordination_ref`, `contested`, `former` und `counts_until`, dazu ein Index über `endpoint`, Art und Name.
> `blf_installation_prov_lock` mit `lock_key` und einer Zeile. Beide verlassen die Bibliothek allein nach SPEC-675 Nr. 3
> e) und SPEC-428 Nr. 1. `eraseTenant` erreicht sie nicht (SPEC-446 Nr. 3 i)). `blf_prov_binding` erhält `areaOrders`,
> die Aufträge nach SPEC-675 Nr. 3 d) (1).

Zu Teil B gehört in **SPEC-679 Nr. 3** der Satz: „`blf_prov_binding` führt für `iam` die `targetId`.“

**SPEC-386 Nr. 6,** Sperrreihenfolge, nach „Prozessinstanzen (aufsteigend nach `instanceId`)“:

> die Sperrzeile der Bereiche (SPEC-675 Nr. 3 d)), Zielbindungen (aufsteigend nach `bindingId`), Einträge der Bereiche
> (aufsteigend nach Primärschlüssel),

**SPEC-301 Nr. 5 b),** in der Aufzählung nach „Bindungen des Betreibers …“: „, Zielbindungen“. **SPEC-440 Nr. 6:**
`blf-provisioning` setzt `TenantErasureParticipant` (Teil C) für `blf_installation_prov_area` um und entfernt die
Einträge aufsteigend nach dem Primärschlüssel, auch frühere. Als Umsetzung nennen die Spezifikation und die Tabelle der
Verträge in der Sicht dann neben `blf-security` auch `blf-provisioning`.

**SPEC-428 Nr. 1,** `checkBindings`, nach „schreibt Sperren mit ihrem Audit“:

> , gleicht zuvor je Mandant, auch einem gesperrten, die Einträge der Bereiche (SPEC-675 Nr. 3 d)) mit den Bindungen ab

und danach:

> Fehlende Einträge legt der Abgleich unter der Sperrzeile und nach der Prüfung nach SPEC-675 Nr. 3 a) an. Überschneidet
> sich die Bindung mit einem vorhandenen Eintrag, wird allein sie `BLOCKED` mit `BINDING_OVERLAP`, auditiert, für jede
> Fachdomäne; an der anderen ändert sich nichts. Sie bleibt ohne Eintrag, bis eine Freigabe oder Übergabe sie erneut
> prüft. Einen Mandanten mit `erasureStartedAt` übergeht der Abgleich. Einträge ohne freigegebene Bindung entfernt er,
> außer früheren, die noch zählen; `contested` erhält er. Ohne Abweichung schreibt er nichts und nimmt die Sperrzeile
> nicht. Die Befunde bildet `checkBindings` erst, wenn jeder Mandant übertragen und abgeglichen ist. `applyRestore`
> entfernt keinen Eintrag, anders als die Belegungen nach SPEC-357 Nr. 2 a).

**Sicht:** `ARC-222` nennt das Verzeichnis der belegten Bereiche der Installation.

### Zu Teil B

**SPEC-440 Nr. 6:**

```text
TargetBindingParticipant {                                                // Umsetzung open-iam-provisioning
  foreign(tx, tenantId, bindingIds: Set<Text>): Set<Text>                 // SPEC-357 Nr. 2
  adopted(tx, tenantId, bindings: List<OperatorBinding>,                  // SPEC-357 Nr. 3
          removedBindingIds: Set<Text>)
}
```

> `foreign` liefert die Kennungen, die im Mandanten eine Zielbindung einer anderen Fachdomäne trägt, und schreibt
> nichts. `adopted` erhält jede Bindung mit `kind = TARGET` des geltenden Stands, auch eine leere Liste, dazu
> `removedBindingIds` der Übergabe, und überträgt sie nach SPEC-674 Nr. 4 b). Beide sind Pflicht allein mit
> `open-iam-provisioning`; fehlt die Umsetzung, ist das `PORT_NOT_CONFIGURED`. Eine Ausnahme rollt die Transaktion der
> Übergabe zurück.

**SPEC-357 Nr. 2:** „Ergibt `TargetBindingParticipant.foreign` für die Kennungen mit `TARGET` einen Treffer, ist die
Übergabe `OPERATOR_BINDING_INVALID`.“ Der Aufruf steht vor dem ersten Schreiben.

**SPEC-357 Nr. 3,** am Ende:

> Jede angenommene Übergabe ruft in ihrer Transaktion einmal `TargetBindingParticipant.adopted`, auch eine unveränderte
> und die erste nach einem Restore, nach den Belegungen (Nr. 2 a)) und nach `TargetRemovalParticipant.removed` jedes
> entfernten Ziels, vor `OPERATOR_BINDING_CHANGE`. Eine abgewiesene ruft es nicht. Danach nimmt die Transaktion allein
> noch den Kettenkopf des Audits.

**SPEC-674 Nr. 4 b),** nach „in derselben Transaktion nach `blf_prov_binding`“:

> (`TargetBindingParticipant`, SPEC-440 Nr. 6). Verglichen wird mit den gespeicherten Bindungen von `iam`. Für eine, die
> die Liste nicht nennt und die nicht `RETIRED` ist, gilt der erste zutreffende Punkt:
>
> - (1) Nennt die Liste eine Bindung mit derselben `targetId`, ist es ein Ersatz (SPEC-357 Nr. 4), auch wenn
>   `removedBindingIds` die alte Kennung nicht nennt.
> - (2) Nennt `removedBindingIds` sie, ist sie entfernt und wird `RETIRED`.
> - (3) Sonst, etwa nach einem Restore, wird sie `BLOCKED` mit `BINDING_NOT_ACTIVE`, auditiert, und behält ihre
>   Bereiche. Ihre Entzüge bleiben offen und gemeldet. Die Bibliothek schreibt nach dem Ende der Transaktion einen
>   Logeintrag der Stufe `WARN` mit ihrem `BindingKey` (SPEC-428 Nr. 1), und der Bericht jeder folgenden Initialisierung
>   nennt sie. Eine spätere Übergabe, die sie nennt, prüft sie wie eine neue.
>
> Wechselt eine genannte Kennung ihre `targetId`, gilt für ihr bisheriges Ziel (1), wenn die Liste es unter einer
> anderen Kennung nennt; sonst bleiben seine Aufträge offen, ohne Schreibzugriff und gemeldet.
>
> Ohne Unterschied und ohne eine mit `BINDING_OVERLAP` gesperrte Bindung schreibt der Aufruf nichts.

**SPEC-440 Nr. 6 g):** Bei den nicht immer nötigen Verträgen steht nach „`TargetRemovalParticipant`“ „und
`TargetBindingParticipant`“.

**Sicht:** Die Tabelle der Verträge zwischen Modulen erhält `TargetBindingParticipant` (`blf-api`, Umsetzung
`open-iam-provisioning`, Aufrufer `blf-security`).

### Zu Teil C

**SPEC-440 Nr. 6:**

```text
TenantErasureParticipant {                       // Umsetzung blf-security
  module: Text                                   // Artefaktname
  releaseInstallationRecords(tx, tenantId, limit): Int                    // SPEC-301 Nr. 5 b)
}
```

> `TenantErasureParticipant` ruft allein der Löschlauf eines Mandanten. `releaseInstallationRecords` entfernt höchstens
> `limit` Datensätze des Mandanten aus den Tabellen `blf_installation_` des Moduls, aufsteigend nach dem
> Primärschlüssel, und nennt ihre Zahl; 0 heißt, dass keiner mehr besteht. Datensätze anderer Mandanten bleiben
> unberührt. Ein `limit` unter 1 ist ein Programmfehler (Ausnahme ohne Fehlercode), und nichts wird entfernt. Der Aufruf
> nimmt keine Sperre, die nach SPEC-386 Nr. 6 vor den gehaltenen steht; Rechtezähler und Mandantensatz hält der
> Aufrufer. Jedes Modul, das in einer solchen Tabelle einen Mandanten als `holder` führt, stellt genau einen Teilnehmer;
> das ist `blf-security` mit `blf_installation_binding_claim`. Die Komposition übergibt dem Löschlauf alle. Fehlt der
> eines gebundenen Moduls oder ist er doppelt, scheitert die Initialisierung mit `PORT_NOT_CONFIGURED`.

**SPEC-440 Nr. 6 g):** Bei den nicht immer nötigen Verträgen steht „`TenantErasureParticipant` allein mit
`open-iam-identity`“.

**SPEC-301 Nr. 5 b),** „Bindungen des Betreibers samt Belegungen (SPEC-357 Nr. 2 a))“ wird „Bindungen des Betreibers“,
und nach dem Satz mit der Aufzählung:

> Seine Datensätze in Tabellen der Installation entfernt der Lauf über jeden `TenantErasureParticipant` (SPEC-440 Nr.
> 6), je Transaktion mit einem Teilnehmer und `limit = TENANT_ERASURE_BATCH_SIZE`, bis er 0 liefert. Den Schritt nach
> c) beginnt er erst, wenn in diesem Lauf jeder Teilnehmer 0 geliefert hat.

**SPEC-357 Nr. 2 a):** „Die Freigabe für den Löschlauf entfernt je Aufruf …“ bis zum Ende des Buchstabens wird „Der Weg
ist `TenantErasureParticipant` (SPEC-440 Nr. 6)“. **SPEC-446 Nr. 5,** Zeile `blf_installation_binding_claim`: anfügen
„, im Löschlauf entfernt über `TenantErasureParticipant`“.

**Sicht:** Die Tabelle der Verträge zwischen Modulen erhält `TenantErasureParticipant` (`blf-api`, Umsetzung
`blf-security`, Aufrufer `open-iam-identity`).

## Fälle

Jeder Fall läuft mit zwei Mandanten A und B, soweit nicht anders genannt.

| Kennung | Teil | Kriterium | Fall und Orakel |
|---|---|---|---|
| `PRV-CT-135` | A | c), i), überlappende Bindungen | Zwei gleichzeitige Freigaben in A und B, je eigener Lauf mit gleichem Bereich, Teilbaum, Alias und nicht bestimmbarer Abgrenzung: genau eine wird `ACTIVE`, die andere ist `BINDING_OVERLAP`, bleibt `PROPOSED` und schreibt nicht. B hat allein vorgelegt: Freigabe in A gelingt, die von B danach nicht. Antwort und Audit gleichen bytegenau, bis auf Kennungen und Zeit, denen bei einer überschneidenden Bindung im selben Mandanten. Der Logeintrag nennt beide `BindingKey`, weder `endpoint` noch Bereich. Gleiche `coordinationRef` mit Beleg der Komposition: beide `ACTIVE` |
| `PRV-CT-136` | A | c), l) | `iam`-Ziel in A `ACTIVE` mit offenem Entzug, Übergabe in B im selben Bereich: B `BLOCKED`. Vor jeder Transaktion von A zeigt dessen Lesesicht `BLOCKED` mit `BINDING_OVERLAP`, und in Bestand und Auditkette von A ist keine Zeile neu. Worker in A: kein Schreibaufruf, `BINDING_NOT_ACTIVE`, `version` um eins erhöht, ein Audit-Ereignis, eine Meldung `PROTECTIVE_MEASURE_BLOCKED`. Der Bericht nennt je die andere in `overlaps`, auch bei der ersten Initialisierung mit beiden Zielen, in der A vor B übertragen wird. B entfernt sein Ziel: A bleibt gesperrt; unveränderte Übergabe in A: `ACTIVE`, Entzug `VERIFIED`. Zweiter Endpunkt einer Bindung überschneidet: gleiches Ergebnis |
| `PRV-CT-137` | A | c), j) | Stillgelegt: Bereich frei. Manuell gesperrt und erneut vorgelegt: belegt. Entferntes `iam`-Ziel mit unbekanntem Ausgang: belegt, nach dem Ende der Frist ohne weitere Übergabe und ohne Zielaufruf in A frei; ohne Frist weiter belegt. Eigener Lauf: Aufruf von A in a läuft, A erhält `container` b, B erhält a: B `BLOCKED`, A schreibt in b und nicht in a; der Aufruf endet `UNKNOWN`: B weiter `BLOCKED`; Uhr über die Frist, erneute Übergabe in B: `ACTIVE`. Ebenso, wenn A das Ziel unter neuer `bindingId` mit anderem Endpunkt ersetzt. Aufruf endet bekannt: sofort frei. Zwei offene Aufrufe: frei nach dem späteren Ende. Ein neuer unbekannter Ausgang in b verlängert a nicht. B gesperrt und in `DELETION_PENDING`: belegt; Löschlauf mit `limit` 1 und Abbruch dazwischen: setzt fort, danach kein Eintrag von B, Bereich in A freigebbar, Einträge von A unverändert. Restore mit Angabe: Einträge bestehen, Belegungen der Zugänge nicht. Eintrag fehlt: kein Schreibaufruf; nächste Initialisierung legt ihn an. Eigener Lauf: Eintrag von A fehlt, B wird im selben Bereich `ACTIVE`; nächste Initialisierung, vor jeder Übergabe: A `BLOCKED` mit `BINDING_OVERLAP`, B unverändert, zu keiner Zeit beide `ACTIVE`. Neustart, nachdem der Löschlauf die erste Gruppe freigegeben hat: Kein Eintrag entsteht neu. Neue Fassung ohne den Teil p2: mit der Freigabe ist p2 für B frei, vorher nicht; ein allein vorgelegter Teil p3 ist frei. Überzähliger Eintrag: danach fort. Zweite Initialisierung schreibt nichts |
| `PRV-CT-138` | A | c) | Gestellte Reihenfolgen an PostgreSQL: Freigabe in A hält die Sperrzeile, zugleich Löschlauf in B, Worker in A und B, Übergabe in B: Alle enden ohne `40P01`; die Übergabe wartet und sieht den Eintrag von A. Ein Worker schreibt weiter, während die Sperrzeile gehalten ist. Überschrittene Sperrzeit: Wiederholung, danach `PERSISTENCE_UNAVAILABLE` ohne Wirkung. Eigener Lauf: Die zwei letzten Aufträge eines entfernten Ziels enden gleichzeitig: `countsUntil` steht auf dem späteren Ende, bei zwei bekannten Ausgängen bleibt kein Eintrag. Eigener Lauf: Eine Übergabe hebt `contested` zwischen Lesen und Schreiben des Workers auf: Die Bindung bleibt `ACTIVE`. Eigener Lauf: Übergabe wechselt A von a nach b und hält vor dem Commit; ein Worker will in a senden: Er wartet und sendet danach nicht in a. Umgekehrt hält er den Aufruf zuerst fest: a bleibt belegt |
| `PRV-CT-139` | B | l) | Erste Übergabe mit zwei Zielen, einem mit zwei Endpunkten: `adopted` einmal mit beiden, Zielbindungen `ACTIVE`. Unveränderte: `adopted` einmal, keine neue `version`, kein `OPERATOR_BINDING_CHANGE`. Leere Liste mit genannter Entfernung: `removed` vor `adopted`, Bindung `RETIRED`. Nach einem Restore fehlt eine Bindung mit offenem Entzug in der Liste: `BLOCKED` mit `BINDING_NOT_ACTIVE`, Bereich belegt, ein Logeintrag, Entzug offen und einmal gemeldet, im Bericht der nächsten Initialisierung genannt; nach einer Übergabe mit ihr `ACTIVE`, Entzug `VERIFIED`. Mit ihr in `removedBindingIds`: `RETIRED`. Nennt die Liste nach dem Restore dasselbe Ziel unter neuer Kennung: Ersatz, Entzug unter der neuen `VERIFIED`, die alte `RETIRED`. Nennt die Liste nach dem Restore zwei Ziele unter vertauschten Kennungen, je mit offenem Entzug: Beide sind Ersatz, jeder Entzug wird am eigenen Ziel `VERIFIED`; wechselt eine Kennung zu einem anderen Ziel und nennt die Liste das bisherige nicht mehr: dessen Entzug offen, ohne Schreibzugriff und gemeldet. `DOMAIN_TARGET` steht nicht in der Liste |
| `PRV-CT-140` | B | l), i) | Kennung einer anderen Fachdomäne: `OPERATOR_BINDING_INVALID`, `REJECTED` im Audit, `adopted` nicht gerufen, nichts geändert. Ausnahme in `adopted`: Stand, Belegungen, Aufträge und Zielbindungen unverändert, die Wiederholung gelingt. Überschneidung: Übergabe gelingt. Vertrag nicht gebunden: `PORT_NOT_CONFIGURED`; ohne `open-iam-provisioning` startet die Komposition ohne ihn |
| `TEN-E2E-004`, anfügen | C | [LH-FA-37](../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) | A und B mit Bindungen des Betreibers. Nach `DELETED` von A nennt `blf_installation_binding_claim` A nicht mehr, die Belegungen von B sind unverändert, und B übernimmt eine Bindung mit einer `SecretRef`, die A gehörte |
| Testfall des Löschlaufs | C | [LH-FA-37](../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) | Umsetzung aus `blf-security`, A mit mehr Belegungen, als eine Gruppe fasst, Abbruch nach der ersten: Der nächste Lauf setzt fort; A ist nicht `DELETED`, solange eine Belegung besteht. Zweiter Teilnehmer als Double: ebenso, bis auch er 0 liefert. `limit` 0: Ausnahme, nichts entfernt. Teilnehmer von `blf-security` fehlt, ein anderer ist gebunden: `PORT_NOT_CONFIGURED` |

## Rote Mutationen

| Teil | Mutation | Fall |
|---|---|---|
| A | Freigabe nimmt die Sperrzeile nicht | `PRV-CT-135` |
| A | Sperrzeile wird erst nach dem Lesen des Verzeichnisses genommen | `PRV-CT-135` |
| A | Verglichen wird allein mit Einträgen des eigenen Mandanten | `PRV-CT-135` |
| A | Vergleich allein auf Gleichheit; „nicht bestimmbar“ gilt als getrennt (je eine) | `PRV-CT-135` |
| A | Eine nur vorgelegte Bindung erhält einen Eintrag | `PRV-CT-135` |
| A | Antwort bzw. Audit nennt die andere Bindung (je eine) | `PRV-CT-135` |
| A | Logeintrag fehlt; er nennt den `endpoint` (je eine) | `PRV-CT-135` |
| A | `contested` wird nicht gesetzt | `PRV-CT-136` |
| A | Worker bzw. Lesesicht liest `contested` nicht (je eine) | `PRV-CT-136` |
| A | Unveränderte Übergabe übergeht eine Bindung mit `contested` | `PRV-CT-136` |
| A | Eintrag allein für den ersten Endpunkt | `PRV-CT-136` |
| A | Manuelle Sperre entfernt den Eintrag | `PRV-CT-137` |
| A | Eintrag entfällt trotz unbekannten Ausgangs; er bleibt nach dem Ende der Frist (je eine) | `PRV-CT-137` |
| A | Geänderter bzw. ersetzter Bereich wird sofort frei (je eine) | `PRV-CT-137` |
| A | `countsUntil` nimmt das früheste Ende; ein Aufruf ohne Frist zählt nicht (je eine) | `PRV-CT-137` |
| A | Früherer Eintrag erlaubt der eigenen Bindung das Schreiben; er sperrt sie (je eine) | `PRV-CT-137` |
| A | Abgleich legt ohne Prüfung an; er legt für einen Mandanten im Löschlauf an (je eine) | `PRV-CT-137` |
| A | Teilnehmer von `blf-provisioning` fehlt im Löschlauf; er entfernt Einträge anderer Mandanten (je eine) | `PRV-CT-137` |
| A | Befunde entstehen je Mandant vor der Übertragung der übrigen | `PRV-CT-136` |
| A | Entscheidung ohne erneutes Lesen unter der Sperre der Zielbindung | `PRV-CT-138` |
| A | Worker prüft die Bindung ohne Sperre | `PRV-CT-138` |
| A | Übergabe liest Aufträge vor der Sperre der Zielbindung | `PRV-CT-138` |
| A | Freigabe einer neuen Fassung lässt die Einträge der geltenden stehen; eine vorgelegte Fassung erhält Einträge (je eine) | `PRV-CT-137` |
| A | `countsUntil` steht schon, solange ein vorher begonnener Auftrag läuft; ein späterer Aufruf in b verlängert a (je eine) | `PRV-CT-137` |
| A | `applyRestore` leert das Verzeichnis | `PRV-CT-137` |
| A | Fehlender Eintrag gilt als frei zum Schreiben; der Abgleich fehlt (je eine) | `PRV-CT-137` |
| A | Sperrzeile nach den Zielbindungen; der Worker nimmt sie (je eine) | `PRV-CT-138` |
| B | `adopted` fehlt bei unveränderter Übergabe | `PRV-CT-139` |
| B | `adopted` läuft vor `removed` | `PRV-CT-139` |
| B | Nicht genannte Bindung bleibt `ACTIVE`; sie wird `RETIRED` (je eine) | `PRV-CT-139` |
| B | Ersatz nach einem Restore wird allein über `removedBindingIds` erkannt | `PRV-CT-139` |
| B | Eine Kennung mit anderer `targetId` gilt als unverändert; ihr offener Entzug wird am neuen Ziel gesendet (je eine) | `PRV-CT-139` |
| B | Logeintrag zur nicht genannten Bindung fehlt | `PRV-CT-139` |
| B | Liste enthält `DOMAIN_TARGET` | `PRV-CT-139` |
| B | `foreign` erst nach dem Schreiben des Stands; Treffer übergangen (je eine) | `PRV-CT-140` |
| B | `adopted` in eigener Transaktion | `PRV-CT-140` |
| B | Fehlender Vertrag bleibt unbemerkt | `PRV-CT-140` |
| C | Löschlauf ruft keinen bzw. allein den ersten Teilnehmer (je eine) | Testfall des Löschlaufs |
| C | Allein die erste Gruppe wird freigegeben; `DELETED` vor 0 (je eine) | Testfall des Löschlaufs |
| C | Belegungen von B werden mit entfernt | `TEN-E2E-004` |
| C | Fehlender Teilnehmer bleibt unbemerkt, weil ein anderer gebunden ist | Testfall des Löschlaufs |

## Gelesene Stellen

**Gesucht nach** `BINDING_OVERLAP`, `overlaps`, `blf_prov_binding`, `blf_installation_`, `coordinationRef`,
`approveBinding`, `RETIRED`, „nie `ACTIVE`“, `releaseClaims`, `eraseTenant`, `TargetRemovalParticipant`,
„Sperrreihenfolge“ in Spezifikation, Sicht, Plänen und ADRs. Gelesen und mit ihrem Ausgang: `SPEC-300` Nr. 5 bis Nr. 7 —
bleibt; `SPEC-441` Nr. 2 g) und Nr. 7 — bleibt, jede Transaktion bleibt in ihrem Mandanten; `SPEC-446` Nr. 3 a) und i) —
bleibt, die Tabellen tragen das vorgesehene Präfix; `SPEC-256` Nr. 11 — bleibt, der Mandant steht als `holder`;
`SPEC-357` Nr. 2 a) — Vergleich bleibt, den Weg zum Löschlauf nennt Teil C; `SPEC-366` Nr. 8 — bleibt;
`SPEC-301` Nr. 6 und Nr. 7 — bleibt; `SPEC-680` — bleibt; `PRV-CT-20`, `PRV-CT-27`, `PRV-CT-77`, `PRV-CT-79`,
`PRV-CT-112` — bleiben richtig, keiner verlangt, dass eine nur vorgelegte Bindung eine Freigabe verhindert; `PRV-CT-79`
gilt in der Fassung aus [ADR-0183](0183-entzug-und-wiederholung-nach-unbekanntem-ausgang.md). Zur Überarbeitung jede
Stelle, die Entfernen, Ersatz, Restore und unbekannten Ausgang regelt: `SPEC-357` Nr. 2 bis Nr. 4 — bleiben, Weglassen
entfernt nichts; `SPEC-357` Nr. 4 i) — bleibt, die erneut genannte Kennung steht in `removedBindingIds`; `SPEC-674` Nr.
4 b) und d) — angepasst bzw. bleibt. Für Teil C jede Tabelle `blf_installation_` mit `holder`:
`blf_installation_binding_claim` — erfasst; `blf_installation_target_lock` — bleibt, der Halter ist kein Mandant, und
die Sperre läuft mit ihrer Lease ab.

Mit der Annahme in Lastenheft, Spezifikation und Sicht übernommen; maßgeblich ist seitdem ihr Text. Stellen, die der
Entwurf nicht nennt, sind dabei nachgezogen: `SPEC-300` Nr. 4 (Daten ohne Mandant), `SPEC-675` Nr. 5 a) (vorgelegte
Fassung), die Modultabelle, `SEC-227` und die Nachweismatrix. In `SPEC-386` Nr. 6 stehen Sperrzeile, Zielbindungen und
Einträge nach den Datensätzen eines externen Moduls statt unmittelbar nach den Prozessinstanzen: Ein solches Modul
schreibt zuerst eigene Datensätze und erfasst danach Bedarfe, wobei die Bibliothek die Zielbindung sperrt (`SPEC-446`
Nr. 7 d)). Das folgt der Entscheidung Teil A Nr. 9, nach allen bisherigen Sperren des Mandanten.

## Re-Evaluierungs-Trigger

Ein Betreiber meldet, dass Freigaben oder Übergaben an der gemeinsamen Sperrzeile bis `PERSISTENCE_UNAVAILABLE` warten,
oder eine Fachdomäne braucht häufige Freigaben im laufenden Betrieb; festgehalten als Beobachtung im
Beobachtungs-Register.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-23 | Proposed; Anlass ist die Prüfung auf Überschneidung über Mandanten, für die kein Weg festgelegt ist | löst [ADR-0169](0169-abloesung-und-stilllegung-einer-zielbindung.md) Nr. 2 teilweise ab |
| 2026-12-23 | Befunde F-1 bis F-9 des Reviews eingearbeitet, Teil C ergänzt, weiter `Proposed` | [ADR-0183](0183-entzug-und-wiederholung-nach-unbekanntem-ausgang.md) |
| 2026-12-23 | Befunde N-1 bis N-5 der Nachschau übernommen, weiter `Proposed` | [ADR-0175](0175-zielbindung-mit-mehreren-teilen.md) |
| 2026-12-23 | `Accepted` durch den Operator, Teil A, B und C; Frage 1 mit Ja, Frage 2 mit Variante a), Fragen 3 und 4 mit Ja beantwortet | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
