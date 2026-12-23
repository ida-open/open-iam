# ADR-0184: Überschneidung über Mandanten hinweg und Übergabe der Zielbindungen von `iam`

**Status:** Proposed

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
[SPEC-357](../../../spec/specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber) Nr. 2 und Nr. 3,
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek),
[ARC-222](../../../spec/architecture.md#arc-222)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

Die ADR hat zwei Teile. **Teil A** regelt die Freigabe und die Prüfung auf Überschneidung in der Bibliothek, **Teil B**
den Weg der Betreiberübergabe von `iam` in die Bibliothek. Jeder Teil ist für sich annehmbar. Wird nur Teil B
angenommen, prüft die Übergabe wie bisher beschrieben, und die Lücke von Teil A bleibt offen.

## Kontext

`SPEC-675` Nr. 3 a) prüft jede Freigabe gegen alle Bindungen der Installation, gleich welcher Mandant. Die Freigabe
läuft in einer Transaktion ihres Mandanten. Diese Transaktion kommt an `blf_prov_binding` eines anderen Mandanten nicht
heran: Der Persistenzadapter erzwingt den Mandanten in jeder Abfrage (`SPEC-300` Nr. 5, `SPEC-441` Nr. 2 g)). Daraus
folgen vier Lücken.

1. **Lesen:** Kein Weg liefert der Freigabe die Bereiche der anderen Mandanten.
2. **Gleichzeitigkeit:** Zwei Freigaben in verschiedenen Mandanten teilen keine Sperre. Jede liest den Stand vor der
   anderen, und beide werden `ACTIVE`.
3. **Schreiben:** Überschneiden sich zwei Ziele von `iam`, werden beide `BLOCKED` (`SPEC-674` Nr. 4 b)). Die Übergabe
   des einen Mandanten kann weder die Bindung noch die Auditkette des anderen schreiben.
4. **Übergabe:** `blf-security` nimmt die Übergabe an und hat keine Kante auf ein IAM-Modul. Der einzige Vertrag,
   `TargetRemovalParticipant`, meldet allein das Entfernen; eine unveränderte Übergabe endet vorher.

Lücke 1 bis 3 betrifft jede Fachdomäne (Teil A), Lücke 4 allein `iam` (Teil B).

**Technik oder Zusage?** Das Verhalten ist zugesagt:
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c) verlangt Abgrenzung „auch
über Zielbindungen, Mandanten und Fachdomänen hinweg“, und das Kriterium zu überlappenden Bindungen verlangt die
Abweisung „auch bei unterschiedlichen Mandanten“. Der Weg dorthin ist Technik, mit **einer Ausnahme**:
[LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) b) zählt abschließend auf,
welche Daten keinem Mandanten gehören. Die Aufzeichnung, welcher Mandant welchen Bereich eines Ziels belegt, steht nicht
darin; die gleichartige für Zugänge schon. Teil A braucht deshalb einen Satz im Lastenheft (Frage 1).

**Darf der Mandant erfahren, dass ein Bereich belegt ist?**
[LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c) lässt ein *Objekt* eines
anderen Mandanten wie ein nicht vorhandenes erscheinen. Eine Bindung ist kein solches Objekt, und die verlangte
Abweisung verrät notwendig, dass etwas den Bereich belegt. Mehr verrät sie nicht: weder wer noch was, noch dass es ein
anderer Mandant ist.

## Entscheidung

### Teil A — Prüfung und Freigabe über Mandanten

Wir wählen **ein Verzeichnis der belegten Bereiche in einer Tabelle der Installation und eine gemeinsame Sperrzeile, die
jede Transaktion nimmt, bevor sie darin prüft oder belegt**.

1. **Verzeichnis.** `blf_installation_prov_area` führt je Bereich einer freigegebenen Bindung einen Eintrag: Mandant als
   `holder`, Fachdomäne, `bindingId`, `endpoint`, Bereich, Klassen, `coordinationRef`. Eine Bindung hat beliebig viele
   Einträge, je `endpoint` und Teil einen. Das trägt schon heute mehrere `endpoints` einer Bindung von `iam` und später
   mehrere Teile nach [ADR-0175](0175-zielbindung-mit-mehreren-teilen.md), ohne neue Regel. Maßgeblich für die Bindung
   selbst bleibt `blf_prov_binding`.
2. **Sperrzeile.** `blf_installation_prov_lock` hat eine Zeile. Wer prüft oder belegt, sperrt sie ausschließlich bis zum
   Commit. So sieht die zweite von zwei gleichzeitigen Freigaben den Eintrag der ersten. Freigaben sind selten; dass sie
   in der ganzen Installation nacheinander laufen, ist hinnehmbar. Worker nehmen die Zeile nie.
3. **Was zählt.** Einträge haben Bindungen, die je `ACTIVE` waren, und jede übergebene Bindung von `iam`, bis sie
   `RETIRED` sind. Eine nur vorgelegte Bindung zählt nicht mehr, auch nicht zwischen zwei Fachdomänen außer `iam`. Sonst
   könnte ein Mandant durch eine bloße Vorlage die Freigabe eines anderen verhindern, und von zwei vorgelegten Bindungen
   käme keine zur Freigabe. Sicher bleibt es: Nur eine freigegebene Bindung schreibt, und die zweite Freigabe wird
   abgewiesen.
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
   Initialisierung vergleicht sie dennoch je Mandant mit den Bindungen und stellt sie bei Abweichung richtig. Eine
   Bindung ohne eigenen Eintrag schreibt nicht.
9. **Reihenfolge der Sperren.** Die Sperrzeile kommt nach allen bisherigen Sperren des Mandanten und vor den
   Zielbindungen; der Kettenkopf des Audits bleibt der letzte.

**Warum kein Deadlock über Mandanten?** Wer die Sperrzeile hält, wartet danach nur noch auf Zeilen des eigenen Mandanten
und auf Einträge anderer. Einen Eintrag hält außer ihm nur, wer ihn entfernt: ein Worker nach geklärtem Ausgang, eine
Stilllegung oder der Löschlauf. Keiner davon fordert danach die Sperrzeile an. Innerhalb eines Mandanten schließen
Rechtezähler und Mandantensatz Übergabe, Freigabe und Löschlauf gegeneinander aus; ein übriger Deadlock ist wie bisher
`CONFLICT` und wird wiederholt.

### Teil B — Übergabe von `iam` an die Bibliothek

Wir wählen **einen zweiten Vertrag neben `TargetRemovalParticipant`, den `blf-security` in der Transaktion jeder
Übergabe ruft**.

1. **Vertrag.** `TargetBindingParticipant` in `blf-api`, umgesetzt von `open-iam-provisioning`, Pflicht allein mit
   diesem Modul. `foreign` sagt vor dem ersten Schreiben, welche Kennungen einer anderen Fachdomäne gehören. `adopted`
   erhält nach der Annahme die vollständige Liste der Bindungen mit `TARGET`.
2. **Vollständige Liste statt Unterschied.** Der Teilnehmer vergleicht selbst mit `blf_prov_binding`. Damit braucht es
   für erste Initialisierung, Wiederholung, unveränderte Übergabe und Übergabe nach einem Restore nur einen Weg. Eine
   Bindung von `iam`, die nicht in der Liste steht, wird `RETIRED`.
3. **Unveränderte Übergabe.** `adopted` läuft auch dann. Ist nichts zu ändern und nichts gesperrt, schreibt der Aufruf
   nichts und nimmt die Sperrzeile nach Teil A nicht. Sonst ändert er allein Zielbindungen; der Stand der Übergabe
   bleibt, und `OPERATOR_BINDING_CHANGE` entsteht nicht.
4. **Reihenfolge.** Prüfen samt `foreign`, Stand der Übergabe, Belegungen der Zugänge, `removed` je entferntem Ziel,
   dann `adopted`, zuletzt Audit.
5. **Fehler.** Eine Überschneidung ist kein Fehler. Eine Ausnahme rollt die ganze Übergabe zurück; es gibt keinen
   Zustand, in dem `blf-security` die neue Liste führt und die Bibliothek die alte.

**Geprüfte Abläufe**

| Ablauf | Ergebnis | Fall |
|---|---|---|
| Freigaben in Mandant A und B gleichzeitig, B liegt im Teilbaum von A | eine gelingt, die andere `BINDING_OVERLAP` | `PRV-CT-135` |
| B legt nur vor, A gibt frei | A gelingt; die Freigabe von B danach nicht | `PRV-CT-135` |
| Übergabe in B überschneidet ein aktives Ziel von `iam` in A | beide schreiben nicht, ab dem Commit von B | `PRV-CT-136` |
| Danach entfernt B sein Ziel; A übergibt unverändert | A wird `ACTIVE`, seine Aufträge laufen | `PRV-CT-136` |
| Danach übergibt A nicht | A bleibt gesperrt, wie heute im selben Mandanten; der Bericht nennt es | `PRV-CT-136` |
| Entferntes Ziel mit unbekanntem Ausgang | Eintrag bleibt, bis er geklärt ist | `PRV-CT-137` |
| Mandant gesperrt, dann gelöscht | bis zum Löschlauf belegt, danach frei | `PRV-CT-137` |
| Restore auf einen Stand vor der Löschung | Mandant wieder `DELETION_PENDING`, belegt bis zum Löschlauf | `PRV-CT-137` |
| Freigabe in A, Löschlauf in B, Worker in beiden | kein Stillstand | `PRV-CT-138` |
| Abbruch in `adopted` | alter Stand in `blf-security` und Bibliothek | `PRV-CT-140` |

## Fragen an den Operator

1. **Lastenheft (Voraussetzung für Teil A).** Soll
   [LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) b) in der Aufzählung der
   Daten, die keinem Mandanten gehören, nach der Aufzeichnung der belegten Zugänge ergänzt werden um:

   ```text
   die Aufzeichnung, welcher Mandant welchen Verwaltungsbereich eines Ziels belegt (LH-FA-62 c)),
   ```

   **Empfehlung: ja.** Ohne den Satz lässt sich die zugesagte Abgrenzung über Mandanten nur prüfen, indem ein Aufruf
   Zeilen anderer Mandanten liest. Das widerspräche b) deutlicher. Lautet die Antwort nein, kommt Teil A nicht zur
   Annahme.
2. **Teil A** annehmen? **Empfehlung: ja**, nach Frage 1.
3. **Teil B** annehmen? **Empfehlung: ja.** Er hängt nicht von Frage 1 ab.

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

## Konsequenzen

- **Aufwand,** getrennt von der Wahl: zwei Tabellen im Grundschema von `blf-provisioning`, ein Vertrag für den
  Löschlauf, ein Vertrag für die Übergabe.
- **Längere Wartezeit:** Eine Übergabe mit sehr vielen Zielen hält andere Freigaben auf. Überschreitet das Warten die
  Sperrzeit, ist es `CONFLICT` und wird wiederholt, zuletzt `PERSISTENCE_UNAVAILABLE`.
- **Akzeptiert — Rückschluss:** Ein Mandant kann durch Freigabeversuche erfahren, dass ein Bereich belegt ist. Die
  zugesagte Abweisung lässt sich davon nicht trennen. Jeder Versuch braucht zwei Personen und wird auditiert.
- **Akzeptiert — verzögertes Audit:** Zwischen `contested` und dem Audit des betroffenen Mandanten vergeht Zeit, bei
  einem gesperrten Mandanten bis zu seiner Freigabe oder der nächsten Initialisierung. Die Wirkung ist sofort da.
- **Akzeptiert — Adressen in einer gemeinsamen Tabelle:** `endpoint` und Bereich stehen im Klartext, weil ein Prüfwert
  keinen Teilbaum erkennt. Sie verlassen die Bibliothek nicht.
- **[ADR-0175](0175-zielbindung-mit-mehreren-teilen.md)** (`Proposed`): Der Satz, eine vorgelegte Fassung zähle „wie
  jede vorgelegte Bindung“, heißt mit Teil A Nr. 3: Sie zählt bis zur Freigabe nicht. Der Satz, zwei Freigaben am
  selben Ziel liefen nacheinander, ist mit der Sperrzeile erfüllt. Die Freigabe einer Fassung tauscht die Einträge aus.

## Fitness Function

| Prüfung | Gate |
|---|---|
| `PRV-CT-135` bis `PRV-CT-140` am Double | `make contract-test` |
| dieselben an PostgreSQL, mit echten Sperren | `make integration-test-blf-persistence-postgresql` |
| keine Tabelle `blf_installation_` mit `tenant_id` (`SPEC-256` Nr. 11 c)) | `make test` |
| keine Kante von `blf-security` auf die Bibliothek oder ein IAM-Modul | `make architecture-check` |

## Entwurf der Spezifikation

### Zu Teil A

**SPEC-675 Nr. 3 a):** „Die Bibliothek prüft die Freigabe gegen alle Bindungen der Installation in `blf_prov_binding`“
wird „Die Bibliothek prüft die Freigabe gegen alle freigegebenen Bindungen der Installation (d))“. Der Teilsatz „für die
Prüfung einer Bindung von `iam` auch eine Bindung einer anderen Fachdomäne, die noch nie `ACTIVE` war,“ entfällt. Neu:

> - d) **Verzeichnis der Bereiche:** `blf_installation_prov_area` (SPEC-679 Nr. 3) führt je freigegebener Bindung und je
>   Paar aus `endpoint` und Bereich einen Eintrag. Freigegeben im Sinn von a) ist eine Bindung, die je `ACTIVE` war, und
>   jede übergebene Bindung der Fachdomäne `iam`, auch in `BLOCKED`; eine nur vorgelegte ist es nicht und hat keinen
>   Eintrag. Die Einträge bestehen, bis die Bindung `RETIRED` ist; die einer entfernten Bindung von `iam`, solange sie
>   nach SPEC-674 Nr. 4 b) weiter zählt. Dann entfernt sie die Transaktion, nach der kein Auftrag ihres Ziels mehr in
>   `IN_PROGRESS` steht oder `outcomeUnknown` trägt. Jede Transaktion, die auf Überschneidung prüft oder Einträge anlegt
>   oder ändert, sperrt vorher die Zeile in `blf_installation_prov_lock` ausschließlich und liest danach das ganze
>   Verzeichnis. Das sind `approveBinding`, die Übergabe nach SPEC-674 Nr. 4 b) und der Abgleich nach SPEC-428 Nr. 1.
>   Wer Einträge allein entfernt, sperrt die Zeile nicht und nimmt sie danach in derselben Transaktion auch nicht. Die
>   Freigabe einer Ablösung (Nr. 7) ersetzt die Einträge der Vorgängerin. Ausnahmen innerhalb eines Mandanten
>   entscheidet die Bibliothek nach `blf_prov_binding`. Eine Bindung eines anderen Mandanten liest oder ändert sie nie.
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
> Der Vermerk wirkt ab dem Commit als Sperrgrund `BINDING_OVERLAP`. `BLOCKED`, `version` und Audit-Ereignis schreibt die
> nächste Transaktion des anderen Mandanten, die die Bindung zum Schreiben sperrt: die Bearbeitung eines Auftrags,
> `checkBindings` oder eine Übergabe. Jede Übergabe prüft auch eine Bindung mit `contested` erneut. Ergibt die Prüfung
> keine Überschneidung, entfällt `contested` mit dem Sperrgrund; sonst entfernt ihn nichts.

**SPEC-677 Nr. 2 a),** Ziffer 2 am Ende:

> Als solcher Sperrgrund gilt auch `contested` an einem Eintrag der Bindung und das Fehlen ihrer Einträge (SPEC-675
> Nr. 3 d)). Die Bibliothek liest beides je Schreibaufruf mit der Prüfung der Bindungsrevision, ohne Sperre.

**SPEC-679 Nr. 3,** neue Datensätze ohne `tenant_id`:

> `blf_installation_prov_area` mit dem Primärschlüssel `(holder, binding_id, position)`: `holder` ist die `tenantId`,
> dazu `domain_id`, `endpoint`, der Bereich (ohne Wert das ganze Ziel), die Klassen, `coordination_ref` und `contested`.
> `blf_installation_prov_lock` mit `lock_key` und einer Zeile. Beide verlassen die Bibliothek allein nach SPEC-675 Nr. 3
> e) und SPEC-428 Nr. 1. `eraseTenant` erreicht sie nicht (SPEC-446 Nr. 3 i)).

**SPEC-386 Nr. 6,** Sperrreihenfolge, nach „Prozessinstanzen (aufsteigend nach `instanceId`)“:

> die Sperrzeile der Bereiche (SPEC-675 Nr. 3 d)), Zielbindungen (aufsteigend nach `bindingId`), Einträge der Bereiche
> (aufsteigend nach Primärschlüssel),

**SPEC-301 Nr. 5 b),** in der Aufzählung nach „Bindungen des Betreibers samt Belegungen (SPEC-357 Nr. 2 a))“:

> , Zielbindungen samt ihren Einträgen (SPEC-675 Nr. 3 d)) über `ProvisioningAreaRelease`,

**SPEC-440 Nr. 6:**

```text
ProvisioningAreaRelease { release(tx, tenantId, limit): Int }             // Umsetzung blf-provisioning
```

> `ProvisioningAreaRelease` ruft allein der Löschlauf (SPEC-301 Nr. 5 b)). `release` entfernt höchstens `limit` Einträge
> des Mandanten und nennt ihre Zahl; ein `limit` unter 1 ist ein Programmfehler. Der Mandant wird erst `DELETED`, wenn
> der Aufruf 0 liefert. Der Vertrag ist Pflicht allein mit `blf-provisioning`.

**SPEC-428 Nr. 1,** `checkBindings`, nach „schreibt Sperren mit ihrem Audit“:

> , gleicht zuvor je Mandant, auch einem gesperrten, die Einträge der Bereiche (SPEC-675 Nr. 3 d)) mit den Bindungen ab

und danach:

> Fehlende Einträge legt der Abgleich an, solche ohne freigegebene Bindung entfernt er, `contested` erhält er. Ohne
> Abweichung schreibt er nichts und nimmt die Sperrzeile nicht. `applyRestore` entfernt keinen Eintrag, anders als die
> Belegungen nach SPEC-357 Nr. 2 a).

**Sicht:** `ARC-222` nennt das Verzeichnis der belegten Bereiche der Installation und `ProvisioningAreaRelease`.

### Zu Teil B

**SPEC-440 Nr. 6:**

```text
TargetBindingParticipant {                                                // Umsetzung open-iam-provisioning
  foreign(tx, tenantId, bindingIds: Set<Text>): Set<Text>                 // SPEC-357 Nr. 2
  adopted(tx, tenantId, bindings: List<OperatorBinding>)                  // SPEC-357 Nr. 3
}
```

> `foreign` liefert die Kennungen, die im Mandanten eine Zielbindung einer anderen Fachdomäne trägt, und schreibt
> nichts. `adopted` erhält jede Bindung mit `kind = TARGET` des geltenden Stands, auch eine leere Liste, und überträgt
> sie nach SPEC-674 Nr. 4 b). Beide sind Pflicht allein mit `open-iam-provisioning`; fehlt die Umsetzung, ist das
> `PORT_NOT_CONFIGURED`. Eine Ausnahme rollt die Transaktion der Übergabe zurück.

**SPEC-357 Nr. 2:** „Ergibt `TargetBindingParticipant.foreign` für die Kennungen mit `TARGET` einen Treffer, ist die
Übergabe `OPERATOR_BINDING_INVALID`.“ Der Aufruf steht vor dem ersten Schreiben.

**SPEC-357 Nr. 3,** am Ende:

> Jede angenommene Übergabe ruft in ihrer Transaktion einmal `TargetBindingParticipant.adopted`, auch eine unveränderte
> und die erste nach einem Restore, nach den Belegungen (Nr. 2 a)) und nach `TargetRemovalParticipant.removed` jedes
> entfernten Ziels, vor `OPERATOR_BINDING_CHANGE`. Eine abgewiesene ruft es nicht. Danach nimmt die Transaktion allein
> noch den Kettenkopf des Audits.

**SPEC-674 Nr. 4 b),** nach „in derselben Transaktion nach `blf_prov_binding`“:

> (`TargetBindingParticipant`, SPEC-440 Nr. 6). Verglichen wird mit den gespeicherten Bindungen von `iam`; eine, die die
> Liste nicht nennt, gilt als entfernt. Ohne Unterschied und ohne eine mit `BINDING_OVERLAP` gesperrte Bindung schreibt
> der Aufruf nichts.

**Sicht:** Die Tabelle der Verträge zwischen Modulen erhält `TargetBindingParticipant` (`blf-api`, Umsetzung
`open-iam-provisioning`, Aufrufer `blf-security`).

## Fälle

Jeder Fall läuft mit zwei Mandanten A und B, soweit nicht anders genannt.

| Kennung | Teil | Kriterium | Fall und Orakel |
|---|---|---|---|
| `PRV-CT-135` | A | c), i), überlappende Bindungen | Zwei gleichzeitige Freigaben in A und B, je eigener Lauf mit gleichem Bereich, Teilbaum, Alias und nicht bestimmbarer Abgrenzung: genau eine wird `ACTIVE`, die andere ist `BINDING_OVERLAP`, bleibt `PROPOSED` und schreibt nicht. B hat allein vorgelegt: Freigabe in A gelingt, die von B danach nicht. Antwort und Audit gleichen bytegenau, bis auf Kennungen und Zeit, denen bei einer überschneidenden Bindung im selben Mandanten. Der Logeintrag nennt beide `BindingKey`, weder `endpoint` noch Bereich. Gleiche `coordinationRef` mit Beleg der Komposition: beide `ACTIVE` |
| `PRV-CT-136` | A | c), l) | `iam`-Ziel in A `ACTIVE` mit offenem Entzug, Übergabe in B im selben Bereich: B `BLOCKED`. Vor jeder Transaktion von A zeigt dessen Lesesicht `BLOCKED` mit `BINDING_OVERLAP`, und in Bestand und Auditkette von A ist keine Zeile neu. Worker in A: kein Schreibaufruf, `BINDING_NOT_ACTIVE`, `version` um eins erhöht, ein Audit-Ereignis, eine Meldung `PROTECTIVE_MEASURE_BLOCKED`. Der Bericht nennt je die andere in `overlaps`. B entfernt sein Ziel: A bleibt gesperrt; unveränderte Übergabe in A: `ACTIVE`, Entzug `VERIFIED`. Zweiter Endpunkt einer Bindung überschneidet: gleiches Ergebnis |
| `PRV-CT-137` | A | c), j) | Stillgelegt: Bereich frei. Manuell gesperrt und erneut vorgelegt: belegt. Entferntes `iam`-Ziel mit unbekanntem Ausgang: belegt, nach dem Klären ohne weitere Übergabe frei. B gesperrt und in `DELETION_PENDING`: belegt; Löschlauf mit `limit` 1 und Abbruch dazwischen: setzt fort, danach kein Eintrag von B, Bereich in A freigebbar, Einträge von A unverändert. Restore mit Angabe: Einträge bestehen, Belegungen der Zugänge nicht. Eintrag fehlt: kein Schreibaufruf; nächste Initialisierung legt ihn an. Überzähliger Eintrag: danach fort. Zweite Initialisierung schreibt nichts |
| `PRV-CT-138` | A | c) | Gestellte Reihenfolgen an PostgreSQL: Freigabe in A hält die Sperrzeile, zugleich Löschlauf in B, Worker in A und B, Übergabe in B: Alle enden ohne `40P01`; die Übergabe wartet und sieht den Eintrag von A. Ein Worker schreibt weiter, während die Sperrzeile gehalten ist. Überschrittene Sperrzeit: Wiederholung, danach `PERSISTENCE_UNAVAILABLE` ohne Wirkung |
| `PRV-CT-139` | B | l) | Erste Übergabe mit zwei Zielen, einem mit zwei Endpunkten: `adopted` einmal mit beiden, Zielbindungen `ACTIVE`. Unveränderte: `adopted` einmal, keine neue `version`, kein `OPERATOR_BINDING_CHANGE`. Leere Liste mit genannter Entfernung: `removed` vor `adopted`, Bindung `RETIRED`. Nach einem Restore fehlt eine Bindung in der Liste: `RETIRED`. `DOMAIN_TARGET` steht nicht in der Liste |
| `PRV-CT-140` | B | l), i) | Kennung einer anderen Fachdomäne: `OPERATOR_BINDING_INVALID`, `REJECTED` im Audit, `adopted` nicht gerufen, nichts geändert. Ausnahme in `adopted`: Stand, Belegungen, Aufträge und Zielbindungen unverändert, die Wiederholung gelingt. Überschneidung: Übergabe gelingt. Vertrag nicht gebunden: `PORT_NOT_CONFIGURED`; ohne `open-iam-provisioning` startet die Komposition ohne ihn |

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
| A | Eintrag entfällt trotz unbekannten Ausgangs; er bleibt nach dem Klären (je eine) | `PRV-CT-137` |
| A | Löschlauf ruft `release` nicht; `release` entfernt Einträge anderer Mandanten (je eine) | `PRV-CT-137` |
| A | `applyRestore` leert das Verzeichnis | `PRV-CT-137` |
| A | Fehlender Eintrag gilt als frei zum Schreiben; der Abgleich fehlt (je eine) | `PRV-CT-137` |
| A | Sperrzeile nach den Zielbindungen; der Worker nimmt sie (je eine) | `PRV-CT-138` |
| B | `adopted` fehlt bei unveränderter Übergabe | `PRV-CT-139` |
| B | `adopted` läuft vor `removed` | `PRV-CT-139` |
| B | Nicht genannte Bindung bleibt `ACTIVE` | `PRV-CT-139` |
| B | Liste enthält `DOMAIN_TARGET` | `PRV-CT-139` |
| B | `foreign` erst nach dem Schreiben des Stands; Treffer übergangen (je eine) | `PRV-CT-140` |
| B | `adopted` in eigener Transaktion | `PRV-CT-140` |
| B | Fehlender Vertrag bleibt unbemerkt | `PRV-CT-140` |

## Gelesene Stellen

**Gesucht nach** `BINDING_OVERLAP`, `overlaps`, `blf_prov_binding`, `blf_installation_`, `coordinationRef`,
`approveBinding`, `RETIRED`, „nie `ACTIVE`“, `releaseClaims`, `eraseTenant`, `TargetRemovalParticipant`,
„Sperrreihenfolge“ in Spezifikation, Sicht, Plänen und ADRs. Gelesen und mit ihrem Ausgang: `SPEC-300` Nr. 5 bis Nr. 7
— bleibt; `SPEC-441` Nr. 2 g) und Nr. 7 — bleibt, jede Transaktion bleibt in ihrem Mandanten; `SPEC-446` Nr. 3 a) und i)
— bleibt, die Tabellen tragen das vorgesehene Präfix; `SPEC-256` Nr. 11 — bleibt, der Mandant steht als `holder`;
`SPEC-357` Nr. 2 a) — bleibt, die Belegungen der Zugänge sind ein eigener Vergleich; `SPEC-366` Nr. 8 — bleibt;
`SPEC-301` Nr. 6 und Nr. 7 — bleibt; `SPEC-680` — bleibt; `PRV-CT-20`, `PRV-CT-27`, `PRV-CT-77`, `PRV-CT-79`,
`PRV-CT-112` — bleiben richtig, keiner verlangt, dass eine nur vorgelegte Bindung eine Freigabe verhindert.

## Re-Evaluierungs-Trigger

Ein Betreiber meldet, dass Freigaben oder Übergaben an der gemeinsamen Sperrzeile bis `PERSISTENCE_UNAVAILABLE` warten,
oder eine Fachdomäne braucht häufige Freigaben im laufenden Betrieb; festgehalten als Beobachtung im
Beobachtungs-Register.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-23 | Proposed; Anlass ist die Prüfung auf Überschneidung über Mandanten, für die kein Weg festgelegt ist | löst [ADR-0169](0169-abloesung-und-stilllegung-einer-zielbindung.md) Nr. 2 teilweise ab |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
