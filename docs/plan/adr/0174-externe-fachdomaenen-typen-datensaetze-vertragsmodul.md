# ADR-0174: Externe Fachdomänen mit geschützten Typen, eigenen Datensätzen und eigenem Vertragsmodul

**Status:** Proposed

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) a), b), d), f), g),
i), j), [LH-FA-01](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code),
[LH-FA-21](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[ADR-0120](0120-provisionierung-als-optionale-blf-bibliothek.md),
[ADR-0154](0154-connector-identitaet-und-version-in-der-zielbindung.md),
[ADR-0169](0169-abloesung-und-stilllegung-einer-zielbindung.md),
[ADR-0170](0170-zugangsdaten-einer-zielbindung-durch-den-betreiber.md) — ergänzt, nichts davon abgelöst

**Schärft:** [SPEC-253](../../../spec/specification.md#spec-253--typdeklaration-und-registrierung) Nr. 10 bis 12,
[SPEC-446](../../../spec/specification.md#spec-446--datensätze-und-recordstore) Nr. 1 und 2, neu Nr. 7,
[SPEC-674](../../../spec/specification.md#spec-674--module-blf-provisioning-api-und-blf-provisioning-schnitt-und-migration) Nr. 1,
[SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 3, 5 und 7,
[SPEC-677](../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre) Nr. 3,
[SPEC-678](../../../spec/specification.md#spec-678--connector-vertrag-der-bibliothek) Nr. 1 und 2,
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek); je Punkt weitere Stellen im Entwurf

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Externe Fachdomänen wollen auf dem Framework aufbauen. Vier Fragen sind offen; Anlass sind Anliegen zweier Fachdomänen,
Material Dritter. Die Punkte sind einzeln entscheidbar. Punkt 1 braucht einen Ort für die Genehmigung und setzt deshalb
Punkt 3 voraus; umgekehrt nicht. Wird nur ein Teil angenommen, zieht der Rest vor der Annahme in eine eigene ADR um.

| Punkt | Frage | Heute | Empfehlung |
|---|---|---|---|
| 1 | Eigene Typen, die nur nach Prüfung der Fachdomäne geändert werden | abgewiesen (`TYPE_REGISTRATION_INVALID`) | ja, über den vorhandenen Wächter der Objektports |
| 2 | Eigene Typen mit `@Extensible` | abgewiesen | warten |
| 3 | Eigene Datensätze, in derselben Transaktion wie die Bedarfe | Ports öffentlich, aber ohne Tabellenpräfix, Audit-Weg und Modulgrenze | ja, vor dem ersten Signaturstand entscheiden |
| 4 | Vertragsmodul der Fachdomäne im Connector und Bindung seiner Konfiguration | Wortlaut verbietet das Modul; ein Konfigurationswechsel bleibt unbemerkt | ja, mit einem Prüfwert je Zielbindung |

Daneben steht ein Widerspruch in der Spezifikation zum Typ `decision_delegation`, den die Arbeit an Punkt 1 gezeigt hat.
Er hat einen eigenen Abschnitt und hängt von keinem Punkt ab.

**Technik oder Zusage:** Die Punkte 1, 3 und 4 sind Technik.
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) a), b), g) und i) sagen die
Nutzung durch Fachdomänen außerhalb von IAM, die gemeinsame Erfassung und die fachliche Verantwortung der Fachdomäne zu;
d) hält fachliche Entscheidungen aus dem Connector heraus.
[LH-FA-01](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) schließt geschützte Typen der
Anwendung nicht aus. Punkt 2 brauchte dagegen eine Entscheidung am Lastenheft: c) dort sagt Erweiterbarkeit für
Typen der Framework-Module zu.

## Entscheidung

### Punkt 1 — Geschützte Typen

Wir wählen **einen geschützten Typ, den allein ein Wächter der Fachdomäne freigibt**. Ein Typmodul der Anwendung darf
einen Typ mit `@ParticipantRequired` kennzeichnen. Die Fachdomäne bindet dazu genau einen `MutationGuard`, der den Typ
nennt und zugleich `MutationParticipant` ist.

Ablauf: Die Fachdomäne prüft und genehmigt eine Änderung und speichert die Genehmigung. Danach ruft sie den gewöhnlichen
Objektport auf. Der Wächter lässt in der Transaktion des Aufrufs nur zu, was eine gültige Genehmigung genau deckt:
Objekt, erwartete Version, Werte, Relationen. Alles andere ist `MANAGED_TYPE_WRITE_REJECTED`. `applied` verbraucht die
Genehmigung per Compare-and-Set und erfasst die Bedarfe; Objekt, Verbrauch und Bedarf stehen also in einem Commit.

- Der Schutz hängt an der genehmigten Änderung, nicht am Aufrufer. Führt ein anderer genau die genehmigte Änderung aus,
  geschieht nur, was genehmigt war.
- Der Wächter läuft auf jedem Weg mit neuem Inhalt: Objekt- und Relationsports, Befehle von Prozessen, Regelpakete,
  Zurückschreiben berechneter Werte. Er läuft nicht beim Anwenden des Löschprotokolls, im Löschlauf eines Mandanten und
  im Lauf der Pseudonymisierung; diese ändern nichts Fachliches oder müssen gelingen.
- Fehlt der Wächter oder nennen ihn zwei, startet die Installation nicht. Ein vergessener Wächter öffnet den Typ also
  nicht.
- Relationen gehören dem Typ ihrer Quelle und sind mit ihm geschützt. Eine Relation eines fremden Typs auf den
  geschützten Typ schützt er nicht; sie verhindert nur dessen Löschen.
- `@Managed`, `managed`, `removedWithTarget` und `readableViaObjectPorts` bleiben dem Framework vorbehalten.
- Eine `typeId` gilt installationsweit; Fachdomänen verwenden ein eigenes Präfix. Zwei gleiche weist die Registrierung
  schon heute ab. Attribute beginnen nicht mit `x_`, damit Punkt 2 offen bleibt.

### Punkt 2 — `@Extensible`

Bleibt geschlossen. Die Freigabe ließe sich später ergänzen, ohne etwas zu brechen, weil die Kennzeichnung heute
abgewiesen wird. Erst ein konkreter Bedarf rechtfertigt die Änderung am Lastenheft.

### Punkt 3 — Eigene Datensätze

Wir wählen **einen Arbeitsbereich je externem Modul**, `ModuleWorkspace`: Er führt die Transaktion, erreicht allein die
Tabellen des eigenen Moduls und schreibt das Audit-Ereignis in denselben Commit.

- **Darf eine Fachdomäne die Transaktion selbst führen?** Sie muss es, denn Bedarfe werden in ihrer Transaktion erfasst.
  Über `UnitOfWork` allein müsste sie aber Rechtezähler, Mandantensatz, Wiederholung und Audit selbst richtig ordnen.
  Der Arbeitsbereich übernimmt das.
- **Tabellen** heißen `ext_<kürzel>_…`. Alle sind mandantengebunden, damit Mandantentrennung, Löschlauf und Austragen
  ohne neuen Mechanismus greifen.
- **Audit:** eine neue Aktion mit Codes und Kennungen, ohne Freitext.
- **Reihenfolge der Sperren:** eigene Datensätze, danach die der Bibliothek, zuletzt der Kettenkopf. Rückrufe der
  Bibliothek lesen eigene Datensätze ohne Sperre. Ein dennoch entstehender Deadlock ist ein Konflikt mit Wiederholung,
  nie eine Teilwirkung.
- **Restore:** Genehmigungen stehen auf dem Stand der Sicherung. Eine offene, noch nicht verbrauchte gilt erst nach
  erneuter Erteilung.
- **Grenze:** Das schützt vor Versehen, nicht vor bösartigem Code im selben Prozess.

Ohne diesen Punkt hat eine Fachdomäne keinen Ort, an dem Antrag, Genehmigung und Bedarf in einem Commit stehen. Die
Spezifikation verlangt von ihr aber schon einen „eigenen autoritativen, unveränderlichen Freigabedatensatz“ (`SPEC-675`
Nr. 5 c)). Die Bibliothek wäre für externe Fachdomänen kaum nutzbar. Deshalb gehört die Entscheidung vor den ersten
Signaturstand ihrer Schnittstelle, auch wenn allein `blf-api` betroffen ist.

### Punkt 4 — Vertragsmodul und Konfiguration des Connectors

**4a, Abhängigkeit:** „Allein“ meint die Seite des Frameworks. Ein Connector darf zusätzlich ein Vertragsmodul seiner
eigenen Fachdomäne und die Client-Bibliothek seines Ziels nutzen. Für die Connectoren von `iam` ist das mit
`open-iam-api` schon so. Das Modul enthält Datentypen und Ports, keine Umsetzung und keine fachliche Entscheidung. Unser
Gate sieht externe Module nicht; die Fachdomäne prüft die Regel in ihrem Build.

**Geltungsbereich:** Die Bedingungen gelten für den `TargetConnector`. Eine nur lesende Abfrage, die die Fachdomäne
selbst aufruft, etwa um vor der Freigabe die Zielumgebung zu prüfen, ist ihr eigener Code außerhalb der Bibliothek, auch
wenn sie im selben Artefakt liegt. `SPEC-678` Nr. 1 („Vor der Freigabe der Bindung gibt es keine Session, auch keine
lesende“) steht dem nicht entgegen: Der Satz verbietet Zugriffe über die Bibliothek und mit den Zugangsdaten der
Bindung. Beides nutzt die Abfrage nicht. Ihr Ergebnis ersetzt keinen Abgleich der Bibliothek.

**4b, Konfiguration:** Hier besteht eine Lücke. `SPEC-678` Nr. 2 lässt Garantien nur im Kontext einer Konfiguration
gelten; die Bindung nennt aber nur Umsetzung und Version. Ändert sich die Konfiguration ohne neue Version, bemerkt es
niemand. Wir wählen **einen Prüfwert der Konfiguration als Teil der freigegebenen Bindung; eine andere Konfiguration ist
eine Ablösung der Bindung**.

- **Wer liefert den Wert, und wann?** Die Fachdomäne beim Vorlegen: SHA-256 über genau die Bytes der Konfiguration, die
  sie unveränderlich speichert. Den Inhalt erhält die Bibliothek nicht. Eine zweite Person gibt die Bindung samt Wert
  frei.
- **Gibt die Bibliothek die Form vor?** Nein. Sie prüft allein, dass es 64 Hexadezimalzeichen sind, und vergleicht den
  Wert als Ganzes. Vorgegeben ist nur, worüber er gebildet wird: über genau die gespeicherten Bytes, aus denen der
  Connector die Konfiguration liest. Damit stellt sich die Frage verschiedener Konfigurationen mit gleichem Eingang
  nicht, denn gleiche Bytes ergeben beim Lesen dieselbe Konfiguration. Ein Prüfwert über aneinandergehängte Schlüssel
  und Werte ohne Trennung erfüllt das nicht: Aus `ab` und `c` wird dasselbe wie aus `a` und `bc`, und der Connector
  könnte daraus nichts lesen. Empfohlen ist JSON in der kanonischen Form nach RFC 8785 in UTF-8, die auch die
  Audit-Kette nutzt; so ergibt gleicher Inhalt immer denselben Wert.
- **Wie wird verglichen?** Der Wert steht über die Bindung in jeder Session. Der Connector lädt die Bytes unter diesem
  Wert, berechnet den SHA-256 neu und beginnt bei einer Abweichung keinen Zugriff auf das Ziel. Es genügt also nicht,
  einen Namen zu behaupten. Dass er wirklich diese Bytes benutzt, belegt ein Vertragsfall, wie bei den Gegenstellen und
  den Zugangsdaten auch. Einen Connector, der den Vertrag bricht, hält die Bibliothek nicht auf.
- **Woher weiß die Bibliothek, dass die Nachweise gelten?** Die Komposition ordnet jeden Nachweis zusätzlich diesem Wert
  zu. Ohne Nachweis für genau diesen Wert scheitert die Freigabe.
- **Warum Ablösung?** Sie besteht schon und leistet, was gebraucht wird. Die alte Bindung arbeitet bis zur Freigabe
  weiter, auch ihre Entzüge. Danach gehen Aufträge, Eigentum und Sperren in einem Commit über. Eine erneute Vorlage
  derselben Bindung hielte dagegen von der Vorlage bis zur Freigabe auch Entzüge an.
- **Laufende Sperren:** Für einen Aufruf mit unbekanntem Ausgang gilt die Grenze der Konfiguration, unter der er
  gesendet wurde. Eine kürzere neue Zeitgrenze verkürzt keine laufende Wartezeit.
- **Schreibweise von Namen:** Sie ist zulässig, aber nicht harmlos: Sie entscheidet, welches Objekt ein Schlüssel
  trifft. Die Ablösung verlangt den Nachweis, dass die neue Konfiguration die unter der alten angelegten Objekte unter
  derselben stabilen Kennung liest. Bis dahin gilt ein übernommenes Objekt nicht als abwesend; es entsteht kein zweites,
  und kein Entzug gilt als erfüllt. Wer Objekte wirklich umbenennen will, nutzt `key` der Ablösung oder eine neue
  Bindung.
- **Rückwechsel und Restore:** Der Weg zurück ist eine weitere Ablösung mit dem früheren Wert. Nach einem Restore gilt
  der Wert der Sicherung. Die Fachdomäne hält deshalb jede Fassung vor, die eine nicht stillgelegte Bindung, eine offene
  Sperre oder eine aufbewahrte Sicherung nennt; die Komposition hält deren Nachweise vor.

**Geprüfte Abläufe** — gesucht nach unbemerkt geänderter Konfiguration, verlorenem Entzug und umgangener Genehmigung:

| Ablauf | Ergebnis | Fall |
|---|---|---|
| Schreiben am geschützten Typ ohne Genehmigung, je Weg | abgewiesen, auditiert | `E2E-065` |
| Zwei Aufrufe verbrauchen dieselbe Genehmigung | genau einer gelingt | `E2E-065` |
| Abbruch zwischen Genehmigung und Objektport | Genehmigung bleibt offen; Wiederholung mit gleicher `commandId` | `E2E-065` |
| Fehler nach `record`, vor dem Commit | weder Datensatz noch Bedarf noch Audit | `PRV-CT-103` |
| Restore vor den Verbrauch einer Genehmigung | gilt nicht mehr, bis sie erneut erteilt ist | `PRV-CT-104` |
| Konfiguration unter gleichem Wert verändert | kein Zugriff auf das Ziel, gemeldet | `PTC-CT-13` |
| Entzug, während die Ablösung vorgelegt ist | läuft unter der alten Bindung | `PRV-CT-105` |
| Freigabe, während ein Auftrag schreibt | `BINDING_IN_USE`, später wiederholen | `PRV-CT-105` |
| Unbekannter Ausgang mit Grenze 60 s, neue Konfiguration mit 10 s | Sperre bis zum Ablauf der 60 s und Lesen | `PRV-CT-105` |
| Neue Schreibweise, altes Objekt nicht auffindbar | Freigabe `CAPABILITY_MISSING` | `PRV-CT-105` |

## Widerspruch zu `decision_delegation`

`SPEC-646` Nr. 1 e) und `SPEC-648` Nr. 1 e) führen `decision_delegation` als verwalteten Typ im Paket eines Moduls.
`SPEC-253` Nr. 12 d) zählt die verwalteten Typen abschließend auf und nennt ihn nicht: Nach dem Wortlaut scheitert jede
Installation mit `blf-decision` an der Registrierung. Außerdem verlangt `SPEC-253` Nr. 1 für ein Typmodul ein eigenes
Artefakt. Wir schlagen vor, **den Typ in die Liste aufzunehmen und ihn in ein Artefakt `blf-decision-types` zu legen**.
Als Paket in `blf-decision` griffe die Prüfung der Build-Datei nicht, die ein Typmodul auf Annotationen beschränkt; die
Regel bekäme eine Ausnahme ohne Gewinn. Der Wortlaut steht am Ende des Entwurfs.

## Fragen an den Operator

Je Punkt eine Annahme oder Ablehnung: 1, 3, 4 (4a und 4b auch einzeln) und die Korrektur zu `decision_delegation`; bei 2
die Bestätigung, zu warten. Fachlich offen ist nichts; Lastenheft und ADRs tragen die Festlegungen.

## Verglichene Alternativen

| Punkt | Option | Pro | Contra |
|---|---|---|---|
| 1 | `@Managed` für alle, mit öffentlichem Schreiber | Gleiche Form wie im Framework | Der ganze innere Schreibablauf würde öffentliche Zusage |
| 1 | Liste der verwalteten Typen je Fachdomäne erweitern | Klein | Jede Fachdomäne bräuchte ein Release des Frameworks |
| 1 | Allein über Berechtigungen der Policy | Nichts zu bauen | Wer schreiben darf, umgeht die Prüfung |
| 1 | **Wächter der Fachdomäne (gewählt)** | Vorhandene Verträge, jeder Schreibweg | Ein Objekt je Aufruf; Genehmigung braucht einen Datensatz |
| 3 | `UnitOfWork` und `RecordStore` unmittelbar | Kein neuer Vertrag | Reihenfolge, Wiederholung und Audit je Modul neu; alle Tabellen erreichbar |
| 3 | Anträge als Objekte | Kein Tabellenpräfix | Kein gemeinsamer Commit mehrerer Objekte mit den Bedarfen |
| 3 | Eigene Datenbank | Volle Trennung | Keine gemeinsame Transaktion, gegen [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) g) |
| 3 | **Arbeitsbereich je Modul (gewählt)** | Ein kleiner Vertrag, Rest vorhanden | Ein neuer öffentlicher Vertrag und eine Audit-Aktion |
| 4b | A — Stand in den Build-Metadaten der `connectorVersion` | Kein neues Feld; Versionssperre greift | Eine Umsetzung bedient alle Bindungen ihrer Zielart: Eine Änderung an einer Instanz sperrt alle, samt Entzügen, bis zur Neufreigabe, und braucht einen Neustart |
| 4b | C — Pflicht allein der Fachdomäne | Nichts zu bauen | Die Lücke gegen `SPEC-678` Nr. 2 bleibt; die Bibliothek wählt Garantien ohne Wissen um die Konfiguration |
| 4b | D — Die Bibliothek lädt und prüft die Bytes selbst | Prüfung an einer Stelle | Neuer Port und Session-Feld, Inhalt geht durch die Bibliothek; was der Connector damit tut, sieht sie trotzdem nicht |
| 4b | **B — Prüfwert je Bindung, Wechsel durch Ablösung (gewählt)** | Ein Feld; Entzüge laufen weiter; Nachweise eindeutig | Jeder Wechsel braucht eine neue `bindingId`, eine Zuordnung des Betreibers und einen Nachweis für das Paar |

## Konsequenzen

- Positiv: Eine externe Fachdomäne kann Antrag, Genehmigung, Objekt, Bedarf und Audit ohne eigene Datenbank führen.
- Negativ: Auch eine geänderte Seitengröße braucht Nachweis, zweite Person und Zuordnung. Wer häufig ändert, hält solche
  Werte fest im Connector oder weist eine Fassung mit Reserve nach.
- Negativ: Neue Nachweise kommen mit der Komposition, also mit einem Neustart vor der Ablösung. Dieser ändert die
  `connectorVersion` nicht und sperrt nichts.
- Negativ, akzeptiert: Nach einer Ablösung wird jede übernommene Ressource einmal gelesen, bevor eine Abwesenheit zählt.
- Berührung: Der Umfang einer Bindung aus mehreren Teilen ist eine eigene Entscheidung am selben Datentyp
  `TargetBinding`. Beide Änderungen sind unabhängig; bei einer Ablösung gelten beide Bedingungen.
- Folgepflicht: Felder und Verträge vor dem jeweiligen ersten Signaturstand; Anwenderdokumentation für Fachdomänen.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Testkit und E2E | Fälle unten | `make test`, `make e2e-embedded` |
| Signaturstand | `guardedTypes`, `ModuleWorkspace`, `configurationDigest` | `make port-signaturen-check` |
| a-check | Allowlist der Build-Datei von `blf-decision-types` | `make architecture-check` |
| Review | Regel zum Vertragsmodul; externe Module sieht kein Gate dieses Repositorys | — |

## Entwurf der Spezifikation

Gilt je Punkt erst mit der Annahme; bis dahin bleibt `spec/` unverändert.

### Entwurf zu Punkt 1

**SPEC-253 Nr. 10 d),** der Satz zur Kennzeichnung teilnehmerpflichtig lautet:

> Der Typ `identity` trägt außerdem die Kennzeichnung teilnehmerpflichtig (SPEC-341 Nr. 1); sie ist keine Ergänzung am
> Feld (Nr. 3) und geht nicht in den Snapshot ein. An einem Typ eines Typmoduls der Anwendung macht sie ihn zu einem
> **geschützten Typ** (Nr. 12 e)).

**SPEC-253 Nr. 12 d),** der erste Satz nach der Aufzählung lautet, und neu e):

> `@ParticipantRequired` darf außerdem ein Typ eines Typmoduls der Anwendung tragen (e)). Jede andere Kennzeichnung an
> einem anderen Typ oder einer anderen Relation, auch in einem Typmodul der Anwendung, ist `TYPE_REGISTRATION_INVALID`
> mit dem Feldpfad `typeId` bzw. `typeId.relationId` ohne Wert.
>
> - e) **Geschützter Typ der Anwendung:** Genau ein gebundener `MutationGuard` nennt ihn in `guardedTypes`, und dieselbe
>   Instanz ist als `MutationParticipant` gebunden. Er weist jede Anlage, Änderung und Löschung eines Objekts des Typs
>   und jede Änderung einer Relation, deren Quelle der Typ ist, mit `MANAGED_TYPE_WRITE_REJECTED` ab, die nicht eine
>   gültige Genehmigung seiner Fachdomäne genau deckt: Objekt, erwartete Version, Werte und Relationen. `applied`
>   verbraucht die Genehmigung in derselben Transaktion; ist sie dort nicht mehr offen, ist das
>   `TransactionFailed(CONFLICT)`. Kein Attribut eines solchen Typs beginnt mit `x_`, sonst `TYPE_REGISTRATION_INVALID`.

**SPEC-366 Nr. 1 a),** Ergänzung:

> `MutationGuard` und `MutationParticipant` sind öffentliche Verträge; auch eine Fachdomäne außerhalb des Frameworks
> setzt sie um. `guardedTypes(): Set<String>` nennt die geschützten Typen (SPEC-253 Nr. 12 e)), deren Änderungen der
> Wächter freigibt; Voreinstellung ist die leere Menge. Der Wächter liest eigene Datensätze ohne Sperre.

**SPEC-428 Nr. 3 b),** Ergänzung:

> Danach prüft der Kern je geschütztem Typ (SPEC-253 Nr. 12 e)) den Wächter. Fehlt er, nennen ihn zwei oder ist er nicht
> als `MutationParticipant` gebunden, ist das `PORT_NOT_CONFIGURED` mit `MutationGuard` und der `typeId` in `parameter`.
> Nennt `guardedTypes` einen Typ, der nicht registriert oder nicht geschützt ist, ist das `TYPE_REGISTRATION_INVALID`
> mit der `typeId`.

**SPEC-120,** Bedeutung von `MANAGED_TYPE_WRITE_REJECTED`: Ergänzt wird „oder eine nicht genehmigte Änderung an einem
geschützten Typ (SPEC-253 Nr. 12 e))“. **SPEC-341 Nr. 1 c):** `removing` und `replayDeletion` eines externen Teilnehmers
liefern eine leere Wirkung; `replayDeletion` entfernt die eigenen Datensätze zum gelöschten Objekt.

### Entwurf zu Punkt 3

**SPEC-446 Nr. 2,** statt des Satzes zu den Präfixen:

> Tabellen eines Moduls, dessen Artefaktname mit `blf-` beginnt, tragen den Präfix `blf_`, mit `open-iam-` den Präfix
> `iam_`, Tabellen ohne Mandant `blf_installation_` (SPEC-256 Nr. 11). Tabellen jedes anderen Moduls heißen
> `ext_<kürzel>_<name>` mit `<kürzel>` aus `[a-z][a-z0-9]{1,15}`, sind mandantengebunden und tragen alle dasselbe
> Kürzel. Ein anderer Name, eine Tabelle ohne Mandant und ein Kürzel, das zwei Module der Komposition verwenden, sind
> ein Programmfehler beim Binden der Ressourcen (Ausnahme ohne Fehlercode).

**SPEC-446 Nr. 7,** neu:

> 7. **Arbeitsbereich eines externen Moduls:** Ein Modul außerhalb des Frameworks erreicht die Datenhaltung allein über
>    den Vertrag `ModuleWorkspace` in `blf-api`, umgesetzt von `blf-engine`. Die Komposition bindet je Modul eine
>    Instanz an dessen Schemaressource und gibt ihm keinen anderen Persistenz-Port.
>
>    ```text
>    ModuleWorkspace {
>      execute<T>(tenantId: TenantId, work: (tx: Transaction) -> T): T
>      records: RecordStore
>      audit(tx: Transaction, tenantId: TenantId, event: ModuleAuditEvent)
>    }
>    ModuleAuditEvent { actor: PrincipalRef, correlationId: Text, recordType: Text, recordId: UUID, transition: Text,
>                       outcome: EXECUTED | REJECTED, code: Text? }
>    ```
>
>    - a) `execute` öffnet eine Transaktion des Mandanten, sperrt den Rechtezähler geteilt und danach den Mandantensatz
>      geteilt. Ist der Mandant nicht `ACTIVE`, gilt dessen Code nach SPEC-301, und `work` läuft nicht. Ein Konflikt
>      wiederholt `work` nach SPEC-441 Nr. 2; danach ist er `PERSISTENCE_UNAVAILABLE`. `work` hat deshalb keine Wirkung
>      außerhalb der Transaktion. Ein `execute` in einem anderen ist ein Programmfehler (Ausnahme ohne Fehlercode).
>    - b) `records` bedient allein die Tabellen der eigenen Ressource; jede andere ist ein Programmfehler ohne Zugriff.
>      `eraseTenant` steht dort nicht zur Verfügung. `records` nimmt auch die Transaktion, die `MutationGuard`,
>      `MutationParticipant`, `InitializationParticipant` und die Rückrufe der Provisionierungsbibliothek übergeben.
>    - c) `audit` sammelt Ereignisse; `execute` schreibt sie als letzten Schritt. Außerhalb von `execute` ist es ein
>      Programmfehler. `recordType`, `transition` und `code` bestehen aus Großbuchstaben, Ziffern und Unterstrich,
>      höchstens 64 Zeichen. Eine Abweisung erfasst das Modul in einem eigenen `execute` (SPEC-442).
>    - d) In einer Transaktion schreibt das Modul zuerst eigene Datensätze, aufsteigend nach Tabelle und Schlüssel, und
>      ruft danach `DesiredStateRecorder.record` höchstens einmal. Ein Rückruf der Bibliothek liest eigene Datensätze
>      ohne Sperre.
>    - e) Mit `RestoreNotice` entwertet `applyRestore` des Moduls jede offene, noch nicht verbrauchte Genehmigung, bis
>      sie erneut erteilt ist. Der Löschlauf eines Mandanten (Nr. 3 i)) und das Austragen (SPEC-428 Nr. 8 b)) gelten
>      unverändert; solange eine Tabelle des Moduls Datensätze führt, ist das Austragen `IN_USE`.

**Weitere Stellen:** SPEC-446 Nr. 1, Tabelle, neue Zeile „Datensätze externer Module · `RecordStore` über
`ModuleWorkspace` · das jeweilige Modul“. SPEC-256 Nr. 1, 5 und 11 a): `ext_` neben `blf_` und `iam_`. SPEC-123: Aktion
`DOMAIN_RECORD_CHANGE`, `objectRef.kind` `DOMAIN_RECORD` (`id` = `recordId`), Block `domainRecord { domainId,
recordType, transition, code? }`, der allein bei dieser Aktion steht; `domainId` ist das Kürzel des Moduls. SPEC-440 Nr.
6: `InitializationParticipant` ist auch für externe Module öffentlich.

**SPEC-386 Nr. 6,** Sperrreihenfolge, nach den Prozessinstanzen:

> Datensätze eines externen Moduls (aufsteigend nach Tabelle und Schlüssel), Datensätze der Provisionierungsbibliothek
> (Ressourcen aufsteigend nach `resourceId`),

### Entwurf zu Punkt 4a

**SPEC-674 Nr. 1 a),** statt des letzten Satzes:

> Vom Framework hängt ein Connector einer Fachdomäne allein von `blf-provisioning-api` und, über dieses, von `blf-api`
> ab; für `iam` gilt SPEC-110. Daneben darf er von den Client-Bibliotheken seines Ziels und von einem Vertragsmodul
> seiner eigenen Fachdomäne abhängen. Dieses enthält allein Datentypen und Ports, keine Umsetzung und keine fachliche
> Entscheidung. Zieladresse, Zugangsdaten, Verwaltungsumfang, Klassen und Operationen nimmt der `TargetConnector` allein
> aus der `TargetSession` und dem Auftrag; was er über das Vertragsmodul liest, nennt nichts davon und kein Geheimnis.
> `ARCH-NEG-38` und `ARCH-NEG-39` prüfen die Module dieses Frameworks; für ein externes Modul hält die Fachdomäne die
> Regel in ihrem Build.
>
> Das gilt für den `TargetConnector`. Eine Abfrage, die die Fachdomäne selbst aufruft, gehört nicht zur Bibliothek, auch
> wenn sie im Artefakt des Connectors liegt, und ist auch vor der Freigabe einer Bindung zulässig. Sie schreibt nie,
> erhält keine `TargetSession`, nutzt eigene, rein lesende Zugangsdaten und nie die der Zuordnung einer Bindung
> (SPEC-357 Nr. 2 b)). Ihr Ergebnis ist kein Abgleich nach SPEC-675 Nr. 6, kein Eigentumsnachweis und kein Nachweis nach
> SPEC-678 Nr. 2.

**SPEC-678 Nr. 1,** statt „Vor der Freigabe der Bindung gibt es keine Session, auch keine lesende.“:

> Vor der Freigabe der Bindung gibt es keine Session, auch keine lesende; eine Abfrage der Fachdomäne außerhalb der
> Bibliothek ist keine (SPEC-674 Nr. 1 a)).

### Entwurf zu Punkt 4b

**SPEC-675 Nr. 3,** `TargetBinding` erhält nach `connectorVersion` das Feld `configurationDigest: Text?`, und nach b)
kommt hinzu:

> `configurationDigest` bindet die freigegebene Konfiguration des Connectors: SHA-256 als 64 Hexadezimalzeichen in
> Kleinschreibung über genau die Bytes, die die Fachdomäne unveränderlich unter diesem Wert speichert und aus denen der
> Connector die Konfiguration liest; eine andere Form ist `SCHEMA_VALIDATION_FAILED`. Die Bibliothek vergleicht den Wert
> allein auf Textgleichheit. Die Bytes sind eindeutig lesbar; ein Wert über aneinandergehängte Schlüssel und Werte ohne
> Trennung ist keiner. Die Anwenderdokumentation empfiehlt JSON in der kanonischen Form nach RFC 8785 in UTF-8. Die
> Fachdomäne nennt ihn beim Vorlegen. Er ist leer, wenn der Connector außer der Session keine Konfiguration liest, und
> für `iam`. Den Inhalt erhält die Bibliothek nicht. Eine andere Konfiguration verlangt eine Ablösung (Nr. 7). Die
> Fachdomäne hält jede Fassung und die Komposition deren Nachweise vor, solange eine Bindung, die nicht `RETIRED` ist,
> der Aufrufkontext einer Schreibsperre oder eine aufbewahrte Sicherung sie nennt.

**SPEC-675 Nr. 5:** In a) steht `configurationDigest` in der Liste dessen, was eine erneute Vorlage nicht ändert; ein
anderer Wert ist `SCHEMA_VALIDATION_FAILED`, und Bindung und Revision bleiben unverändert. b) erhält nach „die
technische Grundlage nach SPEC-678 Nr. 2“ die Worte „für genau diesen `configurationDigest`, sonst
`CAPABILITY_MISSING`,“.

**SPEC-675 Nr. 7:** In a) dürfen „`targetKind`, Umsetzung, Klassen und `configurationDigest`“ abweichen. In b) lautet
der Satz zum Nachweis:

> Zur technischen Grundlage gehört der bestandene Fall `PTC-CT-08` für Umsetzung und `configurationDigest` der
> Vorgängerin und die der Nachfolgerin, sonst `CAPABILITY_MISSING`.

**SPEC-677 Nr. 3,** letzter Absatz: Der Aufrufkontext nennt nach Connector-Identität und -Version auch den
`configurationDigest`. Hinzu kommt:

> Eine andere Konfiguration gilt wie eine gewechselte Umsetzung. `lateEffectBound` ist die Grenze, die für die
> Konfiguration des ursprünglichen Aufrufs nachgewiesen ist, auch wenn die aktuelle kürzer ist.

**SPEC-678 Nr. 1,** nach dem Satz zu den Gegenstellen:

> Nennt die Bindung einen `configurationDigest`, lädt der Connector je Session die Konfiguration unter diesem Wert,
> berechnet deren SHA-256 und verwendet allein diese Bytes. Fehlt sie, weicht der Wert ab oder liest der Connector eine
> Konfiguration, ohne dass die Bindung einen Wert nennt, greift er nicht auf das Ziel zu; er vergleicht vor dem
> Auswerten der Bytes: `read` und `list` sind `UNREADABLE`, `apply` ist `REJECTED`, jeweils mit
> `CONNECTOR_CONFIGURATION_INVALID`.

**SPEC-678 Nr. 2,** nach dem Satz zu den Vertragsfällen:

> Die Konfiguration ist die mit dem `configurationDigest` der Bindung; ein Nachweis gilt allein für den Wert, dem die
> Komposition ihn zuordnet. Zwei Bindungen derselben Umsetzung dürfen verschiedene Werte tragen.

**Bedeutung von `CONNECTOR_CONFIGURATION_INVALID`** in der Tabelle der Fehlercodes: Ergänzt wird „oder die Konfiguration
des Connectors fehlt oder weicht vom freigegebenen `configurationDigest` ab (SPEC-678 Nr. 1)“.

### Entwurf zu `decision_delegation`

- **SPEC-646 Nr. 1 e):** „Das Artefakt `blf-decision-types` ist das Typmodul zu `blf-decision` (SPEC-253 Nr. 1), im
  Paket `io.github.pt9912.openiam.blf.decision.types`. Es hängt allein von `blf-api` ab und deklariert allein den
  verwalteten Typ `decision_delegation` (SPEC-648 Nr. 1 e)); es folgt den Regeln eines Typmoduls (`ARCH-NEG-12`).“
  `SPEC-648` Nr. 1 e) nennt das Artefakt statt des Moduls.
- **SPEC-253:** Nr. 10 d) und Nr. 12 d) führen `decision_delegation` unter `@Managed`, geschrieben allein von
  `DecisionAdminPort`. Nr. 11, Tabelle: „`blf-decision` · `decision_delegation` (`blf-decision-types`)“; der Vorspann
  nennt neben den IAM-Modulen `blf-decision`.
- **SPEC-107:** neue Zeile „`blf-decision-types` · Typartefakt: Typ `decision_delegation` · `blf-api` (Annotationen)“;
  die Zeile `blf-decision` verliert „Typmodul mit …“. **SPEC-059:** Die Zahl der Artefakte entfällt; sie weicht schon
  heute von der Matrix ab (genannt 19, geführt 23 ohne BOM).
- **SPEC-279 Nr. 2:** `blf-decision-types` steht in der Zeile „Deklaration ohne Rolle im Hexagon“; f) nennt seinen
  Paketnamen nicht als Abweichung, denn er folgt der Regel. **SPEC-076:** Die Sollform der Projekte erhält das Modul.

## Fälle

| Fall | Punkt | Inhalt |
|---|---|---|
| `E2E-065` | 1 | Geschützter Typ, Schreiben ohne, mit abweichender und mit passender Genehmigung über Objektport, Relationsport, Prozessbefehl, Regelpaket und berechneten Wert: allein die passende gelingt, sonst `MANAGED_TYPE_WRITE_REJECTED` mit Audit; zwei parallele Verbräuche, einer gelingt; Abbruch und Wiederholung mit gleicher `commandId`: eine Wirkung. Wächter fehlt, doppelt, ohne Teilnehmer: `PORT_NOT_CONFIGURED`; unbekannter Typ in `guardedTypes` und Attribut mit `x_`: `TYPE_REGISTRATION_INVALID` |
| `E2E-060` | 1 | Lauf (b) entfällt hier; (a), (c), (d), (e) bleiben `TYPE_REGISTRATION_INVALID` |
| `PERS-CT-36` | 3 | Eigene Tabelle bedient; fremde, `blf_`, `iam_` und `eraseTenant` abgewiesen ohne Zugriff; falscher Präfix, zwei Kürzel in einer Ressource, gleiches Kürzel zweier Module, Tabelle ohne Mandant: Fehler beim Binden |
| `PERS-CT-37` | 3 | `execute`: gesperrter Mandant, `work` läuft nicht; Konflikt, `work` läuft erneut, ein Ergebnis und ein Audit-Ereignis; verschachtelt: Ausnahme; Ausnahme in `work`: kein Datensatz, kein Audit; Freitext in `code` abgewiesen |
| `PRV-CT-103` | 3 | Genehmigung, Bedarf und Audit in einem Commit; Fehler nach `record`: nichts davon; zwei gleichzeitige Transaktionen über dieselben zwei Ressourcen in umgekehrter Eingabereihenfolge: beide Ergebnisse vollständig |
| `PRV-CT-104` | 3 | Restore mit offener Genehmigung: nicht verwendbar bis zur erneuten Erteilung; Löschlauf entfernt alle Zeilen des Mandanten, keine eines anderen; Austragen erst `IN_USE`, nach dem Leeren `DEREGISTERED` |
| `PRV-CT-105` | 4b | Zwei Bindungen einer Umsetzung mit verschiedenen Werten: jede Session trägt den ihren, Garantien je Wert. Wert ohne Nachweis und Paar ohne `PTC-CT-08`: `CAPABILITY_MISSING`, die Vorgängerin arbeitet weiter und führt einen Entzug aus. Erneute Vorlage mit anderem Wert: `SCHEMA_VALIDATION_FAILED`. Ablösung bei Auftrag in `IN_PROGRESS`: `BINDING_IN_USE`. Unbekannter Ausgang unter 60 s, neue Grenze 10 s: gesperrt bis 60 s nach Ende des Aufrufs. Rückwechsel als Ablösung; Restore auf den früheren Stand: Session trägt den früheren Wert |
| `PTC-CT-08` | 4b | Zusätzlich für zwei Konfigurationen derselben Umsetzung mit anderer Schreibweise von Namen: dieselbe stabile Zielkennung |
| `PTC-CT-13` | 4 | Konfiguration fehlt, ist unter gleichem Wert verändert, auch allein durch Verschieben eines Zeichens vom Schlüssel in den Wert, oder die Bindung nennt keinen Wert, obwohl der Connector eine liest: `CONNECTOR_CONFIGURATION_INVALID`, kein Zielaufruf im Journal. Nennt die Konfiguration eine andere Adresse: Zugriff allein auf `endpoints` |
| `E2E-066` | `decision_delegation` | Installation mit `blf-decision` und `blf-decision-types` startet; Schreiben über den Objektport `MANAGED_TYPE_WRITE_REJECTED`; ohne das Typartefakt `TYPE_REGISTRATION_INVALID` |

## Rote Mutationen

| Mutation | Rot in |
|---|---|
| Der Wächter läuft nicht beim Zurückschreiben berechneter Werte | `E2E-065` |
| Eine Installation ohne Wächter startet | `E2E-065` |
| `applied` verbraucht ohne Vergleich des Zustands | `E2E-065` |
| `records` reicht jede Tabelle durch | `PERS-CT-36` |
| `audit` schreibt in eigener Transaktion | `PERS-CT-37`, `PRV-CT-103` |
| Restore lässt offene Genehmigungen gelten | `PRV-CT-104` |
| Nachweise werden allein nach `connectorVersion` gewählt | `PRV-CT-105` |
| Die Grenze der neuen Konfiguration gilt für den alten Aufruf | `PRV-CT-105` |
| Die Vorlage der Nachfolgerin sperrt die Vorgängerin | `PRV-CT-105` |
| Der Connector vergleicht den Namen, nicht den berechneten SHA-256 | `PTC-CT-13` |
| Der SHA-256 entsteht aus aneinandergehängten Schlüsseln und Werten statt aus den gelesenen Bytes | `PTC-CT-13` |
| `decision_delegation` fehlt in der Liste der verwalteten Typen | `E2E-066` |

## Sicht

Punkt 1: `MutationGuard` und `MutationParticipant` nennen in der Tabelle der Verträge auch externe Fachdomänen. Punkt 3:
neue Zeile `ModuleWorkspace` (`blf-api`, umgesetzt vom BLF-Kern, gerufen von externen Fachdomänen). Punkt 4: `ARC-223`
nennt das Vertragsmodul der Fachdomäne und den Prüfwert der Konfiguration. `decision_delegation`: `ARC-063` und
`ARC-215` nennen das Typartefakt.

## Gesucht nach

`@ParticipantRequired`, `@Managed`, `@Extensible`, `MANAGED_TYPE_WRITE_REJECTED`, `MutationGuard`,
`MutationParticipant`, `decision_delegation`, `RecordStore`, `blf_installation_`, `iam_`, `Sperrreihenfolge`, `allein
von`, `connectorVersion`, `Konfiguration`, `lateEffectBound`, `PTC-CT-08`, `keine Session`. Gelesen: `SPEC-059`,
`SPEC-107`, `SPEC-110`, `SPEC-120`, `SPEC-123`, `SPEC-253`, `SPEC-256`, `SPEC-279`, `SPEC-341`, `SPEC-357`, `SPEC-366`,
`SPEC-386`, `SPEC-428`, `SPEC-440` bis `SPEC-443`, `SPEC-446`, `SPEC-646`, `SPEC-648`, `SPEC-674` bis `SPEC-682`, die
Fälle `E2E-060` und `PRV-CT-74` bis `PRV-CT-97`.

## Trigger für Re-Evaluierung

- Punkt 2: Eine Fachdomäne legt einen eigenen Typ vor, den eine Anwendung um Felder ergänzen soll. Ort:
  Beobachtungs-Register unter `docs/plan/planning/observations/`.
- Punkt 3: Ein externes Modul braucht eine Tabelle ohne Mandant. Ort: ebenda.
- Punkt 4: Eine Fachdomäne meldet, dass Freigaben wegen `BINDING_IN_USE` wiederholt scheitern oder ein
  Konfigurationswechsel einen Entzug verzögert hat. Ort: ebenda.

## Geschichte

- 2026-12-23: Vorgelegt als `Proposed`.

---

**Accepted-ADRs werden nicht überschrieben.** Spätere Schärfungen entstehen als neue ADR mit explizitem Verweis.
