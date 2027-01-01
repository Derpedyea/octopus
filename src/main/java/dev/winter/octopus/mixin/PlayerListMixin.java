package dev.winter.octopus.mixin;

import dev.winter.octopus.BedrockLookup;
import java.net.SocketAddress;
import net.minecraft.network.chat.Component;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerList.class)
class PlayerListMixin {
	@Inject(method = "canPlayerLogin", at = @At("HEAD"))
	private void rememberBedrockPlayer(SocketAddress address, NameAndId player, CallbackInfoReturnable<Component> info) {
		BedrockLookup.remember(player);
	}
}
