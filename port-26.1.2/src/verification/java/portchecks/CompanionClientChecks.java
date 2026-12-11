package portchecks;

import dev.ryanhcode.sable.companion.SableCompanion;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import java.nio.file.Files;
import java.nio.file.Path;

@Mod(value = "sablecompanion_checks", dist = Dist.CLIENT)
public final class CompanionClientChecks {
    private static boolean done;
    public CompanionClientChecks(IEventBus bus) { NeoForge.EVENT_BUS.addListener(CompanionClientChecks::tick); }
    private static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (done || !Boolean.getBoolean("sablecompanion.verifyClient") || mc.player == null || mc.level == null) return;
        done = true;
        var companion = SableCompanion.INSTANCE;
        if (companion.getClientLevel() != mc.level) throw new AssertionError("Client level is not available through companion");
        if (companion.getContainingClient(new ChunkPos(-2, 3)) != null) throw new AssertionError("Default client unexpectedly reports a sublevel");
        var point = new Vec3(2, -3, 4);
        if (!companion.projectOutOfSubLevel(mc.level, point).equals(point)) throw new AssertionError("Client fallback projection changed coordinates");
        if (companion.distanceSquaredWithSubLevels(mc.level, new Vec3(1, 2, 3), new Vec3(4, 6, 3)) != 25) throw new AssertionError("Client fallback distance is incorrect");
        try { Files.writeString(Path.of("companion-client-checks-passed.txt"), "Client service loading and fallback checks passed\n"); }
        catch (Exception error) { throw new IllegalStateException(error); }
        mc.execute(mc::stop);
    }
}
