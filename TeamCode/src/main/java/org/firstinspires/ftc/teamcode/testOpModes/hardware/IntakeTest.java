package org.firstinspires.ftc.teamcode.testOpModes.hardware;



import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;


import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.teamcode.subsystems.IntakeRoller;
import org.firstinspires.ftc.teamcode.subsystems.IntakeSpindexerGroup;
import org.firstinspires.ftc.teamcode.subsystems.SpindexerSensors;
import org.firstinspires.ftc.teamcode.subsystems.LauncherGroup;
import org.firstinspires.ftc.teamcode.subsystems.RGBLight;
import org.firstinspires.ftc.teamcode.subsystems.Turret;
import org.firstinspires.ftc.teamcode.subsystems.Launcher;
import org.firstinspires.ftc.teamcode.subsystems.Tilt;
import org.firstinspires.ftc.teamcode.subsystems.Spindexer;
import org.firstinspires.ftc.teamcode.util.ControllerCurves;
import org.firstinspires.ftc.teamcode.util.SavedData;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;

import dev.nextftc.core.components.BindingsComponent;
import dev.nextftc.core.components.SubsystemComponent;
import dev.nextftc.extensions.pedro.PedroComponent;
import dev.nextftc.extensions.pedro.PedroDriverControlled;
import dev.nextftc.ftc.Gamepads;
import dev.nextftc.ftc.NextFTCOpMode;
import dev.nextftc.ftc.components.BulkReadComponent;
import dev.nextftc.ftc.components.LoopTimeComponent;
import dev.nextftc.hardware.driving.DriverControlledCommand;
@Disabled
@TeleOp(name = "Intake Teleop", group = "Comp")
public class IntakeTest extends NextFTCOpMode {

    public IntakeTest() {
        addComponents(
                new SubsystemComponent(IntakeRoller.INSTANCE, Spindexer.INSTANCE, SpindexerSensors.INSTANCE, Tilt.INSTANCE, RGBLight.INSTANCE),
                BulkReadComponent.INSTANCE,
                BindingsComponent.INSTANCE,
                new LoopTimeComponent(),
                new PedroComponent(Constants::createFollower)
        );
    }

    ElapsedTime triggerTimer = new ElapsedTime();
    int triggerCount = 0;

    static final double TRIGGER_WINDOW = 1.2; // seconds

    //rumble things
    double endGameStart;
    boolean isEndGame;
    public double db = 0.03;


    @Override
    public void onInit() {
        Turret.INSTANCE.setPose(SavedData.alliance);
        Turret.AUTO_AIM = false;
        Spindexer.INSTANCE.index = false;
        IntakeSpindexerGroup.INSTANCE.setIntakeLockedByFullness(false);
//        gamepad1.setLedColor(255,223, 0,999999);
//        gamepad2.setLedColor(15, 15, 15, 999999);
        PedroComponent.follower().setStartingPose(SavedData.savedPose);
        PedroComponent.follower().update();
    }

    @Override
    public void onWaitForStart() {
        telemetry.update();
    }

    @Override
    public void onStartButtonPressed() {

        //Lower P value to make faster
        DriverControlledCommand driverControlled = new PedroDriverControlled(
                Gamepads.gamepad1().leftStickY()
                        .map(ControllerCurves::curve),
                Gamepads.gamepad1().leftStickX()
                        .map(ControllerCurves::curve),
                Gamepads.gamepad1().rightStickX()
                        .map(ControllerCurves::curve)
        );

        driverControlled.schedule();
        driverControlled.setScalar(-1);
        PedroComponent.follower().startTeleopDrive();

        IntakeSpindexerGroup.INSTANCE.updateFullnessStateAndStopIfFull().schedule();
        IntakeSpindexerGroup.INSTANCE.autoIndexWhileIntaking().schedule();


        //GP1

        //Intake
        Gamepads.gamepad1().rightBumper().whenBecomesTrue(IntakeRoller.INSTANCE::cycle);

        //Spindexer
        Gamepads.gamepad1().cross().whenBecomesTrue(Spindexer.INSTANCE.nextChamber());
        Gamepads.gamepad1().square().whenBecomesTrue(()->PedroComponent.follower().setPose(Turret.resetPose));
        Gamepads.gamepad1().dpadUp().whenBecomesTrue(Spindexer.INSTANCE.spindexerUp());
        Gamepads.gamepad1().dpadDown().whenBecomesTrue(Spindexer.INSTANCE.spindexerDown());

        Gamepads.gamepad1().rightTrigger().atLeast(0.2).whenBecomesTrue(() ->IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpin().schedule());
//                            () -> {
//                                if (triggerCount == 0 || triggerCount == 1) {
//                                    Spindexer.INSTANCE.checkLaunch().schedule();
//                                    triggerCount++;
//                                } else if (triggerCount == 2) {
//                                    IntakeSpindexerGroup.INSTANCE.delayShootAndSpin().schedule();
//                                    triggerCount = 0;
//                                }
//                                triggerTimer.reset();
//                            }


        //Launcher
        Gamepads.gamepad1().leftBumper()
                .whenTrue(LauncherGroup.INSTANCE::autoLauncher)
                .whenFalse(Launcher.INSTANCE::setLauncherStateIdle);

        //GP2

        //Turn off indexing
        Gamepads.gamepad2().leftStickButton().toggleOnBecomesTrue()
                .whenBecomesTrue(() -> Spindexer.INSTANCE.index = true)
                .whenBecomesFalse(() -> Spindexer.INSTANCE.index = false);

        //Launcher Hood Offsets
        Gamepads.gamepad2().dpadRight().whenBecomesTrue(() ->LauncherGroup.INSTANCE.setHoodOffset(0.005));
        Gamepads.gamepad2().dpadLeft().whenBecomesTrue(() ->LauncherGroup.INSTANCE.setHoodOffset(-0.005));

        //Launcher Offsets
        Gamepads.gamepad2().rightBumper().whenBecomesTrue(() ->LauncherGroup.INSTANCE.setVeloOffset(50));
        Gamepads.gamepad2().leftBumper().whenBecomesTrue(() ->LauncherGroup.INSTANCE.setVeloOffset(-50));

        //Spindexer
        Gamepads.gamepad2().dpadUp().whenBecomesTrue(Spindexer.INSTANCE.spindexerUp());
        Gamepads.gamepad2().dpadDown().whenBecomesTrue(Spindexer.INSTANCE.spindexerDown());

        //Reset Offsets
        Gamepads.gamepad2().rightStickButton().whenBecomesTrue(LauncherGroup.INSTANCE::setOffsets0);

        //Launcher Preset
        Gamepads.gamepad2().cross().whenBecomesTrue(LauncherGroup.INSTANCE.launchPose1Close()

);
        Gamepads.gamepad2().square().whenBecomesTrue(LauncherGroup.INSTANCE.launchPose2Middle()

);
        Gamepads.gamepad2().triangle().whenBecomesTrue(LauncherGroup.INSTANCE.launchPose3Far()

);
        Gamepads.gamepad2().circle().whenBecomesTrue(Launcher.INSTANCE::emergencyStopLauncher);

        //Trigger
        Gamepads.gamepad2().rightTrigger().atLeast(0.2).whenBecomesTrue(Spindexer.INSTANCE.resetTrigger()

);

        //Override Turret
        Gamepads.gamepad2().leftTrigger().atLeast(0.5).toggleOnBecomesTrue()
                .whenBecomesTrue(Turret.INSTANCE::overideTeleOp)
                .whenBecomesFalse(Turret.INSTANCE::enableAutoAimTeleOp);

        //Tilt
        Gamepads.gamepad2().rightBumper().and(Gamepads.gamepad2().leftBumper()).toggleOnBecomesTrue()
                .whenBecomesTrue(Tilt.INSTANCE.activateTilt()

)
                .whenBecomesFalse(Tilt.INSTANCE.deactivateTilt()

);

        //Set Red or Blue
        Gamepads.gamepad2().options().and(Gamepads.gamepad2().square()).whenBecomesTrue(() ->Turret.INSTANCE.setPose(SavedData.Alliance.BLUE));
//                    .and( () -> SavedData.alliance = SavedData.Alliance.BLUE);
        Gamepads.gamepad2().options().and(Gamepads.gamepad2().triangle()).whenBecomesTrue(() ->Turret.INSTANCE.setPose(SavedData.Alliance.RED));

        endGameStart = getRuntime()+109;

    }

    @Override
    public void onUpdate() {

        if (!isEndGame && getRuntime() >= endGameStart) {
            gamepad1.rumbleBlips(3);
            gamepad2.rumbleBlips(3);
            isEndGame = true;   // prevent re-triggering every loop

        }

        if (triggerTimer.seconds() > TRIGGER_WINDOW) {
            triggerCount = 0;
        }

        telemetry.addData("Alliance", SavedData.alliance);

        telemetry.addData("X", "%.2f", PedroComponent.follower().getPose().getX());
        telemetry.addData("Y", "%.2f", PedroComponent.follower().getPose().getY());
        telemetry.addData("Heading (deg)", "%.1f", Math.toDegrees(PedroComponent.follower().getPose().getHeading()));

        telemetry.addData( "Distance from Goal (ft)", "%.2f", Turret.distance);

        telemetry.addData("target turret Angle:", Turret.targetTurretAng);

        telemetry.addData("Intake Power", "%.2f", IntakeRoller.INSTANCE.intakeMotor.getPower());

        telemetry.addData("Spindexer Position", "%.1f", Spindexer.INSTANCE.getPosition());
        telemetry.addData("Spindexer Current", Spindexer.INSTANCE.spindexerMotor.getMotor().getCurrent(CurrentUnit.AMPS));
        telemetry.addData("Magnet", SpindexerSensors.INSTANCE.isMagneticLocked);

        telemetry.addData("Launcher Velocity", "%.0f", Launcher.INSTANCE.getVelocity());
        telemetry.addData("right launcher", "%.0f", Launcher.INSTANCE.rightLauncher.getVelocity());
        telemetry.addData("left launcher", "%.0f", Launcher.INSTANCE.leftLauncher.getVelocity());

        telemetry.addData("Launching State", Launcher.launcherState);


        telemetry.addData("Intake Chamber Distance ", SpindexerSensors.INSTANCE.getIntakeDist());
        telemetry.addData("Intake Chamber Color ", SpindexerSensors.INSTANCE.intakeColor);

        telemetry.addData("Storage Chamber Color ", SpindexerSensors.INSTANCE.storageColor);
        telemetry.addData("Storage Chamber Distance ", SpindexerSensors.INSTANCE.getStorageDist());

        telemetry.addData("Launcher Chamber Color ", SpindexerSensors.INSTANCE.launcherColor);
        telemetry.addData("Launcher Chamber Distance ", SpindexerSensors.INSTANCE.getLauncherDist());

        telemetry.addData("Spindexer locked state", IntakeSpindexerGroup.INSTANCE.getLockedState());
        telemetry.addData("Beam break state", SpindexerSensors.INSTANCE.beamBreakSensedArtifact());
        telemetry.addData("is moving", Spindexer.INSTANCE.isMoving);

        telemetry.update();
    }


}