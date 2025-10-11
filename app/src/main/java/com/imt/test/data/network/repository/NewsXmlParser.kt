package com.imt.test.data.network.repository

import android.util.Xml
import com.imt.test.data.network.models.News
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserException
import java.io.IOException
import java.io.InputStream

class NewsXmlParser {

    @Throws(XmlPullParserException::class, IOException::class)
    fun parse(inputStream: InputStream, maxValue: Int): List<News> {
        inputStream.use {
            val parser: XmlPullParser = Xml.newPullParser()
            parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
            parser.setInput(it, null)
            parser.nextTag()
            return readFeed(parser, maxValue)
        }
    }

    @Throws(XmlPullParserException::class, IOException::class)
    private fun readFeed(parser: XmlPullParser, maxValue: Int): List<News> {
        val news = mutableListOf<News>()
        parser.require(XmlPullParser.START_TAG, null, "rdf:RDF")
        while (parser.next() != XmlPullParser.END_TAG && news.size < maxValue) {
            if (parser.eventType != XmlPullParser.START_TAG) {
                continue
            }
            // Starts by looking for the entry tag.
            if (parser.name == "item") {
                readItem(parser).apply {
                    if (this.description.startsWith("pickup")) news.add(this)
                }
            } else {
                skip(parser)
            }
        }
        return news
    }

    @Throws(XmlPullParserException::class, IOException::class)
    private fun readItem(parser: XmlPullParser): News {
        parser.require(XmlPullParser.START_TAG, null, "item")
        var title: String? = null
        var description: String? = null
        var date: String? = null
        var link: String? = null
        while (parser.next() != XmlPullParser.END_TAG) {
            if (parser.eventType != XmlPullParser.START_TAG) {
                continue
            }
            when (parser.name) {
                "title" -> title = readField(parser, "title")
                "description" -> description = readField(parser, "description")
                "dc:date" -> date = readField(parser, "dc:date")
                "link" -> link = readField(parser, "link")
                else -> skip(parser)
            }
        }
        return News(description = description ?: "", title = title ?: "", date = date ?: "", link = link ?: "")
    }

    @Throws(IOException::class, XmlPullParserException::class)
    private fun readField(parser: XmlPullParser, field: String): String {
        parser.require(XmlPullParser.START_TAG, null, field)
        val text = readText(parser)
        parser.require(XmlPullParser.END_TAG, null, field)
        return text
    }

    @Throws(IOException::class, XmlPullParserException::class)
    private fun readText(parser: XmlPullParser): String {
        var result = ""
        if (parser.next() == XmlPullParser.TEXT) {
            result = parser.text
            parser.nextTag()
        }
        return result
    }

    @Throws(XmlPullParserException::class, IOException::class)
    private fun skip(parser: XmlPullParser) {
        if (parser.eventType != XmlPullParser.START_TAG) {
            throw IllegalStateException()
        }
        var depth = 1
        while (depth != 0) {
            when (parser.next()) {
                XmlPullParser.END_TAG -> depth--
                XmlPullParser.START_TAG -> depth++
            }
        }
    }

}