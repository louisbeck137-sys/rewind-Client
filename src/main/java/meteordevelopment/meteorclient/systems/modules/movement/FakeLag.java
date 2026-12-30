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
import net.minecraft.network.protocol.Packet;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

public class FakeLag extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<Integer> ping = sgGeneral.add(new IntSetting.Builder()
        .name("ping")
        .description("Additional client-to-server latency in milliseconds. Delays all outgoing packets, including keep-alive replies.")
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
        super(Categories.Movement, "fake-lag", "Adds artificial network latency by delaying outgoing packets.");
    }

    @EventHandler
    private void onSendPacket(PacketEvent.Send event) {
        if (!Utils.canUpdate() || event.isCancelled()) return;

        long releaseAtNanos = System.nanoTime() + ping.get() * 1_000_000L;

        synchronized (queueLock) {
            queue.addLast(new QueuedPacket(event.connection, event.packet, releaseAtNanos));
        }

        event.cancel();
    }

    @EventHandler
    private void onTick(TickEvent.Post event) {
        flushReady();
    }

    @Override
    public void onDeactivate() {
        flushAll();
    }

    @Override
    public String getInfoString() {
        return ping.get() + "ms";
    }

    private void flushReady() {
        List<QueuedPacket> ready = new ArrayList<>();
        long now = System.nanoTime();

        synchronized (queueLock) {
            while (!queue.isEmpty() && queue.peekFirst().releaseAtNanos <= now) {
                ready.add(queue.removeFirst());
            }
        }

        sendQueued(ready);
    }

    private void flushAll() {
        List<QueuedPacket> ready;

        synchronized (queueLock) {
            ready = new ArrayList<>(queue);
            queue.clear();
        }

        sendQueued(ready);
    }

    private void sendQueued(List<QueuedPacket> packets) {
        for (QueuedPacket queued : packets) {
            queued.connection.send(queued.packet, null, true);
        }
    }

    private static final class QueuedPacket {
        private final Connection connection;
        private final Packet<?> packet;
        private final long releaseAtNanos;

        private QueuedPacket(Connection connection, Packet<?> packet, long releaseAtNanos) {
            this.connection = connection;
            this.packet = packet;
            this.releaseAtNanos = releaseAtNanos;
        }
    }
}
