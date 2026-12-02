package com.splitsheet.app.data

import androidx.room.TypeConverter
import com.splitsheet.app.model.AuditEntry
import com.splitsheet.app.model.CurrencyCode
import com.splitsheet.app.model.ExpenseCategory
import com.splitsheet.app.model.ExpenseStatus
import com.splitsheet.app.model.RecurrenceRule
import com.splitsheet.app.model.SplitAllocation
import com.splitsheet.app.model.SplitType
import com.splitsheet.app.model.SubItem
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class Converters {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    @TypeConverter fun fromAllocations(value: List<SplitAllocation>): String = json.encodeToString(value)
    @TypeConverter fun toAllocations(raw: String): List<SplitAllocation> =
        if (raw.isBlank()) emptyList() else json.decodeFromString(raw)

    @TypeConverter fun fromSubItems(value: List<SubItem>): String = json.encodeToString(value)
    @TypeConverter fun toSubItems(raw: String): List<SubItem> =
        if (raw.isBlank()) emptyList() else json.decodeFromString(raw)

    @TypeConverter fun fromAuditLog(value: List<AuditEntry>): String = json.encodeToString(value)
    @TypeConverter fun toAuditLog(raw: String): List<AuditEntry> =
        if (raw.isBlank()) emptyList() else json.decodeFromString(raw)

    @TypeConverter fun fromStringList(value: List<String>): String = json.encodeToString(value)
    @TypeConverter fun toStringList(raw: String): List<String> =
        if (raw.isBlank()) emptyList() else json.decodeFromString(raw)

    @TypeConverter fun fromCurrency(value: CurrencyCode): String = value.name
    @TypeConverter fun toCurrency(raw: String): CurrencyCode =
        runCatching { CurrencyCode.valueOf(raw) }.getOrDefault(CurrencyCode.INR)

    @TypeConverter fun fromStatus(value: ExpenseStatus): String = value.name
    @TypeConverter fun toStatus(raw: String): ExpenseStatus =
        runCatching { ExpenseStatus.valueOf(raw) }.getOrDefault(ExpenseStatus.PENDING)

    @TypeConverter fun fromSplitType(value: SplitType): String = value.name
    @TypeConverter fun toSplitType(raw: String): SplitType =
        runCatching { SplitType.valueOf(raw) }.getOrDefault(SplitType.EQUAL)

    @TypeConverter fun fromCategory(value: ExpenseCategory): String = value.name
    @TypeConverter fun toCategory(raw: String): ExpenseCategory =
        runCatching { ExpenseCategory.valueOf(raw) }.getOrDefault(ExpenseCategory.GROCERIES)

    @TypeConverter fun fromRecurrence(value: RecurrenceRule): String = value.name
    @TypeConverter fun toRecurrence(raw: String): RecurrenceRule =
        runCatching { RecurrenceRule.valueOf(raw) }.getOrDefault(RecurrenceRule.NONE)
}
