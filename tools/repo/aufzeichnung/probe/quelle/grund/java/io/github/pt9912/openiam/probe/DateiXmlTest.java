package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.Test;

class DateiXmlTest {
    @Test
    void fall() throws Exception {
        javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(new java.io.File("dateien/xml"));
    }
}
