package org.firstinspires.ftc.teamcode.util;

import org.firstinspires.ftc.teamcode.subsystems.IntakeRoller;
import org.firstinspires.ftc.teamcode.subsystems.IntakeSpindexerGroup;
import org.firstinspires.ftc.teamcode.subsystems.Launcher;
import org.firstinspires.ftc.teamcode.subsystems.LauncherGroup;
import org.firstinspires.ftc.teamcode.subsystems.LauncherHood;
import org.firstinspires.ftc.teamcode.subsystems.Limelight;
import org.firstinspires.ftc.teamcode.subsystems.RGBLight;
import org.firstinspires.ftc.teamcode.subsystems.Spindexer;
import org.firstinspires.ftc.teamcode.subsystems.SpindexerSensors;
import org.firstinspires.ftc.teamcode.subsystems.Tilt;
import org.firstinspires.ftc.teamcode.subsystems.Turret;

import dev.nextftc.core.components.SubsystemComponent;

public class RobotSubsystems {

    public static SubsystemComponent all() {
        return new SubsystemComponent(
                IntakeSpindexerGroup.INSTANCE,
                Turret.INSTANCE,
                Tilt.INSTANCE,
                LauncherGroup.INSTANCE,
                RGBLight.INSTANCE,
                Limelight.INSTANCE
        );
    }

    public static  SubsystemComponent launcher() {
        return new SubsystemComponent(
                Launcher.INSTANCE,
                LauncherHood.INSTANCE,
                Turret.INSTANCE,
                IntakeSpindexerGroup.INSTANCE
        );
    }
}