package com.fernando.moments.gui;

import com.fernando.moments.FernandOMoments;
import com.fernando.moments.util.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

/** GUI yardimci metodlari. */
public final class GuiUtil {

    private GuiUtil() {
    }

    /** Envanterin bos slotlarini doldurur. */
    public static void fill(Inventory inventory, FernandOMoments plugin) {
        ItemStack filler = new ItemBuilder(plugin.getConfigs().getGuiFiller()).name(" ").build();
        for (int i = 0; i < inventory.getSize(); i++) {
            if (inventory.getItem(i) == null) {
                inventory.setItem(i, filler);
            }
        }
    }

    /** Geri donus butonu (sol alt). */
    public static ItemStack backItem(FernandOMoments plugin) {
        return new ItemBuilder(Material.ARROW)
                .name(plugin.getMessages().get("gui.back.name"))
                .build();
    }

    /** Sayfalama butonlari. */
    public static ItemStack previousItem(FernandOMoments plugin) {
        return new ItemBuilder(Material.SPECTRAL_ARROW)
                .name(plugin.getMessages().get("gui.previous.name"))
                .build();
    }

    public static ItemStack nextItem(FernandOMoments plugin) {
        return new ItemBuilder(Material.SPECTRAL_ARROW)
                .name(plugin.getMessages().get("gui.next.name"))
                .build();
    }

    /** Envanter boyutunu icerige gore hesaplar (9'un kati, en fazla 54). */
    public static int sizeFor(int items) {
        int rows = Math.max(1, (items + 8) / 9);
        return Math.min(6, rows) * 9;
    }

    /** Envanterin kenarlarini doldurur (sayfali gorunumler icin). */
    public static void fillBorders(Inventory inventory, FernandOMoments plugin) {
        ItemStack filler = new ItemBuilder(plugin.getConfigs().getGuiFiller()).name(" ").build();
        int size = inventory.getSize();
        for (int i = 0; i < 9; i++) {
            if (inventory.getItem(i) == null) {
                inventory.setItem(i, filler);
            }
            if (inventory.getItem(size - 9 + i) == null) {
                inventory.setItem(size - 9 + i, filler);
            }
        }
    }

    /** Envanteri acar. */
    public static void open(Player player, Inventory inventory) {
        player.openInventory(inventory);
    }

    /** Baslik olusturur. */
    public static Inventory create(String title, int size) {
        return Bukkit.createInventory(null, size, title);
    }
}
