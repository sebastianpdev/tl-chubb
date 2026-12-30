package com.northgate.policies.shared;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

/** The unverified agent name sent in the X-Agent-Name header. */
public final class AgentName {

    public static final String HEADER = "X-Agent-Name";

    private AgentName() {
    }

    public static String parse(String header) {
        String name = header == null ? "" : decode(header).trim();
        if (name.length() < 2 || name.length() > 50) {
            throw new BusinessException(ErrorCode.AGENT_NAME_REQUIRED,
                    "Enter your agent name (2 to 50 characters).");
        }
        return name;
    }

    private static String decode(String header) {
        try {
            return URLDecoder.decode(header, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            return "";
        }
    }
}
