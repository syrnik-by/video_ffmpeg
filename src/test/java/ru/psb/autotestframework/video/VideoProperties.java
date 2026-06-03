package ru.psb.autotestframework.video;

import lombok.Data;
import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@Getter
@ConfigurationProperties(prefix = "video")
public class VideoProperties {
    private boolean enabled = true;
    private String ffmpegBinary = "ffmpeg";
    private String display = ":10.0";
    private String size = "1920x1080";
    private int fps = 12;
    private String failedDir = "build/videos/failed";
    private String logsDir = "build/videos/logs";
    private long stopTimeoutMillis = 5000;
    private boolean keepPassed = false;
}
