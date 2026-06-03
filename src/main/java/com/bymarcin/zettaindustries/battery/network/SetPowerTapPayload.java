package com.bymarcin.zettaindustries.battery.network;

import com.bymarcin.zettaindustries.ZettaIndustries;
import com.bymarcin.zettaindustries.battery.blockentity.BatteryPowerTapBlockEntity;
import com.bymarcin.zettaindustries.battery.menu.BatteryPowerTapMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SetPowerTapPayload(BlockPos pos, int transfer, String label) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SetPowerTapPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(ZettaIndustries.MOD_ID, "set_power_tap")
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, SetPowerTapPayload> STREAM_CODEC = StreamCodec.ofMember(
            SetPowerTapPayload::write,
            SetPowerTapPayload::new
    );

    public SetPowerTapPayload(RegistryFriendlyByteBuf buffer) {
        this(buffer.readBlockPos(), buffer.readInt(), buffer.readUtf(PowerTapUpdatePayload.MAX_LABEL_LENGTH));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SetPowerTapPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            if (!player.level().isLoaded(payload.pos())) {
                return;
            }
            if (!(player.containerMenu instanceof BatteryPowerTapMenu menu) || !menu.getPowerTapPos().equals(payload.pos()) || !menu.stillValid(player)) {
                return;
            }
            if (player.distanceToSqr(payload.pos().getX() + 0.5D, payload.pos().getY() + 0.5D, payload.pos().getZ() + 0.5D) > 64.0D) {
                return;
            }

            BlockEntity blockEntity = player.level().getBlockEntity(payload.pos());
            if (blockEntity instanceof BatteryPowerTapBlockEntity powerTap) {
                powerTap.setTransfer(payload.transfer());
                powerTap.setLabel(payload.label());
                BatteryPayloads.sendPowerTapUpdateToOpenMenus(player.server, powerTap);
            }
        });
    }

    private void write(RegistryFriendlyByteBuf buffer) {
        buffer.writeBlockPos(pos);
        buffer.writeInt(transfer);
        buffer.writeUtf(label, PowerTapUpdatePayload.MAX_LABEL_LENGTH);
    }
}
