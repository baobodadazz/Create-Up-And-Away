package com.upandaway.createupandaway.client;

import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import com.upandaway.createupandaway.ModRegistry;
import com.upandaway.createupandaway.UpAndAway;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

/** Built-in W-to-Ponder tutorials for both kinetic charging machines. */
public final class UpAndAwayPonder implements PonderPlugin {
    @Override public String getModId() { return UpAndAway.ID; }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.addStoryBoard(ModRegistry.id("spring_motor"),
                "upandaway/spring_motor", UpAndAwayPonder::motor);
        helper.addStoryBoard(ModRegistry.id("flight_dock"),
                "upandaway/flight_dock", UpAndAwayPonder::dock);
    }

    private static void motor(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("spring_motor", "Winding the Torsion Motor");
        scene.configureBasePlate(0, 0, 5);
        scene.showBasePlate();
        scene.idle(10);
        scene.world().showSection(util.select().position(2, 1, 2), Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(util.select().position(2, 2, 2), Direction.DOWN);
        scene.world().setKineticSpeed(util.select().position(2, 2, 2), 256);
        scene.overlay().showText(90)
                .pointAt(util.vector().topOf(2, 2, 2))
                .text("At 256 RPM this motor needs 4096 SU; it charges over 15 minutes.");
        scene.idle(100);
        scene.addKeyframe();
        scene.overlay().showText(90)
                .pointAt(util.vector().centerOf(2, 1, 2))
                .text("Redstone releases 64 RPM / 1024 SU for a full hour.");
        scene.idle(100);
        scene.markAsFinished();
    }

    private static void dock(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("flight_dock", "Charging the Flight Suit");
        scene.configureBasePlate(0, 0, 5);
        scene.showBasePlate();
        scene.idle(10);
        scene.world().showSection(util.select().position(2, 1, 2), Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(util.select().position(2, 2, 2), Direction.DOWN);
        scene.world().setKineticSpeed(util.select().position(2, 2, 2), 256);
        scene.overlay().showText(100)
                .pointAt(util.vector().centerOf(2, 1, 2))
                .text("Right-click a Create shaft with the suit to hang it on the shaft.");
        scene.idle(105);
        scene.addKeyframe();
        scene.overlay().showText(85)
                .pointAt(util.vector().topOf(2, 2, 2))
                .text("Speed controls charge duration. Empty-hand click returns the suit and shaft.");
        scene.idle(95);
        scene.markAsFinished();
    }
}
