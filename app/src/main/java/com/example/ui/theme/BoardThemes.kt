package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.engine.BlockStyle
import com.example.ui.i18n.AppLanguage

enum class BlockTextureType {
    CRYSTAL_BEVEL,
    WOOD_GRAIN,
    NEON_CIRCUIT,
    CYBER_HEX,
    FROST_CRYSTAL,
    MAGMA_VEIN
}

data class Block3DPalette(
    val specularTop: Color,
    val faceLight: Color,
    val faceBase: Color,
    val rightWall: Color,
    val bottomWall: Color,
    val deepShadow: Color,
    val detailAccent: Color = specularTop
)

data class BoardTheme(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val subtitleAr: String,
    val subtitleEn: String,
    val requiredStars: Int,
    val texture: BlockTextureType,
    val screenBgTop: Color,
    val screenBgMid: Color,
    val screenBgBottom: Color,
    val chassisPedestalTop: Color,
    val chassisPedestalBottom: Color,
    val chassisFrameLight: Color,
    val chassisFrameMid: Color,
    val chassisFrameDark: Color,
    val chassisBorderStart: Color,
    val chassisBorderMid: Color,
    val chassisBorderEnd: Color,
    val chassisGlowAmbient: Color,
    val chassisGlowSpot: Color,
    val wellBg: Color,
    val socketShadow: Color,
    val socketNormalStart: Color,
    val socketNormalEnd: Color,
    val socketExitStart: Color,
    val socketExitEnd: Color,
    val socketRimNormal: Color,
    val exitAccent: Color,
    val exitAccentLight: Color,
    val exitTunnelDark: Color,
    val hintColor: Color,
    val hintLight: Color,
    val heroPalette: Block3DPalette,
    val coralPalette: Block3DPalette,
    val cyanPalette: Block3DPalette,
    val emeraldPalette: Block3DPalette,
    val amethystPalette: Block3DPalette,
    val tangerinePalette: Block3DPalette,
    val sapphirePalette: Block3DPalette
) {
    fun localizedName(language: AppLanguage): String =
        if (language == AppLanguage.ARABIC) nameAr else nameEn

    fun localizedSubtitle(language: AppLanguage): String =
        if (language == AppLanguage.ARABIC) subtitleAr else subtitleEn

    fun isUnlocked(totalStars: Int): Boolean = totalStars >= requiredStars

    fun paletteFor(style: BlockStyle): Block3DPalette = when (style) {
        BlockStyle.HERO -> heroPalette
        BlockStyle.CORAL -> coralPalette
        BlockStyle.CYAN -> cyanPalette
        BlockStyle.EMERALD -> emeraldPalette
        BlockStyle.AMETHYST -> amethystPalette
        BlockStyle.TANGERINE -> tangerinePalette
        BlockStyle.SAPPHIRE -> sapphirePalette
    }
}

object BoardThemes {
    const val DEFAULT_THEME_ID = "royal_gem"

    val RoyalGem = BoardTheme(
        id = DEFAULT_THEME_ID,
        nameAr = "الجوهرة الملكية",
        nameEn = "Royal Gem",
        subtitleAr = "كريستال لامع بحواف مشطوفة ثلاثية الأبعاد",
        subtitleEn = "Glossy beveled crystal blocks & twilight vault",
        requiredStars = 0,
        texture = BlockTextureType.CRYSTAL_BEVEL,
        screenBgTop = Color(0xFF1A1647),
        screenBgMid = NightIndigoBg,
        screenBgBottom = Color(0xFF0A0B20),
        chassisPedestalTop = Color(0xFF191C42),
        chassisPedestalBottom = Color(0xFF0C0E26),
        chassisFrameLight = Color(0xFF3A418C),
        chassisFrameMid = BoardFrameOuter,
        chassisFrameDark = Color(0xFF1B1E4A),
        chassisBorderStart = Color(0xFF7C79B7),
        chassisBorderMid = Color(0xFF51468C),
        chassisBorderEnd = Color(0xFF39346E),
        chassisGlowAmbient = AmethystGlow,
        chassisGlowSpot = Color(0xFF8173BE),
        wellBg = BoardWellBg,
        socketShadow = Color(0xFF090A1C),
        socketNormalStart = Color(0xFF171A3C),
        socketNormalEnd = Color(0xFF222654),
        socketExitStart = Color(0xFF232046),
        socketExitEnd = Color(0xFF2E2A58),
        socketRimNormal = Color(0xFF3A3F7C),
        exitAccent = EmeraldMint,
        exitAccentLight = EmeraldMintLight,
        exitTunnelDark = Color(0xFF063D2C),
        hintColor = ElectricCyan,
        hintLight = ElectricCyanLight,
        heroPalette = Block3DPalette(
            specularTop = Color(0xFFFFF6C2),
            faceLight = RadiantGoldLight,
            faceBase = RadiantGold,
            rightWall = Color(0xFFE09100),
            bottomWall = Color(0xFFA85D00),
            deepShadow = Color(0xFF5A2E00)
        ),
        coralPalette = Block3DPalette(
            specularTop = Color(0xFFE7A9BD),
            faceLight = Color(0xFFC9809A),
            faceBase = Color(0xFFB65F7D),
            rightWall = Color(0xFF934762),
            bottomWall = Color(0xFF71334D),
            deepShadow = Color(0xFF552637)
        ),
        cyanPalette = Block3DPalette(
            specularTop = Color(0xFFA9D7EB),
            faceLight = Color(0xFF77B6D3),
            faceBase = Color(0xFF548EB2),
            rightWall = Color(0xFF447898),
            bottomWall = Color(0xFF325F7D),
            deepShadow = Color(0xFF22445C)
        ),
        emeraldPalette = Block3DPalette(
            specularTop = Color(0xFFA6DDD3),
            faceLight = Color(0xFF69B3A8),
            faceBase = Color(0xFF488B85),
            rightWall = Color(0xFF357771),
            bottomWall = Color(0xFF275D58),
            deepShadow = Color(0xFF1B4744)
        ),
        amethystPalette = Block3DPalette(
            specularTop = Color(0xFFD5BDF6),
            faceLight = Color(0xFFAA8AD7),
            faceBase = Color(0xFF8A67BE),
            rightWall = Color(0xFF7352A2),
            bottomWall = Color(0xFF593F82),
            deepShadow = Color(0xFF42306B)
        ),
        tangerinePalette = Block3DPalette(
            specularTop = Color(0xFFF2C4A8),
            faceLight = Color(0xFFDCA27F),
            faceBase = Color(0xFFBB795A),
            rightWall = Color(0xFFA5624A),
            bottomWall = Color(0xFF814837),
            deepShadow = Color(0xFF603427)
        ),
        sapphirePalette = Block3DPalette(
            specularTop = Color(0xFFB4C6EA),
            faceLight = Color(0xFF7D9ACC),
            faceBase = Color(0xFF587AB4),
            rightWall = Color(0xFF48659E),
            bottomWall = Color(0xFF354E7C),
            deepShadow = Color(0xFF26385E)
        )
    )

    val ArtisanWood = BoardTheme(
        id = "artisan_wood",
        nameAr = "الخشب الفاخر",
        nameEn = "Artisan Wood",
        subtitleAr = "نقش خشب طبيعي محفور وإطار جوز دافئ",
        subtitleEn = "Hand-carved wood grain textures & walnut tray",
        requiredStars = 150,
        texture = BlockTextureType.WOOD_GRAIN,
        screenBgTop = Color(0xFF2D1B10),
        screenBgMid = Color(0xFF1D110A),
        screenBgBottom = Color(0xFF110905),
        chassisPedestalTop = Color(0xFF3B2214),
        chassisPedestalBottom = Color(0xFF1E1008),
        chassisFrameLight = Color(0xFF8C5A34),
        chassisFrameMid = Color(0xFF663D20),
        chassisFrameDark = Color(0xFF3F2310),
        chassisBorderStart = Color(0xFFEBC596).copy(alpha = 0.55f),
        chassisBorderMid = Color(0xFFB57B48).copy(alpha = 0.5f),
        chassisBorderEnd = Color(0xFFFFD46E).copy(alpha = 0.65f),
        chassisGlowAmbient = Color(0xFFD99A4E),
        chassisGlowSpot = Color(0xFFFFC154),
        wellBg = Color(0xFF26160C),
        socketShadow = Color(0xFF140B05),
        socketNormalStart = Color(0xFF362012),
        socketNormalEnd = Color(0xFF472B18),
        socketExitStart = Color(0xFF4D3114),
        socketExitEnd = Color(0xFF63401A),
        socketRimNormal = Color(0xFF7A4E2C),
        exitAccent = Color(0xFFFFC94D),
        exitAccentLight = Color(0xFFFFE699),
        exitTunnelDark = Color(0xFF4D2B08),
        hintColor = Color(0xFF66F0A8),
        hintLight = Color(0xFFB5FFD8),
        heroPalette = Block3DPalette(
            specularTop = Color(0xFFFFF0B8),
            faceLight = Color(0xFFFFD666),
            faceBase = Color(0xFFE8A425),
            rightWall = Color(0xFFC27B12),
            bottomWall = Color(0xFF8F5206),
            deepShadow = Color(0xFF4A2702),
            detailAccent = Color(0xFF7A3E04)
        ),
        coralPalette = Block3DPalette(
            specularTop = Color(0xFFF7B89C),
            faceLight = Color(0xFFD9724E),
            faceBase = Color(0xFFB84E32),
            rightWall = Color(0xFF943921),
            bottomWall = Color(0xFF6E2614),
            deepShadow = Color(0xFF3B1208),
            detailAccent = Color(0xFF5C1E0E)
        ),
        cyanPalette = Block3DPalette(
            specularTop = Color(0xFFB8E8DF),
            faceLight = Color(0xFF5AA89D),
            faceBase = Color(0xFF3B857B),
            rightWall = Color(0xFF2A6960),
            bottomWall = Color(0xFF1B4D46),
            deepShadow = Color(0xFF0D2B27),
            detailAccent = Color(0xFF17423B)
        ),
        emeraldPalette = Block3DPalette(
            specularTop = Color(0xFFCDE6B5),
            faceLight = Color(0xFF7CA859),
            faceBase = Color(0xFF5B873B),
            rightWall = Color(0xFF446B29),
            bottomWall = Color(0xFF2F4F1A),
            deepShadow = Color(0xFF1A2E0D),
            detailAccent = Color(0xFF284216)
        ),
        amethystPalette = Block3DPalette(
            specularTop = Color(0xFFE3C4B8),
            faceLight = Color(0xFFA6755D),
            faceBase = Color(0xFF855640),
            rightWall = Color(0xFF69402D),
            bottomWall = Color(0xFF4D2B1C),
            deepShadow = Color(0xFF29140B),
            detailAccent = Color(0xFF3D2013)
        ),
        tangerinePalette = Block3DPalette(
            specularTop = Color(0xFFFFE4B5),
            faceLight = Color(0xFFE3B16B),
            faceBase = Color(0xFFC78F44),
            rightWall = Color(0xFFA6712C),
            bottomWall = Color(0xFF7D5019),
            deepShadow = Color(0xFF452A0A),
            detailAccent = Color(0xFF6B4212)
        ),
        sapphirePalette = Block3DPalette(
            specularTop = Color(0xFFC9D9E8),
            faceLight = Color(0xFF6A87A3),
            faceBase = Color(0xFF4A6785),
            rightWall = Color(0xFF364F6B),
            bottomWall = Color(0xFF23384F),
            deepShadow = Color(0xFF101D2B),
            detailAccent = Color(0xFF1D3045)
        )
    )

    val NeonPulse = BoardTheme(
        id = "neon_pulse",
        nameAr = "النيون المشع",
        nameEn = "Neon Pulse",
        subtitleAr = "دوائر ضوئية متوهجة بألوان كهربائية فائقة",
        subtitleEn = "Electric glowing neon tubes & luminous circuit lines",
        requiredStars = 300,
        texture = BlockTextureType.NEON_CIRCUIT,
        screenBgTop = Color(0xFF0A0624),
        screenBgMid = Color(0xFF060414),
        screenBgBottom = Color(0xFF02010A),
        chassisPedestalTop = Color(0xFF120B33),
        chassisPedestalBottom = Color(0xFF050212),
        chassisFrameLight = Color(0xFF241459),
        chassisFrameMid = Color(0xFF140B36),
        chassisFrameDark = Color(0xFF09041C),
        chassisBorderStart = Color(0xFF00F5FF),
        chassisBorderMid = Color(0xFFFF00CC),
        chassisBorderEnd = Color(0xFF00FF9D),
        chassisGlowAmbient = Color(0xFFFF00CC),
        chassisGlowSpot = Color(0xFF00F5FF),
        wellBg = Color(0xFF050312),
        socketShadow = Color(0xFF020108),
        socketNormalStart = Color(0xFF0C0924),
        socketNormalEnd = Color(0xFF15103B),
        socketExitStart = Color(0xFF261C0A),
        socketExitEnd = Color(0xFF3D2C0A),
        socketRimNormal = Color(0xFF3C2B85),
        exitAccent = Color(0xFFFFE600),
        exitAccentLight = Color(0xFFFFFF8C),
        exitTunnelDark = Color(0xFF3B3000),
        hintColor = Color(0xFF00FF9D),
        hintLight = Color(0xFFB3FFE1),
        heroPalette = Block3DPalette(
            specularTop = Color(0xFFFFFFB3),
            faceLight = Color(0xFFFFF04D),
            faceBase = Color(0xFFFFC800),
            rightWall = Color(0xFFCC8B00),
            bottomWall = Color(0xFF8C5500),
            deepShadow = Color(0xFF3D2200),
            detailAccent = Color(0xFFFFFFB8)
        ),
        coralPalette = Block3DPalette(
            specularTop = Color(0xFFFFB3E6),
            faceLight = Color(0xFFFF2EB6),
            faceBase = Color(0xFFD9008D),
            rightWall = Color(0xFF9E0066),
            bottomWall = Color(0xFF660042),
            deepShadow = Color(0xFF2E001E),
            detailAccent = Color(0xFFFF8CE0)
        ),
        cyanPalette = Block3DPalette(
            specularTop = Color(0xFFB3FFFF),
            faceLight = Color(0xFF00F5FF),
            faceBase = Color(0xFF00B8D9),
            rightWall = Color(0xFF0084A8),
            bottomWall = Color(0xFF00526E),
            deepShadow = Color(0xFF002533),
            detailAccent = Color(0xFF99FFFF)
        ),
        emeraldPalette = Block3DPalette(
            specularTop = Color(0xFFB8FFD9),
            faceLight = Color(0xFF00FF88),
            faceBase = Color(0xFF00C968),
            rightWall = Color(0xFF00944C),
            bottomWall = Color(0xFF005E30),
            deepShadow = Color(0xFF002914),
            detailAccent = Color(0xFF99FFCC)
        ),
        amethystPalette = Block3DPalette(
            specularTop = Color(0xFFE0B3FF),
            faceLight = Color(0xFFBC42FF),
            faceBase = Color(0xFF8E14E8),
            rightWall = Color(0xFF6608B0),
            bottomWall = Color(0xFF410475),
            deepShadow = Color(0xFF1D0238),
            detailAccent = Color(0xFFD999FF)
        ),
        tangerinePalette = Block3DPalette(
            specularTop = Color(0xFFFFD1B3),
            faceLight = Color(0xFFFF7A1A),
            faceBase = Color(0xFFE64E00),
            rightWall = Color(0xFFB03700),
            bottomWall = Color(0xFF752200),
            deepShadow = Color(0xFF360E00),
            detailAccent = Color(0xFFFFB580)
        ),
        sapphirePalette = Block3DPalette(
            specularTop = Color(0xFFB3CCFF),
            faceLight = Color(0xFF337BFF),
            faceBase = Color(0xFF1452E6),
            rightWall = Color(0xFF0A38B0),
            bottomWall = Color(0xFF052275),
            deepShadow = Color(0xFF020F38),
            detailAccent = Color(0xFF99BBFF)
        )
    )

    val Cyberpunk2099 = BoardTheme(
        id = "cyberpunk_2099",
        nameAr = "سايبربانك 2099",
        nameEn = "Cyberpunk 2099",
        subtitleAr = "دروع معدنية بخطوط تحذير وهولوغرام مستقبلي",
        subtitleEn = "Armored chrome-cyber plates, hazard stripes & holo-grid",
        requiredStars = 450,
        texture = BlockTextureType.CYBER_HEX,
        screenBgTop = Color(0xFF210B2E),
        screenBgMid = Color(0xFF11091F),
        screenBgBottom = Color(0xFF080512),
        chassisPedestalTop = Color(0xFF241338),
        chassisPedestalBottom = Color(0xFF0B0617),
        chassisFrameLight = Color(0xFF422363),
        chassisFrameMid = Color(0xFF281642),
        chassisFrameDark = Color(0xFF160B26),
        chassisBorderStart = Color(0xFFFCE803),
        chassisBorderMid = Color(0xFFFF2A6D),
        chassisBorderEnd = Color(0xFF05D9E8),
        chassisGlowAmbient = Color(0xFFFCE803),
        chassisGlowSpot = Color(0xFFFF2A6D),
        wellBg = Color(0xFF0D0817),
        socketShadow = Color(0xFF05020A),
        socketNormalStart = Color(0xFF1A1229),
        socketNormalEnd = Color(0xFF261A3B),
        socketExitStart = Color(0xFF332D08),
        socketExitEnd = Color(0xFF4A420A),
        socketRimNormal = Color(0xFF54397D),
        exitAccent = Color(0xFFFCE803),
        exitAccentLight = Color(0xFFFFF78F),
        exitTunnelDark = Color(0xFF474100),
        hintColor = Color(0xFF05D9E8),
        hintLight = Color(0xFF9DF6FC),
        heroPalette = Block3DPalette(
            specularTop = Color(0xFFFFFFB8),
            faceLight = Color(0xFFFFF238),
            faceBase = Color(0xFFFCE803),
            rightWall = Color(0xFFC9B400),
            bottomWall = Color(0xFF8C7B00),
            deepShadow = Color(0xFF3D3500),
            detailAccent = Color(0xFF1A1400)
        ),
        coralPalette = Block3DPalette(
            specularTop = Color(0xFFFFB5CA),
            faceLight = Color(0xFFFF4D84),
            faceBase = Color(0xFFFF2A6D),
            rightWall = Color(0xFFC9124E),
            bottomWall = Color(0xFF8A0834),
            deepShadow = Color(0xFF3D0216),
            detailAccent = Color(0xFF05D9E8)
        ),
        cyanPalette = Block3DPalette(
            specularTop = Color(0xFFC2FBFF),
            faceLight = Color(0xFF3BF0FC),
            faceBase = Color(0xFF05D9E8),
            rightWall = Color(0xFF00A0B0),
            bottomWall = Color(0xFF006975),
            deepShadow = Color(0xFF002E36),
            detailAccent = Color(0xFFFF2A6D)
        ),
        emeraldPalette = Block3DPalette(
            specularTop = Color(0xFFE0FFB3),
            faceLight = Color(0xFFA6FF2E),
            faceBase = Color(0xFF7BE000),
            rightWall = Color(0xFF56A600),
            bottomWall = Color(0xFF376E00),
            deepShadow = Color(0xFF183300),
            detailAccent = Color(0xFF11091F)
        ),
        amethystPalette = Block3DPalette(
            specularTop = Color(0xFFEAC2FF),
            faceLight = Color(0xFFAD52FF),
            faceBase = Color(0xFF8224E3),
            rightWall = Color(0xFF5C10AD),
            bottomWall = Color(0xFF3B0875),
            deepShadow = Color(0xFF1B0338),
            detailAccent = Color(0xFFFCE803)
        ),
        tangerinePalette = Block3DPalette(
            specularTop = Color(0xFFFFD4B8),
            faceLight = Color(0xFFFF7D3B),
            faceBase = Color(0xFFFF5500),
            rightWall = Color(0xFFC43D00),
            bottomWall = Color(0xFF852600),
            deepShadow = Color(0xFF3D1000),
            detailAccent = Color(0xFFFCE803)
        ),
        sapphirePalette = Block3DPalette(
            specularTop = Color(0xFFC4DCFF),
            faceLight = Color(0xFF528FFF),
            faceBase = Color(0xFF2B62DE),
            rightWall = Color(0xFF1A43A6),
            bottomWall = Color(0xFF0E2A6E),
            deepShadow = Color(0xFF051233),
            detailAccent = Color(0xFF05D9E8)
        )
    )

    val ArcticFrost = BoardTheme(
        id = "arctic_frost",
        nameAr = "الجليد البلوري",
        nameEn = "Arctic Frost",
        subtitleAr = "بلورات ثلجية شفافة وبريق الشفق القطبي",
        subtitleEn = "Faceted glacial crystal shards & aurora shimmer",
        requiredStars = 600,
        texture = BlockTextureType.FROST_CRYSTAL,
        screenBgTop = Color(0xFF0B253D),
        screenBgMid = Color(0xFF07192B),
        screenBgBottom = Color(0xFF040E1A),
        chassisPedestalTop = Color(0xFF113554),
        chassisPedestalBottom = Color(0xFF071B2E),
        chassisFrameLight = Color(0xFF4CA3D9),
        chassisFrameMid = Color(0xFF246999),
        chassisFrameDark = Color(0xFF113A59),
        chassisBorderStart = Color(0xFFE6FAFF),
        chassisBorderMid = Color(0xFF7CE8FF),
        chassisBorderEnd = Color(0xFFA8FFD8),
        chassisGlowAmbient = Color(0xFF7CE8FF),
        chassisGlowSpot = Color(0xFFA8FFD8),
        wellBg = Color(0xFF081D30),
        socketShadow = Color(0xFF04101C),
        socketNormalStart = Color(0xFF0F2D47),
        socketNormalEnd = Color(0xFF194266),
        socketExitStart = Color(0xFF1D3E52),
        socketExitEnd = Color(0xFF285870),
        socketRimNormal = Color(0xFF4C8BB5),
        exitAccent = Color(0xFFFFD86B),
        exitAccentLight = Color(0xFFFFF2B8),
        exitTunnelDark = Color(0xFF1C4359),
        hintColor = Color(0xFF8CFFCE),
        hintLight = Color(0xFFD9FFEF),
        heroPalette = Block3DPalette(
            specularTop = Color(0xFFFFFBE0),
            faceLight = Color(0xFFFFE585),
            faceBase = Color(0xFFFFC845),
            rightWall = Color(0xFFD99816),
            bottomWall = Color(0xFF9E6908),
            deepShadow = Color(0xFF4F3202),
            detailAccent = Color.White
        ),
        coralPalette = Block3DPalette(
            specularTop = Color(0xFFFFE0EC),
            faceLight = Color(0xFFFF8CB8),
            faceBase = Color(0xFFE85A92),
            rightWall = Color(0xFFBD376D),
            bottomWall = Color(0xFF871E49),
            deepShadow = Color(0xFF450B23),
            detailAccent = Color(0xFFFFF0F6)
        ),
        cyanPalette = Block3DPalette(
            specularTop = Color(0xFFE6FCFF),
            faceLight = Color(0xFF8CEEFF),
            faceBase = Color(0xFF38C9EB),
            rightWall = Color(0xFF179AC2),
            bottomWall = Color(0xFF0A6B8C),
            deepShadow = Color(0xFF04384A),
            detailAccent = Color.White
        ),
        emeraldPalette = Block3DPalette(
            specularTop = Color(0xFFE3FFF3),
            faceLight = Color(0xFF7AF5C8),
            faceBase = Color(0xFF2ED49E),
            rightWall = Color(0xFF12A376),
            bottomWall = Color(0xFF077050),
            deepShadow = Color(0xFF033827),
            detailAccent = Color(0xFFE6FFF5)
        ),
        amethystPalette = Block3DPalette(
            specularTop = Color(0xFFF3E6FF),
            faceLight = Color(0xFFC99EFF),
            faceBase = Color(0xFF9B69E8),
            rightWall = Color(0xFF7242BD),
            bottomWall = Color(0xFF4D268A),
            deepShadow = Color(0xFF240F45),
            detailAccent = Color.White
        ),
        tangerinePalette = Block3DPalette(
            specularTop = Color(0xFFFFECE0),
            faceLight = Color(0xFFFFB285),
            faceBase = Color(0xFFF08448),
            rightWall = Color(0xFFC25E27),
            bottomWall = Color(0xFF8A3E14),
            deepShadow = Color(0xFF451C06),
            detailAccent = Color(0xFFFFF5EE)
        ),
        sapphirePalette = Block3DPalette(
            specularTop = Color(0xFFE0F0FF),
            faceLight = Color(0xFF78B9FF),
            faceBase = Color(0xFF3B8CE8),
            rightWall = Color(0xFF1E65BD),
            bottomWall = Color(0xFF0E4287),
            deepShadow = Color(0xFF062045),
            detailAccent = Color.White
        )
    )

    val VolcanicForge = BoardTheme(
        id = "volcanic_forge",
        nameAr = "البركان الذهبي",
        nameEn = "Volcanic Forge",
        subtitleAr = "صخور بازلتية مشققة بعروق الحمم المتوهجة",
        subtitleEn = "Obsidian forge blocks with glowing molten magma veins",
        requiredStars = 750,
        texture = BlockTextureType.MAGMA_VEIN,
        screenBgTop = Color(0xFF2B0E0A),
        screenBgMid = Color(0xFF170705),
        screenBgBottom = Color(0xFF0A0302),
        chassisPedestalTop = Color(0xFF33140E),
        chassisPedestalBottom = Color(0xFF120503),
        chassisFrameLight = Color(0xFF6B2B1C),
        chassisFrameMid = Color(0xFF421A11),
        chassisFrameDark = Color(0xFF240D08),
        chassisBorderStart = Color(0xFFFFAE33),
        chassisBorderMid = Color(0xFFFF4500),
        chassisBorderEnd = Color(0xFFFFD447),
        chassisGlowAmbient = Color(0xFFFF4500),
        chassisGlowSpot = Color(0xFFFFC107),
        wellBg = Color(0xFF140705),
        socketShadow = Color(0xFF0A0302),
        socketNormalStart = Color(0xFF24100C),
        socketNormalEnd = Color(0xFF331712),
        socketExitStart = Color(0xFF451E08),
        socketExitEnd = Color(0xFF5E2A0B),
        socketRimNormal = Color(0xFF6E3323),
        exitAccent = Color(0xFFFFA000),
        exitAccentLight = Color(0xFFFFE066),
        exitTunnelDark = Color(0xFF4A1800),
        hintColor = Color(0xFFFFD740),
        hintLight = Color(0xFFFFF3B0),
        heroPalette = Block3DPalette(
            specularTop = Color(0xFFFFF5B8),
            faceLight = Color(0xFFFFCF33),
            faceBase = Color(0xFFFF9800),
            rightWall = Color(0xFFD96400),
            bottomWall = Color(0xFF9E3A00),
            deepShadow = Color(0xFF4F1800),
            detailAccent = Color(0xFFFFF3B0)
        ),
        coralPalette = Block3DPalette(
            specularTop = Color(0xFFFFB58C),
            faceLight = Color(0xFFE8482C),
            faceBase = Color(0xFFB82414),
            rightWall = Color(0xFF8C140A),
            bottomWall = Color(0xFF5E0A04),
            deepShadow = Color(0xFF2E0301),
            detailAccent = Color(0xFFFFB833)
        ),
        cyanPalette = Block3DPalette(
            specularTop = Color(0xFFFFD8A8),
            faceLight = Color(0xFF635B59),
            faceBase = Color(0xFF423C3B),
            rightWall = Color(0xFF2E2928),
            bottomWall = Color(0xFF1C1918),
            deepShadow = Color(0xFF0D0B0B),
            detailAccent = Color(0xFFFF6A1A)
        ),
        emeraldPalette = Block3DPalette(
            specularTop = Color(0xFFFFE0A3),
            faceLight = Color(0xFF9E6B40),
            faceBase = Color(0xFF784B28),
            rightWall = Color(0xFF59351A),
            bottomWall = Color(0xFF3B210E),
            deepShadow = Color(0xFF1F1005),
            detailAccent = Color(0xFFFFC13B)
        ),
        amethystPalette = Block3DPalette(
            specularTop = Color(0xFFFFC2D4),
            faceLight = Color(0xFF8A355E),
            faceBase = Color(0xFF631E40),
            rightWall = Color(0xFF47122D),
            bottomWall = Color(0xFF2E0A1C),
            deepShadow = Color(0xFF17040E),
            detailAccent = Color(0xFFFF7A33)
        ),
        tangerinePalette = Block3DPalette(
            specularTop = Color(0xFFFFDFB0),
            faceLight = Color(0xFFFF7B24),
            faceBase = Color(0xFFD94C0B),
            rightWall = Color(0xFFA83305),
            bottomWall = Color(0xFF731F02),
            deepShadow = Color(0xFF380D00),
            detailAccent = Color(0xFFFFE169)
        ),
        sapphirePalette = Block3DPalette(
            specularTop = Color(0xFFD9C7BA),
            faceLight = Color(0xFF59495E),
            faceBase = Color(0xFF3D3042),
            rightWall = Color(0xFF2A202E),
            bottomWall = Color(0xFF1A131D),
            deepShadow = Color(0xFF0C080E),
            detailAccent = Color(0xFFFF551A)
        )
    )

    val all: List<BoardTheme> = listOf(
        RoyalGem,
        ArtisanWood,
        NeonPulse,
        Cyberpunk2099,
        ArcticFrost,
        VolcanicForge
    )

    fun byId(id: String?): BoardTheme =
        all.firstOrNull { it.id == id } ?: RoyalGem

    fun unlockedCount(totalStars: Int): Int = all.count { it.isUnlocked(totalStars) }
}
