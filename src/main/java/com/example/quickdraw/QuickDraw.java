package com.example.quickdraw;

import net.fabricmc.api.ModInitializer;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;

public class QuickDraw implements ModInitializer {
    public static final String MOD_ID = "quickdraw";
    public static final RegistryKey<Enchantment> QUICK_DRAW =
            RegistryKey.of(RegistryKeys.ENCHANTMENT, Identifier.of(MOD_ID, "quick_draw"));

    @Override
    public void onInitialize() {
        // The enchantment itself is data-driven (see data/quickdraw/enchantment/quick_draw.json).
        // The draw-speed effect is applied in LivingEntityMixin.
    }

    /** Returns the Quick Draw level on the stack (0 if none). */
    public static int getLevel(ItemStack stack) {
        ItemEnchantmentsComponent enchants = EnchantmentHelper.getEnchantments(stack);
        for (RegistryEntry<Enchantment> entry : enchants.getEnchantments()) {
            if (entry.matchesKey(QUICK_DRAW)) {
                return enchants.getLevel(entry);
            }
        }
        return 0;
    }
}
