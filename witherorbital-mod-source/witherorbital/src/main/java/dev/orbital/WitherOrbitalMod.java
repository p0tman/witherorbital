package dev.orbital;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

public class WitherOrbitalMod implements ModInitializer {
    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                OrbitalCommand.register(dispatcher));
        ServerTickEvents.END_SERVER_TICK.register(server -> OrbitalManager.tick());
    }
}
