package com.resumeanalyzer.dto;

import java.util.List;

/** Alternative phrasings for one resume bullet. */
public record BulletRewriteResponse(List<String> rewrites) {}
