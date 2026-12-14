package dev.fixyl.componentviewer.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

import net.minecraft.world.InteractionResult;

import dev.fixyl.componentviewer.control.Selection.CycleType;
import dev.fixyl.componentviewer.control.keyboard.Keyboard.Action;

public final class KeyboardEvents {

    private KeyboardEvents() {}

    public static final Event<CycleComponentCallback> CYCLE_COMPONENT_EVENT = EventFactory.createArrayBacked(CycleComponentCallback.class, listeners -> (cycleType, action) -> {
        for (CycleComponentCallback listener : listeners) {
            InteractionResult result = listener.onCycleComponent(cycleType, action);

            if (result != InteractionResult.PASS) {
                return result;
            }
        }

        return InteractionResult.PASS;
    });

    public static final Event<CopyActionCallback> COPY_ACTION_EVENT = EventFactory.createArrayBacked(CopyActionCallback.class, listeners -> () -> {
        for (CopyActionCallback listener : listeners) {
            listener.onCopyAction();
        }
    });

    @FunctionalInterface
    public static interface CycleComponentCallback {
        InteractionResult onCycleComponent(CycleType cycleType, Action action);
    }

    @FunctionalInterface
    public static interface CopyActionCallback {
        void onCopyAction();
    }

}
