package com.siickzz.ktsacademy.core.config;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Main config: {@code config/ktsacademy/academy.json}.
 * Every module also has its own file next to it.
 */
public final class AcademyConfig {
    public static final String FILE_NAME = "academy.json";

    private static AcademyConfig instance = new AcademyConfig();

    /** Prefix added in front of every message sent by the mod (supports § color codes). */
    public String prefix = "§6[§eAcademy§6]§r ";

    /** Logs extra information useful while developing. */
    public boolean debug = false;

    /** Module id -> enabled. Unknown modules are added automatically with {@code true}. Requires a restart. */
    public Map<String, Boolean> modules = new LinkedHashMap<>();

    public static AcademyConfig get() {
        return instance;
    }

    public static void load() {
        instance = ConfigManager.load(FILE_NAME, AcademyConfig.class, AcademyConfig::new);
        if (instance.modules == null) {
            instance.modules = new LinkedHashMap<>();
        }
    }

    public static void save() {
        ConfigManager.save(FILE_NAME, instance);
    }

    public boolean isModuleEnabled(String moduleId) {
        return modules.computeIfAbsent(moduleId, id -> true);
    }
}
