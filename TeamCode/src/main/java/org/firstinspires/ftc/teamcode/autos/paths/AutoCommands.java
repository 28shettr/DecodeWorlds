package org.firstinspires.ftc.teamcode.autos.paths;

import com.pedropathing.paths.PathChain;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.autos.RaceGroup;
import org.firstinspires.ftc.teamcode.subsystems.IntakeRoller;
import org.firstinspires.ftc.teamcode.subsystems.Launcher;
import org.firstinspires.ftc.teamcode.subsystems.LauncherGroup;
import org.firstinspires.ftc.teamcode.subsystems.LauncherHood;
import org.firstinspires.ftc.teamcode.subsystems.Spindexer;
import org.firstinspires.ftc.teamcode.subsystems.SpindexerSensors;
import org.firstinspires.ftc.teamcode.subsystems.Turret;

import dev.nextftc.core.commands.Command;
import dev.nextftc.core.commands.delays.Delay;
import dev.nextftc.core.commands.delays.WaitUntil;
import dev.nextftc.core.commands.groups.ParallelDeadlineGroup;
import dev.nextftc.core.commands.groups.ParallelRaceGroup;
import dev.nextftc.core.commands.groups.SequentialGroup;
import dev.nextftc.core.commands.utility.InstantCommand;
import dev.nextftc.core.commands.utility.LambdaCommand;
import dev.nextftc.extensions.pedro.FollowPath;
import dev.nextftc.extensions.pedro.PedroComponent;

public class AutoCommands {

    public final Command startIntake =

                new InstantCommand(IntakeRoller::setFor);/*,
                IntakeSpindexerGroup.INSTANCE.autoIndexWhileIntakingAUTO(),
                IntakeSpindexerGroup.INSTANCE.updateFullnessStateAndStopIfFull()*/
//    );

    public final Command runIntakeTillSpindexerFull(double timeout) {
        return new ParallelRaceGroup(
                new Delay(timeout),
                waitUntilIsSpindexerFull(6)
        );
    }

    private Command waitUntilIsSpindexerFull(double timeout){
        ElapsedTime timer = new ElapsedTime(ElapsedTime.Resolution.SECONDS);
        return new SequentialGroup(
                new InstantCommand(timer::reset),
                new WaitUntil(() -> SpindexerSensors.INSTANCE.isSpindexerFull() || timer.time() > timeout)
        );
    }

    public final Command stopIntake = new InstantCommand(IntakeRoller::setOff);

//    public Command intakeUntilSpindexerFullOrTimeout(double timeout){
//        return new ParallelRaceGroup(
//                new Delay(timeout),
//                new WaitUntil()
//        );
//    }


    public Command Intake(PathChain p, double power) {
        return new ParallelDeadlineGroup(
                new FollowPath(p, true, power),
                new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= 0.30).then(new InstantCommand(Launcher.INSTANCE::setLauncherStateIdle)),
                startIntake
        );
    }

    public Command intakePathAndRunTillSpindexerFull(PathChain p, double power, double timeout) {
        return new ParallelDeadlineGroup(
                new FollowPath(p, true, power),
                startIntake,
                new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= 0.05).then(new InstantCommand(Launcher.INSTANCE::setLauncherStateIdle)),
                Spindexer.INSTANCE.resetTrigger()
//                runIntakeTillSpindexerFull(timeout)
        );
    }

    public Command bum(double timeout) {
        return new ParallelDeadlineGroup(
                runIntakeTillSpindexerFull(timeout),
                startIntake

        );
    }


    public Command IntakeHP(PathChain p, double power) {
        return new ParallelDeadlineGroup(
                new FollowPath(p, true, power),
                new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= 0.30).then(new InstantCommand(Launcher.INSTANCE::setLauncherStateIdle)),
                new InstantCommand(() -> Turret.INSTANCE.setTurretAngle(0.5))

        );
    }
    public Command IntakeLauncherRunning(PathChain p, Double power) {
        return new ParallelDeadlineGroup(
                new FollowPath(p, true, power),
                new InstantCommand(() -> Turret.INSTANCE.setTurretAngle(0.5)),
                startIntake
        );
    }
    public Command Intake(PathChain p) {
        return new ParallelDeadlineGroup(
                new FollowPath(p, true),
                new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= 0.30).then(new InstantCommand(Launcher.INSTANCE::setLauncherStateIdle)),
                new InstantCommand(() -> Turret.INSTANCE.setTurretAngle(0.5)),
                startIntake
        );
    }



    public Command launch(PathChain p, double t, double power) {
        return new ParallelDeadlineGroup(
                new FollowPath(p, true, power),
                new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= t)
                        .then(LauncherGroup.INSTANCE.closeLaunchForAuto),
                new InstantCommand(() -> Turret.INSTANCE.turretAuto(p.endPose()))
        );
    }
    public Command launch1(PathChain p, double launcherTVal, double power, double gateTVal) {
        return new ParallelDeadlineGroup(
                new FollowPath(p, true, power),
                new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= launcherTVal)
                        .then(LauncherGroup.INSTANCE.closeLaunchForAuto),
                new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= gateTVal)
                        .then(Spindexer.INSTANCE.launcherGateOpenAuto())
//                new InstantCommand(() -> Turret.INSTANCE.turretAuto(p.endPose()))
        );
    }

    public Command launch1First(PathChain p, double launcherTVal, double power, double gateTVal) {
        return new ParallelDeadlineGroup(
                new FollowPath(p, true, power),
                new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= launcherTVal)
                        .then(new InstantCommand(() ->Launcher.INSTANCE.setGoalForLauncher(1115))),
                new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= gateTVal)
                        .then(Spindexer.INSTANCE.launcherGateOpenAuto())
//                new InstantCommand(() -> Turret.INSTANCE.turretAuto(p.endPose()))
        );
    }

    public Command launch1FromAkward(PathChain p, double launcherTVal, double power, double gateTVal) {
        return new ParallelDeadlineGroup(
                new FollowPath(p, true, power),
                new InstantCommand(() ->LauncherHood.INSTANCE.setHoodPos(0.11)),
                new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= launcherTVal)
                        .then(new InstantCommand(() -> Launcher.INSTANCE.setGoalForLauncher(1050))),
                new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= gateTVal)
                        .then(Spindexer.INSTANCE.launcherGateOpenAuto())
//                new InstantCommand(() -> Turret.INSTANCE.turretAuto(p.endPose()))
        );
    }

    public Command launch1WithTurretAuto(PathChain p, double launcherTVal, double power, double gateTVal) {
        return new ParallelDeadlineGroup(
                new FollowPath(p, true, power),
                new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= launcherTVal)
                        .then(LauncherGroup.INSTANCE.closeLaunchForAuto),
                new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= gateTVal)
                        .then(Spindexer.INSTANCE.launcherGateOpenAuto()),
                new InstantCommand(() -> Turret.INSTANCE.turretAuto(p.endPose()))
        );
    }

    public Command farLaunch1(PathChain p, double launcherTVal, double power, double gateTVal) {
        return new ParallelDeadlineGroup(
                new FollowPath(p, true, power),
                new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= launcherTVal)
                        .then(LauncherGroup.INSTANCE.farLaunchForAuto),
                new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= gateTVal)
                        .then(Spindexer.INSTANCE.launcherGateOpenAuto())
        );
    }
    public Command farLaunchTurret(PathChain p, double launcherTVal, double power, double gateTVal) {
        return new ParallelDeadlineGroup(
                new FollowPath(p, true, power),
                new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= launcherTVal)
                        .then(LauncherGroup.INSTANCE.farLaunchForAuto),
                new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= gateTVal)
                        .then(Spindexer.INSTANCE.launcherGateOpenAuto()),
                new InstantCommand(() -> Turret.INSTANCE.turretAuto(p.endPose()))

        );
    }
    public Command farLaunch90(PathChain p, double launcherTVal, double power, double gateTVal) {
        return new ParallelDeadlineGroup(
                new FollowPath(p, true, power),
                new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= launcherTVal)
                        .then(LauncherGroup.INSTANCE.farLaunchForAuto),
                new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= gateTVal)
                        .then(Spindexer.INSTANCE.launcherGateOpenAuto())
        );
    }
    public Command farLaunch(PathChain p, double t, double power) {
        return new ParallelDeadlineGroup(
                new FollowPath(p, true, power),
                new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= t)
                        .then(new InstantCommand(LauncherGroup.INSTANCE::autoLauncher)),
                new InstantCommand(() -> Turret.INSTANCE.turretAuto(p.endPose()))
        );
    }

    private Command raceAtGate() {
        return new RaceGroup(
                new Delay(3),

                new LambdaCommand()
                        .setStart(() -> {})
                        .setUpdate(() -> {})
                        .setIsDone(SpindexerSensors.INSTANCE::isSpindexerFull)
        );
    }

    //Use for Gate Pickup
    public Command deadline(){
        return new ParallelDeadlineGroup(
                raceAtGate(),
                startIntake
        );
    }
}