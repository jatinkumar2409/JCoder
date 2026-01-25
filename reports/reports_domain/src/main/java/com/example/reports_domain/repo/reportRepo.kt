package com.example.reports_domain.repo

import com.example.utils.dataModels.Result
import com.example.utils.dtos.ReportDTO

interface reportRepo {
    suspend fun submitReport(token : String , report : ReportDTO) : Result<Boolean>
}