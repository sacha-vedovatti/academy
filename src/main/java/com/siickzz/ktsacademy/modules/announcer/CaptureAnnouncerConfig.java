package com.siickzz.ktsacademy.modules.announcer;

/**
 * {@code config/ktsacademy/capture_announcer.json}
 * <p>
 * Placeholders: {@code {player}}, {@code {pokemon}}, {@code {level}}.
 */
public final class CaptureAnnouncerConfig {
    public boolean announceShiny = true;
    public boolean announceLegendary = true;
    public boolean announceMythical = true;
    public boolean announceUltraBeast = true;

    public String shinyMessage = "§e✦ §b{player} §7a capturé un §e{pokemon} shiny §7(niv. {level}) !";
    public String legendaryMessage = "§6★ §b{player} §7a capturé le légendaire §6{pokemon} §7!";
    public String mythicalMessage = "§d★ §b{player} §7a capturé le fabuleux §d{pokemon} §7!";
    public String ultraBeastMessage = "§5◆ §b{player} §7a capturé l'Ultra-Chimère §5{pokemon} §7!";
}
