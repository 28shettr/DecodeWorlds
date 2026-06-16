package org.firstinspires.ftc.teamcode.testOpModes.hardware;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;
@Disabled
@TeleOp(name = "Tilt Zero", group = "2-Calib")
public class TiltZero extends LinearOpMode {
    Servo leftTiltServo;
    Servo rightTiltServo;
    double leftCurrentPosition;
    double rightCurrentPosition;
    int controlMode = 0; // 0 = both, 1 = left only, 2 = right only

    public void runOpMode() throws InterruptedException {
        leftTiltServo = hardwareMap.get(Servo.class, "leftTiltServo");
        rightTiltServo = hardwareMap.get(Servo.class, "rightTiltServo");
        leftTiltServo.setDirection(Servo.Direction.REVERSE);
        rightTiltServo.setPosition(0.0);
        leftTiltServo.setPosition(0.0);

        waitForStart();

        while (opModeIsActive()) {
            leftCurrentPosition = leftTiltServo.getPosition();
            rightCurrentPosition = rightTiltServo.getPosition();

            // MODE SWITCHING: Square = both, Cross = left only, Circle = right only
            if (gp1GetSquarePress()) controlMode = 0;
            if (gp1GetCrossPress()) controlMode = 1;
            if (gp1GetCirclePress()) controlMode = 2;

            // DPAD DOWN: decrease position
            if (gp1GetDpad_downPress()) {
                if (controlMode == 0 || controlMode == 1) {
                    leftTiltServo.setPosition(leftCurrentPosition > 0 ? leftCurrentPosition - 0.01 : 0);
                }
                if (controlMode == 0 || controlMode == 2) {
                    rightTiltServo.setPosition(rightCurrentPosition > 0 ? rightCurrentPosition - 0.01 : 0);
                }
            }

            // DPAD UP: increase position
            if (gp1GetDpad_upPress()) {
                if (controlMode == 0 || controlMode == 1) {
                    leftTiltServo.setPosition(leftCurrentPosition < 1 ? leftCurrentPosition + 0.01 : 1);
                }
                if (controlMode == 0 || controlMode == 2) {
                    rightTiltServo.setPosition(rightCurrentPosition < 1 ? rightCurrentPosition + 0.01 : 1);
                }
            }

            String modeName;
            switch (controlMode) {
                case 1:  modeName = "LEFT ONLY";  break;
                case 2:  modeName = "RIGHT ONLY"; break;
                default: modeName = "BOTH";       break;
            }

            telemetry.addData("Mode (Square=Both, Cross=Left, Circle=Right)", modeName);
            telemetry.addData("Left Tilt Position", leftTiltServo.getPosition());
            telemetry.addData("Right Tilt Position", rightTiltServo.getPosition());
            telemetry.update();
        }
    }

    boolean gp1Dpad_upLast;
    public boolean gp1GetDpad_upPress() {
        boolean pressed = !gp1Dpad_upLast && gamepad1.dpad_up;
        gp1Dpad_upLast = gamepad1.dpad_up;
        return pressed;
    }

    boolean gp1Dpad_downLast;
    public boolean gp1GetDpad_downPress() {
        boolean pressed = !gp1Dpad_downLast && gamepad1.dpad_down;
        gp1Dpad_downLast = gamepad1.dpad_down;
        return pressed;
    }

    boolean gp1SquareLast;
    public boolean gp1GetSquarePress() {
        boolean pressed = !gp1SquareLast && gamepad1.square;
        gp1SquareLast = gamepad1.square;
        return pressed;
    }

    boolean gp1CrossLast;
    public boolean gp1GetCrossPress() {
        boolean pressed = !gp1CrossLast && gamepad1.cross;
        gp1CrossLast = gamepad1.cross;
        return pressed;
    }

    boolean gp1CircleLast;
    public boolean gp1GetCirclePress() {
        boolean pressed = !gp1CircleLast && gamepad1.circle;
        gp1CircleLast = gamepad1.circle;
        return pressed;
    }
}