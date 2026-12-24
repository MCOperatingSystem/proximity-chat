package net.kinggregv.proximitychat.smoketest;

import net.fabricmc.api.ModInitializer;
import net.minecraft.network.chat.Component;

public final class SmokeTest implements ModInitializer {
	private TestKit.Fake ann;
	private TestKit.Fake near;
	private TestKit.Fake far;
	private TestKit.Fake nether;
	private TestKit.Fake mate;

	@Override
	public void onInitialize() {
		TestKit t = new TestKit();
		t.step(20, s -> {
			ann = t.join("Ann", 0, -50, 0);
			near = t.join("Near", 60, -50, 0);
			far = t.join("Far", 0, -50, 101);
			nether = t.join("Nether", 0, 100, 0);
			mate = t.join("Mate", 1000, -50, 0);
			t.sees(ann.seen(), "Far joined the game", "Ann");
			t.command(null, "execute in minecraft:the_nether run tp Nether 0 -50 0");
			t.command(null, "team add red");
			t.command(null, "team join red Ann");
			t.command(null, "team join red Near");
			t.command(null, "team join red Mate");
		});
		// new players can't be hurt for their first 3 seconds
		t.step(100, s -> {
			clear();
			t.say(ann, "hello chat");
			t.command(ann, "me waves");
			t.command(ann, "say from-an-op");
			t.command(null, "say from-the-console");
			t.command(ann, "msg Near psst-near");
			t.command(ann, "msg Far psst-far");
			t.command(ann, "teammsg to-the-team");
		});
		t.step(5, s -> {
			String a = ann.seen();
			String n = near.seen();
			t.sees(a, "hello chat", "Ann");
			t.sees(n, "hello chat", "Near");
			t.sees(n, "waves", "Near");
			t.sees(n, "psst-near", "Near");
			t.sees(n, "to-the-team", "Near");
			t.sees(a, "to-the-team", "Ann");
			t.sees(a, "Far is too far away to hear you", "Ann");
			t.doesntSee(a, "psst-far", "Ann");
			for (TestKit.Fake f : new TestKit.Fake[]{far, nether, mate}) {
				String who = f.player.getGameProfile().name();
				String seen = f.seen();
				for (String secret : new String[]{"hello chat", "waves", "psst", "to-the-team"}) t.doesntSee(seen, secret, who);
				t.sees(seen, "from-the-console", who);
			}
			t.command(null, "proximitychat distance 102");
			t.command(null, "proximitychat privatemessages everyone");
			t.say(ann, "a bit further");
			t.command(ann, "msg Mate anywhere");
		});
		t.step(5, s -> {
			t.sees(far.seen(), "a bit further", "Far");
			String m = mate.seen();
			t.doesntSee(m, "a bit further", "Mate");
			t.sees(m, "anywhere", "Mate");
			t.command(null, "proximitychat distance 100");
			t.command(null, "proximitychat joinmessages nearby");
			clear();
			t.join("Late", 5, -50, -5);
			t.sees(near.seen(), "Late joined the game", "Near");
			t.doesntSee(far.seen(), "Late joined", "Far");

			TestKit.Fake late2 = t.join("Late2", 5, -50, -5);
			clear();
			late2.player.connection.disconnect(Component.literal("bye"));
			late2.player.connection.onDisconnect(new net.minecraft.network.DisconnectionDetails(Component.literal("bye")));
			t.sees(near.seen(), "Late2 left the game", "Near");
			t.doesntSee(far.seen(), "Late2 left", "Far");
			t.doesntSee(nether.seen(), "Late2 left", "Nether");

			clear();
			t.command(null, "team modify red deathMessageVisibility hideForOtherTeams");
			die(t, near);
			t.sees(ann.seen(), "Near tried to swim in lava", "Ann");
			t.doesntSee(mate.seen(), "Near tried", "Mate");

			t.command(null, "team leave Ann");
			clear();
			die(t, ann);
			t.sees(ann.seen(), "Ann tried to swim in lava\n", "Ann");
			for (TestKit.Fake f : new TestKit.Fake[]{far, nether, mate}) {
				t.doesntSee(f.seen(), "Ann tried", f.player.getGameProfile().name());
			}

			t.command(null, "team modify red deathMessageVisibility hideForOwnTeam");
			t.command(null, "tp Far 1000 -50 5");
			clear();
			die(t, mate);
			t.sees(far.seen(), "Mate tried to swim in lava", "Far");
			t.doesntSee(nether.seen(), "Mate tried", "Nether");
		});
		t.start();
	}

	private void clear() {
		for (TestKit.Fake f : new TestKit.Fake[]{ann, near, far, nether, mate}) f.seen();
	}

	private static void die(TestKit t, TestKit.Fake who) {
		t.check(who.player.hurtServer(who.player.level(), who.player.damageSources().lava(), 1000), "wasn't hurt");
	}
}
