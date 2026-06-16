package org.firstinspires.ftc.teamcode.testOpModes.hardware;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.pedroPathing.Constants;
import org.firstinspires.ftc.teamcode.subsystems.Limelight;
import org.firstinspires.ftc.teamcode.subsystems.Turret;
import org.firstinspires.ftc.teamcode.teleop.BaseCompTeleOp;
import org.firstinspires.ftc.teamcode.util.ControllerCurves;

import dev.nextftc.core.commands.utility.InstantCommand;
import dev.nextftc.core.components.BindingsComponent;
import dev.nextftc.core.components.SubsystemComponent;
import dev.nextftc.extensions.pedro.PedroComponent;
import dev.nextftc.extensions.pedro.PedroDriverControlled;
import dev.nextftc.ftc.Gamepads;
import dev.nextftc.ftc.NextFTCOpMode;
import dev.nextftc.ftc.components.BulkReadComponent;
import dev.nextftc.hardware.driving.DriverControlledCommand;

@TeleOp(name = "Turret test")
public class TurretTest extends NextFTCOpMode {

    public TurretTest() {
        addComponents(
                new SubsystemComponent(Turret.INSTANCE),
                BulkReadComponent.INSTANCE,
                BindingsComponent.INSTANCE,
                new PedroComponent(Constants::createFollower)
        );
    }

    @Override
    public void onInit() {
        Turret.AUTO_AIM = false;
    }

    @Override
    public void onStartButtonPressed() {

        Gamepads.gamepad1().dpadUp().whenBecomesTrue(new InstantCommand(() -> Turret.INSTANCE.setTurretAngle(90)));
        Gamepads.gamepad1().dpadDown().whenBecomesTrue(new InstantCommand(() -> Turret.INSTANCE.setTurretAngle(-90)));
        Gamepads.gamepad1().cross().whenBecomesTrue(new InstantCommand(() -> Turret.INSTANCE.setTurretAngle(0)));
    }
    @Override
    public void onUpdate() {
        telemetry.addData("pos", Turret.INSTANCE.getLeftTurretServo());
        telemetry.update();
    }
}
