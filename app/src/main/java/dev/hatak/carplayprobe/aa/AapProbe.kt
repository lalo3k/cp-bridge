package dev.hatak.carplayprobe.aa

import android.content.Context
import java.net.InetSocketAddress
import java.net.Socket

/**
 * Desk probe of our own head unit against the phone's Android Auto (developer "head unit server" on
 * 127.0.0.1:5277): the version exchange, then the TLS handshake as far as our identity gets us.
 * DebugActivity `--ez aaprobe true`.
 */
object AapProbe {
    fun run(ctx: Context) {
        val s = try {
            Socket().apply { tcpNoDelay = true; soTimeout = 5000; connect(InetSocketAddress("127.0.0.1", 5277), 1500) }
        } catch (e: Exception) { Unit; return }
        s.use { sock ->
            val out = sock.getOutputStream(); val inp = sock.getInputStream()
            AapFrame.write(out, AapFrame.Frame(0, AapFrame.BULK, AapFrame.msg(1, byteArrayOf(0, 1, 0, 1))))
            Unit
            val f = AapFrame.read(inp)
            val id = AapFrame.u16(f.payload, 0)
            val body = f.payload.copyOfRange(2, f.payload.size)
            Unit
            if (id == 2 && body.size >= 6)
                Unit

            val identity = HeadUnitStore.load(ctx)
            if (identity == null) { Unit; return }
            Unit
            val tls = AapTls(identity)
            var toPhone = tls.handshakeStep(ByteArray(0))
            var rounds = 0
            while (!tls.handshakeDone && rounds++ < 10) {
                if (toPhone.isNotEmpty()) AapFrame.write(out, AapFrame.Frame(0, AapFrame.BULK, AapFrame.msg(3, toPhone)))
                val r = AapFrame.read(inp)
                val rid = AapFrame.u16(r.payload, 0)
                Unit
                if (rid != 3) break
                toPhone = tls.handshakeStep(r.payload.copyOfRange(2, r.payload.size))
            }
            if (toPhone.isNotEmpty() && tls.handshakeDone) AapFrame.write(out, AapFrame.Frame(0, AapFrame.BULK, AapFrame.msg(3, toPhone)))
            Unit
        }
    }
}
