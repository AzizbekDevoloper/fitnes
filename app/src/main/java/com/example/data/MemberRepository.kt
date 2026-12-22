package com.example.data

import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.random.Random

enum class MembershipStatus {
    ACTIVE,
    EXPIRING,
    OVERDUE
}

data class MemberUiModel(
    val entity: MemberEntity,
    val status: MembershipStatus,
    val isPendingLabel: Boolean
) {
    val id: String get() = entity.id
    val name: String get() = entity.name
    val phone: String get() = entity.phone
    val gender: String get() = entity.gender
    val plan: String get() = entity.plan
    val price: Long get() = entity.price
    val startDate: String get() = entity.startDate
    val expiryDate: String get() = entity.expiryDate
    val initials: String get() = FormatUtils.computeInitials(entity.name)
}

object FormatUtils {
    private val dateFormat = ThreadLocal.withInitial {
        SimpleDateFormat("dd.MM.yyyy", Locale.US)
    }

    private val timeFormat = ThreadLocal.withInitial {
        SimpleDateFormat("dd.MM.yyyy • HH:mm", Locale.US)
    }

    private val uzbekMonths = arrayOf(
        "Yanvar", "Fevral", "Mart", "Aprel", "May", "Iyun",
        "Iyul", "Avgust", "Sentabr", "Oktabr", "Noyabr", "Dekabr"
    )

    fun formatSum(amount: Long): String {
        return "${formatNumberWithSpaces(amount)} so'm"
    }

    fun formatNumberWithSpaces(amount: Long): String {
        if (amount == 0L) return "0"
        val digits = amount.toString()
        val sb = StringBuilder()
        var count = 0
        for (i in digits.length - 1 downTo 0) {
            if (count > 0 && count % 3 == 0) sb.append(' ')
            sb.append(digits[i])
            count++
        }
        return sb.reverse().toString()
    }

    fun parseAmountDigits(input: String): Long {
        val digits = input.filter { it.isDigit() }.take(12)
        return digits.toLongOrNull() ?: 0L
    }

    fun computeInitials(name: String): String {
        val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        if (parts.isEmpty()) return "YA"
        val first = parts[0].firstOrNull()?.uppercaseChar()?.toString().orEmpty()
        val second = if (parts.size > 1) {
            parts[1].firstOrNull()?.uppercaseChar()?.toString().orEmpty()
        } else {
            parts[0].getOrNull(1)?.uppercaseChar()?.toString().orEmpty()
        }
        return (first + second).ifBlank { "YA" }
    }

    fun normalizeName(name: String): String {
        return name.trim().lowercase(Locale.ROOT).replace(Regex("\\s+"), " ")
    }

    fun normalizePhoneDigits(phone: String): String {
        return phone.filter { it.isDigit() }
    }

    fun todayDateString(): String {
        return dateFormat.get()!!.format(Date())
    }

    fun currentMonthNameUz(): String {
        val cal = Calendar.getInstance()
        return uzbekMonths[cal.get(Calendar.MONTH)]
    }

    fun nowReceiptTimestamp(): String {
        return timeFormat.get()!!.format(Date())
    }

    fun formatMillisToUzDate(millis: Long): String {
        return dateFormat.get()!!.format(Date(millis))
    }

    fun parseUzDateToMillis(dateStr: String): Long? {
        return runCatching {
            val fmt = SimpleDateFormat("dd.MM.yyyy", Locale.US).apply { isLenient = false }
            fmt.parse(dateStr.trim())?.time
        }.getOrNull()
    }

    fun addOneMonth(startDateStr: String): String {
        val startMillis = parseUzDateToMillis(startDateStr) ?: System.currentTimeMillis()
        val cal = Calendar.getInstance().apply {
            timeInMillis = startMillis
            add(Calendar.MONTH, 1)
        }
        return dateFormat.get()!!.format(cal.time)
    }

    fun computeStatusFromExpiry(expiryStr: String, isPendingPayment: Boolean): Pair<MembershipStatus, Boolean> {
        if (isPendingPayment) {
            return MembershipStatus.OVERDUE to true
        }
        val expMillis = parseUzDateToMillis(expiryStr) ?: return MembershipStatus.ACTIVE to false
        val todayCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val expCal = Calendar.getInstance().apply {
            timeInMillis = expMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val diffDays = TimeUnit.MILLISECONDS.toDays(expCal.timeInMillis - todayCal.timeInMillis)
        return when {
            diffDays < 0L -> MembershipStatus.OVERDUE to false
            diffDays <= 3L -> MembershipStatus.EXPIRING to false
            else -> MembershipStatus.ACTIVE to false
        }
    }

    fun generateCheckId(): String {
        val num = Random.nextInt(8492, 9999)
        return "#CHK-$num"
    }
}

class MemberRepository(
    private val memberDao: MemberDao,
    private val receiptDao: ReceiptDao
) {
    val members: Flow<List<MemberEntity>> = memberDao.observeAll()
    val receipts: Flow<List<ReceiptEntity>> = receiptDao.observeAll()

    suspend fun addMemberWithReceipt(
        name: String,
        phone: String,
        gender: String,
        plan: String,
        price: Long,
        startDate: String,
        expiryDate: String,
        method: String
    ): Pair<MemberEntity, ReceiptEntity> {
        val nextNum = (memberDao.getMaxMemberNumber() ?: 1104) + 1
        val memberId = "PA-$nextNum"
        val member = MemberEntity(
            id = memberId,
            name = name.trim(),
            phone = phone.trim(),
            gender = gender,
            plan = plan,
            price = price,
            startDate = startDate,
            expiryDate = expiryDate,
            isPendingPayment = false
        )
        val receipt = ReceiptEntity(
            checkId = FormatUtils.generateCheckId(),
            memberId = memberId,
            memberName = member.name,
            method = method,
            amount = price,
            timestampLabel = FormatUtils.nowReceiptTimestamp()
        )
        memberDao.insert(member)
        receiptDao.insert(receipt)
        return member to receipt
    }

    suspend fun acceptPayment(
        member: MemberEntity,
        amount: Long,
        method: String
    ): ReceiptEntity {
        val today = FormatUtils.todayDateString()
        val newExpiry = FormatUtils.addOneMonth(today)
        val updated = member.copy(
            price = amount,
            startDate = today,
            expiryDate = newExpiry,
            isPendingPayment = false
        )
        val receipt = ReceiptEntity(
            checkId = FormatUtils.generateCheckId(),
            memberId = member.id,
            memberName = member.name,
            method = method,
            amount = amount,
            timestampLabel = FormatUtils.nowReceiptTimestamp()
        )
        memberDao.update(updated)
        receiptDao.insert(receipt)
        return receipt
    }

    suspend fun removeMember(id: String) {
        memberDao.deleteById(id)
    }
}
