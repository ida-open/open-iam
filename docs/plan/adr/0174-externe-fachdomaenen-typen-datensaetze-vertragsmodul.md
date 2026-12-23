# ADR-0174: Geschützte Typen einer externen Fachdomäne

**Status:** Accepted

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) a), b), g), i),
[LH-FA-01](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code),
[ADR-0002](0002-code-first-objektmodell.md), [ADR-0120](0120-provisionierung-als-optionale-blf-bibliothek.md) — ergänzt,
nichts davon abgelöst

**Setzt voraus:** [ADR-0179](0179-arbeitsbereich-eines-externen-moduls.md), ohne eigene Datensätze hätte die Genehmigung
keinen Ort, und [ADR-0182](0182-loeschumfang-in-der-provisionierungsbibliothek.md) im Ganzen, also mit ihrem Satz im
Lastenheft, sonst bliebe die Zielkennung eines gelöschten Objekts in Aufträgen stehen. Wird eine abgelehnt, wird auch
diese Entscheidung nicht angenommen; umgekehrt gilt das nicht.

**Schärft:** [SPEC-253](../../../spec/specification.md#spec-253--typdeklaration-und-registrierung) Nr. 10 d) und 12 d),
neu 12 e), `SPEC-676` Nr. 1 a), e) und g); weitere Stellen im Entwurf: `SPEC-085`, `SPEC-120`, `SPEC-341`, `SPEC-366`,
`SPEC-423`, `SPEC-428`

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Eine Fachdomäne außerhalb des Frameworks will eigene Typen führen, die nur nach ihrer Prüfung geändert werden, etwa die
Adresse eines Endpunkts. Heute weist die Registrierung jede Kennzeichnung dafür ab. Ohne sie kann jeder mit
Schreibrecht, ein Prozess oder ein Regelpaket das Objekt ändern und die Prüfung umgehen. Anlass sind Anliegen einer
solchen Fachdomäne, Material Dritter.

**Technik oder Zusage:** Das ist Technik.
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) a), b), g) und i) sagen die
Nutzung durch Fachdomänen außerhalb von IAM, die gemeinsame Erfassung und die fachliche Verantwortung der Fachdomäne zu.
[LH-FA-01](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) schließt geschützte Typen der
Anwendung nicht aus.

## Entscheidung

Wir wählen **einen geschützten Typ, den allein ein Wächter der Fachdomäne freigibt**. Ein Typmodul der Anwendung darf
einen Typ mit `@ParticipantRequired` kennzeichnen. Die Fachdomäne bindet dazu genau einen `MutationGuard`, der den Typ
nennt und zugleich `MutationParticipant` ist.

Ablauf: Die Fachdomäne prüft und genehmigt eine Änderung und speichert die Genehmigung. Danach ruft sie den gewöhnlichen
Objektport auf. Der Wächter lässt in der Transaktion des Aufrufs nur zu, was eine gültige Genehmigung genau deckt:
Objekt, erwartete Version, Werte, Relationen. Alles andere ist `MANAGED_TYPE_WRITE_REJECTED`. `applied` verbraucht die
Genehmigung per Compare-and-Set und erfasst die Bedarfe; Objekt, Verbrauch und Bedarf stehen also in einem Commit.

- Der Schutz hängt an der genehmigten Änderung, nicht am Aufrufer. Führt ein anderer genau die genehmigte Änderung aus,
  geschieht nur, was genehmigt war.
- Der Wächter läuft auf jedem Weg mit neuem Inhalt: Objekt- und Relationsports, Befehle von Prozessen, Regelpakete.
- Er läuft nicht, wo eine Löschung gelingen muss: beim Anwenden des Löschprotokolls, für Entfernungen aus einer
  Löschwirkung und im Löschlauf eines Mandanten. `applied` erfährt je Änderung, ob der Wächter sie geprüft hat, und
  verlangt nur dann eine Genehmigung. Sonst startete eine Installation nach einem Restore nicht mehr, sobald das
  Löschprotokoll ein geschütztes Objekt nennt.
- Eine nicht geprüfte Änderung erweitert keinen Zugang. Löscht das Löschprotokoll einen Nachbarn, den ein
  fortbestehendes geschütztes Objekt nennt, etwa die einzige zugelassene Gruppe einer Regel, wäre der neu abgeleitete
  Bedarf in vielen Zielen weiter als der genehmigte. Auch ein entfallender Bedarf kann öffnen, wenn er einen sperrenden
  Eintrag trug. Deshalb erfasst die Fachdomäne den Bedarf ohne den gelöschten Nachbarn, und die Bibliothek hält allein
  das öffnende Entfernen zurück, bis die Fachdomäne eine Änderung genehmigt. Sie nutzt dafür die vorhandene Regel für
  zurückgehaltene Entfernungen: Der Eintrag bleibt im Ziel, wird gemeldet und nie wieder hinzugefügt; jeder andere
  Entzug derselben Ressource läuft. Fehlt der Eintrag im Ziel, etwa weil die Ressource noch gar nicht angelegt war, legt
  sie die Bibliothek nicht ohne ihn an und erweitert sie nicht: Ohne ihre einzige Einschränkung wäre sie offen. Frei
  wird das allein durch eine Änderung, die der Wächter geprüft hat, nicht durch eine Neuerfassung des Bedarfs aus
  anderem Anlass; soll die ganze Ressource entfallen, auch durch eine danach erteilte Löschfreigabe der Fachdomäne.
- Die Zielkennung des gelöschten Nachbarn steht danach allein in diesem ausstehenden Entzug. Ist er verifiziert oder
  steht sie nachweislich nicht im Ziel, trägt sie kein Datensatz und kein Auftrag mehr. Eine Frist gibt es nicht; warum,
  steht in [ADR-0182](0182-loeschumfang-in-der-provisionierungsbibliothek.md).
- Eine Genehmigung aus der Zeit vor einem Restore gilt nicht; das legt der Arbeitsbereich fest.
- Fehlt der Wächter oder nennen ihn zwei, startet die Installation nicht. Ein vergessener Wächter öffnet den Typ also
  nicht.
- Relationen gehören dem Typ ihrer Quelle und sind mit ihm geschützt. Eine Relation eines fremden Typs auf den
  geschützten Typ schützt er nicht; sie verhindert nur dessen Löschen.
- Berechnete und pseudonymisierte Attribute sind an einem geschützten Typ nicht zulässig. Einen berechneten Wert kennt
  beim Genehmigen niemand, und bei einem pseudonymisierten sieht der Wächter den Klartext nicht. Er könnte also beide
  nicht genau vergleichen.
- Ein Zugriffsangebot darf keine Relation eines geschützten Typs nennen. Das Ende eines Zugriffs entfernt die Relation
  ohne Genehmigung der Fachdomäne; der Wächter hielte sonst einen Entzug auf.
- `@Managed`, `managed`, `removedWithTarget` und `readableViaObjectPorts` bleiben dem Framework vorbehalten.
- Eine `typeId` gilt installationsweit; Fachdomänen verwenden ein eigenes Präfix. Zwei gleiche weist die Registrierung
  schon heute ab.

**Geprüfte Abläufe** — gesucht nach umgangener Genehmigung und nach einem Schutz, der eine nötige Löschung aufhält:

| Ablauf | Ergebnis |
|---|---|
| Schreiben am geschützten Typ ohne Genehmigung, je Weg | abgewiesen, auditiert |
| Zwei Aufrufe verbrauchen dieselbe Genehmigung | genau einer gelingt |
| Widerruf zwischen Prüfung und Verbrauch | nichts geschrieben |
| Abbruch zwischen Genehmigung und Objektport | Genehmigung bleibt offen; Wiederholung mit gleicher `commandId` |
| Restore, danach löscht das Löschprotokoll das Objekt oder seinen Nachbarn | gelingt ohne Genehmigung, Installation startet |
| Das Löschprotokoll entfernt die einzige Einschränkung eines fortbestehenden Objekts | Entfernen zurückgehalten und gemeldet, Eintrag bleibt im Ziel |
| Ein Auftrag des Sicherungsstands soll den gelöschten Nachbarn noch hinzufügen | überholt; er erreicht das Ziel nicht |
| Ein anderer Bedarf derselben Ressource verliert ein Mitglied, während das Entfernen zurückgehalten ist | dieser Entzug läuft |
| Die Anlage der Ressource mit dem gelöschten Nachbarn als einziger Einschränkung war im Sicherungsstand noch offen | keine Anlage, gemeldet; nach der Genehmigung angelegt |
| Die Ressource fehlt im Ziel, und die Fachdomäne antwortet `RESTORE` | ebenso |
| Ein anderer Nachbar ändert sich, der Bedarf wird deshalb neu erfasst | der Eintrag bleibt, die übrige Änderung wirkt |
| Ein zweites Objekt verlangt den Eintrag und lässt ihn wieder entfallen | der Eintrag bleibt |
| Genehmigung verbraucht, danach Restore auf den Stand davor | Genehmigung gilt nicht |

Alle Zeilen belegt `E2E-065`.

## Fragen an den Operator

Annahme oder Ablehnung. Mit der Annahme gilt auch Teil e) aus
[ADR-0176](0176-eigene-typen-fuer-erweiterungen-freigeben.md): Eine Genehmigung muss auch Felder nennen, die ein anderes
Modul am geschützten Typ ergänzt hat. Seine Teilfälle und Mutationen kommen zu `E2E-065` hinzu. Zu wissen ist vor allem
eine Folge: Würde nach einem Restore das Entfernen eines gelöschten Nachbarn einen Zugang öffnen, behält auch dieser
Nachbar seinen Zugang im Ziel, gemeldet, bis die Fachdomäne eine Änderung genehmigt.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| `@Managed` für alle, mit öffentlichem Schreiber | Gleiche Form wie im Framework | Der ganze innere Schreibablauf würde öffentliche Zusage |
| Liste der verwalteten Typen je Fachdomäne erweitern | Klein | Jede Fachdomäne bräuchte ein Release des Frameworks |
| Allein über Berechtigungen der Policy | Nichts zu bauen | Wer schreiben darf, umgeht die Prüfung |
| **Wächter der Fachdomäne (gewählt)** | Vorhandene Verträge, jeder Schreibweg | Ein Objekt je Aufruf; Genehmigung braucht einen Datensatz |

## Konsequenzen

- Positiv: Kein Schreibweg ändert ein geschütztes Objekt ohne Genehmigung der Fachdomäne, und Objekt, Verbrauch und
  Bedarf stehen in einem Commit.
- Negativ, bewusste Grenze: Ein geschützter Typ trägt keine berechneten und keine pseudonymisierten Attribute.
  Personenbezogene Werte, die pseudonymisiert sein müssen, gehören deshalb an einen anderen Typ. Beides lässt sich
  später öffnen, ohne etwas zu brechen. Die Anwenderdokumentation nennt die Grenze; Fachdomänen müssen sie vor dem
  Entwurf ihrer Typen kennen.
- Negativ: Mehrere geschützte Objekte ändern sich nicht in einem Commit; jeder Aufruf ändert eines.
- Negativ, akzeptiert: Der Verbrauch einer Genehmigung hat kein eigenes Audit-Ereignis. Ihn belegt das der
  Objektänderung mit derselben `correlationId`.
- Negativ, akzeptiert: Hält die Bibliothek nach einem Restore ein öffnendes Entfernen zurück, behält auch ein gelöschter
  Nachbar seinen Zugang im Ziel, und seine Zielkennung bleibt gespeichert, bis die Fachdomäne eine Änderung genehmigt
  und der Entzug verifiziert ist. Fehlt der Eintrag im Ziel, warten auch Anlage und Erweiterungen der Ressource darauf.
  Der offene Vorgang ist gemeldet. Das betrifft allein Fälle, in denen das Entfernen selbst einen Zugang öffnen würde.
- Negativ, akzeptiert: Der Bedarf zu einem Objekt, das das Löschprotokoll löscht, entfällt immer; diese Löschung war
  genehmigt. Hatte die Ressource inzwischen weitere, mit dem Restore verlorene Einträge, kann so ihr letzter entfallen.
  Mit `RestoreNotice` wartet das auf die Freigabe der Restore-Sperre, ohne Angabe nicht. Jeder Restore gehört deshalb
  angegeben; das sagt die Betriebsdokumentation.
- Negativ, akzeptiert: Wer einen Typ erst nachträglich schützt, zu dessen Relationen schon Zugriffe über ein Angebot
  bestehen, muss vorher Angebot und Zugriffe beenden. Sonst hielte der Wächter deren Ende auf. Eine Prüfung dafür
  entsteht nicht: Bisher kann keine Fachdomäne einen Typ schützen, und ein neuer Typ ist von Anfang an geschützt.
- Folgepflicht: `MutationChange` und `guardedTypes` vor dem ersten Signaturstand, der sie nennt; Anwenderdokumentation
  für Fachdomänen mit beiden Grenzen.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| E2E | `E2E-065`, `E2E-060` | `make e2e-embedded` |
| Unit-Test der Registrierung und der Initialisierung | Attribute des geschützten Typs, fehlender und doppelter Wächter | `make test` |
| Signaturstand | `guardedTypes`, Kennzeichen der Prüfung in `MutationChange` | `make port-signaturen-check` |

## Entwurf der Spezifikation

Mit der Annahme in die Spezifikation übernommen, zusammen mit Teil e) aus
[ADR-0176](0176-eigene-typen-fuer-erweiterungen-freigeben.md); maßgeblich ist seitdem ihr Text. Dabei ergänzt: Wird das
Quellobjekt selbst gelöscht, endet das Zurückhalten ebenso; sonst hinge das Ergebnis an der Reihenfolge der Einträge im
Löschprotokoll, und die Angabe bliebe ohne Weg zu ihrem Ende. Sonst sind allein Stellen nachgezogen, die dieselbe
Festlegung nennen.

**SPEC-253 Nr. 10 d),** der Satz zur Kennzeichnung teilnehmerpflichtig lautet:

> Der Typ `identity` trägt außerdem die Kennzeichnung teilnehmerpflichtig (SPEC-341 Nr. 1); sie ist keine Ergänzung am
> Feld (Nr. 3) und geht nicht in den Snapshot ein. An einem Typ eines Typmoduls der Anwendung macht sie ihn zu einem
> **geschützten Typ** (Nr. 12 e)).

**SPEC-253 Nr. 12 d),** der erste Satz nach der Aufzählung lautet, und neu e):

> `@ParticipantRequired` darf außerdem ein Typ eines Typmoduls der Anwendung tragen (e)). Jede andere Kennzeichnung an
> einem anderen Typ oder einer anderen Relation, auch in einem Typmodul der Anwendung, ist `TYPE_REGISTRATION_INVALID`
> mit dem Feldpfad `typeId` bzw. `typeId.relationId` ohne Wert.
>
> - e) **Geschützter Typ der Anwendung:** Geschützt ist jeder Typ mit `@ParticipantRequired` außer `identity`. Genau ein
>   gebundener `MutationGuard` nennt ihn in `guardedTypes`, und dieselbe Instanz ist als `MutationParticipant` gebunden.
>   Er weist jede Anlage, Änderung und Löschung eines Objekts des Typs und jede Änderung einer Relation, deren Quelle
>   der Typ ist, mit `MANAGED_TYPE_WRITE_REJECTED` ab, die nicht eine gültige Genehmigung seiner Fachdomäne genau deckt:
>   Objekt, erwartete Version, Werte und Relationen, bei einer Anlage Typ, Werte und Relationen. Ob eine Genehmigung
>   nach einem Restore gilt, legt SPEC-446 Nr. 7 e) fest. `applied` verbraucht die Genehmigung jeder geprüften Änderung
>   an einem solchen Typ in derselben Transaktion; ist sie dort nicht mehr offen, ist das `TransactionFailed(CONFLICT)`.
>   Für eine nicht geprüfte Änderung verlangt es keine Genehmigung. Es führt die eigenen Datensätze nach und erfasst den
>   Entfall der Bedarfe zum gelöschten Objekt; offene Genehmigungen dazu entfallen. Verliert ein fortbestehendes
>   geschütztes Objekt dabei eine Relation, führt es dessen Bedarf in derselben Transaktion ohne die Angaben des
>   gelöschten Nachbarn nach, und dieser verlangt nichts, was der bisherige nicht verlangt hat; ein Wert, der dadurch
>   weiter würde, entfällt stattdessen. Öffnet das Entfernen, hält die Bibliothek es zurück (SPEC-676 Nr. 1 e) (5)). Aus
>   jedem eigenen Datensatz entfernt das Modul die Angaben des Nachbarn in dieser Transaktion. Kein Attribut eines
>   solchen Typs, auch keines aus einer Erweiterung, trägt `@Calculated` oder `@Pseudonymized`, sonst
>   `TYPE_REGISTRATION_INVALID` mit dem Feldpfad.

**SPEC-676 Nr. 1 e),** neu:

> - (5) **Entfernung ohne Genehmigung der Fachdomäne:** Wendet eine Transaktion das Löschprotokoll an (SPEC-125 g)),
>   wird jede erweiternde Entfernung zurückgehalten, die aus einer darin erfassten Änderung oder einem Entfall eines
>   Bedarfs folgt, dessen fortbestehendes Quellobjekt einen geschützten Typ hat (SPEC-253 Nr. 12 e)). Es gilt (1), auch
>   mit Vollständigkeitsbeleg; maßgeblich ist der Sollzustand der Ressource nach der Transaktion. Bei einem Feld oder
>   einer Mitgliedermenge mit `LAST` ist das allein der Eintrag, dessen Entfernen erweitert. Der Inhalt bleibt als
>   zurückgehalten im Bestand der Ressource, nicht im Bedarf; er ist ein ausstehender Entzug (SPEC-679 Nr. 4 d)). Alle
>   übrigen Änderungen der Ressource erhalten ihre Aufträge. Das Zurückhalten endet allein mit einer geprüften Änderung
>   (SPEC-253 Nr. 12 e)) an diesem Quellobjekt oder einer Relation mit ihm als Quelle, in deren Transaktion sein Bedarf
>   erfasst wird oder entfällt, oder wenn das Entfernen nach einer späteren Ableitung nicht mehr erweitert. Dann ist der
>   Inhalt nach SPEC-677 Nr. 7 a) zu entfernen. Betrifft es das Löschen oder Deaktivieren der ganzen Ressource, hebt
>   eine schon vor dieser Transaktion erteilte Löschfreigabe es nicht auf, abweichend von SPEC-675 Nr. 2 c) (1); eine
>   danach erteilte beendet es, ebenso `KEEP`. Bis dahin ist auch eine Freigabe mit denselben `demands` und demselben
>   `onLastDemand` eine neue und ersetzt die frühere, abweichend von SPEC-675 Nr. 2 c) (3). Erfasst die Fachdomäne den
>   Bedarf aus einem anderen Anlass neu, auch in einem Aufbau, bleibt es bestehen; die übrigen Änderungen laufen.
>   Verlangt ein Bedarf den Inhalt wieder, ruht es und gilt erneut, sobald keiner ihn mehr verlangt. Zeigt der
>   Vorab-Abgleich einen so zurückgehaltenen Inhalt nicht im Ziel, sendet kein Auftrag der Ressource ein `CREATE` oder
>   eine andere erweiternde Operation, auch nicht nach `RESTORE`: Er endet ohne Schreibaufruf in `QUARANTINED` mit
>   `REMOVAL_NOT_AUTHORIZED` und wird gemeldet. Einschränkende Aufträge laufen. Die genehmigte Änderung stellt ihn neu.
>   Zeigt ein Lesen des ganzen verwalteten Umfangs den Inhalt nicht, wartet die Bindung nicht nach einem Restore
>   (SPEC-675 Nr. 3 b)) und ist kein Ausgang eines Aufrufs offen, der ihn hinzugefügt haben kann, entfällt seine Angabe,
>   abweichend von SPEC-679 Nr. 4 d) schon vor der Verifikation; ohne sie gilt er weiter als zurückgehalten und nicht im
>   Ziel.

**SPEC-676 Nr. 1 a) (3):** „was nach e), außer nach e) (5), zurückgehalten oder gesperrt war“. **Nr. 1 g), Zeile 3:**
„Zurückgehaltenes, außer nach e) (5), wird neu abgeleitet und läuft“.

**SPEC-120,** Bedeutung von `REMOVAL_NOT_AUTHORIZED`, am Ende: „; eine erweiternde Operation, solange ein nach SPEC-676
Nr. 1 e) (5) zurückgehaltener Inhalt nicht im Ziel steht“.

In der Lesart am Ende von d) steht statt „nur an Typen der IAM-Typartefakte“: „nur an den aufgezählten Typen und
Relationen“.

**SPEC-341 Nr. 1 c),** Ergänzung nach den Sätzen zu `applied`:

> `MutationChange` nennt je Objekt und Relation, ob der `MutationGuard` die Änderung geprüft hat. Nicht geprüft sind
> Änderungen beim Anwenden des Löschprotokolls und Entfernungen aus einer Löschwirkung. `removing` und `replayDeletion`
> eines Teilnehmers außerhalb des Frameworks liefern eine leere Wirkung, und sein `rejected` erfasst kein Ereignis; es
> gilt das nach SPEC-123 e). `replayDeletion` entfernt die eigenen Datensätze zum gelöschten Objekt; bei einer regulären
> Löschung tut das `applied`.

**SPEC-366 Nr. 1 a),** Ergänzung:

> `MutationGuard` und `MutationParticipant` sind öffentliche Verträge; auch eine Fachdomäne außerhalb des Frameworks
> setzt sie um. `guardedTypes(): Set<String>` nennt die geschützten Typen (SPEC-253 Nr. 12 e)), deren Änderungen der
> Wächter freigibt; Voreinstellung ist die leere Menge. Der Wächter liest eigene Datensätze ohne Sperre.

**SPEC-423 Nr. 1 a),** Ergänzung; in c) gilt sie auch für `responsibleRelationTypeId`:

> Die Quelle der Relation ist kein geschützter Typ (SPEC-253 Nr. 12 e)), sonst `ACCESS_OFFER_INVALID` mit dem
> Attributpfad.

**SPEC-428 Nr. 3 b),** Ergänzung:

> Danach prüft der Kern je geschütztem Typ (SPEC-253 Nr. 12 e)) den Wächter. Fehlt er, nennen ihn zwei oder ist er nicht
> als `MutationParticipant` gebunden, ist das `PORT_NOT_CONFIGURED` mit `MutationGuard` und der `typeId` in `parameter`.
> Nennt `guardedTypes` einen Typ, der nicht registriert oder nicht geschützt ist, ist das `TYPE_REGISTRATION_INVALID`
> mit der `typeId`.

**SPEC-085,** Satz zur verbindlichen Zielabdeckung: „E2E-059 bis E2E-064 und E2E-066 bis E2E-068“ wird „E2E-059 bis
E2E-068“.

**SPEC-120,** Bedeutung von `MANAGED_TYPE_WRITE_REJECTED`: Ergänzt wird „oder eine nicht genehmigte Änderung an einem
geschützten Typ (SPEC-253 Nr. 12 e))“.

## Fälle

| Fall | Inhalt |
|---|---|
| `E2E-065` | **Genehmigung:** Schreiben ohne, mit abweichender und mit passender Genehmigung über Objektport, Relationsport, Prozessbefehl und Regelpaket: allein die passende gelingt, sonst `MANAGED_TYPE_WRITE_REJECTED` mit Audit. Zwei parallele Anlagen mit derselben Genehmigung: eine gelingt. Widerruf der Genehmigung, nachdem der Wächter sie gelesen hat und bevor `applied` läuft: Objekt unverändert, kein Bedarf, Genehmigung widerrufen. Abbruch und Wiederholung mit gleicher `commandId`: eine Wirkung. **Löschung:** Restore mit einem danach gelöschten geschützten Objekt und mit einem danach gelöschten Nachbarn, auf den es zeigt: Die Initialisierung endet `READY`, Objekt und Relation fehlen, der Bedarf zum gelöschten Objekt ist entfallen. Der gelöschte Nachbar ist die einzige Einschränkung des fortbestehenden Objekts, Restore ohne Angabe: Sein Eintrag bleibt im Ziel, `removalWithheld` und die Meldung stehen, kein Auftrag entfernt ihn. Der Nachbar trägt eine Zielkennung mit synthetischen Personendaten: Außer dem zurückgehaltenen Inhalt der Ressource trägt sie kein Datensatz und kein Auftrag. War ihr Hinzufügen im Sicherungsstand noch offen, erreicht es das Ziel nicht. Entfernt der Test sie im Ziel, fügt eine Bestandsaufnahme sie nicht wieder hinzu, `DriftHandler` wird dazu nicht gefragt, und nach ihrem vollständigen Lesen findet der Scanner die Kennung nirgends mehr. Ein zweites Objekt lässt an derselben Ressource ein Mitglied entfallen, dessen Entfernen nicht öffnet: Es wird entzogen. Ein Aufbau mit unverändertem Bedarf löst nichts aus. War im Sicherungsstand die Anlage der Ressource mit dem Nachbarn als einziger Einschränkung noch offen, entsteht sie nicht, `REMOVAL_NOT_AUTHORIZED` ist gemeldet, nach der genehmigten Änderung entsteht sie mit deren Inhalt. Dasselbe mit einer im Ziel fehlenden Ressource und der Antwort `RESTORE`. Ändert sich ein anderer Nachbar und erfasst die Fachdomäne den Bedarf deshalb neu, bleibt der Eintrag im Ziel, und die übrige Änderung wirkt. Verlangt ein zweites Objekt den Eintrag und lässt ihn wieder entfallen, bleibt er ebenso. Steht der Eintrag noch im Ziel, findet der Scanner die Kennung nach der genehmigten Änderung und ihrer Verifikation nirgends mehr. Dasselbe Zurückhalten, wenn der Nachbar ein sperrendes Mitglied einer gemeinsamen Ressource trägt (`memberRemovalGrants` `ALWAYS`) und ein zweites Objekt dort weiter einen Bedarf hat: Das Mitglied bleibt im Ziel. Entfällt so der letzte Bedarf einer Ressource, deren Löschen öffnet und für die im Sicherungsstand schon eine Löschfreigabe galt, wird sie nicht gelöscht; nach einer neuen Löschfreigabe wird sie es, auch wenn die frühere dieselben `demands` nennt, in eigenem Lauf bleibt sie nach `KEEP` stehen, und nichts ist mehr zurückgehalten. Wartet die Bindung nach dem Restore und zeigt ihr geltender Stand den Eintrag nicht, bleibt seine Angabe, bis ein Lesen nach dem Warten sie klärt. Gegenprobe: Das Objekt nennt zwei zugelassene Nachbarn, einer wird gelöscht: Allein dessen Eintrag wird entzogen. Verbrauchte Genehmigung, danach Restore auf den Stand davor: abgewiesen. **Einrichtung:** Wächter fehlt, doppelt, ohne Teilnehmer: `PORT_NOT_CONFIGURED`; unbekannter Typ in `guardedTypes`, Attribut mit `@Calculated` oder `@Pseudonymized`: `TYPE_REGISTRATION_INVALID`. Zugriffsangebot auf eine Relation eines geschützten Typs, als `relationTypeId` und als `responsibleRelationTypeId`: `ACCESS_OFFER_INVALID` |
| `E2E-060` | Lauf (b) entfällt hier; (a), (c), (d), (e) bleiben `TYPE_REGISTRATION_INVALID` |

## Rote Mutationen

Alle werden in `E2E-065` rot.

| Mutation | Teil |
|---|---|
| Der Wächter läuft nicht bei einem Prozessbefehl | Genehmigung |
| `applied` verbraucht ohne Vergleich des Zustands | Genehmigung, Widerruf |
| `applied` verlangt auch beim Anwenden des Löschprotokolls eine Genehmigung | Löschung |
| `applied` lässt den Bedarf zum gelöschten Objekt bestehen | Löschung |
| `applied` erfasst nach einer nicht geprüften Änderung einen weiteren Bedarf | Löschung |
| Die Bibliothek entfernt den öffnenden Eintrag ohne Genehmigung | Löschung |
| Auch ein allein einschränkender Entzug wird zurückgehalten | Löschung |
| Das Zurückhalten sperrt jeden Auftrag der Ressource | Löschung |
| Ein offener Auftrag des Sicherungsstands fügt den gelöschten Nachbarn hinzu | Löschung |
| Das Zurückhalten ist nicht gemeldet | Löschung |
| Ein Aufbau mit unverändertem Bedarf beendet das Zurückhalten | Löschung |
| Die Ressource wird ohne die zurückgehaltene Einschränkung angelegt | Löschung |
| Jede neue Erfassung des Bedarfs beendet das Zurückhalten | Löschung |
| Ein zweiter Bedarf beendet das Zurückhalten auf Dauer | Löschung |
| Die Kennung bleibt gespeichert, obwohl der Eintrag nicht im Ziel steht | Löschung |
| Die Kennung bleibt nach dem Entzug in einem abgeschlossenen Auftrag | Löschung |
| Eine Löschfreigabe des Sicherungsstands hebt das Zurückhalten auf | Löschung |
| Eine neue Löschfreigabe oder `KEEP` beendet das Zurückhalten nicht | Löschung |
| Die Angabe entfällt, während die Bindung nach dem Restore wartet | Löschung |
| Der Wächter vergleicht den festgehaltenen Restore nicht | Löschung |
| Eine Installation ohne Wächter startet | Einrichtung |
| Die Registrierung nimmt ein pseudonymisiertes Attribut an | Einrichtung |
| Das Angebot prüft allein `relationTypeId` | Einrichtung |

## Sicht

`MutationGuard` und `MutationParticipant` nennen in der Tabelle der Verträge auch externe Fachdomänen.

## Gesucht nach

`@ParticipantRequired`, `teilnehmerpflichtig`, `@Managed`, `MANAGED_TYPE_WRITE_REJECTED`, `MutationGuard`,
`MutationParticipant`, `MutationChange`, `replayDeletion`, `ACCESS_OFFER_INVALID`, `absenceGrants`,
`memberRemovalGrants`, `onLastDemand`, `removalWithheld`, „zurückgehalten“. Gelesen: `SPEC-120`, `SPEC-123` e),
`SPEC-125` g), `SPEC-253` Nr. 8 bis 12, `SPEC-341` Nr. 1, `SPEC-366` Nr. 1, `SPEC-423`, `SPEC-424`, `SPEC-428` Nr. 1 und
3, `SPEC-440`, `SPEC-441`, `SPEC-446`, `SPEC-675` Nr. 1, 2 und 7, `SPEC-676`, `SPEC-677` Nr. 1 und 7, der Fall
`E2E-060`.

## Trigger für Re-Evaluierung

- Eine Fachdomäne legt einen geschützten Typ vor, der ein berechnetes oder pseudonymisiertes Attribut braucht.
- Eine Fachdomäne will einen bestehenden Typ schützen, zu dessen Relationen Zugriffe über ein Angebot bestehen.

Ort für beide: Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Geschichte

- 2026-12-23: Vorgelegt als `Proposed`.
- 2026-12-23: Auf geschützte Typen beschränkt und nach dem Review überarbeitet. Eigene Datensätze stehen in
  [ADR-0179](0179-arbeitsbereich-eines-externen-moduls.md); die Freigabe eigener Typen für Erweiterungen und das
  Vertragsmodul mit der Konfiguration des Connectors werden getrennt vorgelegt.
- 2026-12-23: Befunde der Nachschau eingearbeitet: Eine nicht geprüfte Änderung erweitert keinen Zugang.
- 2026-12-23: Befund F-14 eingearbeitet: Die Bibliothek hält das öffnende Entfernen zurück, statt den bisherigen Bedarf
  stehen zu lassen; der Löschumfang der Bibliothek steht in
  [ADR-0182](0182-loeschumfang-in-der-provisionierungsbibliothek.md).
- 2026-12-23: Befunde F-15 bis F-18 eingearbeitet: Ohne Genehmigung öffnet auch das Anlegen ohne den gelöschten Nachbarn
  keinen Zugang, und das Zurückhalten endet allein mit einer geprüften Änderung.
- 2026-12-23: Voraussetzung angepasst: [ADR-0182](0182-loeschumfang-in-der-provisionierungsbibliothek.md) wird nur im
  Ganzen angenommen.
- 2026-12-23: Gegen die angenommenen [ADR-0180](0180-wirkung-und-ende-der-loeschfreigabe.md) und
  [ADR-0185](0185-pruefwert-nach-dem-restore.md) abgeglichen: Wirkung einer Löschfreigabe auf das Zurückhalten, keine
  Aussage über Abwesenheit, solange die Bindung nach einem Restore wartet.
- 2026-12-23: Befunde F-19 und F-20 der Nachschau eingearbeitet.
- 2026-12-23: `Accepted` durch den Operator, mit Teil e) aus
  [ADR-0176](0176-eigene-typen-fuer-erweiterungen-freigeben.md).

---

**Accepted-ADRs werden nicht überschrieben.** Spätere Schärfungen entstehen als neue ADR mit explizitem Verweis.
