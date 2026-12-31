**Vorgang:** slice-572
**Fund:** Bei gleicher CPU-Zuteilung änderte sich die Fremdlast. In A liefen zeitweise eine Prüfung von
slice-567 im Vorlauf und die serielle Kontrolle von slice-816 im Nachlauf. Der Abschlusslauf von
slice-816 überlappte erst mit B. Im zweiten Nachlauf fielen die Kontrollen der Katalogquellen
und des Verzeichnisses in A, der Embedded-Abschluss von 572 und die Gateläufe in B.
Die Unterschiede der Reihen belegen keine Ursache der abweichenden Quoten.
**Quelle:** [Messbericht](../../../../../adr/belege/0137/messbericht-slice-572.md) und
[zweiter Nachlauf](../../../../../adr/belege/0137/messbericht-slice-572-nachlauf-2.md).
