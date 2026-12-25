package com.putzwirk.deathless_hearts;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod(modid = Constants.MOD_ID, name = Constants.MOD_NAME, version = "1.0.0", acceptedMinecraftVersions = "[1.12.2]", acceptableRemoteVersions = "*")
public class DeathlessHearts {
    public DeathlessHearts() {
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        DeathlessHeartsConfig config = DeathlessHeartsConfig.get();
        Constants.LOG.info("Deathless Hearts loaded with baseMinutes={}, minutesPerBonus={}, maxBonus={}, afkSeconds={}",
                config.baseMinutes, config.minutesPerBonus, config.maxBonus, config.afkSeconds);
        DeathlessHeartsNetwork.init();
        MinecraftForge.EVENT_BUS.register(this);
        FMLCommonHandler.instance().bus().register(this);
        if (FMLCommonHandler.instance().getSide().isClient()) {
            ClientEvents.register();
        }
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        event.registerServerCommand(new DeathlessCommands());
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            net.minecraft.server.MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
            if (server != null) {
                DeathlessHeartsLogic.onServerTick(server);
            }
        }
    }

    @SubscribeEvent
    public void onDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof EntityPlayerMP) {
            DeathlessHeartsLogic.onDeath((EntityPlayerMP) event.getEntity());
        }
    }

    @SubscribeEvent
    public void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.player instanceof EntityPlayerMP) {
            DeathlessHeartsLogic.onRespawn((EntityPlayerMP) event.player);
        }
    }

    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.player instanceof EntityPlayerMP) {
            DeathlessHeartsLogic.onLogin((EntityPlayerMP) event.player);
        }
    }
}
