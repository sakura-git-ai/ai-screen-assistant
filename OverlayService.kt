package com.example.aiscreenassistant

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import android.widget.TextView

class OverlayService:Service() {
    private var wm:WindowManager?=null
    private var bubble:TextView?=null
    override fun onCreate() {
        super.onCreate()
        wm=getSystemService(WINDOW_SERVICE) as WindowManager
        bubble=TextView(this).apply {
            text="AI"; textSize=16f; setTextColor(-1); setBackgroundColor(0xFF7048C8.toInt())
            gravity=Gravity.CENTER; setPadding(18,12,18,12)
            setOnClickListener { startActivity(Intent(this@OverlayService,MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        }
        val type=if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.O) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE
        val p=WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT,WindowManager.LayoutParams.WRAP_CONTENT,type,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT).apply { gravity=Gravity.TOP or Gravity.END; x=24; y=220 }
        wm?.addView(bubble,p)
    }
    override fun onDestroy(){ bubble?.let{wm?.removeView(it)}; bubble=null; super.onDestroy() }
    override fun onBind(intent:Intent?):IBinder?=null
}
