package org.firstinspires.ftc.teamcode.testOpModes.hardware;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;
@Disabled
@TeleOp(name = "Turret Zerp", group = "2-Calib")
public class TurretZero extends LinearOpMode{
    Servo masterServo;
    Servo masterServo1;
    String masterServoName;
    String masterServoName1;
    String masterServoCalibPosition;
    String masterServoCalibPosition1;
    double servoStartPosition;
    double servoStartPosition1;
    double servoCurrentPosition;
    double servoCurrentPosition1;




    public void selectServo(){
        telemetry.setAutoClear(true);

        masterServo = hardwareMap.get(Servo.class, "rightTurretServo");
        masterServo1 = hardwareMap.get(Servo.class, "leftTurretServo");
    }

    public void runOpMode() throws InterruptedException {
        selectServo();
        masterServo.setPosition(servoCurrentPosition);
        masterServo1.setPosition(servoCurrentPosition1);
        telemetry.addData("Selected Servo ", masterServoName);
        telemetry.addData("Calib position ", masterServoCalibPosition);
        telemetry.addData("ServoStartPosition", servoStartPosition);
        telemetry.addData("Servo Current Position: ", masterServo.getPosition());
        telemetry.addData("Selected Port  ", masterServo.getPortNumber());

        telemetry.addData("Selected Servo1 ", masterServoName1);
        telemetry.addData("Calib position 1", masterServoCalibPosition1);
        telemetry.addData("ServoStartPosition1", servoStartPosition1);
        telemetry.addData("Servo Current Position1: ", masterServo1.getPosition());
        telemetry.addData("Selected Port  1", masterServo1.getPortNumber());
        telemetry.update();


        waitForStart();
        while (opModeIsActive()) {
            servoCurrentPosition = masterServo.getPosition();
            servoCurrentPosition1 = masterServo1.getPosition();
            if(gp1GetDpad_downPress()){
                if(servoCurrentPosition > 0 && servoCurrentPosition1 > 0){ //0
                    masterServo.setPosition(servoCurrentPosition - 0.01);
                    masterServo1.setPosition(servoCurrentPosition1 - 0.01);
                }  else {
                    masterServo.setPosition(0);
                    masterServo1.setPosition(0);
                }
            }
            if(gp1GetDpad_upPress()){
                if(servoCurrentPosition < 1 && servoCurrentPosition1 < 1){
                    masterServo.setPosition(servoCurrentPosition + 0.01);
                    masterServo1.setPosition(servoCurrentPosition1 + 0.01);
                }  else {
                    masterServo.setPosition(1);
                    masterServo1.setPosition(1);
                }
            }
            telemetry.addData("Selected Servo is :", masterServoName);
            telemetry.addData("Zero location is :", masterServoCalibPosition);
            telemetry.addData("Servo Current Position: ", masterServo.getPosition());
            telemetry.addData("Servo Current Position bo: ", masterServo1.getPosition());

            telemetry.update();
        }
    }

    boolean gp1Dpad_upLast;
    public boolean gp1GetDpad_upPress() {
        boolean isPressedDpad_up;
        isPressedDpad_up = false;
        if (!gp1Dpad_upLast && gamepad1.dpad_up) {
            isPressedDpad_up = true;
        }
        gp1Dpad_upLast = gamepad1.dpad_up;
        return isPressedDpad_up;
    }

    boolean gp1Dpad_downLast;

    public boolean gp1GetDpad_downPress() {
        boolean isPressedDpad_down;
        isPressedDpad_down = false;
        if (!gp1Dpad_downLast && gamepad1.dpad_down) {
            isPressedDpad_down = true;
        }
        gp1Dpad_downLast = gamepad1.dpad_down;
        return isPressedDpad_down;
    }
}