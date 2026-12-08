package com.example.cattleinsurance.ui.extendedagent

import java.io.Serializable

data class FarmerEnrollmentDraft(
    val taskId: String = "",
    var farmerName: String = "",
    var farmerId: String = "",
    var farmerCategory: String = "",
    var mobileNumber: String = "",
    var alternateMobileNumber: String = "",
    var landmark: String = "",
    var villageAndTaluk: String = "",
    var district: String = "",
    var state: String = "",
    var pinCode: String = "",
    var isKycValidated: Boolean = false,
    
    // Step 2 Aadhaar
    var aadhaarNumber: String = "",
    var aadhaarLast4: String = "",
    var hasAadhaarConsent: Boolean = false,
    var isAadhaarVerified: Boolean = false,
    var aadhaarFrontUri: String? = null,
    var aadhaarBackUri: String? = null,
    
    // Step 3 Bank
    var bankName: String = "",
    var accountHolderName: String = "",
    var accountNumber: String = "",
    var accountLast4: String = "",
    var confirmAccountNumber: String = "",
    var ifscCode: String = "",
    var isBankVerified: Boolean = false,
    var bankPassbookUri: String? = null,

    // Step 4 Tagging Type & Cattle
    var taggingType: String = "",
    var animalName: String = "",
    var animalType: String = "",
    var sex: String = "",
    var breed: String = "",
    var ageYears: Int = 0,
    var ageMonths: Int = 0,
    var lactationStatus: String = "",
    var weightKg: Int = 0,
    var healthStatus: String = "",
    var dailyMilkYield: String = "",
    var coatColor: String = "",
    var identifyingMarks: String = "",
    var earTagNumber: String = "",
    var taggingDate: String = "",
    var taggingTime: String = "",
    var taggingLocation: String = "",
    var gpsCoordinates: String = "",
    var locationAccuracy: String = "",
    var locationStatus: String = "Not captured",
    var locationTimestamp: String = "",
    /** Existing animal values are display-only until the field worker reviews and saves them. */
    var needsCattleDetailsReview: Boolean = false,

    // Photos
    var photoCowFrontCaptured: Boolean = false,
    var photoCowFrontUri: String? = null,
    var photoCowRearCaptured: Boolean = false,
    var photoCowRearUri: String? = null,
    var photoCowLeftCaptured: Boolean = false,
    var photoCowLeftUri: String? = null,
    var photoCowRightCaptured: Boolean = false,
    var photoCowRightUri: String? = null,
    var photoTagCloseupCaptured: Boolean = false,
    var photoTagCloseupUri: String? = null,
    var photoWithOwnerCaptured: Boolean = false,
    var photoWithOwnerUri: String? = null,

    // Step 5 Muzzle Enrollment
    var isMuzzleCaptured: Boolean = false,
    var muzzleId: String? = null,
    var muzzleCaptureUri: String? = null,
    var muzzleStepStatus: String = "NOT_STARTED",
    var muzzleTimestamp: String = "",

    // Step 6 Body Condition Score Scan
    var isBcsSaved: Boolean = false,
    var bodyScore: Double? = null,
    var bcsCaptureUri: String? = null,
    var bcsStepStatus: String = "NOT_STARTED",
    var bcsTimestamp: String = "",

    // Insured Amount
    var confirmedInsuredAmount: Double? = null,
    var estimatedPremium: Double? = null,
    var insuredAmountStatus: String = "NOT_STARTED",

    // Step 7 Tag Activation & Documents
    var isTagActivated: Boolean = false,
    var activatedTimestamp: String = "",
    var docIdentityProofName: String = "Identity proof not attached",
    var docIdentityProofSize: String = "",
    var docIdentityProofUri: String? = null,
    var isIdentityProofUploaded: Boolean = false,
    var docBankProofName: String = "Passbook front page or cancelled cheque",
    var docBankProofSize: String = "",
    var docBankProofUri: String? = null,
    var isBankProofUploaded: Boolean = false,
    var docAnimalPhotoName: String = "Clear left-side photo with ear tag visible",
    var docAnimalPhotoSize: String = "",
    var docAnimalPhotoUri: String? = null,
    var isAnimalPhotoUploaded: Boolean = false,

    // Step 8 Review & Consent
    var valuationStatusNote: String = "Insurance valuation pending. Policy amount and premium will be determined after approval/configuration.",
    var isFarmerConsentConfirmed: Boolean = false,
    var isSubmitted: Boolean = false,
    var applicationStatus: String = "DRAFT",
    var syncStatus: String = "Pending Sync"
) : Serializable {

    fun mergeFrom(newStepData: FarmerEnrollmentDraft): FarmerEnrollmentDraft {
        return this.copy(
            farmerName = newStepData.farmerName.ifBlank { this.farmerName },
            farmerId = newStepData.farmerId.ifBlank { this.farmerId },
            farmerCategory = newStepData.farmerCategory.ifBlank { this.farmerCategory },
            mobileNumber = newStepData.mobileNumber.ifBlank { this.mobileNumber },
            alternateMobileNumber = newStepData.alternateMobileNumber.ifBlank { this.alternateMobileNumber },
            landmark = newStepData.landmark.ifBlank { this.landmark },
            villageAndTaluk = newStepData.villageAndTaluk.ifBlank { this.villageAndTaluk },
            district = newStepData.district.ifBlank { this.district },
            state = newStepData.state.ifBlank { this.state },
            pinCode = newStepData.pinCode.ifBlank { this.pinCode },

            // Aadhaar / Bank
            aadhaarNumber = newStepData.aadhaarNumber.ifBlank { this.aadhaarNumber },
            aadhaarLast4 = newStepData.aadhaarLast4.ifBlank { this.aadhaarLast4 },
            aadhaarFrontUri = newStepData.aadhaarFrontUri ?: this.aadhaarFrontUri,
            aadhaarBackUri = newStepData.aadhaarBackUri ?: this.aadhaarBackUri,
            bankName = newStepData.bankName.ifBlank { this.bankName },
            accountNumber = newStepData.accountNumber.ifBlank { this.accountNumber },
            accountLast4 = newStepData.accountLast4.ifBlank { this.accountLast4 },
            ifscCode = newStepData.ifscCode.ifBlank { this.ifscCode },
            bankPassbookUri = newStepData.bankPassbookUri ?: this.bankPassbookUri,

            // Cattle Details
            taggingType = newStepData.taggingType.ifBlank { this.taggingType },
            animalName = newStepData.animalName.ifBlank { this.animalName },
            animalType = newStepData.animalType.ifBlank { this.animalType },
            sex = newStepData.sex.ifBlank { this.sex },
            breed = newStepData.breed.ifBlank { this.breed },
            ageYears = if (newStepData.ageYears > 0) newStepData.ageYears else this.ageYears,
            ageMonths = if (newStepData.ageMonths > 0) newStepData.ageMonths else this.ageMonths,
            lactationStatus = newStepData.lactationStatus.ifBlank { this.lactationStatus },
            weightKg = if (newStepData.weightKg > 0) newStepData.weightKg else this.weightKg,
            healthStatus = newStepData.healthStatus.ifBlank { this.healthStatus },
            dailyMilkYield = newStepData.dailyMilkYield.ifBlank { this.dailyMilkYield },
            coatColor = newStepData.coatColor.ifBlank { this.coatColor },
            identifyingMarks = newStepData.identifyingMarks.ifBlank { this.identifyingMarks },
            earTagNumber = newStepData.earTagNumber.ifBlank { this.earTagNumber },
            taggingDate = newStepData.taggingDate.ifBlank { this.taggingDate },
            taggingTime = newStepData.taggingTime.ifBlank { this.taggingTime },
            taggingLocation = newStepData.taggingLocation.ifBlank { this.taggingLocation },
            gpsCoordinates = newStepData.gpsCoordinates.ifBlank { this.gpsCoordinates },
            locationAccuracy = newStepData.locationAccuracy.ifBlank { this.locationAccuracy },
            locationStatus = newStepData.locationStatus.ifBlank { this.locationStatus },
            locationTimestamp = newStepData.locationTimestamp.ifBlank { this.locationTimestamp },

            // Photos
            photoCowFrontCaptured = newStepData.photoCowFrontCaptured || this.photoCowFrontCaptured,
            photoCowFrontUri = newStepData.photoCowFrontUri ?: this.photoCowFrontUri,
            photoCowRearCaptured = newStepData.photoCowRearCaptured || this.photoCowRearCaptured,
            photoCowRearUri = newStepData.photoCowRearUri ?: this.photoCowRearUri,
            photoCowLeftCaptured = newStepData.photoCowLeftCaptured || this.photoCowLeftCaptured,
            photoCowLeftUri = newStepData.photoCowLeftUri ?: this.photoCowLeftUri,
            photoCowRightCaptured = newStepData.photoCowRightCaptured || this.photoCowRightCaptured,
            photoCowRightUri = newStepData.photoCowRightUri ?: this.photoCowRightUri,
            photoTagCloseupCaptured = newStepData.photoTagCloseupCaptured || this.photoTagCloseupCaptured,
            photoTagCloseupUri = newStepData.photoTagCloseupUri ?: this.photoTagCloseupUri,
            photoWithOwnerCaptured = newStepData.photoWithOwnerCaptured || this.photoWithOwnerCaptured,
            photoWithOwnerUri = newStepData.photoWithOwnerUri ?: this.photoWithOwnerUri,

            // Muzzle
            isMuzzleCaptured = newStepData.isMuzzleCaptured || this.isMuzzleCaptured,
            muzzleId = newStepData.muzzleId ?: this.muzzleId,
            muzzleCaptureUri = newStepData.muzzleCaptureUri ?: this.muzzleCaptureUri,
            muzzleStepStatus = if (newStepData.muzzleStepStatus != "NOT_STARTED") newStepData.muzzleStepStatus else this.muzzleStepStatus,
            muzzleTimestamp = newStepData.muzzleTimestamp.ifBlank { this.muzzleTimestamp },

            // BCS
            isBcsSaved = newStepData.isBcsSaved || this.isBcsSaved,
            bodyScore = newStepData.bodyScore ?: this.bodyScore,
            bcsCaptureUri = newStepData.bcsCaptureUri ?: this.bcsCaptureUri,
            bcsStepStatus = if (newStepData.bcsStepStatus != "NOT_STARTED") newStepData.bcsStepStatus else this.bcsStepStatus,
            bcsTimestamp = newStepData.bcsTimestamp.ifBlank { this.bcsTimestamp },

            // Insured Amount
            confirmedInsuredAmount = newStepData.confirmedInsuredAmount ?: this.confirmedInsuredAmount,
            estimatedPremium = newStepData.estimatedPremium ?: this.estimatedPremium,
            insuredAmountStatus = if (newStepData.insuredAmountStatus != "NOT_STARTED") newStepData.insuredAmountStatus else this.insuredAmountStatus,

            // Documents
            docIdentityProofUri = newStepData.docIdentityProofUri ?: this.docIdentityProofUri,
            isIdentityProofUploaded = newStepData.isIdentityProofUploaded || this.isIdentityProofUploaded,
            docBankProofUri = newStepData.docBankProofUri ?: this.docBankProofUri,
            isBankProofUploaded = newStepData.isBankProofUploaded || this.isBankProofUploaded,
            docAnimalPhotoUri = newStepData.docAnimalPhotoUri ?: this.docAnimalPhotoUri,
            isAnimalPhotoUploaded = newStepData.isAnimalPhotoUploaded || this.isAnimalPhotoUploaded,

            // Valuation / Review
            valuationStatusNote = newStepData.valuationStatusNote.ifBlank { this.valuationStatusNote },
            isFarmerConsentConfirmed = newStepData.isFarmerConsentConfirmed || this.isFarmerConsentConfirmed,
            isSubmitted = newStepData.isSubmitted || this.isSubmitted,
            applicationStatus = if (newStepData.applicationStatus != "DRAFT") newStepData.applicationStatus else this.applicationStatus,
            syncStatus = if (newStepData.syncStatus.isNotBlank()) newStepData.syncStatus else this.syncStatus
        )
    }

    fun isAllMandatoryStepsCompleted(): Boolean {
        return isKycValidated &&
                isAadhaarVerified &&
                isBankVerified &&
                taggingType.isNotBlank() && taggingType != "Existing ear tag" &&
                !needsCattleDetailsReview && earTagNumber.isNotBlank() && breed.isNotBlank() &&
                (isIdentityProofUploaded || isBankProofUploaded || isAnimalPhotoUploaded || photoTagCloseupCaptured) &&
                isMuzzleCaptured &&
                isBcsSaved &&
                confirmedInsuredAmount != null &&
                isFarmerConsentConfirmed
    }

    /** Review is a final checkpoint, never a substitute for uncompleted field steps. */
    fun isReviewCompleted(): Boolean =
        isFarmerConsentConfirmed &&
            isMuzzleCaptured &&
            isBcsSaved &&
            confirmedInsuredAmount != null &&
            insuredAmountStatus == "CONFIRMED"

    fun getIncompleteMandatorySteps(): List<String> {
        val missing = mutableListOf<String>()
        if (!isKycValidated || !isAadhaarVerified) missing.add("Farmer KYC")
        if (!isBankVerified) missing.add("Bank Verification")
        if (taggingType.isBlank()) missing.add("Tagging Type")
        if (earTagNumber.isBlank() || breed.isBlank()) missing.add("Cattle Details & Ear Tag")
        if (!isIdentityProofUploaded && !isBankProofUploaded && !isAnimalPhotoUploaded && !photoTagCloseupCaptured) missing.add("Required Documents & Photos")
        if (!isMuzzleCaptured) missing.add("Muzzle Enrollment")
        if (!isBcsSaved) missing.add("BCS Scan")
        if (confirmedInsuredAmount == null) missing.add("Insured Amount")
        if (!isFarmerConsentConfirmed) missing.add("Farmer Consent & Review")
        return missing
    }

    fun getFirstIncompleteStepClass(): Class<*> {
        return when {
            !isKycValidated || !isAadhaarVerified -> FarmerKycActivity::class.java
            !isBankVerified -> BankAccountVerificationActivity::class.java
            taggingType.isBlank() || taggingType == "Existing ear tag" -> TaggingTypeActivity::class.java
            needsCattleDetailsReview || earTagNumber.isBlank() || breed.isBlank() -> CattleDetailsNewTaggingActivity::class.java
            !isIdentityProofUploaded && !isBankProofUploaded && !isAnimalPhotoUploaded && !photoTagCloseupCaptured -> RequiredDocumentsActivity::class.java
            !isMuzzleCaptured -> MuzzleEnrollmentActivity::class.java
            !isBcsSaved -> BodyScoreScanActivity::class.java
            confirmedInsuredAmount == null -> InsuredAmountActivity::class.java
            else -> ReviewAndSubmitActivity::class.java
        }
    }
}
