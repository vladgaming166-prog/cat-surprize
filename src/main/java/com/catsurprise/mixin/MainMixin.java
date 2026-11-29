package com.catsurprise.mixin;

import com.catsurprise.CatLauncher;
import net.minecraft.client.main.Main;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Minecraft sets {@code java.awt.headless=true} in {@code Main}'s static initializer.
 * Undo that before AWT is initialized so an in-process Swing backup can work.
 */
@Mixin(Main.class)
public class MainMixin {
	@Inject(method = "main", at = @At("HEAD"))
	private static void catSurprise$allowDesktopWindows(String[] args, CallbackInfo ci) {
		CatLauncher.forceDesktopWindows();
	}
}
