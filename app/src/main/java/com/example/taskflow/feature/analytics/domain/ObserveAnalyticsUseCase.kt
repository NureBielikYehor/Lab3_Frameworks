package com.example.taskflow.feature.analytics.domain

class ObserveAnalyticsUseCase(
    private val repository: AnalyticsRepository
) {
    operator fun invoke() = repository.observeAnalytics()
}
