package org.firstinspires.ftc.teamcode.autos.runnables.childAuto.far.blue;

import com.pedropathing.geometry.Pose;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;

import org.firstinspires.ftc.teamcode.autos.runnables.baseAuto.BaseAuto;
import org.firstinspires.ftc.teamcode.util.SavedData;

import dev.nextftc.core.commands.Command;
@Autonomous(name = "Blue Far 12 Human Cycle", group = "Blue-Far-Auto")
public class BlueFar12Cycle extends BaseAuto {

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
        return routines.Far12HumanCycle();
    }
}