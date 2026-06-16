package org.firstinspires.ftc.teamcode.autos.runnables.baseAuto;

import com.pedropathing.geometry.Pose;

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.teamcode.autos.paths.AutoCommands;
import org.firstinspires.ftc.teamcode.autos.paths.Routines;
import org.firstinspires.ftc.teamcode.autos.paths.PathsAndPoses;
import org.firstinspires.ftc.teamcode.subsystems.IntakeSpindexerGroup;
import org.firstinspires.ftc.teamcode.subsystems.Launcher;
import org.firstinspires.ftc.teamcode.subsystems.Spindexer;
import org.firstinspires.ftc.teamcode.subsystems.SpindexerSensors;
import org.firstinspires.ftc.teamcode.subsystems.Turret;
import org.firstinspires.ftc.teamcode.util.RobotSubsystems;
import org.firstinspires.ftc.teamcode.util.SavedData;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;

import java.util.Objects;

import dev.nextftc.core.commands.Command;
import dev.nextftc.core.commands.groups.ParallelGroup;
import dev.nextftc.core.components.BindingsComponent;
import dev.nextftc.extensions.pedro.PedroComponent;
import dev.nextftc.ftc.NextFTCOpMode;
import dev.nextftc.ftc.components.BulkReadComponent;

public abstract class BaseAuto extends NextFTCOpMode {

    protected PathsAndPoses paths;
    protected Routines routines;
    protected AutoCommands autoCommands;

    private Command  autoIndex;
    private Command fullnessCheck;

    protected abstract SavedData.Alliance setAlliance();
    protected abstract Pose setStartingPose();
    protected abstract Pose setTurretAutoPose();
    protected abstract Command autoRoutine();
    protected Double setTurretAngle() {
        return null;
    }

    public BaseAuto() {
        addComponents(
                RobotSubsystems.all(),
                BulkReadComponent.INSTANCE,
                BindingsComponent.INSTANCE,
                new PedroComponent(Constants::createFollower)
        );
    }

    @Override
    public void onInit() {
        SavedData.alliance = setAlliance();

        paths = new PathsAndPoses(SavedData.alliance);
        autoCommands = new AutoCommands();
        routines = new Routines(paths, autoCommands);

        Turret.INSTANCE.setPose(SavedData.alliance);
        Turret.INSTANCE.disableAutoAim();
        Double angle = setTurretAngle();
        if (angle != null) {
            Turret.INSTANCE.setTurretAngle(angle);
        } else {
            Turret.INSTANCE.turretAuto(paths.pose(setTurretAutoPose()));
        }

//        Turret.INSTANCE.setTurretAngle(setTurretAngle());
//        Turret.INSTANCE.turretAuto(paths.pose(setTurretAutoPose()));
        Spindexer.INSTANCE.loosenUp().schedule();
        PedroComponent.follower().setStartingPose(paths.pose(setStartingPose()));

        telemetry.addData("X", "%.2f", PedroComponent.follower().getPose().getX());
        telemetry.addData("Y", "%.2f", PedroComponent.follower().getPose().getY());
        telemetry.addData("Heading (deg)", "%.1f", Math.toDegrees(PedroComponent.follower().getPose().getHeading()));
        telemetry.update();
    }

    @Override
    public void onUpdate() {
        Pose currentPose = PedroComponent.follower().getPose();
        if (currentPose.getX() != 0 || currentPose.getY() != 0) {
            SavedData.savedPose = currentPose;
        }
        telemetry.addData("launcher speed", Launcher.INSTANCE.getVelocity());
        telemetry.addData("Pattern ID", SavedData.patternID);
//        telemetry.addData("Intake current", Spindexer.INSTANCE.spindexerMotor.getMotor().getCurrent(CurrentUnit.AMPS));
        telemetry.addData("Current ticks", Spindexer.INSTANCE.currentTicks);
        telemetry.addData("Launcher State", Launcher.launcherState);
        telemetry.addData("Launcher Velo", Launcher.INSTANCE.measuredV);
        telemetry.addData("Spindexer Full", SpindexerSensors.INSTANCE.spindexerFull);
        telemetry.addData("Artifact Count", SpindexerSensors.INSTANCE.artifactCount());
        telemetry.addData("Is Moving", Spindexer.INSTANCE.isMoving);
        telemetry.addData("Intake Ball State", SpindexerSensors.INSTANCE.intakeChamberHasArtifact());
        telemetry.addData("Intake Chamber Distance", SpindexerSensors.INSTANCE.getIntakeDist());
        telemetry.addData("Storage Ball State", SpindexerSensors.INSTANCE.storageHasArtifact());
        telemetry.addData("Launcher Ball State", SpindexerSensors.INSTANCE.launcherHasArtifact());
//        telemetry.addData("Spindexer current", Spindexer.INSTANCE.spindexerMotor.getMotor().getCurrent(CurrentUnit.AMPS));

        telemetry.update();
    }

    @Override
    public void onStartButtonPressed() {
        autoRoutine().schedule();
        IntakeSpindexerGroup.INSTANCE.autoIndexWhileIntakingAUTO().schedule();
        IntakeSpindexerGroup.INSTANCE.updateFullnessStateAndStopIfFullAuto().schedule();

    }

    @Override
    public void onStop() {
        Pose currentPose = PedroComponent.follower().getPose();

        if (currentPose.getX() != 0 || currentPose.getY() != 0) {
            SavedData.savedPose = currentPose;
        }
    }
}
