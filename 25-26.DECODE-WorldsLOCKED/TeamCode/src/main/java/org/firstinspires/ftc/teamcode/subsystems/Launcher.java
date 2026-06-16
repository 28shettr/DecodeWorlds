package org.firstinspires.ftc.teamcode.subsystems;

import com.bylazar.configurables.annotations.Configurable;

import org.firstinspires.ftc.teamcode.util.LauncherBangBang;

import dev.nextftc.control.ControlSystem;
import dev.nextftc.control.KineticState;
import dev.nextftc.control.feedback.BangBangElement;
import dev.nextftc.control.feedback.BangBangParameters;
import dev.nextftc.control.feedback.FeedbackType;
import dev.nextftc.control.feedback.PIDCoefficients;
import dev.nextftc.control.feedforward.BasicFeedforwardParameters;
import dev.nextftc.core.commands.Command;
import dev.nextftc.core.commands.groups.ParallelGroup;
import dev.nextftc.core.commands.utility.InstantCommand;
import dev.nextftc.core.subsystems.Subsystem;
import dev.nextftc.ftc.ActiveOpMode;
import dev.nextftc.hardware.controllable.MotorGroup;
import dev.nextftc.hardware.controllable.RunToVelocity;
import dev.nextftc.hardware.impl.MotorEx;

@Configurable
public class Launcher implements Subsystem {

    public static final Launcher INSTANCE = new Launcher();

    private Launcher() {}

    public MotorEx leftLauncher = new MotorEx("leftLauncher");
    public MotorEx rightLauncher = new MotorEx("rightLauncher").reversed();
    public MotorGroup launcherMotors = new MotorGroup(leftLauncher, rightLauncher);

    public enum LauncherState {
        IDLE,
        SPINUP,
        READY,
        EMERGENCY
    }

    public static LauncherState launcherState = LauncherState.IDLE;
    public LauncherState lastLauncherState = LauncherState.IDLE;

    public void setLauncherStateIdle() {
        launcherState = LauncherState.IDLE;
        LauncherGroup.autoStart = false;
    }

    // PID + FF
    public PIDCoefficients velPIDCoefficients = new PIDCoefficients(0.0009, 0, 0);
    public BasicFeedforwardParameters basicFFParameters = new BasicFeedforwardParameters(0.000423, 0, 0.067);

    // Bang Bang
    LauncherBangBang launcherBang = new LauncherBangBang(
            FeedbackType.VELOCITY,
            -1.0,    // negative because your motor needs negative power
            10     // hysteresis
    );


    private final ControlSystem launcherBangBangSystem = ControlSystem.builder()
            .feedback(launcherBang)
            .basicFF(basicFFParameters)
            .build();
    private final ControlSystem launcherControlSystem = ControlSystem.builder()
            .velPid(velPIDCoefficients)
            .basicFF(basicFFParameters)
            .build();

    public Command setVelocity(double targetVelocity) {
        return new ParallelGroup(
                new RunToVelocity(launcherControlSystem, -targetVelocity),
                new RunToVelocity(launcherBangBangSystem, targetVelocity)
        )
                .requires(this)
                .and(new InstantCommand(() -> launcherState = LauncherState.SPINUP));
    }

    public void setGoalForLauncher(double veloGoal) {
        launcherControlSystem.setGoal(new KineticState(0, -veloGoal));
        launcherBangBangSystem.setGoal(new KineticState(0, -veloGoal));
        launcherState = LauncherState.SPINUP;
    }

    public void setVeloBasedGoal(double ballVelocity) {
        double flywheelVelocity = linearVeloToTPS(ballVelocity);
        setGoalForLauncher(flywheelVelocity);
    }

    private double linearVeloToTPS(double linearVelo) {
        return 1051.88252 * Math.pow(1.0027, linearVelo);
    }

    public static double TPSToLinearVelo(double tps) {
        return Math.log(tps / 1051.88252) / Math.log(1.0027);
    }

    public double getVelocity() {
        return launcherMotors.getVelocity();
    }

    public void emergencyStopLauncher() {
        launcherControlSystem.setGoal(new KineticState(0, 0));
        launcherBangBangSystem.setGoal(new KineticState(0, 0));
        launcherState = LauncherState.EMERGENCY;
    }

    @Override
    public void initialize() {
        launcherMotors.setPower(0);
    }

    private double VELOCITY_THRESHOLD = 45;
    public double measuredV = 0;
    private boolean wasBangBang = false;

    @Override
    public void periodic() {
        if (ActiveOpMode.opModeIsActive()) {
            if (launcherState == LauncherState.IDLE) {
                launcherControlSystem.setGoal(new KineticState(0, -1000));
                launcherBangBangSystem.setGoal(new KineticState(0, -1000));
            }

            if (launcherState == LauncherState.EMERGENCY) {
                launcherMotors.setPower(0);
                if (!Turret.PINPOINT_LOST) RGBLight.INSTANCE.setRed1();
                return;
            }

            KineticState measured = launcherMotors.getState();
            measuredV = measured.getVelocity();
            double leftV = leftLauncher.getMotor().getVelocity();
            double rightV = rightLauncher.getMotor().getVelocity();
            double goalV = launcherControlSystem.getGoal().getVelocity();
            double tol = 40;



            // Hybrid: PID when close, Bang Bang when far
            if (Math.abs(Math.abs(measuredV) - Math.abs(goalV)) <= VELOCITY_THRESHOLD) {
                if (wasBangBang) {
                    launcherControlSystem.reset();
                    wasBangBang = false;
                }
                launcherMotors.setPower(launcherControlSystem.calculate(measured));
                ActiveOpMode.telemetry().addLine("i love");
            }
            else {
                wasBangBang = true;
                launcherMotors.setPower(launcherBangBangSystem.calculate(measured));
                ActiveOpMode.telemetry().addLine("i hate");
            }




//            launcherMotors.setPower(-1);

                // State tracking
                if (launcherState != LauncherState.IDLE && launcherState != LauncherState.EMERGENCY) {
                    launcherState = (Math.abs(measuredV - goalV) <= tol)
                            ? LauncherState.READY
                            : LauncherState.SPINUP;
                }

                // LED indicators
                if (!Turret.PINPOINT_LOST) {
                    if (rightV == 0 || leftV == 0) {
                        RGBLight.INSTANCE.setRed1();
                    } else if (launcherState == LauncherState.IDLE) {
                        RGBLight.INSTANCE.setWhite1();
                    } else if (launcherState == LauncherState.READY) {
                        RGBLight.INSTANCE.setViolet();
                    } else if (launcherState == LauncherState.SPINUP) {
                        RGBLight.INSTANCE.setAzure();
                    }
                }
            }
        }
    }