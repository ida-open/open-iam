# Ein Wechsel des gebundenen Doubles nimmt Zweigen ohne seinen neuen Zugang den Fall

**Sub-Area:** `*`

Das gebundene Double bekommt einen Zugang, den der Code optional nutzt (hier `PortableRecalculationBlocks`); die
Fälle laufen danach allein im Zweig mit dem Zugang, und der Zweig ohne ihn hat in `make test` keinen Fall mehr. Kein
Fall wird rot, nur eine Mutation des Zweigs bleibt grün; sie ist an der Basis rot. Der Zweig kommt erst durch ein
zweites Double ohne den Zugang zurück. Nahe bei `tragende-stelle-ohne-fall`, dort fehlt der Fall von Beginn an, hier
nimmt ihn die Änderung des Doubles.
