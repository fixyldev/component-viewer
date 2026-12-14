package dev.fixyl.componentviewer.event;

import static net.minecraft.world.InteractionResult.PASS;

import net.minecraft.world.InteractionResult;

public class UpdatableInteractionResult {

    private InteractionResult result = PASS;

    public void update(final InteractionResult newResult) {
        if (newResult != PASS) {
            result = newResult;
        }
    }

    public InteractionResult get() {
        return result;
    }

}
