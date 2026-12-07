package com.jin.androidexp04

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.jin.androidexp04.ui.theme.AndroidExp04Theme

/**
 * 实验二：使用隐式 Intent 调用系统应用。
 * 通过 Action、Data、Category 和 MIME Type 匹配设备上的其他应用。
 */
class IntentToolboxActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AndroidExp04Theme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = { ToolboxTopBar(onBack = { finish() }) }
                ) { innerPadding ->
                    IntentToolboxContent(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ToolboxTopBar(onBack: () -> Unit) {
    TopAppBar(
        title = { Text(text = "Intent 工具箱") },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Text(text = "←", style = MaterialTheme.typography.titleLarge)
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary,
            navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
        )
    )
}

@Composable
private fun IntentToolboxContent(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "点击按钮，通过隐式 Intent 调用设备上的其他应用",
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        ToolboxButton("打开网页") {
            launchImplicit(
                context,
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://developer.android.com/guide/components/intents-common")
                )
            )
        }

        ToolboxButton("打开拨号界面") {
            launchImplicit(context, Intent(Intent.ACTION_DIAL, Uri.parse("tel:10086")))
        }

        ToolboxButton("编辑短信") {
            launchImplicit(
                context,
                Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:10086")).apply {
                    putExtra("sms_body", "你好，这是一条来自 Intent 工具箱的短信。")
                }
            )
        }

        ToolboxButton("打开地图") {
            launchImplicit(
                context,
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("geo:0,0?q=${Uri.encode("北京天安门")}")
                )
            )
        }

        ToolboxButton("编辑邮件") {
            launchImplicit(
                context,
                Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:hello@example.com")).apply {
                    putExtra(Intent.EXTRA_SUBJECT, "Android Intent 实验")
                    putExtra(Intent.EXTRA_TEXT, "这是一封通过隐式 Intent 预填的邮件。")
                }
            )
        }

        ToolboxButton("分享文本") {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "我正在学习 Android Intent！")
            }
            launchImplicit(
                context,
                Intent.createChooser(shareIntent, "分享文本")
            )
        }

        ToolboxButton("打开系统设置") {
            launchImplicit(context, Intent(Settings.ACTION_SETTINGS))
        }
    }
}

@Composable
private fun ToolboxButton(label: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
    ) {
        Text(text = label)
    }
}

/**
 * 统一处理目标应用缺失的情况，避免 ActivityNotFoundException 导致应用崩溃。
 */
private fun launchImplicit(context: Context, intent: Intent) {
    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "未找到可处理该操作的应用", Toast.LENGTH_SHORT).show()
    }
}
