package com.example.nexum_cliente.ui.presenter.job_applications

import com.example.nexum_cliente.data.review.remote.payload.res.ReviewRes
import com.example.nexum_cliente.domain.model.JobApplication
import com.example.nexum_cliente.domain.model.JobOffer

data class JobApplicationsState(
    val isLoading: Boolean = false,
    val jobOffer: JobOffer? = null,
    val jobApplications: List<JobApplication> = emptyList(),
    val existingContractApplicationIds: Set<Long> = emptySet(),
    val selectedApplication: JobApplication? = null,
    val workerReviews: List<ReviewRes> = emptyList(),
    val isLoadingReviews: Boolean = false,
    val error: String? = null
)
