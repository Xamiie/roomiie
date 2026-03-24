package com.roommate.platform;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.modulith.core.ApplicationModules;

@SpringBootTest(classes = RoommatePlatformApplication.class)
class RoommatePlatformApplicationTests extends com.roommate.platform.integration.AbstractIntegrationTest {

    ApplicationModules modules = ApplicationModules.of(RoommatePlatformApplication.class);

    @Test
    void contextLoads() {
    }

    @Test
    void verifyModulithStructure() {
        modules.verify();
    }
}
