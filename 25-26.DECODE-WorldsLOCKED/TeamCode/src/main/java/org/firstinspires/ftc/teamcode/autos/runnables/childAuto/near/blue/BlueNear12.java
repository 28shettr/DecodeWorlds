package org.firstinspires.ftc.teamcode.autos.runnables.childAuto.near.blue;

import com.pedropathing.geometry.Pose;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;

import org.firstinspires.ftc.teamcode.autos.runnables.baseAuto.BaseAuto;
import org.firstinspires.ftc.teamcode.util.SavedData;

import dev.nextftc.core.commands.Command;
@Disabled
@Autonomous(name = "Blue Near 12", group = "Blue-Near-Auto")
public class BlueNear12 extends BaseAuto {

    @Override
    protected SavedData.Alliance setAlliance() {
        return SavedData.Alliance.BLUE;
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
        return routines.Near12();
    }
}