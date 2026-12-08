package com.example.cattleinsurance.di

import com.example.cattleinsurance.repository.CampInchargeRepository
import com.example.cattleinsurance.repository.UnconfiguredCampInchargeRepository
import com.example.cattleinsurance.repository.LiveCampInchargeRepository
import com.example.cattleinsurance.repository.UnconfiguredOfficeAttenderRepository
import com.example.cattleinsurance.repository.UnconfiguredSeniorOfficerRepository
import com.example.cattleinsurance.repository.UnconfiguredCaseRepository
import com.example.cattleinsurance.repository.SeniorOfficerRepository

object ServiceLocator {

    @Volatile
    private var campInchargeRepo: CampInchargeRepository? = null

    @Volatile
    private var seniorOfficerRepo: SeniorOfficerRepository? = null

    @Volatile
    private var officeAttenderRepo: com.example.cattleinsurance.repository.OfficeAttenderRepository? = null

    @Volatile
    private var caseRepo: com.example.cattleinsurance.repository.ICaseRepository? = null

    @Volatile
    private var workflowRepo: com.example.cattleinsurance.repository.WorkflowRepository? = null

    fun getWorkflowRepository(): com.example.cattleinsurance.repository.WorkflowRepository {
        return workflowRepo ?: synchronized(this) {
            workflowRepo ?: com.example.cattleinsurance.repository.WorkflowRepository().also { workflowRepo = it }
        }
    }

    fun getCaseRepository(context: android.content.Context? = null): com.example.cattleinsurance.repository.ICaseRepository {
        return caseRepo ?: synchronized(this) {
            caseRepo ?: UnconfiguredCaseRepository.also { caseRepo = it }
        }
    }

    fun setCaseRepository(repository: com.example.cattleinsurance.repository.ICaseRepository) {
        caseRepo = repository
    }

    fun getCampInchargeRepository(): CampInchargeRepository {
        return campInchargeRepo ?: synchronized(this) {
            campInchargeRepo ?: LiveCampInchargeRepository().also { campInchargeRepo = it }
        }
    }

    fun setCampInchargeRepository(repository: CampInchargeRepository) {
        campInchargeRepo = repository
    }

    fun getSeniorOfficerRepository(): SeniorOfficerRepository {
        return seniorOfficerRepo ?: synchronized(this) {
            seniorOfficerRepo ?: UnconfiguredSeniorOfficerRepository.also { seniorOfficerRepo = it }
        }
    }

    fun setSeniorOfficerRepository(repository: SeniorOfficerRepository) {
        seniorOfficerRepo = repository
    }

    fun getOfficeAttenderRepository(): com.example.cattleinsurance.repository.OfficeAttenderRepository {
        return officeAttenderRepo ?: synchronized(this) {
            officeAttenderRepo ?: UnconfiguredOfficeAttenderRepository.also { officeAttenderRepo = it }
        }
    }

    fun setOfficeAttenderRepository(repository: com.example.cattleinsurance.repository.OfficeAttenderRepository) {
        officeAttenderRepo = repository
    }

    fun reset() {
        campInchargeRepo = null
        seniorOfficerRepo = null
        officeAttenderRepo = null
        caseRepo = null
        workflowRepo = null
    }
}
