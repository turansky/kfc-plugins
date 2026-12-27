import web.cssom.color.blue
import web.cssom.pct
import web.dom.document
import web.html.HtmlTagName.div
import web.html.HtmlTagName.span

fun createView() {
    val container = document.createElement(div)

    container.style.apply {
        width = 100.pct
        height = 100.pct
        backgroundColor = blue
    }

    container.textContent = "Simple App"

    val buildName = document.createElement(span)
    buildName.textContent = BUILD_NAME

    val buildNumber = document.createElement(span)
    buildNumber.textContent = BUILD_NUMBER

    container.appendChild(buildName)
    container.appendChild(buildNumber)

    document.body.appendChild(container)
}
