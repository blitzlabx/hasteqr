package com.blitzlabx.hatseqr.domain.model

data class ScanRecord(
    val id: Long = 0L,
    val rawValue: String,
    val scanType: ScanType,
    val timestampMillis: Long
)

data class AppSettings(
    val hasCompletedOnboarding: Boolean = false,
    val hapticEnabled: Boolean = true,
    val beepEnabled: Boolean = false,
    val autoOpenUrls: Boolean = false,
    val saveHistory: Boolean = true,
    val autoCopy: Boolean = false
)
