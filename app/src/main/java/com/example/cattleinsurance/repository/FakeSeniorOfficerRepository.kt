package com.example.cattleinsurance.repository

import com.example.cattleinsurance.model.*

class FakeSeniorOfficerRepository : SeniorOfficerRepository {

    private var selectedCampName = "Hulikere camp"

    private val campsAndVillages = mutableListOf(
        CampVillageOption("C1", "Hulikere camp", isCamp = true, isSelected = true),
        CampVillageOption("C2", "All camps", isCamp = true, isSelected = false),
        CampVillageOption("V1", "Hulikere village", isCamp = false, isSelected = false),
        CampVillageOption("V2", "All villages", isCamp = false, isSelected = false)
    )

    private val caseActivities = mutableListOf(
        CaseActivityItem(
            id = "ACT-1",
            activityType = "SUBMITTED",
            timeText = "10:45 AM",
            caseNumber = "Case #HK-0248",
            farmerName = "Lakshmi",
            subtitle = "Submitted for officer review",
            campName = "Hulikere camp"
        ),
        CaseActivityItem(
            id = "ACT-2",
            activityType = "REEXAMINATION",
            timeText = "10:20 AM",
            caseNumber = "Case #HK-0231",
            farmerName = "Ramesh",
            subtitle = "Additional examination requested",
            campName = "Hulikere camp"
        ),
        CaseActivityItem(
            id = "ACT-3",
            activityType = "FINAL_DECISION",
            timeText = "9:55 AM",
            caseNumber = "Case #HK-0226",
            farmerName = "Gowramma",
            subtitle = "Case approved and completed",
            campName = "Hulikere camp"
        )
    )

    private val requestsList = mutableListOf(
        SeniorOfficerCaseItem(
            caseId = "CASE-24521",
            farmerName = "Ramesh H.",
            farmerId = "FRM-000148",
            mobile = "+91 98765 43210",
            village = "Hulikere, Mandya",
            cattleTag = "KA-45217",
            animalType = "Jersey Cross • Female",
            category = "Postmortem",
            status = "Approved",
            statusText = "Forwarded by Camp Incharge",
            updatedTime = "Updated today, 10:30 AM",
            campName = "Hulikere"
        ),
        SeniorOfficerCaseItem(
            caseId = "CASE-24517",
            farmerName = "Savitha Naik",
            farmerId = "FRM-000152",
            mobile = "+91 98450 11223",
            village = "Hulikere",
            cattleTag = "KA-45218",
            animalType = "HF Cross • Female",
            category = "Re-examination",
            status = "Pending",
            statusText = "Report received",
            updatedTime = "Updated today, 10:30 AM",
            campName = "Hulikere"
        ),
        SeniorOfficerCaseItem(
            caseId = "CASE-24509",
            farmerName = "Manjunath K.",
            farmerId = "FRM-000136",
            mobile = "+91 97312 44556",
            village = "Hulikere",
            cattleTag = "KA-45219",
            animalType = "Jersey Cross • Female",
            category = "Enrollment",
            status = "Declined",
            statusText = "Forwarded by Camp Incharge",
            updatedTime = "Updated today, 10:30 AM",
            campName = "Hulikere"
        )
    )

    private val myTasksList = mutableListOf(
        SeniorOfficerCaseItem(
            caseId = "CASE-24521",
            farmerName = "Ramesh H.",
            farmerId = "FRM-000148",
            mobile = "+91 98765 43210",
            village = "Hulikere, Mandya",
            cattleTag = "KA-45217",
            animalType = "Jersey Cross • Female",
            category = "Postmortem",
            status = "Assigned",
            statusText = "Assigned for decision",
            updatedTime = "Updated today, 10:30 AM",
            campName = "Hulikere"
        ),
        SeniorOfficerCaseItem(
            caseId = "CASE-24517",
            farmerName = "Savitha Naik",
            farmerId = "FRM-000152",
            mobile = "+91 98450 11223",
            village = "Hulikere",
            cattleTag = "KA-45218",
            animalType = "HF Cross • Female",
            category = "Re-examination",
            status = "In progress",
            statusText = "Under re-examination",
            updatedTime = "Updated today, 10:30 AM",
            campName = "Hulikere"
        ),
        SeniorOfficerCaseItem(
            caseId = "CASE-24509",
            farmerName = "Manjunath K.",
            farmerId = "FRM-000136",
            mobile = "+91 97312 44556",
            village = "Hulikere",
            cattleTag = "KA-45219",
            animalType = "Jersey Cross • Female",
            category = "Enrollment",
            status = "Completed",
            statusText = "Final decision recorded",
            updatedTime = "Updated today, 10:30 AM",
            campName = "Hulikere"
        )
    )

    private val farmersList = mutableListOf(
        FarmerRecord(
            farmerId = "FRM-000148",
            name = "Ramesh H.",
            registeredDate = "12 Oct 2026",
            mobile = "+91 98765 43210",
            village = "Hulikere",
            address = "Near village market",
            locationCoords = "12.52° N, 76.90° E",
            cattleCount = 4,
            casesCount = 3,
            pendingCasesCount = 1,
            inProgressCasesCount = 1,
            completedCasesCount = 1,
            statusSummary = "1 pending",
            livestockList = listOf(
                LivestockItem("KA-45217", "Jersey cross", "4 years 2 months"),
                LivestockItem("KA-45218", "HF cross", "3 years")
            ),
            caseHistoryList = listOf(
                FarmerCaseSummary("CASE-24521", "Postmortem • KA-45217", "KA-45217", "Pending decision"),
                FarmerCaseSummary("CASE-24210", "Treatment • KA-45218", "KA-45218", "In progress"),
                FarmerCaseSummary("CASE-23841", "Enrollment • KA-45219", "KA-45219", "Completed")
            )
        ),
        FarmerRecord(
            farmerId = "FRM-000152",
            name = "Savitha Naik",
            registeredDate = "15 Sep 2026",
            mobile = "+91 98450 11223",
            village = "Hulikere",
            address = "Main Street, Hulikere",
            locationCoords = "12.53° N, 76.91° E",
            cattleCount = 3,
            casesCount = 2,
            pendingCasesCount = 0,
            inProgressCasesCount = 1,
            completedCasesCount = 1,
            statusSummary = "1 in progress",
            livestockList = listOf(
                LivestockItem("KA-45220", "Jersey cross", "3 years 6 months")
            ),
            caseHistoryList = listOf(
                FarmerCaseSummary("CASE-24517", "Re-examination • KA-45220", "KA-45220", "In progress")
            )
        ),
        FarmerRecord(
            farmerId = "FRM-000136",
            name = "Manjunath K.",
            registeredDate = "01 Aug 2026",
            mobile = "+91 97312 44556",
            village = "Hulikere",
            address = "Temple Road, Hulikere",
            locationCoords = "12.51° N, 76.89° E",
            cattleCount = 6,
            casesCount = 4,
            pendingCasesCount = 0,
            inProgressCasesCount = 0,
            completedCasesCount = 4,
            statusSummary = "All completed",
            livestockList = listOf(
                LivestockItem("KA-45221", "HF cross", "5 years")
            ),
            caseHistoryList = listOf(
                FarmerCaseSummary("CASE-24509", "Enrollment • KA-45221", "KA-45221", "Completed")
            )
        ),
        FarmerRecord(
            farmerId = "FRM-000127",
            name = "Lakshmi S.",
            registeredDate = "20 Jul 2026",
            mobile = "+91 96112 77889",
            village = "Hulikere",
            address = "Near Dairy Coop, Hulikere",
            locationCoords = "12.52° N, 76.92° E",
            cattleCount = 2,
            casesCount = 1,
            pendingCasesCount = 0,
            inProgressCasesCount = 0,
            completedCasesCount = 1,
            statusSummary = "All completed",
            livestockList = listOf(
                LivestockItem("KA-45222", "Jersey cross", "2 years 8 months")
            ),
            caseHistoryList = listOf(
                FarmerCaseSummary("CASE-24100", "Treatment • KA-45222", "KA-45222", "Completed")
            )
        )
    )

    private val timelineMap = mutableMapOf<String, MutableList<TimelineEvent>>(
        "CASE-24521" to mutableListOf(
            TimelineEvent("T1", "20 Nov · 10:00 AM", "Final decision · Approved", "Kavitha, Head Officer · Approval remarks saved."),
            TimelineEvent("T2", "20 Nov · 10:00 AM", "Farmer notified", "SMS and in-app message delivered to Ramesh H."),
            TimelineEvent("T3", "20 Nov · 9:45 AM", "Updated report verified", "Kavitha verified RE-0068 and supporting evidence."),
            TimelineEvent("T4", "20 Nov · 9:15 AM", "Re-examination report received", "Dr. Anitha uploaded the updated report and 3 images."),
            TimelineEvent("T5", "18 Nov · 11:20 AM", "Re-examination requested", "Kavitha requested date clarification and supporting images."),
            TimelineEvent("T6", "18 Nov · 10:30 AM", "Forwarded for final decision", "Ganesh, Camp Incharge, recommended approval."),
            TimelineEvent("T7", "17 Nov · 4:00 PM", "Examination completed", "Dr. Anitha submitted the examination report."),
            TimelineEvent("T8", "16 Nov · 9:30 AM", "Case submitted", "Field Agent Suresh submitted the postmortem claim.")
        )
    )

    override fun getDashboardData(): UiState<SeniorOfficerDashboardModel> {
        val heatmap = getDiseaseHeatmap("Foot-and-mouth disease")
        val heatmapData = if (heatmap is UiState.Success) heatmap.data else DiseaseHeatmapData()

        val model = SeniorOfficerDashboardModel(
            campInfo = CampInfo(name = selectedCampName),
            overviewStats = OverviewStats(),
            todayActivitySummary = TodayActivitySummary(),
            heatmapData = heatmapData,
            areaDiseaseDetails = AreaDiseaseDetails(
                diseaseName = heatmapData.diseaseName,
                areaName = heatmapData.highSeverityArea,
                affectedFarmers = heatmapData.highSeverityAffectedFarmers,
                relatedCases = heatmapData.highSeverityRelatedCases,
                recentFarmers = listOf(
                    AffectedFarmerSummary("Nanjunda H.", 2, 1),
                    AffectedFarmerSummary("Shivanna M.", 3, 2),
                    AffectedFarmerSummary("Bhagya S.", 1, 1)
                )
            )
        )
        return UiState.Success(model)
    }

    override fun getDiseaseHeatmap(diseaseName: String): UiState<DiseaseHeatmapData> {
        val hotspots = DiseaseHeatmapMockData.getHotspotsForDisease(diseaseName)
        val affectedFarmers = hotspots.sumOf { it.affectedFarmersCount }
        val totalCases = hotspots.sumOf { it.caseCount }
        val highestHotspot = hotspots.maxByOrNull { it.caseCount } ?: hotspots.first()

        val mapAreas = hotspots.mapIndexed { idx, h ->
            HeatmapAreaPoint(
                areaId = "A${idx + 1}",
                areaName = h.villageName,
                latitude = h.latitude,
                longitude = h.longitude,
                radiusMeters = if (h.severity == "HIGH") 700.0 else if (h.severity == "MODERATE") 500.0 else 350.0,
                severity = h.severity,
                affectedFarmers = h.affectedFarmersCount,
                affectedLivestock = h.caseCount + 2,
                relatedCases = h.caseCount,
                activeCases = (h.caseCount * 0.6).toInt(),
                completedCases = (h.caseCount * 0.4).toInt(),
                lastReported = h.reportedDate,
                notes = "Recorded via veterinarian examination finding."
            )
        }

        val data = DiseaseHeatmapData(
            diseaseName = diseaseName,
            selectedCamp = selectedCampName,
            timeRange = "Last 30 days",
            affectedAreasCount = hotspots.size,
            affectedFarmersCount = affectedFarmers,
            totalCasesCount = totalCases,
            highSeverityArea = highestHotspot.villageName,
            highSeverityAffectedFarmers = highestHotspot.affectedFarmersCount,
            highSeverityRelatedCases = highestHotspot.caseCount,
            hotspots = hotspots,
            mapAreas = mapAreas
        )
        return UiState.Success(data)
    }

    override fun getCaseActivities(filter: String): UiState<List<CaseActivityItem>> {
        val filtered = when (filter.lowercase()) {
            "submitted" -> caseActivities.filter { it.activityType == "SUBMITTED" }
            "re-examination" -> caseActivities.filter { it.activityType == "REEXAMINATION" }
            "final decisions" -> caseActivities.filter { it.activityType == "FINAL_DECISION" }
            else -> caseActivities
        }
        return UiState.Success(filtered)
    }

    override fun getAreaDiseaseDetails(): UiState<AreaDiseaseDetails> {
        val details = AreaDiseaseDetails(
            recentFarmers = listOf(
                AffectedFarmerSummary("Nanjunda H.", 2, 1),
                AffectedFarmerSummary("Shivanna M.", 3, 2),
                AffectedFarmerSummary("Bhagya S.", 1, 1)
            )
        )
        return UiState.Success(details)
    }

    override fun getRequests(filter: String, query: String): UiState<List<SeniorOfficerCaseItem>> {
        var list = requestsList.toList()
        if (filter != "All") {
            list = list.filter { it.status.equals(filter, true) }
        }
        if (query.isNotBlank()) {
            list = list.filter {
                it.caseId.contains(query, true) || it.farmerName.contains(query, true)
            }
        }
        return UiState.Success(list)
    }

    override fun getMyTasks(filter: String, query: String): UiState<List<SeniorOfficerCaseItem>> {
        var list = myTasksList.toList()
        if (filter != "All") {
            list = list.filter { it.status.equals(filter, true) }
        }
        if (query.isNotBlank()) {
            list = list.filter {
                it.caseId.contains(query, true) || it.farmerName.contains(query, true)
            }
        }
        return UiState.Success(list)
    }

    override fun getCaseReview(caseId: String): UiState<CaseReviewDetails> {
        val review = CaseReviewDetails(caseId = caseId)
        return UiState.Success(review)
    }

    override fun getCaseDocuments(caseId: String): UiState<List<CaseDocumentItem>> {
        val docs = listOf(
            CaseDocumentItem("1", "Postmortem report.pdf", "PDF • 1.8 MB", "Verified", true),
            CaseDocumentItem("2", "Examination photos", "6 images • 4.2 MB", "Uploaded", false),
            CaseDocumentItem("3", "Insurance policy.pdf", "PDF • 920 KB", "Verified", true),
            CaseDocumentItem("4", "Farmer identity.pdf", "PDF • 480 KB", "Verified", true)
        )
        return UiState.Success(docs)
    }

    override fun updateCaseInformation(
        caseId: String,
        mobile: String,
        village: String,
        category: String,
        notes: String,
        reason: String
    ): UiState<Boolean> {
        return UiState.Success(true)
    }

    override fun requestReexamination(
        caseId: String,
        vetName: String,
        reason: String,
        instructions: String,
        dueDate: String
    ): UiState<ReexaminationDetails> {
        val details = ReexaminationDetails(
            caseId = caseId,
            assignedVet = vetName,
            dueDate = dueDate,
            instructions = instructions
        )
        return UiState.Success(details)
    }

    override fun getReexaminationReport(caseId: String): UiState<ReexaminationDetails> {
        return UiState.Success(ReexaminationDetails(caseId = caseId))
    }

    override fun approveCase(caseId: String, remarks: String, notifyFarmer: Boolean): UiState<Boolean> {
        val events = timelineMap.getOrPut(caseId) { mutableListOf() }
        events.add(
            0,
            TimelineEvent(
                id = "EVT-${System.currentTimeMillis()}",
                timestamp = "Today · Just now",
                title = "Final decision · Approved",
                description = "Kavitha, Head Officer · $remarks"
            )
        )
        return UiState.Success(true)
    }

    override fun rejectCase(
        caseId: String,
        reason: String,
        remarks: String,
        notifyFarmer: Boolean
    ): UiState<Boolean> {
        val events = timelineMap.getOrPut(caseId) { mutableListOf() }
        events.add(
            0,
            TimelineEvent(
                id = "EVT-${System.currentTimeMillis()}",
                timestamp = "Today · Just now",
                title = "Final decision · Rejected",
                description = "Reason: $reason. $remarks"
            )
        )
        return UiState.Success(true)
    }

    override fun getCaseHistory(caseId: String): UiState<List<TimelineEvent>> {
        val list = timelineMap[caseId] ?: timelineMap["CASE-24521"] ?: emptyList()
        return UiState.Success(list)
    }

    override fun getFarmers(query: String): UiState<List<FarmerRecord>> {
        var list = farmersList.toList()
        if (query.isNotBlank()) {
            list = list.filter {
                it.name.contains(query, true) ||
                        it.farmerId.contains(query, true) ||
                        it.mobile.contains(query, true)
            }
        }
        return UiState.Success(list)
    }

    override fun getFarmerDetails(farmerId: String): UiState<FarmerRecord> {
        val farmer = farmersList.firstOrNull { it.farmerId.equals(farmerId, true) }
            ?: farmersList.first()
        return UiState.Success(farmer)
    }

    override fun registerFarmer(
        name: String,
        mobile: String,
        village: String,
        address: String,
        location: String,
        livestockCount: Int,
        consent: Boolean
    ): UiState<Boolean> {
        val newFarmer = FarmerRecord(
            farmerId = "FRM-000${farmersList.size + 150}",
            name = name,
            registeredDate = "30 Nov 2026",
            mobile = mobile,
            village = village,
            address = address,
            locationCoords = location,
            cattleCount = livestockCount,
            casesCount = 0,
            pendingCasesCount = 0,
            inProgressCasesCount = 0,
            completedCasesCount = 0,
            statusSummary = "No active cases"
        )
        farmersList.add(0, newFarmer)
        return UiState.Success(true)
    }

    override fun getCampsAndVillages(): UiState<List<CampVillageOption>> {
        return UiState.Success(campsAndVillages)
    }

    override fun getVeterinarians(): UiState<List<VeterinarianOption>> {
        val vets = listOf(
            VeterinarianOption("vet-uuid-101", "Dr. Anitha", "VET-LIC-8821", "contract"),
            VeterinarianOption("vet-uuid-102", "Dr. Suresh P.", "VET-LIC-4412", "permanent"),
            VeterinarianOption("vet-uuid-103", "Dr. Kumar V.", "VET-LIC-1092", "contract")
        )
        return UiState.Success(vets)
    }

    override fun selectCampOrVillage(id: String): UiState<Boolean> {
        campsAndVillages.forEachIndexed { idx, item ->
            val matches = item.id == id
            campsAndVillages[idx] = item.copy(isSelected = matches)
            if (matches) {
                selectedCampName = item.name
            }
        }
        return UiState.Success(true)
    }

    override fun getSelectedCampName(): String = selectedCampName
}
