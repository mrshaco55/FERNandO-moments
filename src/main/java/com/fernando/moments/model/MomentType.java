package com.fernando.moments.model;

/**
 * Pluginin yakalayabildigi moment (an) turleri.
 * Her tur, config.yml icindeki "moment-types" bolumunden acilip kapatilabilir.
 */
public enum MomentType {

    FIRST_JOIN("İlk Giriş", "first-join"),
    JOIN_MILESTONE("Giriş Kilometre Taşı", "join-milestone"),
    PLAYTIME_MILESTONE("Oynama Süresi", "playtime-milestone"),
    LEVEL_MILESTONE("Seviye Atlama", "level-milestone"),
    FIRST_KILL("İlk Kill", "first-kill"),
    KILL_STREAK("Kill Serisi", "kill-streak"),
    FIRST_DEATH("İlk Ölüm", "first-death"),
    FIRST_DIAMOND("İlk Elmas", "first-diamond"),
    FIRST_NETHERITE("İlk Netherite", "first-netherite"),
    ITEM_MILESTONE("Eşya Kilometre Taşı", "item-milestone"),
    ADVANCEMENT("Başarım", "advancement"),
    CAPSULE_OPENED("Kapsül Açılışı", null),
    CUSTOM("Özel An", "custom");

    private final String defaultName;
    private final String configKey;

    MomentType(String defaultName, String configKey) {
        this.defaultName = defaultName;
        this.configKey = configKey;
    }

    public String getDefaultName() {
        return defaultName;
    }

    /** config.yml moment-types bolumundeki anahtar; null ise yapilandirilamaz. */
    public String getConfigKey() {
        return configKey;
    }
}
