package dev.fixyl.componentviewer.event;

import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;

import net.neoforged.neoforge.common.NeoForge;

import dev.fixyl.componentviewer.control.Selection.CycleType;
import dev.fixyl.componentviewer.control.TooltipLines;
import dev.fixyl.componentviewer.control.keyboard.Keyboard.Action;

public class NeoForgeEventDispatcher implements EventDispatcher {

    @Override
    public void invokeStartRenderEvent() {
        NeoForge.EVENT_BUS.post(new MixinEvents.StartRenderEvent());
    }

    @Override
    public InteractionResult invokeTooltipEvent(ItemStack itemStack, TooltipLines tooltip) {
        return NeoForge.EVENT_BUS.post(new MixinEvents.TooltipEvent(itemStack, tooltip)).getResult();
    }

    @Override
    public InteractionResult invokeKeyInputEvent(KeyEvent keyEvent, Action action) {
        return NeoForge.EVENT_BUS.post(new MixinEvents.KeyInputEvent(keyEvent, action)).getResult();
    }

    @Override
    public InteractionResult invokeButtonInputEvent(MouseButtonInfo mouseButtonInfo, Action action) {
        return NeoForge.EVENT_BUS.post(new MixinEvents.ButtonInputEvent(mouseButtonInfo, action)).getResult();
    }

    @Override
    public InteractionResult invokeMouseScrollEvent(double xOffset, double yOffset) {
        return NeoForge.EVENT_BUS.post(new MixinEvents.MouseScrollEvent(xOffset, yOffset)).getResult();
    }

    @Override
    public void invokeClearToastManagerEvent() {
        NeoForge.EVENT_BUS.post(new MixinEvents.ClearToastManagerEvent());
    }

    @Override
    public InteractionResult invokeCycleComponentEvent(CycleType cycleType, Action action) {
        return NeoForge.EVENT_BUS.post(new KeyboardEvents.CycleComponentEvent(cycleType, action)).getResult();
    }

    @Override
    public void invokeCopyActionEvent() {
        NeoForge.EVENT_BUS.post(new KeyboardEvents.CopyActionEvent());
    }

}
