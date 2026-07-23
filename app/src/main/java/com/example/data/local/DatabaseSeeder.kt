package com.example.data.local

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object DatabaseSeeder {
    suspend fun seedInitialData(database: AppDatabase, context: Context) = withContext(Dispatchers.IO) {
        val userDao = database.userDao()
        val articleDao = database.articleDao()
        val adDao = database.adDao()

        if (userDao.getUsersCount() == 0) {
            // Seed Default Journalists
            val defaultUser1 = UserEntity(
                username = "zamalek_media",
                fullName = "أحمد الملكي",
                email = "ahmed@zamalek.com",
                passwordHash = "123456",
                badgeTitle = "كبير مراسلي الزمالك",
                bio = "تغطية شاملة وكواليس نارية من داخل القلعة البيضاء ميت عقبة."
            )
            val userId1 = userDao.insertUser(defaultUser1)

            val defaultUser2 = UserEntity(
                username = "white_knight",
                fullName = "محمود الفارس",
                email = "mahmoud@zamalek.com",
                passwordHash = "123456",
                badgeTitle = "محلل رياضات الصالات",
                bio = "متابعة ألعاب الصالات السلة واليد والطائرة بنادي الزمالك."
            )
            val userId2 = userDao.insertUser(defaultUser2)

            // Package name for resource URIs
            val pkg = context.packageName

            // Seed Initial Articles
            val article1 = ArticleEntity(
                userId = userId1,
                authorName = "أحمد الملكي",
                authorBadge = "كبير المراسلين",
                title = "الزمالك يستعد لمواجهة البطولة الإفريقية بصفوف مكتملة وعزيمة الفوز",
                category = "الفريق الأول",
                imageUri = "android.resource://$pkg/drawable/img_zamalek_hero_1784841978349",
                content = """أنهى الفريق الأول لكرة القدم بنادي الزمالك مرانه الرئيسي مساء اليوم على ملعب النادي بميت عقبة، وسط معنويات مرتفعة وإصرار كبير من جميع اللاعبين للظفر بنقاط المباراة القادمة في البطولة الإفريقية.

وصرح المدير الفني للفريق خلال المؤتمر الصحفي قائلاً: "نحن ندخل المباراة بتركيز كامل، والجمهور الزملكوي العظيم هو سلاحنا الأول والداعم الدائم لنا في كل الملاعب. تم تجهيز جميع القوة الضاربة للفريق وهدفنا الوحيد هو منصة التتويج."

وقد شهد التدريب حضوراً جماهيرياً غفيراً هتف للاعبين وحثهم على تقديم أفضل أداء يليق بقميص ميت عقبة التاريخي. واستعاد الفريق كافة المصابين بنسبة 100% ليصبح الجاهزية كاملة للموقعة الكروية المرتقبة.""",
                publishedDateFormatted = "الخميس ٢٣ يوليو ٢٠٢٦",
                publishedTimeFormatted = "06:30 م",
                timestamp = System.currentTimeMillis() - 3600000 * 2,
                viewsCount = 3420,
                likesCount = 482,
                isPinned = true
            )

            val article2 = ArticleEntity(
                userId = userId1,
                authorName = "أحمد الملكي",
                authorBadge = "كبير المراسلين",
                title = "صفقة سوبر جديدة تنضم رسميًا إلى كتيبة القلعة البيضاء",
                category = "الصفقات الجديدة",
                imageUri = "android.resource://$pkg/drawable/img_zamalek_match_1784841989308",
                content = """نجح مجلس إدارة نادي الزمالك في حسم التعاقد مع النجم الدوري الجديد لتدعيم خط هجوم الفارس الأبيض خلال فترة الانتقالات الصيفية، بناءً على توصية الفنية للمدير الفني.

تم توقيع العقود رسميًا في مقر النادي بميت عقبة بحضور رئيس النادي وأعضاء مجلس الإدارة، وأعرب اللاعب عن سعادته البالغة بالانضمام لأعرق أندية إفريقيا.

وقال اللاعب في تصريحاته الأولى: "ارتداء قميص نادي الزمالك بحطين أحمرين هو شرف كبير لأي لاعب كرة قدم في الوطن العربي. أوعد الجماهير بالقتال في الملعب لحصد جميع القاب البطولات التي نشارك فيها هذا الموسم."

ومن المقرر أن ينتظم اللاعب في التدريبات الجماعية بدءاً من صباح الغد استعداداً للظهور الرسمي الأول.""",
                publishedDateFormatted = "الخميس ٢٣ يوليو ٢٠٢٦",
                publishedTimeFormatted = "04:15 م",
                timestamp = System.currentTimeMillis() - 3600000 * 5,
                viewsCount = 5120,
                likesCount = 890,
                isPinned = false
            )

            val article3 = ArticleEntity(
                userId = userId2,
                authorName = "محمود الفارس",
                authorBadge = "محلل ألعاب الصالات",
                title = "فريق السلة الملكي يحسم القمة ويتصدر جدول ترتيب الدوري الممتاز",
                category = "كرة السلة",
                imageUri = "android.resource://$pkg/drawable/img_zamalek_hero_1784841978349",
                content = """حقق فريق كرة السلة بنادي الزمالك فوزاً مستحقاً وكبيراً في موقعة القمة الصعبة، بعد أداء تكتيكي رفيع المستوى من نجوم صالة عبد الرحمن فوزي.

سيطر ملوك الصالة على مجريات المباراة منذ الربع الأول بفضل التصويبات الثلاثية المحكمة والدفاع القوي تحت السلة، لينهي اللقاء بفارق عريض يؤكد جاهزية الفريق للحفاظ على درع الدوري.

وأشاد الجهاز الفني بالروح القتالية للاعبين، مشيراً إلى أن تركيز الفريق ينصب حالياً على الأدوار الإقصائية القادمة لإسعاد الجماهير البيضاء وفريق ألعاب الصالات المميز.""",
                publishedDateFormatted = "الأربعاء ٢٢ يوليو ٢٠٢٦",
                publishedTimeFormatted = "09:00 م",
                timestamp = System.currentTimeMillis() - 3600000 * 20,
                viewsCount = 1890,
                likesCount = 310,
                isPinned = false
            )

            articleDao.insertArticle(article1)
            articleDao.insertArticle(article2)
            articleDao.insertArticle(article3)
        }

        if (adDao.getAdsCount() == 0) {
            val pkg = context.packageName
            val ad1 = AdEntity(
                sponsorName = "متجر الزمالك الرسمي",
                title = "خصم 30% على قميص الزمالك الأصلي الخطين الحمر!",
                description = "احصل على القميص الملكي الرسمي الموسم الجديد بخصومات حصرية لمستخدمي تطبيق أخبار الزمالك.",
                imageUrl = "android.resource://$pkg/drawable/img_ad_banner_1784842000682",
                ctaText = "شاهد العروض والمنتجات",
                targetUrl = "https://www.zamaleksc.com",
                badgeText = "إعلان راعي رسمي"
            )
            val ad2 = AdEntity(
                sponsorName = "طيران الملكية للرحلات الرياضية",
                title = "سافر مع الفارس الأبيض في المباريات الإفريقية الخارجيّة",
                description = "باقات تنقل وإقامة كاملة لمشجعي الزمالك في المباريات القارية بأسعار مميزة.",
                imageUrl = "android.resource://$pkg/drawable/img_ad_banner_1784842000682",
                ctaText = "احجز رحلتك الآن",
                targetUrl = "https://www.zamaleksc.com",
                badgeText = "إعلان ممول"
            )
            adDao.insertAd(ad1)
            adDao.insertAd(ad2)
        }
    }
}
