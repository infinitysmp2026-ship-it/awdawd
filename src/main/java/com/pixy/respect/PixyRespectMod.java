package com.pixy.respect;

import com.pixy.respect.command.RespectCommands;
import com.pixy.respect.net.RespectPosePayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.network.ServerPlayerEntity;

public class PixyRespectMod implements ModInitializer {
    public static final String MOD_ID = "pixyrespect";

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playS2C().register(RespectPosePayload.ID, RespectPosePayload.CODEC);

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                RespectCommands.register(dispatcher));

        // Late joiners must see poses that are already active.
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> RespectManager.syncTo(handler.player));

        // Never leave a stuck state behind.
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                RespectManager.set(server, handler.player.getUuid(), RespectPose.NONE));

        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (entity instanceof ServerPlayerEntity p) {
                RespectManager.set(p.getServer(), p.getUuid(), RespectPose.NONE);
            }
        });

        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) ->
                RespectManager.set(newPlayer.getServer(), newPlayer.getUuid(), RespectPose.NONE));

        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, origin, destination) ->
                RespectManager.set(player.getServer(), player.getUuid(), RespectPose.NONE));

        ServerLifecycleEvents.SERVER_STOPPED.register(server -> RespectManager.clearAll());
    }
}
