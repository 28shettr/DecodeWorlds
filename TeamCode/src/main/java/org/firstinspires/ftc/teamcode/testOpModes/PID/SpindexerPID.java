package org.firstinspires.ftc.teamcode.testOpModes.PID;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.pedroPathing.Constants;
import org.firstinspires.ftc.teamcode.subsystems.IntakeSpindexerGroup;
import org.firstinspires.ftc.teamcode.subsystems.Spindexer;

import dev.nextftc.core.commands.Command;
import dev.nextftc.core.components.BindingsComponent;
import dev.nextftc.core.components.SubsystemComponent;
import dev.nextftc.extensions.pedro.PedroComponent;
import dev.nextftc.ftc.Gamepads;
import dev.nextftc.ftc.NextFTCOpMode;
import dev.nextftc.ftc.components.BulkReadComponent;
import dev.nextftc.hardware.driving.MecanumDriverControlled;
import dev.nextftc.hardware.impl.MotorEx;
@Disabled
@Configurable
@TeleOp(name = "Spindexer PID", group = "Tuning")
public class SpindexerPID extends NextFTCOpMode {




    public static double kP = Spindexer.INSTANCE.posPIDCoefficients.kP;
    public static double kI = Spindexer.INSTANCE.posPIDCoefficients.kI;
    public static double kD = Spindexer.INSTANCE.posPIDCoefficients.kD;
    public static double kV = Spindexer.INSTANCE.basicFFParameters.kV;
    public static double kA = Spindexer.INSTANCE.basicFFParameters.kA;
    public static double kS = Spindexer.INSTANCE.basicFFParameters.kS;

    public static double targetPosition = 0;




    // Subsystems
    private Spindexer spindexer;

    private TelemetryManager telemetryM;

    // Drivetrain motors
    private final MotorEx frontLeftMotor = new MotorEx("frontLeft");
    private final MotorEx frontRightMotor = new MotorEx("frontRight").reversed();
    private final MotorEx backLeftMotor = new MotorEx("backLeft");
    private final MotorEx backRightMotor = new MotorEx("backRight").reversed();

    public SpindexerPID() {
        addComponents(
                new SubsystemComponent(Spindexer.INSTANCE, IntakeSpindexerGroup.INSTANCE),
                new PedroComponent(Constants::createFollower),
                BulkReadComponent.INSTANCE,
                BindingsComponent.INSTANCE
        );
    }

    @Override
    public void onInit() {

        spindexer = Spindexer.INSTANCE;
        telemetryM = PanelsTelemetry.INSTANCE.getTelemetry();


        telemetryM.addLine("Spindexer PID Ready");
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
                Gamepads.gamepad1().leftStickX().map(x -> -x),
                Gamepads.gamepad1().rightStickX().map(x -> -x)
        );


        spindexer.setPosition(targetPosition);


        double update = targetPosition = Spindexer.INSTANCE.spindexerControlSystem.getLastMeasurement().getPosition() + (8192 / 3.0);

        // Intake + spindexer bindings
//        Gamepads.gamepad1().rightBumper().toggleOnBecomesTrue()
//                .whenBecomesTrue(IntakeRoller.INSTANCE.spinIntake)
//                .whenTrue(new InstantCommand(() -> Spindexer.INSTANCE.rotateSpindexerIntake().schedule()))
//                .whenBecomesFalse(IntakeRoller.INSTANCE.stopIntake);

        Gamepads.gamepad1().cross().whenBecomesTrue(() -> Spindexer.INSTANCE.nextChamber().schedule());
        Gamepads.gamepad1().dpadUp().whenBecomesTrue(Spindexer.INSTANCE.spindexerUp());
        Gamepads.gamepad1().dpadDown().whenBecomesTrue(Spindexer.INSTANCE.spindexerDown());
        Gamepads.gamepad1().rightTrigger().atLeast(0.3).whenBecomesTrue(IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpin());
    }

    @Override
    public void onUpdate() {
//        spindexer.setPosition(targetPosition).schedule();


        // Update spindexer positon
        telemetryM.addData("Spindexer Position", Spindexer.INSTANCE.spindexerControlSystem.getLastMeasurement().getPosition());
        telemetryM.addData("Target Position", targetPosition);

        // Update PID / FF constants
        spindexer.posPIDCoefficients.kP = kP/Spindexer.INSTANCE.getEncoderScale();
        spindexer.posPIDCoefficients.kI = kI;
        spindexer.posPIDCoefficients.kD = kD/Spindexer.INSTANCE.getEncoderScale();

        spindexer.basicFFParameters.kV = kV;
        spindexer.basicFFParameters.kS = kS;
        spindexer.basicFFParameters.kA = kA;

        // Telemetry


        telemetryM.debug("kP", kP);
        telemetryM.debug("kI", kI);
        telemetryM.debug("kD", kD);
        telemetryM.debug("kV", kV);
        telemetryM.debug("kS", kS);
        telemetryM.debug("kA", kA);


        telemetryM.update(telemetry);
    }
}