package com.fallon.dlc.module;

import com.fallon.dlc.module.impl.movement.AutoSprint;
import com.fallon.dlc.module.impl.combat.KillAura;
public final class ModuleRegistry {

    public static final ModuleManager MANAGER = new ModuleManager();

    private ModuleRegistry() {
    }

    public static void init() {
        MANAGER.register(new KillAura());
        MANAGER.register(new AutoSprint());
        MANAGER.register(new Module("FullBright", Category.RENDER));
        MANAGER.register(new Module("NoSlow", Category.MOVEMENT));
        MANAGER.register(new Module("AntiAFK", Category.MISC));
        MANAGER.register(new Module("TestModule", Category.PLAYER));
    }
}
