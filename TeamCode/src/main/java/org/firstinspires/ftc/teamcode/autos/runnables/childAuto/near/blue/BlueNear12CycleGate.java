package org.firstinspires.ftc.teamcode.autos.runnables.childAuto.near.blue;

import com.pedropathing.geometry.Pose;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;

import org.firstinspires.ftc.teamcode.autos.runnables.baseAuto.BaseAuto;
import org.firstinspires.ftc.teamcode.util.SavedData;

import dev.nextftc.core.commands.Command;
@Autonomous(name = "Blue Near 12 Cycle Gate", group = "Blue-Near-Auto")
public class BlueNear12CycleGate extends BaseAuto {

    @Override
    protected SavedData.Alliance setAlliance() {return SavedData.Alliance.BLUE;}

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
        return -50.0;
    }

    @Override
    protected Command autoRoutine() {
        return routines.raceAuto(routines.Near12GateCycle(), paths.currentPose_to_nearLeave());
    }
}