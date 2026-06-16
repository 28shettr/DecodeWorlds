package org.firstinspires.ftc.teamcode.testOpModes.hardware;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;
@Disabled
@TeleOp(name = "ServoCalibTestTeleOp", group = "2-Calib")
public class ServoCalibration extends LinearOpMode{
    Servo masterServo;
    String masterServoName;
    String masterServoCalibPosition;
    double servoStartPosition;
    double servoCurrentPosition;




    public void selectServo(){
        telemetry.setAutoClear(true);
        while(!isStopRequested()){
            telemetry.addLine("Select Servo to caliberate from list");
            telemetry.addData("---------------------------------------","");
            telemetry.addData("    rightTurretServo   ", "(X/Square)");
            telemetry.addData("    leftTurretServo   ", "(Dpad Up)");

            telemetry.addData("    leftTriggerServo ", "(Y/Triangle)");
            telemetry.addData("    rightTriggerServo   ", " (B/Cross)");

            telemetry.addData("    launcherHoodServo ", "(A/Circle)");

            telemetry.addData("    launcherGateServo ", "(Right Bumper)");
            telemetry.addData("    intakeGateServo ", "(Left Bumper)");

            telemetry.addData("    leftTiltServo   ", "(Dpad left)");
            telemetry.addData("    rightTiltServo ", "(Dpad right)");

            telemetry.addData("    intakeLiftServo ", "(Dpad down)");


            telemetry.addData("Turret Group", "(Left Bumper");

            if(gamepad1.x){
                masterServoName = "rightTurretServo";
//                masterServoCalibPosition = "Zero is Intake Arm Vertically downward";
                servoStartPosition = 0;
                break;
                //Port 2
            }
            if(gamepad1.dpad_up){
                masterServoName = "leftTurretServo";
//                masterServoCalibPosition = "Zero is Intake Arm Vertically downward";
                servoStartPosition = 0;
                break;
                //Port 2
            }
            if(gamepad1.y){
                masterServoName = "leftTriggerServo";
//                masterServoCalibPosition ="Pickup / Vertically facing down is 1.0";
                servoStartPosition = 0;
                break;
                //Port 3
            }
            if(gamepad1.a){
                masterServoName = "rightTriggerServo";
//                masterServoCalibPosition = "Max_Extended Right at 0.0";
                servoStartPosition = 0.0;
                break;
                //Port 4
            }
            if(gamepad1.b){
                masterServoName = "launcherHoodServo";
//                masterServoCalibPosition = "Max_Extended Left at 1.0";
                servoStartPosition = 0;
                break;
                //Port 5
            }
            if(gamepad1.right_bumper){
                masterServoName = "launcherGateServo";
//                masterServoCalibPosition = "Facing Center is 0.505";
                servoStartPosition = 1;
                break;
            }
            if(gamepad1.left_bumper){
                masterServoName = "intakeGateServo";
//                masterServoCalibPosition = "Facing Center is 0.505";
                servoStartPosition = 0;
                break;
            }
            if(gamepad1.dpad_right){
                masterServoName = "rightTiltServo";
                servoStartPosition = 1.0;
                break;
                //Port 1
            }

            if(gamepad1.dpad_left){
                masterServoName = "leftTiltServo";
                servoStartPosition = 0;
                break;
            }

            if(gamepad1.dpad_down){
                masterServoName = "intakeLiftServo";
                servoStartPosition = 0;
                break;
            }

//


            telemetry.update();
        }
        masterServo = hardwareMap.get(Servo.class, masterServoName);
    }

    public void runOpMode() throws InterruptedException {
        selectServo();
        masterServo.setPosition(servoCurrentPosition);
        telemetry.addData("Selected Servo ", masterServoName);
        telemetry.addData("Calib position ", masterServoCalibPosition);
        telemetry.addData("ServoStartPosition", servoStartPosition);
        telemetry.addData("Servo Current Position: ", masterServo.getPosition());
        telemetry.addData("Selected Port  ", masterServo.getPortNumber());
        telemetry.update();


        waitForStart();
        while (opModeIsActive()) {
            servoCurrentPosition = masterServo.getPosition();
            if(gp1GetDpad_downPress()){
                if(servoCurrentPosition > 0){
                    masterServo.setPosition(servoCurrentPosition - 0.01);
                } else {
                    masterServo.setPosition(0);
                }
            }
            if(gp1GetDpad_upPress()){
                if(servoCurrentPosition < 1){
                    masterServo.setPosition(servoCurrentPosition + 0.01);
                } else {
                    masterServo.setPosition(1);
                }
            }
            if(gp1GetDpad_rightPress()){
                masterServo.setPosition(Math.min(servoCurrentPosition + 0.05, 1));
            }
            if(gp1GetDpad_leftPress()){
                masterServo.setPosition(Math.max(servoCurrentPosition - 0.05, 0));
            }
            telemetry.addData("Selected Servo is :", masterServoName);
            telemetry.addData("Zero location is :", masterServoCalibPosition);
            telemetry.addData("Servo Current Position: ", masterServo.getPosition());
            telemetry.update();
        }
    }

    boolean gp1Dpad_rightLast;
    public boolean gp1GetDpad_rightPress() {
        boolean isPressed = false;
        if (!gp1Dpad_rightLast && gamepad1.dpad_right) {
            isPressed = true;
        }
        gp1Dpad_rightLast = gamepad1.dpad_right;
        return isPressed;
    }

    boolean gp1Dpad_leftLast;
    public boolean gp1GetDpad_leftPress() {
        boolean isPressed = false;
        if (!gp1Dpad_leftLast && gamepad1.dpad_left) {
            isPressed = true;
        }
        gp1Dpad_leftLast = gamepad1.dpad_left;
        return isPressed;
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