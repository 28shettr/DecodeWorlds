package org.firstinspires.ftc.teamcode.subsystems;

import com.pedropathing.ftc.FTCCoordinates;
import com.pedropathing.geometry.PedroCoordinates;
import com.pedropathing.geometry.Pose;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.teamcode.util.SavedData;

import java.util.List;

import dev.nextftc.core.commands.Command;
import dev.nextftc.core.commands.utility.LambdaCommand;
import dev.nextftc.core.subsystems.Subsystem;
import dev.nextftc.extensions.pedro.PedroComponent;
import dev.nextftc.ftc.ActiveOpMode;

public class Limelight implements Subsystem {

    private Limelight() {}

    public static final Limelight INSTANCE = new Limelight();

    Limelight3A limelight;

    private final ElapsedTime relocalizationTimer = new ElapsedTime();
    private static final double RELOCALIZATION_INTERVAL = 10;
    private static final double MAX_DRIFT = 144;
    private static final double MAX_VELOCITY = 5.0;
    private boolean instantReset = false;

    public void setInstantReset(boolean x){
        instantReset = x;
    }

    public Command getPatternID() {
        return new LambdaCommand()
                .setStart(() -> {
                    limelight.setPollRateHz(100);
                    limelight.pipelineSwitch(3);
                    limelight.start();
                })
                .setUpdate(() -> {
                    LLResult result = limelight.getLatestResult();
                    if (result == null) return;
                    List<LLResultTypes.FiducialResult> fiducialResults = result.getFiducialResults();
                    for (LLResultTypes.FiducialResult fr : fiducialResults) {
                        if (fiducialResults.isEmpty()) return;
                        if (fr.getFiducialId() != 24 && fr.getFiducialId() != 20) {
                            SavedData.patternID = fr.getFiducialId();
                            limelight.stop();
                        }
                    }
                }).setIsDone(() -> SavedData.patternID == 21 || SavedData.patternID == 22 || SavedData.patternID == 23);
    }

    public void startLimelight(int pollRate, int pipeline) {
        limelight.setPollRateHz(pollRate);
        limelight.pipelineSwitch(pipeline);
        limelight.start();
        relocalizationTimer.reset();
    }

    public void updateFollowerPoseFromLimelight() {

        LLResult result = limelight.getLatestResult();
        if (result == null || !result.isValid()) return;


        Pose3D botpose = result.getBotpose();
        Pose3D botposeMT2 = result.getBotpose_MT2();
        if (botpose == null) return;

        double rawX = botpose.getPosition().x;
        double rawY = botpose.getPosition().y;
        double inchX = rawY / DistanceUnit.mPerInch;
        double inchY = -(rawX) / DistanceUnit.mPerInch;
        double heading = botpose.getOrientation().getYaw(AngleUnit.DEGREES) - 90;


        double pedroX = inchX + 72;
        double pedroY = inchY + 72;
        Pose pedroPose = new Pose(pedroX, pedroY, Math.toRadians(heading));



        if (instantReset) {
            instantReset = false;
            PedroComponent.follower().setPose(pedroPose);
            relocalizationTimer.reset();
            return;
        }

        /*if (relocalizationTimer.seconds() < RELOCALIZATION_INTERVAL) return;

        double velocity = PedroComponent.follower().getVelocity().getMagnitude();
        if (velocity > MAX_VELOCITY) return;

        Pose current = PedroComponent.follower().getPose();
        double driftX = Math.abs(current.getX() - inchX);
        double driftY = Math.abs(current.getY() - inchY);

        if (driftX < MAX_DRIFT && driftY < MAX_DRIFT) {
            PedroComponent.follower().setPose(pedroPose);
        }*/

        relocalizationTimer.reset();
    }

    @Override
    public void initialize() {
        limelight = ActiveOpMode.hardwareMap().get(Limelight3A.class, "Limelight");
    }
}