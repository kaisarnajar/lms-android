# Darse Quran Academy — Android app design

This is the design the app is built to. It covers who the app is for, how it is
organised, how it looks, and the decisions behind each choice.

## 1. Who it is for, and what they come to do

| Person | Comes to the app to… | How often |
|---|---|---|
| **Enrolled student** | see what's new in their course (announcements, private messages from the teacher), check attendance and marks, **pay the monthly fee**, download receipts | several times a week |
| **Applicant** | find a course, apply, pay the enrollment fee, wait for approval | a few times, then becomes a student |
| **Visitor / well-wisher** | read the daily verse, blog posts, fatwas, library books; buy books | occasionally |

So the app is designed around the **enrolled student**. Public content is still
easy to reach, but it never pushes the student's own courses down the screen.

## 2. Principles

1. **"What do I need to do?" first.** The home screen opens with the student's
   own situation: a fee that is due, a payment waiting for verification, a new
   private message. Everything else comes after.
2. **One tap to pay.** Paying a fee is the only task with money attached and the
   one most often abandoned on the website. The app opens the student's UPI app
   with the amount already filled in (`upi://pay`), then asks for the reference.
3. **Calm and dignified.** It is an Islamic academy: generous whitespace, a
   serif display face, gold used sparingly as an accent, Arabic text given room
   and a proper Naskh font. No loud colours, no gamification.
4. **Recognisably the website.** Deep green and gold, the same logo, serif
   headings, so a student moving between the site and the app feels at home.
   Where the website pattern does not suit a phone (long hero banners, a
   hamburger menu with fourteen entries), the app uses the native pattern.
5. **Works for guests.** Everything public works without an account; signing in
   is asked for only at the moment it is needed (apply, pay, comment, cart).
6. **Honest states.** Every list has a loading skeleton, an empty state that
   says what to do next, and an error state with a retry. Nothing is silent.

## 3. Navigation

A bottom navigation bar with **four tabs** for everyone. As on the website,
where staff see the whole public site plus one header link into their area,
staff get the same four tabs plus **one** more, placed before Account:
**Teach** for teachers, **Admin** for admins, **Developer** for developers.
Every role starts on Home.

| Tab | Icon | Contents |
|---|---|---|
| **Home** | house | greeting, action cards (fee due, pending payment, profile incomplete, verify e-mail), daily inspiration, my courses strip, announcements, featured courses / posts / books |
| **Courses** | book | *My courses* (when signed in) and the *catalogue*; course detail; inside an enrolled course: announcements, attendance, grades, fees |
| **Explore** | compass | the academy's content: blog, fatwa (read and ask), digital library, announcements, teachers |
| **Teach** / **Admin** / **Developer** | (staff only) | the teacher's courses, blogs and fatwa questions; or the admin dashboard: what needs action, then every group of the website's admin sidebar. Admin pages opened from a link open inside this tab |
| **Account** | person | profile and registration number, payments, waiver requests, reviews, bookstore orders, settings, contact, about, policies, sign out, delete account. For guests: sign in / create account, plus the public entries |

The **bookstore** is reached from Home (featured books) and Explore; the
**cart** is a top-bar icon on bookstore screens. **Notifications** are a bell in
the Home top bar with an unread badge.

Detail screens open on top of the tabs with a back arrow; the bottom bar hides
on detail screens so content gets the full height.

## 4. Visual language

### Colour

Built as a Material 3 colour scheme from the website's palette (`app/globals.css`,
the December 2026 redesign). The values live in `ui/theme/Theme.kt`.

| Role | Light | Dark | Source |
|---|---|---|---|
| primary, call to action | `#0A4936` emerald | `#B7D9C8` (buttons stay emerald) | `--primary-solid` |
| primaryContainer | `#F1EAD8` ivory, emerald text | see `Theme.kt` | `--accent-muted` |
| secondary (accent), `Brand.gold` | `#96700F` gold | `#E2BD58` | `--gold` |
| background / surface | `#F7F4EC` ivory | see `Theme.kt` | `--background` |
| cards and fields | `#FFFDF8` | see `Theme.kt` | `--surface` |
| hero | `#0A4936` → `#073D2D` → `#042A1F` | same | website PageHero |
| gold on the hero | `#E7C76A` text, `#D8AE45` buttons | same | `--gold-bright` |
| hairlines | `#E2DAC6` | `#30463A` | `--border` |

Primary buttons are **solid emerald with white text**. Gold buttons
(`heroButtonColors`) are only for emerald heroes; `GoldOutlineButton` is the
quieter second action. `FixedColors` holds the few colours that do not change
with the scheme (the hero's quote card, the logo's ivory tile, course pictures,
WhatsApp's green).

### Type

| Use | Face | Why |
|---|---|---|
| Headings and card titles | **Source Serif 4** (semibold) | the website's headings |
| Section headers | small gold capitals over a serif title, last word gold | the website's `section-kicker` and SplitSectionTitle |
| Body / UI | **Poppins** | the website's body face |
| Verses, hadith and the Arabic in articles | **Indo-Pak Nastaleeq** | the script of South Asian Qurans, as on the website |
| Other Arabic and Urdu | **Amiri** | classical Naskh, excellent diacritics |

Fonts are bundled in `res/font` (see FONTS.md). Poppins Bold is not bundled,
so bold maps to SemiBold.

### Shape, space, elevation

- Corner radius: 14dp cards, 10dp and 8dp for inputs and buttons, 16dp sheets
  and dialogs, full-round chips and filter pills.
- 4dp spacing grid; screen padding 20dp; card padding 16dp.
- Cards on `surfaceContainerLowest` (warm white) with a hairline outline and a soft
  shadow, like the website's `surface-card`.

### Signature elements

- **Emerald hero** on Home, course detail, Account and sign-in: a faint pattern
  of crosses, a gold kicker, a white serif title and a gold hairline at its foot.
- **Seek knowledge** card in the visitor's hero: the hadith in ivory and gold on
  deep emerald, a gold band along the top and thin gold corner brackets.
- **Daily wisdom** card: a gold band along the top, the Arabic centred with
  generous line height, a line-diamond-line divider, the translation in serif,
  the reference in small capitals.
- **Course pictures** (`CourseThumbnail`): the category's icon in a ring, lit from
  behind on a dark ground.
- **WhatsApp button** floating on Home, as on every page of the website.
- **Status chips**, worded and coloured as on the website: pending (amber),
  approved and completed (green), active and info (violet), rejected or
  declined (red), always with a text label as well as colour.

## 5. Key screens

### Home (signed in)
1. Top bar: logo mark + "Assalamu alaikum, *Name*", bell with badge.
2. **Action cards**, only when relevant: "Your March fee is due — Pay ₹349",
   "Payment under review", "Complete your profile to enrol", "Verify your e-mail".
3. **My courses**: horizontal cards with course title, teacher, roll number, a
   status chip; tapping opens the course.
4. The website's homepage, in its order: **Daily wisdom**, **Our Courses**,
   **Academy Announcements**, **Latest Articles**, **Study Materials**,
   **Recommended Books**, **Fatwa Section** (with "Ask a question") and **What our
   students say**.

Guests see the website's hero instead of 2 and 3, and the sections that introduce
the academy: **Our Excellence**, **About us**, **5+ years of experience** and
**What you'll learn**. Signed-in students know the academy, so those are left out.

### Course detail
Emerald header (category, title, level chip), then the course picture, **Key
facts** (start, duration, level, fees, class format and size, languages,
certificate, teacher), **About this course**, **Your teacher** and **Fees and
enrollment**. A **sticky bottom bar** shows the single next action for this user:
*Sign in to apply · Apply · Pay enrollment fee · Payment under review · Request
declined — apply again · Open course*.

### Enrolled course ("Open course")
Header with roll number, then tabs: **Updates** (course announcements + private
messages, attachments open through the API), **Attendance** (percentage ring +
dated list), **Grades** (each exam with marks / max and a total), **Fees**
(paid periods, pay next period).

### Pay (bottom sheet, three steps)
1. **Amount**: base fee, optional waiver selector showing the amount for each,
   the period (month + year) for course fees.
2. **Pay**: "Pay ₹349 with a UPI app" (opens the chooser with payee, amount and
   note filled in), plus copyable UPI ID and bank details for manual transfer.
3. **Confirm**: the transaction reference (UTR) and an optional screenshot
   (system photo picker), then submit. The amount shown is sent as
   `expectedAmountPaise` so a changed price is caught, not charged.

A 100% waiver skips step 2.

### Bookstore
Two-column grid of book covers with price and MRP strike-through; book detail;
cart (quantity steppers, unavailable books called out); checkout with the
server's price quote (subtotal, shipping by weight, total), delivery address,
then the same UPI pay step as fees.

### Account
Profile header (photo, name, registration number, e-mail), then grouped lists:
*My learning* (payments & receipts, waiver requests, reviews), *Bookstore*
(orders), *Settings* (edit profile, change password, theme), *Academy* (contact,
about, questions & answers, privacy, terms), *Danger zone* (sign out, delete account).

### About
The website's page: the leaders on their own cards (photo, role pill, what they do
now), then the supervising scholars and the executive committee, each with a
photo or gold initials.

### Site analytics (Admin and Developer)
Opened from *System Settings* on the dashboard. Pills for the last 7, 28 or 90 days,
four figures, then **Most visited pages**, **Visitors** and **Country and device**.
Tapping a signed-in visitor adds the pages they viewed, with "Clear visitor filter".
Without Google Analytics on the server, the page says it is not connected.

### Readers
Blog post and fatwa answer render the sanitised HTML in native text with the
serif face; images in a gallery. In a blog post a whole Arabic paragraph is set large
and Arabic inside a sentence slightly larger than it; Urdu is left alone. A fatwa shows the question and, with a gold edge,
the answer on separate cards.

## 6. Architecture

- Kotlin, Jetpack Compose, Material 3; single activity; Navigation Compose with
  type-safe routes.
- MVVM: a `ViewModel` per screen exposing one `StateFlow<UiState>`;
  repositories own network calls; a small manual DI container (`AppContainer`)
  instead of a framework, to keep the build simple.
- Networking: Retrofit + OkHttp + kotlinx.serialization. An `Authenticator`
  refreshes the access token **once, behind a mutex** (refresh tokens are single
  use), and signs the user out when refresh fails.
- Session: DataStore.
- Images: Coil.
- Two builds. Release always talks to `https://darsequranacademy.com` and
  doesn't contain the staging URL. Debug (the developer's own, never shared)
  starts on staging and switches in Account → Server; each server keeps its
  own sign-in.
- Google sign-in through Credential Manager, using `GOOGLE_WEB_CLIENT_ID` from
  `local.properties`; the button is hidden while that ID is not set.
