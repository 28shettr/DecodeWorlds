package org.firstinspires.ftc.teamcode.autos.runnables.childAuto.near.blue;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;

import org.firstinspires.ftc.teamcode.autos.paths.AutoCommands;
import org.firstinspires.ftc.teamcode.autos.paths.Routines;
import org.firstinspires.ftc.teamcode.autos.paths.PathsAndPoses;
import org.firstinspires.ftc.teamcode.subsystems.IntakeRoller;
import org.firstinspires.ftc.teamcode.subsystems.Launcher;
import org.firstinspires.ftc.teamcode.subsystems.LauncherGroup;
import org.firstinspires.ftc.teamcode.subsystems.LauncherHood;
import org.firstinspires.ftc.teamcode.subsystems.RGBLight;
import org.firstinspires.ftc.teamcode.subsystems.Spindexer;
import org.firstinspires.ftc.teamcode.subsystems.SpindexerSensors;
import org.firstinspires.ftc.teamcode.subsystems.Turret;
import org.firstinspires.ftc.teamcode.util.RobotSubsystems;
import org.firstinspires.ftc.teamcode.util.SavedData;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;

import dev.nextftc.core.components.BindingsComponent;
import dev.nextftc.core.components.SubsystemComponent;
import dev.nextftc.extensions.pedro.PedroComponent;
import dev.nextftc.ftc.NextFTCOpMode;
import dev.nextftc.ftc.components.BulkReadComponent;
@Disabled
@Autonomous(name = "Near 12 Gate Cycle Blue test")
public class BlueNear12CycleSomething extends NextFTCOpMode {

    private PathsAndPoses paths;
    private Routines routines;
    private AutoCommands autoCommands;



    public BlueNear12CycleSomething() {
        addComponents(
                RobotSubsystems.all(),
                BulkReadComponent.INSTANCE,
                BindingsComponent.INSTANCE,
                new PedroComponent(Constants::createFollower)
        );
    }

    @Override
    public void onInit() {
        SavedData.alliance = SavedData.Alliance.BLUE;
        paths = new PathsAndPoses(SavedData.alliance);
        autoCommands = new AutoCommands();
        Turret.INSTANCE.setPose(SavedData.alliance);
        routines = new Routines(paths, autoCommands);

        Turret.INSTANCE.disableAutoAim();
        Turret.INSTANCE.setTurretAngle(-50);
        Spindexer.INSTANCE.loosenUp().schedule();
        PedroComponent.follower().setStartingPose(paths.pose(paths.nearStart));
        telemetry.addData("X", "%.2f", PedroComponent.follower().getPose().getX());
        telemetry.addData("Y", "%.2f", PedroComponent.follower().getPose().getY());
        telemetry.addData("Heading (deg)", "%.1f", Math.toDegrees(PedroComponent.follower().getPose().getHeading()));


        telemetry.update();
    }

    @Override
    public void onStartButtonPressed() {
        //LauncherHood.INSTANCE.setAngle(0.03).schedule();
        routines.Near12GateCycle().schedule();
    }

    @Override
    public void onUpdate() {
        SavedData.savedPose = PedroComponent.follower().getPose();

        telemetry.addLine("zdsfsdg");
        telemetry.addData("launcher speed", Launcher.INSTANCE.getVelocity());
        telemetry.addData("Pattern ID", SavedData.patternID);
        telemetry.update();
    }

    @Override
    public void onStop(){
        SavedData.savedPose = PedroComponent.follower().getPose();
    }


}