package org.firstinspires.ftc.teamcode.subsystems;

//import com.bylazar.configurables.annotations.Configurable;

import com.bylazar.configurables.annotations.Configurable;

import dev.nextftc.core.commands.Command;
import dev.nextftc.core.commands.utility.InstantCommand;
import dev.nextftc.core.subsystems.Subsystem;
import dev.nextftc.hardware.impl.ServoEx;
import dev.nextftc.hardware.positionable.SetPosition;
@Configurable
public class LauncherHood implements Subsystem {

    public static final LauncherHood INSTANCE = new LauncherHood();
    private LauncherHood(){}
    public final ServoEx launcherHoodServo = new ServoEx("launcherHoodServo");

    private final double LAUNCHER_HOOD_START_POS = 0.13;
    private final double LAUNCHER_HOOD_INCREMENT = 0.01;

    public static final double MAX_HOOD_ANGLE = 0;
    public static final double MIN_HOOD_ANGLE = 0;
    //Max servo position for down for launcher hood is 0.23, to be used for zeroing servo
    public static final double MAX_SERVO_POSITION = 0.23;
    public static final double MIN_SERVO_POSITION = 0.0;



    public Command setAngle(double servoPos) {
        return new SetPosition(launcherHoodServo, servoPos).requires(this);
    }
    public void setHoodAngle(double hoodAngle){
        double slope = (MAX_HOOD_ANGLE - MIN_HOOD_ANGLE) / (MAX_SERVO_POSITION - MIN_SERVO_POSITION);
        double servoPos = slope * (hoodAngle - MIN_HOOD_ANGLE) + MIN_SERVO_POSITION;
        setHoodPos(servoPos);
    }
    public static double servoToAngle(double hoodPos) {
        return (hoodPos - MIN_SERVO_POSITION) / (MAX_SERVO_POSITION - MIN_SERVO_POSITION)
                * (MAX_HOOD_ANGLE - MIN_HOOD_ANGLE) + MIN_HOOD_ANGLE;
    }

    public void setHoodPos(double servoPos){
        launcherHoodServo.setPosition(Turret.clamp(servoPos, MIN_SERVO_POSITION, MAX_SERVO_POSITION));
    }
    public double getPosition() {
        return launcherHoodServo.getPosition();
    }

    @Override
    public void initialize() {
        launcherHoodServo.setPosition(LAUNCHER_HOOD_START_POS);
    }

}