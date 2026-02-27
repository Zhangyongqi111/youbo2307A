package com.sanzu.youbo_2307a.ui

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.WindowManager
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.animation.doOnEnd
import androidx.core.content.ContextCompat
import com.sanzu.youbo_2307a.MainActivity
import com.sanzu.youbo_2307a.R
import com.sanzu.youbo_2307a.databinding.ActivitySplashBinding
import java.util.Random

/**
 * 炫酷倒计时欢迎页
 */
class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding
    private var countdown = 5
    private val handler = Handler(Looper.getMainLooper())
    private val random = Random()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 全屏沉浸式
        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )
        
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupUI()
        startAnimations()
        startCountdown()
    }

    private fun setupUI() {
        // 设置初始倒计时文本
        binding.tvCountdown.text = countdown.toString()
        
        // 应用渐变背景
        binding.root.setBackgroundResource(R.drawable.gradient_background)
    }

    private fun startAnimations() {
        // 标题入场动画
        animateTitleEntrance()
        
        // Logo缩放动画
        animateLogo()
        
        // 粒子效果启动
        startParticleEffect()
        
        // 彩虹文字效果
        startRainbowTextAnimation()
    }

    private fun animateTitleEntrance() {
        binding.tvAppName.apply {
            alpha = 0f
            scaleX = 0.5f
            scaleY = 0.5f
            
            animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(1500)
                .setInterpolator(AccelerateDecelerateInterpolator())
                .start()
        }
    }

    private fun animateLogo() {
        binding.ivLogo.apply {
            alpha = 0f
            rotation = -180f
            
            animate()
                .alpha(1f)
                .rotation(0f)
                .setDuration(2000)
                .setInterpolator(AccelerateDecelerateInterpolator())
                .start()
        }
    }

    private fun startParticleEffect() {
        // 这里可以添加粒子效果库的调用
        // 由于是示例，我们用简单的视图动画模拟
        for (i in 0..10) {
            handler.postDelayed({
                createFloatingElement()
            }, (i * 200).toLong())
        }
    }

    private fun createFloatingElement() {
        val particle = TextView(this).apply {
            text = "✨"
            textSize = 24f
            setTextColor(Color.WHITE)
            alpha = 0f
        }
        
        binding.container.addView(particle)
        
        // 随机位置
        val screenWidth = resources.displayMetrics.widthPixels
        val screenHeight = resources.displayMetrics.heightPixels
        
        particle.x = random.nextInt(screenWidth).toFloat()
        particle.y = screenHeight.toFloat()
        
        // 浮动动画
        particle.animate()
            .alpha(1f)
            .translationY(-screenHeight / 2f)
            .setDuration(3000)
            .setListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    binding.container.removeView(particle)
                }
            })
            .start()
    }

    private fun startRainbowTextAnimation() {
        val rainbowColors = intArrayOf(
            Color.RED, Color.MAGENTA, Color.BLUE, 
            Color.CYAN, Color.GREEN, Color.YELLOW, Color.RED
        )
        
        var colorIndex = 0
        val colorAnimator = ValueAnimator.ofFloat(0f, 1f)
        colorAnimator.duration = 2000
        colorAnimator.repeatCount = ValueAnimator.INFINITE
        colorAnimator.addUpdateListener { animator ->
            val fraction = animator.animatedFraction
            val color = blendColors(
                rainbowColors[colorIndex], 
                rainbowColors[(colorIndex + 1) % rainbowColors.size], 
                fraction
            )
            binding.tvAppName.setTextColor(color)
            
            if (fraction >= 1f) {
                colorIndex = (colorIndex + 1) % (rainbowColors.size - 1)
            }
        }
        colorAnimator.start()
    }

    private fun blendColors(color1: Int, color2: Int, ratio: Float): Int {
        val inverseRatio = 1f - ratio
        val r = Color.red(color1) * inverseRatio + Color.red(color2) * ratio
        val g = Color.green(color1) * inverseRatio + Color.green(color2) * ratio
        val b = Color.blue(color1) * inverseRatio + Color.blue(color2) * ratio
        return Color.rgb(r.toInt(), g.toInt(), b.toInt())
    }

    private fun startCountdown() {
        val runnable = object : Runnable {
            override fun run() {
                if (countdown > 0) {
                    updateCountdownDisplay()
                    countdown--
                    handler.postDelayed(this, 1000)
                } else {
                    goToMainActivity()
                }
            }
        }
        handler.postDelayed(runnable, 1000)
    }

    private fun updateCountdownDisplay() {
        binding.tvCountdown.apply {
            text = countdown.toString()
            
            // 数字跳动动画
            scaleX = 1.5f
            scaleY = 1.5f
            alpha = 0.7f
            
            animate()
                .scaleX(1f)
                .scaleY(1f)
                .alpha(1f)
                .setDuration(300)
                .start()
                
            // 颜色闪烁
            setTextColor(getRandomBrightColor())
        }
    }

    private fun getRandomBrightColor(): Int {
        val colors = intArrayOf(
            Color.parseColor("#FF6B6B"), // 红色
            Color.parseColor("#4ECDC4"), // 青色
            Color.parseColor("#45B7D1"), // 蓝色
            Color.parseColor("#FFBE0B"), // 黄色
            Color.parseColor("#FB5607"), // 橙色
            Color.parseColor("#8338EC")  // 紫色
        )
        return colors[random.nextInt(colors.size)]
    }

    private fun goToMainActivity() {
        // 结束动画
        binding.root.animate()
            .alpha(0f)
            .setDuration(500)
            .setListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    val intent = Intent(this@SplashActivity, MainActivity::class.java)
                    startActivity(intent)
                    finish()
                    
                    // 添加转场动画
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                }
            })
            .start()
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
    }
}