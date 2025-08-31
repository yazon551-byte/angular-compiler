# Angular Compiler - محول Angular

مشروع محول (Compiler) لملفات TypeScript الخاصة بـ Angular يقوم بتحليل الكود وتحويله إلى HTML و CSS و JavaScript.

## المميزات

- تحليل ملفات TypeScript الخاصة بـ Angular
- بناء شجرة AST (Abstract Syntax Tree)
- فحص الأخطاء الدلالية (Semantic Checks)
- توليد كود HTML و CSS و JavaScript
- دعم مكونات Angular (Components)
- فحص الأخطاء في التحديدات (Selectors) والخصائص (Properties)

## المتطلبات

- Java 8 أو أحدث
- ANTLR4 (مضمن في المشروع)
- ملفات TypeScript للتحليل

## كيفية الاستخدام

1. ضع ملفات TypeScript في مجلد `Tests/ValidTests`
2. شغل البرنامج:
   ```bash
   java Main
   ```
3. ستجد الملفات المُولدة في مجلد `output/`

## هيكل المشروع

```
├── Classes/                    # فئات Java الرئيسية
│   ├── ASTNodeClasses/         # فئات شجرة AST
│   ├── CodeGeneration/         # توليد الكود
│   ├── ErrorHandling/          # معالجة الأخطاء
│   └── SymbolTableClasses/     # جداول الرموز
├── Tests/                      # ملفات الاختبار
│   ├── ValidTests/            # ملفات صحيحة
│   └── NotValidTests/         # ملفات تحتوي على أخطاء
├── output/                     # الملفات المُولدة
├── gen/                       # ملفات ANTLR المُولدة
└── Main.java                  # نقطة البداية
```

## الملفات المُولدة

بعد تشغيل البرنامج، ستجد الملفات التالية في مجلد `output/`:
- `index.html` - الصفحة الرئيسية
- `styles.css` - ملف التنسيق
- `script.js` - ملف JavaScript
- `products.html` - صفحة المنتجات
- `product-details.html` - تفاصيل المنتج
- `add-product.html` - إضافة منتج جديد

## الفحص الدلالي

يقوم البرنامج بفحص الأخطاء التالية:
- خصائص المكونات المطلوبة
- تكرار التحديدات
- استبعاد القوالب المتبادل
- إعادة تعريف المتغيرات
- عدم تطابق الأنواع
- صحة تحديدات المكونات

## الترخيص

هذا المشروع مفتوح المصدر.
