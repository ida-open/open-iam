# ADR-0225: Der Connector belegt sein Leserecht, bevor ein Lesen als Tatsache gilt

**Status:** Accepted

**Datum:** 2026-12-24

**Autor:** Claude (Architect)

**Supersedes:** [ADR-0170](0170-zugangsdaten-einer-zielbindung-durch-den-betreiber.md), allein unter „Durchdacht“ zum
fehlenden Leserecht die Worte „wo das Ziel es erkennen lässt; den Rest fängt Nr. 8 ab“ und den Satz „Verbirgt ein Ziel
einzelne Mitglieder still, sendet die Bibliothek einen offenen Entzug trotzdem; gleiche Leserechte bleiben
Betreiberpflicht.“ Dazu in der Zeile `PTC-CT-09` die Worte „soweit das Ziel das erkennen lässt“, soweit das Ziel Inhalte
verschweigt. Alles Übrige gilt fort, auch Nr. 8 der Entscheidung.

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f), h) und i),
[LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) a),
[ADR-0195](0195-nicht-nachgewiesene-operationen-in-der-zielbindung.md) — bleibt; Folge eines fehlenden Nachweises,
[ADR-0219](0219-nicht-deklarierten-inhalt-einer-ressource-melden.md) — bleibt; `UNDETERMINED` bei nicht deklariertem
Inhalt

**Schärft:** [SPEC-678](../../../spec/specification.md#spec-678--connector-vertrag-der-bibliothek) Nr. 1,
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek) (`PRV-CT-220`, `PTC-CT-09`,
`PTC-CT-31`, `PTC-CT-36`, Gründe für `notApplicable`),
[SPEC-057](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel) (SEC-540),
[SPEC-113](../../../spec/specification.md#spec-113--stride-risikoregister) (THR-519)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Darf das Konto des Connectors etwas nicht lesen, lassen manche Ziele es in der Antwort einfach weg. An SR Linux 26.3.3
hat eine Fachdomäne das für ein einzelnes Feld gemessen: kein Fehler, kein Hinweis. Für einen ganzen Eintrag ist es
nicht gemessen.

Das Weggelassene sieht aus wie entfernt. Die Bibliothek stützt darauf ihre wichtigsten Aussagen: Ein Entzug ist erfüllt,
eine Ressource fehlt, der Bestand ist vollständig. Bisher verlangt der Vertrag `UNREADABLE` nur, wenn der Connector das
fehlende Recht erkennt.

**Technik oder Zusage:** Technik.
[LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) a) verlangt schon eine
nachgewiesene Abwesenheit und wertet nicht sicher Bestimmbares als mehrdeutig.

**Bedrohung:** Ein Entzug gilt als erledigt, während der Zugang im Ziel weiter besteht.

## Entscheidung

Wir wählen: **Außer für `iam` nennt der Connector eine Ressource, ihre Abwesenheit und einen vollständigen Bestand nur,
wenn für dieses Lesen belegt ist, dass sein Konto alles Deklarierte lesen darf. Sonst meldet er `UNREADABLE`.**

1. **Drei Wege.** Das Ziel sagt zu, ein Lesen ohne Recht abzuweisen oder zu kennzeichnen, oder es kennt unterhalb des
   Zugangs keine Leserechte, oder der Connector fragt die Rechte ab, die für sein angemeldetes Konto gelten.
2. **Verborgene Regeln.** Kann das Ziel dem Konto eine Regel über sich selbst verschweigen, trägt die Abfrage nichts.
3. **Je Lesen.** Der Beleg gehört zu demselben Lesestand, oder der Connector fragt davor und danach und erhält dasselbe.
   Er gilt nicht für das nächste Lesen, auch nicht in derselben Session.
4. **Nicht Deklariertes.** Fehlt der Beleg allein dafür, bleibt das Ergebnis, und `undeclared` ist `UNDETERMINED`.
5. **Bestand.** Fehlt der Beleg allein dafür, dass alle Objekte gezeigt sind, bleiben die gezeigten nutzbar, und der
   Bestand gilt als unvollständig.
6. **Ohne bestandenen Fall `PTC-CT-36`** gelten die Operationen der Klasse als nicht nachgewiesen, und kein Lesen dieser
   Klasse zählt.

## Zur Annahme durch den Operator

**Anforderung (Lastenheft):** keine Änderung.

**Frage 1, Technik:** Manche Geräte lassen beim Lesen einfach weg, was unser Konto nicht sehen darf. Dann sieht ein noch
bestehender Zugang aus wie entfernt. Soll der Connector bei jedem Lesen belegen müssen, dass er alles Nötige sehen darf?

- **Ja (Empfehlung):** Ein Entzug gilt nie als erledigt, nur weil das Gerät etwas verschweigt. Der Preis:
  - Fehlt dem Konto ein Leserecht, wird an den betroffenen Einträgen nichts geändert, auch kein Zugang entzogen. **Der
    Zugang bleibt im Gerät so lange offen;** das wird gemeldet.
  - Ist das Recht wieder da, läuft es nicht von selbst weiter. Eine berechtigte Person muss jeden angehaltenen Auftrag
    wieder freigeben.
  - Geräte, an denen sich das nicht belegen lässt, kann das System nicht verwalten. War ein solches Gerät schon
    angebunden, müssen zwei Personen die Bindung stilllegen, und jemand muss die Zugänge am Gerät selbst entfernen.
  - Jedes Lesen kostet bei manchen Geräten ein bis zwei Abfragen mehr.
  - Für IAM-Ziele wie LDAP gilt die Regel noch nicht, siehe Frage 2.
- **Nein:** Alle Geräte lassen sich anbinden. Fehlt ein Leserecht, kann ein bestehender Zugang als entzogen gelten, und
  niemand merkt es.

**Frage 2, Technik:** Bei Keycloak prüft unser Connector seine Rechte schon. Bei allen anderen geplanten IAM-Zielen,
also SCIM, LDAP, Active Directory, Datenbanken und Cloud-Diensten, ist dieselbe Lücke offen. Sollen wir sie klären,
bevor der erste dieser Connectoren gebaut wird?

- **Ja (Empfehlung):** Ein kleiner Slice kommt vor diese fünf. Sie beginnen etwas später.
- **Nein:** Die Connectoren entstehen ohne diese Prüfung und müssen später geändert werden. Bis dahin kann ein Entzug
  dort zu Unrecht als erledigt gelten.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Wie bisher: `UNREADABLE` nur, wenn erkannt | Nichts zu bauen | Entzug und Abwesenheit können falsch bestätigt werden |
| B — Beleg einmal je Session | Weniger Abfragen | Eine Session umfasst Lesen, Schreiben und erneutes Lesen; eine engere Rolle dazwischen fällt nicht auf |
| C — Jeden Entzug senden, auch wenn das Lesen nichts zeigt | Entzieht auch Verschwiegenes, soweit das Ziel es annimmt | Kein Nachweis der Wirkung; Anlage, Abweichung, Übernahme und Bestand bleiben falsch |
| D — Leserecht allein als Pflicht des Betreibers | Einfach | Niemand bemerkt den Verstoß |
| **E — Beleg je Lesen, sonst `UNREADABLE` (gewählt)** | Schließt alle Folgen an einer Stelle | Zusätzliche Abfragen; Ziele ohne Beleg bleiben ausgeschlossen |

## Konsequenzen

- Positiv: Entzug, Löschen, Anlage, Abweichung, Übernahme, Bestandslauf und Stilllegung brauchen keine eigene Regel.
- Negativ, akzeptiert: Wird das Leserecht enger, steht auch ein Entzug still, und der Zugang bleibt offen. Er wird
  gemeldet. Ist das Recht wiederhergestellt, gibt eine berechtigte Person den Auftrag mit `RESUME` wieder frei. Das
  Anhalten verlangt schon
  [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) a).
- Negativ, akzeptiert: Ein Recht, das zwischen den beiden Abfragen entzogen und wieder erteilt wird, bleibt unbemerkt.
  Dafür sind zwei Änderungen innerhalb eines einzigen Lesens nötig.
- Grenze: `iam` ist nicht erfasst. Keycloak prüft seine Rollen vor jedem Aufruf (SPEC-220 Nr. 9). Für jedes andere
  Ziel der Fachdomäne `iam` prüft kein Vertragsfall, ob es Felder, Zuordnungen oder Konten verschweigt. Das ist offen
  und zu klären, bevor der erste dieser Connectoren gebaut wird.

## Fitness Function

| Mutation | Rot in | Target |
|---|---|---|
| Connector nennt `ABSENT` für ein verschwiegenes Objekt | `PTC-CT-36` (c) | `make contract-test` |
| Connector nennt `FOUND` ohne das verschwiegene Feld oder Mitglied | `PTC-CT-36` (a), (b) | `make contract-test` |
| `complete` wahr trotz verschwiegenem Objekt | `PTC-CT-36` (d) | `make contract-test` |
| Beleg je Session gemerkt | `PTC-CT-36` (g) | `make contract-test` |
| Rechte allein vor dem Lesen abgefragt | `PTC-CT-36` (h) | `make contract-test` |
| Ganze Liste ohne das verschwiegene Mitglied geschrieben oder `APPLIED` gemeldet | `PTC-CT-36` (i) | `make contract-test` |
| Fehlende Regel gilt als erlaubt | `PTC-CT-36` (f) | `make contract-test` |
| `UNREADABLE` erfüllt einen Entzug | `PRV-CT-220`, Verschwiegenes Objekt | `make contract-test` |
| Unvollständiger Lauf belegt Abwesenheit | `PRV-CT-220`, Bestandslauf | `make contract-test` |
| Fehlender Nachweis ohne Folge | `PRV-CT-220`, Ohne Nachweis | `make contract-test` |

## Re-Evaluierungs-Trigger

- Eine Fachdomäne meldet ein Ziel, an dem keiner der drei Wege möglich ist.
- Ein Betreiber meldet, dass die zusätzlichen Abfragen einen Bestandslauf oder ein Gerät überlasten.

Ort: Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-24 | Proposed, Anlass ist eine Frage von Open NET | — |
| 2026-12-24 | Nach Review ergänzt: dritter Weg, Ergebnis in `apply`, Grenze bei `iam`, Folgen für den Betreiber | Review vom 2026-12-24; der Verweis verfällt mit seinem Ziel |
| 2026-12-24 | Accepted durch den Operator; Index führt ADR-0170 als teils abgelöst durch 0225 | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-0225`.
