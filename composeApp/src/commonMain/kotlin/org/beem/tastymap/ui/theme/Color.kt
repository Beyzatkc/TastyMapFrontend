package org.beem.tastymap.ui.theme

import androidx.compose.ui.graphics.Color

object AppColors {
    // Koyu Başlık ve Taban Renkleri (AI & Theme)
    val DarkBottomBackground = Color(0xFF14263D)
    val darkHeaderColor = Color(0xFF18345A) // Koyu mavi lacivertimsi

    // Lacivert Tonları
    val NavyBlue = Color(0xFF001970)
    val NavyDark = Color(0xFF000F45)
    val NavySoft = Color(0xFF1E3A8A)

    // Arka Plan ve Yüzey Renkleri
    val BackBackgroundBlue = Color(0xFFF6F8FC)
    val Background = Color(0xFFF8F9FA)       // Genel ekran arka planı (hafif sıcak nötr)
    val Surface = Color(0xFFFFFFFF)          // Kartlar, Sheet içi ana container
    val SurfaceVariant = Color(0xFFF1F4F9)   // Hafif ayrışan alt kartlar / input kutuları
    val LightGray = Color(0xFFF5F5F5)        // Açık gri
    val WaveColor = Color(0xFFD6E4FF)        // Pastel mavi
    val placeHolderBack = Color(0xFFF2F2F7)
    val placeHolderIcon = Color(0xFF8E8E93)

    // Vurgu ve İkincil Renkler
    val EmeraldAccent = Color(0xFF00A86B)
    val GourmetOrange = Color(0xFFFF6B4A)
    val WarmAmber = Color(0xFFD97706)
    val Gold = Color(0xFFF5A623)

    // Metin Renkleri
    val TextPrimary = Color(0xFF0F172A)      // Ana gövde ve başlıklar (Slate 900)
    val TextSecondary = Color(0xFF64748B)    // Açıklamalar, tarihler, yorum yazarları (Slate 500)
    val TextTertiary = Color(0xFF94A3B8)     // İpucu yazıları, placeholder
    val TextBody = Color(0xFF334155)

    // Çizgi ve Sınır Renkleri
    val DarkGrayLines = Color(0xFF64748B)
    val BorderLight = Color(0xFFE2E8F0)      // İnce ayrım çizgileri (Divider), border
    val BorderStrong = Color(0xFFCBD5E1)

    // Durum / İkaz Renkleri
    val SuccessGreen = Color(0xFF10B981)
    val WarningYellow = Color(0xFFF59E0B)
    val ErrorRed = Color(0xFFEF4444)

    // Parola Güç Renkleri
    val passwordGreen = Color(0xFF43A047)
    val passwordYellow = Color(0xFFFFB300)
    val passwordRed = Color(0xFFE53935)

    // Harita Rota Renkleri (Map Module)
    val RoutePrimary = GourmetOrange
    val RouteOutline = Color(0xFFFFFFFF)
    val RouteAlternative = Color(0xFF94A3B8)
}