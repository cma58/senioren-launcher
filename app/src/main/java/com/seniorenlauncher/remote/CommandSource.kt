package com.seniorenlauncher.remote

import com.seniorenlauncher.util.PhoneMatch

/** Where a remote command came from, and so where its replies go. */
sealed class CommandSource {
    /** An SMS from [number]. SMS senders can be faked: changes need the PIN (see [RemoteCommands]). */
    data class Sms(val number: String) : CommandSource()

    /**
     * A private Telegram message. [phone] is the sender's number as Telegram reports it (digits, empty when
     * they hide it); [chatId] is the private chat (== [userId]).
     */
    data class Telegram(val chatId: Long, val userId: Long, val phone: String) : CommandSource()

    /** For logs, without the whole number. */
    fun describe(): String = when (this) {
        is Sms -> "SMS ${PhoneMatch.mask(number)}"
        is Telegram -> "Telegram user ${PhoneMatch.mask(userId.toString())}"
    }
}
