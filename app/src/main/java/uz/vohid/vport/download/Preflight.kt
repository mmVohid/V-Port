package uz.vohid.vport.download

import uz.vohid.vport.tr
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.StatFs
import uz.vohid.vport.data.NetworkMode

class OfflineException : Exception(tr(tr("Internet yöq. Ulanişni tekşiring")))

class NetworkModeException(val mode: NetworkMode) : Exception(
    when (mode) {
        NetworkMode.WIFI -> tr(tr("Faqat Wi‑Fi rejimi yoqilgan. Wi‑Fiʼga ulansangiz yuklaş davom etadi"))
        NetworkMode.MOBILE -> tr(tr("Faqat mobil internet rejimi yoqilgan. Mobil internetni yoqsangiz yuklaş davom etadi"))
        NetworkMode.ANY -> tr(tr("Internet yöq. Ulanişni tekşiring"))
    },
)

class StorageLowException(freeMb: Long) :
    Exception(tr(tr("Xotira yetarli emas: {0} MB böş qoldi. Joy böşatib qayta urinib köring"), freeMb))

/** Yuklashdan oldingi tekshiruvlar: internet va bo'sh joy. */
object Preflight {
    private const val MIN_FREE_BYTES = 300L * 1024 * 1024
    private lateinit var app: Context

    fun init(context: Context) {
        app = context.applicationContext
    }

    fun requireOnline(mode: NetworkMode = NetworkMode.ANY) {
        val cm = app.getSystemService(ConnectivityManager::class.java)
        val caps = cm.activeNetwork?.let { cm.getNetworkCapabilities(it) }
        if (caps == null || !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) throw OfflineException()
        val wifi = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
        val mobile = caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
        if ((mode == NetworkMode.WIFI && !wifi) || (mode == NetworkMode.MOBILE && !mobile)) throw NetworkModeException(mode)
    }

    fun requireStorage() {
        val dir = app.getExternalFilesDir(null) ?: app.filesDir
        val free = StatFs(dir.path).availableBytes
        if (free < MIN_FREE_BYTES) throw StorageLowException(free / (1024 * 1024))
    }
}
