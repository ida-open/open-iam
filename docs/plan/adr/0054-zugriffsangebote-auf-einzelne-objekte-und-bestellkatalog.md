# ADR-0054: Zugriffsangebote auf einzelne Objekte und Bestellkatalog

**Status:** Accepted

**Datum:** 2026-12-02

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-52`](../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte),
[`LH-FA-39`](../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung),
[`LH-FA-02`](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[`LH-FA-38`](../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog),
[`LH-FA-42`](../../../spec/lastenheft.md#lh-fa-42--rezertifizierung),
[`LH-FA-43`](../../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte),
[`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[`LH-QA-37`](../../../spec/lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e),
[ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md),
[ADR-0043](0043-eigene-autorisierung-mit-ausgelieferter-policy.md), [ADR-0045](0045-aenderungen-zu-eigenen-gunsten.md),
[ADR-0046](0046-urheber-und-prozessbefehle.md),
[ADR-0049](0049-vertraege-fuer-mitwirkende-module-organisation-und-dienstidentitaeten.md),
[ADR-0053](0053-genehmigungsstufen-und-vertretung.md)

**Schärft:** [`ARC-075`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-077`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-079`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-080`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-081`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-109`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-110`](../../../spec/architecture.md#1-komponenten-übersicht),
[`LH-FA-52.a`](../../../spec/specification.md#lh-fa-52a--zugriffsangebote-und-zugriff-auf-einzelne-objekte),
[`SPEC-312`](../../../spec/specification.md#spec-312--rezertifizierung),
[`SPEC-313`](../../../spec/specification.md#spec-313--berechtigungsberichte),
[`SPEC-413`](../../../spec/specification.md#spec-413--auswahl-der-beantragbaren-rollen),
[`SPEC-415`](../../../spec/specification.md#6-externe-verträge),
[`SPEC-423`](../../../spec/specification.md#spec-423--zugriffsangebote-definition-und-freigabe),
[`SPEC-424`](../../../spec/specification.md#spec-424--zugriffe-schutz-der-beziehung-verantwortliche-des-zielobjekts-und-befristung),
[`SPEC-425`](../../../spec/specification.md#spec-425--zugriffsanfragen-auf-einzelne-objekte),
[`SPEC-426`](../../../spec/specification.md#6-externe-verträge),
[`SPEC-427`](../../../spec/specification.md#6-externe-verträge)

## Kontext

[`LH-FA-52`](../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte) lässt neben Rollen den
Zugriff auf ein einzelnes Objekt beantragen, etwa die Mitarbeit in einem Projekt. Der Zugriff ist eine Beziehung des
Objektmodells, aus der Rechte, Konten und Zuordnungen wie aus jeder Beziehung folgen. Beziehungen entstehen auf vielen
Wegen: Objekt- und Relationsports, Regelkatalog, Prozesse, Läufe. Braucht das Angebot eine Genehmigung, darf keiner
dieser Wege sie ohne Anfrage anlegen.
[`LH-FA-39`](../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) m) verlangt dazu einen
Bestellkatalog, der genau das nennt, was bei gleichem Stand beantragbar ist, ohne Leserechte auf Rollen, Angebote oder
Zielobjekte vorauszusetzen.

Entscheidungsdruck: Liegt die Genehmigungspflicht nur im Antragsweg, umgeht jeder andere Schreibweg sie. Weicht der
Katalog von der Prüfung des Antrags ab, bietet er Abzuweisendes an oder verbirgt Zulässiges.

## Entscheidung

Wir wählen **den Zugriff als Beziehung des Objektmodells, die ein freigegebenes Zugriffsangebot in `open-iam-access` mit
einer Zugriffsschranke auf jedem Weg schützt, beantragt über die Zugriffsanfrage der Governance, und den Bestellkatalog
als Abfrage, die je Eintrag die Prüfung des Antrags ausführt**.

1. **Angebot als verwaltetes Objekt.** Je Mandant und Beziehungsart höchstens eines; jede Änderung wird wie eine
   Rollenänderung erst mit der Freigabe durch eine zweite Person wirksam und ist kein Ziel allgemeiner Schreibwege
   ([`SPEC-423`](../../../spec/specification.md#spec-423--zugriffsangebote-definition-und-freigabe)).
2. **Zugriffsschranke.** Jedes Anlegen einer angebotenen Beziehungsart, das nicht aus der Ausführung einer Anfrage, der
   Zeitsteuerung oder der ersten Aktivierung kommt, prüft das Framework in der Transaktion. Je Zugriff führt es Herkunft
   und Gültigkeit neben der Beziehung
   ([`SPEC-424`](../../../spec/specification.md#spec-424--zugriffe-schutz-der-beziehung-verantwortliche-des-zielobjekts-und-befristung)).
3. **Verantwortliche des Zielobjekts.** Sie sind die über eine im Angebot benannte Beziehungsart Verbundenen. Wer sie
   gesetzt hat, wird festgehalten und entscheidet nicht über Anfragen zu dem Objekt.
4. **Dieselbe Anfrage.** Anfragen auf Zugriffe sind Zugriffsanfragen mit Angebot und Zielobjekt, mit denselben
   Zuständen, Stufen und Vertretungen ([ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md),
   [ADR-0053](0053-genehmigungsstufen-und-vertretung.md)), auch mit deren Ende durch eine Sicherheitssperre; Anfrage und
   Beziehung ändern sich gemeinsam oder gar nicht. Jede Anfrage braucht die Zustimmungen aller Stufen, auch auf ein
   Angebot ohne Genehmigungskennzeichen; das Kennzeichen betrifft allein das direkte Anlegen
   ([`SPEC-425`](../../../spec/specification.md#spec-425--zugriffsanfragen-auf-einzelne-objekte)).
5. **Eigene Vorteile.** Antrag und Zustimmung prüfen die vorgesehene Beziehung
   ([ADR-0045](0045-aenderungen-zu-eigenen-gunsten.md)). Für Zustimmende und von ihnen Vertretene ist allein eine
   hinzukommende Erlaubnis an der begünstigten Identität selbst und ihren Attributen oder für genau diese Beziehung kein
   Vorteil, nicht das Recht an anderen Beziehungen der Identität; entfallende Verbote und neu verlangte Konten oder
   Zuordnungen werden bei der ausgelieferten Policy abgewiesen; mit einer eigenen Policy entfällt diese Prüfung
   ([ADR-0045](0045-aenderungen-zu-eigenen-gunsten.md) Nr. 4). Beim Antrag auf Entzug zählt die antragstellende Person
   wie beim direkten Entfernen, bei einer Änderung des Angebots die vorschlagende wie bei einer Rollenänderung
   ([`SPEC-423`](../../../spec/specification.md#spec-423--zugriffsangebote-definition-und-freigabe) Nr. 3 c)).
6. **Bestellkatalog ohne eigenen Bestand.** Die Governance prüft je Kandidat mit derselben Funktion wie der Antrag, in
   dessen Reihenfolge und ohne zu schreiben. Er nennt nur die dafür festgelegten Angaben, den Stand einer anderen Person
   nur mit Leserecht, und liefert Seiten ohne Teilergebnis
   ([`SPEC-413`](../../../spec/specification.md#spec-413--auswahl-der-beantragbaren-rollen)).

## Verglichene Alternativen

Für den Zugriff:

| Option | Pro | Contra |
|---|---|---|
| **A — Beziehung des Objektmodells mit Angebot und Zugriffsschranke (gewählt)** | Rechte, Konten und Berichte folgen aus der Beziehung wie bisher; die Schranke gilt auf jedem Weg | Die Schranke liegt an jedem Schreibweg von Beziehungen; neben der Beziehung steht ein Datensatz zu führen; ältere Beziehungen haben keinen |
| B — Je Zielobjekt eine Rolle | Anfrage, Schranke und Rezertifizierung bestehen schon | Der Rollenkatalog wächst mit den Objekten, jede Rolle braucht Freigabe und Verantwortliche, und die Beziehung des Objektmodells bliebe daneben bestehen |
| C — Zuweisung einer Rolle mit Zielobjekt als Parameter | Ein Katalog für beides | Rechte folgten aus der Zuweisung statt aus der Beziehung, entgegen [`LH-FA-52`](../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte) |
| D — Genehmigung als Prozess, der die Beziehung anlegt | Kein neuer Datensatz | Direktes Anlegen bliebe offen, und die Genehmigung hinge an einer änderbaren Definition |
| E — Nichts tun: die Anwendung baut Verfahren und Schutz | Kein Umfang im Framework | [`LH-FA-52`](../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte) ist Abnahmegegenstand; ein Schutz außerhalb des Frameworks erreicht Prozesse und Regelkatalog nicht |

Für die eigenen Vorteile der Zustimmenden:

| Option | Pro | Contra |
|---|---|---|
| **A — Eng begrenzte Ausnahme für begünstigte Identität und diese Beziehung (gewählt)** | Eigentümer können genehmigen, obwohl sie dadurch das Mitglied lesen dürfen; Gewinne an anderen Objekten weisen bei der ausgelieferten Policy ab | Wer zustimmt, kann an der begünstigten Identität auch ändernde Rechte gewinnen |
| B — Keine Ausnahme | Eine Regel für alle Änderungen | Jedes Modell, das Verantwortlichen Rechte an Mitgliedern gibt, machte die Genehmigung unmöglich, entgegen [`LH-FA-52`](../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte) c) |
| C — Zugriffsanfragen nicht prüfen | Keine Auswertung beim Entscheiden | Eine Zustimmung könnte Rechte an anderen Objekten verschaffen, entgegen [`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) h) |

Für den Bestellkatalog:

| Option | Pro | Contra |
|---|---|---|
| **A — Abfrage mit der Prüffunktion des Antrags (gewählt)** | Katalog und Annahme stimmen bei gleichem Stand überein; nichts ist nachzuführen | Ein Abruf kann alle restlichen Kandidaten prüfen; eine Grenze ihrer Zahl gibt es nicht |
| B — Geführter Katalogbestand je Person | Schnelle Abrufe | Er veraltet mit jeder Änderung von Policy, Beziehung und Zuweisung und nennt dann Abzuweisendes |
| C — Alle Rollen und Angebote zeigen, der Antrag weist ab | Einfach | Widerspricht [`LH-FA-39`](../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) m) und legt mehr offen |

## Konsequenzen

- Positiv: Eine genehmigungspflichtige Beziehung entsteht nur über eine Anfrage, auch nicht durch Regelkatalog oder
  Prozess.
- Positiv: Rezertifizierung, Berichte, Austritt und Löschen erfassen Zugriffe wie Zuweisungen.
- Negativ: Funktionstrennung gibt es für Angebote nicht.
- Negativ: Beziehungen aus der Zeit vor dem Angebot bleiben ohne Datensatz, und wer deren Verantwortliche gesetzt hat,
  ist unbekannt und nicht ausgeschlossen.
- Negativ: Das Beenden hängt an der Zeitsteuerung; bis zum Lauf wirkt die Beziehung weiter.
- Negativ: Aus dem Fehlen eines Katalogeintrags folgt, was ein Antrag ergäbe, und wer beantragen darf, sieht die
  Anzeigeangabe der Zielobjekte ohne Leserecht.
- Folgepflicht: Ein neuer Weg, der Beziehungen anlegt, führt die Zugriffsschranke; eine neue Prüfung des Antrags gilt
  auch im Katalog.

**Hingenommene Bedrohungen und Folgen.** Die Grenze ist die genannte Komponente aus `Schärft:`.

| Bedrohung bzw. Folge | Grenze | Warum tragbar | Erneut prüfen, wenn |
|---|---|---|---|
| Zwei nicht als dieselbe Person erkennbare Identitäten eines Menschen und ein Antragsteller ohne zugeordnete Identität, den ein Zustimmender selbst bedient, erfüllen die Zwei-Personen-Regel eines Zugriffs (`THR-056`) | `ARC-109` | Personen erkennt das Framework allein über seine Zuordnung ([ADR-0048](0048-zuordnung-der-principals-zweite-person-und-startzustand.md)); jeder Zugriff steht mit Antragsteller und Zustimmenden im Audit | so ein Zugriff ohne zweiten Menschen entsteht (Messgröße: ein Fall) |
| Wer zustimmt, kann an der begünstigten Identität auch ändernde Rechte gewinnen (`THR-056`) | `ARC-109` | Ohne die Ausnahme machte jedes Modell, das Verantwortlichen Rechte an Mitgliedern gibt, die Genehmigung unmöglich; Gewinne an anderen Objekten werden bei der ausgelieferten Policy abgewiesen | ein so gewonnenes Recht zu Lasten der begünstigten Identität genutzt wird (Messgröße: ein Fall) |
| Bei Beziehungen aus der Zeit vor dem Angebot ist unbekannt, wer die Verantwortlichen gesetzt hat; diese Person ist nicht ausgeschlossen (`THR-056`) | `ARC-109` | Für diese Beziehungen führt das System keine Herkunft; für Setzungen seit dem Angebot gilt der Ausschluss | eine so nicht ausgeschlossene Person zu eigenen Gunsten entscheidet (Messgröße: ein Fall) |
| Offenlegung über den Bestellkatalog: Aus dem Fehlen eines Eintrags folgt, was ein Antrag ergäbe, und wer beantragen darf, sieht die Anzeigeangabe der Zielobjekte ohne Leserecht (`THR-054`) | `ARC-110` | Der Katalog nennt nur zulässige Einträge mit festen Feldern, den Stand einer anderen Person allein mit Leserecht, und nicht vorhandene Einträge gelten wie leere, ohne Hinweis auf unzulässige oder ihre Zahl; die Auskunft geht nicht über die des Antrags hinaus, den dieselbe Funktion prüft | ein Abruf nennt einer Person, was sie weder lesen noch beantragen darf (Messgröße: ein Fall), oder ein Auftraggeber verlangt, dass auch die Anzeigeangabe ohne Leserecht nicht erscheint |

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Governance-E2E | `GOV-E2E-028` bis `GOV-E2E-033` und `GOV-E2E-035` ([`SPEC-317`](../../../spec/specification.md#spec-317--governance-e2e-szenarien-und-gates)): Katalog, Angebot, Zugriff, direktes Anlegen, Verantwortliche und eigene Vorteile | `make governance-e2e-embedded`, `make governance-e2e-distributed` |
| Security-Negativtests | `SEC-64` (Katalog als Auskunft) und `SEC-67` bis `SEC-69` (Genehmigung, Genehmigende und Ausnahme) ([`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- das Lastenheft Funktionstrennung über Angebote, Zugriffe auf Teilbäume, Beziehungen ohne Identität oder Gegenstände
  außerhalb des Objektmodells verlangt;
- eine genehmigungspflichtige Beziehung ohne Anfrage entsteht (Messgröße: ein Fall);
- Katalog und Annahme eines Antrags bei gleichem Stand abweichen, oder das Blättern die Zielwerte nach
  [`LH-QA-05`](../../../spec/lastenheft.md#lh-qa-05--api-performance) verfehlt;
- eine Bedingung der Spalte „Erneut prüfen, wenn“ unter den hingenommenen Bedrohungen und Folgen eintritt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-28 | Proposed | — |
| 2026-12-02 | Nachzug nach Durchsicht, weiter Proposed: Zeile „Offenlegung über den Bestellkatalog“ unter den hingenommenen Bedrohungen mit Trigger; die Abweisung von Gewinnen an anderen Objekten gilt „bei der ausgelieferten Policy“, denn mit eigener Policy entfällt die Rechteprüfung ([ADR-0043](0043-eigene-autorisierung-mit-ausgelieferter-policy.md) Nr. 5) | Review-Report [`2026-12-02-adr-annahme-wave-002.md`](../../reviews/2026-12-02-adr-annahme-wave-002.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-02 | Nachzug nach Review des Pakets, weiter Proposed: Nr. 5 nennt „bei der ausgelieferten Policy“ wie Option A und die Zeile zu `THR-056`; Bezug nennt [ADR-0043](0043-eigene-autorisierung-mit-ausgelieferter-policy.md) | Review-Report [`2026-12-02-adr-paket-governance.md`](../../reviews/2026-12-02-adr-paket-governance.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-03 | Accepted nach Freigabe des Operators | — |
