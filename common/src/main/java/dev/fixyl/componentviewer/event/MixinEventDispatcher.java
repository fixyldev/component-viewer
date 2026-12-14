package dev.fixyl.componentviewer.event;

import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;

import dev.fixyl.componentviewer.control.TooltipLines;
import dev.fixyl.componentviewer.control.keyboard.Keyboard.Action;

/**
 * Defines an event dispatcher used to dispatch
 * events originating from mixins.
 */
public interface MixinEventDispatcher {

    void invokeStartRenderEvent();
    InteractionResult invokeTooltipEvent(ItemStack itemStack, TooltipLines tooltip);
    InteractionResult invokeKeyInputEvent(KeyEvent keyEvent, Action action);
    InteractionResult invokeButtonInputEvent(MouseButtonInfo mouseButtonInfo, Action action);
    InteractionResult invokeMouseScrollEvent(double xOffset, double yOffset);
    void invokeClearToastManagerEvent();

}
