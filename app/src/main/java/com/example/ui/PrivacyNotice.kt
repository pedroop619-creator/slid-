package com.example.ui

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.stringsFor
import com.example.ui.theme.CrispWhite

@Composable
internal fun PrivacyNotice(language: AppLanguage, onPrivacyOptions: (() -> Unit)?) {
    val ar = language == AppLanguage.ARABIC
    val strings = stringsFor(language)
    val title = if (ar) "الخصوصية" else "Privacy"
    var visible by rememberSaveable { mutableStateOf(false) }
    TextButton(onClick = { visible = true }) { Text(title, color = CrispWhite) }
    if (!visible) return
    AlertDialog(
        onDismissRequest = { visible = false },
        title = { Text(title) },
        text = {
            Text(
                text = if (ar) {
                    "تحفظ سلايد كويست تقدمك وإعداداتك على الجهاز. قد يحتفظ Android بنسخة احتياطية حسب إعداداتك. يمكنك حذف البيانات المحلية من إعدادات التطبيق.\n\n" +
                        "يستخدم التطبيق إعلانات Google AdMob. قد تجمع Google عنوان IP وتفاعلاتك مع الإعلانات وبيانات التشخيص ومعرّفات الجهاز أو الحساب وتشاركها لتقديم الإعلانات وتحليل الأداء ومنع الاحتيال. يمكنك تعديل معرّف الإعلانات من إعدادات Android."
                } else {
                    "Slide Quest stores progress and settings on your device. Android may back them up according to your preferences. You can clear local data in Android app settings.\n\n" +
                        "Google AdMob may collect and share your IP address, ad interactions, diagnostics and device or account identifiers for advertising, analytics and fraud prevention. You can manage your advertising ID in Android settings."
                },
                modifier = Modifier.verticalScroll(rememberScrollState())
            )
        },
        confirmButton = {
            TextButton(onClick = { visible = false }) { Text(strings.closeButtonLabel) }
        },
        dismissButton = {
            if (onPrivacyOptions != null) {
                TextButton(onClick = {
                    visible = false
                    onPrivacyOptions()
                }) { Text(strings.privacyOptions) }
            }
        }
    )
}
