package dev.fixyl.componentviewer.mixin;

import static net.minecraft.world.InteractionResult.PASS;
import static net.minecraft.world.InteractionResult.SUCCESS;

import net.minecraft.client.InputType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.world.InteractionResult;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.fixyl.componentviewer.ComponentViewer;
import dev.fixyl.componentviewer.control.keyboard.Keyboard.Action;

@Mixin(value = MouseHandler.class, priority = Integer.MIN_VALUE)
public final class MouseHandlerMixin {

    private MouseHandlerMixin() {}

    @Inject(method = "onButton(JLnet/minecraft/client/input/MouseButtonInfo;I)V", at = @At(value = "HEAD"), cancellable = true)
    private void onButton(long handle, MouseButtonInfo mouseButtonInfo, int action, CallbackInfo callback) {
        Minecraft minecraftClient = Minecraft.getInstance();

        if (handle == 0L || handle != minecraftClient.getWindow().handle()) {
            return;
        }

        InteractionResult result = ComponentViewer.dispatchEventWithResultSafely(dispatcher ->
            dispatcher.invokeButtonInputEvent(mouseButtonInfo, Action.fromInt(action))
        ).orElse(PASS);

        if (result == SUCCESS) {
            if (minecraftClient.gui.screen() != null) {
                minecraftClient.setLastInputType(InputType.MOUSE);
            }
            minecraftClient.getFramerateLimitTracker().onInputReceived();
            callback.cancel();
        }
    }

    @Inject(method = "onScroll(JDD)V", at = @At(value = "HEAD"), cancellable = true)
    private void onScroll(long handle, double xOffset, double yOffset, CallbackInfo callback) {
        Minecraft minecraftClient = Minecraft.getInstance();

        if (handle == 0L || handle != minecraftClient.getWindow().handle()) {
            return;
        }

        InteractionResult result = ComponentViewer.dispatchEventWithResultSafely(
            dispatcher -> dispatcher.invokeMouseScrollEvent(xOffset, yOffset)
        ).orElse(PASS);

        if (result == SUCCESS) {
            minecraftClient.setLastInputType(InputType.MOUSE);
            minecraftClient.getFramerateLimitTracker().onInputReceived();
            callback.cancel();
        }
    }

}
