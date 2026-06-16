package org.firstinspires.ftc.teamcode.testOpModes;

import com.bylazar.gamepad.GamepadManager;
import com.bylazar.gamepad.PanelsGamepad;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Gamepad;
@Disabled
@TeleOp(name = "Test Gamepad")
public class TestGamepad extends OpMode {

    private final GamepadManager g1Manager = PanelsGamepad.INSTANCE.getFirstManager();
    private final GamepadManager g2Manager = PanelsGamepad.INSTANCE.getSecondManager();
    private TelemetryManager telemetryM;

    @Override
    public void init() {
        telemetryM = PanelsTelemetry.INSTANCE.getTelemetry();
    }

    @Override
    public void loop() {
        Gamepad g1 = g1Manager.asCombinedFTCGamepad(gamepad1);
        Gamepad g2 = g2Manager.asCombinedFTCGamepad(gamepad2);

        telemetryM.debug("==== Buttons ====");
        telemetryM.debug("A: " + g1.a);
        telemetryM.debug("B: " + g1.b);
        telemetryM.debug("X: " + g1.x);
        telemetryM.debug("Y: " + g1.y);
        telemetryM.debug("DPad Up: " + g1.dpad_up);
        telemetryM.debug("DPad Down: " + g1.dpad_down);
        telemetryM.debug("DPad Left: " + g1.dpad_left);
        telemetryM.debug("DPad Right: " + g1.dpad_right);
        telemetryM.debug("Left Bumper: " + g1.left_bumper);
        telemetryM.debug("Right Bumper: " + g1.right_bumper);
        telemetryM.debug("Left Trigger: " + g1.left_trigger);
        telemetryM.debug("Right Trigger: " + g1.right_trigger);
        telemetryM.debug("Start / Options: " + g1.options);
        telemetryM.debug("Back / Share: " + g1.back);
        telemetryM.debug("Guide / PS: " + g1.guide);
        telemetryM.debug("Touchpad: " + g1.touchpad);
        telemetryM.debug("Left Stick Button: " + g1.left_stick_button);
        telemetryM.debug("Right Stick Button: " + g1.right_stick_button);

        telemetryM.debug("==== Sticks ====");
        telemetryM.debug("Left Stick X: " + g1.left_stick_x);
        telemetryM.debug("Left Stick Y: " + g1.left_stick_y);
        telemetryM.debug("Right Stick X: " + g1.right_stick_x);
        telemetryM.debug("Right Stick Y: " + g1.right_stick_y);

        telemetryM.update(telemetry);
    }
}