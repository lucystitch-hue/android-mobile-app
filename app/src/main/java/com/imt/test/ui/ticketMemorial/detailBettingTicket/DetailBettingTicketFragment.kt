package com.imt.test.ui.ticketMemorial.detailBettingTicket

import android.content.ClipData
import android.content.ContentValues
import android.content.Intent
import android.content.Intent.ACTION_SEND
import android.content.Intent.ACTION_VIEW
import android.content.Intent.EXTRA_STREAM
import android.content.Intent.EXTRA_TEXT
import android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.appcompat.content.res.AppCompatResources.getDrawable
import androidx.core.content.FileProvider
import androidx.core.graphics.drawable.toBitmap
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.setFragmentResultListener
import androidx.hilt.navigation.fragment.hiltNavGraphViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.facebook.share.model.ShareHashtag
import com.facebook.share.model.ShareMediaContent
import com.facebook.share.model.SharePhoto
import com.facebook.share.widget.ShareDialog
import com.imt.test.R
import com.imt.test.common.Constants
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.util.Utils
import com.imt.test.common.util.blockUi
import com.imt.test.common.util.setAllEnabled
import com.imt.test.data.network.common.Status
import com.imt.test.databinding.FragmentDetailBettingTicketBinding
import com.imt.test.ui.models.BettingTicketModel
import com.imt.test.ui.ticketMemorial.listBettingTicketMemorial.ListBettingTicketMemorialViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.net.URLEncoder
import java.time.LocalDateTime


@AndroidEntryPoint
class DetailBettingTicketFragment : BaseFragment<DetailBettingTicketViewModel, FragmentDetailBettingTicketBinding>() {
    override val mViewModel: DetailBettingTicketViewModel by hiltNavGraphViewModels(R.id.detailBettingTicketFragment)
    private val params by navArgs<DetailBettingTicketFragmentArgs>()
    private var contentUri: Uri? = null
    private var deleteSuccess = false
    private val listViewModel by activityViewModels<ListBettingTicketMemorialViewModel>()
    private var currentIdx = -1
    private lateinit var ticketList: List<BettingTicketModel>

    companion object {
        const val REQUEST_KEY = "request_key_detail"
        const val SHOULD_DELETE = "should_delete_detail"
    }

    override fun createViewBinding(inflater: LayoutInflater): FragmentDetailBettingTicketBinding {
        return FragmentDetailBettingTicketBinding.inflate(inflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        ticketList = params.ticketList.toList()

        currentIdx = ticketList.indexOf(params.ticket)

        "${currentIdx + 1}/${ticketList.size}".apply {
            mViewBinding.tvTicketPosition.text = this
        }
        if (currentIdx == 0) mViewBinding.btBackward.isEnabled = false
        if (currentIdx == ticketList.size - 1) mViewBinding.btForward.isEnabled = false

        mViewBinding.ivTrash.setOnClickListener {
            if (currentIdx != -1) DeleteTicketDetailDialogFragment.newInstance().show(parentFragmentManager, null)
        }

        mViewBinding.btBackward.setOnClickListener {
            mViewBinding.btForward.apply { if (!this.isEnabled) this.isEnabled = true }
            currentIdx -= 1
            displayImage(ticketList[currentIdx].memorialId, ticketList[currentIdx].name, ticketList[currentIdx].grade)
            "${currentIdx + 1}/${ticketList.size}".apply {
                mViewBinding.tvTicketPosition.text = this
            }
            if (currentIdx == 0) it.isEnabled = false
        }
        mViewBinding.btForward.setOnClickListener {
            mViewBinding.btBackward.apply { if (!this.isEnabled) this.isEnabled = true }
            currentIdx += 1
            displayImage(ticketList[currentIdx].memorialId, ticketList[currentIdx].name, ticketList[currentIdx].grade)
            "${currentIdx + 1}/${ticketList.size}".apply {
                mViewBinding.tvTicketPosition.text = this
            }
            if (currentIdx == ticketList.size - 1) it.isEnabled = false
        }

        displayImage(params.ticket.memorialId, null, params.ticket.grade)
        mViewBinding.tvNameRace.text = params.ticket.name.replace("　", "")
        if (params.ticket.grade.isNullOrEmpty()) mViewBinding.tvType.isVisible = false
        else {
            mViewBinding.tvType.apply {
                isVisible = true
                text = params.ticket.grade
                setBackgroundColor(
                    when (params.ticket.grade) {
                        "J-GI", "J-GI", "GI", "GI", "JpnI" -> resources.getColor(
                            R.color.bg_type_blue, null
                        )

                        "J-GII", "J-GII", "GII", "GII", "JpnII" -> resources.getColor(
                            R.color.bg_type_red, null
                        )

                        "J-GIII", "J-GIII", "GIII", "GIII", "JpnIII" -> resources.getColor(R.color.bg_type_green, null)
                        else -> resources.getColor(R.color.bg_type_grey, null)
                    }
                )
            }
        }
        setFragmentResultListener(REQUEST_KEY) { _, bundle ->
            if (bundle.getBoolean(SHOULD_DELETE)) {
                isLoading = true
                requireActivity().blockUi(true)
                mViewBinding.progressIndicatorTicketDetail.show()
                deleteTicket(ticketId = ticketList[currentIdx].memorialId)
            }
        }
    }

    private fun displayImage(ticketId: String, raceName: String? = null, raceType: String? = null) {
        requireActivity().blockUi(true)
        mViewBinding.root.setAllEnabled(false)
        mViewModel.viewTicket(Utils.getUserId(mContext), ticketId).observe(viewLifecycleOwner) { data ->
            when (data.status) {
                Status.LOADING -> {
                    mViewBinding.progressIndicatorTicketDetail.visibility = View.VISIBLE
                    contentUri = null
                }

                Status.SUCCESS -> {
                    if (data.data != null) {
                        try {
                            val imageBytes = Base64.decode(data.data.image, Base64.DEFAULT)
                            val decodedImage = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                            mViewBinding.ivTicket.setImageBitmap(decodedImage)
                            mViewBinding.progressIndicatorTicketDetail.visibility = View.GONE
                            mViewBinding.ivTicket.background = getDrawable(mContext, R.drawable.bg_ticket_stroke)
                            requireActivity().blockUi(false)
                            mViewBinding.root.setAllEnabled(true)
                            if (currentIdx == 0) mViewBinding.btBackward.isEnabled = false
                            if (currentIdx == ticketList.size - 1) mViewBinding.btForward.isEnabled = false
                            mViewBinding.tvTimeBuyTicket.visibility = View.VISIBLE
                            val date = try {
                                Utils.converToNotificationDateTime(data.data.regDate.toString())
                            } catch (ex: Exception) {
                                Log.e("Ticket Detail", ex.toString())
                                data.data.regDate.toString()
                            }
                            val convertDate = Utils.convertIsoToFormattedRegDate(date as LocalDateTime)
                            val tempDate = "Registration date: $convertDate"
                            mViewBinding.tvTimeBuyTicket.text = tempDate
                            setUpOnClick()
                            displayDetail(raceName, raceType)
                            setButtonState(true)
                        } catch (_: Exception) {
                            mViewBinding.progressIndicatorTicketDetail.visibility = View.GONE
                            mViewBinding.ivTicket.setImageDrawable(null)
                            mViewBinding.ivTicket.background = null
                            mViewBinding.tvTimeBuyTicket.visibility = View.INVISIBLE
                            requireActivity().blockUi(false)
                            mViewBinding.root.setAllEnabled(true)
                            if (currentIdx == 0) mViewBinding.btBackward.isEnabled = false
                            if (currentIdx == ticketList.size - 1) mViewBinding.btForward.isEnabled = false
                            displayDetail(raceName, raceType)
                            setButtonState(false)
                        }
                    }
                }

                Status.ERROR -> {
                    requireActivity().blockUi(false)
                    mViewBinding.root.setAllEnabled(true)
                    if (currentIdx == 0) mViewBinding.btBackward.isEnabled = false
                    if (currentIdx == ticketList.size - 1) mViewBinding.btForward.isEnabled = false
                    Toast.makeText(mContext, "${data.message}", Toast.LENGTH_SHORT).show()
                    mViewBinding.progressIndicatorTicketDetail.visibility = View.GONE
                    mViewBinding.ivTicket.setImageDrawable(null)
                    mViewBinding.ivTicket.background = null
                    mViewBinding.tvTimeBuyTicket.visibility = View.INVISIBLE
                    displayDetail(raceName, raceType)
                    setButtonState(false)
                }
            }
        }
    }

    private fun shareSNS(packageName: String, className: String) {
        if (isAppInstalled(packageName)) {
            try {
                if (contentUri == null) prepareImage()
                val intent = Intent(ACTION_SEND)
                intent.apply {
                    putExtra(EXTRA_STREAM, contentUri)
                    type = if (packageName == Constants.TWITTER_PACKAGE) {
                        putExtra(EXTRA_TEXT, getString(R.string.hashtag))
                        "*/*"
                    } else {
                        "image/*"
                    }
                    setClassName(packageName, className)
//                    setPackage(packageName)
                    flags = FLAG_GRANT_READ_URI_PERMISSION
                    clipData = ClipData.newRawUri(null, contentUri)
                }
//                requireContext().packageManager.queryIntentActivities(intent, 0).forEach {
//                    println(it.activityInfo.name)
//                }
                startActivity(intent)
            } catch (ex: Exception) {
                ex.printStackTrace()
            }

        } else {
            val intent = when (packageName) {
                Constants.TWITTER_PACKAGE -> Intent(
                    ACTION_VIEW, Uri.parse(
                        "https://www.twitter.com/intent/tweet?text=" + URLEncoder.encode(
                            getString(R.string.hashtag), "UTF-8"
                        )
                    )
                )

                Constants.INSTAGRAM_PACKAGE -> Intent(
                    ACTION_VIEW, Uri.parse("https://www.instagram.com/")
                )

                Constants.LINE_PACKAGE -> Intent(ACTION_VIEW, Uri.parse("https://www.line.me/"))
                else -> null
            }
            intent?.let { startActivity(it) }
//            Intent(
//                ACTION_VIEW,
//                Uri.parse("https://play.google.com/store/apps/details?id=" + URLEncoder.encode(packageName, "UTF-8"))
//            ).apply {
//                startActivity(this)
//            }
        }
    }

    private fun prepareImage() {
        val digitalTicket = mViewBinding.ivTicket.drawable.toBitmap()
        val cachePath = File(requireContext().cacheDir, "tickets")
        cachePath.mkdirs()
        val stream = FileOutputStream("$cachePath/image.png") // overwrites this image every time
        digitalTicket.compress(Bitmap.CompressFormat.PNG, 100, stream)
        stream.close()
        val newFile = File(cachePath, "image.png")
        contentUri = FileProvider.getUriForFile(
            requireContext(), requireContext().applicationInfo.packageName + ".AppFileProvider", newFile
        )
    }

    private fun shareToFacebook() {
        if (isAppInstalled(Constants.FACEBOOK_PACKAGE)) {
            val digitalTicket = mViewBinding.ivTicket.drawable.toBitmap()
            val sharePhoto = SharePhoto.Builder().setBitmap(digitalTicket).build()
            val shareContent = ShareMediaContent.Builder().addMedium(sharePhoto)
                .setShareHashtag(ShareHashtag.Builder().setHashtag(getString(R.string.hashtag_facebook)).build())
                .build()
            ShareDialog(this).show(shareContent, ShareDialog.Mode.AUTOMATIC)
        } else {
            val webIntentUrl =
                "https://www.facebook.com/dialog/feed?" + "app_id=${getString(R.string.facebook_app_id)}" + "&display=touch" + "&link=" + URLEncoder.encode(
                    "https://test-fun.jp/", "UTF-8"
                ) + "&hashtag=" + URLEncoder.encode(
                    getString(R.string.hashtag_facebook), "UTF-8"
                ) + "&redirect_uri=https://www.facebook.com"
            val intent = Intent(ACTION_VIEW, Uri.parse(webIntentUrl))
            startActivity(intent)
        }
    }

    private fun savePhotoToGallery() {
        //Generating a file name
        val filename = "TEST_${System.currentTimeMillis()}.jpg"
        //Output stream
        var outputStream: OutputStream? = null
        //For devices running android >= Q
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            //getting the contentResolver
            requireContext().contentResolver?.also { resolver ->
                //Content resolver will process the contentvalues
                val contentValues = ContentValues().apply {
                    //putting file information in content values
                    put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                    put(MediaStore.MediaColumns.MIME_TYPE, "image/jpg")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES)
                }
                //Inserting the contentValues to contentResolver and getting the Uri
                val imageUri: Uri? = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                //Opening an outputstream with the Uri that we got
                outputStream = imageUri?.let { resolver.openOutputStream(it) }
            }
        } else {
            //These for devices running on android < Q
            val imagesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
            val image = File(imagesDir, filename)
            outputStream = FileOutputStream(image)
        }
        outputStream?.use {
            //Finally writing the bitmap to the output stream that we opened
            val result = mViewBinding.ivTicket.drawable.toBitmap().compress(Bitmap.CompressFormat.JPEG, 100, it)
            if (result) Toast.makeText(requireContext(), getString(R.string.photo_saved), Toast.LENGTH_SHORT).show()
            else Toast.makeText(requireContext(), getString(R.string.photo_not_saved), Toast.LENGTH_SHORT).show()
        }
    }

    private fun isAppInstalled(packageName: String): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                requireContext().packageManager.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION") requireContext().packageManager.getPackageInfo(packageName, 0)
            }
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
    }

    private fun setUpOnClick() {
        mViewBinding.ivFacebook.setOnClickListener {
            shareToFacebook()
        }
        mViewBinding.ivInstagram.setOnClickListener {
            shareSNS(Constants.INSTAGRAM_PACKAGE, Constants.INSTAGRAM_FEED_CLASSNAME)
        }
        mViewBinding.ivTwitter.setOnClickListener {
            shareSNS(Constants.TWITTER_PACKAGE, Constants.TWITTER_TWEET_CLASSNAME)
        }
        mViewBinding.ivLine.setOnClickListener {
            shareSNS(Constants.LINE_PACKAGE, Constants.LINE_LAUNCH_CLASSNAME)
        }
        mViewBinding.btSaveTicket.setOnClickListener {
            savePhotoToGallery()
        }
    }

    private fun deleteTicket(ticketId: String) {
        mViewModel.removeItem(Utils.getUserId(mContext), ticketId).observe(viewLifecycleOwner) {
            when (it.status) {
                Status.LOADING -> {}
                Status.ERROR -> {
                    isLoading = false
                    requireActivity().blockUi(false)
                    mViewBinding.progressIndicatorTicketDetail.hide()
                    it.message?.let { msg ->
                        Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
                    }
                }

                Status.SUCCESS -> {
                    it.data?.let { response ->
                        if (response.status == "OK") {
                            listViewModel.currentList = listViewModel.currentList.toMutableList()
                                .apply { this.removeIf { elem -> elem.memorialId == ticketId } }
                            viewLifecycleOwner.lifecycleScope.launch {
                                delay(Constants.DELAY_TICKET_DELETION)
                                requireActivity().blockUi(false)
                                isLoading = false
                                deleteSuccess = true
                                mViewBinding.progressIndicatorTicketDetail.hide()
                                findNavController().popBackStack()
                            }
                        }
                    } ?: run {
                        isLoading = false
                        requireActivity().blockUi(false)
                        mViewBinding.progressIndicatorTicketDetail.hide()
                    }
                }
            }
        }
    }

    private fun displayDetail(raceName: String?, raceType: String?) {
        raceName?.let { mViewBinding.tvNameRace.text = it.replace("　", "")}
        raceType?.let {
            if (it.isEmpty()) mViewBinding.tvType.isVisible = false
            else mViewBinding.tvType.apply {
                isVisible = true
                text = it
                setBackgroundColor(
                    when (it) {
                        "J-GI", "J-GI", "GI", "GI", "JpnI" -> resources.getColor(
                            R.color.bg_type_blue, null
                        )

                        "J-GII", "J-GII", "GII", "GII", "JpnII" -> resources.getColor(
                            R.color.bg_type_red, null
                        )

                        "J-GIII", "J-GIII", "GIII", "GIII", "JpnIII" -> resources.getColor(
                            R.color.bg_type_green, null
                        )

                        else -> resources.getColor(R.color.bg_type_grey, null)
                    }
                )
            }
        } ?: run {
            mViewBinding.tvType.isVisible = false
        }
    }

    private fun setButtonState(enabled: Boolean) {
        mViewBinding.btSaveTicket.isEnabled = enabled
        mViewBinding.ivLine.isEnabled = enabled
        mViewBinding.ivTwitter.isEnabled = enabled
        mViewBinding.ivFacebook.isEnabled = enabled
        mViewBinding.ivInstagram.isEnabled = enabled
    }

    override fun onResume() {
        super.onResume()
        requireActivity().blockUi(false)
        if (deleteSuccess) {
            mViewBinding.progressIndicatorTicketDetail.show()
            viewLifecycleOwner.lifecycleScope.launch {
                delay(Constants.DELAY_RESUME)
                findNavController().popBackStack()
            }
        }
    }

    override fun onDestroyView() {
        requireActivity().blockUi(false)
        super.onDestroyView()
    }
}