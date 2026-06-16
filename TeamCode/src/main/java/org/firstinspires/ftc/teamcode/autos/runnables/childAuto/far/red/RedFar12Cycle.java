package org.firstinspires.ftc.teamcode.autos.runnables.childAuto.far.red;

import com.pedropathing.geometry.Pose;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;

import org.firstinspires.ftc.teamcode.autos.runnables.baseAuto.BaseAuto;
import org.firstinspires.ftc.teamcode.util.SavedData;

import dev.nextftc.core.commands.Command;
@Disabled

@Autonomous(name = "Red Far 12 Human Cycle", group = "Red-Far-Auto")
public class RedFar12Cycle extends BaseAuto {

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
        return paths.farStart;
    }

    @Override
    protected Command autoRoutine() {
        return routines.raceAuto(routines.Far12HumanCycle(), paths.currentPose_to_farLeave());
    }
}