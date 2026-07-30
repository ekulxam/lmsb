package survivalblock.lmsb.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.searchtree.SearchTree;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import survivalblock.lmsb.LMSB;

import java.util.List;

@Mixin(CreativeModeInventoryScreen.class)
public class CreativeModeInventoryScreenMixin {
    @Shadow
    private EditBox searchBox;

    @WrapMethod(method = "refreshSearchResults")
    private void logAround(Operation<Void> original) {
        LMSB.info("CreativeModeInventoryScreen#refreshSearchResults with query {} was invoked", this.searchBox.getValue());
        original.call();
        LMSB.info("CreativeModeInventoryScreen#refreshSearchResults with query {} was completed", this.searchBox.getValue());
    }

    @WrapOperation(method = "refreshSearchResults", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/searchtree/SearchTree;search(Ljava/lang/String;)Ljava/util/List;"))
    private List<ItemStack> searchResult(SearchTree<ItemStack> instance, String searchTerm, Operation<List<ItemStack>> original) {
        List<ItemStack> stacks = original.call(instance, searchTerm);
        if (stacks.isEmpty()) {
            LMSB.warn("Query for term {} returned no results! Using {} (class {})", searchTerm, instance, instance.getClass().getName());
        }
        return stacks;
    }
}
