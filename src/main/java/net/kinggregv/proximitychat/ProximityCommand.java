package net.kinggregv.proximitychat;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

import java.util.function.BiConsumer;

//? if >=26.4 {
/*import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.arguments.IntegerArgument;
*///?} else {
import com.mojang.brigadier.arguments.IntegerArgumentType;
//?}

/** /proximitychat (operators): shows the settings, or changes one right away. */
final class ProximityCommand {
	private ProximityCommand() {
	}

	static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("proximitychat")
				//? if >=26.4 {
				/*.requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
				*///?} else {
				.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
				//?}
				.executes(c -> show(c.getSource(), false))
				.then(Commands.literal("distance").then(
						//? if >=26.4 {
						/*Commands.argument("blocks", IntegerArgument.integer(1)).executes(c -> {
							Config.get().distance = IntegerArgument.getInteger(c, "blocks");
						*///?} else {
						Commands.argument("blocks", IntegerArgumentType.integer(1)).executes(c -> {
							Config.get().distance = IntegerArgumentType.getInteger(c, "blocks");
						//?}
							Config.get().save();
							return show(c.getSource(), true);
						})))
				.then(choice("privatemessages", (config, nearby) -> config.limitPrivateMessages = nearby))
				.then(choice("joinmessages", (config, nearby) -> config.limitJoinMessages = nearby)));
	}

	private static LiteralArgumentBuilder<CommandSourceStack> choice(String name, BiConsumer<Config, Boolean> set) {
		LiteralArgumentBuilder<CommandSourceStack> command = Commands.literal(name);
		for (boolean nearby : new boolean[]{true, false}) {
			command.then(Commands.literal(nearby ? "nearby" : "everyone").executes(c -> {
				set.accept(Config.get(), nearby);
				Config.get().save();
				return show(c.getSource(), true);
			}));
		}
		return command;
	}

	private static int show(CommandSourceStack source, boolean changed) {
		Config config = Config.get();
		String text = "Proximity chat: " + config.distance + " blocks, private messages reach "
				+ (config.limitPrivateMessages ? "players nearby" : "everyone") + ", join messages reach "
				+ (config.limitJoinMessages ? "players nearby" : "everyone");
		source.sendSuccess(() -> Component.literal(text), changed);
		return 1;
	}
}
