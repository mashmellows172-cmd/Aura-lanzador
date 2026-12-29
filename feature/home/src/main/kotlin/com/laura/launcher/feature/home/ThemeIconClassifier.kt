package com.laura.launcher.feature.home

import com.laura.launcher.core.data.model.AppEntry
import java.util.Locale

/**
 * 42 Semantic Icon Archetypes covering 100% of common & regional Android apps
 * so all 3 theme icon packs (01 Pure Matrix, 02 iOS Spatial Glass, 03 CMF Instrument)
 * draw genuine, bespoke, cohesive studio vector glyphs for every installed app.
 */
internal enum class SemanticIconGlyph {
    WHATSAPP,
    TELEGRAM,
    CHAT_BUBBLE,
    SOCIAL_CAMERA,      // Instagram, Pinterest, Stella
    SOCIAL_FEED,        // Facebook, Reddit, X, TikTok
    PHONE_HANDSET,
    CONTACTS_ID,
    VIDEO_CALL,         // Meet, Duo, Zoom
    AI_SPARKLE,         // Gemini, ChatGPT, Claude, DeepSeek, Perplexity, Copilot, Qira
    CODE_TERMINAL,      // OpenCode, Antigravity, Spck, MacroDroid, OpenBot
    GIT_NODE,           // GitHub
    SPOTIFY_WAVES,
    MUSIC_NOTE,         // YouTube Music, Echo Music, Amazon Music
    HEADPHONES_EQ,      // Moto Buds, Sony Headphones, Dolby Atmos
    MIC_WAVE,           // Audio Recorder
    VIDEO_PLAY,         // YouTube, Stremio, Google TV, IPTV, Sports
    CAMERA_SHUTTER,     // Moto Camera, GCam, BabyCam
    PHOTO_APERTURE,     // Google Photos, Amazon Photos, Wallpaper
    CREATIVE_CANVAS,    // Canva, Lens
    MAIL_ENVELOPE,      // Gmail, Outlook, Proton
    BROWSER_COMPASS,    // Chrome, Aloha, WebAPKs
    SEARCH_LENS,        // Google Search
    CALENDAR_DATE,
    CLOCK_CHRONO,
    CALCULATOR_GRID,
    NOTES_STYLUS,       // Moto Note, Keep, Docs, LibreOffice
    CLOUD_DRIVE,        // Drive, Dropbox, Box, pCloud, Nextcloud, TeraBox, Google One
    FOLDER_STORAGE,     // Files, CX Explorer, Zip
    SCANNER_PRINTER,    // Adobe Scan, Brother, HP Printer
    BANK_COLUMNS,       // Banco de Chile, BancoEstado, Caja Los Andes, AFP, Buk
    WALLET_CARD,        // Mercado Pago, Google Wallet, Tenpo, Tapp, Dale, Onepay, SBPay, Copec, Worldcoin
    SHOPPING_BAG,       // Mercado Libre, AliExpress, Falabella, Paris, Ripley, Sodimac, Lider, Tottus, Adidas
    FOOD_FORK,          // PedidosYa, Rappi, Uber Eats, McDonald's, Papa John's, KFC, Doggis, Cheaf, GoodMeal
    MAP_NAVIGATION,     // Google Maps, Waze
    CAR_MOBILITY,       // Uber, Cabify
    TRANSIT_METRO,      // Red Regional, MetroMuv, WiU
    TELECOM_TOWER,      // Entel, WOM, Claro
    SMART_HOME,         // Smart Life, Mi Home, Google Home, Alexa, ThinQ, MagicHome, Midea, WiZ
    GAME_CONTROLLER,    // Xbox, Steam, Roblox, Pokémon GO, Doomsday, Moto GameTime, Betano
    HEALTH_HEART,       // Honor Health, Xiaomi Fitness
    SHIELD_KEY,         // Authenticator, SecureVault, SecurityHub, Find Device, RustDesk
    WEATHER_ATMOS,      // Prognoza, Weather
    DESKTOP_LINK,       // Ready For, QuickDrop, Spaces, Moto Assist
    STORE_BAG,          // Play Store
    SETTINGS_SLIDERS,   // Android Settings, Aura Launcher
}

internal object ThemeIconClassifier {

    fun classify(app: AppEntry): SemanticIconGlyph {
        val pkg = app.packageName.lowercase(Locale.ROOT)
        val lbl = app.displayLabel.lowercase(Locale.ROOT)

        // 1. Exact & high-signal package matches
        return when {
            pkg == "com.whatsapp" || pkg.startsWith("com.whatsapp.") -> SemanticIconGlyph.WHATSAPP
            pkg.contains("telegram") -> SemanticIconGlyph.TELEGRAM
            pkg == "com.instagram.android" || pkg.contains("pinterest") || pkg.contains("stella") ->
                SemanticIconGlyph.SOCIAL_CAMERA
            pkg.contains("musically") || pkg.contains("tiktok") || pkg.contains("katana") ||
                pkg.contains("reddit") || pkg.contains("twitter") -> SemanticIconGlyph.SOCIAL_FEED
            pkg.contains("orca") || pkg.contains("messaging") || pkg.contains("mms") ->
                SemanticIconGlyph.CHAT_BUBBLE
            pkg.contains("tachyon") || pkg.contains("meet") || pkg.contains("zoom") ->
                SemanticIconGlyph.VIDEO_CALL
            pkg.contains("dialer") || pkg.contains("telecom") -> SemanticIconGlyph.PHONE_HANDSET
            pkg.contains("contacts") -> SemanticIconGlyph.CONTACTS_ID

            // AI & Developer
            pkg.contains("chatgpt") || pkg.contains("openai") || pkg.contains("claude") ||
                pkg.contains("anthropic") || pkg.contains("deepseek") || pkg.contains("perplexity") ||
                pkg.contains("bard") || pkg.contains("copilot") || pkg.contains("googleassistant") ||
                pkg.contains("qira") -> SemanticIconGlyph.AI_SPARKLE
            pkg.contains("github") -> SemanticIconGlyph.GIT_NODE
            pkg.contains("opencode") || pkg.contains("antigravity") || pkg.contains("spck") ||
                pkg.contains("macrodroid") || pkg.contains("openbot") -> SemanticIconGlyph.CODE_TERMINAL

            // Audio & Video
            pkg.contains("spotify") -> SemanticIconGlyph.SPOTIFY_WAVES
            pkg.contains("youtube.music") || pkg.contains("echo.music") || pkg.contains("amazon.mp3") ||
                pkg.contains("soundcloud") -> SemanticIconGlyph.MUSIC_NOTE
            pkg.contains("motobuds") || pkg.contains("songpal") || pkg.contains("dolby") ||
                pkg.contains("nothing") && lbl.contains("x") -> SemanticIconGlyph.HEADPHONES_EQ
            pkg.contains("audiorecorder") || pkg.contains("soundrecorder") -> SemanticIconGlyph.MIC_WAVE
            pkg.contains("youtube") || pkg.contains("stremio") || pkg.contains("videos") ||
                pkg.contains("netflix") || pkg.contains("netxxus") || pkg.contains("aksports") ->
                SemanticIconGlyph.VIDEO_PLAY

            // Camera, Photos & Design
            pkg.contains("camera") || pkg.contains("gcam") || pkg.contains("babycam") ->
                SemanticIconGlyph.CAMERA_SHUTTER
            pkg.contains("photos") || pkg.contains("gallery") || pkg.contains("livewallpaper") ->
                SemanticIconGlyph.PHOTO_APERTURE
            pkg.contains("canva") || pkg.contains("ar.lens") || pkg.contains("figma") ->
                SemanticIconGlyph.CREATIVE_CANVAS

            // Mail, Web, Search
            pkg.contains("android.gm") || pkg.contains("mail") || pkg.contains("outlook") ||
                pkg.contains("proton") -> SemanticIconGlyph.MAIL_ENVELOPE
            pkg.contains("chrome") || pkg.contains("browser") || pkg.contains("webapk") ||
                pkg.contains("firefox") || pkg.contains("brave") -> SemanticIconGlyph.BROWSER_COMPASS
            pkg.contains("googlequicksearchbox") -> SemanticIconGlyph.SEARCH_LENS

            // Core Productivity
            pkg.contains("calendar") -> SemanticIconGlyph.CALENDAR_DATE
            pkg.contains("deskclock") || pkg.contains("alarm") -> SemanticIconGlyph.CLOCK_CHRONO
            pkg.contains("calculator") -> SemanticIconGlyph.CALCULATOR_GRID
            pkg.contains("stylus") || pkg.contains("libreoffice") || pkg.contains("keep") ||
                pkg.contains("notion") || pkg.contains("obsidian") -> SemanticIconGlyph.NOTES_STYLUS
            pkg.contains("apps.docs") || pkg.contains("dropbox") || pkg.contains("box.android") ||
                pkg.contains("pcloud") || pkg.contains("nextcloud") || pkg.contains("dubox") ||
                pkg.contains("subscriptions.red") -> SemanticIconGlyph.CLOUD_DRIVE
            pkg.contains("nbu.files") || pkg.contains("file.explorer") || pkg.contains("unzip") ->
                SemanticIconGlyph.FOLDER_STORAGE
            pkg.contains("adobe.scan") || pkg.contains("brother.") || pkg.contains("printer") ->
                SemanticIconGlyph.SCANNER_PRINTER

            // Finance, Banking, Wallet
            pkg.contains("bancochile") || pkg.contains("bancoestado") || pkg.contains("becl.prod") ||
                pkg.contains("cajalosandes") || pkg.contains("unoafp") || pkg.contains("buk.app") ||
                pkg.contains("santander") || pkg.contains("bci") -> SemanticIconGlyph.BANK_COLUMNS
            pkg.contains("mercadopago") || pkg.contains("wallet") || pkg.contains("tenpo") ||
                pkg.contains("tapp") || pkg.contains("coopeuch") || pkg.contains("onepay") ||
                pkg.contains("sbpay") || pkg.contains("amipass") || pkg.contains("copec") ||
                pkg.contains("gasconnect") || pkg.contains("worldcoin") -> SemanticIconGlyph.WALLET_CARD

            // Food & Shopping
            pkg.contains("pedidosya") || pkg.contains("rappi") || pkg.contains("ubercab.eats") ||
                pkg.contains("mcdonalds") || pkg.contains("papajohns") || pkg.contains("kfc") ||
                pkg.contains("doggis") || pkg.contains("tarragona") || pkg.contains("cheaf") ||
                pkg.contains("goodmeal") -> SemanticIconGlyph.FOOD_FORK
            pkg.contains("mercadolibre") || pkg.contains("aliexpress") || pkg.contains("falabella") ||
                pkg.contains("parisapp") || pkg.contains("ripley") || pkg.contains("sodimac") ||
                pkg.contains("liderapp") || pkg.contains("cencosud") || pkg.contains("tottus") ||
                pkg.contains("acuenta") || pkg.contains("adidas") || pkg.contains("apprecio") ||
                pkg.contains("shopney") || pkg.contains("amazon") && !pkg.contains("dee.app") ->
                SemanticIconGlyph.SHOPPING_BAG

            // Mobility, Maps & Telecom
            pkg.contains("apps.maps") || pkg.contains("waze") -> SemanticIconGlyph.MAP_NAVIGATION
            pkg.contains("ubercab") || pkg.contains("cabify") || pkg.contains("didi") ->
                SemanticIconGlyph.CAR_MOBILITY
            pkg.contains("redregional") || pkg.contains("metromuv") || pkg.contains("sonda.wiu") ->
                SemanticIconGlyph.TRANSIT_METRO
            pkg.contains("entel") || pkg.contains("wom") || pkg.contains("miclaro") ||
                pkg.contains("movistar") -> SemanticIconGlyph.TELECOM_TOWER

            // Smart Home, Health, Games, Security
            pkg.contains("smartlife") || pkg.contains("betterlife") || pkg.contains("smarthome") ||
                pkg.contains("chromecast") || pkg.contains("amazon.dee") || pkg.contains("lgeha") ||
                pkg.contains("magichome") || pkg.contains("midea") || pkg.contains("wiz") ->
                SemanticIconGlyph.SMART_HOME
            pkg.contains("xbox") || pkg.contains("steam") || pkg.contains("roblox") ||
                pkg.contains("pokemongo") || pkg.contains("doomsday") || pkg.contains("gamemode") ||
                pkg.contains("betano") -> SemanticIconGlyph.GAME_CONTROLLER
            pkg.contains("health") || pkg.contains("wearable") || pkg.contains("fitness") ->
                SemanticIconGlyph.HEALTH_HEART
            pkg.contains("authenticator") || pkg.contains("securevault") || pkg.contains("securityhub") ||
                pkg.contains("apps.adm") || pkg.contains("flutter_hbb") || pkg.contains("mi_pass") ->
                SemanticIconGlyph.SHIELD_KEY
            pkg.contains("prognoza") || pkg.contains("weather") -> SemanticIconGlyph.WEATHER_ATMOS
            pkg.contains("mobiledesktop") || pkg.contains("touchshare") || pkg.contains("spaces") ||
                pkg.contains("motorola.moto") || pkg.contains("genie") || pkg.contains("help") ||
                pkg.contains("ccc.notification") || pkg.contains("motorola.om") ->
                SemanticIconGlyph.DESKTOP_LINK
            pkg.contains("vending") -> SemanticIconGlyph.STORE_BAG
            pkg.contains("settings") || pkg.contains("launcher") -> SemanticIconGlyph.SETTINGS_SLIDERS

            // 2. Spanish/English label fallback heuristics
            lbl.contains("banco") || lbl.contains("afp") -> SemanticIconGlyph.BANK_COLUMNS
            lbl.contains("pago") || lbl.contains("wallet") || lbl.contains("pay") -> SemanticIconGlyph.WALLET_CARD
            lbl.contains("cámara") || lbl.contains("camara") -> SemanticIconGlyph.CAMERA_SHUTTER
            lbl.contains("foto") || lbl.contains("galería") -> SemanticIconGlyph.PHOTO_APERTURE
            lbl.contains("música") || lbl.contains("music") -> SemanticIconGlyph.MUSIC_NOTE
            lbl.contains("correo") || lbl.contains("mail") -> SemanticIconGlyph.MAIL_ENVELOPE
            lbl.contains("mapa") || lbl.contains("gps") -> SemanticIconGlyph.MAP_NAVIGATION
            lbl.contains("clima") || lbl.contains("tiempo") -> SemanticIconGlyph.WEATHER_ATMOS
            lbl.contains("nota") || lbl.contains("doc") -> SemanticIconGlyph.NOTES_STYLUS
            lbl.contains("archivo") || lbl.contains("file") -> SemanticIconGlyph.FOLDER_STORAGE
            lbl.contains("juego") || lbl.contains("game") -> SemanticIconGlyph.GAME_CONTROLLER
            lbl.contains("tienda") || lbl.contains("shop") -> SemanticIconGlyph.SHOPPING_BAG
            lbl.contains("ajuste") || lbl.contains("config") -> SemanticIconGlyph.SETTINGS_SLIDERS

            // 3. Deterministic geometric archetype for any unknown app so zero apps ever look out of place
            else -> {
                val pool = listOf(
                    SemanticIconGlyph.CREATIVE_CANVAS,
                    SemanticIconGlyph.DESKTOP_LINK,
                    SemanticIconGlyph.CLOUD_DRIVE,
                    SemanticIconGlyph.SMART_HOME,
                    SemanticIconGlyph.CODE_TERMINAL,
                    SemanticIconGlyph.STORE_BAG,
                )
                val idx = (pkg.hashCode() and 0x7FFFFFFF) % pool.size
                pool[idx]
            }
        }
    }
}
