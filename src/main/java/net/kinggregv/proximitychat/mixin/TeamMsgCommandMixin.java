package net.kinggregv.proximitychat.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.kinggregv.proximitychat.ProximityChat;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.commands.TeamMsgCommand;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.List;

/** /teammsg and /tm: works like chat, so the sender isn't told who's too far away. */
@Mixin(TeamMsgCommand.class)
abstract class TeamMsgCommandMixin {
	@ModifyVariable(method = "sendMessage", at = @At("HEAD"), argsOnly = true)
	private static List<ServerPlayer> proximitychat$near(List<ServerPlayer> receivers, @Local(argsOnly = true) CommandSourceStack source) {
		return ProximityChat.reachable(source, receivers, false);
	}
}
