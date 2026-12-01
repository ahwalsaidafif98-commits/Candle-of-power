package com.easyenchant;

import net.fabricmc.api.ModInitializer;

public class EasyEnchantMod implements ModInitializer {
    public static final String MOD_ID = "easyenchant";

    @Override
    public void onInitialize() {
        AnvilEnchant.daftar();
    }
}
