package com.imt.test.common.util

import android.os.Bundle
import android.text.InputFilter
import android.text.Spanned
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.EditText
import androidx.core.view.children
import androidx.fragment.app.FragmentActivity
import androidx.navigation.NavController
import androidx.navigation.NavDirections
import androidx.navigation.NavGraph
import com.imt.test.common.Constants

enum class Settings(val optionName: String) {
    TORIKESHI("torikeshi"),
    JOGAI("jogai"),
    KISYU("kisyu"),
    JIKOKU("jikoku"),
    BABA("baba"),
    WEATHER("weather"),
    UMAWEIGHT("umaWeight"),
    HARAI("harai"),
    UTOKUBETSU("utokubetsu"),
    MOKUDEN("mokuden"),
    YOKUDEN("yokuden"),
    THISWEEK("thisWeek"),
    NEWS("news"),
    FAVTOKUBETSU("favTokubetsu"),
    FAVYOKUDEN("favYokuden"),
    FAVHARAI("favHarai"),
    FAVJOC("favJoc")
}

val topicMap: Map<String, String> = mapOf(
    Settings.TORIKESHI.optionName to Constants.PUSHTORIKESHI,
    Settings.JOGAI.optionName to Constants.PUSHJOGAI,
    Settings.KISYU.optionName to Constants.PUSHKISYU,
    Settings.JIKOKU.optionName to Constants.PUSHJIKOKU,
    Settings.BABA.optionName to Constants.PUSHBABA,
    Settings.WEATHER.optionName to Constants.PUSHWEATHER,
    Settings.UMAWEIGHT.optionName to Constants.PUSHUMAWEIGHT,
    Settings.HARAI.optionName to Constants.PUSHHARAI,
    Settings.UTOKUBETSU.optionName to Constants.PUSHUTOKUBETSU,
    Settings.MOKUDEN.optionName to Constants.PUSHMOKUDEN,
    Settings.YOKUDEN.optionName to Constants.PUSHYOKUDEN,
    Settings.THISWEEK.optionName to Constants.PUSHTHISWEEK,
    Settings.NEWS.optionName to Constants.PUSHNEWS,
    Settings.FAVTOKUBETSU.optionName to Constants.PUSHFAVTOKUBETSU,
    Settings.FAVYOKUDEN.optionName to Constants.PUSHFAVYOKUDEN,
    Settings.FAVHARAI.optionName to Constants.PUSHFAVHARAI,
    Settings.FAVJOC.optionName to Constants.PUSHFAVJOC
)

enum class ActionType {
    SIGNUP,
    RESET_PASSWORD,
    CHANGE_FORGOTTEN_PASSWORD,
    CHANGE_CURRENT_PASSWORD
}

val jobList = listOf(
    "Choice",
    "Office worker",
    "Civil servant/organization employee",
    "Manager/company executive",
    "Self-employed",
    "Freelancer",
    "Temporary/Contract employee",
    "Part-time/Part-time job",
    "Student",
    "Full-time housewife/husband",
    "Unemployed",
    "Other"
)

val genderList = listOf("Choice", "Male", "Female", "Prefer not to say")

enum class UmacaAction {
    REGISTER,
    UPDATE
}

fun View.setAllEnabled(enabled: Boolean) {
    isEnabled = enabled
    if (this is ViewGroup) children.forEach { child -> child.setAllEnabled(enabled) }
}

fun View.setAllEnabledWithException(enabled: Boolean, exceptionView: View) {
    this.setAllEnabled(enabled)
    exceptionView.isEnabled = !enabled
}

fun FragmentActivity.blockUi(shouldBlockUi: Boolean) {
    if (shouldBlockUi) {
        window.setFlags(
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
        )
    } else {
        window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
    }
}

fun NavController.navigateSafely(direction: NavDirections, bundle: Bundle? = null) {
    val currentDestination = this.currentDestination
    if (currentDestination != null) {
        val navAction = currentDestination.getAction(direction.actionId)
        if (navAction != null) {
            val destinationId: Int = navAction.destinationId.orEmpty()
            val currentNode: NavGraph? =
                if (currentDestination is NavGraph) currentDestination else currentDestination.parent
            if (destinationId != 0 && currentNode != null && currentNode.findNode(destinationId) != null) {
                if (bundle == null) this.navigate(direction)
                else this.navigate(direction.actionId, bundle)
            }
        }
    }
}

private fun Int?.orEmpty(default: Int = 0): Int {
    return this ?: default
}

sealed class DayOfWeekType {
    object Sun : DayOfWeekType()
    object Sat : DayOfWeekType()
    object Holiday : DayOfWeekType()
}

sealed class SkipLoginDestination {
    object ClubTest : SkipLoginDestination()
    object VoteRef : SkipLoginDestination()
    object Umaca : SkipLoginDestination()
}

sealed class TabType {
    object DateTab : TabType()
    object PlaceTab : TabType()
}

var firstLogin = true

enum class UmacaStartDestination {
    HOME,
    PROFILE
}

enum class UserType(val type: String) {
    REGULAR("0"),
    TEST("9")
}

enum class NoticeType(val value: String) {
    NORMAL("0"),
    UPGRADE("1")
}

fun EditText.removeStyling() {
    filters += object : InputFilter.AllCaps() {
        override fun filter(
            source: CharSequence?, start: Int, end: Int, dest: Spanned?, dstart: Int, dend: Int
        ): CharSequence {
            return source.toString()
        }
    }
}

enum class SearchType {
    HORSE_SEARCH,
    JOCKEY_SEARCH
}

enum class FavAction(val value: Int) {
    JOCKEY_ADD(0),
    JOCKEY_DELETE(1),
    HORSE_ADD(2),
    HORSE_DELETE(3),
    JOCKEY_DELETE_FAV_PAGE(4),
    HORSE_DELETE_FAV_PAGE(5),
    JOCKEY_DELETE_FAV_PAGE_SUCCESS(6),
    HORSE_DELETE_FAV_PAGE_SUCCESS(7),
    JOCKEY_ADD_SEARCH_PAGE(8),
    HORSE_ADD_SEARCH_PAGE(9),
    HORSE_VIEW_DETAIL(10),
    JOCKEY_VIEW_DETAIL(11)
}

enum class HorseSex(val value: String) {
    MALE("1"),
    FEMALE("2"),
    PLUG("3")
}

enum class JockeyAffiliation(val value: String) {
    MIURA("1"),
    RITTO("2")
}

val searchInitialPairList = listOf(
    Pair("A group", "A"),
    Pair("K group", "K"),
    Pair("S group", "S"),
    Pair("T group", "T"),
    Pair("N group", "N"),
    Pair("H group", "H"),
    Pair("M group", "M"),
    Pair("Y group", "Y"),
    Pair("R group", "R"),
    Pair("W group", "W")
)