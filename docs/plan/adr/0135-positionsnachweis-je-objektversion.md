# ADR-0135: Positionsnachweis je Objektversion

**Status:** Accepted

**Datum:** 2026-12-20

**Autor:** Codex (Architect)

**Bezug:** [LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[LH-FA-21](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[ADR-0098](0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md).

**Schärft:** [SPEC-401](../../../spec/specification.md#spec-401--befehle-eines-prozesses) Nr. 4 g),
[SPEC-440](../../../spec/specification.md#spec-440--objekt--und-relationsports) Nr. 2 d),
[SPEC-441](../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) Nr. 4 f).

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Eine Aktualisierung kann das pseudonymisierte Attribut P mit gleicher gespeicherter Form erneut setzen oder
allein seinen Nachbarn Q ändern. In beiden Fällen kann der Datensatz für P vor und nach der Mutation gleich
aussehen. Ein späterer Prozess, der P liest, muss die Fremdherkunft dieser Version im ersten Fall berücksichtigen.
Im zweiten Fall verfolgt er die bisherige Herkunft von P. Die Standwahl beeinflusst sowohl die Prüfung auf
eigene Vorteile als auch die Wiederwahl eines verlassenen Zweigs.

Die Versionsherkunft bindet Urheber und Ereignis an die Version. Bei einem Prozessbefehl trägt sie zusätzlich
die Grundlage der Feldwirkung. Das gewöhnliche Objekt-Update hat keinen solchen Prozessbeleg. Der Urheberträger
je Stand wächst auch bei gleich gebliebenen Werten und ist zudem bestätigbar. Das Ereignis `ObjectChanged.v2`
nennt Typ und Änderungsart und die Outbox darf bereinigt werden. Keine dieser Quellen unterscheidet die beiden
Verläufe für eine bestimmte Version zuverlässig.

## Entscheidung

1. Jeder Schreiber einer neuen Objektversion bindet die vollständige Menge fachlich geänderter Attributkennungen
   an ihre Herkunft. Maßgeblich ist die wirksame Mutation. Die Menge entsteht unabhängig vom Feldbeleg eines
   Prozessbefehls. Bei `APPLY_COMMAND` nach `ObjectChanged.v2` decken die beim gewählten `apply` geprüften
   Feldbelege die Menge genau ab, auch wenn eine andere Instanz die Version liest.
   Unter einem anderen Auslöser und aus einer Activity gilt der bestehende
   `execute`-Vertrag. Die Positionsmenge beschreibt auch hier die fachliche Wirkung. Was der Framework-Kontext
   an Eingaben und Urhebern erfasst, folgt bei einer Activity SPEC-402 Nr. 7 e) und f).
2. Version, Positionsmenge, weitere Herkunft und ein zugehöriger Outbox-Eintrag gehören derselben Transaktion an.
   Die Menge überlebt die Bereinigung der Outbox und entfällt mit der Historie. Kennungen genügen auch beim
   Entfernen eines Attributwerts. Es werden weder Klarwerte noch Pseudonyme oder Gleichheitsformen dupliziert.
3. Der Herkunftsport unterscheidet bei der Lesung eine vollständige leere Menge, eine vollständige nichtleere
   Menge, eine Bestandsherkunft ohne Positionsmenge und eine Version ohne Herkunft. Es gibt keine nachträgliche
   Ableitung einer angeblich vollständigen Menge aus gleichen Pseudonymformen. Nur eine für die Entscheidung
   erforderliche und anderweitig unbelegte Herkunft führt zum festgelegten Fehlerabschluss.
4. Die zusätzliche Menge konkretisiert die dauerhafte Herkunft nach
   [ADR-0098](0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 1, 2 und 7.
   Kandidatenwahl, Rückwechselgrenze und Fehlerfolgen folgen weiterhin dieser Entscheidung und der Spezifikation.

## Verglichene Alternativen

| Wahl | Auswirkung auf die zwei Verläufe |
|---|---|
| Vollständige Positionsmenge mitschreiben | Beide Verläufe bleiben unterscheidbar, auch nach Outbox-Bereinigung. |
| Alle gleichen Pseudonymformen als Änderung werten | Auch beim alleinigen Schreiben von Q bekäme P die fremden Urheber. |
| Gleiche Formen übergehen | Die erneute Nennung von P verlöre ihre fremde Herkunft. |
| Bei jeder gleichen Form abbrechen | Auch ein nachweislich unberührter Nachbar könnte den Prozess beenden. |

## Konsequenzen

Alle versionserzeugenden Schreibpfade und Speicheradapter müssen den erweiterten Herkunftsport tragen.
Der Lesevertrag bleibt für Bestandsdaten auswertbar. Der öffentliche Port unterliegt der Kompatibilitätsprüfung
nach [LH-FA-21](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität).
Ob ein API-Bruch vorliegt, ist am konkreten API-Diff zu prüfen. Für einen Bruch gelten die dort vorgeschriebene
Versionsentscheidung und die gemeinsamen Freigaben vor dem Release.

## Fitness Function

| Prüfung | Beobachtung | Make-Target |
|---|---|---|
| Anlage mit und ohne Attribute, Update und Entfernen | Menge enthält genau die angelegten, geänderten oder entfernten Attributkennungen. Ein gewöhnlicher gleicher Wert und ein ungenannter Nachbar fehlen. Ein Vorgang ohne neue Version legt keinen Beleg an. | `make test` |
| Eigener und fremder `APPLY_COMMAND` nach SPEC-401 Nr. 4, reguläres Update | P bei gleicher Pseudonymform erneut gesetzt oder allein Q geändert. Die Historie unterscheidet die Mengen. Ein fehlender erforderlicher Prozessfeldbeleg bei belegter Berührung löst den Fehlerpfad aus. | `make test` |
| Activity mit zwei Parametern, die über `execute` P setzt | Der Aufruf gelingt. Die neue Version belegt P als geänderte Position. Die fehlende Zuordnung der vom Activity-Code verwendeten Eingabe zu P verhindert das Schreiben nicht. | `make test` |
| Speichervertrag | Fehlende Bestandsherkunft, Bestandsherkunft ohne Menge, leere und nichtleere Menge sind unterscheidbar. Rollback, Mandantentrennung und Löschung bleiben erhalten. | `make contract-test` |
| Festgeschriebene Fremdversion mit gleicher Form | Nach Bereinigung der Outbox ist die Menge über den Herkunftsport lesbar. Die für den Branch relevante Fremdänderung und die alleinige Änderung des Nachbarn bleiben nach erneutem Lesen unterscheidbar. | `make integration-test`, `make e2e-embedded` |
| Bestandsherkunft ohne Positionsmenge, lesbares P mit gleicher Pseudonymform und gültigem Feldbeleg eines Fremdprozesses für P | Der Schritt führt die Standwahl aus. N enthält die belegten Fremdurheber von P. Allein eine fehlende Mengenangabe löst kein `PROVENANCE_MISSING` aus. | `make test` |
| Erforderliche Herkunft bleibt bei Bestandsversion ungeklärt | Der Schritt endet mit `FAILED`, `EVALUATION_ERROR` und wertfreiem Audit `PROVENANCE_MISSING`. Es entstehen weder Befehl, Erfolgsaufzeichnung noch Folgeinstanz. Die belegte Nichtberührung lässt den Schritt fortfahren. | `make test` |

## Re-Evaluierungs-Trigger

Ein versionserzeugender Schreiber kann die fachlich geänderten Positionen vor dem Commit nicht vollständig
bestimmen, oder die Historie soll eine Positionsart außerhalb der Attributkennungen belegen.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-20 | Proposed | `slice-545` |
| 2026-12-20 | Accepted. Der Operator nimmt die Entscheidung an und gibt die Spezifikation in Fassung R2 frei. | [Design-Review](../../reviews/2026-12-20-slice-545-positionsnachweis-spec-review.md) und [Nachschau](../../reviews/2026-12-20-slice-545-positionsnachweis-spec-nachschau.md) |
