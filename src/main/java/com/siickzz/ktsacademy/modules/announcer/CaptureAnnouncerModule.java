package com.siickzz.ktsacademy.modules.announcer;

import com.cobblemon.mod.common.api.Priority;
import com.cobblemon.mod.common.api.events.CobblemonEvents;
import com.cobblemon.mod.common.api.events.pokemon.PokemonCapturedEvent;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.siickzz.ktsacademy.core.config.ConfigManager;
import com.siickzz.ktsacademy.core.module.AcademyModule;
import com.siickzz.ktsacademy.util.Messages;
import kotlin.Unit;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

/**
 * Example module: broadcasts rare captures (shiny, legendary, mythical, ultra beast) to the whole server.
 * Use it as a template for new modules.
 */
public final class CaptureAnnouncerModule implements AcademyModule {
    private static final String CONFIG_FILE = "capture_announcer.json";

    private CaptureAnnouncerConfig config = new CaptureAnnouncerConfig();

    @Override
    public String id() {
        return "capture_announcer";
    }

    @Override
    public void initialize() {
        loadConfig();
        CobblemonEvents.POKEMON_CAPTURED.subscribe(Priority.NORMAL, event -> {
            onCapture(event);
            return Unit.INSTANCE;
        });
    }

    @Override
    public void reload(MinecraftServer server) {
        loadConfig();
    }

    private void loadConfig() {
        config = ConfigManager.load(CONFIG_FILE, CaptureAnnouncerConfig.class, CaptureAnnouncerConfig::new);
    }

    private void onCapture(PokemonCapturedEvent event) {
        ServerPlayerEntity player = event.getPlayer();
        Pokemon pokemon = event.getPokemon();
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }

        String template = pickTemplate(pokemon);
        if (template == null) {
            return;
        }

        String message = Messages.format(template, "player", player.getName().getString(), "pokemon", pokemon.getSpecies().getTranslatedName().getString(), "level", String.valueOf(pokemon.getLevel()));
        Messages.broadcast(server, Messages.prefixed(Text.literal(message)));
    }

    /** Most prestigious category first; shiny is the fallback for regular species. */
    private String pickTemplate(Pokemon pokemon) {
        if (config.announceMythical && pokemon.isMythical()) {
            return config.mythicalMessage;
        }
        if (config.announceLegendary && pokemon.isLegendary()) {
            return config.legendaryMessage;
        }
        if (config.announceUltraBeast && pokemon.isUltraBeast()) {
            return config.ultraBeastMessage;
        }
        if (config.announceShiny && pokemon.getShiny()) {
            return config.shinyMessage;
        }
        return null;
    }
}
