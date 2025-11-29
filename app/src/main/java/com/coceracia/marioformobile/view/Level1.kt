package com.coceracia.marioformobile.view

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Intent
import android.content.res.Resources
import android.graphics.Rect
import android.graphics.drawable.AnimationDrawable
import android.media.MediaPlayer
import android.media.SoundPool
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.animation.LinearInterpolator
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.children
import androidx.lifecycle.lifecycleScope
import androidx.vectordrawable.graphics.drawable.Animatable2Compat
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.resource.gif.GifDrawable
import com.coceracia.marioformobile.R
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class Level1 : AppCompatActivity() {

    //VIEWS
    private lateinit var obstacles: List<View>
    private lateinit var enemies: List<View>
    private lateinit var coins: MutableList<View>
    private lateinit var player: ImageView

    //SOUNDS
    private lateinit var soundPool: SoundPool
    private var coinSound: Int? = null
    private var jumpSound: Int? = null
    private var dieSound: Int? = null
    private lateinit var soundtrack: MediaPlayer

    //MOVEMENT
    private var movRight = false
    private var movLeft = false
    private var movUp = false
    private var playerGoingDown = false
    private var canJump = true
    private var county = 0f

    //SYSTEM
    private var screenWidth: Int = 0 //lateinit
    private var screenHeight: Int = 0 //lateinit

    //GAME VALUES
    private var gameWon = false
    private var losed = false
    private var piranhaSleep = true
    private var coinsCollected = 0
    private val speed = 8f
    private var resourceLeft: Int = 0 //lateinit is a drawable
    private var resourceRight: Int = 0 //lateinit is a drawable
    private var anim: AnimationDrawable? = null

    private lateinit var cointext: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_level1)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val lay = findViewById<ConstraintLayout>(R.id.main)
        obstacles = getAllChildren(lay).filter { it.tag == "block" }
        enemies = getAllChildren(lay).filter { it.tag == "enemy" }
        coins = getAllChildren(lay).filter { it.tag == "coin" }.toMutableList()
        player = findViewById<ImageView>(R.id.mario)
        cointext = findViewById<TextView>(R.id.tvCoinSize)
        setupSounds()
        gamefunHandler()
    }

    override fun onStop() {
        super.onStop()
        soundtrack.pause()
    }

    override fun onPause() {
        super.onPause()
        soundtrack.pause()
    }

    override fun onResume() {
        super.onResume()
        soundtrack.start()
    }

    override fun onDestroy() {
        super.onDestroy()
        soundtrack.stop()
        soundtrack.release()
    }

    private fun setupSounds() {
        soundtrack = MediaPlayer.create(this, R.raw.mariosong)
        soundtrack.start()

        soundPool = SoundPool.Builder().setMaxStreams(5).build()
        coinSound = soundPool.load(this, R.raw.coin, 1)
        jumpSound = soundPool.load(this, R.raw.mario_jump, 1)
        dieSound = soundPool.load(this, R.raw.smb_mariodie, 1)
    }

    private fun gameOverDialog() {
        val dialogView = layoutInflater.inflate(R.layout.custom_card_view, null)
        val builder = AlertDialog.Builder(this)
        builder.setView(dialogView)
        val dialog = builder.create()
        dialog.setCancelable(false)

        val title = dialogView.findViewById<TextView>(R.id.tvAlertDialogTitle)
        title.text = "GAME OVER"
        val message = dialogView.findViewById<TextView>(R.id.tvAlertDialogMessage)
        message.text = "Oops! That didn’t go as planned. Ready for another run?"
        val totCoins = dialogView.findViewById<TextView>(R.id.tvTotalCoinsAlertDialog)
        totCoins.text = (coinsCollected / 2).toString()
        val button = dialogView.findViewById<MaterialButton>(R.id.mbAlertDialogButton)
        button.setOnClickListener {
            val intent = Intent(this, Level1::class.java)
            finish()
            startActivity(intent)
        }

        dialog.show()
    }

    private fun gameWonDialog() {
        val dialogView = layoutInflater.inflate(R.layout.custom_card_view, null)
        val builder = AlertDialog.Builder(this)
        builder.setView(dialogView)
        val dialog = builder.create()
        dialog.setCancelable(false)

        val title = dialogView.findViewById<TextView>(R.id.tvAlertDialogTitle)
        title.text = "YOU WON"
        val message = dialogView.findViewById<TextView>(R.id.tvAlertDialogMessage)
        message.text = "Well done! You collected all coins and cleared the stage!"
        val totCoins = dialogView.findViewById<TextView>(R.id.tvTotalCoinsAlertDialog)
        totCoins.text = (coinsCollected / 2).toString()
        val button = dialogView.findViewById<MaterialButton>(R.id.mbAlertDialogButton)
        button.setOnClickListener {
            val intent = Intent(this, Level1::class.java)
            finish()
            startActivity(intent)
        }

        dialog.show()
    }

    private fun gamefunHandler() {
        moveLeft()
        moveRight()
        moveUp()
        animateGoombas()

        resourceLeft = R.drawable.mariostaticright
        resourceRight = R.drawable.mariostaticright
        player.setImageResource(R.drawable.mariostaticright)

        screenWidth = Resources.getSystem().displayMetrics.widthPixels
        screenHeight = Resources.getSystem().displayMetrics.heightPixels

        val timerText = findViewById<TextView>(R.id.tvTimerText)
        coins.forEach { animateFloating(it) }

        val handler = Handler(Looper.getMainLooper())
        val funloop = object : Runnable {
            override fun run() {
                collisionHandler()
                movHandler()

                if (gameWon) {
                    soundtrack.stop()
                    gameWonDialog()
                    handler.removeCallbacks(this)
                    player.setImageResource(R.drawable.mariostaticright)
                    player.setBackgroundResource(0)
                    anim!!.stop()
                    return
                }

                if (losed) {
                    soundtrack.stop()
                    soundPool.play(dieSound!!, 1f, 1f, 0, 0, 1f)
                    gameOverDialog()
                    handler.removeCallbacks(this)
                    player.setImageResource(R.drawable.mariostaticright)
                    player.setBackgroundResource(0)
                    anim!!.stop()
                    return
                }

                timerText.text =
                    ((soundtrack.duration - soundtrack.currentPosition) / 1000).toString()


                if (coins.size == 0) {
                    gameWon = true
                }

                if (piranhaSleep) {
                    piranhaSleep = false
                    animatePiranha()
                }

                handler.postDelayed(this, 16)
            }
        }
        handler.post(funloop)
    }

    private fun collisionHandler() {
        val coin = isCollidingCoin()
        if (coin != null) {
            val parent = coin.parent as? ViewGroup
            parent?.removeView(coin)

            coins.remove(coin)
            if (coinSound != null) {
                soundPool.play(coinSound!!, 1f, 1f, 0, 0, 1f)
            }
            coinsCollected++
            cointext.text = (coinsCollected / 2).toString()
        }
        if (player.y >= screenHeight) {
            losed = true
        }
        if (isCollidingEnemy()) {
            losed = true
        }

    }

    private fun movHandler() {
        if (movRight && player.x <= (screenWidth - player.width)) {
            player.scaleX = 1f
            if (!(playerGoingDown || movUp)) {
                if (resourceRight == R.drawable.mariostaticright) {
                    resourceRight = R.drawable.mario_animation
                    player.setBackgroundResource(resourceRight)
                    player.setImageResource(0)
                    anim = player.background as AnimationDrawable
                }
                anim?.start()
            }
            if (!isCollidingRight()) {
                player.x += speed
            }
        } else if (!movRight && resourceRight == R.drawable.mario_animation) {
            resourceRight = R.drawable.mariostaticright
            player.setImageResource(resourceRight)
            player.setBackgroundResource(0)
            anim!!.stop()
        }

        if (movLeft && player.x >= 0) {
            player.scaleX = -1f
            if (!(playerGoingDown || movUp)) {
                if (resourceLeft == R.drawable.mariostaticright) {
                    resourceLeft = R.drawable.mario_animation
                    player.setBackgroundResource(resourceLeft)
                    player.setImageResource(0)
                    anim = player.background as AnimationDrawable
                }
            }
            anim?.start()
            if (!isCollidingLeft()) {
                player.x -= speed
            }
        } else if (!movLeft && resourceLeft == R.drawable.mario_animation) {
            resourceLeft = R.drawable.mariostaticright
            player.setImageResource(resourceLeft)
            player.setBackgroundResource(0)
            anim!!.stop()
        }

        if (isCollidingBot()) {
            canJump = true
        } else if (!movUp) {
            canJump = false
            player.y += speed
        }

        if (isCollidingTop()) {
            movUp = false
        }

        if (movUp) {
            anim?.stop()
            if (county == 240f) {
                movUp = false
                county = 0f
            } else {
                county += speed
                player.y -= speed
            }
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun moveLeft() {

        val btnLeft = findViewById<MaterialButton>(R.id.vMovLeft)
        btnLeft.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    movLeft = true
                    true
                }

                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    movLeft = false
                    true
                }
            }
            true
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun moveRight() {

        val btnRight = findViewById<MaterialButton>(R.id.vMovRight)
        btnRight.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    movRight = true
                    true
                }

                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    movRight = false
                    true
                }
            }
            true
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun moveUp() {
        val btnUp = findViewById<MaterialButton>(R.id.mbMovUp)
        btnUp.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    if (canJump) {
                        movUp = true
                        if (jumpSound != null) {
                            soundPool.play(jumpSound!!, 0.2f, 0.2f, 0, 0, 1f)
                        }
                    }
                    true
                }

                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    county = 0f
                    movUp = false
                    true
                }
            }
            true
        }
    }

    fun getRect(v: View): Rect {
        val rect = Rect()
        v.getHitRect(rect)
        return rect
    }

    fun isCollidingCoin(): View? {
        val p = getRect(player)
        coins.forEach { c ->
            if (Rect.intersects(p, getRect(c))) {
                return c
            }
        }
        return null
    }

    fun isCollidingEnemy(): Boolean {
        val p = getRect(player)
        return enemies.any { Rect.intersects(p, getRect(it)) }
    }

    fun isCollidingRight(): Boolean {
        val p = getRect(player)

        val nrect = Rect(
            p.right,
            p.top + 10,
            p.right + 8,
            p.bottom - 10
        )

        return obstacles.any { Rect.intersects(nrect, getRect(it)) }
    }

    fun isCollidingLeft(): Boolean {
        val p = getRect(player)
        val nrect = Rect(
            p.left - 8,   // un poco a la IZQUIERDA
            p.top + 10,
            p.left,       // borde izquierdo del player
            p.bottom - 10
        )
        return obstacles.any { obstacle ->
            Rect.intersects(nrect, getRect(obstacle))
        }
    }

    fun isCollidingBot(): Boolean {
        val p = getRect(player)

        val feet = Rect(
            p.left + 5,
            p.bottom,
            p.right - 5,
            p.bottom + 8
        )

        return obstacles.any { Rect.intersects(feet, getRect(it)) }
    }

    fun isCollidingTop(): Boolean {
        val p = getRect(player)

        val head = Rect(
            p.left + 5,
            p.top - 8,
            p.right - 5,
            p.top
        )

        return obstacles.any { Rect.intersects(head, getRect(it)) }
    }


    fun getAllChildren(view: View): MutableList<View> {
        val result = mutableListOf<View>()

        if (view !is ViewGroup) {
            result.add(view)
            return result
        }

        for (i in 0 until view.childCount) {
            val child = view.getChildAt(i)
            result.add(child)
            result.addAll(getAllChildren(child))
        }

        Log.d("r", result.toString())
        Log.d("magia", result.filter { it.tag == "block" }.toString())
        return result
    }

    fun animateFloating(view: View) {
        val anim = ObjectAnimator.ofFloat(
            view,
            "translationY",
            view.translationY,
            view.translationY - 15f,
            view.translationY
        )
        anim.duration = 1200
        anim.repeatCount = ValueAnimator.INFINITE
        anim.repeatMode = ValueAnimator.RESTART
        anim.start()
    }

    fun animatePiranha() {
        lifecycleScope.launch {
            val gifView = findViewById<ImageView>(R.id.ivPiranha)
            gifView.visibility = View.VISIBLE
            gifView.layoutParams.width = dpToPx(55)
            gifView.layoutParams.height = dpToPx(55)

            Glide.with(this@Level1)
                .asGif()
                .load(R.drawable.piranha600).diskCacheStrategy(DiskCacheStrategy.NONE)
                .skipMemoryCache(true)
                .into(gifView)
            delay(2120)
            Glide.with(this@Level1).clear(gifView)
            gifView.setImageDrawable(null)
            gifView.layoutParams.width = 0
            gifView.layoutParams.height = 0
            delay(3000)
            piranhaSleep = true

        }
    }

    fun animateGoombas() {
        val goomba1 = findViewById<ImageView>(R.id.ivGoomba1)
        Glide.with(this)
            .asGif()
            .load(R.drawable.goombaresized)
            .into(goomba1)

        goomba1.post {

            val maxRight = screenWidth - goomba1.width
            val distance = maxRight - goomba1.x

            val anim = ObjectAnimator.ofFloat(
                goomba1,
                "translationX",
                0f,
                distance,
                0f
            )

            anim.duration = 4000
            anim.interpolator = LinearInterpolator()
            anim.repeatCount = ValueAnimator.INFINITE
            anim.repeatMode = ValueAnimator.RESTART
            anim.start()
        }

        val goomba2 = findViewById<ImageView>(R.id.ivGoomba2)
        Glide.with(this)
            .asGif()
            .load(R.drawable.goombaresized)
            .into(goomba2)

        goomba2.post {
            val anim = ObjectAnimator.ofFloat(
                goomba2,
                "translationX",
                0f,
                -goomba2.x,
                0f
            )

            anim.duration = 8000
            anim.interpolator = LinearInterpolator()
            anim.repeatCount = ValueAnimator.INFINITE
            anim.repeatMode = ValueAnimator.RESTART
            anim.start()
        }
    }

    fun dpToPx(dp:Int):Int{
        return (dp * resources.displayMetrics.density).toInt()
    }
}