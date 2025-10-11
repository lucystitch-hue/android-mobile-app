package com.imt.test.ui.favourite

import android.app.Dialog
import android.content.DialogInterface
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.text.Spannable
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.view.View
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.ImageView
import androidx.core.content.res.ResourcesCompat
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.DialogFragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.imt.test.R
import com.imt.test.common.extension.gone
import com.imt.test.common.util.FavAction
import com.imt.test.common.util.SearchType
import com.imt.test.common.util.blockUi
import com.imt.test.common.util.navigateSafely
import com.imt.test.databinding.FragmentDialogDeleteTicketBinding
import com.imt.test.databinding.FragmentDialogFavouriteActionBinding
import com.imt.test.databinding.FragmentDialogOverlimitFavBinding
import com.imt.test.ui.favourite.search.horse.FavouriteSearchResultFragmentDirections
import com.imt.test.ui.favourite.search.jockey.FavouriteSearchJockeyResultFragmentDirections
import com.imt.test.ui.webView.WebViewFragmentDirections

const val REQUEST_KEY = "request_key"
const val ALLOW_TOUCH = "allow_touch"

class FavouriteActionDialogFragment : DialogFragment() {
    private lateinit var binding: FragmentDialogFavouriteActionBinding

    companion object {
        private const val TYPE_ACTION = "fav_type_action"
        const val ACTION_TYPE = "action_type"
        const val ITEM_ID = "item_id"
        const val NAME = "name"
        const val URL = "url"
        fun newInstance(
            favTypeAction: Int,
            itemId: String = "",
            name: String,
            url: String = ""
        ): FavouriteActionDialogFragment {
            val frag = FavouriteActionDialogFragment()
            val args = Bundle()
            args.putInt(TYPE_ACTION, favTypeAction)
            args.putString(ITEM_ID, itemId)
            args.putString(NAME, name)
            args.putString(URL, url)
            frag.arguments = args
            frag.isCancelable = false
            return frag
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        binding = FragmentDialogFavouriteActionBinding.inflate(layoutInflater)
        val typeAction = arguments?.getInt(TYPE_ACTION) ?: 0
        val itemId = arguments?.getString(ITEM_ID) ?: ""
        val name = arguments?.getString(NAME) ?: ""
        val url = arguments?.getString(URL) ?: ""
        val builder = MaterialAlertDialogBuilder(requireContext())
        builder.setView(binding.root)
        val dialog = builder.create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        binding.btFavLater.setOnClickListener {
            dismiss()
            requireActivity().blockUi(false)
            parentFragmentManager.setFragmentResult(ALLOW_TOUCH, bundleOf(ALLOW_TOUCH to true))
        }
        setUpIconText(typeAction, itemId, name, url)
        return dialog
    }

    private fun setUpIconText(typeAction: Int, itemId: String, name: String, url: String) {
        when (typeAction) {
            FavAction.JOCKEY_ADD.value -> {
                binding.ivFav.setImageDrawable(ResourcesCompat.getDrawable(resources, R.drawable.ic_jockey_fav, null))
                binding.ivFav.setColorFilter(resources.getColor(R.color.image_disable_tint, null))
                binding.tvFav.text = getString(R.string.text_favourite_add_jockey).replace("Sample Jockey", name)
                binding.btFavNext.apply {
                    text = getString(R.string.register)
                    setOnClickListener {
                        parentFragmentManager.setFragmentResult(
                            REQUEST_KEY,
                            bundleOf(
                                ACTION_TYPE to FavAction.JOCKEY_ADD.value,
                                ITEM_ID to itemId,
                                NAME to name
                            )
                        )
                        dismiss()
                    }
                }
                binding.btFavLater.text = getString(R.string.stop)
            }

            FavAction.JOCKEY_DELETE.value -> {
                binding.ivFav.setImageDrawable(ResourcesCompat.getDrawable(resources, R.drawable.ic_jockey_fav, null))
                binding.ivFav.setColorFilter(resources.getColor(R.color.dark_orange, null))
                binding.tvFav.text = getString(R.string.text_favourite_remove_jockey).replace("Sample Jockey", name)
                binding.btFavNext.setOnClickListener {
                    parentFragmentManager.setFragmentResult(
                        REQUEST_KEY,
                        bundleOf(
                            ACTION_TYPE to FavAction.JOCKEY_DELETE.value, ITEM_ID to itemId, NAME to name

                        )
                    )
                    dismiss()
                }
                binding.btFavLater.text = getString(R.string.stop)
            }

            FavAction.HORSE_ADD.value -> {
                binding.ivFav.setImageDrawable(ResourcesCompat.getDrawable(resources, R.drawable.ic_horse_fav, null))
                binding.ivFav.setColorFilter(resources.getColor(R.color.image_disable_tint, null))
                binding.tvFav.text = getString(R.string.text_favourite_add_horse).replace("Sample Horse", name)
                binding.btFavNext.apply {
                    text = getString(R.string.register)
                    setOnClickListener {
                        parentFragmentManager.setFragmentResult(
                            REQUEST_KEY,
                            bundleOf(
                                ACTION_TYPE to FavAction.HORSE_ADD.value, ITEM_ID to itemId, NAME to name

                            )
                        )
                        dismiss()
                    }
                }
                binding.btFavLater.text = getString(R.string.stop)
            }

            FavAction.HORSE_DELETE.value -> {
                binding.ivFav.setImageDrawable(ResourcesCompat.getDrawable(resources, R.drawable.ic_horse_fav, null))
                binding.ivFav.setColorFilter(resources.getColor(R.color.dark_orange, null))
                binding.tvFav.text = getString(R.string.text_favourite_remove_horse).replace("Sample Horse", name)
                binding.btFavNext.setOnClickListener {
                    parentFragmentManager.setFragmentResult(
                        REQUEST_KEY,
                        bundleOf(
                            ACTION_TYPE to FavAction.HORSE_DELETE.value, ITEM_ID to itemId, NAME to name
                        )
                    )
                    dismiss()
                }
                binding.btFavLater.text = getString(R.string.stop)
            }

            FavAction.JOCKEY_DELETE_FAV_PAGE.value -> {
                binding.ivFav.setImageDrawable(ResourcesCompat.getDrawable(resources, R.drawable.ic_jockey_fav, null))
                binding.ivFav.setColorFilter(resources.getColor(R.color.dark_orange, null))
                binding.tvFav.text = getString(R.string.text_favourite_remove_jockey).replace("Sample Jockey", name)
                binding.btFavLater.text = getString(R.string.stop)
                binding.btFavNext.setOnClickListener {
                    parentFragmentManager.setFragmentResult(
                        REQUEST_KEY,
                        bundleOf(
                            ACTION_TYPE to FavAction.JOCKEY_DELETE_FAV_PAGE.value, ITEM_ID to itemId, NAME to name
                        )
                    )
                    dismiss()
                }
                binding.btFavLater.text = getString(R.string.stop)
            }

            FavAction.JOCKEY_DELETE_FAV_PAGE_SUCCESS.value -> {
                binding.ivFav.setImageDrawable(ResourcesCompat.getDrawable(resources, R.drawable.ic_jockey_fav, null))
                binding.ivFav.setColorFilter(resources.getColor(R.color.image_disable_tint, null))
                binding.tvFav.text = getString(R.string.text_favourite_remove_jockey_success).replace("Sample Jockey", name)
                binding.btFavNext.isVisible = false
            }

            FavAction.HORSE_DELETE_FAV_PAGE.value -> {
                binding.ivFav.setImageDrawable(ResourcesCompat.getDrawable(resources, R.drawable.ic_horse_fav, null))
                binding.ivFav.setColorFilter(resources.getColor(R.color.dark_orange, null))
                binding.tvFav.text = getString(R.string.text_favourite_remove_horse).replace("Sample Horse", name)
                binding.btFavNext.setOnClickListener {
                    parentFragmentManager.setFragmentResult(
                        REQUEST_KEY,
                        bundleOf(
                            ACTION_TYPE to FavAction.HORSE_DELETE_FAV_PAGE.value, ITEM_ID to itemId, NAME to name
                        )
                    )
                    dismiss()
                }
                binding.btFavLater.text = getString(R.string.stop)
            }

            FavAction.HORSE_DELETE_FAV_PAGE_SUCCESS.value -> {
                binding.ivFav.setImageDrawable(ResourcesCompat.getDrawable(resources, R.drawable.ic_horse_fav, null))
                binding.ivFav.setColorFilter(resources.getColor(R.color.image_disable_tint, null))
                binding.tvFav.text =
                    getString(R.string.text_favourite_remove_horse_success).replace("Sample Horse", name)
                binding.btFavNext.isVisible = false
            }

            FavAction.JOCKEY_ADD_SEARCH_PAGE.value -> {
                binding.ivFav.setImageDrawable(ResourcesCompat.getDrawable(resources, R.drawable.ic_jockey_fav, null))
                binding.ivFav.setColorFilter(resources.getColor(R.color.image_disable_tint, null))
                binding.tvFav.text =
                    getString(R.string.text_favourite_add_jockey_search_page).replace("Sample Jockey", name)
                binding.btFavNavigate.apply {
                    text = getString(R.string.button_favourite_view_jockey_detail)
                    visibility = View.VISIBLE
                    setOnClickListener {
                        findNavController().navigateSafely(
                            FavouriteSearchJockeyResultFragmentDirections.actionFavouriteSearchJockeyResultFragmentToWebViewFragment(
                                link = url,
                                shouldUsePost = true
                            )
                        )
                        dismiss()
                    }
                }
                binding.btFavNext.apply {
                    text = getString(R.string.register)
                    setOnClickListener {
                        parentFragmentManager.setFragmentResult(
                            REQUEST_KEY,
                            bundleOf(
                                ACTION_TYPE to FavAction.JOCKEY_ADD_SEARCH_PAGE.value, ITEM_ID to itemId, NAME to name
                            )
                        )
                        dismiss()
                    }
                }
                binding.btFavLater.text = getString(R.string.stop)
            }

            FavAction.HORSE_ADD_SEARCH_PAGE.value -> {
                binding.ivFav.setImageDrawable(ResourcesCompat.getDrawable(resources, R.drawable.ic_horse_fav, null))
                binding.ivFav.setColorFilter(resources.getColor(R.color.image_disable_tint, null))
                binding.tvFav.text =
                    getString(R.string.text_favourite_add_horse_search_page).replace("Sample Horse", name)
                binding.btFavNext.text = getString(R.string.register)
                binding.btFavNavigate.apply {
                    text = getString(R.string.button_favourite_view_horse_detail)
                    visibility = View.VISIBLE
                    setOnClickListener {
                        findNavController().navigateSafely(
                            FavouriteSearchResultFragmentDirections.actionFavouriteSearchResultFragmentToWebViewFragment(
                                link = url,
                                shouldUsePost = true
                            )
                        )
                        dismiss()
                    }
                }
                binding.btFavNext.apply {
                    text = getString(R.string.register)
                    setOnClickListener {
                        dismiss()
                        parentFragmentManager.setFragmentResult(
                            REQUEST_KEY,
                            bundleOf(
                                ACTION_TYPE to FavAction.HORSE_ADD_SEARCH_PAGE.value,
                                ITEM_ID to itemId,
                                NAME to name
                            )
                        )
                    }
                }
                binding.btFavLater.text = getString(R.string.stop)
            }
        }
    }
}

class ResultChangeFavouriteDialogFragment : DialogFragment() {
    private lateinit var binding: FragmentDialogFavouriteActionBinding

    companion object {
        private const val TYPE_ACTION = "fav_type_action"
        const val ITEM_ID = "item_id"
        const val INDEX = "idx"
        const val NAME = "name"
        const val URL = "url"
        fun newInstance(
            favTypeAction: Int,
            itemId: String,
            name: String,
            url: String = ""
        ): ResultChangeFavouriteDialogFragment {
            val frag = ResultChangeFavouriteDialogFragment()
            val args = Bundle()
            args.putInt(TYPE_ACTION, favTypeAction)
            args.putString(ITEM_ID, itemId)
            args.putString(NAME, name)
            args.putString(URL, url)
            frag.arguments = args
            frag.isCancelable = false
            return frag
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        binding = FragmentDialogFavouriteActionBinding.inflate(layoutInflater)
        val typeAction = arguments?.getInt(TYPE_ACTION) ?: 0
        val itemId = arguments?.getString(ITEM_ID) ?: ""
        val name = arguments?.getString(NAME) ?: ""
        val url = arguments?.getString(URL) ?: ""
        val builder = MaterialAlertDialogBuilder(requireContext())
        builder.setView(binding.root)
        val dialog = builder.create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        binding.btFavLater.setOnClickListener {
            parentFragmentManager.setFragmentResult(ALLOW_TOUCH, bundleOf(ALLOW_TOUCH to true))
            dismiss()
        }
        setUpIconText(typeAction, itemId, name, url)
        return dialog
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        requireActivity().blockUi(false)
    }

    private fun setUpIconText(typeAction: Int, itemId: String, name: String, url: String) {
        when (typeAction) {
            FavAction.JOCKEY_ADD.value -> {
                binding.ivFav.setImageDrawable(ResourcesCompat.getDrawable(resources, R.drawable.ic_jockey_fav, null))
                binding.ivFav.setColorFilter(resources.getColor(R.color.dark_orange, null))
                binding.tvFav.text = getString(R.string.text_favourite_add_jockey_success).replace("Sample Jockey", name)
                binding.btFavNext.apply {
                    background.setTint(Color.WHITE)
                    text = getString(R.string.button_fav_add_jockey_success)
                    setTextColor(resources.getColor(R.color.dark_orange, null))
                    setStrokeColorResource(R.color.dark_orange)
                    setStrokeWidthResource(R.dimen.stroke_width_button)
                    setOnClickListener {
                        findNavController().navigateSafely(
                            WebViewFragmentDirections.actionWebViewFragmentToFavouriteListFragment(
                                type = SearchType.JOCKEY_SEARCH
                            )
                        )
                        dismiss()
                    }
                }
            }

            FavAction.HORSE_ADD.value -> {
                binding.ivFav.setImageDrawable(ResourcesCompat.getDrawable(resources, R.drawable.ic_horse_fav, null))
                binding.ivFav.setColorFilter(resources.getColor(R.color.dark_orange, null))
                binding.tvFav.text = getString(R.string.text_favourite_add_horse_success).replace("Sample Horse", name)
                binding.btFavNext.apply {
                    background.setTint(Color.WHITE)
                    text = getString(R.string.button_fav_add_horse_success)
                    setTextColor(resources.getColor(R.color.dark_orange, null))
                    setStrokeColorResource(R.color.dark_orange)
                    setStrokeWidthResource(R.dimen.stroke_width_button)
                    setOnClickListener {
                        findNavController().navigateSafely(
                            WebViewFragmentDirections.actionWebViewFragmentToFavouriteListFragment(
                                type = SearchType.HORSE_SEARCH
                            )
                        )
                        dismiss()
                    }
                }
            }

            FavAction.JOCKEY_ADD_SEARCH_PAGE.value -> {
                binding.ivFav.setImageDrawable(ResourcesCompat.getDrawable(resources, R.drawable.ic_jockey_fav, null))
                binding.ivFav.setColorFilter(resources.getColor(R.color.dark_orange, null))
                binding.tvFav.text = getString(R.string.text_favourite_add_jockey_success).replace("Sample Jockey", name)
                binding.btFavNext.apply {
                    background.setTint(Color.WHITE)
                    text = getString(R.string.button_fav_add_jockey_success)
                    setTextColor(resources.getColor(R.color.dark_orange, null))
                    setStrokeColorResource(R.color.dark_orange)
                    setStrokeWidthResource(R.dimen.stroke_width_button)
                    setOnClickListener {
                        parentFragmentManager.setFragmentResult(REQUEST_KEY, bundleOf(INDEX to 1))
                        findNavController().popBackStack(R.id.favouriteListFragment, false)
                        dismiss()
                    }
                }
            }

            FavAction.HORSE_ADD_SEARCH_PAGE.value -> {
                binding.ivFav.setImageDrawable(ResourcesCompat.getDrawable(resources, R.drawable.ic_horse_fav, null))
                binding.ivFav.setColorFilter(resources.getColor(R.color.dark_orange, null))
                binding.tvFav.text = getString(R.string.text_favourite_add_horse_success).replace("Horse Name", name)
                binding.btFavNext.apply {
                    background.setTint(Color.WHITE)
                    text = getString(R.string.button_fav_add_horse_success)
                    setTextColor(resources.getColor(R.color.dark_orange, null))
                    setStrokeColorResource(R.color.dark_orange)
                    setStrokeWidthResource(R.dimen.stroke_width_button)
                    setOnClickListener {
                        parentFragmentManager.setFragmentResult(REQUEST_KEY, bundleOf(INDEX to 0))
                        findNavController().popBackStack(R.id.favouriteListFragment, false)
                        dismiss()
                    }
                }
            }

            FavAction.JOCKEY_VIEW_DETAIL.value -> {
                binding.ivFav.setImageDrawable(ResourcesCompat.getDrawable(resources, R.drawable.ic_jockey_fav, null))
                binding.ivFav.setColorFilter(resources.getColor(R.color.dark_orange, null))
                binding.tvFav.text = getString(R.string.text_favourite_view_jockey_detail).replace("Sample Jockey", name)
                binding.btFavNext.apply {
                    background.setTint(Color.WHITE)
                    text = getString(R.string.button_favourite_view_jockey_detail)
                    setTextColor(resources.getColor(R.color.dark_orange, null))
                    setStrokeColorResource(R.color.dark_orange)
                    setStrokeWidthResource(R.dimen.stroke_width_button)
                    setOnClickListener {
                        findNavController().navigateSafely(
                            FavouriteSearchJockeyResultFragmentDirections.actionFavouriteSearchJockeyResultFragmentToWebViewFragment(
                                link = url,
                                shouldUsePost = true
                            )
                        )
                        dismiss()
                    }
                }
            }

            FavAction.HORSE_VIEW_DETAIL.value -> {
                binding.ivFav.setImageDrawable(ResourcesCompat.getDrawable(resources, R.drawable.ic_horse_fav, null))
                binding.ivFav.setColorFilter(resources.getColor(R.color.dark_orange, null))
                binding.tvFav.text = getString(R.string.text_favourite_view_horse_detail).replace("Horse Name", name)
                binding.btFavNext.apply {
                    background.setTint(Color.WHITE)
                    text = getString(R.string.button_favourite_view_horse_detail)
                    setTextColor(resources.getColor(R.color.dark_orange, null))
                    setStrokeColorResource(R.color.dark_orange)
                    setStrokeWidthResource(R.dimen.stroke_width_button)
                    setOnClickListener {
                        findNavController().navigateSafely(
                            FavouriteSearchResultFragmentDirections.actionFavouriteSearchResultFragmentToWebViewFragment(
                                link = url,
                                shouldUsePost = true
                            )
                        )
                        dismiss()
                    }
                }
            }
        }
    }
}

class OverLimitFavDialogFragment : DialogFragment() {
    private lateinit var binding: FragmentDialogOverlimitFavBinding

    companion object {
        private const val TYPE_ACTION = "fav_type_action"
        private const val MAX_AMOUNT = "max_amount"

        fun newInstance(favTypeAction: Int, maxAmount: Int): OverLimitFavDialogFragment {
            val frag = OverLimitFavDialogFragment()
            val args = Bundle()
            args.putInt(TYPE_ACTION, favTypeAction)
            args.putInt(MAX_AMOUNT, maxAmount)
            frag.arguments = args
            frag.isCancelable = false
            return frag
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        binding = FragmentDialogOverlimitFavBinding.inflate(layoutInflater)
        val typeAction = arguments?.getInt(TYPE_ACTION) ?: 0
        val maxAmount = arguments?.getInt(MAX_AMOUNT) ?: 0
        val builder = MaterialAlertDialogBuilder(requireContext())
        builder.setView(binding.root)
        val dialog = builder.create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        binding.btCloseOverlimit.setOnClickListener { dismiss() }
        setUpText(typeAction, maxAmount)
        return dialog
    }

    private fun setUpText(typeAction: Int, maxAmount: Int) {
        when (typeAction) {
            FavAction.JOCKEY_ADD.value -> {
                val str = getString(R.string.text_overlimit_jockey_fav).replace("30 items", "${maxAmount} items")
                val ss = SpannableString(str)
                ss.setSpan(
                    ForegroundColorSpan(Color.RED),
                    ss.indexOf("${maxAmount} items"),
                    ss.indexOf("${maxAmount} items") + "${maxAmount} items".length,
                    Spannable.SPAN_INCLUSIVE_EXCLUSIVE
                )
                binding.tvOverlimit.text = ss
            }

            FavAction.HORSE_ADD.value -> {
                val str = getString(R.string.text_overlimit_horse_fav).replace("30 items", "${maxAmount} items")
                val ss = SpannableString(str)
                ss.setSpan(
                    ForegroundColorSpan(Color.RED),
                    ss.indexOf("${maxAmount} items"),
                    ss.indexOf("${maxAmount} items") + "${maxAmount} items".length,
                    Spannable.SPAN_INCLUSIVE_EXCLUSIVE
                )
                binding.tvOverlimit.text = ss
            }
        }
    }

    override fun onDismiss(dialog: DialogInterface) {
        requireActivity().blockUi(false)
        parentFragmentManager.setFragmentResult(REQUEST_KEY, bundleOf(ALLOW_TOUCH to true))
        super.onDismiss(dialog)
    }
}

class MultipleDeletionDialogFragment : DialogFragment() {
    private lateinit var binding: FragmentDialogDeleteTicketBinding

    companion object {
        private const val AMOUNT = "amount"
        private const val TYPE_ACTION = "fav_type_action"
        const val MULTIPLE_DELETE = "multiple_delete"
        const val AMOUNT_TO_BE_DELETED = "amount_to_be_deleted"
        fun newInstance(amount: Int, faveTypeAction: Int): MultipleDeletionDialogFragment {
            val frag = MultipleDeletionDialogFragment()
            val args = Bundle()
            args.putInt(TYPE_ACTION, faveTypeAction)
            args.putInt(AMOUNT, amount)
            frag.arguments = args
            frag.isCancelable = false
            return frag
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        binding = FragmentDialogDeleteTicketBinding.inflate(layoutInflater)
        val amountToDelete = arguments?.getInt(AMOUNT) ?: 0
        val builder = MaterialAlertDialogBuilder(requireContext())
        builder.setView(binding.root)
        val dialog = builder.create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val typeAction = arguments?.getInt(TYPE_ACTION, -1)
        binding.ivTrash.adjustViewBounds = true
        binding.ivTrash.scaleType = ImageView.ScaleType.FIT_XY
        val newLayoutParams = binding.ivTrash.layoutParams
        newLayoutParams.width = WRAP_CONTENT
        newLayoutParams.height = resources.getDimension(R.dimen.height_image_horse_jockey).toInt()
        binding.ivTrash.layoutParams = newLayoutParams
        if (typeAction == FavAction.HORSE_DELETE_FAV_PAGE.value) {
            binding.ivTrash.apply {
                setImageDrawable(ResourcesCompat.getDrawable(resources, R.drawable.ic_horse_fav, null))
                setColorFilter(resources.getColor(R.color.dark_orange, null))
            }
            "Selected ${amountToDelete} items\nDo you want to remove favorite horses?".apply {
                binding.tvTrash.text = this
            }
        } else if (typeAction == FavAction.JOCKEY_DELETE_FAV_PAGE.value) {
            binding.ivTrash.apply {
                setImageDrawable(ResourcesCompat.getDrawable(resources, R.drawable.ic_jockey_fav, null))
                setColorFilter(resources.getColor(R.color.dark_orange, null))
            }
            "Selected ${amountToDelete} items\nDo you want to remove favorite jockeys?".apply {
                binding.tvTrash.text = this
            }
        }

        binding.btDeleteLater.apply {
            setTextColor(resources.getColor(R.color.text_primary_color, null))
            setStrokeColorResource(R.color.text_primary_color)
            setOnClickListener {
                requireActivity().blockUi(false)
                dismiss()
            }
        }

        binding.btDeleteTicket.apply {
            text = "Remove"
            setBackgroundColor(resources.getColor(R.color.dark_orange, null))
            setOnClickListener {
                parentFragmentManager.setFragmentResult(
                    REQUEST_KEY, bundleOf(
                        MULTIPLE_DELETE to true,
                        AMOUNT_TO_BE_DELETED to amountToDelete
                    )
                )
                dismiss()
            }
        }

        return dialog
    }

}

class MultipleDeletionResultDialogFragment : DialogFragment() {
    private lateinit var binding: FragmentDialogDeleteTicketBinding

    companion object {
        private const val AMOUNT = "amount"
        private const val TYPE_ACTION = "fav_type_action"
        fun newInstance(amount: Int, faveTypeAction: Int): MultipleDeletionResultDialogFragment {
            val frag = MultipleDeletionResultDialogFragment()
            val args = Bundle()
            args.putInt(TYPE_ACTION, faveTypeAction)
            args.putInt(AMOUNT, amount)
            frag.arguments = args
            frag.isCancelable = false
            return frag
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        binding = FragmentDialogDeleteTicketBinding.inflate(layoutInflater)
        val amountToDelete = arguments?.getInt(AMOUNT) ?: 0
        val builder = MaterialAlertDialogBuilder(requireContext())
        builder.setView(binding.root)
        val dialog = builder.create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val typeAction = arguments?.getInt(TYPE_ACTION, -1)
        binding.ivTrash.adjustViewBounds = true
        binding.ivTrash.scaleType = ImageView.ScaleType.FIT_XY
        val newLayoutParams = binding.ivTrash.layoutParams
        newLayoutParams.width = WRAP_CONTENT
        newLayoutParams.height = resources.getDimension(R.dimen.height_image_horse_jockey).toInt()
        binding.ivTrash.layoutParams = newLayoutParams
        if (typeAction == FavAction.HORSE_DELETE_FAV_PAGE.value) {
            binding.ivTrash.apply {
                setImageDrawable(ResourcesCompat.getDrawable(resources, R.drawable.ic_horse_fav, null))
                setColorFilter(resources.getColor(R.color.image_disable_tint, null))
            }
            "Selected ${amountToDelete} items\nFavorite horses have been removed.".apply {
                binding.tvTrash.text = this
            }
        } else if (typeAction == FavAction.JOCKEY_DELETE_FAV_PAGE.value) {
            binding.ivTrash.apply {
                setImageDrawable(ResourcesCompat.getDrawable(resources, R.drawable.ic_jockey_fav, null))
                setColorFilter(resources.getColor(R.color.image_disable_tint, null))
            }
            "Selected ${amountToDelete} items\nFavorite jockeys have been removed.".apply {
                binding.tvTrash.text = this
            }
        }

        binding.btDeleteLater.apply {
            text = getString(R.string.close_button)
            setTextColor(resources.getColor(R.color.text_primary_color, null))
            setStrokeColorResource(R.color.text_primary_color)
            setOnClickListener {
                requireActivity().blockUi(false)
                dismiss()
            }
        }

        binding.btDeleteTicket.gone()

        return dialog
    }

}