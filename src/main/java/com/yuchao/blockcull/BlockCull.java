package com.yuchao.blockcull;

import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;

@Mod(BlockCull.MOD_ID)
public final class BlockCull {
    public static final String MOD_ID = "blockcull";

    public BlockCull() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, BlockCullConfig.SPEC, "blockcull-client.toml");
    }
}
