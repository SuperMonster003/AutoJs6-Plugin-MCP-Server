package io.github.supermonster003.autojs6.plugin.mcp.server.ui

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.widget.AbsListView
import android.widget.ActionMenuView
import android.widget.Button
import android.widget.CheckedTextView
import android.widget.EditText
import android.widget.Switch
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toolbar
import io.github.supermonster003.autojs6.plugin.mcp.server.R

/** Native widgets keep API 24 support and inherit Android accessibility/keyboard behavior. */
abstract class SettingsPageActivity : Activity() {
    private lateinit var pageAppearance: PageAppearance
    protected val appearance: HostAppearance get() = pageAppearance.current
    protected lateinit var content: LinearLayout
    protected lateinit var toolbar: Toolbar
    private var backButton: ImageButton? = null
    private var firstContentFocusable: View? = null
    private val colors get() = PageColors(appearance)
    protected val textColor get() = colors.text
    protected val secondary get() = colors.secondary
    protected val surface get() = colors.surface
    private val pageBackground get() = colors.pageBackground
    protected val controlColor get() = colors.control
    /** Text and icons on the app bar. */
    protected val toolbarForeground get() = colors.onPrimary
    private val controlStates get() = arrayOf(intArrayOf(-android.R.attr.state_enabled), intArrayOf(android.R.attr.state_checked), intArrayOf())
    private val selectionTint get() = ColorStateList(controlStates, intArrayOf(blend(surface, secondary, .3f), controlColor, secondary))

    override fun attachBaseContext(newBase: Context) {
        pageAppearance = PageAppearance(this, newBase)
        super.attachBaseContext(appearance.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(appearance.themeResource)
        super.onCreate(savedInstanceState)
        pageAppearance.created()
    }

    override fun onDestroy() {
        pageAppearance.destroyed()
        super.onDestroy()
    }

    protected fun appearanceChanged(): Boolean = pageAppearance.changed()

    protected fun page(titleText: String) {
        title = titleText
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(pageBackground)
        }
        toolbar = Toolbar(this).apply {
            title = titleText
            val foreground = toolbarForeground
            setTitleTextColor(foreground)
            setBackgroundColor(appearance.primary)
            navigationIcon = getDrawable(R.drawable.ic_settings_back)?.mutate()?.apply { setTint(foreground) }
            navigationContentDescription = getString(R.string.settings_back)
            setNavigationOnClickListener { finish() }
            // The Material toolbar style blocks keyboard focus on touch screens and forms its own
            // navigation cluster; one plain Tab cycle should reach the back button and the page.
            touchscreenBlocksFocus = false
            if (Build.VERSION.SDK_INT >= 26) isKeyboardNavigationCluster = false
        }
        backButton = (0 until toolbar.childCount).map(toolbar::getChildAt).filterIsInstance<ImageButton>().firstOrNull()?.apply { id = View.generateViewId() }
        // Edge-to-edge windows (enforced from target SDK 35) ignore statusBarColor; the app bar
        // takes the status bar inset itself so the theme color reaches under the status bar.
        val appBar = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(appearance.primary)
            addView(toolbar, LinearLayout.LayoutParams(-1, -2))
        }
        root.addView(appBar, LinearLayout.LayoutParams(-1, -2))
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(8), dp(16), dp(24)) }
        root.addView(ScrollView(this).apply { isFillViewport = true; addView(content) }, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
        @Suppress("DEPRECATION")
        window.statusBarColor = appearance.primary
        @Suppress("DEPRECATION")
        window.navigationBarColor = if (Build.VERSION.SDK_INT < 26) 0xff141414.toInt() else pageBackground
        val lightStatus = colors.lightPrimary
        if (Build.VERSION.SDK_INT >= 30) {
            val flags = (if (lightStatus) WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS else 0) or
                (if (!appearance.dark) WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS else 0)
            window.insetsController?.setSystemBarsAppearance(flags,
                WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS)
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (if (lightStatus) View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR else 0) or
                (if (Build.VERSION.SDK_INT >= 26 && !appearance.dark) View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR else 0)
        }
        root.setOnApplyWindowInsetsListener { view, insets ->
            val (left, top, right, bottom) = if (Build.VERSION.SDK_INT >= 30) {
                insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout()).let { listOf(it.left, it.top, it.right, it.bottom) }
            } else {
                @Suppress("DEPRECATION")
                listOf(insets.systemWindowInsetLeft, insets.systemWindowInsetTop, insets.systemWindowInsetRight, insets.systemWindowInsetBottom)
            }
            view.setPadding(left, 0, right, bottom)
            appBar.setPadding(0, top, 0, 0)
            insets
        }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        // Close the Tab cycle explicitly: Android 7 sorts focusables by screen position, so content
        // scrolled above the toolbar would otherwise win the wrap-around and hide the back button.
        val back = backButton ?: return
        val focusables = ArrayList<View>().also { content.addFocusables(it, View.FOCUS_FORWARD, View.FOCUSABLES_ALL) }
        val first = focusables.firstOrNull() ?: return
        val last = focusables.last()
        if (first.id == View.NO_ID) first.id = View.generateViewId()
        firstContentFocusable = first
        last.nextFocusForwardId = back.id
        linkToolbarFocus()
    }

    /**
     * Tab goes from the back button to the overflow button when the toolbar shows one, then to the page. Call it again
     * after a menu item turns visible or hidden, since the toolbar adds or removes its overflow button then.
     */
    protected fun linkToolbarFocus() {
        val back = backButton ?: return
        val first = firstContentFocusable ?: return
        val overflow = (0 until toolbar.childCount).map(toolbar::getChildAt).filterIsInstance<ActionMenuView>()
            .flatMap { menu -> (0 until menu.childCount).map(menu::getChildAt) }
            .firstOrNull { it is ImageButton && it.visibility == View.VISIBLE }
        if (overflow == null) {
            back.nextFocusForwardId = first.id
            return
        }
        if (overflow.id == View.NO_ID) overflow.id = View.generateViewId()
        back.nextFocusForwardId = overflow.id
        overflow.nextFocusForwardId = first.id
    }

    protected fun card(titleId: Int): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(16), dp(12), dp(16), dp(12))
        background = GradientDrawable().apply { setColor(surface); cornerRadius = dp(16).toFloat() }
        content.addView(this, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) })
        label(getString(titleId), this, 19f).apply {
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(controlColor)
            if (Build.VERSION.SDK_INT >= 28) isAccessibilityHeading = true
        }
    }

    protected fun label(value: CharSequence, parent: LinearLayout, size: Float = 15f): TextView = TextView(this).apply {
        text = value; textSize = size; setTextColor(textColor)
        gravity = Gravity.START
        setPadding(0, dp(6), 0, dp(6))
        parent.addView(this, LinearLayout.LayoutParams(-1, -2))
    }

    protected fun button(titleId: Int, parent: LinearLayout, action: () -> Unit): Button = Button(this).apply {
        setText(titleId); isAllCaps = false; minHeight = dp(48)
        setTextColor(ColorStateList(arrayOf(intArrayOf(android.R.attr.state_enabled), intArrayOf()), intArrayOf(controlColor, secondary)))
        backgroundTintList = ColorStateList(arrayOf(intArrayOf(android.R.attr.state_enabled), intArrayOf()),
            intArrayOf(colors.controlContainer, blend(surface, secondary, .06f)))
        (background as? RippleDrawable)?.setColor(ColorStateList.valueOf(blend(surface, controlColor, .25f)))
        setOnClickListener { action() }
        parent.addView(this, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(4) })
    }

    protected fun tintSwitch(view: Switch) {
        view.thumbTintList = selectionTint
        view.trackTintList = ColorStateList(controlStates, intArrayOf(blend(surface, secondary, .12f),
            blend(surface, controlColor, .4f), blend(surface, secondary, .25f)))
    }

    protected fun AlertDialog.Builder.showThemed(): AlertDialog = create().also { it.show(); applyDialogTheme(it) }

    protected fun applyDialogTheme(dialog: AlertDialog) {
        listOf(AlertDialog.BUTTON_POSITIVE, AlertDialog.BUTTON_NEGATIVE, AlertDialog.BUTTON_NEUTRAL).forEach { id ->
            dialog.getButton(id)?.setTextColor(controlColor)
        }
        val decor = dialog.window?.decorView ?: return
        fun tint(view: View) {
            when (view) {
                is CheckedTextView -> view.checkMarkTintList = selectionTint
                is EditText -> {
                    view.setTextColor(textColor)
                    view.setHintTextColor(secondary)
                    view.highlightColor = (controlColor and 0x00ffffff) or 0x55000000
                    view.backgroundTintList = ColorStateList(arrayOf(intArrayOf(android.R.attr.state_focused), intArrayOf()), intArrayOf(controlColor, secondary))
                    if (Build.VERSION.SDK_INT >= 29) {
                        view.textCursorDrawable = view.textCursorDrawable?.mutate()?.apply { setTint(controlColor) }
                        view.textSelectHandle?.mutate()?.setTint(controlColor)
                        view.textSelectHandleLeft?.mutate()?.setTint(controlColor)
                        view.textSelectHandleRight?.mutate()?.setTint(controlColor)
                    }
                }
            }
            if (view is ViewGroup) (0 until view.childCount).forEach { tint(view.getChildAt(it)) }
        }
        decor.post { tint(decor) }
        dialog.listView?.setOnScrollListener(object : AbsListView.OnScrollListener {
            override fun onScrollStateChanged(view: AbsListView?, state: Int) = Unit
            override fun onScroll(view: AbsListView?, first: Int, count: Int, total: Int) { view?.let(::tint) }
        })
    }

    private fun blend(background: Int, foreground: Int, amount: Float): Int = PageColors.blend(background, foreground, amount)

    protected fun dp(value: Int): Int = (value * resources.displayMetrics.density + .5f).toInt()
}
