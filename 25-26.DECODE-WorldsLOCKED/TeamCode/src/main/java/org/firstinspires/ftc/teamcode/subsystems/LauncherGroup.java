package org.firstinspires.ftc.teamcode.subsystems;


import android.app.ApplicationErrorReport;

import com.pedropathing.geometry.Pose;
import com.pedropathing.math.Vector;
import com.qualcomm.robotcore.util.BatteryChecker;

import dev.nextftc.core.commands.Command;
import dev.nextftc.core.commands.groups.ParallelGroup;
import dev.nextftc.core.commands.utility.InstantCommand;
import dev.nextftc.core.subsystems.SubsystemGroup;
import dev.nextftc.extensions.pedro.PedroComponent;
import dev.nextftc.ftc.ActiveOpMode;

public class LauncherGroup extends SubsystemGroup {
    public static final LauncherGroup INSTANCE = new LauncherGroup();

    private LauncherGroup(){
        super(
                Launcher.INSTANCE,
                LauncherHood.INSTANCE
        );
    }

    public double targetVelocity;
    public double servoPos;
    double hoodTarget;

    public Pose goal = new Pose(138,138);

    private static final double FINAL_SCORE_ANGLE = Math.toRadians(-40);
    private static final double GRAVITY = 386.1/12.0;

    //Measure from flywheel to goal TODO
    private static final double FINAL_SCORE_HEIGHT = 26/12.0;
    private static final double ROBOT_LAUNCH_HEIGHT = 26/12.0;

    private static final double FINAL_SCORE_DISTANCE = 5;

    private double veloOffset = 0;
    private double hoodOffset = 0;


    private static final double MAX_VELOCITY = 2400;
    private static final double MIN_VELOCITY = 700;
    public static boolean autoStart = false;
    private boolean manualStartLauncher = false;
    public boolean launcherAutomation = false;



    // Manual Commands for GP2 and Auto



    public Command launchPose1Close() {
        return new ParallelGroup(
                Launcher.INSTANCE.setVelocity(1530),
                LauncherHood.INSTANCE.setAngle(0.09),
                new InstantCommand(LauncherGroup.INSTANCE::disableAutoStart)
        );
    }
    public Command launchPose2Middle(){
            return new ParallelGroup(
                    Launcher.INSTANCE.setVelocity(1850),
                    LauncherHood.INSTANCE.setAngle(0.08),
                    new InstantCommand(LauncherGroup.INSTANCE::disableAutoStart)

            );
    }
    public Command launchPose3Far() {
        return new ParallelGroup(
                Launcher.INSTANCE.setVelocity(2350),
                LauncherHood.INSTANCE.setAngle(0.01),
                new InstantCommand(LauncherGroup.INSTANCE::disableAutoStart)
        );
    }
    public Command farLaunchForAuto =
            new ParallelGroup(
                    new InstantCommand(() ->Launcher.INSTANCE.setGoalForLauncher(1570)),
                    LauncherHood.INSTANCE.setAngle(0)
            );
    public Command farLaunchForAutoFirst =
            new ParallelGroup(
                    new InstantCommand(() ->Launcher.INSTANCE.setGoalForLauncher(1720)),
                    LauncherHood.INSTANCE.setAngle(0)
            );
    public Command closeLaunchForAuto =
            new ParallelGroup(
                    new InstantCommand(() ->Launcher.INSTANCE.setGoalForLauncher(1120)),
                    LauncherHood.INSTANCE.setAngle(0.05)
            );

    public Pose robotCurrentPose(){
        return PedroComponent.follower().getPose();
    }


    private double getLaunchAngle(){
        return Turret.clamp( Math.atan(
                (2 * FINAL_SCORE_HEIGHT / distanceCalc()) - Math.tan(FINAL_SCORE_ANGLE)
        ), LauncherHood.INSTANCE.MIN_HOOD_ANGLE, LauncherHood.INSTANCE.MAX_HOOD_ANGLE);
    }
    private double getLaunchVelocity(double angle){
        return Math.sqrt(
                (GRAVITY * Math.pow(distanceCalc(),2)) / (2 * (Math.pow(Math.cos(angle), 2)) * (distanceCalc() * Math.tan(angle) - FINAL_SCORE_HEIGHT))
        );
    }

    private double distanceCalc(){
        return  Math.hypot(goal.getX()-PedroComponent.follower().getPose().getX(), goal.getY()-PedroComponent.follower().getPose().getY());
    }

    private double launcherMath(double x) {
        double x2 = x * x;
        double x3 = x2 * x;
        double x4 = x3 * x;

        return 0.0658846 * x4
                - 2.30574 * x3
                + 28.67283 * x2
                - 81.70799 * x
                + 956.74449;
    }

    private double launcherHoodMath(double x) {
        return 0.230219 / (1 + Math.exp(-(-4.7077 * x + 27.63986)));
    }

    public void setVeloOffset(double x){
        veloOffset = veloOffset + x;
    }
    private void setVeloOffset0(){
        veloOffset = 0;
    }
    public void setHoodOffset(double x){
        hoodOffset += x;
        double p = LauncherHood.INSTANCE.launcherHoodServo.getPosition();
        LauncherHood.INSTANCE.setHoodPos(p + x);
    }
    private void setHoodOffset0(){
        hoodOffset = 0;
    }

    public void setOffsets0(){
        setVeloOffset0();
        setHoodOffset0();
    }





    private double  getLaunchTime(){
        return 312/60.0;
        /*double hoodAngle = Math.toRadians(LauncherHood.servoToAngle(launcherHoodMath(distance)));
        double velocity = Launcher.TPSToLinearVelo(launcherMath(distance));

        double v0y = velocity * Math.sin(hoodAngle);

        return (v0y + Math.sqrt(Math.pow(v0y, 2) - (2 * GRAVITY * (FINAL_SCORE_HEIGHT - ROBOT_LAUNCH_HEIGHT)))) / GRAVITY;
*/
    }

    public void autoLauncher(){

        double d = Turret.distance;

        double speed = Turret.clamp(launcherMath(d), MIN_VELOCITY, MAX_VELOCITY);
        double hood = Turret.clamp(launcherHoodMath(d), LauncherHood.MIN_SERVO_POSITION, LauncherHood.MAX_SERVO_POSITION);

        Launcher.INSTANCE.setGoalForLauncher(speed + veloOffset);
        LauncherHood.INSTANCE.setHoodPos(hood  + hoodOffset);

        ActiveOpMode.telemetry().addData("speed", speed);
        ActiveOpMode.telemetry().addData("hood", hood);

    }

    public void autoLauncherMoving(){;

        double launchTimeForABall = getLaunchTime(); // replace with time for ball to reach goal
        Pose future = new Pose(
                robotCurrentPose().getX() + PedroComponent.follower().getVelocity().getXComponent()*(launchTimeForABall),
                robotCurrentPose().getY() + PedroComponent.follower().getVelocity().getYComponent()*(launchTimeForABall)
        );


        double d = Math.hypot(Turret.INSTANCE.goal.getX()- future.getX(), Turret.INSTANCE.goal.getY() - future.getY())/12;
        double speed = Turret.clamp(launcherMath(d), MIN_VELOCITY, MAX_VELOCITY);
        double hood = Turret.clamp(launcherHoodMath(d), LauncherHood.MIN_SERVO_POSITION, LauncherHood.MAX_SERVO_POSITION);
        Launcher.INSTANCE.setGoalForLauncher(speed);
        LauncherHood.INSTANCE.setHoodPos(hood);
        ActiveOpMode.telemetry().addData("speed", speed);
        ActiveOpMode.telemetry().addData("hood", hood);
    }


    public void startWhen2() {
        if (!launcherAutomation) return;

        if (SpindexerSensors.INSTANCE.artifactCount() >= 2) {
            autoStart = true;
            autoLauncher();
        } else if (autoStart) {
            if (!Spindexer.INSTANCE.isMoving) {
                Launcher.INSTANCE.setLauncherStateIdle();
            }
        }
    }

    public void disableAutoStart() {
        launcherAutomation = false;
        if (autoStart) {
            Launcher.INSTANCE.setLauncherStateIdle();
        }
    }
    public void enableAutoStart()  { launcherAutomation = true; }

    public void toggleAutoStart(){
        if (launcherAutomation){
            disableAutoStart();
        } else
            enableAutoStart();
    }
    @Override
    public void periodic() {
            startWhen2();
    }


}