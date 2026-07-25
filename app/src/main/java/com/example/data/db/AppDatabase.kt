package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.FactoryDao
import com.example.data.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        Warehouse::class,
        Product::class,
        Worker::class,
        WorkerTask::class,
        SalesRep::class,
        Shipment::class,
        ReturnOrder::class,
        Customer::class,
        CustomerInteraction::class,
        RawMaterialIntake::class,
        ProductionBatch::class,
        ProductionStageLog::class,
        Supplier::class,
        Invoice::class,
        FinancialTransaction::class,
        AppNotification::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun factoryDao(): FactoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "rengaawy_factory_db"
                )
                .fallbackToDestructiveMigration()
                .addCallback(AppDatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class AppDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {

        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateInitialData(database.factoryDao())
                }
            }
        }

        suspend fun populateInitialData(dao: FactoryDao) {
            // Warehouses / Branches
            val w1 = Warehouse(id = 1, name = "المصنع الرئيسي - طنطا", location = "المنطقة الصناعية، طنطا", managerName = "المهندس/ نادى أشرف", capacityBoxes = 10000, isMainBranch = true)
            val w2 = Warehouse(id = 2, name = "مخزن الجملة - القاهرة", location = "العبور، القاهرة", managerName = "أستاذ/ أحمد رنجاوي", capacityBoxes = 4000, isMainBranch = false)
            val w3 = Warehouse(id = 3, name = "فرع الإسكندرية والتوزيع", location = "المنشية، الإسكندرية", managerName = "أستاذ/ محمود عبد الله", capacityBoxes = 3000, isMainBranch = false)
            dao.insertWarehouse(w1)
            dao.insertWarehouse(w2)
            dao.insertWarehouse(w3)

            // Products (Herring & Related)
            val p1 = Product(id = 1, code = "RNG-01", name = "رنجة سوبر جامبو (بطارخ مرملة)", category = "رنجة فاخرة", unit = "صندوق 5 كجم", unitPrice = 480.0, costPrice = 350.0, stockQuantity = 320, minStockThreshold = 50, warehouseId = 1, description = "رنجة نرويجية مدخنة خشب حور فاخر بطارخ كاملة")
            val p2 = Product(id = 2, code = "RNG-02", name = "رنجة درجة أولى (بطارخ ناعمة)", category = "رنجة فاخرة", unit = "صندوق 5 كجم", unitPrice = 420.0, costPrice = 300.0, stockQuantity = 180, minStockThreshold = 40, warehouseId = 1, description = "رنجة سوبر درجة أولى مجهزة ومملحة بعناية")
            val p3 = Product(id = 3, code = "RNG-03", name = "رنجة مخلية بالزيت والليمون", category = "منتجات خاصة", unit = "برطمان 1 كجم", unitPrice = 160.0, costPrice = 110.0, stockQuantity = 15, minStockThreshold = 30, warehouseId = 1, description = "شرائح رنجة مخلية جاهزة للأكل في زيت نقي")
            val p4 = Product(id = 4, code = "BTR-01", name = "بطارخ رنجة فاخرة مرملة", category = "بطارخ", unit = "كيلو جرام", unitPrice = 380.0, costPrice = 260.0, stockQuantity = 85, minStockThreshold = 20, warehouseId = 2, description = "بطارخ نيجارية مرملة فاخرة للتصدير والجملة")
            val p5 = Product(id = 5, code = "RAW-01", name = "أسماك هيرينج نرويجي طازجة (خام)", category = "مواد خام", unit = "طن", unitPrice = 65000.0, costPrice = 58000.0, stockQuantity = 4, minStockThreshold = 10, warehouseId = 1, description = "شحنات أسماك هيرينج نرويجية عالية الجودة للتمليح")
            val p6 = Product(id = 6, code = "PKG-01", name = "صناديق خشب رنجاوي فاخرة", category = "تعبئة وتغليف", unit = "شدة 50 صندوق", unitPrice = 750.0, costPrice = 550.0, stockQuantity = 120, minStockThreshold = 30, warehouseId = 1, description = "صناديق خشبية مطبوعة بشعار مصنع رنجاوي")
            dao.insertProduct(p1)
            dao.insertProduct(p2)
            dao.insertProduct(p3)
            dao.insertProduct(p4)
            dao.insertProduct(p5)
            dao.insertProduct(p6)

            // Workers
            val wrk1 = Worker(id = 1, name = "سيد حسن الجزار", roleTitle = "مشرف خط التدخين", phone = "01012345678", dailySalary = 350.0, shiftType = "صباحية", status = "نشط")
            val wrk2 = Worker(id = 2, name = "إبراهيم العربي", roleTitle = "فني تمليح وتجهيز", phone = "01198765432", dailySalary = 280.0, shiftType = "صباحية", status = "نشط")
            val wrk3 = Worker(id = 3, name = "مصطفى كامل", roleTitle = "مسؤول تغليف وتعبئة", phone = "01234567890", dailySalary = 250.0, shiftType = "مسائية", status = "نشط")
            val wrk4 = Worker(id = 4, name = "رمضان صابر", roleTitle = "سائق ونقل مخزون", phone = "01511223344", dailySalary = 300.0, shiftType = "صباحية", status = "نشط")
            dao.insertWorker(wrk1)
            dao.insertWorker(wrk2)
            dao.insertWorker(wrk3)
            dao.insertWorker(wrk4)

            // Worker Tasks
            val t1 = WorkerTask(id = 1, workerId = 2, workerName = "إبراهيم العربي", taskType = "تمليح وجرف الأسماك", batchNumber = "BATCH-809", quantity = 2.5, unit = "طن أسماك", timestamp = System.currentTimeMillis() - 3600000 * 5, status = "مكتملة", notes = "تمت معالجة التمليح بملح طعام نقي 100%")
            val t2 = WorkerTask(id = 2, workerId = 1, workerName = "سيد حسن الجزار", taskType = "تدخين أفران الرنجة", batchNumber = "BATCH-809", quantity = 500.0, unit = "صندوق", timestamp = System.currentTimeMillis() - 3600000 * 2, status = "مكتملة", notes = "حرارة الفرن 75 درجة، خشب حور طبيعي")
            val t3 = WorkerTask(id = 3, workerId = 3, workerName = "مصطفى كامل", taskType = "تعبئة وتغليف حراري", batchNumber = "BATCH-810", quantity = 200.0, unit = "برطمان", timestamp = System.currentTimeMillis() - 1800000, status = "قيد التنفيذ", notes = "تغليف برطمانات الرنجة المخلية بالزيت")
            dao.insertWorkerTask(t1)
            dao.insertWorkerTask(t2)
            dao.insertWorkerTask(t3)

            // Sales Reps
            val sr1 = SalesRep(id = 1, name = "كابتن/ إسلام فاروق", phone = "01099887766", zone = "القاهرة الكبرى والجيزة", totalSales = 185000.0, commissionRate = 3.0)
            val sr2 = SalesRep(id = 2, name = "أستاذ/ هاني البحيري", phone = "01122334455", zone = "الإسكندرية والساحل", totalSales = 120000.0, commissionRate = 2.5)
            val sr3 = SalesRep(id = 3, name = "أستاذ/ سامح عبد العزيز", phone = "01288776655", zone = "الدلتا ووسط الصعيد", totalSales = 95000.0, commissionRate = 2.5)
            dao.insertSalesRep(sr1)
            dao.insertSalesRep(sr2)
            dao.insertSalesRep(sr3)

            // Shipments
            val sh1 = Shipment(id = 1, trackingNumber = "SHP-2026-001", customerName = "سلسلة ماركت العثيم", customerPhone = "01000112233", deliveryAddress = "فرع الفرع الرئيسي، مدينة نصر، القاهرة", salesRepName = "إسلام فاروق", itemsSummary = "50 صندوق رنجة سوبر + 20 برطمان مخلي", totalAmount = 27200.0, status = "تم التسليم", dateString = "2026-07-24", notes = "تم التسليم وتحصيل المبلغ إلكترونياً")
            val sh2 = Shipment(id = 2, trackingNumber = "SHP-2026-002", customerName = "محلات أسماك الفيروز", customerPhone = "01144556677", deliveryAddress = "شارع الجيش، طنطا", salesRepName = "سامح عبد العزيز", itemsSummary = "30 صندوق رنجة درجة أولى", totalAmount = 12600.0, status = "جاري الشحن", dateString = "2026-07-24", notes = "الشحنة مع سائق المصنع رمضان صابر")
            val sh3 = Shipment(id = 3, trackingNumber = "SHP-2026-003", customerName = "هايبر بنده - العبور", customerPhone = "01233445566", deliveryAddress = "المنطقة الصناعية، العبور", salesRepName = "إسلام فاروق", itemsSummary = "100 صندوق رنجة سوبر جامبو", totalAmount = 48000.0, status = "تجهيز", dateString = "2026-07-24", notes = "مطلوب تغليف كرتوني مقوى")
            dao.insertShipment(sh1)
            dao.insertShipment(sh2)
            dao.insertShipment(sh3)

            // Returns
            val ret1 = ReturnOrder(id = 1, shipmentId = 101, customerName = "سوبرماركت البركة", productName = "رنجة مخلية بالزيت", quantity = 5, reason = "تلف في الغطاء أثناء النقل", refundAmount = 800.0, dateString = "2026-07-23", status = "تم التعويض وإعادة التدوير")
            dao.insertReturn(ret1)

            // Raw Material Intakes (استلام المواد الخام)
            val rm1 = RawMaterialIntake(id = 1, batchNumber = "RAW-FISH-2026-04", materialName = "أسماك هيرينج نرويجي طازجة (درجة ممتازة)", category = "أسماك خام", supplierName = "شركة النور للاستيراد والتصدير", quantity = 5.0, unit = "طن", receiveDate = "2026-07-20", qualityGrade = "ممتاز A+", notes = "شحنة نرويجية طازجة، نسبة دهون مرتفعة مثالية للبطارخ")
            val rm2 = RawMaterialIntake(id = 2, batchNumber = "SALT-MAR-302", materialName = "ملح طعام بحري نقي مدعم", category = "ملح طعام", supplierName = "شركة النصر للملح", quantity = 1.5, unit = "طن", receiveDate = "2026-07-21", qualityGrade = "ممتاز A+", notes = "نقاوة 99.8% خالي من الشوائب")
            val rm3 = RawMaterialIntake(id = 3, batchNumber = "SPICE-MIX-101", materialName = "خلطة توابل وبهارات خشب التدخين", category = "بهارات وتوابل", supplierName = "مؤسسة التوابل الشرقية", quantity = 250.0, unit = "كجم", receiveDate = "2026-07-22", qualityGrade = "درجة أولى A", notes = "خشب حور وتوابل تدخين ناعمة")
            val rm4 = RawMaterialIntake(id = 4, batchNumber = "PKG-BOX-550", materialName = "صناديق خشابية فاخرة طباعة رنجاوي", category = "مواد تغليف", supplierName = "مطبعة الأهرام للكرتون", quantity = 1000.0, unit = "صندوق", receiveDate = "2026-07-23", qualityGrade = "ممتاز A+", notes = "مقاس 5 كجم مطبوعة بالشعار")
            dao.insertRawMaterialIntake(rm1)
            dao.insertRawMaterialIntake(rm2)
            dao.insertRawMaterialIntake(rm3)
            dao.insertRawMaterialIntake(rm4)

            // Production Batches (دُفعات الإنتاج والربط بالخام)
            val pb1 = ProductionBatch(id = 1, batchCode = "BATCH-2026-809", targetProductName = "رنجة سوبر جامبو (بطارخ مرملة)", productionDate = "2026-07-24", fishBatchRef = "RAW-FISH-2026-04", saltBatchRef = "SALT-MAR-302", spicesBatchRef = "SPICE-MIX-101", usedFishQty = 2.0, usedSaltQty = 120.0, finishedQuantity = 380, finishedUnit = "صندوق 5 كجم", expectedYield = 95.0, actualYield = 94.2, overallEfficiency = 97.1, status = "تم الاعتماد والجودة")
            val pb2 = ProductionBatch(id = 2, batchCode = "BATCH-2026-810", targetProductName = "رنجة درجة أولى + برطمانات مخلية", productionDate = "2026-07-24", fishBatchRef = "RAW-FISH-2026-04", saltBatchRef = "SALT-MAR-302", spicesBatchRef = "SPICE-MIX-101", usedFishQty = 1.5, usedSaltQty = 90.0, finishedQuantity = 280, finishedUnit = "صندوق 5 كجم", expectedYield = 92.0, actualYield = 91.5, overallEfficiency = 95.0, status = "قيد التشغيل والتعبئة")
            dao.insertProductionBatch(pb1)
            dao.insertProductionBatch(pb2)

            // Production Stage Logs (مراحل المعالجة والكفاءة)
            val st1 = ProductionStageLog(id = 1, batchCode = "BATCH-2026-809", stageName = "1. استلام وفحص الخام", operatorName = "سيد حسن الجزار", startTime = "07:00 ص", endTime = "08:00 ص", inputQty = 2000.0, outputQty = 1980.0, stageEfficiency = 99.0, lossPercent = 1.0, temperature = 4.0, saltingLevel = "طازجة", status = "مطابقة للمواصفات", notes = "فحص درجة الحرارة وجودة الأسماك الخام")
            val st2 = ProductionStageLog(id = 2, batchCode = "BATCH-2026-809", stageName = "2. التنظيف والجرف", operatorName = "إبراهيم العربي", startTime = "08:15 ص", endTime = "10:00 ص", inputQty = 1980.0, outputQty = 1910.0, stageEfficiency = 96.5, lossPercent = 3.5, temperature = 8.0, saltingLevel = "تجهيز", status = "مطابقة للمواصفات", notes = "تنظيف الخياشيم وإزالة الأحشاء بمهارة عالية")
            val st3 = ProductionStageLog(id = 3, batchCode = "BATCH-2026-809", stageName = "3. التمليح والكبس", operatorName = "إبراهيم العربي", startTime = "10:15 ص", endTime = "01:00 م", inputQty = 1910.0, outputQty = 1880.0, stageEfficiency = 98.4, lossPercent = 1.6, temperature = 6.0, saltingLevel = "دلعة (3.5% ملح)", status = "مطابقة للمواصفات", notes = "كبس الملح البحري لمدة 3 ساعات")
            val st4 = ProductionStageLog(id = 4, batchCode = "BATCH-2026-809", stageName = "4. التدخين بفرن الحور", operatorName = "سيد حسن الجزار", startTime = "01:30 م", endTime = "04:00 م", inputQty = 1880.0, outputQty = 1810.0, stageEfficiency = 96.2, lossPercent = 3.8, temperature = 78.0, saltingLevel = "تدخين ذهبي", status = "مطابقة للمواصفات", notes = "حرارة الفرن 78 درجة مئوية مع خشب حور طبيعي")
            val st5 = ProductionStageLog(id = 5, batchCode = "BATCH-2026-809", stageName = "5. التعبئة والتغليف", operatorName = "مصطفى كامل", startTime = "04:15 م", endTime = "06:00 م", inputQty = 1810.0, outputQty = 1800.0, stageEfficiency = 99.4, lossPercent = 0.6, temperature = 18.0, saltingLevel = "تعبئة خشبية", status = "مطابقة للمواصفات", notes = "تعبئة 380 صندوق رنجة 5 كجم جاهزة للتوزيع")
            dao.insertProductionStageLog(st1)
            dao.insertProductionStageLog(st2)
            dao.insertProductionStageLog(st3)
            dao.insertProductionStageLog(st4)
            dao.insertProductionStageLog(st5)

            // Customers (CRM Profiles)
            val c1 = Customer(
                id = 1,
                name = "سلسلة ماركت العثيم",
                companyName = "شركة العثيم مصر للمواد الغذائية",
                phone = "01000112233",
                email = "procurement@othaim-eg.com",
                address = "القاهرة - مدينة نصر - الشارع الرئيسي",
                category = "VIP - دائمون",
                preferredBoxSize = "صندوق 5 كجم (جامبو)",
                preferredSaltingLevel = "رنجة دلعة (ملح 3.5%)",
                deliverySchedule = "مرتان أسبوعياً (الأحد والأربعاء)",
                balance = 0.0,
                rating = 4.9f,
                notes = "عميل استراتيجي - يفضل التعبئة الخشبية الفاخرة المطبوعة"
            )
            val c2 = Customer(
                id = 2,
                name = "محلات أسماك الفيروز",
                companyName = "الفيروز للأسماك والرنجة",
                phone = "01144556677",
                email = "fayrouz.fish@gmail.com",
                address = "الغربية - طنطا - شارع الجيش",
                category = "كبار التجار - جملة",
                preferredBoxSize = "صناديق خشب 5 كجم",
                preferredSaltingLevel = "رنجة متوسطة الملوحة",
                deliverySchedule = "طلب أسبوعي كل يوم سبت",
                balance = -12600.0, // عليه 12600
                rating = 4.7f,
                notes = "تاجر جملة كبير بوسط الدلتا، يطلب كميات ضخمة في المواسم"
            )
            val c3 = Customer(
                id = 3,
                name = "أسواق الفتح للأسماك",
                companyName = "الفتح للتجارة والتوزيع",
                phone = "01299887711",
                email = "fath.markets@alex-fish.com",
                address = "الإسكندرية - سموحة",
                category = "عملاء جدد",
                preferredBoxSize = "صندوق 5 كجم درجة أولى",
                preferredSaltingLevel = "رنجة دلعة (ملح خفيف)",
                deliverySchedule = "عند الطلب",
                balance = 4500.0, // له رصيد مسبق
                rating = 4.8f,
                notes = "فرع جديد بالإسكندرية وتم الاتفاق على توريد تجريبي"
            )
            val c4 = Customer(
                id = 4,
                name = "مطعم ابن حميدو للأسماك",
                companyName = "ابن حميدو المأكولات البحرية",
                phone = "01555667788",
                email = "info@ibn-hamido.com",
                address = "الجيزة - الدقي",
                category = "تجزئة ومطاعم",
                preferredBoxSize = "برطمانات رنجة مخلية 1 كجم",
                preferredSaltingLevel = "شرائح مخلية بالزيت والليمون",
                deliverySchedule = "ثلاث مرات أسبوعياً",
                balance = 0.0,
                rating = 5.0f,
                notes = "مطعم مأكولات بحرية يستهلك برطمانات الرنجة المخلية بالزيت بكثرة"
            )
            dao.insertCustomer(c1)
            dao.insertCustomer(c2)
            dao.insertCustomer(c3)
            dao.insertCustomer(c4)

            // Customer Interactions (سجل تفاعلات CRM)
            val ci1 = CustomerInteraction(id = 1, customerId = 1, customerName = "سلسلة ماركت العثيم", interactionType = "طلب أوردر جديد", dateString = "2026-07-24 10:30 ص", summary = "تم طلب 100 صندوق رنجة سوبر جامبو وتحديد الموعد الأحد القادم", salesRepName = "كابتن/ إسلام فاروق", followUpRequired = false)
            val ci2 = CustomerInteraction(id = 2, customerId = 2, customerName = "محلات أسماك الفيروز", interactionType = "مكالمة مبيعات", dateString = "2026-07-23 02:15 م", summary = "متابعة الشحنة رقم SHP-2026-002 والتأكيد على سداد المبلغ عند التسليم", salesRepName = "أستاذ/ سامح عبد العزيز", followUpRequired = true)
            val ci3 = CustomerInteraction(id = 3, customerId = 3, customerName = "أسواق الفتح للأسماك", interactionType = "زيارة ميدانية", dateString = "2026-07-22 11:00 ص", summary = "زيارة ميدانية لفرع سموحة وتقديم عينات الرنجة المخلية والبطارخ والمرملة", salesRepName = "أستاذ/ هاني البحيري", followUpRequired = true)
            val ci4 = CustomerInteraction(id = 4, customerId = 4, customerName = "مطعم ابن حميدو للأسماك", interactionType = "متابعة رضى العميل", dateString = "2026-07-21 04:00 م", summary = "العميل أبدى إعجابه الشديد بجودة زيت الليمون والتغليف الحراري للبرطمانات", salesRepName = "كابتن/ إسلام فاروق", followUpRequired = false)
            dao.insertCustomerInteraction(ci1)
            dao.insertCustomerInteraction(ci2)
            dao.insertCustomerInteraction(ci3)
            dao.insertCustomerInteraction(ci4)

            // Suppliers
            val sup1 = Supplier(id = 1, name = "شركة النور للاستيراد والتصدير", companyName = "النور للأسماك النرويجية", phone = "01055443322", address = "ميناء بورسعيد", supplyType = "أسماك هيرينج طازجة", balance = -150000.0)
            val sup2 = Supplier(id = 2, name = "مصنع النصر للملاحات", companyName = "شركة النصر للملح", phone = "01177665544", address = "الإسكندرية", supplyType = "ملح طعام نقي", balance = 0.0)
            val sup3 = Supplier(id = 3, name = "مطبعة الأهرام للكرتون والكراتين", companyName = "الأهرام للتغليف", phone = "01244332211", address = "العاشر من رمضان", supplyType = "صناديق وكراتين مطبوعة", balance = -12000.0)
            dao.insertSupplier(sup1)
            dao.insertSupplier(sup2)
            dao.insertSupplier(sup3)

            // Invoices
            val inv1 = Invoice(
                id = 1,
                invoiceNumber = "INV-2026-1001",
                invoiceType = "فاتورة مبيعات",
                partyName = "سلسلة ماركت العثيم",
                partyPhone = "01000112233",
                partyAddress = "مدينة نصر، القاهرة",
                dateString = "2026-07-24",
                itemsJson = "[{\"name\":\"رنجة سوبر جامبو\",\"qty\":50,\"price\":480.0},{\"name\":\"رنجة مخلية بالزيت\",\"qty\":20,\"price\":160.0}]",
                subtotal = 27200.0,
                taxAmount = 0.0,
                discountAmount = 200.0,
                totalAmount = 27000.0,
                paymentMethod = "فوري - تحصيل إلكتروني",
                isPaid = true
            )
            val inv2 = Invoice(
                id = 2,
                invoiceNumber = "INV-2026-1002",
                invoiceType = "فاتورة توريد خامات",
                partyName = "شركة النور للاستيراد والتصدير",
                partyPhone = "01055443322",
                partyAddress = "ميناء بورسعيد",
                dateString = "2026-07-22",
                itemsJson = "[{\"name\":\"أسماك هيرينج خام (نرويجي)\",\"qty\":2,\"price\":58000.0}]",
                subtotal = 116000.0,
                taxAmount = 0.0,
                discountAmount = 0.0,
                totalAmount = 116000.0,
                paymentMethod = "تحويل بنكي - فودافون كاش",
                isPaid = true
            )
            dao.insertInvoice(inv1)
            dao.insertInvoice(inv2)

            // Financial Transactions
            val tr1 = FinancialTransaction(id = 1, type = "إيراد مبيعات", amount = 27000.0, title = "تحصيل فاتورة العثيم رقم 1001", dateString = "2026-07-24", category = "مبيعات جملة", paymentGateway = "فوري Fawry Pay")
            val tr2 = FinancialTransaction(id = 2, type = "مصروف خامات", amount = 116000.0, title = "شراء شحنة أسماك هيرينج نرويجي", dateString = "2026-07-22", category = "مشتريات خام", paymentGateway = "تحويل تحصيل")
            val tr3 = FinancialTransaction(id = 3, type = "رواتب عمال", amount = 8500.0, title = "صرف أجور عمال صالة التمليح والتدخين الأسبوعية", dateString = "2026-07-21", category = "مصاريف تشغيل", paymentGateway = "نقداً")
            val tr4 = FinancialTransaction(id = 4, type = "إيراد مبيعات", amount = 18500.0, title = "تحصيل مبيعات النقدية فرع الإسكندرية", dateString = "2026-07-20", category = "مبيعات تجزئة", paymentGateway = "فودافون كاش Vodafone Cash")
            dao.insertTransaction(tr1)
            dao.insertTransaction(tr2)
            dao.insertTransaction(tr3)
            dao.insertTransaction(tr4)

            // App Notifications
            val n1 = AppNotification(id = 1, title = "تنبيه حد مخزون أدنى! ⚠️", message = "المنتج (رنجة مخلية بالزيت) وصل لعدد 15 برطمان فقط. الحد الأدنى المطلوب 30.", type = "INVENTORY", dateString = "10:30 ص")
            val n2 = AppNotification(id = 2, title = "تم التحصيل الإلكتروني بنجاح 💳", message = "تم تحصيل مبلغ 27,000 ج.م عبر بوابة فوري للطلب SHP-2026-001.", type = "FINANCE", dateString = "11:15 ص")
            val n3 = AppNotification(id = 3, title = "مهمة عمل يومية مكتملة 👷", message = "قام العامل إبراهيم العربي بتسجيل إتمام دُفعة تمليح BATCH-809.", type = "TASK", dateString = "12:00 م")
            dao.insertNotification(n1)
            dao.insertNotification(n2)
            dao.insertNotification(n3)
        }
    }
}
