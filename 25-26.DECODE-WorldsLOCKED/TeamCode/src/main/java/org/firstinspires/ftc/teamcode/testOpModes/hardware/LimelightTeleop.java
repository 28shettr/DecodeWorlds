package org.firstinspires.ftc.teamcode.testOpModes.hardware;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.pedroPathing.Constants;
import org.firstinspires.ftc.teamcode.subsystems.Limelight;

import org.firstinspires.ftc.teamcode.util.SavedData;

import dev.nextftc.core.components.BindingsComponent;
import dev.nextftc.core.components.SubsystemComponent;
import dev.nextftc.extensions.pedro.PedroComponent;
import dev.nextftc.extensions.pedro.PedroDriverControlled;
import dev.nextftc.ftc.Gamepads;
import dev.nextftc.ftc.NextFTCOpMode;
import dev.nextftc.ftc.components.BulkReadComponent;
import dev.nextftc.hardware.driving.DriverControlledCommand;
@Disabled
@TeleOp(name = "Limelight teleop USE THIS ADVIK TO TEST", group = "1-Testing")
public class LimelightTeleop extends NextFTCOpMode {
    public LimelightTeleop() {
        addComponents(
                new SubsystemComponent(Limelight.INSTANCE),
                BulkReadComponent.INSTANCE,
                BindingsComponent.INSTANCE,
                new PedroComponent(Constants::createFollower)
        );
    }

    @Override
    public void onInit() {
        PedroComponent.follower().setStartingPose(SavedData.savedPose);
        PedroComponent.follower().update();
        Limelight.INSTANCE.startLimelight(50, 7);
    }


    @Override
    public void onStartButtonPressed() {
        DriverControlledCommand driverControlled = new PedroDriverControlled(
                Gamepads.gamepad1().leftStickY(),
                Gamepads.gamepad1().leftStickX(),
                Gamepads.gamepad1().rightStickX()
        );
        driverControlled.schedule();
//        Limelight.INSTANCE.getPatternID()

//        Gamepads.gamepad1().cross().whenBecomesTrue(() ->Limelight.INSTANCE.updateFollowerPose.schedule());
    }

    @Override
    public void onUpdate() {
        telemetry.addData("Pattern ID", SavedData.patternID);


        Limelight.INSTANCE.updateFollowerPoseFromLimelight();
        telemetry.addData("X", "%.2f", PedroComponent.follower().getPose().getX());
        telemetry.addData("Y", "%.2f", PedroComponent.follower().getPose().getY());
        telemetry.addData("Heading (deg)", "%.1f", Math.toDegrees(PedroComponent.follower().getPose().getHeading()));

        telemetry.update();
    }

}

