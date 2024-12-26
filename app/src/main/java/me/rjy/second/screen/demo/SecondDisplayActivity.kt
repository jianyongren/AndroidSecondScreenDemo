package me.rjy.second.screen.demo

import android.app.Activity
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import me.rjy.second.screen.demo.databinding.LayoutSecondDisplayBinding

class SecondDisplayActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = LayoutSecondDisplayBinding.inflate(layoutInflater)
        binding.pageTitle.text = "Activity"
        setContentView(binding.root)
    }

    override fun onResume() {
        super.onResume()
        activityList.forEach {
            it.finish()
        }
        activityList.add(this)
    }

    override fun onDestroy() {
        super.onDestroy()
        activityList.remove(this)
    }

    companion object {
        private val activityList: MutableList<Activity> = mutableListOf()
    }
}