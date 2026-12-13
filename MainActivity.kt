package com.dotlauncher

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var root: LinearLayout
    private lateinit var clock: TextView
    private lateinit var apps: List<android.content.pm.ResolveInfo>
    private var drawerOpen = false

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun bg(color: Int, radius: Int = 22): GradientDrawable =
        GradientDrawable().apply { setColor(color); cornerRadius = dp(radius).toFloat() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(8, 8, 8)
        window.navigationBarColor = Color.BLACK
        window.decorView.systemUiVisibility = 0
        apps = packageManager.queryIntentActivities(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0
        ).sortedBy { it.loadLabel(packageManager).toString().lowercase(Locale.getDefault()) }
        showHome()
    }

    private fun text(value: String, size: Float, color: Int = Color.WHITE, bold: Boolean = false): TextView =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.create("sans-serif", Typeface.BOLD)
        }

    private fun showHome() {
        drawerOpen = false
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(32), dp(24), dp(18))
            setBackgroundColor(Color.rgb(8, 8, 8))
        }
        val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        top.addView(text("DOT", 18f, Color.WHITE, true), LinearLayout.LayoutParams(0, -2, 1f))
        top.addView(text("●  ●  ●", 12f, Color.LTGRAY))
        root.addView(top)

        clock = text(timeNow(), 66f, Color.WHITE, false).apply {
            typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
            setPadding(0, dp(44), 0, 0)
        }
        root.addView(clock)
        root.addView(text(SimpleDateFormat("EEEE, dd MMMM", Locale.getDefault()).format(Date()), 16f, 0xFFAAAAAA.toInt()).apply {
            setPadding(0, 0, 0, dp(24))
        })

        val widget = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(18))
            background = bg(0xFF202020.toInt(), 24)
        }
        widget.addView(text("NOTHING  •  STYLE", 12f, 0xFFBBBBBB.toInt(), true))
        widget.addView(text("Stay focused.", 25f, Color.WHITE, true).apply { setPadding(0, dp(8), 0, 0) })
        widget.addView(text("A minimal home for your everyday apps.", 13f, 0xFFAAAAAA.toInt()).apply { setPadding(0, dp(4), 0, 0) })
        root.addView(widget, LinearLayout.LayoutParams(-1, -2))

        root.addView(text("FAVOURITES", 12f, 0xFF888888.toInt(), true).apply {
            setPadding(0, dp(30), 0, dp(12))
        })
        val favs = apps.take(4)
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        favs.forEach { info ->
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(6), dp(10), dp(6), dp(10))
                background = bg(0xFF1B1B1B.toInt(), 18)
                setOnClickListener { launch(info) }
            }
            val icon = ImageView(this).apply {
                setImageDrawable(info.loadIcon(packageManager))
                scaleType = ImageView.ScaleType.FIT_CENTER
            }
            item.addView(icon, LinearLayout.LayoutParams(dp(42), dp(42)))
            item.addView(text(info.loadLabel(packageManager).toString(), 10f, Color.WHITE).apply {
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
                gravity = Gravity.CENTER
            })
            row.addView(item, LinearLayout.LayoutParams(0, dp(88), 1f).apply { setMargins(dp(3), 0, dp(3), 0) })
        }
        root.addView(row)

        val spacer = View(this)
        root.addView(spacer, LinearLayout.LayoutParams(1, 0, 1f))
        val drawer = Button(this).apply {
            text = "ALL APPS  ㆍ  →"
            textSize = 13f
            setTextColor(Color.WHITE)
            background = bg(0xFF242424.toInt(), 18)
            isAllCaps = false
            setOnClickListener { showDrawer() }
        }
        root.addView(drawer, LinearLayout.LayoutParams(-1, dp(58)))
        root.addView(text("DOT LAUNCHER  /  V1.0", 10f, 0xFF666666.toInt()).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(16), 0, 0)
        })
        setContentView(root)
    }

    private fun timeNow() = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

    private fun launch(info: android.content.pm.ResolveInfo) {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        intent.setClassName(info.activityInfo.packageName, info.activityInfo.name)
        try { startActivity(intent) } catch (_: Exception) {}
    }

    private fun showDrawer() {
        drawerOpen = true
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(28), dp(20), dp(16))
            setBackgroundColor(Color.rgb(8, 8, 8))
        }
        val heading = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        heading.addView(text("Apps", 30f, Color.WHITE, true), LinearLayout.LayoutParams(0, -2, 1f))
        heading.addView(text("×", 30f, 0xFFAAAAAA.toInt()).apply { setOnClickListener { showHome() } })
        layout.addView(heading)
        val search = EditText(this).apply {
            hint = "Search apps"
            setHintTextColor(0xFF777777.toInt())
            setTextColor(Color.WHITE)
            textSize = 16f
            setSingleLine(true)
            background = bg(0xFF202020.toInt(), 16)
            setPadding(dp(14), dp(12), dp(14), dp(12))
        }
        layout.addView(search, LinearLayout.LayoutParams(-1, dp(52)).apply { topMargin = dp(18); bottomMargin = dp(14) })
        val list = ListView(this).apply {
            divider = null
            adapter = appAdapter("")
            setOnItemClickListener { _, _, position, _ ->
                val filtered = filteredApps(search.text.toString())
                if (position < filtered.size) launch(filtered[position])
            }
        }
        layout.addView(list, LinearLayout.LayoutParams(-1, 0, 1f))
        search.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                list.adapter = appAdapter(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
        setContentView(layout)
    }

    private fun filteredApps(query: String) = apps.filter {
        it.loadLabel(packageManager).toString().contains(query, true)
    }

    private fun appAdapter(query: String): ArrayAdapter<String> {
        val names = filteredApps(query).map { it.loadLabel(packageManager).toString() }
        return object : ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, names) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                return super.getView(position, convertView, parent).apply {
                    setBackgroundColor(Color.rgb(8, 8, 8))
                    (this as TextView).setTextColor(Color.WHITE)
                    textSize = 17f
                    setPadding(dp(12), dp(14), dp(12), dp(14))
                }
            }
        }
    }

    override fun onBackPressed() {
        if (drawerOpen) showHome() else super.onBackPressed()
    }
}
