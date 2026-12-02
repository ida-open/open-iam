# Messbericht slice-036: Latenzen von Autorisierung und Audit im Lastprofil

Beleg zu [`slice-036`](../../../planning/done/wave-001-geruest-und-gates/slice-036-latenzmessung-million-objekte.md).
Gemessen ist ein Wegwerf-Prototyp in Kotlin mit eigenen HTTP-Ports und einem im Code ausgewerteten
Berechtigungsmodell, nicht das Framework. Er weist keine Zusage für das spätere Produkt nach; er zeigt, ob die Arbeit,
die die Spezifikation je Anfrage verlangt, im Lastprofil Platz hat. Reviewt ist der Stand des Hauptlaufs (Review
`2026-12-01-slice-036.md`, Archiv `docs/plan/planning/done/wave-001-geruest-und-gates/archive.zip`); die Befunde sind
eingearbeitet, die Werte in §1 und §5 bis §7 stammen aus der Nachmessung danach.

**Datum:** 2026-12-01.
**Beleg:** [`docs/plan/adr/belege/0023/`](README.md), Unterverzeichnis `latenz-kotlin-pg19/`.
**Protokolle:** [`hauptlauf.txt`](latenz-kotlin-pg19/protokoll/hauptlauf.txt) (Laden und erste
Läufe), [`nachmessung.txt`](latenz-kotlin-pg19/protokoll/nachmessung.txt) (Läufe nach dem Review).
**Bezug:** [LH-QA-05](../../../../../spec/lastenheft.md#lh-qa-05--api-performance),
[LH-QA-40](../../../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung),
[LH-FA-51](../../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen),
[LH-FA-50](../../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[LH-QA-13](../../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
[ADR-0023](../../0023-audit-aufbewahrung-und-manipulationserkennung.md),
[ADR-0045](../../0045-aenderungen-zu-eigenen-gunsten.md); SPEC-123, SPEC-188, SPEC-189, SPEC-203 Nr. 1 und Nr. 7,
SPEC-284, SPEC-285, SPEC-385 Nr. 10, SPEC-386, SPEC-392, SPEC-399 a), SPEC-400, SPEC-404.
Vorlauf: [Messbericht slice-001](messbericht-slice-001.md).

## 1. Ergebnis in Kürze

- **Beide Zielwerte von [LH-QA-05](../../../../../spec/lastenheft.md#lh-qa-05--api-performance) halten im Prototyp mit
  großem Abstand.** 1.000.000 Objekte, 100 Requests/s, 15 Minuten nach Warmup: Lesen p95 3,6 ms (Ziel unter 200 ms),
  Ändern eines rechterelevanten Attributs p95 14,3 ms (Ziel unter 500 ms), eines nicht rechterelevanten p95 10,8 ms.
  Keine Fehler, kein Versionskonflikt.
- In der Mutation stecken, alles unter dem Rechtezähler: Policy-Entscheidung (p50 2,7 ms), Prüfung auf eigene Vorteile
  mit Vorabberechnung und Zielvergleich (p50 1,4 ms), Schreiben, Outbox, Audit-Kette und Commit. Ein rechterelevanter
  Befehl hält den exklusiven Zähler p50 8,6 ms, p95 11,6 ms. **Je Mandant trägt das höchstens rund 115 rechterelevante
  Befehle je Sekunde** (bei p95 rund 85), in der Praxis weniger, weil auch die Neuberechnung den Zähler exklusiv nimmt;
  im Lastprofil sind es 10.
- **Berechtigungsabfragen** (kein Zielwert,
  [LH-QA-40](../../../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung)): Einzelentscheidung p95 3,9 ms,
  Stapel mit 100 Einträgen p95 124 ms. Teuer ist die Objektliste über Beziehungswege: eine Seite p95 363 ms,
  vollständig (2000 Treffer) p95 0,87 s. Die Objektliste über Rollen liefert 200.000 Treffer vollständig in p95 1,15 s.
  Liste und Einzelentscheidung wichen in 5425 Stichproben nie ab; geprüft ist nur die Objektliste zum Ändern und nur
  die Richtung „gelistet, also erlaubt“.
- **Ladeweg über die Ports:** 1.000.000 Objekte in 36 Minuten (466 je Sekunde), dazu 1.000.000 Neuberechnungen in
  111 s; Ladung samt Bestand der Policy 39 Minuten. Jede Anlage mit Relation nimmt den Zähler exklusiv; wie lange, ist
  beim Laden nicht gemessen. Nach dem Laden ist `verifyChain` über 2.041.120 Ereignisse `OK` (4,4 s), nach dem letzten
  Lauf über 2.115.278 (4,8 s).
- Gemessen ist ein Mandant auf einem anderen Rechner als dem CI-Runner aus SPEC-188; §2, §4 und §8 nennen die Grenzen.

## 2. Messumgebung

| Merkmal | Wert |
|---|---|
| Rechner | virtuelle Maschine, 8 vCPU AMD EPYC Genoa, 15 GB; nicht der CI-Runner aus SPEC-188 |
| Zuteilung | Anwendung und Datenbank teilen per `cpuset` die Kerne 0 bis 2 (3 vCPU), Lastgenerator Kern 3 (1 vCPU) |
| Datenbank | PostgreSQL 19.0, Image per Digest, 8 GB, `shared_buffers=1GB`, `max_wal_size=8GB` |
| Haltbarkeit | `fsync=on`, `synchronous_commit=on`, `full_page_writes=on`, `wal_sync_method=fdatasync` |
| Anwendung | Temurin 21.0.13.1 (Image per Digest), `-Xmx1g`, 16 Verbindungen, JDK-HTTP-Server mit virtuellen Fäden |
| Lastgenerator | eigene JVM, `java.net.http`, offen getaktet alle 10 ms; Zeit vom geplanten Sendezeitpunkt bis zur Antwort |
| Netz | internes Docker-Netz auf einem Rechner |
| Last (1 min) | Hauptlauf Beginn 1,5, Ende 1,7; Nachmessung Beginn 1,0, Ende 2,4 |

Die Zeilen bis zur Last stehen im Protokoll. **Nicht im Protokoll**, sondern von der ausführenden Session beobachtet:
Der Datenträger ist laut `lsblk` nicht rotierend. Nebenher lief auf demselben Rechner ohne Bindung an die Kerne 0 bis 3:
beim Laden (09:30 bis 09:40 UTC) eine Verifikation eines anderen Slice mit eigenen PostgreSQL-Containern; im ersten
Lauf des Hauptlaufs (etwa 09:50 bis 09:55) Gradle-Tests auf den Kernen 4 bis 7; im ersten Lauf der Nachmessung (etwa
10:55 bis 11:05) eine Probe mit einem a-check-Container. Das höchste Lesen des ersten Hauptlaufs (50,8 ms gegen
22,1 ms im zweiten) fällt in diese Zeit; im ersten Lauf der Nachmessung ist nichts zu sehen. Im zweiten Lauf der
Nachmessung dauerte ein Commit einmal 178 ms (Änderung max 193 ms) ohne bekannte Nebenlast; p99 bleibt bei 15 ms.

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
| Erlaubnis E1 | Ändern: Eine Gruppe, in der die Identität verschachtelt Mitglied ist, besitzt eine übergeordnete Einheit |
| Erlaubnis E2 | Ändern bei unmittelbarem Eigentum |
| Verbot V1 | Sperrkennzeichen am Objekt: berechnetes Attribut aus der Stufe (1 % der Objekte); bei jeder Aktion |
| Verbot V2 | Mitglied einer gesperrten Gruppe (eine der 100); im Prototyp nur beim Ändern ausgewertet |
| Bedingungen | gleiche Abteilung (an E1), Zeitfenster 06 bis 22 Uhr (an E2) |

Die Anfragen des Lastprofils stellen Principals, denen das Modell sie erlaubt: Lesen über eine passende Rolle, Ändern
über E1. Gesperrte Objekte fragt das Profil nicht an.

**Ladeweg.** Allein über die Ports: Rollen, Einheiten, Gruppen, Identitäten, Zuweisungen, Principals, dann die Objekte,
16 Aufrufe zugleich. Jede Anlage ist ein Befehl mit `commandId`, Rechtezähler, Outbox und Ereignis an der Kette; jede
legt einen Neuberechnungsauftrag für das Sperrkennzeichen an. Vor dem Warmup sind alle Aufträge verarbeitet (in
Bündeln zu 500, je Objekt ein Ereignis an der Kette), `VACUUM ANALYZE` ist gelaufen und `verifyChain` ist `OK`.

| Schritt | Anzahl | Dauer | je Sekunde |
|---|---|---|---|
| Rollen | 20 | 0,6 s | 34 (ein Faden) |
| Einheiten, Gruppen | 1100 | 7,9 s | 137 bis 155 (ein Faden, Eltern vor Kindern) |
| Identitäten, Zuweisungen, Principals | 40.000 | 73 s | 484 bis 600 |
| Objekte | 1.000.000 | 2147 s | 466 |
| Neuberechnung | 1.000.000 | 111 s | 8977 |
| Gesamt bis `verifyChain` | | 2349 s | |

Stand danach: 1.011.120 Objekte, 1.051.180 Relationen, 2.041.120 Ereignisse, 1.031.120 Outbox-Einträge,
Datenbank 2,8 GB.

## 4. Was nachgebildet ist und was nicht

**Lesen** (`GET /v1/objects/{id}`): Token prüfen (RS256), Principal zur Identität, Objekt lesen, Zuweisungen mit
Rollen lesen, Verbot V1 und Rollenregel auswerten, Antwort mit allen Attributen.

**Ändern** (`PATCH /v1/objects/{id}` mit `If-Match` und `commandId`), in einer Transaktion:

1. Rechtezähler als erste Anweisung: exklusiv und erhöht, wenn ein rechterelevantes Attribut geändert wird (hier die
   Stufe, Eingabe des Sperrkennzeichens), sonst geteilt. Danach Mandantensatz, Schlüssel der `commandId`, Objektzeile.
2. Policy-Entscheidung in der Transaktion vor ihrem ersten Schreiben am Objekt (SPEC-385 Nr. 10): Zuweisungen,
   verschachtelte Gruppen mit Sperrkennzeichen, Eigentümerinnen der Einheit und ihrer Vorgänger, Abteilung der
   Identität. Dann der Vergleich der Version.
3. Nur rechterelevant: Prüfung auf eigene Vorteile für P = {Handelnde} nach SPEC-386 Nr. 4: ausstehende Neuberechnung
   lesen, Sperrkennzeichen vorher und nachher im Speicher bestimmen (Vorabberechnung), Zuweisungen und Vorgemerktes
   lesen, Vorfilter über die 24 Regeln, Vergleich für V1; Zielvergleich nach SPEC-404 Nr. 3 aus den eigenen Objekten
   der Handelnden.
4. Objekt schreiben, Zeile der Versionshistorie, bei der Stufe Neuberechnungsauftrag und offene Ursache, bei
   zielrelevanten Objekten ein Provisionierungsauftrag (9,9 bzw. 10,2 % der Änderungen der beiden Läufe), Outbox.
5. Kettenkopf sperren, Ereignis mit SHA-256 über Inhalt und Vorgänger, Commit.

Neben dem Lastprofil arbeitet ein Faden der Anwendung die Neuberechnungen ab (exklusiver Zähler, je Objekt ein
Ereignis an der Kette); am Ende jedes Laufs war höchstens ein Auftrag offen.

**Zwei Stände des Prototyps.** Im Hauptlauf lief die Policy-Entscheidung in einer eigenen Lesetransaktion vor der
ändernden, ohne `commandId` beim Ändern und ohne Versionshistorie; das widerspricht SPEC-385 Nr. 10 und hält die
Entscheidung aus der Zeit unter dem Zähler heraus. Die Nachmessung läuft mit dem korrigierten Stand auf demselben
geladenen Bestand. Die Tabelle der Versionshistorie ist dafür in der stehenden Datenbank angelegt; die geladenen
Objekte haben keine Zeile ihrer Anlage.

**Aufwand der Prüfung.** Gezählt wird mit Konstanten je Schritt (Regeln des Vorfilters, gelesene Zuweisungen,
Vergleiche), nicht Beziehungen und Ausdrucksknoten nach SPEC-386 Nr. 5. Je Änderung 38 bis 39, weit unter
`POLICY_CHANGE_CHECK_EFFORT` (100.000); er sagt nur, dass die Prüfung hier nicht über Objekte sucht (Nr. 4 d)).

**Nicht nachgebildet:** Framework, Ports als Kotlin-Verträge, ORM, Typregistratur; Ausdruckssprache, Modellversionen,
Aktivierung; die Regeln stehen im Code und lesen die Datenhaltung je Anfrage ohne Cache. OIDC-Adapter, JWKS und
Schlüsselwechsel (geprüft wird allein die Signatur mit festem Schlüssel). Prüfpunkte und Signaturen der Kette
(SPEC-222). Erhöhung der Version beim Zurückschreiben der Neuberechnung (SPEC-440 Nr. 2 a)): Sie fehlt, deshalb
entsteht kein Versionskonflikt zwischen Profil und Neuberechnung. Zähler der Zuordnungen und weitere Zähler nach
SPEC-386 Nr. 6; Gültigkeitszeiträume der Zuweisungen; ruhende Beziehungen; unbestimmte Werte; Vermerk und Abweisung
im Lauf. Weiterleitung der Outbox (am Ende über 1 Mio. unverarbeitete Einträge), Verarbeitung der
Provisionierungsaufträge, Telemetrie. Lesbarkeitsfilter der Listen (der Abfragende liest alles) und die Stabilität
beim Blättern nach [LH-FA-51](../../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) e). Audit erfolgreicher
Lesezugriffe. Weitere Mandanten.

## 5. Lastprofil

Je Lauf 120 s Warmup mit demselben Profil nach `pg_prewarm` der Objekt- und Relationstabellen samt Indizes, dann 900 s
gemessen. Vor jedem Lauf holt der Lastgenerator die Versionen schon geänderter Objekte. Zeiten in Millisekunden am
Client, ab dem geplanten Sendezeitpunkt.

| Stand | Lauf | Operation | n | p50 | p95 | p99 | max | Ziel p95 | Urteil |
|---|---|---|---|---|---|---|---|---|---|
| Nachmessung | rechterelevant | Lesen | 81.015 | 2,71 | 3,61 | 5,52 | 19,0 | unter 200 | `PASS` |
| Nachmessung | rechterelevant | Ändern | 8985 | 10,64 | 14,30 | 18,20 | 31,6 | unter 500 | `PASS` |
| Nachmessung | nicht rechterelevant | Lesen | 81.156 | 2,74 | 3,56 | 5,42 | 104,5 | unter 200 | `PASS` |
| Nachmessung | nicht rechterelevant | Ändern | 8844 | 8,36 | 10,82 | 14,95 | 193,1 | unter 500 | `PASS` |
| Hauptlauf | rechterelevant | Lesen | 80.921 | 2,73 | 3,60 | 5,45 | 50,8 | unter 200 | `PASS` |
| Hauptlauf | rechterelevant | Ändern | 9079 | 9,96 | 13,45 | 17,50 | 77,7 | unter 500 | `PASS` |
| Hauptlauf | nicht rechterelevant | Lesen | 80.896 | 2,75 | 3,51 | 5,32 | 22,1 | unter 200 | `PASS` |
| Hauptlauf | nicht rechterelevant | Ändern | 9104 | 8,01 | 10,04 | 13,55 | 25,6 | unter 500 | `PASS` |

Kein Lauf hatte einen Fehler. Jeder sendet 90.000 Anfragen in 900 s (100,0 je Sekunde). `verifyChain` ist nach jedem der
vier Läufe `OK`; nach der Abfragen-Phase (§6) ist sie nicht gelaufen. Die Entscheidung unter dem Zähler macht die
rechterelevante Änderung im Median 0,7 ms langsamer.

**Anteile am Server in der Nachmessung**, p50 / p95 in Millisekunden:

| Spanne | rechterelevant | nicht rechterelevant |
|---|---|---|
| Lesen gesamt | 1,73 / 2,33 | 1,72 / 2,23 |
| davon Policy | 1,23 / 1,65 | 1,20 / 1,63 |
| Token prüfen | 0,12 / 0,20 | 0,11 / 0,15 |
| Ändern gesamt | 9,27 / 12,97 | 7,16 / 9,21 |
| Warten auf den Rechtezähler | 0,34 / 0,80 | 0,34 / 0,50 |
| davon Policy-Entscheidung in der Transaktion | 2,75 / 3,57 | 2,78 / 3,54 |
| davon Prüfung auf eigene Vorteile mit Vorabberechnung und Zielvergleich | 1,39 / 1,94 | — |
| Warten am Kettenkopf | 0,22 / 0,36 | 0,22 / 0,36 |
| Kettenkopf bis nach dem Commit | 1,59 / 2,18 | 1,61 / 2,06 |
| Commit | 1,09 / 1,46 | 1,10 / 1,41 |
| Zähler exklusiv gehalten (Sperre bis nach dem Commit) | 8,58 / 11,59 | — (geteilt) |

Zwischen Client und Server liegen beim Lesen rund 1 ms, beim Ändern rund 1,4 ms (Takt, Netz, HTTP).

## 6. Berechtigungsabfragen

900 s nach 120 s Warmup neben dem Lastprofil mit rechterelevanten Änderungen (dessen Werte ohne Warmup: Lesen p95
4,0 ms, Ändern p95 15,2 ms). Ein Faden, eine Abfrage zur Zeit; je Runde ein zufälliges Objekt mit einem Principal, der
es ändern darf, und einem, der es lesen darf. Seiten zu 500 Einträgen; vollständig jede fünfte Runde. Zeiten in
Millisekunden am Client, Nachmessung (1085 Runden).

| Abfrage | n | Treffer | p50 | p95 | p99 | max |
|---|---|---|---|---|---|---|
| Einzelentscheidung (Ändern und Lesen) | 2170 | — | 2,16 | 3,94 | 5,00 | 9,0 |
| Stapel mit 100 Einträgen | 1085 | — | 91,0 | 123,9 | 134,9 | 156,9 |
| Objektliste Ändern (Beziehungsweg), erste Seite | 1085 | 500 | 279,3 | 363,3 | 400,5 | 689,5 |
| Objektliste Ändern (Beziehungsweg), vollständig | 217 | 2000 | 750,0 | 870,6 | 901,7 | 951,5 |
| Objektliste Lesen (Rolle), erste Seite | 1085 | 500 | 2,53 | 3,43 | 4,32 | 9,9 |
| Objektliste Lesen (Rolle), vollständig | 217 | 200.000 | 868,0 | 1153,7 | 1219,4 | 4083,7 |
| Identitätenliste Ändern, erste Seite | 1085 | 99 bis 108 | 50,8 | 60,3 | 65,1 | 89,0 |
| Identitätenliste Ändern, vollständig | 217 | 99 bis 108 | 46,3 | 58,5 | 63,7 | 65,0 |
| Identitätenliste Lesen, erste Seite | 1085 | 500 | 4,86 | 10,30 | 292,9 | 320,2 |
| Identitätenliste Lesen, vollständig | 217 | 1000 | 53,1 | 345,5 | 863,9 | 898,0 |

- **Liste gegen Einzelentscheidung:** je Runde fünf Einträge der ersten Seite der Objektliste Ändern einzeln
  entschieden, 5425 Stichproben, keine Abweichung. Nicht geprüft: die übrigen drei Listen und die Gegenrichtung
  (nicht gelistete Objekte sind nicht erlaubt).
- **Stapel:** 100 Einzelentscheidungen nacheinander in einem Aufruf, je mit eigenen Lesezugriffen; die Zuweisungen
  werden einmal gelesen. Ein Stapel kostet so viel wie rund 40 Einzelentscheidungen.
- **Objektliste Ändern:** Jede Seite bestimmt alle Kandidaten unter den besessenen Einheiten (bis 100.000 Objekte
  eines Baums) und filtert nach Typ, Abteilung und Sperrkennzeichen; der Preis hängt an der Größe des Teilbaums, nicht
  an der Seite. Die Objektliste Lesen folgt dem Index auf Typ und Kennung und kostet je Seite wenige Millisekunden.
- **Identitätenliste Lesen:** zweigipflig (p50 4,9 ms, p99 293 ms). Die Ursache ist nicht untersucht; naheliegend ist
  ein Plan der Datenbank, der je nach Typ die Zuweisungen anders verbindet.
- Abwesende Identitäten: Die Listen weisen E2 (Zeitfenster) als unberücksichtigt aus und erscheinen dann nicht als
  vollständig ([LH-FA-51](../../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) f)).

Der Hauptlauf maß dieselben Abfragen 600 s nach 60 s Warmup und kam auf dieselbe Lage (Einzelentscheidung p95 3,9 ms,
Objektliste Ändern je Seite p95 366 ms); seine Werte des Hintergrunds enthalten die Warmup-Minute.

## 7. Zusagen

- **[LH-QA-05](../../../../../spec/lastenheft.md#lh-qa-05--api-performance), Lesen p95 unter 200 ms
  (`API_READ_P95_MS`):** hält im Prototyp. p95 3,6 ms, Abstand Faktor 55.
- **[LH-QA-05](../../../../../spec/lastenheft.md#lh-qa-05--api-performance), Mutation p95 unter 500 ms
  (`API_MUTATION_P95_MS`):** hält im Prototyp. p95 14,3 ms rechterelevant, 10,8 ms sonst, Abstand Faktor 35.
- **[LH-QA-40](../../../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung), Dauer der vier Abfragearten:**
  gemessen, ein Zielwert ist nicht festgelegt (§6). Die Objektliste über Beziehungswege kostet vollständig bis 0,9 s,
  die über Rollen mit 200.000 Treffern bis 1,2 s.
- **[LH-FA-51](../../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) e), Liste gleich Einzelentscheidung:**
  in 5425 Stichproben gehalten; nur eine Liste und eine Richtung geprüft.
- **[LH-QA-13](../../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
  Kette deckt den Bestand:** hält im Prototyp, ohne Prüfpunkte und Signaturen. Ladeweg über die Ports; `verifyChain`
  nach dem letzten Lauf über 2.115.278 Ereignisse `OK`.
- **SPEC-203 Nr. 1, Messbestand über die Ports, wiederholbar:** hält im Prototyp. 39 Minuten je Ladung, gemessen mit
  dem ersten Stand (ohne Versionshistorie der Anlage); Aufträge der Neuberechnung vor dem Warmup verarbeitet, die
  Outbox nicht; SPEC-203 erlaubt das Sichern des Stands für weitere Läufe. Die Protokolle nennen weder Commit noch
  Zusammensetzung des Modells, wie SPEC-203 Nr. 1 und SPEC-399 a) es vom Bericht des Gates verlangen; die
  Zusammensetzung steht in §3, der Stand in §4.
- **[LH-QA-06](../../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung):** hier nicht
  gemessen. Die Skalierung mit einem und zwei Workern misst der
  [Messbericht slice-001](messbericht-slice-001.md); dieser Bericht liefert nur die Haltezeit des Zählers (§8).

Keine gemessene Zusage hält nicht; Alternativen mit Preis entfallen. Für die Objektliste über Beziehungswege gibt es
keinen Zielwert. Soll sie schneller werden, wäre ein Index über Einheit, Typ und Abteilung oder ein gespeicherter Pfad
der Einheiten der nächste Schritt; der Preis ist die Pflege bei jeder Änderung einer Relation.

## 8. Grenzen der Aussage

- **Abstand statt Nachweis.** Der Prototyp lässt aus, was §4 nennt; das Framework kostet mehr. Der Abstand zu den
  Zielwerten (Faktor 35 bis 55) ist die Aussage, nicht die Zahl.
- **Serialisierung je Mandant.** Bei 10 rechterelevanten Änderungen je Sekunde halten die Änderungen den exklusiven
  Zähler rund 9 % der Zeit (10 × 8,6 ms). Dazu kommt die Neuberechnung: Im rechterelevanten Lauf der Nachmessung stieg
  der Zähler um 14.614 bei 8985 Änderungen; die übrigen 5629 Erhöhungen sind Bündel der Neuberechnung, deren Haltezeit
  nicht gemessen ist. Warten auf den Zähler bleibt in den Läufen des Lastprofils unter 1 ms p95, neben den Abfragen
  (§6) bei 1,02 ms. Die Obergrenze je Mandant für Änderungen liegt in diesem Aufbau bei höchstens rund 115
  rechterelevanten Befehlen je Sekunde (Kehrwert der Haltezeit p50), abzüglich der Zeit, die die Neuberechnung den
  Zähler hält, und nicht bei der Laderate: Eine Anlage hält den Zähler kürzer als eine Änderung mit Prüfung. Unter
  Gedränge kann die Haltezeit wachsen; gemessen ist sie nur bei geringer Last.
- **Ein Mandant**, wie SPEC-203 Nr. 1 vorgibt. Mehrere Mandanten teilen Datenbank und Kerne, nicht Zähler und Kette.
- **Große Änderungen** sind nicht gemessen: Das Profil ändert Attribute einzelner Objekte. Eine Relation an einer
  oberen Einheit lässt die Prüfung nach SPEC-386 Nr. 4 d) über bis zu 100.000 Objekte laufen; der Aufwand dafür ist
  nicht gemessen.
- **Rechner:** eine VM mit schnellem Commit (p50 1,1 ms). Auf einem CI-Runner mit langsamerem Datenträger wächst vor
  allem die Zeit vom Kettenkopf bis zum Commit; die Laderate sinkt und die Haltezeit des Zählers steigt.
- **Lastgenerator:** Er misst ab dem geplanten Sendezeitpunkt, verpasst also keine Verzögerung durch Rückstau; Fehler
  zählen mit ihrer Dauer. Er lief auf einem eigenen Kern (1 vCPU).
