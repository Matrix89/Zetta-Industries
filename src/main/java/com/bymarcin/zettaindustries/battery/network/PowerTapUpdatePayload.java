package com.bymarcin.zettaindustries.battery.network;

import com.bymarcin.zettaindustries.ZettaIndustries;
import com.bymarcin.zettaindustries.battery.menu.BatteryPowerTapMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record PowerTapUpdatePayload(BlockPos pos, int transferCurrent, int transferMax, String label) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<PowerTapUpdatePayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(ZettaIndustries.MOD_ID, "power_tap_update")
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, PowerTapUpdatePayload> STREAM_CODEC = StreamCodec.ofMember(
            PowerTapUpdatePayload::write,
            PowerTapUpdatePayload::new
    );

    static final int MAX_LABEL_LENGTH = 64;

    public PowerTapUpdatePayload(RegistryFriendlyByteBuf buffer) {
        this(buffer.readBlockPos(), buffer.readInt(), buffer.readInt(), buffer.readUtf(MAX_LABEL_LENGTH));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(PowerTapUpdatePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player().containerMenu instanceof BatteryPowerTapMenu menu && menu.getPowerTapPos().equals(payload.pos())) {
                menu.setTransferValues(payload.transferCurrent(), payload.transferMax());
                menu.setLabel(payload.label());
            }
        });
    }

    private void write(RegistryFriendlyByteBuf buffer) {
        buffer.writeBlockPos(pos);
        buffer.writeInt(transferCurrent);
        buffer.writeInt(transferMax);
        buffer.writeUtf(label, MAX_LABEL_LENGTH);
    }
}
