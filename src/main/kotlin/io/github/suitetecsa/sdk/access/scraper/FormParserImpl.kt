package io.github.suitetecsa.sdk.access.scraper

import io.github.suitetecsa.sdk.network.HttpResponse
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import java.util.AbstractMap.SimpleEntry

internal class FormParserImpl : FormParser {
    private fun getHtml(httpResponse: HttpResponse): Document {
        return Jsoup.parse(httpResponse.text)
    }

    override fun parseActionForm(httpResponse: HttpResponse): SimpleEntry<String, Map<String, String>> {
        val form = getHtml(httpResponse).selectFirst("form[action]")
            ?: throw IllegalStateException("The response does not contain a form with an action attribute.")
        return parseForm(form)
    }

    override fun parseLoginForm(httpResponse: HttpResponse): SimpleEntry<String, Map<String, String>> {
        val form = getHtml(httpResponse).selectFirst("form.form")
            ?: throw IllegalStateException("The response does not contain the expected login form.")
        return parseForm(form)
    }

    private fun parseForm(form: Element): SimpleEntry<String, Map<String, String>> {
        val data = getInputs(form)
        val url = form.attr("action")
        return SimpleEntry(url, data)
    }

    private fun getInputs(form: Element): HashMap<String, String> {
        val inputs = HashMap<String, String>()
        for (input in form.select("input[name]")) {
            inputs[input.attr("name")] = input.attr("value")
        }
        return inputs
    }
}
