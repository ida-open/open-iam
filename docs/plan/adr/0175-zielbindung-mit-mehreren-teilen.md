# ADR-0175: Zielbindung mit mehreren Teilen und neue Fassung ohne Unterbrechung

**Status:** Accepted

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c), e), h), i), j),
[LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) a), b),
[LH-QA-01](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik),
[ADR-0120](0120-provisionierung-als-optionale-blf-bibliothek.md) (ergänzt),
[ADR-0169](0169-abloesung-und-stilllegung-einer-zielbindung.md),
[ADR-0170](0170-zugangsdaten-einer-zielbindung-durch-den-betreiber.md),
[ADR-0172](0172-erweiterungen-je-zielbindung-zurueckhalten.md)

**Supersedes:** [ADR-0154](0154-connector-identitaet-und-version-in-der-zielbindung.md) allein in Nr. 3, Satz „Eine
Änderung von Ziel oder Bereich braucht eine neue Bindung und ihre reguläre Abgrenzungsprüfung“, und dort allein für den
Bereich: Er darf sich in einer neuen Fassung derselben Bindung ändern. Die Abgrenzungsprüfung bleibt, der Rest auch.

**Schärft:** [SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 1, 3,
5, 6 und 7, [SPEC-676](../../../spec/specification.md#spec-676--sollzustand-konflikte-und-schutzmaßnahmen) Nr. 1,
[SPEC-677](../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre) Nr. 2,
[SPEC-678](../../../spec/specification.md#spec-678--connector-vertrag-der-bibliothek) Nr. 1,
[SPEC-679](../../../spec/specification.md#spec-679--bestand-abweichungen-audit-und-datensätze-der-bibliothek),
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek),
[ARC-222](../../../spec/architecture.md#arc-222), [ARC-223](../../../spec/architecture.md#arc-223)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Eine Zielbindung kennt als Verwaltungsumfang genau einen `container`. Eine externe Fachdomäne möchte mehrere Bereiche
eines Ziels mit einer Bindung verwalten, etwa mehrere Namespaces eines Clusters oder mehrere Ports eines Netzes. Die
Anforderung ist allgemein; Zahlen zu Umfang und Häufigkeit der Änderungen gibt es nicht.

**Reicht je Teil eine eigene Bindung?** Nur zum Teil. Liegt jede Ressource in genau einem Teil, geht es heute schon: Ein
Quellobjekt darf Ressourcen in mehreren Bindungen verlangen, und mehrere Bindungen dürfen dieselbe Referenz auf
Zugangsdaten nennen. Bei n Teilen kostet das n Vorlagen, n Freigaben, n Zuordnungen des Betreibers und bei jeder Störung
der Umgebung n Sperren. **Gar nicht** geht es, wenn eine Ressource mehrere Teile betrifft, etwa eine Regel an einer
Gruppe von Ports oder ein Filter an mehreren Schnittstellen: Sie gehört zu genau einer Bindung, und deren Umfang deckt
nur einen Teil davon.

**Technik oder Zusage?** Technik.
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c) verlangt eindeutig
abgegrenzte Verwaltungsbereiche und i) freigegebene Grenzen; keine Stelle verlangt, dass ein Bereich zusammenhängt. i)
weist nicht sicher bestimmbare Änderungen ab, h) lässt eine unvollständige Bestandsaufnahme nichts über Abwesenheit
sagen. Das Lastenheft braucht keine Änderung.

**Eine zweite Lücke** zeigt sich beim Ändern des Umfangs. Die erneute Vorlage einer Bindung setzt sie auf `PROPOSED`,
und bis zur Freigabe schreibt sie nicht, auch keine Entzüge. Das gilt heute schon, wenn die Fachdomäne nur
`confirmationMaxAge` ändert: Eine Verwaltungsmaßnahme hält den Entzug an, bis eine zweite Person Zeit hat.

## Entscheidung

Wir wählen **eine abschließende Liste von Teilen im Umfang der Bindung, den Abgleich jeder Ressource mit ihren
tatsächlich betroffenen Teilen und eine neue Fassung derselben Bindung, neben der die freigegebene bis zur Freigabe
weiterläuft**.

1. **Teil.** Ein Teil hat eine Art und einen Namen, den das Ziel vergibt. Er ist kein Muster. Er muss kein Teilbaum
   sein. Das ganze Ziel ist ein eigener, ausdrücklich genannter Fall.
2. **Wer weist die Abgrenzung nach?** Wie bisher der Betreiber in der geprüften Zuordnung der Komposition. Damit er
   nicht jeden Namen eintragen muss, darf er eine Aussage je Art treffen: Zwei verschiedene Namen dieser Art bezeichnen
   immer getrennte Bereiche, und jeder Bereich der Art X liegt in einem der Art Y. Die Aussage nennt auch die Form, in
   der das Ziel Namen dieser Art eindeutig schreibt; ohne die Form zählt sie nicht, denn `Prod` und `prod` können
   derselbe Bereich sein. Fehlt eine Aussage, gilt der Bereich als nicht sicher abgegrenzt.
3. **Überschneidung.** Zwei Bindungen überschneiden sich, sobald ein Teil der einen gleich einem Teil der anderen ist,
   ihn enthält oder in ihm liegt. Verglichen wird gegen alle Bindungen der Installation, auch die von `iam`. Nicht
   bestimmbar bleibt gesperrt.
4. **Woher kennt die Bibliothek die Teile einer Ressource?** Aus beidem: dem Sollzustand und dem gelesenen Istzustand.
   Die Klasse nennt ein Feld, dessen Wert die betroffenen Teile sind. Der Connector liest es wie jedes andere Feld; eine
   neue Ergebnisform entsteht nicht. Geschrieben wird nur, wenn jeder Teil aus Soll und Ist zur Bindung gehört. Beim
   Wechsel zählen so alte und neue Teile. Ändert ein Schreibaufruf die betroffenen Teile, ohne sie selbst zu schreiben,
   etwa beim Anlegen einer Regel an einer Gruppe, kennt die Bibliothek das Ergebnis nicht. Dann bestimmt es der
   Connector vor dem Aufruf aus dem Ziel und weist einen fremden oder nicht bestimmbaren Teil ab.
5. **Fremder Teil.** Gehört im Ziel inzwischen ein fremder Teil zur Ressource, schreibt die Bibliothek nicht, auch
   keinen Entzug, denn er träfe den fremden Bereich mit. Der Entzug bleibt unerledigt und wird als Sicherheitsproblem
   gemeldet.
6. **Bestandsaufnahme.** Sie ist vollständig, wenn jeder Teil vollständig gelesen ist. Ein nicht lesbarer Teil macht den
   ganzen Lauf unvollständig.
7. **Obergrenze.** Konfigurierbar, Vorgabe 1000.
8. **Neue Fassung.** Wer eine `ACTIVE`-Bindung erneut vorlegt, ändert sie nicht. Die Vorlage steht daneben. Bis zur
   Freigabe durch eine zweite Person gilt die bisherige Fassung ganz, mit Entzügen. Die Freigabe tauscht sie in einer
   Transaktion aus. Kennung, Zugangsdaten, Eigentum, Aufträge und Sperren bleiben. Beide Stände kommen aus einem Zähler.
   Wird die geltende gesperrt oder stillgelegt, entfällt die Vorlage, damit nie zwei Vorlagen bestehen. Was eine Fassung
   ändern darf, ist eine geschlossene Liste. Sie kann wachsen; jede weitere Angabe bringt ihre eigene Prüfung bei der
   Freigabe mit.
9. **Teil hinzufügen:** ab der Freigabe schreibbar.
10. **Teil entfernen:** Die Fachdomäne nimmt zuerst ihre Bedarfe darin zurück; die bisherige Fassung führt die Entzüge
    aus. Die Freigabe gelingt erst, wenn in dem Teil kein Bedarf, kein offener Auftrag, keine Sperre und kein
    unbekannter Ausgang mehr besteht. Einen eigenen Zustand „läuft aus“ braucht es nicht: Den Bedarf steuert die
    Fachdomäne selbst, und die Freigabe prüft.
11. **Bestand behalten:** Die Fachdomäne nennt den Teil in der Vorlage ausdrücklich als zu belassen. Dann hindern
    Ressourcen ohne Bedarf, deren Entfernung noch aussteht, die Freigabe nicht. Sie bleiben im Ziel stehen, und die
    Bibliothek verwaltet sie nicht mehr. Ein offener Entzug, der schon ein Auftrag ist, hindert weiterhin.
12. **`iam`** ändert sich nicht: ein Teil aus `settings.container` oder das ganze Ziel. Zwei Ziele von `iam`, die bisher
    getrennt waren, bleiben es ohne neue Aussage. Vorlage, Form der Namen, Obergrenze, neue Fassung und die Prüfung der
    Teile vor dem Schreiben gelten für `iam` nicht.

**Neue Fassung oder Ablösung?** Die Ablösung nach ADR-0169 hielte Entzüge ebenso wenig an. Für die Teile passt sie
schlechter: Jede Änderung bräuchte eine neue Kennung und deshalb eine neue Zuordnung der Zugangsdaten durch den
Betreiber, sonst scheitert die Freigabe. Jede Ressource gälte bis zum erneuten Lesen als mehrdeutig. Bedarfe wären über
eine wachsende Kette von Vorgängerinnen zu übersetzen. Für einen Wechsel von Klassen, Zielart oder Umsetzung ist das
begründet, für einen weiteren Namespace nicht. ADR-0169 hat die erneute Vorlage verworfen, weil sie den freigegebenen
Stand überschreibt; genau das tut die Fassung nicht.

**Ändert die Prüfung des Connectors den Port?** Nein. `TargetSession` trägt mit der Bindung schon `scope.parts` und die
Klassen samt `partField`, `REJECTED` trägt einen `ErrorCode`, und beide Codes gibt es. Es kommen weder Methode noch
Ergebnisform noch Angabe im Deskriptor hinzu. Neu in `blf-provisioning-api` sind allein die unten genannten Datentypen.

**Und ein Connector, der die Teile vorher nicht bestimmen kann?** Er besteht `PTC-CT-14` nicht. `CREATE` gilt damit als
nicht nachgewiesen und ist `CAPABILITY_MISSING`, bevor er gerufen wird. Jede andere Operation weist er mit
`WRITE_LOCKED` ab, wenn sie die Teile ändert. Er kann Bestehendes also beobachten und sonst ändern, auch entziehen, aber
nichts anlegen oder umhängen. Mit `written = true` stellt sich die Frage nicht: Die Teile stehen im Aufruf.

**Geprüfte Abläufe** — gesucht nach Schreiben in fremdem Bereich, verlorenem Entzug und falscher Abwesenheit:

| Ablauf | Ergebnis | Fall |
|---|---|---|
| Zwei Bindungen verschiedener Mandanten nennen je 3 Teile, einen gemeinsam | `BINDING_OVERLAP`, ohne den Teil zu nennen | `PRV-CT-106` |
| Teil „Gerät“ gegen Teil „Schnittstelle“ ohne Aussage des Betreibers | `BINDING_OVERLAP` | `PRV-CT-106` |
| Ressource an Gruppe, im Ziel kommt ein fremder Port hinzu, danach Entzug | kein Aufruf, Entzug unerledigt und gemeldet | `PRV-CT-107` |
| Der fremde Port kommt zwischen Lesen und Schreiben hinzu | Restfenster, siehe Konsequenzen | — |
| Regel soll an eine Gruppe, die im Ziel auch einen fremden Port enthält | Connector weist vor dem Aufruf ab, nichts entsteht | `PRV-CT-107`, `PTC-CT-14` |
| Zwei Mandanten nennen `Prod` und `prod`, das Ziel unterscheidet sie nicht | abweichende Form abgewiesen; ohne Form `BINDING_OVERLAP` | `PRV-CT-106` |
| Ressource wechselt von Teil A nach Teil B, B gehört nicht zur Bindung | Bedarf abgewiesen, fachliche Änderung zurückgerollt | `PRV-CT-107` |
| Connector liefert das Feld der Teile nicht | mehrdeutig, kein Schreiben | `PRV-CT-107` |
| Gleicher Objektname in zwei Teilen | zwei Ressourcen, der Schlüssel enthält den Teil | `PTC-CT-14` |
| Ein Teil ist nicht lesbar | Lauf unvollständig, nichts gilt als abwesend | `PRV-CT-108`, `PTC-CT-14` |
| Neue Fassung vorgelegt, Entzug entsteht | läuft sofort unter der bisherigen Fassung | `PRV-CT-109` |
| Bindung wird gesperrt, während eine neue Fassung vorliegt | Vorlage entfällt, ihre Freigabe ist `OBJECT_VERSION_CONFLICT` | `PRV-CT-109` |
| Neue Fassung und Nachfolgerin derselben Bindung liegen vor | halten einander nicht auf; nach einer Freigabe scheitert die andere am Stand | `PRV-CT-109` |
| Freigabe, während ein mehrteiliger Auftrag schreibt | nächster Aufruf beginnt nicht; der Auftrag liest neu und setzt fort | `PRV-CT-109` |
| Teil entfällt, ein Entzug darin ist in Quarantäne | `BINDING_IN_USE`, die bisherige Fassung läuft weiter | `PRV-CT-110` |
| Teil entfällt, Bestand soll bleiben | ausdrücklich genannt, stehen gelassen, auditiert | `PRV-CT-110` |
| Teil kommt später zurück | der stehen gelassene Bestand gilt nicht als eigen, außer das Ziel trägt eigene Merkmale | `PRV-CT-110` |
| Restore auf den Stand vor einer Freigabe | die frühere Liste gilt; Erweiterungen warten auf die Freigabe der Restore-Sperre | `PRV-CT-111` |

**Durchdacht:**

- **Kosten der Überschneidungsprüfung:** Die Teile stehen einzeln und indiziert je Ziel. Eine Freigabe schlägt je Teil
  diesen und die Teile nach, die ihn enthalten oder in ihm liegen. Bei 1000 Teilen und drei Stufen sind das wenige
  tausend Zugriffe über einen Index statt eines Vergleichs jedes Teils mit jedem. Nach oben entscheidet je Paar von
  Arten, nicht je Paar von Namen, ob der Betreiber eine Aussage hat. Das ist gerechnet, nicht gemessen.
- **Vorgabe 1000:** Sie entspricht der größten Seite, mit der die Spezifikation sonst Listen liest (`SPEC-288`), und
  begrenzt die Bindung in jeder Session auf wenige hundert Kilobyte bei Namen bis 253 Zeichen. Wer mehr braucht, erhöht
  sie. Eine Senkung wirkt nur auf neue Vorlagen.
- **Zugangsdaten:** Die Zuordnung gilt je Bindung und bleibt. Sieht das Konto einen neuen Teil nicht, ist das nicht
  lesbar, nicht abwesend. Der Betreiber muss das Recht dort vorher geben.
- **Zurückhalten:** Eine gesetzte Sperre bleibt über die neue Fassung bestehen. Die Bestätigung der Umgebung löscht jede
  Freigabe schon heute; sie galt nicht für den neuen Teil.
- **Audit:** nennt Bindung und `version`, keine Teile. Namen von Teilen können Kunden oder Standorte verraten. Was unter
  einer Version freigegeben war, bleibt als unveränderlicher Datensatz lesbar.

## Fragen an den Operator

Eine: Nimmt er in Kauf, dass die bisherige Regel „anderer Bereich, neue Bindung“ aus ADR-0154 für den Bereich entfällt?
Empfehlung: ja. Vier-Augen-Freigabe und Prüfung auf Überschneidung bleiben gleich streng.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Je Teil eine Bindung (heute) | Nichts zu bauen; ein Ausfall trifft nur einen Teil | Ressourcen über mehrere Teile sind nicht verwaltbar; n Freigaben, Zuordnungen und Sperren |
| B — Liste von Teilen, jede Änderung ist eine Ablösung | Ein vorhandener Weg | Je Änderung neue Kennung und ein Schritt des Betreibers; alle Ressourcen neu zu lesen; `BINDING_IN_USE`, solange irgendein Auftrag der Bindung läuft |
| C — Muster für Teile, etwa alle Namen mit einem Anfang | Neue Teile ohne Freigabe | Der Umfang ist nicht abschließend; ein fremder Bereich mit passendem Namen gälte als eigener; Überschneidung ist kaum bestimmbar |
| D — Liste nur als Angabe der Fachdomäne, ohne Vergleich mit dem Ziel | Kein Feld je Klasse | Ändert sich die Gruppe im Ziel, schreibt die Bibliothek in fremden Bereich; [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i) verlangt die Abweisung |
| E — Der Connector meldet Teile in einem neuen Feld von `ReadResult` | Unabhängig von der Klasse | Neue Ergebnisform; [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) setzt für die Einordnung keine voraus; ein deklariertes Feld leistet dasselbe |
| F — Entfallender Teil in eigenem Zustand „läuft aus“ | Die Bibliothek verhindert neue Bedarfe darin | Dritter Zustand mit eigenen Übergängen je Teil; die Prüfung bei der Freigabe leistet dasselbe |
| **G — Liste, Abgleich mit Soll und Ist, neue Fassung neben der alten (gewählt)** | Deckt Ressourcen über mehrere Teile; Entzüge laufen durch; keine neue Kennung | Eine vorgelegte Fassung neben der geltenden; ein Feld je Klasse |

## Konsequenzen

- Positiv: Auch die Änderung von `confirmationMaxAge` hält keine Entzüge mehr an.
- Negativ, akzeptiert: Zwischen Lesen und Schreiben kann im Ziel ein fremder Teil hinzukommen. Ein Ziel mit
  Versionsstand, der die Zuordnung der Teile einschließt, verhindert das; sonst bleibt das Fenster. Das Lesen danach
  zeigt den fremden Teil und meldet ihn.
- Negativ, akzeptiert: Ein nicht lesbarer Teil entwertet die Bestandsaufnahme der ganzen Bindung. Einzelne Ressourcen
  anderer Teile liest der Abgleich weiter.
- Negativ, akzeptiert: Misslingt ein Entzug dauerhaft, bleibt der Teil in der Bindung und damit belegt.
- Negativ, akzeptiert: Bei `onLastDemand = DISABLE` deaktiviert der letzte entfallende Bedarf sofort. Wer dort Bestand
  behalten will, ändert vorher die Klasse durch eine Ablösung.
- Grenze: Nennt eine Klasse kein Feld der Teile, prüft die Bibliothek die Teile ihrer Ressourcen nicht. Das ist nur bei
  einer Bindung mit genau einem Teil erlaubt. Kann eine Ressource darüber hinausreichen, muss die Fachdomäne das Feld
  auch dort nennen; das sagt die Dokumentation der Bibliothek.
- Grenze: Eine Bindung, deren Klassen kein `partField` nennen, bekommt einen zweiten Teil erst nach einer Ablösung, denn
  eine neue Fassung ändert keine Klasse.
- Negativ, akzeptiert: Kennt der Betreiber die eindeutige Form der Namen eines Ziels nicht, muss er Teile paarweise als
  getrennt nennen; bis dahin bleiben sie gesperrt.
- **Zeitpunkt:** `BindingScope`, `ScopePart` und `partField` sind öffentliche Typen von `blf-provisioning-api`. Sie
  gehören mit Form, Obergrenze, Überschneidung und Prüfung vor dem Schreiben in den ersten Signaturstand. Das Entfernen
  und Belassen eines Teils setzt die Regeln zu „offen“ aus ADR-0169 voraus und entsteht mit ihnen; bis dahin ist eine
  Vorlage, der ein bisheriger Teil fehlt, `SCHEMA_VALIDATION_FAILED`.

## Fitness Function

| Aussage | Prüfung |
|---|---|
| Kein Schreiben außerhalb der Teile, keine Überschneidung, keine Unterbrechung durch eine Vorlage | `PRV-CT-106` bis `PRV-CT-111` in `make test` |
| Connector nennt Teile vollständig und Schlüssel eindeutig | `PTC-CT-14` je Connector |
| Form der öffentlichen Typen | `make port-signaturen-check` |

## Entwurf der Spezifikation

Mit der Annahme in die Spezifikation übernommen; maßgeblich ist seitdem ihr Text. Stellen, die der Entwurf nicht nennt,
sind dabei nachgezogen: `SPEC-202` Nr. 6 (Aussagen zur Abgrenzung als Aufgabe des Betreibers), `SPEC-674` Nr. 4 a),
`SPEC-681` (Auslöser der Codes), `PRV-CT-77`, die Bedrohung `THR-207` und die Zuordnung zu
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung).

**Grenzwert,** neue Zeile (nächste freie Nummer, derzeit `SPEC-1001`): `BINDING_MAX_PARTS`, 1000 (ganze Zahl, mindestens
1), konfigurierbar je Installation: „Höchstzahl der Teile im Umfang einer Zielbindung (SPEC-675 Nr. 3); eine Vorlage mit
mehr ist `SCHEMA_VALIDATION_FAILED`. Eine Senkung ändert freigegebene Bindungen nicht.“

**SPEC-675 Nr. 1,** `ResourceClass` erhält `partField: PartField?`, dazu der Typ und der Absatz:

```text
PartField { field: Text, kind: Text, written: Boolean }
```

> `partField` nennt das Feld, dessen Werte die Namen der Teile sind (Nr. 3), die eine Ressource betrifft, alle von der
> Art `kind`. Das Feld ist ein Text oder eine Liste von Texten und nicht `secret`. Mit `written = false` beobachtet die
> Bibliothek es allein: Es steht in keiner `WriteOperation`, ist keine Abweichung und zählt nicht zur Verifikation. Ein
> Sollzustand mit Anwesenheit nennt mindestens einen Teil. Ist der Name eines Objekts nur innerhalb eines Teils
> eindeutig, gehört das Feld zu `keyFields`. Ein Verstoß ist `SCHEMA_VALIDATION_FAILED`.

**SPEC-675 Nr. 3,** `TargetBinding` erhält nach `replaces` das Feld `leftParts: List<ScopePart>`; statt `BindingScope`:

```text
BindingScope { parts: List<ScopePart>, classes: List<Text> }
ScopePart { kind: Text, name: Text? }
```

> `parts` ist die abschließende Liste der Teile. Sie ist nicht leer, führt keinen Teil doppelt und keinen, der nach a)
> in einem anderen derselben Liste liegt, und steht aufsteigend nach `kind`, dann `name`, verglichen nach UTF-8-Bytes;
> die Bibliothek legt sie in dieser Ordnung ab. `name` ist der Name im Ziel in dessen kanonischer Schreibweise, nicht
> leer und wörtlich gemeint: Kein Zeichen steht für andere, und ein Ausdruck ist nicht vorgesehen. Die Art `target`
> steht für das ganze Ziel, trägt als einzige keinen Namen und steht allein. Bei mehr als einem Teil nennt jede Klasse
> ein `partField`. Ein Verstoß ist `SCHEMA_VALIDATION_FAILED`. Für `iam` ist es ein Teil der Art `container` mit dem
> Wert aus SPEC-674 Nr. 4 a) oder die Art `target`.

In a) ersetzt der folgende Text die Sätze zu `container` („`container` der Teilbaum im Ziel …“, „ohne nachgewiesenen
Teilbaum …“ und „Ein gleicher Container oder ein Teilbaum …“); an den übrigen Stellen in a) steht „Teile“ statt
„Container“ und „Teilbäume“:

> Ein Teil ist ein im Ziel benannter Bereich, etwa Realm, Organisationseinheit, Projekt oder Anschluss. Zwei Bindungen
> am selben Ziel überschneiden sich, wenn ein Teil der einen gleich einem Teil der anderen ist, ihn enthält oder in ihm
> liegt; jeder Teil wird gegen jeden geprüft. Gleich sind Teile mit gleicher Art und gleichem Namen und solche, die die
> Zuordnung der Komposition als Aliasse führt. Getrennt sind zwei Teile allein nach einer Aussage dieser Zuordnung: für
> das Paar oder für die Art, dass verschiedene Namen immer getrennte Bereiche bezeichnen. Eine Aussage je Art nennt auch
> die Form, in der das Ziel Namen dieser Art eindeutig schreibt, etwa allein Kleinbuchstaben. Eine Vorlage mit einem
> Namen in anderer Form ist `SCHEMA_VALIDATION_FAILED`. Kann der Betreiber die Form nicht nennen, ist die Aussage
> unzulässig, und es gelten allein Aussagen für das Paar. Widersprechen sich Aussagen, oder führt eine zwei Namen als
> Aliasse, gilt Überschneidung. Eine Aussage je Art ohne Form bleibt ohne Wirkung, und eine mit Form gilt allein
> zwischen zwei Namen dieser Form. Dass ein Teil in einem anderen liegt, sagt sie ebenso für das Paar oder für zwei
> Arten. Ohne Aussage ist das Verhältnis nicht bestimmbar. Für zwei Bindungen der Fachdomäne `iam` bleibt es bei der
> Prüfung nach SPEC-674 Nr. 4 a); zwei Ziele, die bisher getrennt waren, bleiben es ohne neue Aussage. Der Befund
> `BINDING_OVERLAP` nennt keine Teile und keine fremde Bindung. Zwei Freigaben am selben Ziel laufen nacheinander.

**SPEC-675 Nr. 5 a):** Der erste Satz gilt für eine neue Bindung und für eine, die nicht `ACTIVE` ist. Danach:

> **Neue Fassung:** Die Vorlage einer `ACTIVE`-Bindung ändert sie nicht. Sie steht als vorgelegte Fassung daneben, mit
> `state = PROPOSED` und eigener `version`; die geltende behält ihre. Bis zur Freigabe gilt allein die geltende, für
> jeden Auftrag. Je Bindung gibt es höchstens eine; eine weitere Vorlage ersetzt sie, eine mit dem Inhalt der geltenden
> verwirft sie. `binding.version` einer Vorlage nennt den Stand der vorgelegten Fassung, ohne eine solche den der
> geltenden, `expectedVersion` von `approveBinding` der der vorgelegten, von `blockBinding` und `retireBinding` der der
> geltenden. Ändern darf sie allein die Angaben dieser Liste: `scope.parts` mit `leftParts`, `confirmationMaxAge`,
> `connectorId` und `connectorVersion`; eine andere geänderte Angabe ist `SCHEMA_VALIDATION_FAILED`. Bei der Prüfung auf
> Überschneidung zählt sie wie jede vorgelegte Bindung, nicht gegen die geltende derselben Bindung und nicht gegen deren
> vorgelegte Nachfolgerin (Nr. 7). Alle Stände einer Bindung kommen aus einem Zähler: Jede Vorlage und jede Änderung der
> geltenden Fassung erhält die nächste nie vergebene `version`. Verlässt die geltende Fassung `ACTIVE`, entfällt die
> vorgelegte in derselben Transaktion, auditiert; eine Freigabe ihres Stands ist danach `OBJECT_VERSION_CONFLICT`.
> `replaces.version` nennt den Stand der geltenden.

Die Aufzählung der unveränderten Angaben bei einer Versionsneuvorlage nennt „`target`, `scope.classes`, `classes` und
`coordinationRef`“ statt „`target`, `scope`, …“. „Andere Ziele oder Bereiche“ wird „Andere Ziele“. Die Lesesicht
`BindingView` erhält `proposed: TargetBinding?`.

**SPEC-675 Nr. 5 b),** am Ende:

> Die Freigabe einer vorgelegten Fassung ersetzt die geltende in einer Transaktion. `bindingId`, Zuordnung des
> Betreibers, Ressourcen, Eigentum, Aufträge und Sperren bleiben. Ein laufender Bestandslauf endet `INCOMPLETE`. Ein
> laufender Auftrag beginnt mit der bisherigen Session keinen weiteren Aufruf; er geht ohne Versuchsverbrauch nach
> `RETRYABLE` und beginnt mit dem Vorab-Abgleich neu, ein unbekannter Ausgang folgt SPEC-677 Nr. 3.
>
> **Entfallender Teil:** Eine Ressource berührt die Teile ihres aktuellen und jedes noch nicht verifizierten früheren
> Sollzustands, ihres zuletzt gelesenen Istzustands und jedes Aufrufs mit unbekanntem Ausgang; sind sie nicht bekannt,
> berührt sie jeden. Die Freigabe ist `BINDING_IN_USE`, auditiert und ohne Wirkung, wenn eine Ressource mit lebendem
> Bedarf oder eine offene (Nr. 7) einen Teil berührt, den die neue Fassung nicht mehr abdeckt. Die geltende läuft
> weiter. `leftParts` nennt entfallende Teile, deren Bestand im Ziel stehen bleiben soll; ein anderer ist
> `SCHEMA_VALIDATION_FAILED`. Für eine Ressource, die allein genannte und verbleibende Teile berührt, zählt die
> ausstehende Behandlung nach `REMOVE` (Nr. 2 b)) dann nicht als offen. Mit der Freigabe enden der lokale Eigentumsbeleg
> jeder Ressource, die einen entfallenen Teil berührt, ihr Stand je Inhalt (SPEC-677 Nr. 7) und ihre `RemovalRelease`;
> die Bibliothek ändert sie nicht mehr. Kommt der Teil zurück, gilt Nr. 4 a) ohne den früheren Beleg. `leftParts` gilt
> allein für den Wechsel, mit dem die Teile entfallen; eine folgende Vorlage beginnt mit einer leeren Liste.
> Dieser Absatz gilt ebenso für die erneute Vorlage einer Bindung, die nicht `ACTIVE` ist; verglichen wird mit den
> Teilen, die zuletzt freigegeben waren.

**SPEC-675 Nr. 6,** nach dem Absatz zur Abwesenheit:

> **Teile der Ressource:** Nennt die Klasse ein `partField`, gehören zur Verwaltung allein Ressourcen, bei denen die
> Bindung jeden Teil des gelesenen Istzustands und des Sollzustands abdeckt, als gleichen Teil, als Teil in einem der
> Bindung oder mit der Art `target`. Ein Teil, der nach Nr. 3 a) getrennt ist oder über die Bindung hinausreicht, ist
> eine eindeutig überschrittene Verwaltungsgrenze (Rang 2). Fehlt das Feld in `FOUND` oder ist das Verhältnis nicht
> bestimmbar, gilt Rang 1; Rang 1 geht vor. Eine gelesene leere Liste betrifft keinen Teil.

**SPEC-675 Nr. 7 a):** „`container`“ wird „`scope.parts`“. In b) (1) gehört `partField` zu den Angaben einer
unveränderten Klasse; ein hinzukommendes ändert sie nicht. In d) gilt der erste Satz auch für die Freigabe einer neuen
Fassung:

> Dasselbe gilt für die Freigabe einer neuen Fassung (Nr. 5 b)): Eine solche Operation wartet auf sie und wird danach
> gegen deren Teile geprüft.


**SPEC-676 Nr. 1,** nach dem Absatz zu `removed`:

> Nennt der Sollzustand eines Bedarfs einen Teil, den die geltende Fassung der Bindung nicht abdeckt, scheitert die
> Transaktion mit `FIELD_NOT_MANAGED`.

**SPEC-677 Nr. 2 e),** nach dem Satz zu den Codes der Situationen:

> Die Teile nach SPEC-675 Nr. 6 prüft die Bibliothek vor jedem Schreibaufruf, auch vor einem Entzug und einem `DELETE`.
> Weist sie deshalb einen einschränkenden Auftrag ab, meldet sie ihn als `PROTECTIVE_MEASURE_BLOCKED`, auch ohne
> Schutzmaßnahme; der Entzug bleibt geschuldet. Weist der Connector einen Aufruf wegen der Teile ab (SPEC-678 Nr. 1),
> gelten derselbe Code, `QUARANTINED` und dieselbe Meldung.

**SPEC-678 Nr. 1,** nach dem Satz zum fehlenden Leserecht:

> `session.binding.scope.parts` begrenzt jeden Aufruf. `list` ist über alle Seiten erst `complete`, wenn jeder Teil
> vollständig gelesen ist; ein nicht lesbarer Teil ist `UNREADABLE`, ein im Ziel nachweislich nicht vorhandener ist
> leer. Das Feld nach `partField` enthält jeden betroffenen Teil, auch einen außerhalb der Bindung, in kanonischer
> Schreibweise. Kann der Connector sie nicht vollständig bestimmen, ist das Ergebnis `UNREADABLE`. Ändert eine
> Operation, welche Teile eine Ressource betrifft, bestimmt der Connector vor dem Aufruf aus dem Ziel, was sie danach
> betrifft; das gilt für jede Anlage und bei `written = false` für jedes Feld, von dem die Teile abhängen. Liegt ein
> Teil außerhalb von `session.binding.scope.parts`, ist das Ergebnis `REJECTED` mit `FIELD_NOT_MANAGED`, ist er nicht
> bestimmbar, `REJECTED` mit `WRITE_LOCKED`, jeweils ohne Schreibaufruf. Bei `written = true` stehen die Teile in der
> Operation; dafür ist kein Lesen nötig. Einen Teil, der keinem Teil der Bindung gleicht, wertet er allein dann als
> innerhalb liegend, wenn das Ziel das zeigt, und allein dann als außerhalb liegend, wenn es das Gegenteil zeigt; sonst
> ist er nicht bestimmbar. `CREATE` gilt ohne bestandenen Fall `PTC-CT-14` als nicht nachgewiesen (Nr. 2); jede andere
> Operation weist der Connector nur dann mit `WRITE_LOCKED` ab, wenn sie die Teile ändert. `externalKey` unterscheidet
> Objekte gleichen Namens in verschiedenen Teilen.

**SPEC-679 Nr. 2,** im ersten Satz nach „ohne `externalKey`“: „und ohne Namen von Teilen, auch in Fehlern, Logs, Traces
und Metriken“. **Nr. 3,** neue Datensätze: `blf_prov_binding_part` (Teile je Fassung) und `blf_prov_binding_version` (je
freigegebener Stand unverändert, mit `proposedBy` und `approvedBy`); der Ressourcenbestand führt die berührten Teile.

**Sicht:** `ARC-222` und `ARC-223` nennen den Umfang aus Teilen und die vorgelegte Fassung neben der geltenden.

## Pflichtfälle

| Kennung | Kriterium | Fall und Orakel |
|---|---|---|
| `PRV-CT-106` | c), i) | Leere Liste, doppelter Teil, Teil in einem anderen derselben Liste, `target` neben einem weiteren, leerer Name, zwei Teile bei einer Klasse ohne `partField`, ein Teil über der Grenze: `SCHEMA_VALIDATION_FAILED`; genau an der Grenze gelingt. Name mit `*`: wörtlich, deckt keinen anderen. Andere Eingabereihenfolge: gleiche Ablage. Freigabe gegen Bindung eines anderen Mandanten, einer anderen Fachdomäne und von `iam`: letzter Teil gleich, Alias, enthaltend, enthalten, Verhältnis ohne Aussage: `BINDING_OVERLAP` ohne Namen; getrennt nach Aussage je Art: gelingt. Art mit der Form Kleinbuchstaben, Vorlage mit `Prod`: `SCHEMA_VALIDATION_FAILED`; Aliasse neben einer Aussage je Art: `BINDING_OVERLAP`; Aussage je Art ohne Form, `Prod` gegen `prod`: `BINDING_OVERLAP`. Zwei bisher getrennte Ziele von `iam` ohne Aussage: beide `ACTIVE`. Zwei gleichzeitige Freigaben mit gemeinsamem Teil: eine gelingt |
| `PRV-CT-107` | e), i) | Klasse mit beobachtetem Feld, Bindung mit p1 und p2. Ziel zeigt p1, p2: Schreiben gelingt, das Feld steht in keiner Operation. Der Test fügt p9 im Ziel hinzu: Erweiterung, `REMOVE_MEMBER` und `DELETE` ohne Aufruf, `QUARANTINED` mit `FIELD_NOT_MANAGED`; die beiden letzten `PROTECTIVE_MEASURE_BLOCKED`. p9 entfällt, `RESUME`: Entzug `VERIFIED`. Feld fehlt in `FOUND` oder Verhältnis unbekannt: `WRITE_LOCKED`. Leere Liste und Soll in p1: gelingt. Connector weist Anlage bzw. einschränkendes Umhängen mit `FIELD_NOT_MANAGED` und mit `WRITE_LOCKED` ab: `QUARANTINED` mit diesem Code, beim Umhängen `PROTECTIVE_MEASURE_BLOCKED`. Anlage ohne nachgewiesene Bestimmung der Teile: `CAPABILITY_MISSING`, kein Aufruf. Geschriebenes Feld von p1 nach p2: gelingt; Ist p9, Soll p1: kein Aufruf; Bedarf mit p9: `FIELD_NOT_MANAGED`, fachliche Änderung zurückgerollt |
| `PRV-CT-108` | h) | Drei Teile, im zweiten `UNREADABLE`: Lauf `INCOMPLETE`, keine Ressource abwesend oder verwaist, auch nicht im ersten; keine Entfernung. Danach lesbar: `COMPLETE` |
| `PRV-CT-109` | c), e), j) | `ACTIVE`-Bindung, Vorlage mit weiterem Teil: `state`, `version` und Umfang gelten weiter, ein Entzug und eine Erweiterung werden `VERIFIED`, ein Bedarf im neuen Teil abgewiesen; `proposed` zeigt die Vorlage. Gleiche Person: `FOUR_EYES_VIOLATION`. Freigabe zwischen zwei Aufrufen eines Auftrags: zweiter nicht mit alter Session, `attempts` gleich, danach `VERIFIED`; `bindingId`, `accessId`, `resourceId`, Eigentum, Schreibsperre und `causes` gleich, `confirmedAt` gelöscht. Dieselbe Prüfung für allein geändertes `confirmationMaxAge`. Zweite Vorlage ersetzt die erste, deren Stand ist `OBJECT_VERSION_CONFLICT`. `blockBinding` neben einer Vorlage und Versionssperre nach Neustart neben einer Vorlage: Die Vorlage ist fort, ihre Freigabe `OBJECT_VERSION_CONFLICT`, keine `version` doppelt. Vorlage mit dem Inhalt der geltenden: Die vorgelegte ist fort. Danach eine neue mit dem Stand der geltenden: gelingt mit einer nie vergebenen `version`. Neue Fassung und Nachfolgerin vorgelegt, je eigener Lauf: Freigabe der einen gelingt, danach ist die der anderen `OBJECT_VERSION_CONFLICT`. Geänderte Klasse: `SCHEMA_VALIDATION_FAILED` |
| `PRV-CT-110` | c), e), i) | Vorlage ohne p2; je eigener Lauf in p2: lebender Bedarf, wartender Entzug, Quarantäne, Schreibsperre, unbekannter Ausgang mit früherem Teil p2, Ressource in p1 und p2, Ressource mit unbekannten Teilen, offene Ressource mit Soll p1 und zuletzt gelesenem p2: `BINDING_IN_USE`, nichts geändert, ein Entzug läuft weiter. Offenes allein in p1: gelingt. Verwaist mit `REMOVE` ohne Löschfreigabe: `BINDING_IN_USE`; mit `leftParts` p2: gelingt, Objekt unverändert, kein Zielaufruf; mit offenem Löschauftrag weiterhin `BINDING_IN_USE`. Nächste Vorlage: `leftParts` leer. Gesperrte Bindung ohne p2 erneut vorgelegt, Quarantäne in p2: `BINDING_IN_USE`. Bedarf in p2 gleichzeitig mit der Freigabe: wartet und wird abgewiesen, oder die Freigabe ist `BINDING_IN_USE`. p2 kommt zurück: Objekt ohne eigene Merkmale ist fremd; bei eigenen Merkmalen wird ein früher bestätigter, inzwischen fehlender Inhalt, den ein Bedarf verlangt, hinzugefügt |
| `PRV-CT-111` | j) | Restore mit Angabe auf den Stand vor der Freigabe eines weiteren Teils: Umfang der Sicherung gilt, Entzug läuft, Erweiterung `HELD`. In Audit, Fehlern, Logs und Metriken aller Fälle `PRV-CT-106` bis `PRV-CT-111` kommt kein Name eines Teils vor; der Datensatz zu jeder auditierten `version` zeigt ihre Teile |
| `PTC-CT-14` | c), h), i) | Zwei Teile mit gleichnamigem Objekt: zwei `externalKey`, `read` trifft je das richtige. Ein Teil ohne Leserecht: `UNREADABLE`; ein nicht vorhandener Teil: leer. Objekt außerhalb der Teile: nicht in `list`. Ressource, die einen Teil außerhalb betrifft: Das Feld nennt ihn. Anlage an einer Gruppe mit p9 und Wechsel von einer Gruppe mit p1 auf eine mit p1 und p9: `REJECTED` mit `FIELD_NOT_MANAGED`, kein schreibender Zielaufruf. Gruppe, deren Teile nicht lesbar sind: `REJECTED` mit `WRITE_LOCKED`, kein schreibender Zielaufruf |

**Rote Mutationen**

| Mutation | Fall |
|---|---|
| Überschneidung vergleicht nur den ersten Teil | `PRV-CT-106` |
| Verhältnis ohne Aussage gilt als getrennt | `PRV-CT-106` |
| Bindungen von `iam` fehlen in der Prüfung | `PRV-CT-106` |
| Die Aussage je Art geht einem Alias vor | `PRV-CT-106` |
| Aussage je Art ohne Form trennt | `PRV-CT-106` |
| Zwei Ziele von `iam` brauchen eine Aussage | `PRV-CT-106` |
| Prüfung vor dem Schreiben nimmt allein die Teile des Sollzustands | `PRV-CT-107` |
| Die Erfassung prüft die Teile des Sollzustands nicht | `PRV-CT-107` |
| Abweisung des Connectors wegen der Teile gilt als vorübergehend | `PRV-CT-107` |
| Einschränkende Aufträge überspringen die Prüfung | `PRV-CT-107` |
| Abgewiesener Entzug wird nicht gemeldet | `PRV-CT-107` |
| Fehlendes Feld gilt als leere Liste | `PRV-CT-107` |
| Nicht lesbarer Teil wird übersprungen | `PRV-CT-108`, `PTC-CT-14` |
| Vorlage setzt die geltende Bindung auf `PROPOSED` | `PRV-CT-109` |
| Laufender Auftrag behält nach der Freigabe die alte Session | `PRV-CT-109` |
| Die Vorlage überdauert die Sperre der geltenden | `PRV-CT-109` |
| Die Vorlage verlangt den höchsten je vergebenen Stand | `PRV-CT-109` |
| Vorgelegte Fassung und vorgelegte Nachfolgerin gelten als überschneidend | `PRV-CT-109` |
| Entfallender Teil wird ohne Prüfung des Bestands freigegeben | `PRV-CT-110` |
| Zuletzt gelesene oder frühere Teile zählen nicht als berührt | `PRV-CT-110` |
| Erneute Vorlage einer gesperrten Bindung prüft entfallende Teile nicht | `PRV-CT-110` |
| `leftParts` übergeht auch offene Aufträge | `PRV-CT-110` |
| Eigentumsbeleg überdauert das Entfallen des Teils | `PRV-CT-110` |
| Stand je Inhalt überdauert das Entfallen des Teils | `PRV-CT-110` |
| Freigabe der Fassung wartet nicht auf einen gleichzeitigen Bedarf | `PRV-CT-110` |
| Audit nennt den hinzugekommenen Teil | `PRV-CT-111` |
| `externalKey` ohne Teil | `PTC-CT-14` |
| Der Connector prüft die Teile bei der Anlage nicht | `PTC-CT-14` |
| Connector lässt Teile außerhalb der Bindung im Feld weg | `PTC-CT-14` |

## Gesucht nach

`BindingScope`, `container`, `scope`, `coordinationRef`, `BINDING_OVERLAP`, `BINDING_IN_USE`, `PROPOSED`, „erneute
Vorlage“, „Bereich“, `FIELD_NOT_MANAGED`, `keyFields`, `complete`, `confirmedAt`, `DOMAIN_TARGET`. Gelesen:
`SPEC-288`, `SPEC-357` Nr. 2 bis 4, `SPEC-674` Nr. 4, `SPEC-675` bis `SPEC-680`, `SPEC-682`,
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung),
[LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs), ADR-0120, ADR-0154,
ADR-0169 bis ADR-0174. `scope` in den Regeln der Ziele von `iam` (`SPEC-450`, `SPEC-453`) meint etwas anderes und
bleibt.

## Trigger für Re-Evaluierung

- Eine Fachdomäne legt einen Umfang mit mehr als 1000 Teilen vor oder meldet, dass eine Freigabe an der Prüfung auf
  Überschneidung scheitert oder zu lange dauert. Ort: Beobachtungs-Register unter `docs/plan/planning/observations/`.
- Eine Fachdomäne meldet, dass ein einzelner nicht lesbarer Teil die Bestandsaufnahme wiederholt entwertet. Ort: ebenda.
- Ein Ziel verlangt eine Klasse, deren Ressourcen Teile verschiedener Arten betreffen. Ort: ebenda.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-23 | Proposed; Anlass ist ein Wunsch der externen Fachdomäne Open NET | Review gemeinsam mit dem Entwurf der Spezifikation steht aus |
| 2026-12-23 | Befunde F-1 bis F-7 des Reviews eingearbeitet, weiter Proposed | Review-Report [`2026-12-23-adr-0175-zielbindung-mehrere-teile-review.md`](../../reviews/2026-12-23-adr-0175-zielbindung-mehrere-teile-review.md) — der Verweis verfällt mit dem Bericht |
| 2026-12-23 | F-8 und F-9 aus dem Gegenlesen übernommen, weiter Proposed | derselbe Bericht, Abschnitt F |
| 2026-12-23 | `Accepted` durch den Operator; die Frage oben ist mit Ja beantwortet | — |
