package org.firstinspires.ftc.teamcode.testOpModes;

import com.bylazar.configurables.PanelsConfigurables;
import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.subsystems.IntakeRoller;
import org.firstinspires.ftc.teamcode.subsystems.IntakeSpindexerGroup;
import org.firstinspires.ftc.teamcode.subsystems.Launcher;
import org.firstinspires.ftc.teamcode.subsystems.LauncherHood;
import org.firstinspires.ftc.teamcode.subsystems.Limelight;
import org.firstinspires.ftc.teamcode.subsystems.Turret;
import org.firstinspires.ftc.teamcode.subsystems.Spindexer;
import org.firstinspires.ftc.teamcode.util.RobotSubsystems;
import org.firstinspires.ftc.teamcode.util.SavedData;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;

import dev.nextftc.core.commands.Command;
import dev.nextftc.core.commands.utility.InstantCommand;
import dev.nextftc.core.components.BindingsComponent;
import dev.nextftc.extensions.pedro.PedroComponent;
import dev.nextftc.ftc.Gamepads;
import dev.nextftc.ftc.NextFTCOpMode;
import dev.nextftc.ftc.components.BulkReadComponent;
import dev.nextftc.hardware.driving.MecanumDriverControlled;
import dev.nextftc.hardware.impl.MotorEx;

@Disabled
@Configurable
@TeleOp(name = "Launcher Tuner for Field", group = "Tuning")
public class LauncherVeloHoodTests extends NextFTCOpMode {

    public static double targetVelocity = 1300;
    public static double hoodServoPos = 0.02;
    public static double turretPos = 0.5;
    public static double delayBeforeShot = 0.3;

    private Launcher launcher;
    private LauncherHood launcherHood;
    private Turret limelight;

    private TelemetryManager telemetryM;

    public LauncherVeloHoodTests() {
        addComponents(
                RobotSubsystems.all(),
                BulkReadComponent.INSTANCE,
                BindingsComponent.INSTANCE,
                new PedroComponent(Constants::createFollower)
        );
    }

    private final MotorEx frontLeftMotor = new MotorEx("frontLeft").reversed();
    private final MotorEx frontRightMotor = new MotorEx("frontRight");
    private final MotorEx backLeftMotor = new MotorEx("backLeft").reversed();
    private final MotorEx backRightMotor = new MotorEx("backRight");

    @Override
    public void onInit() {
        limelight = Turret.INSTANCE;
        launcherHood = LauncherHood.INSTANCE;
        launcher = Launcher.INSTANCE;
        telemetryM = PanelsTelemetry.INSTANCE.getTelemetry();
        Turret.AUTO_AIM = false;
        PedroComponent.follower().setStartingPose(SavedData.savedPose);
        PedroComponent.follower().update();

        Limelight.INSTANCE.startLimelight(50, 7);


        PanelsConfigurables.INSTANCE.refreshClass(this);
        telemetryM.addLine("Launcher Velocity + Hood Numbers");
        telemetryM.update(telemetry);
    }

    @Override
    public void onStartButtonPressed() {
        Command driverControlled = new MecanumDriverControlled(
                frontLeftMotor,
                frontRightMotor,
                backLeftMotor,
                backRightMotor,
                Gamepads.gamepad1().leftStickY(),
                Gamepads.gamepad1().leftStickX().map(x -> x * -1),
                Gamepads.gamepad1().rightStickX().map(x -> x * -1)
        );
        driverControlled.schedule();

        IntakeSpindexerGroup.INSTANCE.autoIndexWhileIntaking().schedule();
        IntakeSpindexerGroup.INSTANCE.updateFullnessStateAndStopIfFull().schedule();



        Launcher.INSTANCE.setGoalForLauncher(targetVelocity);
        LauncherHood.INSTANCE.setHoodPos(hoodServoPos);

        Gamepads.gamepad1().rightBumper().whenBecomesTrue(IntakeRoller.INSTANCE::cycle);

        // Spindexer
        Gamepads.gamepad1().cross().whenBecomesTrue(Spindexer.INSTANCE.nextChamber());
        Gamepads.gamepad1().square().whenBecomesTrue(() -> PedroComponent.follower().setPose(Turret.resetPose));
        Gamepads.gamepad1().dpadUp().whenBecomesTrue(Spindexer.INSTANCE.spindexerUp());
        Gamepads.gamepad1().dpadDown().whenBecomesTrue(Spindexer.INSTANCE.spindexerDown());

        Gamepads.gamepad1().circle().whenBecomesTrue(new InstantCommand(() -> Limelight.INSTANCE.setInstantReset(true)));


        // Shoot
        Gamepads.gamepad1().rightTrigger().atLeast(0.2)
                .whenBecomesTrue(
                        () -> IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpinAUTOFar().schedule());
    }

    @Override
    public void onUpdate() {
        launcher.setGoalForLauncher(targetVelocity);
        LauncherHood.INSTANCE.setHoodPos(hoodServoPos);

        IntakeSpindexerGroup.DELAY_BEFORE_SHOT = delayBeforeShot;

        Limelight.INSTANCE.updateFollowerPoseFromLimelight();


        telemetryM.debug("odo", PedroComponent.follower().getPose());
        telemetryM.debug("Distance", Turret.distance);
        telemetryM.debug("Target Velocity", targetVelocity);
        telemetryM.debug("Measured Velocity", launcher.getVelocity());
        telemetryM.debug("Target Servo Pos", hoodServoPos);
        telemetryM.debug("servo pos", launcherHood.launcherHoodServo.getPosition());
        telemetryM.debug("Delay Before Shot", delayBeforeShot);
        telemetryM.update(telemetry);
    }
}