/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.systems.modules.movement;

import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.Utils;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

public class FakeLag extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<Integer> delayMs = sgGeneral.add(new IntSetting.Builder()
        .name("delay")
        .description("How long to delay outgoing movement packets.")
        .defaultValue(250)
        .min(50)
        .max(1000)
        .sliderMin(50)
        .sliderMax(1000)
        .build()
    );

    private final Object queueLock = new Object();
    private final ArrayDeque<QueuedPacket> queue = new ArrayDeque<>();

    public FakeLag() {
        super(Categories.Movement, "fake-lag", "Delays movement packets sent to the server.");
    }

    @EventHandler
    private void onSendPacket(PacketEvent.Send event) {
        if (!Utils.canUpdate() || event.isCancelled()) return;
        if (!(event.packet instanceof ServerboundMovePlayerPacket packet)) return;

        long releaseAt = System.nanoTime() + delayMs.get() * 1_000_000L;

        synchronized (queueLock) {
            queue.addLast(new QueuedPacket(event.connection, packet, releaseAt));
        }

        event.cancel();
    }

    @EventHandler
    private void onTick(TickEvent.Post event) {
        flush(false);
    }

    @Override
    public void onDeactivate() {
        flush(true);
    }

    @Override
    public String getInfoString() {
        return delayMs.get() + "ms";
    }

    private void flush(boolean force) {
        long now = System.nanoTime();
        List<QueuedPacket> ready = new ArrayList<>();

        synchronized (queueLock) {
            while (!queue.isEmpty() && (force || queue.peekFirst().releaseAt <= now)) {
                ready.add(queue.removeFirst());
            }
        }

        for (QueuedPacket queued : ready) {
            queued.connection.send(queued.packet, null, true);
        }
    }

    private static final class QueuedPacket {
        private final Connection connection;
        private final ServerboundMovePlayerPacket packet;
        private final long releaseAt;

        private QueuedPacket(Connection connection, ServerboundMovePlayerPacket packet, long releaseAt) {
            this.connection = connection;
            this.packet = packet;
            this.releaseAt = releaseAt;
        }
    }
}
