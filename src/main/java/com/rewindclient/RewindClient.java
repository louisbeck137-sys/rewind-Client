package com.rewindclient;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RewindClient implements ClientModInitializer {
    public static final String MOD_ID = "rewind-client";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        LOGGER.info("Rewind Client loaded - Performance optimizations active");
    }
}