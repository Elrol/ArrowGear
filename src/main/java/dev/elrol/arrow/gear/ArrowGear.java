package dev.elrol.arrow.gear;

import com.cobblemon.mod.common.api.Priority;
import com.cobblemon.mod.common.api.events.CobblemonEvents;
import dev.elrol.arrow.ArrowCore;
import dev.elrol.arrow.api.events.ArrowEvents;
import dev.elrol.arrow.api.events.RefreshCallback;
import dev.elrol.arrow.gear.libs.GearConstants;
import kotlin.Unit;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.ActionResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ArrowGear implements ModInitializer {

    public static final Logger LOGGER = LoggerFactory.getLogger(GearConstants.MODID);
    public static GearConfig CONFIG = new GearConfig();

    @Override
    public void onInitialize() {
        if(FabricLoader.getInstance().getEnvironmentType().equals(EnvType.CLIENT)) return;
        CONFIG = CONFIG.load();

        registerEvents();
        ArrowCore.registerMod(GearConstants.MODID);
    }

    private void registerEvents() {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {});
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {});

        CobblemonEvents.BATTLE_VICTORY.subscribe(Priority.NORMAL, (event) -> {
            return Unit.INSTANCE;
        });

        RefreshCallback.EVENT.register((server) -> {
            CONFIG = CONFIG.load();
            return ActionResult.PASS;
        });

        //ArrowEvents.PLAYER_DATA_LOADED_EVENT.register((player, data) -> SkillRegistry.skilLMap.keySet().forEach(ID -> SkillBarUtils.createBarData(player, ID)));

        ArrowEvents.PLAYER_DATA_UNLOADING_EVENT.register((player, data) -> {});

        PlayerBlockBreakEvents.BEFORE.register((world, p, pos, state, blockEntity) -> { return true; });
    }

}
