package org.firstinspires.ftc.teamcode.autos.runnables.childAuto.far.red;

import com.pedropathing.geometry.Pose;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.autos.runnables.baseAuto.BaseAuto;
import org.firstinspires.ftc.teamcode.util.SavedData;

import dev.nextftc.core.commands.Command;

@Autonomous(name = "RED Synced auto USE THIS", group = "Red-Far-Auto")
public class RedFarSyncedAuto extends BaseAuto {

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
        return -20.0;
    }

    /// TODO FIX LAUNCH VELO
    @Override
    protected Command autoRoutine() {
        return routines.raceAuto(routines.FarAuto(), paths.currentPose_to_farLeave());
    }
}