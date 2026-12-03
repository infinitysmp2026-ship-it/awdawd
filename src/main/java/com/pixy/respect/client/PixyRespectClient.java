package com.pixy.respect.client;

import com.pixy.respect.RespectPose;
import com.pixy.respect.net.RespectPosePayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class PixyRespectClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(RespectPosePayload.ID, (payload, context) ->
                context.client().execute(() ->
                        ClientRespectState.receive(payload.player(), RespectPose.fromId(payload.pose()))));

        ClientTickEvents.END_CLIENT_TICK.register(client -> ClientRespectState.tick());

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> ClientRespectState.clear());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientRespectState.clear());
    }
}
