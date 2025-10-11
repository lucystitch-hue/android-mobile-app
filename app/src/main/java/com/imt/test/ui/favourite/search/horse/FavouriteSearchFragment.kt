package com.imt.test.ui.favourite.search.horse

import android.content.Context
import android.graphics.Typeface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.hilt.navigation.fragment.hiltNavGraphViewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.imt.test.R
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.util.SearchType
import com.imt.test.common.util.Utils
import com.imt.test.common.util.blockUi
import com.imt.test.common.util.navigateSafely
import com.imt.test.data.network.common.Status
import com.imt.test.databinding.FragmentFavouriteSearchBinding
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class FavouriteSearchFragment : BaseFragment<FavouriteSearchViewModel, FragmentFavouriteSearchBinding>() {
    override val mViewModel: FavouriteSearchViewModel by hiltNavGraphViewModels(R.id.favouriteSearchFragment)
    private val args: FavouriteSearchFragmentArgs by navArgs()
    private var firstTime = false

    override fun createViewBinding(inflater: LayoutInflater): FragmentFavouriteSearchBinding {
        return FragmentFavouriteSearchBinding.inflate(inflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (!firstTime) {
            mViewBinding.apply {
                cbMiura.isChecked = true
                cbRitto.isChecked = true
                cbStallion.isChecked = true
                cbMare.isChecked = true
                cbHorse.isChecked = true
                cbActive.isChecked = true
            }
        }

        when (args.type) {
            SearchType.HORSE_SEARCH -> {
                mViewBinding.tvTitleFavSearch.text = getString(R.string.horse_search)
                mViewBinding.tvNameFavSearch.text = getString(R.string.text_name_horse_search)
                mViewBinding.tvRuleFavSearch.text = getString(R.string.text_rule_horse_search)
                mViewBinding.clOptionSearch.visibility = View.VISIBLE
                mViewBinding.btFaveSearch.setOnClickListener {
                    mViewBinding.tvInvalidInputSearch.visibility = View.GONE
//                    mViewBinding.tvErrorSearch.visibility = View.GONE
                    val keyword = mViewBinding.etNameSearch.text.toString().replace("1", "-")
                    if (keyword.length < 2) {
                        mViewBinding.tvInvalidInputSearch.text = "Please enter horse name with 2 or more characters."
                        mViewBinding.tvInvalidInputSearch.visibility = View.VISIBLE
                    } else if (keyword.contains(Regex("[^a-zA-Z]"))) {
                        mViewBinding.tvInvalidInputSearch.text = "Please enter in English letters only."
                        mViewBinding.tvInvalidInputSearch.visibility = View.VISIBLE
                    } else if (!mViewBinding.cbMiura.isChecked
                        && !mViewBinding.cbRitto.isChecked
                        && !mViewBinding.cbStallion.isChecked
                        && !mViewBinding.cbMare.isChecked
                        && !mViewBinding.cbHorse.isChecked
                        && !mViewBinding.cbActive.isChecked
                        && !mViewBinding.cbDeletion.isChecked
                    ) {
                        mViewBinding.tvInvalidInputSearch.apply {
                            text = getString(R.string.text_search_no_result)
                            visibility = View.VISIBLE
                        }
                    } else {
                        requireActivity().currentFocus?.let {
                            val inputManager =
                                requireActivity().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                            inputManager.hideSoftInputFromWindow(view.windowToken, InputMethodManager.HIDE_NOT_ALWAYS)
                        }
                        mViewBinding.viewUi.visibility = View.VISIBLE
                        requireActivity().blockUi(true)
                        val opt = mViewBinding.spinnerOptionSearch.selectedItemPosition.toString()
                        val ewtkbc = buildString {
                            if (mViewBinding.cbMiura.isChecked && mViewBinding.cbRitto.isChecked) {
                                append("1")
                                append("_")
                                append("2")
                            } else if (mViewBinding.cbMiura.isChecked && !mViewBinding.cbRitto.isChecked) append("1")
                            else if (!mViewBinding.cbMiura.isChecked && mViewBinding.cbRitto.isChecked) append("2")
                            else append("_")
                        }
                        val sex = buildString {
                            if (mViewBinding.cbStallion.isChecked) {
                                append("1")
                                if (mViewBinding.cbMare.isChecked) {
                                    append("_")
                                    append("2")
                                }
                                if (mViewBinding.cbHorse.isChecked) {
                                    append("_")
                                    append("3")
                                }
                            } else {
                                if (mViewBinding.cbMare.isChecked) {
                                    append("2")
                                    if (mViewBinding.cbHorse.isChecked) {
                                        append("_")
                                        append("3")
                                    }
                                } else {
                                    if (mViewBinding.cbHorse.isChecked) {
                                        append("3")
                                    } else append("_")
                                }
                            }
                        }
                        val del = buildString {
                            if (mViewBinding.cbActive.isChecked && mViewBinding.cbDeletion.isChecked) {
                                append("0")
                                append("_")
                                append("1")
                            } else if (mViewBinding.cbActive.isChecked && !mViewBinding.cbDeletion.isChecked) append("0")
                            else if (!mViewBinding.cbActive.isChecked && mViewBinding.cbDeletion.isChecked) append("1")
                            else append("_")
                        }

                        mViewModel.searchHorse(
                            userId = Utils.getUserId(mContext),
                            bna = keyword,
                            opt = opt,
                            ewtkbc = ewtkbc,
                            sex = sex,
                            del = del
                        ).observe(viewLifecycleOwner) {
                            when (it.status) {
                                Status.LOADING -> {
                                    mViewBinding.progressIndicator.show()
                                }

                                Status.ERROR -> {
                                    mViewBinding.progressIndicator.hide()
                                    mViewBinding.viewUi.visibility = View.GONE
                                    requireActivity().blockUi(false)
                                    it.message?.let { msg ->
                                        Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
                                    }
                                }

                                Status.SUCCESS -> {
                                    mViewBinding.progressIndicator.hide()
                                    mViewBinding.viewUi.visibility = View.GONE
                                    requireActivity().blockUi(false)
                                    it.data?.let { result ->
                                        if (result.isEmpty()) {
                                            mViewBinding.tvInvalidInputSearch.apply {
                                                text = getString(R.string.text_search_no_result)
                                                visibility = View.VISIBLE
                                            }
                                        }
                                        else {
                                            findNavController().navigateSafely(
                                                FavouriteSearchFragmentDirections.actionFavouriteSearchFragmentToFavouriteSearchResultFragment(
                                                    type = SearchType.HORSE_SEARCH,
                                                    keyword = keyword,
                                                    resultList = result.take(50).toTypedArray(),
                                                    resultListOriginalSize = result.size
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            SearchType.JOCKEY_SEARCH -> {
                mViewBinding.tvTitleFavSearch.text = getString(R.string.jockey_search)
                mViewBinding.tvNameFavSearch.text = getString(R.string.text_name_jockey_search)
                mViewBinding.tvRuleFavSearch.text = getString(R.string.text_rule_jockey_search)
                mViewBinding.clOptionSearch.visibility = View.GONE
                mViewBinding.btFaveSearch.setOnClickListener {
                    mViewBinding.tvInvalidInputSearch.visibility = View.GONE
                    val keyword = mViewBinding.etNameSearch.text.toString().replace("1", "-")
                    if (keyword.length < 2) {
                        mViewBinding.tvInvalidInputSearch.text = "Please enter jockey name with 2 or more characters."
                        mViewBinding.tvInvalidInputSearch.visibility = View.VISIBLE
                    } else if (keyword.contains(Regex("[^a-zA-Z]"))) {
                        mViewBinding.tvInvalidInputSearch.text = "Please enter in English letters only."
                        mViewBinding.tvInvalidInputSearch.visibility = View.VISIBLE
                    } else {
                        requireActivity().currentFocus?.let {
                            val inputManager =
                                requireActivity().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                            inputManager.hideSoftInputFromWindow(view.windowToken, InputMethodManager.HIDE_NOT_ALWAYS)
                        }
                        val opt = mViewBinding.spinnerOptionSearch.selectedItemPosition.toString()
                        mViewModel.searchJockey(
                            userId = Utils.getUserId(mContext), name = keyword,
                            opt = opt
                        ).observe(viewLifecycleOwner) {
                            when (it.status) {
                                Status.LOADING -> {
                                    mViewBinding.progressIndicator.show()
                                }

                                Status.ERROR -> {
                                    mViewBinding.progressIndicator.hide()
                                    mViewBinding.viewUi.visibility = View.GONE
                                    requireActivity().blockUi(false)
                                    it.message?.let { msg ->
                                        Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
                                    }
                                }

                                Status.SUCCESS -> {
                                    mViewBinding.progressIndicator.hide()
                                    mViewBinding.viewUi.visibility = View.GONE
                                    requireActivity().blockUi(false)
                                    it.data?.let { result ->
                                        if (result.isEmpty()) {
                                            mViewBinding.tvInvalidInputSearch.apply {
                                                text = getString(R.string.text_search_no_result)
                                                visibility = View.VISIBLE
                                            }
                                        }
                                        else {
                                            findNavController().navigateSafely(
                                                FavouriteSearchFragmentDirections.actionFavouriteSearchFragmentToFavouriteSearchResultFragment(
                                                    type = SearchType.JOCKEY_SEARCH,
                                                    keyword = keyword,
                                                    resultList = result.take(50).toTypedArray(),
                                                    resultListOriginalSize = result.size
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                }
            }
        }
//        mViewBinding.etNameSearch.doAfterTextChanged { string ->
//            string?.let {
//                val toBeRemovedSpans = string.getSpans(0, string.length, CharacterStyle::class.java)
//                for (element in toBeRemovedSpans) it.removeSpan(element)
//            }
//        }

        val optionArray = arrayOf("starts with", "ends with", "contains")

        val arrayAdapter = object : ArrayAdapter<String>(mContext, R.layout.item_spinner_custom, optionArray) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                // Get the item view
                val view = super.getDropDownView(
                    position, convertView, parent
                )
                val textView = view as TextView
                textView.setTextColor(resources.getColor(R.color.text_disable_color, null))
                textView.setTypeface(textView.typeface, Typeface.BOLD)
                return view
            }

            override fun getDropDownView(
                position: Int,
                convertView: View?,
                parent: ViewGroup
            ): View {
                // Get the item view
                val view = super.getDropDownView(
                    position, convertView, parent
                )
                val textView = view as TextView
                textView.setTextColor(resources.getColor(R.color.text_disable_color, null))
                textView.setTypeface(textView.typeface, Typeface.BOLD)
                return view
            }

        }

        arrayAdapter.setDropDownViewResource(R.layout.item_spinner_dropdown_custom)
        mViewBinding.spinnerOptionSearch.adapter = arrayAdapter
        mViewBinding.spinnerOptionSearch.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {}
                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
    }

    override fun onDestroyView() {
        requireActivity().blockUi(false)
        firstTime = true
        super.onDestroyView()
    }
}