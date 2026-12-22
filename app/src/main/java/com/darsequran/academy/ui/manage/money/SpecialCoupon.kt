package com.darsequran.academy.ui.manage.money

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.darsequran.academy.ui.common.Load
import com.darsequran.academy.data.staff.formOf
import com.darsequran.academy.data.staff.money.MoneyApi
import com.darsequran.academy.ui.common.academyToday
import com.darsequran.academy.ui.manage.common.FormDateField
import com.darsequran.academy.ui.manage.common.FormDropdown
import com.darsequran.academy.ui.manage.common.FormNumberField
import com.darsequran.academy.ui.manage.common.FormScreen
import com.darsequran.academy.ui.manage.common.FormTextField
import com.darsequran.academy.ui.manage.common.rememberActionRunner
import com.darsequran.academy.ui.manage.common.rememberLoader
import java.security.SecureRandom

internal const val COUPON_CODE_MAX = 32

/** "Both fees" also makes a second code ending in "-C", which has to fit too. */
private const val BOTH_CODE_MAX = 30
private const val SPECIAL_PREFIX = "SPC-"
private const val SUGGESTED_LENGTH = 6
private const val DEFAULT_VALID_DAYS = 30L
private const val MAX_PERCENT = 100
private const val PERCENT_DIGITS = 3

/** Letters and digits that are not mistaken for each other (the website's utils/coupon-code.ts). */
internal const val COUPON_CODE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

internal fun suggestCouponCode(prefix: String = ""): String {
    val random = SecureRandom()
    return prefix + (1..SUGGESTED_LENGTH)
        .map { COUPON_CODE_ALPHABET[random.nextInt(COUPON_CODE_ALPHABET.length)] }.joinToString("")
}

/** What the new coupon covers, in the website's words. */
internal fun specialCouponCovers(applyTo: String): String = when (applyTo) {
    "BOTH" ->
        "Creates two codes: one for the enrollment fee, and the same code ending in -C for one course-fee payment."
    "COURSE" -> "Covers one course-fee payment."
    else -> "Covers the enrollment fee."
}

/** A coupon's code, with "Generate" for a random one. */
@Composable
internal fun CouponCodeField(code: String, maxLength: Int, prefix: String, onChange: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        FormTextField(
            "Coupon code", code, { onChange(it.uppercase()) }, Modifier.weight(1f),
            capitalization = KeyboardCapitalization.Characters, maxLength = maxLength,
        )
        TextButton({ onChange(suggestCouponCode(prefix)) }, Modifier.padding(top = 10.dp)) { Text("Generate") }
    }
}

/** The website's "Create Special Coupon": a discount issued straight to one student, without a waiver request. */
@Composable
fun SpecialCouponScreen(onBack: () -> Unit) {
    val runner = rememberActionRunner()
    val courses = rememberLoader("money-coupon-courses") { service<MoneyApi>().coupons("DEFAULT", 1).courses }
    val loaded = courses.state.collectAsStateWithLifecycle().value
    val options = (loaded as? Load.Ready)?.value.orEmpty().map { it.id to it.title }
    var courseId by rememberSaveable { mutableStateOf("") }
    var applyTo by rememberSaveable { mutableStateOf("BOTH") }
    var student by rememberSaveable { mutableStateOf<String?>(null) }
    var validFrom by rememberSaveable { mutableStateOf(academyToday().toString()) }
    var validUntil by rememberSaveable { mutableStateOf(academyToday().plusDays(DEFAULT_VALID_DAYS).toString()) }
    var percentage by rememberSaveable { mutableStateOf("") }
    var code by rememberSaveable { mutableStateOf(suggestCouponCode(SPECIAL_PREFIX)) }
    val userId = decodeFilters(student)["studentId"].orEmpty()
    val codeMax = if (applyTo == "BOTH") BOTH_CODE_MAX else COUPON_CODE_MAX
    val complete = listOf(courseId, userId, validFrom, validUntil, code).none { it.isBlank() } &&
        code.length <= codeMax && percentage.toIntOrNull() in 1..MAX_PERCENT

    FormScreen(
        "Create special coupon", onBack, runner.busy, snackbar = runner.snackbar, saveLabel = "Create coupon",
        canSave = complete,
        loadError = (loaded as? Load.Failed)?.message, onRetry = { courses.reload(showLoading = true) },
        onSave = {
            val parts = formOf {
                text("courseId", courseId); text("applyTo", applyTo); text("userId", userId)
                text("validFrom", validFrom); text("validUntil", validUntil)
                text("percentage", percentage); text("code", code.trim())
            }
            val created = "Special coupon created."
            runner.run({ service<MoneyApi>().createSpecialCoupon(parts) }, success = created) { onBack() }
        },
    ) {
        Text(
            "For one student only. They get an email and a notification with the code.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FormDropdown("Course", options, courseId, { courseId = it }, placeholder = "Choose a course")
        FormDropdown(
            "Fee type", applyToOptions, applyTo, { applyTo = it }, supporting = specialCouponCovers(applyTo),
        )
        StudentFilter(student) { student = it }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FormDateField("Valid from", validFrom, { validFrom = it }, Modifier.weight(1f))
            FormDateField("Valid until", validUntil, { validUntil = it }, Modifier.weight(1f))
        }
        FormNumberField("Discount percentage (%)", percentage, { percentage = it.take(PERCENT_DIGITS) })
        CouponCodeField(code, codeMax, SPECIAL_PREFIX) { code = it }
        if (applyTo == "BOTH" && code.isNotBlank()) Text(
            "Course-fee code: $code-C",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
