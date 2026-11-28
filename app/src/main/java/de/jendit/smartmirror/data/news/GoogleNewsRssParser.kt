package de.jendit.smartmirror.data.news

import de.jendit.smartmirror.data.settings.GoogleNewsEdition
import de.jendit.smartmirror.data.settings.GoogleNewsTopic
import org.w3c.dom.Element
import org.w3c.dom.Node
import java.io.StringReader
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.xml.XMLConstants
import javax.xml.parsers.DocumentBuilderFactory
import org.xml.sax.InputSource

fun buildGoogleNewsRssUrl(edition: GoogleNewsEdition, topicApiValue: String): String {
    val cleanTopic = topicApiValue.trim().uppercase(Locale.ROOT)
    val base = if (cleanTopic.isEmpty() || cleanTopic == GoogleNewsTopic.TOP.apiValue) {
        "https://news.google.com/rss"
    } else {
        "https://news.google.com/rss/headlines/section/topic/$cleanTopic"
    }
    return "$base?hl=${edition.hl}&gl=${edition.gl}&ceid=${edition.ceid}"
}

fun stripPublisherSuffix(rawTitle: String, publisher: String): Pair<String, String> {
    val trimmedTitle = rawTitle.trim()
    val trimmedPublisher = publisher.trim()
    if (trimmedPublisher.isNotBlank()) {
        val suffix = " - $trimmedPublisher"
        if (trimmedTitle.endsWith(suffix) && trimmedTitle.length > suffix.length) {
            return trimmedTitle.removeSuffix(suffix).trim() to trimmedPublisher
        }
        return trimmedTitle to trimmedPublisher
    }
    val separatorIdx = trimmedTitle.lastIndexOf(" - ")
    if (separatorIdx > 10 && separatorIdx + 3 < trimmedTitle.length) {
        val cleanTitle = trimmedTitle.substring(0, separatorIdx).trim()
        val extractedPublisher = trimmedTitle.substring(separatorIdx + 3).trim()
        return cleanTitle to extractedPublisher
    }
    return trimmedTitle to ""
}

object GoogleNewsRssParser {

    fun parse(
        xmlContent: String,
        zoneId: ZoneId = ZoneId.systemDefault(),
        timeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM. HH:mm")
    ): List<NewsItem> {
        if (xmlContent.isBlank()) return emptyList()

        return runCatching {
            val factory = DocumentBuilderFactory.newInstance().apply {
                isNamespaceAware = false
                runCatching { setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true) }
                runCatching { setFeature("http://apache.org/xml/features/disallow-doctype-decl", true) }
            }
            val builder = factory.newDocumentBuilder()
            val document = builder.parse(InputSource(StringReader(xmlContent.trim())))
            val itemNodes = document.getElementsByTagName("item")

            val results = mutableListOf<NewsItem>()
            for (i in 0 until itemNodes.length) {
                val node = itemNodes.item(i)
                if (node.nodeType != Node.ELEMENT_NODE) continue
                val element = node as Element

                val rawTitle = childText(element, "title")
                if (rawTitle.isBlank()) continue

                val source = childText(element, "source")
                val link = childText(element, "link").ifBlank { childText(element, "guid") }
                val rawPubDate = childText(element, "pubDate")

                val parsedZonedDate = parseRfc1123Date(rawPubDate)?.withZoneSameInstant(zoneId)
                val isoDate = parsedZonedDate?.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME).orEmpty()

                val (cleanTitle, publisher) = stripPublisherSuffix(rawTitle, source)
                val timePart = parsedZonedDate?.format(timeFormatter).orEmpty()
                val subtitle = listOf(publisher, timePart)
                    .filter { it.isNotBlank() }
                    .joinToString(" · ")

                results.add(
                    NewsItem(
                        title = cleanTitle,
                        firstSentence = subtitle,
                        date = isoDate,
                        shareURL = link
                    )
                )
            }
            results
        }.getOrElse { emptyList() }
    }

    private fun parseRfc1123Date(raw: String): ZonedDateTime? {
        if (raw.isBlank()) return null
        return runCatching {
            ZonedDateTime.parse(raw.trim(), DateTimeFormatter.RFC_1123_DATE_TIME)
        }.getOrNull()
    }

    private fun childText(parent: Element, tagName: String): String {
        val children = parent.childNodes
        for (i in 0 until children.length) {
            val child = children.item(i)
            if (child.nodeType == Node.ELEMENT_NODE && child.nodeName == tagName) {
                return child.textContent?.trim().orEmpty()
            }
        }
        return ""
    }
}
