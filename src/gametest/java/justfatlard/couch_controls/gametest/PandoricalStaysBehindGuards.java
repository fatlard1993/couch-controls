package justfatlard.couch_controls.gametest;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Only the {@code Pandorical*} classes name Pandorical's types, as {@code CouchControls.PANDORICAL_LOADED}
 * promises, so a client without Pandorical never loads one.
 *
 * <p>Pandorical is only suggested, but every run of these tests has it installed, so nothing here can
 * watch the mod run without it. mc-smoke's third part does that, loading this mod beside
 * festering-portal with no Pandorical, but it only reaches what runs on startup and in a world with
 * no pad plugged in. What it cannot reach is a call into Pandorical written in some other class,
 * which throws the first time a player with a pad and no Pandorical gets there. A class's own
 * bytes say which classes it names, so that is read here instead: any class outside the
 * {@code Pandorical*} ones that names a Pandorical type fails the test. Calling into a
 * {@code Pandorical*} class is still guarded by hand, behind the flag.
 */
public final class PandoricalStaysBehindGuards implements FabricClientGameTest {
	private static final byte[] PANDORICAL = "justfatlard/pandorical/".getBytes(StandardCharsets.UTF_8);

	@Override
	public void runTest(ClientGameTestContext context) {
		List<Path> roots = FabricLoader.getInstance().getModContainer("couch-controls")
			.orElseThrow(() -> new AssertionError("couch-controls is not loaded: the test is testing nothing"))
			.getRootPaths();

		int scanned = 0;
		int guarded = 0;
		List<String> loose = new ArrayList<>();
		for (Path root : roots) {
			try (Stream<Path> files = Files.walk(root)) {
				for (Path file : (Iterable<Path>) files.filter(p -> p.toString().endsWith(".class"))::iterator) {
					scanned++;
					if (!names(Files.readAllBytes(file))) continue;
					String name = file.getFileName().toString();
					if (name.startsWith("Pandorical")) guarded++;
					else loose.add(root.relativize(file).toString());
				}
			} catch (IOException e) {
				throw new UncheckedIOException(e);
			}
		}

		// Either would mean the walk missed the classes, and the check below would pass on nothing.
		if (scanned == 0) throw new AssertionError("no classes found under " + roots);
		if (guarded == 0) throw new AssertionError("no Pandorical* class names Pandorical: the scan is not reading what it should");
		if (!loose.isEmpty()) {
			throw new AssertionError("these name Pandorical's types outside the Pandorical* classes, and throw on a client"
				+ " without it the first time they reach that code; move the call into a Pandorical* class reached"
				+ " behind CouchControls.PANDORICAL_LOADED: " + loose);
		}
	}

	private static boolean names(byte[] bytes) {
		outer:
		for (int i = 0; i <= bytes.length - PANDORICAL.length; i++) {
			for (int j = 0; j < PANDORICAL.length; j++) {
				if (bytes[i + j] != PANDORICAL[j]) continue outer;
			}
			return true;
		}
		return false;
	}
}
