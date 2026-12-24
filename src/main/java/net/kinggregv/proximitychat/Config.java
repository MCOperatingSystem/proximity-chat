package net.kinggregv.proximitychat;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** config/proximity-chat.json. /proximitychat changes it while the server runs. */
public final class Config {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("proximity-chat.json");

	/** How many blocks away a player can still be reached. */
	public int distance = 100;
	/** /msg and /teammsg only reach players close by too. */
	public boolean limitPrivateMessages = true;
	/** "NAME joined the game" is only shown to players close by too. */
	public boolean limitJoinMessages = false;

	private static Config instance;

	public static synchronized Config get() {
		if (instance == null) load();
		return instance;
	}

	public static synchronized void load() {
		instance = new Config();
		try {
			if (Files.exists(FILE)) {
				Config c = GSON.fromJson(Files.readString(FILE, StandardCharsets.UTF_8), Config.class);
				if (c != null) instance = c;
			} else {
				instance.save();
			}
		} catch (Exception e) {
			ProximityChat.LOG.warn("Couldn't read {}, using defaults", FILE, e);
		}
	}

	public synchronized void save() {
		try {
			Files.createDirectories(FILE.getParent());
			Files.writeString(FILE, GSON.toJson(this), StandardCharsets.UTF_8);
		} catch (Exception e) {
			ProximityChat.LOG.warn("Couldn't save {}", FILE, e);
		}
	}
}
