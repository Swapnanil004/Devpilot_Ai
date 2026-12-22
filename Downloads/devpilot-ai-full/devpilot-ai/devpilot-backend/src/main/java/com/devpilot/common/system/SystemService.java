package com.devpilot.common.system;

import com.devpilot.common.system.dto.SystemInfo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class SystemService {

    private final String applicationName;

    public SystemService(@Value("${spring.application.name}") String applicationName) {
        this.applicationName = applicationName;
    }

    public SystemInfo info() {
        return new SystemInfo(applicationName, System.getProperty("java.specification.version"));
    }
}
