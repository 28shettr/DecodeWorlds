package org.firstinspires.ftc.teamcode.testOpModes.PID;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.geometry.Pose;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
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
@TeleOp(name = "Launcher PID", group = "Tuning")
public class LauncherPID extends NextFTCOpMode {


    public static double targetVelocity = 0;
    public static double hoodServoPos = 0.05;

    public static double kP = Launcher.INSTANCE.velPIDCoefficients.kP;
    public static double kI = Launcher.INSTANCE.velPIDCoefficients.kI;
    public static double kD = Launcher.INSTANCE.velPIDCoefficients.kD;
    public static double kV = Launcher.INSTANCE.basicFFParameters.kV;
    public static double kS = Launcher.INSTANCE.basicFFParameters.kS;
    public static double kA = Launcher.INSTANCE.basicFFParameters.kA;

    // Subsystems
    private Launcher launcher;
    private LauncherHood launcherHood;

    private TelemetryManager telemetryM;

    // Drivetrain motors
    private final MotorEx frontLeftMotor = new MotorEx("frontLeft");
    private final MotorEx frontRightMotor = new MotorEx("frontRight").reversed();
    private final MotorEx backLeftMotor = new MotorEx("backLeft");
    private final MotorEx backRightMotor = new MotorEx("backRight").reversed();

    public LauncherPID() {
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

        telemetryM = PanelsTelemetry.INSTANCE.getTelemetry();
        PedroComponent.follower().setStartingPose(new Pose(112, 80 , Math.toRadians(90)));
        PedroComponent.follower().update();

        telemetryM.addLine("Launcher PID + Velocity + Hood Tuner Ready");
        telemetryM.update(telemetry);
    }

    @Override
    public void onStartButtonPressed() {

        // Drivetrain control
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



        // Shooter & hood
        launcher.setGoalForLauncher(targetVelocity);
        launcherHood.setHoodPos(hoodServoPos);

        // Limelight turret auto-tracking
        //Turret.INSTANCE.turretTrackingColor(Turret.Alliance.RED).schedule();

        // Intake + spindexer bindings
        Gamepads.gamepad1().rightBumper().toggleOnBecomesTrue()
                .whenBecomesTrue(IntakeRoller::setFor)
                //.whenTrue(new InstantCommand(() -> Spindexer.INSTANCE.rotateSpindexerIntake().schedule()))
                .whenBecomesFalse(IntakeRoller::setOff);
//                .whenFalse(new InstantCommand(IntakeRoller.INSTANCE::stopIntakeRotation));

        Gamepads.gamepad1().cross().whenBecomesTrue(Spindexer.INSTANCE.nextChamber());
        Gamepads.gamepad1().dpadUp().whenBecomesTrue(Spindexer.INSTANCE.spindexerUp());
        Gamepads.gamepad1().dpadDown().whenBecomesTrue(Spindexer.INSTANCE.spindexerDown());
        Gamepads.gamepad1().rightTrigger().atLeast(0.3).whenBecomesTrue(IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpin());
    }

    @Override
    public void onUpdate() {

        // Update shooter velocity & hood angle
        launcher.setGoalForLauncher(targetVelocity);
        launcherHood.setHoodPos(hoodServoPos);

        // Update PID / FF constants
        launcher.velPIDCoefficients.kP = kP;
        launcher.velPIDCoefficients.kI = kI;
        launcher.velPIDCoefficients.kD = kD;

        launcher.basicFFParameters.kV = kV;
        launcher.basicFFParameters.kA = kA;
        launcher.basicFFParameters.kS = kS;

        // Telemetry
        //telemetryM.debug("Limelight Tx", Turret.tX);
        telemetry.addData("X", "%.2f", PedroComponent.follower().getPose().getX());
        telemetry.addData("Y", "%.2f", PedroComponent.follower().getPose().getY());
        telemetry.addData("Heading (deg)", "%.1f", Math.toDegrees(PedroComponent.follower().getPose().getHeading()));

        telemetryM.debug(" Distance", Turret.distance);

        telemetryM.addData("Target Velocity", targetVelocity);
        telemetryM.addData("Measured Velocity", -launcher.getVelocity());

        telemetryM.addData("rightFrontMotor", frontRightMotor.getMotor().getCurrent(CurrentUnit.AMPS));
        telemetryM.addData("leftFrontMotor", frontLeftMotor.getMotor().getCurrent(CurrentUnit.AMPS));
        telemetryM.addData("rightBackMotor", backRightMotor.getMotor().getCurrent(CurrentUnit.AMPS));
        telemetryM.addData("leftBackMotor", backLeftMotor.getMotor().getCurrent(CurrentUnit.AMPS));

        telemetryM.addData("Hood Pos", hoodServoPos);

        telemetryM.addData("kP", kP);
        telemetryM.addData("kI", kI);
        telemetryM.addData("kA", kA);
        telemetryM.addData("kD", kD);
        telemetryM.addData("kV", kV);
        telemetryM.addData("kS", kS);

        telemetryM.update(telemetry);
    }
}