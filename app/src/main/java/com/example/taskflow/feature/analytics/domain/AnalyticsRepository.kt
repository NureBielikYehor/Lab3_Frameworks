package com.example.taskflow.feature.analytics.domain

import com.example.taskflow.core.model.AnalyticsReport
import kotlinx.coroutines.flow.Flow

interface AnalyticsRepository {
    fun observeAnalytics(): Flow<AnalyticsReport>
}
