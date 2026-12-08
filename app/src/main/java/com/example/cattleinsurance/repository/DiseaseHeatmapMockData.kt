package com.example.cattleinsurance.repository

import com.example.cattleinsurance.model.DiseaseHotspotPoint

object DiseaseHeatmapMockData {

    val demoDiseases = listOf(
        "Foot-and-mouth disease",
        "Lumpy skin disease",
        "Mastitis",
        "Black quarter",
        "Haemorrhagic septicaemia"
    )

    fun getHotspotsForDisease(diseaseName: String): List<DiseaseHotspotPoint> {
        return when (diseaseName) {
            "Lumpy skin disease" -> listOf(
                // Ramanagara & Channapatna cluster
                DiseaseHotspotPoint("D2", "Lumpy skin disease", "CAMP-02", "Ramanagara North", 12.7230, 77.2810, 22, 15, "HIGH", "18 Nov 2026"),
                DiseaseHotspotPoint("D2", "Lumpy skin disease", "CAMP-02", "Ramanagara East", 12.7245, 77.2835, 18, 12, "HIGH", "18 Nov 2026"),
                DiseaseHotspotPoint("D2", "Lumpy skin disease", "CAMP-02", "Ramanagara West", 12.7212, 77.2780, 14, 9, "HIGH", "17 Nov 2026"),
                DiseaseHotspotPoint("D2", "Lumpy skin disease", "CAMP-02", "Ramanagara South", 12.7190, 77.2795, 12, 8, "MODERATE", "16 Nov 2026"),
                DiseaseHotspotPoint("D2", "Lumpy skin disease", "CAMP-02", "Channapatna", 12.6518, 77.2089, 9, 7, "MODERATE", "15 Nov 2026"),
                DiseaseHotspotPoint("D2", "Lumpy skin disease", "CAMP-02", "Channapatna Rural", 12.6540, 77.2120, 7, 5, "MODERATE", "14 Nov 2026"),
                DiseaseHotspotPoint("D2", "Lumpy skin disease", "CAMP-02", "Kanakapura", 12.5482, 77.4208, 3, 2, "LOW", "10 Nov 2026")
            )

            "Mastitis" -> listOf(
                // Hassan Dairy cluster
                DiseaseHotspotPoint("D3", "Mastitis", "CAMP-03", "Hassan Dairy Zone", 13.0082, 76.1018, 25, 18, "HIGH", "20 Nov 2026"),
                DiseaseHotspotPoint("D3", "Mastitis", "CAMP-03", "Hassan North", 13.0110, 76.1045, 18, 12, "HIGH", "19 Nov 2026"),
                DiseaseHotspotPoint("D3", "Mastitis", "CAMP-03", "Hassan South", 13.0040, 76.0980, 15, 10, "HIGH", "19 Nov 2026"),
                DiseaseHotspotPoint("D3", "Mastitis", "CAMP-03", "Hassan West", 13.0065, 76.0950, 12, 8, "MODERATE", "18 Nov 2026"),
                DiseaseHotspotPoint("D3", "Mastitis", "CAMP-03", "Channarayapatna", 12.9023, 76.3912, 10, 7, "MODERATE", "15 Nov 2026"),
                DiseaseHotspotPoint("D3", "Mastitis", "CAMP-03", "Channarayapatna East", 12.9045, 76.3940, 8, 5, "MODERATE", "14 Nov 2026"),
                DiseaseHotspotPoint("D3", "Mastitis", "CAMP-03", "Holenarasipura", 12.7885, 76.2415, 4, 3, "LOW", "12 Nov 2026")
            )

            "Black quarter" -> listOf(
                // Mysuru & Nanjangud cluster
                DiseaseHotspotPoint("D4", "Black quarter", "CAMP-04", "Nanjangud East", 12.1194, 76.6804, 20, 14, "HIGH", "21 Nov 2026"),
                DiseaseHotspotPoint("D4", "Black quarter", "CAMP-04", "Nanjangud North", 12.1220, 76.6830, 15, 10, "HIGH", "20 Nov 2026"),
                DiseaseHotspotPoint("D4", "Black quarter", "CAMP-04", "Nanjangud South", 12.1170, 76.6780, 11, 8, "MODERATE", "19 Nov 2026"),
                DiseaseHotspotPoint("D4", "Black quarter", "CAMP-04", "Mysuru Rural", 12.3052, 76.6552, 8, 6, "MODERATE", "17 Nov 2026"),
                DiseaseHotspotPoint("D4", "Black quarter", "CAMP-04", "T. Narasipura", 12.2125, 76.9022, 5, 4, "LOW", "15 Nov 2026")
            )

            "Haemorrhagic septicaemia" -> listOf(
                // Tumakuru cluster
                DiseaseHotspotPoint("D5", "Haemorrhagic septicaemia", "CAMP-05", "Tumakuru Industrial Zone", 13.3409, 77.1006, 24, 16, "HIGH", "22 Nov 2026"),
                DiseaseHotspotPoint("D5", "Haemorrhagic septicaemia", "CAMP-05", "Tumakuru North", 13.3440, 77.1040, 18, 12, "HIGH", "21 Nov 2026"),
                DiseaseHotspotPoint("D5", "Haemorrhagic septicaemia", "CAMP-05", "Tumakuru West", 13.3380, 77.0980, 14, 9, "HIGH", "20 Nov 2026"),
                DiseaseHotspotPoint("D5", "Haemorrhagic septicaemia", "CAMP-05", "Gubbi", 13.3112, 76.9388, 9, 6, "MODERATE", "18 Nov 2026"),
                DiseaseHotspotPoint("D5", "Haemorrhagic septicaemia", "CAMP-05", "Kunigal", 13.0238, 77.0341, 4, 3, "LOW", "16 Nov 2026")
            )

            else -> listOf( // "Foot-and-mouth disease" (Default Mandya cluster)
                DiseaseHotspotPoint("D1", "Foot-and-mouth disease", "CAMP-01", "Hulikere East", 12.5250, 76.9050, 18, 12, "HIGH", "18 Nov 2026"),
                DiseaseHotspotPoint("D1", "Foot-and-mouth disease", "CAMP-01", "Hulikere East Core", 12.5262, 76.9065, 14, 9, "HIGH", "18 Nov 2026"),
                DiseaseHotspotPoint("D1", "Foot-and-mouth disease", "CAMP-01", "Hulikere East North", 12.5241, 76.9038, 12, 8, "HIGH", "17 Nov 2026"),
                DiseaseHotspotPoint("D1", "Foot-and-mouth disease", "CAMP-01", "Hulikere South", 12.5120, 76.8920, 8, 6, "MODERATE", "16 Nov 2026"),
                DiseaseHotspotPoint("D1", "Foot-and-mouth disease", "CAMP-01", "Hulikere South West", 12.5135, 76.8940, 6, 4, "MODERATE", "15 Nov 2026"),
                DiseaseHotspotPoint("D1", "Foot-and-mouth disease", "CAMP-01", "Keregodu", 12.5320, 76.8810, 4, 3, "LOW", "14 Nov 2026"),
                DiseaseHotspotPoint("D1", "Foot-and-mouth disease", "CAMP-01", "Maddur", 12.5841, 77.0428, 5, 4, "LOW", "13 Nov 2026"),
                DiseaseHotspotPoint("D1", "Foot-and-mouth disease", "CAMP-01", "Pandavapura", 12.4921, 76.6712, 3, 2, "LOW", "10 Nov 2026")
            )
        }
    }
}
