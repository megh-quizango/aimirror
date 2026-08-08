package com.screenmirror.remotetv.smartremotecontrol.service

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import fi.iki.elonen.NanoHTTPD
import java.io.InputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class LocalMediaServer(private val context: Context, port: Int) : NanoHTTPD(port) {
    override fun serve(session: IHTTPSession): Response {
        if (session.uri == "/proxy") {
            val targetUrl = session.parameters["targetUrl"]?.firstOrNull()
                ?: return newFixedLengthResponse(Response.Status.BAD_REQUEST, "text/plain", "Missing targetUrl")
            
            try {
                Log.d("LocalMediaServer", "Proxying: $targetUrl")
                val connection = URL(targetUrl).openConnection() as HttpURLConnection
                connection.instanceFollowRedirects = true
                
                // Forward Range header if DLNA player requests it
                val rangeHeader = session.headers["range"]
                if (rangeHeader != null) {
                    connection.setRequestProperty("Range", rangeHeader)
                }
                
                // Pretend to be a normal browser/player and disable gzip to prevent 403 on Range requests
                connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36")
                connection.setRequestProperty("Accept-Encoding", "identity")
                connection.setRequestProperty("Referer", "https://www.youtube.com/")
                connection.setRequestProperty("Origin", "https://www.youtube.com")
                
                connection.connect()
                
                val responseCode = connection.responseCode
                Log.d("LocalMediaServer", "Proxy Response Code: $responseCode")
                
                if (responseCode !in 200..299) {
                    return newFixedLengthResponse(Response.Status.INTERNAL_ERROR, "text/plain", "Failed to proxy: $responseCode")
                }
                
                val mimeType = connection.contentType ?: "video/mp4"
                val contentLength = connection.contentLengthLong
                
                val inputStream = connection.inputStream
                
                val status = if (responseCode == 206) Response.Status.PARTIAL_CONTENT else Response.Status.OK
                
                val res = if (contentLength > 0) {
                    newFixedLengthResponse(status, mimeType, inputStream, contentLength)
                } else {
                    newChunkedResponse(status, mimeType, inputStream)
                }
                
                // Forward important headers
                connection.getHeaderField("Content-Range")?.let { res.addHeader("Content-Range", it) }
                res.addHeader("Accept-Ranges", "bytes")
                
                return res
            } catch (e: Exception) {
                Log.e("LocalMediaServer", "Proxy Error", e)
                return newFixedLengthResponse(Response.Status.INTERNAL_ERROR, "text/plain", e.message)
            }
        }
        else if (session.uri == "/media") {
            val uriString = session.parameters["uri"]?.firstOrNull()
            if (uriString == null) {
                return newFixedLengthResponse(Response.Status.BAD_REQUEST, "text/plain", "Missing URI")
            }
            val uri = Uri.parse(uriString)
            val mimeType = context.contentResolver.getType(uri) ?: "application/octet-stream"
            
            var size: Long = -1
            try {
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                        if (sizeIndex != -1) {
                            size = cursor.getLong(sizeIndex)
                        }
                    }
                }
            } catch (e: Exception) {
                // Ignore
            }

            try {
                val stream = context.contentResolver.openInputStream(uri)
                if (stream == null) {
                    return newFixedLengthResponse(Response.Status.NOT_FOUND, "text/plain", "File not found")
                }
                
                // If we don't know the exact size, use chunked response
                if (size <= 0) {
                    return newChunkedResponse(Response.Status.OK, mimeType, stream)
                }

                // Handle partial content (Range requests) for video seeking
                val rangeHeader = session.headers["range"]
                if (rangeHeader != null && rangeHeader.startsWith("bytes=")) {
                    val range = rangeHeader.substring("bytes=".length)
                    val ranges = range.split("-")
                    var start: Long = 0
                    var end: Long = size - 1
                    try {
                        start = ranges[0].toLong()
                        if (ranges.size > 1 && ranges[1].isNotEmpty()) {
                            end = ranges[1].toLong()
                        }
                    } catch (e: NumberFormatException) {
                        // ignore
                    }
                    
                    val contentLength = end - start + 1
                    stream.skip(start)
                    
                    val res = newFixedLengthResponse(Response.Status.PARTIAL_CONTENT, mimeType, stream, contentLength)
                    res.addHeader("Content-Range", "bytes $start-$end/$size")
                    res.addHeader("Accept-Ranges", "bytes")
                    return res
                }

                val res = newFixedLengthResponse(Response.Status.OK, mimeType, stream, size)
                res.addHeader("Accept-Ranges", "bytes")
                return res
            } catch (e: Exception) {
                return newFixedLengthResponse(Response.Status.INTERNAL_ERROR, "text/plain", e.message)
            }
        }
        return newFixedLengthResponse(Response.Status.NOT_FOUND, "text/plain", "Not Found")
    }
}
