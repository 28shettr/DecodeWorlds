package org.firstinspires.ftc.teamcode.util;

public class ControllerCurves {

    private ControllerCurves() {}

    private static double speedMulti = 1;

    // Small deadband to kill drift
    public static double deadband(double x) {
        double db = 0.04;

        if (Math.abs(x) < db) return 0.0;

        return Math.copySign(
                (Math.abs(x) - db) / (1.0 - db),
                x
        );
    }

    // Very gentle cubic (mostly linear)
    public static double curve(double x) {
        x = deadband(x);
        return (0.8 * x + 0.2 * x * x * x) * speedMulti;
    }
}