package org.firstinspires.ftc.teamcode.util;

import dev.nextftc.control.KineticState;
import dev.nextftc.control.feedback.FeedbackElement;
import dev.nextftc.control.feedback.FeedbackType;

/**
 * A one-directional Bang Bang controller for flywheels/launchers.
 * Only outputs full power or zero — never reverses.
 * Designed for systems where velocity is negative (reversed motor group).
 */
public class LauncherBangBang implements FeedbackElement {

    private final FeedbackType feedbackType;
    private final double power;
    private final double hysteresis;

    /**
     * @param feedbackType VELOCITY for flywheels
     * @param power the power to output when below target (use negative for reversed motors)
     * @param hysteresis deadband — how close to target before coasting
     */
    public LauncherBangBang(FeedbackType feedbackType, double power, double hysteresis) {
        this.feedbackType = feedbackType;
        this.power = power;
        this.hysteresis = hysteresis;
    }

    @Override
    public double calculate(KineticState error) {
        double feedbackError = (feedbackType == FeedbackType.POSITION)
                ? error.getPosition()
                : error.getVelocity();

        // error is goal - measured
        // goal = -900, measured = -850 → error = -50 (too slow, need more power)
        // goal = -900, measured = -950 → error = +50 (too fast, coast)

        if (feedbackError < -hysteresis) {
            // too slow — full power
            return power;
        } else {
            // at speed or above — coast (let feedforward hold it)
            return 0.0;
        }
    }

    @Override
    public void reset() {
        // nothing to reset
    }
}