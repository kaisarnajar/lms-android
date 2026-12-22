package com.darsequran.academy.ui.account

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.darsequran.academy.R
import com.darsequran.academy.data.remote.Profile
import com.darsequran.academy.data.remote.Roles
import com.darsequran.academy.data.remote.SessionUser
import com.darsequran.academy.ui.common.Avatar
import com.darsequran.academy.ui.common.Banner
import com.darsequran.academy.ui.common.HeroBox
import com.darsequran.academy.ui.common.Overline
import com.darsequran.academy.ui.common.Tone
import com.darsequran.academy.ui.common.heroButtonColors
import com.darsequran.academy.ui.theme.Brand
import com.darsequran.academy.ui.theme.FixedColors
import com.darsequran.academy.ui.theme.HeroUnderStatusBar

/** The emerald top of the Account tab: who is signed in, or the way to sign in. */
@Composable
internal fun AccountHeader(
    user: SessionUser?,
    profile: Profile?,
    onSignIn: () -> Unit,
    onRegister: () -> Unit,
    onEditProfile: () -> Unit,
) {
    HeroUnderStatusBar()
    HeroBox(Modifier.fillMaxWidth()) {
        Column(Modifier.windowInsetsPadding(WindowInsets.statusBars).padding(20.dp).padding(top = 8.dp)) {
            if (user == null) {
                GuestHeader(onSignIn, onRegister)
            } else {
                SignedInHeader(user, profile)
                if (profile?.profileComplete == false) {
                    Spacer(Modifier.height(14.dp))
                    val open = Modifier.clickable(onClick = onEditProfile)
                    Banner("Complete your profile to enrol in courses.", Tone.Warning, open)
                }
            }
        }
    }
}

@Composable
private fun GuestHeader(onSignIn: () -> Unit, onRegister: () -> Unit) {
    val tile = Modifier.size(64.dp).clip(RoundedCornerShape(16.dp)).background(FixedColors.ivory)
    Image(painterResource(R.drawable.logo), null, tile.padding(6.dp))
    Spacer(Modifier.height(14.dp))
    Overline("Darse Quran Academy", color = Brand.goldLight)
    Spacer(Modifier.height(4.dp))
    Text("Your academy account", style = MaterialTheme.typography.headlineMedium, color = Brand.onHero)
    Text(
        "Sign in to apply for courses, pay fees and follow your progress.",
        style = MaterialTheme.typography.bodyMedium,
        color = Brand.onHero.copy(alpha = 0.85f),
    )
    Spacer(Modifier.height(16.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(onSignIn, colors = heroButtonColors()) { Text("Sign in") }
        OutlinedButton(onRegister) { Text("Create account", color = Brand.onHero) }
    }
}

@Composable
private fun SignedInHeader(user: SessionUser, profile: Profile?) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Avatar(profile?.name ?: user.name, profile?.image ?: user.image, 72.dp, ring = true)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Overline(roleLabel(user.role) ?: "Student profile", color = Brand.goldLight)
            Text(
                profile?.name ?: user.name ?: "Student",
                style = MaterialTheme.typography.headlineSmall, color = Brand.onHero,
                maxLines = 2, overflow = TextOverflow.Ellipsis,
            )
            Text(
                user.email,
                style = MaterialTheme.typography.bodySmall,
                color = Brand.onHero.copy(alpha = 0.8f),
            )
            (profile?.registrationNumber ?: user.registrationNumber)?.let { StudentId(it) }
        }
    }
}

/** "Student ID: …" in the website's gold-edged pill. */
@Composable
private fun StudentId(number: String) {
    Text(
        "Student ID: $number",
        Modifier.padding(top = 8.dp).border(1.dp, Brand.goldLight.copy(alpha = 0.5f), CircleShape)
            .padding(horizontal = 12.dp, vertical = 4.dp),
        style = MaterialTheme.typography.labelMedium,
        color = Brand.goldLight,
    )
}

private fun roleLabel(role: String?): String? = when (role) {
    Roles.ADMIN -> "Administrator"
    Roles.DEVELOPER -> "Developer"
    Roles.TEACHER -> "Teacher"
    else -> null
}
