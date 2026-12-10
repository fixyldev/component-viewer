package dev.fixyl.componentviewer.mixin;

import java.util.List;
import java.util.Optional;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;

import dev.fixyl.componentviewer.ComponentViewer;
import dev.fixyl.componentviewer.annotation.NullPermitted;
import dev.fixyl.componentviewer.control.TooltipLines;
import dev.fixyl.componentviewer.util.Lists;

@Mixin(value = Tooltip.class, priority = Integer.MAX_VALUE)
public final class NeoForgeTooltipMixin {

    private NeoForgeTooltipMixin() {}

    @Invoker(value = "<init>")
    private static Tooltip newTooltip(
        final @NullPermitted Component title,
        final List<Component> messages,
        final @NullPermitted Component narration,
        final Optional<TooltipComponent> component,
        final @NullPermitted Identifier style,
        final boolean extraSpaceAfterTitle,
        final boolean besideCursor,
        final boolean splitLines,
        final ItemStack item
    ) {
        throw new AssertionError();
    }

    @Inject(method = "createForItem(Ljava/util/List;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/client/gui/components/Tooltip;", at = @At(value = "HEAD"), cancellable = true)
    private static void createForItem1(
        final List<Component> lines,
        final ItemStack item,
        final CallbackInfoReturnable<Tooltip> callback
    ) {
        createForItem(lines, item).ifPresent(callback::setReturnValue);
    }

    @Inject(method = "createForItem(Ljava/util/List;Lnet/minecraft/network/chat/Component;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/client/gui/components/Tooltip;", at = @At(value = "HEAD"), cancellable = true)
    private static void createForItem2(
        final List<Component> lines,
        final @NullPermitted Component narration,
        final ItemStack item,
        final CallbackInfoReturnable<Tooltip> callback
    ) {
        createForItem(lines, item).ifPresent(callback::setReturnValue);
    }

    @Inject(method = "createForItem(Ljava/util/List;Lnet/minecraft/network/chat/Component;Lnet/minecraft/world/item/ItemStack;Ljava/util/Optional;)Lnet/minecraft/client/gui/components/Tooltip;", at = @At(value = "HEAD"), cancellable = true)
    private static void createForItem3(
        final List<Component> lines,
        final @NullPermitted Component narration,
        final ItemStack item,
        final Optional<TooltipComponent> tooltipImage,
        final CallbackInfoReturnable<Tooltip> callback
    ) {
        createForItem(lines, item).ifPresent(callback::setReturnValue);
    }

    @Inject(method = "createForItem(Ljava/util/List;Lnet/minecraft/network/chat/Component;Lnet/minecraft/world/item/ItemStack;Ljava/util/Optional;)Lnet/minecraft/client/gui/components/Tooltip;", at = @At(value = "HEAD"), cancellable = true)
    private static void createForItem4(
        final List<Component> lines,
        final @NullPermitted Component narration,
        final ItemStack item,
        final Optional<TooltipComponent> tooltipImage,
        final CallbackInfoReturnable<Tooltip> callback
    ) {
        createForItem(lines, item).ifPresent(callback::setReturnValue);
    }

    private static Optional<Tooltip> createForItem(final List<Component> lines, final ItemStack item) {
        // This will contain the modified tooltip if the event succeeds
        List<Component> tooltipContent = Lists.makeMutable(lines);

        InteractionResult result = ComponentViewer.dispatchEventWithResultSafely(dispatcher ->
            dispatcher.invokeTooltipEvent(item, new TooltipLines(tooltipContent))
        ).orElse(InteractionResult.PASS);

        if (result == InteractionResult.SUCCESS) {
            return Optional.of(newTooltip(
                null,
                tooltipContent,
                null,
                Optional.empty(),
                item.get(DataComponents.TOOLTIP_STYLE),
                true,
                true,
                false,
                item
            ));
        }

        return Optional.empty();
    }

}
