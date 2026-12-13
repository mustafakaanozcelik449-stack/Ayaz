package com.example.game.coop

import androidx.annotation.Keep
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.game.model.VehicleType
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class CoopUserProfile(
    @DocumentId val docId: String = "",
    val userId: String = "",
    val nickname: String = "KuşSever",
    val shirtIndex: Int = 0,
    val wearingCap: Boolean = false,
    val wearingGlasses: Boolean = false,
    val lastRoomCode: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CoopWorldRoom(
    @DocumentId val roomCode: String = "",
    val hostUid: String = "",
    val hostName: String = "",
    val worldName: String = "Kuş ve Akva Dünyası",
    val cityId: String = "MERKEZ",
    val memberUids: List<String> = emptyList(),
    val roomOpen: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CoopPlayerPresence(
    @DocumentId val playerId: String = "",
    val userId: String = "",
    val nickname: String = "Oyuncu",
    val cityId: String = "MERKEZ",
    val zoneName: String = "SHOP",
    val posX: Double = 6.5,
    val posY: Double = 0.0,
    val posZ: Double = -3.5,
    val yawDeg: Double = 0.0,
    val walkSpeed: Double = 0.0,
    val vehicleName: String = "NONE",
    val shirtIndex: Int = 0,
    val wearingCap: Boolean = false,
    val wearingGlasses: Boolean = false,
    val emoteText: String = "",
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class CoopMsgKind {
    CHAT,
    EMOTE,
    GIFT,
    SYSTEM;

    companion object {
        fun safeValueOf(raw: String): CoopMsgKind =
            entries.firstOrNull { it.name == raw } ?: CHAT
    }
}

@Keep
@IgnoreExtraProperties
data class CoopChatMessage(
    @DocumentId val id: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val text: String = "",
    val kind: String = CoopMsgKind.CHAT.name,
    val targetUid: String = "",
    val giftGold: Long = 0L,
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Immutable
data class CoopRenderPlayer(
    val userId: String,
    val nickname: String,
    val cityId: String,
    val zoneName: String,
    val x: Float,
    val y: Float,
    val z: Float,
    val yawDeg: Float,
    val walkSpeed: Float,
    val vehicle: VehicleType,
    val shirtIndex: Int,
    val wearingCap: Boolean,
    val wearingGlasses: Boolean,
    val emoteText: String
)

fun CoopPlayerPresence.toRenderPlayer(): CoopRenderPlayer {
    val parsedVehicle = VehicleType.entries.firstOrNull { it.name == vehicleName } ?: VehicleType.NONE
    return CoopRenderPlayer(
        userId = userId.ifBlank { playerId },
        nickname = nickname.ifBlank { "Oyuncu" },
        cityId = cityId.ifBlank { "MERKEZ" },
        zoneName = zoneName.ifBlank { "SHOP" },
        x = posX.toFloat(),
        y = posY.toFloat(),
        z = posZ.toFloat(),
        yawDeg = yawDeg.toFloat(),
        walkSpeed = walkSpeed.toFloat(),
        vehicle = parsedVehicle,
        shirtIndex = shirtIndex.coerceIn(0, 7),
        wearingCap = wearingCap,
        wearingGlasses = wearingGlasses,
        emoteText = emoteText
    )
}

object CoopAvatarPalette {
    val shirtColors: List<Color> = listOf(
        Color(0xFF1EA896), // Lagoon Teal
        Color(0xFFE65100), // Sunset Orange
        Color(0xFF1E88E5), // Ocean Blue
        Color(0xFF8E24AA), // Royal Purple
        Color(0xFF43A047), // Forest Emerald
        Color(0xFFD81B60), // Coral Rose
        Color(0xFFF9A825), // Honey Gold
        Color(0xFF37474F)  // Midnight Slate
    )

    val shirtNames: List<String> = listOf(
        "Turkuaz", "Turuncu", "Okyanus", "Mor", "Zümrüt", "Mercan", "Altın", "Gece"
    )

    fun colorForIndex(idx: Int): Color = shirtColors[idx.coerceIn(0, shirtColors.lastIndex)]
}
