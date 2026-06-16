package org.firstinspires.ftc.teamcode.autos.runnables.childAuto.far.blue;

import com.pedropathing.geometry.Pose;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.autos.runnables.baseAuto.BaseAuto;
import org.firstinspires.ftc.teamcode.util.SavedData;

import dev.nextftc.core.commands.Command;

@Autonomous(name = "BLUE Synced auto USE THIS", group = "Red-Far-Auto")
public class BlueFarSyncedAuto extends BaseAuto {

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
        return null;
    }
    @Override
    protected Double setTurretAngle(){
        return 18.0;
    }

    /// TODO FIX LAUNCH VELO
    @Override
    protected Command autoRoutine() {
        return routines.raceAuto(routines.FarAuto(), paths.currentPose_to_farLeave());
    }
}