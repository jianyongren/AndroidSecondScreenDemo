package me.rjy.second.screen.demo

import android.app.Presentation
import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Display
import android.view.WindowManager
import me.rjy.second.screen.demo.databinding.LayoutSecondDisplayBinding

class SecondScreenPresentation(context: Context, display: Display) : Presentation(context, display) {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 设置窗口属性，不获取焦点和触摸事件
        window?.addFlags(
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
        )
        val binding = LayoutSecondDisplayBinding.inflate(layoutInflater)
        binding.pageTitle.text = "Presentation"
        setContentView(binding.root)
    }
}