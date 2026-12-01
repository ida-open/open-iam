# Messbericht slice-036: Latenzen von Autorisierung und Audit im Lastprofil

Beleg zu [`slice-036`](in-progress/slice-036-latenzmessung-million-objekte.md). Gemessen ist ein Wegwerf-Prototyp in
Kotlin mit eigenen HTTP-Ports und einem im Code ausgewerteten Berechtigungsmodell, nicht das Framework. Er weist keine
Zusage für das spätere Produkt nach; er zeigt, ob die Arbeit, die die Spezifikation je Anfrage verlangt, im Lastprofil
Platz hat.

**Datum:** 2026-12-01.
**Beleg:** [`docs/plan/adr/belege/0023/`](../adr/belege/0023/README.md), Unterverzeichnis `latenz-kotlin-pg19/`.
**Protokoll:** [`hauptlauf.txt`](../adr/belege/0023/latenz-kotlin-pg19/protokoll/hauptlauf.txt).
**Bezug:** [LH-QA-05](../../../spec/lastenheft.md#lh-qa-05--api-performance),
[LH-QA-40](../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung),
[LH-FA-51](../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen),
[LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[LH-QA-13](../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
[ADR-0023](../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
[ADR-0045](../adr/0045-aenderungen-zu-eigenen-gunsten.md); SPEC-123, SPEC-188, SPEC-189, SPEC-203 Nr. 1 und Nr. 7,
SPEC-284, SPEC-285, SPEC-386, SPEC-392, SPEC-399 a), SPEC-400, SPEC-404.
Vorlauf: [Messbericht slice-001](messbericht-slice-001.md).

## 1. Ergebnis in Kürze

- **Beide Zielwerte von [LH-QA-05](../../../spec/lastenheft.md#lh-qa-05--api-performance) halten mit großem
  Abstand.** 1.000.000 Objekte, 100 Requests/s, 15 Minuten nach Warmup: Lesen p95 3,6 ms (Ziel unter 200 ms), Ändern
  eines rechterelevanten Attributs p95 13,5 ms (Ziel unter 500 ms), eines nicht rechterelevanten p95 10,0 ms. Keine
  Fehler, kein Versionskonflikt.
- In der Mutation stecken Policy-Entscheidung, exklusiver Rechtezähler, Prüfung auf eigene Vorteile mit
  Vorabberechnung und Zielvergleich, Outbox und Audit-Kette mit Commit. Die Prüfung kostet p50 1,3 ms; die Zeit vom
  Kettenkopf bis zum Commit p50 1,6 ms.
- **Berechtigungsabfragen** (kein Zielwert,
  [LH-QA-40](../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung)): Einzelentscheidung p95 3,9 ms,
  Stapel mit 100 Einträgen p95 122 ms. Teuer sind die Listen über Beziehungswege: eine Seite der Objektliste für das
  Ändern p95 366 ms, vollständig (2000 Treffer) p95 0,9 s; die vollständige Leseliste (200.000 Treffer) p95 1,1 s.
  Liste und Einzelentscheidung wichen in 3580 Stichproben nie ab.
- **Ladeweg über die Ports:** 1.000.000 Objekte in 36 Minuten (466 je Sekunde), dazu 1.000.000 Neuberechnungen in
  111 s; Ladung samt Bestand der Policy 39 Minuten. Die Rate begrenzt der exklusive Rechtezähler des Mandanten: Jede
  Anlage mit Relation ist rechterelevant. `verifyChain` ist über 2,04 Millionen Ereignisse `OK` (4,4 s).
- Gemessen ist ein Mandant auf einem anderen Rechner als dem CI-Runner aus SPEC-188; §2 und §8 nennen die Grenzen.

## 2. Messumgebung

| Merkmal | Wert |
|---|---|
| Rechner | virtuelle Maschine, 8 vCPU AMD EPYC Genoa, 15 GB, SSD; nicht der CI-Runner aus SPEC-188 |
| Zuteilung | Anwendung und Datenbank teilen per `cpuset` die Kerne 0 bis 2 (3 vCPU), Lastgenerator Kern 3 (1 vCPU) |
| Datenbank | PostgreSQL 19.0, Image per Digest, 8 GB, `shared_buffers=1GB`, `max_wal_size=8GB` |
| Haltbarkeit | `fsync=on`, `synchronous_commit=on`, `full_page_writes=on`, `wal_sync_method=fdatasync` |
| Anwendung | Temurin 21.0.13.1 (Image per Digest), `-Xmx1g`, 16 Verbindungen, JDK-HTTP-Server mit virtuellen Fäden |
| Lastgenerator | eigene JVM, `java.net.http`, offen getaktet alle 10 ms; Zeit vom geplanten Sendezeitpunkt bis zur Antwort |
| Netz | internes Docker-Netz auf einem Rechner |
| Last (1 min) | Beginn 1,5, Ende 1,7 |

**Nebenher auf demselben Rechner:** Während des Ladens (09:30 bis 09:40 UTC) lief eine Verifikation eines anderen
Slice mit eigenen PostgreSQL-Containern ohne Kernbindung; während des ersten Messlaufs (etwa 09:50 bis 09:55 UTC)
Gradle-Tests auf den Kernen 4 bis 7. Das höchste Lesen des ersten Laufs (50,8 ms gegen 22,1 ms im zweiten) fällt in
diese Zeit; p95 und p99 beider Läufe liegen gleich.

**Ein Fehler im Aufbau, vor der Messung behoben:** Der JDK-HTTP-Server setzt `TCP_NODELAY` erst mit
`-Dsun.net.httpserver.nodelay=true`. Ohne das hing jede Antwort, auf die der Client vor der nächsten Anfrage wartete,
rund 40 ms (Nagle-Algorithmus gegen verzögerte Bestätigung). Die Probeläufe davor sind verworfen.

## 3. Bestand, Modell und Ladeweg

Bestand nach `PERF_LOAD_PROFILE` und `PERF_POLICY_PROFILE` Anm. 4, ein Mandant:

| Teil | Umfang |
|---|---|
| Objekte | 1.000.000 zu je 10 Attributen, fünf Typen, je über eine Relation an einer von 1000 Einheiten |
| Einheiten | zehn Bäume der Tiefe 4 zu je 100 Einheiten (1 + 3 + 12 + 84) |
| Gruppen | 100 in zwei Ebenen: zehn obere besitzen je eine Wurzel, 90 untere je eine Einheit der dritten Ebene |
| Identitäten | 10.000, je Mitglied einer unteren Gruppe, je zwei Zuweisungen, je ein Principal |
| Unmittelbares Eigentum | jedes fünfzigste Objekt hat eine Eigentümerin (20.000 Relationen) |

| Regel | Inhalt |
|---|---|
| 20 Rollenregeln | Rollen 1 bis 10 verleihen das Lesen je eines Typs, Rollen 11 bis 20 das Recht `objekt.aendern` |
| Erlaubnis E1 | Ändern, wenn eine Gruppe, in der die Identität verschachtelt Mitglied ist, eine übergeordnete Einheit besitzt |
| Erlaubnis E2 | Ändern bei unmittelbarem Eigentum |
| Verbot V1 | Sperrkennzeichen am Objekt: berechnetes Attribut aus der Stufe (1 % der Objekte) |
| Verbot V2 | Mitglied einer gesperrten Gruppe (eine der 100) |
| Bedingungen | gleiche Abteilung (an E1), Zeitfenster 06 bis 22 Uhr (an E2) |

Die Anfragen des Lastprofils stellen Principals, denen das Modell sie erlaubt: Lesen über eine passende Rolle, Ändern
über E1. Gesperrte Objekte fragt das Profil nicht an.

**Ladeweg.** Allein über die Ports: Rollen, Einheiten, Gruppen, Identitäten, Zuweisungen, Principals, dann die Objekte,
16 Aufrufe zugleich. Jede Anlage ist ein Befehl mit `commandId`, Rechtezähler, Outbox und Ereignis an der Kette; jede
legt einen Neuberechnungsauftrag für das Sperrkennzeichen an. Vor dem Warmup sind alle Aufträge verarbeitet (in
Bündeln zu 500, je Objekt ein Ereignis an der Kette), `VACUUM ANALYZE` ist gelaufen und `verifyChain` ist `OK`.

| Schritt | Anzahl | Dauer | je Sekunde |
|---|---|---|---|
| Rollen, Einheiten, Gruppen | 1120 | 8,5 s | 137 bis 155 (ein Faden, Eltern vor Kindern) |
| Identitäten, Zuweisungen, Principals | 40.000 | 73 s | 484 bis 600 |
| Objekte | 1.000.000 | 2147 s | 466 |
| Neuberechnung | 1.000.000 | 111 s | 8977 |
| Gesamt bis `verifyChain` | | 2349 s | |

Stand danach: 1.011.120 Objekte, 1.051.180 Relationen, 2.041.120 Ereignisse, 1.031.120 Outbox-Einträge,
Datenbank 2,8 GB.

## 4. Was nachgebildet ist und was nicht

**Lesen** (`GET /v1/objects/{id}`): Token prüfen (RS256), Principal zur Identität, Objekt lesen, Zuweisungen mit
Rollen lesen, Verbot V1 und Rollenregel auswerten, Antwort mit allen Attributen.

**Ändern** (`PATCH /v1/objects/{id}` mit `If-Match`), in dieser Reihenfolge:

1. Policy-Entscheidung vor der Transaktion: Objekt, Zuweisungen, verschachtelte Gruppen mit Sperrkennzeichen,
   Eigentümerinnen der Einheit und ihrer Vorgänger, Abteilung der Identität; Lesen ohne Festschreiben.
2. Rechtezähler als erste Anweisung: exklusiv und erhöht, wenn ein rechterelevantes Attribut geändert wird (hier die
   Stufe, Eingabe des Sperrkennzeichens), sonst geteilt. Danach Mandantensatz, Objektzeile mit Version.
3. Nur rechterelevant: Prüfung auf eigene Vorteile für P = {Handelnde} nach SPEC-386 Nr. 4: ausstehende Neuberechnung
   lesen, Sperrkennzeichen vorher und nachher im Speicher bestimmen (Vorabberechnung), Zuweisungen und Vorgemerktes
   lesen, Vorfilter über die 24 Regeln, Vergleich für V1; Zielvergleich nach SPEC-404 Nr. 3 aus den eigenen Objekten
   der Handelnden; Zählung des Aufwands gegen `POLICY_CHANGE_CHECK_EFFORT`.
4. Objekt schreiben, bei der Stufe Neuberechnungsauftrag und offene Ursache, bei zielrelevanten Objekten ein
   Provisionierungsauftrag (gemessen: 10,0 % der Änderungen), Outbox.
5. Kettenkopf sperren, Ereignis mit SHA-256 über Inhalt und Vorgänger, Commit.

Neben dem Lastprofil arbeitet ein Faden der Anwendung die Neuberechnungen ab (exklusiver Zähler, je Objekt ein
Ereignis an der Kette); am Ende jedes Laufs war nichts offen.

**Nicht nachgebildet:** Framework, Ports als Kotlin-Verträge, ORM, Typregistratur; Ausdruckssprache, Modellversionen,
Aktivierung; die Regeln stehen im Code und lesen die Datenhaltung je Anfrage ohne Cache. OIDC-Adapter, JWKS und
Schlüsselwechsel (geprüft wird allein die Signatur mit festem Schlüssel). Prüfpunkte und Signaturen der Kette
(SPEC-222). Zähler der Zuordnungen und weitere Zähler nach SPEC-386 Nr. 6; Gültigkeitszeiträume der Zuweisungen;
ruhende Beziehungen; unbestimmte Werte; Vermerk und Abweisung im Lauf. Weiterleitung der Outbox, Verarbeitung der
Provisionierungsaufträge, Telemetrie. Lesbarkeitsfilter der Listen (der Abfragende liest alles) und die Stabilität
beim Blättern nach [LH-FA-51](../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) e). Audit erfolgreicher
Lesezugriffe. Weitere Mandanten.

## 5. Lastprofil

Je Lauf 120 s Warmup mit demselben Profil nach `pg_prewarm` der Objekt- und Relationstabellen samt Indizes, dann 900 s
gemessen. Zeiten in Millisekunden am Client, ab dem geplanten Sendezeitpunkt.

| Lauf | Operation | n | Fehler | p50 | p95 | p99 | max | Zielwert p95 | Urteil |
|---|---|---|---|---|---|---|---|---|---|
| rechterelevant | Lesen | 80.921 | 0 | 2,73 | 3,60 | 5,45 | 50,8 | unter 200 | `PASS` |
| rechterelevant | Ändern | 9079 | 0 | 9,96 | 13,45 | 17,50 | 77,7 | unter 500 | `PASS` |
| nicht rechterelevant | Lesen | 80.896 | 0 | 2,75 | 3,51 | 5,32 | 22,1 | unter 200 | `PASS` |
| nicht rechterelevant | Ändern | 9104 | 0 | 8,01 | 10,04 | 13,55 | 25,6 | unter 500 | `PASS` |

Beide Läufe senden 90.000 Anfragen in 900 s (100,0 je Sekunde). `verifyChain` ist nach jedem Lauf `OK`.

**Anteile am Server**, p50 / p95 in Millisekunden:

| Spanne | rechterelevant | nicht rechterelevant |
|---|---|---|
| Lesen gesamt | 1,69 / 2,25 | 1,68 / 2,23 |
| davon Policy | 1,19 / 1,65 | 1,20 / 1,57 |
| Token prüfen | 0,11 / 0,15 | 0,12 / 0,18 |
| Ändern gesamt | 8,81 / 12,02 | 6,84 / 8,67 |
| davon Policy vor der Transaktion | 3,08 / 4,03 | 3,07 / 3,98 |
| Warten auf den Rechtezähler | 0,23 / 0,44 | 0,23 / 0,38 |
| Prüfung auf eigene Vorteile mit Vorabberechnung und Zielvergleich | 1,32 / 1,84 | — |
| Warten am Kettenkopf | 0,21 / 0,35 | 0,22 / 0,35 |
| Kettenkopf bis nach dem Commit | 1,56 / 2,14 | 1,58 / 2,04 |
| Commit | 1,07 / 1,45 | 1,08 / 1,36 |

Der Aufwand der Prüfung liegt bei jeder Änderung bei 38 Knoten, weit unter `POLICY_CHANGE_CHECK_EFFORT` (100.000): Die
geänderte Stufe liest allein V1, und `x` ist nur das geänderte Objekt (SPEC-386 Nr. 4 d)). Zwischen Client und Server
liegen beim Lesen rund 1 ms, beim Ändern rund 1,2 ms (Takt, Netz, HTTP).

## 6. Berechtigungsabfragen

600 s neben dem Lastprofil mit rechterelevanten Änderungen (dessen Werte: Lesen p95 4,0 ms, Ändern p95 14,4 ms). Ein
Faden, eine Abfrage zur Zeit; je Runde ein zufälliges Objekt mit einem Principal, der es ändern darf, und einem, der
es lesen darf. Seiten zu 500 Einträgen; vollständig jede fünfte Runde. Zeiten in Millisekunden am Client.

| Abfrage | n | Treffer | p50 | p95 | p99 | max |
|---|---|---|---|---|---|---|
| Einzelentscheidung (Ändern und Lesen) | 1432 | — | 2,10 | 3,92 | 5,15 | 8,9 |
| Stapel mit 100 Einträgen | 716 | — | 84,6 | 121,9 | 133,0 | 153,5 |
| Objektliste Ändern, erste Seite | 716 | 500 | 288,0 | 366,5 | 397,5 | 427,3 |
| Objektliste Ändern, vollständig | 144 | 2000 | 768,3 | 912,1 | 989,4 | 996,4 |
| Objektliste Lesen, erste Seite | 716 | 500 | 2,47 | 3,39 | 4,00 | 6,3 |
| Objektliste Lesen, vollständig | 144 | 200.000 | 825,8 | 1089,0 | 1254,5 | 3995,4 |
| Identitätenliste Ändern, erste Seite | 716 | 99 bis 108 | 50,2 | 60,5 | 64,9 | 73,0 |
| Identitätenliste Ändern, vollständig | 144 | 99 bis 108 | 42,3 | 59,5 | 60,8 | 61,0 |
| Identitätenliste Lesen, erste Seite | 716 | 500 | 4,65 | 268,7 | 281,4 | 288,9 |
| Identitätenliste Lesen, vollständig | 144 | 1000 | 55,8 | 594,1 | 862,4 | 885,5 |

- **Liste gegen Einzelentscheidung:** je Runde fünf Einträge der ersten Seite der Objektliste Ändern einzeln
  entschieden, 3580 Stichproben, keine Abweichung. Umgekehrt (nicht gelistete Objekte) ist nicht geprüft.
- **Stapel:** 100 Einzelentscheidungen nacheinander in einem Aufruf, je mit eigenen Lesezugriffen; die Zuweisungen
  werden einmal gelesen. Ein Stapel kostet so viel wie rund 40 Einzelentscheidungen.
- **Objektliste Ändern:** Jede Seite bestimmt alle Kandidaten unter den besessenen Einheiten (bis 100.000 Objekte
  eines Baums) und filtert nach Typ, Abteilung und Sperrkennzeichen; der Preis hängt an der Größe des Teilbaums, nicht
  an der Seite. Die Objektliste Lesen folgt dem Index auf Typ und Kennung und kostet je Seite wenige Millisekunden.
- **Identitätenliste Lesen:** zweigipflig (p50 4,7 ms, p95 269 ms). Die Ursache ist nicht untersucht; naheliegend ist
  ein Plan der Datenbank, der je nach Typ die Zuweisungen anders verbindet.
- Abwesende Identitäten: Die Listen weisen E2 (Zeitfenster) als unberücksichtigt aus und erscheinen dann nicht als
  vollständig
  ([LH-FA-51](../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) f)).

## 7. Zusagen

- **[LH-QA-05](../../../spec/lastenheft.md#lh-qa-05--api-performance), Lesen p95 unter 200 ms
  (`API_READ_P95_MS`):** hält im Prototyp. p95 3,6 ms, Abstand Faktor 55.
- **[LH-QA-05](../../../spec/lastenheft.md#lh-qa-05--api-performance), Mutation p95 unter 500 ms
  (`API_MUTATION_P95_MS`):** hält im Prototyp. p95 13,5 ms rechterelevant, 10,0 ms sonst, Abstand Faktor 37.
- **[LH-QA-40](../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung), Dauer der vier Abfragearten:**
  gemessen, ein Zielwert ist nicht festgelegt (§6). Die Listen über Beziehungswege kosten vollständig bis rund 1 s.
- **[LH-FA-51](../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) e), Liste gleich Einzelentscheidung:**
  in 3580 Stichproben gehalten; nur eine Richtung geprüft.
- **[LH-QA-13](../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
  Kette deckt den Bestand:** hält. Ladeweg über die Ports; `verifyChain` über 2,07 Millionen Ereignisse `OK`.
- **SPEC-203 Nr. 1, Messbestand über die Ports, wiederholbar:** hält. 39 Minuten je Ladung; SPEC-203 erlaubt das
  Sichern des Stands für weitere Läufe.

Keine gemessene Zusage hält nicht; Alternativen mit Preis entfallen. Für die Objektliste über Beziehungswege gibt es
keinen Zielwert. Soll sie schneller werden, wäre ein Index über Einheit, Typ und Abteilung oder ein gespeicherter Pfad
der Einheiten der nächste Schritt; der Preis ist die Pflege bei jeder Änderung einer Relation.

## 8. Grenzen der Aussage

- **Abstand statt Nachweis.** Der Prototyp lässt aus, was §4 nennt; das Framework kostet mehr. Der Abstand zu den
  Zielwerten (Faktor 37 bis 55) ist die Aussage, nicht die Zahl.
- **Last ist gering.** 10 Mutationen je Sekunde halten den exklusiven Zähler rund 3 % der Zeit; Warten auf Zähler und
  Kettenkopf bleibt unter 0,5 ms p95. Die Obergrenze je Mandant für rechterelevante Änderungen liegt in diesem Aufbau
  bei rund 470 je Sekunde (Ladeweg).
- **Ein Mandant**, wie SPEC-203 Nr. 1 vorgibt. Mehrere Mandanten teilen Datenbank und Kerne, nicht Zähler und Kette.
- **Große Änderungen** sind nicht gemessen: Das Profil ändert Attribute einzelner Objekte. Eine Relation an einer
  oberen Einheit lässt die Prüfung nach SPEC-386 Nr. 4 d) über bis zu 100.000 Objekte laufen; der Aufwand dafür ist
  nicht gemessen.
- **Rechner:** eine VM mit schnellem Commit (p50 1,07 ms). Auf einem CI-Runner mit langsamerem Datenträger wächst vor
  allem die Zeit vom Kettenkopf bis zum Commit und damit die Rate des Ladewegs.
- **Lastgenerator:** Er misst ab dem geplanten Sendezeitpunkt, verpasst also keine Verzögerung durch Rückstau; er lief
  auf einem eigenen Kern (1 vCPU).
