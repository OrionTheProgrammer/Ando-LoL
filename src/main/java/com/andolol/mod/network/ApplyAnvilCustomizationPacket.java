package com.andolol.mod.network;

import com.andolol.mod.AndololMod;
import com.andolol.mod.menu.AndololAnvilMenu;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public record ApplyAnvilCustomizationPacket(String name, String lore, String frames, int intervalTicks, boolean clear)
        implements CustomPacketPayload {
    private static final int MAX_NAME_LENGTH = 96;
    private static final int MAX_LORE_LENGTH = 160;
    private static final int MAX_FRAMES_LENGTH = 220;

    public static final Type<ApplyAnvilCustomizationPacket> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(AndololMod.MOD_ID, "apply_anvil_customization")
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, ApplyAnvilCustomizationPacket> STREAM_CODEC =
            StreamCodec.ofMember(ApplyAnvilCustomizationPacket::write, ApplyAnvilCustomizationPacket::read);

    public ApplyAnvilCustomizationPacket {
        name = clampText(name, MAX_NAME_LENGTH);
        lore = clampText(lore, MAX_LORE_LENGTH);
        frames = clampText(frames, MAX_FRAMES_LENGTH);
        intervalTicks = com.andolol.mod.item.AndololItemData.clampAnimationInterval(intervalTicks);
    }

    public static ApplyAnvilCustomizationPacket read(FriendlyByteBuf buffer) {
        return new ApplyAnvilCustomizationPacket(
                buffer.readUtf(MAX_NAME_LENGTH),
                buffer.readUtf(MAX_LORE_LENGTH),
                buffer.readUtf(MAX_FRAMES_LENGTH),
                buffer.readVarInt(),
                buffer.readBoolean()
        );
    }

    public void write(FriendlyByteBuf buffer) {
        buffer.writeUtf(name, MAX_NAME_LENGTH);
        buffer.writeUtf(lore, MAX_LORE_LENGTH);
        buffer.writeUtf(frames, MAX_FRAMES_LENGTH);
        buffer.writeVarInt(intervalTicks);
        buffer.writeBoolean(clear);
    }

    public static void handle(ApplyAnvilCustomizationPacket packet, ServerPlayNetworking.Context context) {
        ServerPlayer sender = context.player();
        context.server().execute(() -> {
            if (sender.containerMenu instanceof AndololAnvilMenu menu) {
                menu.applyCustomization(sender, packet.name, packet.lore, packet.frames, packet.intervalTicks, packet.clear);
            }
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private static String clampText(String value, int maxLength) {
        if (value == null || value.isBlank()) {
            return "";
        }
        String stripped = value.strip();
        return stripped.length() <= maxLength ? stripped : stripped.substring(0, maxLength);
    }
}
