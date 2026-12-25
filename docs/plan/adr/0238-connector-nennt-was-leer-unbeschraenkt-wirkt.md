# ADR-0238: Der Connector nennt, was leer unbeschränkt wirkt

**Status:** Accepted

**Datum:** 2026-12-25

**Autor:** Claude (Architect)

**Supersedes:** [ADR-0235](0235-mehrere-werte-je-feld-einer-ressource.md) teilweise: in Entscheidung Nr. 8 der Ort der
Angabe (Beschreibung des Connectors); [ADR-0236](0236-schutzmassnahme-oeffnet-keinen-zugang.md) teilweise: die
Konsequenz „Eine falsche Angabe erkennt die Bibliothek nicht“ für leere Felder und Mitglieder, ebenso der gleiche Satz
in [ADR-0171](0171-entfernen-das-einen-zugang-erweitert.md) unter „Vergessene oder falsche Angabe“; ferner allein für
ein strengeres `removalGrants` oder `memberRemovalGrants` die Bedingung „unveränderte Klasse“ bei offenen Ressourcen aus
[ADR-0169](0169-abloesung-und-stilllegung-einer-zielbindung.md) (Entscheidung Nr. 4 und Nr. 7, Grund (1)),
[ADR-0171](0171-entfernen-das-einen-zugang-erweitert.md) und [ADR-0236](0236-schutzmassnahme-oeffnet-keinen-zugang.md)
(Folge für Bindungen)

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) d), e), i), j) und
l), [ADR-0154](0154-connector-identitaet-und-version-in-der-zielbindung.md),
[ADR-0177](0177-vertragsmodul-und-konfiguration-des-connectors.md),
[ADR-0195](0195-nicht-nachgewiesene-operationen-in-der-zielbindung.md) — bleiben

**Schärft:** [SPEC-678](../../../spec/specification.md#spec-678--connector-vertrag-der-bibliothek) Nr. 1 und Nr. 2,
`SPEC-675` Nr. 5 a), Nr. 5 b) und Nr. 7 b), `SPEC-681`, `SPEC-682` (`PRV-CT-76`, `PRV-CT-227`, `PTC-CT-01`)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Bei manchen Zielen heißt ein leeres Feld „alle“. Die Fachdomäne gibt mit `removalGrants` an, ob ein Entfernen öffnet.
Ob das Ziel ein leeres Feld so versteht, weiß der Connector; bisher steht es nur in seiner Beschreibung als Text.
Niemand vergleicht beides. Steht dort „alle“ und gibt die Fachdomäne `NEVER` an, leert die Bibliothek das Feld sofort,
auch unter einer Sperre und auch für eine Schutzmaßnahme, und öffnet damit den Zugang für alle.

**Technik oder Zusage:** Technik, das Lastenheft bleibt unverändert.
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i) verlangt, dass Garantien des
Connectors dokumentiert und nachgewiesen sind und dass nicht sicher bestimmbare Änderungen abgewiesen werden. Nach j)
legt die Fachdomäne fest, ob ein Entfernen öffnet; das bleibt so: Die Bibliothek ändert ihre Angabe nicht, sie nimmt
allein eine Bindung nicht an, in der sie dem Ziel widerspricht. d) bleibt: Der Connector beschreibt das Ziel und
entscheidet nichts Fachliches.

## Entscheidung

Wir wählen: **Der Deskriptor nennt je Feld und für die Mitglieder, was leer im Ziel gilt, und die Bibliothek weist eine
Bindung ab, die dem widerspricht.**

1. **Form.** `fields` in `ConnectorClass` ist eine Liste aus `ConnectorField { name, whenEmpty }`; für die Mitglieder
   gibt es `membersWhenEmpty`. Werte: `UNRESTRICTED`, `NOT_UNRESTRICTED`, `UNKNOWN`. Beide sind anzugeben, ohne
   Voreinstellung.
2. **„Weiß nicht“ ist erlaubt und zählt wie „unbeschränkt“.** Es wird nie still zu „nein“.
3. **Abweisung beim Vorlegen** mit `SCHEMA_VALIDATION_FAILED`, wenn die Klasse `NEVER` angibt, der Connector das Öffnen
   aber nicht ausschließt. Der Code ist vorhanden; der Fehler liegt in der Angabe der Klasse, und dort wird er behoben.
4. **Auch Felder ohne `grants`.** Eine Einschränkung auf bestimmte Quellen gewährt nichts, ihr Wegfall öffnet trotzdem.
   Gerade dort fällt ein falsches `NEVER` niemandem auf.
5. **Strenger ist immer erlaubt.** `LAST` und `ALWAYS` nimmt die Bibliothek bei jeder Angabe des Connectors an.
6. **Ausgenommen** ist, was die Bibliothek nie leert: Felder einer Klasse ohne `UPDATE`, Mitglieder ohne `REMOVE_MEMBER`
   und ein nur beobachtetes Feld für die Teile.
7. **Beleg.** `PTC-CT-01` leert jedes änderbare Feld und die Mitglieder am Ziel, je `configurationDigest`. Nennt der
   Connector `NOT_UNRESTRICTED` und das Ziel öffnet oder das Ergebnis fehlt, ist die Angabe nicht belegt. Stützt sich
   eine Klasse mit `NEVER` darauf, ist die Freigabe `CAPABILITY_MISSING`; mit `LAST` oder `ALWAYS` gelingt sie. Bei
   einem Feld, das nach der Anlage nicht änderbar ist, genügt, dass der Nachweis das nennt.
8. **Wechsel des Connectors.** Eine neue Version sperrt die Bindung ohnehin, bis sie neu freigegeben ist. Widerspricht
   die neue Angabe der Klasse, scheitert die erneute Vorlage. Der Weg weiter ist eine Ablösung mit strengerer Angabe.
   Sie ist deshalb auch erlaubt, wenn an der Klasse etwas offen ist; gelockert werden darf dann weiterhin nichts.
9. **`iam`** nennt überall `UNKNOWN`, und niemand wertet es aus. Dort steht das Entfernen nach j) fest auf „läuft
   sofort“; am Keycloak-Connector ändert sich im Verhalten nichts.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Wie bisher als Text | Kein Aufwand | Niemand prüft den Widerspruch; der Fehler zeigt sich erst als offener Zugang |
| B — `unrestrictedWhenEmpty: Set<Text>` | Kürzeste Form | Ein vergessenes Feld heißt still „nein“; „weiß nicht“ ist nicht ausdrückbar |
| C — Nur die Angabe, prüfen soll die Fachdomäne | Kleiner | Jede Fachdomäne müsste dieselbe Prüfung bauen; wer es vergisst, öffnet |
| D — Die Bibliothek rechnet still mit `LAST` statt `NEVER` | Keine Abweisung, keine Ablösung nötig | Die freigebende Person sieht eine andere Angabe, als gilt; die Fachdomäne erfährt ihren Irrtum nicht |
| E — Erst bei der Freigabe abweisen, mit `CAPABILITY_MISSING` | Eine Stelle für alles | Der Fehler liegt in der Klasse, nicht am Nachweis, und käme erst nach der Prüfung durch eine Person |
| **F — Dreiwertige Pflichtangabe, Abweisung beim Vorlegen, Beleg bei der Freigabe (gewählt)** | Vergessen fällt beim Übersetzen auf; Irrtum vor der ersten Wirkung | Jeder Connector muss jedes Feld einstufen |

## Konsequenzen

- Positiv: Ein falsches `NEVER` fällt vor der Freigabe auf. Eine Fachdomäne kann ihre Angaben selbst gegen dasselbe
  Feld prüfen.
- Folge einer falschen Angabe des Connectors: `PTC-CT-01` deckt sie auf. Wird sie erst im Betrieb erkannt, berichtigt
  sie eine neue Version, und Nr. 8 greift. Bis dahin öffnet ein Leeren mit `NEVER`; das hält nichts auf.
- Negativ, akzeptiert: Ein Connector, der `UNKNOWN` nennt, zwingt die Fachdomäne zu `LAST`. Ein Entfernen des letzten
  Eintrags wartet dann unter jeder Sperre, auch wenn es nichts öffnet.
- Negativ, akzeptiert: Öffnet schon das Entfernen eines von mehreren Einträgen (`ALWAYS`), sagt der Deskriptor das
  nicht. Das gehört zur Bedeutung der einzelnen Einträge und bleibt Sache der Fachdomäne.
- Negativ, akzeptiert: Eine Klasse mit `absenceGrants` und `presenceGrants` braucht einen erlaubenden Inhalt, der sich
  ohne Öffnen leeren lässt ([ADR-0171](0171-entfernen-das-einen-zugang-erweitert.md)). Wirkt ihr einziger leer
  unbeschränkt, ist sie weder mit `NEVER` noch mit `LAST` oder `ALWAYS` zulässig. Das ist gewollt: Sie ließe sich nie
  entziehen, ohne zu öffnen. Zeigt es erst ein neuer Connector, hilft nur ein hinzukommendes erlaubendes Feld, das leer
  geschlossen ist. Gibt es am Ziel keines, bleibt die Bindung gesperrt, bis der bisherige Connector wieder eingebunden
  ist oder sie nach `SPEC-675` Nr. 7 f) aufgegeben wird; offene Entzüge sind so lange gemeldet und nicht ausgeführt.
- Aufwand: Kein Umbau; Vertrag und Connectoren sind noch nicht gebaut. Nach der ersten Veröffentlichung wäre es eine
  brechende Änderung.

## Fitness Function

| Mutation | Rot in | Target |
|---|---|---|
| `whenEmpty` erhält eine Voreinstellung | Signaturstand | `make port-signaturen-check` |
| Widerspruch angenommen, je für Feld und Mitglieder | `PRV-CT-227` | `make contract-test` |
| `UNKNOWN` gilt wie `NOT_UNRESTRICTED` | `PRV-CT-227` | `make contract-test` |
| Prüfung allein bei Feldern mit `grants` | `PRV-CT-227` | `make contract-test` |
| Strengere Angabe abgewiesen; Klasse ohne `UPDATE` oder `REMOVE_MEMBER` abgewiesen (je eine) | `PRV-CT-227` | `make contract-test` |
| Unbelegtes `NOT_UNRESTRICTED` mit `NEVER` freigegeben, je für Feld und Mitglieder; Beleg eines anderen `configurationDigest` zählt | `PRV-CT-227` | `make contract-test` |
| Beleg auch bei `LAST`, ohne `UPDATE` oder bei nicht änderbarem Feld verlangt (je eine) | `PRV-CT-227` | `make contract-test` |
| Klasse mit `absenceGrants` und `presenceGrants` ohne Inhalt mit `NEVER` angenommen | `PRV-CT-227` | `make contract-test` |
| Strengere Ablösung bei offener Ressource abgewiesen; lockerere angenommen (je eine) | `PRV-CT-227` | `make contract-test` |
| Offener Entzug des letzten Eintrags läuft nach der strengeren Ablösung | `PRV-CT-227` | `make contract-test` |
| Fake-Connector nennt `NOT_UNRESTRICTED`, das Ziel öffnet (je Feld und Mitglieder) | `PTC-CT-01` | `make contract-test` |

## Trigger für Re-Evaluierung

- Ein Connector nennt für ein Feld dauerhaft `UNKNOWN`, und eine Fachdomäne meldet, dass deshalb Entzüge warten.
- Eine Fachdomäne meldet ein Feld, bei dem `LAST` angenommen wurde, obwohl schon jedes Entfernen öffnet.

Ort: Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Geschichte

- 2026-12-25: Vorgelegt als `Proposed`, Anlass ist eine Anregung von Open NET. Review gemeinsam mit dem Entwurf
  der Spezifikation: sechs Befunde, mit dieser Fassung eingearbeitet.
- 2026-12-25: Accepted durch den Operator.

---

**Accepted-ADRs werden nicht überschrieben.** Spätere Schärfungen entstehen als neue ADR mit explizitem Verweis.
