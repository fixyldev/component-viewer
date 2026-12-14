package dev.fixyl.componentviewer.event;

import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;

import dev.fixyl.componentviewer.control.Selection.CycleType;
import dev.fixyl.componentviewer.control.keyboard.Keyboard.Action;
import dev.fixyl.componentviewer.control.TooltipLines;

public class FabricEventDispatcher implements EventDispatcher {

    @Override
    public void invokeStartRenderEvent() {
        MixinEvents.START_RENDER_EVENT.invoker().onStartRender();
    }

    @Override
    public InteractionResult invokeTooltipEvent(ItemStack itemStack, TooltipLines tooltip) {
        return MixinEvents.TOOLTIP_EVENT.invoker().onTooltip(itemStack, tooltip);
    }

    @Override
    public InteractionResult invokeKeyInputEvent(KeyEvent keyEvent, Action action) {
        return MixinEvents.KEY_INPUT_EVENT.invoker().onKeyInput(keyEvent, action);
    }

    @Override
    public InteractionResult invokeButtonInputEvent(MouseButtonInfo mouseButtonInfo, Action action) {
        return MixinEvents.BUTTON_INPUT_EVENT.invoker().onButtonInput(mouseButtonInfo, action);
    }

    @Override
    public InteractionResult invokeMouseScrollEvent(double xOffset, double yOffset) {
        return MixinEvents.MOUSE_SCROLL_EVENT.invoker().onMouseScroll(xOffset, yOffset);
    }

    @Override
    public void invokeClearToastManagerEvent() {
        MixinEvents.CLEAR_TOAST_MANAGER_EVENT.invoker().onClearToastManager();
    }

    @Override
    public InteractionResult invokeCycleComponentEvent(CycleType cycleType, Action action) {
        return KeyboardEvents.CYCLE_COMPONENT_EVENT.invoker().onCycleComponent(cycleType, action);
    }

    @Override
    public void invokeCopyActionEvent() {
        KeyboardEvents.COPY_ACTION_EVENT.invoker().onCopyAction();
    }
}
