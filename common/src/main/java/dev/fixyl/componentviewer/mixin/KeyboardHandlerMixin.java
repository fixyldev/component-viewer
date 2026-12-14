package dev.fixyl.componentviewer.mixin;

import static net.minecraft.world.InteractionResult.PASS;
import static net.minecraft.world.InteractionResult.SUCCESS;

import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.world.InteractionResult;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.fixyl.componentviewer.ComponentViewer;
import dev.fixyl.componentviewer.control.keyboard.Keyboard.Action;

@Mixin(value = KeyboardHandler.class)
public final class KeyboardHandlerMixin {

    private KeyboardHandlerMixin() {}

    @Inject(method = "keyPress(JILnet/minecraft/client/input/KeyEvent;)V", at = @At(value = "HEAD"), cancellable = true)
    private void keyPress(long handle, int action, KeyEvent keyEvent, CallbackInfo callback) {
        Minecraft minecraftClient = Minecraft.getInstance();

        if (handle == 0L || handle != minecraftClient.getWindow().handle()) {
            return;
        }

        InteractionResult result = ComponentViewer.dispatchEventWithResultSafely(dispatcher ->
            dispatcher.invokeKeyInputEvent(keyEvent, Action.fromInt(action))
        ).orElse(PASS);

        if (result == SUCCESS) {
            // Don't update last input type here! We don't wanna
            // switch to keyboard controls when cycling through
            // components with the keyboard.
            minecraftClient.getFramerateLimitTracker().onInputReceived();
            callback.cancel();
        }
    }

}
