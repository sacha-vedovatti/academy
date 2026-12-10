package com.siickzz.ktsacademy;

import com.siickzz.ktsacademy.core.command.AcademyCommand;
import com.siickzz.ktsacademy.core.config.AcademyConfig;
import com.siickzz.ktsacademy.core.module.ModuleManager;
import com.siickzz.ktsacademy.core.network.AcademyNetworking;
import com.siickzz.ktsacademy.modules.announcer.CaptureAnnouncerModule;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Common entrypoint, loaded on both the dedicated server and the client
 * (the integrated server runs this code too).
 */
public final class KTSAcademy implements ModInitializer {
    public static final String MOD_ID = "ktsacademy";
    public static final String MOD_NAME = "KTS Academy";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);

    @Override
    public void onInitialize() {
        LOGGER.info("Initializing {} v{}", MOD_NAME, version());
        AcademyConfig.load();
        AcademyNetworking.registerCommon();

        ModuleManager modules = ModuleManager.get();
        modules.register(new CaptureAnnouncerModule());
        modules.initialize();
        AcademyCommand.register();
    }

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    public static String version() {
        return FabricLoader.getInstance().getModContainer(MOD_ID).map(container -> container.getMetadata().getVersion().getFriendlyString()).orElse("unknown");
    }
}
