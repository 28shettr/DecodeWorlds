package org.firstinspires.ftc.teamcode.autos.runnables.childAuto.near.red;

import com.pedropathing.geometry.Pose;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.autos.runnables.baseAuto.BaseAuto;
import org.firstinspires.ftc.teamcode.util.SavedData;

import dev.nextftc.core.commands.Command;

@Autonomous(name = "Red Near 12 Cycle Gate", group = "Red-Near-Auto")
public class RedNear12CycleGate extends BaseAuto {

    @Override
    protected SavedData.Alliance setAlliance() {
        return SavedData.Alliance.RED;
    }

    @Override
    protected Pose setStartingPose() {
        return paths.nearStart;
    }

    @Override
    protected Pose setTurretAutoPose() {
        return null;
    }
    @Override
    protected Double setTurretAngle(){
        return 47.0;
    }
    @Override
    protected Command autoRoutine() {
        return routines.raceAuto(routines.Near12GateCycle(), paths.currentPose_to_nearLeave());
    }
}