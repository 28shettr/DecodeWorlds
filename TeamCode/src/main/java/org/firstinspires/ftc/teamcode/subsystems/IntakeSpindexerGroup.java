package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.autos.RaceGroup;

import dev.nextftc.control.KineticState;
import dev.nextftc.core.commands.Command;
import dev.nextftc.core.commands.conditionals.IfElseCommand;
import dev.nextftc.core.commands.delays.Delay;
import dev.nextftc.core.commands.delays.WaitUntil;
import dev.nextftc.core.commands.groups.SequentialGroup;
import dev.nextftc.core.commands.utility.InstantCommand;
import dev.nextftc.core.commands.utility.LambdaCommand;
import dev.nextftc.core.subsystems.SubsystemGroup;

public class IntakeSpindexerGroup extends SubsystemGroup {
    public static final IntakeSpindexerGroup INSTANCE = new IntakeSpindexerGroup();

    private IntakeSpindexerGroup(){
        super(
                Spindexer.INSTANCE,
                IntakeRoller.INSTANCE,
                SpindexerSensors.INSTANCE
        );
    }
    private final Spindexer spindexer = Spindexer.INSTANCE;
    private boolean lastFull = false;
    private boolean lastIntakeArtifactState = false;
    private ElapsedTime backupTimer = new ElapsedTime();
    private boolean backupTimerRunning = false;
    private boolean intakeLockedByFullness = false;
    public void setIntakeLockedByFullness(boolean bruh){
        intakeLockedByFullness = bruh;
    }
    public boolean getLockedState(){
        return intakeLockedByFullness;
    }
    public static double DELAY_BEFORE_SHOT = 0.3; // BEfore testing 0.3
    private static final double DELAY_BEFORE_SHOT_AUTO = 0;
    private static final double DELAY_BEFORE_SHOT_FAR = 0.2;
    private static final double GATE_BEFORE_TRIGGER_DELAY = 0.2;

    public Command autoIndexWhileIntaking() {
        return new LambdaCommand()
                .setStart(() ->{
                    backupTimerRunning = false;
                    lastIntakeArtifactState = false;
                        }
                )
                .setUpdate(() -> {
                    if (intakeLockedByFullness) return;
                    if (IntakeRoller.mode != IntakeRoller.intakeMode.FORWARD) return;

                    boolean current = SpindexerSensors.INSTANCE.beamBreakSensedArtifact();
                    boolean backup = SpindexerSensors.INSTANCE.intakeChamberHasArtifact();

                    // Primary: beam break
                    if (current && !lastIntakeArtifactState) {
                        triggerSpindexing();
                    }

                    if (spindexer.isMoving) {
                        backupTimerRunning = false;
                        lastIntakeArtifactState = current;
                        return;
                    }
                    // Backup: Intake sensor
                    if (backup && !spindexer.isMoving) {
                        double timeout = (backupTimer.seconds() < 1.0) ? 0.15 : 0.35;

                        if (!backupTimerRunning) {
                            backupTimer.reset();
                            backupTimerRunning = true;
                        } else if (backupTimer.seconds() > timeout) {
                            triggerSpindexing();
                        }
                    }

                    if (!backup) backupTimerRunning = false;

                    lastIntakeArtifactState = current;
                })
                .setIsDone(() -> false);
    }
    public Command autoIndexWhileIntakingAUTO() {
        return new LambdaCommand()
                .setUpdate(() -> {
                    if (intakeLockedByFullness) return;
                    if (IntakeRoller.mode != IntakeRoller.intakeMode.FORWARD) return;

                    boolean current = SpindexerSensors.INSTANCE.beamBreakSensedArtifact();



                    // Primary: beam break
                    if (current && !lastIntakeArtifactState) {
                        Spindexer.INSTANCE.calcNewPos();
                    }

                    lastIntakeArtifactState = current;
                })
                .setIsDone(() -> false);
    }

    private void triggerSpindexing() {
        spindexer.nextChamber().schedule();
        backupTimerRunning = false;
    }

    private int settlingTicks = 0;
    private static final int SETTLE_TICKS = 5;

    private ElapsedTime reverseDelayTimer = new ElapsedTime();
    private boolean waitingToReverse = false;
    public Command updateFullnessStateAndStopIfFull() {
        return new LambdaCommand()
                .setStart(() -> {
                    lastFull = false;
                    settlingTicks = 0;
                })
                .setUpdate(() -> {
                    if (Spindexer.INSTANCE.isLaunching) return;
                    boolean full = SpindexerSensors.INSTANCE.isSpindexerFull();

                    if (full && !lastFull && !intakeLockedByFullness) {
                        intakeLockedByFullness = true;
                        reverseDelayTimer.reset();
                        waitingToReverse = true;
                    }

                    if (waitingToReverse && reverseDelayTimer.seconds() > 0.5) {
                        IntakeRoller.setRev();
                        waitingToReverse = false;
                    }

                    if (intakeLockedByFullness && !full && !spindexer.isMoving) {
                        settlingTicks++;
                        if (settlingTicks >= SETTLE_TICKS) {
                            intakeLockedByFullness = false;
                            if (IntakeRoller.INSTANCE.notOff()) {
                                IntakeRoller.setFor();
                            }
                        }
                    } else {
                        settlingTicks = 0;
                    }

                    lastFull = full;
                })
                .setIsDone(() -> false);
    }
    public Command updateFullnessStateAndStopIfFullAuto() {
        return new LambdaCommand()
                .setStart(() -> {
                    lastFull = false;
                    settlingTicks = 0;
                })
                .setUpdate(() -> {
                    if (Spindexer.INSTANCE.isLaunching) return;
                    boolean full = SpindexerSensors.INSTANCE.isSpindexerFull();

                    if (full && !lastFull && !intakeLockedByFullness) {
                        intakeLockedByFullness = true;
                        reverseDelayTimer.reset();
                        waitingToReverse = true;
                    }

                    if (waitingToReverse) {
                        IntakeRoller.setRev();
                        waitingToReverse = false;
                    }

                    if (intakeLockedByFullness && !full && !spindexer.isMoving) {
                        settlingTicks++;
                        if (settlingTicks >= SETTLE_TICKS) {
                            intakeLockedByFullness = false;
                            if (IntakeRoller.INSTANCE.notOff()) {
                                IntakeRoller.setFor();
                            }
                        }
                    } else {
                        settlingTicks = 0;
                    }

                    lastFull = full;
                })
                .setIsDone(() -> false);
    }

    private Command spindexerNextChamberForMultiLaunch() {
        return new LambdaCommand()
                .setStart(() -> {


                    double currentPos = spindexer.spindexerControlSystem.getGoal().getPosition() ;
                    double snappedPos = ((Math.round(currentPos / spindexer.getChamberDelta()) + 1) * spindexer.getChamberDelta());


                    spindexer.spindexerControlSystem.setGoal(new KineticState(snappedPos , 0));
                })
                .setIsDone(() -> true)
                .requires(spindexer.spindexerControlSystem);
    }
    private Command spindexerNextChamberForMultiLaunchFast() {
        return new LambdaCommand()
                .setStart(() -> {


                    double currentPos = spindexer.spindexerControlSystem.getGoal().getPosition() ;
                    double snappedPos = ((Math.round(currentPos / spindexer.getChamberDelta()) + 3) * spindexer.getChamberDelta());


                    spindexer.spindexerControlSystem.setGoal(new KineticState(snappedPos , 0));
                })
                .setIsDone(() -> true)
                .requires(spindexer.spindexerControlSystem);
    }
    private Command spindexerNextChamberForMultiLaunchAuto() {
        return new LambdaCommand()
                .setStart(() -> {


                    double currentPos = spindexer.spindexerControlSystem.getGoal().getPosition() ;
                    double snappedPos = ((Math.round(currentPos / spindexer.getChamberDelta()) + 6) * spindexer.getChamberDelta());


                    spindexer.spindexerControlSystem.setGoal(new KineticState(snappedPos , 0));
                })
                .setIsDone(() -> true)
                .requires(spindexer.spindexerControlSystem);
    }

    public Command checkLaunch() {
        return new SequentialGroup(
                new RaceGroup(
                        new WaitUntil(() -> Launcher.INSTANCE.launcherState == Launcher.LauncherState.READY),
                        new Delay(1.0)
                ),
              delayLaunchAndSpin()
        );
    }


    private double delay(double d) {
        return 0.21 / (1 + Math.exp(-(38.43701 * d - 386.00285)));
    }
    public Command delayLaunchAndSpin() {
        return new SequentialGroup(
                new InstantCommand(() -> {
                    spindexer.isMoving = true;
                }),
                spindexer.launcherGateOpen(),
//                spindexer.alignToNearestChamber(),
                new Delay(GATE_BEFORE_TRIGGER_DELAY),
                spindexer.activateTrigger(),
                new Delay(GATE_BEFORE_TRIGGER_DELAY),
                spindexerNextChamberForMultiLaunchFast(),
                new Delay(1),
                spindexer.resetTrigger(),
                new InstantCommand(() -> {
                    spindexer.isMoving = false;
                    intakeLockedByFullness = false;
                    IntakeRoller.setFor();
                })
        ).addRequirements(spindexer, spindexer.spindexerControlSystem);
    }
    public Command triggerAndDelay(){
        return new SequentialGroup(
                spindexer.activateTrigger(),
                new Delay(GATE_BEFORE_TRIGGER_DELAY)
        );
    }
    public Command delayLaunchAndSpinAUTO() {
        return new SequentialGroup(
                new InstantCommand(() -> {
                    spindexer.isMoving = true;
                }),
//                spindexer.alignToNearestChamber(),
                /*new IfElseCommand(
                        () -> !Spindexer.INSTANCE.isGateOpen,
                        triggerAndDelay(),
                        new Delay(0)
                ),*/
                spindexerNextChamberForMultiLaunchAuto(),
                new Delay(1.2 ),
                new InstantCommand(() -> {
                    spindexer.isMoving = false;
                    IntakeRoller.setFor();
//                    spindexer.resetTrigger().start();
                    intakeLockedByFullness = false;
                })
        ).addRequirements(spindexer);
    }


    public Command delayLaunchAndSpinByDistance(double distanceToTarget) {
        if (distanceToTarget > 10) {
            return delayLaunchAndSpinAUTOFar();
        } else {
            return delayLaunchAndSpin();
        }
    }
    public Command delayLaunchAndSpinAUTOFar() {
        return new SequentialGroup(
                new InstantCommand(() -> {
                    spindexer.isMoving = true;
                }),
                spindexer.launcherGateOpen(),
                new Delay(GATE_BEFORE_TRIGGER_DELAY),
                spindexer.activateTrigger(),
                spindexerNextChamberForMultiLaunch(),
                new Delay(DELAY_BEFORE_SHOT_FAR),
                spindexerNextChamberForMultiLaunch(),
                new Delay(DELAY_BEFORE_SHOT_FAR),
                spindexerNextChamberForMultiLaunch(),
                new Delay(DELAY_BEFORE_SHOT_FAR*2),
                spindexerNextChamberForMultiLaunch(),
                spindexer.resetTrigger(),
                new InstantCommand(() -> {
                    spindexer.isMoving = false;
//                    spindexer.resetTrigger().start();
                    intakeLockedByFullness = false;
                    IntakeRoller.setFor();
                })
        ).addRequirements(spindexer);
    }

}
