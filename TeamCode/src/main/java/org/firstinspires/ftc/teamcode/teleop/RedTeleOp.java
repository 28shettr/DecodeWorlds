package org.firstinspires.ftc.teamcode.teleop;



import com.qualcomm.robotcore.eventloop.opmode.TeleOp;


import org.firstinspires.ftc.teamcode.util.SavedData;

@TeleOp(name = "Red TeleOp", group = "0-Comp")
public class RedTeleOp extends BaseCompTeleOp {

    @Override
    protected SavedData.Alliance getTeleOpAlliance() {
        return SavedData.Alliance.RED;
    }
}