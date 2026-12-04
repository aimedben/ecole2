package com.example.ui.i18n

import androidx.compose.runtime.compositionLocalOf
import com.example.vision.FaceQualityStatus

interface HorizonStrings {
    val languageCode: String
    // Brand & Shell
    val appName: String
    val schoolSubtitle: String
    val navCheckIn: String
    val navMeals: String
    val navDashboard: String
    val navDashboardShort: String
    val navStudents: String
    val navClasses: String
    val navHistory: String
    val navStatistics: String
    val navTvDisplay: String
    val navSettings: String
    val navSettingsShort: String
    val navLogout: String
    val navAdminMode: String
    val unlockAdminDesc: String
    val backToCheckInDesc: String
    val mainMenuDesc: String
    val tvScreenDesc: String
    val adminButtonLabel: String
    val adminAccessTitle: String
    val adminPinPrompt: String
    val adminPinLabel: String
    val adminPinIncorrect: String
    val unlockButton: String
    val cancelButton: String
    val kioskLockedSnackbar: String
    // File export / import messages
    val archiveExportSuccess: String
    val fileReadError: String
    val csvExportSuccess: String
    val importDialogTitle: String
    val importDialogSubtitle: String
    val passwordLabel: String
    val verifyArchiveButton: String
    val wrongPasswordOrCorruptArchive: String
    val incompatibleModelFmt: String
    val incompatibleDimensionFmt: String
    val invalidArchiveFile: String
    // Cast & TV Sheet
    val castHeaderConnected: String
    val castHeaderIdle: String
    val castHeaderConnectedCompact: String
    val castHeaderIdleCompact: String
    val castSheetTitle: String
    val castSheetSubtitle: String
    val castSearchDesc: String
    val closeDesc: String
    val castConnectedTitle: String
    val castTestButton: String
    val castDisconnectButton: String
    val castDetectedDevices: String
    val castNoDevicesTitle: String
    val castNoDevicesHint: String
    val castGoogleCastLabel: String
    val castLocalTvLabelFmt: String
    val castIpPlaceholder: String
    val castConnectIpButton: String
    val castSwitchToReceiverButton: String
    val castStatusGmsMissing: String
    val castStatusReady: String
    val castStatusUnavailable: String
    val castStatusConnectedFmt: String
    val castStatusFailedFmt: String
    val castLocalConnectedFmt: String
    val castBroadcastGoogleFmt: String
    val castBroadcastLocalFmt: String
    val castBroadcastUnreachableFmt: String
    // Check-In Screen
    val localOfflineBadge: String
    val offlineBadgeShort: String
    val tvButtonLabel: String
    val tvDisplay169Desc: String
    val placeFaceInFrame: String
    val cameraActive: String
    val cameraWaiting: String
    val cameraActiveShort: String
    val cameraWaitingShort: String
    val badgeManualButton: String
    val checkInStudentButton: String
    val badgeManualMobileButton: String
    val todayCheckedInPillFmt: String
    val cameraPermissionRequiredCheckIn: String
    val enableCameraButton: String
    val noCameraDetected: String
    val cameraUnavailableFallback: String
    val checkInAcceptedTitle: String
    val presentFemaleToday: String
    val presentMaleToday: String
    val presentFemaleShort: String
    val presentMaleShort: String
    val autoReturnCountdownFmt: String
    val alreadyCheckedInTitle: String
    val thanksForPassing: String
    val checkInRecordedAtFmt: String
    val unknownStudentTitle: String
    val contactSupervisorMessage: String
    val callSupervisorButton: String
    val returnToCameraFmt: String
    val supervisorSheetTitle: String
    val supervisorSearchPlaceholder: String
    val supervisorSelectStudentPrompt: String
    val simulateUnknownButton: String
    val checkInActionChip: String
    // Face Capture Screen & Quality
    val faceEnrollmentTitleFmt: String
    val faceModelLabelFmt: String
    val closeCaptureDesc: String
    val cameraPermissionRequiredEnroll: String
    val authorizeCameraButton: String
    val noCameraAvailable: String
    val cannotOpenCamera: String
    val faceCapturedSuccessTitle: String
    val faceCapturedSuccessSub: String
    val noPhotoSavedLocalAes: String
    val captureNowButton: String
    val qualityNoFace: String
    val qualityMultipleFaces: String
    val qualityTooSmall: String
    val qualityOffCenter: String
    val qualityBadPose: String
    val qualityMissingLandmarks: String
    val qualityReady: String
    // TV Screen
    val tvDefaultWelcome: String
    val tvDefaultSubtitle: String
    val tvDefaultFooter: String
    val tvReceiverActiveFmt: String
    val tvLatestCheckIn: String
    val tvWaitingFirstStudent: String
    val tvCheckedInToday: String
    val tvRemaining: String
    val tvOverlayWelcome: String
    val tvOverlayAccepted: String
    val tvOverlayAlready: String
    val tvOverlayAlreadyBody: String
    val tvOverlayAlreadyAtFmt: String
    val tvOverlayEnjoyMeal: String
    val tvOverlayVerificationRequired: String
    val tvOverlayContactSupervisor: String
    val tvExitDesc: String
    // Dashboard Screen
    val dashboardTitle: String
    val directorRole: String
    val directorMenuDesc: String
    val launchTv169: String
    val switchToCheckIn: String
    val immediateLocalBackup: String
    val dashboardCheckedInToday: String
    val dashboardAbsent: String
    val dashboardAttendanceRate: String
    val attendanceTrendTitle: String
    val byClassTitle: String
    val recentPassagesTitle: String
    val noRecentPassages: String
    // Students Screen + Profile Photo
    val studentsTitle: String
    val studentsTitleShort: String
    val studentsCountFmt: String
    val addStudentButton: String
    val addShortButton: String
    val searchStudentPlaceholder: String
    val filterAllClasses: String
    val sortPrefix: String
    val sortByPrefix: String
    val sortByName: String
    val sortByClass: String
    val sortByBiometric: String
    val tableHeaderAvatar: String
    val tableHeaderFullName: String
    val tableHeaderClass: String
    val tableHeaderStatus: String
    val tableHeaderActions: String
    val statusActive: String
    val statusInactive: String
    val encryptedVectorBadgeFmt: String
    val badgeCodeSubFmt: String
    val encryptedFaceChipFmt: String
    val toCaptureChipFmt: String
    val recaptureButton: String
    val captureShortButton: String
    val viewProfileOption: String
    val editOption: String
    val captureFaceOption: String
    val deleteOption: String
    val noStudentsFound: String
    val previousPageDesc: String
    val nextPageDesc: String
    val deleteStudentConfirmTitle: String
    val deleteStudentConfirmBodyFmt: String
    val studentDetailPhotoLabel: String
    val studentDetailPhotoSet: String
    val studentDetailPhotoDefault: String
    val studentDetailBadgeLabel: String
    val studentDetailGenderLabel: String
    val genderGirl: String
    val genderBoy: String
    val genderGirlPresent: String
    val genderBoyPresent: String
    val studentDetailConsentLabel: String
    val consentGranted: String
    val consentPending: String
    val studentDetailBiometricLabel: String
    val notEnrolled: String
    val enableConsentAndCapture: String
    val clearFaceVectorOnly: String
    val addStudentDialogTitle: String
    val studentProfileDialogTitle: String
    val fullNameFieldLabel: String
    val firstNameFieldLabel: String
    val lastNameFieldLabel: String
    val classFieldLabel: String
    val badgeQrFieldLabel: String
    val profilePhotoFieldLabel: String
    val profilePhotoChooseButton: String
    val profilePhotoChangeButton: String
    val profilePhotoRemoveButton: String
    val profilePhotoActiveHint: String
    val profilePhotoDefaultHint: String
    val activeCanteenSwitchLabel: String
    val parentalConsentSwitchLabel: String
    val parentalConsentSwitchSub: String
    val biometricModelTitle: String
    val vectorDimensionsFmt: String
    val noVectorRecorded: String
    val captureFaceButton: String
    val noOriginalPhotoStored: String
    val deleteFaceVectorButton: String
    val saveButton: String
    val closeButton: String
    // History Screen
    val historyTitle: String
    val csvButton: String
    val pickDateDesc: String
    val presentPlural: String
    val absentPlural: String
    val attendanceRateLabel: String
    val searchHistoryPlaceholder: String
    val searchShortPlaceholder: String
    val filterAll: String
    val tableHeaderTime: String
    val tableHeaderStudent: String
    val statusPresent: String
    val statusAbsent: String
    val methodQrBadge: String
    val methodManual: String
    val methodManualShort: String
    val methodFacial: String
    val methodFacialShort: String
    val noMatchingAttendance: String
    val validateButton: String
    val markPresentActionDesc: String
    val markAbsentActionDesc: String
    // Classes & Statistics Screens
    val classesTitle: String
    val addClassButton: String
    val classStudentsPresentFmt: String
    val newClassTitle: String
    val classNameFieldLabel: String
    val classLevelFieldLabel: String
    val teacherFieldLabel: String
    val statisticsTitle: String
    val methodStatFacial: String
    val methodStatQr: String
    val methodStatManual: String
    val attendanceRateByClassToday: String
    // Settings Screen
    val settingsTitle: String
    val tabGeneral: String
    val tabCamera: String
    val tabRecognition: String
    val tabTvDisplay: String
    val operatingModeLabel: String
    val modeAutomatic: String
    val modeManual: String
    val notificationSoundLabel: String
    val soundPreviewHint: String
    val soundPreviewAccepted: String
    val soundPreviewAlready: String
    val soundPreviewUnknown: String
    val appThemeLabel: String
    val themeLight: String
    val themeDark: String
    val themeSystem: String
    val languageLabel: String
    val backupSectionTitle: String
    val enrolledProfilesBannerFmt: String
    val zeroPhotosVerifiedText: String
    val tempImagesCleanupText: String
    val exportBackupButton: String
    val importBackupButton: String
    val importArchiveLongButton: String
    val localEncryptedBackupButton: String
    val csvCheckInsButton: String
    val exportCsvCheckInsLongButton: String
    val recentLocalArchivesLabel: String
    val kilobyteUnit: String
    val restoreButton: String
    val decryptBackupTitle: String
    val filePrefixFmt: String
    val archivePasswordLabel: String
    val verifyButton: String
    val wrongPasswordOrAltered: String
    val invalidBackupFormat: String
    val localEncryptedBackupDialogTitle: String
    val exportEncryptedArchiveDialogTitle: String
    val archiveEncryptionInfoFmt: String
    val includeAllLocalDbCheckbox: String
    val passwordMin4Label: String
    val confirmPasswordLabel: String
    val passwordMin4Error: String
    val passwordMismatchError: String
    val encryptActionButton: String
    val confirmImportTitle: String
    val integrityVerifiedText: String
    val exportDateLineFmt: String
    val facialModelLineFmt: String
    val studentsInArchiveLineFmt: String
    val vectorProfilesLineFmt: String
    val noOriginalPhotoLine: String
    val restoreWarningText: String
    val useFrontCameraLabel: String
    val showCyanFrameLabel: String
    val highResCaptureLabel: String
    val autoReturnDelayLabel: String
    val secondsUnitShort: String
    val confidenceThresholdLabel: String
    val qrFallbackLabel: String
    val keystoreEncryptionLabel: String
    val requireConsentLabel: String
    val secureBiometricStorageFmt: String
    val verifiedWord: String
    val inProgressWord: String
    val purgeAllVectorsButton: String
    val tvWelcomeTitleLabel: String
    val tvSubtitleLabel: String
    val tvFooterMessageLabel: String
    val tvShowClassLabel: String
    val tvShowRemainingLabel: String
    // ViewModel Snackbars
    val snackStudentSavedFmt: String
    val snackFaceEnrolledFmt: String
    val snackFaceClearedFmt: String
    val snackStudentDeletedFmt: String
    val snackClassAddedFmt: String
    val snackClassDeletedFmt: String
    val snackSettingsSaved: String
    val snackLocalBackupCreatedFmt: String
    val snackArchiveImportedFmt: String
    val snackBiometricsPurgedFmt: String
    val snackMarkedPresentFmt: String
    val snackMarkedAbsentFmt: String
    val defaultTeacherName: String
    // New features: Establishment setup, Voice Assistant, Class Editing, Manual Camera Start
    val schoolSetupTitle: String
    val schoolSetupSubtitle: String
    val schoolNameFieldLabel: String
    val schoolNamePlaceholder: String
    val continueButton: String
    val voiceAssistantLabel: String
    val voiceAssistantLanguageLabel: String
    val voiceLangFrench: String
    val voiceLangArabic: String
    val voiceSpeechRateLabel: String
    val testVoiceButton: String
    val ttsVoiceMissingArabicHint: String
    val ttsVoiceMissingFrenchHint: String
    val voiceReadyNeural: String
    val voiceNeuralCacheFmt: String
    val precacheVoicesButton: String
    val precachingVoicesProgressFmt: String
    val installArabicVoiceButton: String
    val openTtsSettingsButton: String
    val fullscreenScanButton: String
    val exitFullscreenButton: String
    val startScanningButton: String
    val stopScanningButton: String
    val pressStartPrompt: String
    val cameraStandby: String
    val cameraStandbyShort: String
    val editClassTitle: String
    val snackClassUpdatedFmt: String
    val tvLiveStreamBadge: String
    val tvTestStudentName: String
    val tvTestClassName: String
    // Dual SQLite export/restore (/ecole/database.db & /ecole/visages.db)
    val dualDbCardTitle: String
    val dualDbCardSubtitle: String
    val exportDualDbButton: String
    val importDualDbButton: String
    val snackDualDbExportSuccessFmt: String
    val snackDualDbExportErrorFmt: String
    val snackDualDbImportSuccessFmt: String
    val snackVisagesOnlyImportedFmt: String
    val snackDualDbInvalidFiles: String
    val uploadDualDbTitle: String
    val uploadDualDbSubtitle: String
    val pickDatabaseFileButton: String
    val pickVisagesFileButton: String
    val pickBothDbFilesButton: String
    val loadFromEcoleFolderButton: String
    val dualDbSchoolReadyFmt: String
    val dualDbVisagesReadyFmt: String
    val dualDbNoFileSelected: String
    val confirmLoadDatabaseButton: String
    val dualDbReplaceWarning: String
    val snackDualDbNotFoundInEcole: String
    // Voice assistant customization
    val voiceReadWhatLabel: String
    val voiceReadFirstOnly: String
    val voiceReadLastOnly: String
    val voiceReadFirstLast: String
    val voiceReadLastFirst: String
    val voiceCustomGreetingLabel: String
    val voiceCustomGreetingPlaceholder: String
    val voiceGreetingPresetDefault: String
    val voiceClosingSwitchLabel: String
    val voiceCustomClosingLabel: String
    val voiceCustomClosingPlaceholder: String
    val voicePreviewPhraseLabel: String
    val voiceSampleFirstName: String
    val voiceSampleLastName: String
    // 5-Day Canteen Meals & 3D Home Showcase
    val mealsScreenTitle: String
    val mealsScreenSubtitle: String
    val mealsQuickEditButton: String
    val mealsQuickEditShort: String
    val mealsResetDefaultsButton: String
    val mealsTodayBadge: String
    val mealsModifiedBadge: String
    val mealsMainDishLabel: String
    val mealsSideDishLabel: String
    val mealsDessertLabel: String
    val mealsStyleVisualLabel: String
    val mealsSaveDayButton: String
    val mealsEditDayButton: String
    val mealsQuickSheetTitle: String
    val mealsQuickSheetSubtitle: String
    val mealsQuickPresetsLabel: String
    val mealsQuickApplyButton: String
    val mealsDaySunday: String
    val mealsDayMonday: String
    val mealsDayTuesday: String
    val mealsDayWednesday: String
    val mealsDayThursday: String
    val mealsDaySunShort: String
    val mealsDayMonShort: String
    val mealsDayTueShort: String
    val mealsDayWedShort: String
    val mealsDayThuShort: String
    val dishStyleCouscous: String
    val dishStyleTlitli: String
    val dishStyleRiz: String
    val dishStyleLoubia: String
    val dishStylePuree: String
    val homeMenuHeader: String
    val homeMenuSubheader: String
    val homeMenuManageAction: String
    val snackMealSavedFmt: String
    val snackMealQuickUpdatedFmt: String
    val snackMealsResetDefaults: String
    val mealsCatalogTitle: String
    val mealsCatalogSubtitle: String
    val mealsAddDishButton: String
    val mealsAddDessertButton: String
    val mealsTabDishes: String
    val mealsTabSides: String
    val mealsTabDesserts: String
    val mealsCatalogEmptyDishes: String
    val mealsCatalogEmptySides: String
    val mealsCatalogEmptyDesserts: String
    val mealsDialogAddDishTitle: String
    val mealsDialogAddSideTitle: String
    val mealsDialogAddDessertTitle: String
    val mealsItemNameLabel: String
    val mealsItemPhotoLabel: String
    val mealsChoosePhotoButton: String
    val mealsChangePhotoButton: String
    val mealsRemovePhotoButton: String
    val mealsAssignToDayFmt: String
    val mealsQuickPickSavedLabel: String
    val snackCustomMealAddedFmt: String
    val snackCustomMealDeletedFmt: String
    val tvTodayMenuHeader: String
    val mealsBuiltInSidesLabel: String
    val mealsBuiltInDessertsLabel: String
    val sideSalade: String
    val dessertYaourt: String
    val dessertBanane: String
    val dessertPomme: String
    val dessertPeche: String
    val dessertFromage: String
    val dessertJus: String
    // Director Profile Sidebar Menu + Sound Settings Tab
    val directorProfileTitle: String
    val directorRoleSubtitle: String
    val directorCastToTvButton: String
    val directorCastLiveStatus: String
    val directorCastReadyStatus: String
    val directorOpenDashboardQuick: String
    val tabSound: String
    val settingsSoundSectionTitle: String
    val settingsVoiceSectionTitle: String
    // Advanced Customizable Statistics
    val statsFilterDay: String
    val statsFilterWeek: String
    val statsFilterMonth: String
    val statsFilterQuarter: String
    val statsFilterYear: String
    val statsFilterCustom: String
    val statsPickDateButton: String
    val statsPickRangeButton: String
    val statsQuarterFmt: String
    val statsCustomRangeTitle: String
    val statsApplyRangeButton: String
    val statsPeriodSummaryTitle: String
    val statsTotalMealsServedLabel: String
    val statsAverageRateLabel: String
    val statsActiveDaysFmt: String
    val statsDailyBreakdownTitle: String
    val statsClassConsumptionTitle: String
    val statsClassMealsCountFmt: String
    val statsMealChoicesTitle: String
    val statsMainDishesSection: String
    val statsSidesSection: String
    val statsDessertsSection: String
    val statsServingsCountFmt: String
    val statsNoPeriodRecords: String
    val statsPrevPeriodDesc: String
    val statsNextPeriodDesc: String
}

object FrenchStrings : HorizonStrings {
    override val languageCode = "FR"
    override val appName = "École"
    override val schoolSubtitle = "Cantine Scolaire"
    override val navCheckIn = "Pointage"
    override val navMeals = "Repas"
    override val navDashboard = "Tableau de bord"
    override val navDashboardShort = "Tableau"
    override val navStudents = "Élèves"
    override val navClasses = "Classes"
    override val navHistory = "Historique"
    override val navStatistics = "Statistiques"
    override val navTvDisplay = "Écran TV"
    override val navSettings = "Paramètres"
    override val navSettingsShort = "Réglages"
    override val navLogout = "Déconnexion"
    override val navAdminMode = "Mode Admin"
    override val unlockAdminDesc = "Déverrouiller Admin"
    override val backToCheckInDesc = "Retour au pointage"
    override val mainMenuDesc = "Menu principal"
    override val tvScreenDesc = "Écran TV"
    override val adminButtonLabel = "Admin"
    override val adminAccessTitle = "Accès Administration"
    override val adminPinPrompt = "Entrez le code PIN administrateur pour quitter le mode Kiosque (par défaut : 1234)."
    override val adminPinLabel = "Code PIN"
    override val adminPinIncorrect = "Code PIN incorrect"
    override val unlockButton = "Déverrouiller"
    override val cancelButton = "Annuler"
    override val kioskLockedSnackbar = "Mode Kiosque verrouillé (Code Admin : 1234)"
    override val archiveExportSuccess = "Archive chiffrée exportée avec succès"
    override val fileReadError = "Impossible de lire le fichier sélectionné"
    override val csvExportSuccess = "Export CSV enregistré avec succès"
    override val importDialogTitle = "Importer une archive chiffrée"
    override val importDialogSubtitle = "Saisissez le mot de passe de protection pour vérifier l'intégrité et la compatibilité des embeddings."
    override val passwordLabel = "Mot de passe"
    override val verifyArchiveButton = "Vérifier l'archive"
    override val wrongPasswordOrCorruptArchive = "Mot de passe incorrect ou archive corrompue."
    override val incompatibleModelFmt = "Modèle facial incompatible (%s ≠ %s)."
    override val incompatibleDimensionFmt = "Dimensions des embeddings incompatibles (%dD ≠ %dD)."
    override val invalidArchiveFile = "Ce fichier n'est pas une archive École Horizon valide."
    override val castHeaderConnected = "Connecté à la télévision"
    override val castHeaderIdle = "Caster TV"
    override val castHeaderConnectedCompact = "Connecté"
    override val castHeaderIdleCompact = "Caster"
    override val castSheetTitle = "Diffuser vers la télévision"
    override val castSheetSubtitle = "Google Cast & Android TV Réseau Local"
    override val castSearchDesc = "Rechercher"
    override val closeDesc = "Fermer"
    override val castConnectedTitle = "Connecté à la télévision"
    override val castTestButton = "Tester l'affichage"
    override val castDisconnectButton = "Déconnecter"
    override val castDetectedDevices = "Appareils détectés"
    override val castNoDevicesTitle = "Aucun téléviseur détecté automatiquement sur ce réseau."
    override val castNoDevicesHint = "Ouvrez l'Écran TV sur la télévision Android TV de la cantine (même Wi-Fi) ou saisissez son adresse IP locale ci-dessous."
    override val castGoogleCastLabel = "Google Cast"
    override val castLocalTvLabelFmt = "Android TV Wi-Fi Local (%s)"
    override val castIpPlaceholder = "IP Android TV (ex: 192.168.1.45)"
    override val castConnectIpButton = "Relier"
    override val castSwitchToReceiverButton = "Basculer cet appareil en mode Récepteur TV"
    override val castStatusGmsMissing = "Services Google Play absents : découverte locale Android TV Wi-Fi active (100 % hors ligne)."
    override val castStatusReady = "Google Cast prêt + récepteur local Android TV (sans Internet)."
    override val castStatusUnavailable = "Google Cast indisponible sur cet appareil : mode local Android TV actif."
    override val castStatusConnectedFmt = "Connecté à %s (Google Cast)"
    override val castStatusFailedFmt = "Connexion Google Cast échouée (code %d) — utilisez le récepteur local Wi-Fi."
    override val castLocalConnectedFmt = "Connecté en Wi-Fi local à %s"
    override val castBroadcastGoogleFmt = "Diffusé (Google Cast) : %s"
    override val castBroadcastLocalFmt = "Diffusé (Wi-Fi local) : %s"
    override val castBroadcastUnreachableFmt = "TV locale injoignable (%s:%d)"
    override val localOfflineBadge = "Local • Hors ligne"
    override val offlineBadgeShort = "Hors ligne"
    override val tvButtonLabel = "TV"
    override val tvDisplay169Desc = "Affichage TV 16:9"
    override val placeFaceInFrame = "Placez votre visage dans le cadre"
    override val cameraActive = "Caméra active"
    override val cameraWaiting = "Caméra en attente"
    override val cameraActiveShort = "Active"
    override val cameraWaitingShort = "Attente"
    override val badgeManualButton = "Badge / Manuel"
    override val checkInStudentButton = "Pointer un élève"
    override val badgeManualMobileButton = "Pointer par Badge / Manuel"
    override val todayCheckedInPillFmt = "%d pointés aujourd'hui"
    override val cameraPermissionRequiredCheckIn = "Autorisation caméra requise pour la détection faciale"
    override val enableCameraButton = "Activer la caméra"
    override val noCameraDetected = "Aucune caméra détectée sur cet appareil"
    override val cameraUnavailableFallback = "Caméra indisponible : mode badge/manuel prêt"
    override val checkInAcceptedTitle = "Pointage accepté !"
    override val presentFemaleToday = "Présente aujourd'hui"
    override val presentMaleToday = "Présent aujourd'hui"
    override val presentFemaleShort = "Présente"
    override val presentMaleShort = "Présent"
    override val autoReturnCountdownFmt = "Retour automatique dans %d secondes..."
    override val alreadyCheckedInTitle = "Déjà pointé aujourd'hui"
    override val thanksForPassing = "Merci pour votre passage !"
    override val checkInRecordedAtFmt = "Pointage enregistré à %s"
    override val unknownStudentTitle = "Élève non reconnu"
    override val contactSupervisorMessage = "Veuillez contacter le surveillant\npour vérification."
    override val callSupervisorButton = "Appeler le surveillant"
    override val returnToCameraFmt = "Retour à la caméra (%ds)"
    override val supervisorSheetTitle = "Vérification Surveillant / Badge QR"
    override val supervisorSearchPlaceholder = "Nom, classe ou code badge (ex: HORIZON-001)"
    override val supervisorSelectStudentPrompt = "Sélectionnez un élève pour pointer :"
    override val simulateUnknownButton = "Tester non reconnu"
    override val checkInActionChip = "Pointer"
    override val faceEnrollmentTitleFmt = "Enrôlement facial • %s"
    override val faceModelLabelFmt = "%s • Modèle %s"
    override val closeCaptureDesc = "Fermer la capture"
    override val cameraPermissionRequiredEnroll = "Autorisation caméra requise pour capturer le vecteur facial"
    override val authorizeCameraButton = "Autoriser la caméra"
    override val noCameraAvailable = "Aucune caméra disponible sur cet appareil"
    override val cannotOpenCamera = "Impossible d'ouvrir la caméra"
    override val faceCapturedSuccessTitle = "Empreinte faciale enregistrée !"
    override val faceCapturedSuccessSub = "Vecteur chiffré • Aucune photo conservée"
    override val noPhotoSavedLocalAes = "Aucune photo sauvegardée • Vecteur AES-GCM local"
    override val captureNowButton = "Capturer maintenant"
    override val qualityNoFace = "Placez votre visage dans le cadre"
    override val qualityMultipleFaces = "Un seul élève doit être devant la caméra"
    override val qualityTooSmall = "Rapprochez légèrement votre visage"
    override val qualityOffCenter = "Centrez votre visage dans l'ovale"
    override val qualityBadPose = "Regardez bien droit vers la caméra"
    override val qualityMissingLandmarks = "Éclairage insuffisant ou visage masqué"
    override val qualityReady = "Qualité optimale — Prêt pour capture"
    override val tvDefaultWelcome = "Bienvenue"
    override val tvDefaultSubtitle = "à notre cantine scolaire"
    override val tvDefaultFooter = "Ensemble pour une école meilleure"
    override val tvReceiverActiveFmt = "Récepteur TV actif • %s:%d"
    override val tvLatestCheckIn = "Dernier pointage"
    override val tvWaitingFirstStudent = "En attente du premier élève..."
    override val tvCheckedInToday = "Pointés aujourd'hui"
    override val tvRemaining = "Restants"
    override val tvOverlayWelcome = "BIENVENUE"
    override val tvOverlayAccepted = "Pointage accepté"
    override val tvOverlayAlready = "DÉJÀ POINTÉ"
    override val tvOverlayAlreadyBody = "Votre passage d'aujourd'hui a déjà été enregistré%s."
    override val tvOverlayAlreadyAtFmt = " à %s"
    override val tvOverlayEnjoyMeal = "Merci et bon appétit !"
    override val tvOverlayVerificationRequired = "VÉRIFICATION REQUISE"
    override val tvOverlayContactSupervisor = "Veuillez contacter le surveillant à l'entrée."
    override val tvExitDesc = "Quitter le mode TV"
    override val dashboardTitle = "Tableau de bord"
    override val directorRole = "Directeur"
    override val directorMenuDesc = "Menu Directeur"
    override val launchTv169 = "Lancer l'Écran TV 16:9"
    override val switchToCheckIn = "Passer en mode Pointage"
    override val immediateLocalBackup = "Sauvegarde locale immédiate"
    override val dashboardCheckedInToday = "Pointés aujourd'hui"
    override val dashboardAbsent = "Absents"
    override val dashboardAttendanceRate = "Taux de présence"
    override val attendanceTrendTitle = "Évolution des pointages"
    override val byClassTitle = "Par classe"
    override val recentPassagesTitle = "Derniers passages enregistrés"
    override val noRecentPassages = "Aucun passage enregistré aujourd'hui."
    override val studentsTitle = "Gestion des élèves"
    override val studentsTitleShort = "Élèves"
    override val studentsCountFmt = "%d élève(s) affiché(s)"
    override val addStudentButton = "Ajouter un élève"
    override val addShortButton = "Ajouter"
    override val searchStudentPlaceholder = "Rechercher un élève, classe, badge..."
    override val filterAllClasses = "Toutes"
    override val sortPrefix = "Tri"
    override val sortByPrefix = "Trier par"
    override val sortByName = "Nom"
    override val sortByClass = "Classe"
    override val sortByBiometric = "Biométrie"
    override val tableHeaderAvatar = "Avatar"
    override val tableHeaderFullName = "Nom complet"
    override val tableHeaderClass = "Classe"
    override val tableHeaderStatus = "Statut"
    override val tableHeaderActions = "Actions"
    override val statusActive = "Actif"
    override val statusInactive = "Inactif"
    override val encryptedVectorBadgeFmt = "Vecteur chiffré actif • %s"
    override val badgeCodeSubFmt = "Badge %s"
    override val encryptedFaceChipFmt = "Visage chiffré • %s"
    override val toCaptureChipFmt = "À capturer • %s"
    override val recaptureButton = "Recapturer"
    override val captureShortButton = "Capturer"
    override val viewProfileOption = "Voir la fiche"
    override val editOption = "Modifier"
    override val captureFaceOption = "Capturer le visage"
    override val deleteOption = "Supprimer"
    override val noStudentsFound = "Aucun élève trouvé"
    override val previousPageDesc = "Page précédente"
    override val nextPageDesc = "Page suivante"
    override val deleteStudentConfirmTitle = "Supprimer l'élève ?"
    override val deleteStudentConfirmBodyFmt = "Voulez-vous supprimer définitivement %s (%s) et son vecteur facial chiffré ?"
    override val studentDetailPhotoLabel = "Photo de profil"
    override val studentDetailPhotoSet = "Photo enregistrée"
    override val studentDetailPhotoDefault = "Avatar par défaut"
    override val studentDetailBadgeLabel = "Code Badge QR"
    override val studentDetailGenderLabel = "Genre"
    override val genderGirl = "Fille"
    override val genderBoy = "Garçon"
    override val genderGirlPresent = "Fille (Présente)"
    override val genderBoyPresent = "Garçon (Présent)"
    override val studentDetailConsentLabel = "Consentement parental"
    override val consentGranted = "Accordé"
    override val consentPending = "En attente"
    override val studentDetailBiometricLabel = "Vecteur biométrique"
    override val notEnrolled = "Non enregistré"
    override val enableConsentAndCapture = "Activer le consentement & capturer"
    override val clearFaceVectorOnly = "Supprimer le vecteur facial uniquement"
    override val addStudentDialogTitle = "Ajouter un élève"
    override val studentProfileDialogTitle = "Fiche élève"
    override val fullNameFieldLabel = "Nom complet"
    override val firstNameFieldLabel = "Prénom"
    override val lastNameFieldLabel = "Nom"
    override val classFieldLabel = "Classe"
    override val badgeQrFieldLabel = "Code Badge QR"
    override val profilePhotoFieldLabel = "Photo de profil"
    override val profilePhotoChooseButton = "Choisir une photo"
    override val profilePhotoChangeButton = "Changer"
    override val profilePhotoRemoveButton = "Supprimer"
    override val profilePhotoActiveHint = "Photo personnalisée affichée sur la fiche et le pointage"
    override val profilePhotoDefaultHint = "Optionnel • Avatar illustré utilisé par défaut"
    override val activeCanteenSwitchLabel = "Élève actif à la cantine"
    override val parentalConsentSwitchLabel = "Consentement parental biométrie"
    override val parentalConsentSwitchSub = "Vecteur chiffré uniquement, aucune capture caméra conservée"
    override val biometricModelTitle = "Modèle facial biométrique"
    override val vectorDimensionsFmt = "Vecteur %dD chiffré (%s)"
    override val noVectorRecorded = "Aucun vecteur enregistré"
    override val captureFaceButton = "Capturer le visage"
    override val noOriginalPhotoStored = "Aucune photo de capture caméra conservée sur l'appareil"
    override val deleteFaceVectorButton = "Supprimer le vecteur facial"
    override val saveButton = "Enregistrer"
    override val closeButton = "Fermer"
    override val historyTitle = "Historique des pointages"
    override val csvButton = "CSV"
    override val pickDateDesc = "Choisir une date"
    override val presentPlural = "Présents"
    override val absentPlural = "Absents"
    override val attendanceRateLabel = "Taux de présence"
    override val searchHistoryPlaceholder = "Rechercher un élève ou une classe..."
    override val searchShortPlaceholder = "Rechercher..."
    override val filterAll = "Tous"
    override val tableHeaderTime = "Heure"
    override val tableHeaderStudent = "Élève"
    override val statusPresent = "Présent"
    override val statusAbsent = "Absent"
    override val methodQrBadge = "Badge QR"
    override val methodManual = "Vérification manuelle"
    override val methodManualShort = "Manuel"
    override val methodFacial = "Reconnaissance faciale"
    override val methodFacialShort = "Facial"
    override val noMatchingAttendance = "Aucun pointage correspondant"
    override val validateButton = "Valider"
    override val markPresentActionDesc = "Marquer présent"
    override val markAbsentActionDesc = "Marquer absent"
    override val classesTitle = "Classes"
    override val addClassButton = "Ajouter une classe"
    override val classStudentsPresentFmt = "%d / %d élèves présents aujourd'hui"
    override val newClassTitle = "Nouvelle classe"
    override val classNameFieldLabel = "Nom de classe (ex: CM2 A)"
    override val classLevelFieldLabel = "Niveau (CP, CE1, CE2, CM1, CM2)"
    override val teacherFieldLabel = "Enseignant(e)"
    override val statisticsTitle = "Statistiques"
    override val methodStatFacial = "Reconnaissance faciale"
    override val methodStatQr = "Badge / QR Code"
    override val methodStatManual = "Vérification manuelle"
    override val attendanceRateByClassToday = "Taux de présence par classe (Aujourd'hui)"
    override val settingsTitle = "Paramètres"
    override val tabGeneral = "Général"
    override val tabCamera = "Caméra"
    override val tabRecognition = "Reconnaissance"
    override val tabTvDisplay = "Affichage TV"
    override val operatingModeLabel = "Mode de fonctionnement"
    override val modeAutomatic = "Automatique"
    override val modeManual = "Manuel"
    override val notificationSoundLabel = "Son des notifications"
    override val soundPreviewHint = "Tester les signaux sonores :"
    override val soundPreviewAccepted = "Validé"
    override val soundPreviewAlready = "Déjà pointé"
    override val soundPreviewUnknown = "Non reconnu"
    override val appThemeLabel = "Thème de l'application"
    override val themeLight = "Clair"
    override val themeDark = "Sombre"
    override val themeSystem = "Système"
    override val languageLabel = "Langue"
    override val backupSectionTitle = "Sauvegarde et données faciales"
    override val enrolledProfilesBannerFmt = "%d profil(s) facial(aux) chiffré(s) • Modèle %s (%dD)"
    override val zeroPhotosVerifiedText = "Vérifié : 0 image de capture caméra conservée sur l'appareil."
    override val tempImagesCleanupText = "Nettoyage des images temporaires actif."
    override val exportBackupButton = "Exporter (.ehbackup)"
    override val importBackupButton = "Importer"
    override val importArchiveLongButton = "Importer une archive"
    override val localEncryptedBackupButton = "Sauvegarde locale chiffrée"
    override val csvCheckInsButton = "Pointages CSV"
    override val exportCsvCheckInsLongButton = "Exporter pointages CSV"
    override val recentLocalArchivesLabel = "Archives locales chiffrées récentes :"
    override val kilobyteUnit = "Ko"
    override val restoreButton = "Restaurer"
    override val decryptBackupTitle = "Déchiffrer la sauvegarde"
    override val filePrefixFmt = "Fichier : %s"
    override val archivePasswordLabel = "Mot de passe de l'archive"
    override val verifyButton = "Vérifier"
    override val wrongPasswordOrAltered = "Mot de passe incorrect ou fichier altéré."
    override val invalidBackupFormat = "Format de sauvegarde invalide."
    override val localEncryptedBackupDialogTitle = "Sauvegarde chiffrée locale"
    override val exportEncryptedArchiveDialogTitle = "Exporter l'archive chiffrée"
    override val archiveEncryptionInfoFmt = "L'archive contient les identifiants élèves et vecteurs faciaux (%s, %dD), chiffrés par AES-256-GCM + HMAC-SHA256. Aucune capture caméra n'est incluse."
    override val includeAllLocalDbCheckbox = "Inclure toute la base locale (classes et pointages)"
    override val passwordMin4Label = "Mot de passe (min. 4 caractères)"
    override val confirmPasswordLabel = "Confirmer le mot de passe"
    override val passwordMin4Error = "Utilisez au moins 4 caractères."
    override val passwordMismatchError = "Les mots de passe ne correspondent pas."
    override val encryptActionButton = "Chiffrer"
    override val confirmImportTitle = "Confirmer l'importation"
    override val integrityVerifiedText = "Intégrité HMAC-SHA256 et compatibilité du modèle vérifiées :"
    override val exportDateLineFmt = "• Date d'export : %s"
    override val facialModelLineFmt = "• Modèle facial : %s (%dD)"
    override val studentsInArchiveLineFmt = "• Élèves dans l'archive : %d"
    override val vectorProfilesLineFmt = "• Profils faciaux vectoriels : %d"
    override val noOriginalPhotoLine = "• Aucune image de capture caméra contenue"
    override val restoreWarningText = "Attention : cette action remplacera les profils actuels sur cet appareil. Confirmez-vous la restauration ?"
    override val useFrontCameraLabel = "Utiliser la caméra frontale"
    override val showCyanFrameLabel = "Afficher le cadre de détection cyan"
    override val highResCaptureLabel = "Capture haute résolution"
    override val autoReturnDelayLabel = "Délai de retour automatique"
    override val secondsUnitShort = "s"
    override val confidenceThresholdLabel = "Seuil de confiance faciale"
    override val qrFallbackLabel = "Pointage alternatif par Badge / QR code"
    override val keystoreEncryptionLabel = "Chiffrement Android Keystore AES-256-GCM"
    override val requireConsentLabel = "Exiger le consentement parental (mineurs)"
    override val secureBiometricStorageFmt = "Stockage biométrique sécurisé : %d vecteur(s) chiffré(s), 0 capture caméra stockée (%s)."
    override val verifiedWord = "vérifié"
    override val inProgressWord = "en cours"
    override val purgeAllVectorsButton = "Purger tous les vecteurs faciaux locaux"
    override val tvWelcomeTitleLabel = "Titre de bienvenue TV"
    override val tvSubtitleLabel = "Sous-titre TV"
    override val tvFooterMessageLabel = "Message bandeau inférieur TV"
    override val tvShowClassLabel = "Afficher la classe de l'élève sur TV"
    override val tvShowRemainingLabel = "Afficher le compteur des élèves restants"
    override val snackStudentSavedFmt = "Élève enregistré : %s"
    override val snackFaceEnrolledFmt = "Vecteur facial chiffré enregistré pour %s"
    override val snackFaceClearedFmt = "Empreinte faciale supprimée pour %s"
    override val snackStudentDeletedFmt = "%s supprimé définitivement"
    override val snackClassAddedFmt = "Classe %s ajoutée"
    override val snackClassDeletedFmt = "Classe %s supprimée"
    override val snackSettingsSaved = "Paramètres enregistrés localement"
    override val snackLocalBackupCreatedFmt = "Sauvegarde chiffrée créée (%d élèves)"
    override val snackArchiveImportedFmt = "%d profil(s) importé(s) et rechiffré(s) localement"
    override val snackBiometricsPurgedFmt = "%d vecteur(s) facial(aux) supprimé(s) localement"
    override val snackMarkedPresentFmt = "%s marqué présent"
    override val snackMarkedAbsentFmt = "%s marqué absent"
    override val defaultTeacherName = "Enseignant"
    override val schoolSetupTitle = "Configuration de l'établissement"
    override val schoolSetupSubtitle = "Saisissez le nom exact de votre établissement scolaire pour l'afficher sur les écrans et la télévision."
    override val schoolNameFieldLabel = "Nom de l'établissement"
    override val schoolNamePlaceholder = "ex : متوسطة الإخوة قنيني"
    override val continueButton = "Valider et continuer"
    override val voiceAssistantLabel = "Synthèse vocale (Accueil Marhaban)"
    override val voiceAssistantLanguageLabel = "Langue de l'assistante vocale"
    override val voiceLangFrench = "🇫🇷 Français"
    override val voiceLangArabic = "🇸🇦 Arabe (العربية)"
    override val voiceSpeechRateLabel = "Vitesse de prononciation"
    override val testVoiceButton = "Tester la voix"
    override val ttsVoiceMissingArabicHint = "Voix arabe hors-ligne absente sur cet appareil : repli français actif."
    override val ttsVoiceMissingFrenchHint = "Voix française hors-ligne absente : vérifiez les paramètres vocaux Android."
    override val voiceReadyNeural = "Voix haute qualité hors-ligne prête"
    override val voiceNeuralCacheFmt = "Voix neurale arabe & français active • Cache hors-ligne : %d / %d élèves"
    override val precacheVoicesButton = "Préparer hors-ligne"
    override val precachingVoicesProgressFmt = "Préparation (%d/%d)..."
    override val installArabicVoiceButton = "Installer voix arabe"
    override val openTtsSettingsButton = "Paramètres voix"
    override val fullscreenScanButton = "Plein écran"
    override val exitFullscreenButton = "Réduire"
    override val startScanningButton = "Commencer"
    override val stopScanningButton = "Arrêter"
    override val pressStartPrompt = "Appuyez sur « Commencer » pour activer la caméra"
    override val cameraStandby = "Caméra en veille"
    override val cameraStandbyShort = "Veille"
    override val editClassTitle = "Modifier la classe"
    override val snackClassUpdatedFmt = "Classe %s mise à jour"
    override val tvLiveStreamBadge = "CAMÉRA EN DIRECT"
    override val tvTestStudentName = "Élève Test"
    override val tvTestClassName = "Classe"
    override val dualDbCardTitle = "Bases SQLite séparées (/ecole/)"
    override val dualDbCardSubtitle = "Enregistre directement dans Download/ecole/database.db (élèves, classes, pointages) et Download/ecole/visages.db (vecteurs faciaux capturés)."
    override val exportDualDbButton = "Exporter vers /ecole/"
    override val importDualDbButton = "Uploader / Charger (.db)"
    override val snackDualDbExportSuccessFmt = "Bases exportées dans %s (%d élèves, %d vecteurs de visages)"
    override val snackDualDbExportErrorFmt = "Erreur d'export SQLite : %s"
    override val snackDualDbImportSuccessFmt = "Base restaurée : %d élève(s) et %d vecteur(s) facial(aux)"
    override val snackVisagesOnlyImportedFmt = "%d vecteur(s) de visage(s) associé(s) depuis visages.db"
    override val snackDualDbInvalidFiles = "Fichiers database.db ou visages.db introuvables ou invalides"
    override val uploadDualDbTitle = "Uploader une base SQLite (.db)"
    override val uploadDualDbSubtitle = "Chargez vos fichiers database.db et/ou visages.db depuis l'appareil pour utiliser directement les élèves et vecteurs faciaux dans l'application."
    override val pickDatabaseFileButton = "Choisir database.db"
    override val pickVisagesFileButton = "Choisir visages.db"
    override val pickBothDbFilesButton = "Sélectionner plusieurs (.db)"
    override val loadFromEcoleFolderButton = "Charger depuis /ecole/"
    override val dualDbSchoolReadyFmt = "%s • %d classe(s) • %d élève(s) • %d pointage(s)"
    override val dualDbVisagesReadyFmt = "%s • %d vecteur(s) de visage(s) prêt(s)"
    override val dualDbNoFileSelected = "Aucun fichier sélectionné"
    override val confirmLoadDatabaseButton = "Charger et activer"
    override val dualDbReplaceWarning = "Les élèves, classes et vecteurs faciaux seront chargés et chiffrés localement pour une reconnaissance immédiate."
    override val snackDualDbNotFoundInEcole = "Aucun fichier trouvé dans Download/ecole/. Choisissez un fichier (.db) manuellement."
    override val voiceReadWhatLabel = "Quoi lire (Nom / Prénom)"
    override val voiceReadFirstOnly = "Prénom"
    override val voiceReadLastOnly = "Nom"
    override val voiceReadFirstLast = "Prénom + Nom"
    override val voiceReadLastFirst = "Nom + Prénom"
    override val voiceCustomGreetingLabel = "Salutation personnalisée"
    override val voiceCustomGreetingPlaceholder = "Par défaut : Marhabane / مرحباً"
    override val voiceGreetingPresetDefault = "Par défaut"
    override val voiceClosingSwitchLabel = "Ajouter une formule de fin (ex : Bon appétit)"
    override val voiceCustomClosingLabel = "Formule de fin"
    override val voiceCustomClosingPlaceholder = "ex : Bon appétit"
    override val voicePreviewPhraseLabel = "Phrase lue : %s"
    override val voiceSampleFirstName = "Inès"
    override val voiceSampleLastName = "Benali"
    override val mealsScreenTitle = "Menu de la Cantine"
    override val mealsScreenSubtitle = "Planification des repas sur 5 jours • Dimanche à Jeudi"
    override val mealsQuickEditButton = "Modification rapide"
    override val mealsQuickEditShort = "Modif. rapide"
    override val mealsResetDefaultsButton = "Menu type algérien"
    override val mealsTodayBadge = "Aujourd'hui"
    override val mealsModifiedBadge = "Modifié"
    override val mealsMainDishLabel = "Plat principal"
    override val mealsSideDishLabel = "2ème plat (Accompagnement)"
    override val mealsDessertLabel = "Dessert"
    override val mealsStyleVisualLabel = "Illustration 3D du plat"
    override val mealsSaveDayButton = "Enregistrer ce jour"
    override val mealsEditDayButton = "Modifier"
    override val mealsQuickSheetTitle = "Changement de dernière minute"
    override val mealsQuickSheetSubtitle = "Ajustez instantanément le menu d'un jour sans quitter votre suivi."
    override val mealsQuickPresetsLabel = "Spécialités rapides"
    override val mealsQuickApplyButton = "Appliquer immédiatement"
    override val mealsDaySunday = "Dimanche"
    override val mealsDayMonday = "Lundi"
    override val mealsDayTuesday = "Mardi"
    override val mealsDayWednesday = "Mercredi"
    override val mealsDayThursday = "Jeudi"
    override val mealsDaySunShort = "Dim"
    override val mealsDayMonShort = "Lun"
    override val mealsDayTueShort = "Mar"
    override val mealsDayWedShort = "Mer"
    override val mealsDayThuShort = "Jeu"
    override val dishStyleCouscous = "Couscous"
    override val dishStyleTlitli = "Tlitli"
    override val dishStyleRiz = "Riz"
    override val dishStyleLoubia = "Loubia / Lentilles"
    override val dishStylePuree = "Purée"
    override val homeMenuHeader = "Au Menu • Cantine"
    override val homeMenuSubheader = "Spécialités algériennes"
    override val homeMenuManageAction = "Gérer 5 jours"
    override val snackMealSavedFmt = "Menu de %s enregistré"
    override val snackMealQuickUpdatedFmt = "Changement rapide appliqué pour %s"
    override val snackMealsResetDefaults = "Menu algérien 5 jours restauré"
    override val mealsCatalogTitle = "Mes plats & desserts"
    override val mealsCatalogSubtitle = "Ajoutez d'autres plats et desserts avec photo pour les réutiliser sur les 5 jours."
    override val mealsAddDishButton = "Ajouter un plat"
    override val mealsAddDessertButton = "Ajouter un dessert"
    override val mealsTabDishes = "Plat principal"
    override val mealsTabSides = "2ème plat"
    override val mealsTabDesserts = "Desserts"
    override val mealsCatalogEmptyDishes = "Aucun plat principal ajouté. Appuyez sur le bouton + pour ajouter un plat avec photo."
    override val mealsCatalogEmptySides = "Aucun 2ème plat personnalisé ajouté. Utilisez la salade par défaut ou appuyez sur +."
    override val mealsCatalogEmptyDesserts = "Aucun dessert personnalisé ajouté. Appuyez sur le bouton + pour ajouter un dessert avec photo."
    override val mealsDialogAddDishTitle = "Nouveau plat principal avec photo"
    override val mealsDialogAddSideTitle = "Nouveau 2ème plat avec photo"
    override val mealsDialogAddDessertTitle = "Nouveau dessert avec photo"
    override val mealsItemNameLabel = "Nom du plat, 2ème plat ou dessert"
    override val mealsItemPhotoLabel = "Photo"
    override val mealsChoosePhotoButton = "Choisir une photo"
    override val mealsChangePhotoButton = "Changer"
    override val mealsRemovePhotoButton = "Retirer"
    override val mealsAssignToDayFmt = "Mettre pour %s"
    override val mealsQuickPickSavedLabel = "Plats & desserts enregistrés"
    override val snackCustomMealAddedFmt = "Ajouté : %s"
    override val snackCustomMealDeletedFmt = "Supprimé : %s"
    override val tvTodayMenuHeader = "Plat du jour"
    override val mealsBuiltInSidesLabel = "2ème plat par défaut avec photo"
    override val mealsBuiltInDessertsLabel = "Desserts prêts avec photo"
    override val sideSalade = "Salade fraîche"
    override val dessertYaourt = "Yaourt"
    override val dessertBanane = "Banane"
    override val dessertPomme = "Pomme"
    override val dessertPeche = "Pêche"
    override val dessertFromage = "Fromage"
    override val dessertJus = "Jus (brique 33cl)"
    override val directorProfileTitle = "Profil Directeur"
    override val directorRoleSubtitle = "Administration • Cantine"
    override val directorCastToTvButton = "Caster à la télé"
    override val directorCastLiveStatus = "Diffusion en direct"
    override val directorCastReadyStatus = "Temps réel • Sans latence"
    override val directorOpenDashboardQuick = "Tableau de bord"
    override val tabSound = "Son"
    override val settingsSoundSectionTitle = "Notifications & Alertes sonores"
    override val settingsVoiceSectionTitle = "Synthèse vocale & Accueil"
    override val statsFilterDay = "Jour"
    override val statsFilterWeek = "Semaine"
    override val statsFilterMonth = "Mois"
    override val statsFilterQuarter = "Trimestre"
    override val statsFilterYear = "Année"
    override val statsFilterCustom = "Personnalisé"
    override val statsPickDateButton = "Choisir la date"
    override val statsPickRangeButton = "Choisir la période"
    override val statsQuarterFmt = "T%d %d"
    override val statsCustomRangeTitle = "Période personnalisée"
    override val statsApplyRangeButton = "Appliquer"
    override val statsPeriodSummaryTitle = "Fréquentation sur la période"
    override val statsTotalMealsServedLabel = "Repas servis"
    override val statsAverageRateLabel = "Taux moyen"
    override val statsActiveDaysFmt = "%d jour(s) actif(s)"
    override val statsDailyBreakdownTitle = "Évolution de la fréquentation"
    override val statsClassConsumptionTitle = "Consommation par classe"
    override val statsClassMealsCountFmt = "%d repas • %d%%"
    override val statsMealChoicesTitle = "Choix des repas servis"
    override val statsMainDishesSection = "Plats principaux"
    override val statsSidesSection = "2èmes plats"
    override val statsDessertsSection = "Desserts"
    override val statsServingsCountFmt = "%d portion(s)"
    override val statsNoPeriodRecords = "Aucun pointage enregistré sur cette période."
    override val statsPrevPeriodDesc = "Période précédente"
    override val statsNextPeriodDesc = "Période suivante"
}

object ArabicStrings : HorizonStrings {
    override val languageCode = "AR"
    override val appName = "المدرسة"
    override val schoolSubtitle = "المطعم المدرسي"
    override val navCheckIn = "تسجيل الحضور"
    override val navMeals = "الوجبات"
    override val navDashboard = "لوحة القيادة"
    override val navDashboardShort = "الرئيسية"
    override val navStudents = "التلاميذ"
    override val navClasses = "الأقسام"
    override val navHistory = "السجل"
    override val navStatistics = "الإحصائيات"
    override val navTvDisplay = "شاشة التلفاز"
    override val navSettings = "الإعدادات"
    override val navSettingsShort = "الإعدادات"
    override val navLogout = "تسجيل الخروج"
    override val navAdminMode = "وضع الإدارة"
    override val unlockAdminDesc = "فتح وضع الإدارة"
    override val backToCheckInDesc = "العودة إلى التسجيل"
    override val mainMenuDesc = "القائمة الرئيسية"
    override val tvScreenDesc = "شاشة التلفاز"
    override val adminButtonLabel = "الإدارة"
    override val adminAccessTitle = "دخول الإدارة"
    override val adminPinPrompt = "أدخل رمز PIN الإداري لمغادرة وضع الكشك (الافتراضي: 1234)."
    override val adminPinLabel = "رمز PIN"
    override val adminPinIncorrect = "رمز PIN غير صحيح"
    override val unlockButton = "فتح القفل"
    override val cancelButton = "إلغاء"
    override val kioskLockedSnackbar = "تم قفل وضع الكشك (رمز الإدارة: 1234)"
    override val archiveExportSuccess = "تم تصدير الأرشيف المشفر بنجاح"
    override val fileReadError = "تعذر قراءة الملف المحدد"
    override val csvExportSuccess = "تم حفظ ملف CSV بنجاح"
    override val importDialogTitle = "استيراد أرشيف مشفر"
    override val importDialogSubtitle = "أدخل كلمة مرور الحماية للتحقق من سلامة الملف وتوافق المتجهات الوجهية."
    override val passwordLabel = "كلمة المرور"
    override val verifyArchiveButton = "التحقق من الأرشيف"
    override val wrongPasswordOrCorruptArchive = "كلمة المرور غير صحيحة أو الأرشيف تالف."
    override val incompatibleModelFmt = "نموذج الوجه غير متوافق (%s ≠ %s)."
    override val incompatibleDimensionFmt = "أبعاد المتجهات غير متوافقة (%dD ≠ %dD)."
    override val invalidArchiveFile = "هذا الملف ليس أرشيفاً صالحاً لمدرسة الأفق."
    override val castHeaderConnected = "متصل بالتلفاز"
    override val castHeaderIdle = "بث التلفاز"
    override val castHeaderConnectedCompact = "متصل"
    override val castHeaderIdleCompact = "بث"
    override val castSheetTitle = "البث إلى التلفاز"
    override val castSheetSubtitle = "Google Cast وشبكة Android TV المحلية"
    override val castSearchDesc = "بحث"
    override val closeDesc = "إغلاق"
    override val castConnectedTitle = "متصل بالتلفاز"
    override val castTestButton = "اختبار العرض"
    override val castDisconnectButton = "قطع الاتصال"
    override val castDetectedDevices = "الأجهزة المكتشفة"
    override val castNoDevicesTitle = "لم يتم اكتشاف أي تلفاز تلقائياً على هذه الشبكة."
    override val castNoDevicesHint = "افتح شاشة التلفاز على تلفاز Android TV الخاص بالمطعم (نفس شبكة Wi-Fi) أو أدخل عنوان IP المحلي أدناه."
    override val castGoogleCastLabel = "Google Cast"
    override val castLocalTvLabelFmt = "تلفاز Android TV محلي (%s)"
    override val castIpPlaceholder = "عنوان IP للتلفاز (مثال: 192.168.1.45)"
    override val castConnectIpButton = "ربط"
    override val castSwitchToReceiverButton = "تحويل هذا الجهاز إلى مستقبل تلفاز"
    override val castStatusGmsMissing = "خدمات Google Play غير متوفرة: الاكتشاف المحلي عبر Wi-Fi نشط (دون إنترنت)."
    override val castStatusReady = "Google Cast جاهز + مستقبل Android TV محلي (دون إنترنت)."
    override val castStatusUnavailable = "Google Cast غير متاح على هذا الجهاز: الوضع المحلي نشط."
    override val castStatusConnectedFmt = "متصل بـ %s (Google Cast)"
    override val castStatusFailedFmt = "فشل اتصال Google Cast (رمز %d) — استخدم المستقبل المحلي."
    override val castLocalConnectedFmt = "متصل محلياً عبر Wi-Fi بـ %s"
    override val castBroadcastGoogleFmt = "تم البث (Google Cast): %s"
    override val castBroadcastLocalFmt = "تم البث (Wi-Fi محلي): %s"
    override val castBroadcastUnreachableFmt = "التلفاز المحلي غير متاح (%s:%d)"
    override val localOfflineBadge = "محلي • دون إنترنت"
    override val offlineBadgeShort = "دون إنترنت"
    override val tvButtonLabel = "TV"
    override val tvDisplay169Desc = "عرض التلفاز 16:9"
    override val placeFaceInFrame = "ضع وجهك داخل الإطار"
    override val cameraActive = "الكاميرا نشطة"
    override val cameraWaiting = "الكاميرا قيد الانتظار"
    override val cameraActiveShort = "نشطة"
    override val cameraWaitingShort = "انتظار"
    override val badgeManualButton = "بطاقة / يدوي"
    override val checkInStudentButton = "تسجيل تلميذ"
    override val badgeManualMobileButton = "التسجيل بالبطاقة أو يدوياً"
    override val todayCheckedInPillFmt = "%d مسجلون اليوم"
    override val cameraPermissionRequiredCheckIn = "مطلوب إذن الكاميرا للتعرف على الوجه"
    override val enableCameraButton = "تفعيل الكاميرا"
    override val noCameraDetected = "لم يتم العثور على كاميرا في هذا الجهاز"
    override val cameraUnavailableFallback = "الكاميرا غير متاحة: وضع البطاقة/اليدوي جاهز"
    override val checkInAcceptedTitle = "تم قبول التسجيل!"
    override val presentFemaleToday = "حاضرة اليوم"
    override val presentMaleToday = "حاضر اليوم"
    override val presentFemaleShort = "حاضرة"
    override val presentMaleShort = "حاضر"
    override val autoReturnCountdownFmt = "عودة تلقائية خلال %d ثوانٍ..."
    override val alreadyCheckedInTitle = "تم التسجيل مسبقاً اليوم"
    override val thanksForPassing = "شكراً لمرورك!"
    override val checkInRecordedAtFmt = "تم تسجيل الحضور على الساعة %s"
    override val unknownStudentTitle = "تلميذ غير معروف"
    override val contactSupervisorMessage = "يرجى الاتصال بالمشرف\nللتحقق."
    override val callSupervisorButton = "استدعاء المشرف"
    override val returnToCameraFmt = "العودة للكاميرا (%d ث)"
    override val supervisorSheetTitle = "تحقق المشرف / رمز QR"
    override val supervisorSearchPlaceholder = "الاسم، القسم أو رمز البطاقة (مثال: HORIZON-001)"
    override val supervisorSelectStudentPrompt = "اختر تلميذاً لتسجيل حضوره:"
    override val simulateUnknownButton = "تجربة غير معروف"
    override val checkInActionChip = "تسجيل"
    override val faceEnrollmentTitleFmt = "تسجيل الوجه • %s"
    override val faceModelLabelFmt = "%s • نموذج %s"
    override val closeCaptureDesc = "إغلاق الالتقاط"
    override val cameraPermissionRequiredEnroll = "مطلوب إذن الكاميرا لالتقاط المتجه البيومتري للوجه"
    override val authorizeCameraButton = "السماح بالكاميرا"
    override val noCameraAvailable = "لا توجد كاميرا متاحة على هذا الجهاز"
    override val cannotOpenCamera = "تعذر فتح الكاميرا"
    override val faceCapturedSuccessTitle = "تم تسجيل بصمة الوجه!"
    override val faceCapturedSuccessSub = "متجه مشفر • لا يتم حفظ أي صورة"
    override val noPhotoSavedLocalAes = "لا تُحفظ أي صورة • تشفير AES-GCM محلي"
    override val captureNowButton = "التقاط الآن"
    override val qualityNoFace = "ضع وجهك داخل الإطار"
    override val qualityMultipleFaces = "يجب أن يقف تلميذ واحد فقط أمام الكاميرا"
    override val qualityTooSmall = "اقترب قليلاً من الكاميرا"
    override val qualityOffCenter = "وسط وجهك داخل الإطار البيضاوي"
    override val qualityBadPose = "انظر مباشرة نحو الكاميرا"
    override val qualityMissingLandmarks = "إضاءة غير كافية أو الوجه مغطى"
    override val qualityReady = "جودة مثالية — جاهز للالتقاط"
    override val tvDefaultWelcome = "مرحباً بكم"
    override val tvDefaultSubtitle = "في مطعمنا المدرسي"
    override val tvDefaultFooter = "معاً من أجل مدرسة أفضل"
    override val tvReceiverActiveFmt = "مستقبل التلفاز نشط • %s:%d"
    override val tvLatestCheckIn = "آخر تسجيل"
    override val tvWaitingFirstStudent = "في انتظار أول تلميذ..."
    override val tvCheckedInToday = "المسجلون اليوم"
    override val tvRemaining = "المتبقون"
    override val tvOverlayWelcome = "مرحباً بكم"
    override val tvOverlayAccepted = "تم قبول التسجيل"
    override val tvOverlayAlready = "مسجل مسبقاً"
    override val tvOverlayAlreadyBody = "تم تسجيل مرورك اليوم مسبقاً%s."
    override val tvOverlayAlreadyAtFmt = " على الساعة %s"
    override val tvOverlayEnjoyMeal = "شكراً وشهية طيبة!"
    override val tvOverlayVerificationRequired = "مطلوب التحقق"
    override val tvOverlayContactSupervisor = "يرجى التوجه إلى المشرف عند المدخل."
    override val tvExitDesc = "مغادرة وضع التلفاز"
    override val dashboardTitle = "لوحة القيادة"
    override val directorRole = "المدير"
    override val directorMenuDesc = "قائمة المدير"
    override val launchTv169 = "تشغيل شاشة التلفاز 16:9"
    override val switchToCheckIn = "الانتقال إلى وضع التسجيل"
    override val immediateLocalBackup = "نسخ احتياطي محلي فوري"
    override val dashboardCheckedInToday = "المسجلون اليوم"
    override val dashboardAbsent = "الغائبون"
    override val dashboardAttendanceRate = "نسبة الحضور"
    override val attendanceTrendTitle = "تطور تسجيلات الحضور"
    override val byClassTitle = "حسب القسم"
    override val recentPassagesTitle = "آخر عمليات التسجيل"
    override val noRecentPassages = "لم يتم تسجيل أي مرور اليوم."
    override val studentsTitle = "إدارة التلاميذ"
    override val studentsTitleShort = "التلاميذ"
    override val studentsCountFmt = "%d تلميذ معروض"
    override val addStudentButton = "إضافة تلميذ"
    override val addShortButton = "إضافة"
    override val searchStudentPlaceholder = "ابحث عن تلميذ، قسم أو بطاقة..."
    override val filterAllClasses = "الكل"
    override val sortPrefix = "ترتيب"
    override val sortByPrefix = "ترتيب حسب"
    override val sortByName = "الاسم"
    override val sortByClass = "القسم"
    override val sortByBiometric = "البصمة"
    override val tableHeaderAvatar = "الصورة"
    override val tableHeaderFullName = "الاسم الكامل"
    override val tableHeaderClass = "القسم"
    override val tableHeaderStatus = "الحالة"
    override val tableHeaderActions = "إجراءات"
    override val statusActive = "نشط"
    override val statusInactive = "غير نشط"
    override val encryptedVectorBadgeFmt = "متجه مشفر نشط • %s"
    override val badgeCodeSubFmt = "بطاقة %s"
    override val encryptedFaceChipFmt = "وجه مشفر • %s"
    override val toCaptureChipFmt = "بانتظار الالتقاط • %s"
    override val recaptureButton = "إعادة الالتقاط"
    override val captureShortButton = "التقاط"
    override val viewProfileOption = "عرض البطاقة"
    override val editOption = "تعديل"
    override val captureFaceOption = "التقاط الوجه"
    override val deleteOption = "حذف"
    override val noStudentsFound = "لم يتم العثور على أي تلميذ"
    override val previousPageDesc = "الصفحة السابقة"
    override val nextPageDesc = "الصفحة التالية"
    override val deleteStudentConfirmTitle = "حذف التلميذ؟"
    override val deleteStudentConfirmBodyFmt = "هل تريد حذف %s (%s) ومتجه وجهه المشفر نهائياً؟"
    override val studentDetailPhotoLabel = "صورة الملف الشخصي"
    override val studentDetailPhotoSet = "صورة محفوظة"
    override val studentDetailPhotoDefault = "صورة رمزية افتراضية"
    override val studentDetailBadgeLabel = "رمز البطاقة QR"
    override val studentDetailGenderLabel = "الجنس"
    override val genderGirl = "بنت"
    override val genderBoy = "ولد"
    override val genderGirlPresent = "بنت (حاضرة)"
    override val genderBoyPresent = "ولد (حاضر)"
    override val studentDetailConsentLabel = "موافقة الولي"
    override val consentGranted = "ممنوحة"
    override val consentPending = "قيد الانتظار"
    override val studentDetailBiometricLabel = "المتجه البيومتري"
    override val notEnrolled = "غير مسجل"
    override val enableConsentAndCapture = "تفعيل الموافقة والالتقاط"
    override val clearFaceVectorOnly = "حذف متجه الوجه فقط"
    override val addStudentDialogTitle = "إضافة تلميذ"
    override val studentProfileDialogTitle = "بطاقة التلميذ"
    override val fullNameFieldLabel = "الاسم الكامل"
    override val firstNameFieldLabel = "الاسم الأول"
    override val lastNameFieldLabel = "اللقب"
    override val classFieldLabel = "القسم"
    override val badgeQrFieldLabel = "رمز البطاقة QR"
    override val profilePhotoFieldLabel = "صورة الملف الشخصي"
    override val profilePhotoChooseButton = "اختيار صورة"
    override val profilePhotoChangeButton = "تغيير"
    override val profilePhotoRemoveButton = "إزالة"
    override val profilePhotoActiveHint = "تُعرض الصورة الشخصية في البطاقة وشاشة التسجيل"
    override val profilePhotoDefaultHint = "اختياري • تُستخدم الصورة الرمزية افتراضياً"
    override val activeCanteenSwitchLabel = "تلميذ نشط في المطعم"
    override val parentalConsentSwitchLabel = "موافقة الولي على البصمة"
    override val parentalConsentSwitchSub = "متجه مشفر فقط، دون حفظ أي صورة التقاط كاميرا"
    override val biometricModelTitle = "النموذج البيومتري للوجه"
    override val vectorDimensionsFmt = "متجه %dD مشفر (%s)"
    override val noVectorRecorded = "لا يوجد متجه مسجل"
    override val captureFaceButton = "التقاط الوجه"
    override val noOriginalPhotoStored = "لا تُحفظ أي صورة التقاط كاميرا أصلية على الجهاز"
    override val deleteFaceVectorButton = "حذف متجه الوجه"
    override val saveButton = "حفظ"
    override val closeButton = "إغلاق"
    override val historyTitle = "سجل الحضور"
    override val csvButton = "CSV"
    override val pickDateDesc = "اختر تاريخاً"
    override val presentPlural = "الحاضرون"
    override val absentPlural = "الغائبون"
    override val attendanceRateLabel = "نسبة الحضور"
    override val searchHistoryPlaceholder = "ابحث عن تلميذ أو قسم..."
    override val searchShortPlaceholder = "بحث..."
    override val filterAll = "الكل"
    override val tableHeaderTime = "الوقت"
    override val tableHeaderStudent = "التلميذ"
    override val statusPresent = "حاضر"
    override val statusAbsent = "غائب"
    override val methodQrBadge = "بطاقة QR"
    override val methodManual = "تحقق يدوي"
    override val methodManualShort = "يدوي"
    override val methodFacial = "التعرف على الوجه"
    override val methodFacialShort = "وجهي"
    override val noMatchingAttendance = "لا توجد تسجيلات مطابقة"
    override val validateButton = "تأكيد"
    override val markPresentActionDesc = "تعيين كحاضر"
    override val markAbsentActionDesc = "تعيين كغائب"
    override val classesTitle = "الأقسام"
    override val addClassButton = "إضافة قسم"
    override val classStudentsPresentFmt = "%d / %d تلاميذ حاضرون اليوم"
    override val newClassTitle = "قسم جديد"
    override val classNameFieldLabel = "اسم القسم (مثال: CM2 A)"
    override val classLevelFieldLabel = "المستوى (CP, CE1, CE2, CM1, CM2)"
    override val teacherFieldLabel = "الأستاذ(ة)"
    override val statisticsTitle = "الإحصائيات"
    override val methodStatFacial = "التعرف على الوجه"
    override val methodStatQr = "بطاقة / رمز QR"
    override val methodStatManual = "تحقق يدوي"
    override val attendanceRateByClassToday = "نسبة الحضور حسب القسم (اليوم)"
    override val settingsTitle = "الإعدادات"
    override val tabGeneral = "عام"
    override val tabCamera = "الكاميرا"
    override val tabRecognition = "التعرف"
    override val tabTvDisplay = "عرض التلفاز"
    override val operatingModeLabel = "نمط التشغيل"
    override val modeAutomatic = "تلقائي"
    override val modeManual = "يدوي"
    override val notificationSoundLabel = "صوت التنبيهات"
    override val soundPreviewHint = "تجربة نغمات التنبيه:"
    override val soundPreviewAccepted = "مقبول"
    override val soundPreviewAlready = "مسجل مسبقاً"
    override val soundPreviewUnknown = "غير معروف"
    override val appThemeLabel = "مظهر التطبيق"
    override val themeLight = "فاتح"
    override val themeDark = "داكن"
    override val themeSystem = "النظام"
    override val languageLabel = "اللغة"
    override val backupSectionTitle = "النسخ الاحتياطي وبيانات الوجه"
    override val enrolledProfilesBannerFmt = "%d ملف(ات) وجه مشفرة • نموذج %s (%dD)"
    override val zeroPhotosVerifiedText = "مؤكد: 0 صورة التقاط كاميرا محفوظة على الجهاز."
    override val tempImagesCleanupText = "تنظيف الصور المؤقتة نشط."
    override val exportBackupButton = "تصدير (.ehbackup)"
    override val importBackupButton = "استيراد"
    override val importArchiveLongButton = "استيراد أرشيف"
    override val localEncryptedBackupButton = "نسخة احتياطية مشفرة محلية"
    override val csvCheckInsButton = "الحضور CSV"
    override val exportCsvCheckInsLongButton = "تصدير الحضور CSV"
    override val recentLocalArchivesLabel = "أحدث النسخ الاحتياطية المشفرة المحلية:"
    override val kilobyteUnit = "ك.ب"
    override val restoreButton = "استعادة"
    override val decryptBackupTitle = "فك تشفير النسخة"
    override val filePrefixFmt = "الملف: %s"
    override val archivePasswordLabel = "كلمة مرور الأرشيف"
    override val verifyButton = "تحقق"
    override val wrongPasswordOrAltered = "كلمة المرور غير صحيحة أو الملف معدل."
    override val invalidBackupFormat = "صيغة النسخة الاحتياطية غير صالحة."
    override val localEncryptedBackupDialogTitle = "نسخة مشفرة محلية"
    override val exportEncryptedArchiveDialogTitle = "تصدير الأرشيف المشفر"
    override val archiveEncryptionInfoFmt = "يحتوي الأرشيف على معرفات التلاميذ ومتجهات الوجه (%s, %dD)، مشفرة بـ AES-256-GCM + HMAC-SHA256. لا يتضمن أي صور التقاط كاميرا."
    override val includeAllLocalDbCheckbox = "تضمين كامل القاعدة المحلية (الأقسام والحضور)"
    override val passwordMin4Label = "كلمة المرور (4 أحرف على الأقل)"
    override val confirmPasswordLabel = "تأكيد كلمة المرور"
    override val passwordMin4Error = "استخدم 4 أحرف على الأقل."
    override val passwordMismatchError = "كلمتا المرور غير متطابقتين."
    override val encryptActionButton = "تشفير"
    override val confirmImportTitle = "تأكيد الاستيراد"
    override val integrityVerifiedText = "تم التحقق من سلامة HMAC-SHA256 وتوافق النموذج:"
    override val exportDateLineFmt = "• تاريخ التصدير: %s"
    override val facialModelLineFmt = "• نموذج الوجه: %s (%dD)"
    override val studentsInArchiveLineFmt = "• التلاميذ في الأرشيف: %d"
    override val vectorProfilesLineFmt = "• ملفات المتجهات الوجهية: %d"
    override val noOriginalPhotoLine = "• لا يحتوي على أي صور التقاط كاميرا"
    override val restoreWarningText = "تنبيه: سيؤدي هذا الإجراء إلى استبدال الملفات الحالية على هذا الجهاز. هل تؤكد الاستعادة؟"
    override val useFrontCameraLabel = "استخدام الكاميرا الأمامية"
    override val showCyanFrameLabel = "إظهار إطار التحديد السماوي"
    override val highResCaptureLabel = "التقاط عالي الدقة"
    override val autoReturnDelayLabel = "مهلة العودة التلقائية"
    override val secondsUnitShort = "ث"
    override val confidenceThresholdLabel = "عتبة الثقة للتعرف على الوجه"
    override val qrFallbackLabel = "التسجيل البديل عبر البطاقة / QR"
    override val keystoreEncryptionLabel = "تشفير Android Keystore AES-256-GCM"
    override val requireConsentLabel = "اشتراط موافقة الولي (القُصّر)"
    override val secureBiometricStorageFmt = "التخزين البيومتري الآمن: %d متجه مشفر، 0 صورة كاميرا مخزنة (%s)."
    override val verifiedWord = "مؤكد"
    override val inProgressWord = "قيد التحقق"
    override val purgeAllVectorsButton = "مسح جميع متجهات الوجه المحلية"
    override val tvWelcomeTitleLabel = "عنوان الترحيب على التلفاز"
    override val tvSubtitleLabel = "العنوان الفرعي للتلفاز"
    override val tvFooterMessageLabel = "رسالة الشريط السفلي للتلفاز"
    override val tvShowClassLabel = "إظهار قسم التلميذ على التلفاز"
    override val tvShowRemainingLabel = "إظهار عداد التلاميذ المتبقين"
    override val snackStudentSavedFmt = "تم حفظ التلميذ: %s"
    override val snackFaceEnrolledFmt = "تم حفظ متجه الوجه المشفر لـ %s"
    override val snackFaceClearedFmt = "تم حذف بصمة الوجه لـ %s"
    override val snackStudentDeletedFmt = "تم حذف %s نهائياً"
    override val snackClassAddedFmt = "تمت إضافة القسم %s"
    override val snackClassDeletedFmt = "تم حذف القسم %s"
    override val snackSettingsSaved = "تم حفظ الإعدادات محلياً"
    override val snackLocalBackupCreatedFmt = "تم إنشاء نسخة مشفرة (%d تلميذ)"
    override val snackArchiveImportedFmt = "تم استيراد وإعادة تشفير %d ملف(ات) محلياً"
    override val snackBiometricsPurgedFmt = "تم حذف %d متجه(ات) وجه محلياً"
    override val snackMarkedPresentFmt = "تم تسجيل حضور %s"
    override val snackMarkedAbsentFmt = "تم تسجيل غياب %s"
    override val defaultTeacherName = "أستاذ"
    override val schoolSetupTitle = "إعداد المؤسسة التربوية"
    override val schoolSetupSubtitle = "أدخل الاسم الكامل لمؤسستك ليظهر في واجهة التطبيق وعلى شاشة التلفاز."
    override val schoolNameFieldLabel = "اسم المؤسسة"
    override val schoolNamePlaceholder = "مثال: متوسطة الإخوة قنيني"
    override val continueButton = "حفظ ومتابعة"
    override val voiceAssistantLabel = "المساعدة الصوتية (الترحيب مرحباً)"
    override val voiceAssistantLanguageLabel = "لغة المساعدة الصوتية"
    override val voiceLangFrench = "🇫🇷 الفرنسية"
    override val voiceLangArabic = "🇸🇦 العربية"
    override val voiceSpeechRateLabel = "سرعة النطق"
    override val testVoiceButton = "تجربة الصوت"
    override val ttsVoiceMissingArabicHint = "حزمة الصوت العربي غير مثبتة على هذا الجهاز: يتم استخدام النطق البديل."
    override val ttsVoiceMissingFrenchHint = "حزمة الصوت الفرنسي غير مثبتة على هذا الجهاز: تحقق من إعدادات الصوت."
    override val voiceReadyNeural = "الصوت عالي الجودة جاهز دون إنترنت"
    override val voiceNeuralCacheFmt = "الصوت العصبي العربي والفرنسي نشط • الحفظ دون إنترنت: %d / %d تلميذ"
    override val precacheVoicesButton = "تجهيز دون إنترنت"
    override val precachingVoicesProgressFmt = "جارٍ التجهيز (%d/%d)..."
    override val installArabicVoiceButton = "تثبيت الصوت العربي"
    override val openTtsSettingsButton = "إعدادات الصوت"
    override val fullscreenScanButton = "ملء الشاشة"
    override val exitFullscreenButton = "تصغير"
    override val startScanningButton = "ابدأ"
    override val stopScanningButton = "إيقاف"
    override val pressStartPrompt = "اضغط على « ابدأ » لتشغيل الكاميرا"
    override val cameraStandby = "الكاميرا متوقفة"
    override val cameraStandbyShort = "متوقفة"
    override val editClassTitle = "تعديل القسم"
    override val snackClassUpdatedFmt = "تم تحديث القسم %s"
    override val tvLiveStreamBadge = "بث الكاميرا المباشر"
    override val tvTestStudentName = "تلميذ تجريبي"
    override val tvTestClassName = "القسم"
    override val dualDbCardTitle = "قواعد SQLite منفصلة (/ecole/)"
    override val dualDbCardSubtitle = "يحفظ مباشرة في Download/ecole/database.db (التلاميذ والأقسام والحضور) و Download/ecole/visages.db (متجهات الوجوه الملتقطة)."
    override val exportDualDbButton = "تصدير إلى /ecole/"
    override val importDualDbButton = "رفع / تحميل (.db)"
    override val snackDualDbExportSuccessFmt = "تم التصدير إلى %s (%d تلميذ، %d متجه وجه)"
    override val snackDualDbExportErrorFmt = "خطأ في تصدير SQLite: %s"
    override val snackDualDbImportSuccessFmt = "تمت استعادة القاعدة: %d تلميذ و %d متجه وجه"
    override val snackVisagesOnlyImportedFmt = "تم ربط %d متجه وجه من ملف visages.db"
    override val snackDualDbInvalidFiles = "ملفات database.db أو visages.db غير صالحة أو مفقودة"
    override val uploadDualDbTitle = "رفع قاعدة بيانات SQLite (.db)"
    override val uploadDualDbSubtitle = "قم بتحميل ملفات database.db و/أو visages.db من جهازك لاستخدام التلاميذ ومتجهات الوجوه مباشرة في التطبيق."
    override val pickDatabaseFileButton = "اختيار database.db"
    override val pickVisagesFileButton = "اختيار visages.db"
    override val pickBothDbFilesButton = "تحديد عدة ملفات (.db)"
    override val loadFromEcoleFolderButton = "تحميل من /ecole/"
    override val dualDbSchoolReadyFmt = "%s • %d قسم • %d تلميذ • %d سجل حضور"
    override val dualDbVisagesReadyFmt = "%s • %d متجه وجه جاهز"
    override val dualDbNoFileSelected = "لم يتم اختيار أي ملف"
    override val confirmLoadDatabaseButton = "تحميل وتفعيل"
    override val dualDbReplaceWarning = "سيتم تحميل التلاميذ والأقسام ومتجهات الوجوه وتشفيرها محلياً للتعرف الفوري."
    override val snackDualDbNotFoundInEcole = "لا توجد ملفات في Download/ecole/. اختر ملفاتك (.db) يدوياً."
    override val voiceReadWhatLabel = "ما يُقرأ (الاسم / اللقب)"
    override val voiceReadFirstOnly = "الاسم فقط"
    override val voiceReadLastOnly = "اللقب فقط"
    override val voiceReadFirstLast = "الاسم + اللقب"
    override val voiceReadLastFirst = "اللقب + الاسم"
    override val voiceCustomGreetingLabel = "تحية الترحيب المخصصة"
    override val voiceCustomGreetingPlaceholder = "افتراضي : مرحباً"
    override val voiceGreetingPresetDefault = "افتراضي"
    override val voiceClosingSwitchLabel = "إضافة عبارة ختامية (مثل : بالصحة و الهنا)"
    override val voiceCustomClosingLabel = "العبارة الختامية"
    override val voiceCustomClosingPlaceholder = "مثال : بالصحة و الهنا"
    override val voicePreviewPhraseLabel = "العبارة المنطوقة : %s"
    override val voiceSampleFirstName = "إيناس"
    override val voiceSampleLastName = "بن علي"
    override val mealsScreenTitle = "برنامج وجبات المطعم"
    override val mealsScreenSubtitle = "تخطيط الوجبات لمدة 5 أيام • الأحد إلى الخميس"
    override val mealsQuickEditButton = "تعديل سريع"
    override val mealsQuickEditShort = "تعديل سريع"
    override val mealsResetDefaultsButton = "القائمة الجزائرية الافتراضية"
    override val mealsTodayBadge = "اليوم"
    override val mealsModifiedBadge = "معدّل"
    override val mealsMainDishLabel = "الطبق الرئيسي"
    override val mealsSideDishLabel = "الطبق الثاني (المرافق)"
    override val mealsDessertLabel = "التحلية"
    override val mealsStyleVisualLabel = "التصميم ثلاثي الأبعاد للطبق"
    override val mealsSaveDayButton = "حفظ هذا اليوم"
    override val mealsEditDayButton = "تعديل"
    override val mealsQuickSheetTitle = "تعديل طارئ في اللحظة الأخيرة"
    override val mealsQuickSheetSubtitle = "غيّر وجبة اليوم فوراً بنقرة واحدة مع تحديث العرض الرئيسي مباشرة."
    override val mealsQuickPresetsLabel = "أطباق جزائرية سريعة"
    override val mealsQuickApplyButton = "تطبيق فوري"
    override val mealsDaySunday = "الأحد"
    override val mealsDayMonday = "الإثنين"
    override val mealsDayTuesday = "الثلاثاء"
    override val mealsDayWednesday = "الأربعاء"
    override val mealsDayThursday = "الخميس"
    override val mealsDaySunShort = "أحد"
    override val mealsDayMonShort = "إثن"
    override val mealsDayTueShort = "ثلا"
    override val mealsDayWedShort = "أرب"
    override val mealsDayThuShort = "خمي"
    override val dishStyleCouscous = "كسكس"
    override val dishStyleTlitli = "تليتلي"
    override val dishStyleRiz = "أرز"
    override val dishStyleLoubia = "لوبيا / عدس"
    override val dishStylePuree = "بطاطا مهروسة"
    override val homeMenuHeader = "قائمة المطعم اليوم"
    override val homeMenuSubheader = "أطباق جزائرية تقليدية"
    override val homeMenuManageAction = "إدارة 5 أيام"
    override val snackMealSavedFmt = "تم حفظ قائمة يوم %s"
    override val snackMealQuickUpdatedFmt = "تم تطبيق التعديل السريع ليوم %s"
    override val snackMealsResetDefaults = "تمت استعادة القائمة الجزائرية لـ 5 أيام"
    override val mealsCatalogTitle = "أطباقي وتحلياتي"
    override val mealsCatalogSubtitle = "أضف أطباقاً وتحليات أخرى مع صورها لاستخدامها مباشرة في برنامج 5 أيام."
    override val mealsAddDishButton = "إضافة طبق"
    override val mealsAddDessertButton = "إضافة تحلية"
    override val mealsTabDishes = "الطبق الرئيسي"
    override val mealsTabSides = "الطبق الثاني"
    override val mealsTabDesserts = "التحليات"
    override val mealsCatalogEmptyDishes = "لم تتم إضافة أي طبق رئيسي مخصص بعد. اضغط على زر + لإضافة طبق مع صورة."
    override val mealsCatalogEmptySides = "لم تتم إضافة أي طبق ثانٍ مخصص بعد. السلطة جاهزة افتراضياً أو اضغط على +."
    override val mealsCatalogEmptyDesserts = "لم تتم إضافة أي تحلية مخصصة بعد. اضغط على زر + لإضافة تحلية مع صورة."
    override val mealsDialogAddDishTitle = "طبق رئيسي جديد مع صورة"
    override val mealsDialogAddSideTitle = "طبق ثانٍ جديد مع صورة"
    override val mealsDialogAddDessertTitle = "تحلية جديدة مع صورة"
    override val mealsItemNameLabel = "اسم الطبق الرئيسي أو الثاني أو التحلية"
    override val mealsItemPhotoLabel = "الصورة"
    override val mealsChoosePhotoButton = "اختيار صورة"
    override val mealsChangePhotoButton = "تغيير"
    override val mealsRemovePhotoButton = "إزالة"
    override val mealsAssignToDayFmt = "تعيين ليوم %s"
    override val mealsQuickPickSavedLabel = "الأطباق والتحليات المحفوظة"
    override val snackCustomMealAddedFmt = "تمت الإضافة : %s"
    override val snackCustomMealDeletedFmt = "تم الحذف : %s"
    override val tvTodayMenuHeader = "طبق اليوم"
    override val mealsBuiltInSidesLabel = "الطبق الثاني الافتراضي بالصورة"
    override val mealsBuiltInDessertsLabel = "تحليات جاهزة بالصور"
    override val sideSalade = "سلطة طازجة"
    override val dessertYaourt = "ياغورت"
    override val dessertBanane = "موز"
    override val dessertPomme = "تفاح"
    override val dessertPeche = "خوخ"
    override val dessertFromage = "جبن"
    override val dessertJus = "عصير (علبة 33 سل)"
    override val directorProfileTitle = "ملف المدير"
    override val directorRoleSubtitle = "الإدارة • المطعم المدرسي"
    override val directorCastToTvButton = "البث إلى التلفاز"
    override val directorCastLiveStatus = "بث مباشر نشط"
    override val directorCastReadyStatus = "في الوقت الحقيقي • دون تأخير"
    override val directorOpenDashboardQuick = "لوحة القيادة"
    override val tabSound = "الصوت"
    override val settingsSoundSectionTitle = "الإشعارات والتنبيهات الصوتية"
    override val settingsVoiceSectionTitle = "النطق الصوتي والترحيب"
    override val statsFilterDay = "يوم"
    override val statsFilterWeek = "أسبوع"
    override val statsFilterMonth = "شهر"
    override val statsFilterQuarter = "ثلاثي"
    override val statsFilterYear = "سنة"
    override val statsFilterCustom = "مخصص"
    override val statsPickDateButton = "اختر التاريخ"
    override val statsPickRangeButton = "اختر الفترة"
    override val statsQuarterFmt = "الثلاثي %d %d"
    override val statsCustomRangeTitle = "فترة مخصصة"
    override val statsApplyRangeButton = "تطبيق"
    override val statsPeriodSummaryTitle = "الحضور خلال الفترة"
    override val statsTotalMealsServedLabel = "الوجبات المقدمة"
    override val statsAverageRateLabel = "متوسط النسبة"
    override val statsActiveDaysFmt = "%d يوم/أيام نشطة"
    override val statsDailyBreakdownTitle = "تطور الإقبال اليومي"
    override val statsClassConsumptionTitle = "الاستهلاك حسب القسم"
    override val statsClassMealsCountFmt = "%d وجبة • %d%%"
    override val statsMealChoicesTitle = "اختيارات الوجبات المقدمة"
    override val statsMainDishesSection = "الأطباق الرئيسية"
    override val statsSidesSection = "الأطباق الثانية"
    override val statsDessertsSection = "التحليات"
    override val statsServingsCountFmt = "%d حصة"
    override val statsNoPeriodRecords = "لا توجد تسجيلات حضور في هذه الفترة."
    override val statsPrevPeriodDesc = "الفترة السابقة"
    override val statsNextPeriodDesc = "الفترة التالية"
}

object EnglishStrings : HorizonStrings {
    override val languageCode = "EN"
    override val appName = "School"
    override val schoolSubtitle = "School Canteen"
    override val navCheckIn = "Check-In"
    override val navMeals = "Meals"
    override val navDashboard = "Dashboard"
    override val navDashboardShort = "Home"
    override val navStudents = "Students"
    override val navClasses = "Classes"
    override val navHistory = "History"
    override val navStatistics = "Statistics"
    override val navTvDisplay = "TV Screen"
    override val navSettings = "Settings"
    override val navSettingsShort = "Settings"
    override val navLogout = "Lock / Exit"
    override val navAdminMode = "Admin Mode"
    override val unlockAdminDesc = "Unlock Admin"
    override val backToCheckInDesc = "Back to Check-In"
    override val mainMenuDesc = "Main Menu"
    override val tvScreenDesc = "TV Screen"
    override val adminButtonLabel = "Admin"
    override val adminAccessTitle = "Administrator Access"
    override val adminPinPrompt = "Enter the administrator PIN to exit Kiosk mode (default: 1234)."
    override val adminPinLabel = "PIN Code"
    override val adminPinIncorrect = "Incorrect PIN code"
    override val unlockButton = "Unlock"
    override val cancelButton = "Cancel"
    override val kioskLockedSnackbar = "Kiosk mode locked (Admin PIN: 1234)"
    override val archiveExportSuccess = "Encrypted archive exported successfully"
    override val fileReadError = "Unable to read the selected file"
    override val csvExportSuccess = "CSV export saved successfully"
    override val importDialogTitle = "Import Encrypted Archive"
    override val importDialogSubtitle = "Enter the archive password to verify integrity and facial embedding compatibility."
    override val passwordLabel = "Password"
    override val verifyArchiveButton = "Verify Archive"
    override val wrongPasswordOrCorruptArchive = "Incorrect password or corrupted archive."
    override val incompatibleModelFmt = "Incompatible face model (%s ≠ %s)."
    override val incompatibleDimensionFmt = "Incompatible embedding dimensions (%dD ≠ %dD)."
    override val invalidArchiveFile = "This file is not a valid Horizon School archive."
    override val castHeaderConnected = "Connected to TV"
    override val castHeaderIdle = "Cast TV"
    override val castHeaderConnectedCompact = "Connected"
    override val castHeaderIdleCompact = "Cast"
    override val castSheetTitle = "Cast to Television"
    override val castSheetSubtitle = "Google Cast & Local Android TV"
    override val castSearchDesc = "Refresh"
    override val closeDesc = "Close"
    override val castConnectedTitle = "Connected to TV"
    override val castTestButton = "Test Display"
    override val castDisconnectButton = "Disconnect"
    override val castDetectedDevices = "Detected Devices"
    override val castNoDevicesTitle = "No TV detected automatically on this network."
    override val castNoDevicesHint = "Open TV Screen on the canteen Android TV (same Wi-Fi) or enter its local IP address below."
    override val castGoogleCastLabel = "Google Cast"
    override val castLocalTvLabelFmt = "Local Wi-Fi Android TV (%s)"
    override val castIpPlaceholder = "Android TV IP (e.g. 192.168.1.45)"
    override val castConnectIpButton = "Connect"
    override val castSwitchToReceiverButton = "Switch this device to TV Receiver mode"
    override val castStatusGmsMissing = "Google Play Services unavailable: local Android TV Wi-Fi discovery active (100% offline)."
    override val castStatusReady = "Google Cast ready + local Android TV receiver (offline)."
    override val castStatusUnavailable = "Google Cast unavailable on this device: local Android TV mode active."
    override val castStatusConnectedFmt = "Connected to %s (Google Cast)"
    override val castStatusFailedFmt = "Google Cast connection failed (code %d) — use local Wi-Fi receiver."
    override val castLocalConnectedFmt = "Connected over local Wi-Fi to %s"
    override val castBroadcastGoogleFmt = "Broadcast (Google Cast): %s"
    override val castBroadcastLocalFmt = "Broadcast (Local Wi-Fi): %s"
    override val castBroadcastUnreachableFmt = "Local TV unreachable (%s:%d)"
    override val localOfflineBadge = "Local • Offline"
    override val offlineBadgeShort = "Offline"
    override val tvButtonLabel = "TV"
    override val tvDisplay169Desc = "16:9 TV Display"
    override val placeFaceInFrame = "Place your face inside the frame"
    override val cameraActive = "Camera active"
    override val cameraWaiting = "Camera standby"
    override val cameraActiveShort = "Active"
    override val cameraWaitingShort = "Waiting"
    override val badgeManualButton = "Badge / Manual"
    override val checkInStudentButton = "Check in student"
    override val badgeManualMobileButton = "Badge / Manual Check-In"
    override val todayCheckedInPillFmt = "%d checked in today"
    override val cameraPermissionRequiredCheckIn = "Camera permission required for face recognition"
    override val enableCameraButton = "Enable Camera"
    override val noCameraDetected = "No camera detected on this device"
    override val cameraUnavailableFallback = "Camera unavailable: badge/manual mode ready"
    override val checkInAcceptedTitle = "Check-in accepted!"
    override val presentFemaleToday = "Present today"
    override val presentMaleToday = "Present today"
    override val presentFemaleShort = "Present"
    override val presentMaleShort = "Present"
    override val autoReturnCountdownFmt = "Returning automatically in %d seconds..."
    override val alreadyCheckedInTitle = "Already checked in today"
    override val thanksForPassing = "Thank you for checking in!"
    override val checkInRecordedAtFmt = "Check-in recorded at %s"
    override val unknownStudentTitle = "Student not recognized"
    override val contactSupervisorMessage = "Please contact the supervisor\nfor verification."
    override val callSupervisorButton = "Call Supervisor"
    override val returnToCameraFmt = "Back to camera (%ds)"
    override val supervisorSheetTitle = "Supervisor / QR Badge Check-In"
    override val supervisorSearchPlaceholder = "Name, class or badge code (e.g. HORIZON-001)"
    override val supervisorSelectStudentPrompt = "Select a student to check in:"
    override val simulateUnknownButton = "Test Unknown"
    override val checkInActionChip = "Check in"
    override val faceEnrollmentTitleFmt = "Face Enrollment • %s"
    override val faceModelLabelFmt = "%s • Model %s"
    override val closeCaptureDesc = "Close capture"
    override val cameraPermissionRequiredEnroll = "Camera permission required to capture facial vector"
    override val authorizeCameraButton = "Authorize Camera"
    override val noCameraAvailable = "No camera available on this device"
    override val cannotOpenCamera = "Unable to open camera"
    override val faceCapturedSuccessTitle = "Face print saved!"
    override val faceCapturedSuccessSub = "Encrypted vector • No photo kept"
    override val noPhotoSavedLocalAes = "No camera photo saved • Local AES-GCM vector"
    override val captureNowButton = "Capture Now"
    override val qualityNoFace = "Place your face inside the frame"
    override val qualityMultipleFaces = "Only one student should face the camera"
    override val qualityTooSmall = "Move slightly closer to the camera"
    override val qualityOffCenter = "Center your face inside the oval"
    override val qualityBadPose = "Look straight ahead at the camera"
    override val qualityMissingLandmarks = "Low light or face obstructed"
    override val qualityReady = "Optimal quality — Ready to capture"
    override val tvDefaultWelcome = "Welcome"
    override val tvDefaultSubtitle = "to our school canteen"
    override val tvDefaultFooter = "Together for a better school"
    override val tvReceiverActiveFmt = "TV Receiver active • %s:%d"
    override val tvLatestCheckIn = "Latest check-in"
    override val tvWaitingFirstStudent = "Waiting for the first student..."
    override val tvCheckedInToday = "Checked in today"
    override val tvRemaining = "Remaining"
    override val tvOverlayWelcome = "WELCOME"
    override val tvOverlayAccepted = "Check-in accepted"
    override val tvOverlayAlready = "ALREADY CHECKED IN"
    override val tvOverlayAlreadyBody = "Your check-in today was already recorded%s."
    override val tvOverlayAlreadyAtFmt = " at %s"
    override val tvOverlayEnjoyMeal = "Thank you and enjoy your meal!"
    override val tvOverlayVerificationRequired = "VERIFICATION REQUIRED"
    override val tvOverlayContactSupervisor = "Please contact the supervisor at the entrance."
    override val tvExitDesc = "Exit TV mode"
    override val dashboardTitle = "Dashboard"
    override val directorRole = "Principal"
    override val directorMenuDesc = "Principal Menu"
    override val launchTv169 = "Launch 16:9 TV Screen"
    override val switchToCheckIn = "Switch to Check-In Mode"
    override val immediateLocalBackup = "Immediate Local Backup"
    override val dashboardCheckedInToday = "Checked in today"
    override val dashboardAbsent = "Absent"
    override val dashboardAttendanceRate = "Attendance Rate"
    override val attendanceTrendTitle = "Check-in Trend"
    override val byClassTitle = "By Class"
    override val recentPassagesTitle = "Recent Check-Ins"
    override val noRecentPassages = "No check-ins recorded today."
    override val studentsTitle = "Student Management"
    override val studentsTitleShort = "Students"
    override val studentsCountFmt = "%d student(s) shown"
    override val addStudentButton = "Add Student"
    override val addShortButton = "Add"
    override val searchStudentPlaceholder = "Search student, class, badge..."
    override val filterAllClasses = "All"
    override val sortPrefix = "Sort"
    override val sortByPrefix = "Sort by"
    override val sortByName = "Name"
    override val sortByClass = "Class"
    override val sortByBiometric = "Biometrics"
    override val tableHeaderAvatar = "Avatar"
    override val tableHeaderFullName = "Full Name"
    override val tableHeaderClass = "Class"
    override val tableHeaderStatus = "Status"
    override val tableHeaderActions = "Actions"
    override val statusActive = "Active"
    override val statusInactive = "Inactive"
    override val encryptedVectorBadgeFmt = "Encrypted vector active • %s"
    override val badgeCodeSubFmt = "Badge %s"
    override val encryptedFaceChipFmt = "Encrypted face • %s"
    override val toCaptureChipFmt = "Needs capture • %s"
    override val recaptureButton = "Recapture"
    override val captureShortButton = "Capture"
    override val viewProfileOption = "View Profile"
    override val editOption = "Edit"
    override val captureFaceOption = "Capture Face"
    override val deleteOption = "Delete"
    override val noStudentsFound = "No students found"
    override val previousPageDesc = "Previous page"
    override val nextPageDesc = "Next page"
    override val deleteStudentConfirmTitle = "Delete student?"
    override val deleteStudentConfirmBodyFmt = "Permanently delete %s (%s) and their encrypted facial vector?"
    override val studentDetailPhotoLabel = "Profile Photo"
    override val studentDetailPhotoSet = "Saved photo"
    override val studentDetailPhotoDefault = "Default avatar"
    override val studentDetailBadgeLabel = "QR Badge Code"
    override val studentDetailGenderLabel = "Gender"
    override val genderGirl = "Girl"
    override val genderBoy = "Boy"
    override val genderGirlPresent = "Girl"
    override val genderBoyPresent = "Boy"
    override val studentDetailConsentLabel = "Parental Consent"
    override val consentGranted = "Granted"
    override val consentPending = "Pending"
    override val studentDetailBiometricLabel = "Biometric Vector"
    override val notEnrolled = "Not enrolled"
    override val enableConsentAndCapture = "Enable Consent & Capture"
    override val clearFaceVectorOnly = "Delete Facial Vector Only"
    override val addStudentDialogTitle = "Add Student"
    override val studentProfileDialogTitle = "Student Profile"
    override val fullNameFieldLabel = "Full Name"
    override val firstNameFieldLabel = "First Name"
    override val lastNameFieldLabel = "Last Name"
    override val classFieldLabel = "Class"
    override val badgeQrFieldLabel = "QR Badge Code"
    override val profilePhotoFieldLabel = "Profile Photo"
    override val profilePhotoChooseButton = "Choose Photo"
    override val profilePhotoChangeButton = "Change"
    override val profilePhotoRemoveButton = "Remove"
    override val profilePhotoActiveHint = "Custom photo shown on profile and check-in"
    override val profilePhotoDefaultHint = "Optional • Illustrated avatar used by default"
    override val activeCanteenSwitchLabel = "Active in canteen"
    override val parentalConsentSwitchLabel = "Biometric parental consent"
    override val parentalConsentSwitchSub = "Encrypted vector only, no camera capture stored"
    override val biometricModelTitle = "Biometric Face Model"
    override val vectorDimensionsFmt = "%dD encrypted vector (%s)"
    override val noVectorRecorded = "No vector enrolled"
    override val captureFaceButton = "Capture Face"
    override val noOriginalPhotoStored = "No camera capture photo stored on device"
    override val deleteFaceVectorButton = "Delete Facial Vector"
    override val saveButton = "Save"
    override val closeButton = "Close"
    override val historyTitle = "Check-In History"
    override val csvButton = "CSV"
    override val pickDateDesc = "Choose Date"
    override val presentPlural = "Present"
    override val absentPlural = "Absent"
    override val attendanceRateLabel = "Attendance Rate"
    override val searchHistoryPlaceholder = "Search student or class..."
    override val searchShortPlaceholder = "Search..."
    override val filterAll = "All"
    override val tableHeaderTime = "Time"
    override val tableHeaderStudent = "Student"
    override val statusPresent = "Present"
    override val statusAbsent = "Absent"
    override val methodQrBadge = "QR Badge"
    override val methodManual = "Manual verification"
    override val methodManualShort = "Manual"
    override val methodFacial = "Facial recognition"
    override val methodFacialShort = "Facial"
    override val noMatchingAttendance = "No matching records"
    override val validateButton = "Confirm"
    override val markPresentActionDesc = "Mark present"
    override val markAbsentActionDesc = "Mark absent"
    override val classesTitle = "Classes"
    override val addClassButton = "Add Class"
    override val classStudentsPresentFmt = "%d / %d students present today"
    override val newClassTitle = "New Class"
    override val classNameFieldLabel = "Class name (e.g. CM2 A)"
    override val classLevelFieldLabel = "Level (CP, CE1, CE2, CM1, CM2)"
    override val teacherFieldLabel = "Teacher"
    override val statisticsTitle = "Statistics"
    override val methodStatFacial = "Facial Recognition"
    override val methodStatQr = "Badge / QR Code"
    override val methodStatManual = "Manual Verification"
    override val attendanceRateByClassToday = "Attendance Rate by Class (Today)"
    override val settingsTitle = "Settings"
    override val tabGeneral = "General"
    override val tabCamera = "Camera"
    override val tabRecognition = "Recognition"
    override val tabTvDisplay = "TV Display"
    override val operatingModeLabel = "Operating Mode"
    override val modeAutomatic = "Automatic"
    override val modeManual = "Manual"
    override val notificationSoundLabel = "Notification Sound"
    override val soundPreviewHint = "Test notification chimes:"
    override val soundPreviewAccepted = "Accepted"
    override val soundPreviewAlready = "Already"
    override val soundPreviewUnknown = "Unknown"
    override val appThemeLabel = "App Theme"
    override val themeLight = "Light"
    override val themeDark = "Dark"
    override val themeSystem = "System"
    override val languageLabel = "Language"
    override val backupSectionTitle = "Backup & Facial Data"
    override val enrolledProfilesBannerFmt = "%d encrypted face profile(s) • Model %s (%dD)"
    override val zeroPhotosVerifiedText = "Verified: 0 camera capture photos stored on device."
    override val tempImagesCleanupText = "Temporary image cleanup active."
    override val exportBackupButton = "Export (.ehbackup)"
    override val importBackupButton = "Import"
    override val importArchiveLongButton = "Import Archive"
    override val localEncryptedBackupButton = "Local Encrypted Backup"
    override val csvCheckInsButton = "CSV Check-ins"
    override val exportCsvCheckInsLongButton = "Export CSV Check-ins"
    override val recentLocalArchivesLabel = "Recent local encrypted archives:"
    override val kilobyteUnit = "KB"
    override val restoreButton = "Restore"
    override val decryptBackupTitle = "Decrypt Backup"
    override val filePrefixFmt = "File: %s"
    override val archivePasswordLabel = "Archive password"
    override val verifyButton = "Verify"
    override val wrongPasswordOrAltered = "Incorrect password or altered file."
    override val invalidBackupFormat = "Invalid backup format."
    override val localEncryptedBackupDialogTitle = "Local Encrypted Backup"
    override val exportEncryptedArchiveDialogTitle = "Export Encrypted Archive"
    override val archiveEncryptionInfoFmt = "Archive contains student IDs and facial vectors (%s, %dD), encrypted with AES-256-GCM + HMAC-SHA256. No camera photos included."
    override val includeAllLocalDbCheckbox = "Include full local database (classes and attendance)"
    override val passwordMin4Label = "Password (min. 4 characters)"
    override val confirmPasswordLabel = "Confirm password"
    override val passwordMin4Error = "Use at least 4 characters."
    override val passwordMismatchError = "Passwords do not match."
    override val encryptActionButton = "Encrypt"
    override val confirmImportTitle = "Confirm Import"
    override val integrityVerifiedText = "HMAC-SHA256 integrity & model compatibility verified:"
    override val exportDateLineFmt = "• Export date: %s"
    override val facialModelLineFmt = "• Face model: %s (%dD)"
    override val studentsInArchiveLineFmt = "• Students in archive: %d"
    override val vectorProfilesLineFmt = "• Vector face profiles: %d"
    override val noOriginalPhotoLine = "• No camera capture photos contained"
    override val restoreWarningText = "Warning: this will replace current profiles on this device. Confirm restore?"
    override val useFrontCameraLabel = "Use front camera"
    override val showCyanFrameLabel = "Show cyan detection frame"
    override val highResCaptureLabel = "High resolution capture"
    override val autoReturnDelayLabel = "Auto-return delay"
    override val secondsUnitShort = "s"
    override val confidenceThresholdLabel = "Face confidence threshold"
    override val qrFallbackLabel = "Alternative Badge / QR check-in"
    override val keystoreEncryptionLabel = "Android Keystore AES-256-GCM Encryption"
    override val requireConsentLabel = "Require parental consent (minors)"
    override val secureBiometricStorageFmt = "Secure biometric storage: %d encrypted vector(s), 0 camera photos stored (%s)."
    override val verifiedWord = "verified"
    override val inProgressWord = "checking"
    override val purgeAllVectorsButton = "Purge all local facial vectors"
    override val tvWelcomeTitleLabel = "TV Welcome Title"
    override val tvSubtitleLabel = "TV Subtitle"
    override val tvFooterMessageLabel = "TV Bottom Ticker Message"
    override val tvShowClassLabel = "Show student class on TV"
    override val tvShowRemainingLabel = "Show remaining student count"
    override val snackStudentSavedFmt = "Student saved: %s"
    override val snackFaceEnrolledFmt = "Encrypted face vector saved for %s"
    override val snackFaceClearedFmt = "Facial print deleted for %s"
    override val snackStudentDeletedFmt = "%s permanently deleted"
    override val snackClassAddedFmt = "Class %s added"
    override val snackClassDeletedFmt = "Class %s deleted"
    override val snackSettingsSaved = "Settings saved locally"
    override val snackLocalBackupCreatedFmt = "Encrypted backup created (%d students)"
    override val snackArchiveImportedFmt = "%d profile(s) imported & re-encrypted locally"
    override val snackBiometricsPurgedFmt = "%d facial vector(s) deleted locally"
    override val snackMarkedPresentFmt = "%s marked present"
    override val snackMarkedAbsentFmt = "%s marked absent"
    override val defaultTeacherName = "Teacher"
    override val schoolSetupTitle = "School Setup"
    override val schoolSetupSubtitle = "Enter the exact name of your school to display across the app and TV screen."
    override val schoolNameFieldLabel = "School Name"
    override val schoolNamePlaceholder = "e.g. متوسطة الإخوة قنيني"
    override val continueButton = "Save & Continue"
    override val voiceAssistantLabel = "Voice Assistant (Marhaban greeting)"
    override val voiceAssistantLanguageLabel = "Voice Assistant Language"
    override val voiceLangFrench = "🇫🇷 French"
    override val voiceLangArabic = "🇸🇦 Arabic"
    override val voiceSpeechRateLabel = "Speech Rate"
    override val testVoiceButton = "Test Voice"
    override val ttsVoiceMissingArabicHint = "Offline Arabic voice not installed on this device: fallback active."
    override val ttsVoiceMissingFrenchHint = "Offline French voice not installed: check Android TTS settings."
    override val voiceReadyNeural = "High-quality offline voice ready"
    override val voiceNeuralCacheFmt = "Neural Arabic & French voice active • Offline cache: %d / %d students"
    override val precacheVoicesButton = "Prepare offline"
    override val precachingVoicesProgressFmt = "Preparing (%d/%d)..."
    override val installArabicVoiceButton = "Install Arabic voice"
    override val openTtsSettingsButton = "Voice Settings"
    override val fullscreenScanButton = "Fullscreen"
    override val exitFullscreenButton = "Exit"
    override val startScanningButton = "Start"
    override val stopScanningButton = "Stop"
    override val pressStartPrompt = "Tap \"Start\" to open the camera"
    override val cameraStandby = "Camera standby"
    override val cameraStandbyShort = "Standby"
    override val editClassTitle = "Edit Class"
    override val snackClassUpdatedFmt = "Class %s updated"
    override val tvLiveStreamBadge = "LIVE CAMERA"
    override val tvTestStudentName = "Test Student"
    override val tvTestClassName = "Class"
    override val dualDbCardTitle = "Split SQLite Databases (/ecole/)"
    override val dualDbCardSubtitle = "Saves directly to Download/ecole/database.db (students, classes, attendance) and Download/ecole/visages.db (captured face vectors)."
    override val exportDualDbButton = "Export to /ecole/"
    override val importDualDbButton = "Upload / Load (.db)"
    override val snackDualDbExportSuccessFmt = "Exported to %s (%d students, %d face vectors)"
    override val snackDualDbExportErrorFmt = "SQLite export failed: %s"
    override val snackDualDbImportSuccessFmt = "Database restored: %d student(s) and %d face vector(s)"
    override val snackVisagesOnlyImportedFmt = "Attached %d face vector(s) from visages.db"
    override val snackDualDbInvalidFiles = "Selected database.db or visages.db files are missing or invalid"
    override val uploadDualDbTitle = "Upload SQLite Database (.db)"
    override val uploadDualDbSubtitle = "Load your database.db and/or visages.db files from device storage to use students and face vectors directly in the app."
    override val pickDatabaseFileButton = "Choose database.db"
    override val pickVisagesFileButton = "Choose visages.db"
    override val pickBothDbFilesButton = "Select multiple (.db)"
    override val loadFromEcoleFolderButton = "Load from /ecole/"
    override val dualDbSchoolReadyFmt = "%s • %d class(es) • %d student(s) • %d record(s)"
    override val dualDbVisagesReadyFmt = "%s • %d face vector(s) ready"
    override val dualDbNoFileSelected = "No file selected"
    override val confirmLoadDatabaseButton = "Load & Activate"
    override val dualDbReplaceWarning = "Students, classes, and face vectors will be loaded and encrypted locally for immediate recognition."
    override val snackDualDbNotFoundInEcole = "No files found in Download/ecole/. Pick your (.db) files below."
    override val voiceReadWhatLabel = "What to speak (Name / First name)"
    override val voiceReadFirstOnly = "First name"
    override val voiceReadLastOnly = "Last name"
    override val voiceReadFirstLast = "First + Last"
    override val voiceReadLastFirst = "Last + First"
    override val voiceCustomGreetingLabel = "Custom greeting"
    override val voiceCustomGreetingPlaceholder = "Default: Marhabane / مرحباً"
    override val voiceGreetingPresetDefault = "Default"
    override val voiceClosingSwitchLabel = "Add closing phrase (e.g. Bon appétit)"
    override val voiceCustomClosingLabel = "Closing phrase"
    override val voiceCustomClosingPlaceholder = "e.g. Enjoy your meal"
    override val voicePreviewPhraseLabel = "Spoken phrase: %s"
    override val voiceSampleFirstName = "Inès"
    override val voiceSampleLastName = "Benali"
    override val mealsScreenTitle = "Canteen Meal Plan"
    override val mealsScreenSubtitle = "5-Day Menu Planner • Sunday to Thursday"
    override val mealsQuickEditButton = "Quick Edit"
    override val mealsQuickEditShort = "Quick Edit"
    override val mealsResetDefaultsButton = "Algerian Default Menu"
    override val mealsTodayBadge = "Today"
    override val mealsModifiedBadge = "Updated"
    override val mealsMainDishLabel = "Main Dish"
    override val mealsSideDishLabel = "2nd Course (Side)"
    override val mealsDessertLabel = "Dessert"
    override val mealsStyleVisualLabel = "3D Dish Illustration"
    override val mealsSaveDayButton = "Save Day"
    override val mealsEditDayButton = "Edit"
    override val mealsQuickSheetTitle = "Last-Minute Meal Change"
    override val mealsQuickSheetSubtitle = "Swap a day's dish immediately with one-tap Algerian presets."
    override val mealsQuickPresetsLabel = "Quick Specialties"
    override val mealsQuickApplyButton = "Apply Now"
    override val mealsDaySunday = "Sunday"
    override val mealsDayMonday = "Monday"
    override val mealsDayTuesday = "Tuesday"
    override val mealsDayWednesday = "Wednesday"
    override val mealsDayThursday = "Thursday"
    override val mealsDaySunShort = "Sun"
    override val mealsDayMonShort = "Mon"
    override val mealsDayTueShort = "Tue"
    override val mealsDayWedShort = "Wed"
    override val mealsDayThuShort = "Thu"
    override val dishStyleCouscous = "Couscous"
    override val dishStyleTlitli = "Tlitli"
    override val dishStyleRiz = "Rice"
    override val dishStyleLoubia = "Loubia / Lentils"
    override val dishStylePuree = "Purée"
    override val homeMenuHeader = "Today's Canteen Menu"
    override val homeMenuSubheader = "Algerian specialties"
    override val homeMenuManageAction = "5-Day Plan"
    override val snackMealSavedFmt = "%s menu saved"
    override val snackMealQuickUpdatedFmt = "Last-minute update applied for %s"
    override val snackMealsResetDefaults = "5-day Algerian menu restored"
    override val mealsCatalogTitle = "Custom Dishes & Desserts"
    override val mealsCatalogSubtitle = "Add extra dishes and desserts with photos to reuse across the 5-day menu."
    override val mealsAddDishButton = "Add Dish"
    override val mealsAddDessertButton = "Add Dessert"
    override val mealsTabDishes = "Main Dish"
    override val mealsTabSides = "2nd Course"
    override val mealsTabDesserts = "Desserts"
    override val mealsCatalogEmptyDishes = "No custom main dishes added yet. Tap + to add a dish with photo."
    override val mealsCatalogEmptySides = "No custom 2nd courses added yet. Fresh salad is default or tap +."
    override val mealsCatalogEmptyDesserts = "No custom desserts added yet. Tap + to add a dessert with photo."
    override val mealsDialogAddDishTitle = "New Main Dish with Photo"
    override val mealsDialogAddSideTitle = "New 2nd Course with Photo"
    override val mealsDialogAddDessertTitle = "New Dessert with Photo"
    override val mealsItemNameLabel = "Dish, 2nd course, or dessert name"
    override val mealsItemPhotoLabel = "Photo"
    override val mealsChoosePhotoButton = "Choose Photo"
    override val mealsChangePhotoButton = "Change"
    override val mealsRemovePhotoButton = "Remove"
    override val mealsAssignToDayFmt = "Set for %s"
    override val mealsQuickPickSavedLabel = "Saved Dishes & Desserts"
    override val snackCustomMealAddedFmt = "Added: %s"
    override val snackCustomMealDeletedFmt = "Deleted: %s"
    override val tvTodayMenuHeader = "Dish of the Day"
    override val mealsBuiltInSidesLabel = "Default 2nd Course with Photo"
    override val mealsBuiltInDessertsLabel = "Ready Desserts with Photo"
    override val sideSalade = "Fresh Salad"
    override val dessertYaourt = "Yogurt"
    override val dessertBanane = "Banana"
    override val dessertPomme = "Apple"
    override val dessertPeche = "Peach"
    override val dessertFromage = "Cheese"
    override val dessertJus = "Juice Box (33cl)"
    override val directorProfileTitle = "Principal Profile"
    override val directorRoleSubtitle = "Administration • Canteen"
    override val directorCastToTvButton = "Cast to TV"
    override val directorCastLiveStatus = "Live broadcast active"
    override val directorCastReadyStatus = "Real-time • Zero latency"
    override val directorOpenDashboardQuick = "Dashboard"
    override val tabSound = "Sound"
    override val settingsSoundSectionTitle = "Notifications & Sound Alerts"
    override val settingsVoiceSectionTitle = "Voice Synthesis & Greeting"
    override val statsFilterDay = "Day"
    override val statsFilterWeek = "Week"
    override val statsFilterMonth = "Month"
    override val statsFilterQuarter = "Quarter"
    override val statsFilterYear = "Year"
    override val statsFilterCustom = "Custom"
    override val statsPickDateButton = "Pick Date"
    override val statsPickRangeButton = "Pick Period"
    override val statsQuarterFmt = "Q%d %d"
    override val statsCustomRangeTitle = "Custom Period"
    override val statsApplyRangeButton = "Apply"
    override val statsPeriodSummaryTitle = "Attendance in Period"
    override val statsTotalMealsServedLabel = "Meals Served"
    override val statsAverageRateLabel = "Average Rate"
    override val statsActiveDaysFmt = "%d active day(s)"
    override val statsDailyBreakdownTitle = "Attendance Breakdown"
    override val statsClassConsumptionTitle = "Consumption by Class"
    override val statsClassMealsCountFmt = "%d meals • %d%%"
    override val statsMealChoicesTitle = "Served Meal Choices"
    override val statsMainDishesSection = "Main Dishes"
    override val statsSidesSection = "2nd Courses"
    override val statsDessertsSection = "Desserts"
    override val statsServingsCountFmt = "%d serving(s)"
    override val statsNoPeriodRecords = "No check-ins recorded in this period."
    override val statsPrevPeriodDesc = "Previous period"
    override val statsNextPeriodDesc = "Next period"
}

fun stringsForLanguage(languageCode: String): HorizonStrings = when (languageCode.uppercase()) {
    "AR" -> ArabicStrings
    "EN" -> EnglishStrings
    else -> FrenchStrings
}

fun FaceQualityStatus.localizedMessage(strings: HorizonStrings): String = when (this) {
    FaceQualityStatus.NO_FACE -> strings.qualityNoFace
    FaceQualityStatus.MULTIPLE_FACES -> strings.qualityMultipleFaces
    FaceQualityStatus.TOO_SMALL -> strings.qualityTooSmall
    FaceQualityStatus.OFF_CENTER -> strings.qualityOffCenter
    FaceQualityStatus.BAD_POSE -> strings.qualityBadPose
    FaceQualityStatus.MISSING_LANDMARKS -> strings.qualityMissingLandmarks
    FaceQualityStatus.READY -> strings.qualityReady
}

fun localizedTvTexts(
    rawWelcome: String,
    rawSubtitle: String,
    rawFooter: String,
    strings: HorizonStrings
): Triple<String, String, String> {
    val defaultWelcomes = setOf(FrenchStrings.tvDefaultWelcome, ArabicStrings.tvDefaultWelcome, EnglishStrings.tvDefaultWelcome)
    val defaultSubtitles = setOf(FrenchStrings.tvDefaultSubtitle, ArabicStrings.tvDefaultSubtitle, EnglishStrings.tvDefaultSubtitle)
    val defaultFooters = setOf(FrenchStrings.tvDefaultFooter, ArabicStrings.tvDefaultFooter, EnglishStrings.tvDefaultFooter)

    return Triple(
        if (rawWelcome in defaultWelcomes) strings.tvDefaultWelcome else rawWelcome,
        if (rawSubtitle in defaultSubtitles) strings.tvDefaultSubtitle else rawSubtitle,
        if (rawFooter in defaultFooters) strings.tvDefaultFooter else rawFooter
    )
}

val LocalHorizonStrings = compositionLocalOf<HorizonStrings> { FrenchStrings }
val LocalHorizonLanguage = compositionLocalOf { "FR" }
