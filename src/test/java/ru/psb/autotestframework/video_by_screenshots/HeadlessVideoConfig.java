package ru.psb.autotestframework.video_by_screenshots;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(HeadlessVideoProperties.class)
public class HeadlessVideoConfig {
}
