package ru.psb.autotestframework.video_by_screenshots;

import lombok.RequiredArgsConstructor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;

@RequiredArgsConstructor
public class VideoAssembler {

    private final HeadlessVideoProperties properties;

    public Path assemble(Path framesDir, Path outputVideo, Path logFile) {
        try {
            Files.createDirectories(outputVideo.getParent());
            Files.createDirectories(logFile.getParent());
        } catch (IOException e) {
            throw new RuntimeException("Cannot create output dirs", e);
        }

        List<String> command = List.of(
                properties.getFfmpegBinary(),
                "-y",
                "-framerate", String.valueOf(properties.getFps()),
                "-i", framesDir.resolve("frame-%05d.png").toAbsolutePath().toString(),
                "-codec:v", "libx264",
                "-pix_fmt", "yuv420p",
                outputVideo.toAbsolutePath().toString()
        );

        ProcessBuilder pb = new ProcessBuilder(command);
        pb.redirectOutput(ProcessBuilder.Redirect.DISCARD);
        pb.redirectError(logFile.toFile());

        try {
            Process process = pb.start();
            boolean finished = process.waitFor(properties.getStopTimeoutMillis(), TimeUnit.MILLISECONDS);

            if (!finished) {
                process.destroyForcibly();
                throw new RuntimeException("ffmpeg assembly timeout");
            }

            if (process.exitValue() != 0) {
                throw new RuntimeException("ffmpeg exited with code " + process.exitValue());
            }

            return outputVideo;
        } catch (Exception e) {
            throw new RuntimeException("cannot assemble video from frames", e);
        }
    }
}
