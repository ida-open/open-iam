# ADR-0199: Die Bibliothek fragt vor jedem Aufruf eines Connectors, ob die Fachdomäne ihn zulässt

**Status:** Accepted

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), i), j),
[LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a), b),
[LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e), f),
[ADR-0179](0179-arbeitsbereich-eines-externen-moduls.md) — sein Trigger ist eingetreten, die Entscheidung bestätigt,
[ADR-0177](0177-vertragsmodul-und-konfiguration-des-connectors.md),
[ADR-0188](0188-ergebnisse-des-connectors-mit-grund.md) — bleiben, werden ergänzt

**Supersedes:** —

**Schärft:**
[SPEC-674](../../../spec/specification.md#spec-674--module-blf-provisioning-api-und-blf-provisioning-schnitt-und-migration)
Nr. 3,
[SPEC-677](../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre) Nr. 2 a) und
Nr. 8 e),
[SPEC-678](../../../spec/specification.md#spec-678--connector-vertrag-der-bibliothek) Nr. 1 und Nr. 2,
[SPEC-679](../../../spec/specification.md#spec-679--bestand-abweichungen-audit-und-datensätze-der-bibliothek) Nr. 2 und
Nr. 3, [SPEC-120](../../../spec/specification.md#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts),
[SPEC-202](../../../spec/specification.md#spec-202--rollen-und-freigaben) Nr. 6,
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Open PAM gibt Adapter für die ganze Installation frei und sperrt sie auch im Betrieb, etwa bei Verdacht gegen ihren
Code. Heute übergibt der Betreiber den Stand beim Start; eine Sperre aus dem Betrieb steht zusätzlich in jedem aktiven
Mandanten. Steht sie allein in einem Mandanten, der nicht mehr aktiv ist, wirkt sie für die anderen nicht.

Tabellen ohne Mandant für ein externes Modul schließt das Lastenheft aus:
[LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) und b) und
[LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) zählen abschließend auf, was
keinem Mandanten gehört. Ein sofortiger Entzug setzt nach
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e) die technische
Ausführungsberechtigung voraus.

Open PAM kann eine Quelle des Betreibers anbinden und bietet an, einen Connector vorzuschalten, der sie prüft.

## Entscheidung

Wir wählen **die Prüfung in der Bibliothek über einen optionalen Vertrag der Fachdomäne,** weil allein die Bibliothek
vor jedem Code des Adapters steht und weiß, ob ein Auftrag einschränkt.

1. **Quelle:** Freigaben und Sperren stehen in einer Quelle des Betreibers außerhalb der Datenhaltung der Installation.
   Eine Sperre wirkt so für jeden Mandanten und jede Instanz, auch für einen später angelegten oder wieder aktivierten
   Mandanten, und ein Restore setzt sie nicht zurück.
2. **Frage:** Die Bibliothek fragt den Vertrag `ConnectorAdmission` vor jedem `read`, `list` und `apply`, bevor eine
   `TargetSession` entsteht, und in `beforeWrite` vor jedem schreibenden Zielaufruf erneut. Ein Ja gilt allein für
   diesen Aufruf.
3. **Antworten und Wirkung:**

   | Antwort | Lesen (`read`, `list`) | Einschränkende Aufträge | Erweiternde und neutrale Aufträge |
   |---|---|---|---|
   | zugelassen | läuft | laufen | laufen |
   | gesperrt oder nicht freigegeben | kein Aufruf | kein Aufruf | kein Aufruf |
   | Quelle nicht lesbar, innerhalb der Frist | läuft | laufen | lesen, aber schreiben nicht |
   | Quelle nicht lesbar, Frist vorbei oder nie gelesen | kein Aufruf | kein Aufruf | kein Aufruf |

4. **Eine Sperre hält auch Entzüge an.** Einem verdächtigen Adapter geben wir keine Zugangsdaten. Der Entzug bleibt
   geschuldet und wird gemeldet, eine Schutzmaßnahme als `PROTECTIVE_MEASURE_BLOCKED`. Solange entzieht der Betreiber am
   Ziel. Sollen allein Erweiterungen ruhen, ist `holdExtensions` je Bindung der Weg.
5. **Ausfall der Quelle:** Er ist kein Verdacht. Deshalb laufen Entzüge eine begrenzte Zeit weiter. Die Frist beginnt
   mit der letzten Zulassung, die diese Instanz erhalten hat. Eine zuletzt gelesene Sperre bleibt ohne Frist wirksam.
   - **Wer sie festlegt:** der Betreiber je Fachdomäne in der Komposition, zwischen 0 und 24 Stunden, ohne Angabe 0. Der
     Höchstwert begrenzt, wie lange eine neue, noch nicht lesbare Sperre für Entzüge unbemerkt bleibt; ein Tag lässt
     Zeit, die Quelle oder den Zugang am Ziel instand zu setzen.
   - **`list` läuft mit.** Es ändert nichts, und der Adapter erhält in dieser Zeit für Entzüge ohnehin eine Session. Ein
     Bestandslauf zeigt dann weiter, was am Ziel fehlt oder zu viel ist.
   - **Lesen für jeden Auftrag:** Sonst bliebe ein unbekannter Ausgang einer Erweiterung ungeklärt und hielte den Entzug
     derselben Ressource auf.
6. **Richtung:** Es gilt die vorhandene Einteilung der Aufträge. Von einem gemischten Auftrag gehen die einschränkenden
   Operationen hinaus und werden verifiziert, der Rest wartet. Ein Löschen, das Zugang öffnet, ist eine Erweiterung. Der
   Connector erfährt die Richtung nicht, seine Signatur ändert sich nicht.
7. **Kein Code des Adapters vor der ersten Zulassung:** Die Fachdomäne bindet einen `DeferredConnector` ein: die
   Beschreibung als Daten, beim Bau erzeugt und dem Artefakt beigelegt, und eine Funktion, die den Connector erzeugt.
   Start, Vorlage und Freigabe verwenden allein die Daten. Vor dem ersten Aufruf vergleicht die Bibliothek sie mit
   `descriptor()`; weichen sie ab, ruft sie den Connector nicht auf.
8. **Start:** Er gelingt auch bei nicht lesbarer Quelle. Danach wird jeder Aufruf abgewiesen, bis sie antwortet; ein
   Neustart ist nicht nötig.
9. **Folge am Auftrag:** `CONNECTOR_CONFIGURATION_INVALID` mit einem Grund der Bibliothek, kein verbrauchter Versuch,
   `RETRYABLE`, nie `QUARANTINED`, keine Sperre der Ressource. Nach dem Ende laufen die Aufträge von selbst, spätestens
   nach der Höchstwartezeit von 300 s. Ging vorher ein Zielaufruf mit unbekanntem Ausgang hinaus, gilt für ihn
   `UNKNOWN` wie sonst.
10. **Kennung der Sperre im Audit:** ein eigenes Feld `lockId` (UUID) am Auftrag und im Audit-Ereignis. Person, Grund,
    Zeitpunkte und Beleg stehen allein in der Quelle.
11. **`iam`** ist ausgenommen: kein Vertrag, kein `DeferredConnector`, `lockId` ist leer.
12. **Zielinstanzen** dürfen zusätzlich in der Quelle stehen. Führend bleiben die freigegebene Zielbindung und die
    Zuordnung des Betreibers. Die Quelle kann einen Adapter sperren, aber kein Ziel hinzufügen oder umlenken.

### Abwägung gegen den vorgeschalteten Connector

| Frage | Prüfung in der Bibliothek | Vorgeschalteter Connector |
|---|---|---|
| Adapter ohne Session und Zugangsdaten vor der Prüfung | Ja; vor der Frage entsteht keine Session | Der Adapter ja, aber die Session besteht schon in der Prüfschicht |
| Kein Code des Adapters vor der Prüfung | Ja, mit `DeferredConnector` | Möglich, aber jede Fachdomäne baut es selbst |
| Richtung des Auftrags | Bekannt | Fehlt in `read` und `apply`; beide Signaturen müssten sich ändern |
| Gemischter Auftrag | Wird schon heute geteilt | Kommt als einzelne Operationen an, ohne den Zusammenhang |
| `connectorVersion` und Nachweise | Bleiben die des Adapters; der Vertrag sieht keine Ergebnisse und kann keine verfälschen | Er liegt auf dem Weg jedes Aufrufs. Seine Version gehört zum Nachweis, oder jemand muss belegen und freigeben, dass er nichts ändert |
| Kennung der Sperre | Eigenes Feld | `reasonCodes` ist eine feste Liste und kann sie nicht tragen; das Ergebnis bräuchte ein neues Feld |
| Vor jedem schreibenden Zielaufruf | In `beforeWrite`, das die Bibliothek liefert | Über ein umhülltes `beforeWrite`, gleichwertig |
| Eigene Regeln der Fachdomäne je Aufruf | **Verlust:** Sie sieht weder Ressource noch Operation | Möglich |
| Aufwand | **Verlust:** neuer Vertrag, Frist und Stand in der Bibliothek | Kein neuer Vertrag |
| Zeitpunkt | **Verlust:** Open PAM wartet auf die Umsetzung in der Bibliothek | Sofort möglich |

Die beiden ersten Verluste wiegen wenig: Für Freigabe und Sperre eines Adapters braucht es weder Ressource noch
Operation, und den Aufwand trägt die Bibliothek einmal für jede Fachdomäne. Ein vorgeschalteter Connector bleibt
zulässig. Er ist dann Teil der Umsetzung: `connectorVersion` und die Nachweise gelten für beide zusammen.

## Geprüfte Abläufe

| Ablauf | Ergebnis |
|---|---|
| Sperre im Betrieb, A aktiv, B gesperrter Mandant, C wird danach angelegt | A ab dem nächsten Aufruf ohne Zugriff, B nach der Reaktivierung und C ebenso, ohne Nachtrag |
| Sperre während eines `apply` mit zwei schreibenden Zielaufrufen | `beforeWrite` liefert `STOP`, der zweite geht nicht hinaus. Ausgang des ersten bekannt: `STOPPED`, sonst `UNKNOWN` |
| Sperre unmittelbar nach der Frage | Dieser eine Zielaufruf kann noch hinausgehen und wirken |
| Sperre nach dem Schreiben, vor dem bestätigenden Lesen | Der Auftrag wartet und wird nach dem Ende gelesen, ohne neues Schreiben |
| Quelle fällt aus, unbekannter Ausgang einer Erweiterung, dazu ein Entzug derselben Ressource | Innerhalb der Frist klärt das Lesen den Ausgang, danach läuft der Entzug |
| Quelle fällt aus, während eine Sperre gilt | Bleibt gesperrt, mit derselben Kennung |
| Neustart während des Ausfalls | Kein Aufruf, auch kein Entzug: Die Instanz hat keine Zulassung gelesen |
| Frist endet zwischen zwei Zielaufrufen eines Entzugs | `STOP`; der Rest wartet |
| Adapter meldet nach der ersten Zulassung eine andere Version als seine Datei | Kein Aufruf außer `descriptor()`, bis ein passendes Artefakt ausgeliefert ist |
| Restore auf eine Sicherung von vor der Sperre | Die Sperre gilt; sie steht nicht in der Datenhaltung |

**Akzeptierte Grenzen:**

- **Bösartiger Code im selben Prozess:** Ein im Betrieb gesperrter Adapter ist schon geladen und kann Zugangsdaten aus
  einem früheren Aufruf behalten haben. Die Prüfung verhindert neue Aufrufe und neue Sessions, mehr nicht. Sicher ist
  erst ein Neustart ohne ihn und der Wechsel seiner Zugangsdaten.
- Nach `STOP` verwirft auch ein gerade gesperrter Adapter seinen offenen Entwurf im Ziel selbst.
- Ob eine andere Stelle der Anwendung Klassen des Adapters vorher lädt, sieht die Bibliothek nicht.
- Setzen und Aufheben einer Sperre stehen nicht im Audit der BLF, nur die Folgen je Auftrag. An einer Ressource ohne
  offenen Auftrag und in `findings` ist die Sperre nicht zu sehen; die Übersicht führt die Quelle.
- Stand und Frist gelten je Instanz. Hat eine Instanz die Sperre vor dem Ausfall der Quelle nicht mehr gelesen, kann sie
  bis zum Ende ihrer Frist weiter entziehen, auch wenn eine andere die Sperre kennt. Weil jede Instanz in jedem
  Arbeitslauf fragt, höchstens einmal je Minute, betrifft das allein eine Sperre kurz vor dem Ausfall.

## Fragen an den Operator

1. **Darf die BLF vor jedem Aufruf eines Adapters die Fachdomäne fragen, ob er zugelassen ist, mit einer Quelle des
   Betreibers außerhalb der Datenbank?** Folge: Solange ein Adapter gesperrt ist, ändert er nichts am Ziel. Auch
   entzogene Zugänge bleiben dort bestehen, bis die Sperre endet oder jemand am Ziel eingreift. Empfehlung: ja. Das
   Lastenheft bleibt unverändert.
2. **Dürfen Entzüge weiterlaufen, wenn die Quelle ausfällt, bis zu einer Frist des Betreibers von höchstens 24 Stunden,
   ohne Angabe 0?** Folge mit Frist: Ein inzwischen gesperrter Adapter erhält bis zu ihrem Ende weiter Zugangsdaten. Die
   BLF beauftragt ihn nur mit Lesen und Entziehen; ist sein Code bösartig, kann sie anderes nicht verhindern. Startet
   eine Instanz im Ausfall neu, entzieht auch sie nichts, bis die Quelle antwortet. Folge ohne Frist: Mit dem Ausfall
   ruhen sofort auch alle Entzüge dieser Fachdomäne. Bei „nein“ entfallen `outageLimit` und die Zeile „innerhalb der
   Frist“; alles andere bleibt. Empfehlung: ja. Der Höchstwert ist abgewogen, nicht gemessen.

## Verglichene Alternativen

| Alternative | Pro | Contra |
|---|---|---|
| **Prüfung in der Bibliothek** (gewählt) | Siehe Abwägung | Siehe Abwägung |
| Vorgeschalteter Connector der Fachdomäne | Siehe Abwägung | Siehe Abwägung |
| Der Adapter prüft seine Sperre selbst | Kein neuer Vertrag | Der verdächtige Code prüft sich selbst und hat die Session schon |
| Tabellen ohne Mandant für externe Module | Sperre und ihr Audit in einer Transaktion | Drei Änderungen am Lastenheft; ein Restore setzt Sperren zurück, der Betreiber müsste also doch eine Quelle führen |
| `blockBinding` in jedem Mandanten | Vorhandene Operation mit Audit | In einem gesperrten Mandanten nicht aufrufbar; neue Mandanten fehlen; Aufheben nur mit neuer Freigabe je Bindung |
| Bei Ausfall alles anhalten | Keine Frist, kein Stand | Ein Ausfall der Quelle hält jeden Entzug auf, ohne Verdacht gegen den Adapter |
| Kennung der Sperre in `cause` | Kein neues Feld | `cause` nennt sonst einen Grund aus einer kleinen Menge; ein Code dieser Form könnte einen Namen tragen, eine UUID nicht |
| Beschreibung aus der Adapterfreigabe | Eine Stelle für beides | Fehlt, wenn die Quelle beim Start nicht lesbar ist |

## Konsequenzen

**Positiv:**

- Die Lücke der Übergangslösung schließt sich, ohne dass ein Modul Daten ohne Mandant führt.
- Die Umsetzung des Vertrags ist kein Connector. Sie darf im Vertragsmodul, in einem eigenen Modul oder im
  Anbindungsmodul der Fachdomäne liegen, und ihr Wechsel sperrt keine Bindung.

**Negativ:**

- Jeder Aufruf eines Adapters fragt die Quelle; ihre Antwortzeit kommt hinzu. Gemessen ist das nicht.
- Fällt die Quelle länger aus als die Frist, ruhen alle Aufträge der Fachdomäne.
- Der Betreiber führt eine Quelle, die im Betrieb erreichbar sein muss.

**Zeitpunkt:** `ProvisioningOrder` bekommt ein Feld, `blf-provisioning-api` drei Typen. Das gehört vor deren ersten
Signaturstand. `TargetConnector` und `blf-api` ändern sich nicht.

## Fitness Function

| Prüfung | Make-Target |
|---|---|
| `PRV-CT-181` bis `PRV-CT-183` | `make contract-test` |
| Signaturstand von `blf-provisioning-api` | `make port-signaturen-check` |

## Entwurf der Spezifikation

Mit der Annahme in die Spezifikation übernommen; maßgeblich ist seitdem ihr Text.

- Vergeben: `ADMISSION_TIMEOUT` ist `SPEC-1003`, der Sicherheitstest zu `THR-516` ist `SEC-535`.
- Eigene Ergänzung: Die Vertrauensgrenze aus dem Abschnitt „Sicht“ steht auch im Bedrohungsmodell, als Grenze `TB-124`
  mit dem Fluss `DF-136`; `THR-516` nennt beide Flüsse.
- Eigene Ergänzung: Die Zeile `INSTALLATION_CONFIGURATION_INVALID` der Fehlercodes nennt `outageLimit`.
- Eigene Ergänzung: In `SPEC-202` Nr. 6 heißt „Das ist keine Rolle des Repositories“ jetzt „Der Betreiber der
  Installation ist …“, weil davor nun die Quelle steht.
- Rückverfolgbarkeit: `PRV-CT-181` steht auch bei den Anforderungen zu Mandantentrennung und Audit.
- Nachgetragen als Präzisierung in SPEC-678 Nr. 1 und `PRV-CT-183`: Ein `DeferredConnector` ohne Umsetzung von
  `ConnectorAdmission` ist `PORT_NOT_CONFIGURED`, auch für `iam`.

**SPEC-674 Nr. 3,** Typen:

```text
ConnectorAdmission { admit(request: AdmissionRequest): Admission }
AdmissionRequest { targetKind: Text, connectorId: Text, connectorVersion: Text, configurationDigest: Text? }
Admission = ADMITTED | DENIED { lockId: UUID? } | UNAVAILABLE
AdmissionBinding { domainId: Text, admission: ConnectorAdmission, outageLimit: Duration }
```

`ProvisioningOrder` erhält `lockId: UUID?` nach `reasonCode`. Dazu:

> `lockId` ist gesetzt, solange `reasonCode` `CONNECTOR_NOT_ADMITTED` ist und die Antwort eine Kennung nannte, sonst
> leer.

Neuer Buchstabe:

> - g) **`ConnectorAdmission`** setzt eine Fachdomäne außer `iam` um, die für die Installation Freigaben oder Sperren
>   ihrer Connectoren führt. Die Komposition bindet ihn mit `AdmissionBinding` höchstens einmal je Fachdomäne; eine
>   zweite Umsetzung und eine für `iam` sind `PORT_NOT_CONFIGURED` mit `ConnectorAdmission`. Ohne Umsetzung ist jeder
>   Connector zugelassen. `outageLimit` legt der Betreiber fest, von 0 bis 24 Stunden, ohne Angabe 0; ein anderer Wert
>   ist `INSTALLATION_CONFIGURATION_INVALID` mit `outageLimit` in `parameter` (SPEC-428 Nr. 3 a)). `admit` liest bei
>   jeder Frage die Quelle des Betreibers (SPEC-202 Nr. 6) und ruft weder Ziel noch Connector auf. `DENIED` heißt
>   gesperrt, dann mit der Kennung der Sperre, oder nicht freigegeben, dann ohne. `UNAVAILABLE` heißt, dass sie nicht
>   lesbar ist oder nicht rechtzeitig antwortet; eine frühere Antwort gibt die Umsetzung nicht zurück. Die Bibliothek
>   wartet je Frage höchstens `ADMISSION_TIMEOUT`; danach gilt `UNAVAILABLE`, und eine spätere Antwort bleibt ohne
>   Wirkung. Solange die Umsetzung eine so abgelaufene Frage nicht beendet hat, stellt die Instanz dieser Umsetzung
>   keine weitere; jede gilt sofort als `UNAVAILABLE`. Eine Ausnahme gilt als `UNAVAILABLE`; ihr Text steht in keinem
>   Log, Fehler oder Audit-Ereignis. Die Umsetzung ist kein Connector; Nr. 1 a) begrenzt ihre Abhängigkeiten nicht.

**SPEC-677 Nr. 2 a),** neue Ziffer nach 5.:

> 6. **Zulassung des Connectors,** wenn die Fachdomäne `ConnectorAdmission` umsetzt (SPEC-674 Nr. 3 g)): Die Bibliothek
>    fragt vor jedem `read`, `list` und `apply`, gleich welcher Vorgang ihn verlangt, bevor sie eine `TargetSession`
>    bildet, und in jedem `beforeWrite`, je außerhalb einer Transaktion und vor der, die den Aufruf festhält. Eine
>    Antwort gilt allein für diesen Aufruf. Die Angaben der Frage sind die der Bindung.
>    - (1) **Stand je Instanz:** Je `AdmissionRequest` hält sie im Arbeitsspeicher die Antwort auf die zuletzt begonnene
>      Frage, die nicht mit `UNAVAILABLE` endete, und bei `ADMITTED` den Beginn der Frage, gemessen mit einer Uhr, die
>      nicht zurückspringt. In jedem Arbeitslauf fragt sie für jede eingebundene Umsetzung und jeden
>      `configurationDigest` mit Nachweis auch ohne fälligen Auftrag, höchstens einmal je Minute.
>    - (2) **`DENIED`:** Sie ruft den Connector nicht auf und bildet keine Session; in `beforeWrite` liefert sie `STOP`.
>      Das gilt für jeden Auftrag, auch einen Entzug. Grund ist `CONNECTOR_NOT_ADMITTED`, `lockId` die der Antwort.
>    - (3) **`UNAVAILABLE`:** Ist die letzte Antwort `DENIED`, gilt (2) mit deren `lockId`. Ist sie `ADMITTED` und liegt
>      der Beginn ihrer Frage höchstens `outageLimit` zurück, laufen `read` und `list` und jeder Aufruf eines
>      einschränkenden Auftrags unter allen anderen Prüfungen. Ein erweiternder und ein neutraler Auftrag beginnen
>      keinen Schreibaufruf; ein gemischter (Nr. 1 d)) sendet und verifiziert allein die einschränkenden Operationen,
>      der einer Übernahme sendet nichts. Bei `outageLimit = 0`, nach der Frist und ohne frühere Antwort ruft sie den
>      Connector nicht auf. Grund ist `ADMISSION_UNAVAILABLE`, ohne `lockId`.
>    - (4) **Folge:** Der Auftrag trägt `CONNECTOR_CONFIGURATION_INVALID` mit dem Grund und der `lockId`, verbraucht
>      keinen Versuch und keine lesende Wiederholung und geht nach `RETRYABLE` mit der Höchstwartezeit nach SPEC-166,
>      nie nach `QUARANTINED`. Eine Situation und eine Sperre der Ressource entstehen daraus nicht. Schon gesendete
>      Aufrufe folgen Nr. 3 und 4. Trägt er Code, Grund und `lockId` schon aus seinem letzten Versuch, entstehen weder
>      Audit-Ereignis noch Meldung erneut, auch nicht `PROTECTIVE_MEASURE_BLOCKED`. Dasselbe gilt, wenn der Grund
>      `ADMISSION_UNAVAILABLE` wäre und der Auftrag schon `CONNECTOR_NOT_ADMITTED` trägt; Grund und `lockId` bleiben
>      dann stehen. Ein Bestandslauf endet `INCOMPLETE` mit demselben Code.

**SPEC-677 Nr. 8 e),** nach dem Satz zu `CAPABILITY_MISSING`:

> Darf er sie nach Nr. 2 a) 6. (3) nicht senden, geht er nach den Entzügen mit dessen Folge nach `RETRYABLE`, ebenso
> ohne `prepareComplete`, außer ein Aufruf des Auftrags in `calls` ist noch zu klären.

Im Satz danach „Beides geschieht“ zu „Das geschieht je“.

**Neuer Wert** neben `HOLD_TRIGGER_KEY_TIMEOUT` (SPEC-546): `ADMISSION_TIMEOUT`, 5 s, fest, Kennung bei der Übernahme.

**SPEC-678 Nr. 1,** bei der Einbindung je Fachdomäne und Zielart:

```text
DeferredConnector { descriptor: ConnectorDescriptor, create(): TargetConnector }
```

> **Späte Erzeugung,** außer für `iam`: Setzt die Fachdomäne `ConnectorAdmission` um, bindet die Komposition jede ihrer
> Umsetzungen als `DeferredConnector` ein; ein `TargetConnector` ist dort `PORT_NOT_CONFIGURED` mit
> `DeferredConnector`. `descriptor` sind Daten, die beim Bau des Connectors entstehen, seinem Artefakt beiliegen und
> ohne seinen Code gelesen werden. Jede Prüfung vor dem ersten Aufruf verwendet allein sie. `create` ruft die
> Bibliothek je Instanz bis zum ersten Erfolg, nie gleichzeitig, erst nach `ADMITTED` und vor der ersten Session; es
> greift nicht auf das Ziel zu. Danach vergleicht sie `descriptor()` in allen Angaben mit den Daten. Bei einer
> Abweichung ruft sie den Connector in dieser Instanz nicht auf; Grund ist `DESCRIPTOR_MISMATCH`. Wirft `create` oder
> `descriptor()`, ist er `CONNECTOR_CREATION_FAILED`, und die nächste Übernahme versucht es erneut. In beiden Fällen
> gilt die Folge nach SPEC-677 Nr. 2 a) 6. (4) ohne `lockId`, und je Instanz entsteht einmal ein Logeintrag der Stufe
> `WARN` mit Fachdomäne und `connectorId`, ohne den Text der Ausnahme.

**SPEC-678 Nr. 2,** bei `reasonCodes`: „`CONNECTOR_NOT_ADMITTED`, `ADMISSION_UNAVAILABLE`, `DESCRIPTOR_MISMATCH` und
`CONNECTOR_CREATION_FAILED` setzt allein die Bibliothek; nennt `reasonCodes` einen davon, ist das
`CONNECTOR_CONFIGURATION_INVALID`.“

**SPEC-679 Nr. 2,** Block `domainProvisioning`: `lockId: UUID?` nach `cause`. Dazu:

> `lockId` ist die Kennung der Sperre eines Connectors nach SPEC-677 Nr. 2 a) 6., an jedem Ereignis zu dieser Folge,
> auch an der Meldung einer Schutzmaßnahme und an einem Bestandslauf, sonst leer. Metriken nennen sie nicht. `cause` ist
> dort der Grund der Bibliothek.

**SPEC-679 Nr. 3:** `blf_prov_order` führt `lockId`. Für `iam` ist sie stets leer, und die Tabellen nach SPEC-451 ändern
sich nicht.

**SPEC-120,** Bedeutung von `CONNECTOR_CONFIGURATION_INVALID`: ergänzen „oder die Fachdomäne lässt den Connector nicht
zu oder ihre Quelle ist nicht lesbar, oder er weicht von seiner Beschreibung ab (SPEC-677 Nr. 2 a) 6., SPEC-678 Nr. 1)“.

**SPEC-202 Nr. 6:** ergänzen:

> die Quelle der Freigaben und Sperren von Connectoren einer Fachdomäne und die Frist bei ihrem Ausfall (SPEC-674 Nr. 3
> g)). Sie hält je Sperre eine nie wiederverwendete Kennung (UUID), Person, Grund und Zeitpunkt fest, je Aufhebung
> Person, Beleg und Zeitpunkt, schützt diese Angaben gegen unbemerkte Änderung und Löschung, bewahrt sie so lange auf
> wie das Audit und wird nicht zusammen mit der Datenhaltung zurückgesetzt.

**Bedrohungsregister:** `THR-516` (T/E), bei DF-135, Asset A-123: „Ein gesperrter oder nicht freigegebener Connector
wird weiter aufgerufen und erhält Zugangsdaten, oder jemand gibt ihn über die Quelle unbefugt frei“. Maßnahme:
SPEC-677 Nr. 2 a) 6., SPEC-678 Nr. 1, SPEC-202 Nr. 6. Nachweis: `PRV-CT-181` bis `PRV-CT-183`, `SEC`-Nummer bei der
Übernahme.

**Lastenheft:** keine Änderung. `lockId` ist eine Kennung im Sinn von
[LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e). Verlangt jemand das Setzen der
Sperre selbst im Audit der Installation, ist f) zu ändern.

## Fälle

Der Fake-Connector führt je ein Journal seiner Erzeugung, seiner Aufrufe und der erhaltenen Sessions. Die Quelle ist ein
Fake, der allein antwortet; Frist, Stand und Folge liegen in der Bibliothek.

| Fall | Bezug | Inhalt |
|---|---|---|
| `PRV-CT-181` | e), i), j) | **Gesperrter Connector,** Bindungen in A (aktiv) und B (gesperrter Mandant), je ein offener Entzug, in A auch eine Schutzmaßnahme und eine Erweiterung; die Quelle antwortet `DENIED` mit L1. In A: kein Aufruf, keine Session, Code, Grund `CONNECTOR_NOT_ADMITTED` und L1 am Auftrag, `RETRYABLE`, `attempts` und `readRetries` gleich über mehr als `PROVISIONING_MAX_READ_RETRIES` Übernahmen, keine Sperre der Ressource. Je Auftrag ein Audit-Ereignis, dazu einmal `PROTECTIVE_MEASURE_BLOCKED`, alle mit L1; keine Metrik nennt L1. Bestandslauf: `INCOMPLETE`. L2 statt L1: genau ein weiteres Ereignis je Auftrag. Ohne `lockId`: ebenso, das Feld leer. B wird wieder aktiv: ebenso. Restore mit Angabe: ebenso, die Quelle antwortet unverändert. Bindung mit anderem Connector derselben Fachdomäne: läuft. `DENIED` zwischen zwei schreibenden Zielaufrufen eines `apply`: `STOP`, kein zweiter, `STOPPED`; mit unbekanntem Ausgang des ersten `UNKNOWN` und Schreibsperre. `DENIED` nach `APPLIED` vor dem Lesen: danach `VERIFIED` ohne weiteres Schreiben. Wieder `ADMITTED`: alle `VERIFIED` ohne Entscheidung einer Person |
| `PRV-CT-182` | e), i) | **Ausfall der Quelle,** steuerbare Uhr, `outageLimit` 1 h, zuletzt `ADMITTED`, dann `UNAVAILABLE`: Entzug, Leeren vor einem öffnenden Löschen und Bestandslauf laufen. Das öffnende Löschen, Erweiterung und neutraler Auftrag lesen, schreiben nicht und tragen `ADMISSION_UNAVAILABLE` ohne `lockId`. Vom gemischten Auftrag (Fachdomäne mit `RestoreHold`) geht allein der einschränkende Teil hinaus, eine Übernahme sendet nichts. Unbekannter Ausgang einer Erweiterung und Entzug derselben Ressource: gelesen, dann entzogen. Nach genau 1 h läuft der Entzug noch, danach kein Aufruf; ebenso zwischen zwei Zielaufrufen (`STOP`). Ohne Auftrag seit mehr als 1 h, der Arbeitslauf fragt weiter: Der Entzug läuft nach Beginn des Ausfalls. Eigene Läufe: `outageLimit` 0 kein Aufruf; zuletzt `DENIED` mit L1 bleibt so ohne Frist; `admit` wirft mit synthetischem Wert im Text wie `UNAVAILABLE`, der Wert steht nirgends; Neustart im Ausfall `READY` ohne Aufruf, nach `ADMITTED` laufen die Aufträge ohne Neustart. `outageLimit` 25 h und negativ: `INSTALLATION_CONFIGURATION_INVALID`. Zweite Umsetzung und Umsetzung für `iam`: `PORT_NOT_CONFIGURED`. Ohne Umsetzung läuft alles. `admit` kehrt nicht zurück: nach 5 s wie `UNAVAILABLE`; der Auftrag einer zweiten Fachdomäne läuft; die späte Antwort `ADMITTED` ändert den Stand nicht. Fachdomäne mit `AttemptValues`, Erweiterung im Ausfall: kein `prepareComplete` |
| `PRV-CT-183` | e), i) | **`DeferredConnector`:** Initialisierung, Vorlage und Freigabe gelingen ohne `create`; ebenso bei `DENIED` und bei `UNAVAILABLE` ohne frühere Antwort. Nach `ADMITTED` genau einmal, auch bei zwei gleichzeitigen Aufträgen, und vor der ersten Session. Je eigener Lauf mit abweichender Version, Operation und Garantie: kein `read`, `list` und `apply`, keine Session, `DESCRIPTOR_MISMATCH`, `attempts` gleich, ein Logeintrag. `create` wirft einmal mit synthetischem Wert: `CONNECTOR_CREATION_FAILED`, der Wert steht nirgends, die nächste Übernahme läuft. `TargetConnector` bei umgesetztem Vertrag: `PORT_NOT_CONFIGURED`. `reasonCodes` nennt `CONNECTOR_NOT_ADMITTED`: `CONNECTOR_CONFIGURATION_INVALID` |

`PTC-CT-06`, ergänzt: „liegt dem Artefakt eine Beschreibung bei (SPEC-678 Nr. 1), gleicht sie `descriptor()` in allen
Angaben“.

`PTC-CT-25` aus dem ersten Entwurf entfällt; die Nummer ist frei.

## Rote Mutationen

| Mutation | Rot in |
|---|---|
| Die Session entsteht vor der Frage | `PRV-CT-181` |
| Ein Entzug läuft trotz `DENIED` | `PRV-CT-181` |
| Eine Zulassung gilt auch für den nächsten Aufruf | `PRV-CT-181` |
| `beforeWrite` fragt nicht | `PRV-CT-181` |
| `list` fragt nicht | `PRV-CT-181` |
| Die Abweisung zählt einen Versuch oder eine lesende Wiederholung (je eine) | `PRV-CT-181` |
| Die Abweisung sperrt die Ressource | `PRV-CT-181` |
| `lockId` fehlt am Auftragsereignis; an der Meldung; am Bestandslauf (je eine) | `PRV-CT-181` |
| Der Vergleich mit dem letzten Versuch lässt `lockId` aus | `PRV-CT-181` (L2) |
| Bei `UNAVAILABLE` läuft eine Erweiterung; ein neutraler Auftrag; ein öffnendes Löschen; eine Übernahme (je eine) | `PRV-CT-182` |
| Bei `UNAVAILABLE` wartet der Entzug; der einschränkende Teil; `list`; das klärende Lesen (je eine) | `PRV-CT-182` |
| Die Frist endet nie; beginnt mit dem Ausfall bei jeder Frage neu (je eine) | `PRV-CT-182` |
| Der Arbeitslauf fragt nicht ohne Auftrag | `PRV-CT-182` |
| Eine bekannte Sperre endet mit der Frist oder bei `UNAVAILABLE` (je eine) | `PRV-CT-182` |
| Ohne frühere Antwort gilt `UNAVAILABLE` als zugelassen | `PRV-CT-182` |
| Eine Ausnahme gilt als `ADMITTED`; ihr Text steht im Log (je eine) | `PRV-CT-182` |
| `outageLimit` über 24 h wird angenommen | `PRV-CT-182` |
| `admit` ohne Zeitgrenze | `PRV-CT-182` |
| Eine späte Antwort zählt | `PRV-CT-182` |
| Ein durch den Ausfall zurückgehaltener Auftrag löst Werte auf | `PRV-CT-182` |
| `create` oder `descriptor()` läuft vor der Zulassung (je eine) | `PRV-CT-183` |
| Der Vergleich der Beschreibung fehlt; prüft allein die Version (je eine) | `PRV-CT-183` |
| Ein `TargetConnector` wird trotz Vertrag angenommen | `PRV-CT-183` |

## Sicht

`spec/architecture.md`, `ARC-223`: Verträge um `ConnectorAdmission` und `DeferredConnector` ergänzen. Bei den Kanten von
`PRV`/`PLB`: Die Bibliothek fragt vor jedem Aufruf eines Connectors dessen Fachdomäne. An `ConnectorAdmission` liegt
eine Vertrauensgrenze zur Quelle des Betreibers: Wer sie ändert, kann einen gesperrten Connector zulassen. Eine
Zielbindung erhält er dadurch nicht; sie braucht weiter die Freigabe durch zwei Personen.

## Gesucht nach

`beforeWrite`, `STOPPED`, `TargetSession`, `descriptor()`, `Deskriptor`, `reasonCodes`, `reasonCode`, `cause`,
`domainProvisioning`, `CONNECTOR_CONFIGURATION_INVALID`, `PORT_NOT_CONFIGURED`, `INSTALLATION_CONFIGURATION_INVALID`,
`InitializationHoldCheck`, `holdExtensions`, `Arbeitslauf`, `HELD`, `unprovenOperations`, `lockId`, `ADMISSION`,
`InventoryRun`, `THR-51`. Gelesen:

| Stelle | Ausgang |
|---|---|
| `SPEC-120`, `SPEC-202` Nr. 6 | ergänzt |
| `SPEC-123` | unverändert; der Block `domainProvisioning` steht dort allein mit Verweis auf `SPEC-679` Nr. 2 |
| `SPEC-428` Nr. 1 und 4 | unverändert; die Initialisierung ruft kein Ziel auf |
| `SPEC-674` Nr. 1 a) | unverändert; begrenzt allein den Connector |
| `SPEC-674` Nr. 3 | Typen, `ProvisioningOrder` und g) ergänzt |
| `SPEC-677` Nr. 1 | unverändert; `kind` und gemischter Auftrag werden verwendet |
| `SPEC-677` Nr. 2 a) 4., 2 f), 3, 4, 6 | unverändert; `beforeWrite` führt die Prüfungen nach Nr. 2 schon aus, die Folge gleicht der einer nicht verwendbaren Konfiguration |
| `SPEC-677` Nr. 8 e) | Zurückhalten beim Ausfall ergänzt |
| `SPEC-678` Nr. 1 und 2 | späte Erzeugung und vorbehaltene Gründe ergänzt; Signatur von `TargetConnector` unverändert |
| `SPEC-679` Nr. 1 | unverändert; `InventoryRun` nennt den Code, die Kennung steht im Audit |
| `SPEC-679` Nr. 2 und 3, `SPEC-682` | ergänzt |
| `SPEC-681` | unverändert; nennt den Code schon |

Ergänzte Listen: Verträge der Fachdomäne, Felder von `ProvisioningOrder` und `domainProvisioning`, Betreiberpflichten,
Bedrohungsregister. Neue Fehlercodes und Audit-Aktionen gibt es nicht, neu sind vier Gründe.

## Trigger für Re-Evaluierung

- Ein Betreiber meldet, dass er keine im Betrieb lesbare Quelle führen kann, oder verlangt das Setzen einer Sperre im
  Audit der Installation.
- Eine Fachdomäne meldet, dass die Antwortzeit der Quelle ihre Aufträge spürbar verzögert oder dass die Frist nicht
  reicht.

Ort: Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Geschichte

| Datum | Ereignis |
|---|---|
| 2026-12-23 | Vorgelegt als `Proposed`, aus einem gemeinsamen ersten Entwurf mit [ADR-0198](0198-zielbindung-ohne-ressourcenklassen.md) herausgelöst; Review-Befunde dazu und Antworten von Open PAM eingearbeitet |
| 2026-12-23 | Befunde des Reviews gemeinsam mit dem Entwurf der Spezifikation eingearbeitet |
| 2026-12-23 | `Accepted` durch den Operator |

---

**Accepted-ADRs werden nicht überschrieben.** Spätere Schärfungen entstehen als neue ADR mit explizitem Verweis.
