package me.rjy.second.screen.demo

import android.annotation.SuppressLint
import android.app.Activity
import android.app.ActivityOptions
import android.content.ContextWrapper
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.MotionEvent
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import me.rjy.second.screen.demo.databinding.LayoutSecondDisplayBinding
import java.lang.ref.WeakReference

class SecondDisplayActivity : AppCompatActivity() {
    private var mJob: Job? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = LayoutSecondDisplayBinding.inflate(layoutInflater)
        binding.pageTitle.text = "Activity"
        setContentView(binding.root)

//        window.addFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE)
//        window.addFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)

        var countDown = 30
        mJob = coroutineMain.launch {
            while (countDown-- > 0) {
                binding.tbCountDown.text = countDown.toString()
                delay(1000)
            }
            finish()
        }
    }

    @SuppressLint("BlockedPrivateApi")
    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
        Log.i(TAG, "dispatchTouchEvent=$ev")
        val mainActivity = mParentActivity?.get()
        if (mainActivity != null && mainActivity.window.callback != null && wmGlobal != null && mLock != null && mViewsField != null) {
            try {
                synchronized(mLock!!) {
                    val views = mViewsField!!.get(wmGlobal) as ArrayList<View>
                    
                    // 遍历所有Window，找到显示的Dialog
                    for (i in views.indices.reversed()) {
                        val decorView = views[i]
                        if (isDialogWindow(decorView).also {
                            Log.i(TAG, "$decorView is not dialog")
                            } && decorView.isShown) {
                            // 将事件传递给Dialog
                            return forwardTouchEventToDialog(ev!!, decorView)
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error checking dialogs", e)
            }

            // 2. 如果没有显示的Dialog，将事件传递给主Activity
            return forwardTouchEventToActivity(ev!!, mainActivity)
        }
        return super.dispatchTouchEvent(ev)
    }

    private fun isDialogWindow(decorView: View): Boolean {
        try {
            var context = decorView.context
            while (context is ContextWrapper) {
                Log.d(TAG, "$decorView isDialogWindow: context=$context")
                if (context is Activity) {
                    return true
                }
                context = context.baseContext
            }
            return false
        } catch (e: Exception) {
            Log.e(TAG, "Error checking dialog window", e)
            return false
        }
    }

    private fun forwardTouchEventToDialog(ev: MotionEvent, dialogDecorView: View): Boolean {
        try {
            // 获取Dialog在屏幕上的位置
            val dialogLocation = IntArray(2)
            dialogDecorView.getLocationOnScreen(dialogLocation)

            // 创建新的MotionEvent，调整坐标
            val newEvent = MotionEvent.obtain(ev)
            newEvent.setLocation(
                ev.rawX - dialogLocation[0],
                ev.rawY - dialogLocation[1]
            )

            // 将事件传递给Dialog
            val handled = dialogDecorView.dispatchTouchEvent(newEvent)
            newEvent.recycle()
            return handled
        } catch (e: java.lang.Exception) {
            Log.e(TAG, "Error forwarding touch to dialog", e)
            return false
        }
    }

    private fun forwardTouchEventToActivity(ev: MotionEvent, activity: Activity): Boolean {
        try {
            // 获取主Activity的DecorView
            val decorView = activity.window.decorView

            // 获取主Activity窗口在屏幕上的位置
            val location = IntArray(2)
            decorView.getLocationOnScreen(location)

            // 创建新的MotionEvent，调整坐标
            val newEvent = MotionEvent.obtain(ev)
            newEvent.setLocation(
                ev.rawX - location[0],
                ev.rawY - location[1]
            )

            // 将事件传递给主Activity
            val handled = decorView.dispatchTouchEvent(newEvent)
            newEvent.recycle()
            return handled
        } catch (e: java.lang.Exception) {
            Log.e(TAG, "Error forwarding touch to main activity", e)
            return false
        }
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
        mJob?.cancel()
        mJob = null
    }

    companion object {
        private const val TAG = "SecondActivity"
        private val activityList: MutableList<Activity> = mutableListOf()
        private var mParentActivity: WeakReference<Activity>? = null

        // 缓存反射获取的对象
        private var wmGlobal: Any? = null
        private var mLock: Any? = null
        private var mViewsField: java.lang.reflect.Field? = null

        init {
            try {
                val wmGlobalClass = Class.forName("android.view.WindowManagerGlobal")
                val getInstance = wmGlobalClass.getDeclaredMethod("getInstance")
                wmGlobal = getInstance.invoke(null)

                val mLockField = wmGlobalClass.getDeclaredField("mLock")
                mLockField.isAccessible = true
                mLock = mLockField.get(wmGlobal)

                mViewsField = wmGlobalClass.getDeclaredField("mViews")
                mViewsField?.isAccessible = true
            } catch (e: Exception) {
                Log.e(TAG, "Error initializing reflection fields", e)
            }
        }

        fun startOnDisplay(activity: Activity, displayId: Int) {
            mParentActivity = null
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Log.d(TAG, "startOnDisplay parent ${activity.display?.displayId}, displayId=$displayId")
                if (activity.display?.displayId != displayId) {
                    mParentActivity = WeakReference(activity)
                }
            } else {
                val display = activity.windowManager.defaultDisplay
                Log.d(TAG, "startOnDisplay parent ${display?.displayId}, displayId=$displayId")
                if (display.displayId != displayId) {
                    mParentActivity = WeakReference(activity)
                }
            }
            activity.startActivity(
                Intent(activity, SecondDisplayActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                },
                ActivityOptions.makeBasic().apply {
                    setLaunchDisplayId(displayId)
                }.toBundle()
            )
        }
    }
}