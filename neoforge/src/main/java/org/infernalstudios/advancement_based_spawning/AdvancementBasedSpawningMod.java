package org.infernalstudios.advancement_based_spawning;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;

@Mod(Abs.MODID)
public class AdvancementBasedSpawningMod {

    public AdvancementBasedSpawningMod() {
        NeoForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void addReloadListener(AddReloadListenerEvent event) {
        event.addListener(new AbsLoader());
    }

    @SubscribeEvent
    public void checkSpawns(FinalizeSpawnEvent event) {
        if (Abs.shouldCancelSpawn(event.getLevel(), event.getEntity(), event.getSpawnType())) {
            event.setSpawnCancelled(true);
        }
    }
}