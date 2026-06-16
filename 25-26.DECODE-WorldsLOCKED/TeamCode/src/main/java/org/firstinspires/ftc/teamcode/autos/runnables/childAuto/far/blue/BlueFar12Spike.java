package org.firstinspires.ftc.teamcode.autos.runnables.childAuto.far.blue;

import com.pedropathing.geometry.Pose;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.autos.runnables.baseAuto.BaseAuto;
import org.firstinspires.ftc.teamcode.subsystems.Spindexer;
import org.firstinspires.ftc.teamcode.subsystems.Turret;
import org.firstinspires.ftc.teamcode.util.SavedData;

import dev.nextftc.core.commands.Command;
import dev.nextftc.extensions.pedro.PedroComponent;

@Autonomous(name = "Blue Far 12 Spike", group = "Blue-Far-Auto")
public class BlueFar12Spike extends BaseAuto {

    @Override
    protected SavedData.Alliance setAlliance() {
        return SavedData.Alliance.BLUE;
    }

    @Override
    protected Pose setStartingPose() {
        return paths.farStart;
    }

    @Override
    protected Pose setTurretAutoPose() {
        return paths.farStart;
    }

    @Override
    protected Command autoRoutine() {
        return routines.Far12Spike();
    }
}
