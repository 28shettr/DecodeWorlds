package org.firstinspires.ftc.teamcode.autos.runnables;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;

import org.firstinspires.ftc.teamcode.autos.paths.AutoCommands;
import org.firstinspires.ftc.teamcode.autos.paths.PathsAndPoses;
import org.firstinspires.ftc.teamcode.autos.paths.Routines;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;
import org.firstinspires.ftc.teamcode.subsystems.IntakeRoller;
import org.firstinspires.ftc.teamcode.subsystems.Launcher;
import org.firstinspires.ftc.teamcode.subsystems.LauncherGroup;
import org.firstinspires.ftc.teamcode.subsystems.LauncherHood;
import org.firstinspires.ftc.teamcode.subsystems.Limelight;
import org.firstinspires.ftc.teamcode.subsystems.RGBLight;
import org.firstinspires.ftc.teamcode.subsystems.Spindexer;
import org.firstinspires.ftc.teamcode.subsystems.SpindexerSensors;
import org.firstinspires.ftc.teamcode.subsystems.Turret;
import org.firstinspires.ftc.teamcode.util.SavedData;

import dev.nextftc.core.components.BindingsComponent;
import dev.nextftc.core.components.SubsystemComponent;
import dev.nextftc.extensions.pedro.PedroComponent;
import dev.nextftc.ftc.NextFTCOpMode;
import dev.nextftc.ftc.components.BulkReadComponent;

@Autonomous(name = "Only Auto We Need")
@Disabled
public class AllAuto extends NextFTCOpMode {

    private Routines routines;
    private AutoCommands autoCommands;
    private PathsAndPoses paths;

    enum MenuState {
        ALLIANCE,
        POSITION,
        BALLS,
        READY
    }

    private MenuState state = MenuState.ALLIANCE;

    private boolean isBlue = true;
    private boolean isFar = false;
    private int balls = 0;

    public AllAuto() {
        addComponents(
                new SubsystemComponent(
                        IntakeRoller.INSTANCE,
                        Launcher.INSTANCE,
                        LauncherHood.INSTANCE,
                        Spindexer.INSTANCE,
                        SpindexerSensors.INSTANCE,
                        Turret.INSTANCE,
                        LauncherGroup.INSTANCE,
                        RGBLight.INSTANCE,
                        Limelight.INSTANCE
                ),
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
                    state = MenuState.POSITION;
                }

                if (gamepad1.circleWasPressed()) {
                    isBlue = false;
                    SavedData.alliance = SavedData.Alliance.RED;
                    state = MenuState.POSITION;
                }

                break;

            case POSITION:

                telemetry.addLine("Select Position");
                telemetry.addLine("Close = X");
                telemetry.addLine("Far = O");

                if (gamepad1.crossWasPressed()) {
                    isFar = false;
                    PedroComponent.follower().setStartingPose(paths.pose(paths.nearStart));
                    state = MenuState.BALLS;
                }

                if (gamepad1.circleWasPressed()) {
                    isFar = true;
                    PedroComponent.follower().setStartingPose(paths.pose(paths.farStart));
                    state = MenuState.BALLS;
                }

                break;

            case BALLS:

                telemetry.addLine("Select Ball Count");
                telemetry.addLine("0 = X");
                telemetry.addLine("3 = O");
                telemetry.addLine("6 = Triangle");
                telemetry.addLine("9 = Square");

                if (gamepad1.crossWasPressed()) {
                    balls = 0;
                    state = MenuState.READY;
                }

                if (gamepad1.circleWasPressed()) {
                    balls = 3;
                    state = MenuState.READY;
                }

                if (gamepad1.triangleWasPressed()) {
                    balls = 6;
                    state = MenuState.READY;
                }

                if (gamepad1.squareWasPressed()) {
                    balls = 9;
                    state = MenuState.READY;
                }

                break;

            case READY:

                telemetry.addLine("READY");
                telemetry.addData("Alliance", isBlue ? "Blue" : "Red");
                telemetry.addData("Position", isFar ? "Far" : "Close");
                telemetry.addData("Balls", balls);

                break;
        }

        telemetry.update();
    }

    @Override
    public void onStartButtonPressed() {
        paths = new PathsAndPoses(SavedData.alliance);
        routines = new Routines(paths, autoCommands);


        if (isBlue) {
            // Blue stuff
            SavedData.alliance = SavedData.Alliance.BLUE;

            if (isFar) {
                PedroComponent.follower().setStartingPose(paths.pose(paths.farStart));

                switch (balls) {
                    case 3:
                        routines.Far3().schedule();
                        break;
                    case 6:
                        routines.Far6().schedule();
                        break;
                    case 9:
                        routines.Far9().schedule();
                        break;
                    default:
                        routines.Far3().schedule();
                        break;
                }

            } else {
                PedroComponent.follower().setStartingPose(paths.pose(paths.nearStart));

                switch (balls) {
                    case 3:

                        routines.Near3().schedule();
                        break;
                    case 6:
                        routines.Near6().schedule();
                        break;
                    case 9:
                        routines.Near9().schedule();
                        break;
                    default:
                        routines.Near3().schedule();
                        break;
                }

            }

        } else {
            //Red stuff
            SavedData.alliance = SavedData.Alliance.RED;

            if (isFar) {
                PedroComponent.follower().setStartingPose(paths.pose(paths.farStart));

                switch (balls) {
                    case 3:
                        routines.Far3().schedule();
                        break;
                    case 6:
                        routines.Far6Human().schedule();
                        break;
                    case 9:
                        routines.Far9Human().schedule();
                        break;
                    default:
                        routines.Far3().schedule();
                        break;
                }

            } else {

                PedroComponent.follower().setStartingPose(paths.pose(paths.nearStart));

                switch (balls) {
                    case 3:
                        routines.Near3().schedule();
                        break;
                    case 6:
                        routines.Near6().schedule();
                        break;
                    case 9:
                        routines.Near9().schedule();
                        break;
                    default:
                        routines.Near3().schedule();
                        break;
                }

            }
        }
    }
}