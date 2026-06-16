package org.firstinspires.ftc.teamcode.subsystems;


import com.qualcomm.robotcore.hardware.Servo;

import dev.nextftc.core.commands.Command;
import dev.nextftc.core.commands.utility.InstantCommand;
import dev.nextftc.core.components.Component;
import dev.nextftc.core.subsystems.Subsystem;
import dev.nextftc.hardware.impl.ServoEx;
import dev.nextftc.hardware.positionable.SetPositions;

public class Tilt implements Subsystem {

    public static final Tilt INSTANCE = new Tilt();


    public ServoEx leftTilt = new ServoEx("leftTiltServo");

    public ServoEx rightTilt = new ServoEx("rightTiltServo");

    private final double LEFT_TILT_ACTIVE_POS = 0.7;
    private final double LEFT_TILT_DEACTIVE_POS = 0.0;
    private final double RIGHT_TILT_ACTIVE_POS = 0.7;
    private final double RIGHT_TILT_DEACTIVE_POS = 0.0;

    public boolean tilted = false;

    
    private Tilt() { }
    public Command activateTilt() {
        new InstantCommand(() -> tilted = true);
        return new SetPositions(leftTilt.to(LEFT_TILT_ACTIVE_POS), rightTilt.to(RIGHT_TILT_ACTIVE_POS));
    }

    public Command deactivateTilt() {
        new InstantCommand(() -> tilted = false);
        return new SetPositions(leftTilt.to(LEFT_TILT_DEACTIVE_POS), rightTilt.to(RIGHT_TILT_DEACTIVE_POS));
        
    }


    @Override
    public void initialize() {
        leftTilt.getServo().setDirection(Servo.Direction.REVERSE);
        rightTilt.setPosition(RIGHT_TILT_DEACTIVE_POS);
        leftTilt.setPosition(LEFT_TILT_DEACTIVE_POS);
    }



}

