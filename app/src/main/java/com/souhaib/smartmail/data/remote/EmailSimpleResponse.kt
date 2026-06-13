package com.souhaib.smartmail.data.remote

import com.google.gson.annotations.SerializedName
import com.souhaib.smartmail.data.local.SmartMailEntity

data class EmailSimpleResponse(
    @SerializedName("gmailId") val gmailId: String,
    @SerializedName("gmailEmail") val gmailEmail: String?,
    @SerializedName("subject") val subject: String,
    @SerializedName("fromEmail") val fromEmail: String,
    @SerializedName("snippet") val snippet: String,
    @SerializedName("category") val category: String?, 
    @SerializedName("priority") val priority: String?, 
    @SerializedName("receivedAt") val receivedAt: String, 
    @SerializedName("summary") val summary: String,
    @SerializedName("entities") val entities: List<EntityModel> = emptyList() 
)

data class EntityModel(
    @SerializedName("type") val type: String,
    @SerializedName("value") val value: String
)

fun EmailSimpleResponse.toEntity(): SmartMailEntity {
    // توحيد الفئة وتحويلها لكابيتال مع وضع قيمة افتراضية آمنة لمنع الـ Null Pointer
    val safeCategory = this.category?.uppercase() ?: "GENERAL"

    // توزيع ذكي وعملي للألوان لـ 13 تصنيفاً قادماً من السيرفر لتغذية واجهة المستخدم (UI)
    val color = when (safeCategory) {
        "WORK" -> "#1A73E8"        // أزرق رسمي - للعمل والمهام
        "PERSONAL" -> "#188038"    // أخضر مهدئ - للرسائل الشخصية والعائلية
        "URGENT" -> "#D93025"      // أحمر تنبيهي - للحالات الطارئة جداً
        
        "FINANCE" -> "#129EAF"     // نيلي/فيروزي - للبنوك والتحويلات المالية
        "TRAVEL" -> "#E57373"      // وردي/أحمر فاتح - لرحلات الطيران وحجوزات الفنادق
        "SUPPORT" -> "#00ACC1"     // سماوي داكن - لتذاكر الدعم الفني والشكاوى
        "SHOPPING" -> "#FFB300"    // عسلي/ذهبي - للمشتريات والفواتير والطلبيات
        "EDUCATION" -> "#3949AB"   // كحلي/أزرق داكن - للجامعة، المنصات التعليمية والموديلات
        "HEALTH" -> "#009688"      // تركواز/تيل - للمواعيد الطبية والتقارير الصحية
        
        "SOCIAL" -> "#E91E63"      // وردي فاقع - لشبكات التواصل الاجتماعي (لينكد إن، فيسبوك)
        "UPDATES" -> "#FB8C00"     // 🛠️ تم الإصلاح: برتقالي - للتحديثات والإشعارات التلقائية
        "NEWS" -> "#607D8B"        // رمادي مزرق - للمقالات والنشرات الإخبارية
        "PROMOTIONS" -> "#F4511E"  // برتقالي محمر - للإعلانات التسويقية والعروض
        "SPAM" -> "#5D4037"        // بني داكن - للرسائل المزعجة والمشبوهة
        
        else -> "#70757A"          // رمادي افتراضي (GENERAL / UNKNOWN)
    }

    // استخراج اسم المرسل بأمان قبل علامة الـ < (مثال: Souhaib <email@..> تصبح Souhaib)
    val extractedSenderName = if (this.fromEmail.contains("<")) {
        this.fromEmail.substringBefore("<").trim()
    } else {
        this.fromEmail.substringBefore("@").trim()
    }

    // حساب منطق الاستعجال بناءً على الفئة أو الأولوية القادمة من الـ Spring Boot
    val isUrgentMail = this.priority?.equals("HIGH", ignoreCase = true) == true || safeCategory == "URGENT"

    return SmartMailEntity(
        id = this.gmailId,
        senderName = extractedSenderName.ifEmpty { "مرسل غير معروف" },
        senderEmail = this.fromEmail,
        subject = this.subject,
        fullBody = this.snippet,
        aiSummary = this.summary,
        aiCategory = safeCategory, // 👈 تمرير الفئة الآمنة الموحدة
        isUrgent = isUrgentMail,
        uiTimeFormatted = this.receivedAt,
        uiCategoryColor = color
    )
}
