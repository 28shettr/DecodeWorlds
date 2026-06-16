package org.firstinspires.ftc.teamcode.autos.paths;

import com.pedropathing.geometry.BezierCurve;
import com.pedropathing.geometry.BezierLine;
import com.pedropathing.geometry.Pose;
import com.pedropathing.paths.PathChain;

import org.firstinspires.ftc.teamcode.util.SavedData;

import dev.nextftc.extensions.pedro.PedroComponent;

public class PathsAndPoses {

    private final SavedData.Alliance alliance;

    public PathsAndPoses(SavedData.Alliance alliance) {
        this.alliance = alliance;
    }

    /*------------------------------------------------
        MIRROR SYSTEM
     ------------------------------------------------*/

    public Pose pose(Pose redPose) {
        if (alliance == SavedData.Alliance.BLUE) {
            return redPose.mirror();
        }
        return redPose;
    }

    private BezierLine line(Pose a, Pose b) {
        return new BezierLine(pose(a), pose(b));
    }

    private BezierCurve curve(Pose a, Pose b, Pose c) {
        return new BezierCurve(pose(a), pose(b), pose(c));
    }


    /*------------------------------------------------
        FAR AUTO POSES (RED ONLY)
     ------------------------------------------------*/

    public Pose farStart = new Pose(85.83, 8.72, Math.toRadians(90));
    public Pose farAfterStart = new Pose(85.83, 16, Math.toRadians(90));
    public Pose farPreloadLaunch = new Pose(85.83, 15.30, Math.toRadians(90));
    public Pose beforeParkSpikePickupStart = new Pose(78.61, 30.31); //TODO : Why no direction
    public Pose parkSpikePickupStart = new Pose(99, 37, Math.toRadians(0));
    //129.5
    public Pose parkSpikePickupEnd = new Pose(132, 37, Math.toRadians(0));
    public Pose farLaunch = new Pose(86, 17, Math.toRadians(0)); //TODO : What is this position
    public Pose loadingZonePickupStart = new Pose(126, 17.99, Math.toRadians(0));
    public Pose loadingZonePickupEnd = new Pose(128.6, 8.59, Math.toRadians(-15.2));
    public Pose farLeave = new Pose(85.83, 30, Math.toRadians(0));

    //NEAR POSES

    public Pose nearStart = new Pose(113.72, 134.80, Math.toRadians(180));
    public Pose nearAfterStart = new Pose(103, 103.82, Math.toRadians(135));
    public Pose afterNearPreloadLaunch = new Pose(96, 84.94, Math.toRadians(0));
    public Pose nearPreloadLaunch = new Pose(95, 84.94, Math.toRadians(0));
    public Pose midSpikeControlPoint = new Pose(99.23, 74.9);
    public Pose midSpikeControlPointFar = new Pose(77.67, 66.59);
    public Pose midSpikePickupStart = new Pose(96.5, 60, Math.toRadians(0));
    public Pose midSpikePickupStartForFarAuto = new Pose(74.39, 66.75);
    public Pose midSpikePickupEnd = new Pose(128, 60, Math.toRadians(0));
    public Pose nearMidSpikeLaunch = new Pose(90, 84.94, Math.toRadians(0));
    public Pose beforeGateOpen = new Pose(106, 77.62); 
    public Pose gateOpen = new Pose(130, 75, Math.toRadians(90));
    public Pose beforeGatePickup = new Pose(90.81, 64.92);
    public Pose gatePickup = new Pose(131.2, 59.32, Math.toRadians(35));
    public Pose intakeGatePickupOtherTwo = new Pose(132, 52, Math.toRadians(66.4));
    public Pose intakeGatePickupThird = new Pose(132, 55, Math.toRadians(66.4));
    public Pose depotSpikePickupStart = new Pose(81.30, 87.04);
    public Pose depotSpikePickupEnd = new Pose(125.75, 83.94, Math.toRadians(0));
    public Pose nearDepotSpikeLaunch = new Pose(90, 84.94, Math.toRadians(0));
    public Pose beforeParkSpikePickupStartForNearAuto = new Pose(77.03, 36.22); 
    //why no parkSpikePickupEnd
    public Pose nearLeave = new Pose(119, 73.62, Math.toRadians(-90));
    public Pose nearLeaveAutoRaceGroupControl = new Pose(78.85, 126.70);
    public Pose nearLeaveAutoRaceGroup = new Pose(93.5, 115, Math.toRadians(0));
    public Pose nearLeaveShort = new Pose(112.48, 85.04, Math.toRadians(-90));

    // -------------- FAR AUTO PATHS ------------------

    public PathChain farStart_To_farPreloadLaunch() {
        return PedroComponent.follower().pathBuilder()
                .addPath(line(farStart, farPreloadLaunch))
                .setLinearHeadingInterpolation(
                        pose(farStart).getHeading(),
                        pose(farPreloadLaunch).getHeading()
                )
                .build();
    }

    public PathChain farPreloadLaunch_To_parkSpikePickupStart(){
        return PedroComponent.follower().pathBuilder()
                .addPath(curve(farPreloadLaunch, beforeParkSpikePickupStart, parkSpikePickupStart))
                .setLinearHeadingInterpolation(
                        pose(farPreloadLaunch).getHeading(),
                        pose(parkSpikePickupStart).getHeading()
                ).build();
    }
    public PathChain farStart_To_parkSpikePickupStart(){
        return PedroComponent.follower().pathBuilder()
                .addPath(curve(farStart, beforeParkSpikePickupStart, parkSpikePickupStart))
                .setConstantHeadingInterpolation(
                        pose(parkSpikePickupStart).getHeading()
                ).build();
    }

    public PathChain farPreloadLaunch_To_midSpikePickupStart(){
        return PedroComponent.follower().pathBuilder()
                .addPath(curve(farLaunch, midSpikeControlPointFar, midSpikePickupStart))
                .setConstantHeadingInterpolation(
                        pose(midSpikePickupStart).getHeading()
                ).build();
    }
    public PathChain parkSpikePickupStart_To_parkSpikePickupEnd() {
        return PedroComponent.follower().pathBuilder()
                .addPath(line(parkSpikePickupStart, parkSpikePickupEnd))
                .setConstantHeadingInterpolation(
                        pose(parkSpikePickupStart).getHeading()
                )
                .build();
    }

    public PathChain parkSpikePickupEnd_To_farLaunch() {
        return PedroComponent.follower().pathBuilder()
                .addPath(line(parkSpikePickupEnd, farLaunch))
                .setLinearHeadingInterpolation(
                        pose(parkSpikePickupEnd).getHeading(),
                        pose(farLaunch).getHeading()
                )
                .build();
    }
    public PathChain farLaunch_To_loadingZonePickupStart() {
        return PedroComponent.follower().pathBuilder()
                .addPath(line(farLaunch, loadingZonePickupStart))
                .setLinearHeadingInterpolation(
                        pose(farLaunch).getHeading(),
                        pose(loadingZonePickupStart).getHeading()
                )
                .build();
    }

    public PathChain loadingZonePickupStart_To_loadingZonePickupEnd() {
        return PedroComponent.follower().pathBuilder()
                .addPath(line(loadingZonePickupStart, loadingZonePickupEnd))
                .setLinearHeadingInterpolation(
                        pose(loadingZonePickupStart).getHeading(),
                        pose(loadingZonePickupEnd).getHeading()
                )
                .build();
    }



    public PathChain loadingZonePickupEnd_To_farLaunch() {
        return PedroComponent.follower().pathBuilder()
                .addPath(line(loadingZonePickupEnd, farLaunch))
                .setLinearHeadingInterpolation(
                        pose(loadingZonePickupEnd).getHeading(),
                        pose(farLaunch).getHeading()
                )
                .build();
    }

    public PathChain farPreloadLaunch_To_parkSpikePickupEnd() {
        return PedroComponent.follower().pathBuilder()
                .addPath(curve(farPreloadLaunch, beforeParkSpikePickupStart, parkSpikePickupEnd))
                .setTangentHeadingInterpolation()
                .build();
    }

    public PathChain parkSpikePickupEnd_To_farPreloadLaunch() {
        return PedroComponent.follower().pathBuilder()
                .addPath(curve(parkSpikePickupEnd, beforeParkSpikePickupStart, farPreloadLaunch))
                .setLinearHeadingInterpolation(
                        pose(parkSpikePickupEnd).getHeading(),
                        pose(farPreloadLaunch).getHeading()
                )
                .build();
    }

    public PathChain nearLaunch_To_parkSpikePickupStart(){
        return PedroComponent.follower().pathBuilder()
                .addPath(curve(nearPreloadLaunch, beforeParkSpikePickupStartForNearAuto, parkSpikePickupStart))
                .setConstantHeadingInterpolation(
                        pose(nearPreloadLaunch).getHeading()
                )
                .build();
    }


    public PathChain nearLaunch_To_parkSpikePickupEnd(){
        return PedroComponent.follower().pathBuilder()
                .addPath(curve(nearPreloadLaunch, beforeParkSpikePickupStartForNearAuto, parkSpikePickupEnd))
                .setConstantHeadingInterpolation(
                        pose(nearPreloadLaunch).getHeading()
                )
                .build();
    }

    public PathChain parkSpikePickupEnd_To_nearLaunch(){
        return PedroComponent.follower().pathBuilder()
                .addPath(curve(parkSpikePickupEnd, beforeParkSpikePickupStartForNearAuto, nearPreloadLaunch))
                .setConstantHeadingInterpolation(
                        pose(parkSpikePickupEnd).getHeading()
                )
                .build();
    }
     public PathChain farLaunch_To_farLeave(){
        return PedroComponent.follower().pathBuilder()
                .addPath(line(farLaunch, farLeave))
                .setConstantHeadingInterpolation(
                        pose(farLaunch).getHeading()
                )
                .build();
    }

    public PathChain currentPose_to_farLeave(){
        return PedroComponent.follower().pathBuilder()
                .addPath(line(PedroComponent.follower().getPose(), farLeave))
                .setLinearHeadingInterpolation(
                        PedroComponent.follower().getHeading(),
                        pose(farLeave).getHeading()
                )
                .build();
    }


    /*------------------------------------------------
        NEAR AUTO PATHS
     ------------------------------------------------*/
    public PathChain nearStart_To_nearPreloadLaunch() {
        return PedroComponent.follower().pathBuilder()
                .addPath(line(nearStart, nearAfterStart))
                .setLinearHeadingInterpolation(
                        pose(nearStart).getHeading(),
                        pose(nearAfterStart).getHeading()
                )
                .addPath(line(nearAfterStart, nearPreloadLaunch))
                .setConstantHeadingInterpolation(
                        pose(nearPreloadLaunch).getHeading()
                )
                .build();
    }

    public PathChain nearPreloadLaunch_To_midSpikePickupEnd() {
        return PedroComponent.follower().pathBuilder()
                .addPath(curve(nearPreloadLaunch, midSpikeControlPoint, midSpikePickupStart))
                .setConstantHeadingInterpolation( // TODO: Should be Tangential to get best path
                        pose(nearPreloadLaunch).getHeading()
                )
                .addPath(line(midSpikePickupStart, midSpikePickupEnd))
                .setTangentHeadingInterpolation( //TODO: What is this?
                )
                .build();
    }
    public PathChain nearStart_To_NearAfterStart() {
        return PedroComponent.follower().pathBuilder()
                .addPath(line(nearStart, nearAfterStart))
                .setLinearHeadingInterpolation(
                        pose(nearStart).getHeading(),
                        pose(nearAfterStart).getHeading()
                )
                .build();
    }

    public PathChain nearAfterStart_To_nearLaunch() {
        return PedroComponent.follower().pathBuilder()
                .addPath(line(nearAfterStart, nearPreloadLaunch))
                .setLinearHeadingInterpolation(
                        pose(nearAfterStart).getHeading(),
                        pose(nearPreloadLaunch).getHeading()
                )
                .build();
    }

    public PathChain nearStart_To_nearLaunch(){
        return PedroComponent.follower().pathBuilder()
                .addPath(line(nearStart, nearPreloadLaunch))
                .setLinearHeadingInterpolation(
                        pose(nearStart).getHeading(),
                        pose(nearPreloadLaunch).getHeading()
                )
                .build();
    }

    public PathChain nearLaunch_To_depotSpikePickupEnd() {
        return PedroComponent.follower().pathBuilder()
                .addPath(line(nearPreloadLaunch, depotSpikePickupEnd)) //TODO: Why no depotSpikePickupStart
                .setConstantHeadingInterpolation(
                        pose(nearPreloadLaunch).getHeading()
                )
                .build();
    }

    public PathChain depotSpikePickupEnd_To_gateOpen(){
        return PedroComponent.follower().pathBuilder()
                .addPath(curve(depotSpikePickupEnd, beforeGateOpen, gateOpen))
                .setLinearHeadingInterpolation(
                        pose(depotSpikePickupEnd).getHeading(),
                        pose(gateOpen).getHeading(),
                        0.5
                )
                .build();
    }

    public PathChain depotSpikePickupEnd_To_nearLaunch(){ //TODO: Should be nearDepotSpikeLaunch
        return PedroComponent.follower().pathBuilder()
                .addPath(line(depotSpikePickupEnd, nearPreloadLaunch))
                .setLinearHeadingInterpolation(
                        pose(depotSpikePickupEnd).getHeading(),
                        pose(nearPreloadLaunch).getHeading()
                )
                .build();
    }

    public PathChain depotSpikePickupEnd_To_nearLeave(){ //TODO: Should be nearDepotSpikeLaunch
        return PedroComponent.follower().pathBuilder()
                .addPath(curve(depotSpikePickupEnd, nearLeaveAutoRaceGroupControl, nearLeaveAutoRaceGroup))
                .setLinearHeadingInterpolation(
                        pose(depotSpikePickupEnd).getHeading(),
                        pose(nearLeaveAutoRaceGroup).getHeading()
                )
                .build();
    }

    public PathChain gateOpen_To_nearLaunch() {
        return PedroComponent.follower().pathBuilder()
                .addPath(line(gateOpen, nearPreloadLaunch))
                .setLinearHeadingInterpolation(
                        pose(gateOpen).getHeading(),
                        pose(nearPreloadLaunch).getHeading()
                )
                .build();
    }

    public PathChain nearLaunch_To_midSpikePickupStart(){
        return PedroComponent.follower().pathBuilder()
                .addPath(curve(nearPreloadLaunch, midSpikeControlPoint, midSpikePickupStart))
                .setLinearHeadingInterpolation(
                        pose(nearPreloadLaunch).getHeading(),
                        pose(midSpikePickupStart).getHeading()
                )
                .build();
    }

    public PathChain midSpikePickupStart_To_midSpikePickupEnd() {
        return PedroComponent.follower().pathBuilder()
                .addPath(line(midSpikePickupStart, midSpikePickupEnd))
                .setConstantHeadingInterpolation(
                        pose(midSpikePickupStart).getHeading()
                )
                .build();
    }

    public PathChain midSpikePickupEnd_To_farLaunch() {
        return PedroComponent.follower().pathBuilder()
                .addPath(curve(midSpikePickupEnd, midSpikeControlPoint, farLaunch))
                .setConstantHeadingInterpolation(
                        pose(farLaunch).getHeading()
                )
                .build();
    }
    public PathChain farLaunch_To_midSpikePickupEnd() {
        return PedroComponent.follower().pathBuilder()
                .addPath(curve(farLaunch, midSpikePickupStartForFarAuto, midSpikePickupEnd))
                .setConstantHeadingInterpolation(
                        pose(farLaunch).getHeading()
                )
                .build();
    }

    public PathChain midSpikeEnd_To_nearLaunch() { //TODO : Should be nearMidSpikeLaunch
        return PedroComponent.follower().pathBuilder()
                .addPath(curve(midSpikePickupEnd, midSpikeControlPoint, nearPreloadLaunch))
                .setLinearHeadingInterpolation(
                        pose(midSpikePickupEnd).getHeading(),
                        pose(nearPreloadLaunch).getHeading()
                )
                .build();
    }

    public PathChain nearLaunch_To_gatePickup() {
        return PedroComponent.follower().pathBuilder()
                .addPath(curve(nearPreloadLaunch, beforeGatePickup, gatePickup))
                .setLinearHeadingInterpolation(
                        pose(nearPreloadLaunch).getHeading(),
                        pose(gatePickup).getHeading()
                )

                .build();
    }

    public PathChain gatePickup_To_intakeGatePickupOtherTwo(){
        return PedroComponent.follower().pathBuilder()
                .addPath(line(gatePickup, intakeGatePickupOtherTwo))
                .setLinearHeadingInterpolation(
                        pose(gatePickup).getHeading(),
                        pose(intakeGatePickupOtherTwo).getHeading()
                )
                .build();
    }

    public PathChain intakeGatePickupOtherTwo_To_intakeGatePickupThird(){
        return PedroComponent.follower().pathBuilder()
                .addPath(line(intakeGatePickupOtherTwo, intakeGatePickupThird))
                .setLinearHeadingInterpolation(
                        pose(intakeGatePickupOtherTwo).getHeading(),
                        pose(intakeGatePickupThird).getHeading()
                )
                .build();
    }

    public PathChain gatePickup_To_nearLaunch(){
        return PedroComponent.follower().pathBuilder()
                .addPath(curve(intakeGatePickupThird, beforeGatePickup, nearPreloadLaunch))
                .setLinearHeadingInterpolation(
                        pose(intakeGatePickupThird).getHeading(),
                        pose(nearPreloadLaunch).getHeading()
                )
                .build();
    }
    public PathChain midSpikePickupEnd_To_nearLeave() {
        return PedroComponent.follower().pathBuilder()
                .addPath(line(midSpikePickupEnd, nearLeave))
                .setLinearHeadingInterpolation(
                        pose(midSpikePickupEnd).getHeading(),
                        pose(nearLeave).getHeading()
                )
                .build();
    }
    public PathChain nearLaunch_to_nearLeave(){
        return PedroComponent.follower().pathBuilder()
                .addPath(line(nearPreloadLaunch, nearLeave))
                .setLinearHeadingInterpolation(
                        pose(nearPreloadLaunch).getHeading(),
                        pose(nearLeave).getHeading()
                )
                .build();
    }

    public PathChain currentPose_to_nearLeave(){
        return PedroComponent.follower().pathBuilder()
                .addPath(line(PedroComponent.follower().getPose(), nearLeaveAutoRaceGroup))
                .setLinearHeadingInterpolation(
                        PedroComponent.follower().getHeading(),
                        pose(nearLeaveAutoRaceGroup).getHeading()
                )
                .build();
    }


}