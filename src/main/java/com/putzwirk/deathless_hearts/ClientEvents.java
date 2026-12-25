package com.putzwirk.deathless_hearts;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public final class ClientEvents {
    private ClientEvents() {
    }

    public static void register() {
        FMLCommonHandler.instance().bus().register(new ClientEvents());
        MinecraftForge.EVENT_BUS.register(new ClientOverlayHandler());
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            ClientInputTracker.tick();
        }
    }
}
