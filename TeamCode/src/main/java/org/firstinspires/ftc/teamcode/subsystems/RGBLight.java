package org.firstinspires.ftc.teamcode.subsystems;

import dev.nextftc.core.commands.Command;
import dev.nextftc.core.commands.delays.Delay;
import dev.nextftc.core.commands.groups.SequentialGroup;
import dev.nextftc.core.commands.utility.InstantCommand;
import dev.nextftc.core.subsystems.Subsystem;
import dev.nextftc.hardware.impl.ServoEx;

public class RGBLight implements Subsystem {
    public static final RGBLight INSTANCE = new RGBLight();

    private final ServoEx rgbLight  = new ServoEx("rgbLight1");
    private final ServoEx rgbLight1 = new ServoEx("rgbLight2");

    private RGBLight() {}

    private double lastPos  = Double.NaN;
    private double lastPos1 = Double.NaN;
    private static final double THRESHOLD = 0.005;

    private void setPos(double pos) {
        if (Double.isNaN(lastPos) || Math.abs(pos - lastPos) > THRESHOLD) {
            rgbLight.setPosition(pos);
            lastPos = pos;
        }
    }

    private void setPos1(double pos) {
        if (Double.isNaN(lastPos1) || Math.abs(pos - lastPos1) > THRESHOLD) {
            rgbLight1.setPosition(pos);
            lastPos1 = pos;
        }
    }

    public void getPos()    { rgbLight.getPosition(); }

    public void setOff()    { setPos(0.0);  }
    public void setOff1()    { setPos1(0.0);  }

    public void setRed()    { setPos(0.28); }
    public void setRed1()   { setPos1(0.28); }
    public void setOrange() { setPos(0.33); }
    public void setYellow() { setPos(0.39); }
    public void setYellow1() { setPos1(0.39); }

    public void setSage()   { setPos(0.44); }
    public void setGreen()  { setPos(0.50); }
    public void setAzure()  { setPos1(0.56); }
    public void setBlue()   { setPos(0.61); }
    public void setIndigo() { setPos(0.67); }
    public void setViolet() { setPos1(0.72); }
    public void setWhite()  { setPos(1.0);  }
    public void setWhite1() { setPos1(1.0); }
    public Command pinpointWarning() {
        return new SequentialGroup(
                new InstantCommand(() -> { setYellow(); setYellow1(); }),
                new Delay(0.3),
                new InstantCommand(() -> { setOff(); setOff1(); }),
                new Delay(0.3),
                new InstantCommand(() -> { setYellow(); setYellow1(); }),
                new Delay(0.3),
                new InstantCommand(() -> { setOff(); setOff1(); })
        );
    }

    @Override
    public void initialize() {
        lastPos  = Double.NaN;
        lastPos1 = Double.NaN;
    }
}