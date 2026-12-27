package com.yourname.godzillamod;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod("godzillamod")
public class GodzillaMod {
    public GodzillaMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        GodzillaTitanAllInOne.ENTITIES.register(modEventBus);
        ArcaneVortexAllInOne.ITEMS.register(modEventBus);
        ArcaneVortexAllInOne.CREATIVE_TABS.register(modEventBus);
    }
}
