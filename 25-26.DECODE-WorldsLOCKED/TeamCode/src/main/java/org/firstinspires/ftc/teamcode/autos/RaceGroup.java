package org.firstinspires.ftc.teamcode.autos;

import dev.nextftc.core.commands.Command;
import dev.nextftc.core.commands.groups.ParallelGroup;

public class RaceGroup extends ParallelGroup {


    public RaceGroup(Command... commands){
        super(commands);
    }
    double originalSize;
    @Override
    public void start(){
        originalSize= getChildren().size();
        super.start();
    }

    @Override
    public boolean isDone(){
        return originalSize> getChildren().size();
    }
}