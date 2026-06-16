package org.firstinspires.ftc.teamcode.autos.paths;

import com.pedropathing.paths.PathChain;

import org.firstinspires.ftc.teamcode.autos.RaceGroup;
import org.firstinspires.ftc.teamcode.subsystems.IntakeRoller;
import org.firstinspires.ftc.teamcode.subsystems.IntakeSpindexerGroup;
import org.firstinspires.ftc.teamcode.subsystems.LauncherGroup;
import org.firstinspires.ftc.teamcode.subsystems.Limelight;
import org.firstinspires.ftc.teamcode.subsystems.Spindexer;
import org.firstinspires.ftc.teamcode.subsystems.Turret;

import dev.nextftc.core.commands.Command;
import dev.nextftc.core.commands.delays.Delay;
import dev.nextftc.core.commands.delays.WaitUntil;
import dev.nextftc.core.commands.groups.ParallelDeadlineGroup;
import dev.nextftc.core.commands.groups.ParallelGroup;
import dev.nextftc.core.commands.groups.SequentialGroup;
import dev.nextftc.core.commands.utility.InstantCommand;
import dev.nextftc.extensions.pedro.FollowPath;
import dev.nextftc.extensions.pedro.PedroComponent;

public class Routines {

    private final PathsAndPoses paths;
    private final AutoCommands commands;

    public Routines(PathsAndPoses paths, AutoCommands commands) {
        this.paths = paths;
        this.commands = commands;
    }

    public Command Far3() {
        return new SequentialGroup(
                commands.farLaunch(paths.farStart_To_farPreloadLaunch(), 0.6, 0.01),
                new Delay(1),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpinAUTOFar(),
                new Delay(1),
                new FollowPath(paths.farLaunch_To_farLeave())
        );
    }

    public Command Far6() {
        return new SequentialGroup(
                commands.farLaunch(paths.farStart_To_farPreloadLaunch(), 1.0, 0.01),
                new Delay(1),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpinAUTOFar(),
                new ParallelGroup(
                        commands.Intake(paths.parkSpikePickupStart_To_parkSpikePickupEnd(), 1.0),
                        new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= 0.5)
                                .then(new InstantCommand(() -> PedroComponent.follower().setMaxPower(0.3)))
                ),
                new Delay(0.5),
                commands.farLaunch(paths.parkSpikePickupEnd_To_farLaunch(), 1.0, 0.01),
                new Delay(1),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpinAUTOFar(),
                new Delay(0.1),
                new FollowPath(paths.farLaunch_To_farLeave())
        );
    }

    public Command Far6Human() {
        return new SequentialGroup(
                //TODO: What is this?
                new RaceGroup(
                        LauncherGroup.INSTANCE.farLaunchForAuto,
                        new Delay(1.67)
                ),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpin(),
                // TODO Till here.. no path from farStart is defined

                new Delay(0.5),
                new ParallelGroup(
                        commands.Intake(paths.farLaunch_To_loadingZonePickupStart(), 0.5),
                        new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= 0.35)
                                .then(new InstantCommand(() -> PedroComponent.follower().setMaxPower(0.2)))
                ),
                new Delay(1),
                commands.farLaunch(paths.loadingZonePickupEnd_To_farLaunch(), 0.9, 0.01),
                new Delay(0.5),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpin(),
                new Delay(0.1),
                new FollowPath(paths.farLaunch_To_farLeave())
        );
    }

    public Command Far9(){
        return new SequentialGroup(
                commands.farLaunch(paths.farStart_To_farPreloadLaunch(), 1.0, 0.01),
                new Delay(1),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpinAUTOFar(),
                new ParallelGroup(
                        //TODO: missing farPreloadLaunch to parkSpikePickupStart
                        commands.Intake(paths.parkSpikePickupStart_To_parkSpikePickupEnd(), 1.0),
                        new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= 0.5)
                                .then(new InstantCommand(() -> PedroComponent.follower().setMaxPower(0.3)))
                ),
                new Delay(0.5),
                commands.farLaunch(paths.parkSpikePickupEnd_To_farLaunch(), 1.0, 0.01),
                new Delay(1),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpinAUTOFar(),
                new Delay(1),
                new ParallelGroup(
                        commands.Intake(paths.farLaunch_To_midSpikePickupEnd(), 1.0),
                        new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= 0.5)
                                .then(new InstantCommand(() -> PedroComponent.follower().setMaxPower(0.3)))
                ),
                new Delay(0.5),
                commands.farLaunch(paths.midSpikePickupEnd_To_farLaunch(), 1.0, 0.01),
                new Delay(0.1),
                new FollowPath(paths.farLaunch_To_farLeave())
        );
    }

    public Command Far9Human() {
        return new SequentialGroup(
                //TODO: What is this?
                new RaceGroup(
                        LauncherGroup.INSTANCE.farLaunchForAuto,
                        new Delay(1.67)
                ),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpin(),
                // TODO Till here.. no path from farStart to farPreloadLaunch is defined

                new Delay(0.5),
                new ParallelGroup(
                        commands.Intake(paths.farLaunch_To_loadingZonePickupStart(), 0.5),
                        new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= 0.35)
                                .then(new InstantCommand(() -> PedroComponent.follower().setMaxPower(0.2)))
                ),
                //TODO : Missing loadingZonePickupStart to loadingZonePickupEnd
                //TODO : No path for midpickup defined.
                new Delay(1),
                commands.farLaunch(paths.loadingZonePickupEnd_To_farLaunch(), 0.9, 0.01),
                new Delay(0.5),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpin(),
                new ParallelGroup(
                        commands.Intake(paths.farPreloadLaunch_To_parkSpikePickupEnd(), 0.8), //TODO: Why FarPreloadLaunch
                        new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= 0.45)
                                .then(new InstantCommand(() -> PedroComponent.follower().setMaxPower(0.3)))
                ),
                new Delay(1),
                commands.farLaunch(paths.parkSpikePickupEnd_To_farPreloadLaunch(), 1.0, 0.01),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpinAUTOFar()
        );
    }

    public Command Far12HumanCycle(){
        return new SequentialGroup(
                // Preload
                commands.farLaunch1(paths.farStart_To_farPreloadLaunch(), 0.01, 1.0, 0.7),
                new InstantCommand(() -> Turret.INSTANCE.setTurretAngle(-19)),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpinAUTOFar(),
                new Delay(0.05),

                //Intaking far spike

                new FollowPath(paths.farStart_To_parkSpikePickupStart()),
                commands.intakePathAndRunTillSpindexerFull(paths.parkSpikePickupStart_To_parkSpikePickupEnd(), 0.6, 3.6),
                new Delay(0.05),
                commands.farLaunch1(paths.parkSpikePickupEnd_To_farLaunch(), 0.01, 1.0, 0.7),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpinAUTOFar(),

                //Intaking opposing human player
                new FollowPath(paths.farLaunch_To_loadingZonePickupStart()),
                commands.intakePathAndRunTillSpindexerFull(paths.loadingZonePickupStart_To_loadingZonePickupEnd(), 0.6, 3.6),
                new Delay(0.05),
                commands.farLaunch1(paths.loadingZonePickupEnd_To_farLaunch(), 0.01, 1.0, 0.7),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpinAUTOFar(),
                new Delay(0.05),

                // Repeat this
                new FollowPath(paths.farLaunch_To_loadingZonePickupStart()),
                commands.intakePathAndRunTillSpindexerFull(paths.loadingZonePickupStart_To_loadingZonePickupEnd(), 0.6, 3.6),
                new Delay(0.05),
                commands.farLaunch1(paths.loadingZonePickupEnd_To_farLaunch(), 0.01, 1.0, 0.7),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpinAUTOFar(),
                new FollowPath(paths.farLaunch_To_farLeave())
        );
    }

    public Command FarAuto(){
        return new SequentialGroup(
                // Preload
                commands.farLaunch1(paths.farStart_To_farPreloadLaunch(), 0.01, 1.0, 0.7),
                new Delay(1.5),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpinAUTOFar(),
                new Delay(0.05),

                //Intaking far spike

                new FollowPath(paths.farStart_To_parkSpikePickupStart()),
                new ParallelDeadlineGroup(
                       new Delay(3),
                        commands.intakePathAndRunTillSpindexerFull(paths.parkSpikePickupStart_To_parkSpikePickupEnd(), 0.6, 3.6)
                ),
                new Delay(0.05),
                commands.farLaunchTurret(paths.parkSpikePickupEnd_To_farLaunch(), 0.01, 1.0, 0.7),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpinAUTOFar(),

                //Intaking opposing human player
                new FollowPath(paths.farLaunch_To_loadingZonePickupStart()),
                new ParallelDeadlineGroup(
                        new Delay(3),
                        commands.intakePathAndRunTillSpindexerFull(paths.loadingZonePickupStart_To_loadingZonePickupEnd(), 0.6, 3.6)
                        ),
                new Delay(0.05),
                new ParallelGroup(
                        commands.farLaunch1(paths.loadingZonePickupEnd_To_farLaunch(), 0.01, 1.0, 0.7),
                        new InstantCommand(IntakeRoller::setRev)
                ),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpinAUTOFar(),
                new Delay(0.05),

                // Repeat this
                new FollowPath(paths.farLaunch_To_loadingZonePickupStart()),
                new ParallelDeadlineGroup(
                        new Delay(3),
                        commands.intakePathAndRunTillSpindexerFull(paths.loadingZonePickupStart_To_loadingZonePickupEnd(), 0.6, 3.6)
                ),                new Delay(0.05),
                new ParallelGroup(
                        commands.farLaunch1(paths.loadingZonePickupEnd_To_farLaunch(), 0.01, 1.0, 0.7),
                        new InstantCommand(IntakeRoller::setRev)
                ),                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpinAUTOFar(),

                // Repeat this
                new FollowPath(paths.farLaunch_To_loadingZonePickupStart()),
                new ParallelGroup(
                        new Delay(3),
                        commands.intakePathAndRunTillSpindexerFull(paths.loadingZonePickupStart_To_loadingZonePickupEnd(), 0.6, 3.6)
                ),
                new Delay(0.05),
                new ParallelGroup(
                        commands.farLaunch1(paths.loadingZonePickupEnd_To_farLaunch(), 0.01, 1.0, 0.7),
                        new InstantCommand(IntakeRoller::setRev)
                ),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpinAUTOFar(),
                new FollowPath(paths.farLaunch_To_farLeave())

        );
    }

    public Command Far12Human() {
        return new SequentialGroup(
                //TODO: What is this?
                new RaceGroup(
                        LauncherGroup.INSTANCE.farLaunchForAuto,
                        new Delay(1.67)
                ),
                //TODO: Till here
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpin(),
                new Delay(0.5),
                new FollowPath(paths.farStart_To_parkSpikePickupStart(), false, 0.7),
                new ParallelGroup(
                        commands.Intake(paths.parkSpikePickupStart_To_parkSpikePickupEnd(), 0.5),
                        new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= 0.35)
                                .then(new InstantCommand(() -> PedroComponent.follower().setMaxPower(0.4)))
                ),
                new InstantCommand(() -> PedroComponent.follower().setMaxPower(1.0)),
                new InstantCommand(() -> Turret.INSTANCE.turretAuto(paths.farLaunch)) ,
                commands.farLaunch(paths.parkSpikePickupEnd_To_farLaunch(), 0.9, 0.01),
                new Delay(0.5),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpin(),
                new Delay(1),
                new FollowPath(paths.farLaunch_To_loadingZonePickupStart()),

                new ParallelGroup(
                        commands.Intake(paths.loadingZonePickupStart_To_loadingZonePickupEnd(), 0.6),
                        new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= 0.45)
                                .then(new InstantCommand(() -> PedroComponent.follower().setMaxPower(0.5)))
                ),
                new Delay(1),
                commands.farLaunch(paths.loadingZonePickupEnd_To_farLaunch(), 0.9, 0.01),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpinAUTOFar(),
                new Delay(0.5),
                new FollowPath(paths.farLaunch_To_loadingZonePickupStart()),
                new ParallelGroup(
                        commands.Intake(paths.loadingZonePickupStart_To_loadingZonePickupEnd(), 0.6),
                        new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= 0.6)
                                .then(new InstantCommand(() -> PedroComponent.follower().setMaxPower(0.5)))
                ),
                new InstantCommand(() -> PedroComponent.follower().setMaxPower(1.0)),
                new Delay(0.5),
                commands.farLaunch(paths.loadingZonePickupEnd_To_farLaunch(), 1.0, 0.01),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpinAUTOFar()
        );
    }

    public Command Far12Spike() {
        return new SequentialGroup(

                commands.farLaunch1(paths.farStart_To_farPreloadLaunch(), 0.01, 1.0, 0.7),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpinAUTOFar(),
                new Delay(0.05),

                //Intaking far spike

                new FollowPath(paths.farStart_To_parkSpikePickupStart(), true, 0.6),
                new InstantCommand(() -> PedroComponent.follower().setMaxPower(1.0)),
                commands.intakePathAndRunTillSpindexerFull(paths.parkSpikePickupStart_To_parkSpikePickupEnd(), 0.5, 3.6),
                new Delay(0.05),
                commands.farLaunchTurret(paths.parkSpikePickupEnd_To_farLaunch(), 0.01, 0.9, 0.7),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpinAUTOFar(),

                // Mid spike intake + launch
                new FollowPath(paths.farPreloadLaunch_To_midSpikePickupStart()),
                commands.intakePathAndRunTillSpindexerFull(paths.midSpikePickupStart_To_midSpikePickupEnd(), 0.6, 3.6),
                new Delay(0.05),
                commands.farLaunch90(paths.midSpikePickupEnd_To_farLaunch(), 0.01, 0.9, 0.7),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpinAUTOFar(),

                new FollowPath(paths.farLaunch_To_loadingZonePickupStart()),
                commands.intakePathAndRunTillSpindexerFull(paths.loadingZonePickupStart_To_loadingZonePickupEnd(), 0.6, 3.6),
                new Delay(0.05),
                commands.farLaunch1(paths.loadingZonePickupEnd_To_farLaunch(), 0.01, 1.0, 0.7),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpinAUTOFar(),
                new Delay(0.05),

                new FollowPath(paths.farLaunch_To_farLeave())
        );
    }

    /*------------------------------------------------
        NEAR AUTOS
     ------------------------------------------------*/

    public Command Near3() {
        return new SequentialGroup(
                commands.launch(paths.nearStart_To_nearLaunch(), 0.01, 1.0),
                new Delay(0.1),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpin()

        );
    }

    public Command Near6() {
        return new SequentialGroup(
                commands.launch(paths.nearStart_To_nearLaunch(), 0.01, 1.0),
                new Delay(0.5),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpin(),
                new ParallelGroup(
                        commands.Intake(paths.nearLaunch_To_depotSpikePickupEnd(), 0.4),
                        new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= 0.35)
                                .then(new InstantCommand(() -> PedroComponent.follower().setMaxPower(0.2)))
                ),
                new InstantCommand(() -> PedroComponent.follower().setMaxPower(1.0)),
                new Delay(0.5),
                commands.launch(paths.depotSpikePickupEnd_To_nearLaunch(), 0.01, 1),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpin()
        );
    }

    public Command Near9() {
        return new SequentialGroup(
                new ParallelDeadlineGroup(
                        new FollowPath(paths.nearStart_To_NearAfterStart()),
                        new InstantCommand (() ->Limelight.INSTANCE.getPatternID().schedule())
                ),
                new ParallelGroup(
                        Spindexer.INSTANCE.spindexerAutosort(),
                        commands.launch(paths.nearAfterStart_To_nearLaunch(), 0.01, 1)
                ),
                new Delay(1),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpin(),
                new Delay(1),
                new ParallelGroup(
                        commands.Intake(paths.nearLaunch_To_depotSpikePickupEnd(), 0.85),
                        new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= 0.35)
                                .then(new InstantCommand(() -> PedroComponent.follower().setMaxPower(0.55)))
                ),
                new InstantCommand(() -> PedroComponent.follower().setMaxPower(1.0)),
                new Delay(0.5),
                new ParallelGroup(
                        Spindexer.INSTANCE.spindexerAutosort(),
                        commands.launch(paths.gateOpen_To_nearLaunch(), 0.01, 0.9)
                ),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpin(),
                new Delay(1),
                new ParallelGroup(
                        commands.Intake(paths.midSpikePickupStart_To_midSpikePickupEnd(), 0.85),
                        new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= 0.45)
                                .then(new InstantCommand(() -> PedroComponent.follower().setMaxPower(0.55)))
                ),
                new InstantCommand(() -> PedroComponent.follower().setMaxPower(1.0)),
                new Delay(0.5),
                new ParallelGroup(
                        Spindexer.INSTANCE.spindexerAutosort(),
                        commands.launch(paths.midSpikeEnd_To_nearLaunch(), 0.01, 1.0)
                ),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpin(),
                new Delay(1),
                new FollowPath(paths.midSpikePickupEnd_To_nearLeave())
        );
    }

    public Command Near12() {
        return new SequentialGroup(
                new ParallelDeadlineGroup(
                        commands.launch(paths.nearStart_To_nearLaunch(), 0, 1.0),
                        new InstantCommand (() ->Limelight.INSTANCE.getPatternID().schedule())
                ),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpin(),
                new InstantCommand(IntakeSpindexerGroup.INSTANCE::updateFullnessStateAndStopIfFull),
                new ParallelGroup(
                        commands.Intake(paths.nearLaunch_To_depotSpikePickupEnd(), 0.6),
                        new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= 0.35)
                                .then(new InstantCommand(() -> PedroComponent.follower().setMaxPower(0.3)))
                ),
                new Delay(0.05),
                new InstantCommand(() -> PedroComponent.follower().setMaxPower(1.0)),
                new FollowPath(paths.depotSpikePickupEnd_To_gateOpen()),
                new Delay(0.05),
                new ParallelGroup(
                        Spindexer.INSTANCE.spindexerAutosort(),
                        commands.launch(paths.gateOpen_To_nearLaunch(), 0.01, 0.9)
                ),
                new Delay(0.05),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpin(),
                new FollowPath(paths.nearLaunch_To_midSpikePickupStart()),
                new Delay(0.05),
                new ParallelGroup(
                        commands.Intake(paths.midSpikePickupStart_To_midSpikePickupEnd(), 1.0),
                        new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= 0.45)
                                .then(new InstantCommand(() -> PedroComponent.follower().setMaxPower(0.35)))
                ),
                new Delay(0.05),
                new InstantCommand(() -> PedroComponent.follower().setMaxPower(1.0)),

                new ParallelGroup(
                        Spindexer.INSTANCE.spindexerAutosort(),
                        commands.launch(paths.midSpikeEnd_To_nearLaunch(), 0.01, 0.9)
                ),
                new Delay(0.05),
                new InstantCommand(() -> PedroComponent.follower().setMaxPower(1.0)),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpin(),

                new FollowPath(paths.nearLaunch_To_parkSpikePickupStart()),
                new Delay(0.05),

                new ParallelGroup(
                        commands.Intake(paths.parkSpikePickupStart_To_parkSpikePickupEnd(), 0.9),
                        new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= 0.45)
                                .then(new InstantCommand(() -> PedroComponent.follower().setMaxPower(0.5)))
                ),
                new Delay(0.05),
                new InstantCommand(() -> PedroComponent.follower().setMaxPower(1.0)),
                commands.launch(paths.parkSpikePickupEnd_To_nearLaunch(), 0.01, 0.9),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpin(),
                new FollowPath(paths.nearLaunch_to_nearLeave())
        );
    }
    public Command raceAuto(Command c, PathChain pathChain){
        return new SequentialGroup(
            new ParallelDeadlineGroup(
                    new Delay(28),
                    c

            ),
                Spindexer.INSTANCE.resetTrigger(),
                new FollowPath(pathChain)

        );
    }
    public Command Near12GateCycle() {
        return new SequentialGroup(
                new ParallelDeadlineGroup(
                        commands.launch1First(paths.nearStart_To_nearPreloadLaunch(), 0.001, 0.95, 0.70),
                        new InstantCommand (() ->Limelight.INSTANCE.getPatternID().schedule())
                ),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpinAUTO(),

                // Mid spike intake + launch
                new ParallelDeadlineGroup(
                    new Delay(3.5),
                    new ParallelGroup(
                        commands.intakePathAndRunTillSpindexerFull(paths.nearPreloadLaunch_To_midSpikePickupEnd(), 0.7, 3.6),
                        new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= 0.5)
                                .then(new InstantCommand(() -> PedroComponent.follower().setMaxPower(0.65))),
                        new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= 0.1)
                                .then(commands.startIntake))
                ),
                new InstantCommand(() -> PedroComponent.follower().setMaxPower(1.0)),
                new ParallelDeadlineGroup(
                        new Delay(3),
                        new ParallelGroup(
                                commands.launch1(paths.midSpikeEnd_To_nearLaunch(), 0.01, 0.9,0.7),
                                new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() > 0.5)
                                        .then(Spindexer.INSTANCE.spindexerAutosort())
                        )
                ),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpinAUTO(),

                //Cycle from the gate multiple times (cycle 1)
                new ParallelGroup(
                    new FollowPath(paths.nearLaunch_To_gatePickup()),
                    Spindexer.INSTANCE.resetTrigger()
                ),
                new Delay(0.01),
                new ParallelDeadlineGroup(
                    new Delay(1.0),
                    commands.intakePathAndRunTillSpindexerFull(paths.gatePickup_To_intakeGatePickupOtherTwo(), 1.0, 0.05)
                ),
                new ParallelDeadlineGroup(
                    new Delay(2.0),
                    commands.intakePathAndRunTillSpindexerFull(paths.intakeGatePickupOtherTwo_To_intakeGatePickupThird(), 1.0, 0.05)
                ),
                commands.bum(0.5),
                new InstantCommand(IntakeRoller::setRev),
                new ParallelDeadlineGroup(
                        new Delay(3),
//                        new ParallelGroup(
                                commands.launch1(paths.gatePickup_To_nearLaunch(), 0.01, 1.0,0.7)
                                /*new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() > 0.5)
                                        .then(Spindexer.INSTANCE.spindexerAutosort())*/
//                        )
                ),
                new Delay(0.05),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpinAUTO(),

                //Intake + Launch near spike after
                new ParallelDeadlineGroup(
                        new Delay(2),
                        new ParallelGroup(
                                commands.intakePathAndRunTillSpindexerFull(paths.nearLaunch_To_depotSpikePickupEnd(), 0.55, 3.6),
                                new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= 0.1)
                                        .then(commands.startIntake)
                        )
                ),

                new Delay(0.05),

                new ParallelGroup(
                        commands.launch1FromAkward(paths.depotSpikePickupEnd_To_nearLeave(), 0.01, 1.0, 0.8),
                        /*new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() > 0.7)
                                .then(Spindexer.INSTANCE.spindexerAutosort()),*/
                        new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() > 0.2)
                                .then(new InstantCommand(IntakeRoller::setRev)),
                        new InstantCommand(() -> Turret.INSTANCE.turretAuto(paths.pose(paths.nearLeaveAutoRaceGroup)))
                ),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpinAUTO()
        );
    }

    public Command GateWith9BallNear(){
        return new SequentialGroup(

                new ParallelDeadlineGroup(
                        new FollowPath(paths.nearStart_To_NearAfterStart()),
                        new InstantCommand (() ->Limelight.INSTANCE.getPatternID().schedule())
                ),
                new ParallelGroup(
                        Spindexer.INSTANCE.spindexerAutosort(),
                        commands.launch(paths.nearAfterStart_To_nearLaunch(), 0.01, 1)
                ),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpinAUTO(),
                new InstantCommand(IntakeSpindexerGroup.INSTANCE::updateFullnessStateAndStopIfFull),
                new ParallelGroup(
                        commands.Intake(paths.nearLaunch_To_depotSpikePickupEnd(), 0.6),
                        new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= 0.35)
                                .then(new InstantCommand(() -> PedroComponent.follower().setMaxPower(0.3)))
                ),
                new Delay(0.2),
                new InstantCommand(() -> PedroComponent.follower().setMaxPower(1.0)),
                new FollowPath(paths.depotSpikePickupEnd_To_gateOpen()),
                new Delay(0.4),
                new ParallelGroup(
                        Spindexer.INSTANCE.spindexerAutosort(),
                        commands.launch(paths.gateOpen_To_nearLaunch(), 0.01, 0.9)
                ),
                new Delay(0.2),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpinAUTO(),
                new FollowPath(paths.nearLaunch_To_midSpikePickupStart()),
                new Delay(0.2),
                new ParallelGroup(
                        commands.Intake(paths.midSpikePickupStart_To_midSpikePickupEnd(), 0.8),
                        new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= 0.45)
                                .then(new InstantCommand(() -> PedroComponent.follower().setMaxPower(0.35)))
                ),
                new Delay(0.2),
                new InstantCommand(() -> PedroComponent.follower().setMaxPower(1.0)),
                new ParallelGroup(
                        Spindexer.INSTANCE.spindexerAutosort(),
                        commands.launch(paths.midSpikeEnd_To_nearLaunch(), 0.01, 0.9)
                ),
                new Delay(0.2),
                new InstantCommand(() -> PedroComponent.follower().setMaxPower(1.0)),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpinAUTO(),
//                new ParallelGroup(
//                        commands.Intake(paths.intakeFarSpikeNear(), 0.9),
//                        new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= 0.45)
//                                .then(new InstantCommand(() -> PedroComponent.follower().setMaxPower(0.5)))
//                ),
//                new Delay(0.2),
//                new InstantCommand(() -> PedroComponent.follower().setMaxPower(1.0)),
//                commands.Launch(paths.returnFarSpikeNear(), 0.01, 0.9),
//                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpinAUTONear(),
                new FollowPath(paths.nearLaunch_to_nearLeave())
        );
    }
    public Command Near15() {
        return new SequentialGroup(
                new InstantCommand(() -> Turret.INSTANCE.turretAuto(paths.pose(paths.nearPreloadLaunch))),
                new ParallelDeadlineGroup(
                        new FollowPath(paths.nearStart_To_NearAfterStart()),
                        new InstantCommand (() ->Limelight.INSTANCE.getPatternID().schedule())
                ),
                commands.launch(paths.nearAfterStart_To_nearLaunch(), 0.01, 0.9),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpinAUTO(),
                new ParallelGroup(
                        commands.Intake(paths.nearLaunch_To_depotSpikePickupEnd(), 0.6),
                        new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= 0.35)
                                .then(new InstantCommand(() -> PedroComponent.follower().setMaxPower(0.35)))
                ),
                new Delay(0.3),
                new InstantCommand(() -> PedroComponent.follower().setMaxPower(1.0)),
                new Delay(0.7),
                new ParallelGroup(
                        Spindexer.INSTANCE.spindexerAutosort(),
                        commands.launch(paths.gateOpen_To_nearLaunch(), 0.01, 0.9)
                ),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpinAUTO(),
                new ParallelGroup(
                       // commands.Intake(paths.midSpikeIntakeFromNear(), 0.6),
                        new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= 0.45)
                                .then(new InstantCommand(() -> PedroComponent.follower().setMaxPower(0.35)))
                ),
                new Delay(0.2),
                new InstantCommand(() -> PedroComponent.follower().setMaxPower(1.0)),
                new ParallelGroup(
                        Spindexer.INSTANCE.spindexerAutosort()
                       // commands.Launch(paths.midSpikeReturnNear(), 0.01, 0.9)
                ),
                new InstantCommand(() -> PedroComponent.follower().setMaxPower(1.0)),
                //ADD GATE INTAKE STUFF HERE
                //new FollowPath(paths.intakeFromGateAfterMidSpike(), true, 0.7),
                new Delay(1),
                //commands.Launch(paths.returnOpenGateAfterMidSpikeLaunch(), 0.01, 0.9),
                new Delay(1),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpinAUTO(),
                new ParallelGroup(
                        commands.Intake(paths.nearLaunch_To_parkSpikePickupEnd(), 0.9),
                        new WaitUntil(() -> PedroComponent.follower().getCurrentTValue() >= 0.45)
                                .then(new InstantCommand(() -> PedroComponent.follower().setMaxPower(0.6)))
                ),
                new Delay(0.2),
                new InstantCommand(() -> PedroComponent.follower().setMaxPower(1.0)),
                commands.launch(paths.parkSpikePickupEnd_To_nearLaunch(), 0.01, 0.9),
                IntakeSpindexerGroup.INSTANCE.delayLaunchAndSpinAUTO(),
                new FollowPath(paths.midSpikePickupEnd_To_nearLeave())
        );
    }
}