package org.firstinspires.ftc.teamcode.subsystems;

import com.pedropathing.geometry.Pose;

import org.firstinspires.ftc.teamcode.util.SavedData;

import dev.nextftc.core.subsystems.Subsystem;
import dev.nextftc.extensions.pedro.PedroComponent;
import dev.nextftc.hardware.impl.ServoEx;
import dev.nextftc.hardware.positionable.ServoGroup;

public class Turret implements Subsystem {

    public static double distance;
    public static final Turret INSTANCE = new Turret();
    private Turret() {}

    private final ServoEx leftTurretServo = new ServoEx("leftTurretServo");
    private final ServoEx rightTurretServo = new ServoEx("rightTurretServo" );
    private final ServoGroup turretServos = new ServoGroup(leftTurretServo, rightTurretServo);

    public double getLeftTurretServo(){
        return leftTurretServo.getPosition();
    }

    public static double targetTurretAng = 0.0;

    private static final double TURRET_MIN_DEG = -170;
    private static final double TURRET_MAX_DEG =  170;

    private final double GEAR_RATIO = 0.9923076923;
    private final double SERVO_RANGE = /*323.49*/ 326; // try 326

    private final double TILT_POS = 0;

    public static boolean AUTO_AIM = true;
    public static boolean PINPOINT_LOST = false;
    private boolean pinpointWarningSent = false;

    private Pose lastKnownPose = new Pose(0, 0, 0);

    //Red pose values

    public Pose exactGoal = new Pose(144, 144);
    public Pose goal = new Pose(144,144);
    public static Pose resetPose = new Pose(8.3,7.8,Math.toRadians(180));
    private final double linearFactor = (1.0 +2.0/90.0);

    private double turretAngleToServo(double angle){
        return (-angle * linearFactor ) * (GEAR_RATIO / SERVO_RANGE) + 0.50 ; //
    }



    public void setPose(SavedData.Alliance alliance) {
        if (alliance == SavedData.Alliance.RED) {
            goal = new Pose(142.62, 141.88);
            exactGoal = new Pose(144, 144);
            resetPose = new Pose(8.3, 7.8, Math.toRadians(180));
        } else if (alliance == SavedData.Alliance.BLUE) {
            goal = new Pose(9.2, 141.88);
            exactGoal = new Pose(144,144).mirror();
            resetPose = new Pose(8.3, 7.8, Math.toRadians(180)).mirror();
        }
    }

    public void disableAutoAim(){
        AUTO_AIM = false;
    }
    public void enableAutoAim(){
        AUTO_AIM = true;
    }
    public void overideTeleOp(){
        disableAutoAim();
        setTurretAngle(0);
    }

    public void enableAutoAimTeleOp(){
        enableAutoAim();
        setTurretAngle(targetTurretAng);
    }

    public void setTurretAngle(double bruh){
        targetTurretAng = bruh;
    }

    private boolean isPoseValid(Pose pose) {
        return !(pose.getX() == 0 && pose.getY() == 0 && pose.getHeading() == 0);
    }

        public void turretLoop() {
            Pose currentPose = PedroComponent.follower().getPose();

            if (isPoseValid(currentPose)) {
                lastKnownPose = currentPose;
                PINPOINT_LOST = false;
            } else {
                PINPOINT_LOST = true;
                currentPose = lastKnownPose;
            }

            double dx = goal.getX() - currentPose.getX();
            double dy = goal.getY() - currentPose.getY();

            double goalFieldDeg = Math.toDegrees(Math.atan2(dy, dx));
            double headingDeg = Math.toDegrees(currentPose.getHeading());

            // turret relative to robot forward 0 degree facing to goal side
            double desired = normalizeAngle(goalFieldDeg - headingDeg);

            targetTurretAng = clamp(desired, TURRET_MIN_DEG, TURRET_MAX_DEG);
        }

    public void turretAuto(Pose p) {

        double xPose = p.getPose().getX();
        double yPose = p.getPose().getY();
        double heading = p.getPose().getHeading();


        double dx = goal.getX() - xPose;
        double dy = goal.getY() - yPose;

        double goalFieldDeg = Math.toDegrees(Math.atan2(dy, dx));
        double headingDeg = Math.toDegrees(heading);

        // turret relative to robot forward 0 degree facing to goal side
        double desired = normalizeAngle(goalFieldDeg - headingDeg);

        targetTurretAng = clamp(desired, TURRET_MIN_DEG, TURRET_MAX_DEG);

    }
    static double clamp(double value, double lo, double hi) {
        return Math.max(lo, Math.min(hi, value));
    }

    public double normalizeAngle(double angDeg) {
        double ang = angDeg % 360.0;
        if (ang > 180.0)  ang -= 360.0;
        if (ang < -180.0) ang += 360.0;
        return ang;
    }

    private void distanceCalc(){
        Pose pose = PINPOINT_LOST ? lastKnownPose : PedroComponent.follower().getPose();
        distance = Math.hypot(exactGoal.getX()-pose.getX(), exactGoal.getY()-pose.getY())/12;
    }

    private void update(){
        turretServos.setPosition(
                clamp(turretAngleToServo(targetTurretAng), turretAngleToServo(TURRET_MAX_DEG), turretAngleToServo(TURRET_MIN_DEG))
        );
    }

    @Override
    public void periodic() {
        distanceCalc();

        if (AUTO_AIM) {
            turretLoop();
        }
        if (PINPOINT_LOST && !pinpointWarningSent) {
            RGBLight.INSTANCE.pinpointWarning().schedule();
            pinpointWarningSent = true;
        } else if (!PINPOINT_LOST) {
            pinpointWarningSent = false;
        }


        update();

    }

}