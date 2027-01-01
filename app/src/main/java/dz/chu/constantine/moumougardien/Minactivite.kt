package dz.chu.constantine.moumougardien

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import org.json.JSONObject

class MainActivity : Activity() {

    lateinit var web: WebView
    private var backupJson: String? = null

    companion object {
        private const val REQUEST_SAVE_BACKUP = 1001
        private const val REQUEST_OPEN_BACKUP = 1002
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        web = WebView(this)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.allowFileAccess = true
        web.settings.allowContentAccess = true

        web.addJavascriptInterface(PrintBridge(this), "AndroidPrint")
        web.addJavascriptInterface(BackupBridge(this), "AndroidBackup")

        web.webViewClient = WebViewClient()
        web.webChromeClient = WebChromeClient()

        setContentView(web)
        web.loadUrl("file:///android_asset/index.html")
    }

    class BackupBridge(private val activity: MainActivity) {

        @JavascriptInterface
        fun saveBackup(json: String) {
            activity.runOnUiThread {
                activity.backupJson = json
                val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "application/json"
                    putExtra(Intent.EXTRA_TITLE, "Moumou_Gardien_Backup.json")
                }
                activity.startActivityForResult(intent, REQUEST_SAVE_BACKUP)
            }
        }

        @JavascriptInterface
        fun chooseBackup() {
            activity.runOnUiThread {
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "application/json"
                }
                activity.startActivityForResult(intent, REQUEST_OPEN_BACKUP)
            }
        }
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        result: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, result)

        if (resultCode != Activity.RESULT_OK || result?.data == null) return
        val uri: Uri = result.data!!

        when (requestCode) {
            REQUEST_SAVE_BACKUP -> {
                try {
                    val json = backupJson ?: throw Exception("لا توجد بيانات")
                    contentResolver.openOutputStream(uri)?.use { output ->
                        output.write(json.toByteArray(Charsets.UTF_8))
                        output.flush()
                    } ?: throw Exception("تعذر فتح الملف")

                    web.evaluateJavascript(
                        "if(window.onAndroidBackupSaved) window.onAndroidBackupSaved(true);",
                        null
                    )
                } catch (e: Exception) {
                    web.evaluateJavascript(
                        "if(window.onAndroidBackupSaved) window.onAndroidBackupSaved(false);",
                        null
                    )
                }
            }

            REQUEST_OPEN_BACKUP -> {
                try {
                    val content = contentResolver.openInputStream(uri)
                        ?.bufferedReader(Charsets.UTF_8)
                        ?.use { it.readText() }
                        ?: throw Exception("تعذر قراءة الملف")

                    val cleanJson = content.removePrefix("\uFEFF")
                    JSONObject(cleanJson)
                    val jsValue = JSONObject.quote(cleanJson)

                    web.evaluateJavascript(
                        "if(window.importBackupFromAndroid) " +
                            "window.importBackupFromAndroid($jsValue);",
                        null
                    )
                } catch (e: Exception) {
                    web.evaluateJavascript(
                        "if(window.onAndroidBackupError) window.onAndroidBackupError();",
                        null
                    )
                }
            }
        }
    }

    class PrintBridge(private val activity: MainActivity) {

        @JavascriptInterface
        fun print() {
            activity.runOnUiThread {
                val printManager = activity.getSystemService(
                    Context.PRINT_SERVICE
                ) as PrintManager

                val adapter = activity.web.createPrintDocumentAdapter(
                    "Moumou Gardien"
                )

                printManager.print(
                    "Moumou Gardien",
                    adapter,
                    PrintAttributes.Builder()
                        .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                        .build()
                )
            }
        }
    }
}
