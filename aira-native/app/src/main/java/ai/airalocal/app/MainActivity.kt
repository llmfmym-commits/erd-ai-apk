package ai.airalocal.app

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
 private val bg = Color.rgb(12, 14, 24)
 private val panel = Color.rgb(25, 29, 46)
 private val accent = Color.rgb(143, 111, 255)
 private lateinit var messages: LinearLayout
 private lateinit var status: TextView
 private var selectedModel: Uri? = null

 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  window.statusBarColor = bg
  window.navigationBarColor = bg
  window.decorView.layoutDirection = View.LAYOUT_DIRECTION_RTL
  val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(18, 22, 18, 12); setBackgroundColor(bg) }
  val header = TextView(this).apply { text = "AIRA AI\nدستیار هوش مصنوعی شخصی"; setTextColor(Color.WHITE); textSize = 23f; typeface = Typeface.DEFAULT_BOLD; gravity = Gravity.CENTER; setPadding(8, 12, 8, 18) }
  root.addView(header)
  status = TextView(this).apply { text = "برای شروع، فایل مدل GGUF را از حافظه گوشی انتخاب کن."; setTextColor(Color.LTGRAY); textSize = 13f; setPadding(14, 12, 14, 12); setBackgroundColor(panel) }
  root.addView(status)
  val choose = Button(this).apply { text = "انتخاب مدل هوش مصنوعی (GGUF)"; setTextColor(Color.WHITE); setBackgroundColor(accent); setOnClickListener { chooseModel() } }
  root.addView(choose)
  val scroll = ScrollView(this).apply { isFillViewport = true; setPadding(0, 14, 0, 10) }
  messages = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(2, 4, 2, 4) }
  scroll.addView(messages)
  root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
  addMessage("سلام! من AIRA AI هستم. این نسخهٔ اولیهٔ برنامه است. ابتدا مدل محلی را انتخاب می‌کنیم؛ موتور اجرای مدل در مرحلهٔ بعد به برنامه متصل می‌شود.", false)
  val composer = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
  val input = EditText(this).apply { hint = "پیامت را بنویس..."; setHintTextColor(Color.GRAY); setTextColor(Color.WHITE); textSize = 15f; setPadding(14, 8, 14, 8); setBackgroundColor(panel); minHeight = 52 }
  composer.addView(input, LinearLayout.LayoutParams(0, -2, 1f))
  val send = Button(this).apply {
   text = "ارسال"; setTextColor(Color.WHITE); setBackgroundColor(accent)
   setOnClickListener {
    val message = input.text.toString().trim()
    if (message.isNotEmpty()) {
     addMessage(message, true); input.setText("")
     addMessage(if (selectedModel == null) "اول یک فایل مدل GGUF انتخاب کن. هنوز مدلی بارگذاری نشده است." else "فایل مدل انتخاب شده است؛ اتصال موتور استنتاج محلی در مرحلهٔ بعد تکمیل می‌شود.", false)
    }
   }
  }
  composer.addView(send); root.addView(composer); setContentView(root)
 }

 private fun chooseModel() {
  val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply { addCategory(Intent.CATEGORY_OPENABLE); type = "*/*" }
  startActivityForResult(intent, 41)
 }
 @Deprecated("Legacy result API retained for broad Android compatibility")
 override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
  super.onActivityResult(requestCode, resultCode, data)
  if (requestCode == 41 && resultCode == RESULT_OK) {
   selectedModel = data?.data
   selectedModel?.let { uri ->
    contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
    status.text = "فایل مدل انتخاب شد: " + (uri.lastPathSegment ?: "GGUF") + "\nتوجه: هنوز بارگذاری و اجرای مدل فعال نشده است."
   }
  }
 }
 private fun addMessage(text: String, user: Boolean) {
  val bubble = TextView(this).apply { this.text = text; textSize = 15f; setTextColor(Color.WHITE); setPadding(14, 12, 14, 12); setBackgroundColor(if (user) Color.rgb(62, 53, 105) else panel); gravity = Gravity.START }
  val params = LinearLayout.LayoutParams(-1, -2); params.setMargins(0, 6, 0, 6); messages.addView(bubble, params)
 }
}
