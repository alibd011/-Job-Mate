package com.alibd.jobmate

import android.content.Context
import android.net.Uri
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

object BackupArchive {
    private const val MAX_RESTORE_BYTES = 500L * 1024L * 1024L
    private const val MAX_ENTRIES = 20_000

    fun export(context: Context, destination: Uri) {
        val output = context.contentResolver.openOutputStream(destination, "w")
            ?: error("Cannot open backup destination")
        ZipOutputStream(BufferedOutputStream(output)).use { zip ->
            zip.putNextEntry(ZipEntry("jobmate-backup-version.txt"))
            zip.write("1".toByteArray(Charsets.UTF_8))
            zip.closeEntry()
            addDirectory(zip, context.filesDir, "files")
            addDirectory(zip, File(context.applicationInfo.dataDir, "shared_prefs"), "shared_prefs")
            addDirectory(zip, context.getDatabasePath("placeholder").parentFile ?: File(context.applicationInfo.dataDir, "databases"), "databases")
            context.getExternalFilesDir(null)?.let { addDirectory(zip, it, "external_files") }
        }
    }

    private fun addDirectory(zip: ZipOutputStream, root: File, prefix: String) {
        if (!root.exists() || !root.isDirectory) return
        root.walkTopDown().filter { it.isFile }.forEach { file ->
            val relative = file.relativeTo(root).invariantSeparatorsPath
            if (relative.startsWith("../") || relative.contains("/../")) return@forEach
            zip.putNextEntry(ZipEntry("$prefix/$relative"))
            file.inputStream().buffered().use { it.copyTo(zip) }
            zip.closeEntry()
        }
    }

    fun restore(context: Context, source: Uri) {
        val input = context.contentResolver.openInputStream(source)
            ?: error("Cannot open backup file")
        var total = 0L
        var entries = 0
        var versionFound = false
        ZipInputStream(BufferedInputStream(input)).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                entries++
                require(entries <= MAX_ENTRIES) { "Backup contains too many files" }
                val name = entry.name.replace('\\\\', '/')
                require(!name.startsWith("/") && !name.split('/').any { it == ".." }) { "Invalid backup path" }
                if (name == "jobmate-backup-version.txt") {
                    val version = zip.readBytes().toString(Charsets.UTF_8).trim()
                    require(version == "1") { "Unsupported backup version" }
                    versionFound = true
                } else {
                    val target = when {
                        name.startsWith("files/") -> File(context.filesDir, name.removePrefix("files/"))
                        name.startsWith("shared_prefs/") -> File(File(context.applicationInfo.dataDir, "shared_prefs"), name.removePrefix("shared_prefs/"))
                        name.startsWith("databases/") -> File(context.getDatabasePath("placeholder").parentFile ?: File(context.applicationInfo.dataDir, "databases"), name.removePrefix("databases/"))
                        name.startsWith("external_files/") -> context.getExternalFilesDir(null)?.let { File(it, name.removePrefix("external_files/")) }
                        else -> null
                    }
                    if (target != null && !entry.isDirectory) {
                        val canonicalRoot = when {
                            name.startsWith("files/") -> context.filesDir
                            name.startsWith("shared_prefs/") -> File(context.applicationInfo.dataDir, "shared_prefs")
                            name.startsWith("databases/") -> context.getDatabasePath("placeholder").parentFile ?: File(context.applicationInfo.dataDir, "databases")
                            else -> context.getExternalFilesDir(null) ?: context.filesDir
                        }.canonicalFile
                        val canonicalTarget = target.canonicalFile
                        require(canonicalTarget.path.startsWith(canonicalRoot.path + File.separator)) { "Invalid backup destination" }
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
                zip.closeEntry()
            }
        }
        require(versionFound) { "This is not a Job Mate backup" }
    }
}
