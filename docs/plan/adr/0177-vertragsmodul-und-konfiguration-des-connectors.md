# ADR-0177: Vertragsmodul und Konfiguration im Connector einer externen Fachdomäne

**Status:** Accepted

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) a), d), e), f), i),
j), [LH-FA-21](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[ADR-0120](0120-provisionierung-als-optionale-blf-bibliothek.md),
[ADR-0154](0154-connector-identitaet-und-version-in-der-zielbindung.md),
[ADR-0169](0169-abloesung-und-stilllegung-einer-zielbindung.md),
[ADR-0170](0170-zugangsdaten-einer-zielbindung-durch-den-betreiber.md) — ergänzt, nichts davon abgelöst

**Setzt voraus:** Teil B die Annahme von [ADR-0175](0175-zielbindung-mit-mehreren-teilen.md): Er nutzt die neue Fassung
einer Bindung. Teil A setzt nichts voraus.

**Schärft:**
[SPEC-674](../../../spec/specification.md#spec-674--module-blf-provisioning-api-und-blf-provisioning-schnitt-und-migration) Nr. 1,
[SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 3, 5 und 7,
[SPEC-677](../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre) Nr. 2 und 3,
[SPEC-678](../../../spec/specification.md#spec-678--connector-vertrag-der-bibliothek) Nr. 1 und 2,
`SPEC-679` Nr. 3, [SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek),
[ARC-223](../../../spec/architecture.md#arc-223); dazu die Bedeutung eines Codes in `SPEC-120`

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Externe Fachdomänen schreiben eigene Connectoren. Zwei Fragen sind offen; Anlass sind Anliegen zweier Fachdomänen,
Material Dritter.

- **A:** Die Spezifikation sagt, Connectoren einer Fachdomäne hingen „allein von `blf-provisioning-api` ab“. Beide
  brauchen zusätzlich ein Modul der eigenen Fachdomäne, über das der Connector etwa Zeitgrenzen, Seitengrößen oder die
  Schreibweise von Namen liest. Dem Wortlaut nach ist das verboten.
- **B:** Diese Konfiguration kann sich nach der Freigabe der Bindung ändern. Garantien gelten nach `SPEC-678` Nr. 2 nur
  im Kontext einer Konfiguration; die Bindung nennt aber nur Umsetzung und Version. Eine Änderung ohne neue Version
  bemerkt niemand.

**Technik oder Zusage:** Beides ist Technik.
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) a) sagt die Nutzung durch
Fachdomänen außerhalb von IAM zu, d) hält fachliche Entscheidungen aus dem Connector heraus, f) verlangt belegte
Garantien.

## Entscheidung

### Teil A — Vertragsmodul

„Allein“ meint die Seite des Frameworks. Ein Connector darf zusätzlich **ein Vertragsmodul seiner eigenen Fachdomäne**
und die Client-Bibliothek seines Ziels nutzen. Für die Connectoren von `iam` ist das mit `open-iam-api` schon so. Das
Modul enthält Datentypen und Ports, keine Umsetzung und keine fachliche Entscheidung, und führt zu keinem weiteren
Modul des Frameworks. Unser Gate sieht externe Module nicht; die Fachdomäne prüft die Regel in ihrem Build.

Die Bedingungen gelten für den `TargetConnector`. Eine nur lesende Abfrage, die die Fachdomäne selbst aufruft, etwa um
vor der Freigabe die Zielumgebung zu prüfen, ist ihr eigener Code außerhalb der Bibliothek, auch wenn sie im selben
Artefakt liegt. `SPEC-678` Nr. 1 („Vor der Freigabe der Bindung gibt es keine Session, auch keine lesende“) steht dem
nicht entgegen: Der Satz verbietet Zugriffe über die Bibliothek und mit den Zugangsdaten der Bindung. Beides nutzt die
Abfrage nicht. Ihr Ergebnis ersetzt keinen Abgleich der Bibliothek.

### Teil B — Konfiguration

Wir wählen **einen Prüfwert der Konfiguration als Teil der freigegebenen Bindung; eine andere Konfiguration ist eine
neue Fassung derselben Bindung**.

- **Wer liefert den Wert?** Die Fachdomäne beim Vorlegen: SHA-256 über genau die Bytes der Konfiguration, die sie
  unveränderlich speichert. Den Inhalt erhält die Bibliothek nicht. Eine zweite Person gibt die Bindung samt Wert frei.
- **Gibt die Bibliothek die Form vor?** Nein. Sie prüft allein, dass es 64 Hexadezimalzeichen sind. Vorgegeben ist nur,
  worüber der Wert gebildet wird: über die Bytes, aus denen der Connector liest. Gleiche Bytes ergeben dieselbe
  Konfiguration. Ein Prüfwert über aneinandergehängte Schlüssel und Werte ohne Trennung leistet das nicht: Aus `ab` und
  `c` wird dasselbe wie aus `a` und `bc`. Empfohlen ist JSON in der kanonischen Form nach RFC 8785 in UTF-8.
- **Wie wird verglichen?** Der Wert steht über die Bindung in jeder Session. Der Connector lädt die Bytes unter diesem
  Wert, berechnet den SHA-256 neu und beginnt bei einer Abweichung keinen Zugriff auf das Ziel. Dass er wirklich diese
  Bytes benutzt, belegt ein Vertragsfall, wie bei den Gegenstellen und den Zugangsdaten. Einen Connector, der den
  Vertrag bricht, hält die Bibliothek nicht auf.
- **Woher weiß die Bibliothek, dass die Nachweise gelten?** Die Komposition ordnet jeden Nachweis zusätzlich diesem Wert
  zu, mit den Angaben, die für ihn gelten. Diese zählen, nicht die des Deskriptors: Der Deskriptor kennt die
  Konfiguration nicht. Ohne Nachweis für genau diesen Wert scheitert die Freigabe.
- **Warum eine neue Fassung?** Die geltende arbeitet bis zur Freigabe weiter, auch ihre Entzüge. Kennung, Zuordnung des
  Betreibers, Eigentum, Aufträge und Sperren bleiben. Die Freigabe gelingt auch während eines laufenden Aufrufs: Er
  endet unter der alten Session, der nächste beginnt mit der neuen.
- **Andere Schreibweise von Namen:** Sie ist zulässig, aber nicht harmlos, denn sie entscheidet, welches Objekt ein
  Schlüssel trifft. Die Freigabe verlangt deshalb den Nachweis, dass die neue Konfiguration die unter der alten
  angelegten Objekte mit denselben Mitgliedern und Feldwerten liest. Bis ein Lesen unter dem neuen Wert ein schon
  angelegtes Objekt gezeigt hat, gilt es nicht als abwesend: Es entsteht kein zweites, und kein Entzug gilt als erfüllt.
  Was nie angelegt wurde, lässt sich unter dem neuen Wert anlegen. Wer Objekte wirklich umbenennen will, nutzt `key` der
  Ablösung oder eine neue Bindung.
- **Laufende Sperren:** Für einen Aufruf mit unbekanntem Ausgang gilt die Grenze der Konfiguration, unter der er
  gesendet wurde. Eine kürzere neue Zeitgrenze verkürzt keine laufende Wartezeit.
- **Eine Instanz kann die Konfiguration nicht verwenden:** Ihr fehlt der Nachweis, oder der Connector kann die Bytes
  nicht laden oder sie weichen ab. Das ist ein Befund dieser Instanz, wie ein fehlender Connector: kein Aufruf, kein
  verbrauchter Versuch, der Auftrag wartet und wird gemeldet. Eine andere Instanz kann ihn ausführen. In die Quarantäne
  geht er deshalb nicht, sonst bräuchte ein Entzug danach eine Entscheidung.
- **Gesperrte Bindung:** Bringt eine neue Version des Connectors ein neues Format mit, ist die Bindung wegen der Version
  gesperrt. Ihre erneute Vorlage darf den Wert ebenfalls ändern.
- **Rückwechsel und Restore:** Der Weg zurück ist eine weitere Fassung mit dem früheren Wert. Nach einem Restore gilt
  der Wert der Sicherung. Der spätere ist in der Datenhaltung verloren, sein Nachweis steht aber in der Komposition.
  Daran erkennt die Bibliothek selbst, ob es einen späteren Wert gibt, dessen Objekte der geltende nicht nachweislich
  findet. Dann wartet die Bindung, bis die Fachdomäne den späteren erneut freigibt oder den geltenden bestätigt. Damit
  gilt kein Entzug als erfüllt, während der Zugang im Ziel besteht, und kein Handgriff des Betreibers ist nötig. Die
  Fachdomäne hält jede Konfiguration vor, die eine Bindung, eine offene Sperre oder eine aufbewahrte Sicherung nennt,
  die Komposition deren Nachweise.
- **Fachdomäne `iam`:** Für sie ändert sich nichts. Ihre Bindung nennt keinen Wert, und die Nachweise bleiben wie heute
  an Zielprodukt, Produktversion und nachgewiesene Konfiguration gebunden.

**Geprüfte Abläufe** — gesucht nach unbemerkt geänderter Konfiguration, verlorenem Entzug und doppelter Anlage:

| Ablauf | Ergebnis | Fall |
|---|---|---|
| Konfiguration unter gleichem Wert verändert | kein Zugriff auf das Ziel, Auftrag wartet, gemeldet | `PTC-CT-13`, `PRV-CT-105` |
| Entzug, während die neue Fassung vorgelegt ist | läuft mit dem alten Wert | `PRV-CT-105` |
| Freigabe, während ein Aufruf läuft | gelingt; der nächste Aufruf trägt den neuen Wert | `PRV-CT-105` |
| Unbekannter Ausgang mit Grenze 60 s, neue Konfiguration mit 10 s | Sperre bis zum Ablauf der 60 s und Lesen | `PRV-CT-105` |
| Neue Schreibweise ohne Nachweis für das Paar | Freigabe `CAPABILITY_MISSING`, die geltende läuft weiter | `PRV-CT-105` |
| Neue Fassung, Ziel zeigt ein verwaltetes Objekt nicht | mehrdeutig; keine Anlage, kein erfüllter Entzug | `PRV-CT-105` |
| Zwei Instanzen, eine ohne Nachweis, sie übernimmt den Entzug zuerst | wartet dort, die andere führt ihn aus | `PRV-CT-105` |
| Neue Version des Connectors und neuer Wert zugleich | erneute Vorlage der gesperrten Bindung gelingt | `PRV-CT-105` |
| Neue Fassung, danach verlangt ein Bedarf ein nie angelegtes Objekt | wird angelegt | `PRV-CT-105` |
| Freigabe, während eine Anlage gesendet und noch nicht beantwortet ist | keine zweite Anlage, bis ein Lesen das Objekt zeigt | `PRV-CT-105` |
| Restore auf den Stand vor der Freigabe, der frühere Wert findet auch die späteren Objekte | der frühere Wert gilt | `PRV-CT-105` |
| Restore, der frühere Wert findet ein später angelegtes Objekt nicht | alles wartet und ist gemeldet, bis der spätere Wert erneut freigegeben oder der geltende bestätigt ist | `PRV-CT-105` |
| Anlage bei der Freigabe offen, das Ziel weist sie danach ab (429) | der nächste Versuch legt an | `PRV-CT-105` |
| Zwei Ziele von `iam` mit verschiedenen `settings`, Garantie nur für die des ersten nachgewiesen | zählt am zweiten nicht | `PRV-CT-105` |
| Connector bricht nach dem ersten von zwei schreibenden Aufrufen ab | unbekannter Ausgang, keine blinde Wiederholung | `PTC-CT-13` |

## Fragen an den Operator

Beide Teile sind angenommen; die beiden Fälle unten sind damit gegenstandslos. Gefragt war: Annahme oder Ablehnung, für
A und B getrennt möglich. B wird erst nach [ADR-0175](0175-zielbindung-mit-mehreren-teilen.md) entschieden. Fachlich
offen ist nichts; Lastenheft und ADRs tragen die Festlegungen.

- **Allein A:** B und alles, was ihn nennt, entfallen vor der Annahme aus dieser ADR. Dann bleibt die Lücke aus dem
  Kontext offen: Die Fachdomäne hält allein, dass die Konfiguration zu den Nachweisen passt.
- **ADR-0175 wird abgelehnt:** Dann ist eine andere Konfiguration eine Ablösung der Bindung, und B wird vor der Annahme
  so umgestellt: `configurationDigest` gehört zu dem, was eine erneute Vorlage nicht ändert und eine Ablösung ändern
  darf; der Nachweis für das Paar und die Regel zu `ABSENT` gelten dann nach `SPEC-675` Nr. 7 b) und c). Alles Übrige
  bleibt. Das kostet je Wechsel eine neue Kennung, eine neue Zuordnung des Betreibers und `BINDING_IN_USE`, solange ein
  Auftrag läuft.

## Verglichene Alternativen

| Teil | Option | Pro | Contra |
|---|---|---|---|
| A | Verbot wörtlich lassen | Kein neuer Text | Der Connector liest seine Konfiguration an der Freigabe vorbei, etwa aus einer Datei; `iam` hätte ein Recht, das andere nicht haben |
| A | Konfiguration als Feld der `TargetSession` | Kein Modul der Fachdomäne | Der Inhalt geht durch die Bibliothek, und jede Fachdomäne bräuchte dort ihre Datentypen |
| A | **Ein Vertragsmodul ohne Umsetzung (gewählt)** | Gleiche Regel wie für `iam` | Kein Gate dieses Repositorys sieht externe Module |
| B | Stand in den Build-Metadaten der `connectorVersion` | Kein neues Feld; Versionssperre greift | Eine Umsetzung bedient alle Bindungen ihrer Zielart: Eine Änderung an einer Instanz des Ziels sperrt alle, samt Entzügen, bis zur Neufreigabe |
| B | Pflicht allein der Fachdomäne | Nichts zu bauen | Die Lücke gegen `SPEC-678` Nr. 2 bleibt |
| B | Die Bibliothek lädt und prüft die Bytes selbst | Prüfung an einer Stelle | Neuer Port, Inhalt geht durch die Bibliothek; was der Connector damit tut, sieht sie trotzdem nicht |
| B | Prüfwert je Bindung, Wechsel durch Ablösung | Vorhandener Weg; Entzüge laufen weiter | Neue Kennung, neue Zuordnung des Betreibers, `BINDING_IN_USE` während jedes laufenden Auftrags |
| B | **Prüfwert je Bindung, Wechsel durch neue Fassung (gewählt)** | Ein Feld; Kennung, Zuordnung und Aufträge bleiben | Setzt [ADR-0175](0175-zielbindung-mit-mehreren-teilen.md) voraus; jeder Wechsel braucht einen Nachweis für das Paar |

## Konsequenzen

- Positiv: Eine geänderte Konfiguration wirkt erst nach Nachweis und Freigabe durch eine zweite Person, und bis dahin
  hält sie keinen Entzug an.
- Negativ: Auch eine geänderte Seitengröße braucht Nachweis und zweite Person. Wer häufig ändert, hält solche Werte fest
  im Connector.
- Negativ: Neue Nachweise kommen mit der Komposition, also mit einem Neustart vor der Freigabe. Dieser ändert die
  `connectorVersion` nicht und sperrt nichts. Der Betreiber bringt sie vor der Freigabe auf alle Instanzen.
- Negativ, akzeptiert: Fehlt der Nachweis auf allen Instanzen, etwa nach einem Restore, wartet auch ein Entzug, bis der
  Betreiber ihn nachliefert. Das wird einmal je Auftrag gemeldet, wie bei einem fehlenden Connector.
- Negativ, akzeptiert: Nach einem Wechsel zählt die Abwesenheit einer verwalteten Ressource erst, wenn ein Lesen sie
  unter dem neuen Wert einmal gezeigt hat. Wurde ihr Objekt vorher von Hand gelöscht, bleibt ein Entzug in Quarantäne
  und gemeldet. Das gilt bei der Ablösung heute schon. Mit `confirmationMaxAge` warten Erweiterungen außerdem auf eine
  neue Bestätigung der Umgebung.
- Negativ, akzeptiert: Nach einem Restore mit Angabe wartet eine Bindung, wenn es zu ihrem Wert einen späteren gibt,
  dessen Objekte er nicht nachweislich findet. Das trifft auch eine Bindung, die den späteren Wert nie hatte, wenn eine
  andere derselben Umsetzung ihn erhielt; die Fachdomäne bestätigt dann den geltenden mit einer Freigabe.
- Grenze: Nach einem Restore läuft keine ältere Komposition, der Nachweise späterer Werte fehlen. Die
  Betriebsdokumentation zum Restore nennt sie. Einen Restore ohne Angabe erkennt die Bibliothek nicht, wie bei der
  Restore-Sperre (`SPEC-680` Nr. 1).
- Folgepflicht: `configurationDigest` vor dem ersten Signaturstand von `blf-provisioning-api`; die Anwenderdokumentation
  nennt die Bedingungen für das Vertragsmodul, die Bildung des Prüfwerts und die Pflicht, alte Fassungen vorzuhalten.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Testkit der Bibliothek | `PRV-CT-105`, `PTC-CT-08`, `PTC-CT-13` | `make test` |
| Signaturstand | `configurationDigest` | `make port-signaturen-check` |
| Review | Regel zum Vertragsmodul; externe Module sieht kein Gate dieses Repositorys | — |

## Entwurf der Spezifikation

Mit der Annahme beider Teile in die Spezifikation übernommen; maßgeblich ist seitdem ihr Text. Stellen, die der Entwurf
nicht nennt, sind dabei nachgezogen: `SPEC-202` Nr. 6 (Nachweise auf allen Instanzen), `SPEC-428` Nr. 1
(`bindingFindings`), die Ausnahme von der Situationssperre in `SPEC-678` Nr. 1, `SPEC-679` Nr. 2, `SPEC-680` Nr. 1,
`SPEC-681` (Auslöser des Codes) und die Zuordnung zu den Anforderungen.

### Entwurf zu Teil A

**SPEC-674 Nr. 1 a),** statt des letzten Satzes:

> Vom Framework hängt ein Connector einer Fachdomäne allein von `blf-provisioning-api` und, über dieses, von `blf-api`
> ab, im Test auch von `blf-testing`; für `iam` gilt SPEC-110. Daneben darf er von den Client-Bibliotheken seines Ziels
> und von einem Vertragsmodul seiner eigenen Fachdomäne abhängen. Dieses enthält allein Datentypen und Ports, keine
> Umsetzung und keine fachliche Entscheidung. Es hängt vom Framework höchstens von `blf-api` und `blf-provisioning-api`
> ab und von keinem Adapter. Der Connector erreicht darüber weder ein anderes Modul des Kerns noch ein IAM-Modul.
> Zieladresse, Zugangsdaten, Verwaltungsumfang, Klassen und Operationen nimmt der `TargetConnector` allein aus der
> `TargetSession` und dem Auftrag; was er über das Vertragsmodul liest, nennt nichts davon und kein Geheimnis.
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

### Entwurf zu Teil B

Der Wortlaut baut auf dem Entwurf in [ADR-0175](0175-zielbindung-mit-mehreren-teilen.md) auf.

**SPEC-675 Nr. 3,** `TargetBinding` erhält nach `connectorVersion` das Feld `configurationDigest: Text?`, und nach b)
kommt hinzu:

> `configurationDigest` bindet die freigegebene Konfiguration des Connectors: SHA-256 als 64 Hexadezimalzeichen in
> Kleinschreibung über genau die Bytes, die die Fachdomäne unveränderlich unter diesem Wert speichert und aus denen der
> Connector die Konfiguration liest; eine andere Form ist `SCHEMA_VALIDATION_FAILED`. Die Bibliothek vergleicht den Wert
> allein auf Textgleichheit. Die Bytes sind eindeutig lesbar; ein Wert über aneinandergehängte Schlüssel und Werte ohne
> Trennung ist keiner. Die Anwenderdokumentation empfiehlt JSON in der kanonischen Form nach RFC 8785 in UTF-8. Die
> Fachdomäne nennt ihn beim Vorlegen. Er ist leer, wenn der Connector außer der Session keine Konfiguration liest, und
> für `iam`. Den Inhalt erhält die Bibliothek nicht. Eine andere Konfiguration verlangt eine neue Fassung (Nr. 5 a)).
> Die Fachdomäne hält jede Konfiguration und die Komposition deren Nachweise vor, solange die geltende oder vorgelegte
> Fassung einer Bindung, die nicht `RETIRED` ist, der Aufrufkontext einer Schreibsperre oder eine aufbewahrte Sicherung
> sie nennt. Ein Nachweis `PTC-CT-08` für zwei Werte nennt den früheren und den späteren und, ob er auch umgekehrt
> bestanden ist. Die Komposition hält ihn vor, solange eine aufbewahrte Sicherung den früheren nennt oder einen Wert,
> von dem aus der frühere über solche Nachweise erreichbar ist.
>
> **Nach einem Restore:** Mit `RestoreNotice` kennzeichnet `applyRestore` jede Bindung einer Fachdomäne außer `iam`,
> die nicht `RETIRED` ist. Solange das Kennzeichen besteht, vergleicht die Bibliothek den geltenden Wert, auch einen
> leeren, mit jedem anderen Wert, der von ihm aus über einen oder mehrere solcher Nachweise als späterer erreichbar
> ist. Ist für einen davon nicht belegt, dass der geltende die unter ihm angelegten Objekte liest, gilt für jeden
> Auftrag SPEC-677 Nr. 2 a) 4. wie ohne Nachweis, und kein Bestandslauf beginnt (`CAPABILITY_MISSING`); `findings` und
> der Initialisierungsbericht zeigen denselben Code. Der Beleg ist die bestandene Umkehrung oder ein Nachweis, der den
> geltenden als späteren nennt. Nach der Freigabe eines anderen Werts gilt dieselbe Prüfung für diesen. Das Kennzeichen
> endet mit einer nach dem Restore vorgelegten und freigegebenen Fassung, die den geltenden Wert wiederholt; damit
> bestätigt die Fachdomäne ihn als den zuletzt freigegebenen. Solange es besteht, ist eine Vorlage mit dem Inhalt der
> geltenden Fassung deshalb eine neue Fassung und verwirft keine.

In SPEC-679 Nr. 3 führt `blf_prov_binding` auch dieses Kennzeichen.

In b) kommt am Ende des Absatzes zur fehlenden Umsetzung hinzu:

> Fehlt bei einer Bindung einer Fachdomäne außer `iam` allein der Nachweis für den freigegebenen `configurationDigest`,
> gilt für Audit, Logeintrag und Bericht dasselbe mit `CAPABILITY_MISSING`.

In c) kommt nach dem ersten Satz hinzu: „Dasselbe gilt für die Nachweise je `configurationDigest`; der Betreiber bringt
sie vor der Freigabe auf alle Instanzen.“

**SPEC-675 Nr. 5 a),** in der Liste der Angaben, die eine neue Fassung ändern darf: nach `confirmationMaxAge` auch
`configurationDigest`. Hinzu kommt:

> Auch die erneute Vorlage einer Bindung, die nicht `ACTIVE` ist, darf `configurationDigest` ändern.

**SPEC-675 Nr. 5 b),** nach dem Text zur Freigabe einer vorgelegten Fassung:

> Bei einer Fachdomäne außer `iam` verlangt die Freigabe den Nachweis nach SPEC-678 Nr. 2 für genau den vorgelegten
> `configurationDigest`. Weicht dieser vom zuletzt freigegebenen ab, auch von einem leeren, verlangt sie außerdem den
> bestandenen Fall `PTC-CT-08` für Umsetzung und Wert beider Stände. Fehlt eines, ist sie `CAPABILITY_MISSING`, und die
> geltende Fassung läuft weiter. Nach einer solchen Freigabe gilt `ABSENT` für jede Ressource der Bindung, die bei der
> Freigabe einen Eigentumsnachweis oder eine Operation in `APPLIED` oder `UNKNOWN` trägt oder für die ein gesendeter
> Schreibaufruf noch nicht beantwortet ist, wie nach einer Ablösung (Nr. 7 c)) als mehrdeutig, bis ein Lesen unter dem
> neuen Wert sie gezeigt hat, mit den dort genannten Ausnahmen. Ausgenommen ist auch eine Ressource, die allein wegen
> des unbeantworteten Aufrufs dazugehört, sobald er mit `REJECTED` oder `RETRYABLE` beantwortet ist.

**SPEC-675 Nr. 5 f),** in der Klammer zum Befund der lesenden Instanz: „`PORT_NOT_CONFIGURED`,
`CONNECTOR_VERSION_CHANGED` oder bei fehlendem Nachweis für den freigegebenen `configurationDigest`
`CAPABILITY_MISSING`“.

**SPEC-675 Nr. 7 a):** Zu dem, was abweichen darf, gehört auch `configurationDigest`; nötig ist die Ablösung dafür
nicht. In **b)** lautet der Satz zum Nachweis:

> Zur technischen Grundlage gehört der bestandene Fall `PTC-CT-08` für die freigegebene Umsetzung und den
> `configurationDigest` der Vorgängerin und die der Nachfolgerin, sonst `CAPABILITY_MISSING`.

**SPEC-677 Nr. 2 a) 4.,** Ergänzung:

> Hat die Instanz bei einer Fachdomäne außer `iam` für den freigegebenen `configurationDigest`, auch einen leeren,
> keinen Nachweis, ist das ein lokaler Befund mit `CAPABILITY_MISSING`: kein Aufruf, kein verbrauchter Versuch,
> `RETRYABLE`, nie `QUARANTINED`. Wartezeit, Audit und Meldung folgen der Regel für eine fehlende Umsetzung. Dasselbe
> gilt mit `CONNECTOR_CONFIGURATION_INVALID`, wenn der Connector die Konfiguration nicht verwenden kann (SPEC-678 Nr.
> 1); eine Situation und eine Sperre der Ressource entstehen daraus nicht. Schon gesendete Aufrufe des Versuchs folgen
> Nr. 3 und 4.

**SPEC-677 Nr. 3,** letzter Absatz: Der Aufrufkontext nennt nach Connector-Identität und -Version auch den
`configurationDigest`. Hinzu kommt:

> Ein anderer `configurationDigest` gilt wie eine gewechselte Umsetzung. `lateEffectBound` ist die Grenze, die für die
> Konfiguration des ursprünglichen Aufrufs nachgewiesen ist, auch wenn die aktuelle kürzer ist.

**SPEC-678 Nr. 1,** nach dem Satz zu den Gegenstellen:

> Nennt die Bindung einen `configurationDigest`, lädt der Connector je Session die Konfiguration unter diesem Wert,
> berechnet deren SHA-256, vergleicht vor dem Auswerten und verwendet allein diese Bytes. Fehlt sie, weicht der Wert ab
> oder liest der Connector einer anderen Fachdomäne als `iam` eine Konfiguration, ohne dass die Bindung einen Wert
> nennt, greift er nicht auf das Ziel zu; ebenso, wenn die Ablage der Konfiguration nicht erreichbar ist. `read` und
> `list` sind dann `UNREADABLE`, `apply` ist `RETRYABLE`, jeweils mit `CONNECTOR_CONFIGURATION_INVALID`. `RETRYABLE` mit
> diesem Code sagt zu, dass dieser Aufruf nichts an das Ziel gesendet hat. Bemerkt der Connector den Mangel erst nach
> einem gesendeten schreibenden Teilschritt, ist das Ergebnis `UNKNOWN`.

**SPEC-678 Nr. 2,** nach dem Satz zur Zuordnung der Nachweise:

> Bei einer Fachdomäne außer `iam` ist die Konfiguration die mit dem `configurationDigest` der Bindung; ein leerer Wert
> heißt, dass der Connector keine liest. Ein Nachweis gilt allein für den Wert, dem die Komposition ihn zuordnet. Für
> `iam` ist der Wert leer und sagt über die Konfiguration nichts: Es bleibt bei den Belegen nach SPEC-674 Nr. 4. Ein
> Nachweis gilt dort allein für Ziele, deren Zielkonfiguration (SPEC-453) er nach Zielprodukt, Produktversion und
> ausgewiesener Konfiguration umfasst, und einen eigenen Nachweis je Ziel verlangt das nicht. Die übrigen Sätze dieser
> Nummer gelten auch für `iam`, ausgenommen die nächsten vier. Zwei Bindungen derselben Umsetzung dürfen verschiedene
> Werte tragen. Der Nachweis führt je `configurationDigest` die maßgeblichen Angaben, darunter `retrySafety`,
> `lateEffectBound` und `readAfterWrite`. Die Bibliothek verwendet diese und nicht die des Deskriptors; ohne Angabe im
> Nachweis gilt `NONE` bzw. keine Grenze, und die Ressource bleibt nach einem unbekannten Ausgang gesperrt. Der
> Aufrufkontext hält die Angaben fest, die beim Senden galten.

**SPEC-120,** Bedeutung von `CONNECTOR_CONFIGURATION_INVALID`: Ergänzt wird „oder die Konfiguration des Connectors
fehlt, ist nicht erreichbar oder weicht vom freigegebenen `configurationDigest` ab (SPEC-678 Nr. 1)“.

**SPEC-682 Nr. 2,** `PTC-CT-08`: Statt „allein für das Paar einer Ablösung (SPEC-675 Nr. 7 b))“ steht „allein für das
Paar einer Ablösung (SPEC-675 Nr. 7 b)) und für zwei Konfigurationen derselben oder einer neuen Umsetzung (SPEC-675
Nr. 5 b))“, und statt „die frühere freigegebene Umsetzung“ steht „die frühere freigegebene Umsetzung mit ihrer
Konfiguration“.

## Fälle

| Fall | Kriterium | Inhalt |
|---|---|---|
| `PRV-CT-105` | e), f), i), j) | **Nachweise:** Zwei Bindungen einer Umsetzung mit verschiedenen Werten: jede Session trägt den ihren, Garantien je Wert. Wert mit falscher Form: `SCHEMA_VALIDATION_FAILED`. Wert ohne Nachweis und Paar ohne `PTC-CT-08`, auch von leer zu einem Wert: `CAPABILITY_MISSING`, die geltende Fassung läuft weiter und führt einen Entzug aus. **Neue Fassung mit anderem Wert:** Bis zur Freigabe laufen Entzug und Erweiterung mit dem alten, danach trägt jede Session den neuen; `bindingId`, `accessId` und Eigentum bleiben. Freigabe während eines gesendeten Aufrufs gelingt, der nächste Aufruf trägt den neuen Wert. `ABSENT` nach der Freigabe erfüllt keinen Entzug und legt nichts an, bis ein `FOUND` vorliegt; ebenso für eine Anlage, die bei der Freigabe gesendet und nicht beantwortet war. Antwortet das Ziel auf die bei der Freigabe offene Anlage mit `RETRYABLE`, legt der nächste Versuch das Objekt an. Nach der Freigabe legen ein neuer Bedarf und eine vorher nie gesendete Anlage ihr Objekt an. **Instanzen:** Zwei, eine ohne Nachweis für den neuen Wert: Übernimmt sie den Entzug zuerst, geht er nach `RETRYABLE`, und die andere führt ihn aus. Dasselbe, wenn der Connector einer Instanz `CONNECTOR_CONFIGURATION_INVALID` meldet, bei `read` und bei `apply`: `attempts` gleich, keine Sperre der Ressource. `findings` und Bericht der Instanz ohne Nachweis nennen `CAPABILITY_MISSING`. Der zweite Aufruf eines Versuchs meldet den Code, der erste endete `UNKNOWN`: Schreibsperre und Aufrufkontext bleiben. **Grenze:** Deskriptor 10 s, Nachweis 60 s: gesperrt bis 60 s nach Ende des Aufrufs, auch wenn inzwischen ein Wert mit 10 s freigegeben ist. **Wechsel:** Version des Connectors und Wert zugleich geändert: erneute Vorlage der gesperrten Bindung gelingt. Rückwechsel als neue Fassung. Restore mit Angabe auf den früheren Wert, alle Nachweise unverändert vorhanden; unter dem späteren entstand ein Objekt mit eigenen Merkmalen, das der frühere nicht findet: Ein Entzug wartet mit `CAPABILITY_MISSING`, keine Anlage, kein Bestandslauf, `findings` und Initialisierungsbericht nennen denselben Code; nach Freigabe des späteren wird er `VERIFIED`. Derselbe Lauf mit drei Werten: Nach Freigabe des mittleren wartet er weiter. Umkehrung belegt: Er läuft sofort, die Session trägt den früheren Wert; ebenso nach einem Rückwechsel vor der Sicherung. Geltender Wert erneut freigegeben: Er läuft. **`iam`:** Zwei Ziele derselben Art mit verschiedenen `settings`, der Nachweis einer Garantie umfasst allein die des ersten: Am zweiten zählt sie als `NONE`. Ein drittes mit anderem Host und Einstellungen, die der Nachweis umfasst: Die Garantie gilt ohne eigenen Nachweis |
| `PTC-CT-08` | f), i) | Zusätzlich für zwei Konfigurationen derselben Umsetzung mit anderer Schreibweise von Objekt- und Mitgliedsnamen: dieselbe stabile Zielkennung, dieselben Mitglieder und Feldwerte; soll ein früherer Wert nach einem Restore ohne neue Freigabe weiter gelten, auch umgekehrt |
| `PTC-CT-13` | d), i) | Konfiguration fehlt, ist nicht erreichbar, ist unter gleichem Wert verändert, auch allein durch Verschieben eines Zeichens vom Schlüssel in den Wert, oder die Bindung nennt keinen Wert, obwohl der Connector eine liest: `CONNECTOR_CONFIGURATION_INVALID`, kein Zielaufruf im Journal. Nennt die Konfiguration eine andere Adresse: Zugriff allein auf `endpoints`. Ablage fällt nach dem ersten von zwei schreibenden Zielaufrufen eines `apply` aus: nie `RETRYABLE`. Gegenprobe: Fachdomäne `iam` mit `settings` und ohne Wert: der Zugriff läuft |

Zu Teil A gehört allein der Lauf mit der anderen Adresse in `PTC-CT-13`.

## Rote Mutationen

| Mutation | Rot in |
|---|---|
| Der Connector nimmt die Zieladresse aus der Konfiguration | `PTC-CT-13` |
| Der Connector vergleicht den Namen, nicht den berechneten SHA-256 | `PTC-CT-13` |
| Der SHA-256 entsteht aus aneinandergehängten Schlüsseln und Werten statt aus den gelesenen Bytes | `PTC-CT-13` |
| Auch `iam` braucht einen Wert | `PTC-CT-13` |
| Nachweise werden allein nach `connectorVersion` gewählt | `PRV-CT-105` |
| Freigabe ohne `PTC-CT-08` für das Paar | `PRV-CT-105` |
| `ABSENT` zählt sofort nach der Freigabe | `PRV-CT-105` |
| `ABSENT` ist nach der Freigabe auch für eine nie angelegte Ressource mehrdeutig | `PRV-CT-105` |
| Eine bei der Freigabe unbeantwortete Anlage zählt als nie gesendet | `PRV-CT-105` |
| Eine abgewiesene Anlage bleibt mehrdeutig | `PRV-CT-105` |
| Der spätere Wert wird nach dem Restore nicht beachtet | `PRV-CT-105` |
| Nur der unmittelbar nächste Wert zählt | `PRV-CT-105` |
| Jede Freigabe beendet das Kennzeichen | `PRV-CT-105` |
| Nach einem Rückwechsel braucht der Wert einen Nachweis für sich selbst | `PRV-CT-105` |
| Eine Garantie von `iam` ohne bestandene Fälle zählt | `PRV-CT-105` |
| Der Nachweis eines Ziels von `iam` gilt für jede Zielkonfiguration | `PRV-CT-105` |
| Ein Nachweis von `iam` gilt allein für das Ziel, an dem er entstand | `PRV-CT-105` |
| Der Connector meldet `RETRYABLE` nach einem gesendeten Teilschritt | `PTC-CT-13` |
| `findings` übergeht den fehlenden Nachweis | `PRV-CT-105` |
| Fehlender Nachweis einer Instanz führt nach `QUARANTINED` | `PRV-CT-105` |
| Nicht verwendbare Konfiguration beim Lesen gilt als mehrdeutige Ressource | `PRV-CT-105` |
| Die Grenze stammt aus dem Deskriptor | `PRV-CT-105` |
| Die Grenze der neuen Konfiguration gilt für den alten Aufruf | `PRV-CT-105` |
| Die Vorlage der neuen Fassung sperrt die geltende | `PRV-CT-105` |
| Die erneute Vorlage einer gesperrten Bindung weist einen anderen Wert ab | `PRV-CT-105` |
| Der neue Wert liest Mitglieder in anderer Schreibweise | `PTC-CT-08` |

## Sicht

`ARC-223`: Statt „Connectoren einer Fachdomäne hängen allein davon ab“ steht „Connectoren einer Fachdomäne hängen vom
Framework allein davon ab und daneben höchstens von der Client-Bibliothek ihres Ziels und einem Vertragsmodul ihrer
Fachdomäne“. Mit Teil B hält jede Zielbindung neben der freigegebenen Umsetzung auch den Prüfwert ihrer Konfiguration.

## Gesucht nach

`allein von`, `allein davon`, `connectorVersion`, `Konfiguration`, `lateEffectBound`, `retrySafety`, `PTC-CT-08`,
`keine Session`, `UNREADABLE`, `ABSENT`, `CAPABILITY_MISSING`, `PORT_NOT_CONFIGURED`,
`CONNECTOR_CONFIGURATION_INVALID`, `Instanz`, `bindingFindings`, `Konfigurationsbelege`. Gelesen: `SPEC-110`,
`SPEC-120`, `SPEC-357` Nr. 2 und 3, `SPEC-428` Nr. 1, `SPEC-453`, `SPEC-674` bis `SPEC-678`, `SPEC-682`, `ARC-223` und
die Entwürfe der oben genannten ADRs.

## Trigger für Re-Evaluierung

- Eine Fachdomäne meldet, dass sie Konfigurationen häufiger ändern muss, als sie Nachweise für das Paar erbringen kann.
- Ein Connector verwendet nachweislich eine andere Konfiguration als die freigegebene, obwohl er `PTC-CT-13` besteht.

Ort für beide: Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Geschichte

- 2026-12-23: Vorgelegt als `Proposed`. Der Inhalt stand zuvor als Punkt 4 in
  [ADR-0174](0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md) und ist dort entfernt. Der Wechsel der
  Konfiguration läuft seither über eine neue Fassung statt über eine Ablösung.
- 2026-12-23: Befunde F-1 bis F-7 des Reviews eingearbeitet, weiter `Proposed`.
- 2026-12-23: Befunde F-8 bis F-14 eingearbeitet, weiter `Proposed`: Die Bibliothek prüft nach einem Restore selbst,
  statt den Betreiber einen Nachweis entfernen zu lassen.
- 2026-12-23: `Accepted` durch den Operator, beide Teile.

---

**Accepted-ADRs werden nicht überschrieben.** Spätere Schärfungen entstehen als neue ADR mit explizitem Verweis.
