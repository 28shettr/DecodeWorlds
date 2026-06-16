package org.firstinspires.ftc.teamcode.subsystems;

import android.graphics.Color;

import com.qualcomm.robotcore.hardware.DigitalChannel;
import com.qualcomm.robotcore.hardware.DistanceSensor;
import com.qualcomm.robotcore.hardware.NormalizedColorSensor;
import com.qualcomm.robotcore.hardware.NormalizedRGBA;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

import dev.nextftc.core.subsystems.Subsystem;
import dev.nextftc.ftc.ActiveOpMode;

public class SpindexerSensors implements Subsystem {

    public static final SpindexerSensors INSTANCE = new SpindexerSensors();

    private SpindexerSensors() {}

    private static final double DISTANCE_THRESHOLD_CM = 3.6;
    private static final double STORAGE_DISTANCE_THRESHOLD_CM = 3.0;


    // States and Enums
    public enum DetectedColor {
        GREEN,
        PURPLE,
        UNKNOWN,
    }

    // Volatile cached values — written by background thread, read by main thread
    private volatile DetectedColor intakeColorCached   = DetectedColor.UNKNOWN;
    private volatile DetectedColor storageColorCached  = DetectedColor.UNKNOWN;
    private volatile DetectedColor launcherColorCached = DetectedColor.UNKNOWN;

    private volatile double intakeDistCached   = 999;
    private volatile double storageDistCached  = 999;
    private volatile double launcherDistCached = 999;

    // Public values — updated each tick from cache
    public DetectedColor intakeColor   = DetectedColor.UNKNOWN;
    public DetectedColor storageColor  = DetectedColor.UNKNOWN;
    public DetectedColor launcherColor = DetectedColor.UNKNOWN;

    double launcherDist;
    double intakeDist;
    double storageDist;

    public enum SensedArtifact {
        ARTIFACT,
        NOARTIFACT
    }

    public SensedArtifact beamBreakSensedArtifact  = SensedArtifact.NOARTIFACT;
    public SensedArtifact intakeSensedArtifact     = SensedArtifact.NOARTIFACT;
    public SensedArtifact storageSensedArtifact    = SensedArtifact.NOARTIFACT;
    public SensedArtifact launcherSensedArtifact   = SensedArtifact.NOARTIFACT;

    public enum SpindexerFullnessState {
        FULL,
        FILLING,
        NOTHING
    }
    public SpindexerFullnessState spindexerFull = SpindexerFullnessState.NOTHING;

    public boolean spindexerNotEmpty() {
        return spindexerFull != SpindexerFullnessState.NOTHING;
    }

    public boolean autoColorEnabled = true;

    public boolean beamBreakSensedArtifact() { return beamBreakSensedArtifact == SensedArtifact.ARTIFACT; }
    public boolean intakeChamberHasArtifact() { return intakeSensedArtifact == SensedArtifact.ARTIFACT; }
    public boolean storageHasArtifact() { return storageSensedArtifact == SensedArtifact.ARTIFACT; }
    public boolean launcherHasArtifact() { return launcherSensedArtifact == SensedArtifact.ARTIFACT; }

    private boolean isFull() {
        return intakeChamberHasArtifact() && storageHasArtifact() && launcherHasArtifact();
    }
    public boolean isSpindexerFull(){
        return spindexerFull == SpindexerFullnessState.FULL;
    }

    public boolean isEmpty() {
        return !intakeChamberHasArtifact() && !storageHasArtifact() && !launcherHasArtifact();
    }

    public int artifactCount() {
        int count = 0;
        count += intakeChamberHasArtifact() ? 1 : 0;
        count += storageHasArtifact() ? 1 : 0;
        count += launcherHasArtifact() ? 1 : 0;
        return count;
    }

    public boolean isMagneticLocked = false;

    public boolean beamBreakCheckIntake() {
        return beamBreakSensor.getState();
    }

    // Hardware
    public NormalizedColorSensor intakeChamberColorSensor;
    public DistanceSensor intakeChamberDistanceSensor;
    public NormalizedColorSensor launcherChamberColorSensor;
    public DistanceSensor launcherChamberDistanceSensor;
    public NormalizedColorSensor storageChamberColorSensor;
    public DistanceSensor storageChamberDistanceSensor;
    public DigitalChannel beamBreakSensor;
    public DigitalChannel magneticSensor;

    private Thread sensorThread;
    private final float[] hsv = new float[3];

    private DetectedColor readGreenPurple(NormalizedColorSensor sensor) {
        NormalizedRGBA c = sensor.getNormalizedColors();
        float[] hsv = new float[3];

        Color.RGBToHSV(
                (int)(c.red * 255),
                (int)(c.green * 255),
                (int)(c.blue * 255),
                hsv
        );

        float h = hsv[0];
        float s = hsv[1];

        if (s < 0.2) return DetectedColor.UNKNOWN;
        if (h >= 150 && h <= 185) return DetectedColor.GREEN;
        if (h >= 200 && h <= 250) return DetectedColor.PURPLE;

        return DetectedColor.UNKNOWN;
    }
    private void startSensorThread() {
        sensorThread = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    // Distance sensors — slowest, do these first
                    intakeDistCached   = intakeChamberDistanceSensor.getDistance(DistanceUnit.CM);
                    storageDistCached  = storageChamberDistanceSensor.getDistance(DistanceUnit.CM);
                    launcherDistCached = launcherChamberDistanceSensor.getDistance(DistanceUnit.CM);

                    // Color sensors — only read if something is close
                    intakeColorCached   = (intakeDistCached <= DISTANCE_THRESHOLD_CM)
                            ? readGreenPurple(intakeChamberColorSensor)   : DetectedColor.UNKNOWN;
                    storageColorCached  = (storageDistCached <= 3)
                            ? readGreenPurple(storageChamberColorSensor)  : DetectedColor.UNKNOWN;
                    launcherColorCached = (launcherDistCached <= DISTANCE_THRESHOLD_CM)
                            ? readGreenPurple(launcherChamberColorSensor) : DetectedColor.UNKNOWN;

                    // Give the I2C bus a brief rest between full scan cycles
                    Thread.sleep(50);

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt(); // exit cleanly
                } catch (Exception e) {
                    // keep last cached values, don't crash
                }
            }
        });
        sensorThread.setDaemon(true);
        sensorThread.start();
    }

    public double getLauncherDist() { return launcherDist; }
    public double getIntakeDist() { return intakeDist; }
    public double getStorageDist() { return storageDist; }

    @Override
    public void initialize() {
        intakeChamberColorSensor = ActiveOpMode.hardwareMap().get(NormalizedColorSensor.class, "intakeChamberSensor");
        intakeChamberColorSensor.setGain(4.0f);
        intakeChamberDistanceSensor = ActiveOpMode.hardwareMap().get(DistanceSensor.class, "intakeChamberSensor");

        beamBreakSensor = ActiveOpMode.hardwareMap().get(DigitalChannel.class, "beamBreak");
        beamBreakSensor.setMode(DigitalChannel.Mode.INPUT);

        magneticSensor = ActiveOpMode.hardwareMap().get(DigitalChannel.class, "magneticSensor");
        magneticSensor.setMode(DigitalChannel.Mode.INPUT);

        launcherChamberColorSensor = ActiveOpMode.hardwareMap().get(NormalizedColorSensor.class, "launcherChamberSensor");
        launcherChamberColorSensor.setGain(4.0f);
        launcherChamberDistanceSensor = ActiveOpMode.hardwareMap().get(DistanceSensor.class, "launcherChamberSensor");

        storageChamberColorSensor = ActiveOpMode.hardwareMap().get(NormalizedColorSensor.class, "storageChamberSensor");
        storageChamberColorSensor.setGain(4.0f);
        storageChamberDistanceSensor = ActiveOpMode.hardwareMap().get(DistanceSensor.class, "storageChamberSensor");


        if (sensorThread != null) {
            sensorThread.interrupt();
            sensorThread = null;
        }

        startSensorThread();
    }


    @Override
    public void periodic() {

        // Beam break & magnetic — digital reads, fast enough for main thread
        beamBreakSensedArtifact = beamBreakSensor.getState()
                ? SensedArtifact.ARTIFACT : SensedArtifact.NOARTIFACT;
        isMagneticLocked = !magneticSensor.getState();

        // Pull all I2C cached values from background thread — no blocking on main thread
        intakeDist   = intakeDistCached;
        storageDist  = storageDistCached;
        launcherDist = launcherDistCached;

        intakeColor   = intakeColorCached;
        storageColor  = storageColorCached;
        launcherColor = launcherColorCached;

        // Update artifact states from cached distances
        intakeSensedArtifact   = (intakeDist <= DISTANCE_THRESHOLD_CM)
                ? SensedArtifact.ARTIFACT : SensedArtifact.NOARTIFACT;
        storageSensedArtifact  = (storageDist <= STORAGE_DISTANCE_THRESHOLD_CM)
                ? SensedArtifact.ARTIFACT : SensedArtifact.NOARTIFACT;
        launcherSensedArtifact = (launcherDist <= DISTANCE_THRESHOLD_CM)
                ? SensedArtifact.ARTIFACT : SensedArtifact.NOARTIFACT;
        if (!Spindexer.INSTANCE.isMoving) {

            // Fullness state
            if (isFull()) spindexerFull = SpindexerFullnessState.FULL;
            else if (isEmpty()) spindexerFull = SpindexerFullnessState.NOTHING;
            else spindexerFull = SpindexerFullnessState.FILLING;

        }
        if (autoColorEnabled && !Turret.PINPOINT_LOST) {
            switch (artifactCount()) {
                case 0: RGBLight.INSTANCE.setRed(); break;
                case 1: RGBLight.INSTANCE.setYellow(); break;
                case 2: RGBLight.INSTANCE.setBlue(); break;
                case 3: RGBLight.INSTANCE.setGreen(); break;
            }
        }
    }
}