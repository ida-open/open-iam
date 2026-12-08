# Verifikation · slice-268 · 2026-12-08

**Rolle** Verifier · **Integrierter Gate-Stand** `fad209b491c0f92e364781bc8a1a597d414edc74` ·
**PostgreSQL-Prüfstand** `f8cb86c554aa91d103476b7e73300f15d840a77a` · **Erstprüfung**
`be408f65c7b78538fc99ce928750e0395c151cdf`

**Verdikt** DoD-Lieferpunkte und Entscheidungskonformität bestätigt. Die verbleibenden Closure-Schritte betreffen
die Planung und Dokumentation.

Geprüft im unabhängigen, sauberen Leseklon gegen
[LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) /50, SPEC-041 i),
SPEC-123, SPEC-386, SPEC-441/442, [ADR-0043](../plan/adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md)
/0045, die drei Lieferpunkte des Slice-Plans und Code-Reviews R1 bis R5. Der einzige Diff seit
`f1120b1cf8ce127a51fbb91bced68ed032fe057c` betrifft `ModelRecalculationPostgresTest.kt` und
`ModelWritePermissionFixture.kt` . Er trennt die direkte Modellreferenz `x_email` von der transitiven
Berechnungseingabe `x_given_name` . Das Audit-Sperrorakel beginnt beim letzten Rollback vor dem folgenden Commit.
Produktcode, Mess-Einstiegspunkte sowie Keycloak- und Ganzer-Weg-Quellsätze sind bytegleich.

Von `f8cb86c5` zum integrierten `fad209b4` ändern sich neben Stempeln ausschließlich sieben bereits veröffentlichte
Planungs-, ADR- und Reviewdateien zu Slice 270. Die genaue Pfadmenge steht in
`/tmp/open-iam-wave003-268-publication.H1JmdT/integrated.from-f8` . Der Diff ändert keine produktiven oder
testbezogenen Quellen. Der veröffentlichte Nachfolger `41a9e1025f7a55590b6883945f3bdb4043e7663b` enthält genau 43
Stempeldateien.

## DoD und beobachtete Nachweise

| Zusage | Nachschau |
|---|---|
| Gleiche Modellkomposition in Steuerung und Replikat | Die Steuerung legt nach übernommenen Freigebern über den Katalog das signierte Kontrollmodell und die neutrale Berechnungsregel an. Sie aktiviert nach Aufbau das Folgemodell. Das explizit gewählte Modellreplikat benutzt dieselbe `BlfModelComposition`, dieselbe registrierte PostgreSQL-Struktur und den übernommenen Katalog. Die Policy liest über `PolicyReadView` aus dem echten ObjektStore. Der separate Legacy-Pfad verwendet weiterhin seine bisherige Komposition. Die JUnit-Probe beobachtet `ACCESS_DENIED` ohne Modell, die echte Anlage unter dem Kontrollmodell, nach erster Bestimmung den passenden gespeicherten Anzeigenamen und die verweigerte Gegenprobe. |
| Verifizierte Modellquelle, Vorbereitung, Sperrmodus und Wechsel | Die Vorbereitung liest den verifizierten aktiven Modellstand mit aus dem Ausdruck gewonnenen Referenzen. Der Schreibpfad bindet Modellstand und relevanten Wertebereich erneut. Der PostgreSQL-Fall pausiert zwischen Vorbereitung und Schreiben, aktiviert einen anderen Stand und beobachtet Neubeginn. Das Kontrollmodell lässt den Zähler unverändert, das Folgemodell bindet den tatsächlichen relevanten Schreibwert und erhöht den Stand. Die Trace-Assertion liest Abschluss-CAS und Causes-`FOR UPDATE` vor dem Audit-Kettenkopf. |
| Ursache, begrenzte Erstbestimmung, Audit und Rückrolle | Der reguläre Objektport bindet die Anlageversion, Ereignis-ID, COMMAND-Urheber und offenen Eingabebelege im selben Commit an den Auftrag. Replay erhält dieselben Bezüge. Der Worker verlangt passende Erstbestimmungs-, Modell- und Anlagenbelege, einen bekannten einzelnen COMMAND-Urheber ohne Identitäts- oder Personenbindung und keinen konkurrierenden offenen Eingabebezug oder Vermerk. Das verkettete Update-Audit trägt wertfreies `rightsChange`, der Abschluss entfernt nur das erledigte Job-Token. Die Produktfälle beobachten fehlende Anlage/Outbox-Spur, fremden offenen Urheber, unzulässige Identitäts-/Personenbindung, verlorenen Lease-CAS und Audit-Rückrolle. Verifizierte Modellabwesenheit und defekter aktiver Inhalt haben getrennte Retry-Wege. Der zweite Weg schreibt den konkreten LOADED-Grund. |

## Sensoren und Gegenbelege

- `make durchstich` auf `f8cb86c5` endete mit Exit 0. Unabhängige XML-Zählung 197/197 ohne FAIL, ERROR oder SKIP,
  darunter 8 Modell-Neuberechnungsfälle, 12 Legacy-Neuberechnungsfälle und 9 Mandantenmodellfälle. Archiv und Log
  `/tmp/open-iam-slice-268-evidence/f8cb86c5` . Der erste Lauf auf `be408f65` meldete 196/196 vor Ergänzung des
  Command-Guards.
- Der Command-Guard der neutralen Komposition prüft den verifizierten Modellstand samt direkter und transitiver
  Leseabhängigkeit unter der Rechte-Sperre. Er weist tatsächlich rechtewirksame Eingaben in `create` und `update`
  mit `POLICY_UNAVAILABLE` ab, bevor Wert, Aufträge oder Erfolg verbucht werden. Die PostgreSQL-Orakel belegen den
  direkten und den transitiven Eingabefall getrennt. Das eigenständige Abweisungs-Audit beginnt nach dem Rollback
  mit SHARED vor dem Audit-Kettenkopf. Die integrierte positive Messbestandsanlage erfolgt weiterhin unter dem
  Kontrollmodell.
- Der kleine echte CLI-Lauf auf `f1120b1c` generierte das registrierte Modell-Schema ohne den Legacy-Vorspann.
  `Steuerung modell-laden` übergab Kontroll- und Folgemodell mit sichtbaren Digests, legte zwei Objekte und zwei
  Aufträge an. Das getrennte `Replikat` mit `MESSUNG_PROFIL=modell` meldete zwei verarbeitete Aufträge ohne Fehler
  und endete mit Exit 0. Beide Writes hielten ADVANCE und committeten, die Rights-Revision ging von 3 auf 5. Zwei
  Audits tragen ausschließlich die relevante Attributkennung `x_display_name` . Die SQL-Abschlussprüfung ergab
  keinen Rest offener Ursachen. `make durchstich-keycloak` und `make durchstich-ganzer-weg` auf demselben Stand
  meldeten 13/13 und 1/1 ohne Fehler oder Skips. Der oben geprüfte Zwei-Datei-Diff erhält diese Belege. CLI-Skript,
  Protokolle, XML und Signalbeleg `/tmp/open-iam-268-cli-f112.OoehWy` .
- `make gates` endete auf `fad209b4` mit Exit 0. Die Gate-Datei nennt denselben SHA. SOLID meldet 0 Befunde, der
  Vertragssensor 556 PASS und 0 FAIL, die Stempel-Selbstprobe 254 erwartete Ausgänge. 40 von 44 Einheiten wurden
  übernommen. BLF-Engine lief in den Stichproben auf JDK 21 und 25. Die Referenzanwendung wurde ebenfalls auf beiden
  JDKs neu geprüft. Rohlog `/tmp/open-iam-wave003-268-publication.H1JmdT/gates-f8-integrated.log` .
- Alle fünf getrennten Gegenläufe auf Basis `f8cb86c5` meldeten jeweils genau eine beabsichtigte Fehlassertion, Exit
  2, ohne Fehler oder Skips. Ohne Identitäts-/Personengrenze schließt der Worker ab statt auf Wiederholung zu gehen.
  Ohne konkreten LOADED-Grund steht `POLICY_UNAVAILABLE` statt `RULE_PACKAGE_INTEGRITY_FAILED` im Audit. Bei
  verschobenem Abschluss-CAS verletzt der Worker die geordnete Sperrfolge. Bei abgebundenem Command-Guard bleibt die
  erwartete Abweisung aus. Ohne eigene SHARED-Sperre im Ablehnungsaudit beginnt dessen zweite Transaktion am
  Audit-Kopf. Einzelne Diffs, Exitdateien und Roh-XML `/tmp/open-iam-slice-268-evidence/f8cb86c5/rot` . Die
  Gegenprobe zur gemeinsamen Command-Sperre und der positive PostgreSQL-Fall zu direkten und transitiven Eingaben
  belegen unterschiedliche Teile desselben Vertrags.

## Liefergrenzen und Ablage

Der kleine Lauf belegt die Modelle, ihre betrieblichen Einstiege und bestätigte Workerwirkung. Beide Vollbestände,
Replikatreihen und die Durchsatzentscheidung bleiben bei Slice 049. Die allgemeine Modellkomposition und die
vollständige Vorteilsprüfung bleiben Folgearbeit. Für die Closure sind Ablage, Lerneintrag, Register und
Risikoausgänge nachzuführen.
