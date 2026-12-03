package com.fallon.dlc;

import com.fallon.dlc.hud.HudManager;
import com.fallon.dlc.module.ModuleKeybindHandler;
import com.fallon.dlc.module.ModuleTickHandler;
import com.fallon.dlc.module.ModuleRegistry;
import com.fallon.dlc.gui.ClickGuiManager;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FallonDLC implements ClientModInitializer {

    public static final String NAME = "FallonDLC";
    public static final String VERSION = "1.0.0";
    public static final Logger LOGGER = LoggerFactory.getLogger(NAME);

    @Override
    public void onInitializeClient() {
      ModuleRegistry.init();
      ModuleTickHandler.init();
      ModuleKeybindHandler.init();
      ClickGuiManager.init();
      HudManager.init();
       
        LOGGER.info("FallonDLC successfully initialized!");
    }
}
