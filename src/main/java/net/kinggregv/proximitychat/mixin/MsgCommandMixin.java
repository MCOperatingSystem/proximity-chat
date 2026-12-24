package net.kinggregv.proximitychat.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.kinggregv.proximitychat.ProximityChat;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.commands.MsgCommand;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.Collection;

/** /msg, /tell and /w */
@Mixin(MsgCommand.class)
abstract class MsgCommandMixin {
	@ModifyVariable(method = "sendMessage", at = @At("HEAD"), argsOnly = true)
	private static Collection<ServerPlayer> proximitychat$near(Collection<ServerPlayer> receivers, @Local(argsOnly = true) CommandSourceStack source) {
		return ProximityChat.reachable(source, receivers, true);
	}
}
