package org.firstinspires.ftc.teamcode.subsystems;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.teamcode.util.SavedData;

import dev.nextftc.control.ControlSystem;
import dev.nextftc.control.KineticState;
import dev.nextftc.control.feedback.PIDCoefficients;
import dev.nextftc.control.feedforward.BasicFeedforwardParameters;
import dev.nextftc.core.commands.Command;
import dev.nextftc.core.commands.delays.Delay;
import dev.nextftc.core.commands.delays.WaitUntil;
import dev.nextftc.core.commands.groups.ParallelGroup;
import dev.nextftc.core.commands.groups.SequentialGroup;
import dev.nextftc.core.commands.utility.InstantCommand;
import dev.nextftc.core.commands.utility.LambdaCommand;
import dev.nextftc.core.subsystems.Subsystem;
import dev.nextftc.ftc.ActiveOpMode;
import dev.nextftc.hardware.impl.MotorEx;
import dev.nextftc.hardware.impl.ServoEx;
import dev.nextftc.hardware.positionable.SetPosition;

@Configurable
public class Spindexer implements Subsystem {

    public static final Spindexer INSTANCE = new Spindexer();

    private Spindexer() {
    }

    private final SpindexerSensors spindexerSensors = SpindexerSensors.INSTANCE;

    // Variable Position open ->
    private static final double CHAMBER_DELTA = (8192 / 3.0); //751.8 for motor encoder
    private static final double ENCODER_SCALE = 10.9;
    private static final double SPINDEXER_CALIBRATION_INCREMENT = 25 * ENCODER_SCALE;
    private static final double LEFT_TRIGGER_LAUNCH_POSITION = 0.53;
    private static final double LEFT_TRIGGER_RESET_POSITION = 0.02;
    private static final double RIGHT_TRIGGER_LAUNCH_POSITION = 0.46;
    private static final double RIGHT_TRIGGER_RESET_POSITION = 0.94;
    private static final double LAUNCHER_GATE_OPEN_POSITION = 1.0;
    private static final double LAUNCHER_GATE_CLOSE_POSITION = 0.49; //0.16
    private static final double CURRENT_THRESHOLD = 4.7;
    private static final double UNJAM_OFFSET = 25 * ENCODER_SCALE;
    private double priorGoalPosition = 0.0;
    private double currentPositionPreUnJam = 0.0;
    private double manualOffset = 0.0;
    private boolean isUnjamming = false;
    public boolean index = false;
    public boolean isManualMode = false;
    public boolean isMoving = false;
    public boolean isLaunching = false;
    private boolean isSorting = false;

    public void toggleIndex() {
        if (index) {
            index = false;
        } else {
            index = true;
        }
    }

    private ElapsedTime unjamTimer = new ElapsedTime();

    public enum CalibrationState {
        OFF,
        LOCKED,
        DONE,
        CALIBRATED
    }

    private CalibrationState calibrationState = CalibrationState.OFF;
    CalibrationState lastCalibrationState = null;


    // Hardware
    public final MotorEx spindexerMotor = new MotorEx("spindexerMotor").brakeMode();
    public ServoEx leftTriggerServo = new ServoEx("leftTriggerServo");
    public ServoEx rightTriggerServo = new ServoEx("rightTriggerServo");
    public ServoEx launcherGateServo = new ServoEx("launcherGateServo");

    //PID and Setting of Control System ->
    private static final double kP = 0.004 / ENCODER_SCALE;
    private static final double kI = 0;
    private static final double kD = 0.000085 / ENCODER_SCALE; //0.00024
    private static final double kV = 0;
    private static final double kA = 0;
    private static final double kS = 0.0001;
    public PIDCoefficients posPIDCoefficients
            = new PIDCoefficients(kP, kI, kD);
    public BasicFeedforwardParameters basicFFParameters =
            new BasicFeedforwardParameters(kV, kA, kS);
    public final ControlSystem spindexerControlSystem = ControlSystem.builder()
            .posPid(posPIDCoefficients)
            .basicFF(basicFFParameters)
            .build();

    public double getPosition() {
        return spindexerControlSystem.getLastMeasurement().getPosition();
    }

    public double getEncoderScale() {
        return ENCODER_SCALE;
    }

    public double getChamberDelta() {
        return CHAMBER_DELTA;
    }

    public double getToleranceValue() {
        return 18 * ENCODER_SCALE;
    }

    public boolean isOverCurrent(){
        return spindexerMotor.getMotor().isOverCurrent();
    }

    public void resetManualOffset() {
        manualOffset = 0.0;
    }

    public double currentPos = -9999;
    public double snappedPos = -9999;

    public Command checkForIsMoving() {
        return new WaitUntil(() -> !isMoving);
    }

    public void calcNewPos() {
        currentPos = spindexerControlSystem.getLastMeasurement().getPosition();
        snappedPos = ((Math.round((currentPos /*+ getToleranceValue() + 50*/) / CHAMBER_DELTA) + 1) * CHAMBER_DELTA) + manualOffset;
        spindexerControlSystem.setGoal(new KineticState(snappedPos, 0));
    }

    public void setPosition(double targetPosition) {
        spindexerControlSystem.setGoal(new KineticState(targetPosition));
    }

    // Poke Yoke Features



    private void triggerUnjam() {
        currentPositionPreUnJam = spindexerControlSystem.getLastMeasurement().getPosition();
        priorGoalPosition = spindexerControlSystem.getGoal().getPosition();

        isUnjamming = true;
        unjamTimer.reset();

        double unjamTarget = currentPositionPreUnJam - UNJAM_OFFSET;
        spindexerControlSystem.setGoal(new KineticState(unjamTarget));
    }

    private void handleUnjamSequence(double currentDraw) {
        boolean currentNormal = currentDraw <= CURRENT_THRESHOLD;

        if (currentNormal && unjamTimer.milliseconds() >= 500) {
            spindexerControlSystem.setGoal(new KineticState(priorGoalPosition));
            isUnjamming = false;
        }
    }

    public int currentTicks = 0;
    private static final int MOTOR_CURRENT_TICKS = 4;

    private int loopCount = 0;

    private void monitorAndUnJamSpindexer() {
        if (isLaunching) return;

        if (isUnjamming) {
            double currentDraw = spindexerMotor.getMotor().getCurrent(CurrentUnit.AMPS);
            handleUnjamSequence(currentDraw);
        } else if (currentTicks > 0) {
            // Already detected a spike, now check every loop for 4 in a row
            double currentDraw = spindexerMotor.getMotor().getCurrent(CurrentUnit.AMPS);
            if (currentDraw > CURRENT_THRESHOLD) {
                currentTicks++;
                if (currentTicks >= MOTOR_CURRENT_TICKS) {
                    triggerUnjam();
                    currentTicks = 0;
                }
            } else {
                currentTicks = 0;
            }
        } else if (loopCount++ % 5 == 0) {
            //  check  every 5th loop, for speeding up looptimes
            double currentDraw = spindexerMotor.getMotor().getCurrent(CurrentUnit.AMPS);
            if (currentDraw > CURRENT_THRESHOLD) {
                currentTicks = 1;
            }
        }
    }






    // How close to a chamber position we need to be before launching
    private static final double CHAMBER_SNAP_TOLERANCE = 15 * ENCODER_SCALE;

    public Command alignToNearestChamber() { //TODO: Why not used?
        return new LambdaCommand()
                .setStart(() -> {
                    double currentPos = spindexerControlSystem.getLastMeasurement().getPosition();
                    double nearestChamber = Math.round(currentPos / CHAMBER_DELTA) * CHAMBER_DELTA;
                    double error = Math.abs(currentPos - nearestChamber);

                    if (error > CHAMBER_SNAP_TOLERANCE) {
                        double backwardChamber = Math.floor(currentPos / CHAMBER_DELTA) * CHAMBER_DELTA;
                        isMoving = true;
                        spindexerControlSystem.setGoal(new KineticState(backwardChamber, 0));
                    }
                })
                .setIsDone(() -> spindexerControlSystem.isWithinTolerance(
                        new KineticState(getToleranceValue())))
                .setStop(interrupted -> isMoving = false)
                .requires(spindexerControlSystem);
    }

    //Spindexer Commands ->
    public Command nextChamber() {
        return new LambdaCommand()
                .setStart(() -> {
                    isMoving = true;
                    calcNewPos();
                })
                .setIsDone(() -> {
                            return spindexerControlSystem.isWithinTolerance(new KineticState(getToleranceValue())); // or isWithinTolerance(goal)
                        }
                )
                .setStop(interrupted -> {
                    isMoving = false;
                })
                .requires(spindexerControlSystem);
    }

    public Command spinSteps(int steps) {
        return new LambdaCommand()
                .setStart(() -> {
                    double pos = spindexerControlSystem
                            .getLastMeasurement()
                            .getPosition();

                    isMoving = true;
                    spindexerControlSystem.setGoal(new KineticState(pos + steps * CHAMBER_DELTA));

                })
                .setIsDone(() -> {
                    return spindexerControlSystem.isWithinTolerance(new KineticState(20)); // or isWithinTolerance(goal)
                })
                .setStop(interrupted -> {
                    isMoving = false;
                })
                .requires(spindexerControlSystem);
    }

    public Command spindexerUp() {
        return new LambdaCommand()
                .setStart(() -> {
                    double pos = spindexerControlSystem
                            .getLastMeasurement()
                            .getPosition();

                    isMoving = true;
                    manualOffset += SPINDEXER_CALIBRATION_INCREMENT;
                    spindexerControlSystem.setGoal(new KineticState(pos + SPINDEXER_CALIBRATION_INCREMENT));

                })
                .setIsDone(() -> spindexerControlSystem.isWithinTolerance(new KineticState(20)))
                .setStop(interrupted -> {
                    isMoving = false;
                });
    }

    public Command spindexerDown() {
        return new LambdaCommand()
                .setStart(() -> {
                    double pos = spindexerControlSystem
                            .getLastMeasurement()
                            .getPosition();

                    isMoving = true;
                    manualOffset -= SPINDEXER_CALIBRATION_INCREMENT;
                    spindexerControlSystem.setGoal(new KineticState(pos - SPINDEXER_CALIBRATION_INCREMENT));

                })
                .setIsDone(() -> spindexerControlSystem.isWithinTolerance(new KineticState(20)))
                .setStop(interrupted -> {
                    isMoving = false;
                });
    }

    //Trigger Commands
    public Command activateTrigger() {
        return new ParallelGroup(
                new SetPosition(leftTriggerServo, LEFT_TRIGGER_LAUNCH_POSITION),
                new SetPosition(rightTriggerServo, RIGHT_TRIGGER_LAUNCH_POSITION),
                launcherGateOpen(),
                new InstantCommand(() -> isLaunching = true)
        );
    }

    public Command resetTrigger() {
        return new InstantCommand(() -> {
            leftTriggerServo.setPosition(LEFT_TRIGGER_RESET_POSITION);
            rightTriggerServo.setPosition(RIGHT_TRIGGER_RESET_POSITION);
            launcherGateClose();
            isLaunching = false;
        });
    }

    public boolean isGateOpen = false;

    //Launcher Gate Commands
    public Command launcherGateOpen() {
        return new ParallelGroup(
                new SetPosition(launcherGateServo, LAUNCHER_GATE_OPEN_POSITION),
                new InstantCommand(() -> isGateOpen = true)
        );
    }

    public Command launcherGateOpenAuto() {
        return checkForIsMoving().then(IntakeSpindexerGroup.INSTANCE.triggerAndDelay());
    }

    public void launcherGateClose() { //TODO: Why no command to close?
        launcherGateServo.setPosition(LAUNCHER_GATE_CLOSE_POSITION);
        new InstantCommand(() -> isGateOpen = false);

    }

    //Launch Commands
    public Command loosenUp() {
        return new SequentialGroup(
                launcherGateOpen(),
                new Delay(0.8),
                new InstantCommand(this::launcherGateClose)
        );
    }

    public Command spindexerAutosort() {
        return new InstantCommand(() -> {
            if (SavedData.patternID < 21 || SavedData.patternID > 23) {
                isSorting = false;
                return;
            }
            int green_pos;
            SpindexerSensors.DetectedColor[] artifactColors = new SpindexerSensors.DetectedColor[]{
                    spindexerSensors.intakeColor, spindexerSensors.launcherColor, spindexerSensors.storageColor
            };

            int green_goal = 0;
            switch (SavedData.patternID) {
                case 21:
                    green_goal = 1;
                    break;
                case 22:
                    green_goal = 2;
                    break;
                case 23:
                    green_goal = 3;
                    break;
            }

            green_pos = green_goal;

            if (artifactColors[0] == SpindexerSensors.DetectedColor.GREEN) green_pos = 3;
            else if (artifactColors[1] == SpindexerSensors.DetectedColor.GREEN) green_pos = 2;
            else if (artifactColors[2] == SpindexerSensors.DetectedColor.GREEN) green_pos = 1;

            int steps = (green_pos - green_goal + 3) % 3;
            if (steps != 0) {
                spinSteps(steps).then(new InstantCommand(() -> isSorting = false)).schedule();
            } else {
                isSorting = false;
            }
        });
    }

    private void debugAutoIndex(boolean current, boolean backup) {
        ActiveOpMode.telemetry().addData("IDX/intakeMode", IntakeRoller.mode);
        ActiveOpMode.telemetry().addData("IDX/beamBreak", current);
        ActiveOpMode.telemetry().addData("IDX/intakeChamber", backup);
        ActiveOpMode.telemetry().addData("IDX/isMoving", isMoving);
        ActiveOpMode.telemetry().addData("IDX/isFull", spindexerSensors.isSpindexerFull());
        ActiveOpMode.telemetry().addData("IDX/goalPos", spindexerControlSystem.getGoal().getPosition());
        ActiveOpMode.telemetry().addData("IDX/measuredPos", spindexerControlSystem.getLastMeasurement().getPosition());
    }

    double initCurrentPos;
    boolean set = false;


    @Override
    public void initialize() {
        rightTriggerServo.setPosition(RIGHT_TRIGGER_RESET_POSITION);
        leftTriggerServo.setPosition(LEFT_TRIGGER_RESET_POSITION);
        launcherGateServo.setPosition(LAUNCHER_GATE_CLOSE_POSITION);

        spindexerMotor.getMotor().setCurrentAlert(CURRENT_THRESHOLD, CurrentUnit.AMPS);

        KineticState initialState = spindexerMotor.getState();
        double currentPos = -initialState.getPosition();
        double snappedPos = Math.round(currentPos / CHAMBER_DELTA + 1) * CHAMBER_DELTA;
        spindexerControlSystem.setGoal(new KineticState(snappedPos, 0));

    }

    @Override
    public void periodic() {

        KineticState measuredState = spindexerMotor.getState();
        measuredState = new KineticState(
                -measuredState.getPosition(),
                -measuredState.getVelocity()
        );

        if (ActiveOpMode.opModeIsActive()) {
            monitorAndUnJamSpindexer();
            if (index && spindexerSensors.isSpindexerFull() && !isSorting) {
                isSorting = true;
                spindexerAutosort().schedule();
            }
        }

        double rawPower = spindexerControlSystem.calculate(measuredState);
        spindexerMotor.setPower(rawPower);

    }
}