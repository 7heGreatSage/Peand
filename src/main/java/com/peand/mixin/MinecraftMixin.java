package com.peand.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {

    @Shadow
    private int rightClickDelay;

    @Shadow
    @Nullable
    public LocalPlayer player;

    @Shadow
    @Final
    public Options options;

    @Unique
    private boolean peand$armed = false;

    @Inject(method = "startUseItem", at = @At("HEAD"))
    private void peand$onStartUseItem(CallbackInfo ci) {
        if (this.player == null) {
            this.peand$armed = false;
            return;
        }

        // Consume the armed state on the first Wind Charge throw so normal
        // rightClickDelay (4 ticks) resumes immediately afterward.
        if (this.peand$armed && peand$canUseItem(this.player, Items.WIND_CHARGE)) {
            this.peand$armed = false;
            return;
        }

        // Arm when throwing an Ender Pearl while holding the use button.
        if (this.options.keyUse.isDown() && peand$canUseItem(this.player, Items.ENDER_PEARL)) {
            this.peand$armed = true;
        }
    }

    @Inject(
        method = "handleKeybinds",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/Minecraft;rightClickDelay:I",
            opcode = Opcodes.GETFIELD,
            ordinal = 0
        )
    )
    private void peand$bypassDelayForWindCharge(CallbackInfo ci) {
        if (!this.peand$armed || this.player == null) {
            return;
        }

        if (!this.options.keyUse.isDown()) {
            this.peand$armed = false;
            return;
        }

        if (peand$canUseItem(this.player, Items.WIND_CHARGE)) {
            this.rightClickDelay = 0;
        }
    }

    @Inject(method = "handleKeybinds", at = @At("TAIL"))
    private void peand$clearIfReleased(CallbackInfo ci) {
        if (this.peand$armed && !this.options.keyUse.isDown()) {
            this.peand$armed = false;
        }
    }

    @Unique
    private static boolean peand$canUseItem(LocalPlayer player, Item targetItem) {
        ItemStack mainHand = player.getMainHandItem();
        if (mainHand.is(targetItem)) {
            return !player.getCooldowns().isOnCooldown(mainHand);
        }
        ItemStack offHand = player.getOffhandItem();
        if (mainHand.isEmpty() && offHand.is(targetItem)) {
            return !player.getCooldowns().isOnCooldown(offHand);
        }
        return false;
    }
}
