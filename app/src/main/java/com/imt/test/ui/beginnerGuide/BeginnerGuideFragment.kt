package com.imt.test.ui.beginnerGuide

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.imt.test.common.Constants
import com.imt.test.common.util.navigateSafely
import com.imt.test.databinding.FragmentBeginnerGuideBinding


class BeginnerGuideFragment : Fragment() {
    private lateinit var mViewBinding: FragmentBeginnerGuideBinding

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        mViewBinding = FragmentBeginnerGuideBinding.inflate(layoutInflater)
        return mViewBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setOnClickWebView()
    }

    private fun setOnClickWebView() {
        mViewBinding.btGuideInternetPurchase.setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(Constants.SOKUPAT)))
        }
        mViewBinding.btGuideMachineCash.setOnClickListener {
            findNavController().navigateSafely(
                BeginnerGuideFragmentDirections.actionBeginnerGuideFragmentToWebViewFragment(
                    Constants.MACHINE_CASH
                )
            )
        }
        mViewBinding.btGuideCashlessPurchase.setOnClickListener {
            findNavController().navigateSafely(
                BeginnerGuideFragmentDirections.actionBeginnerGuideFragmentToWebViewFragment(
                    Constants.CASHLESS_PURCHASE
                )
            )
        }
        mViewBinding.btGuideTicketTypes.setOnClickListener {
            findNavController().navigateSafely(
                BeginnerGuideFragmentDirections.actionBeginnerGuideFragmentToWebViewFragment(
                    Constants.TICKET_TYPE
                )
            )
        }
        mViewBinding.btGuideQr.setOnClickListener {
            findNavController().navigateSafely(
                BeginnerGuideFragmentDirections.actionBeginnerGuideFragmentToWebViewFragment(
                    Constants.QR_BET
                )
            )
        }
        mViewBinding.btGuideMarkCard.setOnClickListener {
            findNavController().navigateSafely(
                BeginnerGuideFragmentDirections.actionBeginnerGuideFragmentToWebViewFragment(
                    Constants.MARK
                )
            )
        }
        mViewBinding.btGuideMachineCashless.setOnClickListener {
            findNavController().navigateSafely(
                BeginnerGuideFragmentDirections.actionBeginnerGuideFragmentToWebViewFragment(
                    Constants.MACHINE_CASHLESS
                )
            )
        }
        mViewBinding.btGuideTerminology.setOnClickListener {
            findNavController().navigateSafely(
                BeginnerGuideFragmentDirections.actionBeginnerGuideFragmentToWebViewFragment(
                    Constants.TERMINOLOGY
                )
            )
        }
        mViewBinding.btGuideSeminar.setOnClickListener {
            findNavController().navigateSafely(
                BeginnerGuideFragmentDirections.actionBeginnerGuideFragmentToWebViewFragment(
                    Constants.SEMINAR
                )
            )
        }
        mViewBinding.btGuideCatalogue.setOnClickListener {
            findNavController().navigateSafely(
                BeginnerGuideFragmentDirections.actionBeginnerGuideFragmentToWebViewFragment(
                    Constants.KEIBA_CATALOGUE
                )
            )
        }
    }
}