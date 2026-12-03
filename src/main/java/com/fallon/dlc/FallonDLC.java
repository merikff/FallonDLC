
package com.fallon.dlc;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FallonDLC implements ClientModInitializer {

    public static final String NAME = "FallonDLC";
    public static final String VERSION = "1.0.0";

    public static final Logger LOGGER =
            LoggerFactory.getLogger(NAME);

    @Override
    public void onInitializeClient() {
        LOGGER.info("FallonDLC successfully initialized!");
    }
}
