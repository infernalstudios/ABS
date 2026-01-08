package org.infernalstudios.advancement_based_spawning;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod(Abs.MODID)
public class AdvancementBasedSpawningMod {

    public AdvancementBasedSpawningMod() {
        MinecraftForge.EVENT_BUS.register(this);

    }

    @SubscribeEvent
    public void addReloadListener(AddReloadListenerEvent event) {
        event.addListener(new AbsLoader());
    }

    @SubscribeEvent
    public void checkSpawns(MobSpawnEvent.FinalizeSpawn event) {
        if (Abs.shouldCancelSpawn(event.getLevel(), event.getEntity(), event.getSpawnType())) {
            event.setSpawnCancelled(true);
        }
    }
}