package com.example.bikerentalapp.data.repository

import com.example.bikerentalapp.data.model.ProblemReport

object ProblemRepository {
    val reports = mutableListOf<ProblemReport>()

    fun add(report: ProblemReport) {
        reports.add(report)
    }
}

