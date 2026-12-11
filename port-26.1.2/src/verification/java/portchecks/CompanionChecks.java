package portchecks;

import dev.ryanhcode.sable.companion.SableCompanion;
import dev.ryanhcode.sable.companion.math.BoundingBox3d;
import dev.ryanhcode.sable.companion.math.Pose3d;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import org.joml.Vector3d;
import java.nio.file.Files;
import java.nio.file.Path;

@Mod("sablecompanion_checks")
public final class CompanionChecks {
    private static int count;
    public CompanionChecks(IEventBus bus) { NeoForge.EVENT_BUS.addListener(CompanionChecks::started); }
    private static void check(boolean pass, String reason) { count++; if (!pass) throw new AssertionError(reason); }
    private static void started(ServerStartedEvent event) {
        if (!Boolean.getBoolean("sablecompanion.verifyServer")) return;
        var server = event.getServer();
        try {
            var level = server.overworld();
            var companion = SableCompanion.INSTANCE;
            check(companion.getClass().getName().endsWith("DefaultSableCompanion"), "Default implementation was not discovered");
            var point = new Vec3(2.5, -9, 7.25);
            check(companion.projectOutOfSubLevel(level, point).equals(point), "Default projection must leave positions intact");
            check(companion.getContaining(level, new ChunkPos(-2, 3)) == null, "Default implementation must not invent a sublevel");
            check(!companion.isInPlotGrid(level, new ChunkPos(-2, 3)), "Default implementation must not invent plot grids");
            check(companion.distanceSquaredWithSubLevels(level, new Vec3(1, 2, 3), new Vec3(4, 6, 15)) == 169, "Default distance must include all three axes");
            check(companion.distanceSquaredWithSubLevels(level, new Vector3d(1, 2, 3), new Vector3d(4, 6, 15)) == 169, "JOML distance must agree");
            check(companion.distanceSquaredWithSubLevels(level, 1, 2, 3, 4, 6, 15) == 169, "Coordinate distance must agree");
            check(!companion.getAllIntersecting(level, new BoundingBox3d(0, 0, 0, 1, 1, 1)).iterator().hasNext(), "Default intersection must be empty");
            var pose = new Pose3d(); pose.position().set(12, 4, -8); pose.scale().set(2, 3, 4); pose.rotationPoint().set(1, 2, 3); pose.orientation().rotateY(0.7);
            var local = new Vector3d(6, -1, 7);
            var global = pose.transformPosition(local, new Vector3d());
            var roundTrip = pose.transformPositionInverse(global, new Vector3d());
            check(roundTrip.distance(local) < 1.0e-9, "Pose transform must round-trip");
            var encoded = Pose3d.CODEC.encodeStart(NbtOps.INSTANCE, pose).getOrThrow();
            var decoded = Pose3d.CODEC.parse(NbtOps.INSTANCE, encoded).getOrThrow();
            check(decoded.transformPosition(local, new Vector3d()).distance(global) < 1.0e-9, "Pose data must round-trip");
            Files.writeString(Path.of("companion-checks-passed.txt"), "Sable Companion: " + count + " isolated server checks passed\n");
        } catch (Exception error) { throw new IllegalStateException(error); }
        finally { server.execute(() -> server.halt(false)); }
    }
}
