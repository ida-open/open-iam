# ADR-0132: Angebotslage beim Anwenden des Löschprotokolls und Schutzlage geschützter Merkmale

**Status:** Accepted, teils abgelöst durch [ADR-0137](0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md)
(Nr. 7 und die Grenze des Austragens unter Konsequenzen) und durch
[ADR-0161](0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md)
(Nr. 2 a): Zeitpunkt und Urheber der Schutzlage; Nr. 4: Genehmigungspflicht und Erklärung zur Eindeutigkeit)

**Datum:** 2026-12-19

**Autor:** Claude (Architect)

**Supersedes:** [ADR-0130](0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) teils: Nr. 3 (die
Schreiber der Angebotslage sind nicht allein `APPLIED`), Nr. 5 (geschützte Attribute sind keine Ausnahme mehr, sondern
lesen einen Stand) und Nr. 8 (Zuordnung der Ausnahmen, mit einem Kriterium für jeden Grund einer Ausnahme);
[ADR-0129](0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md) teils: Nr. 7 a) (Bindung nach den
Modulen der Datenhaltung statt nach Objekttypen; die Regel zu `role`, `access_offer` und `identity` entfällt);
[ADR-0125](0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) teils: Nr. 6 in der Fassung von
ADR-0130 (Quellen von `unknown`: jedes Wiederanwenden eines Eintrags der Ablage, nicht allein Löschprotokoll und
Vermerke). Die übrige Entscheidung aller drei gilt unverändert. Ergänzen reicht nicht, weil Nr. 3 die Schreiber der
Angebotslage, Nr. 5 die geschützten Attribute als Ausnahme, Nr. 7 a) die Pflicht zur Bindung und Nr. 6 die Quellen
von `unknown` abschließend festlegen; alle vier Aussagen ändern sich.

**Bezug:** [`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und m),
[`LH-FA-52`](../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte),
[`LH-FA-45`](../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen),
[`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung) j),
[`LH-RB-12`](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
[`LH-FA-55`](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) d) und f),
[`LH-FA-37`](../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c),
[`LH-FA-09`](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
[`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[ADR-0125](0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md),
[ADR-0129](0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md),
[ADR-0130](0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md),
[ADR-0131](0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) (Nr. 2 d) setzt ihre Annahme voraus).

**Schärft:**
[`SPEC-402`](../../../spec/specification.md#spec-402--urheber-erzeuger-causes-und-träger) Nr. 2 (`OPERATION`),
Nr. 7 a), b), f), g), h), i), k) und l),
[`SPEC-984`](../../../spec/specification.md#spec-984--einschränkungsprotokoll-anwenden-bei-der-initialisierung)
Nr. 1 a) und Nr. 4,
[`SPEC-982`](../../../spec/specification.md#spec-982--einschränkungsprotokoll-einträge-port-und-ablage) Nr. 1,
[`SPEC-983`](../../../spec/specification.md#spec-983--einschränkungsprotokoll-führen-in-der-datenhaltung) Nr. 1,
[`SPEC-341`](../../../spec/specification.md#spec-341--organisation-datierung-und-dienstidentitäten-ports-berechtigungen-audit-ereignisse-und-datensätze)
Nr. 1 i),
[`SPEC-362`](../../../spec/specification.md#spec-362--verknüpfungen-sperren-und-vermerke-außerhalb-der-datenhaltung)
Nr. 5 a),
[`SPEC-411`](../../../spec/specification.md#spec-411--ablage-außerhalb-der-datenhaltung-ports-und-postgresql-adapter)
Nr. 1,
[`SPEC-366`](../../../spec/specification.md#spec-366--quellen-und-bestandsaufnahme-ports-berechtigungen-audit-ereignisse-und-datensätze)
Nr. 1,
[`SPEC-441`](../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) Nr. 4 g) und Nr. 9
(`PERS-CT-29`),
[`SPEC-423`](../../../spec/specification.md#spec-423--zugriffsangebote-definition-und-freigabe) Nr. 4 b),
[`SPEC-365`](../../../spec/specification.md#spec-365--erstübernahme-und-schutz-des-abgleichsmerkmals) Nr. 4 g),
[`SPEC-125`](../../../spec/specification.md#spec-125--relationen-und-löschen) g) (8) und (9),
[`SPEC-428`](../../../spec/specification.md#spec-428--initialisierung-und-abschalten) Nr. 1 und Nr. 8 mit a) und b),
[`SPEC-446`](../../../spec/specification.md#spec-446--datensätze-und-recordstore) Nr. 1 und Nr. 5,
[`SPEC-301`](../../../spec/specification.md#spec-301--mandantenverwaltung) Nr. 5 b) und f),
[`SPEC-994`](../../../spec/specification.md#spec-994--bestätigen-von-ständen-mit-unbekannten-urhebern)
Nr. 1, 2, 3, 5 und 9,
[`SPEC-383`](../../../spec/specification.md#spec-383--aktionen) (Geltungsbereich der
Aktionen `causes.*`),
[`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel) (`SEC-53` (l) und (m));
Sicht [`ARC-004`](../../../spec/architecture.md#arc-004) (Stände der Urhebermengen).

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

Das Nachreview der Spec-Sätze zur Vorgängerin fand zwei Lücken in der Entscheidung selbst, beide fail-open gegen
[`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g):

1. **Angebot nach einem Restore.** U schlägt `DELETE` des Angebots zu R vor, A gibt frei; `Offers { R }` enthält U.
   Der Betreiber stellt eine Sicherung von vor der Freigabe wieder her; Angebot und Träger kommen ohne U zurück. Die
   Initialisierung wendet das Löschprotokoll an und löscht das Angebot erneut
   ([ADR-0129](0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md) Nr. 3, das Angebot ist ein Objekt
   `access_offer`, SPEC-423 Nr. 1). Nach der Vorgängerin schreibt allein `APPLIED` die Angebotslage; sie bleibt ohne U
   und ohne `unknown`. Ein Prozess aus dem Ereignis von V legt R für die Identität von U an, ohne Schranke und ohne
   Urheber U.
2. **Schutz, den eine Person allein beendet.** Die Vorgängerin begründet die Ausnahme der geschützten Attribute damit,
   dass ein Attribut den Schutz nur mit der Freigabe einer Abbildung durch eine zweite Person verliert. SPEC-365 Nr. 4
   b) und e) knüpfen den Schutz aber auch an nicht abgeschlossene Aufträge, nicht entfernte Quellen und nicht
   abgeschlossene Läufe. `source.remove` handelt eine Person allein (SPEC-356 Nr. 6). Die Identität von U ist mit
   keiner Quelle verknüpft, Quelle S korreliert über `x_personalnummer`, und die Policy erlaubt dem Prozess die
   Änderung nicht ausdrücklich. U entfernt S. Ein Prozess aus dem Ereignis von V schreibt `x_personalnummer` an der
   Identität von U, daraus folgt eine Rolle. Die Prüfung, die vorher `ACCESS_DENIED` ergab, entfällt durch die Handlung
   von U, ohne dass U Urheber eines gelesenen Stands ist. `Link { I_U }` hilft nicht, denn das Entfernen berührt keine
   Verknüpfung von I_U.

Die zweite Lücke hat eine Klasse: Der Grund einer Ausnahme („eine zweite Person gibt frei“) war gegen den Weg geprüft,
der die Grundlage gewöhnlich ändert, nicht gegen jeden Weg, der sie beendet.

## Entscheidung

1. **Schreiber der Angebotslage, abschließend.** `Offers { R }` schreiben:
   - a) `APPLIED` eines `CREATE`, `UPDATE` oder `DELETE` wie in der Vorgängerin Nr. 3;
   - b) das Anwenden des Löschprotokolls an einem Objekt `access_offer`: `open-iam-access` vereinigt in
     `replayDeletion` die `causes` des Eintrags (mit `unknown`,
     [ADR-0129](0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md) Nr. 2) in die Angebotslage jeder
     Art, die das Angebot als `relationTypeId` oder `responsibleRelationTypeId` nennt;
   - c) die Einrichtung wie in der Vorgängerin Nr. 3 (`unknown`);
   - d) das Löschen des Mandanten entfernt die Träger mit dem Mandanten (`eraseTenant`), es schreibt keinen.

   Ein Restore setzt Angebot und Träger gemeinsam zurück, weil beide in derselben Datenhaltung liegen; was danach das
   Löschprotokoll löscht, schreibt b). Kein anderer Weg macht ein Angebot wirksam, ändert oder löscht es.
2. **Schutzlage als Stand.** Neuer Stand `Protection { typeId, memberId }`, `memberId` ein Attribut oder eine
   Relationsart: die Urheber jedes Endes des Schutzes dieses Mitglieds im Mandanten. Ein Mitglied ist geschützt, solange
   es zur Menge nach SPEC-365 Nr. 4 b) oder zum Korrelationsmerkmal nach Nr. 4 e) gehört.
   - a) **Schreiben:** Jede Transaktion, nach der ein Mitglied nicht mehr zum Beitrag eines Moduls gehört, zu dem es
     vorher gehörte, vereinigt ihre `causes` in `Protection` dieses Mitglieds. Den Beitrag zu Nr. 4 b) bildet
     `open-iam-provisioning` (`MatchAttributeDirectory`), den zu Nr. 4 e) `open-iam-identity`; jedes Modul vergleicht in
     der Transaktion seinen Beitrag vorher und nachher, ohne den des anderen zu lesen. Ein Mitglied, das ein anderer
     Beitrag weiter schützt, bekommt so auch Urheber; das ist enger, nicht offener. Die Wege, abschließend:
     Freigabe einer Abbildung (SPEC-408), Entfernen eines Ziels (SPEC-357 Nr. 4), Abschluss und Verwerfen eines
     Auftrags, Freigabe einer Quellenkonfiguration (SPEC-356 Nr. 4 c)), `source.remove` (SPEC-356 Nr. 6), Ende eines
     Laufs auf jedem Weg, das Anwenden des Löschprotokolls (`causes` mit `unknown`), die Aktivierung eines
     Regelpakets, deren `dependencyGraph` die Eingaben eines berechneten Merkmals ändert (`causes` der Zeile
     `ACTIVATION` mit `onlyBy`; wer ein Paket von zwei Personen unterschreibt oder aktiviert, gilt für dessen Wirkung
     nicht als auslösend), und eine Initialisierung, deren Schema die Eingaben ändert (`OPERATION`). Ein Restore setzt
     Beiträge und Träger gemeinsam zurück und ist keine Handlung einer Person.
   - b) **Lesen:** Ein Befehl eines Prozesses, der ein Attribut oder eine Beziehung eines Objekts schreibt, liest
     `Protection` für jedes Mitglied, das er schreibt, gleich ob es jetzt geschützt ist. An einer Identität liest er
     außerdem `Link { I }`, weil Nr. 4 e) nur an einer mit keiner Quelle verknüpften Identität gilt.
   - c) **Ersatzmenge** eines fehlenden Trägers: `{ origins: [OPERATION], actors: [] }`; seit der Einrichtung hat kein
     Weg den Schutz des Mitglieds beendet. Die Einrichtung schreibt keinen Träger `Protection`.
   - d) **Bestätigung:** `unknown` in der Schutzlage (aus dem Löschprotokoll) bestätigen zwei Personen wie jeden
     anderen Stand nach [ADR-0131](0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md); die Schutzlage ist
     ein eigener Gegenstand `{ typeId, memberId }`, der keinem Objekt gehört. Ausgeschlossen sind wie bei einem Objekt
     die eigenen Personen: Vorlegende und Freigebende, wenn eine Identität ihrer Person das Mitglied trägt, einen Wert
     des Attributs bzw. eine Beziehung der Art. Das folgt dem Wortlaut von
     [`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) m), der das Ende des Schutzes eines
     Merkmals zu den bestätigbaren Angaben zählt; ohne diesen Wortlaut ist die Schutzlage nicht bestätigbar und
     `unknown` bleibt.
   - e) Die Prüfung selbst (SPEC-365 Nr. 4 c), SPEC-382 Nr. 5 f)) bleibt, wie sie ist: Ein geschütztes Mitglied
     verlangt die ausdrückliche Erlaubnis. Die Menge aus `Protection` geht in die Prüfung auf eigene Vorteile ein wie
     jede andere Menge eines gelesenen Stands.
3. **Bindung beim Anwenden des Löschprotokolls.** Die Datenhaltung führt ein Modulverzeichnis: Jede Initialisierung
   trägt vor dem ersten Schreiben jedes Modul ihrer Komposition ein, das eine Schemaressource liefert oder Typen
   registriert; einen Eintrag entfernt allein das Austragen nach 7, ein Restore setzt das Verzeichnis mit den übrigen
   Daten auf den Stand der Sicherung.
   Das Verzeichnis nennt so jedes Modul, das je Daten schreiben konnte, auch eines, das der lesende
   Prozess nicht kennt. Ist im Mandanten ein Eintrag anzuwenden, ist jedes Modul des Verzeichnisses Pflicht, mit
   seinem Teilnehmer, wenn es einen umsetzt. Die Regel aus
   [ADR-0129](0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md) Nr. 7 a), nach der ein Objekt vom Typ
   `role`, `access_offer` oder `identity` Module von `open-iam-*` verlangt, entfällt: Das Verzeichnis nennt diese
   Module ohnehin, wenn sie je schrieben, und eine Anwendung ohne IAM, die einen eigenen Typ so nennt, braucht sie
   nicht
   ([`LH-FA-09`](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)).
   Ein einmal genutztes Modul bleibt Pflicht, bis es nach 7 ausgetragen ist. Ein nicht
   lesbares Verzeichnis lässt die Initialisierung ebenso scheitern (fail-closed). Sonst verwirft ein Prozess ohne
   `open-iam-provisioning` den offenen Auftrag einer gelöschten Identität nicht: Ihre Werte blieben im Auftrag
   ([`LH-RB-12`](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)), und ein späteres Ende des
   Auftrags vereinigte in die Schutzlage nicht `unknown`, sondern seine eigenen Urheber. Ein Prozess ohne das Modul
   kennt dessen Tabellen nicht und kann nicht selbst lesen, ob es Datensätze führt; deshalb das Verzeichnis. Dasselbe
   Verzeichnis liest der Löschlauf eines Mandanten: `eraseTenant` erreicht allein die deklarierten Tabellen, also
   führt ihn allein ein Prozess mit jedem Modul des Verzeichnisses aus.
4. **Kriterium für jeden Grund einer Ausnahme.** Eine Prüfung ohne Stand bleibt Ausnahme nur, wenn jeder Weg, der ihre
   Grundlage beendet oder lockert, eine zweite Person braucht, allein verhindert oder selbst einen Stand schreibt, den
   die Prüfung liest. Sonst bekommt sie einen Stand. Geprüft gegen jeden beendenden Weg:
   - geschützte Attribute: `source.remove`, Ende eines Laufs, Abschluss oder Verwerfen eines Auftrags und Entfernen
     eines Ziels handelt eine Person allein oder ein Worker; daher Nr. 2;
   - Quellenkonfiguration (welches Attribut geführt ist): Ändern braucht zwei Personen (SPEC-356 Nr. 4 b)); der einzige
     Weg allein, `source.remove`, beendet in derselben Transaktion jede Verknüpfung der Quelle und schreibt damit
     `Link { I }` jeder betroffenen Identität, die die Prüfung geführter Attribute liest. Bleibt Ausnahme;
   - verwaltete Typen, Schema und Typzugehörigkeit: allein Code und Initialisierung (`OPERATION`). Bleibt Ausnahme;
   - Mandantentrennung und Zustand des Mandanten: Sie verhindern nur. Bleibt Ausnahme;
   - Eindeutigkeit, offene Anfrage, Zustand der Identität: Sie verhindern nur (ADR-0125). Bleibt Ausnahme;
   - Kataloge und gültige Ausnahmen der Funktionstrennung: Jede Änderung, auch das Beenden, geht über zwei Personen
     bzw. eine getrennte Person (ADR-0125). Bleibt Ausnahme;
   - Verantwortliche des Zielobjekts: Kein Befehl liest sie, weil kein Befehl über eine Anfrage auf einen Zugriff
     entscheidet (SPEC-401 Nr. 1, SPEC-425 Nr. 2). Bleibt ohne Leseform.
5. **Wiederanwenden aus der Ablage ergibt `unknown`.** Jede Transaktion, die nach einem Restore einen Eintrag der
   Ablage wieder anwendet, führt `causes` mit `unknown`, abschließend für jede Art: Löschprotokoll (`DELETION`, wie
   bisher), Einschränkungsprotokoll mit `SECURITY_HOLD`, `HOLD_RELEASE`, `LEFT`, `PRINCIPAL_LINK_END`,
   `ASSIGNMENT_END` und `ACCESS_END`, Vermerke jeder Kategorie samt Sperren, Sperrvermerken, Vermerken der
   Zurückhaltung und Ausnehmungen und die Vertrauensstände (alle `OPERATION`). Die Ablage führt keine Handelnden;
   wer die Änderung im Verlustfenster bewirkt hat, ist verloren
   ([`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) m)). Mit leerem `OPERATION` fehlte er in
   jedem geschriebenen Stand: Entzieht P im Verlustfenster einen eigenen Zugriff, schriebe das Anwenden von
   `ACCESS_END` die Kantenmenge ohne P, und ein Prozess legte den Zugriff danach für P an. Mit `unknown` führt eine
   Instanz, die den Stand liest, allein entziehende Befehle aus. Handelnder im Audit bleibt das System
   ([`LH-FA-55`](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) d)).
6. **Bindung beim Anwenden des Einschränkungsprotokolls.** Steht im Mandanten ein Eintrag aus, ist jedes Modul des
   Verzeichnisses Pflicht wie nach 3: Die Wirkungen überholen Aufträge und beenden Zugriffe, Zuweisungen und
   Zuordnungen, die andere Module lesen, und
   [LH-FA-55](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) d) verlangt das Anwenden,
   bevor ein Prozess bedient, Aufträge
   aufnimmt oder Läufe beginnt; die Aufteilung auf Prozesse wartet hier wie beim Löschprotokoll. Der generische
   Kern bewertet das ohne IAM-Kennung
   ([`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene)): Ein Teilnehmer, der
   festhält, welche Einträge der Stand enthält, bejaht `keepsRestrictionLog` und meldet mit
   `restrictionLogPending(tenantId)`, ob einer aussteht; heute ist das `open-iam-identity` über `appliedOf`. Führt der
   Port für den Mandanten Einträge und bindet die Komposition keinen solchen Teilnehmer, gilt jeder als ausstehend
   (fail-closed). Das Modulverzeichnis hält je Modul das Merkmal `keeps_restriction_log`; führt es eines damit, ist
   der Port der Ablage in jeder Komposition Pflicht, sonst verlangt ihn ein Teilnehmer über `requiredPorts`. Dieselbe
   Klasse schließt sich an den übrigen Stellen: Die Pflicht von `DurableMarkArchive`, `RestrictionLogArchive` und
   der Wächter folgt aus `requiredPorts` der Teilnehmer, nicht aus dem Namen eines registrierten Typs.
7. **Austragen eines Moduls.** Ein Werkzeuglauf des Betreibers in einer Komposition mit dem Modul entfernt dessen
   Eintrag, wenn keine Tabelle seiner Schemadeklaration und keine seiner Typen in irgendeinem Mandanten einen Datensatz
   führt; sonst und bei einer nicht lesbaren Tabelle ändert er nichts. Ohne diesen Weg hielte ein stillgelegtes Modul
   jede Mandantenlöschung auf
   ([`LH-FA-37`](../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c)). Tabellen entfernt der Betreiber, das
   Framework führt kein DDL aus.

**Antworten des Operators (2026-12-19):** (1) Option A: eine Schutzlage `Protection { typeId, memberId }` je Mitglied
nach 2. (2) Ein Schutz, der vor der Einrichtung endete, hinterlässt keinen Träger; das wird als Negativ hingenommen
(Konsequenzen).

## Verglichene Alternativen

| Option | Trade-off |
|---|---|
| **A: `Protection` je Mitglied (gewählt)** | Wer den Schutz eines Mitglieds beendet, auch mit einem anderen zusammen, ist Urheber jeder Prozessschreibung dieses Mitglieds im Mandanten, dauerhaft. Wirkt allein, wenn U Begünstigter ist. Neuer Stand und zwei Vergleiche je Transaktion der genannten Wege. |
| B: einmal geschützt, für Prozesse immer geschützt | Kein Urheber nötig: Ein Prozessbefehl verlangt für jedes Mitglied, das je geschützt war, die ausdrückliche Erlaubnis. Braucht eine Liste der je geschützten Mitglieder mit denselben Schreibwegen wie A und trifft jeden Prozess, nicht nur den zugunsten von U; nach dem gewollten Entfernen einer Abbildung muss die Policy weiter ausdrücklich erlauben. |
| C: `Protection` je Mandant, ein Träger | Einfacher Schlüssel, aber wer irgendeinen Schutz beendet, ist Urheber jeder Prozessschreibung jedes Attributs; sperrt jede Selbstpflege. |
| D: Die Wege allein zu zweit machen (`source.remove`, Verwerfen) | Ändert Anwendungsfälle und Berechtigungen; Ende eines Laufs und Abschluss eines Auftrags hätten weiter keinen Stand. |
| E (zu H-1): Das Anwenden schreibt die Angebotslage nicht, die Schranke liest das Löschprotokoll | Zweite Quelle für dieselbe Frage; der Eintrag kennt die Arten des Angebots nach dem Anwenden nicht mehr. |
| **I (zu 6): Bindung nach dem Verzeichnis auch beim Einschränkungsprotokoll (gewählt)** | Dieselbe Regel wie beim Löschprotokoll. Ein Prozess ohne den führenden Teilnehmer wird in einer Installation mit einem Mandanten mit Einträgen nie `READY`; die Aufteilung auf Prozesse setzt damit voraus, dass jeder Prozess das führende Modul bindet. |
| **L (zu 6): Meldung über den Vertrag der Teilnehmer, Merkmal im Verzeichnis (gewählt)** | Der Kern fragt `keepsRestrictionLog` und `restrictionLogPending` und liest `keeps_restriction_log`; kein Modulname, kein Typname. Zwei Operationen mehr im Vertrag der Teilnehmer und eine Spalte. |
| M (zu 6): Der Kern ruft `appliedOf` und prüft den Namen `open-iam-identity` | Einfacher, aber der Kern hinge an einem IAM-Vertrag und einem IAM-Namen; widerspricht SPEC-061 und [LH-QA-15](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene). |
| N (zu 6): Markierungen in eine Tabelle des Kerns verlegen | Der Kern läse die Markierungen selbst; verschiebt Datensätze und den Schreiber von `IamRestrictionLedger` in den Kern, deutlich mehr Umbau. |
| J (zu 6): Worker erst nach dem Anwenden durch alle Teilnehmer | Braucht eine Angabe in der Datenhaltung, dass ein vollständiger Prozess seit dem letzten Restore angewendet hat; ein Restore ohne `RestoreNotice` ist nicht erkennbar, und neue Einträge im Betrieb müssten die Angabe fortschreiben. Der Prozess nähme außerdem Anfragen an, bevor angewendet ist (gegen [LH-FA-55](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) d)). |
| K (zu 7): kein Austragen, Grenze nennen | Ein stillgelegtes Modul hielte jede spätere Mandantenlöschung dauerhaft auf; das widerspricht [LH-FA-37](../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c). |
| **F (zu Nr. 3): Modulverzeichnis der Datenhaltung (gewählt)** | Eine Tabelle mit einer Zeile je Modul, geschrieben bei der Initialisierung. Bindet auch Module ohne Datensatz im Mandanten; ein Modul, das eine Installation einmal genutzt hat, bleibt für das Anwenden Pflicht. |
| G (zu Nr. 3): Der Eintrag des Löschprotokolls nennt die Teilnehmer, die Folgen trugen | Der Eintrag entsteht beim Löschen; fehlte dem löschenden Prozess das Modul, nennt er es nicht, und Daten des Moduls bleiben unerkannt. Der Eintrag liegt in der Ablage außerhalb der Datenhaltung und hilft dem Löschlauf nicht. |
| H (zu Nr. 3): Datensätze je Tabelle der Schemadeklarationen lesen | Ein Prozess ohne das Modul hat dessen Schemadeklaration nicht im Classpath und liest die Tabelle nicht: fail-open. |

## Nachgerechnet

- **H-1:** Nach dem Restore löscht das Anwenden das Angebot und vereinigt `unknown` in `Offers { R }` (1 b)). Der
  Prozessbefehl liest `Offers { R }`: Die Instanz trägt `unknown` und führt allein entziehende Befehle aus; das Anlegen
  endet `FAILED` mit `CAUSES_MISSING` (SPEC-402 Nr. 8). Fail-closed.
- **H-4:** `source.remove` durch U entfernt `x_personalnummer` aus dem Beitrag von `open-iam-identity` und vereinigt U
  in `Protection { identity, x_personalnummer }` (2 a)). Der Prozessbefehl schreibt das Attribut an der Identität von
  U und liest den Stand (2 b)); U ist Urheber, die Identität gehört zur Person von U: `OWN_ADVANTAGE_REJECTED`.
- **Gegenprobe ohne U:** Entfernt X die Quelle und gehört weder X noch V zur Person von U, ist der Befehl zulässig,
  wenn die Policy dem Prozess die Änderung erlaubt; das Attribut ist nicht mehr geschützt.
- **Bindung (Nr. 3):** Ein Prozess mit `open-iam-provisioning` hat das Modul eingetragen und einen Auftrag zu O
  angelegt; der Mandant führt kein `account`. Nach dem Restore mit Eintrag zu O initialisiert ein Prozess ohne das
  Modul: Das Verzeichnis nennt `open-iam-provisioning`, die Komposition nicht, `PORT_NOT_CONFIGURED` ohne Schreiben.
  Ein Prozess mit dem Modul wendet an und verwirft den Auftrag.
- **Wiederanwenden (5):** P beendet im Verlustfenster den eigenen Zugriff G (`ACCESS_END` in der Ablage). Nach dem
  Restore beendet das Anwenden G mit `{ origins: [OPERATION], actors: [], unknown }`; die Kantenmenge der Quelle trägt
  `unknown`. Ein Prozess, der den Zugriff für P neu anlegt, liest sie: `FAILED` mit `CAUSES_MISSING`.
- **Einschränkungsprotokoll (6):** Nach dem Restore steht `ASSIGNMENT_END` zu Z aus. Ein Prozess mit
  `open-iam-identity` und `open-iam-provisioning`, aber ohne `open-iam-access`: Der Teilnehmer von
  `open-iam-identity` meldet `restrictionLogPending`, das Verzeichnis nennt `open-iam-access`, `PORT_NOT_CONFIGURED`;
  er nimmt den Auftrag zu Z nicht auf. Ohne `open-iam-identity` meldet kein Teilnehmer, der Port führt Einträge,
  also ebenso. Nach dem Anwenden durch einen vollständigen Prozess meldet der Teilnehmer nichts mehr, und er
  initialisiert.
- **Mitglied mit zweitem Beitrag:** Schützt eine Abbildung `x_personalnummer` weiter, bleibt die ausdrückliche
  Erlaubnis nötig, und U ist dennoch Urheber; auch mit Erlaubnis weist der Befehl ab.

## Konsequenzen

- Positiv: Die beiden Lücken schließen fail-closed; jede Ausnahme hat einen gegen alle beendenden Wege geprüften Grund.
- Bau: Stand `Protection` in `StandCauseStore` mit Fällen in `PERS-CT-29`; Vergleich vorher/nachher in
  `open-iam-provisioning` und `open-iam-identity` an den Wegen nach 2 a); `replayDeletion` von `open-iam-access`
  vereinigt in die Angebotslage.
- Negativ: Wer den Schutz eines Mitglieds beendet hat, auch als Freigebender, bekommt dieses Mitglied an der eigenen
  Identität durch keinen Prozess mehr geschrieben, auch nicht, nachdem andere es neu schützen. Der Weg bleibt eine
  Änderung durch andere. Die Anwenderdokumentation nennt das.
- Grenze, akzeptiertes Negativ: Ein Schutz, der vor der Einrichtung endete, hinterlässt keinen Träger; vor der
  Einrichtung zählte kein Urheber. Vor dem ersten Release besteht keine produktive Installation, in der das eintritt.
- Grenze, akzeptiertes Negativ: Eine Datenhaltung, die Daten eines Moduls schon vor dem Verzeichnis führte, nennt
  dieses Modul erst, wenn eine Komposition mit ihm initialisiert. Vor dem ersten Release besteht keine solche
  Installation.
- Negativ: In einer Installation mit einem Mandanten mit Einträgen im Einschränkungsprotokoll bindet jeder Prozess
  das Modul, das das Protokoll führt (heute `open-iam-identity`), weil die Initialisierung alle Mandanten prüft; die
  Aufteilung auf Prozesse ohne dieses Modul entfällt dort. Die Anwenderdokumentation nennt die Voraussetzung.
- Grenze: Das Austragen hat keine technische Sperre gegen einen anderen laufenden Prozess, der das Modul bindet und
  nach der Prüfung schreibt. Träger ist die Betreiberanleitung, die verlangt, jeden solchen Prozess vorher zu
  beenden; eine technische Sperre ist offen.
- Grenze: Direkte Commands einer Person an der eigenen Identität folgen SPEC-365 Nr. 4 c) und SPEC-348 unverändert;
  diese Entscheidung betrifft Prozessbefehle.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| `SEC-53` (l) im Durchstich | H-1: Restore mit Löschprotokoll, das ein Angebot löscht; danach legt ein Prozess aus Vs Ereignis R für U an: `FAILED` mit `CAUSES_MISSING`. Rot unter „Anwenden vereinigt nicht in die Angebotslage“ | `make e2e-embedded` |
| Einheitsfall Aktivierung | Aktivierung eines Regelpakets, die eine Eingabe eines berechneten Abgleichsmerkmals streicht: `Protection` enthält die `causes` mit `onlyBy`. Rot unter „Aktivierung vergleicht nicht“ | `make test` |
| `SEC-53` (m) im Durchstich | H-4 mit `source.remove`: `OWN_ADVANTAGE_REJECTED`; Gegenprobe mit X statt U zulässig. Rot unter „`source.remove` vereinigt nicht in `Protection`“ und „Befehl liest `Protection` nur am geschützten Mitglied“ | `make e2e-embedded` |
| Einheitsfälle der Schutzlage | je Weg aus 2 a) ein Fall, dass der Träger die `causes` enthält, wenn das Mitglied den Beitrag verlässt, und unverändert bleibt, wenn nicht; je rot unter „Weg vereinigt nicht“ | `make test` |
| Initialisierungsfall, Bindung | Eine Komposition mit `open-iam-provisioning` initialisiert und legt einen Auftrag zu O an, der Mandant führt kein `account`; Löschprotokoll mit O, Komposition ohne `open-iam-provisioning`: `InitializationFailed` `PORT_NOT_CONFIGURED` ohne Schreiben; ebenso ohne jeden Datensatz des Moduls im Mandanten und mit nicht lesbarem Verzeichnis. Gegenprobe: dieselbe Komposition initialisiert, wenn das Verzeichnis das Modul nicht nennt. Rot unter „Bindung allein nach Objekttypen“ und „Initialisierung trägt nicht ein“ | `make test` |
| Löschlauf, Verzeichnis | Mandant `DELETION_PENDING` nach `deletionDueAt`, Verzeichnis mit einem Modul außerhalb der Komposition: Der Lauf schreibt nichts, der Mandant bleibt `DELETION_PENDING`, ein Logeintrag `WARN` nennt das fehlende Modul, und `iam.tenant.erasure.pending` meldet den Mandanten; mit vollständiger Komposition wird er `DELETED`. Rot unter „Löschlauf ohne Prüfung des Verzeichnisses“ und „Auslassen ohne Signal“ | `make test` |
| Einheitsfälle Wiederanwenden | je Art der Ablage (Löschprotokoll, jede `kind` des Einschränkungsprotokolls, jede Kategorie der Vermerke, Vertrauensstand) ein Fall, dass jeder geschriebene Stand und jede Ausgabe `unknown` trägt; `ACCESS_END` im Verlustfenster mit Prozess für P: `CAUSES_MISSING`. Rot unter „Wiederanwenden mit leerem `OPERATION`“ | `make test` |
| Initialisierungsfall, Einschränkungsprotokoll | ausstehendes `ASSIGNMENT_END`, Komposition ohne `open-iam-access`: `PORT_NOT_CONFIGURED` ohne Schreiben, kein Auftrag aufgenommen; ohne `open-iam-identity` ebenso; nach dem Anwenden durch eine vollständige Komposition initialisiert sie. Rot unter „Bindung allein beim Löschprotokoll“ und „ohne führenden Teilnehmer nichts ausstehend“ | `make test` |
| Initialisierungsfall, verlangte Ports | `open-iam-identity` mit eingeschalteter Ablage ohne `DurableMarkArchive` bzw. ohne `RestrictionLogArchive`: `PORT_NOT_CONFIGURED` mit dem Namen des Ports; `open-iam-provisioning` mit registriertem `identity` ohne `IdentityDirectory` ebenso; je weitere Zeile der Aufzählung ein Fall ohne einen ihrer Ports. Rot unter „Teilnehmer nennt den Ablage-Port nicht in `requiredPorts`“ | `make test` |
| Einheitsfall im Kern, generisch | `blf-engine` mit einem Test-Teilnehmer ohne IAM, der `keepsRestrictionLog` bejaht und einen Eintrag meldet: `PORT_NOT_CONFIGURED` für ein fehlendes Modul des Verzeichnisses; Verzeichnis mit `keeps_restriction_log` und ungebundenem Port: `PORT_NOT_CONFIGURED`. Rot unter „Kern prüft einen Modul- oder Typnamen“ | `make test` |
| Austragen | Modul mit einem Datensatz in einem Mandanten: `IN_USE`, Eintrag bleibt; ohne Datensatz: `DEREGISTERED`, danach läuft der Löschlauf eines Mandanten ohne das Modul durch. Rot unter „Austragen ohne Prüfung der Tabellen“ | `make test` |
| `PERS-CT-29` | `Protection`: Vereinigen, Lesen, Ersatzmenge `OPERATION`, zwei Mandanten mit derselben Kennung | `make test` |

## Re-Evaluierungs-Trigger

SPEC-365 Nr. 4 erhält eine weitere Grundlage des Schutzes; ein Weg ändert einen Beitrag nach 2 a), ohne in dessen
Liste zu stehen; ein Angebot wird auf einem Weg außer 1 a) bis c) gelöscht; oder SPEC-401 Nr. 2 erhält eine Prüfung,
deren Grund das Kriterium nach 4 nicht trägt; oder ein Modul schreibt in die Datenhaltung, ohne Schemaressource zu
liefern oder Typen zu registrieren; oder die Ablage erhält eine weitere Art, die nach einem Restore wieder angewendet
wird; oder das Einschränkungsprotokoll erhält einen Teilnehmer außer `open-iam-identity` und `open-iam-access`;
oder ein laufender Prozess lässt sich technisch gegen das Austragen sperren.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-19 | Proposed, aus dem Nachreview der Spec-Sätze zu ADR-0130 (H-1, H-4, M-4) | slice-558 |
| 2026-12-19 | Proposed, nach dem gemeinsamen Review: Bindung nach den Datensätzen eines Moduls (Supersedes ADR-0129 teils), Aktivierung als Weg der Schutzlage, Ausschluss eigener Personen bei ihrer Bestätigung, `Bezug:` und `Schärft:` | slice-558 |
| 2026-12-19 | Proposed, Bindung nach dem Modulverzeichnis der Datenhaltung statt nach Datensätzen je Tabelle (N-H1), Löschlauf liest dasselbe Verzeichnis | slice-558 |
| 2026-12-19 | Proposed, nach dem Abgleich mit den Change Requests: Wiederanwenden aus der Ablage mit `unknown` (Supersedes ADR-0125 teils), Bindung auch beim Einschränkungsprotokoll, Austragen eines Moduls, Typregel aus ADR-0129 Nr. 7 a) gestrichen | slice-558 |
| 2026-12-19 | Proposed, nach der Nachschau: Einschränkungsprotokoll im Kern ohne IAM-Kennung über `keepsRestrictionLog`, `restrictionLogPending` und `keeps_restriction_log`, Pflicht der Ablage-Ports über `requiredPorts` (N-1), Austragen in Nr. 3, Negativ je Installation, Grenze des Austragens mit Träger | slice-558 |
| 2026-12-19 | Proposed, Formnachzug nach der Prüfung (N-5, N-6): `Schärft:` um die Aufzählung der verlangten Ports je IAM-Teilnehmer und `DurableMarkLedger`, Initialisierungsfall der verlangten Ports | slice-558 |
| 2026-12-19 | Accepted, mit den Antworten (1) Option A, Schutzlage je Mitglied, und (2) Schutz vor der Einrichtung als Negativ hingenommen | Operator |
| 2026-12-19 | Referenz-Nachzug `Schärft:`: `SPEC-446` Nr. 1 und `SPEC-301` Nr. 5 f) ergänzt, die der Diff für diese Entscheidung bewegt; Entscheidung unverändert | slice-558 |
