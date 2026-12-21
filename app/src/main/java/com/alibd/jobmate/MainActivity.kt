package com.alibd.jobmate

import android.app.Activity
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.GoogleAuthProvider

class MainActivity : Activity(), AppNavigator {
    companion object {
        private const val REQUEST_BACKUP_EXPORT = 7301
        private const val REQUEST_BACKUP_RESTORE = 7302
        private const val REQUEST_BACKUP_FOLDER = 7303
        const val EXTRA_OPEN_JOBS = "open_jobs_from_notification"
        private const val REQUEST_POST_NOTIFICATIONS = 7401
        private const val REQUEST_GOOGLE_SIGN_IN = 7501
    }
    private lateinit var content: FrameLayout
    private lateinit var bottomNavigation: BottomNavigationBar
    private var currentTab = AppTab.HOME
    private var toolsScreen: ToolsScreen? = null
    private var studyLearningScreen: StudyLearningScreen? = null
    private var profileMediaForm: ProfilePhotoSignatureForm? = null
    private var authScreenShowing = false
    private var googleSignInClient: com.google.android.gms.auth.api.signin.GoogleSignInClient? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = AppColors.white
        window.navigationBarColor = AppColors.white
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        if (intent.getBooleanExtra(EXTRA_OPEN_JOBS, false)) currentTab = AppTab.JOBS
        val auth = JobMateAuth.auth(this)
        if (auth?.currentUser == null) showLogin() else enterApp()
    }


    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        // From any tab (including deadline-filtered Jobs), return to Home first.
        // Only allow Android to close the app when the user is already on Home.
        if (::content.isInitialized && !authScreenShowing && currentTab != AppTab.HOME) {
            currentTab = AppTab.HOME
            if (::bottomNavigation.isInitialized) bottomNavigation.setSelected(AppTab.HOME)
            renderTab()
            return
        }
        super.onBackPressed()
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (!authScreenShowing && intent?.getBooleanExtra(EXTRA_OPEN_JOBS, false) == true) {
            currentTab = AppTab.JOBS
            if (::bottomNavigation.isInitialized) bottomNavigation.setSelected(AppTab.JOBS)
            renderTab()
        }
    }


    private fun enterApp() {
        authScreenShowing = false
        com.google.firebase.messaging.FirebaseMessaging.getInstance().subscribeToTopic("all_users")
        TeletalkCloudSync.restoreApplications(this)
        ProfileCloudSync.restore(this)
        showApp()
        ReminderScheduler.rescheduleAll(this)
        JobCircularNotificationScheduler.schedule(this)
        requestNotificationPermissionIfNeeded()
    }

    private fun showLogin() {
        authScreenShowing = true
        val screens = AuthScreens(this)
        setContentView(screens.login(
            onLogin = { email, password, remember ->
                if (email.isBlank() || password.isBlank()) {
                    Toast.makeText(this, "ইমেইল ও পাসওয়ার্ড লিখুন।", Toast.LENGTH_SHORT).show()
                } else if (!email.contains("@")) {
                    Toast.makeText(this, "মোবাইল নম্বর দিয়ে লগইন এখনো চালু হয়নি। ইমেইল ব্যবহার করুন।", Toast.LENGTH_LONG).show()
                } else {
                    val auth = JobMateAuth.auth(this)
                    if (auth == null) JobMateAuth.unavailable(this)
                    else auth.signInWithEmailAndPassword(email, password).addOnCompleteListener(this) { task ->
                        if (task.isSuccessful) {
                            getSharedPreferences("jobmate_auth", MODE_PRIVATE).edit()
                                .putString("remembered_email", if (remember) email else "").apply()
                            JobMateAuth.saveBasicProfile(this)
                            enterApp()
                        } else {
                            val error = task.exception
                            val code = (error as? com.google.firebase.auth.FirebaseAuthException)?.errorCode.orEmpty().uppercase()
                            val detail = error?.localizedMessage.orEmpty().lowercase()
                            if (detail.contains("does not have a password") || detail.contains("no password") ||
                                code.contains("ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL")) {
                                android.app.AlertDialog.Builder(this)
                                    .setTitle("এই Gmail-এ Google অ্যাকাউন্ট আছে")
                                    .setMessage("এই অ্যাকাউন্টে Password দিয়ে লগইন করা যাচ্ছে না। Google দিয়ে লগইন করুন।")
                                    .setPositiveButton("Google দিয়ে লগইন") { _, _ -> startGoogleSignIn() }
                                    .setNegativeButton("ঠিক আছে", null)
                                    .show()
                            } else {
                                val message = when {
                                    code.contains("USER_NOT_FOUND") -> "এই Gmail-এ অ্যাকাউন্ট পাওয়া যায়নি। আগে অ্যাকাউন্ট তৈরি করুন।"
                                    code.contains("WRONG_PASSWORD") || code.contains("INVALID_CREDENTIAL") -> "পাসওয়ার্ড সঠিক নয়। আবার লিখুন অথবা পাসওয়ার্ড রিসেট করুন।"
                                    code.contains("NETWORK") || detail.contains("network") -> "ইন্টারনেট সংযোগ পরীক্ষা করে আবার চেষ্টা করুন।"
                                    else -> "লগইন হয়নি। ইমেইল ও পাসওয়ার্ড যাচাই করুন।"
                                }
                                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                }
            },
            onCreate = { showCreateAccount() },
            onForgot = { email ->
                if (!email.contains("@")) Toast.makeText(this, "পাসওয়ার্ড রিসেটের জন্য ইমেইল লিখুন।", Toast.LENGTH_SHORT).show()
                else {
                    val auth = JobMateAuth.auth(this)
                    if (auth == null) JobMateAuth.unavailable(this)
                    else auth.sendPasswordResetEmail(email).addOnCompleteListener(this) { task ->
                        Toast.makeText(this, if (task.isSuccessful) "রিসেট লিংক ইমেইলে পাঠানো হয়েছে।" else "রিসেট করা যায়নি।", Toast.LENGTH_LONG).show()
                    }
                }
            },
            onGoogle = { startGoogleSignIn() }
        ))
    }

    private fun showCreateAccount() {
        authScreenShowing = true
        val screens = AuthScreens(this)
        setContentView(screens.createAccount(
            onCreate = { name, email, password, confirm ->
                when {
                    name.isBlank() || email.isBlank() || password.isBlank() || confirm.isBlank() ->
                        Toast.makeText(this, "সব তথ্য পূরণ করুন।", Toast.LENGTH_SHORT).show()
                    !email.contains("@") ->
                        Toast.makeText(this, "অ্যাকাউন্ট তৈরির জন্য ইমেইল ব্যবহার করুন।", Toast.LENGTH_SHORT).show()
                    password.length < 6 ->
                        Toast.makeText(this, "পাসওয়ার্ড কমপক্ষে ৬ অক্ষরের হতে হবে।", Toast.LENGTH_SHORT).show()
                    password != confirm ->
                        Toast.makeText(this, "দুইটি পাসওয়ার্ড মিলছে না।", Toast.LENGTH_SHORT).show()
                    else -> {
                        val auth = JobMateAuth.auth(this)
                        if (auth == null) JobMateAuth.unavailable(this)
                        else auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(this) { task ->
                            if (task.isSuccessful) {
                                getSharedPreferences("jobmate_auth", MODE_PRIVATE).edit().putString("display_name", name).apply()
                                val createdUser = task.result?.user
                                createdUser?.sendEmailVerification()
                                val profileRequest = com.google.firebase.auth.UserProfileChangeRequest.Builder()
                                    .setDisplayName(name).build()
                                createdUser?.updateProfile(profileRequest)?.addOnCompleteListener {
                                    JobMateAuth.saveBasicProfile(this, name)
                                }
                                Toast.makeText(this, "অ্যাকাউন্ট তৈরি হয়েছে। ইমেইল যাচাই করুন।", Toast.LENGTH_LONG).show()
                                enterApp()
                            } else {
                                val error = task.exception
                                val errorCode = (error as? com.google.firebase.auth.FirebaseAuthException)
                                    ?.errorCode.orEmpty().uppercase()
                                val errorText = error?.localizedMessage.orEmpty().lowercase()
                                val emailAlreadyUsed = error is com.google.firebase.auth.FirebaseAuthUserCollisionException ||
                                    errorCode.contains("EMAIL_ALREADY_IN_USE") ||
                                    errorText.contains("already in use") ||
                                    errorText.contains("already exists")
                                if (emailAlreadyUsed) {
                                    showExistingAccountDialog(email)
                                } else {
                                    val message = when {
                                        errorCode.contains("INVALID_EMAIL") -> "ইমেইল ঠিকানা সঠিক নয়।"
                                        errorCode.contains("WEAK_PASSWORD") -> "পাসওয়ার্ড আরও শক্তিশালী করুন (কমপক্ষে ৬ অক্ষর)।"
                                        errorCode.contains("OPERATION_NOT_ALLOWED") -> "Firebase-এ Email/Password Sign-in চালু নেই।"
                                        errorCode.contains("NETWORK") || errorText.contains("network") -> "ইন্টারনেট সংযোগ পরীক্ষা করে আবার চেষ্টা করুন।"
                                        errorCode.contains("TOO_MANY_REQUESTS") -> "অনেকবার চেষ্টা হয়েছে। কিছুক্ষণ পর আবার চেষ্টা করুন।"
                                        else -> "অ্যাকাউন্ট তৈরি হয়নি: " + (error?.localizedMessage ?: "অজানা সমস্যা")
                                    }
                                    Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    }
                }
            },
            onLogin = { showLogin() },
            onGoogle = { startGoogleSignIn() }
        ))
    }

    private fun showExistingAccountDialog(email: String) {
        android.app.AlertDialog.Builder(this)
            .setTitle("এই Gmail-এ অ্যাকাউন্ট আগে থেকেই আছে")
            .setMessage("নতুন অ্যাকাউন্ট তৈরি করা যাবে না। আগে Email/Password দিয়ে খুলে থাকলে লগইন করুন বা পাসওয়ার্ড রিসেট করুন। Google দিয়ে খুলে থাকলে Google লগইন ব্যবহার করুন।\n\n$email")
            .setPositiveButton("লগইন করুন") { _, _ -> showLogin() }
            .setNegativeButton("Google দিয়ে লগইন") { _, _ -> startGoogleSignIn() }
            .setNeutralButton("বাতিল", null)
            .show()
    }

    private fun startGoogleSignIn() {
        val auth = JobMateAuth.auth(this)
        if (auth == null) {
            JobMateAuth.unavailable(this)
            return
        }
        try {
            val webClientId = getString(R.string.default_web_client_id)
            val options = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(webClientId)
                .requestEmail()
                .build()
            googleSignInClient = GoogleSignIn.getClient(this, options)
            startActivityForResult(googleSignInClient!!.signInIntent, REQUEST_GOOGLE_SIGN_IN)
        } catch (_: Exception) {
            Toast.makeText(this, "Google Sign-In সেটআপ অসম্পূর্ণ। Firebase-এর Google provider ও SHA-1 যাচাই করুন।", Toast.LENGTH_LONG).show()
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), REQUEST_POST_NOTIFICATIONS)
        }
    }

    private fun showApp() {
        val root = UiKit.vertical(this, AppColors.background)
        // Reserve the real Android status-bar inset so clock/network/battery
        // stay above the app header on devices with different cutouts and densities.
        val statusBarSpacer = View(this).apply { setBackgroundColor(AppColors.white) }
        root.addView(statusBarSpacer, ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            0
        ))
        root.setOnApplyWindowInsetsListener { view, insets ->
            val topInset = insets.systemWindowInsetTop
            // Add breathing room below the system status bar before the app header.
            val extraHeaderGap = UiKit.dp(this@MainActivity, 16)
            statusBarSpacer.layoutParams = statusBarSpacer.layoutParams.apply {
                height = topInset + extraHeaderGap
            }
            view.requestLayout()
            insets
        }
        root.addView(AppHeader(this, { SidebarScreen(this, this).show() }, { openNotificationCenter() }))
        content = FrameLayout(this)
        root.addView(content, UiKit.weightedParams())
        bottomNavigation = BottomNavigationBar(this, currentTab) { tab ->
            currentTab = tab
            bottomNavigation.setSelected(tab)
            renderTab()
        }
        // Keep the app navigation slightly above the Android system navigation area.
        // Use dp so the spacing follows each device's display density.
        root.addView(bottomNavigation, android.widget.LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = UiKit.dp(this@MainActivity, 8)
        })
        setContentView(root)
        renderTab()
    }

    private fun renderTab() {
        content.removeAllViews()
        val screen = when (currentTab) {
            AppTab.HOME -> HomeScreen(this, this).create()
            AppTab.JOBS -> JobsScreen(this, this).create()
            AppTab.SAVED -> SavedScreen(this, this).create()
            AppTab.NOTICE -> NoticeScreen(this, this).create()
            AppTab.PROFILE -> ProfileScreen(this, this).create()
        }
        content.addView(screen)
    }

    override fun openTab(tab: AppTab) {
        currentTab = tab
        if (::bottomNavigation.isInitialized) bottomNavigation.setSelected(tab)
        renderTab()
    }

    override fun refreshApp() {
        showApp()
    }

    override fun openSettings() {
        val dialog = android.app.Dialog(this)
        dialog.setContentView(SettingsScreen(this, {
            dialog.dismiss()
            refreshApp()
        }, {
            openPrivacySecurity()
        }, {
            openNotificationSettings()
        }, {
            openStorageManagement()
        }, {
            openBackupRestore()
        }).create())
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
    }

    private fun openBackupRestore() {
        val dialog = android.app.Dialog(this)
        dialog.setContentView(BackupRestoreScreen(this, { dialog.dismiss() }, { createBackupFile() }, { chooseBackupFile() }, { chooseBackupFolder() }).create())
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
    }

    private fun openStorageManagement() {
        val dialog = android.app.Dialog(this)
        dialog.setContentView(StorageManagementScreen(this) { dialog.dismiss() }.create())
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
    }

    private fun openNotificationCenter() {
        val dialog = android.app.Dialog(this)
        dialog.setContentView(NotificationScreen(this) { openNotificationSettings() }.create())
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
    }

    private fun openNotificationSettings() {
        val dialog = android.app.Dialog(this)
        dialog.setContentView(NotificationSettingsScreen(this) { dialog.dismiss() }.create())
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
    }

    override fun logoutAccount() {
        currentTab = AppTab.HOME
        authScreenShowing = true
        showLogin()
    }

    override fun openAdminPanel() {
        val uid = JobMateAuth.auth(this)?.currentUser?.uid
        if (uid.isNullOrBlank()) {
            Toast.makeText(this, "আগে লগইন করুন।", Toast.LENGTH_SHORT).show()
            return
        }
        com.google.firebase.firestore.FirebaseFirestore.getInstance()
            .collection("admins").document(uid).get()
            .addOnSuccessListener { adminDoc ->
                if (!adminDoc.exists()) {
                    Toast.makeText(this, "আপনার Admin অনুমতি নেই।", Toast.LENGTH_LONG).show()
                    return@addOnSuccessListener
                }
                val dialog = android.app.Dialog(this)
                dialog.setContentView(AdminPanelScreen(this, { dialog.dismiss() }, { openTab(AppTab.JOBS) }, { openTab(AppTab.NOTICE) }).create())
                dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
                dialog.show()
                dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            }
            .addOnFailureListener { error ->
                val detail = error.message ?: error.javaClass.simpleName
                Toast.makeText(this, "Admin যাচাই ব্যর্থ: $detail", Toast.LENGTH_LONG).show()
            }
    }

    override fun openHelpFeedback() {
        val dialog = android.app.Dialog(this)
        dialog.setContentView(HelpFeedbackScreen(this).create())
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
    }

    override fun openRateApp() {
        val dialog = android.app.Dialog(this)
        dialog.setContentView(RateAppScreen(this) { dialog.dismiss() }.create())
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
    }

    override fun openPrivacySecurity() {
        val dialog = android.app.Dialog(this)
        dialog.setContentView(PrivacySecurityScreen(this, { dialog.dismiss() }, { openAppPermissions() }).create())
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
    }

    private fun openAppPermissions() {
        val dialog = android.app.Dialog(this)
        dialog.setContentView(AppPermissionsScreen(this) { dialog.dismiss() }.create())
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
    }

    override fun openAppUpdate() {
        val dialog = android.app.Dialog(this)
        dialog.setContentView(AppUpdateScreen(this) { dialog.dismiss() }.create())
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
    }

    override fun openAppVersionInfo() {
        val dialog = android.app.Dialog(this)
        dialog.setContentView(AppVersionScreen(this) { dialog.dismiss() }.create())
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
    }

    override fun openAbout() {
        val dialog = android.app.Dialog(this)
        dialog.setContentView(AboutAliJobmateScreen(this, { dialog.dismiss() }, { openPrivacySecurity() }, { openHelpFeedback() }).create())
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
    }

    override fun openFinance() {
        val dialog = android.app.Dialog(this)
        dialog.setContentView(FinanceScreen(this) { dialog.dismiss() }.create())
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
    }

    override fun openReminders() {
        val dialog = android.app.Dialog(this)
        dialog.setContentView(RemindersScreen(this).create())
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
    }

    override fun openJobPreparation() {
        val dialog = android.app.Dialog(this)
        dialog.setContentView(JobPreparationScreen(this) { dialog.dismiss() }.create())
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
    }

    override fun openLanguageTools() {
        val dialog = android.app.Dialog(this)
        dialog.setContentView(LanguageToolsScreen(this) { dialog.dismiss() }.create())
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
    }

    override fun openCvResume() {
        val dialog = android.app.Dialog(this)
        dialog.setContentView(CvResumeScreen(this) { dialog.dismiss() }.create())
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
    }

    override fun openTools() {
        val dialog = android.app.Dialog(this)
        toolsScreen = ToolsScreen(this) { dialog.dismiss(); toolsScreen = null }
        dialog.setContentView(toolsScreen!!.create())
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
    }


    private fun createBackupFile() {
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/zip"
            putExtra(Intent.EXTRA_TITLE, "JobMate_Backup.zip")
        }
        startActivityForResult(intent, REQUEST_BACKUP_EXPORT)
    }

    private fun chooseBackupFile() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/zip"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivityForResult(intent, REQUEST_BACKUP_RESTORE)
    }


    private fun chooseBackupFolder() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).apply {
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }
        startActivityForResult(intent, REQUEST_BACKUP_FOLDER)
    }

    private fun runBackupTask(uri: Uri, restore: Boolean) {
        Thread {
            try {
                if (restore) BackupArchive.restore(this, uri) else BackupArchive.export(this, uri)
                runOnUiThread {
                    Toast.makeText(
                        this,
                        if (restore) "Restore complete. Close and reopen Job Mate to reload all data." else "Backup saved successfully.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (error: Exception) {
                runOnUiThread {
                    Toast.makeText(this, "Backup operation failed: ${error.message ?: "Unknown error"}", Toast.LENGTH_LONG).show()
                }
            }
        }.start()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: android.content.Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_GOOGLE_SIGN_IN) {
            try {
                val account = GoogleSignIn.getSignedInAccountFromIntent(data)
                    .getResult(ApiException::class.java)
                val idToken = account.idToken
                if (idToken.isNullOrBlank()) {
                    Toast.makeText(this, "Google ID Token পাওয়া যায়নি। Firebase-এর Web Client ID যাচাই করুন।", Toast.LENGTH_LONG).show()
                    return
                }
                val credential = GoogleAuthProvider.getCredential(idToken, null)
                val auth = JobMateAuth.auth(this)
                if (auth == null) {
                    JobMateAuth.unavailable(this)
                } else {
                    auth.signInWithCredential(credential).addOnCompleteListener(this) { task ->
                        if (task.isSuccessful) {
                            account.displayName?.let { name ->
                                getSharedPreferences("jobmate_auth", MODE_PRIVATE).edit()
                                    .putString("display_name", name).apply()
                            }
                            JobMateAuth.saveBasicProfile(this, account.displayName)
                            enterApp()
                        } else {
                            val detail = task.exception?.localizedMessage?.take(120).orEmpty()
                            Toast.makeText(this, "Firebase Google লগইন ব্যর্থ। $detail", Toast.LENGTH_LONG).show()
                        }
                    }
                }
            } catch (error: ApiException) {
                val message = when (error.statusCode) {
                    10 -> "Developer error (10): Firebase-এ এই APK-এর SHA-1/SHA-256 ও Android OAuth client যাচাই করুন।"
                    12501 -> "আপনি Google লগইন বাতিল করেছেন।"
                    12500 -> "Google লগইন সম্পন্ন হয়নি (12500)। Web Client ID ও Google provider যাচাই করুন।"
                    else -> "Google Sign-In error code: ${error.statusCode}"
                }
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
            } catch (error: Exception) {
                Toast.makeText(this, "Google Sign-In error: ${error.localizedMessage?.take(120) ?: "Unknown"}", Toast.LENGTH_LONG).show()
            }
            return
        }
        if (resultCode == RESULT_OK && data?.data != null) {
            when (requestCode) {
                REQUEST_BACKUP_EXPORT -> runBackupTask(data.data!!, false)
                REQUEST_BACKUP_RESTORE -> runBackupTask(data.data!!, true)
            }
        }
        if (resultCode == RESULT_OK && data?.data != null && requestCode == REQUEST_BACKUP_FOLDER) {
            val treeUri = data.data!!
            val flags = data.flags and (Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            try {
                contentResolver.takePersistableUriPermission(treeUri, flags)
                getSharedPreferences(BackupScheduler.PREFS, MODE_PRIVATE).edit()
                    .putString(BackupScheduler.DRIVE_TREE_URI, treeUri.toString()).apply()
                BackupScheduler.schedule(this)
                Toast.makeText(this, "Daily automatic backup enabled for the selected folder.", Toast.LENGTH_LONG).show()
            } catch (error: Exception) {
                Toast.makeText(this, "Could not enable automatic backup: ${error.message}", Toast.LENGTH_LONG).show()
            }
            return
        }
        if (requestCode == ToolsScreen.REQUEST_IMAGE || requestCode == ToolsScreen.REQUEST_PDF || requestCode == ToolsScreen.REQUEST_WORD) {
            toolsScreen?.handleActivityResult(requestCode, resultCode, data)
        }
        if (requestCode == StudyLearningScreen.REQUEST_PDF) {
            studyLearningScreen?.handleActivityResult(requestCode, resultCode, data)
        }
        if (requestCode == ProfilePhotoSignatureForm.REQUEST_PHOTO || requestCode == ProfilePhotoSignatureForm.REQUEST_SIGNATURE) {
            profileMediaForm?.handleActivityResult(requestCode, resultCode, data)
        }
    }

    override fun openStudyLearning() {
        val dialog = android.app.Dialog(this)
        studyLearningScreen = StudyLearningScreen(this) { dialog.dismiss(); studyLearningScreen = null }
        dialog.setContentView(studyLearningScreen!!.create())
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
    }

    override fun openProfileMedia() {
        val dialog = android.app.Dialog(this)
        profileMediaForm = ProfilePhotoSignatureForm(this) {
            dialog.dismiss()
            if (currentTab == AppTab.PROFILE) renderTab()
        }
        dialog.setContentView(profileMediaForm!!.create())
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
    }

    override fun openProfileSection(section: ProfileSection) {
        val dialog = android.app.Dialog(this)
        dialog.setContentView(ProfileSectionScreen(this, section) {
            dialog.dismiss()
            if (currentTab == AppTab.PROFILE) renderTab()
        })
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
    }
}
