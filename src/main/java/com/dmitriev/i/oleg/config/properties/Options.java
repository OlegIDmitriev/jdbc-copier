package com.dmitriev.i.oleg.config.properties;

import com.dmitriev.i.oleg.config.properties.model.CopyMode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@RequiredArgsConstructor
@ConfigurationProperties("options")
public class Options {
    private final String sourceTable;
    private final String targetTable;
    private final int batchSize;
    private final CopyMode copyMode;
}
