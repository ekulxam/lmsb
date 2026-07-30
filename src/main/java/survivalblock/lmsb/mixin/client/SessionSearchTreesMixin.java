package survivalblock.lmsb.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.multiplayer.SessionSearchTrees;
import net.minecraft.client.searchtree.SearchTree;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import survivalblock.lmsb.LMSB;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Mixin(SessionSearchTrees.class)
public class SessionSearchTreesMixin {
    @Shadow
    private CompletableFuture<SearchTree<ItemStack>> creativeByNameSearch;

    @Shadow
    private CompletableFuture<SearchTree<ItemStack>> creativeByTagSearch;

    @Inject(method = "updateCreativeTags", at = @At("HEAD"))
    private void logTagSearchUpdate(List<ItemStack> items, CallbackInfo ci) {
        LMSB.info("SessionSearchTrees#updateCreativeTooltips was called! List count: {}", items.size());
    }

    @Inject(method = "updateCreativeTooltips", at = @At("HEAD"))
    private void logNameSearchUpdate(HolderLookup.Provider registries, List<ItemStack> itemStacks, CallbackInfo ci) {
        LMSB.info("SessionSearchTrees#updateCreativeTooltips was called! List count: {}", itemStacks.size());
    }

    @WrapOperation(method = "updateCreativeTags", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/SessionSearchTrees;register(Lnet/minecraft/client/multiplayer/SessionSearchTrees$Key;Ljava/lang/Runnable;)V"))
    private void attachLogsToTagSearch(SessionSearchTrees instance, @Coerce Object location, Runnable updater, Operation<Void> original) {
        lmsb$attachLogsToSearch(instance, location, updater, original, false);
    }

    @WrapOperation(method = "updateCreativeTooltips", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/SessionSearchTrees;register(Lnet/minecraft/client/multiplayer/SessionSearchTrees$Key;Ljava/lang/Runnable;)V"))
    private void attachLogsToNameSearch(SessionSearchTrees instance, @Coerce Object location, Runnable updater, Operation<Void> original) {
        lmsb$attachLogsToSearch(instance, location, updater, original, true);
    }

    @Unique
    private void lmsb$attachLogsToSearch(SessionSearchTrees instance, Object location, Runnable updater, Operation<Void> original, boolean byName) {
        Runnable composed = () -> {
            updater.run();
            CompletableFuture<?> future = byName ? this.creativeByNameSearch : this.creativeByTagSearch;
            future.whenComplete((o, throwable) -> {
                if (throwable != null) {
                    LMSB.error("Well, well, what do we have here? (Throwable was non-null in " + (byName ? "creativeByNameSearch" : "creativeByTagSearch") + ")", throwable);
                } else {
                    LMSB.info("We had a success, now get back to work");
                }
            });
        };
        original.call(instance, location, composed);
    }
}
