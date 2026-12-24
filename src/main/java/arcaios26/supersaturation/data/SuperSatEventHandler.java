package arcaios26.supersaturation.data;

import arcaios26.supersaturation.setup.Config;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public class SuperSatEventHandler {
    private static final float EPSILON = 0.0001f;

    /**
     * Fires after vanilla has already applied the food (FoodData.eat runs inside finishUsingItem).
     * We compare against the snapshot taken at the end of the previous player tick to see how much
     * vanilla actually added, and anything the food offered beyond that is overflow.
     */
    @SubscribeEvent
    public static void onFinish(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        ItemStack stack = event.getItem();
        FoodProperties food = stack.getFoodProperties(player);
        if (food == null) return;

        SuperSat sat = SuperSat.get(player);
        if (!sat.hasSnapshot()) return;

        if (sat.getSat() < 0) sat.setSat(0);
        if (sat.getHunger() < 0) sat.setHunger(0);
        if (sat.getSat() > EPSILON && !Config.CANGAIN.get()) return;

        FoodData fd = player.getFoodData();
        int newFood = fd.getFoodLevel();
        float newSat = fd.getSaturationLevel();

        int nutrition = food.nutrition();
        // Since 1.20.5 FoodProperties.saturation() is the final saturation amount
        // (nutrition * modifier * 2 is already baked in), NOT the old modifier.
        float foodSat = food.saturation();

        int gainedHunger = Math.max(0, newFood - sat.getSnapshotFood());
        float gainedSat = Math.max(0.0f, newSat - sat.getSnapshotSat());

        // Vanilla caps hunger at 20 and saturation at the (new) food level. Overflow only exists if a cap was hit;
        // this also stops "free" saturation from modded foods whose finishUsingItem doesn't actually feed the player.
        int overHunger = newFood >= 20 ? Math.max(0, nutrition - gainedHunger) : 0;
        float overSat = newSat >= newFood - EPSILON ? Math.max(0.0f, foodSat - gainedSat) : 0.0f;

        if (Config.HUNGEROVERFLOW.get() && overHunger > 0) {
            if (Config.HUNGERTOSAT.get()) {
                // top up real saturation first, the rest goes into overflow saturation
                float room = Math.max(0.0f, newFood - newSat);
                float toAdd = Math.min(room, overHunger);
                fd.setSaturation(newSat + toAdd);
                overSat += overHunger - toAdd;
            } else {
                sat.setHunger(sat.getHunger() + overHunger);
            }
        }

        if (overSat > 0.0f)
            sat.setSat(sat.getSat() + overSat);
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        FoodData pf = player.getFoodData();
        SuperSat sat = SuperSat.get(player);

        // hunger first, so saturation can then fill up to the new food level
        int curHunger = pf.getFoodLevel();
        int neededHunger = 20 - curHunger;
        if (neededHunger > 0 && sat.getHunger() > 0) {
            int toAdd = Math.min(neededHunger, sat.getHunger());
            pf.setFoodLevel(curHunger + toAdd);
            sat.setHunger(sat.getHunger() - toAdd);
        }

        // vanilla never lets saturation exceed the food level, keep that invariant
        float curSat = pf.getSaturationLevel();
        float needed = pf.getFoodLevel() - curSat;
        if (needed > 0.0f && sat.getSat() > 0.0f) {
            float toAdd = Math.min(needed, sat.getSat());
            pf.setSaturation(curSat + toAdd);
            sat.setSat(sat.getSat() - toAdd);
            if (sat.getSat() < EPSILON) sat.setSat(0.0f);
        }

        sat.snapshot(pf.getFoodLevel(), pf.getSaturationLevel());
        sat.sync(player);
    }

    // The client recreates its player entity on dimension change / respawn, losing the synced value.
    @SubscribeEvent
    public static void onChangeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof Player player && !player.level().isClientSide)
            SuperSat.get(player).forceSync();
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof Player player && !player.level().isClientSide)
            SuperSat.get(player).forceSync();
    }
}
