package com.imt.test.common.extension

import android.app.Activity
import androidx.annotation.IdRes
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager

fun Fragment.addChildFragment(fragmentManager: FragmentManager, @IdRes container: Int, fragment: Fragment, addToBackStack: Boolean = false) {

    val transaction = fragmentManager.beginTransaction()
    transaction.add(container, fragment, fragment::class.java.name)
    if (addToBackStack) {
        transaction.addToBackStack(fragment::class.java.name)
    }
    transaction.commit()
}

fun Fragment.replaceChildFragment(fragmentManager: FragmentManager, @IdRes container: Int, fragment: Fragment, addToBackStack: Boolean = false) {

    val transaction = fragmentManager.beginTransaction()
    transaction.replace(container, fragment, fragment::class.java.name)
    if (addToBackStack) {
        transaction.addToBackStack(fragment::class.java.name)
    }
    transaction.commit()
}

fun Activity.replaceFragment(fragmentManager: FragmentManager, @IdRes container: Int, fragment: Fragment, addToBackStack: Boolean = false) {

    val transaction = fragmentManager.beginTransaction()
    transaction.replace(container, fragment, fragment::class.java.name)
    if (addToBackStack) {
        transaction.addToBackStack(fragment::class.java.name)
    }
    transaction.commit()
}