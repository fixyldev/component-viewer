package dev.fixyl.componentviewer.control.notification;

import java.util.Objects;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastManager;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

import dev.fixyl.componentviewer.annotation.NullPermitted;
import dev.fixyl.componentviewer.config.option.EnumOption;
import dev.fixyl.componentviewer.config.option.EnumOption.OptionEnum;

public class EnumOptionToast<E extends Enum<E> & OptionEnum> implements Toast {

    private static final Identifier BACKGROUND_SPRITE = Identifier.withDefaultNamespace("toast/advancement");
    private static final long DURATION = 2000L;

    private static final int TEXT_LEFT_MARGIN = 8;
    private static final int TEXT_FIRST_ROW = 7;
    private static final int TEXT_SECOND_ROW = 18;

    private static final int FIRST_ROW_COLOR = ARGB.opaque(TextColor.DARK_AQUA.getValue());
    private static final int SECOND_ROW_COLOR = ARGB.opaque(TextColor.WHITE.getValue());

    private final EnumOption<E> option;
    private final String translationKey;

    private long totalDuration = DURATION;
    private boolean shouldResetTimer = false;
    private Toast.Visibility wantedVisibility = Toast.Visibility.HIDE;

    public EnumOptionToast(final EnumOption<E> option, final @NullPermitted String translationKey) {
        this.option = option;
        this.translationKey = Objects.requireNonNullElse(translationKey, option.getTranslationKey());
    }

    public void resetTimer() {
        this.shouldResetTimer = true;
    }

    @Override
    public Toast.Visibility getWantedVisibility() {
        return this.wantedVisibility;
    }

    @Override
    public void update(final ToastManager toastManager, final long fullyVisibleForMs) {
        if (this.shouldResetTimer) {
            this.shouldResetTimer = false;
            this.totalDuration = fullyVisibleForMs + DURATION;
        }

        double actualDuration = (this.totalDuration - DURATION) + DURATION * toastManager.getNotificationDisplayTimeMultiplier();

        this.wantedVisibility = (fullyVisibleForMs >= actualDuration) ? Toast.Visibility.HIDE : Toast.Visibility.SHOW;
    }

    @Override
    public void extractRenderState(final GuiGraphicsExtractor graphics, final Font font, final long fullyVisibleForMs) {
        graphics.blitSprite(
            GuiPipeline.TEXTURED,
            BACKGROUND_SPRITE,
            0,
            0,
            this.width(),
            this.height()
        );

        graphics.text(
            font,
            Component.translatable(this.translationKey),
            TEXT_LEFT_MARGIN,
            TEXT_FIRST_ROW,
            FIRST_ROW_COLOR,
            false
        );

        graphics.text(
            font,
            this.option.getValue().getCaption(),
            TEXT_LEFT_MARGIN,
            TEXT_SECOND_ROW,
            SECOND_ROW_COLOR,
            false
        );
    }

    public static <E extends Enum<E> & OptionEnum> EnumOptionToast<E> dispatch(final EnumOption<E> option, final @NullPermitted String translationKey) {
        EnumOptionToast<E> toast = new EnumOptionToast<>(option, translationKey);

        Minecraft.getInstance().gui.toastManager().addToast(toast);

        return toast;
    }

    public static <E extends Enum<E> & OptionEnum> EnumOptionToast<E> dispatch(final EnumOption<E> option) {
        return EnumOptionToast.dispatch(option, null);
    }

}
