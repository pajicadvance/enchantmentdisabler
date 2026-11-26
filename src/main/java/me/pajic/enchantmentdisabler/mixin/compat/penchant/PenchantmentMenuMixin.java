package me.pajic.enchantmentdisabler.mixin.compat.penchant;

//? fabric && >=26.1 {

import archives.tater.penchant.menu.PenchantmentMenu;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import me.pajic.enchantmentdisabler.util.ModUtil;
import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Set;
import java.util.stream.Collectors;

@IfModLoaded("penchant")
@Mixin(PenchantmentMenu.class)
public class PenchantmentMenuMixin {

	@Definition(id = "DISABLED", field = "Larchives/tater/penchant/registry/PenchantEnchantmentTags;DISABLED:Lnet/minecraft/tags/TagKey;")
	@Definition(id = "is", method = "Lnet/minecraft/core/Holder;is(Lnet/minecraft/tags/TagKey;)Z")
	@Expression("?.is(DISABLED)")
	@ModifyExpressionValue(
			method = "lambda$slotsChanged$0",
			at = @At("MIXINEXTRAS:EXPRESSION")
	)
	private boolean hideTableDisabledEnchantments(boolean original, @Local(argsOnly = true) Holder<Enchantment> enchantment) {
		return original || !ModUtil.filter(enchantment, sources -> !sources.table.get());
	}

	@ModifyReturnValue(
			method = "getUnlockedEnchantments",
			at = @At("RETURN")
	)
	private static Set<Holder<Enchantment>> removeTableDisabledEnchantments(Set<Holder<Enchantment>> original) {
		return original.stream()
				.filter(enchantment -> ModUtil.filter(enchantment, sources -> !sources.table.get()))
				.collect(Collectors.toSet());
	}
}
//?}
