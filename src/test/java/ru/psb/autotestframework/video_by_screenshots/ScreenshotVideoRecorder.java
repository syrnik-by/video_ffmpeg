package ru.psb.autotestframework.video_by_screenshots;

import lombok.RequiredArgsConstructor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

@RequiredArgsConstructor
public class ScreenshotVideoRecorder {

    private final WebDriver driver;
    private final Path framesDir;
    private final int fps;
    private final long startDelayMillis;

    private final AtomicInteger frameCounter = new AtomicInteger(0);
    private ScheduledExecutorService scheduler;
    private ScheduledFuture<?> captureTask;

    public void start() {
        try {
            Files.createDirectories(framesDir);
        } catch (IOException e) {
            throw new RuntimeException("Cannot read frames dir: " + framesDir, e);
        }

        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "headless-video-recorder");
            t.setDaemon(true);
            return t;
        });

        long periodMillis = 1000L / fps;

        captureTask = scheduler.scheduleAtFixedRate(this::captureFrame,
                startDelayMillis,
                periodMillis,
                TimeUnit.MILLISECONDS);
    }

    private void captureFrame() {
        try {
            if (!(driver instanceof TakesScreenshot)) {
                return;
            }

            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            String fileName = String.format("frame-%05d.png", frameCounter.incrementAndGet());
            Path target = framesDir.resolve(fileName);

            Files.copy(src.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception ignored) {

        }
    }

    public void stop() {
        if (captureTask != null) {
            captureTask.cancel(false);
        }
        if (scheduler != null) {
            scheduler.shutdownNow();
        }
    }

    public int getCaptureFrames() {
        return frameCounter.get();
    }

    public Path getFramesDir() {
        return framesDir;
    }
}
