package net.kinggregv.proximitychat;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/** Chat, death messages and leave messages only reach players near the one they're about. */
public final class ProximityChat implements ModInitializer {
	public static final Logger LOG = LoggerFactory.getLogger("Proximity Chat");

	@Override
	public void onInitialize() {
		Config.load();
		CommandRegistrationCallback.EVENT.register((dispatcher, registries, environment) -> ProximityCommand.register(dispatcher));
	}

	/** Same dimension and within the set distance (up and down counts too). */
	public static boolean near(Entity a, Entity b) {
		if (a == b) return true;
		double distance = Config.get().distance;
		return a.level() == b.level() && a.distanceToSqr(b) <= distance * distance;
	}

	/** Who of these a private message from source reaches; the sender is told who is too far away. */
	public static List<ServerPlayer> reachable(CommandSourceStack source, Collection<ServerPlayer> receivers, boolean tellSender) {
		Entity sender = source.getEntity();
		// the console and command blocks reach everyone
		if (!(sender instanceof ServerPlayer) || !Config.get().limitPrivateMessages) return List.copyOf(receivers);
		List<ServerPlayer> reached = new ArrayList<>();
		for (ServerPlayer receiver : receivers) {
			if (near(sender, receiver)) {
				reached.add(receiver);
			} else if (tellSender) {
				source.sendSystemMessage(Component.empty().append(receiver.getDisplayName()).append(" is too far away to hear you").withStyle(ChatFormatting.RED));
			}
		}
		return reached;
	}
}
