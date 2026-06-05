package com.pismo.accountledger.infra.handlers;

import java.time.OffsetDateTime;
import java.util.List;
import lombok.Builder;

@Builder
public record ApiError(
    OffsetDateTime timestamp, int status, String error, String message, List<String> details) {}
