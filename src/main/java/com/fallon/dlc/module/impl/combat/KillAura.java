package com.fallon.dlc.module.impl.combat;

import com.fallon.dlc.module.Category;
import com.fallon.dlc.module.Module;
import com.fallon.dlc.setting.BooleanSetting;
import com.fallon.dlc.setting.NumberSetting;
import com.fallon.dlc.setting.ModeSetting;

public class KillAura extends Module {

    public final NumberSetting range =
        new NumberSetting("Range", 3.5, 1.0, 6.0, 0.1);

public final BooleanSetting players =
        new BooleanSetting("Players", true);

public final BooleanSetting mobs =
        new BooleanSetting("Mobs", false);

public final BooleanSetting throughWalls =
        new BooleanSetting("Through Walls", false);

public final ModeSetting rotation =
        new ModeSetting("Rotation", "Test1", "Test1");

public final NumberSetting rotationSpeed =
        new NumberSetting("Rotation Speed", 180.0, 30.0, 360.0, 5.0);
    public KillAura() {
        super("KillAura", Category.COMBAT);
    }

}
