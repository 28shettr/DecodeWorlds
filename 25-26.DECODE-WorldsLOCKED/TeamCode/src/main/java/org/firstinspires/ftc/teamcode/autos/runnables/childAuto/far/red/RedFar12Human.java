package org.firstinspires.ftc.teamcode.autos.runnables.childAuto.far.red;

import com.pedropathing.geometry.Pose;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.autos.runnables.baseAuto.BaseAuto;
import org.firstinspires.ftc.teamcode.util.SavedData;

import dev.nextftc.core.commands.Command;

@Autonomous(name = "Red Far 12 No Spike", group = "Red-Far-Auto")
public class RedFar12Human extends BaseAuto {

    @Override
    protected SavedData.Alliance setAlliance() {
        return SavedData.Alliance.RED;
    }

    @Override
    protected Pose setStartingPose() {
        return paths.farStart;
    }

    @Override
    protected Pose setTurretAutoPose() {
        return null;
    }
    @Override
    protected Double setTurretAngle(){
        return -27.0;
    }
    @Override
    protected Command autoRoutine() {
        return routines.Far12Human();
    }
}