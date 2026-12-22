package com.darsequran.academy.ui.common

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.darsequran.academy.R
import com.darsequran.academy.data.remote.Contact
import com.darsequran.academy.ui.theme.FixedColors

/** The WhatsApp chat with the academy, with its usual first message; null when no number is set. */
internal fun whatsAppUrl(contact: Contact?): String? {
    val number = contact?.whatsapp.orEmpty().filter(Char::isDigit)
    if (number.isEmpty()) return null
    val message = java.net.URLEncoder.encode(contact?.whatsappDefaultMessage.orEmpty(), "UTF-8").replace("+", "%20")
    return "https://wa.me/$number" + if (message.isEmpty()) "" else "?text=$message"
}

/** The website's round WhatsApp help button; nothing until the academy's number is known. */
@Composable
fun WhatsAppButton(contact: Contact?, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val url = whatsAppUrl(contact) ?: return
    FloatingActionButton(
        onClick = { openWeb(context, url) },
        modifier = modifier.size(56.dp),
        shape = CircleShape,
        containerColor = FixedColors.whatsApp,
        contentColor = Color.White,
    ) { Icon(painterResource(R.drawable.ic_whatsapp), "Chat with us on WhatsApp", Modifier.size(28.dp)) }
}
