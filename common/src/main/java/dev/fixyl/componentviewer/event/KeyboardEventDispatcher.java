package dev.fixyl.componentviewer.event;

import net.minecraft.world.InteractionResult;

import dev.fixyl.componentviewer.control.Selection.CycleType;
import dev.fixyl.componentviewer.control.keyboard.Keyboard.Action;

/**
 * Defines an event dispatcher used to dispatch
 * keyboard-tied events only.
 */
public interface KeyboardEventDispatcher {

    InteractionResult invokeCycleComponentEvent(CycleType cycleType, Action action);
    void invokeCopyActionEvent();

}
