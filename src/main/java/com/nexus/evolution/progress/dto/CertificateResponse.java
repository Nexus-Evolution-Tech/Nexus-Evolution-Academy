package com.nexus.evolution.progress.dto;

import java.time.LocalDateTime;

public record CertificateResponse(
    Long id,
    String code,
    LocalDateTime issuedAt,
    String pdfUrl
) {}