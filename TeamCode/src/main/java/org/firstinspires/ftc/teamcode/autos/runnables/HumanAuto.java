package org.firstinspires.ftc.teamcode.autos.runnables;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;

import org.firstinspires.ftc.teamcode.autos.paths.AutoCommands;
import org.firstinspires.ftc.teamcode.autos.paths.PathsAndPoses;
import org.firstinspires.ftc.teamcode.autos.paths.Routines;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;
import org.firstinspires.ftc.teamcode.subsystems.*;
import org.firstinspires.ftc.teamcode.util.RobotSubsystems;
import org.firstinspires.ftc.teamcode.util.SavedData;

import dev.nextftc.core.components.BindingsComponent;
import dev.nextftc.core.components.SubsystemComponent;
import dev.nextftc.extensions.pedro.PedroComponent;
import dev.nextftc.ftc.NextFTCOpMode;
import dev.nextftc.ftc.components.BulkReadComponent;

@Autonomous(name = "Far Normal Auto")
@Disabled
public class HumanAuto extends NextFTCOpMode {

    private Routines routines;
    private AutoCommands autoCommands;
    private PathsAndPoses paths;

    enum MenuState {
        ALLIANCE,
        BALLS,
        READY
    }

    private MenuState state = MenuState.ALLIANCE;

    private boolean isBlue = true;
    private int balls = 6;

    public HumanAuto() {

        addComponents(
                RobotSubsystems.all(),
                BulkReadComponent.INSTANCE,
                BindingsComponent.INSTANCE,
                new PedroComponent(Constants::createFollower)
        );
    }

    @Override
    public void onInit() {
        autoCommands = new AutoCommands();
        Turret.INSTANCE.disableAutoAim();
    }

    @Override
    public void onWaitForStart() {

        telemetry.clear();

        switch (state) {

            case ALLIANCE:

                telemetry.addLine("Select Alliance");
                telemetry.addLine("Blue = X");
                telemetry.addLine("Red = O");

                if (gamepad1.crossWasPressed()) {
                    isBlue = true;
                    SavedData.alliance = SavedData.Alliance.BLUE;
                    state = MenuState.BALLS;
                }

                if (gamepad1.circleWasPressed()) {
                    isBlue = false;
                    SavedData.alliance = SavedData.Alliance.RED;
                    state = MenuState.BALLS;
                }

                break;

            case BALLS:

                telemetry.addLine("Select Human Player Auto");
                telemetry.addLine("6 Ball = X");
                telemetry.addLine("9 Ball = O");

                if (gamepad1.crossWasPressed()) {
                    balls = 6;
                    state = MenuState.READY;
                }

                if (gamepad1.circleWasPressed()) {
                    balls = 9;
                    state = MenuState.READY;
                }

                break;

            case READY:

                telemetry.addLine("READY TO START");
                telemetry.addData("Alliance", isBlue ? "Blue" : "Red");
                telemetry.addData("Balls", balls);
                telemetry.addLine("Press START");

                break;
        }

        telemetry.update();
    }

    @Override
    public void onStartButtonPressed() {

        paths = new PathsAndPoses(SavedData.alliance);
        routines = new Routines(paths, autoCommands);

        PedroComponent.follower().setStartingPose(paths.pose(paths.farStart));

        if (isBlue) {

            SavedData.alliance = SavedData.Alliance.BLUE;

            if (balls == 6) {
                Turret.INSTANCE.setTurretAngle(-12);
                routines.Far6Human().schedule();
            }
            else if (balls == 9) {
                Turret.INSTANCE.setTurretAngle(-12);
                routines.Far9Human().schedule();
            }

        } else {

            SavedData.alliance = SavedData.Alliance.RED;

            if (balls == 6) {
                Turret.INSTANCE.setTurretAngle(12);
                routines.Far6Human().schedule();
            }
            else if (balls == 9) {
                Turret.INSTANCE.setTurretAngle(12);
                routines.Far9Human().schedule();
            }

        }
    }

    @Override
    public void onUpdate() {
        SavedData.savedPose = PedroComponent.follower().getPose();

        telemetry.addLine("zdsfsdg");
        telemetry.addData("launcher speed", Launcher.INSTANCE.getVelocity());
        telemetry.addData("Pattern ID", SavedData.patternID);
        telemetry.update();
    }

    @Override
    public void onStop() {}
}