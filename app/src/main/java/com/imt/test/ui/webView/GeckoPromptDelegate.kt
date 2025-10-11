package com.imt.test.ui.webView

import android.app.Activity
import android.app.AlertDialog
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import org.mozilla.geckoview.GeckoResult
import org.mozilla.geckoview.GeckoSession

//https://searchfox.org/mozilla-central/source/mobile/android/geckoview_example/src/main/java/org/mozilla/geckoview_example/BasicGeckoViewPrompt.java
class GeckoPromptDelegate(private val activity: Activity) : GeckoSession.PromptDelegate {
    private inner class ModifiableChoice(val choice: GeckoSession.PromptDelegate.ChoicePrompt.Choice) {
        var modifiableSelected: Boolean = choice.selected
        var modifiableLabel: String = choice.label

    }

    private fun addChoiceItems(
        type: Int,
        list: ArrayAdapter<ModifiableChoice?>,
        items: Array<GeckoSession.PromptDelegate.ChoicePrompt.Choice>,
        indent: String?
    ) {
        if (type == GeckoSession.PromptDelegate.ChoicePrompt.Type.MENU) {
            for (item in items) {
                list.add(ModifiableChoice(item))
            }
            return
        }
        for (item in items) {
            val modItem = ModifiableChoice(item)
            val children = item.items
            if (indent != null && children == null) {
                modItem.modifiableLabel = indent + modItem.modifiableLabel
            }
            list.add(modItem)
            if (children != null) {
                val newIndent: String? =
                    if (type == GeckoSession.PromptDelegate.ChoicePrompt.Type.SINGLE || type == GeckoSession.PromptDelegate.ChoicePrompt.Type.MULTIPLE) {
                        if (indent != null) indent + '\t' else "\t"
                    } else {
                        null
                    }
                addChoiceItems(type, list, children, newIndent)
            }
        }
    }

    private fun getViewPadding(builder: AlertDialog.Builder): Int {
        val attr = builder
            .context
            .obtainStyledAttributes(intArrayOf(android.R.attr.listPreferredItemPaddingLeft))
        val padding = attr.getDimensionPixelSize(0, 1)
        attr.recycle()
        return padding
    }

    private fun addStandardLayout(
        builder: AlertDialog.Builder, title: String?, msg: String?
    ): LinearLayout {
        val scrollView = ScrollView(builder.context)
        val container = LinearLayout(builder.context)
        val horizontalPadding = getViewPadding(builder)
        val verticalPadding = if (msg.isNullOrEmpty()) horizontalPadding else 0
        container.orientation = LinearLayout.VERTICAL
        container.setPadding( /* left */
            horizontalPadding,  /* top */verticalPadding,  /* right */
            horizontalPadding,  /* bottom */verticalPadding
        )
        scrollView.addView(container)
        builder.setTitle(title).setMessage(msg).setView(scrollView)
        return container
    }

    private fun createStandardDialog(
        builder: AlertDialog.Builder,
        prompt: GeckoSession.PromptDelegate.BasePrompt,
        response: GeckoResult<GeckoSession.PromptDelegate.PromptResponse>
    ): AlertDialog {
        val dialog = builder.create()
        dialog.setOnDismissListener {
            if (!prompt.isComplete) {
                response.complete(prompt.dismiss())
            }
        }
        return dialog
    }

    private fun onChoicePromptImpl(
        session: GeckoSession,
        title: String?,
        message: String?,
        type: Int,
        choices: Array<GeckoSession.PromptDelegate.ChoicePrompt.Choice>,
        prompt: GeckoSession.PromptDelegate.ChoicePrompt,
        res: GeckoResult<GeckoSession.PromptDelegate.PromptResponse>
    ) {
        val builder = AlertDialog.Builder(activity)
        addStandardLayout(builder, title, message)
        val list = ListView(builder.context)
        if (type == GeckoSession.PromptDelegate.ChoicePrompt.Type.MULTIPLE) {
            list.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE)
        }
        val adapter: ArrayAdapter<ModifiableChoice?> = object : ArrayAdapter<ModifiableChoice?>(
            builder.context, android.R.layout.simple_list_item_1
        ) {
            private val TYPE_MENU_ITEM = 0
            private val TYPE_MENU_CHECK = 1
            private val TYPE_SEPARATOR = 2
            private val TYPE_GROUP = 3
            private val TYPE_SINGLE = 4
            private val TYPE_MULTIPLE = 5
            private val TYPE_COUNT = 6
            private var mInflater: LayoutInflater? = null
            private var mSeparator: View? = null
            override fun getViewTypeCount(): Int {
                return TYPE_COUNT
            }

            override fun getItemViewType(position: Int): Int {
                val item = getItem(position)
                return if (item!!.choice.separator) {
                    TYPE_SEPARATOR
                } else if (type == GeckoSession.PromptDelegate.ChoicePrompt.Type.MENU) {
                    if (item.modifiableSelected) TYPE_MENU_CHECK else TYPE_MENU_ITEM
                } else if (item.choice.items != null) {
                    TYPE_GROUP
                } else if (type == GeckoSession.PromptDelegate.ChoicePrompt.Type.SINGLE) {
                    TYPE_SINGLE
                } else if (type == GeckoSession.PromptDelegate.ChoicePrompt.Type.MULTIPLE) {
                    TYPE_MULTIPLE
                } else {
                    throw UnsupportedOperationException()
                }
            }

            override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                return super.getDropDownView(position, convertView, parent)
            }

            override fun isEnabled(position: Int): Boolean {
                val item = getItem(position)
                return (!item!!.choice.separator
                        && !item.choice.disabled
                        && (type != GeckoSession.PromptDelegate.ChoicePrompt.Type.SINGLE && type != GeckoSession.PromptDelegate.ChoicePrompt.Type.MULTIPLE
                        || item.choice.items == null))
            }

            override fun getView(position: Int, view: View?, parent: ViewGroup): View {
                var mView = view
                val itemType = getItemViewType(position)
                val layoutId: Int
                when (itemType) {
                    TYPE_SEPARATOR -> {
                        if (mSeparator == null) {
                            mSeparator = View(context)
                            mSeparator!!.setLayoutParams(
                                AbsListView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 2, itemType)
                            )
                            val attr = context.obtainStyledAttributes(intArrayOf(android.R.attr.listDivider))
                            mSeparator!!.setBackgroundResource(attr.getResourceId(0, 0))
                            attr.recycle()
                        }
                        return mSeparator!!
                    }

                    TYPE_MENU_ITEM -> {
                        layoutId = android.R.layout.simple_list_item_1
                    }

                    TYPE_MENU_CHECK -> {
                        layoutId = android.R.layout.simple_list_item_checked
                    }

                    TYPE_GROUP -> {
                        layoutId = android.R.layout.preference_category
                    }

                    TYPE_SINGLE -> {
                        layoutId = android.R.layout.simple_list_item_single_choice
                    }

                    TYPE_MULTIPLE -> {
                        layoutId = android.R.layout.simple_list_item_multiple_choice
                    }

                    else -> {
                        throw UnsupportedOperationException()
                    }
                }
                if (mView == null) {
                    if (mInflater == null) {
                        mInflater = LayoutInflater.from(builder.context)
                    }
                    mView = mInflater!!.inflate(layoutId, parent, false)
                }
                val item = getItem(position)
                val text = mView as TextView?
                text!!.setEnabled(!item!!.choice.disabled)
                text.text = item.modifiableLabel
                if (mView is CheckedTextView) {
                    val selected = item.modifiableSelected
                    if (itemType == TYPE_MULTIPLE) {
                        list.setItemChecked(position, selected)
                    } else {
                        mView.isChecked = selected
                    }
                }
                return mView!!
            }
        }
        addChoiceItems(type, adapter, choices,  /* indent */null)
        list.setAdapter(adapter)
        builder.setView(list)
        val dialog: AlertDialog
        when (type) {
            GeckoSession.PromptDelegate.ChoicePrompt.Type.SINGLE, GeckoSession.PromptDelegate.ChoicePrompt.Type.MENU -> {
                dialog = createStandardDialog(builder, prompt, res)
                list.onItemClickListener = AdapterView.OnItemClickListener { _, _, position, _ ->
                    val item = adapter.getItem(position)
                    if (type == GeckoSession.PromptDelegate.ChoicePrompt.Type.MENU) {
                        val children = item!!.choice.items
                        if (children != null) {
                            // Show sub-menu.
                            dialog.setOnDismissListener(null)
                            dialog.dismiss()
                            onChoicePromptImpl(
                                session, item.modifiableLabel,  /* msg */null, type, children, prompt, res
                            )
                            return@OnItemClickListener
                        }
                    }
                    res.complete(prompt.confirm(item!!.choice))
                    dialog.dismiss()
                }
            }

            GeckoSession.PromptDelegate.ChoicePrompt.Type.MULTIPLE -> {
                list.onItemClickListener = AdapterView.OnItemClickListener { _, v, position, _ ->
                    val item = adapter.getItem(position)
                    item!!.modifiableSelected = (v as CheckedTextView).isChecked
                }
                builder
                    .setNegativeButton(android.R.string.cancel,  /* listener */null)
                    .setPositiveButton(
                        android.R.string.ok
                    ) { _, _ ->
                        val len = adapter.count
                        val items = ArrayList<String>(len)
                        for (i in 0 until len) {
                            val item = adapter.getItem(i)
                            if (item!!.modifiableSelected) {
                                items.add(item.choice.id)
                            }
                        }
                        res.complete(prompt.confirm(items.toTypedArray<String>()))
                    }
                dialog = createStandardDialog(builder, prompt, res)
            }

            else -> {
                throw UnsupportedOperationException()
            }
        }
        dialog.show()
        prompt.delegate = object : GeckoSession.PromptDelegate.PromptInstanceDelegate {
            override fun onPromptDismiss(prompt: GeckoSession.PromptDelegate.BasePrompt) {
                dialog.dismiss()
            }

//            override fun onPromptUpdate(prompt: GeckoSession.PromptDelegate.BasePrompt) {
//                dialog.setOnDismissListener(null)
//                dialog.dismiss()
//                val newPrompt = prompt as GeckoSession.PromptDelegate.ChoicePrompt
//                onChoicePromptImpl(
//                    session,
//                    newPrompt.title,
//                    newPrompt.message,
//                    newPrompt.type,
//                    newPrompt.choices,
//                    newPrompt,
//                    res
//                )
//            }
        }
    }

    override fun onChoicePrompt(
        session: GeckoSession, prompt: GeckoSession.PromptDelegate.ChoicePrompt
    ): GeckoResult<GeckoSession.PromptDelegate.PromptResponse> {
        val res = GeckoResult<GeckoSession.PromptDelegate.PromptResponse>()
        onChoicePromptImpl(
            session, prompt.title, prompt.message, prompt.type, prompt.choices, prompt, res
        )
        return res
    }
}