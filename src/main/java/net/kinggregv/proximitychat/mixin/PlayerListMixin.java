package net.kinggregv.proximitychat.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.kinggregv.proximitychat.Config;
import net.kinggregv.proximitychat.ProximityChat;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.OutgoingChatMessage;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PlayerList.class)
abstract class PlayerListMixin {
	private static final String BROADCAST_CHAT = "broadcastChatMessage(Lnet/minecraft/network/chat/PlayerChatMessage;Ljava/util/function/Predicate;Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/network/chat/ChatType$Bound;)V";

	/** Chat and /me from a player. The console and /say (operators' announcements) reach everyone. */
	@WrapWithCondition(method = BROADCAST_CHAT, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/server/level/ServerPlayer;sendChatMessage(Lnet/minecraft/network/chat/OutgoingChatMessage;ZLnet/minecraft/network/chat/ChatType$Bound;)V"))
	private boolean proximitychat$chat(ServerPlayer receiver, OutgoingChatMessage message, boolean filtered, ChatType.Bound type,
			@Local(argsOnly = true) ServerPlayer sender) {
		return sender == null || type.chatType().is(ChatType.SAY_COMMAND) || ProximityChat.near(sender, receiver);
	}

	@WrapOperation(method = "placeNewPlayer", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/server/players/PlayerList;broadcastSystemMessage(Lnet/minecraft/network/chat/Component;Z)V"))
	private void proximitychat$join(PlayerList list, Component message, boolean overlay, Operation<Void> original,
			@Local(argsOnly = true) ServerPlayer player) {
		if (Config.get().limitJoinMessages) {
			list.broadcastSystemMessage(message, receiver -> ProximityChat.near(player, receiver) ? message : null, overlay);
		} else {
			original.call(list, message, overlay);
		}
	}
}
