/*
 * Zalith Launcher 2
 * Copyright (C) 2025 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.zikz.bluvlauncher.ui.activities

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Parcelable
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.activity.viewModels
import com.jakewharton.processphoenix.ProcessPhoenix
import com.zikz.bluvlauncher.R
import com.zikz.bluvlauncher.context.COPY_LABEL_LINK
import com.zikz.bluvlauncher.game.crash.CrashAnalyzer
import com.zikz.bluvlauncher.game.crash.CrashInput
import com.zikz.bluvlauncher.game.crash.CrashReport
import com.zikz.bluvlauncher.game.crash.FixLoader
import com.zikz.bluvlauncher.ui.screens.main.CrashReportPanel
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.zikz.bluvlauncher.path.PathManager
import com.zikz.bluvlauncher.ui.base.BaseAppCompatActivity
import com.zikz.bluvlauncher.ui.screens.main.ErrorScreen
import com.zikz.bluvlauncher.ui.screens.main.crashlogs.ShareLinkOperation
import com.zikz.bluvlauncher.ui.theme.BluvLauncherTheme
import com.zikz.bluvlauncher.ui.theme.backgroundColor
import com.zikz.bluvlauncher.ui.theme.onBackgroundColor
import com.zikz.bluvlauncher.utils.copyText
import com.zikz.bluvlauncher.utils.file.shareFile
import com.zikz.bluvlauncher.utils.getParcelableSafely
import com.zikz.bluvlauncher.utils.getSerializableSafely
import com.zikz.bluvlauncher.utils.network.openLink
import com.zikz.bluvlauncher.utils.string.throwableToString
import com.zikz.bluvlauncher.viewmodel.LogsUploadViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.parcelize.Parcelize
import java.io.File

private const val BUNDLE_EXIT_TYPE = "BUNDLE_EXIT_TYPE"
private const val BUNDLE_THROWABLE = "BUNDLE_THROWABLE"
private const val BUNDLE_JVM_CRASH = "BUNDLE_JVM_CRASH"
private const val BUNDLE_CAN_RESTART = "BUNDLE_CAN_RESTART"
private const val EXIT_JVM = "EXIT_JVM"
private const val EXIT_LAUNCHER = "EXIT_LAUNCHER"

fun showExitMessage(
    context: Context,
    code: Int,
    isSignal: Boolean,
    logPath: String,
    gameHome: String = "",
    allocatedRamMb: Int = 0,
    renderer: String = "",
    javaVersion: String = System.getProperty("java.version") ?: "",
    minecraftVersion: String = "",
    loaderName: String = ""
) {
    val intent = Intent(context, ErrorActivity::class.java).apply {
        addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        putExtra(BUNDLE_EXIT_TYPE, EXIT_JVM)
        putExtra(BUNDLE_JVM_CRASH, JvmCrash(code, isSignal, logPath, gameHome, allocatedRamMb, renderer, javaVersion, minecraftVersion, loaderName))
    }
    context.startActivity(intent)
}

@Parcelize
private data class JvmCrash(
    val code: Int,
    val isSignal: Boolean,
    val logPath: String,
    val gameHome: String = "",
    val allocatedRamMb: Int = 0,
    val renderer: String = "",
    val javaVersion: String = "",
    val minecraftVersion: String = "",
    val loaderName: String = ""
): Parcelable

@AndroidEntryPoint
class ErrorActivity : BaseAppCompatActivity() {

    /**
     * 游戏崩溃日志上传逻辑管理 ViewModel
     */
    private val viewModel: LogsUploadViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val extras = intent.extras ?: return runFinish()
        extras.classLoader = javaClass.classLoader

        val exitType = extras.getString(BUNDLE_EXIT_TYPE, EXIT_LAUNCHER)

        val jvmCrash: JvmCrash? = if (exitType == EXIT_JVM) {
            extras.getParcelableSafely(BUNDLE_JVM_CRASH, JvmCrash::class.java)
        } else null

        val errorMessage = when (exitType) {
            EXIT_JVM -> {
                val crash = jvmCrash ?: return runFinish()
                val messageResId = if (crash.isSignal) R.string.crash_singnal_message else R.string.crash_exit_message
                val message = getString(messageResId, crash.code)
                val messageBody = getString(R.string.crash_exit_note)
                ErrorMessage(
                    message = message,
                    messageBody = messageBody,
                    crashType = CrashType.GAME_CRASH,
                    logFile = File(crash.logPath).also { file ->
                        viewModel.check(file)
                    }
                )
            }
            else -> {
                val throwable = extras.getSerializableSafely(BUNDLE_THROWABLE, Throwable::class.java) ?: return runFinish()
                val message = getString(R.string.crash_launcher_message)
                val messageBody = throwableToString(throwable)
                ErrorMessage(
                    message = message,
                    messageBody = messageBody,
                    crashType = CrashType.LAUNCHER_CRASH,
                    logFile = PathManager.FILE_CRASH_REPORT
                )
            }
        }

        val logFile = errorMessage.logFile
        val canRestart: Boolean = extras.getBoolean(BUNDLE_CAN_RESTART, true)
        val logExists = logFile.exists() && logFile.isFile

        val crashInput = jvmCrash?.let {
            CrashInput(
                exitCode = it.code,
                launcherLog = logFile.takeIf { f -> f.isFile },
                gameHome = it.gameHome.takeIf { h -> h.isNotBlank() }?.let { h -> File(h) },
                minecraftVersion = it.minecraftVersion.ifBlank { null },
                loader = FixLoader.fromName(it.loaderName)
            )
        }

        setContent {
            BluvLauncherTheme {
                ShareLinkOperation(
                    operation = viewModel.operation,
                    onChange = { viewModel.operation = it },
                    onUploadChancel = { viewModel.cancel() },
                    onUpload = {
                        viewModel.upload(logFile) { link ->
                            openLink(link)
                            copyText(COPY_LABEL_LINK, link, this@ErrorActivity)
                        }
                    }
                )

                var crashReports by remember { mutableStateOf<List<CrashReport>>(emptyList()) }
                LaunchedEffect(Unit) {
                    if (crashInput != null) {
                        crashReports = withContext(Dispatchers.IO) {
                            try {
                                CrashAnalyzer.analyze(this@ErrorActivity, crashInput)
                            } catch (_: Exception) {
                                emptyList()
                            }
                        }
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = backgroundColor(),
                    contentColor = onBackgroundColor()
                ) {
                    ErrorScreen(
                        crashType = errorMessage.crashType,
                        shareLogs = logExists,
                        canUpload = viewModel.canUpload,
                        canRestart = canRestart,
                        onShowLogsClick = {
                            if (logExists) {
                                startActivity(
                                    Intent(this@ErrorActivity, MainActivity::class.java).apply {
                                        putExtra(EXTRA_OPEN_LOG, logFile.absolutePath)
                                        addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                                    }
                                )
                            }
                        },
                        onShareLogsClick = {
                            if (logExists) {
                                shareFile(this@ErrorActivity, logFile)
                            }
                        },
                        onUploadClick = {
                            viewModel.operation = ShareLinkOperation.Tip
                        },
                        onRestartClick = {
                            ProcessPhoenix.triggerRebirth(this@ErrorActivity)
                        },
                        onExitClick = { finish() },
                        onOrientationChanged = {
                            this@ErrorActivity.requestedOrientation = it
                        },
                    ) {
                        Text(
                            text = errorMessage.message,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = errorMessage.messageBody,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (crashReports.isNotEmpty() && crashInput != null) {
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                            CrashReportPanel(
                                reports = crashReports,
                                gameHome = crashInput.gameHome,
                                minecraftVersion = crashInput.minecraftVersion,
                                loader = crashInput.loader,
                                onOpenRendererSettings = {
                                    startActivity(
                                        Intent(this@ErrorActivity, MainActivity::class.java).apply {
                                            putExtra(EXTRA_OPEN_RENDERER_SETTINGS, true)
                                            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                                        }
                                    )
                                },
                                onRestart = { ProcessPhoenix.triggerRebirth(this@ErrorActivity) }
                            )
                        }
                    }
                }
            }
        }
    }

    private data class ErrorMessage(
        val message: String,
        val messageBody: String,
        val crashType: CrashType,
        val logFile: File
    )
}

/**
 * 崩溃类型
 */
enum class CrashType(val textRes: Int) {
    /**
     * 启动器崩溃
     */
    LAUNCHER_CRASH(R.string.crash_type_launcher),

    /**
     * 游戏运行崩溃
     */
    GAME_CRASH(R.string.crash_type_game)
}

/**
 * 启动软件崩溃信息页面
 */
fun showLauncherCrash(context: Context, throwable: Throwable, canRestart: Boolean = true) {
    val intent = Intent(context, ErrorActivity::class.java).apply {
        addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        putExtra(BUNDLE_EXIT_TYPE, EXIT_LAUNCHER)
        putExtra(BUNDLE_THROWABLE, throwable)
        putExtra(BUNDLE_CAN_RESTART, canRestart)
    }
    context.startActivity(intent)
}