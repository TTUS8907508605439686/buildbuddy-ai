package com.titussmp.buildbuddy;

import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(BuildBuddy.MOD_ID)
public final class BuildBuddy {
    public static final String MOD_ID = "buildbuddy";
    public static final Logger LOGGER = LoggerFactory.getLogger("BuildBuddy AI");

    public BuildBuddy() {
        LOGGER.info("BuildBuddy AI initialized. Create integration is enabled.");
    }
}
