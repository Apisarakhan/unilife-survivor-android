package com.unilife.survivor.data

import com.unilife.survivor.data.model.LifeActivity

/**
 * Prepopulated initial activities representing relatable university student moments in Thai.
 */
object DefaultActivities {
    val initialActivities = listOf(
        LifeActivity(
            id = "act_1",
            title = "เข้าเรียนเลกเชอร์ 8 โมงเช้า (ควิซเซอร์ไพรส์)",
            description = "วิ่งติดสปีดข้ามตึกมาเข้าเรียนทันควิซเก็บคะแนนต้นชั่วโมงพอดี",
            energyCost = 25,
            sanityEffect = -10,
            moneyCost = 45, // ค่าวินมอเตอร์ไซค์
            gpaBonus = 0.08,
            category = "การเรียน"
        ),
        LifeActivity(
            id = "act_2",
            title = "ปั่นโปรเจกต์โต้รุ่ง (ตี 3)",
            description = "อดนอนนั่งแก้บั๊กโค้ดข้ามคืนก่อนกำหนดส่งโปรเจกต์ไฟนอล",
            energyCost = 40,
            sanityEffect = -25,
            moneyCost = 80, // กาแฟเข้มๆ
            gpaBonus = 0.15,
            category = "การเรียน"
        ),
        LifeActivity(
            id = "act_3",
            title = "กินบุฟเฟต์ชาบูกับแก๊งเพื่อน",
            description = "ชาบูหม้อไฟร้อนๆ เติมพลังฮีลใจและเม้าท์มอยคลายเครียดกับเพื่อน",
            energyCost = -20, // ฟื้นฟูพลังงาน
            sanityEffect = 35,
            moneyCost = 359,
            gpaBonus = 0.0,
            category = "สังคม"
        ),
        LifeActivity(
            id = "act_4",
            title = "นอนเปื่อยดูซีรีส์บนเตียง",
            description = "ปิดการแจ้งเตือน นอนพักผ่อนซุกตัวใต้ผ้าห่มดูซีรีส์ยาวๆ ทั้งวัน",
            energyCost = -30, // ฟื้นฟูพลังงาน
            sanityEffect = 25,
            moneyCost = 0,
            gpaBonus = -0.04,
            category = "พักผ่อน"
        ),
        LifeActivity(
            id = "act_5",
            title = "อ่านหนังสือเตรียมสอบเข้มข้น",
            description = "อ่านชีทสรุปและทบทวนบทเรียนหนักหน่วงก่อนถึงวันสอบจริง",
            energyCost = 30,
            sanityEffect = -20,
            moneyCost = 50,
            gpaBonus = 0.06,
            category = "การเรียน"
        ),
        LifeActivity(
            id = "act_6",
            title = "ติววิชายากกับรุ่นพี่ติวเตอร์",
            description = "นัดติววิชาปราบเซียน ได้เทคนิคทำข้อสอบและเข้าใจเนื้อหาลึกซึ้ง",
            energyCost = 20,
            sanityEffect = 20,
            moneyCost = 120, // ซื้อเครื่องดื่มเลี้ยงรุ่นพี่
            gpaBonus = 0.12,
            category = "การเรียน"
        ),
        LifeActivity(
            id = "act_7",
            title = "ทำงานพาร์ทไทม์ร้านกาแฟใน ม.",
            description = "ชงเครื่องดื่มบริการลูกค้า ได้เงินค่าจ้างมาใช้จ่ายในชีวิตประจำวัน",
            energyCost = 35,
            sanityEffect = -15,
            moneyCost = -450, // ได้รับเงิน 450 บาท
            gpaBonus = -0.02,
            category = "ทำงาน"
        ),
        LifeActivity(
            id = "act_8",
            title = "เดินตลาดนัดหน้า ม. หาของกิน",
            description = "เดินเล่นหาของอร่อยกินตอนเย็นหน้ามหาวิทยาลัย สบายใจผ่อนคลาย",
            energyCost = -10,
            sanityEffect = 30,
            moneyCost = 220,
            gpaBonus = -0.02,
            category = "สังคม"
        ),
        LifeActivity(
            id = "act_9",
            title = "ดื่มกาแฟกระป๋องโด๊ปพลัง",
            description = "ดื่มกาแฟกระป๋องเย็นเฉียบจากร้านสะดวกซื้อ ช่วยให้ตื่นในคาบบ่าย",
            energyCost = -15,
            sanityEffect = -10,
            moneyCost = 25,
            gpaBonus = 0.02,
            category = "พักผ่อน"
        ),
        LifeActivity(
            id = "act_10",
            title = "งีบหลับสั้นๆ ที่เลานจ์อ่านหนังสือ",
            description = "พักสายตา 20 นาทีบนโซฟานุ่มๆ ในห้องอ่านหนังสือก่อนเข้าเรียนต่อ",
            energyCost = -20,
            sanityEffect = 10,
            moneyCost = 0,
            gpaBonus = -0.02,
            category = "พักผ่อน"
        )
    )
}
