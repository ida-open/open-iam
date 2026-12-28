# Validierung von slice-561

**Rolle** Validator · **Stand** `d1a594ae4` · **Empfänger** Planner

**Bedarf.** Eine Person darf sich durch Angaben, von denen der Ablauf eines Prozesses abhängt, keinen
Zugriff selbst verschaffen. Das gilt auch dann, wenn eine andere Person den Prozess startet. Für einen
Zugriff auf ein Projekt muss die Herkunft der Angaben zum Angebot der richtigen Beziehungsart im eigenen
Mandanten zählen.
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und h),
[LH-FA-52](../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte)

**Eigener Vorteil.** Ich habe die vier bestandenen Fälle aus `GuardStandPostgresTest` und ihre
Erwartungen geprüft. Eine dritte Person stößt die Verarbeitung an. Stammt die Verknüpfung von der
begünstigten Person, bleibt ihre Abteilung bei `vertrieb`. Die Objektversion bleibt gleich und der
Prüfer findet im Audit die Abweisung mit `OWN_ADVANTAGE_REJECTED`. Bei fremdem Urheber gelingt dieselbe
Änderung. Das unterscheidet den Schutz vor Selbstbegünstigung von einer pauschalen Sperre.

**Parallelbetrieb.** Ändert sich die Quellrevision während der Prüfung, bricht der Versuch im
Rechtesnapshot ohne Wirkung ab. Beim erneuten Versuch greift die Abweisung. Fehlt nach einem Archivvermerk
die Herkunft, erklärt `CAUSES_MISSING` im Audit die ausgebliebene Änderung. Die neun Fälle von
`ProcessGuardTest` bestanden auf beiden JDKs. Sie belegen unter anderem, dass jede Bedingung von
Anfang an die Urheber aller beteiligten Angaben berücksichtigt.

**Reichweite.** Für Angebote belegt der Speichervertrag die Trennung nach Mandant und Beziehungsart.
Das Löschen eines gleichnamigen Objekts lässt den Nachweis bestehen. Die
[Verifikation](2026-12-28-slice-561-verifikation.md) ordnet die produktiven Schreiber und die
Zugriffsschranke den Slices 508 und 750 zu. Der fachliche Nachweis für die Angebotslage endet am Speichervertrag.

**Ergebnis.** Validierung für den geprüften Prozesspfad und den Speichervertrag bestanden.
Die persönliche Betreiberabnahme steht aus. Beide E2E-Abschlussläufe liegen beim Planner.
