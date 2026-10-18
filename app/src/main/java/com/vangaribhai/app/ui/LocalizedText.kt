package com.vangaribhai.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import com.vangaribhai.app.ui.viewmodel.AppLanguage
import com.vangaribhai.app.ui.viewmodel.PostState

/** App-owned copy keeps the in-app EN | বাংলা toggle independent of the device locale. */
val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.EN }

@Composable
fun localized(english: String, bangla: String): String =
    if (LocalAppLanguage.current == AppLanguage.BN) bangla else english

@Composable
fun localizedStatus(state: PostState): String = when (state) {
    PostState.AVAILABLE -> localized("AVAILABLE", "সহজলভ্য")
    PostState.RESERVED -> localized("RESERVED", "সংরক্ষিত")
    PostState.COLLECTED -> localized("COLLECTED", "সংগৃহীত")
}

@Composable
fun localizedMaterial(material: String): String = when (material) {
    "Paper & Books" -> localized("Paper & Books", "কাগজ ও বই")
    "Paper & Carton" -> localized("Paper & Carton", "কাগজ ও কার্টন")
    "Metals" -> localized("Metals", "ধাতু")
    "E-Waste" -> localized("E-Waste", "ই-বর্জ্য")
    "Plastics" -> localized("Plastics", "প্লাস্টিক")
    else -> material
}

@Composable
fun localizedPostTitle(title: String): String = when (title) {
    "Newspapers and old books" -> localized(title, "খবরের কাগজ ও পুরোনো বই")
    "Sorted PET bottles and cans" -> localized(title, "বাছাই করা পিইটি বোতল ও ক্যান")
    "Iron grill cut-offs and metal frames" -> localized(title, "লোহার গ্রিলের টুকরা ও ধাতব ফ্রেম")
    "Old router, keyboard, and charging cables" -> localized(title, "পুরোনো রাউটার, কিবোর্ড ও চার্জিং কেবল")
    else -> title
}

@Composable
fun localizedFuzzyLocation(location: String): String = when (location) {
    "Dhanmondi • ~800m" -> localized(location, "ধানমন্ডি • ~৮০০ মি")
    "Badda • ~800m" -> localized(location, "বাড্ডা • ~৮০০ মি")
    "Mirpur • ~1 km" -> localized(location, "মিরপুর • ~১ কিমি")
    "Uttara • ~1.5 km" -> localized(location, "উত্তরা • ~১.৫ কিমি")
    else -> location
}

@Composable
fun localizedPostedAgo(postedAgo: String): String = when (postedAgo) {
    "18 min ago" -> localized(postedAgo, "১৮ মিনিট আগে")
    "42 min ago" -> localized(postedAgo, "৪২ মিনিট আগে")
    "1 hr ago" -> localized(postedAgo, "১ ঘণ্টা আগে")
    "Yesterday" -> localized(postedAgo, "গতকাল")
    else -> postedAgo
}
