package com.screenmirror.remotetv.smartremotecontrol.service

import fi.iki.elonen.NanoHTTPD
import java.io.InputStream
import java.util.concurrent.ArrayBlockingQueue

class MirrorWebServer(port: Int) : NanoHTTPD(port) {
    private val clientQueues = mutableListOf<ArrayBlockingQueue<ByteArray>>()

    override fun serve(session: IHTTPSession): Response {
        if (session.uri == "/") {
            val html = """
                <html>
                <head>
                    <title>Screen Mirror</title>
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                </head>
                <body style="background:black;margin:0;display:flex;align-items:center;justify-content:center;height:100vh;overflow:hidden;">
                    <img src="/stream" style="max-width:100%;max-height:100vh;object-fit:contain;" />
                </body>
                </html>
            """.trimIndent()
            return newFixedLengthResponse(Response.Status.OK, "text/html", html)
        } else if (session.uri == "/stream") {
            val queue = ArrayBlockingQueue<ByteArray>(2)
            synchronized(clientQueues) { clientQueues.add(queue) }
            
            val stream = object : InputStream() {
                var currentBuffer: ByteArray? = null
                var pos = 0
                override fun read(): Int {
                    while (currentBuffer == null || pos >= currentBuffer!!.size) {
                        try {
                            val frame = queue.take() // Blocks until new frame
                            val header = "\r\n--frame\r\nContent-Type: image/jpeg\r\nContent-Length: ${frame.size}\r\n\r\n"
                            val headerBytes = header.toByteArray()
                            currentBuffer = ByteArray(headerBytes.size + frame.size)
                            System.arraycopy(headerBytes, 0, currentBuffer!!, 0, headerBytes.size)
                            System.arraycopy(frame, 0, currentBuffer!!, headerBytes.size, frame.size)
                            pos = 0
                        } catch (_: InterruptedException) {
                            return -1
                        }
                    }
                    return currentBuffer!![pos++].toInt() and 0xFF
                }
                override fun close() {
                    synchronized(clientQueues) { clientQueues.remove(queue) }
                    super.close()
                }
            }
            val res = newChunkedResponse(Response.Status.OK, "multipart/x-mixed-replace; boundary=frame", stream)
            res.addHeader("Cache-Control", "no-cache, private")
            return res
        }
        return newFixedLengthResponse(Response.Status.NOT_FOUND, "text/plain", "Not Found")
    }

    fun broadcastFrame(jpegFrame: ByteArray) {
        synchronized(clientQueues) {
            for (queue in clientQueues) {
                // Keep only the latest frame
                queue.poll()
                queue.offer(jpegFrame)
            }
        }
    }
}
