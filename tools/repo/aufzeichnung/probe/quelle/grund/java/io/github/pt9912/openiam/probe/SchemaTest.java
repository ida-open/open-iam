package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.Test;

class SchemaTest {
    @Test
    void fall() throws Exception {
        SchemaTest.class.getResourceAsStream("/ddl/schema.sql").close();
    }
}
