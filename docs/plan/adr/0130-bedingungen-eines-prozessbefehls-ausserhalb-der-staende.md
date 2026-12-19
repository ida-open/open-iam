# ADR-0130: Bedingungen eines Prozessbefehls außerhalb der Stände

**Status:** Accepted, teils abgelöst durch
[ADR-0132](0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md)
(Nr. 3, Nr. 5 und Nr. 8)

**Datum:** 2026-12-19

**Autor:** Claude (Architect)

**Supersedes:** [ADR-0125](0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) teils: Nr. 1 (zwei
neue Stände und die Kantenmenge mit den vorgemerkten Zugriffen), die Liste der Ausnahmen in Nr. 5 c) und die Liste der
Schreiber in Nr. 6 d); dazu Nr. 6 c) um zwei Quellen von `unknown` (Anwenden eines Vermerks nach einem Restore,
eigene Umsetzung des `PolicyPort`) und Nr. 6 e) um die Einrichtung je Art für `Offers`. Die übrige Entscheidung gilt
unverändert: Wachsen, Fortpflanzung, Lesen und Ersatzmenge. Ergänzen reicht nicht, weil Nr. 1 die Stände, Nr. 5 c)
die Prüfungen ohne Stand und Nr. 6 c) bis e) die Quellen von `unknown`, die Schreiber und die Einrichtung abschließend
festlegen; jeder neue Eintrag ändert eine dieser Stellen.

**Bezug:** [`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g),
[`LH-FA-52`](../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte),
[`LH-FA-45`](../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen),
[`LH-FA-04`](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[ADR-0125](0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md).

**Schärft:** Stände, Schreibwege und Lesungen:
[`SPEC-402`](../../../spec/specification.md#spec-402--urheber-erzeuger-causes-und-träger) Nr. 7 a), b) und f) bis l),
[`SPEC-441`](../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) Nr. 4 g) und Nr. 9
(`PERS-CT-29`),
[`SPEC-423`](../../../spec/specification.md#spec-423--zugriffsangebote-definition-und-freigabe) Nr. 4,
[`SPEC-424`](../../../spec/specification.md#spec-424--zugriffe-schutz-der-beziehung-verantwortliche-des-zielobjekts-und-befristung)
Nr. 1 und 2,
[`SPEC-356`](../../../spec/specification.md#spec-356--führende-quelle-konfiguration-abbildung-und-freigabe) Nr. 7,
[`SPEC-362`](../../../spec/specification.md#spec-362--verknüpfungen-sperren-und-vermerke-außerhalb-der-datenhaltung)
Nr. 4,
[`SPEC-309`](../../../spec/specification.md#spec-309--zuweisungen-und-zuweisungsschranke) Nr. 3 k),
[`SPEC-341`](../../../spec/specification.md#spec-341--organisation-datierung-und-dienstidentitäten-ports-berechtigungen-audit-ereignisse-und-datensätze)
Nr. 10 c),
[`SPEC-125`](../../../spec/specification.md#spec-125--relationen-und-löschen) g) (2),
[`SPEC-382`](../../../spec/specification.md#spec-382--policy-port-und-autorisierungsschritt) Nr. 5 f),
[`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel) (`SEC-53`),
[`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures) (je eine neue Zeile
`ARCH-NEG-*` für die beiden Einzelschreiber, mit Beispiel und erwartetem Befund nach
[ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md)).
Gründe der Ausnahmen, deren Wortlaut bleibt:
[`SPEC-365`](../../../spec/specification.md#spec-365--erstübernahme-und-schutz-des-abgleichsmerkmals) Nr. 4,
[`SPEC-408`](../../../spec/specification.md#spec-408--freigabe-der-änderungen-von-abbildung-und-erstübernahme) Nr. 1
und 6,
[`SPEC-348`](../../../spec/specification.md#spec-348--entscheidende-handlungen-und-dieselbe-person) Nr. 5, 8 und 9,
[`SPEC-346`](../../../spec/specification.md#spec-346--zuordnung-der-principals),
[`SPEC-337`](../../../spec/specification.md#spec-337--organisationsstruktur-und-vorgesetzte) Nr. 3.

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

ADR-0125 lässt einen Prozessbefehl die Stände, die er vor der Wirkung prüft, mit ihrer Urhebermenge lesen und nimmt in
Nr. 5 c) Prüfungen aus, die keinen Stand lesen, je mit Grund. Der Abgleich der Bedingungen nach SPEC-401 Nr. 2 gegen
diese Zuordnung fand Lesungen, die weder Stand noch genannte Ausnahme sind; der Re-Evaluierungs-Trigger der
Vorgängerin lag damit schon bei ihrer Annahme vor. Gelesen am Stand der Spezifikation vom 2026-12-19:

1. **Vorgemerkte Zugriffe** (SPEC-424 Nr. 1, Nr. 2 e), Nr. 3): Ein `AccessGrant` in `SCHEDULED` macht das Anlegen der
   Beziehung zu `ASSIGNMENT_ALREADY_EXISTS` und zählt für `max` (`RELATION_INVALID`). `max` gilt je Quelle (`@Relation`
   am Quelltyp, SPEC-253 Nr. 2), und nach SPEC-423 Nr. 1 a) ist die Identität Quelle oder Ziel der angebotenen Art. Der
   Datensatz liegt in `open-iam-access`, nicht im Träger einer Kantenmenge.
2. **Angebot einer Art** (SPEC-424 Nr. 2 und Nr. 5 a)): Ob die Zugriffsschranke für eine Beziehung der Art R gilt,
   entscheidet die Suche nach einem wirksamen Angebot mit `relationTypeId` = R; ob Nr. 5 a) gilt, die Suche nach einem
   mit `responsibleRelationTypeId` = R. Das ist eine Suche nach Wert, keine Position eines bekannten Angebots. Wird
   das Angebot gelöscht, entfällt sein Träger mit ihm.
3. **Verantwortliche des Zielobjekts** (SPEC-424 Nr. 5): Die Lesung geht über das Ziel. Kein Befehl eines Prozesses
   stellt eine Anfrage auf einen Zugriff (SPEC-401 Nr. 1, SPEC-425 Nr. 2), und nur dort wird sie gelesen.
4. **Geführte Attribute** (SPEC-356 Nr. 7): Ob ein Attribut geführt ist, folgt aus der Verknüpfung der Identität mit
   einer Quelle (SPEC-362). Sie endet mit `source.unlink`, auch an der eigenen Identität (SPEC-361 Nr. 6), und mit
   `source.remove`; beides handelt eine Person allein.
5. **Geschützte Attribute** (SPEC-365 Nr. 4 b)): Sie folgen aus den Abbildungen der Ziele und offener Aufträge.
6. **Entscheidung der Policy für geschützte Merkmale** (SPEC-382 Nr. 5 f)): Ändert ein Prozessbefehl ein geschütztes
   Merkmal, fragt das Framework die Policy mit `explicit` und `process`; ihre Bedingungen lesen `resource.*` und
   `target.*` (SPEC-384 Nr. 2 d) und f)). Ein `ALLOW` ermöglicht die Wirkung.

Die Bedrohung ist die der ADR-0125 (Grenze `ARC-004` mit `ARC-087`, Fall `SEC-53` zu `THR-046`): Eine Person ändert
einen Zustand, den die Prüfung eines Befehls liest, und die Verarbeitung wirkt für sie, ohne dass ihre Änderung als
auslösend zählt. Drei Angriffe im Wortlaut:

- **A1:** Die Quelle führt `x_kostenstelle` an der Identität I von U, und eine Rolle folgt aus dem Wert. U entknüpft I.
  Ein Prozess aus einem Ereignis von V schreibt danach `x_kostenstelle` an I.
- **A2:** Angebot ohne `approvalRequired`, R von `fahrzeug` zu `identity` mit `max` 1. Die Identität von X hat einen
  vorgemerkten Zugriff von T. U entzieht ihn mit `revoke`; ein Prozess aus Vs Ereignis legt R von T zur Identität von
  U an.
- **A3:** U schlägt `DELETE` des Angebots zu R vor, A gibt frei. Ein Prozess aus Vs Ereignis legt R für die Identität
  von U an; ohne Angebot greift die Zugriffsschranke nicht.

## Entscheidung

1. **Vorgemerkte Zugriffe gehören zur Kantenmenge der Quelle.** Ein vorgemerkter Zugriff der Art R gehört zur
   Kantenmenge (Quelle, R) der Beziehung, die er vormerkt: (I, R), wenn die Identität I Quelle ist, (T, R), wenn das
   Zielobjekt T Quelle ist. Bestehen und `max` lesen diese Kantenmenge schon (ADR-0125 Nr. 5 c)). SPEC-402 Nr. 7 f)
   („bestehender Zugriff als Kantenmenge der Identität“) wird mit den Spec-Sätzen auf die Quelle korrigiert.
2. **Ein Schreiber je Datensatz am Stand, wie die Zuweisungsschranke.** `iam_access_grant` ändert allein ein Schreiber
   in `open-iam-access`; er nimmt das `CauseSet` als Pflichtangabe und vereinigt den Träger der Kantenmenge nach 1 in
   derselben Transaktion, so wie ADR-0125 Nr. 6 d) die Zuweisungslage allein der Zuweisungsschranke gibt. Die
   Vereinigung liegt nicht an `RecordStore`, weil dieser Port die Bedeutung eines Datensatzes nicht kennt; sie liegt am
   einzigen Schreiber, und jeder Weg geht über ihn. Die Wege sind abschließend: Vormerken bei der Ausführung einer
   Anfrage, `DIRECT` beim Anlegen einer Beziehung einer angebotenen Art auf jedem Weg (SPEC-424 Nr. 1 c)), Beginn durch
   Zeitsteuerung und erste Aktivierung, Verlängerung, `revoke`, Ablauf, Lebenszyklus (`LEFT`), Rezertifizierung,
   `TARGET_DELETED`, `REVOKED` beim Entfernen der letzten Beziehung auf einem beliebigen Weg
   (SPEC-424 Nr. 1 d)), Löschen der Identität und Nachholen nach einem Restore (SPEC-315 Nr. 7). Die
   Urheber je Weg sind die der Zuweisungsschranke für denselben Weg einer Zuweisung, bei `TARGET_DELETED` und beim
   Löschen der Identität die der Löschung, bei `DIRECT` und `REVOKED` die der Änderung der Beziehung, die
   `RelationStore` in derselben Transaktion in dieselbe Kantenmenge vereinigt; beim Anwenden des Löschprotokolls gilt,
   was ADR-0129 dafür festlegt.

   **Architekturregel je Einzelschreiber** (hier und für `iam_source_link` nach 4): Der Name der Tabelle
   (`iam_access_grant` bzw. `iam_source_link`) und der Name ihrer Satzart im `RecordStore` dürfen im
   Kotlin-Hauptquelltext allein im Paket des Schreibers und in der Schemadeklaration des Moduls stehen, gleich in
   welcher Groß- und
   Kleinschreibung und ob als Literal, Konstante oder Teil eines SQL-Texts. Jede andere Fundstelle ist ein Befund mit
   `pfad:zeile: regel`. Testquellen sind ausgenommen. Grenze: Ein zur Laufzeit zusammengesetzter Name entgeht dem
   Textmuster; den hält das Review. Ort: je eine Zeile `ARCH-NEG-*` in SPEC-082, mit einem Beispiel je Randform
   (Literal, Konstante, SQL-Text, andere Schreibweise, erlaubter Ort ohne Befund) und erwartetem Befund nach ADR-0073.
3. **Angebotslage der Art als Stand.** Neuer Stand `Offers { relationTypeId }`: die wirksamen Angebote, die R als
   `relationTypeId` oder `responsibleRelationTypeId` nennen. `APPLIED` eines `CREATE`, `UPDATE` oder `DELETE`
   (SPEC-423 Nr. 4), der einzige Weg, der ein Angebot wirksam macht, ändert oder löscht, vereinigt Vorschlagende und
   Freigebende in den Stand jeder Art, die das Angebot vorher oder nachher nennt. Die Zugriffsschranke und SPEC-424
   Nr. 5 a) lesen `Offers { R }` bei jeder Beziehung der Art R, auch wenn kein Angebot besteht. Ersatzmenge eines
   fehlenden Trägers: `{ origins: [OPERATION], actors: [] }`; die Einrichtung schreibt den Träger mit `unknown` für
   jede Art, die ein Angebot oder ein festgehaltener Änderungsvorschlag (`iam_access_offer_change`) dann nennt. So
   verhalten sich Löschen und `approvalRequired = false` gleich: Beide vereinigen U in `Offers { R }`.
4. **Verbindung der Identität mit einer Quelle als Stand.** Neuer Stand `Link { identityId }`. Jeder Weg, der eine
   Verknüpfung anlegt oder entfernt (Lauf, `source.unlink`, `source.remove`, Löschen der Identität, Anwenden eines
   Vermerks nach SPEC-362 Nr. 6), vereinigt in derselben Transaktion; ihn hat allein der Schreiber von
   `iam_source_link` in `open-iam-identity`, mit dem `CauseSet` als Pflichtangabe, und die Architekturregel nach 2
   hält das. Das Anwenden eines Vermerks aus der
   Ablage nach einem Restore vereinigt `unknown`, weil die Ablage keine Handelnden führt; das zählt als Entstehen.
   Die Prüfung geführter Attribute liest `Link { I }` bei jedem Befehl, der ein Attribut der Identität I schreibt.
   Ersatzmenge: die Menge von `$id` der Identität.
5. **Geschützte Attribute bleiben Ausnahme.** Sie weisen allein ab bzw. verlangen eine Erlaubnis zusätzlich. Ein
   Attribut verliert den Schutz nur, wenn die aktuelle Abbildung eines Ziels es nicht mehr nennt, und jede Änderung
   einer Abbildung wird erst mit der Freigabe durch einen anderen Principal wirksam (SPEC-408 Nr. 1 und 6); die
   Abbildungen offener Aufträge sind frühere freigegebene Abbildungen. Das Korrelationsmerkmal bleibt nach dem
   Entknüpfen geschützt (SPEC-365 Nr. 4 e)). Die Konfiguration einer Quelle (welches Attribut sie führt) ist ebenso
   Ausnahme: Vorschlag und Freigabe durch zwei Personen (SPEC-348 Nr. 8, SPEC-356 Nr. 4 b)).
6. **Verantwortliche des Zielobjekts: keine Leseform eines Befehls.** Kein Befehl liest sie über das Ziel; die
   Zugriffsschranke liest dafür allein `Offers { R }` nach 3 und die Person der neuen Beziehung.
7. **Entscheidung der Policy: die gelesenen Stände zählen.** Fragt ein Prozessbefehl die Policy nach SPEC-382 Nr. 5 f),
   bringen die Urheber seiner Wirkung die Mengen der Positionen von Ressource und Ziel, die eine Bedingung des aktiven
   Modells für die Aktion nennt, und der Kantenmengen jedes `target.path` dieser Regeln mit. Bei einer eigenen
   Umsetzung des `PolicyPort`, deren Bedingungen das Framework nicht kennt, ist die Menge `unknown`. Das ist eine
   Quelle von `unknown` neben denen der Vorgängerin und zählt bei jedem solchen Befehl als Entstehen
   (`CAUSES_UNKNOWN`, `blf.causes.unknown`, SPEC-402 Nr. 7 i), Nr. 8): Die Installation erfährt so, dass ihre Policy
   die Prüfung blind macht.
8. **Vollständige Zuordnung.** Jede Bedingung nach SPEC-401 Nr. 2 und jede Suche nach Wert oder Lesung über ein Ziel,
   die ein Befehl ausführt, liest einen Stand (Menge zählt), ist eine Ausnahme mit Grund oder ist die Prüfung auf
   eigene Vorteile selbst:
   - Stände: Kantenmenge mit vorgemerkten Zugriffen (1), `Offers` (3), `Link` (4), Positionen und Kantenmengen der
     Policy-Bedingung (7), Felder des Angebots, Art der Identität, Zuweisungslagen und Vorgesetzte wie in ADR-0125 und
     SPEC-402 Nr. 7 f);
   - Ausnahmen ohne Stand, je mit dem, der ihre Grundlage ändert: verwaltete Typen, Schema und Typzugehörigkeit
     (Deklaration im Code, Initialisierung); Mandantentrennung und Zustand des Mandanten (kein Mandant ändert sie für
     sich); Eindeutigkeit und offene Anfrage (ADR-0125, verhindern nur; eine Anfrage begünstigt erst nach Zustimmung
     anderer); Kataloge, gültige Ausnahmen der Funktionstrennung, Zustand der Identität (ADR-0125); geschützte
     Attribute und Quellenkonfiguration (5);
   - Prüfung auf eigene Vorteile (SPEC-348 Nr. 5 und 11, `RightsChangeGuard`, `DerivedEffectGuard`): Sie liest die
     Person der Handelnden und Betroffenen. Deren Grundlagen ändert keine Person allein für sich: die Zuordnung eines
     Principals gibt eine zweite Person frei (SPEC-346, SPEC-348 Nr. 8), Art und Verantwortliche einer Identität und
     Vorgesetzte ändern allein ihre Use Cases mit der Prüfung gegen die betroffene Identität (SPEC-348 Nr. 9, SPEC-337
     Nr. 3); Konten und Zuordnungen in Zielen folgen den freigegebenen Abbildungen (SPEC-404, SPEC-408). Was das System
     nicht als dieselbe Person erkennt, bleibt die Grenze aus SPEC-425 Nr. 3 h).

   Lesungen über ein Ziel hat ein Befehl sonst keine: Ein Prozess löscht kein Objekt (SPEC-401 Nr. 1), `max` gilt je
   Quelle, und ein `target.path` ohne Identität des Handelnden trifft nicht zu und zählt nach 7 dennoch.

## Verglichene Alternativen

| Punkt | Option | Pro | Contra |
|---|---|---|---|
| 1 | **A1 — Kantenmenge der Quelle der Beziehung** | dieselbe Kantenmenge, die Bestehen und `max` lesen | — |
| 1 | B1 — Kantenmenge der Identität | einfach | falsch, wenn die Identität Ziel ist (A2 käme durch) |
| 1 | C1 — Ausnahme „weist allein ab“ | kein Bau | ein entzogener Platz unter `max` begünstigt |
| 2 | **A2 — ein Schreiber mit Pflichtangabe, wie die Zuweisungsschranke** | ein Ort, jeder Weg mit Fall | eigene Klasse in `open-iam-access` |
| 2 | B2 — Vereinigung an `RecordStore` | am Port der Persistenz | `RecordStore` kennt Art und Quelle eines Datensatzes nicht |
| 2 | C2 — Aufruf je Weg beim Aufrufer | kein neuer Typ | widerspricht ADR-0125 Nr. 6 d); ein vergessener Weg bleibt still |
| 3 | **A3 — Stand `Offers { R }`** | Löschen und Lockern verhalten sich gleich; deckt beide Suchen | neuer Stand, Einrichtung je Art |
| 3 | B3 — Ausnahme wie die Kataloge | kein Bau | dann zählten auch die Felder eines Angebots nicht; A3 käme durch |
| 3 | C3 — `unknown` bei jeder Suche | kein Bau | jeder Prozess, der eine Beziehung anlegt, wirkte nur noch entziehend |
| 3 | D3 — Positionen aller Angebote | ohne neuen Stand | ein gelöschtes Angebot hat keine Position mehr |
| 4 | **A4 — Stand `Link { I }`** | A1 wird abgewiesen; eine Leseform für geführte Attribute | neuer Stand |
| 4 | B4 — Vereinigung in den Träger von `$id` der Identität | kein neuer Stand | trägt das Entknüpfen in die Ersatzmenge jeder ungeschriebenen Position |
| 4 | C4 — `unknown` für jedes geführte Attribut | kein Bau | jede Prozessschreibung an einer verknüpften Identität wirkte nur entziehend |
| 4 | D4 — Ausnahme, Grund „Prüfung gegen die getroffene Identität“ | kein Bau | die Prüfung gibt es für `source.unlink` nicht (SPEC-361 Nr. 6) |
| 5 | **A5 — Ausnahme, Schutz endet nur über eine freigegebene Abbildung** | kein Bau | gilt, solange SPEC-408 zwei Personen verlangt (Trigger) |
| 5 | B5 — Abbildungen als Stand | genau | zwei Stände für eine Prüfung, deren Lockerung schon zwei Personen braucht |
| 6 | **A6 — keine Leseform** | kein Bau | hängt an der Befehlsmenge (Trigger) |
| 6 | B6 — eingehende Kantenmenge je Ziel | deckt eine spätere Lesung | neuer Stand für eine Lesung, die kein Befehl hat |
| 7 | **A7 — Mengen der genannten Positionen und Pfade; eigene Umsetzung `unknown` mit Alarm** | genau für das ausgelieferte Modell, fail-closed sonst | eine eigene Umsetzung kann geschützte Merkmale nur entziehen, und der Alarm schlägt je Befehl an |
| 7 | B7 — die Policy meldet ihre Lesungen | genau auch für eigene Umsetzungen | ändert den Vertrag jeder Umsetzung |
| 7 | C7 — `unknown` ohne Zählung | kein Alarm je Befehl | `unknown` entsteht unbemerkt |
| 7 | D7 — Ausnahme wie das Regelpaket | kein Bau | das Modell ist freigegeben, die Daten seiner Bedingungen nicht |

## Nachgerechnet

- **A1:** `source.unlink` vereinigt U in `Link { I }`. Der Befehl schreibt ein Attribut von I und liest `Link { I }`;
  U ist Urheber, und I gehört zur Person von U: `OWN_ADVANTAGE_REJECTED`.
- **A2:** `revoke` vereinigt U über den Schreiber in die Kantenmenge (T, R), weil T Quelle ist. Der Befehl legt R von T
  an und liest (T, R) für Bestehen und `max`; U ist Urheber, die Identität der Beziehung gehört zu U:
  `OWN_ADVANTAGE_REJECTED`.
- **A3:** `APPLIED` des `DELETE` vereinigt U und A in `Offers { R }`. Der Befehl legt R an und liest `Offers { R }` für
  die Zugriffsschranke, auch ohne Angebot; U ist Urheber: `OWN_ADVANTAGE_REJECTED`. Mit `approvalRequired = false`
  statt `DELETE` ebenso.

## Konsequenzen

- Positiv: Jede Bedingung und jede Suche nach Wert eines Befehls hat eine Zuordnung; die drei Angriffe enden mit
  Abweisung.
- Bau: zwei neue Stände (`Offers`, `Link`) in `StandCauseStore` mit Fall in `PERS-CT-29`; ein Schreiber der
  Zugriffsdatensätze und einer der Verknüpfungen mit Pflichtangabe; ein Abschnitt im Autorisierungsschritt der
  Prozessbefehle.
- Negativ: Mit einer eigenen Umsetzung des `PolicyPort` ändert ein Prozess ein geschütztes Merkmal nur entziehend. Der
  entziehende Befehl vereinigt `unknown` nach ADR-0125 Nr. 6 a) dauerhaft in den geschriebenen Stand; danach endet jede
  Instanz, die diesen Stand liest und nicht entzieht, mit `CAUSES_MISSING`. Jeder solche Befehl zählt
  `blf.causes.unknown`. Die Anwenderdokumentation nennt das.
- Negativ: In einem Mandanten, der bei der Einrichtung bestand, ist `Offers { R }` für jede damals genannte Art
  `unknown`; ein Prozess legt eine Beziehung dieser Art nur noch entziehend an. Das entspricht dem Bestand der
  Vorgängerin, deren Objekte der Einrichtung ebenso `unknown` tragen.
- Negativ: `Link { I }` einer Identität, die bei der Einrichtung bestand, ist `unknown` (Menge von `$id`). Jeder
  Prozessbefehl, der ein Attribut einer solchen Identität schreibt und nicht entzieht, endet mit `CAUSES_MISSING`.
  Bereinigt wird das über die Bestätigung durch zwei Personen, die die Folge-Entscheidung zu ADR-0129 vorsieht; sie
  ist noch nicht angenommen. Vor dem ersten Release besteht keine produktive Installation mit solchen Identitäten.
- Grenze, akzeptiertes Negativ: Ein Angebot, das vor der Einrichtung gelöscht wurde und dessen Änderungsvorschlag
  nicht mehr besteht, hinterlässt keinen Träger; vor der Einrichtung zählte kein Urheber, wie bei jeder Änderung vor
  ihr in der Vorgängerin. Was eine Activity aus einer Abweisung schließt, sieht die Regel nicht.
- Folgepflicht nach Annahme: Spec-Sätze an den Stellen aus `Schärft:`, darunter die Korrektur von SPEC-402 Nr. 7 f) auf
  die Quelle; Fälle in `SEC-53` und `PERS-CT-29`; danach der Bau.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| `SEC-53` (h) im Durchstich | A2 in beiden Richtungen: Identität als Quelle (`max` an I) und als Ziel (`max` an T); je `OWN_ADVANTAGE_REJECTED`. Rot unter „vereinigt in die Kantenmenge der Identität statt der Quelle“ | `make e2e-embedded` |
| Einheitsfälle des Schreibers der Zugriffsdatensätze | je Weg aus Entscheidung Nr. 2 ein Fall, dass der Träger der Kantenmenge der Quelle die Urheber enthält, darunter `TARGET_DELETED` an einem vorgemerkten Zugriff und die Verlängerung; je rot unter „Weg vereinigt nicht“. Dazu `DIRECT` und `REVOKED` | `make test` |
| Architekturregeln der Einzelschreiber | je Tabelle (`iam_access_grant`, `iam_source_link`) die Beispiele der Randformen aus Entscheidung Nr. 2 mit erwartetem Befund und ein Beispiel am erlaubten Ort ohne Befund; rot, wenn eine Randform keinen Befund ergibt | `make architecture-check`, `make architecture-fixtures` |
| `SEC-53` (j) im Durchstich | A3 mit `DELETE` und mit `approvalRequired = false`: je `OWN_ADVANTAGE_REJECTED`. Rot unter „Suche nach dem Angebot ohne Menge“ | `make e2e-embedded` |
| `SEC-53` (k) im Durchstich | A1: `OWN_ADVANTAGE_REJECTED`. Rot unter „`source.unlink` vereinigt nicht“ und „Prüfung geführter Attribute liest `Link` nicht“; je ein Einheitsfall für jeden Schreibweg von `Link`: Anlage und Verknüpfung durch einen Lauf, `source.unlink`, `source.remove`, Löschen der Identität und Anwenden eines Vermerks nach einem Restore (`unknown`, gezählt), je rot unter „Weg vereinigt nicht“ | `make e2e-embedded`, `make test` |
| `PERS-CT-29` | `Offers` und `Link`: Vereinigen, Lesen, Ersatzmenge (mit und ohne Einrichtung), zwei Mandanten | `make test` |
| Prüfung der Befehlsmenge | Die Arten von `ProcessCommand` sind die geschlossene Menge nach SPEC-401 Nr. 1; keine stellt eine Anfrage auf einen Zugriff. Rot, sobald ein Handler eine solche Art anmeldet | `make test` |
| `SEC-53` (i) im Durchstich | U setzt ein Attribut der Ressource, das die Bedingung der Policy für den Prozess liest; der Prozess ändert danach ein geschütztes Merkmal einer Identität von U: `OWN_ADVANTAGE_REJECTED`. Rot unter „Positionen der Bedingung nicht vereinigt“ und „`target.path` ohne Kantenmengen“. Mit eigener Umsetzung des `PolicyPort`: `CAUSES_MISSING` und `blf.causes.unknown` um eins; rot unter „ohne `unknown`“ und „ohne Zählung“ | `make e2e-embedded` |
| bestehende Fälle `SEC-43`, `SEC-77` und die Fälle zur Freigabe der Zielkonfiguration (SPEC-408 Nr. 6) | tragen den Grund der Ausnahmen nach Nr. 5; je rot, wenn eine Person allein freigibt | `make test` |

## Re-Evaluierungs-Trigger

SPEC-401 Nr. 2 erhält eine Bedingung oder ein Befehl eine Suche nach Wert, die in keine Gruppe von Nr. 8 passt; die
Befehle eines Prozesses (SPEC-401 Nr. 1) erhalten eine Anfrage auf Zugriffe; SPEC-408 oder die Zeile
„Lauf, Quellenkonfiguration, Konto“ in SPEC-348 Nr. 8 lässt eine Person allein freigeben; die Zuordnung eines
Principals braucht keine zweite Person mehr; ein Weg ändert `iam_access_grant` oder `iam_source_link` außerhalb seines
Schreibers; oder der Vertrag des `PolicyPort` erhält eine Angabe der gelesenen Daten (dann B7).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-19 | Proposed, aus dem Nachreview der Sätze zu ADR-0125 und einer Suche über SPEC-401 Nr. 2 | slice-558 |
| 2026-12-19 | Proposed, nach dem Review: Verknüpfung und Angebotslage als Stände, Kantenmenge der Quelle, Schreiber mit Pflichtangabe, Alarm bei `unknown` der Policy, Grundlagen der Prüfung auf eigene Vorteile, `Schärft:` vollständig | slice-558 |
| 2026-12-19 | Proposed, nach der Nachschau: Architekturregel je Einzelschreiber mit Ort im Katalog, Wege `DIRECT` und `REVOKED`, Fall je Weg von `Link`, Folge `Link = unknown` an Identitäten der Einrichtung, Kopf zu Nr. 6 c) und e) | slice-558 |
| 2026-12-19 | Accepted | Annahme durch den Operator, mit Antworten (2) und (3): mit eigener Umsetzung des `PolicyPort` gilt Entscheidung Nr. 7, B7 verworfen; der Altbestand aus der Einrichtung wird hingenommen, der Ausweg ist die Bestätigung nach [ADR-0131](0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) |
| 2026-12-19 | Referenz-Nachzug: Die Zeilen `ARCH-NEG-*` stehen im Katalog SPEC-082, nicht in SPEC-081 (`Schärft:` und Nr. 2); die Entscheidung bleibt | slice-558 |
| 2026-12-19 | Teilweise abgelöst durch ADR-0132 (Nr. 3 Schreiber der Angebotslage, Nr. 5 geschützte Attribute, Nr. 8 Zuordnung der Ausnahmen); die übrige Entscheidung gilt | [ADR-0132](0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) |
| 2026-12-19 | Referenz-Nachzug `Schärft:`: `SPEC-402` Nr. 7 k) und l), `SPEC-309` Nr. 3 k), `SPEC-341` Nr. 10 c) und `SPEC-125` g) (2) ergänzt; `SPEC-402` Nr. 8, `SPEC-401` Nr. 2, `SPEC-424` Nr. 3 bis 6, `SPEC-425` Nr. 2 a), `SPEC-315`, `SPEC-312` und `SPEC-362` Nr. 6 gestrichen, die der Diff für diese Entscheidung nicht bewegt; Entscheidung unverändert | slice-558 |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
