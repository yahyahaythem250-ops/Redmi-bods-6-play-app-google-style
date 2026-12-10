
package com.haitham.redmibudscontrol

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.bluetooth.*
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.core.app.ActivityCompat
import java.io.InputStream
import java.util.UUID
import java.util.concurrent.Executors

class MainActivity : Activity() {

    private val bg = Color.rgb(247, 249, 252)
    private val ink = Color.rgb(25, 28, 32)
    private val blue = Color.rgb(26, 115, 232)

    private lateinit var status: TextView
    private lateinit var connectBtn: Button
    private lateinit var batteryLeft: TextView
    private lateinit var batteryRight: TextView
    private lateinit var batteryCase: TextView
    private lateinit var latencyBtn: Button

    private val worker = Executors.newSingleThreadExecutor()

    private var socket: BluetoothSocket? = null
    private var input: InputStream? = null

    private val sppUuid = UUID.fromString(
        "00001101-0000-1000-8000-00805F9B34FB"
    )

    private var connected = false
    private var latency = false

    companion object {
        private const val BT_PERMISSION_REQUEST = 41
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = bg
        window.navigationBarColor = bg

        if (Build.VERSION.SDK_INT >= 23) {
            window.decorView.systemUiVisibility =
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
                View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        }

        buildUi()
        requestBtPermissionIfNeeded()
    }

    // ==============================
    // Bluetooth Permissions
    // ==============================

    private fun hasBluetoothPermissions(): Boolean {

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            return true
        }

        val scanGranted =
            checkSelfPermission(Manifest.permission.BLUETOOTH_SCAN) ==
                PackageManager.PERMISSION_GRANTED

        val connectGranted =
            checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) ==
                PackageManager.PERMISSION_GRANTED

        return scanGranted && connectGranted
    }

    private fun requestBtPermissionIfNeeded() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {

            val permissions = arrayOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT
            )

            val missing = permissions.filter {
                checkSelfPermission(it) !=
                    PackageManager.PERMISSION_GRANTED
            }

            if (missing.isNotEmpty()) {
                ActivityCompat.requestPermissions(
                    this,
                    missing.toTypedArray(),
                    BT_PERMISSION_REQUEST
                )
            }
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(
            requestCode,
            permissions,
            grantResults
        )

        if (requestCode == BT_PERMISSION_REQUEST) {

            if (hasBluetoothPermissions()) {
                status.text =
                    "تم منح أذونات Bluetooth. يمكنك الاتصال بالسماعة الآن."
            } else {
                status.text =
                    "يجب السماح بأذونات الأجهزة القريبة للاتصال بالسماعة."
            }
        }
    }

    // ==============================
    // UI
    // ==============================

    private fun dp(v: Int) =
        (v * resources.displayMetrics.density).toInt()

    private fun rounded(
        color: Int,
        radius: Int = 24
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun label(
        value: String,
        size: Float,
        color: Int = ink,
        bold: Boolean = false
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)

            if (bold) {
                typeface = Typeface.DEFAULT_BOLD
            }
        }
    }

    private fun card(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(17), dp(18), dp(17))
            background = rounded(Color.WHITE, 22)
            elevation = dp(1).toFloat()
        }
    }

    private fun add(
        parent: LinearLayout,
        child: View,
        top: Int = 0
    ) {
        parent.addView(
            child,
            LinearLayout.LayoutParams(-1, -2).apply {
                if (top > 0) {
                    topMargin = dp(top)
                }
            }
        )
    }

    private fun buildUi() {

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }

        val scroll = ScrollView(this)

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(22), dp(20), dp(28))
        }

        add(page, label("Redmi Buds", 25f, ink, true))
        add(page, label("لوحة التحكم", 14f, Color.DKGRAY), 4)

        // Main card

        val hero = card().apply {
            background = rounded(Color.rgb(232, 240, 254), 26)
            setPadding(dp(20), dp(20), dp(20), dp(20))
        }

        add(hero, label("REDMI BUDS 6 PLAY", 12f, blue, true))
        add(hero, label("مرحباً بك", 25f, ink, true), 10)

        add(
            hero,
            label(
                "اتصل بسماعتك لإدارة الاتصال والاطلاع على البيانات المتاحة.",
                14f,
                Color.DKGRAY
            ),
            7
        )

        connectBtn = Button(this).apply {
            text = "اتصال بالسماعة"
            isAllCaps = false

            setOnClickListener {
                if (connected) {
                    disconnect()
                } else {
                    connectBuds()
                }
            }
        }

        add(hero, connectBtn, 14)

        status = label(
            "غير متصل • تأكد من إقران السماعة من إعدادات Bluetooth",
            12f,
            Color.DKGRAY
        )

        add(hero, status, 8)
        add(page, hero, 20)

        // Battery card

        val battery = card()

        add(battery, label("مستوى البطارية", 18f, ink, true))

        add(
            battery,
            label(
                "ستظهر النسب إذا أرسلت السماعة بيانات مفهومة.",
                12f,
                Color.GRAY
            ),
            5
        )

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        fun batteryItem(name: String): LinearLayout {

            val box = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(5), dp(13), dp(5), dp(13))
                background = rounded(Color.rgb(242, 245, 250), 16)
            }

            val value = label("—", 24f, blue, true)

            box.addView(value)
            box.addView(label(name, 12f, Color.DKGRAY))

            when (name) {
                "اليسرى" -> batteryLeft = value
                "اليمنى" -> batteryRight = value
                else -> batteryCase = value
            }

            return box
        }

        listOf("اليسرى", "اليمنى", "العلبة").forEach {

            val item = batteryItem(it)

            row.addView(
                item,
                LinearLayout.LayoutParams(0, -2, 1f).apply {
                    marginEnd = dp(5)
                    marginStart = dp(5)
                }
            )
        }

        add(battery, row, 12)
        add(page, battery, 14)

        // Gaming mode

        val game = card()

        add(game, label("وضع الألعاب", 18f, ink, true))

        add(
            game,
            label(
                "تفعيل زمن الاستجابة المنخفض عند دعم بروتوكول السماعة.",
                13f,
                Color.DKGRAY
            ),
            5
        )

        latencyBtn = Button(this).apply {
            text = "تشغيل وضع الألعاب"
            isAllCaps = false
            isEnabled = false

            setOnClickListener {
                setLatency(!latency)
            }
        }

        add(game, latencyBtn, 8)
        add(page, game, 14)

        // EQ

        val eq = card()

        add(eq, label("المعادل الصوتي EQ", 17f, ink, true))

        add(
            eq,
            label(
                "غير مفعّل حالياً — لم يتم التحقق من أوامر EQ الخاصة بهذا الطراز.",
                13f,
                Color.GRAY
            ),
            7
        )

        add(page, eq, 14)

        // Touch controls

        val touch = card()

        add(touch, label("تخصيص اللمس", 17f, ink, true))

        add(
            touch,
            label(
                "سيُضاف بعد التحقق من أوامر تغيير الإيماءات.",
                13f,
                Color.GRAY
            ),
            7
        )

        add(page, touch, 14)

        // Find earbuds

        val find = card()

        add(find, label("العثور على السماعات", 17f, ink, true))

        add(
            find,
            label(
                "تشغيل نغمة البحث غير متاح قبل تأكيد أمره في البروتوكول.",
                13f,
                Color.GRAY
            ),
            7
        )

        add(page, find, 14)

        add(
            page,
            label(
                "تطبيق غير رسمي، غير تابع لشركة Xiaomi. بعض الوظائف تجريبية وتعتمد على استجابة السماعة.",
                11f,
                Color.GRAY
            ),
            18
        )

        scroll.addView(page)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        setContentView(root)
    }

    // ==============================
    // Connect to earbuds
    // ==============================

    @SuppressLint("MissingPermission")
    private fun connectBuds() {

        // Check both permissions before Bluetooth operations

        if (!hasBluetoothPermissions()) {
            requestBtPermissionIfNeeded()

            status.text =
                "يرجى السماح بأذونات Bluetooth ثم إعادة المحاولة."

            return
        }

        status.text = "جارٍ الاتصال…"

        worker.execute {

            try {

                val adapter =
                    BluetoothAdapter.getDefaultAdapter()
                        ?: error("لا يوجد Bluetooth")

                if (!adapter.isEnabled) {
                    error("فعّل Bluetooth أولاً")
                }

                val device = adapter.bondedDevices.firstOrNull {
                    (it.name ?: "").contains(
                        "REDMI Buds 6 Play",
                        true
                    )
                } ?: error(
                    "أقرن REDMI Buds 6 Play من إعدادات الهاتف أولاً"
                )

                // Permission is checked before cancelDiscovery
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                    checkSelfPermission(Manifest.permission.BLUETOOTH_SCAN) !=
                    PackageManager.PERMISSION_GRANTED
                ) {
                    runOnUiThread {
                        status.text = "إذن البحث عن أجهزة Bluetooth غير ممنوح."
                        requestBtPermissionIfNeeded()
                    }
                    return@execute
                }

                adapter.cancelDiscovery()

                closeSocket()

                val s = try {

                    device.javaClass.getMethod(
                        "createRfcommSocket",
                        Int::class.javaPrimitiveType
                    ).invoke(device, 6) as BluetoothSocket

                } catch (e: Exception) {

                    device.createRfcommSocketToServiceRecord(
                        sppUuid
                    )
                }

                s.connect()

                socket = s
                input = s.inputStream

                runOnUiThread {

                    connected = true

                    status.text =
                        "متصل بقناة التحكم مع ${device.name}"

                    connectBtn.text = "قطع الاتصال"
                    latencyBtn.isEnabled = true
                }

                queryBattery()

            } catch (e: Exception) {

                closeSocket()

                runOnUiThread {

                    connected = false

                    status.text =
                        "تعذر الاتصال: ${e.message}"

                    connectBtn.text = "إعادة المحاولة"
                }
            }
        }
    }

    // ==============================
    // Socket
    // ==============================

    private fun closeSocket() {

        try {
            input?.close()
        } catch (_: Exception) {
        }

        try {
            socket?.close()
        } catch (_: Exception) {
        }

        input = null
        socket = null
    }

    private fun exchange(
        command: ByteArray,
        wait: Long = 900
    ): ByteArray {

        val s = socket ?: error("السماعة غير متصلة")
        val ins = input ?: error("قناة القراءة غير جاهزة")

        s.outputStream.write(command)
        s.outputStream.flush()

        Thread.sleep(wait)

        val n = ins.available()

        if (n <= 0) {
            return byteArrayOf()
        }

        val b = ByteArray(minOf(n, 2048))
        val count = ins.read(b)

        return if (count > 0) {
            b.copyOf(count)
        } else {
            byteArrayOf()
        }
    }

    private fun hex(s: String): ByteArray {
        return s.trim()
            .split(Regex("\\s+"))
            .map { it.toInt(16).toByte() }
            .toByteArray()
    }

    // ==============================
    // Battery
    // ==============================

    private fun queryBattery() {

        worker.execute {

            try {

                val r = exchange(
                    hex("FE DC BA C4 02 00 05 0B FF FF FF FF EF 4F")
                )

                val marker = hex("02 02 04 07")

                var at = -1

                for (i in 0..r.size - marker.size) {

                    if (marker.indices.all {
                        r[i + it] == marker[it]
                    }) {
                        at = i
                        break
                    }
                }

                if (at >= 0 && r.size >= at + 7) {

                    fun lvl(b: Byte): String {
                        val n = b.toInt() and 0x7f

                        return if (n in 1..100) {
                            "$n%"
                        } else {
                            "—"
                        }
                    }

                    runOnUiThread {

                        batteryLeft.text = lvl(r[at + 4])
                        batteryRight.text = lvl(r[at + 5])
                        batteryCase.text = lvl(r[at + 6])

                        status.text =
                            "تم الاتصال واستلام بيانات البطارية"
                    }

                } else {

                    runOnUiThread {
                        status.text =
                            "اتصال قائم، لكن لم تصل استجابة بطارية مفهومة"
                    }
                }

            } catch (e: Exception) {

                runOnUiThread {
                    status.text =
                        "تعذرت قراءة البطارية: ${e.message}"
                }
            }
        }
    }

    // ==============================
    // Gaming latency
    // ==============================

    private fun setLatency(on: Boolean) {

        worker.execute {

            try {

                val v = if (on) "01" else "00"

                val r = exchange(
                    hex("FE DC BA C4 F2 00 05 90 03 00 2F $v EF"),
                    700
                )

                runOnUiThread {

                    latency = on

                    latencyBtn.text =
                        if (on) {
                            "إيقاف وضع الألعاب"
                        } else {
                            "تشغيل وضع الألعاب"
                        }

                    status.text =
                        if (r.isNotEmpty()) {
                            "أُرسل الأمر؛ لم يتم تأكيد الحالة من السماعة بعد"
                        } else {
                            "أُرسل الأمر دون استجابة تأكيد"
                        }
                }

            } catch (e: Exception) {

                runOnUiThread {
                    status.text =
                        "تعذر إرسال الأمر: ${e.message}"
                }
            }
        }
    }

    // ==============================
    // Disconnect
    // ==============================

    private fun disconnect() {

        worker.execute {

            closeSocket()

            runOnUiThread {

                connected = false
                latency = false

                latencyBtn.isEnabled = false

                connectBtn.text = "اتصال بالسماعة"

                status.text = "تم قطع الاتصال"
            }
        }
    }

    override fun onDestroy() {

        closeSocket()
        worker.shutdownNow()

        super.onDestroy()
    }
}
