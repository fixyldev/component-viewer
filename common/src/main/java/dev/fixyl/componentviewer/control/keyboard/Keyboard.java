package dev.fixyl.componentviewer.control.keyboard;

import java.util.List;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;

import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.world.InteractionResult;

import dev.fixyl.componentviewer.DisablableMod;
import dev.fixyl.componentviewer.config.keymapping.AdvancedKeyMapping;
import dev.fixyl.componentviewer.config.keymapping.CycleSelectionKeyMapping;
import dev.fixyl.componentviewer.config.keymapping.EnumOptionKeyMapping;
import dev.fixyl.componentviewer.config.keymapping.KeyMappings;
import dev.fixyl.componentviewer.config.keymapping.TickedKeyMapping;
import dev.fixyl.componentviewer.config.option.BooleanOption;
import dev.fixyl.componentviewer.control.Selection.CycleType;
import dev.fixyl.componentviewer.event.EventDispatcher;
import dev.fixyl.componentviewer.event.UpdatableInteractionResult;
import dev.fixyl.componentviewer.screen.ConfigScreen;

/**
 * The base keyboard class which handles all logic related to
 * key presses and key mappings in general.
 * <p>
 * This class handles platform-agnostic logic only and needs to be
 * extended to add platform-specific logic, like registering
 * key mappings.
 */
public abstract class Keyboard {

    protected final Minecraft minecraftClient;
    protected final DisablableMod disablableMod;
    protected final EventDispatcher eventDispatcher;

    protected final AdvancedKeyMapping[] keyMappings;
    protected final List<TickedKeyMapping> tickedKeys;
    protected final List<CycleSelectionKeyMapping> cycleSelectionKeys;
    /*
     * Suppress warning for usage of a raw type.
     * There is no feasible way to fix this,
     * and the parameterized type doesn't matter in this case.
     */
    @SuppressWarnings("rawtypes")
    protected final List<EnumOptionKeyMapping> enumOptionKeys;

    private final BooleanOption alternativeCopyModifierKey;
    private final BooleanOption allowCyclingOptionsWhileInScreen;

    protected Keyboard(
        Minecraft minecarftClient,
        DisablableMod disablableMod,
        EventDispatcher eventDispatcher,
        KeyMappings keyMappings,
        BooleanOption alternativeCopyModifierKey,
        BooleanOption allowCyclingOptionsWhileInScreen
    ) {
        this.minecraftClient = minecarftClient;
        this.disablableMod = disablableMod;
        this.eventDispatcher = eventDispatcher;

        this.keyMappings = keyMappings.getKeyMappings();
        this.tickedKeys = keyMappings.getSubClassKeyMappings(TickedKeyMapping.class);
        this.cycleSelectionKeys = keyMappings.getSubClassKeyMappings(CycleSelectionKeyMapping.class);
        this.enumOptionKeys = keyMappings.getSubClassKeyMappings(EnumOptionKeyMapping.class);

        this.alternativeCopyModifierKey = alternativeCopyModifierKey;
        this.allowCyclingOptionsWhileInScreen = allowCyclingOptionsWhileInScreen;
    }

    /**
     * This method should be called once per client-tick.
     * <p>
     * Specifically, after all other client-logic has run.
     *
     * @implNote
     * Ticked key mappings are not disabled when this mod
     * is disabled. This is to allow opening the config
     * screen, and to allow potential option cycling
     * key mappings to update their toast references normally.
     */
    public void onEndClientTick() {
        for (TickedKeyMapping tickedKey : this.tickedKeys) {
            tickedKey.onEndClientTick();
        }
    }

    /**
     * This method should be called each time a keyboard key is pressed,
     * held or released. That key is then passed as an argument.
     *
     * @param keyEvent the key as a key event
     * @param action the action of the key input
     */
    public InteractionResult onKeyInput(KeyEvent keyEvent, Action action) {
        if (action == Action.UNKNOWN) {
            return InteractionResult.PASS;
        }

        Key key = InputConstants.getKey(keyEvent);
        setDownStateForAll(key, action);

        if (!disablableMod.isModDisabled()) {
            if (action.isDown() && isCopy(keyEvent)) {
                eventDispatcher.invokeCopyActionEvent();
            }

            return onInput(key, action);
        }

        return InteractionResult.PASS;
    }

    /**
     * This method should be called each time a mouse button is pressed,
     * held or released. That button is then passed as an argument.
     *
     * @param mouseButtonInfo the mouse button
     * @param action the action of the mouse button input
     */
    public InteractionResult onButtonInput(MouseButtonInfo mouseButtonInfo, Action action) {
        if (action == Action.UNKNOWN) {
            return InteractionResult.PASS;
        }

        Key key = Type.MOUSE.getOrCreate(mouseButtonInfo.button());
        setDownStateForAll(key, action);

        if (!disablableMod.isModDisabled()) {
            return onInput(key, action);
        }

        return InteractionResult.PASS;
    }

    /**
     * This will clear all toasts currently playing for any
     * option cycle key mapping.
     *
     * @see EnumOptionKeyMapping#clearToast()
     */
    public void clearAllOptionCycleToasts() {
        for (EnumOptionKeyMapping<?> enumOptionKey : this.enumOptionKeys) {
            enumOptionKey.clearToast();
        }
    }

    private InteractionResult onInput(Key key, Action action) {
        UpdatableInteractionResult result = new UpdatableInteractionResult();

        for (CycleSelectionKeyMapping cycleKey : cycleSelectionKeys) {
            if (cycleKey.matchesKey(key)) {
                CycleType cycleType = cycleKey.getCycleType();
                result.update(eventDispatcher.invokeCycleComponentEvent(cycleType, action));
            }
        }

        if (action.isDown() && isCyclingOptionsPossible()) {
            for (EnumOptionKeyMapping<?> enumOptionKey : enumOptionKeys) {
                enumOptionKey.cycleEnumIfKeyMatches(key);
            }
        }

        return result.get();
    }

    private void setDownStateForAll(Key key, Action action) {
        boolean isDown = (action != Action.RELEASE);

        for (AdvancedKeyMapping keyMapping : this.keyMappings) {
            if (keyMapping.matchesKey(key)) {
                keyMapping.setDownAnywhere(isDown);
            }
        }
    }

    private boolean isCopy(KeyEvent keyEvent) {
        return keyEvent.key() == InputConstants.KEY_C && (
            (this.alternativeCopyModifierKey.getBooleanValue())
                ? keyEvent.hasAltDown()
                : keyEvent.hasControlDown()
        );
    }

    private boolean isCyclingOptionsPossible() {
        // Not possible when not in any world
        if (this.minecraftClient.level == null || this.minecraftClient.player == null) {
            return false;
        }

        // Possible if no screen is open
        if (this.minecraftClient.gui.screen() == null) {
            return true;
        }

        // Possible if option allows in-screen cycling and
        // the current screen is not a config screen of this mod
        return (
            this.allowCyclingOptionsWhileInScreen.getBooleanValue()
            && !(this.minecraftClient.gui.screen() instanceof ConfigScreen)
        );
    }

    /**
     * Represents the action of a key or button input.
     * <p>
     * Is either {@code PRESS}, {@code RELEASE} or {@code REPEAT}.
     * Can also be {@code UNKNOWN}.
     */
    public enum Action {
        PRESS,
        RELEASE,
        REPEAT,
        UNKNOWN;

        public boolean isDown() {
            return this == PRESS || this == REPEAT;
        }

        /**
         * Get an {@link Action} enum from an action int.
         *
         * @param action the action as an int
         * @return the action as an enum
         */
        public static Action fromInt(final int action) {
            return switch (action) {
                case 1 -> PRESS;
                case 0 -> RELEASE;
                case -1 -> REPEAT;
                default -> UNKNOWN;
            };
        }
    }

}
