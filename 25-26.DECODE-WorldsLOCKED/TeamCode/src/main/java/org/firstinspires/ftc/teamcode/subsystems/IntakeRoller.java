package org.firstinspires.ftc.teamcode.subsystems;

import dev.nextftc.core.subsystems.Subsystem;
import dev.nextftc.ftc.ActiveOpMode;
import dev.nextftc.hardware.impl.CRServoEx;
import dev.nextftc.hardware.impl.MotorEx;
import dev.nextftc.hardware.impl.ServoEx;

public class IntakeRoller implements Subsystem {
    public static final IntakeRoller INSTANCE = new IntakeRoller();
    private IntakeRoller() {}
    public final MotorEx intakeMotor = new MotorEx( "intakeMotor").reversed();
    public final CRServoEx intakeRollerServo = new CRServoEx("intakeRollerServo");
    public final ServoEx intakeLift = new ServoEx("intakeLiftServo");

    // Cache threshold: only write if power differs by more than this amount
    private static final double POWER_CACHE_THRESHOLD = 0.01;
    private double lastPower = Double.NaN;
    public enum intakeMode{ OFF, FORWARD, REVERSE}
    public static intakeMode mode = intakeMode.OFF;
    private final double FORWARD_POWER = 1;
    private final double REVERSE_POWER = -0.5;
    private final double OFF_POWER = 0;
    private final double LIFT_POS = 0.19;
    private final double INTAKE_POS = 0.38;

    public void powerUp() {
            double pow = intakeMotor.getPower();
            intakeMotor.setPower(pow + 0.05);
        }
    public void powerDown() {
            double pow = intakeMotor.getPower();
            intakeMotor.setPower(pow - 0.05);
    }
    private void intakeServoIntake() {
        intakeLift.setPosition(INTAKE_POS);
    }
    private void intakeServoLift() {
       intakeLift.setPosition(LIFT_POS);
    }
    private void intakeLiftSwitch(){
        switch (mode){
            case OFF:
            case REVERSE:
                intakeServoLift();
                break;
            case FORWARD:
                intakeServoIntake();
                break;
        }
    }
    private void setCachedPower(double power) {
        if (Double.isNaN(lastPower) || Math.abs(power - lastPower) > POWER_CACHE_THRESHOLD) {
            intakeMotor.setPower(power);
            lastPower = power;
        }
    }
    public boolean notOff(){
        return mode != intakeMode.OFF;
    }
    public static void setRev(){
        mode = intakeMode.REVERSE;
    }
    public static void setFor(){mode = intakeMode.FORWARD;}
    public static void setOff(){mode = intakeMode.OFF;}
    public void cycle() {
        if (mode == intakeMode.REVERSE) setFor();
        else if (mode == intakeMode.FORWARD) setRev();
        else setFor();
    }

    @Override
    public void initialize() {
        lastPower = Double.NaN;
        mode = intakeMode.OFF;
        intakeLift.setPosition(LIFT_POS);
        intakeRollerServo.setPower(0);
    }

    @Override
    public void periodic(){
            switch (mode) {
                case OFF:
                    setCachedPower(OFF_POWER);
                    break;
                case FORWARD:
                    setCachedPower(FORWARD_POWER);
                    break;
                case REVERSE:
                    setCachedPower(REVERSE_POWER);
                    break;
        }
        intakeLiftSwitch();
        if (ActiveOpMode.opModeIsActive()) intakeRollerServo.setPower(1);

    }
}