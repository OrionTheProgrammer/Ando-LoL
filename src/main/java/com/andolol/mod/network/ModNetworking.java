package com.andolol.mod.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public final class ModNetworking {
    private ModNetworking() {
    }

    public static void registerServerbound() {
        PayloadTypeRegistry.serverboundPlay().register(ApplyAnvilCustomizationPacket.TYPE, ApplyAnvilCustomizationPacket.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ApplyAnvilCustomizationPacket.TYPE, ApplyAnvilCustomizationPacket::handle);
    }
}
