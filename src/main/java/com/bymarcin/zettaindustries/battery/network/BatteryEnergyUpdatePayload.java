package com.bymarcin.zettaindustries.battery.network;

import com.bymarcin.zettaindustries.ZettaIndustries;
import com.bymarcin.zettaindustries.battery.menu.BatteryControllerMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record BatteryEnergyUpdatePayload(BlockPos pos, long storedEnergy, long capacity) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<BatteryEnergyUpdatePayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(ZettaIndustries.MOD_ID, "battery_energy_update")
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, BatteryEnergyUpdatePayload> STREAM_CODEC = StreamCodec.ofMember(
            BatteryEnergyUpdatePayload::write,
            BatteryEnergyUpdatePayload::new
    );

    public BatteryEnergyUpdatePayload(RegistryFriendlyByteBuf buffer) {
        this(buffer.readBlockPos(), buffer.readLong(), buffer.readLong());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(BatteryEnergyUpdatePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player().containerMenu instanceof BatteryControllerMenu menu && menu.getControllerPos().equals(payload.pos())) {
                menu.setEnergyValues(payload.storedEnergy(), payload.capacity());
            }
        });
    }

    private void write(RegistryFriendlyByteBuf buffer) {
        buffer.writeBlockPos(pos);
        buffer.writeLong(storedEnergy);
        buffer.writeLong(capacity);
    }
}
