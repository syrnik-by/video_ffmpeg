package ru.psb.autotestframework.video_by_screenshots;

import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.BeforeTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;

public class HeadlessVideoExtension implements BeforeTestExecutionCallback, AfterTestExecutionCallback {

    private static final ExtensionContext.Namespace NAMESPACE =
            ExtensionContext.Namespace.create(HeadlessVideoExtension.class);

    private static final String RECORDER_KEY = "recorder";
    private static final String FILE_NAME = "file_name";
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

    @Override
    public void beforeTestExecution(ExtensionContext context) {
        HeadlessVideoProperties properties =
                SpringExtension.getApplicationContext(context).getBean(HeadlessVideoProperties.class);

        if (!properties.isEnabled()) {
            return;
        }

        if (DriverHolder.getDriver() == null) {
            return;
        }

        String fileName = buildFileName(context);
        Path framesDir = Paths.get(properties.getFramesDir()).resolve(fileName);

        ScreenshotVideoRecorder recorder = new ScreenshotVideoRecorder(DriverHolder.getDriver(),
                framesDir,
                properties.getFps(),
                properties.getStartDelayMillis());
        recorder.start();

        store(context).put(RECORDER_KEY, recorder);
        store(context).put(FILE_NAME, fileName);
    }

    @Override
    public void afterTestExecution(ExtensionContext context) throws Exception {
        ScreenshotVideoRecorder recorder = store(context).get(RECORDER_KEY, ScreenshotVideoRecorder.class);
        String fileName = store(context).get(FILE_NAME, String.class);

        if (recorder == null || fileName == null) {
            return;
        }

        HeadlessVideoProperties properties =
                SpringExtension.getApplicationContext(context).getBean(HeadlessVideoProperties.class);


        try {
            recorder.stop();

            boolean failed = context.getExecutionException().isPresent();
            boolean hasFrames = recorder.getCaptureFrames() > 0;

            if (failed && hasFrames) {
                Path outputVideo = Paths.get(properties.getFailedDir()).resolve(fileName + ".mp4");
                Path logFile = Paths.get(properties.getLogsDir()).resolve(fileName + ".log");

                new VideoAssembler(properties).assemble(recorder.getFramesDir(), outputVideo, logFile);

                System.out.println("[HEADLESS-VIDEO] saved: " + outputVideo.toAbsolutePath());
            }
        } finally {
            deleteDirectoryQuietly(recorder.getFramesDir());
            store(context).remove(RECORDER_KEY);
            store(context).remove(FILE_NAME);
        }

    }

    private ExtensionContext.Store store(ExtensionContext context) {
        return context.getStore(NAMESPACE);
    }

    private String buildFileName(ExtensionContext context) {
        return FORMATTER.format(LocalDateTime.now()) + "_"
                + context.getRequiredTestClass().getSimpleName() + "_"
                + context.getRequiredTestMethod().getName();
    }

    private void deleteDirectoryQuietly(Path dir) {
        if (dir == null || !Files.exists(dir)) {
            return;
        }

        try {
            Files.walk(dir)
                    .sorted(Comparator.reverseOrder())
                    .forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        } catch (Exception ignored) {
                        }
                    });
        } catch (Exception ignored) {
        }
    }
}
