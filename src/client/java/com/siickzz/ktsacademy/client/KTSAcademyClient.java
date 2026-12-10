package com.siickzz.ktsacademy.client;

import com.siickzz.ktsacademy.KTSAcademy;
import com.siickzz.ktsacademy.client.network.ClientNetworking;
import net.fabricmc.api.ClientModInitializer;

/**
 * Client entrypoint. Only loaded by the game client, never by the dedicated server.
 * Put here everything visual: HUD, screens, keybinds, renderers...
 */
public final class KTSAcademyClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        KTSAcademy.LOGGER.info("Initializing {} client", KTSAcademy.MOD_NAME);
        ClientNetworking.register();
    }
}
