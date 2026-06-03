package ru.psb.autotestframework.video;

import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.BeforeTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class VideoExtension implements BeforeTestExecutionCallback, AfterTestExecutionCallback {

    private static final ExtensionContext.Namespace NAMESPACE =
            ExtensionContext.Namespace.create(VideoExtension.class);

    private static final String RECORDER_KEY = "recorder";
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

    @Override
    public void beforeTestExecution(ExtensionContext context) throws Exception {
        VideoProperties properties =
                SpringExtension.getApplicationContext(context).getBean(VideoProperties.class);

        if (!properties.isEnabled()) {
            return;
        }

        String fileName = buildFileName(context);
        Path videoFile = Paths.get(properties.getFailedDir()).resolve(fileName + ".mp4");
        Path logFile = Paths.get(properties.getLogsDir()).resolve(fileName + ".log");

        VideoRecorder recorder = new VideoRecorder(properties, videoFile, logFile);
        recorder.start();

        store(context).put(RECORDER_KEY, recorder);
    }

    @Override
    public void afterTestExecution(ExtensionContext context) throws Exception {
        VideoRecorder recorder = store(context).get(RECORDER_KEY, VideoRecorder.class);

        if (recorder == null) {
            return;
        }

        boolean failed = context.getExecutionException().isPresent();
        recorder.stop(failed);
    }

    private ExtensionContext.Store store(ExtensionContext context) {
        return context.getStore(NAMESPACE);
    }

    private String buildFileName(ExtensionContext context) {
        return FORMATTER.format(LocalDateTime.now()) + "_"
                + context.getRequiredTestClass().getSimpleName() + "_"
                + context.getRequiredTestMethod().getName();
    }
}
