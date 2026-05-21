package com.example.taskflow.feature.analytics.data

import com.example.taskflow.core.model.AnalyticsReport
import com.example.taskflow.core.util.RequestLogger
import com.example.taskflow.feature.analytics.domain.AnalyticsRepository
import com.example.taskflow.feature.session.data.TaskFlowRemoteStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull

class AnalyticsRepositoryImpl(
    private val store: TaskFlowRemoteStore
) : AnalyticsRepository {
    override fun observeAnalytics(): Flow<AnalyticsReport> {
        RequestLogger.log("AnalyticsRepository.observeAnalytics")
        return store.analytics.filterNotNull()
    }
}
