package arcaios26.supersaturation.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import arcaios26.supersaturation.network.SuperSatNetwork;
import arcaios26.supersaturation.network.SuperSatSyncPayload;
import arcaios26.supersaturation.setup.Registration;

/** Overflow saturation and hunger stored on a player (data attachment). */
public class SuperSat {
    public static final Codec<SuperSat> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.FLOAT.optionalFieldOf("saturation", 0.0f).forGetter(SuperSat::getSat),
            Codec.INT.optionalFieldOf("hunger", 0).forGetter(SuperSat::getHunger)
    ).apply(i, SuperSat::new));

    private float saturation;
    private int hunger;

    // last values sent to the client, so we only sync on change
    private float lastSentSat = Float.NaN;
    private int lastSentHunger = Integer.MIN_VALUE;

    public SuperSat() {
        this(0.0f, 0);
    }

    public SuperSat(float saturation, int hunger) {
        this.saturation = saturation;
        this.hunger = hunger;
    }

    public static SuperSat get(Player player) {
        return player.getData(Registration.SUPER_SAT);
    }

    public float getSat() {
        return saturation;
    }

    public void setSat(float sat) {
        this.saturation = sat;
    }

    public int getHunger() {
        return hunger;
    }

    public void setHunger(int hunger) {
        this.hunger = hunger;
    }

    // food / saturation at the end of the last server tick (not saved), used to work out what a food actually added
    private boolean hasSnapshot = false;
    private int snapshotFood;
    private float snapshotSat;

    public void snapshot(int food, float sat) {
        this.snapshotFood = food;
        this.snapshotSat = sat;
        this.hasSnapshot = true;
    }

    public boolean hasSnapshot() {
        return hasSnapshot;
    }

    public int getSnapshotFood() {
        return snapshotFood;
    }

    public float getSnapshotSat() {
        return snapshotSat;
    }

    /** Makes the next sync() send even if nothing changed. */
    public void forceSync() {
        lastSentSat = Float.NaN;
        lastSentHunger = Integer.MIN_VALUE;
    }

    /** Sends the values to the client if they changed since the last sync. */
    public void sync(ServerPlayer player) {
        if (Float.compare(lastSentSat, saturation) != 0 || lastSentHunger != hunger) {
            lastSentSat = saturation;
            lastSentHunger = hunger;
            SuperSatNetwork.sendToClient(new SuperSatSyncPayload(saturation, hunger), player);
        }
    }
}
