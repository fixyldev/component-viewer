package dev.fixyl.componentviewer.event;

import net.neoforged.bus.api.Event;

import dev.fixyl.componentviewer.control.Selection.CycleType;
import dev.fixyl.componentviewer.control.keyboard.Keyboard.Action;

public final class KeyboardEvents {

    private KeyboardEvents() {}

    public static class CycleComponentEvent extends InteractionResultEvent {

        public final CycleType cycleType;
        public final Action action;

        public CycleComponentEvent(CycleType cycleType, Action action) {
            this.cycleType = cycleType;
            this.action = action;
        }
    }

    public static class CopyActionEvent extends Event {}

}
