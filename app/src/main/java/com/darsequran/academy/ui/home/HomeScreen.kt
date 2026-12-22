package com.darsequran.academy.ui.home

import com.darsequran.academy.ui.account.ResendState
import com.darsequran.academy.ui.account.resendLabel
import com.darsequran.academy.ui.account.resendOutcome
import com.darsequran.academy.ui.theme.HeroUnderStatusBar
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.MarkEmailUnread
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.darsequran.academy.R
import com.darsequran.academy.data.ApiResult
import com.darsequran.academy.data.Session
import com.darsequran.academy.data.remote.BlogPost
import com.darsequran.academy.data.remote.Book
import com.darsequran.academy.data.remote.Course
import com.darsequran.academy.data.remote.Enrollment
import com.darsequran.academy.data.remote.Fatwa
import com.darsequran.academy.data.remote.HomeResponse
import com.darsequran.academy.data.remote.SiteAnnouncement
import com.darsequran.academy.data.repo.AcademyRepository
import com.darsequran.academy.data.repo.AuthRepository
import com.darsequran.academy.data.repo.orNull
import com.darsequran.academy.ui.common.ReloadOnReturn
import com.darsequran.academy.ui.common.AppCard
import com.darsequran.academy.ui.common.Avatar
import com.darsequran.academy.ui.common.ErrorState
import com.darsequran.academy.ui.common.GoldOutlineButton
import com.darsequran.academy.ui.common.HeroBox
import com.darsequran.academy.ui.common.Overline
import com.darsequran.academy.ui.common.PriceLine
import com.darsequran.academy.ui.common.RemoteImage
import com.darsequran.academy.ui.common.SectionHeader
import com.darsequran.academy.ui.common.SkeletonList
import com.darsequran.academy.ui.common.StatusChip
import com.darsequran.academy.ui.common.feeFrequencySuffix
import com.darsequran.academy.ui.common.formatDate
import com.darsequran.academy.ui.common.rememberPlainText
import com.darsequran.academy.ui.common.relativeTime
import com.darsequran.academy.ui.common.rupees
import com.darsequran.academy.ui.common.statusLabel
import com.darsequran.academy.ui.common.vmFactory
import com.darsequran.academy.ui.theme.Brand
import com.darsequran.academy.ui.common.academyToday
import com.darsequran.academy.ui.common.feePeriod
import com.darsequran.academy.ui.common.monthlyFeeDue
import com.darsequran.academy.data.remote.EnrollmentStatus
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.TextButton
import com.darsequran.academy.data.remote.LibraryItem
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Something the student should do now, shown at the top of Home. */
data class ActionCard(val kind: Kind, val title: String, val message: String, val courseId: String? = null, val courseTitle: String? = null) {
    enum class Kind { PayEnrollment, PayCourseFee, UnderReview, CompleteProfile, VerifyEmail }
}

data class HomeState(
    val loading: Boolean = true,
    val refreshing: Boolean = false,
    val error: String? = null,
    val content: HomeResponse? = null,
    val session: Session? = null,
    val enrollments: List<Enrollment> = emptyList(),
    val actions: List<ActionCard> = emptyList(),
    val unread: Int = 0,
    val resend: ResendState = ResendState(),
)

class HomeViewModel(private val repo: AcademyRepository, private val auth: AuthRepository) : ViewModel() {
    private val _state = MutableStateFlow(HomeState(content = repo.cachedHome(), loading = repo.cachedHome() == null))
    val state: StateFlow<HomeState> = _state.asStateFlow()

    init {
        viewModelScope.launch { auth.session.collect { s -> _state.update { it.copy(session = s) } } }
        // A token refresh emits a new session for the same user: only a different user (or none) needs a reload.
        viewModelScope.launch { auth.session.map { it?.user?.id }.distinctUntilChanged().collect { load() } }
    }

    private var loadJob: Job? = null

    fun refresh() = load(refreshing = true)

    /** Sends the verification link again; once sent, the button stays "Sent" (as on the website). */
    fun resendVerification() {
        val email = auth.session.value?.user?.email ?: return
        val current = _state.value.resend
        if (current.sending || current.sent) return
        _state.update { it.copy(resend = ResendState(sending = true)) }
        viewModelScope.launch {
            val result = auth.resendVerification(email)
            _state.update { it.copy(resend = resendOutcome(result)) }
        }
    }
    fun reload() = load()

    /** The newest load wins: a slower one started for the previous session must not overwrite it (or its user's data). */
    private fun load(refreshing: Boolean = false) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch { loadNow(refreshing) }
    }

    private suspend fun loadNow(refreshing: Boolean) = coroutineScope {
        _state.update { it.copy(refreshing = refreshing, error = null) }
        val signedIn = auth.session.value != null
        val home = async { repo.home() }
        val enrollments = async { if (signedIn) repo.enrollments().orNull() ?: emptyList() else emptyList() }
        val history = async { if (signedIn) repo.paymentHistory().orNull() else null }
        val profile = async { if (signedIn) auth.profile().orNull() else null }
        val unread = async { if (signedIn) repo.notifications(1, unreadOnly = true).orNull()?.unreadCount ?: 0 else 0 }

        // A cold start shows the last run's home screen while the new one loads.
        if (_state.value.content == null) {
            repo.lastHome()?.let { saved ->
                _state.update { if (it.content == null) it.copy(content = saved, loading = false) else it }
            }
        }
        // The page shows as soon as its content arrives; the student's own cards follow when their calls answer.
        val homeResult = home.await()
        _state.update {
            it.copy(
                loading = false,
                content = (homeResult as? ApiResult.Ok)?.value ?: it.content,
                error = (homeResult as? ApiResult.Err)?.message?.takeIf { _ -> it.content == null },
            )
        }

        val list = enrollments.await()
        val submissions = history.await()?.submissions.orEmpty()
        val me = profile.await()

        val actions = buildList {
            if (me != null && me.emailVerified == null) add(ActionCard(ActionCard.Kind.VerifyEmail, "Verify your e-mail", "Check your inbox for the link. You need it to enrol and pay."))
            if (me != null && !me.profileComplete) add(ActionCard(ActionCard.Kind.CompleteProfile, "Complete your profile", "Your details are needed before you can enrol in a course."))
            val pending = submissions.filter { it.status == "pending_verification" }
            for (e in list) {
                val course = e.course ?: continue
                val pendingHere = pending.filter { it.courseId == e.courseId }
                if (e.status == "awaiting_enrollment_fee" && pendingHere.none { it.paymentType == "enrollment" }) {
                    add(ActionCard(ActionCard.Kind.PayEnrollment, "Pay the enrollment fee", "${course.title} · ${rupees(course.priceInrPaise)}", course.id, course.title))
                }
                if (monthlyFeeDue(e, submissions)) {
                    add(ActionCard(ActionCard.Kind.PayCourseFee, "${feePeriod(academyToday())} fee is due", "${course.title} · ${rupees(course.monthlyFeeInrPaise)}", course.id, course.title))
                }
            }
            if (pending.isNotEmpty()) add(ActionCard(ActionCard.Kind.UnderReview, "Payment under review", if (pending.size == 1) "The academy will confirm it shortly." else "${pending.size} payments are being verified."))
        }

        _state.update {
            it.copy(
                refreshing = false,
                enrollments = list,
                actions = actions,
                unread = unread.await(),
            )
        }
    }
}

/** The pages Home's section headings and visitor sections lead to. */
data class HomeLinks(
    val announcements: () -> Unit,
    val blog: () -> Unit,
    val fatwas: () -> Unit,
    val askFatwa: () -> Unit,
    val contact: () -> Unit,
    val about: () -> Unit,
)

// Baselined for its size before the library and testimonials callbacks changed its signature.
@Suppress("FunctionNaming", "LongMethod", "CyclomaticComplexMethod")
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onOpenCourse: (String) -> Unit,
    onOpenLearn: (Enrollment) -> Unit,
    onPay: (courseId: String, type: String, title: String) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenBlogPost: (String) -> Unit,
    onOpenFatwa: (String) -> Unit,
    onOpenBook: (String) -> Unit,
    onOpenAnnouncement: (String) -> Unit,
    onSeeCourses: () -> Unit,
    onSeeBookstore: () -> Unit,
    onSignIn: () -> Unit,
    onEditProfile: () -> Unit,
    onPayments: () -> Unit,
    onOpenLibraryItem: (String) -> Unit,
    onSeeLibrary: () -> Unit,
    onWriteReview: () -> Unit,
    links: HomeLinks,
    vm: HomeViewModel = viewModel(factory = vmFactory { HomeViewModel(it.repo, it.auth) }),
) {
    val state by vm.state.collectAsStateWithLifecycle()
    ReloadOnReturn(vm::reload)

    PullToRefreshBox(isRefreshing = state.refreshing, onRefresh = vm::refresh, modifier = Modifier.fillMaxSize()) {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 96.dp)) {
            item {
                HomeHero(state.session, state.unread, onOpenNotifications, onSignIn, onSeeCourses, links.contact)
            }

            val content = state.content
            if (content == null) {
                item { if (state.error != null) ErrorState(state.error!!, vm::refresh) else SkeletonList(4) }
                return@LazyColumn
            }

            if (state.actions.isNotEmpty()) {
                item { Spacer(Modifier.height(20.dp)) }
                items(state.actions) { action ->
                    ActionCardView(action, Modifier.padding(horizontal = 20.dp, vertical = 5.dp)) {
                        when (action.kind) {
                            ActionCard.Kind.PayEnrollment -> onPay(action.courseId!!, "enrollment", action.courseTitle!!)
                            ActionCard.Kind.PayCourseFee -> onPay(action.courseId!!, "course", action.courseTitle!!)
                            ActionCard.Kind.UnderReview -> onPayments()
                            ActionCard.Kind.CompleteProfile -> onEditProfile()
                            ActionCard.Kind.VerifyEmail -> onEditProfile()
                        }
                    }
                    if (action.kind == ActionCard.Kind.VerifyEmail) {
                        VerifyEmailResend(state.resend, vm::resendVerification)
                    }
                }
            }

            if (state.session != null && state.enrollments.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(24.dp))
                    SectionHeader("My Courses", action = "All", onAction = onSeeCourses)
                }
                item {
                    LazyRow(contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(state.enrollments, key = { it.id }) { e -> MyCourseCard(e) { if (EnrollmentStatus.opensLearn(e.status)) onOpenLearn(e) else onOpenCourse(e.courseId) } }
                    }
                }
            }

            val visitor = state.session == null
            if (visitor) excellence()
            content.dailyInspiration?.let {
                item { InspirationCard(it, Modifier.padding(start = 20.dp, end = 20.dp, top = 32.dp)) }
            }

            if (content.courses.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(32.dp))
                    SectionHeader(
                        "Our Courses", kicker = "Learn with us",
                        action = "View all", onAction = onSeeCourses,
                    )
                }
                item {
                    LazyRow(contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(content.courses, key = { it.id }) { CourseTile(it) { onOpenCourse(it.id) } }
                    }
                }
            }

            if (content.announcements.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(32.dp))
                    SectionHeader(
                        "Academy Announcements", kicker = "Stay informed",
                        action = "View all", onAction = links.announcements,
                    )
                }
                item {
                    LazyRow(contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(content.announcements, key = { it.id }) { AnnouncementCard(it) { onOpenAnnouncement(it.id) } }
                    }
                }
            }

            if (content.blogPosts.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(32.dp))
                    SectionHeader(
                        "Latest Articles", kicker = "From the academy",
                        action = "View all", onAction = links.blog,
                    )
                }
                items(content.blogPosts.take(3), key = { "b" + it.id }) { post ->
                    BlogRow(post, Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) { onOpenBlogPost(post.id) }
                }
            }

            if (content.libraryItems.isNotEmpty()) libraryItems(content.libraryItems, onOpenLibraryItem, onSeeLibrary)

            if (content.books.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(32.dp))
                    SectionHeader(
                        "Recommended Books", kicker = "Bookstore",
                        action = "Shop", onAction = onSeeBookstore,
                    )
                }
                item {
                    LazyRow(contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(content.books, key = { it.id }) { BookTile(it) { onOpenBook(it.id) } }
                    }
                }
            }

            // Always here, as on the website: with no published answers yet, a question can still be asked.
            item {
                Spacer(Modifier.height(32.dp))
                SectionHeader(
                    "Fatwa Section", kicker = "Ask the scholars",
                    description = "Clear, trustworthy answers to your questions about Islam.",
                    action = "View all", onAction = links.fatwas,
                )
            }
            items(content.fatwas.take(3), key = { "f" + it.id }) { fatwa ->
                FatwaRow(fatwa, Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) { onOpenFatwa(fatwa.id) }
            }
            item { AskScholarsButton(links.askFatwa) }

            if (visitor) aboutAcademy(links.about)
            testimonials(content.reviews, onWriteReview)
            if (visitor) learningAreas(onSeeCourses)
        }
    }
}

// ---------------------------------------------------------------- parts

@Composable
private fun HomeHero(
    session: Session?,
    unread: Int,
    onNotifications: () -> Unit,
    onSignIn: () -> Unit,
    onCourses: () -> Unit,
    onContact: () -> Unit,
) {
    HeroUnderStatusBar()
    HeroBox(Modifier.fillMaxWidth()) {
        Column(Modifier.windowInsetsPadding(WindowInsets.statusBars).padding(start = 20.dp, end = 8.dp, top = 8.dp, bottom = 20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(R.drawable.logo), "Darse Quran Academy", Modifier.size(40.dp).clip(CircleShape).background(Color.White))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Assalamu alaikum", style = MaterialTheme.typography.bodySmall, color = Brand.onHeroMuted)
                    Text(
                        session?.user?.name?.split(" ")?.firstOrNull() ?: "Darse Quran Academy",
                        style = MaterialTheme.typography.titleLarge,
                        color = Brand.onHero,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (session != null) {
                    IconButton(onClick = onNotifications) {
                        BadgedBox(badge = { if (unread > 0) Badge(containerColor = Brand.goldSoft, contentColor = Brand.onGold) { Text(if (unread > 9) "9+" else "$unread") } }) {
                            Icon(Icons.Rounded.Notifications, "Notifications", tint = Brand.onHero)
                        }
                    }
                } else {
                    Text(
                        "Sign in",
                        style = MaterialTheme.typography.labelLarge,
                        color = Brand.goldSoft,
                        modifier = Modifier.clip(CircleShape).clickable(onClick = onSignIn).padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                }
            }
            if (session == null) VisitorHero(onCourses, onContact)
        }
    }
}

@Composable
private fun ActionCardView(action: ActionCard, modifier: Modifier, onClick: () -> Unit) {
    val (icon, tint, bg) = when (action.kind) {
        ActionCard.Kind.PayEnrollment, ActionCard.Kind.PayCourseFee -> Triple(Icons.Rounded.Payments, Brand.warning, Brand.warningContainer)
        ActionCard.Kind.UnderReview -> Triple(Icons.Rounded.HourglassTop, Brand.info, Brand.infoContainer)
        ActionCard.Kind.CompleteProfile -> Triple(Icons.Rounded.Badge, MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer)
        ActionCard.Kind.VerifyEmail -> Triple(Icons.Rounded.MarkEmailUnread, Brand.danger, Brand.dangerContainer)
    }
    AppCard(modifier.fillMaxWidth(), onClick = onClick, contentPadding = PaddingValues(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).clip(CircleShape).background(bg), contentAlignment = Alignment.Center) { Icon(icon, null, tint = tint) }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(action.title, style = MaterialTheme.typography.titleMedium)
                Text(action.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            ActionIcon(Icons.AutoMirrored.Rounded.ArrowForward)
        }
    }
}

@Composable
private fun ActionIcon(icon: ImageVector) = Icon(icon, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))

@Composable
private fun MyCourseCard(enrollment: Enrollment, onClick: () -> Unit) {
    val course = enrollment.course
    val (label, tone) = statusLabel(enrollment.status)
    AppCard(Modifier.width(250.dp), onClick = onClick) {
        StatusChip(label, tone)
        Spacer(Modifier.height(10.dp))
        Text(course?.title ?: "Course", style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.height(44.dp))
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(course?.teacher?.name, course?.teacher?.imageUrl, 26.dp)
            Spacer(Modifier.width(8.dp))
            Text(course?.teacher?.name ?: "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, modifier = Modifier.weight(1f))
            enrollment.rollNumber?.let { Text("Roll $it", style = MaterialTheme.typography.labelMedium, color = Brand.gold) }
        }
    }
}

@Composable
private fun AnnouncementCard(item: SiteAnnouncement, onClick: () -> Unit) {
    AppCard(Modifier.width(280.dp), onClick = onClick, contentPadding = PaddingValues(0.dp)) {
        if (item.images.isNotEmpty()) {
            RemoteImage(item.images.first().imagePath, null, Modifier.fillMaxWidth().height(120.dp))
        }
        Column(Modifier.padding(14.dp)) {
            Overline(item.eventDate?.let { formatDate(it) } ?: relativeTime(item.createdAt))
            Spacer(Modifier.height(4.dp))
            Text(item.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(4.dp))
            Text(rememberPlainText(item.body), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun CourseTile(course: Course, onClick: () -> Unit) {
    AppCard(Modifier.width(240.dp), onClick = onClick, contentPadding = PaddingValues(0.dp)) {
        HeroBox(Modifier.fillMaxWidth().height(86.dp)) {
            Column(Modifier.padding(14.dp)) {
                Overline(course.category.ifBlank { "Course" }, color = Brand.goldSoft)
                Spacer(Modifier.height(4.dp))
                Text(course.level, style = MaterialTheme.typography.labelMedium, color = Brand.onHeroMuted)
            }
        }
        Column(Modifier.padding(14.dp)) {
            Text(course.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.height(44.dp))
            Spacer(Modifier.height(6.dp))
            Text(course.teacher?.name ?: "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(if (course.monthlyFeeInrPaise > 0) rupees(course.monthlyFeeInrPaise) else "Free", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                if (course.monthlyFeeInrPaise > 0) {
                    Spacer(Modifier.width(4.dp))
                    Text(feeFrequencySuffix(course.feeFrequency), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun BlogRow(post: BlogPost, modifier: Modifier = Modifier, onClick: () -> Unit) {
    AppCard(modifier.fillMaxWidth(), onClick = onClick, contentPadding = PaddingValues(12.dp)) {
        Row {
            RemoteImage(post.images.firstOrNull()?.imagePath, null, Modifier.size(76.dp).clip(MaterialTheme.shapes.medium))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(post.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(4.dp))
                Text(rememberPlainText(post.excerpt ?: post.body), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(4.dp))
                Text(listOfNotNull(post.createdBy?.name, formatDate(post.createdAt)).joinToString(" · "), style = MaterialTheme.typography.labelSmall, color = Brand.gold)
            }
        }
    }
}

@Composable
fun FatwaRow(fatwa: Fatwa, modifier: Modifier = Modifier, onClick: () -> Unit) {
    AppCard(modifier.fillMaxWidth(), onClick = onClick) {
        Overline(fatwa.category)
        Spacer(Modifier.height(4.dp))
        Text(fatwa.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(4.dp))
        Text(rememberPlainText(fatwa.answer), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

/** The website's "Ask a question" button that closes the Fatwa section. */
@Composable
private fun AskScholarsButton(onAsk: () -> Unit) {
    GoldOutlineButton("Ask a question", onAsk, Modifier.padding(horizontal = 20.dp, vertical = 12.dp))
}

@Composable
fun BookTile(book: Book, modifier: Modifier = Modifier.width(150.dp), onClick: () -> Unit) {
    Column(modifier.clickable(onClick = onClick)) {
        RemoteImage(book.imagePath, book.title, Modifier.fillMaxWidth().aspectRatio(0.72f).clip(MaterialTheme.shapes.medium))
        Spacer(Modifier.height(8.dp))
        Text(book.title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Text(book.author, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(2.dp))
        PriceLine(book.priceInrPaise, book.mrpInrPaise)
    }
}

// ------------------------------------------------- library and testimonials (the website's homepage sections)

private const val CARD_IMAGE_RATIO = 16f / 9f

/** The website's FeaturedResources: "Study Materials" from the digital library. */
private fun LazyListScope.libraryItems(items: List<LibraryItem>, onOpen: (String) -> Unit, onSeeAll: () -> Unit) {
    item {
        Spacer(Modifier.height(32.dp))
        SectionHeader(
            "Study Materials", kicker = "Digital library",
            action = "View all", onAction = onSeeAll,
        )
    }
    item {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(items, key = { "l" + it.id }) { LibraryCard(it) { onOpen(it.id) } }
        }
    }
}

@Suppress("FunctionNaming") // a composable, named like one
@Composable
private fun LibraryCard(item: LibraryItem, onClick: () -> Unit) {
    AppCard(Modifier.width(260.dp), onClick = onClick, contentPadding = PaddingValues(0.dp)) {
        if (item.imagePath != null) {
            RemoteImage(item.imagePath, item.title, Modifier.fillMaxWidth().aspectRatio(CARD_IMAGE_RATIO))
        }
        Column(Modifier.padding(14.dp)) {
            if (item.topic.isNotBlank()) Overline(item.topic)
            Spacer(Modifier.height(4.dp))
            Text(item.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (item.author.isNotBlank()) {
                Text(
                    "by ${item.author}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            val facts = listOf(item.level, item.language).filter { it.isNotBlank() }
            if (facts.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text(facts.joinToString(" · "), style = MaterialTheme.typography.labelSmall, color = Brand.gold)
            }
        }
    }
}

/** The website's "Resend Verification Email" button, under the verify-email card, with its outcome. */
@Suppress("FunctionNaming") // a composable, named like one
@Composable
private fun VerifyEmailResend(state: ResendState, onResend: () -> Unit) {
    Column(Modifier.padding(horizontal = 20.dp)) {
        TextButton(onResend, enabled = !state.sending && !state.sent) { Text(resendLabel(state)) }
        state.message?.let {
            Text(
                it,
                style = MaterialTheme.typography.labelSmall,
                color = if (state.sent) Brand.success else Brand.danger,
                modifier = Modifier.padding(start = 12.dp, bottom = 6.dp),
            )
        }
    }
}
