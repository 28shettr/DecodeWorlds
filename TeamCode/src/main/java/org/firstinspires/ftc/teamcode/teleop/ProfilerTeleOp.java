package org.firstinspires.ftc.teamcode.teleop;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.RobotLog;

import org.firstinspires.ftc.robotcore.internal.system.AppUtil;
import org.firstinspires.ftc.teamcode.util.SavedData;

import java.io.File;

import dev.nullftc.profiler.Profiler;
import dev.nullftc.profiler.entry.BasicProfilerEntryFactory;
import dev.nullftc.profiler.exporter.CSVProfilerExporter;

@Disabled
@TeleOp(name = "Profiler TeleOp", group = "1-Testing")
public class ProfilerTeleOp extends BaseCompTeleOp {

    private Profiler profiler;
    private File profilerFile;

    @Override
    protected SavedData.Alliance getTeleOpAlliance() {
        return SavedData.alliance;
    }

    @Override
    public void onInit() {
        File logsFolder = new File(AppUtil.FIRST_FOLDER, "logs");
        if (!logsFolder.exists()) logsFolder.mkdirs();
        profilerFile = new File(logsFolder, "profiler-" + System.currentTimeMillis() + ".csv");

        profiler = Profiler.builder()
                .factory(new BasicProfilerEntryFactory())
                .exporter(new CSVProfilerExporter(profilerFile))
                .build();

        super.onInit();
    }

    @Override
    public void onUpdate() {
        profiler.start("Loop");
        super.onUpdate();
        profiler.end("Loop");
    }

    @Override
    public void onStop() {
        super.stop();
        if (profiler != null) {
            RobotLog.i("Exporting profiler to: " + profilerFile.getAbsolutePath());
            Thread exportThread = new Thread(() -> {
                try {
                    profiler.export();
                    profiler.shutdown();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
            exportThread.setDaemon(true);
            exportThread.start();
        }
    }
}