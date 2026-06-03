package ru.psb.autotestframework.video;

import lombok.RequiredArgsConstructor;

import java.io.BufferedWriter;
import java.io.OutputStreamWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;

@RequiredArgsConstructor
public class VideoRecorder {

    private final VideoProperties properties;
    private final Path videoFile;
    private final Path logFile;

    private Process process;
    private BufferedWriter writer;

    public void start() {
        if (!properties.isEnabled()) {
            return;
        }

        try {
            Files.createDirectories(videoFile.getParent());
            Files.createDirectories(logFile.getParent());

            ProcessBuilder pb = new ProcessBuilder(buildCommand());
            pb.redirectOutput(ProcessBuilder.Redirect.DISCARD);
            pb.redirectError(logFile.toFile());

            process = pb.start();
            writer = new BufferedWriter(new OutputStreamWriter(process.getOutputStream()));

            Thread.sleep(700);
        } catch (Exception e) {
            throw new RuntimeException("Cannot start ffmpeg", e);
        }
    }

    private List<String> buildCommand() {
        return List.of(
                properties.getFfmpegBinary(),
                "-y",
                "-video_size", properties.getSize(),
                "-framerate", String.valueOf(properties.getFps()),
                "-f", "x11grab",
                "-i", properties.getDisplay(),
                "-codec:v", "libx264",
                "-preset", "ultrafast",
                "-pix_fmt", "yuv420p",
                videoFile.toAbsolutePath().toString()
        );
    }

    public void stop(boolean keep) {
        if (!properties.isEnabled()) {
            return;
        }

        try {
            if (process != null && process.isAlive()) {
                writer.write("q");
                writer.newLine();
                writer.flush();

                boolean finished = process.waitFor(properties.getStopTimeoutMillis(), TimeUnit.MILLISECONDS);
                if (!finished && process.isAlive()) {
                    process.destroy();
                }
            }

            if (Files.exists(videoFile) && !keep && !properties.isKeepPassed()) {
                Files.deleteIfExists(videoFile);
            }
        } catch (Exception e) {
            throw new RuntimeException("Cannot stop ffmpeg", e);
        }
    }
}
