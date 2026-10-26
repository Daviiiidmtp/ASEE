package org.openapitools;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "espacios.database.path=target/espacios-test.db")
class OpenApiGeneratorApplicationTests {

    @Test
    void contextLoads() {
    }

}