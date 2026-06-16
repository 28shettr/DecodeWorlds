package org.firstinspires.ftc.teamcode.teleop;

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;
import org.firstinspires.ftc.teamcode.subsystems.IntakeRoller;
import org.firstinspires.ftc.teamcode.subsystems.IntakeSpindexerGroup;
import org.firstinspires.ftc.teamcode.subsystems.Launcher;
import org.firstinspires.ftc.teamcode.subsystems.LauncherGroup;
import org.firstinspires.ftc.teamcode.subsystems.Limelight;
import org.firstinspires.ftc.teamcode.subsystems.Spindexer;
import org.firstinspires.ftc.teamcode.subsystems.SpindexerSensors;
import org.firstinspires.ftc.teamcode.subsystems.Tilt;
import org.firstinspires.ftc.teamcode.subsystems.Turret;
import org.firstinspires.ftc.teamcode.util.ControllerCurves;
import org.firstinspires.ftc.teamcode.util.RobotSubsystems;
import org.firstinspires.ftc.teamcode.util.SavedData;

import dev.nextftc.core.commands.utility.InstantCommand;
import dev.nextftc.core.components.BindingsComponent;
import dev.nextftc.extensions.pedro.PedroComponent;
import dev.nextftc.extensions.pedro.PedroDriverControlled;
import dev.nextftc.ftc.Gamepads;
import dev.nextftc.ftc.NextFTCOpMode;
import dev.nextftc.ftc.components.BulkReadComponent;
import dev.nextftc.ftc.components.LoopTimeComponent;
import dev.nextftc.hardware.driving.DriverControlledCommand;

public abstract class BaseCompTeleOp extends NextFTCOpMode {

    protected abstract SavedData.Alliance getTeleOpAlliance();

    protected boolean autoAimOnInit() {
        return true;
    }

    public BaseCompTeleOp() {
        addComponents(
                RobotSubsystems.all(),
                BulkReadComponent.INSTANCE,
                BindingsComponent.INSTANCE,
                new LoopTimeComponent(),
                new PedroComponent(Constants::createFollower)
        );
    }

    double endGameStart;
    boolean isEndGame;

    @Override
    public void onInit() {
        SavedData.Alliance alliance = getTeleOpAlliance();
        SavedData.alliance = alliance;

        Turret.INSTANCE.setPose(alliance);
        Turret.AUTO_AIM = autoAimOnInit();

        LauncherGroup.INSTANCE.enableAutoStart();

        Spindexer.INSTANCE.index = false;

        Limelight.INSTANCE.startLimelight(50, 7);

        PedroComponent.follower().setStartingPose(SavedData.savedPose);
        PedroComponent.follower().update();
    }

    @Override
    public void onWaitForStart() {
        telemetry.update();
    }

    @Override
    public void onStartButtonPressed() {
        DriverControlledCommand driverControlled = new PedroDriverControlled(
                Gamepads.gamepad1().leftStickY().map(ControllerCurves::curve),
                Gamepads.gamepad1().leftStickX().map(ControllerCurves::curve),
                Gamepads.gamepad1().rightStickX().map(ControllerCurves::curve)
        );

        driverControlled.schedule();
        driverControlled.setScalar(-1);
        PedroComponent.follower().startTeleopDrive();

        IntakeSpindexerGroup.INSTANCE.autoIndexWhileIntaking().schedule();
        IntakeSpindexerGroup.INSTANCE.updateFullnessStateAndStopIfFull().schedule();

        bindGamepad1();
        bindGamepad2();

        endGameStart = getRuntime() + 109;
    }

    protected void bindGamepad1() {
        // Intake
        Gamepads.gamepad1().rightBumper().whenBecomesTrue(IntakeRoller.INSTANCE::cycle);

        // Spindexer
        Gamepads.gamepad1().cross().whenBecomesTrue(Spindexer.INSTANCE.nextChamber());
        Gamepads.gamepad1().dpadUp().whenBecomesTrue(Spindexer.INSTANCE.spindexerUp());
        Gamepads.gamepad1().dpadDown().whenBecomesTrue(Spindexer.INSTANCE.spindexerDown());
        Gamepads.gamepad1().leftTrigger().atLeast(0.6).whenBecomesTrue(Spindexer.INSTANCE::resetManualOffset);

        //Relocalizing
        Gamepads.gamepad1().square().whenBecomesTrue(() -> PedroComponent.follower().setPose(Turret.resetPose));
        Gamepads.gamepad1().circle().whenBecomesTrue(new InstantCommand(() ->Limelight.INSTANCE.setInstantReset(true)));

        //Auto Start
        Gamepads.gamepad1().triangle().whenBecomesTrue(new InstantCommand(LauncherGroup.INSTANCE::toggleAutoStart));

        // Launch
       /* Gamepads.gamepad1().rightTrigger().atLeast(0.2)
                .whenBecomesTrue(
                        () -> IntakeSpindexerGroup.INSTANCE
                                .delayLaunchAndSpinByDistance(Turret.distance)
                                .schedule()
                );*/

        Gamepads.gamepad1().rightTrigger().atLeast(0.2)
                .whenBecomesTrue(
                        () -> IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpin().schedule());
        // Launcher
        Gamepads.gamepad1().leftBumper()
                .whenTrue(LauncherGroup.INSTANCE::autoLauncher)
                .whenTrue(LauncherGroup.INSTANCE::disableAutoStart)
                .whenFalse(() -> {
                    if (!LauncherGroup.INSTANCE.launcherAutomation) {
                        Launcher.INSTANCE.setLauncherStateIdle();
                    }
                });
    }

    protected void bindGamepad2() {
        // Turn off indexing
        Gamepads.gamepad2().leftStickButton().whenBecomesTrue(Spindexer.INSTANCE::toggleIndex);

        // Launcher Hood Offsets
        Gamepads.gamepad2().dpadRight().whenBecomesTrue(() -> LauncherGroup.INSTANCE.setHoodOffset(0.005));
        Gamepads.gamepad2().dpadLeft().whenBecomesTrue(() -> LauncherGroup.INSTANCE.setHoodOffset(-0.005));

        // Launcher Offsets
        Gamepads.gamepad2().rightBumper().whenBecomesTrue(() -> LauncherGroup.INSTANCE.setVeloOffset(50));
        Gamepads.gamepad2().leftBumper().whenBecomesTrue(() -> LauncherGroup.INSTANCE.setVeloOffset(-50));

        // Spindexer
        Gamepads.gamepad2().dpadUp().whenBecomesTrue(Spindexer.INSTANCE.spindexerUp());
        Gamepads.gamepad2().dpadDown().whenBecomesTrue(Spindexer.INSTANCE.spindexerDown());

        // Reset Offsets
        Gamepads.gamepad2().rightStickButton().whenBecomesTrue(LauncherGroup.INSTANCE::setOffsets0);

        // Launcher Presets
        Gamepads.gamepad2().cross().whenBecomesTrue(LauncherGroup.INSTANCE.launchPose1Close());
        Gamepads.gamepad2().square().whenBecomesTrue(LauncherGroup.INSTANCE.launchPose2Middle());
        Gamepads.gamepad2().triangle().whenBecomesTrue(LauncherGroup.INSTANCE.launchPose3Far());
        Gamepads.gamepad2().circle().whenBecomesTrue(Launcher.INSTANCE::emergencyStopLauncher);

        // Trigger
        Gamepads.gamepad2().rightTrigger().atLeast(0.2).whenBecomesTrue(Spindexer.INSTANCE.resetTrigger());

        // Override Turret
        Gamepads.gamepad2().leftTrigger().atLeast(0.5).toggleOnBecomesTrue()
                .whenBecomesTrue(Turret.INSTANCE::overideTeleOp)
                .whenBecomesFalse(Turret.INSTANCE::enableAutoAimTeleOp);

        // Tilt
        Gamepads.gamepad2().rightBumper().and(Gamepads.gamepad2().leftBumper()).toggleOnBecomesTrue()
                .whenBecomesTrue(Tilt.INSTANCE.activateTilt())
                .whenBecomesFalse(Tilt.INSTANCE.deactivateTilt());

        // Set Red or Blue
        Gamepads.gamepad2().options().and(Gamepads.gamepad2().square())
                .whenBecomesTrue(() -> setAlliance(SavedData.Alliance.BLUE));
        Gamepads.gamepad2().options().and(Gamepads.gamepad2().triangle())
                .whenBecomesTrue(() -> setAlliance(SavedData.Alliance.RED));

        Gamepads.gamepad2().touchpad().whenBecomesTrue(new InstantCommand(() ->Limelight.INSTANCE.setInstantReset(true)));
    }

    protected void setAlliance(SavedData.Alliance alliance) {
        SavedData.alliance = alliance;
        Turret.INSTANCE.setPose(alliance);
    }

    @Override
    public void onUpdate() {
        if (!isEndGame && getRuntime() >= endGameStart) {
            gamepad1.rumbleBlips(3);
            gamepad2.rumbleBlips(3);
            isEndGame = true;
        }

        Limelight.INSTANCE.updateFollowerPoseFromLimelight();


        // Telemetry — NO hardware reads
        telemetry.addData("Alliance", SavedData.alliance);
        telemetry.addData("X", "%.2f", PedroComponent.follower().getPose().getX());
        telemetry.addData("Y", "%.2f", PedroComponent.follower().getPose().getY());
        telemetry.addData("Heading (deg)", "%.1f", Math.toDegrees(PedroComponent.follower().getPose().getHeading()));
        telemetry.addData("Distance (ft)", "%.2f", Turret.distance);
        telemetry.addData("Launcher State", Launcher.launcherState);
        telemetry.addData("Launcher Velo", Launcher.INSTANCE.measuredV);
        telemetry.addData("Spindexer Full", SpindexerSensors.INSTANCE.spindexerFull);
        telemetry.addData("Artifact Count", SpindexerSensors.INSTANCE.artifactCount());
        telemetry.addData("Is Moving", Spindexer.INSTANCE.isMoving);
        telemetry.addData("Turret Angle", Turret.targetTurretAng);



        telemetry.update();
    }

}