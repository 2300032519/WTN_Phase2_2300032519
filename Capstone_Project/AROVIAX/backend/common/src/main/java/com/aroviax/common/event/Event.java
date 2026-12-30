package com.aroviax.common.event;

import java.util.Map;
/** Carries identifiers and short, non-clinical text only. */
public record Event(String id, String type, Long userId, String message, Map<String, String> data) {}
