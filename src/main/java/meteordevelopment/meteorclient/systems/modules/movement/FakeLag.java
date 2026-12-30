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
        .description("How long to hold movement packets before releasing them together.")
        .defaultValue(250)
        .min(50)
        .max(1000)
        .sliderMin(50)
        .sliderMax(1000)
        .build()
    );

    private final Object queueLock = new Object();
    private final ArrayDeque<QueuedPacket> queue = new ArrayDeque<>();
    private long releaseAtNanos;

    public FakeLag() {
        super(Categories.Movement, "fake-lag", "Holds movement packets briefly, then releases them together.");
    }

    @EventHandler
    private void onSendPacket(PacketEvent.Send event) {
        if (!Utils.canUpdate() || event.isCancelled()) return;
        if (!(event.packet instanceof ServerboundMovePlayerPacket packet)) return;

        synchronized (queueLock) {
            if (queue.isEmpty()) {
                releaseAtNanos = System.nanoTime() + delayMs.get() * 1_000_000L;
            }

            queue.addLast(new QueuedPacket(event.connection, packet));
        }

        event.cancel();
    }

    @EventHandler
    private void onTick(TickEvent.Post event) {
        flushIfReady();
    }

    @Override
    public void onDeactivate() {
        flushAll();
    }

    @Override
    public String getInfoString() {
        return delayMs.get() + "ms";
    }

    private void flushIfReady() {
        List<QueuedPacket> ready;

        synchronized (queueLock) {
            if (queue.isEmpty() || System.nanoTime() < releaseAtNanos) return;
            ready = drainQueue();
        }

        sendQueued(ready);
    }

    private void flushAll() {
        List<QueuedPacket> ready;

        synchronized (queueLock) {
            ready = drainQueue();
        }

        sendQueued(ready);
    }

    private List<QueuedPacket> drainQueue() {
        List<QueuedPacket> ready = new ArrayList<>(queue);
        queue.clear();
        releaseAtNanos = 0L;
        return ready;
    }

    private void sendQueued(List<QueuedPacket> packets) {
        for (QueuedPacket queued : packets) {
            queued.connection.send(queued.packet, null, true);
        }
    }

    private static final class QueuedPacket {
        private final Connection connection;
        private final ServerboundMovePlayerPacket packet;

        private QueuedPacket(Connection connection, ServerboundMovePlayerPacket packet) {
            this.connection = connection;
            this.packet = packet;
        }
    }
}
