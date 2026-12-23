# Review-Report: Lastenheft-Draft zur Situationsklassifikation (R1) — 2026-12-22

**Review-Art:** Design — Lastenheft-Ergänzung gegen den externen Antrag, die geltenden Anforderungen und
verbindlichen Connector-Verträge.

**Gegenstand:** Patch auf `00ed7c1be683bb7202983edf95cccf028c2fe0ce`, Lastenheft 0.112.0 → 0.113.0 (Draft).

**Skill:** `.harness/skills/reviewer.md` @ Version 12 · <!-- d-check:ignore (Adopter-spezifischer Skill-Pfad) -->
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-22

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext** (die Verträge, gegen die geprüft wurde):

- [CR](../plan/cr/CR-situationsklassifikation-des-vorab-abgleichs-antrag-entwurf.md), §§ 2–6,
  SHA-256 `0120e28cd2a8d4a4db6002023197956e73147a44bc1df83b7b2a3af5d262648b`.
- [Abschließender Entscheidungsabgleich](2026-12-20-cr-situationsklassifikation-entscheidungsabgleich.md), F-1 bis F-6
  geschlossen, Antragstatus erhalten.
- R1 `lastenheft.patch` SHA-256 `26b95034014aba9d86436a7253869e5b08b26a292d8d00b189a8ca0b938490fa`;
  isolierte neue Anforderung SHA-256 `90b10e92cbb426c5897804089f82cab9e735b8f8865972f0e63659b0b0590747`;
  vollständiges Entwurfsdokument SHA-256 `8107e49e0ca5f65d84cb118ca8ded7f623197327f3e6414483ed2b63d0afb174`.
- Geltendes Lastenheft [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung),
  insbesondere c), e), f), h), i) und l),
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) e), i)–l),
  [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) Erstübernahme,
  [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) und
  [LH-QA-01](../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik).
- SPEC-675 Nr. 1–5, SPEC-676 Nr. 1–3, SPEC-677 Nr. 2–5, SPEC-678 Nr. 1–2, SPEC-679 Nr. 1–3,
  SPEC-682 Nr. 1–2, ARC-222 und ARC-223, [ADR-0120](../plan/adr/0120-provisionierung-als-optionale-blf-bibliothek.md),
  die Planung von slice-541 und ihr Vorgänger slice-559.
- `AGENTS.md`, `harness/README.md`, `harness/conventions.md`, `v7.0.0` · `regelwerk/modul-03-spec.md` §Ziel-Form:
  Akzeptanzkriterium, Reviewer-Skill und Review-Report-Vorlage.

---

## Findings

Jedes Finding folgt §Output-Schema des Reviewer-Skills.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Bei erstmalig unvollständiger Bedarfsermittlung fehlt die bisherige Einstufung; bei unvollständiger Bedarfsermittlung nach früherem `bestätigt` und neu unlesbarem bzw. widersprüchlichem Zielzustand verlangen e) und a)/c) unterschiedliche Situationen. Auch bestätigte Zielabwesenheit bei Wegfall des letzten Bedarfs erfüllt c) und e) zugleich; die genau-eine-Zusage gibt kein eindeutiges Testorakel vor. | Antrag §3 a), c), e) und Entscheidung 3; [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), i) | R1 `spec/lastenheft.md` e) „bleibt die bisherige Einstufung bestehen“ und a) „Lässt sich ein Objekt nicht eindeutig klassifizieren, gilt es als mehrdeutig.“ | nein — widersprüchliche normative Sollwerte; der vorgesehene Unit-Test braucht erst die eindeutig bestätigte Zuordnung. | Überlappende Zustandsregeln ohne eindeutiges Orakel |
| F-2 | HIGH | Die zugesagte Entscheidung zwischen fehlendem und widersprechendem Zielmarker bei lokalem Beleg benötigt belegbar unterschiedliche Befunde; der generische `ReadResult` garantiert dafür nur einen optionalen booleschen Marker. R1 c) setzt für den positiven Fall das Fehlen widersprechender Marker voraus, ohne nachweisbare Abwesenheit gegen eine mit vorhandenen Fakten unbekannte Fremdmarkerlage abzugrenzen; auch ein auftragsspezifischer Beleg in f) muss tatsächlich nachweisbar sein. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i), SPEC-675 Nr. 4, SPEC-678 Nr. 1–2; Antrag §3 b)/c)/f) und Entscheidung 1 | R1 `spec/lastenheft.md` c) „sofern keine widersprechenden fremden Eigentumsmerkmale vorliegen“; f) „Weist ein Zielobjekt die Eigentumsmerkmale dieses Auftrags nach“; b) „Vorhandene Port- und Connector-Verträge ... bleiben unverändert.“ | nein — der vorhandene Vertragsfall läuft mit den spezifizierten Lesefakten; eine Bibliotheksprüfung darf zusätzliche Markersemantik erst nach ihrer Feststellung als Eingang voraussetzen. | Zugesagte Entscheidung ohne gesicherten Eingangsbeleg |
| F-3 | HIGH | R1 d) verlangt allgemein die konkrete Vorschau der Feldänderungen des Zielobjekts vor der Übernahmefreigabe. Die geltende IAM-Automatik kennt eine ausdrücklich vorab freigegebene Zielkonfiguration, die auf bei ihrer Freigabe noch unbekannte künftige Fälle angewandt wird; [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) fordert in solchen Fällen die reguläre Ausführung ohne erneute individuelle Freigabe. | [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) j), l), [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) Boundary (Erstübernahme), [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) c); Antrag §3 d), §5 | R1 `spec/lastenheft.md` d) „Vor der Freigabe werden die Feldänderungen und Zuordnungen ausgewiesen, die das Objekt durch die Übernahme erhalten würde.“ | nein — erst die eindeutige fachliche Geltungsabgrenzung liefert eine widerspruchsfreie Prüfbasis für die vorhandenen und zusätzlichen Abnahmefälle. | Zwei Stellen derselben Festlegung ohne Abgleich |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Vollständigkeit des überarbeiteten Antrags in R1 a)–i), Kriterien und Out-of-Scope | Geprüft; alle Antragsgegenstände aus §§ 3–6 sind übertragen. Die konkrete Normkollision F-1 bis F-3 ist vor der Freigabe zu klären. |
| Antrag, Entscheidung 1 und frühere F-1-Korrektur | Geprüft, ohne weiteren Befund. Lokaler Eigentumsbeleg, Identitätsbindung, widersprechende Fremdmerkmale, Nachzug nur in unterstützten und freigegebenen Feldern und Fall ohne Markerunterstützung sind enthalten. Bei Erstübernahme gelten der Verwaltungsumfang, die tatsächlichen Markerfähigkeiten und der Eigentumsnachweis auch durch den Verweis auf c). |
| Antrag, Entscheidung 2 und frühere F-2-Korrektur | Geprüft, ohne weiteren Befund. Alle drei garantierten Wiederaufnahmewege sind erfasst; `CONVERGENT_SET` enthält beide Ergebnisse nach der garantierten Wirkungsfrist. Erneute Schreibprüfungen, Sperre oder Quarantäne, volle Verifikation und autorisierte auditierte Entscheidung erhalten den bestehenden Vertrag. Die auftragsbezogene Belegbarkeit ist Teil von F-2 dieses Reviews. |
| Antrag, Entscheidung 3 | Geprüft, ohne weiteren Befund. Verwaist vor bestätigt, Neuberechnung für verbleibenden Bedarf, keine automatische Entfernung, ausdrückliche Löschfreigabe, vollständige Inventur und Bedarfsermittlung als Grundlage sind erfasst. F-1 dieses Reviews betrifft die kombinierte Zuordnung. |
| Antrag §3 h)/i), §4 und §5 | Geprüft, ohne weiteren Befund. Alle sechs Mindestaktionen, negative Fälle, vollständige eindeutige Zuordnung, Meldungen, Sperren, Bibliotheksprüfung ohne weitere Umgebung, Dokumentation, vorhandene Vertrags- und Signaturprüfungen, Ausschluss ausführbarer Kundenlogik und Einbindung künftiger Fachdomänen sind zugesagt. |
| Geltende IAM-Inventur und Schutzgrenzen | Geprüft, ohne weiteren Befund. Bestehende eigene Inventur-Einstufungen und vorherige Anforderungen bleiben erhalten. F-3 dieses Reviews betrifft die konkrete Vorschau-/Freigabeform. |
| `spec/architecture.md`, [ADR-0120](../plan/adr/0120-provisionierung-als-optionale-blf-bibliothek.md) und geplante Extraktion | Geprüft, ohne weiteren Befund. Gemeinsame optionale Bibliothek, fachdomänenspezifische Autorisierung, Connector-Rolle und Portgrenze bleiben erhalten. |
| Fester Patch, Draft-Kopf, ID, Historie, bisherige Vertragsnormen | Geprüft, ohne Befund. Die SHA-256-Werte aller vier Eingangsartefakte stimmen. `git apply --check --whitespace=error-all` besteht in privater Kopie; der angewandte Patch reproduziert den vollständigen Entwurf mit identischem Hash. Drei Hunks ändern Draft-Kopf, fügen die nächstfreie funktionale Anforderung 63 ein und ergänzen die Historie mit dem externen CR. Bestehende Anforderungen und übrige Historie sind bytegleich. |
| Referenzrichtung und Lastenheft-Zielform | Geprüft, ohne Befund. Interne LH-Verweise, Beschreibung mit Happy-, Boundary- und Negative-Kriterien, Out-of-Scope sowie der externe CR-Verweis in der Historie entsprechen der Ziel-Form. Keine ADR-, Slice- oder Technik-Spec-Kennung im neuen Lastenhefttext. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 3 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Überlappende Zustandsregeln ohne eindeutiges Orakel · Zugesagte Entscheidung ohne
 gesicherten Eingangsbeleg · Zwei Stellen derselben Festlegung ohne Abgleich

## Verdikt

**Merge-blockierend:** ja — drei fachlich relevante widersprüchliche bzw. unzureichend bedingte Zusagen vor Annahme.
Die frühere CR-Prüfung bleibt gültig für die damals geschlossenen Einzelbefunde; diese Prüfung betrachtet zusätzlich
jene Kombinationen und die Überführung in die verbindliche Gesamtanforderung.

**Übergabe:** Architect und Operator erhalten die Befunde zusammen. Für F-1 ist die fachliche Zuordnung für
unvollständig ermittelten Bedarf mit und ohne verlässliche frühere Klassifikation sowie bei neuen Zielbefunden
festzulegen. Dazu gehört der Rang der Zielabwesenheit gegenüber dem entfallenen Bedarf. Für F-2 ist der fachlich
verlangte Umfang auf tatsächlich nachweisbare Fakten,
zulässige
Eigentumsbelege und die konservative Behandlung unbestimmbarer Fakten zu beziehen; keine zusätzliche Fähigkeit des
Connectors kann vorausgesetzt werden. Für F-3 sind individuelle Übernahmefreigabe mit konkreter Vorschau und die
bereits wirksam freigegebene IAM-Automatik miteinander abzugleichen. Die verbindlichen Schutzgrenzen bleiben bei
allen drei Fragen maßgeblich. Eine enge fachliche Präzisierung kann in der Draft-Änderung vorgenommen und vor ihrer
Annahme erneut unabhängig geprüft werden. Der externe Antrag bleibt unverändert.

Prüfart: statischer Norm-, Abdeckungs- und Patch-Abgleich in fester privater Kopie. Kein Produktbau, keine
Ausführung von Tests und kein Gate-Lauf. Die späteren Produkt- und Vertragsnachweise bleiben erforderlich.
