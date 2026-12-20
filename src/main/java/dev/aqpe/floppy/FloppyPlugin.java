package dev.aqpe.floppy;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Fish;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityAirChangeEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

public final class FloppyPlugin extends JavaPlugin implements Listener {
    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    // Water animals lose air once per tick on land. Ignore air refills and
    // the reset after drowning damage so a fish gets at most one push.
    @EventHandler
    public void onAirChange(EntityAirChangeEvent event) {
        if (!(event.getEntity() instanceof Fish fish) || fish.isInWater()
                || event.getAmount() >= fish.getRemainingAir()) return;

        World world = fish.getWorld();
        Location pos = fish.getLocation();
        WaterSearch.steer(pos.getX(), pos.getY(), pos.getZ(),
                (x, y, z) -> y >= world.getMinHeight() && y < world.getMaxHeight()
                        && world.isChunkLoaded(x >> 4, z >> 4)
                        && world.getBlockAt(x, y, z).getType() == Material.WATER,
                (dx, dz) -> fish.setVelocity(fish.getVelocity().add(new Vector(dx, 0, dz))));
    }
}
