package com.example.srs.data.ipa

import android.content.Context
import java.io.File
import java.io.InputStream

class EspeakDataInstaller(
    private val context: Context,
) {
    val parentDir: File = File(context.filesDir, "espeak")

    private val dataDir = File(parentDir, ASSET_DIR)
    private val stamp = File(parentDir, ".installed_version")

    fun ensureInstalled(): File {
        if (stamp.exists() && stamp.readText() == VERSION && File(dataDir, "phontab").exists()) return parentDir

        dataDir.deleteRecursively()
        parentDir.mkdirs()
        copyAssetDir(ASSET_DIR, dataDir)
        stamp.writeText(VERSION)
        return parentDir
    }

    private fun copyAssetDir(
        assetPath: String,
        target: File,
    ) {
        val children = context.assets.list(assetPath).orEmpty()
        if (children.isEmpty()) {
//            target.parentFile?.mkdir()
//            val input = context.assets.open(assetPath)
            context.assets.open(assetPath).use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            }
        } else {
            target.mkdirs()
            for (name in children) copyAssetDir("$assetPath/$name", File(target, name))
        }
    }

    companion object {
        const val ASSET_DIR = "espeak-ng-data"
        const val VERSION = "espeak-ng-1.52.0-en-1"
    }
}
