package net.kinggregv.proximitychat.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.kinggregv.proximitychat.ProximityChat;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.scores.Team;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Death messages. The three calls are the three ways a team can have them set. */
@Mixin(ServerPlayer.class)
abstract class ServerPlayerMixin {
	@WrapOperation(method = "die", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/server/players/PlayerList;broadcastSystemMessage(Lnet/minecraft/network/chat/Component;Z)V"))
	private void proximitychat$death(PlayerList list, Component message, boolean overlay, Operation<Void> original) {
		ServerPlayer self = (ServerPlayer) (Object) this;
		list.broadcastSystemMessage(message, receiver -> ProximityChat.near(self, receiver) ? message : null, overlay);
	}

	@WrapOperation(method = "die", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/server/players/PlayerList;broadcastSystemToTeam(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/network/chat/Component;)V"))
	private void proximitychat$deathToTeam(PlayerList list, Player self, Component message, Operation<Void> original) {
		Team team = self.getTeam();
		for (ServerPlayer receiver : list.getPlayers()) {
			if (receiver != self && receiver.getTeam() == team && ProximityChat.near(self, receiver)) receiver.sendSystemMessage(message);
		}
	}

	@WrapOperation(method = "die", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/server/players/PlayerList;broadcastSystemToAllExceptTeam(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/network/chat/Component;)V"))
	private void proximitychat$deathToOthers(PlayerList list, Player self, Component message, Operation<Void> original) {
		Team team = self.getTeam();
		for (ServerPlayer receiver : list.getPlayers()) {
			if (receiver.getTeam() != team && ProximityChat.near(self, receiver)) receiver.sendSystemMessage(message);
		}
	}
}
