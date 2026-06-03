package ru.psb.autotestframework.video_by_screenshots;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "headless-video")
public class HeadlessVideoProperties {
    private boolean enabled = true;
    private int fps = 12;
    private String ffmpegBinary = "ffmpeg";
    private String framesDir = "build/headless-videos/frames";
    private String failedDir = "build/headless-videos/failed";
    private String logsDir = "build/headless-videos/logs";
    private long startDelayMillis = 0;
    private long stopTimeoutMillis = 10000;
}
