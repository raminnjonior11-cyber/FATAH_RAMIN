package com.example.data

import com.example.model.Chapter
import com.example.model.Mission
import com.example.model.MissionReadiness
import com.example.model.PartCategory
import com.example.model.RequirementCheck
import com.example.model.SpacecraftDesign
import com.example.model.SpacecraftPart
import com.example.ui.theme.toPersianDigits

object CampaignCatalog {

    val chapters: List<Chapter> = listOf(
        Chapter(
            id = 1,
            titleFa = "فصل ۱: مدار پایین زمین",
            subtitleFa = "آزمایش سامانه‌های پایه و رصد جو زمین",
            planetPrimaryHex = 0xFF1F75FE,
            planetSecondaryHex = 0xFF14B88A,
            atmosphereGlowHex = 0xFF4CC9F0
        ),
        Chapter(
            id = 2,
            titleFa = "فصل ۲: سپر مغناطیسی زمین",
            subtitleFa = "مطالعه کمربندهای ون آلن و باد خورشیدی",
            planetPrimaryHex = 0xFF2855C7,
            planetSecondaryHex = 0xFF5D9CFF,
            atmosphereGlowHex = 0xFF2EE6FF
        ),
        Chapter(
            id = 3,
            titleFa = "فصل ۳: مدار ماه و دهانه‌ها",
            subtitleFa = "نقشه‌برداری قطب جنوب ماه و جستجوی یخ",
            planetPrimaryHex = 0xFF9EA7B8,
            planetSecondaryHex = 0xFF6B7487,
            atmosphereGlowHex = 0xFFC5D2E8
        ),
        Chapter(
            id = 4,
            titleFa = "فصل ۴: نقطه لاگرانژی خورشیدی",
            subtitleFa = "رصد تاج خورشید و پایش طوفان‌های فضایی",
            planetPrimaryHex = 0xFFFF9F1C,
            planetSecondaryHex = 0xFFFF5E3A,
            atmosphereGlowHex = 0xFFFFD166
        ),
        Chapter(
            id = 5,
            titleFa = "فصل ۵: جو سرخ مریخ",
            subtitleFa = "بررسی دره‌های مریخی و ردپای آب باستانی",
            planetPrimaryHex = 0xFFD15836,
            planetSecondaryHex = 0xFF8C311B,
            atmosphereGlowHex = 0xFFFF8C61
        ),
        Chapter(
            id = 6,
            titleFa = "فصل ۶: کمربند سیارک‌ها",
            subtitleFa = "نمونه‌برداری غبار کیهانی از سرس و وستا",
            planetPrimaryHex = 0xFF7D7872,
            planetSecondaryHex = 0xFF4A4743,
            atmosphereGlowHex = 0xFFB0A89E
        ),
        Chapter(
            id = 7,
            titleFa = "فصل ۷: قمرهای یخی مشتری",
            subtitleFa = "جستجوی اقیانوس زیرسطحی در اروپا و گانیمد",
            planetPrimaryHex = 0xFFD9A066,
            planetSecondaryHex = 0xFFA6633C,
            atmosphereGlowHex = 0xFFFFC98B
        ),
        Chapter(
            id = 8,
            titleFa = "فصل ۸: حلقه‌های زحل و تیتان",
            subtitleFa = "تحلیل ذرات یخی حلقه‌ها و دریاچه‌های متان",
            planetPrimaryHex = 0xFFE3C47D,
            planetSecondaryHex = 0xFFB38E48,
            atmosphereGlowHex = 0xFFFFE39C,
            hasRings = true
        ),
        Chapter(
            id = 9,
            titleFa = "فصل ۹: غول‌های یخی دوردست",
            subtitleFa = "پژوهش طوفان‌های آبی نپتون و مدار اورانوس",
            planetPrimaryHex = 0xFF3373E6,
            planetSecondaryHex = 0xFF1F459E,
            atmosphereGlowHex = 0xFF6BA6FF,
            hasRings = true
        ),
        Chapter(
            id = 10,
            titleFa = "فصل ۱۰: مرز فضای میان‌ستاره‌ای",
            subtitleFa = "عبور از هلیوسفر و ثبت پیام علمی بشریت",
            planetPrimaryHex = 0xFF5D3FD3,
            planetSecondaryHex = 0xFF1E1A4A,
            atmosphereGlowHex = 0xFF9D7BFF
        )
    )

    private data class MissionTemplate(
        val titleFa: String,
        val targetNameFa: String,
        val briefingFa: String,
        val discoveryFa: String,
        val altitudeFa: String,
        val reqCategory: PartCategory? = null
    )

    private val chapterMissionTemplates: Map<Int, List<MissionTemplate>> = mapOf(
        1 to listOf(
            MissionTemplate(
                "اولین پرواز مداری",
                "مدار ۴۰۰ کیلومتری زمین",
                "کاوشگر پایه خود را با پنل خورشیدی و آنتن مخابراتی آماده کنید تا اولین تماس رادیویی موفق برقرار شود.",
                "در ارتفاع ۴۰۰ کیلومتری، ماهواره‌ها هر ۹۲ دقیقه یک بار به دور زمین می‌چرخند.",
                "۴۰۰ کیلومتر"
            ),
            MissionTemplate(
                "پایش ابرها و اقلیم",
                "لایه استراتوسفر زمین",
                "با نصب طیف‌سنج نوری، الگوی ابرها و میزان بخار آب در جو بالایی را اندازه‌گیری کنید.",
                "طیف‌سنجی مداری به پیش‌بینی دقیق‌تر بارش‌ها و پایش تغییرات اقلیمی کمک می‌کند.",
                "۵۲۰ کیلومتر",
                PartCategory.SCIENTIFIC
            ),
            MissionTemplate(
                "پایدارسازی جهت‌گیری",
                "مدار خورشیدآهنگ",
                "پایداری فضاپیما را با رانشگر یا چرخ ژیروسکوپی تقویت کنید تا تصویربرداری بدون لرزش انجام شود.",
                "چرخ‌های واکنش با استفاده از قانون بقای تکانه زاویه‌ای بدون مصرف سوخت فضاپیما را می‌چرخانند.",
                "۶۸۰ کیلومتر"
            ),
            MissionTemplate(
                "جمع‌آوری ذرات اتمسفر بالا",
                "لایه ترموسفر",
                "با استفاده از نمونه‌بردار غبار و سپر حرارتی، ذرات رقیق لایه بیرونی جو را بررسی کنید.",
                "در لایه ترموسفر ذرات هوا بسیار پراکنده‌اند اما بر اثر تابش خورشید انرژی بالایی دارند.",
                "۸۲۰ کیلومتر"
            ),
            MissionTemplate(
                "آزمون کامل سامانه فتح",
                "مدار میانی زمین",
                "اولین ماموریت جامع فصل یک: تعادل کامل میان انرژی، مخابرات و ابزار علمی برای بازگشایی فصل دوم.",
                "هماهنگی همزمان توان الکتریکی و مخابرات کلید موفقیت تمام ماموریت‌های فضایی است.",
                "۱,۲۰۰ کیلومتر",
                PartCategory.DECORATIVE
            )
        ),
        2 to listOf(
            MissionTemplate(
                "رصد شفق‌های قطبی",
                "مدار قطبی زمین",
                "مغناطیس‌سنج را فعال کنید و برخورد ذرات خورشیدی با میدان مغناطیسی قطب شمال را ثبت نمایید.",
                "شفق‌های قطبی حاصل برانگیخته شدن اتم‌های اکسیژن و نیتروژن در ارتفاع ۱۰۰ تا ۳۰۰ کیلومتری هستند.",
                "۲,۴۰۰ کیلومتر",
                PartCategory.SENSORS_COMMS
            ),
            MissionTemplate(
                "سنجش کمربند درونی ون آلن",
                "کمربند تشعشعی درونی",
                "عایق حرارتی و باتری فضایی را برای عبور ایمن از ناحیه پرانرژی مغناطیسی آماده کنید.",
                "میدان مغناطیسی زمین مانند سپری نامرئی از زیست‌کره در برابر ذرات باردار محافظت می‌کند.",
                "۴,۵۰۰ کیلومتر"
            ),
            MissionTemplate(
                "ردیابی باد خورشیدی",
                "مگنتوسفر خارجی",
                "با افزایش توان علمی و مخابراتی، تغییرات فشار باد خورشیدی را به ایستگاه زمینی گزارش دهید.",
                "سرعت باد خورشیدی بین ۳۰۰ تا ۸۰۰ کیلومتر بر ثانیه متغیر است.",
                "۸,۰۰۰ کیلومتر"
            ),
            MissionTemplate(
                "شبکه بازتاب سیگنال",
                "مدار زمین‌آهنگ میانی",
                "آنتن فرکانس بالا و پایداری قوی برای ارسال پیوسته داده‌های هواشناسی فضایی نیاز است.",
                "ماهواره‌های هواشناسی فضایی چند روز قبل از طوفان‌های ژئومغناطیسی هشدار می‌دهند.",
                "۱۵,۰۰۰ کیلومتر"
            ),
            MissionTemplate(
                "گذر از مرز مگنتوپاز",
                "مرز مگنتوسفر",
                "آزمون نهایی فصل دوم: ثبت نقشه سه‌بعدی میدان مغناطیسی زمین در دورترین مرز آن.",
                "مگنتوپاز مرزی است که فشار میدان مغناطیسی زمین با فشار باد خورشیدی به تعادل می‌رسد.",
                "۳۶,۰۰۰ کیلومتر"
            )
        ),
        3 to listOf(
            MissionTemplate(
                "مدار انتقالی به سوی ماه",
                "مسیر زمین-ماه",
                "فضاپیما را با جرم متعادل و انرژی پایدار برای سفر سه‌روزه به سمت قمر زمین آماده سازید.",
                "فاصله متوسط زمین تا ماه حدود ۳۸۴,۴۰۰ کیلومتر است.",
                "۱۵۰,۰۰۰ کیلومتر"
            ),
            MissionTemplate(
                "نقشه‌برداری دریای آرامش",
                "مدار پایین ماه",
                "با طیف‌سنج و رادار، عوارض بازالتی سطح ماه را با وضوح بالا اسکن کنید.",
                "دریاهای تاریک ماه در واقع دشت‌های پهناور گدازه‌های آتشفشانی سردشده میلیاردها سال پیش هستند.",
                "۱۰۰ کیلومتری ماه"
            ),
            MissionTemplate(
                "جستجوی یخ در قطب جنوب",
                "دهانه شکلتون ماه",
                "دهانه‌های همیشه در سایه قطب جنوب ماه را بررسی کنید؛ باتری کمکی برای عبور از سایه ضروری است.",
                "در کف برخی دهانه‌های قطبی ماه، نور خورشید میلیاردها سال است که نتابیده و یخ آب حفظ شده است.",
                "۸۵ کیلومتری ماه",
                PartCategory.SCIENTIFIC
            ),
            MissionTemplate(
                "پخش سیگنال از نیمه پنهان",
                "مدار پنهان ماه",
                "مخابرات قدرتمند برای رله داده‌ها از پشت ماه به ایستگاه کنترل زمین طراحی کنید.",
                "به دلیل قفل کشندی، همیشه یک روی ماه به سمت زمین است و نیمه پنهان آن دهانه‌های بیشتری دارد.",
                "۲۲۰ کیلومتری ماه"
            ),
            MissionTemplate(
                "تحلیل گردوغبار ریگولیت",
                "مدار رصدی ماه",
                "ماموریت نهایی فصل ماه: مطالعه کامل ترکیب کانی‌های سطحی و ارسال اطلس جامع ماه.",
                "خاک ماه یا ریگولیت بر اثر برخورد مداوم شهاب‌سنگ‌های ریز در طول میلیاردها سال تشکیل شده است.",
                "۱۲۰ کیلومتری ماه"
            )
        ),
        4 to listOf(
            MissionTemplate(
                "استقرار در نقطه L1",
                "نقطه لاگرانژی L1",
                "در نقطه تعادل گرانشی میان زمین و خورشید مستقر شوید تا رصد بی‌وقفه خورشید آغاز شود.",
                "در نقطه لاگرانژی L1، جاذبه زمین و خورشید به گونه‌ای متعادل می‌شود که ماهواره همگام با زمین می‌چرخد.",
                "۱.۵ میلیون کیلومتر"
            ),
            MissionTemplate(
                "سپر در برابر تابش تاج",
                "مدار رصد خورشیدی",
                "سپر حرارتی قدرتمند نصب کنید تا تجهیزات علمی در دمای شدید نزدیک به جهت خورشید سالم بمانند.",
                "دمای تاج خورشید به بیش از یک میلیون درجه سانتی‌گراد می‌رسد که بسیار داغ‌تر از سطح آن است.",
                "۱.۸ میلیون کیلومتر"
            ),
            MissionTemplate(
                "طیف‌سنجی فوران‌های خورشیدی",
                "دیدبان تاج خورشیدی",
                "تلسکوپ فرابنفش و طیف‌سنج را برای ثبت فوران‌های پلاسمایی خورشید همگام کنید.",
                "رصد در طول موج فرابنفش جزئیاتی از حلقه‌های مغناطیسی خورشید را نشان می‌دهد که با چشم دیده نمی‌شود.",
                "۲.۱ میلیون کیلومتر",
                PartCategory.SCIENTIFIC
            ),
            MissionTemplate(
                "ثبت نوسانات مغناطیسی",
                "هلیوسفر درونی",
                "با مغناطیس‌سنج دقیق، چرخه ۱۱ ساله فعالیت‌های لکه‌های خورشیدی را پایش کنید.",
                "لکه‌های خورشیدی مناطقی با میدان مغناطیسی بسیار قوی هستند که اندکی از اطراف خود خنک‌ترند.",
                "۲.۴ میلیون کیلومتر"
            ),
            MissionTemplate(
                "ایستگاه هشدار منظومه",
                "مدار پایدار L1",
                "آزمون نهایی فصل چهارم: راه‌اندازی رصدخانه کامل خورشیدی با توان، پایداری و سپر حرارتی عالی.",
                "داده‌های رصدخانه‌های خورشیدی به محافظت از ماهواره‌ها و شبکه‌های برق زمین کمک می‌کند.",
                "۱.۵ میلیون کیلومتر"
            )
        ),
        5 to listOf(
            MissionTemplate(
                "ورود به مدار سیاره سرخ",
                "مدار بیضوی مریخ",
                "کاوشگر را برای فاصله طولانی تا مریخ با آنتن قوی و پنل‌های کارآمد تجهیز کنید.",
                "به دلیل فاصله زیاد، پیام‌های رادیویی بین زمین و مریخ بین ۴ تا ۲۲ دقیقه در راه هستند.",
                "۳۰۰ کیلومتری مریخ"
            ),
            MissionTemplate(
                "پایش طوفان‌های گردوغبار",
                "جو رقیق مریخ",
                "با سپر حرارتی و حسگر نوری، تغییرات دمایی طوفان‌های سراسری مریخ را اندازه‌گیری کنید.",
                "طوفان‌های گردوغبار در مریخ گاهی می‌توانند کل سطح سیاره را برای هفته‌ها بپوشانند.",
                "۲۵۰ کیلومتری مریخ"
            ),
            MissionTemplate(
                "اسکن دره مارینریس",
                "دره والس مارینریس",
                "رادار نقشه‌برداری و پایداری دقیق برای اسکن بزرگ‌ترین دره منظومه شمسی لازم است.",
                "دره مارینریس در مریخ بیش از ۴۰۰۰ کیلومتر طول دارد؛ تقریباً به اندازه عرض یک قاره!",
                "۱۸۰ کیلومتری مریخ",
                PartCategory.SENSORS_COMMS
            ),
            MissionTemplate(
                "جستجوی یخچال‌های قطبی",
                "کلاهک قطبی مریخ",
                "لایه‌های یخ آب و دی‌اکسیدکربن منجمد در قطب شمال مریخ را با طیف‌سنج تحلیل کنید.",
                "بررسی رسوبات باستانی مریخ نشان می‌دهد میلیاردها سال پیش رودخانه‌ها و دریاچه‌هایی در آن جریان داشته است.",
                "۲۱۰ کیلومتری مریخ"
            ),
            MissionTemplate(
                "رصد قمرهای فوبوس و دیموس",
                "مدار فوبوس",
                "آزمون نهایی فصل مریخ: پرواز نزدیک از کنار قمر کوچک فوبوس و جمع‌آوری داده‌های علمی کامل.",
                "فوبوس هر روز سه بار از آسمان مریخ طلوع و غروب می‌کند و به آرامی به سیاره نزدیک‌تر می‌شود.",
                "۹۰ کیلومتری فوبوس"
            )
        ),
        6 to listOf(
            MissionTemplate(
                "ناوبری در کمربند سیارک‌ها",
                "لبه کمربند سیارک‌ها",
                "با ردیاب ستاره‌ای و رانشگر یونی، مسیر امن بین اجرام سنگی باستانی منظومه را پیدا کنید.",
                "برخلاف فیلم‌ها، فاصله میان سیارک‌ها در کمربند اصلی صدها هزار کیلومتر است.",
                "۳۲۰ میلیون کیلومتر"
            ),
            MissionTemplate(
                "جمع‌آوری غبار وستا",
                "سیارک وستا",
                "نمونه‌بردار غبار کیهانی را فعال کنید تا بقایای سنگ‌های اولیه شکل‌گیری سیارات تحلیل شوند.",
                "سیارک وستا یکی از بزرگ‌ترین اجرام کمربند سیارک‌هاست و پوسته‌ای شبیه سیارات سنگی دارد.",
                "۷۰ کیلومتری وستا",
                PartCategory.SCIENTIFIC
            ),
            MissionTemplate(
                "نقشه‌برداری سیاره کوتوله سرس",
                "مدار سرس",
                "لکه‌های درخشان نمکی درون دهانه اوکاتور در سرس را با تلسکوپ و رادار بررسی کنید.",
                "سرس بزرگ‌ترین جرم کمربند سیارک‌هاست و شواهدی از آب شور زیرسطحی در آن کشف شده است.",
                "۵۰ کیلومتری سرس"
            ),
            MissionTemplate(
                "طیف‌سنجی سیارک‌های فلزی",
                "سیارک سایکی",
                "با مغناطیس‌سنج و طیف‌سنج، ترکیب آهن و نیکل یک سیارک فلزی نادر را مطالعه کنید.",
                "سیارک‌های فلزی ممکن است بقایای هسته سیارک‌های بزرگی باشند که در اوایل منظومه شکل گرفته‌اند.",
                "۱۲۰ کیلومتری سایکی"
            ),
            MissionTemplate(
                "آزمایش میکروگرانش عمیق",
                "عمق کمربند سیارک‌ها",
                "آزمون نهایی فصل ششم: ارسال گزارش جامع معدنی و علمی از قلب کمربند سیارک‌ها به زمین.",
                "مطالعه سیارک‌ها مانند خواندن کپسول زمان از ۴.۵ میلیارد سال پیش است.",
                "۴۰۰ میلیون کیلومتر"
            )
        ),
        7 to listOf(
            MissionTemplate(
                "رسیدن به سامانه مشتری",
                "مدار بیرونی مشتری",
                "در فاصله پنج برابر زمین تا خورشید، نور خورشید ضعیف است؛ آرایه خورشیدی پیشرفته و باتری حیاتی است.",
                "مشتری بزرگ‌ترین سیاره منظومه شمسی است و جرم آن بیش از دو برابر تمام سیارات دیگر روی هم است.",
                "۷۸۰ میلیون کیلومتر"
            ),
            MissionTemplate(
                "رصد لکه سرخ بزرگ",
                "مدار استوایی مشتری",
                "طوفان عظیم و چندصدساله جو مشتری را با تلسکوپ و طیف‌سنج تحلیل کنید.",
                "لکه سرخ بزرگ مشتری یک طوفان پرفشار است که وسعت آن از کل کره زمین بزرگ‌تر است.",
                "۴۵,۰۰۰ کیلومتری مشتری"
            ),
            MissionTemplate(
                "گذر از قمر یخی اروپا",
                "مدار اروپا",
                "رادار نفوذگر و مغناطیس‌سنج را برای بررسی اقیانوس زیر پوسته یخی اروپا به کار ببرید.",
                "دانشمندان باور دارند زیر پوسته یخی قمر اروپا اقیانوسی عظیم از آب مایع وجود دارد.",
                "۱۵۰ کیلومتری اروپا",
                PartCategory.SENSORS_COMMS
            ),
            MissionTemplate(
                "میدان مغناطیسی گانیمد",
                "مدار گانیمد",
                "گانیمد تنها قمری است که میدان مغناطیسی مستقل دارد؛ آن را با دقت بالا نقشه‌برداری کنید.",
                "گانیمد بزرگ‌ترین قمر منظومه شمسی است و اندازه آن حتی از سیاره عطارد بزرگ‌تر است.",
                "۲۰۰ کیلومتری گانیمد"
            ),
            MissionTemplate(
                "پژوهش آتشفشان‌های آیو",
                "مدار آیو",
                "آزمون نهایی فصل هفتم: با سپر حرارتی و پایداری بالا فوران‌های گوگردی قمر آیو را رصد کنید.",
                "آیو فعال‌ترین جرم آتشفشانی در منظومه شمسی است که گرمای آن از کشش گرانشی مشتری تامین می‌شود.",
                "۳۵۰ کیلومتری آیو"
            )
        ),
        8 to listOf(
            MissionTemplate(
                "عبور از شکاف کاسینی",
                "حلقه‌های زحل",
                "با ناوبری دقیق و نمونه‌بردار غبار، اندازه ذرات یخی در حلقه‌های باشکوه زحل را ثبت کنید.",
                "حلقه‌های زحل صدها هزار کیلومتر پهنا دارند اما ضخامت متوسط آن‌ها گاهی کمتر از چند ده متر است.",
                "۱.۴ میلیارد کیلومتر"
            ),
            MissionTemplate(
                "رصد فواره‌های انسلادوس",
                "قطب جنوب انسلادوس",
                "از میان فواره‌های بخار آب قمر انسلادوس عبور کنید و ترکیب شیمیایی آن‌ها را بررسی نمایید.",
                "انسلادوس از شکاف‌های قطب جنوب خود ستون‌هایی از یخ و بخار آب به فضا پرتاب می‌کند.",
                "۸۰ کیلومتری انسلادوس",
                PartCategory.SCIENTIFIC
            ),
            MissionTemplate(
                "نفوذ راداری در مه تیتان",
                "مدار تیتان",
                "جو نارنجی و غلیظ تیتان مانع دید عادی است؛ با رادار سطحی از دریاچه‌های آن نقشه تهیه کنید.",
                "تیتان تنها قمری در منظومه شمسی است که جوی متراکم و چرخه بارش و رودخانه از متان مایع دارد.",
                "۶۰۰ کیلومتری تیتان"
            ),
            MissionTemplate(
                "مطالعه شش‌ضلعی قطب شمال",
                "قطب شمال زحل",
                "جریان جت شش‌ضلعی شگفت‌انگیز قطب شمال زحل را با تلسکوپ فرابنفش ثبت کنید.",
                "الگوی شش‌ضلعی قطب شمال زحل یک جریان باد پایدار با قطر نزدیک به ۲۹ هزار کیلومتر است.",
                "۳۰,۰۰۰ کیلومتری زحل"
            ),
            MissionTemplate(
                "شیرجه نهایی مدار زحل",
                "مدار درونی زحل",
                "آزمون نهایی فصل هشتم: عبور از فاصله بین زحل و حلقه‌هایش با بیشترین محافظت حرارتی و مخابراتی.",
                "چگالی متوسط زحل کمتر از آب است و میدان گرانشی آن جزئیات ساختار هسته سیاره را آشکار می‌کند.",
                "۴,۰۰۰ کیلومتری زحل"
            )
        ),
        9 to listOf(
            MissionTemplate(
                "دیدار با محور کج اورانوس",
                "مدار اورانوس",
                "کاوشگر دوردست را با بیشترین قدرت آنتن و انرژی برای مطالعه فصل‌های عجیب اورانوس تنظیم کنید.",
                "محور چرخش اورانوس حدود ۹۸ درجه انحراف دارد و گویی به پهلو به دور خورشید می‌غلتد.",
                "۲.۹ میلیارد کیلومتر"
            ),
            MissionTemplate(
                "بررسی قمر میراندا",
                "مدار میراندا",
                "صخره‌های یخی غول‌پیکر و دره‌های عجیب قمر میراندا را با رادار و تلسکوپ اسکن کنید.",
                "صخره ورونا روپس روی قمر میراندا حدود ۲۰ کیلومتر ارتفاع دارد و بلندترین پرتگاه شناخته‌شده منظومه است.",
                "۱۲۰ کیلومتری میراندا"
            ),
            MissionTemplate(
                "رصد بادهای مافوق‌صوت نپتون",
                "مدار نپتون",
                "طوفان‌های آبی عمیق نپتون را با طیف‌سنج و پایداری حداکثری اندازه‌گیری نمایید.",
                "نپتون سریع‌ترین بادهای منظومه شمسی را دارد که سرعت آن‌ها به بیش از ۲,۰۰۰ کیلومتر بر ساعت می‌رسد.",
                "۴.۵ میلیارد کیلومتر"
            ),
            MissionTemplate(
                "پایش قمر یخی تریتون",
                "مدار تریتون",
                "فواره‌های نیتروژن یخی روی قمر تریتون را با ابزارهای علمی کامل بررسی کنید.",
                "تریتون در جهتی مخالف چرخش نپتون می‌چرخد و احتمالاً از کمربند کویپر به دام جاذبه افتاده است.",
                "۱۸۰ کیلومتری تریتون",
                PartCategory.SCIENTIFIC
            ),
            MissionTemplate(
                "اطلس غول‌های یخی",
                "مرز منظومه بیرونی",
                "آزمون نهایی فصل نهم: ارسال داده‌های جامع مغناطیسی و جوی غول‌های یخی از ۴.۵ میلیارد کیلومتری.",
                "اورانوس و نپتون بخش بزرگی از جرم خود را از یخ‌های آب، آمونیاک و متان تحت فشار بالا تشکیل داده‌اند.",
                "۴.۶ میلیارد کیلومتر"
            )
        ),
        10 to listOf(
            MissionTemplate(
                "گذر از کمربند کویپر",
                "کمربند کویپر",
                "در تاریکی مرز منظومه، بیشترین کارایی انرژی، مخابرات و حسگرها برای شناسایی اجرام یخی لازم است.",
                "کمربند کویپر حلقه‌ای پهناور از اجرام یخی فراتر از مدار نپتون است که پلوتو نیز در آن قرار دارد.",
                "۶ میلیارد کیلومتر"
            ),
            MissionTemplate(
                "اندازه‌گیری باد هلیوسفر",
                "لایه هلیوشیت",
                "کاهش ناگهانی سرعت باد خورشیدی در برخورد با فضای میان‌ستاره‌ای را ثبت کنید.",
                "هلیوسفر حباب عظیمی از باد خورشیدی است که تمام سیارات منظومه شمسی را در بر گرفته است.",
                "۱۴ میلیارد کیلومتر"
            ),
            MissionTemplate(
                "عبور از هلیوپاز",
                "مرز هلیوپاز",
                "با بالاترین حفاظت حرارتی و پایداری، تغییر ناگهانی پرتوهای کیهانی هنگام خروج از منظومه را بسنجید.",
                "تا امروز تنها تعداد انگشت‌شماری از فضاپیماهای پژوهشی بشر توانسته‌اند از مرز هلیوپاز عبور کنند.",
                "۱۸ میلیارد کیلومتر"
            ),
            MissionTemplate(
                "رصد طیف میان‌ستاره‌ای",
                "فضای میان‌ستاره‌ای",
                "تلسکوپ فرابنفش، طیف‌سنج و آزمایشگاه را برای ثبت نور خالص ستارگان همسایه همگام سازید.",
                "فضای میان‌ستاره‌ای کاملاً خالی نیست و شامل گازهای بسیار رقیق هیدروژن، هلیوم و غبار کیهانی است.",
                "۲۰ میلیارد کیلومتر",
                PartCategory.SCIENTIFIC
            ),
            MissionTemplate(
                "جاودانگی کاوشگر فَتح",
                "افق میان‌ستاره‌ای",
                "ماموریت نهایی بازی! پلاک طلایی پیام صلح را نصب کرده و اوج مهندسی فضایی خود را به تاریخ بسپارید.",
                "پیام علمی و صلح‌آمیز فضاپیمای فَتح همچون سفیر دانش و کنجکاوی انسان در پهنه کهکشان سفر خواهد کرد.",
                "۲۲ میلیارد کیلومتر",
                PartCategory.DECORATIVE
            )
        )
    )

    val missions: List<Mission> = buildList {
        var idCounter = 1
        for (chapterId in 1..10) {
            val templates = chapterMissionTemplates[chapterId].orEmpty()
            templates.forEachIndexed { idx, tpl ->
                val indexInChapter = idx + 1
                // Smooth progressive difficulty curve from Mission 1 to Mission 50
                val progressIndex = idCounter - 1 // 0..49
                val difficulty = ((chapterId + 1) / 2).coerceIn(1, 5)

                // Early missions 1..5 are immediately playable & fun with starter unlocked parts!
                val minNetPower = when {
                    idCounter <= 2 -> 15
                    idCounter <= 5 -> 20 + (idCounter - 2) * 5
                    else -> (30 + progressIndex * 1.4f).toInt().coerceAtMost(95)
                }
                val minComms = when {
                    idCounter == 1 -> 30
                    idCounter <= 5 -> 40 + (idCounter - 1) * 6
                    else -> (48 + progressIndex * 1.35f).toInt().coerceAtMost(112)
                }
                val minScience = when {
                    idCounter == 1 -> 25
                    idCounter <= 5 -> 35 + (idCounter - 1) * 10
                    else -> (55 + progressIndex * 2.2f).toInt().coerceAtMost(165)
                }
                val minStability = when {
                    idCounter <= 2 -> 40
                    idCounter <= 5 -> 55 + (idCounter - 2) * 8
                    else -> (65 + progressIndex * 1.35f).toInt().coerceAtMost(128)
                }
                val minThermal = when {
                    idCounter <= 3 -> 15
                    idCounter <= 5 -> 25 + (idCounter - 3) * 12
                    chapterId == 4 -> 75 + idx * 5 // Solar chapter needs extra thermal shield!
                    else -> (35 + progressIndex * 1.25f).toInt().coerceAtMost(95)
                }
                val maxMassKg = when {
                    idCounter <= 5 -> 560 + idCounter * 20
                    else -> 640 + chapterId * 28
                }
                val rewardCredits = 55 + chapterId * 22 + indexInChapter * 12

                add(
                    Mission(
                        id = idCounter,
                        chapterId = chapterId,
                        indexInChapter = indexInChapter,
                        titleFa = tpl.titleFa,
                        targetNameFa = tpl.targetNameFa,
                        briefingFa = tpl.briefingFa,
                        educationalDiscoveryFa = tpl.discoveryFa,
                        altitudeLabelFa = tpl.altitudeFa,
                        difficulty = difficulty,
                        minNetPower = minNetPower,
                        minComms = minComms,
                        minScience = minScience,
                        minStability = minStability,
                        minThermal = minThermal,
                        maxMassKg = maxMassKg,
                        requiredCategory = tpl.reqCategory,
                        rewardCredits = rewardCredits
                    )
                )
                idCounter++
            }
        }
    }

    val missionsById: Map<Int, Mission> = missions.associateBy { it.id }

    fun chapterById(chapterId: Int): Chapter =
        chapters.firstOrNull { it.id == chapterId } ?: chapters.first()

    fun missionsInChapter(chapterId: Int): List<Mission> =
        missions.filter { it.chapterId == chapterId }

    fun evaluateReadiness(
        design: SpacecraftDesign,
        mission: Mission,
        catalogById: Map<String, SpacecraftPart> = PartsCatalog.partsById
    ): MissionReadiness {
        val stats = design.computeStats(catalogById)
        val installedParts = design.slots.values.mapNotNull { catalogById[it] }
        val checks = mutableListOf<RequirementCheck>()

        checks += RequirementCheck(
            labelFa = "بدنه اصلی فضاپیما",
            currentValueFa = if (stats.hasCore) "نصب شده" else "ندارد",
            targetValueFa = "الزامی",
            isMet = stats.hasCore,
            adviceFa = "یک بدنه اصلی در بخش «بدنه» نصب کنید."
        )
        checks += RequirementCheck(
            labelFa = "توان الکتریکی خالص",
            currentValueFa = "${stats.netPower.toPersianDigits()} وات",
            targetValueFa = "حداقل ${mission.minNetPower.toPersianDigits()} وات",
            isMet = stats.netPower >= mission.minNetPower,
            adviceFa = "پنل خورشیدی یا باتری لیتیوم-فضایی اضافه کنید."
        )
        checks += RequirementCheck(
            labelFa = "قدرت مخابراتی",
            currentValueFa = stats.commsScore.toPersianDigits(),
            targetValueFa = "حداقل ${mission.minComms.toPersianDigits()}",
            isMet = stats.commsScore >= mission.minComms,
            adviceFa = "آنتن بشقابی، رادار یا ردیاب ستاره‌ای نصب کنید."
        )
        checks += RequirementCheck(
            labelFa = "ظرفیت علمی",
            currentValueFa = stats.scienceScore.toPersianDigits(),
            targetValueFa = "حداقل ${mission.minScience.toPersianDigits()}",
            isMet = stats.scienceScore >= mission.minScience,
            adviceFa = "طیف‌سنج، تلسکوپ فرابنفش یا نمونه‌بردار اضافه کنید."
        )
        checks += RequirementCheck(
            labelFa = "پایداری مداری",
            currentValueFa = stats.stabilityScore.toPersianDigits(),
            targetValueFa = "حداقل ${mission.minStability.toPersianDigits()}",
            isMet = stats.stabilityScore >= mission.minStability,
            adviceFa = "چرخ ژیروسکوپی، رانشگر یونی یا بال‌های متقارن نصب کنید."
        )
        checks += RequirementCheck(
            labelFa = "محافظت حرارتی",
            currentValueFa = stats.thermalProtection.toPersianDigits(),
            targetValueFa = "حداقل ${mission.minThermal.toPersianDigits()}",
            isMet = stats.thermalProtection >= mission.minThermal,
            adviceFa = "سپر حرارتی سرامیکی یا بالک رادیاتور اضافه کنید."
        )
        checks += RequirementCheck(
            labelFa = "محدودیت جرم پرتاب",
            currentValueFa = "${stats.totalMassKg.toPersianDigits()} کیلوگرم",
            targetValueFa = "حداکثر ${mission.maxMassKg.toPersianDigits()} کیلوگرم",
            isMet = stats.totalMassKg <= mission.maxMassKg && stats.totalMassKg > 0,
            adviceFa = "جرم فضاپیما زیاد است؛ قطعات سبک‌تر انتخاب کنید."
        )

        mission.requiredCategory?.let { reqCat ->
            val hasCat = installedParts.any { it.category == reqCat }
            checks += RequirementCheck(
                labelFa = "تجهیزات ویژه (${reqCat.titleFa})",
                currentValueFa = if (hasCat) "موجود" else "نصب نشده",
                targetValueFa = "حداقل ۱ قطعه",
                isMet = hasCat,
                adviceFa = "حداقل یک قطعه از دسته «${reqCat.titleFa}» نصب کنید."
            )
        }

        val metRatio = checks.count { it.isMet }.toFloat() / checks.size.coerceAtLeast(1)
        val bonusScience = ((stats.scienceScore - mission.minScience).coerceAtLeast(0) * 0.25f).coerceAtMost(12f)
        val bonusPower = ((stats.netPower - mission.minNetPower).coerceAtLeast(0) * 0.2f).coerceAtMost(8f)
        val rawEngScore = (metRatio * 80f + bonusScience + bonusPower).toInt().coerceIn(0, 100)

        return MissionReadiness(
            isReady = checks.all { it.isMet },
            checks = checks,
            engineeringScore = rawEngScore
        )
    }
}
