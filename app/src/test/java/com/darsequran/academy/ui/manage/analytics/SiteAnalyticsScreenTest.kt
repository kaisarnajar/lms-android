package com.darsequran.academy.ui.manage.analytics

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.darsequran.academy.data.CurrentEnvironment
import com.darsequran.academy.testing.waitUntilSettled
import mockwebserver3.Dispatcher
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.RecordedRequest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Collections

@RunWith(AndroidJUnit4::class)
class SiteAnalyticsScreenTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val server = MockWebServer()
    private val queries = Collections.synchronizedList(mutableListOf<String?>())
    private var answer: (visitor: String?) -> MockResponse = { MockResponse(code = 404) }

    @Before fun setUp() {
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                if (request.url.encodedPath != "/api/v1/admin/analytics") return MockResponse(code = 404)
                queries += request.url.encodedQuery
                return answer(request.url.queryParameter("user"))
            }
        }
        server.start()
        CurrentEnvironment.testBaseUrl = server.url("/").toString()
    }

    @After fun tearDown() { CurrentEnvironment.testBaseUrl = null; server.close() }

    private fun body(report: String, visitorPages: String = "null") = MockResponse(
        body = """{"success":true,"configured":true,"range":28,"ranges":[7,28,90],
            "report":$report,"visitorPages":$visitorPages}""",
    )

    private fun emptyReport(activeUsers: Int) = body(
        """{"summary":{"activeUsers":$activeUsers,"sessions":0,"pageViews":0,"newUsers":0},
            "pages":[],"visitors":[],"audience":[]}""",
    )

    private fun open(waitFor: String) {
        compose.setContent { SiteAnalyticsScreen {} }
        waitForText(waitFor)
    }

    private fun waitForText(text: String) =
        compose.waitUntilSettled { compose.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty() }

    private fun scrollTo(text: String) {
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText(text))
        compose.onNodeWithText(text).assertExists()
    }

    @Test
    fun aSignedInVisitorOpensTheirPagesAndTheFilterClears() {
        val report = """{"summary":{"activeUsers":1234,"sessions":2,"pageViews":3,"newUsers":4},
            "pages":[{"path":"/courses","views":31,"users":12}],
            "visitors":[{"key":"u1","userId":"u1","name":"Ali Khan","email":"ali@example.test","sessions":5,"pageViews":40},
                {"key":"(not set)","userId":null,"name":null,"email":null,"sessions":9,"pageViews":20}],
            "audience":[{"country":"India","device":"mobile","sessions":7}]}"""
        answer = { visitor -> body(report, if (visitor == "u1") """[{"path":"/fatwa/ask","views":6}]""" else "null") }
        open("1,234")
        scrollTo("Guest (not signed in)")
        compose.onNodeWithText("Ali Khan").performClick()
        waitForText("/fatwa/ask")
        compose.onNodeWithText("Pages viewed by Ali Khan").assertExists()
        compose.onNodeWithText("Clear visitor filter").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Pages viewed by Ali Khan").assertDoesNotExist()
        scrollTo("Mobile")
        assertEquals(listOf("range=28", "range=28&user=u1"), queries.toList())
    }

    @Test
    fun emptyListsSayWhatIsMissing() {
        answer = { emptyReport(0) }
        open("Active users")
        scrollTo("No page views in this period.")
        scrollTo("No visits in this period.")
        scrollTo("No audience data in this period.")
    }

    @Test
    fun withoutGoogleAnalyticsItSaysSo() {
        answer = {
            MockResponse(body = """{"success":true,"configured":false,"range":28,"ranges":[7,28,90],
                "report":null,"visitorPages":null}""")
        }
        open("Google Analytics is not connected")
        compose.onNodeWithText("28 days").assertDoesNotExist()
    }

    @Test
    fun aGoogleFailureShowsTheServersMessageAndRetries() {
        val message = "Could not load the Google Analytics reports. Please try again later."
        answer = { MockResponse(code = 502, body = """{"success":false,"error":"$message"}""") }
        open(message)
        answer = { emptyReport(77) }
        compose.onNodeWithText("Try again").performClick()
        waitForText("77")
    }
}
