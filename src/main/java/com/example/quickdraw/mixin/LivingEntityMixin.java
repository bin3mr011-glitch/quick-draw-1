package com.example.quickdraw.mixin;

import com.example.quickdraw.QuickDraw;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.BowItem;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Shadow protected int itemUseTimeLeft;
    @Shadow public abstract boolean isUsingItem();
    @Shadow public abstract ItemStack getActiveItem();

    /**
     * Each tick the bow is drawn, burn extra "use time" so it charges faster.
     *   Level I   -> +25% speed (extra tick every 4 ticks)
     *   Level II  -> +50% speed (extra tick every 2 ticks)
     *   Level III -> +100% speed (extra tick every tick, full draw in ~0.5s)
     * Runs on client + server, so the pull animation stays in sync.
     */
    @Inject(method = "tickActiveItemStack", at = @At("HEAD"))
    private void quickdraw$fasterDraw(CallbackInfo ci) {
        if (!this.isUsingItem()) return;
        ItemStack stack = this.getActiveItem();
        if (!(stack.getItem() instanceof BowItem)) return;

        int level = QuickDraw.getLevel(stack);
        if (level <= 0) return;

        LivingEntity self = (LivingEntity) (Object) this;
        boolean extraTick = switch (level) {
            case 1 -> self.age % 4 == 0;
            case 2 -> self.age % 2 == 0;
            default -> true;
        };

        if (extraTick && this.itemUseTimeLeft > 1) {
            this.itemUseTimeLeft--;
        }
    }
}
