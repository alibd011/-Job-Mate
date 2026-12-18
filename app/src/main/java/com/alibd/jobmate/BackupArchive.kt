package com.alibd.jobmate

import android.content.Context
import android.net.Uri
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.util.HashSet
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

object BackupArchive {
    private const val MAX_RESTORE_BYTES = 500L * 1024L * 1024L
    private const val MAX_ENTRIES = 20_000
    private const val VERSION_FILE = "jobmate-backup-version.txt"

    fun export(context: Context, destination: Uri) {
        val output = context.contentResolver.openOutputStream(destination, "w")
            ?: error("Cannot open backup destination")
        ZipOutputStream(BufferedOutputStream(output)).use { zip ->
            zip.putNextEntry(ZipEntry(VERSION_FILE))
            zip.write("1".toByteArray(Charsets.UTF_8))
            zip.closeEntry()
            addDirectory(zip, context.filesDir, "files")
            addDirectory(zip, File(context.applicationInfo.dataDir, "shared_prefs"), "shared_prefs")
            addDirectory(zip, context.getDatabasePath("placeholder").parentFile
                ?: File(context.applicationInfo.dataDir, "databases"), "databases")
            context.getExternalFilesDir(null)?.let { addDirectory(zip, it, "external_files") }
        }
    }

    private fun addDirectory(zip: ZipOutputStream, root: File, prefix: String) {
        if (!root.exists() || !root.isDirectory) return
        root.walkTopDown().filter { it.isFile }.forEach { file ->
            val relative = file.relativeTo(root).invariantSeparatorsPath
            if (relative.startsWith("../") || relative.contains("/../") ||
                isSensitiveStatePath(prefix, relative)) return@forEach
            zip.putNextEntry(ZipEntry("$prefix/$relative"))
            file.inputStream().buffered().use { it.copyTo(zip) }
            zip.closeEntry()
        }
    }

    // Firebase Authentication persistence, Google sign-in state and the app's
    // remembered-login preference must never be copied to a portable archive.
    private fun isSensitiveStatePath(root: String, relative: String): Boolean {
        val normalized = relative.replace('\\\\', '/').lowercase()
        val name = normalized.substringAfterLast('/')
        val authMarkers = listOf(
            "jobmate_auth", "firebaseauth", "firebase.auth", "firebase_auth",
            "com.google.firebase.auth", "google_signin", "google.signin",
            "google_sign_in", "com.google.android.gms.signin",
            "com.google.android.gms.appid", "auth_token", "auth_state"
        )
        if (authMarkers.any { normalized.contains(it) }) return true
        if (root == "databases" &&
            (name.contains("firebase") || name.contains("google") || name.contains("auth") ||
                name.contains("token") || name.contains("signin"))) return true
        return false
    }

    private fun validateArchive(context: Context, source: Uri) {
        val input = context.contentResolver.openInputStream(source)
            ?: error("Cannot open backup file")
        var total = 0L
        var entries = 0
        var versionFound = false
        val names = HashSet<String>()
        ZipInputStream(BufferedInputStream(input)).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                entries++
                require(entries <= MAX_ENTRIES) { "Backup contains too many files" }
                val name = entry.name.replace('\\\\', '/')
                require(name.isNotBlank() && !name.startsWith("/") &&
                    !name.split('/').any { it.isBlank() || it == "." || it == ".." }) {
                    "Invalid backup path"
                }
                require(names.add(name)) { "Backup contains duplicate file paths" }
                require(name == VERSION_FILE || name.startsWith("files/") ||
                    name.startsWith("shared_prefs/") || name.startsWith("databases/") ||
                    name.startsWith("external_files/")) { "Unsupported backup entry" }
                if (name == VERSION_FILE) {
                    val versionBytes = zip.readBytes()
                    require(versionBytes.size <= 16) { "Invalid backup version file" }
                    val version = versionBytes.toString(Charsets.UTF_8).trim()
                    require(version == "1") { "Unsupported backup version" }
                    versionFound = true
                } else {
                    val buffer = ByteArray(8192)
                    while (true) {
                        val count = zip.read(buffer)
                        if (count <= 0) break
                        total += count
                        require(total <= MAX_RESTORE_BYTES) { "Backup is too large" }
                    }
                }
                zip.closeEntry()
            }
        }
        require(versionFound) { "This is not a Job Mate backup" }
    }

    fun restore(context: Context, source: Uri) {
        // Validate the complete archive before changing any app data.
        validateArchive(context, source)
        val input = context.contentResolver.openInputStream(source)
            ?: error("Cannot reopen backup file")
        var total = 0L
        ZipInputStream(BufferedInputStream(input)).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                val name = entry.name.replace('\\\\', '/')
                if (name != VERSION_FILE && !entry.isDirectory) {
                    val parts = name.split('/', limit = 2)
                    val rootName = parts[0]
                    val relative = parts.getOrNull(1).orEmpty()
                    if (relative.isNotBlank() && !isSensitiveStatePath(rootName, relative)) {
                        val root = when (rootName) {
                            "files" -> context.filesDir
                            "shared_prefs" -> File(context.applicationInfo.dataDir, "shared_prefs")
                            "databases" -> context.getDatabasePath("placeholder").parentFile
                                ?: File(context.applicationInfo.dataDir, "databases")
                            "external_files" -> context.getExternalFilesDir(null)
                            else -> null
                        }
                        if (root != null) {
                            val target = File(root, relative)
                            val canonicalRoot = root.canonicalFile
                            val canonicalTarget = target.canonicalFile
                            require(canonicalTarget.path.startsWith(canonicalRoot.path + File.separator)) {
                                "Invalid backup destination"
                            }
                            canonicalTarget.parentFile?.mkdirs()
                            canonicalTarget.outputStream().buffered().use { out ->
                                val buffer = ByteArray(8192)
                                while (true) {
                                    val count = zip.read(buffer)
                                    if (count <= 0) break
                                    total += count
                                    require(total <= MAX_RESTORE_BYTES) { "Backup is too large" }
                                    out.write(buffer, 0, count)
                                }
                            }
                        }
                    }
                }
                zip.closeEntry()
            }
        }
    }
}
