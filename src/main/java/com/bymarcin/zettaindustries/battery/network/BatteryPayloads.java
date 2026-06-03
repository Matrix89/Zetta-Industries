package com.bymarcin.zettaindustries.battery.network;

import com.bymarcin.zettaindustries.battery.blockentity.BatteryControllerBlockEntity;
import com.bymarcin.zettaindustries.battery.blockentity.BatteryPowerTapBlockEntity;
import com.bymarcin.zettaindustries.battery.menu.BatteryControllerMenu;
import com.bymarcin.zettaindustries.battery.menu.BatteryPowerTapMenu;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class BatteryPayloads {
    private BatteryPayloads() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(BatteryEnergyUpdatePayload.TYPE, BatteryEnergyUpdatePayload.STREAM_CODEC, BatteryEnergyUpdatePayload::handle);
        registrar.playToClient(PowerTapUpdatePayload.TYPE, PowerTapUpdatePayload.STREAM_CODEC, PowerTapUpdatePayload::handle);
        registrar.playToServer(SetPowerTapPayload.TYPE, SetPowerTapPayload.STREAM_CODEC, SetPowerTapPayload::handle);
    }

    public static void sendEnergyUpdateToOpenMenus(MinecraftServer server, BatteryControllerBlockEntity controller) {
        BatteryEnergyUpdatePayload payload = new BatteryEnergyUpdatePayload(controller.getBlockPos(), controller.getStoredEnergy(), controller.getCapacity());
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.containerMenu instanceof BatteryControllerMenu menu && menu.getControllerPos().equals(controller.getBlockPos())) {
                PacketDistributor.sendToPlayer(player, payload);
            }
        }
    }

    public static void sendPowerTapUpdateToOpenMenus(MinecraftServer server, BatteryPowerTapBlockEntity powerTap) {
        PowerTapUpdatePayload payload = new PowerTapUpdatePayload(
                powerTap.getBlockPos(),
                powerTap.getTransferCurrent(),
                powerTap.getTransferMax(),
                powerTap.getLabel()
        );
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.containerMenu instanceof BatteryPowerTapMenu menu && menu.getPowerTapPos().equals(powerTap.getBlockPos())) {
                PacketDistributor.sendToPlayer(player, payload);
            }
        }
    }
}
