package org.firstinspires.ftc.teamcode.testOpModes.PID;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.gamepad.GamepadManager;
import com.bylazar.gamepad.PanelsGamepad;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.geometry.Pose;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.teamcode.pedroPathing.Constants;
import org.firstinspires.ftc.teamcode.subsystems.IntakeRoller;
import org.firstinspires.ftc.teamcode.subsystems.IntakeSpindexerGroup;
import org.firstinspires.ftc.teamcode.subsystems.Launcher;
import org.firstinspires.ftc.teamcode.subsystems.LauncherHood;
import org.firstinspires.ftc.teamcode.subsystems.Turret;
import org.firstinspires.ftc.teamcode.subsystems.Spindexer;

import dev.nextftc.core.commands.Command;
import dev.nextftc.core.components.BindingsComponent;
import dev.nextftc.core.components.SubsystemComponent;
import dev.nextftc.extensions.pedro.PedroComponent;
import dev.nextftc.ftc.Gamepads;
import dev.nextftc.ftc.NextFTCOpMode;
import dev.nextftc.ftc.components.BulkReadComponent;
import dev.nextftc.ftc.components.LoopTimeComponent;
import dev.nextftc.hardware.driving.MecanumDriverControlled;
import dev.nextftc.hardware.impl.MotorEx;
@Disabled
@Configurable
@TeleOp(name = "Launcher Bang Bang", group = "Tuning")
public class BangBangTuning extends NextFTCOpMode {

    public static double targetVelocity = 0;
    public static double hoodServoPos = 0.05;

    // Bang Bang parameters
    public static double gain = 1.0;
    public static double hysteresis = 10.0;

    // Subsystems
    private Launcher launcher;
    private LauncherHood launcherHood;
    private Turret limelight;
    private final GamepadManager g1Manager  = PanelsGamepad.INSTANCE.getFirstManager();
    private final GamepadManager g2Manager = PanelsGamepad.INSTANCE.getSecondManager();




    private TelemetryManager telemetryM;

    // Drivetrain motors
    private final MotorEx frontLeftMotor = new MotorEx("frontLeft");
    private final MotorEx frontRightMotor = new MotorEx("frontRight").reversed();
    private final MotorEx backLeftMotor = new MotorEx("backLeft");
    private final MotorEx backRightMotor = new MotorEx("backRight").reversed();

    public BangBangTuning() {
        addComponents(
                new SubsystemComponent(Launcher.INSTANCE, LauncherHood.INSTANCE, Turret.INSTANCE, Spindexer.INSTANCE, IntakeSpindexerGroup.INSTANCE),
                new PedroComponent(Constants::createFollower),
                BulkReadComponent.INSTANCE,
                BindingsComponent.INSTANCE,
                new LoopTimeComponent()
        );
    }

    @Override
    public void onInit() {
        launcher = Launcher.INSTANCE;
        launcherHood = LauncherHood.INSTANCE;
        limelight = Turret.INSTANCE;

        telemetryM = PanelsTelemetry.INSTANCE.getTelemetry();
        PedroComponent.follower().setStartingPose(new Pose(112, 80, Math.toRadians(90)));
        PedroComponent.follower().update();

        Turret.AUTO_AIM = false;


        telemetryM.addLine("Launcher Bang Bang Tuner Ready");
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
                Gamepads.gamepad1().leftStickX(),
                Gamepads.gamepad1().rightStickX()
        );
        driverControlled.schedule();

        launcher.setGoalForLauncher(targetVelocity);
        launcherHood.setHoodPos(hoodServoPos);

        // Intake + spindexer bindings
        Gamepads.gamepad1().rightBumper().toggleOnBecomesTrue()
                .whenBecomesTrue(IntakeRoller::setFor)
                .whenBecomesFalse(IntakeRoller::setOff);

        Gamepads.gamepad1().cross().whenBecomesTrue(Spindexer.INSTANCE.nextChamber());
        Gamepads.gamepad1().dpadUp().whenBecomesTrue(Spindexer.INSTANCE.spindexerUp());
        Gamepads.gamepad1().dpadDown().whenBecomesTrue(Spindexer.INSTANCE.spindexerDown());
        Gamepads.gamepad1().rightTrigger().atLeast(0.3).whenBecomesTrue(IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpin());
    }

    @Override
    public void onUpdate() {


        // Update bang bang parameters on the launcher
//        launcher.bangBangParams.gain = gain;
//        launcher.bangBangParams.hysteresis = hysteresis;
        launcher.setGoalForLauncher(targetVelocity);
        launcherHood.setHoodPos(hoodServoPos);

        double currentVelocity = -launcher.getVelocity();
        double error = targetVelocity - currentVelocity;

        // Telemetry
        telemetry.addData("X", "%.2f", PedroComponent.follower().getPose().getX());
        telemetry.addData("Y", "%.2f", PedroComponent.follower().getPose().getY());
        telemetry.addData("Heading (deg)", "%.1f", Math.toDegrees(PedroComponent.follower().getPose().getHeading()));

        telemetryM.addData("Target Velocity", targetVelocity);
        telemetryM.addData("Measured Velocity", currentVelocity);
        telemetryM.addData("Error", error);
        telemetryM.addData("Within Hysteresis", Math.abs(error) < hysteresis ? "YES" : "NO");

        telemetryM.addData("Hood Pos", hoodServoPos);
        telemetryM.addData("Gain", gain);
        telemetryM.addData("Hysteresis", hysteresis);



        Gamepad g1 = g1Manager.asCombinedFTCGamepad(gamepad1);
        Gamepad g2 = g2Manager.asCombinedFTCGamepad(gamepad2);

        telemetryM.debug("==== Buttons ====");
        telemetryM.debug("A: " + g1.a);
        telemetryM.debug("B: " + g1.b);
        telemetryM.debug("X: " + g1.x);
        telemetryM.debug("Y: " + g1.y);
        telemetryM.debug("DPad Up: " + g1.dpad_up);
        telemetryM.debug("DPad Down: " + g1.dpad_down);
        telemetryM.debug("DPad Left: " + g1.dpad_left);
        telemetryM.debug("DPad Right: " + g1.dpad_right);
        telemetryM.debug("Left Bumper: " + g1.left_bumper);
        telemetryM.debug("Right Bumper: " + g1.right_bumper);
        telemetryM.debug("Left Trigger: " + g1.left_trigger);
        telemetryM.debug("Right Trigger: " + g1.right_trigger);
        telemetryM.debug("Start / Options: " + g1.options);
        telemetryM.debug("Back / Share: " + g1.back);
        telemetryM.debug("Guide / PS: " + g1.guide);
        telemetryM.debug("Touchpad: " + g1.touchpad);
        telemetryM.debug("Left Stick Button: " + g1.left_stick_button);
        telemetryM.debug("Right Stick Button: " + g1.right_stick_button);

        telemetryM.debug("==== Sticks ====");
        telemetryM.debug("Left Stick X: " + g1.left_stick_x);
        telemetryM.debug("Left Stick Y: " + g1.left_stick_y);
        telemetryM.debug("Right Stick X: " + g1.right_stick_x);
        telemetryM.debug("Right Stick Y: " + g1.right_stick_y);

        telemetryM.update(telemetry);
    }
}